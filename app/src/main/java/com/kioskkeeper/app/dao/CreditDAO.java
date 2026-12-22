package com.kioskkeeper.app.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.kioskkeeper.app.database.DatabaseHelper;
import com.kioskkeeper.app.models.Credit;

import java.util.ArrayList;
import java.util.List;

public class CreditDAO {

    private static final String TAG = "CreditDAO";
    private final DatabaseHelper dbHelper;

    public CreditDAO(DatabaseHelper dbHelper) {
        if (dbHelper == null) {
            throw new IllegalArgumentException("DatabaseHelper cannot be null.");
        }
        this.dbHelper = dbHelper;
    }

    public long insert(Credit credit) {
        if (credit == null || credit.getCustomerId() <= 0) {
            Log.e(TAG, "Invalid credit record for insert");
            return -1;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("customer_id", credit.getCustomerId());
        if (credit.getSaleId() != null && credit.getSaleId() > 0) {
            values.put("sale_id", credit.getSaleId());
        } else {
            values.putNull("sale_id");
        }
        values.put("total_amount", credit.getTotalAmount());
        values.put("paid_amount", credit.getPaidAmount());
        values.put("remaining_amount", credit.getRemainingAmount());
        values.put("credit_date", credit.getCreditDate() != null ? credit.getCreditDate() : String.valueOf(System.currentTimeMillis()));
        values.put("status", credit.getStatus() != null ? credit.getStatus() : "UNPAID");

        long id = db.insert(DatabaseHelper.TABLE_CREDITS, null, values);
        if (id != -1) {
            credit.setId(id);
        }
        return id;
    }

    public Credit getById(long id) {
        if (id <= 0) return null;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT id, customer_id, sale_id, total_amount, paid_amount, remaining_amount, credit_date, status " +
                "FROM " + DatabaseHelper.TABLE_CREDITS + " WHERE id = ? LIMIT 1";

        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(id)})) {
            if (cursor != null && cursor.moveToFirst()) {
                return mapCursorToCredit(cursor);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting Credit by ID: " + id, e);
        }
        return null;
    }

    public List<Credit> getAll() {
        List<Credit> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT id, customer_id, sale_id, total_amount, paid_amount, remaining_amount, credit_date, status " +
                "FROM " + DatabaseHelper.TABLE_CREDITS + " ORDER BY id DESC";

        try (Cursor cursor = db.rawQuery(sql, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(mapCursorToCredit(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting all credits", e);
        }
        return list;
    }

    public List<Credit> getByCustomerId(long customerId) {
        List<Credit> list = new ArrayList<>();
        if (customerId <= 0) return list;

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT id, customer_id, sale_id, total_amount, paid_amount, remaining_amount, credit_date, status " +
                "FROM " + DatabaseHelper.TABLE_CREDITS + " WHERE customer_id = ? ORDER BY id DESC";

        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(customerId)})) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(mapCursorToCredit(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting credits for customer ID: " + customerId, e);
        }
        return list;
    }

    public List<Credit> getOutstandingCredits() {
        List<Credit> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT id, customer_id, sale_id, total_amount, paid_amount, remaining_amount, credit_date, status " +
                "FROM " + DatabaseHelper.TABLE_CREDITS + " WHERE status != 'PAID' AND remaining_amount > 0 ORDER BY id ASC";

        try (Cursor cursor = db.rawQuery(sql, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(mapCursorToCredit(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting outstanding credits", e);
        }
        return list;
    }

    public double calculateRemainingBalance(long customerId) {
        if (customerId <= 0) return 0.0;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT SUM(remaining_amount) FROM " + DatabaseHelper.TABLE_CREDITS + " WHERE customer_id = ? AND status != 'PAID'";

        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(customerId)})) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getDouble(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error calculating remaining credit balance for customer ID: " + customerId, e);
        }
        return 0.0;
    }

    public int update(Credit credit) {
        if (credit == null || credit.getId() <= 0) return 0;

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("customer_id", credit.getCustomerId());
        if (credit.getSaleId() != null && credit.getSaleId() > 0) {
            values.put("sale_id", credit.getSaleId());
        } else {
            values.putNull("sale_id");
        }
        values.put("total_amount", credit.getTotalAmount());
        values.put("paid_amount", credit.getPaidAmount());
        values.put("remaining_amount", credit.getRemainingAmount());
        values.put("credit_date", credit.getCreditDate());
        values.put("status", credit.getStatus());

        return db.update(DatabaseHelper.TABLE_CREDITS, values, "id = ?", new String[]{String.valueOf(credit.getId())});
    }

    public int delete(long id) {
        if (id <= 0) return 0;
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(DatabaseHelper.TABLE_CREDITS, "id = ?", new String[]{String.valueOf(id)});
    }

    private Credit mapCursorToCredit(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        long customerId = cursor.getLong(cursor.getColumnIndexOrThrow("customer_id"));
        Long saleId = cursor.isNull(cursor.getColumnIndexOrThrow("sale_id")) ? null : cursor.getLong(cursor.getColumnIndexOrThrow("sale_id"));
        double totalAmount = cursor.getDouble(cursor.getColumnIndexOrThrow("total_amount"));
        double paidAmount = cursor.getDouble(cursor.getColumnIndexOrThrow("paid_amount"));
        double remainingAmount = cursor.getDouble(cursor.getColumnIndexOrThrow("remaining_amount"));
        String creditDate = cursor.getString(cursor.getColumnIndexOrThrow("credit_date"));
        String status = cursor.getString(cursor.getColumnIndexOrThrow("status"));

        return new Credit((int) id, (int) customerId, saleId != null ? saleId.intValue() : null, totalAmount, paidAmount, remainingAmount, creditDate, status);
    }
}
