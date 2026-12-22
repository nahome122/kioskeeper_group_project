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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityMainBinding binding = ActivityMainBinding.inflate(getLayoutInflater());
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
            Fragment targetFragment = null;

            if (id == R.id.nav_dashboard) {
                targetFragment = new DashboardFragment();
            } else if (id == R.id.nav_inventory) {
                targetFragment = new InventoryFragment();
            } else if (id == R.id.nav_sales) {
                targetFragment = new SalesFragment();
            } else if (id == R.id.nav_customers) {
                targetFragment = new CustomersFragment();
            } else if (id == R.id.nav_settings) {
                targetFragment = new SettingsFragment();
            }

            if (targetFragment != null) {
                loadFragment(targetFragment);
                return true;
            }
            return false;
        });
    }

    public void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
