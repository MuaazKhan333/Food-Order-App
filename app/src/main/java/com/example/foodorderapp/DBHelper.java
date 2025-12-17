package com.example.foodorderapp;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "FoodOrderDB";
    private static final int DATABASE_VERSION = 1;

    // --- ORDERS Table Details (Existing) ---
    public static final String TABLE_ORDERS = "orders";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_FOOD_ITEM_NAME = "foodItemName";
    public static final String COLUMN_QUANTITY = "quantity";
    public static final String COLUMN_CUSTOMER_NAME = "customerName";
    public static final String COLUMN_PHONE = "phone";

    // --- USERS Table Details (New) ---
    public static final String TABLE_USERS = "users";
    public static final String USER_COLUMN_ID = "id";
    public static final String USER_COLUMN_NAME = "name";
    public static final String USER_COLUMN_EMAIL = "email";
    public static final String USER_COLUMN_PASSWORD = "password";
    public static final String USER_COLUMN_ROLE = "role";

    // SQL statement to create the users table
    private static final String CREATE_USERS_TABLE =
            "CREATE TABLE " + TABLE_USERS + "(" +
                    USER_COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    USER_COLUMN_NAME + " TEXT," +
                    USER_COLUMN_EMAIL + " TEXT UNIQUE," +
                    USER_COLUMN_PASSWORD + " TEXT," +
                    USER_COLUMN_ROLE + " TEXT DEFAULT 'user'" +
                    ")";

    // SQL statement to create the orders table (Existing)
    private static final String CREATE_ORDERS_TABLE =
            "CREATE TABLE " + TABLE_ORDERS + "(" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COLUMN_FOOD_ITEM_NAME + " TEXT," +
                    COLUMN_QUANTITY + " INTEGER," +
                    COLUMN_CUSTOMER_NAME + " TEXT," +
                    COLUMN_PHONE + " TEXT" +
                    ")";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create both tables
        db.execSQL(CREATE_ORDERS_TABLE);
        db.execSQL(CREATE_USERS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }
}