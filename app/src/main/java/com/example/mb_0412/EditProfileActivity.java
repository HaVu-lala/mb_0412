package com.example.mb_0412;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class EditProfileActivity extends AppCompatActivity {

    private EditText etName, etEmail, etGender;
    private Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        etGender = findViewById(R.id.et_gender);
        btnSave = findViewById(R.id.btn_save);

        // Get data from ProfileActivity
        Intent intent = getIntent();
        etName.setText(intent.getStringExtra("EXTRA_NAME"));
        etEmail.setText(intent.getStringExtra("EXTRA_EMAIL"));
        etGender.setText(intent.getStringExtra("EXTRA_GENDER"));

        btnSave.setOnClickListener(v -> saveProfile());
    }

    private void saveProfile() {
        // In a real app, you would save this to a server.
        // For this example, we'll just pass the data back.

        String newName = etName.getText().toString();
        String newEmail = etEmail.getText().toString();
        String newGender = etGender.getText().toString();

        // Simulate a successful save
        Toast.makeText(this, "Chỉnh sửa thành công", Toast.LENGTH_SHORT).show();

        // Create an intent to return the new data
        Intent resultIntent = new Intent();
        resultIntent.putExtra("EXTRA_NAME", newName);
        resultIntent.putExtra("EXTRA_EMAIL", newEmail);
        resultIntent.putExtra("EXTRA_GENDER", newGender);
        setResult(Activity.RESULT_OK, resultIntent);
        finish(); // Close this activity and return to ProfileActivity
    }
}
