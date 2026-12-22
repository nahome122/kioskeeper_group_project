package com.kioskkeeper.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.kioskkeeper.app.data.entity.CustomerEntity;
import com.kioskkeeper.app.repository.KioskRepository;

import java.util.List;

public class CustomerViewModel extends AndroidViewModel {

    private final KioskRepository repository;
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final LiveData<List<CustomerEntity>> customers;
    private final LiveData<List<CustomerEntity>> indebtedCustomers;
    private final LiveData<Double> totalDebt;

    public CustomerViewModel(@NonNull Application application) {
        super(application);
        repository = new KioskRepository(application);
        customers = Transformations.switchMap(searchQuery, query -> {
            if (query == null || query.trim().isEmpty()) {
                return repository.getAllCustomers();
            } else {
                return repository.searchCustomers(query);
            }
        });
        indebtedCustomers = repository.getIndebtedCustomers();
        totalDebt = repository.getTotalDebtSum();
    }

    public LiveData<List<CustomerEntity>> getAllCustomers() {
        return customers;
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public LiveData<List<CustomerEntity>> getIndebtedCustomers() {
        return indebtedCustomers;
    }

    public LiveData<Double> getTotalDebt() {
        return totalDebt;
    }

    public void addCustomer(CustomerEntity customer) {
        repository.insertCustomer(customer);
    }

    public void recordPayment(long customerId, double amount, String method, String note) {
        repository.recordPayment(customerId, amount, method, note);
    }
}
