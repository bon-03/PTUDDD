package com.example.userapp.model;

public class TableModel {
    public String id;
    public String tableName;

    public TableModel(String id, String tableName) {
        this.id = id;
        this.tableName = tableName;
    }

    @Override
    public String toString() {
        return tableName;
    }
}