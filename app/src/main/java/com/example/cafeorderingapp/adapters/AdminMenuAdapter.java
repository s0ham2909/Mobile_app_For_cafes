package com.example.cafeorderingapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.cafeorderingapp.R;
import com.example.cafeorderingapp.databinding.ItemAdminMenuBinding;
import com.example.cafeorderingapp.models.MenuItem;

import java.util.List;

/**
 * Adapter for the Admin Menu list.
 * Displays menu items with Edit and Delete actions.
 */
public class AdminMenuAdapter extends RecyclerView.Adapter<AdminMenuAdapter.ViewHolder> {

    private final Context context;
    private List<MenuItem> items;
    private final OnItemActionListener listener;

    public interface OnItemActionListener {
        void onEdit(MenuItem item);
        void onDelete(MenuItem item);
    }

    public AdminMenuAdapter(Context context, List<MenuItem> items, OnItemActionListener listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAdminMenuBinding binding = ItemAdminMenuBinding.inflate(LayoutInflater.from(context), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MenuItem item = items.get(position);
        holder.bind(item, listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void updateList(List<MenuItem> newList) {
        this.items = newList;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemAdminMenuBinding b;

        public ViewHolder(ItemAdminMenuBinding binding) {
            super(binding.getRoot());
            this.b = binding;
        }

        public void bind(MenuItem item, OnItemActionListener listener) {
            b.txtItemName.setText(item.getName());
            b.txtItemCategory.setText(item.getCategory());
            b.txtItemPrice.setText("₹ " + String.format("%.0f", item.getPrice()));

            // Handle both local storage paths and resource IDs
            if (item.getImagePath() != null && !item.getImagePath().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(item.getImagePath())
                        .placeholder(R.drawable.bg_image_placeholder)
                        .into(b.imgItem);
            } else if (item.getImageResId() != 0) {
                b.imgItem.setImageResource(item.getImageResId());
            } else {
                b.imgItem.setImageResource(R.drawable.bg_image_placeholder);
            }

            b.btnEdit.setOnClickListener(v -> listener.onEdit(item));
            b.btnDelete.setOnClickListener(v -> listener.onDelete(item));
        }
    }
}
