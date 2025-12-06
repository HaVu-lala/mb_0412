package com.example.mb_0412;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;

public class ProfileActivity extends AppCompatActivity {

    private ImageView imgAvatar;
    private TextView tvId, tvUsername, tvName, tvEmail, tvGender;
    private Button btnEditProfile, btnLogout;

    private final ActivityResultLauncher<Intent> uploadLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    String imageUrl = result.getData().getStringExtra("IMAGE_URL");
                    if (imageUrl != null && !imageUrl.isEmpty()) {
                        Glide.with(this)
                                .load(imageUrl)
                                .diskCacheStrategy(DiskCacheStrategy.NONE)
                                .skipMemoryCache(true)
                                .into(imgAvatar);
                    } else {
                        Toast.makeText(this, "Không nhận được URL ảnh mới.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(this, "Upload ảnh thất bại hoặc đã bị hủy.", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<Intent> editProfileLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    tvName.setText(result.getData().getStringExtra("EXTRA_NAME"));
                    tvEmail.setText(result.getData().getStringExtra("EXTRA_EMAIL"));
                    tvGender.setText(result.getData().getStringExtra("EXTRA_GENDER"));
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        imgAvatar = findViewById(R.id.img_avatar);
        tvId = findViewById(R.id.tv_id);
        tvUsername = findViewById(R.id.tv_username);
        tvName = findViewById(R.id.tv_name);
        tvEmail = findViewById(R.id.tv_email);
        tvGender = findViewById(R.id.tv_gender);
        btnEditProfile = findViewById(R.id.btn_edit_profile);
        btnLogout = findViewById(R.id.btn_logout);

        loadInitialData();

        imgAvatar.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, UploadActivity.class);
            uploadLauncher.launch(intent);
        });

        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, EditProfileActivity.class);
            intent.putExtra("EXTRA_NAME", tvName.getText().toString());
            intent.putExtra("EXTRA_EMAIL", tvEmail.getText().toString());
            intent.putExtra("EXTRA_GENDER", tvGender.getText().toString());
            editProfileLauncher.launch(intent);
        });

        btnLogout.setOnClickListener(v -> {
            // Handle logout
        });
    }

    private void loadInitialData() {
        tvId.setText("12");
        tvUsername.setText("nglien");
        tvName.setText("Nguyễn Thị Diệu Liên");
        tvEmail.setText("dieulien2005@gmail.com");
        tvGender.setText("Nữ");
    }
}
