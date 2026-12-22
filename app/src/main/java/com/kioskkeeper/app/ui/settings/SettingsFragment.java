package com.kioskkeeper.app.ui.settings;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.kioskkeeper.app.MainActivity;
import com.kioskkeeper.app.databinding.FragmentSettingsBinding;
import com.kioskkeeper.app.ui.credit.CreditFragment;
import com.kioskkeeper.app.ui.customers.CustomersFragment;
import com.kioskkeeper.app.ui.dashboard.DashboardFragment;
import com.kioskkeeper.app.ui.inventory.InventoryFragment;
import com.kioskkeeper.app.ui.reports.ReportsFragment;
import com.kioskkeeper.app.ui.sales.SalesFragment;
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
        setupSidebarNavigation();

        if (binding.ivHeaderMenu != null) {
            binding.ivHeaderMenu.setOnClickListener(v -> com.kioskkeeper.app.utils.NavigationUtils.showNavigationMenu(v, this));
        }
    }

    private void setupSidebarNavigation() {
        if (binding.navItemDashboard != null) binding.navItemDashboard.setOnClickListener(v -> navigateToFragment(new DashboardFragment()));
        if (binding.navItemSale != null) binding.navItemSale.setOnClickListener(v -> navigateToFragment(new SalesFragment()));
        if (binding.navItemCredit != null) binding.navItemCredit.setOnClickListener(v -> navigateToFragment(new CreditFragment()));
        if (binding.navItemReports != null) binding.navItemReports.setOnClickListener(v -> navigateToFragment(new ReportsFragment()));
        if (binding.navItemInventory != null) binding.navItemInventory.setOnClickListener(v -> navigateToFragment(new InventoryFragment()));
        if (binding.navItemSettings != null) binding.navItemSettings.setOnClickListener(v -> {});
        if (binding.navItemLogout != null) binding.navItemLogout.setOnClickListener(v -> Toast.makeText(requireContext(), "Logged out", Toast.LENGTH_SHORT).show());
    }

    private void navigateToFragment(Fragment fragment) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).loadFragment(fragment);
        }
    }

    private void observeViewModel() {
        viewModel.getShopName().observe(getViewLifecycleOwner(), name -> {
            if (binding.etShopName.getText().toString().isEmpty()) {
                binding.etShopName.setText(name);
            }
        });

        viewModel.getShopAddress().observe(getViewLifecycleOwner(), address -> {
            if (binding.etShopAddress.getText().toString().isEmpty()) {
                binding.etShopAddress.setText(address);
            }
        });

        viewModel.getShopPhone().observe(getViewLifecycleOwner(), phone -> {
            if (binding.etShopPhone.getText().toString().isEmpty()) {
                binding.etShopPhone.setText(phone);
            }
        });

        viewModel.getCurrency().observe(getViewLifecycleOwner(), currency -> {
            if (binding.etCurrency.getText().toString().isEmpty()) {
                binding.etCurrency.setText(currency);
            }
        });

        viewModel.getLowStockThreshold().observe(getViewLifecycleOwner(), threshold -> {
            if (binding.etLowStockThreshold.getText().toString().isEmpty()) {
                binding.etLowStockThreshold.setText(threshold);
            }
        });
    }

    private void setupListeners() {
        binding.btnSaveSettings.setOnClickListener(v -> {
            String name = binding.etShopName.getText().toString().trim();
            String address = binding.etShopAddress.getText().toString().trim();
            String phone = binding.etShopPhone.getText().toString().trim();
            String currency = binding.etCurrency.getText().toString().trim();
            String threshold = binding.etLowStockThreshold.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(requireContext(), "Shop name cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            viewModel.saveSettings(name, address, phone, currency.isEmpty() ? "Ethiopian Birr (ETB)" : currency, threshold.isEmpty() ? "5" : threshold);
            Toast.makeText(requireContext(), "Settings saved successfully", Toast.LENGTH_SHORT).show();
        });

        binding.btnBackupData.setOnClickListener(v -> {
            viewModel.backupData(() -> {
                Toast.makeText(requireContext(), "Database backed up successfully", Toast.LENGTH_SHORT).show();
            }, () -> {
                Toast.makeText(requireContext(), "Backup failed", Toast.LENGTH_SHORT).show();
            });
        });

        binding.btnRestoreData.setOnClickListener(v -> {
            viewModel.restoreData(() -> {
                Toast.makeText(requireContext(), "Database restored successfully", Toast.LENGTH_SHORT).show();
            }, () -> {
                Toast.makeText(requireContext(), "Restore failed", Toast.LENGTH_SHORT).show();
            });
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
