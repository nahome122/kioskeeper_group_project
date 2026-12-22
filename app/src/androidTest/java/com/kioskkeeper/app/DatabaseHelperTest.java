package com.kioskkeeper.app;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.kioskkeeper.app.data.entity.CategoryEntity;
import com.kioskkeeper.app.data.entity.CustomerEntity;
import com.kioskkeeper.app.data.entity.ProductEntity;
import com.kioskkeeper.app.data.entity.SaleEntity;
import com.kioskkeeper.app.data.entity.SaleItemEntity;
import com.kioskkeeper.app.database.DatabaseHelper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class DatabaseHelperTest {

    private DatabaseHelper dbHelper;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        context.deleteDatabase("kioskkeeper_test.db");
        dbHelper = new DatabaseHelper(context);
    }

    @After
    public void tearDown() {
        if (dbHelper != null) {
            dbHelper.close();
        }
    }

    @Test
    public void testDatabaseCreationAndInsertRead() {
        // Insert Category
        CategoryEntity category = new CategoryEntity("Beverages", "Drinks and sodas");
        long catId = dbHelper.insertCategory(category);
        assertTrue(catId > 0);

        // Prevent Duplicate Category Name
        long duplicateCatId = dbHelper.insertCategory(new CategoryEntity("Beverages", "Duplicate"));
        assertEquals(-1, duplicateCatId);

        // Insert Product
        ProductEntity product = new ProductEntity("Water Bottle", 15.0, 10.0, 50, 5, catId);
        long productId = dbHelper.insertProduct(product);
        assertTrue(productId > 0);

        // Read Product
        ProductEntity retrievedProduct = dbHelper.getProductById(productId);
        assertNotNull(retrievedProduct);
        assertEquals("Water Bottle", retrievedProduct.getName());
        assertEquals(50, retrievedProduct.getQuantity());

        // Insert Customer
        CustomerEntity customer = new CustomerEntity("John Doe", "0911223344", "Addis Ababa", 0.0);
        long customerId = dbHelper.insertCustomer(customer);
        assertTrue(customerId > 0);

        // Record Sale Transaction
        SaleEntity sale = new SaleEntity(customerId, System.currentTimeMillis(), 30.0, "CREDIT", 10.0);
        SaleItemEntity item = new SaleItemEntity(0, productId, "Water Bottle", 2, 15.0, 30.0);

        boolean saleSuccess = dbHelper.recordSaleTransaction(sale, Collections.singletonList(item));
        assertTrue(saleSuccess);

        // Verify Stock Deduction
        ProductEntity updatedProduct = dbHelper.getProductById(productId);
        assertEquals(48, updatedProduct.getQuantity());

        // Verify Credit Calculation (Remaining 20 Birr debt)
        double totalDebt = dbHelper.getTotalDebtSum();
        assertEquals(20.0, totalDebt, 0.01);

        // Test Record Credit Payment Transaction
        boolean paymentSuccess = dbHelper.recordCreditPaymentTransaction(customerId, 10.0, "CASH", "Partial payment");
        assertTrue(paymentSuccess);

        // Verify Remaining Debt (10 Birr remaining)
        double debtAfterPayment = dbHelper.getTotalDebtSum();
        assertEquals(10.0, debtAfterPayment, 0.01);

        // Prevent Excessive Payment
        boolean invalidPayment = dbHelper.recordCreditPaymentTransaction(customerId, 50.0, "CASH", "Overpayment");
        assertFalse(invalidPayment);
    }
}
