package com.smartledger.app.data;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "categories",
        indices = {
                @Index("parentId"),
                @Index(value = {"parentId", "name"}, unique = true)
        }
)
public class CategoryEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public Long parentId;
    public String name;
    public int level;
    public int sortOrder;
}
