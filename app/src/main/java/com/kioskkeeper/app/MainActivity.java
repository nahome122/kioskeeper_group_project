package com.kioskkeeper.app;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.kioskkeeper.app.databinding.ActivityMainBinding;
import com.kioskkeeper.app.ui.customers.CustomersFragment;
import com.kioskkeeper.app.ui.dashboard.DashboardFragment;
import com.kioskkeeper.app.ui.inventory.InventoryFragment;
import com.kioskkeeper.app.ui.sales.SalesFragment;
import com.kioskkeeper.app.ui.settings.SettingsFragment;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        if (savedInstanceState == null) {
            loadFragment(new DashboardFragment());
        }

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);

            if (id == R.id.nav_dashboard && !(currentFragment instanceof DashboardFragment)) {
                loadFragment(new DashboardFragment());
            } else if (id == R.id.nav_inventory && !(currentFragment instanceof InventoryFragment)) {
                loadFragment(new InventoryFragment());
            } else if (id == R.id.nav_sales && !(currentFragment instanceof SalesFragment)) {
                loadFragment(new SalesFragment());
            } else if (id == R.id.nav_customers && !(currentFragment instanceof CustomersFragment)) {
                loadFragment(new CustomersFragment());
            } else if (id == R.id.nav_settings && !(currentFragment instanceof SettingsFragment)) {
                loadFragment(new SettingsFragment());
            }
            return true;
        });
    }

    public void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();

        updateBottomNavSelection(fragment);
    }

    private void updateBottomNavSelection(Fragment fragment) {
        if (binding == null) return;
        int navId;
        if (fragment instanceof DashboardFragment) {
            navId = R.id.nav_dashboard;
        } else if (fragment instanceof InventoryFragment) {
            navId = R.id.nav_inventory;
        } else if (fragment instanceof SalesFragment) {
            navId = R.id.nav_sales;
        } else if (fragment instanceof CustomersFragment) {
            navId = R.id.nav_customers;
        } else if (fragment instanceof SettingsFragment) {
            navId = R.id.nav_settings;
        } else {
            return;
        }

        if (binding.bottomNavigation.getSelectedItemId() != navId) {
            binding.bottomNavigation.getMenu().findItem(navId).setChecked(true);
        }
    }
}
