package com.kioskkeeper.app.ui.reports;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.tabs.TabLayout;
import com.kioskkeeper.app.databinding.FragmentReportsBinding;
import com.kioskkeeper.app.utils.CurrencyFormatter;
import com.kioskkeeper.app.viewmodel.ReportsViewModel;

public class ReportsFragment extends Fragment {

    private FragmentReportsBinding binding;
    private ReportsViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentReportsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ReportsViewModel.class);

        setupTabs();
        observeViewModel();
    }

    private void setupTabs() {
        binding.tabLayoutReports.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getText() != null) {
                    viewModel.loadReportForPeriod(tab.getText().toString());
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void observeViewModel() {
        viewModel.getReportSummary().observe(getViewLifecycleOwner(), summary -> {
            if (summary != null) {
                binding.tvSummarySales.setText("Sales: " + CurrencyFormatter.format(summary.getTotalSales()));
                binding.tvSummaryPurchase.setText("Purchase: " + CurrencyFormatter.format(summary.getTotalPurchases()));
                binding.tvSummaryProfit.setText("Profit: " + CurrencyFormatter.format(summary.getGrossProfit()));
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
