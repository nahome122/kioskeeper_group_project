package com.kioskkeeper.app.ui.credit;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.kioskkeeper.app.MainActivity;
import com.kioskkeeper.app.R;
import com.kioskkeeper.app.adapter.CustomerDebtAdapter;
import com.kioskkeeper.app.data.entity.CustomerEntity;
import com.kioskkeeper.app.databinding.FragmentCreditBinding;
import com.kioskkeeper.app.ui.dashboard.DashboardFragment;
import com.kioskkeeper.app.ui.inventory.InventoryFragment;
import com.kioskkeeper.app.ui.reports.ReportsFragment;
import com.kioskkeeper.app.ui.sales.SalesFragment;
import com.kioskkeeper.app.ui.settings.SettingsFragment;
import com.kioskkeeper.app.utils.CurrencyFormatter;
import com.kioskkeeper.app.viewmodel.CreditViewModel;

import java.util.ArrayList;
import java.util.List;

public class CreditFragment extends Fragment {

    private FragmentCreditBinding binding;
    private CreditViewModel viewModel;
    private CustomerDebtAdapter debtAdapter;
    private final List<CustomerEntity> customerList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCreditBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(CreditViewModel.class);

        setupRecyclerView();
        setupAddCreditForm();
        setupSidebarNavigation();
        observeViewModel();

        if (binding.ivHeaderMenu != null) {
            binding.ivHeaderMenu.setOnClickListener(v -> com.kioskkeeper.app.utils.NavigationUtils.showNavigationMenu(v, this));
        }
    }

    private void setupRecyclerView() {
        debtAdapter = new CustomerDebtAdapter(new CustomerDebtAdapter.OnCreditActionListener() {
            @Override
            public void onPayClick(CustomerEntity customer) {
                showPaymentDialog(customer);
            }

            @Override
            public void onViewClick(CustomerEntity customer) {
                showCustomerCreditDetailsDialog(customer);
            }

            @Override
            public void onEditClick(CustomerEntity customer) {
                showEditCustomerCreditDialog(customer);
            }
        });
        binding.rvCustomerDebt.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCustomerDebt.setAdapter(debtAdapter);
    }

    private void setupAddCreditForm() {
        binding.btnAddCreditSubmit.setOnClickListener(v -> {
            if (customerList.isEmpty()) {
                Toast.makeText(requireContext(), "No customers found. Please add a customer first.", Toast.LENGTH_LONG).show();
                return;
            }

            int selectedPosition = binding.spinnerCustomer.getSelectedItemPosition();
            String amountStr = binding.etAddCreditAmount.getText().toString().trim();

            if (selectedPosition < 0 || selectedPosition >= customerList.size()) {
                Toast.makeText(requireContext(), "Please select a valid customer", Toast.LENGTH_SHORT).show();
                return;
            }

            if (amountStr.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter credit amount", Toast.LENGTH_SHORT).show();
                return;
            }

            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                Toast.makeText(requireContext(), "Amount must be greater than 0", Toast.LENGTH_SHORT).show();
                return;
            }

            CustomerEntity selectedCustomer = customerList.get(selectedPosition);

            viewModel.addCredit(selectedCustomer.getId(), amount, () -> {
                if (isAdded() && getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(requireContext(), "Credit added successfully for " + selectedCustomer.getName(), Toast.LENGTH_SHORT).show();
                        binding.etAddCreditAmount.setText("");
                    });
                }
            }, () -> {
                if (isAdded() && getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(requireContext(), "Failed to add credit", Toast.LENGTH_SHORT).show();
                    });
                }
            });
        });
    }

    private void setupSidebarNavigation() {
        if (binding.navItemDashboard != null) binding.navItemDashboard.setOnClickListener(v -> navigateToFragment(new DashboardFragment()));
        if (binding.navItemSale != null) binding.navItemSale.setOnClickListener(v -> navigateToFragment(new SalesFragment()));
        if (binding.navItemCredit != null) binding.navItemCredit.setOnClickListener(v -> {});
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

    private void showCustomerCreditDetailsDialog(CustomerEntity customer) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Credit Details - " + customer.getName())
                .setMessage("Customer Name: " + customer.getName() +
                        "\nPhone: " + (customer.getPhone() != null ? customer.getPhone() : "N/A") +
                        "\nAddress: " + (customer.getAddress() != null ? customer.getAddress() : "N/A") +
                        "\nOutstanding Balance: " + CurrencyFormatter.format(customer.getTotalDebt()))
                .setPositiveButton("Receive Payment", (dialog, which) -> showPaymentDialog(customer))
                .setNegativeButton("Close", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void showEditCustomerCreditDialog(CustomerEntity customer) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_customer_form, null);
        builder.setView(dialogView);

        EditText etName = dialogView.findViewById(R.id.etCustomerName);
        EditText etPhone = dialogView.findViewById(R.id.etCustomerPhone);
        EditText etAddress = dialogView.findViewById(R.id.etCustomerAddress);

        etName.setText(customer.getName());
        etPhone.setText(customer.getPhone());
        etAddress.setText(customer.getAddress());

        builder.setTitle("Edit Customer Credit Profile")
                .setPositiveButton("Update", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(requireContext(), "Customer name cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    customer.setName(name);
                    customer.setPhone(etPhone.getText().toString().trim());
                    customer.setAddress(etAddress.getText().toString().trim());
                    Toast.makeText(requireContext(), "Customer profile updated successfully", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void showPaymentDialog(CustomerEntity customer) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_payment_form, null);
        builder.setView(dialogView);

        EditText etAmount = dialogView.findViewById(R.id.etPaymentAmount);
        TextView tvDebtInfo = dialogView.findViewById(R.id.tvDebtInfo);
        tvDebtInfo.setText("Current Debt: " + CurrencyFormatter.format(customer.getTotalDebt()));

        builder.setTitle("Receive Payment - " + customer.getName())
                .setPositiveButton("Pay", (dialog, which) -> {
                    String amountStr = etAmount.getText().toString().trim();
                    if (amountStr.isEmpty()) {
                        Toast.makeText(requireContext(), "Please enter payment amount", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    double amount = Double.parseDouble(amountStr);
                    if (amount <= 0) {
                        Toast.makeText(requireContext(), "Amount must be greater than 0", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (amount > customer.getTotalDebt()) {
                        Toast.makeText(requireContext(), "Payment cannot exceed outstanding balance (" + CurrencyFormatter.format(customer.getTotalDebt()) + ")", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    viewModel.recordPayment(customer.getId(), amount, "CASH", "Payment received", () -> {
                        if (isAdded() && getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                Toast.makeText(requireContext(), "Payment recorded successfully!", Toast.LENGTH_SHORT).show();
                                dialog.dismiss();
                            });
                        }
                    }, errorMsg -> {
                        if (isAdded() && getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_LONG).show();
                            });
                        }
                    });
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void observeViewModel() {
        viewModel.getIndebtedCustomers().observe(getViewLifecycleOwner(), customers -> {
            debtAdapter.setCustomerList(customers);
            if (binding.tvTotalCustomersCount != null) {
                binding.tvTotalCustomersCount.setText(String.valueOf(customers != null ? customers.size() : 0));
            }
        });

        viewModel.getAllCustomers().observe(getViewLifecycleOwner(), customers -> {
            customerList.clear();
            if (customers != null) customerList.addAll(customers);

            List<String> names = new ArrayList<>();
            for (CustomerEntity c : customerList) {
                names.add(c.getName() + (c.getPhone() != null && !c.getPhone().isEmpty() ? " (" + c.getPhone() + ")" : ""));
            }

            ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                    requireContext(),
                    android.R.layout.simple_spinner_item,
                    names
            );
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            binding.spinnerCustomer.setAdapter(spinnerAdapter);
        });

        viewModel.getTotalDebt().observe(getViewLifecycleOwner(), debt -> {
            binding.tvTotalDebtHero.setText(CurrencyFormatter.format(debt != null ? debt : 0.0));
        });

        viewModel.getTotalPaid().observe(getViewLifecycleOwner(), paid -> {
            binding.tvTotalPaidHero.setText(CurrencyFormatter.format(paid != null ? paid : 0.0));
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
