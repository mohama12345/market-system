package com.mycompany.marketsystem;

import java.math.BigDecimal;

public class Product {
    private int id;
    private String name;
    private BigDecimal price;
    private int quantity;
    private int categoryId;

    public Product(int id, String name, BigDecimal price, int quantity, int categoryId) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.categoryId = categoryId;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public int getCategoryId() { return categoryId; }

    @Override
    public String toString() {
        return id + " - " + name + " - $" + price + " - stock: " + quantity;
    }
}