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
    
    private val GOOGLE_SCRIPT_URL = "https://script.google.com/macros/s/AKfycbxr1uOh1balJHSZWGEKmUsmc_UGq-Vh4tWnk7H4nABpSzyB9qgkABQUWRP2ZfUaNyY2/exec"
    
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
            .add("licenseKey", licenseKey.trim())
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
                        val body = response.body?.string() ?: ""
                        val json = JSONObject(body)
                        val valid = json.optBoolean("valid", false)
                        val msg = json.optString("message", "Selesai")
                        
                        if (valid) prefs.edit().putBoolean("is_licensed", true).apply()
                        
                        Handler(Looper.getMainLooper()).post { onResult(valid, msg) }
                    } catch (e: Exception) {
                        Handler(Looper.getMainLooper()).post { 
                            onResult(false, "Error: ${e.message}") 
                        }
                    }
                }
            })
    }

    fun deactivateLicense(onResult: (Boolean) -> Unit) {
        prefs.edit().putBoolean("is_licensed", false).apply()
        onResult(true)
    }
}
