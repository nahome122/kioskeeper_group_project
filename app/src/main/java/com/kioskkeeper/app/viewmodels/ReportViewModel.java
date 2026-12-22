package com.kioskkeeper.app.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.kioskkeeper.app.data.model.ReportSummary;
import com.kioskkeeper.app.database.DatabaseHelper;
import com.kioskkeeper.app.repositories.SaleRepository;

public class ReportViewModel extends AndroidViewModel {
    private final SaleRepository saleRepository;
    private final MutableLiveData<ReportSummary> reportSummary = new MutableLiveData<>();
    private final MutableLiveData<String> errorState = new MutableLiveData<>();

    public ReportViewModel(@NonNull Application application) {
        super(application);
        DatabaseHelper dbHelper = DatabaseHelper.getInstance(application);
        saleRepository = new SaleRepository(dbHelper.getSaleDAO());
        loadReportForPeriod("Daily");
    }

    public LiveData<ReportSummary> getReportSummary() {
        return reportSummary;
    }

    public LiveData<String> getErrorState() {
        return errorState;
    }

    public void loadReportForPeriod(String period) {
        long now = System.currentTimeMillis();
        long start = now - (24L * 3600 * 1000);
        if ("Weekly".equalsIgnoreCase(period)) {
            start = now - (7L * 24 * 3600 * 1000);
        } else if ("Monthly".equalsIgnoreCase(period)) {
            start = now - (30L * 24 * 3600 * 1000);
        }

        saleRepository.getSalesTotalBetween(start, now).observeForever(totalSales -> {
            ReportSummary summary = new ReportSummary(
                    totalSales != null ? totalSales : 0.0,
                    0.0,
                    totalSales != null ? totalSales : 0.0,
                    0
            );
            reportSummary.postValue(summary);
        });
    }
}
