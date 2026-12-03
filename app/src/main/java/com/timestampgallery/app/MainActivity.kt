package com.timestampgallery.app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.timestampgallery.app.util.LicenseManager

class MainActivity : AppCompatActivity() {
    private lateinit var licenseManager: LicenseManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        licenseManager = LicenseManager(this)

        findViewById<Button>(R.id.btn_camera).setOnClickListener {
            if (licenseManager.isLicenseValid()) {
                startActivity(Intent(this, CameraActivity::class.java))
            } else {
                showLicenseDialog()
            }
        }

        findViewById<Button>(R.id.btn_settings).setOnClickListener {
            if (licenseManager.isLicenseValid()) {
                startActivity(Intent(this, SettingsActivity::class.java))
            } else {
                showLicenseDialog()
            }
        }

        findViewById<Button>(R.id.btn_verify).setOnClickListener {
            showLicenseDialog()
        }
    }

    private fun showLicenseDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_license, null)
        val etKey = dialogView.findViewById<EditText>(R.id.et_license_key)

        AlertDialog.Builder(this)
            .setTitle("🔑 Masukkan Kunci Lisensi")
            .setView(dialogView)
            .setPositiveButton("Verifikasi") { _, _ ->
                val key = etKey.text.toString().trim()
                if (key.isNotEmpty()) verifyKey(key)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun verifyKey(key: String) {
        licenseManager.verifyLicense(key) { valid, msg ->
            AlertDialog.Builder(this)
                .setTitle(if (valid) "✅ Berhasil" else "❌ Gagal")
                .setMessage(msg)
                .setPositiveButton("OK", null)
                .show()
        }
    }
}
