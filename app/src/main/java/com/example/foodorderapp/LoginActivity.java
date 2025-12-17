package com.example.foodorderapp;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class LoginActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private EditText emailEdit, passwordEdit;
    private Spinner roleSpinner;
    private Button loginButton;
    private TextView gotoRegisterText;

    public static final String PREFS_NAME = "LoginPrefs";
    public static final String IS_LOGGED_IN = "isLoggedIn";
    public static final String USER_ROLE = "userRole";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        dbHelper = new DBHelper(this);

        // Check if user is already logged in
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        if (prefs.getBoolean(IS_LOGGED_IN, false)) {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        emailEdit = findViewById(R.id.edit_login_email);
        passwordEdit = findViewById(R.id.edit_login_password);
        roleSpinner = findViewById(R.id.spinner_login_role);
        loginButton = findViewById(R.id.btn_login);
        gotoRegisterText = findViewById(R.id.text_goto_register);

        // Setup Spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.roles_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roleSpinner.setAdapter(adapter);

        loginButton.setOnClickListener(v -> attemptLogin());

        gotoRegisterText.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            finish();
        });
    }

    private void attemptLogin() {
        String email = emailEdit.getText().toString().trim();
        String password = passwordEdit.getText().toString().trim();
        String selectedRole = roleSpinner.getSelectedItem().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password.", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String selection = DBHelper.USER_COLUMN_EMAIL + " = ? AND " +
                DBHelper.USER_COLUMN_PASSWORD + " = ? AND " +
                DBHelper.USER_COLUMN_ROLE + " = ?";
        String[] selectionArgs = { email, password, selectedRole };

        try (Cursor cursor = db.query(DBHelper.TABLE_USERS, null, selection, selectionArgs, null, null, null)) {
            if (cursor.moveToFirst()) {
                Toast.makeText(this, "Login Successful as " + selectedRole, Toast.LENGTH_LONG).show();

                // Save login status and role in SharedPreferences
                SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
                editor.putBoolean(IS_LOGGED_IN, true);
                editor.putString(USER_ROLE, selectedRole);
                editor.apply();

                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Invalid credentials or incorrect role selected.", Toast.LENGTH_LONG).show();
            }
        }
    }
}