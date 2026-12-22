package com.kioskkeeper.app.data.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "payments",
    foreignKeys = @ForeignKey(
        entity = CustomerEntity.class,
        parentColumns = "id",
        childColumns = "customerId",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("customerId")}
)
public class PaymentEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private long customerId;
    private long timestamp;
    private double amountPaid;
    private String paymentMethod;
    private String note;

    public PaymentEntity(long customerId, long timestamp, double amountPaid, String paymentMethod, String note) {
        this.customerId = customerId;
        this.timestamp = timestamp;
        this.amountPaid = amountPaid;
        this.paymentMethod = paymentMethod;
        this.note = note;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(long customerId) {
        this.customerId = customerId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(double amountPaid) {
        this.amountPaid = amountPaid;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
