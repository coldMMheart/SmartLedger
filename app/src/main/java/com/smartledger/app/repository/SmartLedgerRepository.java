package com.smartledger.app.repository;

import android.content.Context;
import android.content.SharedPreferences;

import com.smartledger.app.data.AppDatabase;
import com.smartledger.app.data.CategoryEntity;
import com.smartledger.app.data.CategoryRule;
import com.smartledger.app.data.ExpenseRecord;
import com.smartledger.app.data.ExpenseStatus;
import com.smartledger.app.data.LedgerBook;
import com.smartledger.app.data.MatchType;
import com.smartledger.app.data.MatchField;
import com.smartledger.app.data.SeedData;
import com.smartledger.app.data.SourceType;
import com.smartledger.app.service.AutoClassificationService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SmartLedgerRepository {
    private final AppDatabase db;
    private final SharedPreferences preferences;
    private final AutoClassificationService classificationService = new AutoClassificationService();

    public SmartLedgerRepository(Context context) {
        db = AppDatabase.getInstance(context);
        preferences = context.getSharedPreferences("smartledger_setup", Context.MODE_PRIVATE);
        SeedData.ensureLedgerCreated(db);
        if (db.expenseDao().count() > 0) {
            preferences.edit().putBoolean("setupComplete", true).apply();
        }
    }

    public boolean isSetupComplete() {
        return preferences.getBoolean("setupComplete", false);
    }

    public void setupWithDefaultCategories() {
        SeedData.ensureLedgerCreated(db);
        SeedData.ensureDefaultCategories(db);
        preferences.edit()
                .putBoolean("setupComplete", true)
                .putString("categoryMode", "DEFAULT")
                .apply();
    }

    public void setupWithCustomCategories() {
        SeedData.ensureLedgerCreated(db);
        if (db.expenseDao().count() == 0 && db.categoryRuleDao().count() == 0) {
            db.categoryDao().deleteAll();
        }
        preferences.edit()
                .putBoolean("setupComplete", true)
                .putString("categoryMode", "CUSTOM")
                .apply();
    }

    public List<ExpenseRecord> getExpenses() {
        return db.expenseDao().getAll();
    }

    public ExpenseRecord getExpense(long id) {
        return db.expenseDao().getById(id);
    }

    public List<ExpenseRecord> getExpensesBetween(long startMillis, long endMillis) {
        return db.expenseDao().getBetween(startMillis, endMillis);
    }

    public long saveExpense(
            Long id,
            long amountCents,
            String merchantName,
            long paidAtMillis,
            String paymentMethod,
            long ledgerBookId,
            Long selectedCategoryId,
            String note
    ) {
        long now = System.currentTimeMillis();
        Long finalCategoryId = selectedCategoryId;
        String status = ExpenseStatus.CONFIRMED;

        if (finalCategoryId == null) {
            CategoryRule rule = classificationService.findMatchingRule(
                    db.categoryRuleDao().getEnabledForLedger(ledgerBookId),
                    merchantName,
                    note
            );
            if (rule != null) {
                finalCategoryId = rule.categoryId;
            }
        }

        if (finalCategoryId == null) {
            status = ExpenseStatus.PENDING_CATEGORY;
        }

        ExpenseRecord expense = id == null ? new ExpenseRecord() : db.expenseDao().getById(id);
        if (expense == null) {
            expense = new ExpenseRecord();
        }

        expense.amountCents = amountCents;
        expense.merchantName = clean(merchantName);
        expense.paidAtMillis = paidAtMillis;
        expense.paymentMethod = clean(paymentMethod);
        expense.ledgerBookId = ledgerBookId;
        expense.categoryId = finalCategoryId;
        expense.note = clean(note);
        expense.sourceType = SourceType.MANUAL;
        expense.status = status;
        expense.updatedAtMillis = now;

        if (id == null || expense.id == 0) {
            expense.createdAtMillis = now;
            return db.expenseDao().insert(expense);
        }

        db.expenseDao().update(expense);
        return expense.id;
    }

    public void deleteExpense(long id) {
        ExpenseRecord expense = db.expenseDao().getById(id);
        if (expense != null) {
            db.expenseDao().delete(expense);
        }
    }

    public List<LedgerBook> getLedgerBooks() {
        return db.ledgerBookDao().getAll();
    }

    public LedgerBook getLedgerBook(long id) {
        return db.ledgerBookDao().getById(id);
    }

    public long addLedgerBook(String name) {
        LedgerBook ledgerBook = new LedgerBook();
        ledgerBook.name = clean(name);
        ledgerBook.isDefault = false;
        ledgerBook.createdAtMillis = System.currentTimeMillis();
        return db.ledgerBookDao().insert(ledgerBook);
    }

    public boolean deleteLedgerBook(long id) {
        LedgerBook ledgerBook = db.ledgerBookDao().getById(id);
        if (ledgerBook == null || ledgerBook.isDefault) {
            return false;
        }
        if (db.expenseDao().countByLedger(id) > 0 || db.categoryRuleDao().countByLedger(id) > 0) {
            return false;
        }
        db.ledgerBookDao().delete(ledgerBook);
        return true;
    }

    public List<CategoryEntity> getCategories() {
        return db.categoryDao().getAll();
    }

    public CategoryEntity getCategory(long id) {
        return db.categoryDao().getById(id);
    }

    public long addCategory(Long parentId, String name) {
        CategoryEntity category = new CategoryEntity();
        category.parentId = parentId;
        category.name = clean(name);
        category.level = parentId == null ? 1 : 2;
        category.sortOrder = db.categoryDao().count() + 1;
        return db.categoryDao().insert(category);
    }

    public boolean deleteCategory(long id) {
        CategoryEntity category = db.categoryDao().getById(id);
        if (category == null) {
            return false;
        }
        if (db.expenseDao().countByCategory(id) > 0
                || db.categoryDao().countChildren(id) > 0
                || db.categoryRuleDao().countByCategory(id) > 0) {
            return false;
        }
        db.categoryDao().delete(category);
        return true;
    }

    public List<CategoryRule> getRules() {
        return db.categoryRuleDao().getAll();
    }

    public CategoryRule getRule(long id) {
        return db.categoryRuleDao().getById(id);
    }

    public long addRule(String keyword, String matchType, String matchField, long categoryId, long ledgerBookId) {
        CategoryRule rule = new CategoryRule();
        rule.keyword = clean(keyword);
        rule.matchType = matchType;
        rule.matchField = MatchField.NOTE.equals(matchField) ? MatchField.NOTE : MatchField.MERCHANT;
        rule.categoryId = categoryId;
        rule.ledgerBookId = ledgerBookId;
        rule.enabled = true;
        rule.createdAtMillis = System.currentTimeMillis();
        return db.categoryRuleDao().insert(rule);
    }

    public void updateRule(long id, String keyword, String matchType, String matchField, long categoryId, long ledgerBookId, boolean enabled) {
        CategoryRule rule = db.categoryRuleDao().getById(id);
        if (rule == null) {
            return;
        }
        rule.keyword = clean(keyword);
        rule.matchType = matchType;
        rule.matchField = MatchField.NOTE.equals(matchField) ? MatchField.NOTE : MatchField.MERCHANT;
        rule.categoryId = categoryId;
        rule.ledgerBookId = ledgerBookId;
        rule.enabled = enabled;
        db.categoryRuleDao().update(rule);
    }

    public void toggleRule(long id) {
        CategoryRule rule = db.categoryRuleDao().getById(id);
        if (rule != null) {
            rule.enabled = !rule.enabled;
            db.categoryRuleDao().update(rule);
        }
    }

    public void deleteRule(long id) {
        CategoryRule rule = db.categoryRuleDao().getById(id);
        if (rule != null) {
            db.categoryRuleDao().delete(rule);
        }
    }

    public Map<Long, CategoryEntity> categoryMap() {
        Map<Long, CategoryEntity> map = new HashMap<>();
        for (CategoryEntity category : getCategories()) {
            map.put(category.id, category);
        }
        return map;
    }

    public Map<Long, LedgerBook> ledgerBookMap() {
        Map<Long, LedgerBook> map = new HashMap<>();
        for (LedgerBook ledgerBook : getLedgerBooks()) {
            map.put(ledgerBook.id, ledgerBook);
        }
        return map;
    }

    public String categoryName(Long categoryId) {
        if (categoryId == null) {
            return "待分类";
        }
        CategoryEntity category = db.categoryDao().getById(categoryId);
        if (category == null) {
            return "分类已删除";
        }
        if (category.parentId == null) {
            return category.name;
        }
        CategoryEntity parent = db.categoryDao().getById(category.parentId);
        return parent == null ? category.name : parent.name + " / " + category.name;
    }

    public String ledgerBookName(long ledgerBookId) {
        LedgerBook ledgerBook = db.ledgerBookDao().getById(ledgerBookId);
        return ledgerBook == null ? "未知账本" : ledgerBook.name;
    }

    public String defaultMatchTypeLabel(String matchType) {
        return MatchType.EQUALS.equals(matchType) ? "完全相等" : "包含关键词";
    }

    public String matchFieldLabel(String matchField) {
        return MatchField.NOTE.equals(matchField) ? "备注" : "商户";
    }

    private String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
