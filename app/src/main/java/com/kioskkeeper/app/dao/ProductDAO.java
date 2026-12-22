package com.kioskkeeper.app.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.kioskkeeper.app.database.DatabaseHelper;
import com.kioskkeeper.app.models.Product;

import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    private static final String TAG = "ProductDAO";
    private final DatabaseHelper dbHelper;

    public ProductDAO(DatabaseHelper dbHelper) {
        if (dbHelper == null) {
            throw new IllegalArgumentException("DatabaseHelper cannot be null.");
        }
        this.dbHelper = dbHelper;
    }

    public long insert(Product product) {
        if (product == null || product.getName() == null || product.getName().trim().isEmpty()) {
            Log.e(TAG, "Product name cannot be null or empty");
            return -1;
        }
        if (product.getPurchasePrice() < 0 || product.getSellingPrice() < 0 || product.getQuantity() < 0) {
            Log.e(TAG, "Prices and quantity cannot be negative");
            return -1;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("category_id", product.getCategoryId());
        values.put("name", product.getName().trim());
        values.put("barcode", product.getBarcode());
        values.put("purchase_price", product.getPurchasePrice());
        values.put("selling_price", product.getSellingPrice());
        values.put("quantity", product.getQuantity());
        values.put("low_stock_limit", product.getLowStockLimit());
        values.put("created_at", product.getCreatedAt() != null ? product.getCreatedAt() : String.valueOf(System.currentTimeMillis()));

        long id = db.insert(DatabaseHelper.TABLE_PRODUCTS, null, values);
        if (id != -1) {
            product.setId(id);
        }
        return id;
    }

    public Product getById(long id) {
        if (id <= 0) return null;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT id, category_id, name, barcode, purchase_price, selling_price, quantity, low_stock_limit, created_at FROM " +
                DatabaseHelper.TABLE_PRODUCTS + " WHERE id = ? LIMIT 1";

        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(id)})) {
            if (cursor != null && cursor.moveToFirst()) {
                return mapCursorToProduct(cursor);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting product by ID: " + id, e);
        }
        return null;
    }

    public List<Product> getAll() {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT id, category_id, name, barcode, purchase_price, selling_price, quantity, low_stock_limit, created_at FROM " +
                DatabaseHelper.TABLE_PRODUCTS + " ORDER BY name ASC";

        try (Cursor cursor = db.rawQuery(sql, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(mapCursorToProduct(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting all products", e);
        }
        return list;
    }

    public int update(Product product) {
        if (product == null || product.getId() <= 0) return 0;
        if (product.getPurchasePrice() < 0 || product.getSellingPrice() < 0 || product.getQuantity() < 0) {
            Log.e(TAG, "Prices and quantity cannot be negative during update");
            return 0;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("category_id", product.getCategoryId());
        values.put("name", product.getName().trim());
        values.put("barcode", product.getBarcode());
        values.put("purchase_price", product.getPurchasePrice());
        values.put("selling_price", product.getSellingPrice());
        values.put("quantity", product.getQuantity());
        values.put("low_stock_limit", product.getLowStockLimit());

        return db.update(DatabaseHelper.TABLE_PRODUCTS, values, "id = ?", new String[]{String.valueOf(product.getId())});
    }

    public int delete(long id) {
        if (id <= 0) return 0;
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(DatabaseHelper.TABLE_PRODUCTS, "id = ?", new String[]{String.valueOf(id)});
    }

    public List<Product> searchByName(String name) {
        List<Product> list = new ArrayList<>();
        if (name == null || name.trim().isEmpty()) {
            return getAll();
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT id, category_id, name, barcode, purchase_price, selling_price, quantity, low_stock_limit, created_at FROM " +
                DatabaseHelper.TABLE_PRODUCTS + " WHERE name LIKE ? ORDER BY name ASC";

        try (Cursor cursor = db.rawQuery(sql, new String[]{"%" + name.trim() + "%"})) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(mapCursorToProduct(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error searching products by name: " + name, e);
        }
        return list;
    }

    public List<Product> search(String query) {
        List<Product> list = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            return getAll();
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT id, category_id, name, barcode, purchase_price, selling_price, quantity, low_stock_limit, created_at FROM " +
                DatabaseHelper.TABLE_PRODUCTS + " WHERE name LIKE ? OR barcode LIKE ? ORDER BY name ASC";

        String searchPattern = "%" + query.trim() + "%";
        try (Cursor cursor = db.rawQuery(sql, new String[]{searchPattern, searchPattern})) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(mapCursorToProduct(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error searching products with query: " + query, e);
        }
        return list;
    }

    public Product getByBarcode(String barcode) {
        if (barcode == null || barcode.trim().isEmpty()) return null;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT id, category_id, name, barcode, purchase_price, selling_price, quantity, low_stock_limit, created_at FROM " +
                DatabaseHelper.TABLE_PRODUCTS + " WHERE barcode = ? LIMIT 1";

        try (Cursor cursor = db.rawQuery(sql, new String[]{barcode.trim()})) {
            if (cursor != null && cursor.moveToFirst()) {
                return mapCursorToProduct(cursor);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting product by barcode: " + barcode, e);
        }
        return null;
    }

    public List<Product> getByCategory(long categoryId) {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT id, category_id, name, barcode, purchase_price, selling_price, quantity, low_stock_limit, created_at FROM " +
                DatabaseHelper.TABLE_PRODUCTS + " WHERE category_id = ? ORDER BY name ASC";

        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(categoryId)})) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(mapCursorToProduct(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting products by category ID: " + categoryId, e);
        }
        return list;
    }

    public List<Product> getLowStockProducts() {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT id, category_id, name, barcode, purchase_price, selling_price, quantity, low_stock_limit, created_at FROM " +
                DatabaseHelper.TABLE_PRODUCTS + " WHERE quantity <= low_stock_limit ORDER BY quantity ASC";

        try (Cursor cursor = db.rawQuery(sql, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(mapCursorToProduct(cursor));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting low stock products", e);
        }
        return list;
    }

    public boolean updateStockQuantity(long productId, int newQuantity) {
        if (productId <= 0 || newQuantity < 0) {
            Log.e(TAG, "Invalid product ID or negative stock quantity (" + newQuantity + ")");
            return false;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("quantity", newQuantity);

        int rows = db.update(DatabaseHelper.TABLE_PRODUCTS, values, "id = ? AND ? >= 0", new String[]{String.valueOf(productId), String.valueOf(newQuantity)});
        return rows > 0;
    }

    public boolean adjustStockQuantity(long productId, int delta) {
        if (productId <= 0) return false;
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        Product product = getById(productId);
        if (product == null) return false;

        int updatedQuantity = product.getQuantity() + delta;
        if (updatedQuantity < 0) {
            Log.e(TAG, "Stock adjustment would result in negative stock: " + updatedQuantity);
            return false;
        }

        return updateStockQuantity(productId, updatedQuantity);
    }

    public int getTotalStockCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String sql = "SELECT SUM(quantity) FROM " + DatabaseHelper.TABLE_PRODUCTS;
        try (Cursor cursor = db.rawQuery(sql, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error calculating total stock count", e);
        }
        return 0;
    }

    private Product mapCursorToProduct(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        Long catId = cursor.isNull(cursor.getColumnIndexOrThrow("category_id")) ? null : cursor.getLong(cursor.getColumnIndexOrThrow("category_id"));
        String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
        String barcode = cursor.getString(cursor.getColumnIndexOrThrow("barcode"));
        double purchasePrice = cursor.getDouble(cursor.getColumnIndexOrThrow("purchase_price"));
        double sellingPrice = cursor.getDouble(cursor.getColumnIndexOrThrow("selling_price"));
        int quantity = cursor.getInt(cursor.getColumnIndexOrThrow("quantity"));
        int lowStockLimit = cursor.getInt(cursor.getColumnIndexOrThrow("low_stock_limit"));
        String createdAt = cursor.getString(cursor.getColumnIndexOrThrow("created_at"));

        return new Product((int) id, catId != null ? catId.intValue() : null, name, barcode, purchasePrice, sellingPrice, quantity, lowStockLimit, createdAt);
    }
}
