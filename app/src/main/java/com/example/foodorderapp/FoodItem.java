package com.example.foodorderapp;

public class FoodItem {
    private String name;
    private int price; // Store price as an integer (e.g., in cents or smallest unit)
    private String description;

    public FoodItem(String name, int price, String description) {
        this.name = name;
        this.price = price;
        this.description = description;
    }

    // --- Getters ---
    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public String getDescription() {
        return description;
    }
}
