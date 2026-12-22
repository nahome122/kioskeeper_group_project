package com.kioskkeeper.app.utils;

import android.view.View;
import android.widget.Toast;

import androidx.appcompat.widget.PopupMenu;
import androidx.fragment.app.Fragment;

import com.kioskkeeper.app.MainActivity;
import com.kioskkeeper.app.ui.credit.CreditFragment;
import com.kioskkeeper.app.ui.customers.CustomersFragment;
import com.kioskkeeper.app.ui.dashboard.DashboardFragment;
import com.kioskkeeper.app.ui.inventory.InventoryFragment;
import com.kioskkeeper.app.ui.reports.ReportsFragment;
import com.kioskkeeper.app.ui.sales.SalesFragment;
import com.kioskkeeper.app.ui.settings.SettingsFragment;

public class NavigationUtils {

    public static void showNavigationMenu(View anchor, Fragment fragment) {
        PopupMenu popup = new PopupMenu(anchor.getContext(), anchor);
        popup.getMenu().add(0, 1, 1, "Dashboard");
        popup.getMenu().add(0, 2, 2, "Sales (POS)");
        popup.getMenu().add(0, 3, 3, "Inventory");
        popup.getMenu().add(0, 4, 4, "Customers");
        popup.getMenu().add(0, 5, 5, "Credit Management");
        popup.getMenu().add(0, 6, 6, "Reports");
        popup.getMenu().add(0, 7, 7, "Settings");
        popup.getMenu().add(0, 8, 8, "Logout");

        popup.setOnMenuItemClickListener(item -> {
            Fragment target = null;
            int id = item.getItemId();
            if (id == 1) {
                target = new DashboardFragment();
            } else if (id == 2) {
                target = new SalesFragment();
            } else if (id == 3) {
                target = new InventoryFragment();
            } else if (id == 4) {
                target = new CustomersFragment();
            } else if (id == 5) {
                target = new CreditFragment();
            } else if (id == 6) {
                target = new ReportsFragment();
            } else if (id == 7) {
                target = new SettingsFragment();
            } else if (id == 8) {
                Toast.makeText(anchor.getContext(), "Logged out", Toast.LENGTH_SHORT).show();
                return true;
            }

            if (target != null && fragment.getActivity() instanceof MainActivity) {
                ((MainActivity) fragment.getActivity()).loadFragment(target);
                return true;
            }
            return false;
        });
        popup.show();
    }
}
