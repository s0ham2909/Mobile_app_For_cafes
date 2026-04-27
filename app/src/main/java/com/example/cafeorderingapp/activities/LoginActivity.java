package com.example.cafeorderingapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.cafeorderingapp.R;
import com.example.cafeorderingapp.databinding.ActivityLoginBinding;
import com.example.cafeorderingapp.db.CafeDbHelper;
import com.example.cafeorderingapp.utils.Prefs;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

/**
 * Handles user authentication including local Login/Registration and Google Sign-In.
 */
public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding b; // View Binding for UI interaction
    private FirebaseAuth mAuth; // Firebase Authentication instance
    private GoogleSignInClient mGoogleSignInClient; // Google Sign-In helper
    private CafeDbHelper dbHelper; // Local SQLite database helper
    private boolean isLoginMode = true; // Flag to toggle between Login and Register views

    // Launcher to handle the result of the Google Sign-In activity
    private final ActivityResultLauncher<Intent> googleSignInLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    // Task to get the signed-in account from the intent result
                    Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                    try {
                        // Successful Google Sign-In, now authenticate with Firebase
                        GoogleSignInAccount account = task.getResult(ApiException.class);
                        firebaseAuthWithGoogle(account.getIdToken());
                    } catch (ApiException e) {
                        Toast.makeText(this, "Google sign in failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Initialize theme based on user preferences (Dark/Light mode)
        AppCompatDelegate.setDefaultNightMode(
                Prefs.isDarkMode(this) ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
        super.onCreate(savedInstanceState);
        
        // Setup View Binding
        b = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        // Initialize components
        mAuth = FirebaseAuth.getInstance();
        dbHelper = new CafeDbHelper(this);

        // Configure Google Sign-In to request user's ID token and email
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        // Toggle UI between Login and Register modes
        b.txtToggleMode.setOnClickListener(v -> {
            isLoginMode = !isLoginMode;
            updateUI();
        });

        // Click listener for the primary action button (Login or Register)
        b.btnContinue.setOnClickListener(v -> {
            String name = b.edtUsername.getText().toString().trim();
            String password = b.edtPassword.getText().toString().trim();

            // Basic input validation
            if (name.isEmpty()) {
                Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show();
                return;
            }
            if (password.isEmpty()) {
                Toast.makeText(this, "Please enter password", Toast.LENGTH_SHORT).show();
                return;
            }

            if (isLoginMode) {
                // Local Login Logic: Check credentials against SQLite database
                if (dbHelper.checkUser(name, password)) {
                    Prefs.setUsername(this, name); // Save username to preferences
                    Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show();
                    goToMain(); // Proceed to Home screen
                } else {
                    Toast.makeText(this, "Invalid credentials", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Local Registration Logic
                String confirmPass = b.edtConfirmPassword.getText().toString().trim();
                if (!password.equals(confirmPass)) {
                    Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Check if the username already exists in the local database
                if (dbHelper.userExists(name)) {
                    Toast.makeText(this, "Username already exists", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Attempt to register the user in the SQLite database
                if (dbHelper.registerUser(name, password)) {
                    Prefs.setUsername(this, name);
                    Toast.makeText(this, "Registration successful", Toast.LENGTH_SHORT).show();
                    goToMain();
                } else {
                    Toast.makeText(this, "Registration failed", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Click listener for the Google Sign-In button
        b.btnGoogleSignIn.setOnClickListener(v -> signInWithGoogle());
    }

    /**
     * Updates the UI elements (titles, buttons, visibility) based on the current mode.
     */
    private void updateUI() {
        if (isLoginMode) {
            b.txtTitle.setText("Welcome");
            b.txtSubtitle.setText("Sign in to continue");
            b.btnContinue.setText("Continue");
            b.edtConfirmPassword.setVisibility(View.GONE);
            b.txtToggleMode.setText("Don't have an account? Register");
        } else {
            b.txtTitle.setText("Create Account");
            b.txtSubtitle.setText("Register to get started");
            b.btnContinue.setText("Register");
            b.edtConfirmPassword.setVisibility(View.VISIBLE);
            b.txtToggleMode.setText("Already have an account? Sign in");
        }
    }

    /**
     * Starts the Google Sign-In flow.
     */
    private void signInWithGoogle() {
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        googleSignInLauncher.launch(signInIntent);
    }

    /**
     * Authenticates the Google user with Firebase.
     * @param idToken The ID Token received from Google Sign-In.
     */
    private void firebaseAuthWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            // Extract user info from Firebase/Google account
                            String name = user.getDisplayName();
                            String email = user.getEmail();
                            String photoUrl = user.getPhotoUrl() != null ? user.getPhotoUrl().toString() : null;

                            // Save user details to preferences
                            Prefs.setGoogleUser(this, name, email, photoUrl);
                            Toast.makeText(this, "Welcome " + name, Toast.LENGTH_SHORT).show();
                            goToMain();
                        }
                    } else {
                        Toast.makeText(this, "Authentication failed", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    /**
     * Navigates to the Home (Main) activity and closes the login screen.
     */
    private void goToMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}