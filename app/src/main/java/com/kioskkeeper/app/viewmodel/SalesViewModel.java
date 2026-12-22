package com.kioskkeeper.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.core.util.Consumer;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.kioskkeeper.app.data.entity.CategoryEntity;
import com.kioskkeeper.app.data.entity.ProductEntity;
import com.kioskkeeper.app.data.entity.SaleEntity;
import com.kioskkeeper.app.data.entity.SaleItemEntity;
import com.kioskkeeper.app.models.CartItem;
import com.kioskkeeper.app.repository.KioskRepository;

import java.util.ArrayList;
import java.util.List;

public class SalesViewModel extends AndroidViewModel {

    private final KioskRepository repository;

    private final LiveData<List<ProductEntity>> rawProducts;
    private final LiveData<List<CategoryEntity>> categories;
    private final MediatorLiveData<List<ProductEntity>> filteredProducts = new MediatorLiveData<>();

    private final MutableLiveData<List<CartItem>> cartItems = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Integer> cartTotalItems = new MutableLiveData<>(0);
    private final MutableLiveData<Double> cartSubtotal = new MutableLiveData<>(0.0);
    private final MutableLiveData<String> selectedPaymentMethod = new MutableLiveData<>("CASH");

    private String searchQuery = "";
    private Long selectedCategoryId = null; // null means "All Categories"

    public SalesViewModel(@NonNull Application application) {
        super(application);
        repository = new KioskRepository(application);
        rawProducts = repository.getAllProducts();
        categories = repository.getAllCategories();

        filteredProducts.addSource(rawProducts, products -> filterProducts());
    }

    public LiveData<List<ProductEntity>> getAvailableProducts() {
        return filteredProducts;
    }

    public LiveData<List<CategoryEntity>> getCategories() {
        return categories;
    }

    public LiveData<List<CartItem>> getCartItems() {
        return cartItems;
    }

    public LiveData<Integer> getCartTotalItems() {
        return cartTotalItems;
    }

    public LiveData<Double> getCartSubtotal() {
        return cartSubtotal;
    }

    public LiveData<String> getSelectedPaymentMethod() {
        return selectedPaymentMethod;
    }

    public void setSelectedPaymentMethod(String method) {
        if (method != null) {
            selectedPaymentMethod.setValue(method);
        }
    }

    public void setSearchQuery(String query) {
        this.searchQuery = query != null ? query.trim() : "";
        filterProducts();
    }

    public void setSelectedCategory(Long categoryId) {
        this.selectedCategoryId = (categoryId != null && categoryId > 0) ? categoryId : null;
        filterProducts();
    }

    private void filterProducts() {
        List<ProductEntity> list = rawProducts.getValue();
        if (list == null) {
            filteredProducts.setValue(new ArrayList<>());
            return;
        }

        List<ProductEntity> filtered = new ArrayList<>();
        for (ProductEntity p : list) {
            boolean matchesSearch = searchQuery.isEmpty() ||
                    p.getName().toLowerCase().contains(searchQuery.toLowerCase()) ||
                    (p.getBarcode() != null && p.getBarcode().contains(searchQuery));

            boolean matchesCategory = selectedCategoryId == null ||
                    (p.getCategoryId() != null && p.getCategoryId().longValue() == selectedCategoryId.longValue());

            if (matchesSearch && matchesCategory) {
                filtered.add(p);
            }
        }
        filteredProducts.setValue(filtered);
    }

    public boolean addToCart(ProductEntity product, Consumer<String> errorMessageConsumer) {
        if (product == null) return false;
        if (product.getQuantity() <= 0) {
            if (errorMessageConsumer != null) {
                errorMessageConsumer.accept(product.getName() + " is out of stock!");
            }
            return false;
        }

        List<CartItem> currentCart = cartItems.getValue();
        if (currentCart == null) currentCart = new ArrayList<>();

        CartItem existingItem = null;
        for (CartItem item : currentCart) {
            if (item.getProductId() == product.getId()) {
                existingItem = item;
                break;
            }
        }

        if (existingItem != null) {
            if (existingItem.getQuantity() + 1 > product.getQuantity()) {
                if (errorMessageConsumer != null) {
                    errorMessageConsumer.accept("Cannot add more. Available stock for " + product.getName() + " is " + product.getQuantity());
                }
                return false;
            }
            existingItem.setQuantity(existingItem.getQuantity() + 1);
        } else {
            currentCart.add(new CartItem(product, 1));
        }

        updateCartState(currentCart);
        return true;
    }

    public void updateCartItemQuantity(long productId, int newQuantity, Consumer<String> errorMessageConsumer) {
        List<CartItem> currentCart = cartItems.getValue();
        if (currentCart == null) return;

        for (int i = 0; i < currentCart.size(); i++) {
            CartItem item = currentCart.get(i);
            if (item.getProductId() == productId) {
                if (newQuantity <= 0) {
                    currentCart.remove(i);
                } else {
                    if (newQuantity > item.getAvailableStock()) {
                        if (errorMessageConsumer != null) {
                            errorMessageConsumer.accept("Insufficient stock! Available: " + item.getAvailableStock());
                        }
                        return;
                    }
                    item.setQuantity(newQuantity);
                }
                break;
            }
        }
        updateCartState(currentCart);
    }

    public void removeFromCart(long productId) {
        List<CartItem> currentCart = cartItems.getValue();
        if (currentCart == null) return;

        for (int i = 0; i < currentCart.size(); i++) {
            if (currentCart.get(i).getProductId() == productId) {
                currentCart.remove(i);
                break;
            }
        }
        updateCartState(currentCart);
    }

    public void clearCart() {
        updateCartState(new ArrayList<>());
    }

    private void updateCartState(List<CartItem> list) {
        cartItems.setValue(list);
        int totalItems = 0;
        double subtotal = 0.0;
        for (CartItem item : list) {
            totalItems += item.getQuantity();
            subtotal += item.getTotalPrice();
        }
        cartTotalItems.setValue(totalItems);
        cartSubtotal.setValue(subtotal);
    }

    public void completeSale(Runnable onSuccess, Consumer<String> onError) {
        List<CartItem> cart = cartItems.getValue();
        if (cart == null || cart.isEmpty()) {
            if (onError != null) onError.accept("Cart is empty! Please add products before completing sale.");
            return;
        }

        // Validate stock availability
        for (CartItem item : cart) {
            if (item.getQuantity() > item.getAvailableStock()) {
                if (onError != null) {
                    onError.accept("Insufficient stock for " + item.getProductName() + ". Available: " + item.getAvailableStock());
                }
                return;
            }
        }

        String paymentMethod = selectedPaymentMethod.getValue();
        if (paymentMethod == null || paymentMethod.isEmpty()) {
            paymentMethod = "CASH";
        }

        double totalAmount = cartSubtotal.getValue() != null ? cartSubtotal.getValue() : 0.0;

        SaleEntity sale = new SaleEntity(null, System.currentTimeMillis(), totalAmount, paymentMethod, totalAmount);
        List<SaleItemEntity> saleItems = new ArrayList<>();

        for (CartItem ci : cart) {
            SaleItemEntity itemEntity = new SaleItemEntity(
                    0,
                    ci.getProductId(),
                    ci.getProductName(),
                    ci.getQuantity(),
                    ci.getUnitPrice(),
                    ci.getTotalPrice()
            );
            saleItems.add(itemEntity);
        }

        repository.recordSale(sale, saleItems,
                () -> {
                    clearCart();
                    repository.refreshAllData();
                    if (onSuccess != null) onSuccess.run();
                },
                () -> {
                    if (onError != null) onError.accept("Database error while completing sale transaction.");
                }
        );
    }
}
