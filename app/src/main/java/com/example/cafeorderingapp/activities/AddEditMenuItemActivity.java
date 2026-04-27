package com.example.cafeorderingapp.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.bumptech.glide.Glide;
import com.example.cafeorderingapp.R;
import com.example.cafeorderingapp.databinding.ActivityAddEditMenuItemBinding;
import com.example.cafeorderingapp.db.AppDatabase;
import com.example.cafeorderingapp.models.MenuItem;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Activity to Add or Edit a Menu Item.
 * Handles image selection from camera/gallery and saves data to Room database.
 */
public class AddEditMenuItemActivity extends AppCompatActivity {

    private static final String TAG = "AddEditMenuItem";
    private ActivityAddEditMenuItemBinding b;
    private AppDatabase db;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    
    private String selectedImagePath = "";
    private boolean isEditMode = false;
    private int editItemId = -1;
    private Uri photoUri;

    // Gallery Picker Launcher
    private final ActivityResultLauncher<String> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    selectedImagePath = getRealPathFromUri(uri);
                    Glide.with(this).load(selectedImagePath).into(b.imgPreview);
                }
            }
    );

    // Camera Launcher
    private final ActivityResultLauncher<Uri> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicture(),
            success -> {
                if (success) {
                    Log.d(TAG, "Camera success, path: " + selectedImagePath);
                    Glide.with(this).load(selectedImagePath).into(b.imgPreview);
                } else {
                    Log.e(TAG, "Camera failed or cancelled");
                }
            }
    );

    // Permission Launcher
    private final ActivityResultLauncher<String> permissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    startCamera();
                } else {
                    Toast.makeText(this, "Camera permission is required to use camera", Toast.LENGTH_SHORT).show();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityAddEditMenuItemBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        db = AppDatabase.getInstance(this);

        setupCategoryDropdown();

        // Restore state if available
        if (savedInstanceState != null) {
            selectedImagePath = savedInstanceState.getString("image_path", "");
            if (!selectedImagePath.isEmpty()) {
                Glide.with(this).load(selectedImagePath).into(b.imgPreview);
            }
        }

        // Check if we are in Edit Mode
        if (getIntent().hasExtra("item_id")) {
            isEditMode = true;
            editItemId = getIntent().getIntExtra("item_id", -1);
            loadItemData();
            b.txtTitle.setText("Edit Menu Item");
            b.btnSave.setText("Update Item");
        }

        b.btnBack.setOnClickListener(v -> finish());
        b.btnGallery.setOnClickListener(v -> galleryLauncher.launch("image/*"));
        b.btnCamera.setOnClickListener(v -> checkCameraPermissionAndOpen());
        b.btnSave.setOnClickListener(v -> saveItem());
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("image_path", selectedImagePath);
    }

    private void setupCategoryDropdown() {
        String[] categories = {"Hot Drinks", "Cold Drinks", "Food", "Snacks", "Desserts"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, categories);
        b.dropdownCategory.setAdapter(adapter);
    }

    private void loadItemData() {
        b.etItemName.setText(getIntent().getStringExtra("item_name"));
        b.etPrice.setText(String.valueOf(getIntent().getDoubleExtra("item_price", 0)));
        b.dropdownCategory.setText(getIntent().getStringExtra("item_category"), false);
        // Corrected key to match AdminMenuActivity putExtra
        b.etDescription.setText(getIntent().getStringExtra("item_description"));
        selectedImagePath = getIntent().getStringExtra("item_image");
        if (selectedImagePath != null && !selectedImagePath.isEmpty()) {
            Glide.with(this).load(selectedImagePath).into(b.imgPreview);
        }
    }

    private void checkCameraPermissionAndOpen() {
        if (!getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)) {
            Toast.makeText(this, "No camera found on this device", Toast.LENGTH_SHORT).show();
            return;
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void startCamera() {
        try {
            File photoFile = createImageFile();
            if (photoFile != null) {
                selectedImagePath = photoFile.getAbsolutePath();
                photoUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", photoFile);
                cameraLauncher.launch(photoUri);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error starting camera", e);
            Toast.makeText(this, "Error preparing camera: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private File createImageFile() throws Exception {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String fileName = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        
        // Fallback to cache dir if external storage is not available
        if (storageDir == null) {
            storageDir = getCacheDir();
        }
        
        return File.createTempFile(fileName, ".jpg", storageDir);
    }

    private void saveItem() {
        String name = b.etItemName.getText().toString().trim();
        String priceStr = b.etPrice.getText().toString().trim();
        String category = b.dropdownCategory.getText().toString().trim();
        String description = b.etDescription.getText().toString().trim();

        if (name.isEmpty()) {
            b.etItemName.setError("Item name is required");
            return;
        }
        if (priceStr.isEmpty()) {
            b.etPrice.setError("Price is required");
            return;
        }
        if (category.isEmpty()) {
            Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show();
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceStr);
        } catch (NumberFormatException e) {
            b.etPrice.setError("Invalid price");
            return;
        }

        executor.execute(() -> {
            MenuItem item = new MenuItem(name, price, category, description, selectedImagePath, true);
            if (isEditMode) {
                item.setId(editItemId);
                db.menuDao().updateItem(item);
                runOnUiThread(() -> {
                    Toast.makeText(this, "\"" + name + "\" updated!", Toast.LENGTH_SHORT).show();
                    finish();
                });
            } else {
                db.menuDao().insertItem(item);
                runOnUiThread(() -> {
                    Toast.makeText(this, "\"" + name + "\" added to menu!", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
        });
    }

    private String getRealPathFromUri(Uri uri) {
        try {
            File destinationFile = new File(getCacheDir(), "menu_img_" + System.currentTimeMillis() + ".jpg");
            InputStream is = getContentResolver().openInputStream(uri);
            if (is == null) return uri.getPath();
            
            FileOutputStream os = new FileOutputStream(destinationFile);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = is.read(buffer)) > 0) {
                os.write(buffer, 0, length);
            }
            os.close();
            is.close();
            return destinationFile.getAbsolutePath();
        } catch (Exception e) {
            Log.e(TAG, "Error processing gallery image", e);
            return uri.getPath();
        }
    }
}
