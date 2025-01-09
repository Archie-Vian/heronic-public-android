plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.kapt)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "ru.axas.heronic"
    compileSdk = 34

    defaultConfig {
        applicationId = "ru.axas.heronic"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables.useSupportLibrary = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
//            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    kotlinOptions {
        jvmTarget = "1.8"
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.1"
    }

    packaging {
        resources.excludes.apply {
            add("META-INF/LICENSE")
            add("META-INF/*.properties")
            add("META-INF/AL2.0")
            add("META-INF/LGPL2.1")
        }
    }
}

dependencies {
    // Accompanist
    implementation(libs.accompanist.permissions)

    // Calendar
    implementation(libs.calendar)

    // Coil
    implementation(libs.coil.compose)
    implementation(libs.coil.svg)

    // ConstraintLayout
    implementation(libs.constraintlayout.compose)

    // Compose
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    debugImplementation(libs.compose.ui.tooling)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.activity.compose)

    // Core
    implementation(libs.core.ktx)
    implementation(libs.lifecycle.runtime.ktx)

    // Google Maps
    implementation(libs.google.maps.compose)
    implementation(libs.google.android.maps.utils)
    implementation(libs.google.play.services.maps)
    implementation(libs.google.play.services.location)

    // Hilt (Dagger)
    kapt(libs.hilt.compiler)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation)

    // Image (Compressor, Cropper, Picker)
    implementation(libs.image.compressor)
    implementation(libs.image.cropper)
    implementation(libs.image.picker)

    // Kotlin serialization
    implementation(libs.kotlin.serialization)

    // Media3
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.exoplayer.hls)
    implementation(libs.media3.exoplayer.dash)
    implementation(libs.media3.ui)

    // Navigation
    implementation(libs.navigation.compose)

    // Okhttp
    implementation(libs.okhttp)
    implementation(libs.logging.interceptor)

    // Pagin3
    implementation(libs.paging.compose)

    // Retrofit
    implementation(libs.retrofit)
    implementation(libs.converter.scalars)
    implementation(libs.converter.gson)

    // Splash
    implementation(libs.splash)

    // Storage
    implementation(libs.datastore.preferences)

    // Video Compressor (internal lib)
    implementation(projects.videoCompressor)

    // Video Trimmer (internal lib)
    implementation(projects.videoTrimmer)
}