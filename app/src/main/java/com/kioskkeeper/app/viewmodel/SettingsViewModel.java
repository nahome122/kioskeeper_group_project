package com.kioskkeeper.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.kioskkeeper.app.repository.KioskRepository;

public class SettingsViewModel extends AndroidViewModel {

    private final KioskRepository repository;
    private final MutableLiveData<String> shopName = new MutableLiveData<>("My Kiosk Shop");
    private final MutableLiveData<String> currency = new MutableLiveData<>("Birr (ETB)");

    public SettingsViewModel(@NonNull Application application) {
        super(application);
        repository = new KioskRepository(application);
    }

    public LiveData<String> getShopName() {
        return shopName;
    }

    public LiveData<String> getCurrency() {
        return currency;
    }

    public void backupData(Runnable onSuccess, Runnable onError) {
        // Local database backup logic simulation
        if (onSuccess != null) {
            onSuccess.run();
        }
    }
}
