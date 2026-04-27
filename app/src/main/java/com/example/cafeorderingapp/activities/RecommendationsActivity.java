package com.example.cafeorderingapp.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.cafeorderingapp.R;
import com.example.cafeorderingapp.adapters.MenuAdapter;
import com.example.cafeorderingapp.databinding.ActivityRecommendationsBinding;
import com.example.cafeorderingapp.models.MenuItem;
import com.example.cafeorderingapp.utils.CartManager;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Activity that provides personalized coffee recommendations based on the user's local weather.
 * Uses Google Play Services for location and OpenWeatherMap for weather data.
 */
public class RecommendationsActivity extends AppCompatActivity {

    private ActivityRecommendationsBinding b; // View Binding for easy UI access
    private FusedLocationProviderClient fusedLocationClient; // Google's API for location
    private MenuAdapter adapter; // Adapter for the RecyclerView
    private final List<MenuItem> recommendedItems = new ArrayList<>(); // List to store recommended coffee items
    
    // API Key for OpenWeatherMap (used to fetch weather data)
    private static final String API_KEY = "544457a9ad65f87f6aff98932d8c38ce";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Initialize View Binding
        b = ActivityRecommendationsBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        // Initialize Google's Fused Location Provider
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Initialize RecyclerView Adapter with a click listener to add items to the cart
        adapter = new MenuAdapter(recommendedItems, item -> {
            CartManager.addItem(item);
            Toast.makeText(this, item.getName() + " added to cart", Toast.LENGTH_SHORT).show();
        });

        // Setup the RecyclerView with a vertical layout
        b.recyclerRecommendations.setLayoutManager(new LinearLayoutManager(this));
        b.recyclerRecommendations.setAdapter(adapter);

        // Setup Bottom Navigation click listeners
        b.btnNavHome.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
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

        // Manual refresh button to trigger location/weather update again
        b.btnRefresh.setOnClickListener(v -> fetchLocationAndWeather());

        // Initial call to get location and weather when activity starts
        fetchLocationAndWeather();
    }

    /**
     * Checks for location permissions and requests a fresh GPS fix from Google Play Services.
     */
    private void fetchLocationAndWeather() {
        // 1. Check if we have permission to access the device's location
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // If not, request it from the user (dialog pops up)
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
            return;
        }

        b.txtWeatherStatus.setText("📍 Getting live location...");
        
        // 2. Request a fresh, "live" location fix using Google's Fused Location Provider
        // Priority.PRIORITY_HIGH_ACCURACY ensures we try to get a precise GPS fix
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, new CancellationTokenSource().getToken())
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        // If we got a location, fetch the weather for those coordinates
                        getWeather(location.getLatitude(), location.getLongitude());
                    } else {
                        // If fresh fix fails (common indoors), try to get the last known location from cache
                        fusedLocationClient.getLastLocation().addOnSuccessListener(this, lastLoc -> {
                            if (lastLoc != null) {
                                getWeather(lastLoc.getLatitude(), lastLoc.getLongitude());
                            } else {
                                b.txtWeatherStatus.setText("❌ GPS fix failed. Try going outdoors.");
                            }
                        });
                    }
                })
                .addOnFailureListener(e -> {
                    b.txtWeatherStatus.setText("❌ Location error: " + e.getMessage());
                });
    }

    /**
     * Calls the OpenWeatherMap API using the device's coordinates.
     */
    private void getWeather(double lat, double lon) {
        // Construct the URL for the API call (metric units for Celsius)
        String url = "https://api.openweathermap.org/data/2.5/weather?lat=" + lat + "&lon=" + lon + "&appid=" + API_KEY + "&units=metric";
        
        // Use OkHttp library to perform the network request
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(url).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                // Handle network failure (e.g., no internet)
                runOnUiThread(() -> b.txtWeatherStatus.setText("❌ Weather API connection failed"));
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                // If API call was successful
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        String data = response.body().string();
                        JSONObject json = new JSONObject(data);
                        
                        // Extract temperature and weather condition (e.g., "Clear", "Rain")
                        double temp = json.getJSONObject("main").getDouble("temp");
                        String condition = json.getJSONArray("weather").getJSONObject(0).getString("main");
                        
                        // Update UI on the main thread
                        runOnUiThread(() -> updateRecommendations(temp, condition));
                    } catch (Exception e) {
                        runOnUiThread(() -> b.txtWeatherStatus.setText("❌ Error parsing weather data"));
                    }
                } else {
                    runOnUiThread(() -> b.txtWeatherStatus.setText("❌ Weather API error"));
                }
            }
        });
    }

    /**
     * Updates the list of recommended items based on the current temperature.
     */
    private void updateRecommendations(double temp, String condition) {
        b.txtWeatherStatus.setText("📍 " + (int)temp + "°C, " + condition);
        recommendedItems.clear(); // Clear old items

        // Recommendation Logic:
        if (temp >= 30) {
            // Hot Weather (>30°C) -> Suggest cold drinks
            b.txtRecommendationReason.setText("It's a hot day! Stay cool with these:");
            recommendedItems.add(new MenuItem("Iced Latte", 159, R.drawable.item_latte, "Drinks"));
            recommendedItems.add(new MenuItem("Cold Coffee", 189, R.drawable.item_coffee, "Drinks"));
            recommendedItems.add(new MenuItem("Lemonade", 129, R.drawable.item_latte, "Drinks"));
        } else if (temp >= 20) {
            // Pleasant Weather (20-29°C) -> Suggest standard favorites
            b.txtRecommendationReason.setText("Beautiful weather! Enjoy these treats:");
            recommendedItems.add(new MenuItem("Cappuccino", 149, R.drawable.item_cappuccino, "Drinks"));
            recommendedItems.add(new MenuItem("Croissant", 129, R.drawable.item_croissant, "Food"));
            recommendedItems.add(new MenuItem("Veg Sandwich", 139, R.drawable.item_sandwich, "Food"));
        } else if (temp >= 10) {
            // Chilly Weather (10-19°C) -> Suggest warm coffee
            b.txtRecommendationReason.setText("A bit chilly! Warm up with these:");
            recommendedItems.add(new MenuItem("Latte", 159, R.drawable.item_latte, "Drinks"));
            recommendedItems.add(new MenuItem("Espresso", 99, R.drawable.item_coffee, "Drinks"));
            recommendedItems.add(new MenuItem("Hot Chocolate", 179, R.drawable.item_coffee, "Drinks"));
        } else {
            // Cold Weather (<10°C) -> Suggest strong espresso and warm food
            b.txtRecommendationReason.setText("Brrr, it's cold! You need these:");
            recommendedItems.add(new MenuItem("Espresso", 99, R.drawable.item_coffee, "Drinks"));
            recommendedItems.add(new MenuItem("Latte", 159, R.drawable.item_latte, "Drinks"));
            recommendedItems.add(new MenuItem("Chocolate Muffin", 119, R.drawable.item_muffin, "Food"));
        }
        
        // Notify the adapter that data has changed so it refreshes the UI list
        adapter.notifyDataSetChanged();
    }

    /**
     * Callback triggered when the user responds to the location permission request.
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            // If user clicked "Allow", immediately start fetching location
            fetchLocationAndWeather();
        } else {
            // If user clicked "Deny", show a message and update status
            Toast.makeText(this, "Location permission is needed for weather data", Toast.LENGTH_SHORT).show();
            b.txtWeatherStatus.setText("❌ Permission denied");
        }
    }
}
