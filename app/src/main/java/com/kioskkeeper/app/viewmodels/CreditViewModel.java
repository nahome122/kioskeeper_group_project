package com.kioskkeeper.app.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.kioskkeeper.app.database.DatabaseHelper;
import com.kioskkeeper.app.models.Credit;
import com.kioskkeeper.app.repositories.CategoryRepository;
import com.kioskkeeper.app.repositories.CreditRepository;

import java.util.List;

public class CreditViewModel extends AndroidViewModel {
    private final CreditRepository repository;
    private final LiveData<List<Credit>> credits;
    private final MutableLiveData<String> errorState = new MutableLiveData<>();
    private final MutableLiveData<String> successState = new MutableLiveData<>();

    public CreditViewModel(@NonNull Application application) {
        super(application);
        DatabaseHelper dbHelper = DatabaseHelper.getInstance(application);
        repository = new CreditRepository(dbHelper.getCreditDAO());
        credits = repository.getAll();
    }

    public LiveData<List<Credit>> getCredits() {
        return credits;
    }

    public LiveData<String> getErrorState() {
        return errorState;
    }

    public LiveData<String> getSuccessState() {
        return successState;
    }

    public void addCredit(Credit credit) {
        repository.insert(credit, new CategoryRepository.OnResultListener<Long>() {
            @Override
            public void onSuccess(Long result) {
                successState.postValue("Credit record added successfully");
            }

            @Override
            public void onError(String error) {
                errorState.postValue(error);
            }
        });
    }
}
