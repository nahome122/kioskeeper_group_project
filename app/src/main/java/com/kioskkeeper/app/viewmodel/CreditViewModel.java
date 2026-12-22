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
    private final LiveData<List<CustomerEntity>> allCustomers;
    private final LiveData<Double> totalDebt;
    private final LiveData<Double> totalPaid;

    public CreditViewModel(@NonNull Application application) {
        super(application);
        repository = new KioskRepository(application);
        indebtedCustomers = repository.getIndebtedCustomers();
        allCustomers = repository.getAllCustomers();
        totalDebt = repository.getTotalDebtSum();
        totalPaid = repository.getTotalPaidSum();
    }

    public LiveData<List<CustomerEntity>> getIndebtedCustomers() {
        return indebtedCustomers;
    }

    public LiveData<List<CustomerEntity>> getAllCustomers() {
        return allCustomers;
    }

    public LiveData<Double> getTotalDebt() {
        return totalDebt;
    }

    public LiveData<Double> getTotalPaid() {
        return totalPaid;
    }

    public void recordPayment(long customerId, double amount, String method, String note) {
        repository.recordPayment(customerId, amount, method, note);
    }

    public void recordPayment(long customerId, double amount, String method, String note, Runnable onSuccess, androidx.core.util.Consumer<String> onError) {
        repository.recordPayment(customerId, amount, method, note, onSuccess, onError);
    }

    public void addCredit(long customerId, double amount, Runnable onSuccess, Runnable onError) {
        repository.addManualCredit(customerId, amount, onSuccess, onError);
    }
}
