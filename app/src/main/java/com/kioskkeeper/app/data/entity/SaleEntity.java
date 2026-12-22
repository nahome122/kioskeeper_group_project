package com.kioskkeeper.app.data.entity;

import com.kioskkeeper.app.models.Sale;

public class SaleEntity extends Sale {

    public SaleEntity() {
    }

    public SaleEntity(Long customerId, long timestamp, double totalAmount, String paymentType, double amountPaid) {
        super(customerId != null ? customerId.intValue() : null, totalAmount, amountPaid, String.valueOf(timestamp), paymentType);
    }

    public SaleEntity(long id, Long customerId, double totalAmount, double paidAmount, String saleDate, String paymentStatus) {
        super((int) id, customerId != null ? customerId.intValue() : null, totalAmount, paidAmount, saleDate, paymentStatus);
    }
}
