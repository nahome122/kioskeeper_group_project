package com.kioskkeeper.app.models;

import com.kioskkeeper.app.data.entity.ProductEntity;

public class CartItem {

    private final ProductEntity product;
    private int quantity;

    public CartItem(ProductEntity product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }
        this.product = product;
        this.quantity = Math.max(1, quantity);
    }

    public ProductEntity getProduct() {
        return product;
    }

    public long getProductId() {
        return product.getId();
    }

    public String getProductName() {
        return product.getName();
    }

    public double getUnitPrice() {
        return product.getUnitPrice();
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = Math.max(0, quantity);
    }

    public double getTotalPrice() {
        return getUnitPrice() * quantity;
    }

    public int getAvailableStock() {
        return product.getQuantity();
    }

    public boolean canIncrement() {
        return quantity < product.getQuantity();
    }
}
