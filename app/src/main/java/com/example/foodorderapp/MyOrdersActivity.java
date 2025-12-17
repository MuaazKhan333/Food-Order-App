package com.example.foodorderapp;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class MyOrdersActivity extends AppCompatActivity implements OrderAdapter.OnOrderActionListener {

    private RecyclerView recyclerView;
    private OrderAdapter adapter;
    private List<OrderModel> orderList;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_orders);

        dbHelper = new DBHelper(this);
        recyclerView = findViewById(R.id.recycler_view_orders);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize the list and adapter
        orderList = new ArrayList<>();
        adapter = new OrderAdapter(this, orderList, this);
        recyclerView.setAdapter(adapter);

        // Load the initial data
        loadOrders();
    }

    // --- Database Read (Load) Operation ---
    private void loadOrders() {
        orderList.clear(); // Clear existing list

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String[] projection = {
                DBHelper.COLUMN_ID,
                DBHelper.COLUMN_FOOD_ITEM_NAME,
                DBHelper.COLUMN_QUANTITY,
                DBHelper.COLUMN_CUSTOMER_NAME,
                DBHelper.COLUMN_PHONE
        };

        try (Cursor cursor = db.query(
                DBHelper.TABLE_ORDERS,
                projection,
                null, null, null, null, null
        )) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_FOOD_ITEM_NAME));
                int quantity = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_QUANTITY));
                String customerName = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_CUSTOMER_NAME));
                String phone = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_PHONE));

                orderList.add(new OrderModel(id, name, quantity, customerName, phone));
            }
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading orders: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }

        adapter.notifyDataSetChanged();
        if (orderList.isEmpty()) {
            Toast.makeText(this, "No orders found.", Toast.LENGTH_LONG).show();
        }
    }

    // --- Database Delete Operation (From Adapter Interface) ---
    @Override
    public void onDeleteClick(OrderModel order) {
        // Confirmation dialog is good practice
        new AlertDialog.Builder(this)
                .setTitle("Delete Order")
                .setMessage("Are you sure you want to delete the order for " + order.getFoodItemName() + "?")
                .setPositiveButton("Yes", (dialog, which) -> deleteOrder(order))
                .setNegativeButton("No", null)
                .show();
    }

    private void deleteOrder(OrderModel order) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String selection = DBHelper.COLUMN_ID + " = ?";
        String[] selectionArgs = { String.valueOf(order.getId()) };

        int deletedRows = db.delete(DBHelper.TABLE_ORDERS, selection, selectionArgs);

        if (deletedRows > 0) {
            Toast.makeText(this, "Order deleted successfully.", Toast.LENGTH_SHORT).show();
            // Reload the data to update the RecyclerView
            loadOrders();
        } else {
            Toast.makeText(this, "Failed to delete order.", Toast.LENGTH_SHORT).show();
        }
    }

    // --- Database Update Operation (From Adapter Interface) ---
    @Override
    public void onEditClick(OrderModel order) {
        showEditDialog(order);
    }

    private void showEditDialog(OrderModel order) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_edit_order, null);
        builder.setView(dialogView);

        // Get views from the custom dialog layout
        TextView itemName = dialogView.findViewById(R.id.dialog_item_name);
        EditText editName = dialogView.findViewById(R.id.dialog_edit_name);
        EditText editPhone = dialogView.findViewById(R.id.dialog_edit_phone);
        EditText editQuantity = dialogView.findViewById(R.id.dialog_edit_quantity);
        Button saveButton = dialogView.findViewById(R.id.dialog_btn_save);

        itemName.setText(order.getFoodItemName());
        editName.setText(order.getCustomerName());
        editPhone.setText(order.getPhone());
        editQuantity.setText(String.valueOf(order.getQuantity()));

        AlertDialog dialog = builder.create();

        saveButton.setOnClickListener(v -> {
            String newName = editName.getText().toString().trim();
            String newPhone = editPhone.getText().toString().trim();
            int newQuantity;

            try {
                newQuantity = Integer.parseInt(editQuantity.getText().toString().trim());
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid quantity.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (newName.isEmpty() || newPhone.isEmpty() || newQuantity < 1) {
                Toast.makeText(this, "All fields are required and quantity must be at least 1.", Toast.LENGTH_LONG).show();
                return;
            }

            updateOrderInDB(order.getId(), newName, newPhone, newQuantity);
            dialog.dismiss();
        });

        dialog.show();
    }

    private void updateOrderInDB(int orderId, String newName, String newPhone, int newQuantity) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DBHelper.COLUMN_CUSTOMER_NAME, newName);
        values.put(DBHelper.COLUMN_PHONE, newPhone);
        values.put(DBHelper.COLUMN_QUANTITY, newQuantity);

        String selection = DBHelper.COLUMN_ID + " = ?";
        String[] selectionArgs = { String.valueOf(orderId) };

        int count = db.update(
                DBHelper.TABLE_ORDERS,
                values,
                selection,
                selectionArgs);

        if (count > 0) {
            Toast.makeText(this, "Order updated successfully.", Toast.LENGTH_SHORT).show();
            loadOrders(); // Reload to show updated data
        } else {
            Toast.makeText(this, "Failed to update order.", Toast.LENGTH_SHORT).show();
        }
    }
}