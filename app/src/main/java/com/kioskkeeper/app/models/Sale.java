package com.kioskkeeper.app.models;

public class Sale {

    private int id;
    private Integer customerId;
    private double totalAmount;
    private double paidAmount;
    private String saleDate;
    private String paymentStatus;

    public Sale() {
    }

    public Sale(Integer customerId, double totalAmount, double paidAmount, String saleDate, String paymentStatus) {
        this.customerId = customerId;
        setTotalAmount(totalAmount);
        setPaidAmount(paidAmount);
        this.saleDate = saleDate;
        this.paymentStatus = paymentStatus;
    }

    public Sale(int id, Integer customerId, double totalAmount, double paidAmount, String saleDate, String paymentStatus) {
        this.id = id;
        this.customerId = customerId;
        setTotalAmount(totalAmount);
        setPaidAmount(paidAmount);
        this.saleDate = saleDate;
        this.paymentStatus = paymentStatus;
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

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        if (totalAmount < 0) {
            throw new IllegalArgumentException("Total amount cannot be negative.");
        }
        this.totalAmount = totalAmount;
    }

    public double getPaidAmount() {
        return paidAmount;
    }

    public void setPaidAmount(double paidAmount) {
        if (paidAmount < 0) {
            throw new IllegalArgumentException("Paid amount cannot be negative.");
        }
        this.paidAmount = paidAmount;
    }

    // Alias for compatibility
    public double getAmountPaid() {
        return paidAmount;
    }

    public void setAmountPaid(double amountPaid) {
        setPaidAmount(amountPaid);
    }

    public String getSaleDate() {
        return saleDate;
    }

    public void setSaleDate(String saleDate) {
        this.saleDate = saleDate;
    }

    public long getTimestamp() {
        try {
            return Long.parseLong(saleDate);
        } catch (Exception e) {
            return System.currentTimeMillis();
        }
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    // Alias for compatibility
    public String getPaymentType() {
        return paymentStatus;
    }

    public void setPaymentType(String paymentType) {
        this.paymentStatus = paymentType;
    }
}
