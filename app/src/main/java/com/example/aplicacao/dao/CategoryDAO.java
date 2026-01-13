package com.example.aplicacao.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.aplicacao.entities.Category;

import java.util.List;

@Dao
public interface CategoryDAO {

    @Insert
    void insert(Category category);

    @Query("SELECT * FROM categories")
    List<Category> getAll();

    @Delete
    void delete(Category category);

    @Query("SELECT COUNT(*) FROM categories")
    int getCount();
}


