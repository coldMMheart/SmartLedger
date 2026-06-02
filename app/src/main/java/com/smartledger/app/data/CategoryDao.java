package com.smartledger.app.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface CategoryDao {
    @Insert
    long insert(CategoryEntity category);

    @Update
    void update(CategoryEntity category);

    @Delete
    void delete(CategoryEntity category);

    @Query("SELECT * FROM categories ORDER BY level ASC, sortOrder ASC, id ASC")
    List<CategoryEntity> getAll();

    @Query("SELECT * FROM categories WHERE id = :id LIMIT 1")
    CategoryEntity getById(long id);

    @Query("SELECT * FROM categories WHERE parentId IS NULL ORDER BY sortOrder ASC, id ASC")
    List<CategoryEntity> getTopLevel();

    @Query("SELECT COUNT(*) FROM categories")
    int count();

    @Query("SELECT COUNT(*) FROM categories WHERE parentId = :parentId")
    int countChildren(long parentId);

    @Query("DELETE FROM categories")
    void deleteAll();
}
