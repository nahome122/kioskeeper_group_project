package com.kioskkeeper.app.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.kioskkeeper.app.databinding.ItemPosCartBinding;
import com.kioskkeeper.app.models.CartItem;
import com.kioskkeeper.app.utils.CurrencyFormatter;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class PosCartAdapter extends RecyclerView.Adapter<PosCartAdapter.CartViewHolder> {

    public interface OnCartItemActionListener {
        void onRemoveItem(CartItem item);
        void onQuantityChanged(CartItem item, int newQty);
    }

    private List<CartItem> cartItems = new ArrayList<>();
    private final OnCartItemActionListener listener;
    private final DecimalFormat decimalFormat = new DecimalFormat("#,##0");

    public PosCartAdapter(OnCartItemActionListener listener) {
        this.listener = listener;
    }

    public void setCartItems(List<CartItem> items) {
        this.cartItems = items != null ? items : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPosCartBinding binding = ItemPosCartBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CartViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        holder.bind(cartItems.get(position), position + 1);
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    class CartViewHolder extends RecyclerView.ViewHolder {
        private final ItemPosCartBinding binding;

        public CartViewHolder(@NonNull ItemPosCartBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(CartItem item, int index) {
            binding.tvIndex.setText(String.valueOf(index));
            binding.tvCartProductName.setText(item.getProductName());
            binding.tvCartUnitPrice.setText(decimalFormat.format(item.getUnitPrice()));
            binding.tvCartQuantity.setText(String.valueOf(item.getQuantity()));
            binding.tvCartItemTotal.setText(decimalFormat.format(item.getTotalPrice()));

            binding.btnRemoveCartItem.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRemoveItem(item);
                }
            });

            binding.btnMinus.setOnClickListener(v -> {
                if (listener != null && item.getQuantity() > 1) {
                    listener.onQuantityChanged(item, item.getQuantity() - 1);
                }
            });

            binding.btnPlus.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onQuantityChanged(item, item.getQuantity() + 1);
                }
            });
        }
    }
}
