package com.kioskkeeper.app.data.entity;

import com.kioskkeeper.app.models.Payment;

public class PaymentEntity extends Payment {

    private long customerId;
    private String paymentMethod;

    public PaymentEntity() {
    }

    public PaymentEntity(long customerId, double amountPaid, String paymentMethod, String note) {
        super(0, amountPaid, String.valueOf(System.currentTimeMillis()), note);
        this.customerId = customerId;
        this.paymentMethod = paymentMethod;
    }

    public PaymentEntity(long id, long creditId, double amount, String paymentDate, String note) {
        super((int) id, (int) creditId, amount, paymentDate, note);
    }

    public long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(long customerId) {
        this.customerId = customerId;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}
