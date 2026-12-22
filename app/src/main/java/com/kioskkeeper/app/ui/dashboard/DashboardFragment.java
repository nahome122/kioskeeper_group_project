package com.kioskkeeper.app.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.kioskkeeper.app.MainActivity;
import com.kioskkeeper.app.adapter.ProductAdapter;
import com.kioskkeeper.app.adapter.RecentSalesAdapter;
import com.kioskkeeper.app.databinding.FragmentDashboardBinding;
import com.kioskkeeper.app.ui.credit.CreditFragment;
import com.kioskkeeper.app.ui.customers.CustomersFragment;
import com.kioskkeeper.app.ui.inventory.InventoryFragment;
import com.kioskkeeper.app.ui.reports.ReportsFragment;
import com.kioskkeeper.app.ui.sales.SalesFragment;
import com.kioskkeeper.app.ui.settings.SettingsFragment;
import com.kioskkeeper.app.utils.CurrencyFormatter;
import com.kioskkeeper.app.viewmodel.DashboardViewModel;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private DashboardViewModel viewModel;
    private RecentSalesAdapter recentSalesAdapter;
    private ProductAdapter lowStockAdapter;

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

        setupRecyclerViews();
        setupQuickActions();
        setupSidebarNavigation();
        observeViewModel();

        if (binding.ivHeaderMenu != null) {
            binding.ivHeaderMenu.setOnClickListener(v -> com.kioskkeeper.app.utils.NavigationUtils.showNavigationMenu(v, this));
        }
    }

    private void setupRecyclerViews() {
        recentSalesAdapter = new RecentSalesAdapter();
        binding.rvRecentSales.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRecentSales.setAdapter(recentSalesAdapter);

        lowStockAdapter = new ProductAdapter(product -> {
            // Click on low stock product / top product
        });
        binding.rvLowStock.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvLowStock.setAdapter(lowStockAdapter);
    }

    private void setupQuickActions() {
        if (binding.btnAddProduct != null) {
            binding.btnAddProduct.setOnClickListener(v -> navigateToFragment(new InventoryFragment()));
        }
        if (binding.btnRecordSale != null) {
            binding.btnRecordSale.setOnClickListener(v -> navigateToFragment(new SalesFragment()));
        }
        if (binding.btnAddCustomer != null) {
            binding.btnAddCustomer.setOnClickListener(v -> navigateToFragment(new CustomersFragment()));
        }
        if (binding.btnReceivePayment != null) {
            binding.btnReceivePayment.setOnClickListener(v -> navigateToFragment(new CreditFragment()));
        }
    }

    private void setupSidebarNavigation() {
        if (binding.navItemDashboard != null) binding.navItemDashboard.setOnClickListener(v -> {});
        if (binding.navItemSale != null) binding.navItemSale.setOnClickListener(v -> navigateToFragment(new SalesFragment()));
        if (binding.navItemCredit != null) binding.navItemCredit.setOnClickListener(v -> navigateToFragment(new CreditFragment()));
        if (binding.navItemReports != null) binding.navItemReports.setOnClickListener(v -> navigateToFragment(new ReportsFragment()));
        if (binding.navItemInventory != null) binding.navItemInventory.setOnClickListener(v -> navigateToFragment(new InventoryFragment()));
        if (binding.navItemSettings != null) binding.navItemSettings.setOnClickListener(v -> navigateToFragment(new SettingsFragment()));
        if (binding.navItemLogout != null) binding.navItemLogout.setOnClickListener(v -> Toast.makeText(requireContext(), "Logged out", Toast.LENGTH_SHORT).show());
    }

    private void navigateToFragment(Fragment fragment) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).loadFragment(fragment);
        }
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

        viewModel.getRecentSales().observe(getViewLifecycleOwner(), sales -> {
            recentSalesAdapter.setSalesList(sales);
        });

        viewModel.getLowStockProducts().observe(getViewLifecycleOwner(), products -> {
            lowStockAdapter.setProductList(products);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
