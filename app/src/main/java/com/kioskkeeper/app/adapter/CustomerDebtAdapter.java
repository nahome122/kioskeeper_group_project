package com.kioskkeeper.app.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.kioskkeeper.app.data.entity.CustomerEntity;
import com.kioskkeeper.app.databinding.ItemCustomerDebtBinding;
import com.kioskkeeper.app.utils.CurrencyFormatter;

import java.util.ArrayList;
import java.util.List;

public class CustomerDebtAdapter extends RecyclerView.Adapter<CustomerDebtAdapter.CustomerViewHolder> {

    private List<CustomerEntity> customerList = new ArrayList<>();
    private final OnCreditActionListener listener;

    public interface OnCreditActionListener {
        void onPayClick(CustomerEntity customer);
        void onViewClick(CustomerEntity customer);
        void onEditClick(CustomerEntity customer);
    }

    public CustomerDebtAdapter(OnCreditActionListener listener) {
        this.listener = listener;
    }

    public void setCustomerList(List<CustomerEntity> customers) {
        this.customerList = customers != null ? customers : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CustomerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCustomerDebtBinding binding = ItemCustomerDebtBinding.inflate(
            LayoutInflater.from(parent.getContext()),
            parent,
            false
        );
        return new CustomerViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CustomerViewHolder holder, int position) {
        CustomerEntity customer = customerList.get(position);
        holder.bind(position, customer, listener);
    }

    @Override
    public int getItemCount() {
        return customerList.size();
    }

    static class CustomerViewHolder extends RecyclerView.ViewHolder {

        private final ItemCustomerDebtBinding binding;

        public CustomerViewHolder(ItemCustomerDebtBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(int position, CustomerEntity customer, OnCreditActionListener listener) {
            binding.tvIndex.setText(String.valueOf(position + 1));
            binding.tvCustomerName.setText(customer.getName());
            binding.tvDebtAmount.setText(CurrencyFormatter.format(customer.getTotalDebt()));

            binding.btnPayDebt.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPayClick(customer);
                }
            });

            binding.btnViewCustomer.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onViewClick(customer);
                }
            });

            binding.btnEditCustomer.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditClick(customer);
                }
            });
        }
    }
}
