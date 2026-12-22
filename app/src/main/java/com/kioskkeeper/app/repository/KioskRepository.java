package com.kioskkeeper.app.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.kioskkeeper.app.data.dao.CategoryDao;
import com.kioskkeeper.app.data.dao.CustomerDao;
import com.kioskkeeper.app.data.dao.PaymentDao;
import com.kioskkeeper.app.data.dao.ProductDao;
import com.kioskkeeper.app.data.dao.SaleDao;
import com.kioskkeeper.app.data.database.AppDatabase;
import com.kioskkeeper.app.data.entity.CategoryEntity;
import com.kioskkeeper.app.data.entity.CustomerEntity;
import com.kioskkeeper.app.data.entity.PaymentEntity;
import com.kioskkeeper.app.data.entity.ProductEntity;
import com.kioskkeeper.app.data.entity.SaleEntity;
import com.kioskkeeper.app.data.entity.SaleItemEntity;

import java.util.List;

public class KioskRepository {

    private final ProductDao productDao;
    private final CategoryDao categoryDao;
    private final CustomerDao customerDao;
    private final SaleDao saleDao;
    private final PaymentDao paymentDao;

    public KioskRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        productDao = db.productDao();
        categoryDao = db.categoryDao();
        customerDao = db.customerDao();
        saleDao = db.saleDao();
        paymentDao = db.paymentDao();
    }

    // Product & Inventory
    public LiveData<List<ProductEntity>> getAllProducts() {
        return productDao.getAllProducts();
    }

    public LiveData<List<ProductEntity>> searchProducts(String query) {
        return productDao.searchProducts(query);
    }

    public LiveData<Integer> getTotalStockCount() {
        return productDao.getTotalStockCount();
    }

    public void insertProduct(ProductEntity product) {
        AppDatabase.databaseWriteExecutor.execute(() -> productDao.insert(product));
    }

    public void updateProduct(ProductEntity product) {
        AppDatabase.databaseWriteExecutor.execute(() -> productDao.update(product));
    }

    public void deleteProduct(ProductEntity product) {
        AppDatabase.databaseWriteExecutor.execute(() -> productDao.delete(product));
    }

    // Categories
    public LiveData<List<CategoryEntity>> getAllCategories() {
        return categoryDao.getAllCategories();
    }

    public void insertCategory(CategoryEntity category) {
        AppDatabase.databaseWriteExecutor.execute(() -> categoryDao.insert(category));
    }

    // Customers & Credit
    public LiveData<List<CustomerEntity>> getAllCustomers() {
        return customerDao.getAllCustomers();
    }

    public LiveData<List<CustomerEntity>> getIndebtedCustomers() {
        return customerDao.getIndebtedCustomers();
    }

    public LiveData<Integer> getCustomerCount() {
        return customerDao.getCustomerCount();
    }

    public LiveData<Double> getTotalDebtSum() {
        return customerDao.getTotalDebtSum();
    }

    public void insertCustomer(CustomerEntity customer) {
        AppDatabase.databaseWriteExecutor.execute(() -> customerDao.insert(customer));
    }

    public void recordPayment(long customerId, double amount, String method, String note) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long now = System.currentTimeMillis();
            PaymentEntity payment = new PaymentEntity(customerId, now, amount, method, note);
            paymentDao.insert(payment);
            customerDao.reduceDebt(customerId, amount);
        });
    }

    // Sales Recording (Atomic Stock Deduction & Debt Update)
    public LiveData<List<SaleEntity>> getRecentSales(int limit) {
        return saleDao.getRecentSales(limit);
    }

    public LiveData<Double> getTodaySalesTotal(long startOfDay, long endOfDay) {
        return saleDao.getSalesTotalBetween(startOfDay, endOfDay);
    }

    public void recordSale(SaleEntity sale, List<SaleItemEntity> items, Runnable onSuccess, Runnable onError) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            // Verify stock availability for all items
            for (SaleItemEntity item : items) {
                ProductEntity product = productDao.getProductById(item.getProductId());
                if (product == null || product.getQuantity() < item.getQuantity()) {
                    if (onError != null) onError.run();
                    return;
                }
            }

            // Execute sale insertion & stock deduction
            long saleId = saleDao.insertSale(sale);
            for (SaleItemEntity item : items) {
                item.setSaleId(saleId);
                productDao.deductStock(item.getProductId(), item.getQuantity());
            }
            saleDao.insertSaleItems(items);

            // Update customer debt if credit sale
            if ("CREDIT".equalsIgnoreCase(sale.getPaymentType()) && sale.getCustomerId() != null) {
                double debtAdded = sale.getTotalAmount() - sale.getAmountPaid();
                if (debtAdded > 0) {
                    customerDao.addDebt(sale.getCustomerId(), debtAdded);
                }
            }

            if (onSuccess != null) onSuccess.run();
        });
    }
}
