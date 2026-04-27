package com.example.cafeorderingapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.cafeorderingapp.R;
import com.example.cafeorderingapp.adapters.AdminMenuAdapter;
import com.example.cafeorderingapp.db.AppDatabase;
import com.example.cafeorderingapp.databinding.ActivityAdminMenuBinding;
import com.example.cafeorderingapp.models.MenuItem;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AdminMenuActivity extends AppCompatActivity {

    private ActivityAdminMenuBinding b;
    private AdminMenuAdapter adapter;
    private AppDatabase db;
    private ExecutorService executor = Executors.newSingleThreadExecutor();
    private List<MenuItem> allItems = new ArrayList<>();
    private String activeCategory = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityAdminMenuBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        db = AppDatabase.getInstance(this);

        // Setup RecyclerView
        adapter = new AdminMenuAdapter(this, new ArrayList<>(), new AdminMenuAdapter.OnItemActionListener() {
            @Override
            public void onEdit(MenuItem item) {
                // Go to AddEdit with item data
                Intent intent = new Intent(AdminMenuActivity.this, AddEditMenuItemActivity.class);
                intent.putExtra("item_id", item.getId());
                intent.putExtra("item_name", item.getName());
                intent.putExtra("item_price", item.getPrice());
                intent.putExtra("item_category", item.getCategory());
                intent.putExtra("item_description", item.getDescription());
                intent.putExtra("item_image", item.getImagePath());
                startActivity(intent);
            }

            @Override
            public void onDelete(MenuItem item) {
                showDeleteConfirmation(item);
            }
        });

        b.recyclerAdminMenu.setLayoutManager(new LinearLayoutManager(this));
        b.recyclerAdminMenu.setAdapter(adapter);

        // Observe DB
        db.menuDao().getAllItems().observe(this, items -> {
            allItems = items;
            filterByCategory(activeCategory);
        });

        // Header buttons
        b.btnBack.setOnClickListener(v -> finish());
        b.btnAddItem.setOnClickListener(v ->
                startActivity(new Intent(this, AddEditMenuItemActivity.class)));

        // Category Filter Pills
        setupCategoryPills();
    }

    private void setupCategoryPills() {
        b.pillAll.setOnClickListener(v -> filterByCategory("All"));
        b.pillHotDrinks.setOnClickListener(v -> filterByCategory("Hot Drinks"));
        b.pillColdDrinks.setOnClickListener(v -> filterByCategory("Cold Drinks"));
        b.pillFood.setOnClickListener(v -> filterByCategory("Food"));
    }

    private void filterByCategory(String category) {
        activeCategory = category;
        updatePillUI(category);

        List<MenuItem> filtered = new ArrayList<>();
        if (category.equals("All")) {
            filtered = allItems;
        } else {
            for (MenuItem item : allItems) {
                if (item.getCategory().equals(category)) {
                    filtered.add(item);
                }
            }
        }

        // Show/hide empty state
        if (filtered.isEmpty()) {
            b.recyclerAdminMenu.setVisibility(View.GONE);
            b.layoutEmpty.setVisibility(View.VISIBLE);
        } else {
            b.recyclerAdminMenu.setVisibility(View.VISIBLE);
            b.layoutEmpty.setVisibility(View.GONE);
        }

        adapter.updateList(filtered);
    }

    private void updatePillUI(String activeCategory) {
        // Reset all pills
        setPillInactive(b.pillAll);
        setPillInactive(b.pillHotDrinks);
        setPillInactive(b.pillColdDrinks);
        setPillInactive(b.pillFood);

        // Set active
        switch (activeCategory) {
            case "All": setPillActive(b.pillAll); break;
            case "Hot Drinks": setPillActive(b.pillHotDrinks); break;
            case "Cold Drinks": setPillActive(b.pillColdDrinks); break;
            case "Food": setPillActive(b.pillFood); break;
        }
    }

    private void setPillActive(TextView pill) {
        pill.setBackgroundResource(R.drawable.bg_pill_active);
        pill.setTextColor(getColor(R.color.blue_600));
    }

    private void setPillInactive(TextView pill) {
        pill.setBackgroundResource(R.drawable.bg_pill_inactive);
        pill.setTextColor(getColor(R.color.gray_500));
    }

    private void showDeleteConfirmation(MenuItem item) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Item")
                .setMessage("Are you sure you want to delete \"" + item.getName() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    executor.execute(() -> {
                        db.menuDao().deleteItem(item);
                        runOnUiThread(() ->
                                Toast.makeText(this, item.getName() + " deleted", Toast.LENGTH_SHORT).show()
                        );
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
