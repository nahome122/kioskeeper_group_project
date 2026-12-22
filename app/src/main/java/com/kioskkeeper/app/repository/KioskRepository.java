package com.kioskkeeper.app.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.kioskkeeper.app.dao.CategoryDAO;
import com.kioskkeeper.app.dao.CreditDAO;
import com.kioskkeeper.app.dao.CustomerDAO;
import com.kioskkeeper.app.dao.PaymentDAO;
import com.kioskkeeper.app.dao.ProductDAO;
import com.kioskkeeper.app.dao.SaleDAO;
import com.kioskkeeper.app.dao.SaleItemDAO;
import com.kioskkeeper.app.dao.SettingDAO;
import com.kioskkeeper.app.data.entity.CategoryEntity;
import com.kioskkeeper.app.data.entity.CustomerEntity;
import com.kioskkeeper.app.data.entity.ProductEntity;
import com.kioskkeeper.app.data.entity.SaleEntity;
import com.kioskkeeper.app.data.entity.SaleItemEntity;
import com.kioskkeeper.app.database.DatabaseHelper;
import com.kioskkeeper.app.models.Category;
import com.kioskkeeper.app.models.Customer;
import com.kioskkeeper.app.models.Product;
import com.kioskkeeper.app.models.Sale;
import com.kioskkeeper.app.models.SaleItem;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class KioskRepository {

    private final DatabaseHelper dbHelper;
    private final CategoryDAO categoryDAO;
    private final ProductDAO productDAO;
    private final CustomerDAO customerDAO;
    private final SaleDAO saleDAO;
    private final SaleItemDAO saleItemDAO;
    private final CreditDAO creditDAO;
    private final PaymentDAO paymentDAO;
    private final SettingDAO settingDAO;

    private final ExecutorService executor;

    // LiveData cache for MVVM UI observing
    private final MutableLiveData<List<ProductEntity>> allProducts = new MutableLiveData<>();
    private final MutableLiveData<List<CategoryEntity>> allCategories = new MutableLiveData<>();
    private final MutableLiveData<List<CustomerEntity>> allCustomers = new MutableLiveData<>();
    private final MutableLiveData<List<CustomerEntity>> indebtedCustomers = new MutableLiveData<>();
    private final MutableLiveData<Integer> totalStockCount = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> customerCount = new MutableLiveData<>(0);
    private final MutableLiveData<Double> totalDebtSum = new MutableLiveData<>(0.0);
    private final MutableLiveData<Double> totalPaidSum = new MutableLiveData<>(0.0);
    private final MutableLiveData<List<SaleEntity>> recentSales = new MutableLiveData<>();

    public KioskRepository(Application application) {
        dbHelper = DatabaseHelper.getInstance(application);
        categoryDAO = new CategoryDAO(dbHelper);
        productDAO = new ProductDAO(dbHelper);
        customerDAO = new CustomerDAO(dbHelper);
        saleDAO = new SaleDAO(dbHelper);
        saleItemDAO = new SaleItemDAO(dbHelper);
        creditDAO = new CreditDAO(dbHelper);
        paymentDAO = new PaymentDAO(dbHelper);
        settingDAO = new SettingDAO(dbHelper);

        executor = Executors.newFixedThreadPool(4);
        refreshAllData();
    }

    public CategoryDAO getCategoryDAO() {
        return categoryDAO;
    }

    public ProductDAO getProductDAO() {
        return productDAO;
    }

    public CustomerDAO getCustomerDAO() {
        return customerDAO;
    }

    public SaleDAO getSaleDAO() {
        return saleDAO;
    }

    public SaleItemDAO getSaleItemDAO() {
        return saleItemDAO;
    }

    public CreditDAO getCreditDAO() {
        return creditDAO;
    }

    public PaymentDAO getPaymentDAO() {
        return paymentDAO;
    }

    public SettingDAO getSettingDAO() {
        return settingDAO;
    }

    public void refreshAllData() {
        executor.execute(() -> {
            allProducts.postValue(toProductEntityList(productDAO.getAll()));
            allCategories.postValue(toCategoryEntityList(categoryDAO.getAll()));
            allCustomers.postValue(toCustomerEntityList(customerDAO.getAll()));
            indebtedCustomers.postValue(toCustomerEntityList(customerDAO.getIndebtedCustomers()));
            totalStockCount.postValue(productDAO.getTotalStockCount());
            customerCount.postValue(customerDAO.getCustomerCount());
            totalDebtSum.postValue(customerDAO.getTotalDebtSum());
            totalPaidSum.postValue(dbHelper.getTotalPaidSum());
            recentSales.postValue(toSaleEntityList(saleDAO.getRecentSales(10)));
        });
    }

    // Product & Inventory

    public LiveData<List<ProductEntity>> getAllProducts() {
        return allProducts;
    }

    public LiveData<List<ProductEntity>> searchProducts(String query) {
        MutableLiveData<List<ProductEntity>> searchResult = new MutableLiveData<>();
        executor.execute(() -> {
            searchResult.postValue(toProductEntityList(productDAO.search(query)));
        });
        return searchResult;
    }

    public LiveData<Integer> getTotalStockCount() {
        return totalStockCount;
    }

    public void insertProduct(ProductEntity product) {
        executor.execute(() -> {
            productDAO.insert(product);
            refreshAllData();
        });
    }

    public void updateProduct(ProductEntity product) {
        executor.execute(() -> {
            productDAO.update(product);
            refreshAllData();
        });
    }

    public void deleteProduct(ProductEntity product) {
        executor.execute(() -> {
            if (product != null) {
                productDAO.delete(product.getId());
                refreshAllData();
            }
        });
    }

    // Categories

    public LiveData<List<CategoryEntity>> getAllCategories() {
        return allCategories;
    }

    public void insertCategory(CategoryEntity category) {
        executor.execute(() -> {
            categoryDAO.insert(category);
            refreshAllData();
        });
    }

    // Customers & Credit

    public LiveData<List<CustomerEntity>> getAllCustomers() {
        return allCustomers;
    }

    public LiveData<List<CustomerEntity>> searchCustomers(String query) {
        MutableLiveData<List<CustomerEntity>> searchResult = new MutableLiveData<>();
        executor.execute(() -> {
            searchResult.postValue(toCustomerEntityList(customerDAO.search(query)));
        });
        return searchResult;
    }

    public LiveData<List<CustomerEntity>> getIndebtedCustomers() {
        return indebtedCustomers;
    }

    public LiveData<Integer> getCustomerCount() {
        return customerCount;
    }

    public LiveData<Double> getTotalDebtSum() {
        return totalDebtSum;
    }

    public LiveData<Double> getTotalPaidSum() {
        return totalPaidSum;
    }

    public void insertCustomer(CustomerEntity customer) {
        executor.execute(() -> {
            customerDAO.insert(customer);
            refreshAllData();
        });
    }

    public void addManualCredit(long customerId, double amount, Runnable onSuccess, Runnable onError) {
        executor.execute(() -> {
            long id = dbHelper.addManualCredit(customerId, amount);
            if (id != -1) {
                refreshAllData();
                if (onSuccess != null) onSuccess.run();
            } else {
                if (onError != null) onError.run();
            }
        });
    }

    public void recordPayment(long customerId, double amount, String method, String note) {
        executor.execute(() -> {
            boolean success = paymentDAO.recordPaymentTransaction(customerId, amount, method, note);
            if (success) {
                refreshAllData();
            }
        });
    }

    public void recordPayment(long customerId, double amount, String method, String note, Runnable onSuccess, androidx.core.util.Consumer<String> onError) {
        executor.execute(() -> {
            boolean success = paymentDAO.recordPaymentTransaction(customerId, amount, method, note);
            if (success) {
                refreshAllData();
                if (onSuccess != null) onSuccess.run();
            } else {
                if (onError != null) onError.accept("Payment failed. Amount may exceed remaining debt or no unpaid credit found.");
            }
        });
    }

    // Sales Recording

    public LiveData<List<SaleEntity>> getRecentSales(int limit) {
        return recentSales;
    }

    public LiveData<Double> getTodaySalesTotal(long startOfDay, long endOfDay) {
        MutableLiveData<Double> todaySales = new MutableLiveData<>(0.0);
        executor.execute(() -> {
            todaySales.postValue(saleDAO.getSalesTotalBetween(startOfDay, endOfDay));
        });
        return todaySales;
    }

    public void recordSale(SaleEntity sale, List<SaleItemEntity> items, Runnable onSuccess, Runnable onError) {
        executor.execute(() -> {
            List<SaleItem> saleItems = new ArrayList<>(items);
            boolean success = saleDAO.recordSaleTransaction(sale, saleItems);
            if (success) {
                refreshAllData();
                if (onSuccess != null) onSuccess.run();
            } else {
                if (onError != null) onError.run();
            }
        });
    }

    public LiveData<List<ProductEntity>> getLowStockProducts() {
        MutableLiveData<List<ProductEntity>> lowStock = new MutableLiveData<>();
        executor.execute(() -> {
            lowStock.postValue(toProductEntityList(productDAO.getLowStockProducts()));
        });
        return lowStock;
    }

    // Helpers to map base models to entity classes

    private List<ProductEntity> toProductEntityList(List<Product> products) {
        List<ProductEntity> list = new ArrayList<>();
        if (products != null) {
            for (Product p : products) {
                list.add(new ProductEntity(
                        p.getId(),
                        p.getCategoryId() != null ? (long) p.getCategoryId() : null,
                        p.getName(),
                        p.getBarcode(),
                        p.getPurchasePrice(),
                        p.getSellingPrice(),
                        p.getQuantity(),
                        p.getLowStockLimit(),
                        p.getCreatedAt()
                ));
            }
        }
        return list;
    }

    private List<CategoryEntity> toCategoryEntityList(List<Category> categories) {
        List<CategoryEntity> list = new ArrayList<>();
        if (categories != null) {
            for (Category c : categories) {
                list.add(new CategoryEntity(c.getId(), c.getName(), c.getDescription()));
            }
        }
        return list;
    }

    private List<CustomerEntity> toCustomerEntityList(List<Customer> customers) {
        List<CustomerEntity> list = new ArrayList<>();
        if (customers != null) {
            for (Customer c : customers) {
                list.add(new CustomerEntity(c.getId(), c.getName(), c.getPhone(), c.getAddress(), c.getTotalDebt()));
            }
        }
        return list;
    }

    private List<SaleEntity> toSaleEntityList(List<Sale> sales) {
        List<SaleEntity> list = new ArrayList<>();
        if (sales != null) {
            for (Sale s : sales) {
                list.add(new SaleEntity(
                        s.getId(),
                        s.getCustomerId() != null ? (long) s.getCustomerId() : null,
                        s.getTotalAmount(),
                        s.getPaidAmount(),
                        s.getSaleDate(),
                        s.getPaymentStatus()
                ));
            }
        }
        return list;
    }
}
