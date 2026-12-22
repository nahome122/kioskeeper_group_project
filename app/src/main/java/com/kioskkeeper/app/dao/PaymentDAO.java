package com.kioskkeeper.app.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.kioskkeeper.app.database.DatabaseHelper;
import com.kioskkeeper.app.models.Credit;
import com.kioskkeeper.app.models.Payment;

import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {

    private static final String TAG = "PaymentDAO";
    private final DatabaseHelper dbHelper;

    public PaymentDAO(DatabaseHelper dbHelper) {
        if (dbHelper == null) {
            throw new IllegalArgumentException("DatabaseHelper cannot be null.");
        }
        this.dbHelper = dbHelper;
    }

    public long insert(Payment payment) {
        if (payment == null || payment.getCreditId() <= 0 || payment.getAmount() <= 0) {
            Log.e(TAG, "Invalid payment details for insert");
            return -1;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("credit_id", payment.getCreditId());
        values.put("amount", payment.getAmount());
        values.put("payment_date", payment.getPaymentDate() != null ? payment.getPaymentDate() : String.valueOf(System.currentTimeMillis()));
        values.put("note", payment.getNote());

        long id = db.insert(DatabaseHelper.TABLE_PAYMENTS, null, values);
        if (id != -1) {
            payment.setId(id);
        }
        return id;
    }

    public Payment getById(long id) {
        if (id <= 0) return null;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT id, credit_id, amount, payment_date, note FROM " +
                DatabaseHelper.TABLE_PAYMENTS + " WHERE id = ? LIMIT 1";

        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(id)})) {
            if (cursor != null && cursor.moveToFirst()) {
                return mapCursorToPayment(cursor);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting Payment by ID: " + id, e);
        }
        return null;
    }

    public List<Payment> getByCreditId(long creditId) {
        List<Payment> list = new ArrayList<>();
        if (creditId <= 0) return list;

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT id, credit_id, amount, payment_date, note FROM " +
                DatabaseHelper.TABLE_PAYMENTS + " WHERE credit_id = ? ORDER BY id DESC";

        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(creditId)})) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(mapCursorToPayment(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting payments for credit ID: " + creditId, e);
        }
        return list;
    }

    public List<Payment> getAll() {
        List<Payment> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT id, credit_id, amount, payment_date, note FROM " +
                DatabaseHelper.TABLE_PAYMENTS + " ORDER BY id DESC";

        try (Cursor cursor = db.rawQuery(sql, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(mapCursorToPayment(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting all payments", e);
        }
        return list;
    }

    public int delete(long id) {
        if (id <= 0) return 0;
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(DatabaseHelper.TABLE_PAYMENTS, "id = ?", new String[]{String.valueOf(id)});
    }

    public boolean recordPaymentTransaction(long customerId, double amount, String method, String note) {
        if (customerId <= 0 || amount <= 0) {
            Log.e(TAG, "Invalid customerId (" + customerId + ") or payment amount (" + amount + ")");
            return false;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            // Fetch unpaid / partial credits for customer ordered by ID / date ASC
            String selectCreditsSql = "SELECT id, customer_id, sale_id, total_amount, paid_amount, remaining_amount, credit_date, status " +
                    "FROM " + DatabaseHelper.TABLE_CREDITS + " WHERE customer_id = ? AND status != 'PAID' ORDER BY id ASC";

            List<Credit> creditsToPay = new ArrayList<>();
            double totalRemainingForCustomer = 0.0;

            try (Cursor cursor = db.rawQuery(selectCreditsSql, new String[]{String.valueOf(customerId)})) {
                if (cursor != null && cursor.moveToFirst()) {
                    do {
                        long creditId = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
                        Long saleId = cursor.isNull(cursor.getColumnIndexOrThrow("sale_id")) ? null : cursor.getLong(cursor.getColumnIndexOrThrow("sale_id"));
                        double totalAmt = cursor.getDouble(cursor.getColumnIndexOrThrow("total_amount"));
                        double paidAmt = cursor.getDouble(cursor.getColumnIndexOrThrow("paid_amount"));
                        double remAmt = cursor.getDouble(cursor.getColumnIndexOrThrow("remaining_amount"));
                        String cDate = cursor.getString(cursor.getColumnIndexOrThrow("credit_date"));
                        String status = cursor.getString(cursor.getColumnIndexOrThrow("status"));

                        totalRemainingForCustomer += remAmt;
                        creditsToPay.add(new Credit((int) creditId, (int) customerId, saleId != null ? saleId.intValue() : null, totalAmt, paidAmt, remAmt, cDate, status));
                    } while (cursor.moveToNext());
                }
            }

            // Reject payment if greater than total outstanding debt
            if (amount > totalRemainingForCustomer) {
                Log.e(TAG, "Payment amount (" + amount + ") exceeds customer's total remaining debt (" + totalRemainingForCustomer + "). Transaction rejected.");
                return false;
            }

            double paymentToDistribute = amount;
            long now = System.currentTimeMillis();

            for (Credit credit : creditsToPay) {
                if (paymentToDistribute <= 0) break;

                double applyAmt = Math.min(paymentToDistribute, credit.getRemainingAmount());
                double newPaid = credit.getPaidAmount() + applyAmt;
                double newRemaining = credit.getRemainingAmount() - applyAmt;
                String newStatus = newRemaining <= 0.001 ? "PAID" : "PARTIAL";

                // Update Credit Record in DB
                ContentValues cv = new ContentValues();
                cv.put("paid_amount", newPaid);
                cv.put("remaining_amount", newRemaining);
                cv.put("status", newStatus);
                db.update(DatabaseHelper.TABLE_CREDITS, cv, "id = ?", new String[]{String.valueOf(credit.getId())});

                // Insert Payment Record in DB
                ContentValues pcv = new ContentValues();
                pcv.put("credit_id", credit.getId());
                pcv.put("amount", applyAmt);
                pcv.put("payment_date", String.valueOf(now));
                pcv.put("note", note != null ? note : ("Method: " + method));
                db.insertOrThrow(DatabaseHelper.TABLE_PAYMENTS, null, pcv);

                paymentToDistribute -= applyAmt;
            }

            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error recording payment transaction, rolling back", e);
            return false;
        } finally {
            db.endTransaction();
        }
    }

    private Payment mapCursorToPayment(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        long creditId = cursor.getLong(cursor.getColumnIndexOrThrow("credit_id"));
        double amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount"));
        String paymentDate = cursor.getString(cursor.getColumnIndexOrThrow("payment_date"));
        String note = cursor.getString(cursor.getColumnIndexOrThrow("note"));

        return new Payment((int) id, (int) creditId, amount, paymentDate, note);
    }
}
