package com.example.cafeorderingapp.activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.cafeorderingapp.R;
import com.example.cafeorderingapp.adapters.CartAdapter;
import com.example.cafeorderingapp.databinding.ActivityCartBinding;
import com.example.cafeorderingapp.utils.CartManager;
import com.example.cafeorderingapp.utils.Prefs;

/**
 * Activity for managing and viewing items currently in the user's shopping cart.
 * Users can remove items, apply coupon codes, and proceed to checkout.
 */
public class CartActivity extends AppCompatActivity {

    private ActivityCartBinding b; // View Binding for accessing UI components
    private CartAdapter adapter; // Adapter for the cart items list
    private double discountPercentage = 0; // Stores the current discount (e.g. 0.10 for 10%)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply saved theme (Dark/Light mode)
        AppCompatDelegate.setDefaultNightMode(
                Prefs.isDarkMode(this) ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
        super.onCreate(savedInstanceState);
        
        // Initialize View Binding
        b = ActivityCartBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        // Initialize adapter with the current cart data and a callback to refresh totals when items change
        adapter = new CartAdapter(CartManager.getCart(), this::updateTotal);

        // Setup RecyclerView for cart items
        b.recyclerCart.setLayoutManager(new LinearLayoutManager(this));
        b.recyclerCart.setAdapter(adapter);

        // Coupon Logic: Allows users to apply discount codes
        b.btnApplyCoupon.setOnClickListener(v -> {
            String code = b.edtCoupon.getText().toString().trim();
            
            // Check for valid coupon codes and set the discount percentage accordingly
            if (code.equalsIgnoreCase("cafe10")) {
                discountPercentage = 0.10;
                Toast.makeText(this, "Coupon applied! 10% off", Toast.LENGTH_SHORT).show();
            } else if (code.equalsIgnoreCase("cafe20")) {
                discountPercentage = 0.20;
                Toast.makeText(this, "Coupon applied! 20% off", Toast.LENGTH_SHORT).show();
            } else if (code.equalsIgnoreCase("special50")) {
                discountPercentage = 0.50;
                Toast.makeText(this, "Mega Deal! 50% off", Toast.LENGTH_SHORT).show();
            } else if (code.isEmpty()) {
                Toast.makeText(this, "Please enter a code", Toast.LENGTH_SHORT).show();
                return;
            } else {
                discountPercentage = 0; // Reset if invalid
                Toast.makeText(this, "Invalid coupon code", Toast.LENGTH_SHORT).show();
            }
            
            // Recalculate totals with the new discount
            updateTotal();
        });

        // Proceed to Billing: Validates cart isn't empty before navigating
        b.btnProceed.setOnClickListener(v -> {
            if (CartManager.getCart().isEmpty()) {
                Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }
            startActivity(new Intent(this, BillingActivity.class));
        });

        // Setup Bottom Navigation listeners
        b.btnNavHome.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
        b.btnNavRecommend.setOnClickListener(v -> {
            startActivity(new Intent(this, RecommendationsActivity.class));
            finish();
        });
        b.btnNavOrders.setOnClickListener(v -> {
            startActivity(new Intent(this, HistoryActivity.class));
            finish();
        });
        b.btnNavProfile.setOnClickListener(v -> {
            startActivity(new Intent(this, SettingsActivity.class));
            finish();
        });
        
        // Highlight the current "Cart" activity in the navigation bar
        b.btnNavCart.setBackgroundResource(R.drawable.bg_nav_selected);
        ((TextView)((android.view.ViewGroup)b.btnNavCart.getChildAt(0)).getChildAt(1)).setTextColor(Color.parseColor("#111827"));

        // Initial total calculation
        updateTotal();
    }

    /**
     * Calculates the subtotal, applies discount, and updates all relevant UI labels.
     */
    private void updateTotal() {
        double subtotal = CartManager.getTotal(); // Base cost of all items
        double discountAmount = subtotal * discountPercentage; // Calculated discount

        // Handle visibility and text of the discount section
        if (discountAmount > 0) {
            b.layoutDiscount.setVisibility(View.VISIBLE);
            b.txtDiscount.setText("- ₹ " + String.format("%.0f", discountAmount));
        } else {
            b.layoutDiscount.setVisibility(View.GONE);
        }

        // Calculate and display the final price
        double finalTotal = subtotal - discountAmount;
        b.txtTotal.setText("₹ " + String.format("%.0f", finalTotal));
        
        // Show "Empty Cart" message if no items are present
        b.txtEmpty.setVisibility(CartManager.getCart().isEmpty() ? View.VISIBLE : View.GONE);
        
        // Update the badge/counter on the cart icon
        b.txtCartCount.setText(String.valueOf(CartManager.getCart().size()));
    }
}
