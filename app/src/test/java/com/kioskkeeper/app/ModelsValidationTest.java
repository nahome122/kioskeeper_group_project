package com.kioskkeeper.app;

import com.kioskkeeper.app.models.Category;
import com.kioskkeeper.app.models.Credit;
import com.kioskkeeper.app.models.Customer;
import com.kioskkeeper.app.models.Payment;
import com.kioskkeeper.app.models.Product;
import com.kioskkeeper.app.models.Sale;
import com.kioskkeeper.app.models.SaleItem;
import com.kioskkeeper.app.models.Setting;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class ModelsValidationTest {

    @Test
    public void testCategoryValidation() {
        Category category = new Category("Beverages", "All drink items");
        assertEquals("Beverages", category.getName());
        assertEquals("All drink items", category.getDescription());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCategoryEmptyNameValidation() {
        new Category("", "Invalid");
    }

    @Test
    public void testProductValidation() {
        Product product = new Product("Juice", 25.0, 15.0, 10, 2, 1);
        assertEquals("Juice", product.getName());
        assertEquals(25.0, product.getSellingPrice(), 0.01);
        assertEquals(15.0, product.getPurchasePrice(), 0.01);
        assertEquals(10, product.getQuantity());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testProductNegativeQuantityValidation() {
        new Product("Juice", 25.0, 15.0, -5, 2, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testProductNegativePriceValidation() {
        new Product("Juice", -10.0, 15.0, 5, 2, 1);
    }

    @Test
    public void testCustomerValidation() {
        Customer customer = new Customer("Alice", "0900000000", "Addis", 100.0);
        assertEquals("Alice", customer.getName());
        assertEquals(100.0, customer.getTotalDebt(), 0.01);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCustomerNegativeDebtValidation() {
        new Customer("Alice", "0900000000", "Addis", -50.0);
    }

    @Test
    public void testSaleAndItemValidation() {
        Sale sale = new Sale(1, 100.0, 50.0, "1700000000000", "PARTIAL");
        assertEquals(100.0, sale.getTotalAmount(), 0.01);

        SaleItem item = new SaleItem(1, 2, "Juice", 3, 25.0, 15.0, 75.0);
        assertEquals(3, item.getQuantity());
        assertEquals(75.0, item.getSubtotal(), 0.01);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSaleItemInvalidQuantityValidation() {
        new SaleItem(1, 2, "Juice", 0, 25.0, 15.0, 0.0);
    }

    @Test
    public void testCreditAndPaymentValidation() {
        Credit credit = new Credit(1, 1, 100.0, 50.0, 50.0, "1700000000000", "PARTIAL");
        assertEquals(50.0, credit.getRemainingAmount(), 0.01);

        Payment payment = new Payment(1, 25.0, "1700000000000", "Partial cash payment");
        assertEquals(25.0, payment.getAmount(), 0.01);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPaymentInvalidAmountValidation() {
        new Payment(1, 0.0, "1700000000000", "Zero payment");
    }

    @Test
    public void testSettingValidation() {
        Setting setting = new Setting("store_name", "Kiosk Shop");
        assertEquals("store_name", setting.getSettingKey());
        assertEquals("Kiosk Shop", setting.getSettingValue());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSettingEmptyKeyValidation() {
        new Setting("  ", "Value");
    }
}
