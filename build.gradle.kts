// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.jetbrains.kotlin.android) apply false
    val hilt = "2.48"
    val kotlin = "1.9.0"

    id ("org.jetbrains.kotlin.plugin.serialization") version kotlin apply false
    id ("com.google.dagger.hilt.android") version hilt apply false
}