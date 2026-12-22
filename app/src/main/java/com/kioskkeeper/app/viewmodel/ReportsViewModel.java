package com.kioskkeeper.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.kioskkeeper.app.dao.SaleDAO;
import com.kioskkeeper.app.data.model.ReportSummary;
import com.kioskkeeper.app.database.DatabaseHelper;

import java.util.Calendar;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ReportsViewModel extends AndroidViewModel {

    private final SaleDAO saleDAO;
    private final MutableLiveData<ReportSummary> reportSummary = new MutableLiveData<>();
    private final ExecutorService executor;

    public ReportsViewModel(@NonNull Application application) {
        super(application);
        DatabaseHelper dbHelper = DatabaseHelper.getInstance(application);
        saleDAO = new SaleDAO(dbHelper);
        executor = Executors.newSingleThreadExecutor();

        // Default load for Today (Daily)
        loadReportForPeriod("Daily");
    }

    public LiveData<ReportSummary> getReportSummary() {
        return reportSummary;
    }

    public void loadReportForPeriod(String period) {
        executor.execute(() -> {
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);

            long startTime;
            long endTime = System.currentTimeMillis();

            if (period != null) {
                switch (period.toLowerCase()) {
                    case "daily":
                    case "today":
                        startTime = cal.getTimeInMillis();
                        break;
                    case "weekly":
                        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
                        startTime = cal.getTimeInMillis();
                        break;
                    case "monthly":
                        cal.set(Calendar.DAY_OF_MONTH, 1);
                        startTime = cal.getTimeInMillis();
                        break;
                    case "all":
                    default:
                        startTime = 0;
                        break;
                }
            } else {
                startTime = 0;
            }

            ReportSummary summary = saleDAO.getReportSummary(startTime, endTime);
            reportSummary.postValue(summary);
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdown();
    }
}
