package com.example.mb_0412;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface ApiService {

    // ... (các hàm khác giữ nguyên)

    @Multipart
    @POST(BuildConfig.PROFILE_UPDATE_ENDPOINT)
    Call<ResponseBody> uploadImage(
            @Part("id") RequestBody id,
            @Part("username") RequestBody username,
            // *** FIX: Changed parameter name to match server expectation ***
            @Part MultipartBody.Part images
    );

    @FormUrlEncoded
    @POST("update_profile.php") // Assuming this is the endpoint for text data
    Call<ResponseBody> updateProfile(
            @Field("id") String userId,
            @Field("name") String name,
            @Field("email") String email,
            @Field("gender") String gender
    );
}
