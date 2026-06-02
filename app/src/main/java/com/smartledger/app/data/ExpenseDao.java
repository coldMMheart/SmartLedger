package com.smartledger.app.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ExpenseDao {
    @Insert
    long insert(ExpenseRecord expense);

    @Update
    void update(ExpenseRecord expense);

    @Delete
    void delete(ExpenseRecord expense);

    @Query("SELECT * FROM expense_records ORDER BY paidAtMillis DESC, id DESC")
    List<ExpenseRecord> getAll();

    @Query("SELECT * FROM expense_records WHERE id = :id LIMIT 1")
    ExpenseRecord getById(long id);

    @Query("SELECT * FROM expense_records WHERE paidAtMillis >= :startMillis AND paidAtMillis < :endMillis ORDER BY paidAtMillis DESC")
    List<ExpenseRecord> getBetween(long startMillis, long endMillis);

    @Query("SELECT COUNT(*) FROM expense_records WHERE categoryId = :categoryId")
    int countByCategory(long categoryId);

    @Query("SELECT COUNT(*) FROM expense_records WHERE ledgerBookId = :ledgerBookId")
    int countByLedger(long ledgerBookId);

    @Query("SELECT COUNT(*) FROM expense_records")
    int count();
}
