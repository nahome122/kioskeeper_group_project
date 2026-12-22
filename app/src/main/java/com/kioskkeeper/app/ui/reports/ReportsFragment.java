package com.kioskkeeper.app.ui.reports;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.tabs.TabLayout;
import com.kioskkeeper.app.MainActivity;
import com.kioskkeeper.app.databinding.FragmentReportsBinding;
import com.kioskkeeper.app.ui.credit.CreditFragment;
import com.kioskkeeper.app.ui.dashboard.DashboardFragment;
import com.kioskkeeper.app.ui.inventory.InventoryFragment;
import com.kioskkeeper.app.ui.sales.SalesFragment;
import com.kioskkeeper.app.ui.settings.SettingsFragment;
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
        setupSidebarNavigation();
        observeViewModel();

        if (binding.ivHeaderMenu != null) {
            binding.ivHeaderMenu.setOnClickListener(v -> com.kioskkeeper.app.utils.NavigationUtils.showNavigationMenu(v, this));
        }
    }

    private void setupSidebarNavigation() {
        if (binding.navItemDashboard != null) binding.navItemDashboard.setOnClickListener(v -> navigateToFragment(new DashboardFragment()));
        if (binding.navItemSale != null) binding.navItemSale.setOnClickListener(v -> navigateToFragment(new SalesFragment()));
        if (binding.navItemCredit != null) binding.navItemCredit.setOnClickListener(v -> navigateToFragment(new CreditFragment()));
        if (binding.navItemReports != null) binding.navItemReports.setOnClickListener(v -> {});
        if (binding.navItemInventory != null) binding.navItemInventory.setOnClickListener(v -> navigateToFragment(new InventoryFragment()));
        if (binding.navItemSettings != null) binding.navItemSettings.setOnClickListener(v -> navigateToFragment(new SettingsFragment()));
        if (binding.navItemLogout != null) binding.navItemLogout.setOnClickListener(v -> Toast.makeText(requireContext(), "Logged out", Toast.LENGTH_SHORT).show());
    }

    private void navigateToFragment(Fragment fragment) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).loadFragment(fragment);
        }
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
