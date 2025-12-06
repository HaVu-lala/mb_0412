package com.example.mb_0412;

import android.util.Log;

import androidx.annotation.Nullable;

import org.json.JSONObject;

import java.io.File;
import java.io.IOException;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class CloudinaryUploader {
    private static final String TAG = "CloudinaryUploader";

    private final OkHttpClient client;
    private final String cloudName;
    private final String uploadPreset;

    public CloudinaryUploader(OkHttpClient client) {
        this.client = client;
        this.cloudName = BuildConfig.CLOUDINARY_CLOUD_NAME;
        this.uploadPreset = BuildConfig.CLOUDINARY_UPLOAD_PRESET;
    }

    @Nullable
    public String uploadImage(File file, String mimeType) {
        if (cloudName == null || cloudName.isEmpty() || uploadPreset == null || uploadPreset.isEmpty()) {
            Log.e(TAG, "Cloudinary config missing: set CLOUDINARY_CLOUD_NAME and CLOUDINARY_UPLOAD_PRESET in BuildConfig");
            return null;
        }
        String url = "https://api.cloudinary.com/v1_1/" + cloudName + "/image/upload";
        RequestBody fileBody = RequestBody.create(MediaType.parse(mimeType != null ? mimeType : "image/*"), file);
        MultipartBody requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", file.getName(), fileBody)
                .addFormDataPart("upload_preset", uploadPreset)
                .build();
        Request request = new Request.Builder()
                .url(url)
                .post(requestBody)
                .build();
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                Log.e(TAG, "Cloudinary upload failed: code=" + response.code());
                return null;
            }
            String body = response.body() != null ? response.body().string() : "";
            JSONObject json = new JSONObject(body);
            // Cloudinary trả về "secure_url" hoặc "url"
            return json.optString("secure_url", json.optString("url", null));
        } catch (IOException e) {
            Log.e(TAG, "Cloudinary upload IO error", e);
            return null;
        } catch (Exception e) {
            Log.e(TAG, "Cloudinary upload parse error", e);
            return null;
        }
    }
}

