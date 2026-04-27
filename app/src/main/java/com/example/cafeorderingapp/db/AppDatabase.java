package com.example.cafeorderingapp.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.cafeorderingapp.models.MenuItem;

/**
 * The Room Database for the Café Ordering App.
 * Manages the SQLite database and provides access to DAOs.
 */
@Database(entities = {MenuItem.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    // Provide access to the Menu Data Access Object (DAO)
    public abstract MenuDao menuDao();

    /**
     * Singleton pattern to ensure only one instance of the database exists.
     */
    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "cafe_database"
                    )
                    .fallbackToDestructiveMigration() // Wipe and recreate if schema changes
                    .build();
        }
        return instance;
    }
}
