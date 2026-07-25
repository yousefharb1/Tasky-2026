package com.example.myapplication;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;

public class HomeActivity extends AppCompatActivity {

    private ImageView ivHomeProfile;

    private TextView tvHomeWelcome;
    private TextView tvHomeTotalNumber;
    private TextView tvHomeWarrantyNumber;
    private TextView tvHomeMaintenanceNumber;
    private TextView tvHomeWorkingNumber;

    private Button btnHomeKitchen;
    private Button btnHomeCooling;
    private Button btnHomeCleaning;
    private Button btnHomeEntertainment;
    private Button btnHomeViewAllDevices;

    private DatabaseHelper dbHelper;
    private int userId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        dbHelper = new DatabaseHelper(this);

        connectViews();
        setupClicks();
    }

    @Override
    protected void onResume() {
        super.onResume();

        userId = SessionManager.getUserId(this);

        if (userId == -1) {
            redirectToLogin();
            return;
        }

        if (loadUserData()) {
            loadStatistics();
        }
    }

    private void connectViews() {

        ivHomeProfile =
                findViewById(R.id.ivHomeProfile);

        tvHomeWelcome =
                findViewById(R.id.tvHomeWelcome);

        tvHomeTotalNumber =
                findViewById(R.id.tvHomeTotalNumber);

        tvHomeWarrantyNumber =
                findViewById(R.id.tvHomeWarrantyNumber);

        tvHomeMaintenanceNumber =
                findViewById(
                        R.id.tvHomeMaintenanceNumber
                );

        tvHomeWorkingNumber =
                findViewById(R.id.tvHomeWorkingNumber);

        btnHomeKitchen =
                findViewById(R.id.btnHomeKitchen);

        btnHomeCooling =
                findViewById(R.id.btnHomeCooling);

        btnHomeCleaning =
                findViewById(R.id.btnHomeCleaning);

        btnHomeEntertainment =
                findViewById(
                        R.id.btnHomeEntertainment
                );

        btnHomeViewAllDevices =
                findViewById(
                        R.id.btnHomeViewAllDevices
                );
    }

    private void setupClicks() {

        ivHomeProfile.setOnClickListener(v ->
                startActivity(
                        new Intent(
                                this,
                                ProfileActivity.class
                        )
                )
        );

        btnHomeKitchen.setOnClickListener(
                v -> openDevicesList(
                        "Kitchen Devices"
                )
        );

        btnHomeCooling.setOnClickListener(
                v -> openDevicesList(
                        "Cooling Devices"
                )
        );

        btnHomeCleaning.setOnClickListener(
                v -> openDevicesList(
                        "Cleaning Devices"
                )
        );

        btnHomeEntertainment.setOnClickListener(
                v -> openDevicesList(
                        "Entertainment"
                )
        );

        btnHomeViewAllDevices.setOnClickListener(
                v -> openDevicesList(
                        "All Categories"
                )
        );
    }

    private boolean loadUserData() {

        User user = dbHelper.getUserById(userId);

        if (user == null) {
            redirectToLogin();
            return false;
        }

        String name = user.getName();

        if (name == null || name.trim().isEmpty()) {
            name = "User";
        }

        tvHomeWelcome.setText(
                "Welcome, " + name
        );

        loadProfileImage(user.getImageUri());

        return true;
    }

    private void loadProfileImage(String imagePath) {

        ivHomeProfile.setImageResource(
                R.drawable.bg_profile_circle
        );

        if (imagePath == null
                || imagePath.trim().isEmpty()) {
            return;
        }

        File file = new File(imagePath);

        if (!file.exists()) {
            return;
        }

        Bitmap bitmap =
                BitmapFactory.decodeFile(
                        file.getAbsolutePath()
                );

        if (bitmap != null) {
            ivHomeProfile.setImageBitmap(bitmap);
        }
    }

    private void loadStatistics() {

        int total =
                dbHelper.getDevicesCount(userId);

        int working =
                dbHelper.getDevicesCountByStatus(
                        userId,
                        "Working Well"
                );

        int needsMaintenance =
                dbHelper.getDevicesCountByStatus(
                        userId,
                        "Needs Maintenance"
                );

        int underMaintenance =
                dbHelper.getDevicesCountByStatus(
                        userId,
                        "Under Maintenance"
                );

        int warranty =
                dbHelper.getDevicesUnderWarrantyCount(
                        userId
                );

        tvHomeTotalNumber.setText(
                String.valueOf(total)
        );

        tvHomeWorkingNumber.setText(
                String.valueOf(working)
        );

        tvHomeMaintenanceNumber.setText(
                String.valueOf(
                        needsMaintenance +
                                underMaintenance
                )
        );

        tvHomeWarrantyNumber.setText(
                String.valueOf(warranty)
        );
    }

    private void openDevicesList(String category) {

        Intent intent = new Intent(
                this,
                DevicesListActivity.class
        );

        intent.putExtra("CATEGORY", category);

        startActivity(intent);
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