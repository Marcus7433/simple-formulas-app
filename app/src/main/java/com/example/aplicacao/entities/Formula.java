package com.example.aplicacao.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;


@Entity(
        tableName = "formulas",
        foreignKeys = @ForeignKey(
                entity = Category.class,
                parentColumns = "id",
                childColumns = "categoryId",
                onDelete = ForeignKey.CASCADE
        )
)
public class Formula {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String name;

    @ColumnInfo(name = "expression_json")
    private String expressionJson;

    private int categoryId;

    public Formula(String name, String expressionJson, int categoryId) {
        this.name = name;
        this.expressionJson = expressionJson;
        this.categoryId = categoryId;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getExpressionJson() {
        return expressionJson;
    }

    public int getCategoryId() {
        return categoryId;
    }
}

