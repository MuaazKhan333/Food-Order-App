package com.example.foodorderapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Locale;

public class FoodItemAdapter extends RecyclerView.Adapter<FoodItemAdapter.ViewHolder> {

    private final Context context;
    private final List<FoodItem> foodList;
    private final String userRole;

    // Constructor now requires userRole
    public FoodItemAdapter(Context context, List<FoodItem> foodList, String userRole) {
        this.context = context;
        this.foodList = foodList;
        this.userRole = userRole;
    }

    // ViewHolder includes new ImageViews for admin controls
    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView nameTextView;
        public TextView descriptionTextView;
        public TextView priceTextView;
        public LinearLayout itemContainer;
        public ImageView deleteIcon;
        public ImageView editIcon;

        public ViewHolder(View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.text_food_name);
            descriptionTextView = itemView.findViewById(R.id.text_food_description);
            priceTextView = itemView.findViewById(R.id.text_food_price);
            itemContainer = itemView.findViewById(R.id.food_item_container);
            deleteIcon = itemView.findViewById(R.id.icon_delete);
            editIcon = itemView.findViewById(R.id.icon_edit);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_food, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FoodItem currentItem = foodList.get(position);

        holder.nameTextView.setText(currentItem.getName());
        holder.descriptionTextView.setText(currentItem.getDescription());
        String priceText = String.format(Locale.getDefault(), "$%.2f", currentItem.getPrice() / 100.0);
        holder.priceTextView.setText(priceText);

        // --- ROLE-BASED VISIBILITY ---
        boolean isAdmin = userRole.equalsIgnoreCase("admin");
        int visibility = isAdmin ? View.VISIBLE : View.GONE;

        holder.deleteIcon.setVisibility(visibility);
        holder.editIcon.setVisibility(visibility);

        if (isAdmin) {
            holder.deleteIcon.setOnClickListener(v -> deleteItem(position));
            holder.editIcon.setOnClickListener(v -> startEditActivity(currentItem));

            // If the item has admin controls, the default click handler (OrderDetailActivity) is disabled
            holder.itemContainer.setOnClickListener(null);

        } else {
            // REGULAR USER: Keep the default click handler for OrderDetailActivity
            holder.itemContainer.setOnClickListener(v -> {
                Intent intent = new Intent(context, OrderDetailActivity.class);
                intent.putExtra("ITEM_NAME", currentItem.getName());
                intent.putExtra("ITEM_PRICE", currentItem.getPrice());
                intent.putExtra("ITEM_DESC", currentItem.getDescription());
                context.startActivity(intent);
            });
        }
    }

    @Override
    public int getItemCount() {
        return foodList.size();
    }

    // Method for refreshing the list (used in MainActivity's onResume)
    public void updateList(List<FoodItem> newList) {
        this.foodList.clear();
        this.foodList.addAll(newList);
        notifyDataSetChanged();
    }

    // --- DELETE LOGIC ---
    private void deleteItem(int position) {
        FoodItem itemToDelete = foodList.get(position);

        if (position >= 4) { // Only allow deletion of dynamic items (index 4 and higher)

            // This is a simple demo deletion: removes it from the list view but not permanently from SharedPreferences.
            // A true permanent solution would require re-indexing all SharedPreferences keys.
            foodList.remove(position);
            notifyItemRemoved(position);

            Toast.makeText(context, itemToDelete.getName() + " deleted from view.", Toast.LENGTH_SHORT).show();

        } else {
            Toast.makeText(context, "Cannot delete static base menu items (index < 4).", Toast.LENGTH_SHORT).show();
        }
    }

    // --- EDIT LOGIC ---
    private void startEditActivity(FoodItem itemToEdit) {
        Intent intent = new Intent(context, NewProductActivity.class);
        intent.putExtra("IS_EDITING", true);
        intent.putExtra("EDIT_ITEM_NAME", itemToEdit.getName());
        intent.putExtra("EDIT_ITEM_PRICE", itemToEdit.getPrice());
        intent.putExtra("EDIT_ITEM_DESC", itemToEdit.getDescription());

        // The index needed for updating SharedPreferences (index 4 in list = item_1 in prefs)
        intent.putExtra("EDIT_ITEM_INDEX", foodList.indexOf(itemToEdit));
        context.startActivity(intent);
    }
}