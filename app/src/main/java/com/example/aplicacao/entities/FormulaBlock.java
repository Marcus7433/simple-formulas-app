package com.example.aplicacao;

public class FormulaBlock {

    public enum Type {
        NUMBER,
        VARIABLE,
        OPERATOR
    }

    private Type type;
    private String value;

    public FormulaBlock(Type type, String value) {
        this.type = type;
        this.value = value;
    }

    public Type getType() {
        return type;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return value;
    }
}

