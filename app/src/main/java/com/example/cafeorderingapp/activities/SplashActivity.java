package com.example.cafeorderingapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.cafeorderingapp.R;
import com.example.cafeorderingapp.utils.Prefs;

/**
 * The initial screen shown when the app starts.
 * It handles theme initialization and determines whether to show the Login or Main screen.
 */
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Set the app theme (Dark/Light) based on saved user preferences
        AppCompatDelegate.setDefaultNightMode(
                Prefs.isDarkMode(this) ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
        
        super.onCreate(savedInstanceState);
        
        // Set the layout for the splash screen (usually a logo or brand name)
        setContentView(R.layout.activity_splash);

        // Delay execution for 1.2 seconds to show the splash logo
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Check if a user is already logged in by looking for a saved username
            String username = Prefs.getUsername(SplashActivity.this);
            
            if (username == null || username.trim().isEmpty()) {
                // No user found, redirect to Login screen
                startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            } else {
                // User already exists, redirect directly to the Home screen
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
            }
            
            // Close the splash activity so it's removed from the back stack
            finish();
        }, 1200);
    }
}