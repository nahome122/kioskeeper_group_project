package com.kioskkeeper.app.repositories;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.kioskkeeper.app.dao.SaleItemDAO;
import com.kioskkeeper.app.models.SaleItem;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SaleItemRepository {
    private final SaleItemDAO saleItemDAO;
    private final ExecutorService executor;

    public SaleItemRepository(SaleItemDAO saleItemDAO) {
        if (saleItemDAO == null) {
            throw new IllegalArgumentException("SaleItemDAO cannot be null");
        }
        this.saleItemDAO = saleItemDAO;
        this.executor = Executors.newSingleThreadExecutor();
    }

    public void insert(SaleItem item, CategoryRepository.OnResultListener<Long> listener) {
        executor.execute(() -> {
            try {
                if (item == null || item.getProductId() <= 0 || item.getQuantity() <= 0) {
                    if (listener != null) listener.onError("Invalid sale item details");
                    return;
                }
                long id = saleItemDAO.insert(item);
                if (id != -1) {
                    if (listener != null) listener.onSuccess(id);
                } else {
                    if (listener != null) listener.onError("Failed to insert sale item");
                }
            } catch (Exception e) {
                if (listener != null) listener.onError(e.getMessage());
            }
        });
    }

    public LiveData<List<SaleItem>> getItemsBySaleId(long saleId) {
        MutableLiveData<List<SaleItem>> data = new MutableLiveData<>();
        executor.execute(() -> data.postValue(saleItemDAO.getBySaleId(saleId)));
        return data;
    }

    public LiveData<List<SaleItem>> getAll() {
        MutableLiveData<List<SaleItem>> data = new MutableLiveData<>();
        executor.execute(() -> data.postValue(saleItemDAO.getAll()));
        return data;
    }
}
