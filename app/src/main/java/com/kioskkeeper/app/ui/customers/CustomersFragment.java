package com.kioskkeeper.app.ui.customers;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.kioskkeeper.app.MainActivity;
import com.kioskkeeper.app.R;
import com.kioskkeeper.app.adapter.CustomerAdapter;
import com.kioskkeeper.app.data.entity.CustomerEntity;
import com.kioskkeeper.app.databinding.FragmentCustomersBinding;
import com.kioskkeeper.app.ui.credit.CreditFragment;
import com.kioskkeeper.app.ui.dashboard.DashboardFragment;
import com.kioskkeeper.app.ui.inventory.InventoryFragment;
import com.kioskkeeper.app.ui.reports.ReportsFragment;
import com.kioskkeeper.app.ui.sales.SalesFragment;
import com.kioskkeeper.app.ui.settings.SettingsFragment;
import com.kioskkeeper.app.utils.CurrencyFormatter;
import com.kioskkeeper.app.viewmodel.CustomerViewModel;

public class CustomersFragment extends Fragment {

    private FragmentCustomersBinding binding;
    private CustomerViewModel viewModel;
    private CustomerAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCustomersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(CustomerViewModel.class);

        setupRecyclerView();
        setupSearchInput();
        setupClickListeners();
        setupSidebarNavigation();
        observeViewModel();

        if (binding.ivHeaderMenu != null) {
            binding.ivHeaderMenu.setOnClickListener(v -> com.kioskkeeper.app.utils.NavigationUtils.showNavigationMenu(v, this));
        }
    }

    private void setupRecyclerView() {
        adapter = new CustomerAdapter(this::showCustomerDetailsDialog);
        binding.rvCustomers.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCustomers.setAdapter(adapter);
    }

    private void setupSearchInput() {
        binding.etSearchCustomer.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setSearchQuery(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupClickListeners() {
        binding.btnAddCustomer.setOnClickListener(v -> showAddCustomerDialog());
    }

    private void setupSidebarNavigation() {
        if (binding.navItemDashboard != null) binding.navItemDashboard.setOnClickListener(v -> navigateToFragment(new DashboardFragment()));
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

    private void showAddCustomerDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_customer_form, null);
        builder.setView(dialogView);

        EditText etName = dialogView.findViewById(R.id.etCustomerName);
        EditText etPhone = dialogView.findViewById(R.id.etCustomerPhone);
        EditText etAddress = dialogView.findViewById(R.id.etCustomerAddress);

        builder.setTitle("Add New Customer")
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String phone = etPhone.getText().toString().trim();
                    String address = etAddress.getText().toString().trim();

                    if (name.isEmpty()) {
                        Toast.makeText(requireContext(), "Customer name cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    CustomerEntity customer = new CustomerEntity(name, phone, address, 0.0);
                    viewModel.addCustomer(customer);
                    Toast.makeText(requireContext(), "Customer added successfully", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        builder.create().show();
    }

    private void showCustomerDetailsDialog(CustomerEntity customer) {
        new AlertDialog.Builder(requireContext())
                .setTitle(customer.getName())
                .setMessage("Phone: " + (customer.getPhone() != null ? customer.getPhone() : "N/A") +
                        "\nAddress: " + (customer.getAddress() != null ? customer.getAddress() : "N/A") +
                        "\nOutstanding Debt: " + CurrencyFormatter.format(customer.getTotalDebt()))
                .setPositiveButton("Close", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void observeViewModel() {
        viewModel.getAllCustomers().observe(getViewLifecycleOwner(), customers -> {
            adapter.setCustomerList(customers);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
