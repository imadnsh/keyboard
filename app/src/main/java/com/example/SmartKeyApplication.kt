package com.example

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp

class SmartKeyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                val initialized = FirebaseApp.initializeApp(this)
                if (initialized == null) {
                    Log.e("SmartKeyApplication", "Firebase initialization returned null. Check google-services.json.")
                } else {
                    Log.i("SmartKeyApplication", "Firebase initialized.")
                }
            }
        } catch (e: Exception) {
            Log.e("SmartKeyApplication", "Firebase initialization failed.", e)
        }
    }
}
