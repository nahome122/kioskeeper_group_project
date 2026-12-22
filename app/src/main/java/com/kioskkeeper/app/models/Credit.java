package com.kioskkeeper.app.models;

public class Credit {

    private int id;
    private int customerId;
    private Integer saleId;
    private double totalAmount;
    private double paidAmount;
    private double remainingAmount;
    private String creditDate;
    private String status;

    public Credit() {
    }

    public Credit(int customerId, Integer saleId, double totalAmount, double paidAmount, double remainingAmount, String creditDate, String status) {
        this.customerId = customerId;
        this.saleId = saleId;
        setTotalAmount(totalAmount);
        setPaidAmount(paidAmount);
        setRemainingAmount(remainingAmount);
        this.creditDate = creditDate;
        this.status = status;
    }

    public Credit(int id, int customerId, Integer saleId, double totalAmount, double paidAmount, double remainingAmount, String creditDate, String status) {
        this.id = id;
        this.customerId = customerId;
        this.saleId = saleId;
        setTotalAmount(totalAmount);
        setPaidAmount(paidAmount);
        setRemainingAmount(remainingAmount);
        this.creditDate = creditDate;
        this.status = status;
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

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public Integer getSaleId() {
        return saleId;
    }

    public void setSaleId(Integer saleId) {
        this.saleId = saleId;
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

    public double getRemainingAmount() {
        return remainingAmount;
    }

    public void setRemainingAmount(double remainingAmount) {
        if (remainingAmount < 0) {
            throw new IllegalArgumentException("Remaining credit amount cannot be negative.");
        }
        this.remainingAmount = remainingAmount;
    }

    public String getCreditDate() {
        return creditDate;
    }

    public void setCreditDate(String creditDate) {
        this.creditDate = creditDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
