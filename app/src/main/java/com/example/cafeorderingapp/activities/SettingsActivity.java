package com.example.cafeorderingapp.activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.cafeorderingapp.R;
import com.example.cafeorderingapp.databinding.ActivitySettingsBinding;
import com.example.cafeorderingapp.db.CafeDbHelper;
import com.example.cafeorderingapp.utils.Prefs;

public class SettingsActivity extends AppCompatActivity {

    private ActivitySettingsBinding b;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(
                Prefs.isDarkMode(this) ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
        super.onCreate(savedInstanceState);
        b = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        String name = Prefs.getUsername(this);
        if (name != null) b.edtProfileName.setText(name);

        b.switchDarkMode.setChecked(Prefs.isDarkMode(this));

        b.btnSaveName.setOnClickListener(v -> {
            String newName = b.edtProfileName.getText().toString().trim();
            if (newName.isEmpty()) {
                Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }
            Prefs.setUsername(this, newName);
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
        });

        b.switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Prefs.setDarkMode(this, isChecked);
            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );
        });

        // Admin Login button
        b.btnAdminLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, AdminPinActivity.class));
        });

        b.btnClearHistory.setOnClickListener(v -> {
            new CafeDbHelper(this).deleteAllOrders();
            Toast.makeText(this, "Order history cleared", Toast.LENGTH_SHORT).show();
        });

        b.txtAbout.setText("Café Ordering App\nVersion 1.1.4\nMade for Mobile App Development Lab");

        // Logout button
        b.btnLogout.setOnClickListener(v -> {
            if (Prefs.isGoogleUser(this)) {
                // Sign out from Firebase
                com.google.firebase.auth.FirebaseAuth.getInstance().signOut();

                // Sign out from Google
                com.google.android.gms.auth.api.signin.GoogleSignInOptions gso =
                        new com.google.android.gms.auth.api.signin.GoogleSignInOptions.Builder(
                                com.google.android.gms.auth.api.signin.GoogleSignInOptions.DEFAULT_SIGN_IN)
                                .requestIdToken(getString(R.string.default_web_client_id))
                                .requestEmail()
                                .build();

                com.google.android.gms.auth.api.signin.GoogleSignIn.getClient(this, gso).signOut()
                        .addOnCompleteListener(task -> {
                            performLocalLogout();
                        });
            } else {
                performLocalLogout();
            }
        });

        // Standardized Bottom Nav listeners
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
        b.btnNavCart.setOnClickListener(v -> {
            startActivity(new Intent(this, CartActivity.class));
            finish();
        });
        
        // btnNavProfile is current activity
        b.btnNavProfile.setBackgroundResource(R.drawable.bg_nav_selected);
        ((TextView)b.btnNavProfile.getChildAt(1)).setTextColor(Color.parseColor("#111827"));
    }

    private void performLocalLogout() {
        Prefs.clearUser(this);
        Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();

        // Go back to login
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i);
        finish();
    }
}
