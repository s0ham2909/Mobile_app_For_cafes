package com.example.cafeorderingapp.utils;

import com.example.cafeorderingapp.models.CartItem;
import com.example.cafeorderingapp.models.MenuItem;

import java.util.ArrayList;
import java.util.List;

public class CartManager {
    private static final List<CartItem> cart = new ArrayList<>();

    public static List<CartItem> getCart() {
        return cart;
    }

    public static void clear() {
        cart.clear();
    }

    public static void addItem(MenuItem item) {
        for (CartItem ci : cart) {
            if (ci.getItem().getName().equals(item.getName())) {
                ci.setQty(ci.getQty() + 1);
                return;
            }
        }
        cart.add(new CartItem(item, 1));
    }

    public static double getTotal() {
        double total = 0;
        for (CartItem ci : cart) total += ci.getLineTotal();
        return total;
    }
}