plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("com.google.gms.google-services")
}

// Reads release-signing secrets from local.properties (gitignored - never
// committed). CI/other machines would need their own local.properties with
// these same keys, or you switch to env-var-based secrets for CI later.
val localProperties = java.util.Properties().apply {
    val localPropsFile = rootProject.file("local.properties")
    if (localPropsFile.exists()) {
        load(localPropsFile.inputStream())
    }
}

android {
    namespace = "com.studynotes.assistant"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.studynotes.assistant"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }

    signingConfigs {
        create("release") {
            val storeFilePath = localProperties.getProperty("RELEASE_STORE_FILE")
            if (storeFilePath != null) {
                storeFile = file(storeFilePath)
                storePassword = localProperties.getProperty("RELEASE_STORE_PASSWORD")
                keyAlias = localProperties.getProperty("RELEASE_KEY_ALIAS")
                keyPassword = localProperties.getProperty("RELEASE_KEY_PASSWORD")
            }
            // If RELEASE_STORE_FILE isn't set (e.g. fresh checkout without
            // local.properties configured yet), this signingConfig is left
            // empty - release builds will just fail signing until you add
            // your keystore details, rather than silently using debug keys.
        }
    }

    buildTypes {
        debug {
            // Local dev: emulator -> host machine's localhost via the
            // special 10.0.2.2 alias. Uvicorn must be running with
            // `--host 0.0.0.0` on your machine for this to be reachable.
            buildConfigField("String", "API_BASE_URL", "\"http://10.0.2.2:8000/\"")
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
            // Production: real deployed backend on Render.
            buildConfigField("String", "API_BASE_URL", "\"https://study-notes-rag-cku8.onrender.com/\"")
        }
    }
}

dependencies {
    // Compose + core
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.1")

    // Navigation (Compose) - single-activity architecture, no Fragments
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // ViewModel (MVVM)
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.1")

    // Networking - Retrofit + OkHttp
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Icons (matches lucide-react style used on web, via Material Icons Extended)
    implementation("androidx.compose.material:material-icons-extended")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")

    // Firebase Auth (BoM manages versions for all firebase-* libs)
    implementation(platform("com.google.firebase:firebase-bom:33.1.2"))
    implementation("com.google.firebase:firebase-auth")

    // Google Sign-In via Credential Manager (current recommended API,
    // replaces the deprecated GoogleSignInClient)
    implementation("androidx.credentials:credentials:1.3.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
