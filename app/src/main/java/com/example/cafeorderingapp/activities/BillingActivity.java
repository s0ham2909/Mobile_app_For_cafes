package com.example.cafeorderingapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.cafeorderingapp.db.CafeDbHelper;
import com.example.cafeorderingapp.databinding.ActivityBillingBinding;
import com.example.cafeorderingapp.models.CartItem;
import com.example.cafeorderingapp.models.Order;
import com.example.cafeorderingapp.utils.CartManager;
import com.example.cafeorderingapp.utils.Prefs;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Activity that handles the final step of placing an order.
 * Users select their order type (Dine-in or Pickup) and confirm the payment.
 */
public class BillingActivity extends AppCompatActivity {

    private ActivityBillingBinding b; // View Binding for accessing UI components

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply the saved theme preference (Dark or Light mode)
        AppCompatDelegate.setDefaultNightMode(
                Prefs.isDarkMode(this) ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
        super.onCreate(savedInstanceState);
        
        // Initialize View Binding
        b = ActivityBillingBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        // Get the total price from the CartManager and display it
        double total = CartManager.getTotal();
        b.txtBillTotal.setText("₹ " + String.format("%.0f", total));

        // Click listener for the "Confirm Order" button
        b.btnConfirmOrder.setOnClickListener(v -> {
            // Ensure the cart isn't empty before proceeding
            if (CartManager.getCart().isEmpty()) {
                Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate that the user has selected an order type (Dine-in or Pickup)
            int checkedId = b.radioGroupType.getCheckedRadioButtonId();
            if (checkedId == -1) {
                Toast.makeText(this, "Please choose Dine-in or Pickup", Toast.LENGTH_SHORT).show();
                return;
            }

            // Determine the selected order type string
            String orderType = (checkedId == b.radioDineIn.getId()) ? "dine-in" : "pickup";

            try {
                // Convert the list of cart items into a JSON string for database storage
                JSONArray itemsArr = new JSONArray();
                for (CartItem ci : CartManager.getCart()) {
                    JSONObject obj = new JSONObject();
                    obj.put("name", ci.getItem().getName());
                    obj.put("price", ci.getItem().getPrice());
                    obj.put("qty", ci.getQty());
                    itemsArr.put(obj);
                }

                // Create a new Order object and populate it with details
                Order order = new Order();
                order.setItemsJson(itemsArr.toString()); // Store items as JSON text
                order.setTotalPrice(total);
                order.setOrderType(orderType);
                order.setStatus("pending"); // Initial status for new orders
                order.setTimestamp(System.currentTimeMillis());

                // Insert the order into the local SQLite database
                CafeDbHelper db = new CafeDbHelper(this);
                long id = db.insertOrder(order);

                // Clear the shopping cart after a successful order placement
                CartManager.clear();

                // Navigate to the Confirmation screen and pass order details
                Intent i = new Intent(this, ConfirmationActivity.class);
                i.putExtra("order_id", id);
                i.putExtra("order_type", orderType);
                i.putExtra("total", total);
                startActivity(i);
                
                // Finish the billing activity so the user cannot navigate back to it
                finish();

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Could not place order", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
