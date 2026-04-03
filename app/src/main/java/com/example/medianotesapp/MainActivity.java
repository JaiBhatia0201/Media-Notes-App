package com.example.medianotesapp;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    // UI Elements
    private EditText etTitle, etDescription, etDate;
    private Spinner spinnerPriority; // Changed from EditText to Spinner
    private ImageView ivMediaPreview;
    private Button btnCaptureImage, btnSaveNote, btnViewNotes;

    // Database and State
    private DatabaseHelper dbHelper;
    private String currentImagePath = "No Image";

    // Modern Activity Launchers
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<Intent> galleryLauncher;

    // Sensor Variables
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private float acceleration;
    private float currentAcceleration;
    private float lastAcceleration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Initialize UI Elements
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etDate = findViewById(R.id.etDate);
        spinnerPriority = findViewById(R.id.spinnerPriority); // Initialize Spinner
        ivMediaPreview = findViewById(R.id.ivMediaPreview);
        btnCaptureImage = findViewById(R.id.btnCaptureImage);
        btnSaveNote = findViewById(R.id.btnSaveNote);
        btnViewNotes = findViewById(R.id.btnViewNotes);

        dbHelper = new DatabaseHelper(this);

        // --- NEW: Setup Priority Dropdown (Spinner) ---
        String[] priorityOptions = {"Low", "Medium", "High"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, priorityOptions);
        spinnerPriority.setAdapter(adapter);

        // --- NEW: Setup Date Picker Dialog ---
        etDate.setOnClickListener(v -> {
            // Get Current Date
            final Calendar c = Calendar.getInstance();
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);

            // Launch Date Picker Dialog
            DatePickerDialog datePickerDialog = new DatePickerDialog(MainActivity.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        // Formats the date to Day/Month/Year and sets it in the EditText
                        String formattedDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                        etDate.setText(formattedDate);
                    }, year, month, day);
            datePickerDialog.show();
        });

        // Initialize the Accelerometer Sensor
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }
        acceleration = 10f;
        currentAcceleration = SensorManager.GRAVITY_EARTH;
        lastAcceleration = SensorManager.GRAVITY_EARTH;

        // Camera Result Handler
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Bitmap photo = (Bitmap) result.getData().getExtras().get("data");
                        ivMediaPreview.setImageBitmap(photo);
                        currentImagePath = saveImageToInternalStorage(photo);
                    }
                });

        // Gallery Result Handler
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        try {
                            ivMediaPreview.setImageURI(imageUri);
                            currentImagePath = saveUriToInternalStorage(imageUri);
                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

        // Button Click: Capture / Select Image
        btnCaptureImage.setOnClickListener(v -> showImageSelectionDialog());

        // Button Click: Save Note (UPDATED to get text from Spinner)
        btnSaveNote.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String desc = etDescription.getText().toString().trim();
            String date = etDate.getText().toString().trim();
            // Get the currently selected text from the dropdown!
            String priority = spinnerPriority.getSelectedItem().toString();

            if (title.isEmpty() || desc.isEmpty() || date.isEmpty()) {
                Toast.makeText(MainActivity.this, "Please fill all text fields", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean isInserted = dbHelper.insertNote(title, desc, currentImagePath, date, priority);

            if (isInserted) {
                Toast.makeText(MainActivity.this, "Note Saved Successfully!", Toast.LENGTH_SHORT).show();
                clearForm();
            } else {
                Toast.makeText(MainActivity.this, "Database Error", Toast.LENGTH_SHORT).show();
            }
        });

        // Button Click: View Notes
        btnViewNotes.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ViewNotesActivity.class);
            startActivity(intent);
        });

        // Check Notification Permission (Android 13+)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        // Run Background Worker (OneTime for screenshot demo)
        androidx.work.OneTimeWorkRequest instantRequest = new androidx.work.OneTimeWorkRequest.Builder(NoteWorker.class)
                .setInitialDelay(5, java.util.concurrent.TimeUnit.SECONDS)
                .build();
        androidx.work.WorkManager.getInstance(this).enqueue(instantRequest);
    }

    // --- Sensor Event Listener Math ---
    private final SensorEventListener sensorListener = new SensorEventListener() {
        @Override
        public void onSensorChanged(SensorEvent event) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            lastAcceleration = currentAcceleration;
            currentAcceleration = (float) Math.sqrt((double) (x * x + y * y + z * z));
            float delta = currentAcceleration - lastAcceleration;
            acceleration = acceleration * 0.9f + delta;

            if (acceleration > 0.5) {
                Toast.makeText(MainActivity.this, "Device motion detected", Toast.LENGTH_SHORT).show();
                clearForm();
            }
        }
        @Override
        public void onAccuracyChanged(Sensor sensor, int accuracy) {}
    };

    @Override
    protected void onResume() {
        super.onResume();
        if (sensorManager != null) {
            sensorManager.registerListener(sensorListener, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(sensorListener);
        }
    }

    // --- HELPER METHODS ---

    private void clearForm() {
        etTitle.setText("");
        etDescription.setText("");
        etDate.setText("");
        spinnerPriority.setSelection(0); // Resets dropdown to "Low"
        ivMediaPreview.setImageResource(android.R.drawable.ic_menu_camera);
        currentImagePath = "No Image";
    }

    private void showImageSelectionDialog() {
        String[] options = {"Take Photo", "Choose from Gallery"};
        new AlertDialog.Builder(this)
                .setTitle("Select Image Source")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, 100);
                        } else {
                            cameraLauncher.launch(new Intent(MediaStore.ACTION_IMAGE_CAPTURE));
                        }
                    } else {
                        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                        galleryLauncher.launch(intent);
                    }
                }).show();
    }

    private String saveImageToInternalStorage(Bitmap bitmapImage) {
        ContextWrapper cw = new ContextWrapper(getApplicationContext());
        File directory = cw.getDir("media_notes_images", Context.MODE_PRIVATE);
        File mypath = new File(directory, "note_img_" + System.currentTimeMillis() + ".jpg");
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(mypath);
            bitmapImage.compress(Bitmap.CompressFormat.JPEG, 100, fos);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { if (fos != null) fos.close(); } catch (Exception e) { e.printStackTrace(); }
        }
        return mypath.getAbsolutePath();
    }

    private String saveUriToInternalStorage(Uri uri) {
        try {
            ContextWrapper cw = new ContextWrapper(getApplicationContext());
            File directory = cw.getDir("media_notes_images", Context.MODE_PRIVATE);
            File mypath = new File(directory, "note_img_" + System.currentTimeMillis() + ".jpg");

            java.io.InputStream inputStream = getContentResolver().openInputStream(uri);
            java.io.FileOutputStream outputStream = new java.io.FileOutputStream(mypath);

            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
            outputStream.close();
            if (inputStream != null) inputStream.close();
            return mypath.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return "No Image";
        }
    }
}