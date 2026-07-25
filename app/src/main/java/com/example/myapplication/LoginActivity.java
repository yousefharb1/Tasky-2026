package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsernameOrEmail;
    private EditText etPassword;

    private CheckBox cbRememberMe;

    private Button btnLogin;

    private TextView tvCreateAccount;
    private TextView tvForgotPassword;

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);

        connectViews();
        receiveRegisteredUsername();
        checkRememberMe();
        setupClicks();
    }

    private void connectViews() {

        etUsernameOrEmail =
                findViewById(R.id.etLoginUserInput);

        etPassword =
                findViewById(R.id.etLoginUserPassword);

        cbRememberMe =
                findViewById(R.id.cbLoginRememberUser);

        btnLogin =
                findViewById(R.id.btnLoginUser);

        tvCreateAccount =
                findViewById(R.id.tvLoginCreateAccount);

        tvForgotPassword =
                findViewById(R.id.tvLoginForgotPassword);
    }

    private void receiveRegisteredUsername() {

        String username = getIntent()
                .getStringExtra("REGISTERED_USERNAME");

        if (username != null && !username.isEmpty()) {
            etUsernameOrEmail.setText(username);
            etPassword.requestFocus();
        }
    }

    private void checkRememberMe() {

        if (!SessionManager.shouldAutoLogin(this)) {
            return;
        }

        int userId = SessionManager.getUserId(this);
        User user = dbHelper.getUserById(userId);

        if (user != null) {
            openHome();
        } else {
            SessionManager.logout(this);
        }
    }

    private void setupClicks() {

        btnLogin.setOnClickListener(v -> loginUser());

        tvCreateAccount.setOnClickListener(v -> {
            Intent intent = new Intent(
                    LoginActivity.this,
                    RegisterActivity.class
            );

            startActivity(intent);
            finish();
        });

        tvForgotPassword.setOnClickListener(
                v -> showResetPasswordDialog()
        );
    }

    private void loginUser() {

        etUsernameOrEmail.setError(null);
        etPassword.setError(null);

        String usernameOrEmail =
                etUsernameOrEmail
                        .getText()
                        .toString()
                        .trim();

        String password =
                etPassword
                        .getText()
                        .toString();

        if (usernameOrEmail.isEmpty()) {
            etUsernameOrEmail.setError(
                    "Enter username or email"
            );
            etUsernameOrEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Enter password");
            etPassword.requestFocus();
            return;
        }

        User user = dbHelper.login(
                usernameOrEmail,
                password
        );

        if (user == null) {
            Toast.makeText(
                    this,
                    "Invalid username/email or password",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        SessionManager.saveLogin(
                this,
                user.getId(),
                cbRememberMe.isChecked()
        );

        Toast.makeText(
                this,
                "Login successfully",
                Toast.LENGTH_SHORT
        ).show();

        openHome();
    }

    private void openHome() {

        Intent intent = new Intent(
                LoginActivity.this,
                HomeActivity.class
        );

        intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    private void showResetPasswordDialog() {

        EditText etUserInput = new EditText(this);
        etUserInput.setHint("Enter username or email");
        etUserInput.setSingleLine(true);

        EditText etNewPassword = new EditText(this);
        etNewPassword.setHint("Enter new password");
        etNewPassword.setSingleLine(true);

        etNewPassword.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 10);

        layout.addView(etUserInput);
        layout.addView(etNewPassword);

        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setTitle("Reset Password")
                        .setView(layout)
                        .setPositiveButton("Save", null)
                        .setNegativeButton("Cancel", null)
                        .create();

        dialog.setOnShowListener(ignored ->
                dialog.getButton(
                        AlertDialog.BUTTON_POSITIVE
                ).setOnClickListener(v -> {

                    String usernameOrEmail =
                            etUserInput.getText()
                                    .toString()
                                    .trim();

                    String newPassword =
                            etNewPassword.getText()
                                    .toString();

                    if (usernameOrEmail.isEmpty()) {
                        etUserInput.setError(
                                "Enter username or email"
                        );
                        etUserInput.requestFocus();
                        return;
                    }

                    if (newPassword.isEmpty()) {
                        etNewPassword.setError(
                                "Enter new password"
                        );
                        etNewPassword.requestFocus();
                        return;
                    }

                    if (newPassword.length() < 6) {
                        etNewPassword.setError(
                                "Password must be at least 6 characters"
                        );
                        etNewPassword.requestFocus();
                        return;
                    }

                    User user =
                            dbHelper.findUserByUsernameOrEmail(
                                    usernameOrEmail
                            );

                    if (user == null) {
                        etUserInput.setError(
                                "User not found"
                        );
                        etUserInput.requestFocus();
                        return;
                    }

                    boolean updated =
                            dbHelper.updatePassword(
                                    user.getId(),
                                    newPassword
                            );

                    if (updated) {
                        Toast.makeText(
                                this,
                                "Password reset successfully",
                                Toast.LENGTH_SHORT
                        ).show();

                        dialog.dismiss();

                    } else {
                        Toast.makeText(
                                this,
                                "Failed to reset password",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
        );

        dialog.show();
    }
}