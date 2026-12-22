package com.kioskkeeper.app.models;

public class Payment {

    private int id;
    private int creditId;
    private double amount;
    private String paymentDate;
    private String note;

    public Payment() {
    }

    public Payment(int creditId, double amount, String paymentDate, String note) {
        this.creditId = creditId;
        setAmount(amount);
        this.paymentDate = paymentDate;
        this.note = note;
    }

    public Payment(int id, int creditId, double amount, String paymentDate, String note) {
        this.id = id;
        this.creditId = creditId;
        setAmount(amount);
        this.paymentDate = paymentDate;
        this.note = note;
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

    public int getCreditId() {
        return creditId;
    }

    public void setCreditId(int creditId) {
        this.creditId = creditId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }
        this.amount = amount;
    }

    // Alias for compatibility
    public double getAmountPaid() {
        return amount;
    }

    public void setAmountPaid(double amountPaid) {
        setAmount(amountPaid);
    }

    public String getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(String paymentDate) {
        this.paymentDate = paymentDate;
    }

    public long getTimestamp() {
        try {
            return Long.parseLong(paymentDate);
        } catch (Exception e) {
            return System.currentTimeMillis();
        }
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
