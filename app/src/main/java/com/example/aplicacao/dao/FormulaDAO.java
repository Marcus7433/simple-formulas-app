package com.example.aplicacao.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.aplicacao.entities.Formula;

import java.util.List;

@Dao
public interface FormulaDAO {

    @Insert
    void insert(Formula formula);

    @Query("SELECT * FROM formulas")
    List<Formula> getAll();

    @Query("SELECT * FROM formulas WHERE categoryId = :categoryId")
    List<Formula> getByCategory(int categoryId);

    @Delete
    void delete(Formula formula);
}
