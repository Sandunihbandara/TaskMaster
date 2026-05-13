package com.example.taskmaster;
import android.net.Uri;
import android.widget.ImageView;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class UserInfoActivity extends AppCompatActivity {

    private SharedPrefManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_info);

        prefManager = new SharedPrefManager(this);


        TextView tvUsername = findViewById(R.id.tvUsername);
        TextView tvEmail = findViewById(R.id.tvEmail);
        TextView tvDisplayName = findViewById(R.id.tvDisplayName);
        // Load profile image
        ImageView ivProfileImage = findViewById(R.id.ivProfileImage);
        loadProfileImage(ivProfileImage);
        TextView tvEditInfo = findViewById(R.id.tvEditInfo);
        Button btnLogout = findViewById(R.id.btnLogout);


        tvUsername.setText(prefManager.getUsername());
        tvEmail.setText(prefManager.getEmail().isEmpty() ? "No email set" : prefManager.getEmail());
        tvDisplayName.setText(prefManager.getUsername());



        tvEditInfo.setOnClickListener(v -> {
            startActivity(new Intent(this, EditUserInfoActivity.class));
        });

        btnLogout.setOnClickListener(v -> {
            prefManager.setLoggedIn(false);
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finishAffinity();
        });


    }
// ONRESUME AND LOAD LATEST DATA
    @Override
    protected void onResume() {
        super.onResume();
        TextView tvUsername = findViewById(R.id.tvUsername);
        TextView tvEmail = findViewById(R.id.tvEmail);
        TextView tvDisplayName = findViewById(R.id.tvDisplayName);
        tvUsername.setText(prefManager.getUsername());
        tvEmail.setText(prefManager.getEmail());
        tvDisplayName.setText(prefManager.getUsername());

    }

    // Load profile image from saved URI
    private void loadProfileImage(ImageView ivProfileImage) {
        String savedUri = prefManager.getProfileImageUri();
        if (!savedUri.isEmpty()) {
            try {
                Uri imageUri = Uri.parse(savedUri);
                ivProfileImage.setImageURI(imageUri);
            } catch (Exception e) {
                // Keep default if image fails
            }
        }
    }
}