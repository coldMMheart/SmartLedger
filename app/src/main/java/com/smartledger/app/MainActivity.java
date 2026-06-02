package com.smartledger.app;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.smartledger.app.data.CategoryEntity;
import com.smartledger.app.data.CategoryRule;
import com.smartledger.app.data.ExpenseRecord;
import com.smartledger.app.data.ExpenseStatus;
import com.smartledger.app.data.LedgerBook;
import com.smartledger.app.data.MatchField;
import com.smartledger.app.data.MatchType;
import com.smartledger.app.databinding.ActivityMainBinding;
import com.smartledger.app.repository.SmartLedgerRepository;
import com.smartledger.app.ui.StackedBarChartView;
import com.smartledger.app.util.DateUtils;
import com.smartledger.app.util.MoneyUtils;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class MainActivity extends Activity {
    private final int[] categoryColors = {
            0xFFFF7A3D, 0xFF2EBD85, 0xFF4C8BF5, 0xFFFFB13B,
            0xFF8AD66D, 0xFFE85D75, 0xFF7C6BEA, 0xFF23A6D5
    };

    private ActivityMainBinding binding;
    private SmartLedgerRepository repository;
    private final Set<Long> expandedCategoryIds = new HashSet<>();
    private final Set<Long> expandedRuleCategoryIds = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new SmartLedgerRepository(this);

        binding.expensesButton.setOnClickListener(v -> guardedRender(this::renderExpenseList));
        binding.addExpenseButton.setOnClickListener(v -> guardedRender(() -> renderExpenseForm(null)));
        binding.categoriesButton.setOnClickListener(v -> guardedRender(this::renderCategories));
        binding.rulesButton.setOnClickListener(v -> guardedRender(this::renderRules));
        binding.statsButton.setOnClickListener(v -> guardedRender(this::renderStats));

        if (repository.isSetupComplete()) {
            renderExpenseList();
        } else {
            renderOnboarding();
        }
    }

    private void guardedRender(Runnable renderAction) {
        if (!repository.isSetupComplete()) {
            renderOnboarding();
            toast("请先选择分类初始化方式");
            return;
        }
        renderAction.run();
    }

    private void renderOnboarding() {
        resetContent("初始化分类");
        addText("第一次使用前，先选择分类的创建方式。", 18, true);
        addText("如果你还不熟悉记账分类，建议先使用默认分类；以后仍然可以新增、删除和调整。", 15, false);

        LinearLayout defaults = card();
        defaults.addView(text("使用默认分类", 18, true));
        defaults.addView(text("系统会创建餐饮、交通、居住、娱乐、学习等一级分类，并配好常见二级分类。", 14, false));
        Button useDefaults = button("使用默认分类开始");
        useDefaults.setOnClickListener(v -> {
            repository.setupWithDefaultCategories();
            toast("已创建默认分类");
            renderExpenseList();
        });
        defaults.addView(useDefaults);
        binding.contentContainer.addView(defaults);

        LinearLayout custom = card();
        custom.addView(text("从空分类开始", 18, true));
        custom.addView(text("只创建默认账本，不创建消费分类。适合你已经想好自己的分类体系。", 14, false));
        Button useCustom = button("我要自己建立分类");
        useCustom.setOnClickListener(v -> {
            repository.setupWithCustomCategories();
            toast("已进入自定义分类模式");
            renderCategories();
        });
        custom.addView(useCustom);
        binding.contentContainer.addView(custom);
    }

    private void renderExpenseList() {
        resetContent("账单列表");
        List<ExpenseRecord> expenses = repository.getExpenses();

        if (expenses.isEmpty()) {
            addText("还没有账单。点击顶部“新增”开始记录第一笔支出。", 16, false);
            return;
        }

        for (ExpenseRecord expense : expenses) {
            LinearLayout card = card();
            card.addView(text(MoneyUtils.centsToYuan(expense.amountCents) + "  " + emptyAsUnknown(expense.merchantName), 18, true));
            card.addView(text("时间：" + DateUtils.format(expense.paidAtMillis), 14, false));
            card.addView(text("账本：" + repository.ledgerBookName(expense.ledgerBookId), 14, false));
            card.addView(text("分类：" + repository.categoryName(expense.categoryId), 14, false));
            card.addView(text("付款方式：" + emptyAsUnknown(expense.paymentMethod), 14, false));
            if (!expense.note.isEmpty()) {
                card.addView(text("备注：" + expense.note, 14, false));
            }
            if (ExpenseStatus.PENDING_CATEGORY.equals(expense.status)) {
                TextView pending = text("状态：待分类，请编辑账单确认分类", 14, true);
                pending.setTextColor(0xFFC47A2C);
                card.addView(pending);
            }

            LinearLayout actions = horizontal();
            Button edit = button("编辑");
            edit.setOnClickListener(v -> renderExpenseForm(expense));
            Button delete = button("删除");
            delete.setOnClickListener(v -> {
                repository.deleteExpense(expense.id);
                toast("已删除账单");
                renderExpenseList();
            });
            actions.addView(edit);
            actions.addView(delete);
            card.addView(actions);
            binding.contentContainer.addView(card);
        }
    }

    private void renderExpenseForm(ExpenseRecord editing) {
        boolean isEdit = editing != null;
        resetContent(isEdit ? "编辑账单" : "新增账单");

        EditText amountInput = input("金额，例如 25.50");
        amountInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        amountInput.setText(isEdit ? MoneyUtils.centsToPlainYuan(editing.amountCents) : "");

        EditText merchantInput = input("商家名称，例如 美团");
        merchantInput.setText(isEdit ? editing.merchantName : "");

        EditText paidAtInput = input("付款时间，格式 yyyy-MM-dd HH:mm");
        paidAtInput.setText(isEdit ? DateUtils.format(editing.paidAtMillis) : DateUtils.format(System.currentTimeMillis()));

        Spinner paymentSpinner = spinner(new String[]{"支付宝", "微信", "银行卡", "现金", "其他"});
        if (isEdit) {
            selectSpinnerValue(paymentSpinner, editing.paymentMethod);
        }

        List<LedgerBook> ledgers = repository.getLedgerBooks();
        Spinner ledgerSpinner = spinner(namesOfLedgers(ledgers));
        if (isEdit) {
            selectLedger(ledgerSpinner, ledgers, editing.ledgerBookId);
        }

        List<CategoryEntity> categories = repository.getCategories();
        Spinner categorySpinner = spinner(categoryOptions(categories));
        if (isEdit && editing.categoryId != null) {
            selectCategory(categorySpinner, categories, editing.categoryId);
        }

        EditText noteInput = input("备注，例如 电影票、午餐、奶茶");
        noteInput.setText(isEdit ? editing.note : "");

        CheckBox createMerchantRuleCheck = new CheckBox(this);
        createMerchantRuleCheck.setText("保存后把商家作为自动分类规则");
        createMerchantRuleCheck.setTextSize(14);

        CheckBox createNoteRuleCheck = new CheckBox(this);
        createNoteRuleCheck.setText("保存后把备注作为自动分类规则（优先级高于商家）");
        createNoteRuleCheck.setTextSize(14);

        Button save = button(isEdit ? "保存修改" : "保存账单");
        save.setOnClickListener(v -> {
            try {
                long amountCents = MoneyUtils.yuanToCents(amountInput.getText().toString());
                String merchant = merchantInput.getText().toString().trim();
                String note = noteInput.getText().toString().trim();
                if (merchant.isEmpty()) {
                    toast("请填写商家名称");
                    return;
                }
                long paidAtMillis = DateUtils.parse(paidAtInput.getText().toString());
                long ledgerId = ledgers.get(ledgerSpinner.getSelectedItemPosition()).id;
                Long categoryId = selectedCategory(categories, categorySpinner.getSelectedItemPosition());
                String payment = paymentSpinner.getSelectedItem().toString();

                repository.saveExpense(isEdit ? editing.id : null, amountCents, merchant, paidAtMillis, payment, ledgerId, categoryId, note);

                if (categoryId != null && createMerchantRuleCheck.isChecked()) {
                    repository.addRule(merchant, MatchType.CONTAINS, MatchField.MERCHANT, categoryId, ledgerId);
                }
                if (categoryId != null && createNoteRuleCheck.isChecked() && !note.isEmpty()) {
                    repository.addRule(note, MatchType.CONTAINS, MatchField.NOTE, categoryId, ledgerId);
                }

                toast("账单已保存");
                renderExpenseList();
            } catch (NumberFormatException | ArithmeticException e) {
                toast("金额格式不正确");
            } catch (IllegalArgumentException e) {
                toast(e.getMessage());
            } catch (ParseException e) {
                toast("时间格式不正确，请使用 yyyy-MM-dd HH:mm");
            }
        });

        binding.contentContainer.addView(label("金额"));
        binding.contentContainer.addView(amountInput);
        binding.contentContainer.addView(label("商家"));
        binding.contentContainer.addView(merchantInput);
        binding.contentContainer.addView(label("付款时间"));
        binding.contentContainer.addView(paidAtInput);
        binding.contentContainer.addView(label("付款方式"));
        binding.contentContainer.addView(paymentSpinner);
        binding.contentContainer.addView(label("账本"));
        binding.contentContainer.addView(ledgerSpinner);
        binding.contentContainer.addView(label("分类"));
        binding.contentContainer.addView(categorySpinner);
        binding.contentContainer.addView(label("备注"));
        binding.contentContainer.addView(noteInput);
        binding.contentContainer.addView(createMerchantRuleCheck);
        binding.contentContainer.addView(createNoteRuleCheck);
        binding.contentContainer.addView(save);
    }

    private void renderCategories() {
        resetContent("分类与账本管理");
        renderLedgerBookManagement();

        addText("分类平时只显示一级分类，点击“展开”后再看二级分类。这样分类多了以后不会乱。", 14, false);

        List<CategoryEntity> categories = repository.getCategories();
        Spinner parentSpinner = spinner(parentCategoryOptions(categories));
        EditText nameInput = input("分类名称，例如 咖啡");
        Button add = button("新增分类");
        add.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            if (name.isEmpty()) {
                toast("请填写分类名称");
                return;
            }
            Long parentId = selectedParentCategory(categories, parentSpinner.getSelectedItemPosition());
            repository.addCategory(parentId, name);
            toast("分类已新增");
            renderCategories();
        });

        binding.contentContainer.addView(label("父分类"));
        binding.contentContainer.addView(parentSpinner);
        binding.contentContainer.addView(label("新分类名称"));
        binding.contentContainer.addView(nameInput);
        binding.contentContainer.addView(add);

        addText("现有分类", 18, true);
        renderExpandableCategories(categories);
    }

    private void renderExpandableCategories(List<CategoryEntity> categories) {
        Map<Long, List<CategoryEntity>> children = new HashMap<>();
        List<CategoryEntity> parents = new ArrayList<>();
        for (CategoryEntity category : categories) {
            if (category.parentId == null) {
                parents.add(category);
            } else {
                List<CategoryEntity> list = children.get(category.parentId);
                if (list == null) {
                    list = new ArrayList<>();
                    children.put(category.parentId, list);
                }
                list.add(category);
            }
        }

        if (parents.isEmpty()) {
            addText("还没有分类。你可以先新增一级分类，再新增二级分类。", 14, false);
            return;
        }

        for (CategoryEntity parent : parents) {
            List<CategoryEntity> childList = children.get(parent.id);
            int childCount = childList == null ? 0 : childList.size();
            boolean expanded = expandedCategoryIds.contains(parent.id);

            LinearLayout parentCard = card();
            LinearLayout titleRow = horizontal();
            titleRow.addView(text(parent.name + "（" + childCount + " 个二级分类）", 16, true));
            Button expandButton = button(expanded ? "收起" : "展开");
            expandButton.setOnClickListener(v -> {
                if (expandedCategoryIds.contains(parent.id)) {
                    expandedCategoryIds.remove(parent.id);
                } else {
                    expandedCategoryIds.add(parent.id);
                }
                renderCategories();
            });
            Button deleteParent = button("删除");
            deleteParent.setOnClickListener(v -> deleteCategory(parent.id));
            titleRow.addView(expandButton);
            titleRow.addView(deleteParent);
            parentCard.addView(titleRow);

            if (expanded && childList != null) {
                for (CategoryEntity child : childList) {
                    LinearLayout childRow = horizontal();
                    TextView childName = text("  - " + child.name, 15, false);
                    Button deleteChild = button("删除");
                    deleteChild.setOnClickListener(v -> deleteCategory(child.id));
                    childRow.addView(childName);
                    childRow.addView(deleteChild);
                    parentCard.addView(childRow);
                }
            }
            binding.contentContainer.addView(parentCard);
        }
    }

    private void deleteCategory(long categoryId) {
        if (repository.deleteCategory(categoryId)) {
            toast("分类已删除");
        } else {
            toast("该分类有子分类、规则或账单引用，不能删除");
        }
        renderCategories();
    }

    private void renderLedgerBookManagement() {
        addText("账本管理", 18, true);
        EditText ledgerInput = input("账本名称，例如 旅行账本");
        Button addLedger = button("新增账本");
        addLedger.setOnClickListener(v -> {
            String name = ledgerInput.getText().toString().trim();
            if (name.isEmpty()) {
                toast("请填写账本名称");
                return;
            }
            repository.addLedgerBook(name);
            toast("账本已新增");
            renderCategories();
        });
        binding.contentContainer.addView(label("新账本名称"));
        binding.contentContainer.addView(ledgerInput);
        binding.contentContainer.addView(addLedger);

        for (LedgerBook ledgerBook : repository.getLedgerBooks()) {
            LinearLayout row = card();
            row.addView(text(ledgerBook.name + (ledgerBook.isDefault ? "（默认）" : ""), 16, true));
            Button delete = button("删除账本");
            delete.setEnabled(!ledgerBook.isDefault);
            delete.setOnClickListener(v -> {
                if (repository.deleteLedgerBook(ledgerBook.id)) {
                    toast("账本已删除");
                } else {
                    toast("默认账本、有账单或规则引用的账本不能删除");
                }
                renderCategories();
            });
            row.addView(delete);
            binding.contentContainer.addView(row);
        }

        addText("分类管理", 18, true);
    }

    private void renderRules() {
        resetContent("自动分类规则");
        addText("新增账单时会先匹配备注规则；备注没有命中时，再匹配商户规则。", 14, false);

        List<CategoryEntity> categories = repository.getCategories();
        List<LedgerBook> ledgers = repository.getLedgerBooks();
        List<CategoryRule> rules = repository.getRules();

        Button addRule = button("新增规则");
        addRule.setOnClickListener(v -> renderRuleForm(null));
        binding.contentContainer.addView(addRule);

        addText("现有规则", 18, true);
        if (categories.isEmpty()) {
            addText("还没有分类。请先到“分类”页面建立分类，再新增规则。", 14, false);
            return;
        }
        if (rules.isEmpty()) {
            addText("还没有自动分类规则。点击“新增规则”开始创建。", 14, false);
            return;
        }

        renderRuleTree(categories, rules);
    }

    private void renderRuleForm(CategoryRule editing) {
        boolean isEdit = editing != null;
        resetContent(isEdit ? "编辑规则" : "新增规则");

        List<CategoryEntity> categories = repository.getCategories();
        List<LedgerBook> ledgers = repository.getLedgerBooks();

        Spinner fieldSpinner = spinner(new String[]{"备注", "商户"});
        Spinner matchTypeSpinner = spinner(new String[]{"包含关键词", "完全相等"});
        EditText keywordInput = input("关键词，例如 电影、午餐、滴滴");
        Spinner categorySpinner = spinner(categoryOptions(categories));
        Spinner ledgerSpinner = spinner(namesOfLedgers(ledgers));
        CheckBox enabledCheck = new CheckBox(this);
        enabledCheck.setText("启用规则");
        enabledCheck.setTextSize(14);
        enabledCheck.setChecked(true);

        if (isEdit) {
            keywordInput.setText(editing.keyword);
            fieldSpinner.setSelection(MatchField.NOTE.equals(editing.matchField) ? 0 : 1);
            matchTypeSpinner.setSelection(MatchType.CONTAINS.equals(editing.matchType) ? 0 : 1);
            selectCategory(categorySpinner, categories, editing.categoryId);
            selectLedger(ledgerSpinner, ledgers, editing.ledgerBookId);
            enabledCheck.setChecked(editing.enabled);
        }

        Button save = button(isEdit ? "保存修改" : "保存规则");
        save.setOnClickListener(v -> {
            String keyword = keywordInput.getText().toString().trim();
            Long categoryId = selectedCategory(categories, categorySpinner.getSelectedItemPosition());
            if (keyword.isEmpty()) {
                toast("请填写关键词");
                return;
            }
            if (categoryId == null) {
                toast("请选择目标分类");
                return;
            }

            String matchField = fieldSpinner.getSelectedItemPosition() == 0 ? MatchField.NOTE : MatchField.MERCHANT;
            String matchType = matchTypeSpinner.getSelectedItemPosition() == 0 ? MatchType.CONTAINS : MatchType.EQUALS;
            long ledgerId = ledgers.get(ledgerSpinner.getSelectedItemPosition()).id;

            if (isEdit) {
                repository.updateRule(editing.id, keyword, matchType, matchField, categoryId, ledgerId, enabledCheck.isChecked());
                toast("规则已更新");
            } else {
                repository.addRule(keyword, matchType, matchField, categoryId, ledgerId);
                toast("规则已新增");
            }
            renderRules();
        });

        Button delete = button("删除规则");
        delete.setEnabled(isEdit);
        delete.setOnClickListener(v -> {
            repository.deleteRule(editing.id);
            toast("规则已删除");
            renderRules();
        });

        Button back = button("返回规则列表");
        back.setOnClickListener(v -> renderRules());

        binding.contentContainer.addView(label("匹配内容"));
        binding.contentContainer.addView(fieldSpinner);
        binding.contentContainer.addView(label("关键词"));
        binding.contentContainer.addView(keywordInput);
        binding.contentContainer.addView(label("匹配方式"));
        binding.contentContainer.addView(matchTypeSpinner);
        binding.contentContainer.addView(label("目标分类"));
        binding.contentContainer.addView(categorySpinner);
        binding.contentContainer.addView(label("适用账本"));
        binding.contentContainer.addView(ledgerSpinner);
        binding.contentContainer.addView(enabledCheck);
        binding.contentContainer.addView(save);
        if (isEdit) {
            binding.contentContainer.addView(delete);
        }
        binding.contentContainer.addView(back);
    }

    private void renderRuleTree(List<CategoryEntity> categories, List<CategoryRule> rules) {
        Map<Long, List<CategoryEntity>> children = new HashMap<>();
        List<CategoryEntity> parents = new ArrayList<>();
        for (CategoryEntity category : categories) {
            if (category.parentId == null) {
                parents.add(category);
            } else {
                List<CategoryEntity> list = children.get(category.parentId);
                if (list == null) {
                    list = new ArrayList<>();
                    children.put(category.parentId, list);
                }
                list.add(category);
            }
        }

        for (CategoryEntity parent : parents) {
            List<CategoryRule> parentRules = rulesForCategory(rules, parent.id);
            List<CategoryEntity> childList = children.get(parent.id);
            int totalRules = parentRules.size() + childRuleCount(rules, childList);
            boolean parentExpanded = expandedRuleCategoryIds.contains(parent.id);

            LinearLayout parentCard = card();
            LinearLayout parentRow = horizontal();
            parentRow.addView(text(parent.name + "（" + totalRules + " 条规则）", 16, true));
            Button expand = button(parentExpanded ? "收起" : "展开");
            expand.setOnClickListener(v -> toggleRuleCategory(parent.id));
            parentRow.addView(expand);
            parentCard.addView(parentRow);

            if (parentExpanded) {
                renderRuleRows(parentCard, parentRules);
                if (childList != null) {
                    for (CategoryEntity child : childList) {
                        List<CategoryRule> childRules = rulesForCategory(rules, child.id);
                        boolean childExpanded = expandedRuleCategoryIds.contains(child.id);
                        LinearLayout childRow = horizontal();
                        childRow.addView(text("  " + child.name + "（" + childRules.size() + " 条规则）", 15, true));
                        Button childExpand = button(childExpanded ? "收起" : "展开");
                        childExpand.setOnClickListener(v -> toggleRuleCategory(child.id));
                        childRow.addView(childExpand);
                        parentCard.addView(childRow);

                        if (childExpanded) {
                            renderRuleRows(parentCard, childRules);
                        }
                    }
                }
            }

            binding.contentContainer.addView(parentCard);
        }
    }

    private void renderRuleRows(LinearLayout container, List<CategoryRule> rules) {
        for (CategoryRule rule : rules) {
            LinearLayout row = horizontal();
            String status = rule.enabled ? "" : "停用 ";
            row.addView(text("    " + status + repository.matchFieldLabel(rule.matchField)
                    + " / " + repository.defaultMatchTypeLabel(rule.matchType)
                    + "：" + rule.keyword, 14, false));
            Button edit = button("修改");
            edit.setOnClickListener(v -> renderRuleForm(rule));
            row.addView(edit);
            container.addView(row);
        }
    }

    private void toggleRuleCategory(long categoryId) {
        if (expandedRuleCategoryIds.contains(categoryId)) {
            expandedRuleCategoryIds.remove(categoryId);
        } else {
            expandedRuleCategoryIds.add(categoryId);
        }
        renderRules();
    }

    private List<CategoryRule> rulesForCategory(List<CategoryRule> rules, long categoryId) {
        List<CategoryRule> result = new ArrayList<>();
        for (CategoryRule rule : rules) {
            if (rule.categoryId == categoryId) {
                result.add(rule);
            }
        }
        return result;
    }

    private int childRuleCount(List<CategoryRule> rules, List<CategoryEntity> children) {
        if (children == null) {
            return 0;
        }
        int count = 0;
        for (CategoryEntity child : children) {
            count += rulesForCategory(rules, child.id).size();
        }
        return count;
    }

    private void renderStats() {
        resetContent("消费统计");

        List<LedgerBook> ledgers = repository.getLedgerBooks();
        List<CategoryEntity> categories = repository.getCategories();
        Spinner ledgerSpinner = spinner(namesOfLedgers(ledgers));
        Spinner categorySpinner = spinner(categoryOptionsWithAll(categories));
        Spinner periodSpinner = spinner(new String[]{"日", "周", "年"});
        periodSpinner.setSelection(1);
        Button refresh = button("查看统计");
        refresh.setOnClickListener(v -> renderStatsResult(
                ledgers.get(ledgerSpinner.getSelectedItemPosition()).id,
                selectedCategoryForStats(categories, categorySpinner.getSelectedItemPosition()),
                periodSpinner.getSelectedItem().toString()
        ));

        binding.contentContainer.addView(label("先选择账本"));
        binding.contentContainer.addView(ledgerSpinner);
        binding.contentContainer.addView(label("再选择分类"));
        binding.contentContainer.addView(categorySpinner);
        binding.contentContainer.addView(label("查看周期"));
        binding.contentContainer.addView(periodSpinner);
        binding.contentContainer.addView(refresh);

        renderStatsResult(ledgers.get(0).id, null, "周");
    }

    private void renderStatsResult(long ledgerId, Long categoryId, String period) {
        while (binding.contentContainer.getChildCount() > 7) {
            binding.contentContainer.removeViewAt(7);
        }

        long now = System.currentTimeMillis();
        long start;
        long end;
        List<String> labels = new ArrayList<>();

        if ("日".equals(period)) {
            start = startOfDay(now);
            end = DateUtils.addDays(start, 1);
            labels.add("上午");
            labels.add("下午");
            labels.add("晚上");
        } else if ("年".equals(period)) {
            start = DateUtils.startOfYear(now);
            end = DateUtils.addYears(start, 1);
            for (int i = 1; i <= 12; i++) {
                labels.add(i + "月");
            }
        } else {
            start = DateUtils.startOfWeek(now);
            end = DateUtils.addDays(start, 7);
            labels.add("周一");
            labels.add("周二");
            labels.add("周三");
            labels.add("周四");
            labels.add("周五");
            labels.add("周六");
            labels.add("周日");
        }

        List<ExpenseRecord> filtered = filterExpenses(repository.getExpensesBetween(start, end), ledgerId, categoryId);
        List<String> topCategories = topCategoryNames();
        long[][] bucketValues = buildBucketValues(filtered, period, topCategories);
        Map<String, Long> categoryTotals = buildCategoryTotals(filtered);
        long total = sum(filtered);

        addText(period + "统计总支出：" + MoneyUtils.centsToYuan(total), 20, true);
        addText("柱状图中不同颜色表示不同分类。", 13, false);

        StackedBarChartView chart = new StackedBarChartView(this);
        chart.setData(labels, topCategories, bucketValues, colorsFor(topCategories.size()));
        LinearLayout.LayoutParams chartParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(260)
        );
        chartParams.setMargins(0, dp(8), 0, dp(12));
        binding.contentContainer.addView(chart, chartParams);

        addText("分类报表", 18, true);
        renderCategoryReport(categoryTotals, total);
    }

    private List<ExpenseRecord> filterExpenses(List<ExpenseRecord> expenses, long ledgerId, Long categoryId) {
        List<ExpenseRecord> filtered = new ArrayList<>();
        for (ExpenseRecord expense : expenses) {
            if (expense.ledgerBookId != ledgerId) {
                continue;
            }
            if (categoryId != null && (expense.categoryId == null || !categoryId.equals(expense.categoryId))) {
                continue;
            }
            filtered.add(expense);
        }
        return filtered;
    }

    private long[][] buildBucketValues(List<ExpenseRecord> expenses, String period, List<String> categoryNames) {
        int bucketCount = "日".equals(period) ? 3 : ("年".equals(period) ? 12 : 7);
        long[][] values = new long[bucketCount][categoryNames.size()];
        for (ExpenseRecord expense : expenses) {
            int bucket = bucketIndex(expense.paidAtMillis, period);
            int categoryIndex = categoryNames.indexOf(repository.categoryName(expense.categoryId));
            if (bucket >= 0 && bucket < bucketCount && categoryIndex >= 0) {
                values[bucket][categoryIndex] += expense.amountCents;
            }
        }
        return values;
    }

    private int bucketIndex(long millis, String period) {
        Calendar calendar = Calendar.getInstance(Locale.CHINA);
        calendar.setTimeInMillis(millis);
        if ("日".equals(period)) {
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            if (hour < 12) {
                return 0;
            }
            if (hour < 18) {
                return 1;
            }
            return 2;
        }
        if ("年".equals(period)) {
            return calendar.get(Calendar.MONTH);
        }
        int day = calendar.get(Calendar.DAY_OF_WEEK);
        return day == Calendar.SUNDAY ? 6 : day - Calendar.MONDAY;
    }

    private Map<String, Long> buildCategoryTotals(List<ExpenseRecord> expenses) {
        Map<String, Long> totals = new LinkedHashMap<>();
        for (ExpenseRecord expense : expenses) {
            String categoryName = repository.categoryName(expense.categoryId);
            Long current = totals.get(categoryName);
            totals.put(categoryName, current == null ? expense.amountCents : current + expense.amountCents);
        }
        return totals;
    }

    private void renderCategoryReport(Map<String, Long> totals, long total) {
        if (totals.isEmpty()) {
            addText("暂无数据", 14, false);
            return;
        }
        int index = 0;
        for (Map.Entry<String, Long> entry : totals.entrySet()) {
            long value = entry.getValue();
            int percent = total == 0 ? 0 : (int) Math.round(value * 100.0 / total);
            LinearLayout card = card();
            TextView title = text(entry.getKey() + "  " + percent + "%  " + MoneyUtils.centsToYuan(value), 16, true);
            title.setTextColor(categoryColors[index % categoryColors.length]);
            card.addView(title);
            ProgressBar progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            progressBar.setMax(100);
            progressBar.setProgress(percent);
            card.addView(progressBar);
            binding.contentContainer.addView(card);
            index++;
        }
    }

    private List<String> topCategoryNames() {
        List<String> names = new ArrayList<>();
        for (CategoryEntity category : repository.getCategories()) {
            if (category.parentId == null) {
                names.add(category.name);
            }
        }
        names.add("待分类");
        return names;
    }

    private int[] colorsFor(int count) {
        int[] colors = new int[count];
        for (int i = 0; i < count; i++) {
            colors[i] = categoryColors[i % categoryColors.length];
        }
        return colors;
    }

    private long sum(List<ExpenseRecord> expenses) {
        long total = 0;
        for (ExpenseRecord expense : expenses) {
            total += expense.amountCents;
        }
        return total;
    }

    private long startOfDay(long millis) {
        Calendar calendar = Calendar.getInstance(Locale.CHINA);
        calendar.setTimeInMillis(millis);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    private void resetContent(String title) {
        binding.titleText.setText(title);
        binding.contentContainer.removeAllViews();
    }

    private TextView label(String text) {
        TextView view = text(text, 14, true);
        view.setPadding(0, dp(10), 0, dp(4));
        return view;
    }

    private void addText(String value, int sizeSp, boolean bold) {
        binding.contentContainer.addView(text(value, sizeSp, bold));
    }

    private TextView text(String value, int sizeSp, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(sizeSp);
        view.setTextColor(0xFF20242A);
        view.setPadding(0, dp(3), 0, dp(3));
        if (bold) {
            view.setTypeface(view.getTypeface(), android.graphics.Typeface.BOLD);
        }
        return view;
    }

    private EditText input(String hint) {
        EditText editText = new EditText(this);
        editText.setHint(hint);
        editText.setSingleLine(false);
        editText.setMinLines(1);
        return editText;
    }

    private Button button(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setAllCaps(false);
        return button;
    }

    private Spinner spinner(String[] items) {
        Spinner spinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        return spinner;
    }

    private LinearLayout card() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, dp(10));
        layout.setLayoutParams(params);
        layout.setBackgroundColor(0xFFFFFFFF);
        return layout;
    }

    private LinearLayout horizontal() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        return layout;
    }

    private String[] namesOfLedgers(List<LedgerBook> ledgers) {
        String[] names = new String[ledgers.size()];
        for (int i = 0; i < ledgers.size(); i++) {
            names[i] = ledgers.get(i).name;
        }
        return names;
    }

    private String[] categoryOptions(List<CategoryEntity> categories) {
        List<String> options = new ArrayList<>();
        options.add("自动判断 / 待分类");
        for (CategoryEntity category : categories) {
            options.add(repository.categoryName(category.id));
        }
        return options.toArray(new String[0]);
    }

    private String[] categoryOptionsWithAll(List<CategoryEntity> categories) {
        List<String> options = new ArrayList<>();
        options.add("全部分类");
        for (CategoryEntity category : categories) {
            options.add(repository.categoryName(category.id));
        }
        return options.toArray(new String[0]);
    }

    private String[] parentCategoryOptions(List<CategoryEntity> categories) {
        List<String> options = new ArrayList<>();
        options.add("无父分类，新增一级分类");
        for (CategoryEntity category : categories) {
            if (category.parentId == null) {
                options.add(category.name);
            }
        }
        return options.toArray(new String[0]);
    }

    private Long selectedCategory(List<CategoryEntity> categories, int spinnerPosition) {
        if (spinnerPosition <= 0) {
            return null;
        }
        return categories.get(spinnerPosition - 1).id;
    }

    private Long selectedCategoryForStats(List<CategoryEntity> categories, int spinnerPosition) {
        return selectedCategory(categories, spinnerPosition);
    }

    private Long selectedParentCategory(List<CategoryEntity> categories, int spinnerPosition) {
        if (spinnerPosition <= 0) {
            return null;
        }
        int seen = 0;
        for (CategoryEntity category : categories) {
            if (category.parentId == null) {
                seen++;
                if (seen == spinnerPosition) {
                    return category.id;
                }
            }
        }
        return null;
    }

    private void selectSpinnerValue(Spinner spinner, String value) {
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equals(value)) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    private void selectLedger(Spinner spinner, List<LedgerBook> ledgers, long ledgerBookId) {
        for (int i = 0; i < ledgers.size(); i++) {
            if (ledgers.get(i).id == ledgerBookId) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    private void selectCategory(Spinner spinner, List<CategoryEntity> categories, long categoryId) {
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).id == categoryId) {
                spinner.setSelection(i + 1);
                return;
            }
        }
    }

    private String emptyAsUnknown(String value) {
        return value == null || value.trim().isEmpty() ? "未填写" : value;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
