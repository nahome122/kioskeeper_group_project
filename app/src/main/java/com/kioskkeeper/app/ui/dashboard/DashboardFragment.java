package com.kioskkeeper.app.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.kioskkeeper.app.databinding.FragmentDashboardBinding;
import com.kioskkeeper.app.utils.CurrencyFormatter;
import com.kioskkeeper.app.viewmodel.DashboardViewModel;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private DashboardViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

        observeViewModel();
    }

    private void observeViewModel() {
        viewModel.getTotalStock().observe(getViewLifecycleOwner(), stock -> {
            binding.tvTotalStock.setText(String.valueOf(stock != null ? stock : 0));
        });

        viewModel.getTodaySales().observe(getViewLifecycleOwner(), sales -> {
            binding.tvTodaySales.setText(CurrencyFormatter.format(sales != null ? sales : 0.0));
        });

        viewModel.getTotalCustomers().observe(getViewLifecycleOwner(), customers -> {
            binding.tvCustomersCount.setText(String.valueOf(customers != null ? customers : 0));
        });

        viewModel.getTotalDebt().observe(getViewLifecycleOwner(), debt -> {
            binding.tvTotalDebt.setText(CurrencyFormatter.format(debt != null ? debt : 0.0));
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
