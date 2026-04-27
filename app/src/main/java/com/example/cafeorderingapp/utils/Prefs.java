package com.example.cafeorderingapp.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {
    private static final String PREFS = "cafe_prefs";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_DARK = "dark_mode";
    private static final String KEY_EMAIL = "user_email";
    private static final String KEY_PHOTO_URL = "user_photo";
    private static final String KEY_IS_GOOGLE = "is_google_user";

    public static void setUsername(Context ctx, String username) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_USERNAME, username).apply();
    }

    public static String getUsername(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getString(KEY_USERNAME, null);
    }

    public static void setDarkMode(Context ctx, boolean enabled) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().putBoolean(KEY_DARK, enabled).apply();
    }

    public static boolean isDarkMode(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getBoolean(KEY_DARK, false);
    }

    // Google Sign-In data
    public static void setGoogleUser(Context ctx, String name, String email, String photoUrl) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit()
                .putString(KEY_USERNAME, name)
                .putString(KEY_EMAIL, email)
                .putString(KEY_PHOTO_URL, photoUrl)
                .putBoolean(KEY_IS_GOOGLE, true)
                .apply();
    }

    public static String getUserEmail(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getString(KEY_EMAIL, null);
    }

    public static String getUserPhoto(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getString(KEY_PHOTO_URL, null);
    }

    public static boolean isGoogleUser(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getBoolean(KEY_IS_GOOGLE, false);
    }

    public static void clearUser(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit()
                .remove(KEY_USERNAME)
                .remove(KEY_EMAIL)
                .remove(KEY_PHOTO_URL)
                .remove(KEY_IS_GOOGLE)
                .apply();
    }
}