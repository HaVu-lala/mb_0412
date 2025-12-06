plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.mb_0412"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.example.mb_0412"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "PROFILE_UPDATE_ENDPOINT", "\"updateprofile.php\"")
        buildConfigField("String", "CLOUDINARY_CLOUD_NAME", "\"your_cloud_name\"")
        buildConfigField("String", "CLOUDINARY_UPLOAD_PRESET", "\"your_upload_preset\"")
        buildConfigField("boolean", "ENABLE_PROFILE_UPDATE", "false")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // Network & Retrofit
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    // OkHttp core & logging
    implementation("com.squareup.okhttp3:okhttp:4.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.11.0")
    //Gson
    implementation("com.google.code.gson:gson:2.10.1")
    //load ảnh với Glide
    implementation("com.github.bumptech.glide:glide:4.14.2")
    annotationProcessor("com.github.bumptech.glide:compiler:4.14.2")
    // Realtime Socket.IO
    implementation("io.socket:socket.io-client:2.1.0") {
        exclude(group = "org.json", module = "json")
    }
    // Cloudinary (optional upload) - TODO: thêm lại với phiên bản/phối kho lưu trữ phù hợp nếu cần
    // implementation("com.cloudinary:cloudinary-android:1.31.0")

    implementation("de.hdodenhof:circleimageview:3.1.0")
}