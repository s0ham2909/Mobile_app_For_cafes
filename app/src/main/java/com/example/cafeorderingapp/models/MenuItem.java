package com.example.cafeorderingapp.models;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * Entity class representing a menu item in the Room database.
 */
@Entity(tableName = "menu_items")
public class MenuItem {

    @PrimaryKey(autoGenerate = true)
    private int id; // Unique ID for each menu item

    private String name; // Name of the item (e.g., "Cappuccino")
    private double price; // Price of the item
    private String category; // Category (e.g., "Hot Drinks", "Food")
    private String description; // Short description of the item
    private String imagePath; // Local path to the item's image
    private int imageResId; // Resource ID for pre-seeded items
    private boolean isAvailable; // Availability status

    /**
     * Constructor for creating a new MenuItem.
     */
    public MenuItem(String name, double price, String category,
                    String description, String imagePath, boolean isAvailable) {
        this.name = name;
        this.price = price;
        this.category = category;
        this.description = description;
        this.imagePath = imagePath;
        this.isAvailable = isAvailable;
    }

    /**
     * Constructor for pre-seeded items with resource IDs.
     */
    @Ignore
    public MenuItem(String name, double price, int imageResId, String category) {
        this.name = name;
        this.price = price;
        this.imageResId = imageResId;
        this.category = category;
        this.isAvailable = true;
        this.description = "";
        this.imagePath = "";
    }

    // Getters and Setters required by Room
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public int getImageResId() { return imageResId; }
    public void setImageResId(int imageResId) { this.imageResId = imageResId; }

    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }
}
