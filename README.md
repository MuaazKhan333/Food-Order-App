# 🍔 FoodOrderApp - Android Management System

A robust Android application for food ordering and menu management. This project features a dual-interface system with **Admin** and **User** roles, utilizing **SQLite** for authentication and **SharedPreferences** for dynamic content management.

## 🚀 Features

### 🔑 Authentication & Security
* **User Registration:** Allows users to sign up as either an 'Admin' or a 'User'.
* **Secure Login:** Validates credentials against a local SQLite database.
* **Persistent Sessions:** Remembers login status and user roles across app restarts.
* **Role-Based Access (RBAC):** Restricts menu management tools to Admin accounts only.

### 🍱 Menu Management (Admin Only)
* **Add New Items:** Create new food products with custom names, prices, and descriptions.
* **Edit Items:** Modify existing dynamic menu items in real-time.
* **Delete Items:** Remove items from the current menu view.
* **Auto-Refresh:** The menu automatically updates when returning from the management screen.

### 🛒 Customer Experience
* **Dynamic Menu:** Browse a list of base items and newly added custom items.
* **Detail View:** View specific item information before placing orders.
* **Clean UI:** Responsive design using `RecyclerView`, `CardView`, and modern Material Design principles.

## 🛠️ Technical Stack
* **Language:** Java
* **Database:** SQLite (User Data)
* **Storage:** SharedPreferences (Dynamic Products)
* **Architecture:** MVC (Model-View-Controller)
* **UI Components:** RecyclerView, OptionsMenu, Intent-based navigation.



## 📂 Project Structure
```text
app/src/main/java/com/example/foodorderapp/
├── MainActivity.java        # Core logic & role-based menu visibility
├── LoginActivity.java       # User authentication & session handling
├── RegisterActivity.java    # Account creation & SQLite insertion
├── NewProductActivity.java  # Admin tools for creating/editing items
├── FoodItemAdapter.java     # RecyclerView logic & admin icon control
├── DBHelper.java           # SQLite database helper for users table
└── FoodItem.java           # Data model for food objects
