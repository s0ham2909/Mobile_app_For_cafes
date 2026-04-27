package com.example.cafeorderingapp.activities;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.cafeorderingapp.R;
import com.example.cafeorderingapp.adapters.MenuAdapter;
import com.example.cafeorderingapp.databinding.ActivityMainBinding;
import com.example.cafeorderingapp.db.AppDatabase;
import com.example.cafeorderingapp.models.MenuItem;
import com.example.cafeorderingapp.utils.CartManager;
import com.example.cafeorderingapp.utils.Prefs;
import com.example.cafeorderingapp.utils.ShakeDetector;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * MainActivity: The main dashboard for the customer.
 * Displays the searchable cafe menu and bottom navigation bar.
 * Includes "Shake to Discover" feature using the device accelerometer.
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding b; // View Binding for accessing UI components
    private MenuAdapter adapter; // Adapter for the menu list
    private List<MenuItem> allItems = new ArrayList<>(); // Master list of all menu items
    private String currentCategory = "All"; // Currently selected category filter
    private AppDatabase db;

    // Sensor-related variables for "Shake to Discover" feature
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private ShakeDetector shakeDetector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply theme preference (Dark/Light)
        AppCompatDelegate.setDefaultNightMode(
                Prefs.isDarkMode(this) ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
        super.onCreate(savedInstanceState);
        
        // Initialize View Binding
        b = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        db = AppDatabase.getInstance(this);

        // Display user greeting and optional email
        String username = Prefs.getUsername(this);
        String email = Prefs.getUserEmail(this);
        if (email != null) {
            b.txtHello.setText("Hi, " + username + "\n" + email);
        } else {
            b.txtHello.setText("Hi, " + (username == null ? "Guest" : username));
        }

        // Initialize the adapter
        adapter = new MenuAdapter(new ArrayList<>(), item -> {
            CartManager.addItem(item);
            Toast.makeText(this, item.getName() + " added to cart", Toast.LENGTH_SHORT).show();
            updateCartCount(); // Update the badge on the cart icon
        });

        // Setup RecyclerView with a linear layout
        b.recyclerMenu.setLayoutManager(new LinearLayoutManager(this));
        b.recyclerMenu.setAdapter(adapter);

        // Observe Database for Menu Items
        db.menuDao().getAllItems().observe(this, items -> {
            if (items == null || items.isEmpty()) {
                seedMenuIfEmpty();
            } else {
                allItems = items;
                applyFilters();
            }
        });

        // Standardized Bottom Navigation click listeners
        b.btnNavRecommend.setOnClickListener(v -> {
            startActivity(new Intent(this, RecommendationsActivity.class));
            finish();
        });
        b.btnNavOrders.setOnClickListener(v -> {
            startActivity(new Intent(this, HistoryActivity.class));
            finish();
        });
        b.btnNavCart.setOnClickListener(v -> startActivity(new Intent(this, CartActivity.class)));
        b.btnNavProfile.setOnClickListener(v -> {
            startActivity(new Intent(this, SettingsActivity.class));
            finish();
        });
        
        // Highlight the current activity in the bottom nav
        b.btnNavHome.setBackgroundResource(R.drawable.bg_nav_selected);
        ((TextView)b.btnNavHome.getChildAt(1)).setTextColor(Color.parseColor("#111827"));

        // Search Bar TextWatcher: Re-filters the list as the user types
        b.edtSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters(); // Filter list by search query and category
            } 
            @Override public void afterTextChanged(Editable s) {}
        });

        // Category Filter Button click listeners
        b.btnFilterAll.setOnClickListener(v -> updateCategoryFilter("All"));
        b.btnFilterFood.setOnClickListener(v -> updateCategoryFilter("Food"));
        b.btnFilterDrinks.setOnClickListener(v -> updateCategoryFilter("Drinks"));

        // Initialize accelerometer and shake detector
        setupShakeDetector();
        updateCartCount();
    }

    /**
     * Updates the current category filter and refreshes UI colors.
     */
    private void updateCategoryFilter(String category) {
        currentCategory = category;
        
        // Define colors for active and inactive buttons
        int activeColor = Color.parseColor("#6F4E37"); // coffee_brown
        int inactiveColor = Color.parseColor("#9CA3AF"); // text_muted

        // Update text colors based on selection
        b.btnFilterAll.setTextColor(category.equals("All") ? activeColor : inactiveColor);
        b.btnFilterFood.setTextColor(category.equals("Food") ? activeColor : inactiveColor);
        b.btnFilterDrinks.setTextColor(category.equals("Drinks") ? activeColor : inactiveColor);

        applyFilters();
    }

    /**
     * Filters the menu list based on both the search text and selected category.
     */
    private void applyFilters() {
        String query = b.edtSearch.getText().toString().trim().toLowerCase();
        List<MenuItem> filtered = new ArrayList<>();

        for (MenuItem mi : allItems) {
            String category = mi.getCategory().toLowerCase();
            boolean matchesCategory = currentCategory.equals("All") || 
                    (currentCategory.equals("Food") && category.equals("food")) ||
                    (currentCategory.equals("Drinks") && (category.contains("drink") || category.contains("coffee") || category.contains("latte") || category.contains("snack") || category.contains("dessert")));
            
            boolean matchesSearch = mi.getName().toLowerCase().contains(query);

            if (matchesCategory && matchesSearch) {
                filtered.add(mi);
            }
        }
        adapter.updateList(filtered); // Update the RecyclerView adapter with filtered data
    }

    /**
     * Sets up the device's accelerometer to detect a shake gesture.
     */
    private void setupShakeDetector() {
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        shakeDetector = new ShakeDetector();

        // Define what happens when a shake is detected
        shakeDetector.setOnShakeListener(() -> {
            runOnUiThread(() -> showDiscoveryDialog()); // Show the "Discover" popup on the main thread
        });
    }

    /**
     * Displays a custom dialog with a random menu item when the user shakes their phone.
     */
    private void showDiscoveryDialog() {
        if (allItems.isEmpty()) {
            Toast.makeText(this, "No items available", Toast.LENGTH_SHORT).show();
            return;
        }

        // Pick a random item from the list
        Random random = new Random();
        MenuItem randomItem = allItems.get(random.nextInt(allItems.size()));

        // Create and setup the custom dialog
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_shake_discovery);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        // Link UI elements from the dialog layout
        ImageButton btnBack = dialog.findViewById(R.id.btnBackDiscovery);
        ImageView imgItem = dialog.findViewById(R.id.imgDiscoveryItem);
        TextView txtName = dialog.findViewById(R.id.txtDiscoveryName);
        TextView txtPrice = dialog.findViewById(R.id.txtDiscoveryPrice);
        MaterialButton btnShakeAgain = dialog.findViewById(R.id.btnShakeAgain);
        MaterialButton btnAdd = dialog.findViewById(R.id.btnAddDiscovery);

        // Set the random item details
        if (randomItem.getImagePath() != null && !randomItem.getImagePath().isEmpty()) {
            com.bumptech.glide.Glide.with(this).load(randomItem.getImagePath()).into(imgItem);
        } else {
            imgItem.setImageResource(randomItem.getImageResId() != 0 ? randomItem.getImageResId() : R.drawable.bg_image_placeholder);
        }
        
        txtName.setText(randomItem.getName());
        txtPrice.setText("₹ " + String.format("%.0f", randomItem.getPrice()));

        btnBack.setOnClickListener(v -> dialog.dismiss());

        // Let user try again for another random item
        btnShakeAgain.setOnClickListener(v -> {
            dialog.dismiss();
            showDiscoveryDialog();
        });

        // Add the discovered item to the cart
        btnAdd.setOnClickListener(v -> {
            CartManager.addItem(randomItem);
            Toast.makeText(this, "✓ Added " + randomItem.getName(), Toast.LENGTH_SHORT).show();
            updateCartCount();
            dialog.dismiss();
        });

        dialog.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateCartCount(); // Ensure the cart badge is accurate when returning to screen
        if (accelerometer != null) {
            // Start listening for shakes when activity is visible
            sensorManager.registerListener(shakeDetector, accelerometer, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Stop listening for shakes when activity is in background to save battery
        if (accelerometer != null) {
            sensorManager.unregisterListener(shakeDetector);
        }
    }

    /**
     * Updates the number shown on the cart icon badge.
     */
    private void updateCartCount() {
        int count = CartManager.getCart().size();
        b.txtCartCount.setText(String.valueOf(count));
    }

    /**
     * Populates the DB with initial items if it's empty.
     */
    private void seedMenuIfEmpty() {
        new Thread(() -> {
            List<MenuItem> initialItems = new ArrayList<>();
            // Constructor: name, price, category, description, imagePath, isAvailable
            initialItems.add(new MenuItem("Espresso", 99, "Drinks", "Rich espresso", "", true));
            initialItems.add(new MenuItem("Cappuccino", 149, "Drinks", "Foamy cappuccino", "", true));
            initialItems.add(new MenuItem("Latte", 159, "Drinks", "Creamy latte", "", true));
            initialItems.add(new MenuItem("Iced Latte", 159, "Drinks", "Cold latte", "", true));
            initialItems.add(new MenuItem("Cold Coffee", 189, "Drinks", "Iced coffee", "", true));
            initialItems.add(new MenuItem("Lemonade", 129, "Drinks", "Fresh lemonade", "", true));
            initialItems.add(new MenuItem("Hot Chocolate", 179, "Drinks", "Sweet hot chocolate", "", true));
            initialItems.add(new MenuItem("Croissant", 129, "Food", "Buttery croissant", "", true));
            initialItems.add(new MenuItem("Veg Sandwich", 139, "Food", "Fresh veg sandwich", "", true));
            initialItems.add(new MenuItem("Chocolate Muffin", 119, "Food", "Sweet muffin", "", true));
            
            // Map resource IDs separately since the main constructor doesn't take them
            // We'll manually set the imageResId after creation
            int[] resIds = {R.drawable.item_coffee, R.drawable.item_cappuccino, R.drawable.item_latte, 
                            R.drawable.item_latte, R.drawable.item_coffee, R.drawable.item_latte, 
                            R.drawable.item_coffee, R.drawable.item_croissant, R.drawable.item_sandwich, 
                            R.drawable.item_muffin};

            for (int i = 0; i < initialItems.size(); i++) {
                MenuItem item = initialItems.get(i);
                item.setImageResId(resIds[i]);
                db.menuDao().insertItem(item);
            }
        }).start();
    }
}
