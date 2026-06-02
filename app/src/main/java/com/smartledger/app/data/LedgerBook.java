package com.smartledger.app.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "ledger_books")
public class LedgerBook {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String name;
    public boolean isDefault;
    public long createdAtMillis;
}
