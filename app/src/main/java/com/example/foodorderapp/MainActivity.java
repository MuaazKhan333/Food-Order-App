package com.example.foodorderapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FoodItemAdapter adapter;
    private List<FoodItem> foodList;
    private String currentUserRole = "user";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!checkLoginStatus()) {
            return;
        }

        setContentView(R.layout.activity_main);

        // Setup RecyclerView (Only needs to be done once)
        recyclerView = findViewById(R.id.recycler_view_food_menu);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Load data and attach/update adapter every time the screen is visible
        foodList = getSampleFoodItems();

        if (adapter == null) {
            // First run: Create the adapter, passing the current role
            adapter = new FoodItemAdapter(this, foodList, currentUserRole);
            recyclerView.setAdapter(adapter);
        } else {
            // Subsequent runs: Update the existing list
            adapter.updateList(foodList);
        }
        // Force menu to redraw to update role-based visibility
        invalidateOptionsMenu();
    }

    private boolean checkLoginStatus() {
        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean(LoginActivity.IS_LOGGED_IN, false);
        currentUserRole = prefs.getString(LoginActivity.USER_ROLE, "user");

        if (!isLoggedIn) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return false;
        }
        return true;
    }

    private List<FoodItem> getSampleFoodItems() {
        List<FoodItem> items = new ArrayList<>();

        // Base Menu (Static items)
        items.add(new FoodItem("Cheeseburger Deluxe", 1299, "Our classic beef patty..."));
        items.add(new FoodItem("Vegan Falafel Wrap", 950, "Fresh falafel, hummus..."));
        items.add(new FoodItem("Spicy Pepperoni Pizza", 1899, "Large pizza..."));
        items.add(new FoodItem("Chocolate Milkshake", 450, "Rich, creamy chocolate milkshake."));

        // Load dynamically added products from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("NewProductsPrefs", Context.MODE_PRIVATE);
        int itemCount = prefs.getInt("itemCount", 0);

        for (int i = 1; i <= itemCount; i++) {
            String name = prefs.getString("item_" + i + "_name", null);
            int price = prefs.getInt("item_" + i + "_price", 0);
            String desc = prefs.getString("item_" + i + "_desc", null);

            if (name != null && price > 0) {
                items.add(new FoodItem(name, price, desc));
            }
        }
        return items;
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);

        // Role-based visibility for "Add New Product"
        MenuItem addProductItem = menu.findItem(R.id.action_add_product);
        if (addProductItem != null) {
            boolean isAdmin = currentUserRole.equalsIgnoreCase("admin");
            addProductItem.setVisible(isAdmin);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_my_orders) {
            Intent intent = new Intent(MainActivity.this, MyOrdersActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_add_product) {
            Intent intent = new Intent(MainActivity.this, NewProductActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_logout) {
            logoutUser();
            return true;
        } else if (id == R.id.action_settings) {
            Toast.makeText(this, "Settings clicked (Not implemented)", Toast.LENGTH_SHORT).show();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void logoutUser() {
        SharedPreferences.Editor editor = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE).edit();
        editor.clear();
        editor.apply();

        Toast.makeText(this, "Logged out successfully.", Toast.LENGTH_SHORT).show();

        startActivity(new Intent(MainActivity.this, LoginActivity.class));
        finish();
    }
}