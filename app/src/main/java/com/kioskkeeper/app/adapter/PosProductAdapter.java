package com.kioskkeeper.app.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.kioskkeeper.app.R;
import com.kioskkeeper.app.data.entity.ProductEntity;
import com.kioskkeeper.app.databinding.ItemPosProductBinding;
import com.kioskkeeper.app.utils.CurrencyFormatter;

import java.util.ArrayList;
import java.util.List;

public class PosProductAdapter extends RecyclerView.Adapter<PosProductAdapter.ProductViewHolder> {

    public interface OnProductAddListener {
        void onAddProduct(ProductEntity product);
    }

    private List<ProductEntity> products = new ArrayList<>();
    private final OnProductAddListener listener;

    public PosProductAdapter(OnProductAddListener listener) {
        this.listener = listener;
    }

    public void setProducts(List<ProductEntity> newProducts) {
        this.products = newProducts != null ? newProducts : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPosProductBinding binding = ItemPosProductBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ProductViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        holder.bind(products.get(position));
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    class ProductViewHolder extends RecyclerView.ViewHolder {
        private final ItemPosProductBinding binding;

        public ProductViewHolder(@NonNull ItemPosProductBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(ProductEntity product) {
            binding.tvProductName.setText(product.getName());
            binding.tvProductPrice.setText(CurrencyFormatter.format(product.getUnitPrice()));
            binding.ivProductIcon.setImageResource(getProductIconRes(product.getName()));

            if (product.getQuantity() <= 0) {
                binding.btnAddToCart.setText("Out of Stock");
                binding.btnAddToCart.setEnabled(false);
                binding.btnAddToCart.setAlpha(0.5f);
            } else {
                binding.btnAddToCart.setText("Add");
                binding.btnAddToCart.setEnabled(true);
                binding.btnAddToCart.setAlpha(1.0f);
            }

            binding.btnAddToCart.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAddProduct(product);
                }
            });
        }

        private int getProductIconRes(String name) {
            if (name == null) return R.drawable.ic_product_default;
            String lower = name.toLowerCase().trim();
            if (lower.contains("water") || lower.contains("bottle") || lower.contains("drink")) {
                return R.drawable.ic_product_water;
            } else if (lower.contains("biscuit") || lower.contains("cookie") || lower.contains("snack")) {
                return R.drawable.ic_product_biscuit;
            } else if (lower.contains("soap") || lower.contains("hygiene")) {
                return R.drawable.ic_product_soap;
            } else if (lower.contains("milk") || lower.contains("dairy")) {
                return R.drawable.ic_product_milk;
            } else if (lower.contains("bread") || lower.contains("loaf") || lower.contains("bakery")) {
                return R.drawable.ic_product_bread;
            } else if (lower.contains("tea") || lower.contains("coffee")) {
                return R.drawable.ic_product_tea;
            }
            return R.drawable.ic_product_default;
        }
    }
}
