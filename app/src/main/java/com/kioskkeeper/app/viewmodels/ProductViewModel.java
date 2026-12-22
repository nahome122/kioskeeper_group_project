package com.kioskkeeper.app.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.kioskkeeper.app.database.DatabaseHelper;
import com.kioskkeeper.app.models.Product;
import com.kioskkeeper.app.repositories.CategoryRepository;
import com.kioskkeeper.app.repositories.ProductRepository;

import java.util.List;

public class ProductViewModel extends AndroidViewModel {
    private final ProductRepository repository;
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final LiveData<List<Product>> products;
    private final LiveData<List<Product>> lowStockProducts;
    private final MutableLiveData<String> errorState = new MutableLiveData<>();
    private final MutableLiveData<String> successState = new MutableLiveData<>();

    public ProductViewModel(@NonNull Application application) {
        super(application);
        DatabaseHelper dbHelper = DatabaseHelper.getInstance(application);
        repository = new ProductRepository(dbHelper.getProductDAO());
        products = Transformations.switchMap(searchQuery, query -> {
            if (query == null || query.trim().isEmpty()) {
                return repository.getAll();
            } else {
                return repository.search(query);
            }
        });
        lowStockProducts = repository.getLowStockProducts();
    }

    public LiveData<List<Product>> getProducts() {
        return products;
    }

    public LiveData<List<Product>> getLowStockProducts() {
        return lowStockProducts;
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public LiveData<String> getErrorState() {
        return errorState;
    }

    public LiveData<String> getSuccessState() {
        return successState;
    }

    public void addProduct(Product product) {
        repository.insert(product, new CategoryRepository.OnResultListener<Long>() {
            @Override
            public void onSuccess(Long result) {
                successState.postValue("Product added successfully");
            }

            @Override
            public void onError(String error) {
                errorState.postValue(error);
            }
        });
    }

    public void updateProduct(Product product) {
        repository.update(product, new CategoryRepository.OnResultListener<Boolean>() {
            @Override
            public void onSuccess(Boolean result) {
                successState.postValue("Product updated successfully");
            }

            @Override
            public void onError(String error) {
                errorState.postValue(error);
            }
        });
    }

    public void deleteProduct(long id) {
        repository.delete(id, new CategoryRepository.OnResultListener<Boolean>() {
            @Override
            public void onSuccess(Boolean result) {
                successState.postValue("Product deleted successfully");
            }

            @Override
            public void onError(String error) {
                errorState.postValue(error);
            }
        });
    }
}
