package com.example.cafeorderingapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.cafeorderingapp.adapters.OrderAdapter;
import com.example.cafeorderingapp.databinding.ActivityAdminBinding;
import com.example.cafeorderingapp.db.CafeDbHelper;
import com.example.cafeorderingapp.models.Order;
import com.example.cafeorderingapp.utils.Prefs;

import java.util.List;

/**
 * AdminActivity: Handles the administrative view of the app.
 * Allows an admin to manage the menu and view/update order status.
 */
public class AdminActivity extends AppCompatActivity {

    private ActivityAdminBinding b;
    private CafeDbHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(
                Prefs.isDarkMode(this) ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
        super.onCreate(savedInstanceState);
        
        b = ActivityAdminBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        db = new CafeDbHelper(this);

        // Setup RecyclerView for Orders
        b.recyclerAdmin.setLayoutManager(new LinearLayoutManager(this));

        // Back to settings
        b.btnBack.setOnClickListener(v -> finish());

        // Dashboard Navigation
        b.cardManageMenu.setOnClickListener(v -> {
            startActivity(new Intent(this, AdminMenuActivity.class));
        });

        b.cardManageOrders.setOnClickListener(v -> {
            b.layoutOrdersManagement.setVisibility(View.VISIBLE);
            loadOrders("pending");
        });

        // Order Filter buttons
        b.btnShowPending.setOnClickListener(v -> loadOrders("pending"));
        b.btnShowCompleted.setOnClickListener(v -> loadOrders("completed"));
    }

    /**
     * Fetches orders from the database based on status and updates the UI.
     */
    private void loadOrders(String status) {
        List<Order> orders = db.getOrdersByStatus(status);

        OrderAdapter adapter = new OrderAdapter(orders, true, order -> {
            int updated = db.updateOrderStatus(order.getId(), "completed");
            if (updated > 0) {
                Toast.makeText(this, "Order marked completed", Toast.LENGTH_SHORT).show();
                loadOrders(status);
            } else {
                Toast.makeText(this, "Could not update", Toast.LENGTH_SHORT).show();
            }
        });

        b.recyclerAdmin.setAdapter(adapter);
        b.txtEmptyAdmin.setVisibility(orders.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onBackPressed() {
        if (b.layoutOrdersManagement.getVisibility() == View.VISIBLE) {
            b.layoutOrdersManagement.setVisibility(View.GONE);
        } else {
            super.onBackPressed();
        }
    }
}
