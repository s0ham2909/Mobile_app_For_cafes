package com.example.cafeorderingapp.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.cafeorderingapp.models.Order;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class CafeDbHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "cafe_app.db";
    public static final int DB_VERSION = 2; // Incremented version to add users table

    public static final String TABLE_ORDERS = "orders";
    public static final String TABLE_USERS = "users";

    public CafeDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createOrders =
                "CREATE TABLE " + TABLE_ORDERS + " (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "items TEXT NOT NULL, " +               // JSON string
                        "total_price REAL NOT NULL, " +
                        "order_type TEXT NOT NULL, " +          // dine-in / pickup
                        "status TEXT NOT NULL, " +              // pending / completed
                        "timestamp INTEGER NOT NULL" +          // millis
                        ")";
        db.execSQL(createOrders);

        String createUsers =
                "CREATE TABLE " + TABLE_USERS + " (" +
                        "username TEXT PRIMARY KEY, " +
                        "password TEXT NOT NULL" +
                        ")";
        db.execSQL(createUsers);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            String createUsers =
                    "CREATE TABLE " + TABLE_USERS + " (" +
                            "username TEXT PRIMARY KEY, " +
                            "password TEXT NOT NULL" +
                            ")";
            db.execSQL(createUsers);
        }
    }

    // --- User Methods ---

    public boolean registerUser(String username, String password) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", username);
        values.put("password", password);
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE username = ? AND password = ?", new String[]{username, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public boolean userExists(String username) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE username = ?", new String[]{username});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // --- Order Methods ---

    public long insertOrder(Order order) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("items", order.getItemsJson());
        values.put("total_price", order.getTotalPrice());
        values.put("order_type", order.getOrderType());
        values.put("status", order.getStatus());
        values.put("timestamp", order.getTimestamp());
        return db.insert(TABLE_ORDERS, null, values);
    }

    public List<Order> getAllOrdersNewestFirst() {
        SQLiteDatabase db = getReadableDatabase();
        List<Order> orders = new ArrayList<>();

        Cursor cursor = db.rawQuery(
                "SELECT id, items, total_price, order_type, status, timestamp FROM " + TABLE_ORDERS +
                        " ORDER BY timestamp DESC",
                null
        );

        try {
            while (cursor.moveToNext()) {
                Order o = new Order();
                o.setId(cursor.getLong(0));
                o.setItemsJson(cursor.getString(1));
                o.setTotalPrice(cursor.getDouble(2));
                o.setOrderType(cursor.getString(3));
                o.setStatus(cursor.getString(4));
                o.setTimestamp(cursor.getLong(5));
                orders.add(o);
            }
        } finally {
            cursor.close();
        }

        return orders;
    }

    public List<Order> getOrdersByStatus(String status) {
        SQLiteDatabase db = getReadableDatabase();
        List<Order> orders = new ArrayList<>();

        Cursor cursor = db.rawQuery(
                "SELECT id, items, total_price, order_type, status, timestamp FROM " + TABLE_ORDERS +
                        " WHERE status = ? ORDER BY timestamp DESC",
                new String[]{status}
        );

        try {
            while (cursor.moveToNext()) {
                Order o = new Order();
                o.setId(cursor.getLong(0));
                o.setItemsJson(cursor.getString(1));
                o.setTotalPrice(cursor.getDouble(2));
                o.setOrderType(cursor.getString(3));
                o.setStatus(cursor.getString(4));
                o.setTimestamp(cursor.getLong(5));
                orders.add(o);
            }
        } finally {
            cursor.close();
        }

        return orders;
    }

    public int updateOrderStatus(long orderId, String newStatus) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("status", newStatus);
        return db.update(TABLE_ORDERS, values, "id = ?", new String[]{String.valueOf(orderId)});
    }

    public void deleteAllOrders() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_ORDERS, null, null);
    }
}