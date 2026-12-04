package com.timestampgallery.app.util

import android.content.Context
import android.provider.Settings
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.Executors

class LicenseManager(private val context: Context) {

    private companion object {
        private const val SCRIPT_URL = "https://script.google.com/macros/s/AKfycbyqmOzIRRSeLvlztUfR1ZILmSfJZ4gf8rvf9kGJPfP2DPzCwfNl-EtuhdOA18HRsYidTg/exec"
        private const val PREFS_NAME = "ts_license_prefs"
        private const val KEY_SAVED_LICENSE = "saved_license_key"
        private const val KEY_IS_VERIFIED = "is_verified"
        val executor = Executors.newSingleThreadExecutor()
    }

    data class VerifyResult(
        val allowed: Boolean,
        val message: String
    )

    private fun getDeviceId(): String {
        val androidId = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: "unknown_device"
        return "DEV-$androidId".uppercase()
    }

    fun isLicenseValid(): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_IS_VERIFIED, false) && 
               prefs.getString(KEY_SAVED_LICENSE, "")?.isNotBlank() == true
    }

    private fun saveVerification(licenseKey: String, verified: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_SAVED_LICENSE, licenseKey.trim().uppercase())
            .putBoolean(KEY_IS_VERIFIED, verified)
            .apply()
    }

    fun verifyLicense(licenseKey: String, onResult: (Boolean, String) -> Unit) {
        val cleanKey = licenseKey.trim().uppercase()
        val deviceId = getDeviceId()

        if (cleanKey.isBlank()) {
            onResult(false, "Silakan masukkan kode lisensi terlebih dahulu.")
            return
        }

        executor.execute {
            try {
                val encodedKey = URLEncoder.encode(cleanKey, "UTF-8")
                val encodedDevice = URLEncoder.encode(deviceId, "UTF-8")
                val fullUrl = "$SCRIPT_URL?action=verify&license_key=$encodedKey&device_id=$encodedDevice"

                val conn = (URL(fullUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10000
                    readTimeout = 10000
                }

                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val reader = BufferedReader(InputStreamReader(stream))
                val responseText = reader.readText()
                reader.close()
                conn.disconnect()

                val json = JSONObject(responseText)
                val allowed = json.optBoolean("allowed", false)
                val message = json.optString("message", if (allowed) "Lisensi aktif." else "Lisensi tidak valid.")

                saveVerification(cleanKey, allowed)
                
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    onResult(allowed, message)
                }
            } catch (e: Exception) {
                if (isLicenseValid()) {
                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                        onResult(true, "Mode offline (lisensi tersimpan).")
                    }
                } else {
                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                        onResult(false, "Gagal cek lisensi: ${e.message}")
                    }
                }
            }
        }
    }
}
