package com.kioskkeeper.app.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "sales",
    foreignKeys = @ForeignKey(
        entity = CustomerEntity.class,
        parentColumns = "id",
        childColumns = "customerId",
        onDelete = ForeignKey.SET_NULL
    ),
    indices = {@Index("customerId")}
)
public class SaleEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private Long customerId;
    private long timestamp;
    private double totalAmount;
    private String paymentType; // "CASH", "CREDIT", "SPLIT"
    private double amountPaid;

    public SaleEntity(Long customerId, long timestamp, double totalAmount, String paymentType, double amountPaid) {
        this.customerId = customerId;
        this.timestamp = timestamp;
        this.totalAmount = totalAmount;
        this.paymentType = paymentType;
        this.amountPaid = amountPaid;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getPaymentType() {
        return paymentType;
    }

    public void setPaymentType(String paymentType) {
        this.paymentType = paymentType;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(double amountPaid) {
        this.amountPaid = amountPaid;
    }
}
