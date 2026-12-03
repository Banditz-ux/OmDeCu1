package com.timestampgallery.app

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.EditText
import android.widget.SeekBar
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import com.timestampgallery.app.model.StampData
import com.timestampgallery.app.util.TimestampHelper

class SettingsActivity : AppCompatActivity() {
    private lateinit var prefs: android.content.SharedPreferences
    private lateinit var cbManual: CheckBox
    private lateinit var etName: EditText
    private lateinit var etDate: EditText
    private lateinit var etTime: EditText
    private lateinit var etLoc: EditText
    private lateinit var etLat: EditText
    private lateinit var etLng: EditText
    private lateinit var etAlt: EditText
    private lateinit var etSpeed: EditText
    private lateinit var spTextPos: Spinner
    private lateinit var sbTextSize: SeekBar
    private lateinit var sbTextOpacity: SeekBar
    private lateinit var spMapPos: Spinner
    private lateinit var sbMapSize: SeekBar
    private lateinit var sbMapOpacity: SeekBar
    private lateinit var spCompassPos: Spinner
    private lateinit var sbCompassSize: SeekBar
    private lateinit var sbCompassOpacity: SeekBar

    private val positions = listOf(
        "Kiri Atas", "Tengah Atas", "Kanan Atas",
        "Kiri Bawah", "Tengah Bawah", "Kanan Bawah"
    )
    private val posValues = listOf(
        StampData.Position.TOP_LEFT, StampData.Position.TOP_CENTER, StampData.Position.TOP_RIGHT,
        StampData.Position.BOTTOM_LEFT, StampData.Position.BOTTOM_CENTER, StampData.Position.BOTTOM_RIGHT
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        prefs = getSharedPreferences("StampPrefs", MODE_PRIVATE)

        cbManual = findViewById(R.id.cb_manual_mode)
        etName = findViewById(R.id.et_name)
        etDate = findViewById(R.id.et_date)
        etTime = findViewById(R.id.et_time)
        etLoc = findViewById(R.id.et_location)
        etLat = findViewById(R.id.et_lat)
        etLng = findViewById(R.id.et_lng)
        etAlt = findViewById(R.id.et_altitude)
        etSpeed = findViewById(R.id.et_speed)
        spTextPos = findViewById(R.id.spinner_text_pos)
        sbTextSize = findViewById(R.id.sb_text_size)
        sbTextOpacity = findViewById(R.id.sb_text_opacity)
        spMapPos = findViewById(R.id.spinner_map_pos)
        sbMapSize = findViewById(R.id.sb_map_size)
        sbMapOpacity = findViewById(R.id.sb_map_opacity)
        spCompassPos = findViewById(R.id.spinner_compass_pos)
        sbCompassSize = findViewById(R.id.sb_compass_size)
        sbCompassOpacity = findViewById(R.id.sb_compass_opacity)

        setupSpinner(spTextPos)
        setupSpinner(spMapPos)
        setupSpinner(spCompassPos)
        loadData()

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_save).setOnClickListener { saveData() }
        cbManual.setOnCheckedChangeListener { _, isChecked ->
            val enable = if (isChecked) View.VISIBLE else View.GONE
            etName.visibility = enable
            etDate.visibility = enable
            etTime.visibility = enable
            etLoc.visibility = enable
            etLat.visibility = enable
            etLng.visibility = enable
            etAlt.visibility = enable
            etSpeed.visibility = enable
        }
    }

    private fun setupSpinner(spinner: Spinner) {
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, positions)
    }

    private fun loadData() {
        cbManual.isChecked = prefs.getBoolean("manual_mode", false)
        etName.setText(prefs.getString("full_name", ""))
        etDate.setText(prefs.getString("date", TimestampHelper.getCurrentDate()))
        etTime.setText(prefs.getString("time", TimestampHelper.getCurrentTime()))
        etLoc.setText(prefs.getString("location", ""))
        etLat.setText(prefs.getString("latitude", "0.0"))
        etLng.setText(prefs.getString("longitude", "0.0"))
        etAlt.setText(prefs.getString("altitude", "0.0"))
        etSpeed.setText(prefs.getString("speed", "0.0"))

        setSpinnerSelection(spTextPos, prefs.getString("text_pos", "BOTTOM_LEFT")!!)
        sbTextSize.progress = prefs.getFloat("text_size", 14f).toInt()
        sbTextOpacity.progress = prefs.getInt("text_opacity", 255)

        setSpinnerSelection(spMapPos, prefs.getString("map_pos", "TOP_RIGHT")!!)
        sbMapSize.progress = prefs.getFloat("map_size", 60f).toInt()
        sbMapOpacity.progress = prefs.getInt("map_opacity", 255)

        setSpinnerSelection(spCompassPos, prefs.getString("compass_pos", "TOP_CENTER")!!)
        sbCompassSize.progress = prefs.getFloat("compass_size", 50f).toInt()
        sbCompassOpacity.progress = prefs.getInt("compass_opacity", 255)

        if (cbManual.isChecked) {
            etName.visibility = View.VISIBLE
            etDate.visibility = View.VISIBLE
            etTime.visibility = View.VISIBLE
            etLoc.visibility = View.VISIBLE
            etLat.visibility = View.VISIBLE
            etLng.visibility = View.VISIBLE
            etAlt.visibility = View.VISIBLE
            etSpeed.visibility = View.VISIBLE
        }
    }

    private fun setSpinnerSelection(spinner: Spinner, value: String) {
        val idx = posValues.indexOf(StampData.Position.valueOf(value))
        if (idx >= 0) spinner.setSelection(idx)
    }

    private fun saveData() {
        val edit = prefs.edit()
        edit.putBoolean("manual_mode", cbManual.isChecked)
        edit.putString("full_name", etName.text.toString())
        edit.putString("date", etDate.text.toString())
        edit.putString("time", etTime.text.toString())
        edit.putString("location", etLoc.text.toString())
        edit.putString("latitude", etLat.text.toString())
        edit.putString("longitude", etLng.text.toString())
        edit.putString("altitude", etAlt.text.toString())
        edit.putString("speed", etSpeed.text.toString())

        edit.putString("text_pos", posValues[spTextPos.selectedItemPosition].name)
        edit.putFloat("text_size", sbTextSize.progress.toFloat())
        edit.putInt("text_opacity", sbTextOpacity.progress)

        edit.putString("map_pos", posValues[spMapPos.selectedItemPosition].name)
        edit.putFloat("map_size", sbMapSize.progress.toFloat())
        edit.putInt("map_opacity", sbMapOpacity.progress)

        edit.putString("compass_pos", posValues[spCompassPos.selectedItemPosition].name)
        edit.putFloat("compass_size", sbCompassSize.progress.toFloat())
        edit.putInt("compass_opacity", sbCompassOpacity.progress)

        edit.apply()
        android.widget.Toast.makeText(this, "✅ Pengaturan disimpan!", android.widget.Toast.LENGTH_SHORT).show()
        finish()
    }
}
