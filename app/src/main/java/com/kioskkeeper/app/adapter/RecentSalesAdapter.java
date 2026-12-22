package com.kioskkeeper.app.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.kioskkeeper.app.data.entity.SaleEntity;
import com.kioskkeeper.app.databinding.ItemRecentSaleBinding;
import com.kioskkeeper.app.utils.CurrencyFormatter;
import com.kioskkeeper.app.utils.DateTimeUtils;

import java.util.ArrayList;
import java.util.List;

public class RecentSalesAdapter extends RecyclerView.Adapter<RecentSalesAdapter.SaleViewHolder> {

    private List<SaleEntity> salesList = new ArrayList<>();

    public void setSalesList(List<SaleEntity> sales) {
        this.salesList = sales != null ? sales : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SaleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRecentSaleBinding binding = ItemRecentSaleBinding.inflate(
            LayoutInflater.from(parent.getContext()),
            parent,
            false
        );
        return new SaleViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SaleViewHolder holder, int position) {
        SaleEntity sale = salesList.get(position);
        holder.bind(sale, position + 1);
    }

    @Override
    public int getItemCount() {
        return salesList.size();
    }

    static class SaleViewHolder extends RecyclerView.ViewHolder {

        private final ItemRecentSaleBinding binding;

        public SaleViewHolder(ItemRecentSaleBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(SaleEntity sale, int index) {
            if (binding.tvIndex != null) {
                binding.tvIndex.setText(String.valueOf(index));
            }
            binding.tvSaleProductName.setText("Sale #" + sale.getId());
            binding.tvSaleTime.setText(DateTimeUtils.formatDateTime(sale.getTimestamp()));
            binding.tvSalePrice.setText(CurrencyFormatter.format(sale.getTotalAmount()));
        }
    }
}
