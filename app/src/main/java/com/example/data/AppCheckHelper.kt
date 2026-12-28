package com.example.data

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

/**
 * Safely configures Firebase App Check once google-services.json is provisioned.
 * Returns true if Firebase is active and ready for live Gemini AI Logic calls.
 */
fun configureAppCheckIfAvailable(context: Context, intent: Intent?): Boolean {
    return try {
        val apps = FirebaseApp.getApps(context)
        if (apps.isEmpty()) {
            val initialized = FirebaseApp.initializeApp(context)
            if (initialized == null) {
                Log.w(TAG, "Firebase not provisioned yet; using local script DM engine.")
                return false
            }
        }
        val projectId = FirebaseApp.getInstance().options.projectId
        if (projectId.isNullOrBlank() || projectId == "remixed-project-id") {
            Log.w(TAG, "Placeholder Firebase project detected; falling back to local script DM.")
            return false
        }
        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = FirebaseApp.getInstance().persistenceKey
                val prefs = context.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                prefs.edit().putString(DEBUG_SECRET_KEY, debugToken).commit()
            }
            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
        } else {
            val resId = context.resources.getIdentifier(RECAPTCHA_SITE_KEY_RES, "string", context.packageName)
            if (resId != 0) {
                val siteKey = context.getString(resId)
                if (siteKey.isNotBlank() && siteKey != "recaptcha-site-key-pending-publish") {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                    )
                }
            }
        }
        true
    } catch (e: Exception) {
        Log.w(TAG, "App Check unavailable; using local script DM fallback", e)
        false
    }
}
