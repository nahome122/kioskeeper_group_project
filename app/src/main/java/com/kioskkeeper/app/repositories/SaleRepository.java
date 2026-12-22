package com.kioskkeeper.app.repositories;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.kioskkeeper.app.dao.SaleDAO;
import com.kioskkeeper.app.models.Sale;
import com.kioskkeeper.app.models.SaleItem;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SaleRepository {
    private final SaleDAO saleDAO;
    private final ExecutorService executor;

    public SaleRepository(SaleDAO saleDAO) {
        if (saleDAO == null) {
            throw new IllegalArgumentException("SaleDAO cannot be null");
        }
        this.saleDAO = saleDAO;
        this.executor = Executors.newSingleThreadExecutor();
    }

    public void recordSaleTransaction(Sale sale, List<SaleItem> items, CategoryRepository.OnResultListener<Boolean> listener) {
        executor.execute(() -> {
            try {
                if (sale == null || items == null || items.isEmpty()) {
                    if (listener != null) listener.onError("Invalid sale or empty sale items");
                    return;
                }
                boolean success = saleDAO.recordSaleTransaction(sale, items);
                if (success) {
                    if (listener != null) listener.onSuccess(true);
                } else {
                    if (listener != null) listener.onError("Failed to record sale transaction");
                }
            } catch (Exception e) {
                if (listener != null) listener.onError(e.getMessage());
            }
        });
    }

    public void getById(long id, CategoryRepository.OnResultListener<Sale> listener) {
        executor.execute(() -> {
            try {
                Sale sale = saleDAO.getById(id);
                if (sale != null) {
                    if (listener != null) listener.onSuccess(sale);
                } else {
                    if (listener != null) listener.onError("Sale not found");
                }
            } catch (Exception e) {
                if (listener != null) listener.onError(e.getMessage());
            }
        });
    }

    public LiveData<List<Sale>> getAll() {
        MutableLiveData<List<Sale>> data = new MutableLiveData<>();
        executor.execute(() -> data.postValue(saleDAO.getAll()));
        return data;
    }

    public LiveData<List<Sale>> getRecentSales(int limit) {
        MutableLiveData<List<Sale>> data = new MutableLiveData<>();
        executor.execute(() -> data.postValue(saleDAO.getRecentSales(limit)));
        return data;
    }

    public LiveData<Double> getSalesTotalBetween(long startTimestamp, long endTimestamp) {
        MutableLiveData<Double> data = new MutableLiveData<>();
        executor.execute(() -> data.postValue(saleDAO.getSalesTotalBetween(startTimestamp, endTimestamp)));
        return data;
    }
}
