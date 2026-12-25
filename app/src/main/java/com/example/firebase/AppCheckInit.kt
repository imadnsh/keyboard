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
import java.util.UUID

private const val TAG = "AppCheckInit"

private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val TOKEN_STORE_PREFIX = "com.google.firebase.appcheck.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val BRIDGE_PREFS_NAME = "smartkey_appcheck_bridge"
private const val CUSTOM_TOKEN_PREF = "smartkey_custom_appcheck_token"
private const val RUNNER_TOKEN_PREF = "smartkey_runner_appcheck_token"
private const val PROVIDER_MODE_PREF = "smartkey_provider_mode"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

private val DEBUG_TOKEN_UUID_REGEX = Regex(
    "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"
)

fun validateDebugToken(raw: String): String? {
    val cleaned = raw.trim()
    if (cleaned.isEmpty()) return null
    val invalidChars = cleaned.filterNot { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' || it == '-' }.toSet()
    if (invalidChars.isNotEmpty()) {
        val hint = if (invalidChars.any { it == 'l' || it == 'I' || it == 'i' }) {
            " (غالباً كتبت حرف l بدل الرقم 1)"
        } else if (invalidChars.any { it == 'O' || it == 'o' }) {
            " (غالباً كتبت حرف O بدل الرقم 0)"
        } else {
            ""
        }
        return "حرف غير صالح في التوكن: ${invalidChars.joinToString(", ")}$hint — التوكن يقبل فقط الأرقام 0-9 والحروف a-f والشرطات (-)."
    }
    if (!DEBUG_TOKEN_UUID_REGEX.matches(cleaned)) {
        return "صيغة التوكن غير مكتملة — يجب أن تكون بصيغة UUID (مثل 8-4-4-4-12)."
    }
    return null
}

fun suggestFixedDebugToken(raw: String): String? {
    val trimmed = raw.trim().replace(" ", "")
    if (trimmed.isEmpty()) return null
    val fixed = trimmed
        .replace('l', '1')
        .replace('I', '1')
        .replace('i', '1')
        .replace('O', '0')
        .replace('o', '0')
    return if (fixed != trimmed && DEBUG_TOKEN_UUID_REGEX.matches(fixed)) fixed else null
}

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
    if (!UserManagerCompat.isUserUnlocked(appCtx)) {
        return AppCheckBridgeStatus(activeMode = "Direct Boot Locked", activeToken = null, customToken = null)
    }
    var foundToken: String? = null
    var customTok: String? = null
    var currentMode = "Debug Token Bridge (تلقائي)"
    try {
        ensureFirebaseInitialized(appCtx)
        val customPrefs = appCtx.getSharedPreferences(BRIDGE_PREFS_NAME, Context.MODE_PRIVATE)
        customTok = customPrefs.getString(CUSTOM_TOKEN_PREF, null)?.trim()?.takeIf { it.isNotBlank() }
        val runnerTok = customPrefs.getString(RUNNER_TOKEN_PREF, null)?.trim()?.takeIf { it.isNotBlank() }
        val mode = customPrefs.getString(PROVIDER_MODE_PREF, "DEBUG")

        var fbToken: String? = null
        if (FirebaseApp.getApps(appCtx).isNotEmpty()) {
            val persistenceKey = FirebaseApp.getInstance().persistenceKey
            val prefs = appCtx.getSharedPreferences("$DEBUG_STORE_PREFIX$persistenceKey", Context.MODE_PRIVATE)
            fbToken = prefs.getString(DEBUG_SECRET_KEY, null)?.trim()?.takeIf { it.isNotBlank() }
        }

        foundToken = customTok ?: runnerTok ?: fbToken

        currentMode = if (mode == "RECAPTCHA" && !BuildConfig.DEBUG) {
            "reCAPTCHA v3 Enterprise"
        } else if (customTok != null) {
            "Debug Token مخصص (يدوي)"
        } else {
            "Debug Token Bridge (تلقائي)"
        }
    } catch (e: Exception) {
        Log.w(TAG, "Error reading App Check debug token", e)
    }
    return AppCheckBridgeStatus(
        activeMode = currentMode,
        activeToken = foundToken,
        customToken = customTok
    )
}

fun setAppCheckProviderMode(context: Context, mode: String) {
    val appCtx = context.applicationContext
    if (!UserManagerCompat.isUserUnlocked(appCtx)) return
    val effectiveMode = if (BuildConfig.DEBUG) "DEBUG" else mode
    try {
        val customPrefs = appCtx.getSharedPreferences(BRIDGE_PREFS_NAME, Context.MODE_PRIVATE)
        customPrefs.edit().putString(PROVIDER_MODE_PREF, effectiveMode).commit()
        appCheckConfigured = false
        configureAppCheck(appCtx, null)
    } catch (e: Exception) {
        Log.e(TAG, "Failed to update App Check provider mode to $effectiveMode", e)
    }
}

fun applyCustomDebugToken(context: Context, token: String) {
    val appCtx = context.applicationContext
    val cleaned = token.trim()
    if (!UserManagerCompat.isUserUnlocked(appCtx) || cleaned.isEmpty()) return
    try {
        ensureFirebaseInitialized(appCtx)
        val customPrefs = appCtx.getSharedPreferences(BRIDGE_PREFS_NAME, Context.MODE_PRIVATE)
        customPrefs.edit()
            .putString(CUSTOM_TOKEN_PREF, cleaned)
            .putString(PROVIDER_MODE_PREF, "DEBUG")
            .commit()

        val persistenceKey = FirebaseApp.getInstance().persistenceKey
        val prefs = appCtx.getSharedPreferences("$DEBUG_STORE_PREFIX$persistenceKey", Context.MODE_PRIVATE)
        prefs.edit().putString(DEBUG_SECRET_KEY, cleaned).commit()
        // Clear any previously cached/rejected App Check token so the new secret is used immediately
        appCtx.getSharedPreferences("$TOKEN_STORE_PREFIX$persistenceKey", Context.MODE_PRIVATE)
            .edit().clear().commit()

        // Always install DebugAppCheckProviderFactory for debug tokens (works in both Debug and Release APKs)
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
            DebugAppCheckProviderFactory.getInstance()
        )
        appCheckConfigured = true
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
        customPrefs.edit()
            .remove(CUSTOM_TOKEN_PREF)
            .putString(PROVIDER_MODE_PREF, "DEBUG")
            .commit()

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
        appCtx.getSharedPreferences("$TOKEN_STORE_PREFIX$persistenceKey", Context.MODE_PRIVATE)
            .edit().clear().commit()

        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
            DebugAppCheckProviderFactory.getInstance()
        )
        appCheckConfigured = true
        Log.d(TAG, "Reset App Check bridge to default state.")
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

        val persistenceKey = FirebaseApp.getInstance().persistenceKey
        val fbPrefs = appCtx.getSharedPreferences(
            "$DEBUG_STORE_PREFIX$persistenceKey",
            Context.MODE_PRIVATE
        )

        // Tier 1: Intent Extra Capture
        val intentToken = (
            intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
                ?: intent?.getStringExtra("debug_token")
                ?: intent?.getStringExtra("DEBUG_TOKEN")
                ?: intent?.getStringExtra("FIREBASE_DEBUG_TOKEN")
        )?.trim()?.takeIf { it.isNotBlank() }

        val customPrefs = appCtx.getSharedPreferences(BRIDGE_PREFS_NAME, Context.MODE_PRIVATE)
        if (intentToken != null) {
            customPrefs.edit().putString(RUNNER_TOKEN_PREF, intentToken).commit()
            fbPrefs.edit().putString(DEBUG_SECRET_KEY, intentToken).commit()
            Log.d(TAG, "Captured and committed authoritative debug token from Intent extra.")
        }

        // Tier 2: Persistent Bridge Storage
        val customToken = customPrefs.getString(CUSTOM_TOKEN_PREF, null)?.trim()?.takeIf { it.isNotBlank() }
        val runnerToken = customPrefs.getString(RUNNER_TOKEN_PREF, null)?.trim()?.takeIf { it.isNotBlank() }
        val fbStoredToken = fbPrefs.getString(DEBUG_SECRET_KEY, null)?.trim()?.takeIf { it.isNotBlank() }

        // In debug mode or whenever a runner intent token is present, prioritize it
        val effectiveDebugToken = if (intentToken != null) {
            intentToken
        } else {
            customToken ?: runnerToken ?: fbStoredToken ?: run {
                val generated = UUID.randomUUID().toString()
                customPrefs.edit().putString(RUNNER_TOKEN_PREF, generated).commit()
                generated
            }
        }

        val providerMode = customPrefs.getString(PROVIDER_MODE_PREF, "DEBUG")

        if (providerMode == "RECAPTCHA" && !BuildConfig.DEBUG && customToken == null) {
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
                    return
                } catch (e: Exception) {
                    Log.w(TAG, "reCAPTCHA App Check failed, falling back to Debug provider", e)
                }
            }
        }

        // Tier 3 & Default: Synchronously persist the debug secret and install DebugAppCheckProviderFactory
        fbPrefs.edit()
            .putString(DEBUG_SECRET_KEY, effectiveDebugToken)
            .commit()

        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
            DebugAppCheckProviderFactory.getInstance()
        )
        appCheckConfigured = true
        Log.d(TAG, "DebugAppCheckProviderFactory installed with persistent token.")
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}
