package com.kioskkeeper.app.repositories;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.kioskkeeper.app.dao.ProductDAO;
import com.kioskkeeper.app.models.Product;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProductRepository {
    private final ProductDAO productDAO;
    private final ExecutorService executor;

    public ProductRepository(ProductDAO productDAO) {
        if (productDAO == null) {
            throw new IllegalArgumentException("ProductDAO cannot be null");
        }
        this.productDAO = productDAO;
        this.executor = Executors.newSingleThreadExecutor();
    }

    public void insert(Product product, CategoryRepository.OnResultListener<Long> listener) {
        executor.execute(() -> {
            try {
                if (product == null || product.getName() == null || product.getName().trim().isEmpty()) {
                    if (listener != null) listener.onError("Product name cannot be empty");
                    return;
                }
                if (product.getPurchasePrice() < 0 || product.getSellingPrice() < 0 || product.getQuantity() < 0) {
                    if (listener != null) listener.onError("Prices and quantity cannot be negative");
                    return;
                }
                long id = productDAO.insert(product);
                if (id != -1) {
                    if (listener != null) listener.onSuccess(id);
                } else {
                    if (listener != null) listener.onError("Failed to insert product");
                }
            } catch (Exception e) {
                if (listener != null) listener.onError(e.getMessage());
            }
        });
    }

    public void update(Product product, CategoryRepository.OnResultListener<Boolean> listener) {
        executor.execute(() -> {
            try {
                if (product == null || product.getId() <= 0) {
                    if (listener != null) listener.onError("Invalid product for update");
                    return;
                }
                int rows = productDAO.update(product);
                if (rows > 0) {
                    if (listener != null) listener.onSuccess(true);
                } else {
                    if (listener != null) listener.onError("Failed to update product");
                }
            } catch (Exception e) {
                if (listener != null) listener.onError(e.getMessage());
            }
        });
    }

    public void delete(long id, CategoryRepository.OnResultListener<Boolean> listener) {
        executor.execute(() -> {
            try {
                if (id <= 0) {
                    if (listener != null) listener.onError("Invalid product ID");
                    return;
                }
                int rows = productDAO.delete(id);
                if (rows > 0) {
                    if (listener != null) listener.onSuccess(true);
                } else {
                    if (listener != null) listener.onError("Product not found or failed to delete");
                }
            } catch (Exception e) {
                if (listener != null) listener.onError(e.getMessage());
            }
        });
    }

    public void getById(long id, CategoryRepository.OnResultListener<Product> listener) {
        executor.execute(() -> {
            try {
                Product product = productDAO.getById(id);
                if (product != null) {
                    if (listener != null) listener.onSuccess(product);
                } else {
                    if (listener != null) listener.onError("Product not found");
                }
            } catch (Exception e) {
                if (listener != null) listener.onError(e.getMessage());
            }
        });
    }

    public LiveData<List<Product>> getAll() {
        MutableLiveData<List<Product>> data = new MutableLiveData<>();
        executor.execute(() -> data.postValue(productDAO.getAll()));
        return data;
    }

    public LiveData<List<Product>> search(String query) {
        MutableLiveData<List<Product>> data = new MutableLiveData<>();
        executor.execute(() -> data.postValue(productDAO.search(query)));
        return data;
    }

    public LiveData<List<Product>> getLowStockProducts() {
        MutableLiveData<List<Product>> data = new MutableLiveData<>();
        executor.execute(() -> data.postValue(productDAO.getLowStockProducts()));
        return data;
    }
}
