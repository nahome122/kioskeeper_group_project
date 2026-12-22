package com.kioskkeeper.app.ui.credit;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.kioskkeeper.app.adapter.CustomerDebtAdapter;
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
        debtAdapter = new CustomerDebtAdapter(customer -> {
            // Handle pay debt click
        });
        binding.rvCustomerDebt.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCustomerDebt.setAdapter(debtAdapter);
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
