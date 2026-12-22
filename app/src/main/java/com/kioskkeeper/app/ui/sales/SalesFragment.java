package com.kioskkeeper.app.ui.sales;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.kioskkeeper.app.MainActivity;
import com.kioskkeeper.app.R;
import com.kioskkeeper.app.adapter.PosCartAdapter;
import com.kioskkeeper.app.adapter.PosProductAdapter;
import com.kioskkeeper.app.data.entity.CategoryEntity;
import com.kioskkeeper.app.databinding.FragmentSalesBinding;
import com.kioskkeeper.app.models.CartItem;
import com.kioskkeeper.app.ui.credit.CreditFragment;
import com.kioskkeeper.app.ui.dashboard.DashboardFragment;
import com.kioskkeeper.app.ui.inventory.InventoryFragment;
import com.kioskkeeper.app.ui.reports.ReportsFragment;
import com.kioskkeeper.app.ui.settings.SettingsFragment;
import com.kioskkeeper.app.utils.CurrencyFormatter;
import com.kioskkeeper.app.viewmodel.SalesViewModel;

import java.util.ArrayList;
import java.util.List;

public class SalesFragment extends Fragment {

    private FragmentSalesBinding binding;
    private SalesViewModel viewModel;

    private PosProductAdapter productAdapter;
    private PosCartAdapter cartAdapter;

    private final List<CategoryEntity> categoryList = new ArrayList<>();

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

        setupRecyclerViews();
        setupSearchAndFilter();
        setupPaymentMethods();
        setupActionButtons();
        setupSidebarNavigation();
        observeViewModel();

        if (binding.btnHeaderMenu != null) {
            binding.btnHeaderMenu.setOnClickListener(v -> com.kioskkeeper.app.utils.NavigationUtils.showNavigationMenu(v, this));
        }
    }

    private void setupRecyclerViews() {
        // 1. Products RecyclerView
        productAdapter = new PosProductAdapter(product -> {
            boolean success = viewModel.addToCart(product, msg -> {
                if (isAdded()) {
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
                }
            });
            if (success && isAdded()) {
                Toast.makeText(requireContext(), "Added " + product.getName() + " to cart", Toast.LENGTH_SHORT).show();
            }
        });
        binding.rvProducts.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvProducts.setAdapter(productAdapter);

        // 2. Shopping Cart RecyclerView
        cartAdapter = new PosCartAdapter(new PosCartAdapter.OnCartItemActionListener() {
            @Override
            public void onRemoveItem(CartItem item) {
                viewModel.removeFromCart(item.getProductId());
            }

            @Override
            public void onQuantityChanged(CartItem item, int newQty) {
                viewModel.updateCartItemQuantity(item.getProductId(), newQty, msg -> {
                    if (isAdded()) {
                        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
        binding.rvCartItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCartItems.setAdapter(cartAdapter);
    }

    private void setupSearchAndFilter() {
        binding.etSearchProduct.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setSearchQuery(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupPaymentMethods() {
        // Default: Cash
        selectPaymentMethod("CASH");

        binding.btnPaymentCash.setOnClickListener(v -> selectPaymentMethod("CASH"));
        binding.btnPaymentTelebirr.setOnClickListener(v -> selectPaymentMethod("TELEBIRR"));
        binding.btnPaymentCbe.setOnClickListener(v -> selectPaymentMethod("CBE"));
    }

    private void selectPaymentMethod(String method) {
        viewModel.setSelectedPaymentMethod(method);

        // Cash Card
        boolean isCash = "CASH".equalsIgnoreCase(method);
        binding.btnPaymentCash.setBackgroundResource(isCash ? R.drawable.bg_payment_card_selected : R.drawable.bg_payment_card_unselected);
        binding.tvCashText.setTextColor(getResources().getColor(isCash ? R.color.primary : R.color.text_main, null));

        // Telebirr Card
        boolean isTelebirr = "TELEBIRR".equalsIgnoreCase(method);
        binding.btnPaymentTelebirr.setBackgroundResource(isTelebirr ? R.drawable.bg_payment_card_selected : R.drawable.bg_payment_card_unselected);
        binding.tvTelebirrText.setTextColor(getResources().getColor(isTelebirr ? R.color.primary : R.color.text_main, null));

        // CBE Card
        boolean isCbe = "CBE".equalsIgnoreCase(method);
        binding.btnPaymentCbe.setBackgroundResource(isCbe ? R.drawable.bg_payment_card_selected : R.drawable.bg_payment_card_unselected);
        binding.tvCbeText.setTextColor(getResources().getColor(isCbe ? R.color.primary : R.color.text_main, null));
    }

    private void setupActionButtons() {
        binding.btnCompleteSale.setOnClickListener(v -> {
            viewModel.completeSale(
                    () -> {
                        if (isAdded() && getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                Toast.makeText(requireContext(), "Sale Completed Successfully!", Toast.LENGTH_LONG).show();
                            });
                        }
                    },
                    errorMsg -> {
                        if (isAdded() && getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_LONG).show();
                            });
                        }
                    }
            );
        });

        binding.btnClearCart.setOnClickListener(v -> {
            viewModel.clearCart();
            Toast.makeText(requireContext(), "Cart cleared", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupSidebarNavigation() {
        if (binding.navItemDashboard != null) binding.navItemDashboard.setOnClickListener(v -> navigateToFragment(new DashboardFragment()));
        if (binding.navItemSale != null) binding.navItemSale.setOnClickListener(v -> {});
        if (binding.navItemCredit != null) binding.navItemCredit.setOnClickListener(v -> navigateToFragment(new CreditFragment()));
        if (binding.navItemReports != null) binding.navItemReports.setOnClickListener(v -> navigateToFragment(new ReportsFragment()));
        if (binding.navItemInventory != null) binding.navItemInventory.setOnClickListener(v -> navigateToFragment(new InventoryFragment()));
        if (binding.navItemSettings != null) binding.navItemSettings.setOnClickListener(v -> navigateToFragment(new SettingsFragment()));
        if (binding.navItemLogout != null) binding.navItemLogout.setOnClickListener(v -> {
            Toast.makeText(requireContext(), "Logged out", Toast.LENGTH_SHORT).show();
        });
    }

    private void navigateToFragment(Fragment fragment) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).loadFragment(fragment);
        }
    }

    private void observeViewModel() {
        // Products List
        viewModel.getAvailableProducts().observe(getViewLifecycleOwner(), products -> {
            productAdapter.setProducts(products);
        });

        // Categories List Dropdown
        viewModel.getCategories().observe(getViewLifecycleOwner(), categories -> {
            categoryList.clear();
            if (categories != null) categoryList.addAll(categories);

            List<String> categoryNames = new ArrayList<>();
            categoryNames.add("All Categories");
            for (CategoryEntity cat : categoryList) {
                categoryNames.add(cat.getName());
            }

            ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                    requireContext(),
                    android.R.layout.simple_spinner_item,
                    categoryNames
            );
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            binding.spinnerCategories.setAdapter(spinnerAdapter);

            binding.spinnerCategories.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    if (position == 0) {
                        viewModel.setSelectedCategory(null);
                    } else if (position - 1 < categoryList.size()) {
                        viewModel.setSelectedCategory((long) categoryList.get(position - 1).getId());
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                    viewModel.setSelectedCategory(null);
                }
            });
        });

        // Cart Items
        viewModel.getCartItems().observe(getViewLifecycleOwner(), cartItems -> {
            cartAdapter.setCartItems(cartItems);
            if (cartItems == null || cartItems.isEmpty()) {
                binding.tvEmptyCartPlaceholder.setVisibility(View.VISIBLE);
                binding.rvCartItems.setVisibility(View.GONE);
            } else {
                binding.tvEmptyCartPlaceholder.setVisibility(View.GONE);
                binding.rvCartItems.setVisibility(View.VISIBLE);
            }
        });

        // Cart Totals
        viewModel.getCartTotalItems().observe(getViewLifecycleOwner(), totalItems -> {
            binding.tvTotalItems.setText(String.valueOf(totalItems != null ? totalItems : 0));
        });

        viewModel.getCartSubtotal().observe(getViewLifecycleOwner(), subtotal -> {
            double amt = subtotal != null ? subtotal : 0.0;
            String formatted = CurrencyFormatter.format(amt);
            binding.tvSubTotal.setText(formatted);
            binding.tvGrandTotal.setText(formatted);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
