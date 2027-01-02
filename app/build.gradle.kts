plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "vn.edu.hau.test"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "vn.edu.hau.sturee"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Cả nhóm ký bản debug bằng cùng một khóa (app/debug.keystore) để cài đè được lên nhau, không mất dữ liệu.
    // Đừng xóa hay thay file khóa này. Khóa chỉ để chạy thử, không dùng để phát hành app.
    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(libs.recyclerview)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}