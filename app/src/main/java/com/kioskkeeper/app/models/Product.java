package com.kioskkeeper.app.models;

public class Product {

    private int id;
    private Integer categoryId;
    private String name;
    private String barcode;
    private double purchasePrice;
    private double sellingPrice;
    private int quantity;
    private int lowStockLimit;
    private String createdAt;

    public Product() {
    }

    public Product(String name, double sellingPrice, double purchasePrice, int quantity, int lowStockLimit, Integer categoryId) {
        setName(name);
        setSellingPrice(sellingPrice);
        setPurchasePrice(purchasePrice);
        setQuantity(quantity);
        setLowStockLimit(lowStockLimit);
        this.categoryId = categoryId;
    }

    public Product(int id, Integer categoryId, String name, String barcode, double purchasePrice, double sellingPrice, int quantity, int lowStockLimit, String createdAt) {
        this.id = id;
        this.categoryId = categoryId;
        setName(name);
        this.barcode = barcode;
        setPurchasePrice(purchasePrice);
        setSellingPrice(sellingPrice);
        setQuantity(quantity);
        setLowStockLimit(lowStockLimit);
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setId(long id) {
        this.id = (int) id;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be null or empty.");
        }
        this.name = name.trim();
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public double getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(double purchasePrice) {
        if (purchasePrice < 0) {
            throw new IllegalArgumentException("Purchase price cannot be negative.");
        }
        this.purchasePrice = purchasePrice;
    }

    public double getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(double sellingPrice) {
        if (sellingPrice < 0) {
            throw new IllegalArgumentException("Selling price cannot be negative.");
        }
        this.sellingPrice = sellingPrice;
    }

    // Alias for compatibility
    public double getUnitPrice() {
        return sellingPrice;
    }

    public void setUnitPrice(double unitPrice) {
        setSellingPrice(unitPrice);
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Product quantity cannot be negative.");
        }
        this.quantity = quantity;
    }

    public int getLowStockLimit() {
        return lowStockLimit;
    }

    public void setLowStockLimit(int lowStockLimit) {
        if (lowStockLimit < 0) {
            throw new IllegalArgumentException("Low stock limit cannot be negative.");
        }
        this.lowStockLimit = lowStockLimit;
    }

    // Alias for compatibility
    public int getLowStockThreshold() {
        return lowStockLimit;
    }

    public void setLowStockThreshold(int lowStockThreshold) {
        setLowStockLimit(lowStockThreshold);
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
