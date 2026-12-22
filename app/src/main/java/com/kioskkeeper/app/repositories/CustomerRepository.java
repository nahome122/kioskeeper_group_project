package com.kioskkeeper.app.repositories;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.kioskkeeper.app.dao.CustomerDAO;
import com.kioskkeeper.app.models.Customer;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CustomerRepository {
    private final CustomerDAO customerDAO;
    private final ExecutorService executor;

    public CustomerRepository(CustomerDAO customerDAO) {
        if (customerDAO == null) {
            throw new IllegalArgumentException("CustomerDAO cannot be null");
        }
        this.customerDAO = customerDAO;
        this.executor = Executors.newSingleThreadExecutor();
    }

    public void insert(Customer customer, CategoryRepository.OnResultListener<Long> listener) {
        executor.execute(() -> {
            try {
                if (customer == null || customer.getName() == null || customer.getName().trim().isEmpty()) {
                    if (listener != null) listener.onError("Customer name cannot be empty");
                    return;
                }
                long id = customerDAO.insert(customer);
                if (id != -1) {
                    if (listener != null) listener.onSuccess(id);
                } else {
                    if (listener != null) listener.onError("Failed to insert customer");
                }
            } catch (Exception e) {
                if (listener != null) listener.onError(e.getMessage());
            }
        });
    }

    public void update(Customer customer, CategoryRepository.OnResultListener<Boolean> listener) {
        executor.execute(() -> {
            try {
                if (customer == null || customer.getId() <= 0) {
                    if (listener != null) listener.onError("Invalid customer for update");
                    return;
                }
                int rows = customerDAO.update(customer);
                if (rows > 0) {
                    if (listener != null) listener.onSuccess(true);
                } else {
                    if (listener != null) listener.onError("Failed to update customer");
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
                    if (listener != null) listener.onError("Invalid customer ID");
                    return;
                }
                int rows = customerDAO.delete(id);
                if (rows > 0) {
                    if (listener != null) listener.onSuccess(true);
                } else {
                    if (listener != null) listener.onError("Customer not found or failed to delete");
                }
            } catch (Exception e) {
                if (listener != null) listener.onError(e.getMessage());
            }
        });
    }

    public void getById(long id, CategoryRepository.OnResultListener<Customer> listener) {
        executor.execute(() -> {
            try {
                Customer customer = customerDAO.getById(id);
                if (customer != null) {
                    if (listener != null) listener.onSuccess(customer);
                } else {
                    if (listener != null) listener.onError("Customer not found");
                }
            } catch (Exception e) {
                if (listener != null) listener.onError(e.getMessage());
            }
        });
    }

    public LiveData<List<Customer>> getAll() {
        MutableLiveData<List<Customer>> data = new MutableLiveData<>();
        executor.execute(() -> data.postValue(customerDAO.getAll()));
        return data;
    }

    public LiveData<List<Customer>> search(String query) {
        MutableLiveData<List<Customer>> data = new MutableLiveData<>();
        executor.execute(() -> data.postValue(customerDAO.search(query)));
        return data;
    }

    public LiveData<List<Customer>> getIndebtedCustomers() {
        MutableLiveData<List<Customer>> data = new MutableLiveData<>();
        executor.execute(() -> data.postValue(customerDAO.getIndebtedCustomers()));
        return data;
    }
}
