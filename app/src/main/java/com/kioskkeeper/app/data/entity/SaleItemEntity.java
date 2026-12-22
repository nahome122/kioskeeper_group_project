package com.kioskkeeper.app.data.entity;

import com.kioskkeeper.app.models.SaleItem;

public class SaleItemEntity extends SaleItem {

    public SaleItemEntity() {
    }

    public SaleItemEntity(long saleId, long productId, String productName, int quantity, double unitPrice, double subtotal) {
        super((int) saleId, (int) productId, productName, quantity, unitPrice, 0.0, subtotal);
    }

    public SaleItemEntity(long id, long saleId, long productId, int quantity, double unitPrice, double purchasePrice, double subtotal) {
        super((int) id, (int) saleId, (int) productId, null, quantity, unitPrice, purchasePrice, subtotal);
    }
}
