package com.example.foodorderapp;


public class OrderModel {
    private int id;
    private String foodItemName;
    private int quantity;
    private String customerName;
    private String phone;

    public OrderModel(int id, String foodItemName, int quantity, String customerName, String phone) {
        this.id = id;
        this.foodItemName = foodItemName;
        this.quantity = quantity;
        this.customerName = customerName;
        this.phone = phone;
    }

    // --- Getters and Setters (Setters needed for update) ---
    public int getId() { return id; }
    public String getFoodItemName() { return foodItemName; }
    public int getQuantity() { return quantity; }
    public String getCustomerName() { return customerName; }
    public String getPhone() { return phone; }

    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public void setPhone(String phone) { this.phone = phone; }
}
