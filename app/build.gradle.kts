plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.ilker.shieldfive"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.ilker.shieldfive"
        minSdk = 26
        targetSdk = 36
        versionCode = 6
        versionName = "1.5.0"
    }

    val uploadStoreFile = providers.environmentVariable("SHIELDFIVE_UPLOAD_KEYSTORE").orNull
    val uploadStorePassword = providers.environmentVariable("SHIELDFIVE_UPLOAD_STORE_PASSWORD").orNull
    val uploadKeyAlias = providers.environmentVariable("SHIELDFIVE_UPLOAD_KEY_ALIAS").orNull
    val uploadKeyPassword = providers.environmentVariable("SHIELDFIVE_UPLOAD_KEY_PASSWORD").orNull
    val hasUploadKey = listOf(
        uploadStoreFile,
        uploadStorePassword,
        uploadKeyAlias,
        uploadKeyPassword
    ).all { !it.isNullOrBlank() }

    signingConfigs {
        create("playUpload") {
            if (hasUploadKey) {
                storeFile = file(uploadStoreFile!!)
                storePassword = uploadStorePassword
                keyAlias = uploadKeyAlias
                keyPassword = uploadKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (hasUploadKey) {
                signingConfig = signingConfigs.getByName("playUpload")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.10.01")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
