package com.kioskkeeper.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.kioskkeeper.app.data.model.ReportSummary;
import com.kioskkeeper.app.repository.KioskRepository;

public class ReportsViewModel extends AndroidViewModel {

    private final KioskRepository repository;
    private final MutableLiveData<ReportSummary> reportSummary = new MutableLiveData<>();

    public ReportsViewModel(@NonNull Application application) {
        super(application);
        repository = new KioskRepository(application);
    }

    public LiveData<ReportSummary> getReportSummary() {
        return reportSummary;
    }

    public void loadReportForPeriod(String period) {
        // Daily, Weekly, Monthly report loading logic
    }
}
