package com.smartledger.app.data;

public final class SeedData {
    private SeedData() {
    }

    public static void ensureLedgerCreated(AppDatabase db) {
        if (db.ledgerBookDao().count() == 0) {
            LedgerBook ledgerBook = new LedgerBook();
            ledgerBook.name = "生活账本";
            ledgerBook.isDefault = true;
            ledgerBook.createdAtMillis = System.currentTimeMillis();
            db.ledgerBookDao().insert(ledgerBook);
        }
    }

    public static void ensureDefaultCategories(AppDatabase db) {
        if (db.categoryDao().count() == 0) {
            createDefaultCategories(db);
        }
    }

    private static void createDefaultCategories(AppDatabase db) {
        long food = addTop(db, "餐饮", 1);
        addChild(db, food, "早餐", 1);
        addChild(db, food, "午餐", 2);
        addChild(db, food, "晚餐", 3);
        addChild(db, food, "外卖", 4);
        addChild(db, food, "咖啡", 5);

        long traffic = addTop(db, "交通", 2);
        addChild(db, traffic, "公交地铁", 1);
        addChild(db, traffic, "打车", 2);
        addChild(db, traffic, "火车机票", 3);

        long living = addTop(db, "居住", 3);
        addChild(db, living, "房租", 1);
        addChild(db, living, "水电", 2);
        addChild(db, living, "物业", 3);

        long fun = addTop(db, "娱乐", 4);
        addChild(db, fun, "电影", 1);
        addChild(db, fun, "游戏", 2);
        addChild(db, fun, "聚会", 3);

        long study = addTop(db, "学习", 5);
        addChild(db, study, "书籍", 1);
        addChild(db, study, "课程", 2);
    }

    private static long addTop(AppDatabase db, String name, int sortOrder) {
        CategoryEntity category = new CategoryEntity();
        category.name = name;
        category.level = 1;
        category.sortOrder = sortOrder;
        return db.categoryDao().insert(category);
    }

    private static void addChild(AppDatabase db, long parentId, String name, int sortOrder) {
        CategoryEntity category = new CategoryEntity();
        category.parentId = parentId;
        category.name = name;
        category.level = 2;
        category.sortOrder = sortOrder;
        db.categoryDao().insert(category);
    }
}
