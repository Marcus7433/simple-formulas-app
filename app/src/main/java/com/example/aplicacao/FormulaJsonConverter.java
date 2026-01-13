package com.example.aplicacao;

import com.example.aplicacao.FormulaBlock;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;

public class FormulaJsonConverter {

    private static final Gson gson = new Gson();

    public static String toJson(List<FormulaBlock> blocks) {
        return gson.toJson(blocks);
    }

    public static List<FormulaBlock> fromJson(String json) {
        Type type = new TypeToken<List<FormulaBlock>>() {}.getType();
        return gson.fromJson(json, type);
    }
}
