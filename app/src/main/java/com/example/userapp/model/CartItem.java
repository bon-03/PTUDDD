package com.example.userapp.model;

public class CartItem {
    public Food food;
    public int quantity;

    public CartItem(Food food, int quantity) {
        this.food = food;
        this.quantity = quantity;
    }

    public int getSubtotal() {
        return food.price * quantity;
    }
}