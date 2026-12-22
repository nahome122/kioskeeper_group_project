package com.kioskkeeper.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.kioskkeeper.app.data.entity.ProductEntity;
import com.kioskkeeper.app.data.entity.SaleEntity;
import com.kioskkeeper.app.repository.KioskRepository;

import java.util.Calendar;
import java.util.List;

public class DashboardViewModel extends AndroidViewModel {

    private final KioskRepository repository;
    private final LiveData<Integer> totalStock;
    private final LiveData<Integer> totalCustomers;
    private final LiveData<Double> totalDebt;
    private final LiveData<Double> todaySales;
    private final LiveData<List<SaleEntity>> recentSales;
    private final LiveData<List<ProductEntity>> lowStockProducts;

    public DashboardViewModel(@NonNull Application application) {
        super(application);
        repository = new KioskRepository(application);
        totalStock = repository.getTotalStockCount();
        totalCustomers = repository.getCustomerCount();
        totalDebt = repository.getTotalDebtSum();

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long startOfDay = cal.getTimeInMillis();
        long endOfDay = System.currentTimeMillis();

        todaySales = repository.getTodaySalesTotal(startOfDay, endOfDay);
        recentSales = repository.getRecentSales(5);
        lowStockProducts = repository.getLowStockProducts();
    }

    public LiveData<Integer> getTotalStock() {
        return totalStock;
    }

    public LiveData<Integer> getTotalCustomers() {
        return totalCustomers;
    }

    public LiveData<Double> getTotalDebt() {
        return totalDebt;
    }

    public LiveData<Double> getTodaySales() {
        return todaySales;
    }

    public LiveData<List<SaleEntity>> getRecentSales() {
        return recentSales;
    }

    public LiveData<List<ProductEntity>> getLowStockProducts() {
        return lowStockProducts;
    }
}
