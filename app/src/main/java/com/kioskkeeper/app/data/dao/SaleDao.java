package com.kioskkeeper.app.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import com.kioskkeeper.app.data.entity.SaleEntity;
import com.kioskkeeper.app.data.entity.SaleItemEntity;

import java.util.List;

@Dao
public interface SaleDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertSale(SaleEntity sale);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertSaleItems(List<SaleItemEntity> saleItems);

    @Query("SELECT * FROM sales ORDER BY timestamp DESC")
    LiveData<List<SaleEntity>> getAllSales();

    @Query("SELECT * FROM sales ORDER BY timestamp DESC LIMIT :limit")
    LiveData<List<SaleEntity>> getRecentSales(int limit);

    @Query("SELECT * FROM sale_items WHERE saleId = :saleId")
    LiveData<List<SaleItemEntity>> getSaleItemsForSale(long saleId);

    @Query("SELECT * FROM sale_items WHERE saleId = :saleId")
    List<SaleItemEntity> getSaleItemsSync(long saleId);

    @Query("SELECT SUM(totalAmount) FROM sales WHERE timestamp >= :startTime AND timestamp <= :endTime")
    LiveData<Double> getSalesTotalBetween(long startTime, long endTime);

    @Query("SELECT SUM(totalAmount) FROM sales WHERE timestamp >= :startTime AND timestamp <= :endTime")
    Double getSalesTotalSync(long startTime, long endTime);

    @Query("SELECT * FROM sales WHERE timestamp >= :startTime AND timestamp <= :endTime")
    List<SaleEntity> getSalesBetweenSync(long startTime, long endTime);
}
