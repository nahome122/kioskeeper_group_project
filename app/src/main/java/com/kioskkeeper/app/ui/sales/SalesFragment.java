package com.kioskkeeper.app.ui.sales;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.kioskkeeper.app.adapter.RecentSalesAdapter;
import com.kioskkeeper.app.databinding.FragmentSalesBinding;
import com.kioskkeeper.app.viewmodel.SalesViewModel;

public class SalesFragment extends Fragment {

    private FragmentSalesBinding binding;
    private SalesViewModel viewModel;
    private RecentSalesAdapter recentSalesAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSalesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(SalesViewModel.class);

        setupRecyclerView();
        observeViewModel();
    }

    private void setupRecyclerView() {
        recentSalesAdapter = new RecentSalesAdapter();
        binding.rvRecentSales.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRecentSales.setAdapter(recentSalesAdapter);
    }

    private void observeViewModel() {
        viewModel.getRecentSales().observe(getViewLifecycleOwner(), sales -> {
            recentSalesAdapter.setSalesList(sales);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
