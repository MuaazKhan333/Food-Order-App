package com.example.foodorderapp;

import androidx.appcompat.app.AppCompatActivity;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class RegisterActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private EditText nameEdit, emailEdit, passwordEdit;
    private Spinner roleSpinner;
    private Button registerButton;
    private TextView gotoLoginText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new DBHelper(this);

        nameEdit = findViewById(R.id.edit_reg_name);
        emailEdit = findViewById(R.id.edit_reg_email);
        passwordEdit = findViewById(R.id.edit_reg_password);
        roleSpinner = findViewById(R.id.spinner_role);
        registerButton = findViewById(R.id.btn_register);
        gotoLoginText = findViewById(R.id.text_goto_login);

        // Setup Spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.roles_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roleSpinner.setAdapter(adapter);

        registerButton.setOnClickListener(v -> registerUser());

        // Navigation to Login
        gotoLoginText.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void registerUser() {
        String name = nameEdit.getText().toString().trim();
        String email = emailEdit.getText().toString().trim();
        String password = passwordEdit.getText().toString().trim();
        String role = roleSpinner.getSelectedItem().toString();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DBHelper.USER_COLUMN_NAME, name);
        values.put(DBHelper.USER_COLUMN_EMAIL, email);
        values.put(DBHelper.USER_COLUMN_PASSWORD, password);
        values.put(DBHelper.USER_COLUMN_ROLE, role);

        long newRowId = db.insert(DBHelper.TABLE_USERS, null, values);

        if (newRowId != -1) {
            Toast.makeText(this, "Registration Successful! Role: " + role, Toast.LENGTH_LONG).show();
            // Go to Login page after successful registration
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        } else {
            Toast.makeText(this, "Registration Failed. Email may already exist.", Toast.LENGTH_LONG).show();
        }
    }
}