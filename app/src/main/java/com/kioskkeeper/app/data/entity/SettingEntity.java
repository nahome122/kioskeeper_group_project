package com.kioskkeeper.app.data.entity;

import com.kioskkeeper.app.models.Setting;

public class SettingEntity extends Setting {

    public SettingEntity() {
    }

    public SettingEntity(String settingKey, String settingValue) {
        super(settingKey, settingValue);
    }

    public SettingEntity(long id, String settingKey, String settingValue) {
        super((int) id, settingKey, settingValue);
    }
}
