package com.example.myapplication;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DeviceFormActivity
        extends AppCompatActivity {

    private EditText etName;
    private EditText etBrand;
    private EditText etCompanyPhone;
    private EditText etCompanyEmail;

    private Spinner spCategory;

    private Button btnPurchaseDate;
    private Button btnWarrantyDate;
    private Button btnSave;
    private Button btnCancel;

    private TextView tvBack;
    private TextView tvTitle;

    private String purchaseDate = "";
    private String warrantyDate = "";

    private String mode = "ADD";
    private Device selectedDevice;

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(
            Bundle savedInstanceState
    ) {
        super.onCreate(savedInstanceState);
        setContentView(
                R.layout.activity_add_device
        );

        dbHelper = new DatabaseHelper(this);

        connectViews();
        setupCategorySpinner();

        String receivedMode =
                getIntent().getStringExtra("MODE");

        if (receivedMode != null) {
            mode = receivedMode;
        }

        if ("EDIT".equals(mode)) {

            selectedDevice = readDeviceExtra();

            if (selectedDevice == null) {
                Toast.makeText(
                        this,
                        "Device data not found",
                        Toast.LENGTH_SHORT
                ).show();

                finish();
                return;
            }

            showDeviceData();
        }

        if (savedInstanceState != null) {
            restoreState(savedInstanceState);

        } else if ("ADD".equals(mode)) {

            String passedCategory =
                    getIntent()
                            .getStringExtra("CATEGORY");

            if (passedCategory != null
                    && !passedCategory.isEmpty()
                    && !"All Categories".equals(
                    passedCategory
            )) {
                selectCategory(passedCategory);
            }
        }

        setupClicks();
    }

    @SuppressWarnings("deprecation")
    private Device readDeviceExtra() {

        if (Build.VERSION.SDK_INT
                >= Build.VERSION_CODES.TIRAMISU) {
            return getIntent()
                    .getSerializableExtra(
                            "DEVICE",
                            Device.class
                    );
        }

        return (Device) getIntent()
                .getSerializableExtra("DEVICE");
    }

    private void connectViews() {etName = findViewById( R.id.etDeviceEntryName);

        etBrand = findViewById(R.id.etDeviceEntryBrand);

        etCompanyPhone = findViewById(R.id.etDeviceEntryCompanyPhone);

        etCompanyEmail = findViewById(R.id.etDeviceEntryCompanyEmail);

        spCategory = findViewById(R.id.spDeviceEntryCategory);

        btnPurchaseDate = findViewById(R.id.btnDeviceEntryPurchaseDate);

        btnWarrantyDate = findViewById(R.id.btnDeviceEntryWarrantyDate);

        btnSave = findViewById(R.id.btnDeviceEntrySave);

        btnCancel = findViewById(R.id.btnDeviceEntryCancel);

        tvBack = findViewById(R.id.tvDeviceEntryBackButton);

        tvTitle = findViewById(R.id.tvDeviceEntryScreenTitle);
    }

    private void setupCategorySpinner() {

        String[] categories = {
                "Kitchen Devices",
                "Cooling Devices",
                "Cleaning Devices",
                "Entertainment",
                "Other"
        };

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);}

    private void setupClicks() {

        tvBack.setOnClickListener(v -> finish());

        btnCancel.setOnClickListener(v -> finish());

        btnPurchaseDate.setOnClickListener(
                v -> chooseDate(true)
        );

        btnWarrantyDate.setOnClickListener(
                v -> chooseDate(false)
        );

        btnSave.setOnClickListener(
                v -> saveDevice()
        );
    }

    private void chooseDate(boolean isPurchaseDate) {

        Calendar calendar = Calendar.getInstance();

        String existingDate =
                isPurchaseDate
                        ? purchaseDate
                        : warrantyDate;

        if (!existingDate.isEmpty()) {
            try {
                SimpleDateFormat format =
                        new SimpleDateFormat(
                                "d/M/yyyy",
                                Locale.US
                        );

                Date date = format.parse(existingDate);

                if (date != null) {
                    calendar.setTime(date);
                }

            } catch (Exception ignored) {
            }
        }

        DatePickerDialog dialog =
                new DatePickerDialog(
                        this,
                        (view, year, month, day) -> {

                            String date =
                                    day + "/" +
                                            (month + 1) +
                                            "/" + year;

                            if (isPurchaseDate) {
                                purchaseDate = date;

                                btnPurchaseDate.setText(
                                        date
                                );

                            } else {
                                warrantyDate = date;

                                btnWarrantyDate.setText(
                                        date
                                );
                            }
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(
                                Calendar.DAY_OF_MONTH
                        )
                );

        if (isPurchaseDate) {
            dialog.getDatePicker().setMaxDate(
                    System.currentTimeMillis()
            );
        }

        dialog.show();
    }

    private void showDeviceData() {

        tvTitle.setText("Edit Device");
        btnSave.setText("Update Device");

        etName.setText(selectedDevice.getName());
        etBrand.setText(selectedDevice.getBrand());

        etCompanyPhone.setText(
                selectedDevice.getServicePhone()
        );

        etCompanyEmail.setText(
                selectedDevice.getServiceEmail()
        );

        purchaseDate =
                selectedDevice.getPurchaseDate();

        warrantyDate =
                selectedDevice.getWarrantyDate();

        if (!purchaseDate.isEmpty()) {
            btnPurchaseDate.setText(purchaseDate);
        }

        if (!warrantyDate.isEmpty()) {
            btnWarrantyDate.setText(warrantyDate);
        }

        selectCategory(
                selectedDevice.getCategory()
        );
    }

    private void selectCategory(String category) {

        if (category == null) {
            return;
        }

        for (int i = 0;
             i < spCategory.getCount();
             i++) {

            String item =
                    spCategory
                            .getItemAtPosition(i)
                            .toString();

            if (item.equals(category)) {
                spCategory.setSelection(i);
                return;
            }
        }
    }

    private void saveDevice() {

        clearErrors();

        String name =
                etName.getText().toString().trim();

        String brand =
                etBrand.getText().toString().trim();

        String companyPhone =
                etCompanyPhone
                        .getText()
                        .toString()
                        .trim();

        String companyEmail =
                etCompanyEmail
                        .getText()
                        .toString()
                        .trim();

        if (spCategory.getSelectedItem() == null) {
            Toast.makeText(
                    this,
                    "Select device category",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        String category =
                spCategory
                        .getSelectedItem()
                        .toString();

        if (name.isEmpty()) {
            etName.setError("Enter device name");
            etName.requestFocus();
            return;
        }

        if (brand.isEmpty()) {
            etBrand.setError("Enter company name");
            etBrand.requestFocus();
            return;
        }

        if (purchaseDate.isEmpty()) {
            Toast.makeText(
                    this,
                    "Select purchase date",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (warrantyDate.isEmpty()) {
            Toast.makeText(
                    this,
                    "Select warranty end date",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (!isWarrantyDateValid()) {
            Toast.makeText(
                    this,
                    "Warranty date cannot be before purchase date",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (!companyEmail.isEmpty()
                && !Patterns.EMAIL_ADDRESS
                .matcher(companyEmail)
                .matches()) {
            etCompanyEmail.setError(
                    "Enter valid company email"
            );
            etCompanyEmail.requestFocus();
            return;
        }

        if ("EDIT".equals(mode)) {
            updateExistingDevice(
                    name,
                    brand,
                    category,
                    companyPhone,
                    companyEmail
            );

        } else {
            addNewDevice(
                    name,
                    brand,
                    category,
                    companyPhone,
                    companyEmail
            );
        }
    }

    private void updateExistingDevice(
            String name,
            String brand,
            String category,
            String companyPhone,
            String companyEmail
    ) {
        if (selectedDevice == null) {
            Toast.makeText(
                    this,
                    "Device data not found",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        selectedDevice.setName(name);
        selectedDevice.setBrand(brand);
        selectedDevice.setCategory(category);

        selectedDevice.setPurchaseDate(
                purchaseDate
        );

        selectedDevice.setWarrantyDate(
                warrantyDate
        );

        selectedDevice.setServicePhone(
                companyPhone
        );

        selectedDevice.setServiceEmail(
                companyEmail
        );

        boolean updated =
                dbHelper.updateDevice(
                        selectedDevice
                );

        if (updated) {
            Toast.makeText(
                    this,
                    "Device updated successfully",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {
            Toast.makeText(
                    this,
                    "Failed to update device",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void addNewDevice(
            String name,
            String brand,
            String category,
            String companyPhone,
            String companyEmail
    ) {
        int userId =
                SessionManager.getUserId(this);

        if (userId == -1) {
            redirectToLogin();
            return;
        }

        Device device = new Device(
                0,
                userId,
                name,
                category,
                brand,
                "",
                "",
                purchaseDate,
                warrantyDate,
                "Working Well",
                "",
                companyPhone,
                companyEmail,
                "",
                ""
        );

        boolean added =
                dbHelper.addDevice(device);

        if (added) {
            Toast.makeText(
                    this,
                    "Device added successfully",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {
            Toast.makeText(
                    this,
                    "Failed to add device",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private boolean isWarrantyDateValid() {

        try {
            SimpleDateFormat format =
                    new SimpleDateFormat(
                            "d/M/yyyy",
                            Locale.US
                    );

            format.setLenient(false);

            Date purchase =
                    format.parse(purchaseDate);

            Date warranty =
                    format.parse(warrantyDate);

            return purchase != null
                    && warranty != null
                    && !warranty.before(purchase);

        } catch (Exception exception) {
            return false;
        }
    }

    private void restoreState(Bundle state) {

        etName.setText(
                state.getString("name", "")
        );

        etBrand.setText(
                state.getString("brand", "")
        );

        etCompanyPhone.setText(
                state.getString(
                        "companyPhone",
                        ""
                )
        );

        etCompanyEmail.setText(
                state.getString(
                        "companyEmail",
                        ""
                )
        );

        purchaseDate =
                state.getString(
                        "purchaseDate",
                        ""
                );

        warrantyDate =
                state.getString(
                        "warrantyDate",
                        ""
                );

        if (!purchaseDate.isEmpty()) {
            btnPurchaseDate.setText(
                    purchaseDate
            );
        }

        if (!warrantyDate.isEmpty()) {
            btnWarrantyDate.setText(
                    warrantyDate
            );
        }

        int categoryPosition =
                state.getInt(
                        "categoryPosition",
                        0
                );

        if (categoryPosition >= 0
                && categoryPosition
                < spCategory.getCount()) {
            spCategory.setSelection(
                    categoryPosition
            );
        }
    }

    private void clearErrors() {
        etName.setError(null);
        etBrand.setError(null);
        etCompanyPhone.setError(null);
        etCompanyEmail.setError(null);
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

    @Override
    protected void onSaveInstanceState(
            Bundle outState
    ) {
        super.onSaveInstanceState(outState);

        outState.putString(
                "name",
                etName.getText().toString()
        );

        outState.putString(
                "brand",
                etBrand.getText().toString()
        );

        outState.putString(
                "companyPhone",
                etCompanyPhone
                        .getText()
                        .toString()
        );

        outState.putString(
                "companyEmail",
                etCompanyEmail
                        .getText()
                        .toString()
        );

        outState.putString(
                "purchaseDate",
                purchaseDate
        );

        outState.putString(
                "warrantyDate",
                warrantyDate
        );

        outState.putInt(
                "categoryPosition",
                spCategory
                        .getSelectedItemPosition()
        );
    }
}