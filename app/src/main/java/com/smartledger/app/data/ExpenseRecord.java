package com.smartledger.app.data;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "expense_records",
        indices = {
                @Index("ledgerBookId"),
                @Index("categoryId"),
                @Index("paidAtMillis"),
                @Index("status")
        }
)
public class ExpenseRecord {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public long amountCents;
    public String merchantName;
    public long paidAtMillis;
    public String paymentMethod;
    public long ledgerBookId;
    public Long categoryId;
    public String note;
    public String sourceType;
    public String status;
    public long createdAtMillis;
    public long updatedAtMillis;
}
