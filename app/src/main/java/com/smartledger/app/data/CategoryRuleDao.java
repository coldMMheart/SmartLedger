package com.smartledger.app.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface CategoryRuleDao {
    @Insert
    long insert(CategoryRule rule);

    @Update
    void update(CategoryRule rule);

    @Delete
    void delete(CategoryRule rule);

    @Query("SELECT * FROM category_rules ORDER BY enabled DESC, id DESC")
    List<CategoryRule> getAll();

    @Query("SELECT * FROM category_rules WHERE ledgerBookId = :ledgerBookId AND enabled = 1 ORDER BY matchType ASC, id ASC")
    List<CategoryRule> getEnabledForLedger(long ledgerBookId);

    @Query("SELECT * FROM category_rules WHERE id = :id LIMIT 1")
    CategoryRule getById(long id);

    @Query("SELECT COUNT(*) FROM category_rules WHERE categoryId = :categoryId")
    int countByCategory(long categoryId);

    @Query("SELECT COUNT(*) FROM category_rules WHERE ledgerBookId = :ledgerBookId")
    int countByLedger(long ledgerBookId);

    @Query("SELECT COUNT(*) FROM category_rules")
    int count();
}
