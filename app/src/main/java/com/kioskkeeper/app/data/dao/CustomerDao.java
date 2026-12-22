package com.kioskkeeper.app.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.kioskkeeper.app.data.entity.CustomerEntity;

import java.util.List;

@Dao
public interface CustomerDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(CustomerEntity customer);

    @Update
    void update(CustomerEntity customer);

    @Delete
    void delete(CustomerEntity customer);

    @Query("SELECT * FROM customers ORDER BY name ASC")
    LiveData<List<CustomerEntity>> getAllCustomers();

    @Query("SELECT * FROM customers WHERE totalDebt > 0 ORDER BY totalDebt DESC")
    LiveData<List<CustomerEntity>> getIndebtedCustomers();

    @Query("SELECT COUNT(*) FROM customers")
    LiveData<Integer> getCustomerCount();

    @Query("SELECT SUM(totalDebt) FROM customers")
    LiveData<Double> getTotalDebtSum();

    @Query("SELECT * FROM customers WHERE id = :id LIMIT 1")
    CustomerEntity getCustomerById(long id);

    @Query("UPDATE customers SET totalDebt = totalDebt + :debtAmount WHERE id = :customerId")
    void addDebt(long customerId, double debtAmount);

    @Query("UPDATE customers SET totalDebt = totalDebt - :paymentAmount WHERE id = :customerId")
    void reduceDebt(long customerId, double paymentAmount);
}
