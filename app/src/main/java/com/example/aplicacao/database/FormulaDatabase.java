package com.example.aplicacao.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.aplicacao.dao.CategoryDAO;
import com.example.aplicacao.dao.FormulaDAO;
import com.example.aplicacao.entities.Category;
import com.example.aplicacao.entities.Formula;

@Database(
        entities = {Formula.class, Category.class},
        version = 2
)
public abstract class FormulaDatabase extends RoomDatabase {

    private static FormulaDatabase INSTANCE;

    public abstract FormulaDAO formulaDao();
    public abstract CategoryDAO categoryDao();

    public static FormulaDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (FormulaDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    FormulaDatabase.class,
                                    "formula_db"
                            )
                            .fallbackToDestructiveMigration() // ⬅️ ESSENCIAL AGORA
                            .build();
                }
            }
        }
        return INSTANCE;
    }

}
