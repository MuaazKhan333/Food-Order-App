package com.example.foodorderapp;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class NewProductActivity extends AppCompatActivity {

    private EditText productNameEdit, productPriceEdit, productDescriptionEdit;
    private Button saveButton;

    private boolean isEditing = false;
    private int editItemIndex = -1;

    private static final String PREFS_NAME = "NewProductsPrefs";
    private static final String ITEM_COUNT_KEY = "itemCount";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_product);

        productNameEdit = findViewById(R.id.edit_product_name);
        productPriceEdit = findViewById(R.id.edit_product_price);
        productDescriptionEdit = findViewById(R.id.edit_product_description);
        saveButton = findViewById(R.id.btn_save_product);

        // Check for edit intent data
        Intent intent = getIntent();
        if (intent.getBooleanExtra("IS_EDITING", false)) {
            isEditing = true;
            editItemIndex = intent.getIntExtra("EDIT_ITEM_INDEX", -1);

            // Populate fields with existing data
            productNameEdit.setText(intent.getStringExtra("EDIT_ITEM_NAME"));
            productPriceEdit.setText(String.valueOf(intent.getIntExtra("EDIT_ITEM_PRICE", 0)));
            productDescriptionEdit.setText(intent.getStringExtra("EDIT_ITEM_DESC"));

            // Update UI for editing
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Edit Menu Item");
            }
            saveButton.setText("SAVE CHANGES");
        } else {
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Add New Menu Item");
            }
            saveButton.setText("SAVE NEW PRODUCT");
        }

        saveButton.setOnClickListener(v -> saveProduct());
    }

    private void saveProduct() {
        String name = productNameEdit.getText().toString().trim();
        String priceString = productPriceEdit.getText().toString().trim();
        String description = productDescriptionEdit.getText().toString().trim();

        if (name.isEmpty() || priceString.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields.", Toast.LENGTH_LONG).show();
            return;
        }

        try {
            int price = Integer.parseInt(priceString);
            if (price <= 0) {
                Toast.makeText(this, "Price must be greater than zero.", Toast.LENGTH_LONG).show();
                return;
            }

            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();

            String msg;

            if (isEditing && editItemIndex != -1) {
                // --- EDITING LOGIC ---
                // Static items are 0, 1, 2, 3. Dynamic items start at index 4 (which maps to item_1 in prefs).
                int itemKeyIndex = editItemIndex - 3;

                editor.putString("item_" + itemKeyIndex + "_name", name);
                editor.putInt("item_" + itemKeyIndex + "_price", price);
                editor.putString("item_" + itemKeyIndex + "_desc", description);
                msg = name + " changes saved!";

            } else {
                // --- CREATING LOGIC ---
                int itemCount = prefs.getInt(ITEM_COUNT_KEY, 0) + 1;
                editor.putInt(ITEM_COUNT_KEY, itemCount);

                editor.putString("item_" + itemCount + "_name", name);
                editor.putInt("item_" + itemCount + "_price", price);
                editor.putString("item_" + itemCount + "_desc", description);
                msg = name + " added successfully!";
            }

            editor.apply();
            Toast.makeText(this, msg, Toast.LENGTH_LONG).show();

            finish();

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid price format. Use numbers only.", Toast.LENGTH_LONG).show();
        }
    }
}