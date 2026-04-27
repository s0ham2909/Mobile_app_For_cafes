package com.example.cafeorderingapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cafeorderingapp.R;
import com.example.cafeorderingapp.models.Order;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.VH> {

    public interface OnCompleteClick {
        void onComplete(Order order);
    }

    private final List<Order> orders;
    private final boolean showCompleteButton;
    private final OnCompleteClick onCompleteClick;

    public OrderAdapter(List<Order> orders, boolean showCompleteButton, OnCompleteClick onCompleteClick) {
        this.orders = orders;
        this.showCompleteButton = showCompleteButton;
        this.onCompleteClick = onCompleteClick;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_order, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Order o = orders.get(position);

        String time = new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                .format(new Date(o.getTimestamp()));

        h.txtOrderId.setText("Order #" + o.getId());
        h.txtType.setText("Type: " + o.getOrderType());
        h.txtStatus.setText("Status: " + o.getStatus());
        h.txtTotal.setText("Total: ₹ " + String.format("%.0f", o.getTotalPrice()));
        h.txtTime.setText(time);

        if (showCompleteButton && "pending".equalsIgnoreCase(o.getStatus())) {
            h.btnComplete.setVisibility(View.VISIBLE);
            h.btnComplete.setOnClickListener(v -> onCompleteClick.onComplete(o));
        } else {
            h.btnComplete.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView txtOrderId, txtType, txtStatus, txtTotal, txtTime;
        MaterialButton btnComplete;

        VH(@NonNull View itemView) {
            super(itemView);
            txtOrderId = itemView.findViewById(R.id.txtOrderId);
            txtType = itemView.findViewById(R.id.txtOrderType);
            txtStatus = itemView.findViewById(R.id.txtOrderStatus);
            txtTotal = itemView.findViewById(R.id.txtOrderTotal);
            txtTime = itemView.findViewById(R.id.txtOrderTime);
            btnComplete = itemView.findViewById(R.id.btnMarkCompleted);
        }
    }
}