package com.smartledger.app.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface LedgerBookDao {
    @Insert
    long insert(LedgerBook ledgerBook);

    @Update
    void update(LedgerBook ledgerBook);

    @Delete
    void delete(LedgerBook ledgerBook);

    @Query("SELECT * FROM ledger_books ORDER BY isDefault DESC, id ASC")
    List<LedgerBook> getAll();

    @Query("SELECT * FROM ledger_books WHERE id = :id LIMIT 1")
    LedgerBook getById(long id);

    @Query("SELECT COUNT(*) FROM ledger_books")
    int count();
}
