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
    private OnPayClickListener listener;

    public interface OnPayClickListener {
        void onPayClick(CustomerEntity customer);
    }

    public CustomerDebtAdapter(OnPayClickListener listener) {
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
        holder.bind(customer, listener);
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

        public void bind(CustomerEntity customer, OnPayClickListener listener) {
            binding.tvCustomerName.setText(customer.getName());
            binding.tvDebtAmount.setText(CurrencyFormatter.format(customer.getTotalDebt()));

            binding.btnPayDebt.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPayClick(customer);
                }
            });
        }
    }
}
