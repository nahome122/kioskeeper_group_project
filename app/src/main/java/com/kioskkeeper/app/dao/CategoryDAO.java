package com.kioskkeeper.app.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.kioskkeeper.app.database.DatabaseHelper;
import com.kioskkeeper.app.models.Category;

import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {

    private static final String TAG = "CategoryDAO";
    private final DatabaseHelper dbHelper;

    public CategoryDAO(DatabaseHelper dbHelper) {
        if (dbHelper == null) {
            throw new IllegalArgumentException("DatabaseHelper cannot be null.");
        }
        this.dbHelper = dbHelper;
    }

    public long insert(Category category) {
        if (category == null || category.getName() == null || category.getName().trim().isEmpty()) {
            Log.e(TAG, "Cannot insert null or empty category name.");
            return -1;
        }

        if (checkCategoryExists(category.getName().trim())) {
            Log.w(TAG, "Category with name '" + category.getName() + "' already exists.");
            return -1;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", category.getName().trim());
        values.put("description", category.getDescription());

        long id = db.insert(DatabaseHelper.TABLE_CATEGORIES, null, values);
        if (id != -1) {
            category.setId(id);
        }
        return id;
    }

    public Category getById(long id) {
        if (id <= 0) return null;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT id, name, description FROM " + DatabaseHelper.TABLE_CATEGORIES + " WHERE id = ? LIMIT 1";

        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(id)})) {
            if (cursor != null && cursor.moveToFirst()) {
                long catId = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                String description = cursor.getString(cursor.getColumnIndexOrThrow("description"));
                return new Category(catId, name, description);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting category by ID: " + id, e);
        }
        return null;
    }

    public List<Category> getAll() {
        List<Category> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT id, name, description FROM " + DatabaseHelper.TABLE_CATEGORIES + " ORDER BY name ASC";

        try (Cursor cursor = db.rawQuery(sql, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                    String description = cursor.getString(cursor.getColumnIndexOrThrow("description"));
                    list.add(new Category(id, name, description));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error fetching all categories", e);
        }
        return list;
    }

    public int update(Category category) {
        if (category == null || category.getId() <= 0) return 0;

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", category.getName().trim());
        values.put("description", category.getDescription());

        return db.update(DatabaseHelper.TABLE_CATEGORIES, values, "id = ?", new String[]{String.valueOf(category.getId())});
    }

    public int delete(long id) {
        if (id <= 0) return 0;
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(DatabaseHelper.TABLE_CATEGORIES, "id = ?", new String[]{String.valueOf(id)});
    }

    public List<Category> search(String query) {
        List<Category> list = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            return getAll();
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT id, name, description FROM " + DatabaseHelper.TABLE_CATEGORIES + " WHERE name LIKE ? ORDER BY name ASC";

        try (Cursor cursor = db.rawQuery(sql, new String[]{"%" + query.trim() + "%"})) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                    String description = cursor.getString(cursor.getColumnIndexOrThrow("description"));
                    list.add(new Category(id, name, description));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error searching categories with query: " + query, e);
        }
        return list;
    }

    public boolean checkCategoryExists(String name) {
        if (name == null || name.trim().isEmpty()) return false;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT 1 FROM " + DatabaseHelper.TABLE_CATEGORIES + " WHERE name = ? LIMIT 1";
        try (Cursor cursor = db.rawQuery(sql, new String[]{name.trim()})) {
            return cursor != null && cursor.moveToFirst();
        } catch (Exception e) {
            Log.e(TAG, "Error checking category existence", e);
            return false;
        }
    }
}
