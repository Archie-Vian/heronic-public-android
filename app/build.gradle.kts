//import com.android.SdkConstants.FN_LOCAL_PROPERTIES
//import com.google.common.base.Charsets
//import org.jetbrains.kotlin.gradle.plugin.mpp.pm20.util.archivesName
//import java.io.FileInputStream
//import java.io.InputStreamReader
//import java.text.SimpleDateFormat
//import java.util.Locale
//import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
    id("kotlin-kapt")
    id("kotlinx-serialization")
    id("dagger.hilt.android.plugin")
}

android {
//    val passKey: String = gradleLocalProperties(rootDir).getProperty("license_key_password")
//    val mapKey: String = gradleLocalProperties(rootDir).getProperty("MAPS_API_KEY")
//    val analyticsKey: String = gradleLocalProperties(rootDir).getProperty("analytics_key")
//
//    signingConfigs {
//        getByName("debug") {}
//        create("release") {
//            storeFile = file("../Heronic.jks")
//            storePassword = passKey
//            keyPassword = passKey
//            keyAlias = "key0"
//        }
//    }

    namespace = "ru.axas.heronic"
    compileSdk = 34

    defaultConfig {
        applicationId = "ru.axas.heronic"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

//        signingConfig = signingConfigs.getByName("release")
//        testInstrumentationRunnerArguments.putAll(mapOf("leakcanary.FailTestOnLeakRunListener" to "listener"))
//        archivesName.convention(getNameFileForeConvention(applicationId, versionName))
//        manifestPlaceholders["MAPS_API_KEY"] = mapKey
//        buildConfigField("String", "ANALYTICS_KEY", "\"${analyticsKey}\"")
    }

    buildTypes {
//        getByName("release") {
//            proguardFiles("proguard-android-optimize.txt", "proguard-rules.pro")
//        }
//        getByName("debug") {
//            versionNameSuffix = "-DEBUG"
//        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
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
    implementation(libs.exoplayer.common)
    val retrofitVersion = "2.9.0"
    val okhttp3Version = "5.0.0-alpha.10"

    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.5.1")

    kapt("com.google.dagger:hilt-compiler:2.48")
    implementation("com.google.dagger:hilt-android:2.48")
    implementation("androidx.hilt:hilt-navigation-compose:1.0.0")

    implementation("com.squareup.retrofit2:retrofit:$retrofitVersion")
    implementation("com.squareup.retrofit2:converter-gson:$retrofitVersion")
    implementation("com.squareup.retrofit2:converter-scalars:$retrofitVersion")
    implementation("com.squareup.okhttp3:logging-interceptor:$okhttp3Version")
    implementation("com.squareup.okhttp3:okhttp:$okhttp3Version")

    implementation("com.google.maps.android:maps-compose:2.11.4")
    implementation("com.google.android.gms:play-services-maps:18.1.0")
    implementation("com.google.maps.android:android-maps-utils:3.5.3")
    implementation("com.google.android.gms:play-services-location:21.0.1")

    implementation("io.coil-kt:coil-compose:2.4.0")
    implementation("io.coil-kt:coil-svg:2.4.0")

    implementation("androidx.datastore:datastore-preferences:1.0.0")

    implementation("com.github.NicosNicolaou16:ImagePickerAndroid:2.0.16")

    //Calendar
    implementation("com.kizitonwose.calendar:compose:2.6.0")

    // AndroidX Media 3
    val mediaVersion = "1.4.1"
    implementation("androidx.media3:media3-exoplayer:$mediaVersion")
    implementation("androidx.media3:media3-exoplayer-hls:$mediaVersion")
    implementation("androidx.media3:media3-ui:$mediaVersion")

    // Image Cropper
    implementation("com.vanniktech:android-image-cropper:4.5.0")

    // New Video Trimmer
//    implementation("com.github.a914-gowtham:android-video-trimmer:1.7.19")

    // Video Trimmer (internal lib)
    implementation(project(":video_trimmer"))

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
}

//fun gradleLocalProperties(projectRootDir: File): Properties {
//    val properties = Properties()
//    val localProperties = File(projectRootDir, FN_LOCAL_PROPERTIES)
//
//    if (localProperties.isFile) {
//        InputStreamReader(FileInputStream(localProperties), Charsets.UTF_8).use { reader ->
//            properties.load(reader)
//        }
//    }
//    return properties
//}
//
//fun getNameFileForeConvention(namespace: String?, version: String?): String {
//    val dateName = SimpleDateFormat("yy_MM_dd-HH", Locale("ru", "RU"))
//        .format(System.currentTimeMillis())
//    val versionName = (version ?: "").replace(".", "_")
//    var minNameSpace = namespace ?: ""
//    minNameSpace = minNameSpace.substring(minNameSpace.lastIndexOf(".") + 1)
//    minNameSpace = minNameSpace.replace(".", "_")
//    return "app_${minNameSpace}_${dateName}-${versionName}"
//}