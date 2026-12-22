package com.kioskkeeper.app.ui.settings;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.kioskkeeper.app.databinding.FragmentSettingsBinding;
import com.kioskkeeper.app.viewmodel.SettingsViewModel;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private SettingsViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(SettingsViewModel.class);

        observeViewModel();
        setupListeners();
    }

    private void observeViewModel() {
        viewModel.getShopName().observe(getViewLifecycleOwner(), name -> {
            binding.tvShopName.setText(name);
        });

        viewModel.getCurrency().observe(getViewLifecycleOwner(), currency -> {
            binding.tvCurrency.setText("Currency: " + currency);
        });
    }

    private void setupListeners() {
        binding.btnBackupData.setOnClickListener(v -> {
            viewModel.backupData(() -> {
                // Success backup
            }, () -> {
                // Error backup
            });
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
