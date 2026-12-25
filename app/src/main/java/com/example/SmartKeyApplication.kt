package com.example

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp

class SmartKeyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            com.example.firebase.ensureFirebaseInitialized(this)
        } catch (e: Exception) {
            Log.e("SmartKeyApplication", "Firebase initialization failed.", e)
        }
    }
}
