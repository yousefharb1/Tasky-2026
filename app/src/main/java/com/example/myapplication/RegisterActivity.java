package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName;
    private EditText etEmail;
    private EditText etUsername;
    private EditText etPassword;
    private EditText etConfirmPassword;

    private Button btnRegister;
    private TextView tvLogin;

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.register_screen);

        dbHelper = new DatabaseHelper(this);

        connectViews();
        setupClicks();
    }

    private void connectViews() {
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);

        etConfirmPassword =
                findViewById(R.id.etConfirmPassword);

        btnRegister = findViewById(R.id.btnRegister);
        tvLogin = findViewById(R.id.tvLogin);
    }

    private void setupClicks() {

        btnRegister.setOnClickListener(v -> registerUser());

        tvLogin.setOnClickListener(v -> {
            Intent intent = new Intent(
                    RegisterActivity.this,
                    LoginActivity.class
            );

            startActivity(intent);
            finish();
        });
    }

    private void registerUser() {

        clearErrors();

        String name =
                etName.getText().toString().trim();

        String email =
                etEmail.getText().toString().trim();

        String username =
                etUsername.getText().toString().trim();

        String password =
                etPassword.getText().toString();

        String confirmPassword =
                etConfirmPassword.getText().toString();

        if (TextUtils.isEmpty(name)) {
            etName.setError("Enter your name");
            etName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Enter your email");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS
                .matcher(email)
                .matches()) {
            etEmail.setError("Enter a valid email");
            etEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(username)) {
            etUsername.setError("Enter username");
            etUsername.requestFocus();
            return;
        }

        if (username.length() < 3) {
            etUsername.setError(
                    "Username must be at least 3 characters"
            );
            etUsername.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Enter password");
            etPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {
            etPassword.setError(
                    "Password must be at least 6 characters"
            );
            etPassword.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            etConfirmPassword.setError(
                    "Confirm your password"
            );
            etConfirmPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError(
                    "Passwords do not match"
            );
            etConfirmPassword.requestFocus();
            return;
        }

        if (dbHelper.isUsernameExists(username)) {
            etUsername.setError(
                    "Username already exists"
            );
            etUsername.requestFocus();
            return;
        }

        if (dbHelper.isEmailExists(email)) {
            etEmail.setError("Email already exists");
            etEmail.requestFocus();
            return;
        }

        User user = new User( 0,name,email, username,password,
                "", "","",""
        );

        boolean added = dbHelper.addUser(user);

        if (added) {Toast.makeText(this,"Account created successfully",Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(RegisterActivity.this,LoginActivity.class);

            intent.putExtra("REGISTERED_USERNAME", username);
            startActivity(intent);finish();

        } else {
            Toast.makeText(this,"Could not create account",Toast.LENGTH_SHORT).show();
        }}

    private void clearErrors() {etName.setError(null);etEmail.setError(null);etUsername.setError(null);etPassword.setError(null);etConfirmPassword.setError(null);
    }
}