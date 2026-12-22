package com.kioskkeeper.app.data.entity;

import com.kioskkeeper.app.models.Credit;

public class CreditEntity extends Credit {

    public CreditEntity() {
    }

    public CreditEntity(long customerId, Long saleId, double totalAmount, double paidAmount, double remainingAmount, String creditDate, String status) {
        super((int) customerId, saleId != null ? saleId.intValue() : null, totalAmount, paidAmount, remainingAmount, creditDate, status);
    }

    public CreditEntity(long id, long customerId, Long saleId, double totalAmount, double paidAmount, double remainingAmount, String creditDate, String status) {
        super((int) id, (int) customerId, saleId != null ? saleId.intValue() : null, totalAmount, paidAmount, remainingAmount, creditDate, status);
    }
}
