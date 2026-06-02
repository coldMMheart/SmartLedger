package com.smartledger.app.data;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "category_rules",
        indices = {
                @Index("ledgerBookId"),
                @Index("categoryId")
        }
)
public class CategoryRule {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String matchType;
    public String matchField;
    public String keyword;
    public long categoryId;
    public long ledgerBookId;
    public boolean enabled;
    public long createdAtMillis;
}
