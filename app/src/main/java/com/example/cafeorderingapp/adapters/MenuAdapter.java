package com.example.cafeorderingapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.cafeorderingapp.R;
import com.example.cafeorderingapp.models.MenuItem;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.VH> {

    public interface OnAddClick {
        void onAdd(MenuItem item);
    }

    private List<MenuItem> items;
    private final OnAddClick onAddClick;

    public MenuAdapter(List<MenuItem> items, OnAddClick onAddClick) {
        this.items = items;
        this.onAddClick = onAddClick;
    }

    public void updateList(List<MenuItem> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_menu_item, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        MenuItem item = items.get(position);
        h.txtName.setText(item.getName());
        h.txtPrice.setText("₹ " + String.format("%.0f", item.getPrice()));
        
        // Handle both local storage paths (for admin added items) and resource IDs (for pre-seeded items)
        if (item.getImagePath() != null && !item.getImagePath().isEmpty()) {
            Glide.with(h.itemView.getContext())
                    .load(item.getImagePath())
                    .placeholder(R.drawable.bg_image_placeholder)
                    .into(h.img);
        } else if (item.getImageResId() != 0) {
            h.img.setImageResource(item.getImageResId());
        } else {
            h.img.setImageResource(R.drawable.bg_image_placeholder);
        }

        h.btnAdd.setOnClickListener(view -> onAddClick.onAdd(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView img;
        TextView txtName, txtPrice;
        MaterialButton btnAdd;

        VH(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgItem);
            txtName = itemView.findViewById(R.id.txtItemName);
            txtPrice = itemView.findViewById(R.id.txtItemPrice);
            btnAdd = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}
