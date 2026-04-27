package com.example.cafeorderingapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.cafeorderingapp.databinding.ActivityAdminPinBinding;
import com.example.cafeorderingapp.utils.Prefs;

/**
 * Activity that acts as a gatekeeper for administrative features.
 * It requires the user to enter a specific PIN to access the Admin Dashboard.
 */
public class AdminPinActivity extends AppCompatActivity {

    private ActivityAdminPinBinding b; // View Binding for accessing UI components safely
    
    // Hardcoded Admin PIN for demonstration purposes.
    private static final String ADMIN_PIN = "1234";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply the user's preferred theme (Dark Mode or Light Mode) before the view is created
        AppCompatDelegate.setDefaultNightMode(
                Prefs.isDarkMode(this) ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
        
        super.onCreate(savedInstanceState);
        
        // Initialize View Binding to inflate the layout and link UI elements
        b = ActivityAdminPinBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        // Set up the click listener for the "Login" button
        b.btnEnterAdmin.setOnClickListener(v -> {
            // Retrieve the text from the EditText, convert to string, and remove extra spaces
            String pin = b.edtPin.getText().toString().trim();
            
            // Check if the entered PIN matches the predefined admin PIN
            if (pin.equals(ADMIN_PIN)) {
                // If correct, navigate to the Admin Dashboard (AdminActivity)
                // AdminActivity now has options for both Menu and Orders.
                startActivity(new Intent(this, AdminActivity.class));
                
                // Close this activity so the user cannot return to the PIN screen via the back button
                finish();
            } else {
                // If incorrect, show a feedback message to the user
                Toast.makeText(this, "Wrong PIN. Access Denied.", Toast.LENGTH_SHORT).show();
                
                // Optional: Clear the input field for the next attempt
                b.edtPin.setText("");
            }
        });
    }
}
