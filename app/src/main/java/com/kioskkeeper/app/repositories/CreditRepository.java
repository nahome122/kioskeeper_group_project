package com.kioskkeeper.app.repositories;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.kioskkeeper.app.dao.CreditDAO;
import com.kioskkeeper.app.models.Credit;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CreditRepository {
    private final CreditDAO creditDAO;
    private final ExecutorService executor;

    public CreditRepository(CreditDAO creditDAO) {
        if (creditDAO == null) {
            throw new IllegalArgumentException("CreditDAO cannot be null");
        }
        this.creditDAO = creditDAO;
        this.executor = Executors.newSingleThreadExecutor();
    }

    public void insert(Credit credit, CategoryRepository.OnResultListener<Long> listener) {
        executor.execute(() -> {
            try {
                if (credit == null || credit.getCustomerId() <= 0 || credit.getTotalAmount() <= 0) {
                    if (listener != null) listener.onError("Invalid credit record details");
                    return;
                }
                long id = creditDAO.insert(credit);
                if (id != -1) {
                    if (listener != null) listener.onSuccess(id);
                } else {
                    if (listener != null) listener.onError("Failed to insert credit record");
                }
            } catch (Exception e) {
                if (listener != null) listener.onError(e.getMessage());
            }
        });
    }

    public LiveData<List<Credit>> getAll() {
        MutableLiveData<List<Credit>> data = new MutableLiveData<>();
        executor.execute(() -> data.postValue(creditDAO.getAll()));
        return data;
    }

    public LiveData<List<Credit>> getByCustomerId(long customerId) {
        MutableLiveData<List<Credit>> data = new MutableLiveData<>();
        executor.execute(() -> data.postValue(creditDAO.getByCustomerId(customerId)));
        return data;
    }
}
