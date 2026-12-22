package com.kioskkeeper.app.repositories;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.kioskkeeper.app.dao.PaymentDAO;
import com.kioskkeeper.app.models.Payment;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PaymentRepository {
    private final PaymentDAO paymentDAO;
    private final ExecutorService executor;

    public PaymentRepository(PaymentDAO paymentDAO) {
        if (paymentDAO == null) {
            throw new IllegalArgumentException("PaymentDAO cannot be null");
        }
        this.paymentDAO = paymentDAO;
        this.executor = Executors.newSingleThreadExecutor();
    }

    public void insert(Payment payment, CategoryRepository.OnResultListener<Long> listener) {
        executor.execute(() -> {
            try {
                if (payment == null || payment.getCreditId() <= 0 || payment.getAmount() <= 0) {
                    if (listener != null) listener.onError("Invalid payment details");
                    return;
                }
                long id = paymentDAO.insert(payment);
                if (id != -1) {
                    if (listener != null) listener.onSuccess(id);
                } else {
                    if (listener != null) listener.onError("Failed to record payment");
                }
            } catch (Exception e) {
                if (listener != null) listener.onError(e.getMessage());
            }
        });
    }

    public void recordPaymentTransaction(long customerId, double amount, String method, String note, CategoryRepository.OnResultListener<Boolean> listener) {
        executor.execute(() -> {
            try {
                if (customerId <= 0 || amount <= 0) {
                    if (listener != null) listener.onError("Invalid customer or payment amount");
                    return;
                }
                boolean success = paymentDAO.recordPaymentTransaction(customerId, amount, method, note);
                if (success) {
                    if (listener != null) listener.onSuccess(true);
                } else {
                    if (listener != null) listener.onError("Failed to process payment transaction");
                }
            } catch (Exception e) {
                if (listener != null) listener.onError(e.getMessage());
            }
        });
    }

    public LiveData<List<Payment>> getAll() {
        MutableLiveData<List<Payment>> data = new MutableLiveData<>();
        executor.execute(() -> data.postValue(paymentDAO.getAll()));
        return data;
    }

    public LiveData<List<Payment>> getByCreditId(long creditId) {
        MutableLiveData<List<Payment>> data = new MutableLiveData<>();
        executor.execute(() -> data.postValue(paymentDAO.getByCreditId(creditId)));
        return data;
    }
}
