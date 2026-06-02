package com.smartledger.app.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.migration.Migration;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(
        entities = {
                ExpenseRecord.class,
                LedgerBook.class,
                CategoryEntity.class,
                CategoryRule.class
        },
        version = 2,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase instance;

    public abstract ExpenseDao expenseDao();

    public abstract LedgerBookDao ledgerBookDao();

    public abstract CategoryDao categoryDao();

    public abstract CategoryRuleDao categoryRuleDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "smartledger.db"
                            )
                            .addMigrations(MIGRATION_1_2)
                            .allowMainThreadQueries()
                            .build();
                }
            }
        }
        return instance;
    }

    private static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE category_rules ADD COLUMN matchField TEXT NOT NULL DEFAULT 'MERCHANT'");
        }
    };
}
