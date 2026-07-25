package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class DevicesListActivity extends AppCompatActivity {

    private TextView tvBack;
    private TextView tvProfile;
    private TextView tvTotal;
    private TextView tvEmpty;

    private RecyclerView recyclerView;
    private Button btnAddDevice;

    private ArrayList<Device> deviceList;
    private DeviceAdapter adapter;

    private int userId;
    private String selectedCategory;

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.devices_list);

        dbHelper = new DatabaseHelper(this);

        connectViews();

        userId = SessionManager.getUserId(this);

        if (userId == -1) {
            redirectToLogin();
            return;
        }

        selectedCategory =
                getIntent().getStringExtra("CATEGORY");

        if (selectedCategory == null
                || selectedCategory.trim().isEmpty()) {
            selectedCategory = "All Categories";
        }

        setupRecyclerView();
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

        loadDevices();
    }

    private void connectViews() {

        tvBack =
                findViewById(
                        R.id.tvListDevicesBackButton
                );

        tvProfile =
                findViewById(
                        R.id.tvListDevicesProfileCircle
                );

        tvTotal =
                findViewById(
                        R.id.tvListDevicesTotalCount
                );

        tvEmpty =
                findViewById(
                        R.id.tvListDevicesEmptyMessage
                );

        recyclerView =
                findViewById(
                        R.id.rvListDevicesRecyclerView
                );

        btnAddDevice =
                findViewById(
                        R.id.btnListDevicesAddDevice
                );
    }

    private void setupRecyclerView() {

        deviceList = new ArrayList<>();

        adapter = new DeviceAdapter(
                deviceList,
                new DeviceAdapter
                        .OnDeviceClickListener() {

                    @Override
                    public void onDeviceClick(
                            Device device
                    ) {
                        openDeviceDetails(device);
                    }

                    @Override
                    public void onDeleteClick(
                            Device device
                    ) {
                        showDeleteDialog(device);
                    }
                }
        );

        recyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        recyclerView.setAdapter(adapter);
    }

    private void setupClicks() {

        tvBack.setOnClickListener(v -> finish());

        tvProfile.setOnClickListener(v ->
                startActivity(
                        new Intent(
                                this,
                                ProfileActivity.class
                        )
                )
        );

        btnAddDevice.setOnClickListener(v -> {

            Intent intent = new Intent(
                    this,
                    DeviceFormActivity.class
            );

            intent.putExtra("MODE", "ADD");

            if (!"All Categories".equals(
                    selectedCategory
            )) {
                intent.putExtra(
                        "CATEGORY",
                        selectedCategory
                );
            }

            startActivity(intent);
        });
    }

    private void loadDevices() {

        ArrayList<Device> newList;

        if ("All Categories".equals(
                selectedCategory
        )) {
            newList =
                    dbHelper.getAllDevices(userId);
        } else {
            newList =
                    dbHelper.getDevicesByCategory(
                            userId,
                            selectedCategory
                    );
        }

        if (newList == null) {
            newList = new ArrayList<>();
        }

        deviceList = newList;
        adapter.updateList(deviceList);

        String totalText =
                deviceList.size() == 1
                        ? "1 Device"
                        : deviceList.size() + " Devices";

        tvTotal.setText(totalText);

        boolean isEmpty = deviceList.isEmpty();

        tvEmpty.setVisibility(
                isEmpty
                        ? View.VISIBLE
                        : View.GONE
        );

        recyclerView.setVisibility(
                isEmpty
                        ? View.GONE
                        : View.VISIBLE
        );
    }

    private void openDeviceDetails(Device device) {

        Intent intent = new Intent(
                this,
                DeviceDetailsActivity.class
        );

        intent.putExtra(
                "DEVICE_ID",
                device.getId()
        );

        startActivity(intent);
    }

    private void showDeleteDialog(Device device) {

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

                                loadDevices();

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