package com.kioskkeeper.app.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.kioskkeeper.app.data.entity.PaymentEntity;

import java.util.List;

@Dao
public interface PaymentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(PaymentEntity payment);

    @Query("SELECT * FROM payments WHERE customerId = :customerId ORDER BY timestamp DESC")
    LiveData<List<PaymentEntity>> getPaymentsForCustomer(long customerId);

    @Query("SELECT * FROM payments ORDER BY timestamp DESC")
    LiveData<List<PaymentEntity>> getAllPayments();
}
