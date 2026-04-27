package com.example.cafeorderingapp.activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.cafeorderingapp.R;
import com.example.cafeorderingapp.adapters.OrderAdapter;
import com.example.cafeorderingapp.databinding.ActivityHistoryBinding;
import com.example.cafeorderingapp.db.CafeDbHelper;
import com.example.cafeorderingapp.models.Order;
import com.example.cafeorderingapp.utils.Prefs;

import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private ActivityHistoryBinding b;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(
                Prefs.isDarkMode(this) ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
        super.onCreate(savedInstanceState);
        b = ActivityHistoryBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        b.recyclerHistory.setLayoutManager(new LinearLayoutManager(this));

        CafeDbHelper db = new CafeDbHelper(this);
        List<Order> orders = db.getAllOrdersNewestFirst();

        OrderAdapter adapter = new OrderAdapter(orders, false, null);
        b.recyclerHistory.setAdapter(adapter);

        b.txtEmptyHistory.setVisibility(orders.isEmpty() ? android.view.View.VISIBLE : android.view.View.GONE);

        // Standardized Bottom Nav listeners
        b.btnNavHome.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
        b.btnNavRecommend.setOnClickListener(v -> {
            startActivity(new Intent(this, RecommendationsActivity.class));
            finish();
        });
        b.btnNavCart.setOnClickListener(v -> {
            startActivity(new Intent(this, CartActivity.class));
            finish();
        });
        b.btnNavProfile.setOnClickListener(v -> {
            startActivity(new Intent(this, SettingsActivity.class));
            finish();
        });
        
        // btnNavOrders is current activity
        b.btnNavOrders.setBackgroundResource(R.drawable.bg_nav_selected);
        ((TextView)b.btnNavOrders.getChildAt(1)).setTextColor(Color.parseColor("#111827"));
    }
}
