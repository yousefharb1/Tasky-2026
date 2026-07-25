package com.example.myapplication;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {

    private static final int PICK_PROFILE_IMAGE = 200;

    private TextView tvBack;
    private ImageView imgProfilePhoto;

    private EditText etName;
    private EditText etUsername;
    private EditText etEmail;
    private EditText etPhone;
    private EditText etAddress;

    private Button btnChangePhoto;
    private Button btnBirthDate;
    private Button btnSaveChanges;
    private Button btnChangePassword;

    private User currentUser;

    private String birthDate = "";
    private String imagePath = "";

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        dbHelper = new DatabaseHelper(this);

        connectViews();
        setupClicks();
        loadProfileData();
    }

    private void connectViews() {

        tvBack =
                findViewById(
                        R.id.tvProfileFinalBackAction
                );

        imgProfilePhoto =
                findViewById(
                        R.id.imgProfileFinalPhoto
                );

        etName =
                findViewById(
                        R.id.etProfileFinalNameInput
                );

        etUsername =
                findViewById(
                        R.id.etProfileFinalUsernameInput
                );

        etEmail =
                findViewById(
                        R.id.etProfileFinalEmailInput
                );

        etPhone =
                findViewById(
                        R.id.etProfileFinalPhoneInput
                );

        etAddress =
                findViewById(
                        R.id.etProfileFinalAddressInput
                );

        btnChangePhoto =
                findViewById(
                        R.id.btnProfileFinalChangePhoto
                );

        btnBirthDate =
                findViewById(
                        R.id.btnProfileFinalPickBirthDate
                );

        btnSaveChanges =
                findViewById(
                        R.id.btnProfileFinalSaveChanges
                );

        btnChangePassword =
                findViewById(
                        R.id.btnProfileFinalChangePassword
                );
    }

    private void setupClicks() {

        tvBack.setOnClickListener(v -> finish());

        btnChangePhoto.setOnClickListener(
                v -> chooseProfilePhoto()
        );

        btnBirthDate.setOnClickListener(
                v -> chooseBirthDate()
        );

        btnSaveChanges.setOnClickListener(
                v -> updateProfile()
        );

        btnChangePassword.setOnClickListener(
                v -> showChangePasswordDialog()
        );
    }

    private void loadProfileData() {

        int userId = SessionManager.getUserId(this);

        if (userId == -1) {
            redirectToLogin();
            return;
        }

        currentUser = dbHelper.getUserById(userId);

        if (currentUser == null) {
            Toast.makeText(
                    this,
                    "User data not found",
                    Toast.LENGTH_SHORT
            ).show();

            redirectToLogin();
            return;
        }

        etName.setText(currentUser.getName());
        etUsername.setText(currentUser.getUsername());
        etEmail.setText(currentUser.getEmail());
        etPhone.setText(currentUser.getPhone());
        etAddress.setText(currentUser.getAddress());

        birthDate = currentUser.getBirthDate();
        imagePath = currentUser.getImageUri();

        if (birthDate != null && !birthDate.isEmpty()) {
            btnBirthDate.setText(birthDate);
        }

        showProfileImage(imagePath);
    }

    private void showProfileImage(String path) {

        if (path == null || path.isEmpty()) {
            return;
        }

        File imageFile = new File(path);

        if (!imageFile.exists()) {
            return;
        }

        Bitmap bitmap = BitmapFactory.decodeFile(
                imageFile.getAbsolutePath()
        );

        if (bitmap != null) {
            imgProfilePhoto.setImageBitmap(bitmap);
        }
    }

    private void chooseProfilePhoto() {

        Intent intent =
                new Intent(Intent.ACTION_OPEN_DOCUMENT);

        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);

        intent.addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION |
                        Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
        );

        startActivityForResult(
                intent,
                PICK_PROFILE_IMAGE
        );
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            @Nullable Intent data
    ) {
        super.onActivityResult(
                requestCode,
                resultCode,
                data
        );

        if (requestCode != PICK_PROFILE_IMAGE
                || resultCode != RESULT_OK
                || data == null
                || data.getData() == null) {
            return;
        }

        Uri selectedImageUri = data.getData();

        String savedPath =
                copyImageToInternalStorage(
                        selectedImageUri
                );

        if (savedPath == null) {
            Toast.makeText(
                    this,
                    "Failed to save image",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        imagePath = savedPath;
        showProfileImage(imagePath);
    }

    private String copyImageToInternalStorage(
            Uri sourceUri
    ) {
        if (currentUser == null) {
            return null;
        }

        try (
                InputStream inputStream =
                        getContentResolver()
                                .openInputStream(sourceUri)
        ) {
            if (inputStream == null) {
                return null;
            }

            File internalDirectory =
                    new File(
                            getFilesDir(),
                            "profile_images"
                    );

            if (!internalDirectory.exists()
                    && !internalDirectory.mkdirs()) {
                return null;
            }

            String fileName =
                    "profile_" +
                            currentUser.getId() +
                            "_" +
                            System.currentTimeMillis() +
                            ".jpg";

            File destination =
                    new File(
                            internalDirectory,
                            fileName
                    );

            try (
                    FileOutputStream outputStream =
                            new FileOutputStream(destination)
            ) {
                byte[] buffer = new byte[8192];
                int length;

                while ((length =
                        inputStream.read(buffer)) != -1) {
                    outputStream.write(
                            buffer,
                            0,
                            length
                    );
                }

                outputStream.flush();
            }

            return destination.getAbsolutePath();

        } catch (Exception exception) {
            return null;
        }
    }

    private void chooseBirthDate() {

        Calendar calendar = Calendar.getInstance();

        if (birthDate != null && !birthDate.isEmpty()) {
            try {
                SimpleDateFormat format =
                        new SimpleDateFormat(
                                "d/M/yyyy",
                                Locale.US
                        );

                calendar.setTime(format.parse(birthDate));

            } catch (Exception ignored) {
            }
        }

        DatePickerDialog dialog =
                new DatePickerDialog(
                        this,
                        (view, year, month, day) -> {
                            birthDate =
                                    day + "/" +
                                            (month + 1) + "/" +
                                            year;

                            btnBirthDate.setText(birthDate);
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(
                                Calendar.DAY_OF_MONTH
                        )
                );

        dialog.getDatePicker().setMaxDate(
                System.currentTimeMillis()
        );

        dialog.show();
    }

    private void updateProfile() {

        clearErrors();

        if (currentUser == null) {
            return;
        }

        String name =
                etName.getText().toString().trim();

        String username =
                etUsername.getText().toString().trim();

        String email =
                etEmail.getText().toString().trim();

        String phone =
                etPhone.getText().toString().trim();

        String address =
                etAddress.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError("Enter your full name");
            etName.requestFocus();
            return;
        }

        if (username.isEmpty()) {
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

        if (email.isEmpty()) {
            etEmail.setError("Enter email");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS
                .matcher(email)
                .matches()) {
            etEmail.setError("Enter valid email");
            etEmail.requestFocus();
            return;
        }

        if (dbHelper.isUsernameExistsForOtherUser(
                username,
                currentUser.getId()
        )) {
            etUsername.setError(
                    "Username already exists"
            );
            etUsername.requestFocus();
            return;
        }

        if (dbHelper.isEmailExistsForOtherUser(
                email,
                currentUser.getId()
        )) {
            etEmail.setError("Email already exists");
            etEmail.requestFocus();
            return;
        }

        currentUser.setName(name);
        currentUser.setUsername(username);
        currentUser.setEmail(email);
        currentUser.setPhone(phone);
        currentUser.setAddress(address);
        currentUser.setBirthDate(birthDate);
        currentUser.setImageUri(imagePath);

        boolean updated =
                dbHelper.updateUser(currentUser);

        if (updated) {
            Toast.makeText(
                    this,
                    "Profile updated successfully",
                    Toast.LENGTH_SHORT
            ).show();

            currentUser =
                    dbHelper.getUserById(
                            currentUser.getId()
                    );

        } else {
            Toast.makeText(
                    this,
                    "Failed to update profile",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void showChangePasswordDialog() {

        EditText etNewPassword = new EditText(this);

        etNewPassword.setHint("Enter new password");

        etNewPassword.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setTitle("Change Password")
                        .setView(etNewPassword)
                        .setPositiveButton("Save", null)
                        .setNegativeButton("Cancel", null)
                        .create();

        dialog.setOnShowListener(ignored ->
                dialog.getButton(
                        AlertDialog.BUTTON_POSITIVE
                ).setOnClickListener(v -> {

                    String newPassword =
                            etNewPassword.getText()
                                    .toString();

                    if (newPassword.isEmpty()) {
                        etNewPassword.setError(
                                "Password is required"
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

                    boolean updated =
                            dbHelper.updatePassword(
                                    currentUser.getId(),
                                    newPassword
                            );

                    if (updated) {
                        Toast.makeText(
                                this,
                                "Password changed successfully",
                                Toast.LENGTH_SHORT
                        ).show();

                        dialog.dismiss();

                    } else {
                        Toast.makeText(
                                this,
                                "Failed to change password",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
        );

        dialog.show();
    }

    private void clearErrors() {
        etName.setError(null);
        etUsername.setError(null);
        etEmail.setError(null);
        etPhone.setError(null);
        etAddress.setError(null);
    }

    private void redirectToLogin() {

        SessionManager.logout(this);

        Intent intent = new Intent(
                this,
                LoginActivity.class
        );

        intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}