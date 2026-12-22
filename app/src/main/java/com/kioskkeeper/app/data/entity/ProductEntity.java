package com.kioskkeeper.app.data.entity;

import com.kioskkeeper.app.models.Product;

public class ProductEntity extends Product {

    private String imageUri;

    public ProductEntity() {
    }

    public ProductEntity(String name, double unitPrice, double purchasePrice, int quantity, int lowStockThreshold, Long categoryId) {
        super(name, unitPrice, purchasePrice, quantity, lowStockThreshold, categoryId != null ? categoryId.intValue() : null);
    }

    public ProductEntity(long id, Long categoryId, String name, String barcode, double purchasePrice, double sellingPrice, int quantity, int lowStockLimit, String createdAt) {
        super((int) id, categoryId != null ? categoryId.intValue() : null, name, barcode, purchasePrice, sellingPrice, quantity, lowStockLimit, createdAt);
    }

    public String getImageUri() {
        return imageUri;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = imageUri;
    }
}
