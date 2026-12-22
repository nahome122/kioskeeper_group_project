package com.kioskkeeper.app.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.kioskkeeper.app.R;
import com.kioskkeeper.app.data.entity.ProductEntity;
import com.kioskkeeper.app.databinding.ItemProductBinding;
import com.kioskkeeper.app.utils.CurrencyFormatter;

import java.util.ArrayList;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<ProductEntity> productList = new ArrayList<>();
    private final OnProductClickListener listener;

    public interface OnProductClickListener {
        void onProductClick(ProductEntity product);
    }

    public ProductAdapter(OnProductClickListener listener) {
        this.listener = listener;
    }

    public void setProductList(List<ProductEntity> products) {
        this.productList = products != null ? products : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProductBinding binding = ItemProductBinding.inflate(
            LayoutInflater.from(parent.getContext()),
            parent,
            false
        );
        return new ProductViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        ProductEntity product = productList.get(position);
        holder.bind(product, position + 1, listener);
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {

        private final ItemProductBinding binding;

        public ProductViewHolder(ItemProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(ProductEntity product, int index, OnProductClickListener listener) {
            if (binding.tvIndex != null) {
                binding.tvIndex.setText(String.valueOf(index));
            }
            binding.tvProductName.setText(product.getName());
            binding.tvProductPrice.setText(CurrencyFormatter.format(product.getUnitPrice()));

            if (binding.tvCategory != null) {
                binding.tvCategory.setText(getCategoryName(product));
            }

            if (binding.tvStockQuantity != null) {
                binding.tvStockQuantity.setText(String.valueOf(product.getQuantity()));
            }

            if (binding.ivProductImage != null) {
                binding.ivProductImage.setImageResource(getProductIconRes(product.getName()));
            }

            // Status Badge Calculation
            if (product.getQuantity() <= 0) {
                binding.tvStockBadge.setText("✖ Out of Stock");
                binding.tvStockBadge.setBackgroundResource(R.drawable.bg_badge_out_of_stock);
                binding.tvStockBadge.setTextColor(itemView.getResources().getColor(R.color.error, null));
            } else if (product.getQuantity() <= product.getLowStockLimit()) {
                binding.tvStockBadge.setText("! Low Stock");
                binding.tvStockBadge.setBackgroundResource(R.drawable.bg_badge_low_stock);
                binding.tvStockBadge.setTextColor(itemView.getResources().getColor(R.color.warning, null));
            } else {
                binding.tvStockBadge.setText("✔ In Stock");
                binding.tvStockBadge.setBackgroundResource(R.drawable.bg_badge_in_stock);
                binding.tvStockBadge.setTextColor(itemView.getResources().getColor(R.color.success, null));
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onProductClick(product);
                }
            });

            if (binding.btnEditProduct != null) {
                binding.btnEditProduct.setOnClickListener(v -> {
                    if (listener != null) listener.onProductClick(product);
                });
            }

            if (binding.btnDeleteProduct != null) {
                binding.btnDeleteProduct.setOnClickListener(v -> {
                    if (listener != null) listener.onProductClick(product);
                });
            }
        }

        private String getCategoryName(ProductEntity product) {
            String name = product.getName() != null ? product.getName().toLowerCase() : "";
            if (name.contains("water") || name.contains("milk") || name.contains("tea") || name.contains("drink")) {
                return "Drink";
            } else if (name.contains("biscuit") || name.contains("snack") || name.contains("cookie")) {
                return "Snack";
            } else if (name.contains("soap") || name.contains("hygiene")) {
                return "Hygiene";
            } else if (name.contains("bread") || name.contains("food") || name.contains("bakery")) {
                return "Food";
            }
            return "General";
        }

        private int getProductIconRes(String name) {
            if (name == null) return R.drawable.ic_product_default;
            String lower = name.toLowerCase().trim();
            if (lower.contains("water") || lower.contains("bottle")) return R.drawable.ic_product_water;
            if (lower.contains("biscuit") || lower.contains("cookie")) return R.drawable.ic_product_biscuit;
            if (lower.contains("soap")) return R.drawable.ic_product_soap;
            if (lower.contains("milk")) return R.drawable.ic_product_milk;
            if (lower.contains("bread")) return R.drawable.ic_product_bread;
            if (lower.contains("tea") || lower.contains("coffee")) return R.drawable.ic_product_tea;
            return R.drawable.ic_product_default;
        }
    }
}
