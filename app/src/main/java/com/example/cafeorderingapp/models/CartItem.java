package com.example.cafeorderingapp.models;

public class CartItem {
    private MenuItem item;
    private int qty;

    public CartItem(MenuItem item, int qty) {
        this.item = item;
        this.qty = qty;
    }

    public MenuItem getItem() { return item; }
    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    public double getLineTotal() {
        return item.getPrice() * qty;
    }
}