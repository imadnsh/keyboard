package com.example.firebase

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.os.UserManagerCompat
import com.example.BuildConfig
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.appcheck.AppCheckProvider
import com.google.firebase.appcheck.AppCheckProviderFactory
import com.google.firebase.appcheck.AppCheckToken
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.UUID
import java.util.concurrent.Executors

private const val TAG = "AppCheckInit"

private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val TOKEN_STORE_PREFIX = "com.google.firebase.appcheck.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val BRIDGE_PREFS_NAME = "smartkey_appcheck_bridge"
private const val CUSTOM_TOKEN_PREF = "smartkey_custom_appcheck_token"
private const val RUNNER_TOKEN_PREF = "smartkey_runner_appcheck_token"
private const val TOKEN_SOURCE_PREF = "smartkey_token_source"
private const val PROVIDER_MODE_PREF = "smartkey_provider_mode"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

private val tokenExchangeExecutor = Executors.newSingleThreadExecutor()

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
    val customToken: String?,
    val tokenSource: String = ""
)

private class LiveDebugAppCheckToken(
    private val tokenValue: String,
    private val expireTimeMillisValue: Long
) : AppCheckToken() {
    override fun getToken(): String = tokenValue
    override fun getExpireTimeMillis(): Long = expireTimeMillisValue
}

/**
 * Custom AppCheckProvider that reads the latest debug secret dynamically at exchange time.
 * Works around DebugAppCheckProviderFactory.getInstance() returning a process-wide singleton
 * whose debugSecretTask is frozen for the lifetime of the app process.
 */
private class LiveDebugAppCheckProvider(
    private val appContext: Context,
    private val firebaseApp: FirebaseApp,
    private val secretProvider: () -> String?
) : AppCheckProvider {

    override fun getToken(): Task<AppCheckToken> = exchange(limitedUse = false)

    override fun getLimitedUseToken(): Task<AppCheckToken> = exchange(limitedUse = true)

    private fun exchange(limitedUse: Boolean): Task<AppCheckToken> {
        return Tasks.call(tokenExchangeExecutor) {
            val secret = secretProvider()?.trim().orEmpty()
            if (secret.isEmpty()) {
                throw IllegalStateException("App Check debug token is empty.")
            }
            val options = firebaseApp.options
            val projectNumber = options.gcmSenderId.orEmpty()
            val appId = options.applicationId
            val apiKey = options.apiKey
            if (projectNumber.isBlank() || appId.isBlank() || apiKey.isBlank()) {
                throw IllegalStateException("Firebase options missing projectNumber/appId/apiKey.")
            }
            val url = URL(
                "https://firebaseappcheck.googleapis.com/v1/projects/$projectNumber/apps/$appId:exchangeDebugToken?key=$apiKey"
            )
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 12_000
                readTimeout = 12_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("X-Android-Package", appContext.packageName)
                getAndroidCertSha1(appContext)?.let { cert ->
                    setRequestProperty("X-Android-Cert", cert)
                }
            }
            try {
                val payload = JSONObject().apply {
                    put("debugToken", secret)
                    if (limitedUse) put("limited_use", true)
                }.toString()
                conn.outputStream.use { os ->
                    os.write(payload.toByteArray(Charsets.UTF_8))
                }
                val status = conn.responseCode
                val stream = if (status in 200..299) conn.inputStream else conn.errorStream
                val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                if (status !in 200..299) {
                    val serverMsg = runCatching {
                        JSONObject(body).optJSONObject("error")?.optString("message").orEmpty()
                    }.getOrDefault("").ifBlank { body.take(180) }
                    Log.e(TAG, "exchangeDebugToken failed HTTP $status: $serverMsg")
                    throw IllegalStateException("App Check HTTP $status: $serverMsg")
                }
                val json = JSONObject(body)
                val appCheckJwt = json.getString("token")
                val ttlRaw = json.optString("ttl", "3600s")
                val ttlSeconds = ttlRaw.removeSuffix("s").toDoubleOrNull() ?: 3600.0
                val expireMs = System.currentTimeMillis() + (ttlSeconds * 1000.0).toLong()
                LiveDebugAppCheckToken(appCheckJwt, expireMs) as AppCheckToken
            } finally {
                conn.disconnect()
            }
        }
    }
}

private class LiveDebugAppCheckProviderFactory(
    private val appContext: Context,
    private val secretProvider: () -> String?
) : AppCheckProviderFactory {
    override fun create(firebaseApp: FirebaseApp): AppCheckProvider =
        LiveDebugAppCheckProvider(appContext.applicationContext, firebaseApp, secretProvider)
}

private fun getAndroidCertSha1(context: Context): String? = runCatching {
    val pm = context.packageManager
    val sigBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        info.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
    } else {
        @Suppress("DEPRECATION")
        val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
        @Suppress("DEPRECATION")
        info.signatures?.firstOrNull()?.toByteArray()
    } ?: return null
    val digest = MessageDigest.getInstance("SHA-1").digest(sigBytes)
    digest.joinToString("") { "%02X".format(it) }
}.getOrNull()

private fun readActiveDebugSecret(context: Context): String? {
    val appCtx = context.applicationContext
    val customPrefs = appCtx.getSharedPreferences(BRIDGE_PREFS_NAME, Context.MODE_PRIVATE)
    val customTok = customPrefs.getString(CUSTOM_TOKEN_PREF, null)?.trim()?.takeIf { it.isNotBlank() }
    val runnerTok = customPrefs.getString(RUNNER_TOKEN_PREF, null)?.trim()?.takeIf { it.isNotBlank() }
    val fbTok = if (FirebaseApp.getApps(appCtx).isNotEmpty()) {
        val pk = FirebaseApp.getInstance().persistenceKey
        appCtx.getSharedPreferences("$DEBUG_STORE_PREFIX$pk", Context.MODE_PRIVATE)
            .getString(DEBUG_SECRET_KEY, null)?.trim()?.takeIf { it.isNotBlank() }
    } else null
    return customTok ?: runnerTok ?: fbTok
}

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
    var sourceLabel = ""
    var currentMode = "Debug Token Bridge (تلقائي)"
    try {
        ensureFirebaseInitialized(appCtx)
        val customPrefs = appCtx.getSharedPreferences(BRIDGE_PREFS_NAME, Context.MODE_PRIVATE)
        customTok = customPrefs.getString(CUSTOM_TOKEN_PREF, null)?.trim()?.takeIf { it.isNotBlank() }
        val runnerTok = customPrefs.getString(RUNNER_TOKEN_PREF, null)?.trim()?.takeIf { it.isNotBlank() }
        val savedSource = customPrefs.getString(TOKEN_SOURCE_PREF, "").orEmpty()
        val mode = customPrefs.getString(PROVIDER_MODE_PREF, "DEBUG")

        var fbToken: String? = null
        if (FirebaseApp.getApps(appCtx).isNotEmpty()) {
            val persistenceKey = FirebaseApp.getInstance().persistenceKey
            val prefs = appCtx.getSharedPreferences("$DEBUG_STORE_PREFIX$persistenceKey", Context.MODE_PRIVATE)
            fbToken = prefs.getString(DEBUG_SECRET_KEY, null)?.trim()?.takeIf { it.isNotBlank() }
        }

        foundToken = customTok ?: runnerTok ?: fbToken

        sourceLabel = when {
            customTok != null -> "إدخال يدوي (Custom)"
            savedSource == "INTENT" -> "Intent من الرانر (Runner)"
            savedSource == "GENERATED" -> "توليد عشوائي محلي (غير مسجّل)"
            savedSource == "FB_STORE" -> "مخزن Firebase المحلي"
            else -> "غير محدد"
        }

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
        customToken = customTok,
        tokenSource = sourceLabel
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
            .putString(TOKEN_SOURCE_PREF, "CUSTOM")
            .putString(PROVIDER_MODE_PREF, "DEBUG")
            .commit()

        val persistenceKey = FirebaseApp.getInstance().persistenceKey
        val prefs = appCtx.getSharedPreferences("$DEBUG_STORE_PREFIX$persistenceKey", Context.MODE_PRIVATE)
        prefs.edit().putString(DEBUG_SECRET_KEY, cleaned).commit()
        // Clear any previously cached/rejected App Check token so the new secret is used immediately
        appCtx.getSharedPreferences("$TOKEN_STORE_PREFIX$persistenceKey", Context.MODE_PRIVATE)
            .edit().clear().commit()

        // Use LiveDebugAppCheckProviderFactory so the new secret takes effect immediately without killing the process
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
            LiveDebugAppCheckProviderFactory(appCtx) { readActiveDebugSecret(appCtx) }
        )
        appCheckConfigured = true
        Log.d(TAG, "Applied custom App Check debug token with live provider.")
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
            .putString(TOKEN_SOURCE_PREF, if (runnerTok != null) "INTENT" else "GENERATED")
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
            LiveDebugAppCheckProviderFactory(appCtx) { readActiveDebugSecret(appCtx) }
        )
        appCheckConfigured = true
        Log.d(TAG, "Reset App Check bridge with live provider.")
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
            customPrefs.edit()
                .putString(RUNNER_TOKEN_PREF, intentToken)
                .putString(TOKEN_SOURCE_PREF, "INTENT")
                .commit()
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
            when {
                customToken != null -> {
                    customPrefs.edit().putString(TOKEN_SOURCE_PREF, "CUSTOM").commit()
                    customToken
                }
                runnerToken != null -> runnerToken
                fbStoredToken != null -> {
                    customPrefs.edit().putString(TOKEN_SOURCE_PREF, "FB_STORE").commit()
                    fbStoredToken
                }
                else -> {
                    val generated = UUID.randomUUID().toString()
                    customPrefs.edit()
                        .putString(RUNNER_TOKEN_PREF, generated)
                        .putString(TOKEN_SOURCE_PREF, "GENERATED")
                        .commit()
                    generated
                }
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

        // Tier 3 & Default: Synchronously persist the debug secret
        fbPrefs.edit()
            .putString(DEBUG_SECRET_KEY, effectiveDebugToken)
            .commit()

        if (customToken != null && intentToken == null) {
            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                LiveDebugAppCheckProviderFactory(appCtx) { readActiveDebugSecret(appCtx) }
            )
            Log.d(TAG, "LiveDebugAppCheckProviderFactory installed for custom token.")
        } else {
            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            Log.d(TAG, "DebugAppCheckProviderFactory installed with persistent token.")
        }
        appCheckConfigured = true
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}
