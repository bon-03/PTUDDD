package com.example.userapp.model;

public class Food {
    public String id;
    public String name;
    public String description;
    public String imageName;
    public String categoryId;
    public int price;
    public boolean available;

    public Food() {
    }

    public Food(String id, String name, String description, String imageName,
                String categoryId, int price, boolean available) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.imageName = imageName;
        this.categoryId = categoryId;
        this.price = price;
        this.available = available;
    }
}