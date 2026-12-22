package com.kioskkeeper.app.ui.credit;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.kioskkeeper.app.R;
import com.kioskkeeper.app.adapter.CustomerDebtAdapter;
import com.kioskkeeper.app.data.entity.CustomerEntity;
import com.kioskkeeper.app.databinding.FragmentCreditBinding;
import com.kioskkeeper.app.utils.CurrencyFormatter;
import com.kioskkeeper.app.viewmodel.CreditViewModel;

public class CreditFragment extends Fragment {

    private FragmentCreditBinding binding;
    private CreditViewModel viewModel;
    private CustomerDebtAdapter debtAdapter;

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
        observeViewModel();
    }

    private void setupRecyclerView() {
        debtAdapter = new CustomerDebtAdapter(this::showPaymentDialog);
        binding.rvCustomerDebt.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCustomerDebt.setAdapter(debtAdapter);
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

                    viewModel.recordPayment(customer.getId(), amount, "CASH", "Payment received");
                    Toast.makeText(requireContext(), "Payment recorded successfully", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void observeViewModel() {
        viewModel.getIndebtedCustomers().observe(getViewLifecycleOwner(), customers -> {
            debtAdapter.setCustomerList(customers);
        });

        viewModel.getTotalDebt().observe(getViewLifecycleOwner(), debt -> {
            binding.tvTotalDebtHero.setText(CurrencyFormatter.format(debt != null ? debt : 0.0));
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
