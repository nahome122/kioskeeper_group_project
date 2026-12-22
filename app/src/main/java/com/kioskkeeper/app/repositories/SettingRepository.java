package com.kioskkeeper.app.repositories;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.kioskkeeper.app.dao.SettingDAO;
import com.kioskkeeper.app.models.Setting;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SettingRepository {
    private final SettingDAO settingDAO;
    private final ExecutorService executor;

    public SettingRepository(SettingDAO settingDAO) {
        if (settingDAO == null) {
            throw new IllegalArgumentException("SettingDAO cannot be null");
        }
        this.settingDAO = settingDAO;
        this.executor = Executors.newSingleThreadExecutor();
    }

    public void saveSetting(String key, String value, CategoryRepository.OnResultListener<Boolean> listener) {
        executor.execute(() -> {
            try {
                if (key == null || key.trim().isEmpty()) {
                    if (listener != null) listener.onError("Setting key cannot be empty");
                    return;
                }
                boolean success = settingDAO.saveSetting(key, value);
                if (success) {
                    if (listener != null) listener.onSuccess(true);
                } else {
                    if (listener != null) listener.onError("Failed to save setting");
                }
            } catch (Exception e) {
                if (listener != null) listener.onError(e.getMessage());
            }
        });
    }

    public LiveData<List<Setting>> getAll() {
        MutableLiveData<List<Setting>> data = new MutableLiveData<>();
        executor.execute(() -> data.postValue(settingDAO.getAll()));
        return data;
    }

    public void getByKey(String key, CategoryRepository.OnResultListener<Setting> listener) {
        executor.execute(() -> {
            try {
                Setting setting = settingDAO.getByKey(key);
                if (setting != null) {
                    if (listener != null) listener.onSuccess(setting);
                } else {
                    if (listener != null) listener.onError("Setting not found");
                }
            } catch (Exception e) {
                if (listener != null) listener.onError(e.getMessage());
            }
        });
    }
}
