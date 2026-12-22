package com.kioskkeeper.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.kioskkeeper.app.data.entity.ProductEntity;
import com.kioskkeeper.app.repository.KioskRepository;

import java.util.List;

public class InventoryViewModel extends AndroidViewModel {

    private final KioskRepository repository;
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final LiveData<List<ProductEntity>> products;

    public InventoryViewModel(@NonNull Application application) {
        super(application);
        repository = new KioskRepository(application);
        products = Transformations.switchMap(searchQuery, query -> {
            if (query == null || query.trim().isEmpty()) {
                return repository.getAllProducts();
            } else {
                return repository.searchProducts(query);
            }
        });
    }

    public LiveData<List<ProductEntity>> getProducts() {
        return products;
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public void addProduct(ProductEntity product) {
        repository.insertProduct(product);
    }

    public void updateProduct(ProductEntity product) {
        repository.updateProduct(product);
    }

    public void deleteProduct(ProductEntity product) {
        repository.deleteProduct(product);
    }
}
