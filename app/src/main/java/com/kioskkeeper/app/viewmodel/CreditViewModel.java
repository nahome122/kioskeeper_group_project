package com.kioskkeeper.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.kioskkeeper.app.data.entity.CustomerEntity;
import com.kioskkeeper.app.repository.KioskRepository;

import java.util.List;

public class CreditViewModel extends AndroidViewModel {

    private final KioskRepository repository;
    private final LiveData<List<CustomerEntity>> indebtedCustomers;
    private final LiveData<Double> totalDebt;

    public CreditViewModel(@NonNull Application application) {
        super(application);
        repository = new KioskRepository(application);
        indebtedCustomers = repository.getIndebtedCustomers();
        totalDebt = repository.getTotalDebtSum();
    }

    public LiveData<List<CustomerEntity>> getIndebtedCustomers() {
        return indebtedCustomers;
    }

    public LiveData<Double> getTotalDebt() {
        return totalDebt;
    }

    public void recordPayment(long customerId, double amount, String method, String note) {
        repository.recordPayment(customerId, amount, method, note);
    }
}
