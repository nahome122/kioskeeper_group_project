package com.kioskkeeper.app.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.kioskkeeper.app.data.entity.CustomerEntity;
import com.kioskkeeper.app.databinding.ItemCustomerBinding;
import com.kioskkeeper.app.utils.CurrencyFormatter;

import java.util.ArrayList;
import java.util.List;

public class CustomerAdapter extends RecyclerView.Adapter<CustomerAdapter.CustomerViewHolder> {

    private List<CustomerEntity> customerList = new ArrayList<>();
    private OnCustomerClickListener listener;

    public interface OnCustomerClickListener {
        void onCustomerClick(CustomerEntity customer);
    }

    public CustomerAdapter(OnCustomerClickListener listener) {
        this.listener = listener;
    }

    public void setCustomerList(List<CustomerEntity> customers) {
        this.customerList = customers != null ? customers : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CustomerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCustomerBinding binding = ItemCustomerBinding.inflate(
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

        private final ItemCustomerBinding binding;

        public CustomerViewHolder(ItemCustomerBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(CustomerEntity customer, OnCustomerClickListener listener) {
            binding.tvCustomerName.setText(customer.getName());
            binding.tvCustomerPhone.setText(customer.getPhone() != null ? customer.getPhone() : "");
            binding.tvCustomerDebt.setText(CurrencyFormatter.format(customer.getTotalDebt()));

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCustomerClick(customer);
                }
            });
        }
    }
}
