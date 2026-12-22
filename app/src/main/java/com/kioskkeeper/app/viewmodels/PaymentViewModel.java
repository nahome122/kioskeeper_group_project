package com.kioskkeeper.app.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.kioskkeeper.app.database.DatabaseHelper;
import com.kioskkeeper.app.models.Payment;
import com.kioskkeeper.app.repositories.CategoryRepository;
import com.kioskkeeper.app.repositories.PaymentRepository;

import java.util.List;

public class PaymentViewModel extends AndroidViewModel {
    private final PaymentRepository repository;
    private final LiveData<List<Payment>> payments;
    private final MutableLiveData<String> errorState = new MutableLiveData<>();
    private final MutableLiveData<String> successState = new MutableLiveData<>();

    public PaymentViewModel(@NonNull Application application) {
        super(application);
        DatabaseHelper dbHelper = DatabaseHelper.getInstance(application);
        repository = new PaymentRepository(dbHelper.getPaymentDAO());
        payments = repository.getAll();
    }

    public LiveData<List<Payment>> getPayments() {
        return payments;
    }

    public LiveData<String> getErrorState() {
        return errorState;
    }

    public LiveData<String> getSuccessState() {
        return successState;
    }

    public void recordPayment(long customerId, double amount, String method, String note) {
        repository.recordPaymentTransaction(customerId, amount, method, note, new CategoryRepository.OnResultListener<Boolean>() {
            @Override
            public void onSuccess(Boolean result) {
                successState.postValue("Payment recorded successfully");
            }

            @Override
            public void onError(String error) {
                errorState.postValue(error);
            }
        });
    }
}
