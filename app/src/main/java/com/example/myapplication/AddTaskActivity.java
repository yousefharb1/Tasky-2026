package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class AddTaskActivity extends AppCompatActivity {

    private EditText etTitle, etDescription, etStatus, etDate;
    private ImageView ivTaskImage;
    private String selectedImageUri = "";

    private final ActivityResultLauncher<String[]> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    getContentResolver().takePersistableUriPermission(
                            uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                    );
                    selectedImageUri = uri.toString();
                    ivTaskImage.setImageURI(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etStatus = findViewById(R.id.etStatus);
        etDate = findViewById(R.id.etDate);
        ivTaskImage = findViewById(R.id.ivTaskImage);
        Button btnSelectImage = findViewById(R.id.btnSelectImage);
        Button btnSaveTask = findViewById(R.id.btnSaveTask);

        btnSelectImage.setOnClickListener(v -> imagePickerLauncher.launch(new String[]{"image/*"}));

        btnSaveTask.setOnClickListener(v -> saveTask());
    }

    private void saveTask() {
        String title = etTitle.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();
        String status = etStatus.getText().toString().trim();
        String date = etDate.getText().toString().trim();

        if (title.isEmpty()) {
            etTitle.setError("Title is required");
            return;
        }

        TaskTicket newTask = new TaskTicket(title, desc, status, date, selectedImageUri);
        AppDatabase.getInstance(this).taskDao().insertTask(newTask);

        Toast.makeText(this, "Saved Successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }
}