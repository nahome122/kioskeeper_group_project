package com.kioskkeeper.app.models;

public class Setting {

    private int id;
    private String settingKey;
    private String settingValue;

    public Setting() {
    }

    public Setting(String settingKey, String settingValue) {
        setSettingKey(settingKey);
        this.settingValue = settingValue;
    }

    public Setting(int id, String settingKey, String settingValue) {
        this.id = id;
        setSettingKey(settingKey);
        this.settingValue = settingValue;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setId(long id) {
        this.id = (int) id;
    }

    public String getSettingKey() {
        return settingKey;
    }

    public void setSettingKey(String settingKey) {
        if (settingKey == null || settingKey.trim().isEmpty()) {
            throw new IllegalArgumentException("Setting key cannot be null or empty.");
        }
        this.settingKey = settingKey.trim();
    }

    public String getSettingValue() {
        return settingValue;
    }

    public void setSettingValue(String settingValue) {
        this.settingValue = settingValue;
    }
}
