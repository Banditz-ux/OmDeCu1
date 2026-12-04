package com.timestampgallery.app.util

import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import okhttp3.*
import org.json.JSONObject
import java.io.IOException
import java.util.UUID

class LicenseManager(private val context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("license_pref", Context.MODE_PRIVATE)
    private val client = OkHttpClient()
    
    // ⚠️ GANTI LINK INI DENGAN DEPLOYMENT SCRIPT KAMU
    private val GOOGLE_SCRIPT_URL = "https://script.google.com/macros/s/AKfycbxAdrLa0e4sSKA9pl2HNGqW1kO0j_6fsRXW1N6lyf2PyzKAeMXKHzBmnBn6Kb1LAGNvuQ/exec"
    
    val deviceId: String
        get() {
            var id = prefs.getString("device_id", null)
            if (id == null) {
                id = UUID.randomUUID().toString()
                prefs.edit().putString("device_id", id).apply()
            }
            return id!!
        }

    fun isLicenseValid(): Boolean = prefs.getBoolean("is_licensed", false)

    fun verifyLicense(licenseKey: String, onResult: (Boolean, String) -> Unit) {
        val requestBody = FormBody.Builder()
            .add("action", "verifyLicense")
            .add("licenseKey", licenseKey.trim())
            .add("deviceId", deviceId)
            .build()

        client.newCall(Request.Builder().url(GOOGLE_SCRIPT_URL).post(requestBody).build())
            .enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    Handler(Looper.getMainLooper()).post {
                        onResult(false, "Koneksi gagal: ${e.message}")
                    }
                }

                override fun onResponse(call: Call, response: Response) {
                    try {
                        val json = JSONObject(response.body?.string() ?: "{}")
                        val valid = json.optBoolean("valid", false)
                        val message = json.optString("message", "")
                        
                        if (valid) prefs.edit().putBoolean("is_licensed", true).apply()
                        
                        Handler(Looper.getMainLooper()).post { onResult(valid, message) }
                    } catch (e: Exception) {
                        Handler(Looper.getMainLooper()).post { onResult(false, "Data tidak valid") }
                    }
                }
            })
    }

    fun deactivateLicense(onResult: (Boolean) -> Unit) {
        val requestBody = FormBody.Builder()
            .add("action", "deactivateLicense")
            .add("deviceId", deviceId)
            .build()

        client.newCall(Request.Builder().url(GOOGLE_SCRIPT_URL).post(requestBody).build())
            .enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    Handler(Looper.getMainLooper()).post { onResult(false) }
                }
                override fun onResponse(call: Call, response: Response) {
                    prefs.edit().putBoolean("is_licensed", false).apply()
                    Handler(Looper.getMainLooper()).post { onResult(true) }
                }
            })
    }
}
