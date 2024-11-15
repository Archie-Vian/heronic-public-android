package ru.axas.heronic.main

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ApplicationApp: Application() {

    override fun onCreate() {
        super.onCreate()
    }
}