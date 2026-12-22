package com.kioskkeeper.app.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.kioskkeeper.app.database.DatabaseHelper;
import com.kioskkeeper.app.models.Setting;
import com.kioskkeeper.app.repositories.CategoryRepository;
import com.kioskkeeper.app.repositories.SettingRepository;

import java.util.List;

public class SettingViewModel extends AndroidViewModel {
    private final SettingRepository repository;
    private final LiveData<List<Setting>> settings;
    private final MutableLiveData<String> errorState = new MutableLiveData<>();
    private final MutableLiveData<String> successState = new MutableLiveData<>();

    public SettingViewModel(@NonNull Application application) {
        super(application);
        DatabaseHelper dbHelper = DatabaseHelper.getInstance(application);
        repository = new SettingRepository(dbHelper.getSettingDAO());
        settings = repository.getAll();
    }

    public LiveData<List<Setting>> getSettings() {
        return settings;
    }

    public LiveData<String> getErrorState() {
        return errorState;
    }

    public LiveData<String> getSuccessState() {
        return successState;
    }

    public void saveSetting(String key, String value) {
        repository.saveSetting(key, value, new CategoryRepository.OnResultListener<Boolean>() {
            @Override
            public void onSuccess(Boolean result) {
                successState.postValue("Setting saved successfully");
            }

            @Override
            public void onError(String error) {
                errorState.postValue(error);
            }
        });
    }
}
