package com.kioskkeeper.app.ui.inventory;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.kioskkeeper.app.MainActivity;
import com.kioskkeeper.app.R;
import com.kioskkeeper.app.adapter.ProductAdapter;
import com.kioskkeeper.app.data.entity.ProductEntity;
import com.kioskkeeper.app.databinding.FragmentInventoryBinding;
import com.kioskkeeper.app.ui.credit.CreditFragment;
import com.kioskkeeper.app.ui.dashboard.DashboardFragment;
import com.kioskkeeper.app.ui.reports.ReportsFragment;
import com.kioskkeeper.app.ui.sales.SalesFragment;
import com.kioskkeeper.app.ui.settings.SettingsFragment;
import com.kioskkeeper.app.utils.CurrencyFormatter;
import com.kioskkeeper.app.viewmodel.InventoryViewModel;

import java.util.ArrayList;
import java.util.List;

public class InventoryFragment extends Fragment {

    private FragmentInventoryBinding binding;
    private InventoryViewModel viewModel;
    private ProductAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentInventoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(InventoryViewModel.class);

        setupRecyclerView();
        setupSearchInput();
        setupCategorySpinner();
        setupClickListeners();
        setupSidebarNavigation();
        observeViewModel();

        if (binding.ivHeaderMenu != null) {
            binding.ivHeaderMenu.setOnClickListener(v -> com.kioskkeeper.app.utils.NavigationUtils.showNavigationMenu(v, this));
        }
    }

    private void setupRecyclerView() {
        adapter = new ProductAdapter(this::showProductDetailsDialog);
        binding.rvProducts.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvProducts.setAdapter(adapter);
    }

    private void setupSearchInput() {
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

    private void setupCategorySpinner() {
        if (binding.spinnerCategories != null) {
            List<String> categories = new ArrayList<>();
            categories.add("All Categories");
            categories.add("Beverages");
            categories.add("Snacks");
            categories.add("Personal Care");
            categories.add("Dairy");
            categories.add("Bakery");

            ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                    requireContext(),
                    android.R.layout.simple_spinner_item,
                    categories
            );
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            binding.spinnerCategories.setAdapter(spinnerAdapter);
        }
    }

    private void setupClickListeners() {
        binding.ivAddProduct.setOnClickListener(v -> showAddProductDialog());
    }

    private void setupSidebarNavigation() {
        if (binding.navItemDashboard != null) binding.navItemDashboard.setOnClickListener(v -> navigateToFragment(new DashboardFragment()));
        if (binding.navItemSale != null) binding.navItemSale.setOnClickListener(v -> navigateToFragment(new SalesFragment()));
        if (binding.navItemCredit != null) binding.navItemCredit.setOnClickListener(v -> navigateToFragment(new CreditFragment()));
        if (binding.navItemReports != null) binding.navItemReports.setOnClickListener(v -> navigateToFragment(new ReportsFragment()));
        if (binding.navItemInventory != null) binding.navItemInventory.setOnClickListener(v -> {});
        if (binding.navItemSettings != null) binding.navItemSettings.setOnClickListener(v -> navigateToFragment(new SettingsFragment()));
        if (binding.navItemLogout != null) binding.navItemLogout.setOnClickListener(v -> Toast.makeText(requireContext(), "Logged out", Toast.LENGTH_SHORT).show());
    }

    private void navigateToFragment(Fragment fragment) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).loadFragment(fragment);
        }
    }

    private void showAddProductDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_product_form, null);
        builder.setView(dialogView);

        EditText etName = dialogView.findViewById(R.id.etProductName);
        EditText etPurchasePrice = dialogView.findViewById(R.id.etPurchasePrice);
        EditText etSellingPrice = dialogView.findViewById(R.id.etSellingPrice);
        EditText etQuantity = dialogView.findViewById(R.id.etQuantity);
        EditText etLowStock = dialogView.findViewById(R.id.etLowStock);

        builder.setTitle("Add New Product")
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String pPriceStr = etPurchasePrice.getText().toString().trim();
                    String sPriceStr = etSellingPrice.getText().toString().trim();
                    String qtyStr = etQuantity.getText().toString().trim();
                    String lowStockStr = etLowStock.getText().toString().trim();

                    if (name.isEmpty()) {
                        Toast.makeText(requireContext(), "Product name cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    double purchasePrice = pPriceStr.isEmpty() ? 0.0 : Double.parseDouble(pPriceStr);
                    double sellingPrice = sPriceStr.isEmpty() ? 0.0 : Double.parseDouble(sPriceStr);
                    int quantity = qtyStr.isEmpty() ? 0 : Integer.parseInt(qtyStr);
                    int lowStock = lowStockStr.isEmpty() ? 5 : Integer.parseInt(lowStockStr);

                    if (purchasePrice < 0 || sellingPrice < 0 || quantity < 0) {
                        Toast.makeText(requireContext(), "Prices and quantities cannot be negative", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    ProductEntity product = new ProductEntity(name, sellingPrice, purchasePrice, quantity, lowStock, null);
                    viewModel.addProduct(product);
                    Toast.makeText(requireContext(), "Product added successfully", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        builder.create().show();
    }

    private void showProductDetailsDialog(ProductEntity product) {
        new AlertDialog.Builder(requireContext())
                .setTitle(product.getName())
                .setMessage("Selling Price: " + CurrencyFormatter.format(product.getUnitPrice()) +
                        "\nPurchase Price: " + CurrencyFormatter.format(product.getPurchasePrice()) +
                        "\nStock Quantity: " + product.getQuantity() +
                        "\nMinimum Stock Limit: " + product.getLowStockLimit())
                .setPositiveButton("Edit", (dialog, which) -> showEditProductDialog(product))
                .setNegativeButton("Delete", (dialog, which) -> {
                    new AlertDialog.Builder(requireContext())
                            .setTitle("Delete Product")
                            .setMessage("Are you sure you want to delete " + product.getName() + "?")
                            .setPositiveButton("Yes", (d, w) -> {
                                viewModel.deleteProduct(product);
                                Toast.makeText(requireContext(), "Product deleted", Toast.LENGTH_SHORT).show();
                            })
                            .setNegativeButton("No", (d, w) -> d.dismiss())
                            .show();
                })
                .setNeutralButton("Close", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void showEditProductDialog(ProductEntity product) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_product_form, null);
        builder.setView(dialogView);

        EditText etName = dialogView.findViewById(R.id.etProductName);
        EditText etPurchasePrice = dialogView.findViewById(R.id.etPurchasePrice);
        EditText etSellingPrice = dialogView.findViewById(R.id.etSellingPrice);
        EditText etQuantity = dialogView.findViewById(R.id.etQuantity);
        EditText etLowStock = dialogView.findViewById(R.id.etLowStock);

        etName.setText(product.getName());
        etPurchasePrice.setText(String.valueOf(product.getPurchasePrice()));
        etSellingPrice.setText(String.valueOf(product.getUnitPrice()));
        etQuantity.setText(String.valueOf(product.getQuantity()));
        etLowStock.setText(String.valueOf(product.getLowStockLimit()));

        builder.setTitle("Edit Product")
                .setPositiveButton("Update", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String pPriceStr = etPurchasePrice.getText().toString().trim();
                    String sPriceStr = etSellingPrice.getText().toString().trim();
                    String qtyStr = etQuantity.getText().toString().trim();
                    String lowStockStr = etLowStock.getText().toString().trim();

                    if (name.isEmpty()) {
                        Toast.makeText(requireContext(), "Product name cannot be empty", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    double purchasePrice = pPriceStr.isEmpty() ? 0.0 : Double.parseDouble(pPriceStr);
                    double sellingPrice = sPriceStr.isEmpty() ? 0.0 : Double.parseDouble(sPriceStr);
                    int quantity = qtyStr.isEmpty() ? 0 : Integer.parseInt(qtyStr);
                    int lowStock = lowStockStr.isEmpty() ? 5 : Integer.parseInt(lowStockStr);

                    if (purchasePrice < 0 || sellingPrice < 0 || quantity < 0) {
                        Toast.makeText(requireContext(), "Prices and quantities cannot be negative", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    product.setName(name);
                    product.setPurchasePrice(purchasePrice);
                    product.setUnitPrice(sellingPrice);
                    product.setQuantity(quantity);
                    product.setLowStockLimit(lowStock);

                    viewModel.updateProduct(product);
                    Toast.makeText(requireContext(), "Product updated successfully", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        builder.create().show();
    }

    private void observeViewModel() {
        viewModel.getProducts().observe(getViewLifecycleOwner(), products -> {
            List<ProductEntity> list = products != null ? products : new ArrayList<>();
            adapter.setProductList(list);

            // Dynamic calculation of the 4 Inventory Summary metrics from DB records
            int total = list.size();
            int inStock = 0;
            int lowStock = 0;
            int outOfStock = 0;

            for (ProductEntity p : list) {
                if (p.getQuantity() <= 0) {
                    outOfStock++;
                } else if (p.getQuantity() <= p.getLowStockLimit()) {
                    lowStock++;
                } else {
                    inStock++;
                }
            }

            if (binding.tvTotalProductsCount != null) {
                binding.tvTotalProductsCount.setText(String.valueOf(total));
            }
            if (binding.tvInStockCount != null) {
                binding.tvInStockCount.setText(String.valueOf(inStock));
            }
            if (binding.tvLowStockCount != null) {
                binding.tvLowStockCount.setText(String.valueOf(lowStock));
            }
            if (binding.tvOutOfStockCount != null) {
                binding.tvOutOfStockCount.setText(String.valueOf(outOfStock));
            }
            if (binding.tvProductRange != null) {
                binding.tvProductRange.setText("Showing 1–" + total + " of " + total + " products");
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
