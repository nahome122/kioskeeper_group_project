package com.kioskkeeper.app.models;

public class SaleItem {

    private int id;
    private int saleId;
    private int productId;
    private String productName;
    private int quantity;
    private double unitPrice;
    private double purchasePrice;
    private double subtotal;

    public SaleItem() {
    }

    public SaleItem(int saleId, int productId, String productName, int quantity, double unitPrice, double purchasePrice, double subtotal) {
        this.saleId = saleId;
        this.productId = productId;
        this.productName = productName;
        setQuantity(quantity);
        setUnitPrice(unitPrice);
        setPurchasePrice(purchasePrice);
        setSubtotal(subtotal);
    }

    public SaleItem(int id, int saleId, int productId, String productName, int quantity, double unitPrice, double purchasePrice, double subtotal) {
        this.id = id;
        this.saleId = saleId;
        this.productId = productId;
        this.productName = productName;
        setQuantity(quantity);
        setUnitPrice(unitPrice);
        setPurchasePrice(purchasePrice);
        setSubtotal(subtotal);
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

    public int getSaleId() {
        return saleId;
    }

    public void setSaleId(int saleId) {
        this.saleId = saleId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Sale item quantity must be greater than zero.");
        }
        this.quantity = quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        if (unitPrice < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative.");
        }
        this.unitPrice = unitPrice;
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

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        if (subtotal < 0) {
            throw new IllegalArgumentException("Subtotal cannot be negative.");
        }
        this.subtotal = subtotal;
    }
}
