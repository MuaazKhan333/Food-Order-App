package com.example.foodorderapp;

import androidx.appcompat.app.AppCompatActivity;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

public class OrderDetailActivity extends AppCompatActivity {

    private TextView foodNameText, foodDescText, foodPriceText, quantityText;
    private Button addButton, subtractButton, orderButton;
    private EditText customerNameEdit, customerPhoneEdit;

    private int currentQuantity = 1;
    private String selectedItemName;
    private int selectedItemPrice; // Price in cents

    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        dbHelper = new DBHelper(this);

        // Initialize Views
        foodNameText = findViewById(R.id.detail_food_name);
        foodDescText = findViewById(R.id.detail_food_desc);
        foodPriceText = findViewById(R.id.detail_food_price);
        quantityText = findViewById(R.id.text_quantity);
        addButton = findViewById(R.id.btn_add);
        subtractButton = findViewById(R.id.btn_subtract);
        orderButton = findViewById(R.id.btn_order_now);
        customerNameEdit = findViewById(R.id.edit_customer_name);
        customerPhoneEdit = findViewById(R.id.edit_customer_phone);

        // 1. Get data passed from MainActivity
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            selectedItemName = extras.getString("ITEM_NAME");
            selectedItemPrice = extras.getInt("ITEM_PRICE");
            String itemDesc = extras.getString("ITEM_DESC");

            foodNameText.setText(selectedItemName);
            foodDescText.setText(itemDesc);
            String priceText = String.format(Locale.getDefault(), "Price: $%.2f", selectedItemPrice / 100.0);
            foodPriceText.setText(priceText);
        }

        // 2. Quantity Logic
        addButton.setOnClickListener(v -> {
            currentQuantity++;
            quantityText.setText(String.valueOf(currentQuantity));
        });

        subtractButton.setOnClickListener(v -> {
            if (currentQuantity > 1) {
                currentQuantity--;
                quantityText.setText(String.valueOf(currentQuantity));
            }
        });

        // 3. Order Submission Logic (Data Persistence)
        orderButton.setOnClickListener(v -> submitOrder());
    }

    private void submitOrder() {
        String name = customerNameEdit.getText().toString().trim();
        String phone = customerPhoneEdit.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty() || currentQuantity < 1) {
            Toast.makeText(this, "Please enter your details and select a quantity.", Toast.LENGTH_LONG).show();
            return;
        }

        // Write to the database
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DBHelper.COLUMN_FOOD_ITEM_NAME, selectedItemName);
        values.put(DBHelper.COLUMN_QUANTITY, currentQuantity);
        values.put(DBHelper.COLUMN_CUSTOMER_NAME, name);
        values.put(DBHelper.COLUMN_PHONE, phone);

        long newRowId = db.insert(DBHelper.TABLE_ORDERS, null, values);

        if (newRowId != -1) {
            Toast.makeText(this, "Order Submitted Successfully!", Toast.LENGTH_LONG).show();
            // Clear inputs and finish activity
            finish();
        } else {
            Toast.makeText(this, "Order Failed to Submit.", Toast.LENGTH_LONG).show();
        }
    }
}