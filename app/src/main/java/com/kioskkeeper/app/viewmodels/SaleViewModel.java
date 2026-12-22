package com.kioskkeeper.app.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.kioskkeeper.app.database.DatabaseHelper;
import com.kioskkeeper.app.models.Sale;
import com.kioskkeeper.app.models.SaleItem;
import com.kioskkeeper.app.repositories.CategoryRepository;
import com.kioskkeeper.app.repositories.SaleRepository;

import java.util.List;

public class SaleViewModel extends AndroidViewModel {
    private final SaleRepository repository;
    private final LiveData<List<Sale>> recentSales;
    private final MutableLiveData<String> errorState = new MutableLiveData<>();
    private final MutableLiveData<String> successState = new MutableLiveData<>();

    public SaleViewModel(@NonNull Application application) {
        super(application);
        DatabaseHelper dbHelper = DatabaseHelper.getInstance(application);
        repository = new SaleRepository(dbHelper.getSaleDAO());
        recentSales = repository.getRecentSales(20);
    }

    public LiveData<List<Sale>> getRecentSales() {
        return recentSales;
    }

    public LiveData<String> getErrorState() {
        return errorState;
    }

    public LiveData<String> getSuccessState() {
        return successState;
    }

    public void recordSale(Sale sale, List<SaleItem> items) {
        repository.recordSaleTransaction(sale, items, new CategoryRepository.OnResultListener<Boolean>() {
            @Override
            public void onSuccess(Boolean result) {
                successState.postValue("Sale recorded successfully");
            }

            @Override
            public void onError(String error) {
                errorState.postValue(error);
            }
        });
    }
}
