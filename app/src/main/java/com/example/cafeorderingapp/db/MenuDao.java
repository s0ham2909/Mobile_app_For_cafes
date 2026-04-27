package com.example.cafeorderingapp.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.cafeorderingapp.models.MenuItem;

import java.util.List;

/**
 * Data Access Object (DAO) for Menu items.
 * Provides methods for CRUD operations in the Room database.
 */
@Dao
public interface MenuDao {

    // CREATE: Inserts a new menu item
    @Insert
    long insertItem(MenuItem item);

    // READ ALL: Returns all items sorted by category and name
    @Query("SELECT * FROM menu_items ORDER BY category, name")
    LiveData<List<MenuItem>> getAllItems();

    // READ BY CATEGORY: Returns items filtered by category
    @Query("SELECT * FROM menu_items WHERE category = :category ORDER BY name")
    LiveData<List<MenuItem>> getItemsByCategory(String category);

    // UPDATE: Updates an existing menu item
    @Update
    void updateItem(MenuItem item);

    // DELETE: Removes a specific menu item
    @Delete
    void deleteItem(MenuItem item);

    // DELETE BY ID: Removes an item using its unique ID
    @Query("DELETE FROM menu_items WHERE id = :id")
    void deleteById(int id);
}
