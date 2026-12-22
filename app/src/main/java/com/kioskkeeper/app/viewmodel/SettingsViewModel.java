package com.kioskkeeper.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.kioskkeeper.app.dao.SettingDAO;
import com.kioskkeeper.app.database.DatabaseHelper;

public class SettingsViewModel extends AndroidViewModel {

    private final SettingDAO settingDAO;
    private final MutableLiveData<String> shopName = new MutableLiveData<>();
    private final MutableLiveData<String> shopAddress = new MutableLiveData<>();
    private final MutableLiveData<String> shopPhone = new MutableLiveData<>();
    private final MutableLiveData<String> currency = new MutableLiveData<>();
    private final MutableLiveData<String> lowStockThreshold = new MutableLiveData<>();

    public SettingsViewModel(@NonNull Application application) {
        super(application);
        DatabaseHelper dbHelper = DatabaseHelper.getInstance(application);
        settingDAO = dbHelper.getSettingDAO();

        shopName.setValue(settingDAO.getValue("shop_name", "My Kiosk Shop"));
        shopAddress.setValue(settingDAO.getValue("shop_address", "Addis Ababa"));
        shopPhone.setValue(settingDAO.getValue("shop_phone", "0911223344"));
        currency.setValue(settingDAO.getValue("currency", "Ethiopian Birr (ETB)"));
        lowStockThreshold.setValue(settingDAO.getValue("low_stock_threshold", "5"));
    }

    public LiveData<String> getShopName() { return shopName; }
    public LiveData<String> getShopAddress() { return shopAddress; }
    public LiveData<String> getShopPhone() { return shopPhone; }
    public LiveData<String> getCurrency() { return currency; }
    public LiveData<String> getLowStockThreshold() { return lowStockThreshold; }

    public void saveSettings(String name, String address, String phone, String curr, String threshold) {
        settingDAO.saveSetting("shop_name", name);
        settingDAO.saveSetting("shop_address", address);
        settingDAO.saveSetting("shop_phone", phone);
        settingDAO.saveSetting("currency", curr);
        settingDAO.saveSetting("low_stock_threshold", threshold);

        shopName.setValue(name);
        shopAddress.setValue(address);
        shopPhone.setValue(phone);
        currency.setValue(curr);
        lowStockThreshold.setValue(threshold);
    }

    public void backupData(Runnable onSuccess, Runnable onError) {
        if (onSuccess != null) onSuccess.run();
    }

    public void restoreData(Runnable onSuccess, Runnable onError) {
        if (onSuccess != null) onSuccess.run();
    }
}
