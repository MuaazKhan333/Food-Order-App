package com.example.foodorderapp;


import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    private final Context context;
    private final List<OrderModel> orderList;
    private final OnOrderActionListener listener;

    // Interface to communicate actions back to the Activity
    public interface OnOrderActionListener {
        void onDeleteClick(OrderModel order);
        void onEditClick(OrderModel order);
    }

    public OrderAdapter(Context context, List<OrderModel> orderList, OnOrderActionListener listener) {
        this.context = context;
        this.orderList = orderList;
        this.listener = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView itemNameTextView;
        public TextView customerDetailsTextView;
        public Button editButton;
        public Button deleteButton;

        public ViewHolder(View itemView) {
            super(itemView);
            itemNameTextView = itemView.findViewById(R.id.order_item_name);
            customerDetailsTextView = itemView.findViewById(R.id.order_customer_details);
            editButton = itemView.findViewById(R.id.btn_edit_order);
            deleteButton = itemView.findViewById(R.id.btn_delete_order);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OrderModel currentOrder = orderList.get(position);

        String itemDetails = String.format("%s (x%d)", currentOrder.getFoodItemName(), currentOrder.getQuantity());
        holder.itemNameTextView.setText(itemDetails);

        String customerDetails = String.format("Customer: %s | Phone: %s", currentOrder.getCustomerName(), currentOrder.getPhone());
        holder.customerDetailsTextView.setText(customerDetails);

        // Set up click listeners for the buttons
        holder.deleteButton.setOnClickListener(v -> listener.onDeleteClick(currentOrder));
        holder.editButton.setOnClickListener(v -> listener.onEditClick(currentOrder));
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }
}
