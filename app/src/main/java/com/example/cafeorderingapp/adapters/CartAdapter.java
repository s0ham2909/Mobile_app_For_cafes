package com.example.cafeorderingapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cafeorderingapp.R;
import com.example.cafeorderingapp.models.CartItem;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.VH> {

    public interface OnQtyChange {
        void onChanged();
    }

    private final List<CartItem> cart;
    private final OnQtyChange onQtyChange;

    public CartAdapter(List<CartItem> cart, OnQtyChange onQtyChange) {
        this.cart = cart;
        this.onQtyChange = onQtyChange;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_cart_item, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        CartItem ci = cart.get(position);
        h.txtName.setText(ci.getItem().getName());
        h.txtPrice.setText("₹ " + String.format("%.0f", ci.getItem().getPrice()));
        h.txtQty.setText(String.valueOf(ci.getQty()));
        h.img.setImageResource(ci.getItem().getImageResId());

        h.btnMinus.setOnClickListener(v -> {
            int q = ci.getQty();
            if (q > 1) {
                ci.setQty(q - 1);
            } else {
                cart.remove(position);
            }
            notifyDataSetChanged();
            onQtyChange.onChanged();
        });

        h.btnPlus.setOnClickListener(v -> {
            ci.setQty(ci.getQty() + 1);
            notifyItemChanged(position);
            onQtyChange.onChanged();
        });
    }

    @Override
    public int getItemCount() {
        return cart.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView img;
        TextView txtName, txtPrice, txtQty;
        MaterialButton btnMinus, btnPlus;

        VH(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgCartItem);
            txtName = itemView.findViewById(R.id.txtCartName);
            txtPrice = itemView.findViewById(R.id.txtCartPrice);
            txtQty = itemView.findViewById(R.id.txtQty);
            btnMinus = itemView.findViewById(R.id.btnMinus);
            btnPlus = itemView.findViewById(R.id.btnPlus);
        }
    }
}