package com.kioskkeeper.app.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.kioskkeeper.app.database.DatabaseHelper;
import com.kioskkeeper.app.models.Customer;
import com.kioskkeeper.app.repositories.CategoryRepository;
import com.kioskkeeper.app.repositories.CustomerRepository;

import java.util.List;

public class CustomerViewModel extends AndroidViewModel {
    private final CustomerRepository repository;
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final LiveData<List<Customer>> customers;
    private final LiveData<List<Customer>> indebtedCustomers;
    private final MutableLiveData<String> errorState = new MutableLiveData<>();
    private final MutableLiveData<String> successState = new MutableLiveData<>();

    public CustomerViewModel(@NonNull Application application) {
        super(application);
        DatabaseHelper dbHelper = DatabaseHelper.getInstance(application);
        repository = new CustomerRepository(dbHelper.getCustomerDAO());
        customers = Transformations.switchMap(searchQuery, query -> {
            if (query == null || query.trim().isEmpty()) {
                return repository.getAll();
            } else {
                return repository.search(query);
            }
        });
        indebtedCustomers = repository.getIndebtedCustomers();
    }

    public LiveData<List<Customer>> getCustomers() {
        return customers;
    }

    public LiveData<List<Customer>> getIndebtedCustomers() {
        return indebtedCustomers;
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

    public void addCustomer(Customer customer) {
        repository.insert(customer, new CategoryRepository.OnResultListener<Long>() {
            @Override
            public void onSuccess(Long result) {
                successState.postValue("Customer added successfully");
            }

            @Override
            public void onError(String error) {
                errorState.postValue(error);
            }
        });
    }

    public void updateCustomer(Customer customer) {
        repository.update(customer, new CategoryRepository.OnResultListener<Boolean>() {
            @Override
            public void onSuccess(Boolean result) {
                successState.postValue("Customer updated successfully");
            }

            @Override
            public void onError(String error) {
                errorState.postValue(error);
            }
        });
    }

    public void deleteCustomer(long id) {
        repository.delete(id, new CategoryRepository.OnResultListener<Boolean>() {
            @Override
            public void onSuccess(Boolean result) {
                successState.postValue("Customer deleted successfully");
            }

            @Override
            public void onError(String error) {
                errorState.postValue(error);
            }
        });
    }
}
