package com.example.myapplication;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class DeviceDetailsActivity
        extends AppCompatActivity {

    private TextView tvBack;
    private TextView tvName;
    private TextView tvBrandCategory;
    private TextView tvCategory;
    private TextView tvPurchaseDate;
    private TextView tvWarrantyDate;
    private TextView tvStatus;
    private TextView tvCompanyName;

    private Button btnEdit;
    private Button btnCall;
    private Button btnEmail;
    private Button btnDelete;

    private Device device;
    private DatabaseHelper dbHelper;

    private int deviceId = -1;

    @Override
    protected void onCreate(
            Bundle savedInstanceState
    ) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.device_details);

        dbHelper = new DatabaseHelper(this);

        connectViews();
        setupClicks();

        deviceId = getIntent()
                .getIntExtra(
                        "DEVICE_ID",
                        -1
                );

        if (deviceId == -1) {
            Toast.makeText(
                    this,
                    "Invalid device",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (deviceId != -1) {
            loadDeviceData();
        }
    }

    private void connectViews() {

        tvBack =
                findViewById(
                        R.id.tvDeviceInfoBackAction
                );

        tvName =
                findViewById(
                        R.id.tvDeviceInfoMainName
                );

        tvBrandCategory =
                findViewById(
                        R.id.tvDeviceInfoBrandAndModel
                );

        tvCategory =
                findViewById(
                        R.id.tvDeviceInfoCategoryText
                );

        tvPurchaseDate =
                findViewById(
                        R.id.tvDeviceInfoPurchaseText
                );

        tvWarrantyDate =
                findViewById(
                        R.id.tvDeviceInfoWarrantyText
                );

        tvStatus =
                findViewById(
                        R.id.tvDeviceInfoStatusText
                );

        tvCompanyName =
                findViewById(
                        R.id.tvDeviceInfoServiceName
                );

        btnEdit =
                findViewById(
                        R.id.btnDeviceInfoEditAction
                );

        btnCall =
                findViewById(
                        R.id.btnDeviceInfoCallService
                );

        btnEmail =
                findViewById(
                        R.id.btnDeviceInfoEmailService
                );

        btnDelete =
                findViewById(
                        R.id.btnDeviceInfoRemoveDevice
                );
    }

    private void setupClicks() {

        tvBack.setOnClickListener(v -> finish());

        btnEdit.setOnClickListener(
                v -> editDevice()
        );

        btnCall.setOnClickListener(
                v -> callCompany()
        );

        btnEmail.setOnClickListener(
                v -> emailCompany()
        );

        btnDelete.setOnClickListener(
                v -> showDeleteDialog()
        );
    }

    private void loadDeviceData() {

        device = dbHelper.getDeviceById(deviceId);

        if (device == null) {
            Toast.makeText(
                    this,
                    "Device not found",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        showDeviceData();
    }

    private void showDeviceData() {

        String name =
                safeText(
                        device.getName(),
                        "Unknown Device"
                );

        String brand =
                safeText(
                        device.getBrand(),
                        "Unknown Brand"
                );

        String category =
                safeText(
                        device.getCategory(),
                        "Other"
                );

        String model =
                safeText(
                        device.getModel(),
                        ""
                );

        String purchaseDate =
                safeText(
                        device.getPurchaseDate(),
                        "Not selected"
                );

        String warrantyDate =
                safeText(
                        device.getWarrantyDate(),
                        "Not selected"
                );

        String status =
                safeText(
                        device.getStatus(),
                        "Working Well"
                );

        tvName.setText(name);

        if (model.isEmpty()) {
            tvBrandCategory.setText(
                    brand + " • " + category
            );
        } else {
            tvBrandCategory.setText(
                    brand + " • " + model
            );
        }

        tvCategory.setText(category);
        tvPurchaseDate.setText(purchaseDate);
        tvWarrantyDate.setText(warrantyDate);
        tvStatus.setText(status);
        tvCompanyName.setText(brand);
    }

    private void editDevice() {

        if (device == null) {
            return;
        }

        Intent intent = new Intent(
                this,
                DeviceFormActivity.class
        );

        intent.putExtra("MODE", "EDIT");
        intent.putExtra("DEVICE", device);

        startActivity(intent);
    }

    private void callCompany() {

        if (device == null) {
            return;
        }

        String phone =
                safeText(
                        device.getServicePhone(),
                        ""
                );

        if (phone.isEmpty()) {
            Toast.makeText(
                    this,
                    "Company phone is empty",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Intent intent = new Intent(
                Intent.ACTION_DIAL,
                Uri.parse(
                        "tel:" + Uri.encode(phone)
                )
        );

        if (intent.resolveActivity(
                getPackageManager()
        ) != null) {
            startActivity(intent);

        } else {
            Toast.makeText(
                    this,
                    "No calling application found",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void emailCompany() {

        if (device == null) {
            return;
        }

        String email =
                safeText(
                        device.getServiceEmail(),
                        ""
                );

        if (email.isEmpty()) {
            Toast.makeText(
                    this,
                    "Company email is empty",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Intent intent =
                new Intent(Intent.ACTION_SENDTO);

        intent.setData(
                Uri.parse(
                        "mailto:" +
                                Uri.encode(email)
                )
        );

        intent.putExtra(
                Intent.EXTRA_SUBJECT,
                "Support Request"
        );

        intent.putExtra(
                Intent.EXTRA_TEXT,
                "Hello,\nI need help with: " +
                        safeText(
                                device.getName(),
                                "my device"
                        )
        );

        if (intent.resolveActivity(
                getPackageManager()
        ) != null) {
            startActivity(intent);

        } else {
            Toast.makeText(
                    this,
                    "No email application found",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void showDeleteDialog() {

        if (device == null) {
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Delete Device")
                .setMessage(
                        "Do you want to delete this device?"
                )
                .setPositiveButton(
                        "Yes",
                        (dialog, which) -> {

                            boolean deleted =
                                    dbHelper.deleteDevice(
                                            device.getId()
                                    );

                            if (deleted) {
                                Toast.makeText(
                                        this,
                                        "Device deleted",
                                        Toast.LENGTH_SHORT
                                ).show();

                                finish();

                            } else {
                                Toast.makeText(
                                        this,
                                        "Failed to delete device",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        }
                )
                .setNegativeButton("No", null)
                .show();
    }

    private String safeText(
            String value,
            String defaultValue
    ) {
        if (value == null
                || value.trim().isEmpty()) {
            return defaultValue;
        }

        return value.trim();
    }
}