package com.kioskkeeper.app.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.kioskkeeper.app.database.DatabaseHelper;
import com.kioskkeeper.app.models.SaleItem;

import java.util.ArrayList;
import java.util.List;

public class SaleItemDAO {

    private static final String TAG = "SaleItemDAO";
    private final DatabaseHelper dbHelper;

    public SaleItemDAO(DatabaseHelper dbHelper) {
        if (dbHelper == null) {
            throw new IllegalArgumentException("DatabaseHelper cannot be null.");
        }
        this.dbHelper = dbHelper;
    }

    public long insert(SaleItem item) {
        if (item == null || item.getSaleId() <= 0 || item.getProductId() <= 0 || item.getQuantity() <= 0) {
            Log.e(TAG, "Invalid SaleItem for insert");
            return -1;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("sale_id", item.getSaleId());
        values.put("product_id", item.getProductId());
        values.put("quantity", item.getQuantity());
        values.put("unit_price", item.getUnitPrice());
        values.put("purchase_price", item.getPurchasePrice());
        values.put("subtotal", item.getSubtotal() > 0 ? item.getSubtotal() : item.getQuantity() * item.getUnitPrice());

        long id = db.insert(DatabaseHelper.TABLE_SALE_ITEMS, null, values);
        if (id != -1) {
            item.setId(id);
        }
        return id;
    }

    public SaleItem getById(long id) {
        if (id <= 0) return null;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT si.id, si.sale_id, si.product_id, si.quantity, si.unit_price, si.purchase_price, si.subtotal, p.name AS product_name " +
                "FROM " + DatabaseHelper.TABLE_SALE_ITEMS + " si " +
                "LEFT JOIN " + DatabaseHelper.TABLE_PRODUCTS + " p ON si.product_id = p.id " +
                "WHERE si.id = ? LIMIT 1";

        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(id)})) {
            if (cursor != null && cursor.moveToFirst()) {
                return mapCursorToSaleItem(cursor);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting SaleItem by ID: " + id, e);
        }
        return null;
    }

    public List<SaleItem> getBySaleId(long saleId) {
        List<SaleItem> list = new ArrayList<>();
        if (saleId <= 0) return list;

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT si.id, si.sale_id, si.product_id, si.quantity, si.unit_price, si.purchase_price, si.subtotal, p.name AS product_name " +
                "FROM " + DatabaseHelper.TABLE_SALE_ITEMS + " si " +
                "LEFT JOIN " + DatabaseHelper.TABLE_PRODUCTS + " p ON si.product_id = p.id " +
                "WHERE si.sale_id = ?";

        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(saleId)})) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(mapCursorToSaleItem(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting SaleItems for sale ID: " + saleId, e);
        }
        return list;
    }

    public List<SaleItem> getAll() {
        List<SaleItem> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT si.id, si.sale_id, si.product_id, si.quantity, si.unit_price, si.purchase_price, si.subtotal, p.name AS product_name " +
                "FROM " + DatabaseHelper.TABLE_SALE_ITEMS + " si " +
                "LEFT JOIN " + DatabaseHelper.TABLE_PRODUCTS + " p ON si.product_id = p.id ORDER BY si.id DESC";

        try (Cursor cursor = db.rawQuery(sql, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(mapCursorToSaleItem(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting all SaleItems", e);
        }
        return list;
    }

    public int update(SaleItem item) {
        if (item == null || item.getId() <= 0) return 0;

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("sale_id", item.getSaleId());
        values.put("product_id", item.getProductId());
        values.put("quantity", item.getQuantity());
        values.put("unit_price", item.getUnitPrice());
        values.put("purchase_price", item.getPurchasePrice());
        values.put("subtotal", item.getSubtotal() > 0 ? item.getSubtotal() : item.getQuantity() * item.getUnitPrice());

        return db.update(DatabaseHelper.TABLE_SALE_ITEMS, values, "id = ?", new String[]{String.valueOf(item.getId())});
    }

    public int delete(long id) {
        if (id <= 0) return 0;
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(DatabaseHelper.TABLE_SALE_ITEMS, "id = ?", new String[]{String.valueOf(id)});
    }

    public int deleteBySaleId(long saleId) {
        if (saleId <= 0) return 0;
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(DatabaseHelper.TABLE_SALE_ITEMS, "sale_id = ?", new String[]{String.valueOf(saleId)});
    }

    private SaleItem mapCursorToSaleItem(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        long saleId = cursor.getLong(cursor.getColumnIndexOrThrow("sale_id"));
        long productId = cursor.getLong(cursor.getColumnIndexOrThrow("product_id"));
        int quantity = cursor.getInt(cursor.getColumnIndexOrThrow("quantity"));
        double unitPrice = cursor.getDouble(cursor.getColumnIndexOrThrow("unit_price"));
        double purchasePrice = cursor.getDouble(cursor.getColumnIndexOrThrow("purchase_price"));
        double subtotal = cursor.getDouble(cursor.getColumnIndexOrThrow("subtotal"));
        String productName = cursor.getString(cursor.getColumnIndexOrThrow("product_name"));

        return new SaleItem((int) id, (int) saleId, (int) productId, productName, quantity, unitPrice, purchasePrice, subtotal);
    }
}
