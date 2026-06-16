package com.example.userapp.model;

public class Order {
    public String id;
    public String tableName;
    public String status;
    public int totalPrice;

    public Order() {
    }

    public Order(String id, String tableName, String status, int totalPrice) {
        this.id = id;
        this.tableName = tableName;
        this.status = status;
        this.totalPrice = totalPrice;
    }
}