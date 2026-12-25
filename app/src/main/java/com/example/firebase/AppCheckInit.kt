package com.example.firebase

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.os.UserManagerCompat
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"

private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val BRIDGE_PREFS_NAME = "smartkey_appcheck_bridge"
private const val CUSTOM_TOKEN_PREF = "smartkey_custom_appcheck_token"
private const val RUNNER_TOKEN_PREF = "smartkey_runner_appcheck_token"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

@Volatile
private var appCheckConfigured = false

data class AppCheckBridgeStatus(
    val activeMode: String,
    val activeToken: String?,
    val customToken: String?
)

fun ensureFirebaseInitialized(context: Context): FirebaseApp? {
    val appCtx = context.applicationContext
    if (FirebaseApp.getApps(appCtx).isNotEmpty()) {
        return FirebaseApp.getInstance()
    }
    return runCatching {
        FirebaseApp.initializeApp(appCtx)
    }.getOrNull() ?: runCatching {
        val options = FirebaseOptions.Builder()
            .setApplicationId("1:131390391808:android:6279a554da2db6ea32bae5")
            .setApiKey("AIzaSyDMoxkUzkMEdLU54FReHIDXydT1yoN2sYc")
            .setProjectId("gen-lang-client-0030011817")
            .setStorageBucket("gen-lang-client-0030011817.firebasestorage.app")
            .setGcmSenderId("131390391808")
            .build()
        FirebaseApp.initializeApp(appCtx, options)
    }.getOrNull()
}

fun ensureAppCheckConfigured(context: Context) {
    if (!appCheckConfigured) {
        configureAppCheck(context.applicationContext, null)
    }
}

fun getAppCheckBridgeStatus(context: Context): AppCheckBridgeStatus {
    val appCtx = context.applicationContext
    val mode = if (BuildConfig.DEBUG) "Debug Token (Runner / Local)" else "reCAPTCHA v3"
    var foundToken: String? = null
    var customTok: String? = null
    if (!UserManagerCompat.isUserUnlocked(appCtx)) {
        return AppCheckBridgeStatus(activeMode = mode, activeToken = null, customToken = null)
    }
    try {
        if (FirebaseApp.getApps(appCtx).isNotEmpty()) {
            val persistenceKey = FirebaseApp.getInstance().persistenceKey
            val prefs = appCtx.getSharedPreferences("$DEBUG_STORE_PREFIX$persistenceKey", Context.MODE_PRIVATE)
            foundToken = prefs.getString(DEBUG_SECRET_KEY, null)?.trim()?.takeIf { it.isNotBlank() }
        }
        val customPrefs = appCtx.getSharedPreferences(BRIDGE_PREFS_NAME, Context.MODE_PRIVATE)
        customTok = customPrefs.getString(CUSTOM_TOKEN_PREF, null)?.trim()?.takeIf { it.isNotBlank() }
        val runnerTok = customPrefs.getString(RUNNER_TOKEN_PREF, null)?.trim()?.takeIf { it.isNotBlank() }
        if (!customTok.isNullOrBlank()) {
            foundToken = customTok
        } else if (foundToken.isNullOrBlank() && !runnerTok.isNullOrBlank()) {
            foundToken = runnerTok
        }
    } catch (e: Exception) {
        Log.w(TAG, "Error reading App Check debug token", e)
    }
    return AppCheckBridgeStatus(
        activeMode = mode,
        activeToken = foundToken,
        customToken = customTok
    )
}

fun applyCustomDebugToken(context: Context, token: String) {
    val appCtx = context.applicationContext
    val cleaned = token.trim()
    if (!UserManagerCompat.isUserUnlocked(appCtx) || cleaned.isEmpty()) return
    try {
        ensureFirebaseInitialized(appCtx)
        val customPrefs = appCtx.getSharedPreferences(BRIDGE_PREFS_NAME, Context.MODE_PRIVATE)
        customPrefs.edit().putString(CUSTOM_TOKEN_PREF, cleaned).commit()

        val persistenceKey = FirebaseApp.getInstance().persistenceKey
        val prefs = appCtx.getSharedPreferences("$DEBUG_STORE_PREFIX$persistenceKey", Context.MODE_PRIVATE)
        prefs.edit().putString(DEBUG_SECRET_KEY, cleaned).commit()

        if (BuildConfig.DEBUG) {
            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            appCheckConfigured = true
        }
        Log.d(TAG, "Applied custom App Check debug token successfully.")
    } catch (e: Exception) {
        Log.e(TAG, "Failed to apply custom App Check token", e)
    }
}

fun resetAppCheckBridge(context: Context) {
    val appCtx = context.applicationContext
    if (!UserManagerCompat.isUserUnlocked(appCtx)) return
    try {
        val customPrefs = appCtx.getSharedPreferences(BRIDGE_PREFS_NAME, Context.MODE_PRIVATE)
        val runnerTok = customPrefs.getString(RUNNER_TOKEN_PREF, null)?.trim()?.takeIf { it.isNotBlank() }
        customPrefs.edit().remove(CUSTOM_TOKEN_PREF).commit()

        ensureFirebaseInitialized(appCtx)
        val persistenceKey = FirebaseApp.getInstance().persistenceKey
        val prefs = appCtx.getSharedPreferences("$DEBUG_STORE_PREFIX$persistenceKey", Context.MODE_PRIVATE)
        prefs.edit().apply {
            if (runnerTok != null) {
                putString(DEBUG_SECRET_KEY, runnerTok)
            } else {
                remove(DEBUG_SECRET_KEY)
            }
        }.commit()

        if (BuildConfig.DEBUG) {
            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            appCheckConfigured = true
        }
        Log.d(TAG, "Reset App Check bridge to default runner state.")
    } catch (e: Exception) {
        Log.e(TAG, "Failed to reset App Check bridge", e)
    }
}

fun configureAppCheck(context: Context, intent: Intent?) {
    val appCtx = context.applicationContext
    try {
        if (!UserManagerCompat.isUserUnlocked(appCtx)) {
            Log.w(TAG, "Device locked (Direct Boot); deferring App Check setup until unlock.")
            return
        }

        ensureFirebaseInitialized(appCtx)

        if (BuildConfig.DEBUG) {
            val intentToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)?.trim()?.takeIf { it.isNotBlank() }
            val customPrefs = appCtx.getSharedPreferences(BRIDGE_PREFS_NAME, Context.MODE_PRIVATE)
            if (intentToken != null) {
                customPrefs.edit().putString(RUNNER_TOKEN_PREF, intentToken).commit()
            }
            val customToken = customPrefs.getString(CUSTOM_TOKEN_PREF, null)?.trim()?.takeIf { it.isNotBlank() }
            val cachedRunnerToken = customPrefs.getString(RUNNER_TOKEN_PREF, null)?.trim()?.takeIf { it.isNotBlank() }
            val debugToken = customToken ?: intentToken ?: cachedRunnerToken

            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = FirebaseApp.getInstance().persistenceKey
                val prefs = appCtx.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                // CRITICAL: MUST use commit() instead of apply() so the secret is written
                // synchronously before DebugAppCheckProviderFactory reads it.
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                Log.d(TAG, "App Check debug secret configured successfully.")
            } else {
                Log.w(TAG, "No debug token found in Intent extra or bridge preferences.")
            }

            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            appCheckConfigured = true
            Log.d(TAG, "DebugAppCheckProviderFactory installed.")
        } else {
            val resId = appCtx.resources.getIdentifier(
                RECAPTCHA_SITE_KEY_RES,
                "string",
                appCtx.packageName
            )
            val siteKey = if (resId != 0) appCtx.getString(resId) else ""
            if (siteKey.isNotBlank()) {
                try {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                    )
                    appCheckConfigured = true
                    Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
                } catch (e: Exception) {
                    Log.w(TAG, "Recaptcha App Check failed, falling back to Debug provider", e)
                    try {
                        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                            DebugAppCheckProviderFactory.getInstance()
                        )
                        appCheckConfigured = true
                    } catch (ex: Exception) {
                        Log.e(TAG, "Fallback Debug provider also failed", ex)
                    }
                }
            } else {
                try {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        DebugAppCheckProviderFactory.getInstance()
                    )
                    appCheckConfigured = true
                    Log.d(TAG, "Fallback DebugAppCheckProviderFactory installed in release.")
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to install fallback App Check provider", e)
                }
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}
