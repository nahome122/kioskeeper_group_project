package com.kioskkeeper.app.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.kioskkeeper.app.database.DatabaseHelper;
import com.kioskkeeper.app.models.Sale;
import com.kioskkeeper.app.models.SaleItem;

import java.util.ArrayList;
import java.util.List;

public class SaleDAO {

    private static final String TAG = "SaleDAO";
    private final DatabaseHelper dbHelper;

    public SaleDAO(DatabaseHelper dbHelper) {
        if (dbHelper == null) {
            throw new IllegalArgumentException("DatabaseHelper cannot be null.");
        }
        this.dbHelper = dbHelper;
    }

    public long insert(Sale sale) {
        if (sale == null) return -1;
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = createContentValuesFromSale(sale);
        long id = db.insert(DatabaseHelper.TABLE_SALES, null, values);
        if (id != -1) {
            sale.setId(id);
        }
        return id;
    }

    public Sale getById(long id) {
        if (id <= 0) return null;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT id, customer_id, total_amount, paid_amount, sale_date, payment_status FROM " +
                DatabaseHelper.TABLE_SALES + " WHERE id = ? LIMIT 1";

        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(id)})) {
            if (cursor != null && cursor.moveToFirst()) {
                return mapCursorToSale(cursor);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting Sale by ID: " + id, e);
        }
        return null;
    }

    public List<Sale> getAll() {
        List<Sale> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT id, customer_id, total_amount, paid_amount, sale_date, payment_status FROM " +
                DatabaseHelper.TABLE_SALES + " ORDER BY id DESC";

        try (Cursor cursor = db.rawQuery(sql, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(mapCursorToSale(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting all sales", e);
        }
        return list;
    }

    public List<Sale> getRecentSales(int limit) {
        List<Sale> list = new ArrayList<>();
        if (limit <= 0) return list;

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT id, customer_id, total_amount, paid_amount, sale_date, payment_status FROM " +
                DatabaseHelper.TABLE_SALES + " ORDER BY id DESC LIMIT " + limit;

        try (Cursor cursor = db.rawQuery(sql, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(mapCursorToSale(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting recent sales", e);
        }
        return list;
    }

    public int update(Sale sale) {
        if (sale == null || sale.getId() <= 0) return 0;
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = createContentValuesFromSale(sale);
        return db.update(DatabaseHelper.TABLE_SALES, values, "id = ?", new String[]{String.valueOf(sale.getId())});
    }

    public int delete(long id) {
        if (id <= 0) return 0;
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(DatabaseHelper.TABLE_SALES, "id = ?", new String[]{String.valueOf(id)});
    }

    public double getSalesTotalBetween(long startTimestamp, long endTimestamp) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT SUM(total_amount) FROM " + DatabaseHelper.TABLE_SALES + " WHERE CAST(sale_date AS INTEGER) BETWEEN ? AND ?";
        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(startTimestamp), String.valueOf(endTimestamp)})) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getDouble(0);
            }
        } catch (Exception e) {
            Log.w(TAG, "Fallback querying sales total between timestamps", e);
            String sqlFallback = "SELECT SUM(total_amount) FROM " + DatabaseHelper.TABLE_SALES;
            try (Cursor cursor = db.rawQuery(sqlFallback, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    return cursor.getDouble(0);
                }
            } catch (Exception ex) {
                Log.e(TAG, "Error calculating sales total", ex);
            }
        }
        return 0.0;
    }

    public com.kioskkeeper.app.data.model.ReportSummary getReportSummary(long startTimestamp, long endTimestamp) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        double totalSales = 0.0;
        double totalCost = 0.0;

        String sqlSales = "SELECT SUM(total_amount) FROM " + DatabaseHelper.TABLE_SALES +
                " WHERE CAST(sale_date AS INTEGER) BETWEEN ? AND ?";
        try (Cursor cursor = db.rawQuery(sqlSales, new String[]{String.valueOf(startTimestamp), String.valueOf(endTimestamp)})) {
            if (cursor != null && cursor.moveToFirst()) {
                totalSales = cursor.getDouble(0);
            }
        } catch (Exception e) {
            String sqlFallback = "SELECT SUM(total_amount) FROM " + DatabaseHelper.TABLE_SALES;
            try (Cursor cursor = db.rawQuery(sqlFallback, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    totalSales = cursor.getDouble(0);
                }
            } catch (Exception ex) {
                Log.e(TAG, "Error calculating total sales", ex);
            }
        }

        String sqlCost = "SELECT SUM(si.quantity * si.purchase_price) FROM " + DatabaseHelper.TABLE_SALE_ITEMS + " si " +
                " JOIN " + DatabaseHelper.TABLE_SALES + " s ON si.sale_id = s.id " +
                " WHERE CAST(s.sale_date AS INTEGER) BETWEEN ? AND ?";
        try (Cursor cursor = db.rawQuery(sqlCost, new String[]{String.valueOf(startTimestamp), String.valueOf(endTimestamp)})) {
            if (cursor != null && cursor.moveToFirst()) {
                totalCost = cursor.getDouble(0);
            }
        } catch (Exception e) {
            String sqlFallbackCost = "SELECT SUM(quantity * purchase_price) FROM " + DatabaseHelper.TABLE_SALE_ITEMS;
            try (Cursor cursor = db.rawQuery(sqlFallbackCost, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    totalCost = cursor.getDouble(0);
                }
            } catch (Exception ex) {
                Log.e(TAG, "Error calculating purchase cost", ex);
            }
        }

        double grossProfit = totalSales - totalCost;
        return new com.kioskkeeper.app.data.model.ReportSummary(totalSales, totalCost, grossProfit, 0.0);
    }

    public boolean recordSaleTransaction(Sale sale, List<SaleItem> items) {
        if (sale == null || items == null || items.isEmpty()) {
            Log.e(TAG, "Cannot record empty sale transaction");
            return false;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            double calculatedTotal = 0.0;

            // 1. Verify stock and capture historical purchase price for all items
            for (SaleItem item : items) {
                String checkStockSql = "SELECT quantity, purchase_price, selling_price, name FROM " +
                        DatabaseHelper.TABLE_PRODUCTS + " WHERE id = ?";
                try (Cursor cursor = db.rawQuery(checkStockSql, new String[]{String.valueOf(item.getProductId())})) {
                    if (cursor == null || !cursor.moveToFirst()) {
                        Log.e(TAG, "Product not found: " + item.getProductId());
                        return false;
                    }

                    int currentStock = cursor.getInt(0);
                    double purchasePrice = cursor.getDouble(1);
                    double sellingPrice = cursor.getDouble(2);
                    String name = cursor.getString(3);

                    if (currentStock < item.getQuantity()) {
                        Log.e(TAG, "Insufficient stock for product " + name + ". Requested: " + item.getQuantity() + ", Available: " + currentStock);
                        return false;
                    }

                    // Preserve historical purchase price for accurate reporting
                    item.setPurchasePrice(purchasePrice);
                    if (item.getUnitPrice() <= 0) {
                        item.setUnitPrice(sellingPrice);
                    }
                    if (item.getProductName() == null || item.getProductName().isEmpty()) {
                        item.setProductName(name);
                    }

                    double itemSubtotal = item.getQuantity() * item.getUnitPrice();
                    item.setSubtotal(itemSubtotal);
                    calculatedTotal += itemSubtotal;
                }
            }

            if (sale.getTotalAmount() <= 0) {
                sale.setTotalAmount(calculatedTotal);
            }

            // 2. Insert Sale record
            ContentValues saleValues = createContentValuesFromSale(sale);
            long saleId = db.insertOrThrow(DatabaseHelper.TABLE_SALES, null, saleValues);
            sale.setId(saleId);

            // 3. Insert SaleItems and Deduct Product Stock safely
            for (SaleItem item : items) {
                ContentValues itemValues = new ContentValues();
                itemValues.put("sale_id", saleId);
                itemValues.put("product_id", item.getProductId());
                itemValues.put("quantity", item.getQuantity());
                itemValues.put("unit_price", item.getUnitPrice());
                itemValues.put("purchase_price", item.getPurchasePrice());
                itemValues.put("subtotal", item.getSubtotal());
                db.insertOrThrow(DatabaseHelper.TABLE_SALE_ITEMS, null, itemValues);

                // Deduct stock in DB, checking non-negative constraint
                db.execSQL("UPDATE " + DatabaseHelper.TABLE_PRODUCTS + " SET quantity = quantity - ? WHERE id = ? AND quantity >= ?",
                        new Object[]{item.getQuantity(), item.getProductId(), item.getQuantity()});
            }

            // 4. Create Credit record if customer sale has remaining balance
            double remainingAmount = sale.getTotalAmount() - sale.getPaidAmount();
            if (remainingAmount > 0 && sale.getCustomerId() != null && sale.getCustomerId() > 0) {
                ContentValues creditValues = new ContentValues();
                creditValues.put("customer_id", sale.getCustomerId());
                creditValues.put("sale_id", saleId);
                creditValues.put("total_amount", sale.getTotalAmount());
                creditValues.put("paid_amount", sale.getPaidAmount());
                creditValues.put("remaining_amount", remainingAmount);
                creditValues.put("credit_date", sale.getSaleDate() != null ? sale.getSaleDate() : String.valueOf(System.currentTimeMillis()));
                creditValues.put("status", sale.getPaidAmount() > 0 ? "PARTIAL" : "UNPAID");
                db.insertOrThrow(DatabaseHelper.TABLE_CREDITS, null, creditValues);
            }

            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error in recordSaleTransaction, rolling back", e);
            return false;
        } finally {
            db.endTransaction();
        }
    }

    private ContentValues createContentValuesFromSale(Sale sale) {
        ContentValues values = new ContentValues();
        if (sale.getCustomerId() != null && sale.getCustomerId() > 0) {
            values.put("customer_id", sale.getCustomerId());
        } else {
            values.putNull("customer_id");
        }
        values.put("total_amount", sale.getTotalAmount());
        values.put("paid_amount", sale.getPaidAmount());
        values.put("sale_date", sale.getSaleDate() != null ? sale.getSaleDate() : String.valueOf(System.currentTimeMillis()));
        values.put("payment_status", sale.getPaymentStatus() != null ? sale.getPaymentStatus() : "PAID");
        return values;
    }

    private Sale mapCursorToSale(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        Long customerId = cursor.isNull(cursor.getColumnIndexOrThrow("customer_id")) ? null : cursor.getLong(cursor.getColumnIndexOrThrow("customer_id"));
        double totalAmount = cursor.getDouble(cursor.getColumnIndexOrThrow("total_amount"));
        double paidAmount = cursor.getDouble(cursor.getColumnIndexOrThrow("paid_amount"));
        String saleDate = cursor.getString(cursor.getColumnIndexOrThrow("sale_date"));
        String paymentStatus = cursor.getString(cursor.getColumnIndexOrThrow("payment_status"));

        return new Sale((int) id, customerId != null ? customerId.intValue() : null, totalAmount, paidAmount, saleDate, paymentStatus);
    }
}
