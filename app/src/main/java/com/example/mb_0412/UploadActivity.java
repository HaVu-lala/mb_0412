package com.example.mb_0412;

import android.Manifest;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.util.Log;
import android.webkit.MimeTypeMap;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UploadActivity extends AppCompatActivity {

    private static final String TAG = "UploadActivity";

    private ImageView previewImage;
    private Button chooseFileButton;
    private Button uploadButton;

    private Uri selectedImageUri;

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    Glide.with(this).load(selectedImageUri).into(previewImage);
                    uploadButton.setEnabled(true);
                }
            });

    private final ActivityResultLauncher<String> requestPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    openImageChooser();
                } else {
                    Toast.makeText(this, "Permission denied to read your storage.", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload);

        previewImage = findViewById(R.id.preview_image);
        chooseFileButton = findViewById(R.id.choose_file_button);
        uploadButton = findViewById(R.id.upload_button);

        uploadButton.setEnabled(false);

        chooseFileButton.setOnClickListener(v -> checkAndRequestPermission());

        uploadButton.setOnClickListener(v -> uploadImage());
    }

    private void checkAndRequestPermission() {
        String permission;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permission = Manifest.permission.READ_MEDIA_IMAGES;
        } else {
            permission = Manifest.permission.READ_EXTERNAL_STORAGE;
        }

        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            openImageChooser();
        } else {
            requestPermissionLauncher.launch(permission);
        }
    }

    private void openImageChooser() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    private void uploadImage() {
        if (selectedImageUri == null) {
            Toast.makeText(this, "Vui lòng chọn một ảnh", Toast.LENGTH_SHORT).show();
            return;
        }

        File file;
        try {
            file = createTempFileFromUri(this, selectedImageUri);
        } catch (IOException e) {
            Log.e(TAG, "Failed to create temp file", e);
            Toast.makeText(this, "Không thể tạo file tạm để upload.", Toast.LENGTH_SHORT).show();
            return;
        }

        String mimeType = getMimeType(selectedImageUri);
        RequestBody requestBody = RequestBody.create(MediaType.parse(mimeType != null ? mimeType : "image/*"), file);
        
        // *** FIX: Changed "avatar" to "images" to match the server's expectation ***
        MultipartBody.Part imagePart = MultipartBody.Part.createFormData("images", file.getName(), requestBody);
        
        RequestBody idBody = RequestBody.create(MediaType.parse("text/plain"), "12");
        RequestBody username = RequestBody.create(MediaType.parse("text/plain"), "nglien");

        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        Call<ResponseBody> call = apiService.uploadImage(idBody, username, imagePart);

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        String responseString = response.body().string();
                        Log.d(TAG, "Server Response: " + responseString);

                        // Remove HTML tags that might be prepended to the JSON
                        if (responseString.contains("{")) {
                            responseString = responseString.substring(responseString.indexOf("{"));
                        }

                        JsonObject jsonObject = JsonParser.parseString(responseString).getAsJsonObject();
                        String imageUrl = "";

                        // Your server returns the URL in result[0].name
                        if (jsonObject.has("result") && jsonObject.get("result").isJsonArray() && jsonObject.get("result").getAsJsonArray().size() > 0) {
                             JsonObject firstResult = jsonObject.get("result").getAsJsonArray().get(0).getAsJsonObject();
                             if (firstResult.has("name")) {
                                // You need to construct the full URL here
                                String imageName = firstResult.get("name").getAsString();
                                // Replace with your actual server base URL
                                imageUrl = "http://your-server-ip/appfoods/images/" + imageName; 
                             }
                        }

                        if (!imageUrl.isEmpty()) {
                            Toast.makeText(UploadActivity.this, "Upload thành công!", Toast.LENGTH_SHORT).show();
                            Intent resultIntent = new Intent();
                            resultIntent.putExtra("IMAGE_URL", imageUrl);
                            setResult(RESULT_OK, resultIntent);
                        } else {
                            Log.e(TAG, "Image URL not found in JSON response");
                            Toast.makeText(UploadActivity.this, "Không thể lấy URL ảnh từ server.", Toast.LENGTH_SHORT).show();
                            setResult(RESULT_CANCELED);
                        }

                    } catch (Exception e) { // Catch broader exceptions
                        Log.e(TAG, "Error parsing server response", e);
                        Toast.makeText(UploadActivity.this, "Lỗi đọc phản hồi từ server.", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_CANCELED);
                    }
                } else {
                    try {
                        String errorBody = response.errorBody() != null ? response.errorBody().string() : "Response code: " + response.code();
                        Log.e(TAG, "Upload thất bại: " + errorBody);
                        Toast.makeText(UploadActivity.this, "Upload thất bại.", Toast.LENGTH_SHORT).show();
                    } catch (IOException e) {
                        Log.e(TAG, "Error reading error body", e);
                    }
                    setResult(RESULT_CANCELED);
                }
                finish();
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Log.e(TAG, "Upload error: ", t);
                Toast.makeText(UploadActivity.this, "Lỗi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                setResult(RESULT_CANCELED);
                finish();
            }
        });
    }

    // ... (rest of the helper methods are the same) ...
    private File createTempFileFromUri(Context context, Uri uri) throws IOException {
        InputStream inputStream = context.getContentResolver().openInputStream(uri);
        if (inputStream == null) return null;
        String fileName = getFileName(context, uri);
        File tempFile = new File(context.getCacheDir(), fileName);
        try (FileOutputStream outputStream = new FileOutputStream(tempFile)) {
            copyStream(inputStream, outputStream);
        }
        inputStream.close();
        return tempFile;
    }

    private String getFileName(Context context, Uri uri) {
        String result = null;
        if (ContentResolver.SCHEME_CONTENT.equals(uri.getScheme())) {
            try (Cursor cursor = context.getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (nameIndex != -1) {
                        result = cursor.getString(nameIndex);
                    }
                }
            }
        }
        if (result == null) {
            result = uri.getPath();
            if (result != null) {
                int cut = result.lastIndexOf('/');
                if (cut != -1) {
                    result = result.substring(cut + 1);
                }
            }
        }
        return (result != null) ? result : "temp_image.jpg";
    }

    private void copyStream(InputStream input, OutputStream output) throws IOException {
        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = input.read(buffer)) != -1) {
            output.write(buffer, 0, bytesRead);
        }
    }

    private String getMimeType(Uri uri) {
        ContentResolver cr = getContentResolver();
        return cr.getType(uri);
    }
}
