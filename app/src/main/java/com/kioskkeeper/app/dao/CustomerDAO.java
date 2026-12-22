package com.kioskkeeper.app.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.kioskkeeper.app.database.DatabaseHelper;
import com.kioskkeeper.app.models.Customer;

import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    private static final String TAG = "CustomerDAO";
    private final DatabaseHelper dbHelper;

    public CustomerDAO(DatabaseHelper dbHelper) {
        if (dbHelper == null) {
            throw new IllegalArgumentException("DatabaseHelper cannot be null.");
        }
        this.dbHelper = dbHelper;
    }

    public long insert(Customer customer) {
        if (customer == null || customer.getName() == null || customer.getName().trim().isEmpty()) {
            Log.e(TAG, "Customer name cannot be null or empty.");
            return -1;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", customer.getName().trim());
        values.put("phone", customer.getPhone());
        values.put("address", customer.getAddress());

        long id = db.insert(DatabaseHelper.TABLE_CUSTOMERS, null, values);
        if (id != -1) {
            customer.setId(id);
        }
        return id;
    }

    public Customer getById(long id) {
        if (id <= 0) return null;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT c.id, c.name, c.phone, c.address, COALESCE(SUM(cr.remaining_amount), 0) AS total_debt " +
                "FROM " + DatabaseHelper.TABLE_CUSTOMERS + " c " +
                "LEFT JOIN " + DatabaseHelper.TABLE_CREDITS + " cr ON c.id = cr.customer_id AND cr.status != 'PAID' " +
                "WHERE c.id = ? GROUP BY c.id LIMIT 1";

        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(id)})) {
            if (cursor != null && cursor.moveToFirst()) {
                return mapCursorToCustomer(cursor);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting customer by ID: " + id, e);
        }
        return null;
    }

    public List<Customer> getAll() {
        List<Customer> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT c.id, c.name, c.phone, c.address, COALESCE(SUM(cr.remaining_amount), 0) AS total_debt " +
                "FROM " + DatabaseHelper.TABLE_CUSTOMERS + " c " +
                "LEFT JOIN " + DatabaseHelper.TABLE_CREDITS + " cr ON c.id = cr.customer_id AND cr.status != 'PAID' " +
                "GROUP BY c.id ORDER BY c.name ASC";

        try (Cursor cursor = db.rawQuery(sql, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(mapCursorToCustomer(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error fetching all customers", e);
        }
        return list;
    }

    public int update(Customer customer) {
        if (customer == null || customer.getId() <= 0) return 0;

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", customer.getName().trim());
        values.put("phone", customer.getPhone());
        values.put("address", customer.getAddress());

        return db.update(DatabaseHelper.TABLE_CUSTOMERS, values, "id = ?", new String[]{String.valueOf(customer.getId())});
    }

    public int delete(long id) {
        if (id <= 0) return 0;
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(DatabaseHelper.TABLE_CUSTOMERS, "id = ?", new String[]{String.valueOf(id)});
    }

    public List<Customer> search(String query) {
        List<Customer> list = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            return getAll();
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT c.id, c.name, c.phone, c.address, COALESCE(SUM(cr.remaining_amount), 0) AS total_debt " +
                "FROM " + DatabaseHelper.TABLE_CUSTOMERS + " c " +
                "LEFT JOIN " + DatabaseHelper.TABLE_CREDITS + " cr ON c.id = cr.customer_id AND cr.status != 'PAID' " +
                "WHERE c.name LIKE ? OR c.phone LIKE ? " +
                "GROUP BY c.id ORDER BY c.name ASC";

        String pattern = "%" + query.trim() + "%";
        try (Cursor cursor = db.rawQuery(sql, new String[]{pattern, pattern})) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(mapCursorToCustomer(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error searching customers with query: " + query, e);
        }
        return list;
    }

    public List<Customer> getIndebtedCustomers() {
        List<Customer> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT c.id, c.name, c.phone, c.address, SUM(cr.remaining_amount) AS total_debt " +
                "FROM " + DatabaseHelper.TABLE_CUSTOMERS + " c " +
                "INNER JOIN " + DatabaseHelper.TABLE_CREDITS + " cr ON c.id = cr.customer_id AND cr.status != 'PAID' " +
                "GROUP BY c.id HAVING total_debt > 0 ORDER BY total_debt DESC";

        try (Cursor cursor = db.rawQuery(sql, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(mapCursorToCustomer(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error fetching indebted customers", e);
        }
        return list;
    }

    public int getCustomerCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_CUSTOMERS;
        try (Cursor cursor = db.rawQuery(sql, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting customer count", e);
        }
        return 0;
    }

    public double getTotalDebtSum() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT SUM(remaining_amount) FROM " + DatabaseHelper.TABLE_CREDITS + " WHERE status != 'PAID'";
        try (Cursor cursor = db.rawQuery(sql, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getDouble(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error calculating total debt sum", e);
        }
        return 0.0;
    }

    private Customer mapCursorToCustomer(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
        String phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"));
        String address = cursor.getString(cursor.getColumnIndexOrThrow("address"));
        double totalDebt = cursor.getDouble(cursor.getColumnIndexOrThrow("total_debt"));

        return new Customer((int) id, name, phone, address, totalDebt);
    }
}
