package com.kioskkeeper.app.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.kioskkeeper.app.database.DatabaseHelper;
import com.kioskkeeper.app.models.Setting;

import java.util.ArrayList;
import java.util.List;

public class SettingDAO {

    private static final String TAG = "SettingDAO";
    private final DatabaseHelper dbHelper;

    public SettingDAO(DatabaseHelper dbHelper) {
        if (dbHelper == null) {
            throw new IllegalArgumentException("DatabaseHelper cannot be null.");
        }
        this.dbHelper = dbHelper;
    }

    public boolean saveSetting(String key, String value) {
        if (key == null || key.trim().isEmpty()) {
            Log.e(TAG, "Setting key cannot be null or empty.");
            return false;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("setting_key", key.trim());
        cv.put("setting_value", value);

        long result = db.insertWithOnConflict(DatabaseHelper.TABLE_SETTINGS, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
        return result != -1;
    }

    public boolean updateSetting(String key, String value) {
        return saveSetting(key, value);
    }

    public Setting getByKey(String key) {
        if (key == null || key.trim().isEmpty()) return null;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT id, setting_key, setting_value FROM " + DatabaseHelper.TABLE_SETTINGS + " WHERE setting_key = ? LIMIT 1";

        try (Cursor cursor = db.rawQuery(sql, new String[]{key.trim()})) {
            if (cursor != null && cursor.moveToFirst()) {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
                String sKey = cursor.getString(cursor.getColumnIndexOrThrow("setting_key"));
                String sVal = cursor.getString(cursor.getColumnIndexOrThrow("setting_value"));
                return new Setting((int) id, sKey, sVal);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting setting by key: " + key, e);
        }
        return null;
    }

    public String getValue(String key, String defaultValue) {
        Setting setting = getByKey(key);
        return setting != null && setting.getSettingValue() != null ? setting.getSettingValue() : defaultValue;
    }

    public List<Setting> getAll() {
        List<Setting> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT id, setting_key, setting_value FROM " + DatabaseHelper.TABLE_SETTINGS + " ORDER BY setting_key ASC";

        try (Cursor cursor = db.rawQuery(sql, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
                    String sKey = cursor.getString(cursor.getColumnIndexOrThrow("setting_key"));
                    String sVal = cursor.getString(cursor.getColumnIndexOrThrow("setting_value"));
                    list.add(new Setting((int) id, sKey, sVal));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting all settings", e);
        }
        return list;
    }

    public int delete(String key) {
        if (key == null || key.trim().isEmpty()) return 0;
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(DatabaseHelper.TABLE_SETTINGS, "setting_key = ?", new String[]{key.trim()});
    }
}
