package model;

import java.io.Serializable;

public class Product implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private String brand;
    private double price;       // Giá bán
    private double costPrice;   // Giá vốn nhập
    private int stockQuantity;  // Tồn kho
    private String description;

    public Product() {}

    public Product(String id, String name, String brand, double price, double costPrice, int stockQuantity, String description) {
        this.id = id;
        this.name = name;
        this.brand = brand;
        this.price = price;
        this.costPrice = costPrice;
        this.stockQuantity = stockQuantity;
        this.description = description;
    }

    public Product copy() {
        return new Product(id, name, brand, price, costPrice, stockQuantity, description);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getCostPrice() {
        return costPrice;
    }

    public void setCostPrice(double costPrice) {
        this.costPrice = costPrice;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "[" + id + "] " + name + " (" + brand + ") - " + stockQuantity + " chiếc";
    }
}
