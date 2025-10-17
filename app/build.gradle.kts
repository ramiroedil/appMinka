plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.kapt)
}

android {
    namespace = "com.example.likenotion"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.likenotion"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            buildConfigField("String", "BASE_URL", "\"https://0b31702fdfd6.ngrok-free.app/\"")
        }
        release {
            buildConfigField("String", "BASE_URL", "\"https://0b31702fdfd6.ngrok-free.app/\"")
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        buildConfig = true // BASE_URL
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    //core
    implementation(libs.kotlinx.coroutines.android)

    // compose ui
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.compose.material.icons.extended)

    // room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    kapt(libs.androidx.room.compiler)
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.serialization.json)

    // scanner
    implementation(libs.scanner)

    // picasso
    implementation(libs.picasso)

    // coil (nativo compose)
    implementation(libs.coil.compose)

    // WorkManager
    implementation(libs.work.runtime.ktx)

    // iText
    implementation("com.itextpdf.android:itext7-core-android:7.2.5")
    implementation("com.itextpdf.android:layout-android:7.2.5")

    implementation("androidx.security:security-crypto:1.1.0-alpha06")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // constraint layout
    implementation ("androidx.constraintlayout:constraintlayout-compose:1.0.1")

    //implementation("com.itextpdf:itext-core:8.0.2")
    //implementation("com.itextpdf:layout:8.0.2")

//    implementation("com.itextpdf:itext7-core:7.2.5")
//    implementation("com.itextpdf:layout:7.2.5")

    //hilt
    //implementation(libs.hilt.android)
    //ksp(libs.hilt.compiler)
    //implementation(libs.hilt.navigation.compose)
}