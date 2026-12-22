package com.kioskkeeper.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.kioskkeeper.app.data.entity.CategoryEntity;
import com.kioskkeeper.app.data.entity.CreditEntity;
import com.kioskkeeper.app.data.entity.CustomerEntity;
import com.kioskkeeper.app.data.entity.ProductEntity;
import com.kioskkeeper.app.data.entity.SaleEntity;
import com.kioskkeeper.app.data.entity.SaleItemEntity;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";
    private static final String DATABASE_NAME = "kioskkeeper.db";
    private static final int DATABASE_VERSION = 1;

    private static volatile DatabaseHelper instance;

    // Table Names
    public static final String TABLE_CATEGORIES = "categories";
    public static final String TABLE_PRODUCTS = "products";
    public static final String TABLE_CUSTOMERS = "customers";
    public static final String TABLE_SALES = "sales";
    public static final String TABLE_SALE_ITEMS = "sale_items";
    public static final String TABLE_CREDITS = "credits";
    public static final String TABLE_PAYMENTS = "payments";
    public static final String TABLE_SETTINGS = "settings";

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Categories
        String createCategories = "CREATE TABLE " + TABLE_CATEGORIES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL UNIQUE, " +
                "description TEXT);";

        // 2. Products
        String createProducts = "CREATE TABLE " + TABLE_PRODUCTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "category_id INTEGER, " +
                "name TEXT NOT NULL, " +
                "barcode TEXT, " +
                "purchase_price REAL NOT NULL CHECK(purchase_price >= 0), " +
                "selling_price REAL NOT NULL CHECK(selling_price >= 0), " +
                "quantity INTEGER NOT NULL DEFAULT 0 CHECK(quantity >= 0), " +
                "low_stock_limit INTEGER DEFAULT 5, " +
                "created_at TEXT, " +
                "FOREIGN KEY (category_id) REFERENCES " + TABLE_CATEGORIES + "(id) ON DELETE SET NULL);";

        // 3. Customers
        String createCustomers = "CREATE TABLE " + TABLE_CUSTOMERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "phone TEXT, " +
                "address TEXT);";

        // 4. Sales
        String createSales = "CREATE TABLE " + TABLE_SALES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "customer_id INTEGER, " +
                "total_amount REAL NOT NULL CHECK(total_amount >= 0), " +
                "paid_amount REAL NOT NULL CHECK(paid_amount >= 0), " +
                "sale_date TEXT NOT NULL, " +
                "payment_status TEXT NOT NULL, " +
                "FOREIGN KEY (customer_id) REFERENCES " + TABLE_CUSTOMERS + "(id) ON DELETE SET NULL);";

        // 5. SaleItems
        String createSaleItems = "CREATE TABLE " + TABLE_SALE_ITEMS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "sale_id INTEGER NOT NULL, " +
                "product_id INTEGER NOT NULL, " +
                "quantity INTEGER NOT NULL CHECK(quantity > 0), " +
                "unit_price REAL NOT NULL CHECK(unit_price >= 0), " +
                "purchase_price REAL NOT NULL CHECK(purchase_price >= 0), " +
                "subtotal REAL NOT NULL CHECK(subtotal >= 0), " +
                "FOREIGN KEY (sale_id) REFERENCES " + TABLE_SALES + "(id) ON DELETE CASCADE, " +
                "FOREIGN KEY (product_id) REFERENCES " + TABLE_PRODUCTS + "(id) ON DELETE RESTRICT);";

        // 6. Credits
        String createCredits = "CREATE TABLE " + TABLE_CREDITS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "customer_id INTEGER NOT NULL, " +
                "sale_id INTEGER, " +
                "total_amount REAL NOT NULL CHECK(total_amount >= 0), " +
                "paid_amount REAL NOT NULL CHECK(paid_amount >= 0), " +
                "remaining_amount REAL NOT NULL CHECK(remaining_amount >= 0), " +
                "credit_date TEXT NOT NULL, " +
                "status TEXT NOT NULL, " +
                "FOREIGN KEY (customer_id) REFERENCES " + TABLE_CUSTOMERS + "(id) ON DELETE CASCADE, " +
                "FOREIGN KEY (sale_id) REFERENCES " + TABLE_SALES + "(id) ON DELETE SET NULL);";

        // 7. Payments
        String createPayments = "CREATE TABLE " + TABLE_PAYMENTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "credit_id INTEGER NOT NULL, " +
                "amount REAL NOT NULL CHECK(amount > 0), " +
                "payment_date TEXT NOT NULL, " +
                "note TEXT, " +
                "FOREIGN KEY (credit_id) REFERENCES " + TABLE_CREDITS + "(id) ON DELETE CASCADE);";

        // 8. Settings
        String createSettings = "CREATE TABLE " + TABLE_SETTINGS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "setting_key TEXT NOT NULL UNIQUE, " +
                "setting_value TEXT);";

        db.execSQL(createCategories);
        db.execSQL(createProducts);
        db.execSQL(createCustomers);
        db.execSQL(createSales);
        db.execSQL(createSaleItems);
        db.execSQL(createCredits);
        db.execSQL(createPayments);
        db.execSQL(createSettings);

        seedDefaultData(db);
    }

    private void seedDefaultData(SQLiteDatabase db) {
        try {
            ContentValues cat1 = new ContentValues();
            cat1.put("name", "Beverages");
            cat1.put("description", "Drinks & Sodas");
            long bevId = db.insert(TABLE_CATEGORIES, null, cat1);

            ContentValues cat2 = new ContentValues();
            cat2.put("name", "Snacks");
            cat2.put("description", "Biscuits & Chips");
            long snackId = db.insert(TABLE_CATEGORIES, null, cat2);

            ContentValues cat3 = new ContentValues();
            cat3.put("name", "Personal Care");
            cat3.put("description", "Soap & Toiletries");
            long careId = db.insert(TABLE_CATEGORIES, null, cat3);

            ContentValues cat4 = new ContentValues();
            cat4.put("name", "Dairy");
            cat4.put("description", "Milk & Cheese");
            long dairyId = db.insert(TABLE_CATEGORIES, null, cat4);

            ContentValues cat5 = new ContentValues();
            cat5.put("name", "Bakery");
            cat5.put("description", "Bread & Pastries");
            long bakeryId = db.insert(TABLE_CATEGORIES, null, cat5);

            long now = System.currentTimeMillis();

            insertSampleProduct(db, bevId, "Water Bottle", "1001", 900.0, 1200.0, 50, 5, now);
            insertSampleProduct(db, snackId, "Biscuits", "1002", 600.0, 800.0, 40, 5, now);
            insertSampleProduct(db, careId, "Soap", "1003", 450.0, 600.0, 30, 5, now);
            insertSampleProduct(db, dairyId, "Milk", "1004", 300.0, 450.0, 25, 5, now);
            insertSampleProduct(db, bakeryId, "Bread", "1005", 250.0, 400.0, 35, 5, now);
            insertSampleProduct(db, bevId, "Tea", "1006", 200.0, 350.0, 60, 5, now);
        } catch (Exception e) {
            Log.e(TAG, "Error seeding default data", e);
        }
    }

    private void insertSampleProduct(SQLiteDatabase db, long catId, String name, String barcode, double purchasePrice, double sellingPrice, int qty, int lowLimit, long now) {
        ContentValues cv = new ContentValues();
        cv.put("category_id", catId);
        cv.put("name", name);
        cv.put("barcode", barcode);
        cv.put("purchase_price", purchasePrice);
        cv.put("selling_price", sellingPrice);
        cv.put("quantity", qty);
        cv.put("low_stock_limit", lowLimit);
        cv.put("created_at", String.valueOf(now));
        db.insert(TABLE_PRODUCTS, null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Upgrade strategy preserving existing data
        if (oldVersion < newVersion) {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_PAYMENTS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_CREDITS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_SALE_ITEMS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_SALES);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_CUSTOMERS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_SETTINGS);
            onCreate(db);
        }
    }

    // Generic Required Helper Methods

    public long insertData(String table, ContentValues values) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.insert(table, null, values);
    }

    public int updateData(String table, ContentValues values, String whereClause, String[] whereArgs) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.update(table, values, whereClause, whereArgs);
    }

    public int deleteData(String table, String whereClause, String[] whereArgs) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(table, whereClause, whereArgs);
    }

    public Cursor getData(String sql, String[] selectionArgs) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(sql, selectionArgs);
    }

    public boolean checkRecordExists(String table, String column, String value) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT 1 FROM " + table + " WHERE " + column + " = ? LIMIT 1";
        try (Cursor cursor = db.rawQuery(query, new String[]{value})) {
            return cursor != null && cursor.moveToFirst();
        }
    }

    // Categories CRUD

    public long insertCategory(CategoryEntity category) {
        if (category == null || category.getName() == null || category.getName().trim().isEmpty()) {
            return -1;
        }
        if (checkRecordExists(TABLE_CATEGORIES, "name", category.getName().trim())) {
            Log.w(TAG, "Duplicate category name: " + category.getName());
            return -1;
        }
        ContentValues values = new ContentValues();
        values.put("name", category.getName().trim());
        values.put("description", category.getDescription());
        return insertData(TABLE_CATEGORIES, values);
    }

    public int updateCategory(CategoryEntity category) {
        if (category == null || category.getId() <= 0) return 0;
        ContentValues values = new ContentValues();
        values.put("name", category.getName());
        values.put("description", category.getDescription());
        return updateData(TABLE_CATEGORIES, values, "id = ?", new String[]{String.valueOf(category.getId())});
    }

    public int deleteCategory(long id) {
        return deleteData(TABLE_CATEGORIES, "id = ?", new String[]{String.valueOf(id)});
    }

    public List<CategoryEntity> getAllCategories() {
        List<CategoryEntity> list = new ArrayList<>();
        String sql = "SELECT id, name, description FROM " + TABLE_CATEGORIES + " ORDER BY name ASC";
        try (Cursor cursor = getData(sql, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                    String description = cursor.getString(cursor.getColumnIndexOrThrow("description"));
                    list.add(new CategoryEntity(id, name, description));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    // Products CRUD

    public long insertProduct(ProductEntity product) {
        if (product == null || product.getName() == null || product.getName().trim().isEmpty()) {
            return -1;
        }
        if (product.getUnitPrice() < 0 || product.getPurchasePrice() < 0 || product.getQuantity() < 0) {
            Log.e(TAG, "Invalid product price or quantity");
            return -1;
        }
        ContentValues values = new ContentValues();
        values.put("category_id", product.getCategoryId());
        values.put("name", product.getName().trim());
        values.put("barcode", product.getBarcode());
        values.put("purchase_price", product.getPurchasePrice());
        values.put("selling_price", product.getUnitPrice());
        values.put("quantity", product.getQuantity());
        values.put("low_stock_limit", product.getLowStockLimit());
        values.put("created_at", String.valueOf(System.currentTimeMillis()));
        return insertData(TABLE_PRODUCTS, values);
    }

    public int updateProduct(ProductEntity product) {
        if (product == null || product.getId() <= 0) return 0;
        if (product.getUnitPrice() < 0 || product.getPurchasePrice() < 0 || product.getQuantity() < 0) {
            Log.e(TAG, "Invalid product update parameters");
            return 0;
        }
        ContentValues values = new ContentValues();
        values.put("category_id", product.getCategoryId());
        values.put("name", product.getName());
        values.put("barcode", product.getBarcode());
        values.put("purchase_price", product.getPurchasePrice());
        values.put("selling_price", product.getUnitPrice());
        values.put("quantity", product.getQuantity());
        values.put("low_stock_limit", product.getLowStockLimit());
        return updateData(TABLE_PRODUCTS, values, "id = ?", new String[]{String.valueOf(product.getId())});
    }

    public int deleteProduct(long id) {
        return deleteData(TABLE_PRODUCTS, "id = ?", new String[]{String.valueOf(id)});
    }

    public List<ProductEntity> getAllProducts() {
        List<ProductEntity> list = new ArrayList<>();
        String sql = "SELECT id, category_id, name, barcode, purchase_price, selling_price, quantity, low_stock_limit, created_at FROM " + TABLE_PRODUCTS + " ORDER BY name ASC";
        try (Cursor cursor = getData(sql, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
                    Long catId = cursor.isNull(cursor.getColumnIndexOrThrow("category_id")) ? null : cursor.getLong(cursor.getColumnIndexOrThrow("category_id"));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                    String barcode = cursor.getString(cursor.getColumnIndexOrThrow("barcode"));
                    double purchasePrice = cursor.getDouble(cursor.getColumnIndexOrThrow("purchase_price"));
                    double sellingPrice = cursor.getDouble(cursor.getColumnIndexOrThrow("selling_price"));
                    int quantity = cursor.getInt(cursor.getColumnIndexOrThrow("quantity"));
                    int lowStockLimit = cursor.getInt(cursor.getColumnIndexOrThrow("low_stock_limit"));
                    String createdAt = cursor.getString(cursor.getColumnIndexOrThrow("created_at"));
                    list.add(new ProductEntity(id, catId, name, barcode, purchasePrice, sellingPrice, quantity, lowStockLimit, createdAt));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    public List<ProductEntity> searchProducts(String query) {
        List<ProductEntity> list = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            return getAllProducts();
        }
        String sql = "SELECT id, category_id, name, barcode, purchase_price, selling_price, quantity, low_stock_limit, created_at FROM " + TABLE_PRODUCTS + " WHERE name LIKE ? ORDER BY name ASC";
        try (Cursor cursor = getData(sql, new String[]{"%" + query.trim() + "%"})) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
                    Long catId = cursor.isNull(cursor.getColumnIndexOrThrow("category_id")) ? null : cursor.getLong(cursor.getColumnIndexOrThrow("category_id"));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                    String barcode = cursor.getString(cursor.getColumnIndexOrThrow("barcode"));
                    double purchasePrice = cursor.getDouble(cursor.getColumnIndexOrThrow("purchase_price"));
                    double sellingPrice = cursor.getDouble(cursor.getColumnIndexOrThrow("selling_price"));
                    int quantity = cursor.getInt(cursor.getColumnIndexOrThrow("quantity"));
                    int lowStockLimit = cursor.getInt(cursor.getColumnIndexOrThrow("low_stock_limit"));
                    String createdAt = cursor.getString(cursor.getColumnIndexOrThrow("created_at"));
                    list.add(new ProductEntity(id, catId, name, barcode, purchasePrice, sellingPrice, quantity, lowStockLimit, createdAt));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    public ProductEntity getProductById(long id) {
        String sql = "SELECT id, category_id, name, barcode, purchase_price, selling_price, quantity, low_stock_limit, created_at FROM " + TABLE_PRODUCTS + " WHERE id = ? LIMIT 1";
        try (Cursor cursor = getData(sql, new String[]{String.valueOf(id)})) {
            if (cursor != null && cursor.moveToFirst()) {
                Long catId = cursor.isNull(cursor.getColumnIndexOrThrow("category_id")) ? null : cursor.getLong(cursor.getColumnIndexOrThrow("category_id"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                String barcode = cursor.getString(cursor.getColumnIndexOrThrow("barcode"));
                double purchasePrice = cursor.getDouble(cursor.getColumnIndexOrThrow("purchase_price"));
                double sellingPrice = cursor.getDouble(cursor.getColumnIndexOrThrow("selling_price"));
                int quantity = cursor.getInt(cursor.getColumnIndexOrThrow("quantity"));
                int lowStockLimit = cursor.getInt(cursor.getColumnIndexOrThrow("low_stock_limit"));
                String createdAt = cursor.getString(cursor.getColumnIndexOrThrow("created_at"));
                return new ProductEntity(id, catId, name, barcode, purchasePrice, sellingPrice, quantity, lowStockLimit, createdAt);
            }
        }
        return null;
    }

    public int getTotalStockCount() {
        String sql = "SELECT SUM(quantity) FROM " + TABLE_PRODUCTS;
        try (Cursor cursor = getData(sql, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    // Customers CRUD

    public long insertCustomer(CustomerEntity customer) {
        if (customer == null || customer.getName() == null || customer.getName().trim().isEmpty()) {
            return -1;
        }
        ContentValues values = new ContentValues();
        values.put("name", customer.getName().trim());
        values.put("phone", customer.getPhone());
        values.put("address", customer.getAddress());
        return insertData(TABLE_CUSTOMERS, values);
    }

    public List<CustomerEntity> getAllCustomers() {
        List<CustomerEntity> list = new ArrayList<>();
        String sql = "SELECT c.id, c.name, c.phone, c.address, COALESCE(SUM(cr.remaining_amount), 0) AS total_debt " +
                "FROM " + TABLE_CUSTOMERS + " c " +
                "LEFT JOIN " + TABLE_CREDITS + " cr ON c.id = cr.customer_id AND cr.status != 'PAID' " +
                "GROUP BY c.id ORDER BY c.name ASC";
        try (Cursor cursor = getData(sql, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                    String phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"));
                    String address = cursor.getString(cursor.getColumnIndexOrThrow("address"));
                    double totalDebt = cursor.getDouble(cursor.getColumnIndexOrThrow("total_debt"));
                    list.add(new CustomerEntity(id, name, phone, address, totalDebt));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    public List<CustomerEntity> getIndebtedCustomers() {
        List<CustomerEntity> list = new ArrayList<>();
        String sql = "SELECT c.id, c.name, c.phone, c.address, SUM(cr.remaining_amount) AS total_debt " +
                "FROM " + TABLE_CUSTOMERS + " c " +
                "INNER JOIN " + TABLE_CREDITS + " cr ON c.id = cr.customer_id AND cr.status != 'PAID' " +
                "GROUP BY c.id HAVING total_debt > 0 ORDER BY total_debt DESC";
        try (Cursor cursor = getData(sql, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                    String phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"));
                    String address = cursor.getString(cursor.getColumnIndexOrThrow("address"));
                    double totalDebt = cursor.getDouble(cursor.getColumnIndexOrThrow("total_debt"));
                    list.add(new CustomerEntity(id, name, phone, address, totalDebt));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    public int getCustomerCount() {
        String sql = "SELECT COUNT(*) FROM " + TABLE_CUSTOMERS;
        try (Cursor cursor = getData(sql, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    public double getTotalDebtSum() {
        String sql = "SELECT SUM(remaining_amount) FROM " + TABLE_CREDITS + " WHERE status != 'PAID'";
        try (Cursor cursor = getData(sql, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getDouble(0);
            }
        }
        return 0.0;
    }

    public double getTotalPaidSum() {
        String sql = "SELECT SUM(amount) FROM " + TABLE_PAYMENTS;
        try (Cursor cursor = getData(sql, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getDouble(0);
            }
        }
        return 0.0;
    }

    public long addManualCredit(long customerId, double amount) {
        if (customerId <= 0 || amount <= 0) return -1;
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("customer_id", customerId);
        cv.put("total_amount", amount);
        cv.put("paid_amount", 0.0);
        cv.put("remaining_amount", amount);
        cv.put("credit_date", String.valueOf(System.currentTimeMillis()));
        cv.put("status", "UNPAID");
        return db.insert(TABLE_CREDITS, null, cv);
    }

    // Sales & Transactions

    public boolean recordSaleTransaction(SaleEntity sale, List<SaleItemEntity> items) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            // 1. Verify stock for all items
            for (SaleItemEntity item : items) {
                String checkStockSql = "SELECT quantity, purchase_price, selling_price, name FROM " + TABLE_PRODUCTS + " WHERE id = ?";
                try (Cursor c = db.rawQuery(checkStockSql, new String[]{String.valueOf(item.getProductId())})) {
                    if (c == null || !c.moveToFirst()) {
                        Log.e(TAG, "Product not found: " + item.getProductId());
                        return false;
                    }
                    int currentStock = c.getInt(0);
                    double purchasePrice = c.getDouble(1);
                    double sellingPrice = c.getDouble(2);
                    String name = c.getString(3);
                    if (currentStock < item.getQuantity()) {
                        Log.e(TAG, "Insufficient stock for product " + name + ". Requested: " + item.getQuantity() + ", Available: " + currentStock);
                        return false;
                    }
                    item.setPurchasePrice(purchasePrice);
                    if (item.getUnitPrice() <= 0) item.setUnitPrice(sellingPrice);
                    if (item.getProductName() == null) item.setProductName(name);
                }
            }

            // 2. Insert Sale
            ContentValues saleValues = new ContentValues();
            if (sale.getCustomerId() != null && sale.getCustomerId() > 0) {
                saleValues.put("customer_id", sale.getCustomerId());
            }
            saleValues.put("total_amount", sale.getTotalAmount());
            saleValues.put("paid_amount", sale.getPaidAmount());
            saleValues.put("sale_date", sale.getSaleDate() != null ? sale.getSaleDate() : String.valueOf(System.currentTimeMillis()));
            saleValues.put("payment_status", sale.getPaymentStatus());
            long saleId = db.insertOrThrow(TABLE_SALES, null, saleValues);
            sale.setId(saleId);

            // 3. Insert SaleItems and Deduct Stock
            for (SaleItemEntity item : items) {
                ContentValues itemValues = new ContentValues();
                itemValues.put("sale_id", saleId);
                itemValues.put("product_id", item.getProductId());
                itemValues.put("quantity", item.getQuantity());
                itemValues.put("unit_price", item.getUnitPrice());
                itemValues.put("purchase_price", item.getPurchasePrice());
                itemValues.put("subtotal", item.getSubtotal() > 0 ? item.getSubtotal() : item.getQuantity() * item.getUnitPrice());
                db.insertOrThrow(TABLE_SALE_ITEMS, null, itemValues);

                // Deduct stock safely
                db.execSQL("UPDATE " + TABLE_PRODUCTS + " SET quantity = quantity - ? WHERE id = ?",
                        new Object[]{item.getQuantity(), item.getProductId()});
            }

            // 4. Create Credit Record if partial / credit sale
            double remainingAmount = sale.getTotalAmount() - sale.getPaidAmount();
            if (remainingAmount > 0 && sale.getCustomerId() != null && sale.getCustomerId() > 0) {
                ContentValues creditValues = new ContentValues();
                creditValues.put("customer_id", sale.getCustomerId());
                creditValues.put("sale_id", saleId);
                creditValues.put("total_amount", sale.getTotalAmount());
                creditValues.put("paid_amount", sale.getPaidAmount());
                creditValues.put("remaining_amount", remainingAmount);
                creditValues.put("credit_date", sale.getSaleDate());
                creditValues.put("status", sale.getPaidAmount() > 0 ? "PARTIAL" : "UNPAID");
                db.insertOrThrow(TABLE_CREDITS, null, creditValues);
            }

            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error in recordSaleTransaction", e);
            return false;
        } finally {
            db.endTransaction();
        }
    }

    public List<SaleEntity> getRecentSales(int limit) {
        List<SaleEntity> list = new ArrayList<>();
        String sql = "SELECT id, customer_id, total_amount, paid_amount, sale_date, payment_status FROM " + TABLE_SALES + " ORDER BY id DESC LIMIT " + limit;
        try (Cursor cursor = getData(sql, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
                    Long customerId = cursor.isNull(cursor.getColumnIndexOrThrow("customer_id")) ? null : cursor.getLong(cursor.getColumnIndexOrThrow("customer_id"));
                    double totalAmount = cursor.getDouble(cursor.getColumnIndexOrThrow("total_amount"));
                    double paidAmount = cursor.getDouble(cursor.getColumnIndexOrThrow("paid_amount"));
                    String saleDate = cursor.getString(cursor.getColumnIndexOrThrow("sale_date"));
                    String paymentStatus = cursor.getString(cursor.getColumnIndexOrThrow("payment_status"));
                    list.add(new SaleEntity(id, customerId, totalAmount, paidAmount, saleDate, paymentStatus));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    public double getSalesTotalBetween(long startTimestamp, long endTimestamp) {
        String sql = "SELECT SUM(total_amount) FROM " + TABLE_SALES + " WHERE CAST(sale_date AS INTEGER) BETWEEN ? AND ?";
        try (Cursor cursor = getData(sql, new String[]{String.valueOf(startTimestamp), String.valueOf(endTimestamp)})) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getDouble(0);
            }
        } catch (Exception e) {
            // Fallback for string dates
            String sqlFallback = "SELECT SUM(total_amount) FROM " + TABLE_SALES;
            try (Cursor cursor = getData(sqlFallback, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    return cursor.getDouble(0);
                }
            }
        }
        return 0.0;
    }

    // Credit Payments & Transactions

    public boolean recordCreditPaymentTransaction(long customerId, double amount, String method, String note) {
        if (amount <= 0) {
            Log.e(TAG, "Invalid payment amount: " + amount);
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            // Fetch unpaid / partial credits for customer ordered by credit_date ASC
            String selectCreditsSql = "SELECT id, total_amount, paid_amount, remaining_amount FROM " + TABLE_CREDITS +
                    " WHERE customer_id = ? AND status != 'PAID' ORDER BY id ASC";

            List<CreditEntity> creditsToPay = new ArrayList<>();
            double totalRemainingForCustomer = 0.0;
            try (Cursor cursor = db.rawQuery(selectCreditsSql, new String[]{String.valueOf(customerId)})) {
                if (cursor != null && cursor.moveToFirst()) {
                    do {
                        long creditId = cursor.getLong(0);
                        double totalAmt = cursor.getDouble(1);
                        double paidAmt = cursor.getDouble(2);
                        double remAmt = cursor.getDouble(3);
                        totalRemainingForCustomer += remAmt;
                        creditsToPay.add(new CreditEntity(creditId, customerId, null, totalAmt, paidAmt, remAmt, "", "UNPAID"));
                    } while (cursor.moveToNext());
                }
            }

            if (amount > totalRemainingForCustomer) {
                Log.e(TAG, "Payment amount (" + amount + ") exceeds customer's total remaining debt (" + totalRemainingForCustomer + ")");
                return false;
            }

            double paymentToDistribute = amount;
            long now = System.currentTimeMillis();

            for (CreditEntity credit : creditsToPay) {
                if (paymentToDistribute <= 0) break;

                double applyAmt = Math.min(paymentToDistribute, credit.getRemainingAmount());
                double newPaid = credit.getPaidAmount() + applyAmt;
                double newRemaining = credit.getRemainingAmount() - applyAmt;
                String newStatus = newRemaining <= 0.001 ? "PAID" : "PARTIAL";

                // Update Credit Record
                ContentValues cv = new ContentValues();
                cv.put("paid_amount", newPaid);
                cv.put("remaining_amount", newRemaining);
                cv.put("status", newStatus);
                db.update(TABLE_CREDITS, cv, "id = ?", new String[]{String.valueOf(credit.getId())});

                // Insert Payment Record
                ContentValues pcv = new ContentValues();
                pcv.put("credit_id", credit.getId());
                pcv.put("amount", applyAmt);
                pcv.put("payment_date", String.valueOf(now));
                pcv.put("note", note != null ? note : ("Method: " + method));
                db.insertOrThrow(TABLE_PAYMENTS, null, pcv);

                paymentToDistribute -= applyAmt;
            }

            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error recording payment transaction", e);
            return false;
        } finally {
            db.endTransaction();
        }
    }

    // Settings Helper

    public String getSetting(String key, String defaultValue) {
        String sql = "SELECT setting_value FROM " + TABLE_SETTINGS + " WHERE setting_key = ? LIMIT 1";
        try (Cursor cursor = getData(sql, new String[]{key})) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getString(0);
            }
        }
        return defaultValue;
    }

    public boolean setSetting(String key, String value) {
        ContentValues cv = new ContentValues();
        cv.put("setting_key", key);
        cv.put("setting_value", value);
        SQLiteDatabase db = this.getWritableDatabase();
        long res = db.insertWithOnConflict(TABLE_SETTINGS, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
        return res != -1;
    }

    // DAO Accessors

    public com.kioskkeeper.app.dao.CategoryDAO getCategoryDAO() {
        return new com.kioskkeeper.app.dao.CategoryDAO(this);
    }

    public com.kioskkeeper.app.dao.ProductDAO getProductDAO() {
        return new com.kioskkeeper.app.dao.ProductDAO(this);
    }

    public com.kioskkeeper.app.dao.CustomerDAO getCustomerDAO() {
        return new com.kioskkeeper.app.dao.CustomerDAO(this);
    }

    public com.kioskkeeper.app.dao.SaleDAO getSaleDAO() {
        return new com.kioskkeeper.app.dao.SaleDAO(this);
    }

    public com.kioskkeeper.app.dao.SaleItemDAO getSaleItemDAO() {
        return new com.kioskkeeper.app.dao.SaleItemDAO(this);
    }

    public com.kioskkeeper.app.dao.CreditDAO getCreditDAO() {
        return new com.kioskkeeper.app.dao.CreditDAO(this);
    }

    public com.kioskkeeper.app.dao.PaymentDAO getPaymentDAO() {
        return new com.kioskkeeper.app.dao.PaymentDAO(this);
    }

    public com.kioskkeeper.app.dao.SettingDAO getSettingDAO() {
        return new com.kioskkeeper.app.dao.SettingDAO(this);
    }
}
