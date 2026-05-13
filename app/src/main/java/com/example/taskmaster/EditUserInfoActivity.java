package com.example.taskmaster;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class EditUserInfoActivity extends AppCompatActivity {

    private EditText etUsername, etEmail;
    private Button btnSave, btnCancel;
    private TextView tvDisplayName;
    private ImageView ivProfileImage;
    private SharedPrefManager prefManager;

    // This handles the result when user picks a photo from gallery
    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_user_info);

        prefManager = new SharedPrefManager(this);

        // Find views
        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
        tvDisplayName = findViewById(R.id.tvDisplayName);
        ivProfileImage = findViewById(R.id.ivProfileImage);

        // Load current saved values
        String currentUsername = prefManager.getUsername();
        String currentEmail = prefManager.getEmail();
        etUsername.setText(currentUsername);
        etEmail.setText(currentEmail);
        tvDisplayName.setText(currentUsername);

        // Load saved profile image if exists
        loadProfileImage();

        // Setup image picker launcher
        // This opens the gallery and waits for user to pick a photo
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK
                            && result.getData() != null) {

                        Uri selectedImageUri = result.getData().getData();

                        if (selectedImageUri != null) {
                            // Save permission to keep accessing this image
                            getContentResolver().takePersistableUriPermission(
                                    selectedImageUri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                            );

                            // Save URI to SharedPreferences
                            prefManager.saveProfileImageUri(
                                    selectedImageUri.toString());

                            // Show image immediately
                            ivProfileImage.setImageURI(selectedImageUri);

                            Toast.makeText(this,
                                    "Profile photo updated!",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        // When user taps the profile image - open gallery
        ivProfileImage.setOnClickListener(v -> openGallery());

        // SAVE button
        btnSave.setOnClickListener(v -> {
            String newUsername = etUsername.getText().toString().trim();
            String newEmail = etEmail.getText().toString().trim();

            if (TextUtils.isEmpty(newUsername)) {
                etUsername.setError("Username cannot be empty");
                return;
            }

            prefManager.updateUserInfo(newUsername, newEmail);
            tvDisplayName.setText(newUsername);
            Toast.makeText(this, "Info updated!", Toast.LENGTH_SHORT).show();
            finish();
        });

        // CANCEL button
        btnCancel.setOnClickListener(v -> finish());
    }

    // Open the phone gallery to pick an image
    private void openGallery() {
        // Check permission first
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13 and above
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {

                // Ask for permission
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES},
                        100);
                return;
            }
        } else {
            // Android 12 and below
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                        100);
                return;
            }
        }

        // Permission granted - open gallery
        pickImageFromGallery();
    }

    private void pickImageFromGallery() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        imagePickerLauncher.launch(intent);
    }

    // Called after user accepts or denies permission
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults);
        if (requestCode == 100) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted now - open gallery
                pickImageFromGallery();
            } else {
                Toast.makeText(this,
                        "Permission needed to select photo",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Load the saved profile image
    private void loadProfileImage() {
        String savedUri = prefManager.getProfileImageUri();
        if (!savedUri.isEmpty()) {
            try {
                Uri imageUri = Uri.parse(savedUri);
                ivProfileImage.setImageURI(imageUri);
            } catch (Exception e) {
                // If image can't be loaded keep default orange circle
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        String currentUsername = prefManager.getUsername();
        etUsername.setText(currentUsername);
        etEmail.setText(prefManager.getEmail());
        tvDisplayName.setText(currentUsername);
    }
}