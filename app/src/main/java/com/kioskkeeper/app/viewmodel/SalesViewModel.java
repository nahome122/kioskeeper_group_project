package com.kioskkeeper.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.kioskkeeper.app.data.entity.ProductEntity;
import com.kioskkeeper.app.data.entity.SaleEntity;
import com.kioskkeeper.app.data.entity.SaleItemEntity;
import com.kioskkeeper.app.repository.KioskRepository;

import java.util.List;

public class SalesViewModel extends AndroidViewModel {

    private final KioskRepository repository;
    private final LiveData<List<ProductEntity>> availableProducts;
    private final LiveData<List<SaleEntity>> recentSales;

    public SalesViewModel(@NonNull Application application) {
        super(application);
        repository = new KioskRepository(application);
        availableProducts = repository.getAllProducts();
        recentSales = repository.getRecentSales(10);
    }

    public LiveData<List<ProductEntity>> getAvailableProducts() {
        return availableProducts;
    }

    public LiveData<List<SaleEntity>> getRecentSales() {
        return recentSales;
    }

    public void recordSale(SaleEntity sale, List<SaleItemEntity> items, Runnable onSuccess, Runnable onError) {
        repository.recordSale(sale, items, onSuccess, onError);
    }
}
