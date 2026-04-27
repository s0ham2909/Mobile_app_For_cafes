package com.example.cafeorderingapp.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.cafeorderingapp.databinding.ActivityConfirmationBinding;
import com.example.cafeorderingapp.utils.Prefs;

public class ConfirmationActivity extends AppCompatActivity {

    private ActivityConfirmationBinding b;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(
                Prefs.isDarkMode(this) ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
        super.onCreate(savedInstanceState);
        b = ActivityConfirmationBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        long orderId = getIntent().getLongExtra("order_id", -1);
        String type = getIntent().getStringExtra("order_type");
        double total = getIntent().getDoubleExtra("total", 0);

        b.txtOrderId.setText("Order #" + orderId);
        b.txtOrderType.setText("Type: " + type);
        b.txtOrderTotal.setText("Total: ₹ " + String.format("%.0f", total));

        b.btnGoHome.setOnClickListener(v -> {
            Intent i = new Intent(this, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            finish();
        });

        b.btnViewHistory.setOnClickListener(v -> {
            startActivity(new Intent(this, HistoryActivity.class));
            finish();
        });
    }
}