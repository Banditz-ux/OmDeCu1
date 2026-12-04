package com.timestampgallery.app.util

import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import android.util.Log
import okhttp3.*
import org.json.JSONObject
import java.io.IOException
import java.util.UUID

class LicenseManager(private val context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("license_pref", Context.MODE_PRIVATE)
    private val client = OkHttpClient()
    
    private val GOOGLE_SCRIPT_URL = "https://script.google.com/macros/s/AKfycbwEYNDqjGQagdGVCH06iN5Hq6C-lnVycEBium0Ec2bStmk2CUCpYGhQ8xTYO4z8MNR-/exec"
    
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
                        val responseBody = response.body?.string() ?: ""
                        Log.d("LICENSE", "Raw response: $responseBody")
                        
                        val json = JSONObject(responseBody)
                        val valid = json.optBoolean("valid", false)
                        val message = json.optString("message", "")
                        
                        if (valid) prefs.edit().putBoolean("is_licensed", true).apply()
                        
                        Handler(Looper.getMainLooper()).post { onResult(valid, message) }
                    } catch (e: Exception) {
                        Log.e("LICENSE", "Parse error", e)
                        Handler(Looper.getMainLooper()).post { 
                            onResult(false, "Data tidak valid: ${e.message}") 
                        }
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
