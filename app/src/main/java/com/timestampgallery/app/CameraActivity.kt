package com.timestampgallery.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Camera
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.provider.MediaStore
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.View
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.timestampgallery.app.model.StampData
import com.timestampgallery.app.ui.MapCompassView
import com.timestampgallery.app.ui.TimestampOverlayView
import com.timestampgallery.app.util.LocationHelper
import com.timestampgallery.app.util.TimestampHelper
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

@Suppress("DEPRECATION")
class CameraActivity : AppCompatActivity(), SurfaceHolder.Callback, SensorEventListener {
    private var camera: Camera? = null
    private var surfaceHolder: SurfaceHolder? = null
    private var isFlashOn = false
    private var isFrontCamera = false
    private lateinit var stampData: StampData
    private lateinit var overlayView: TimestampOverlayView
    private lateinit var compassView: MapCompassView
    private lateinit var locationHelper: LocationHelper
    private lateinit var sensorManager: SensorManager
    private var rotation = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_camera)

        stampData = StampData()
        overlayView = findViewById(R.id.timestamp_overlay)
        compassView = findViewById(R.id.compass_view)

        locationHelper = LocationHelper(this)
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager

        if (ContextCompat.checkSelfPermission(this, Manifest
                                              .permission.CAMERA) != PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ),
                100
            )
        }

        val surfaceView = findViewById<SurfaceView>(R.id.surface_view)
        surfaceHolder = surfaceView.holder
        surfaceHolder?.addCallback(this)

        findViewById<ImageButton>(R.id.btn_flash).setOnClickListener { toggleFlash() }
        findViewById<ImageButton>(R.id.btn_switch_camera).setOnClickListener { switchCamera() }
        findViewById<ImageButton>(R.id.btn_capture).setOnClickListener { captureImage() }

        loadSettings()
        if (!stampData.manualMode) locationHelper.startUpdates()

        locationHelper.onLocationUpdated = { loc ->
            stampData.latitude = loc.latitude
            stampData.longitude = loc.longitude
            stampData.altitude = loc.altitude
            stampData.speed = loc.speed
            stampData.locationName = locationHelper.getLocationName(loc.latitude, loc.longitude)
            stampData.date = TimestampHelper.getCurrentDate()
            stampData.time = TimestampHelper.getCurrentTime()
            updateOverlay()
        }
    }

    private fun loadSettings() {
        val prefs = getSharedPreferences("StampPrefs", MODE_PRIVATE)
        stampData.manualMode = prefs.getBoolean("manual_mode", false)
        stampData.fullName = prefs.getString("full_name", "") ?: ""
        stampData.date = prefs.getString("date", TimestampHelper.getCurrentDate()) ?: ""
        stampData.time = prefs.getString("time", TimestampHelper.getCurrentTime()) ?: ""
        stampData.locationName = prefs.getString("location", "") ?: ""
        stampData.latitude = prefs.getString("latitude", "0.0")?.toDoubleOrNull() ?: 0.0
        stampData.longitude = prefs.getString("longitude", "0.0")?.toDoubleOrNull() ?: 0.0
        stampData.altitude = prefs.getString("altitude", "0.0")?.toDoubleOrNull() ?: 0.0
        stampData.speed = prefs.getString("speed", "0.0")?.toFloatOrNull() ?: 0f

        stampData.textSize = prefs.getFloat("text_size", 14f)
        stampData.textOpacity = prefs.getInt("text_opacity", 255)
        stampData.textPosition = StampData.Position.valueOf(
            prefs.getString("text_pos", "BOTTOM_LEFT") ?: "BOTTOM_LEFT"
        )

        stampData.mapSize = prefs.getFloat("map_size", 60f)
        stampData.mapOpacity = prefs.getInt("map_opacity", 255)
        stampData.mapPosition = StampData.Position.valueOf(
            prefs.getString("map_pos", "TOP_RIGHT") ?: "TOP_RIGHT"
        )

        stampData.compassSize = prefs.getFloat("compass_size", 50f)
        stampData.compassOpacity = prefs.getInt("compass_opacity", 255)
        stampData.compassPosition = StampData.Position.valueOf(
            prefs.getString("compass_pos", "TOP_CENTER") ?: "TOP_CENTER"
        )

        updateOverlay()
    }

    private fun updateOverlay() {
        overlayView.stampData = stampData
        compassView.stampData = stampData
    }

    private fun openCamera(front: Boolean) {
        try {
            camera?.release()
            val cameraId = if (front) findFrontCamera() else findBackCamera()
            if (cameraId == -1) {
                Toast.makeText(this, "Kamera tidak tersedia", Toast.LENGTH_SHORT).show()
                return
            }
            camera = Camera.open(cameraId)
            camera?.setDisplayOrientation(90)
            try {
                camera?.setPreviewDisplay(surfaceHolder)
                camera?.startPreview()
            } catch (e: IOException) { e.printStackTrace() }
        } catch (e: Exception) {
            Toast.makeText(this, "Gagal membuka kamera", Toast.LENGTH_SHORT).show()
        }
    }

    private fun findBackCamera(): Int {
        val ci = Camera.getCameraInfo()
        for (i in 0 until Camera.getNumberOfCameras()) {
            Camera.getCameraInfo(i, ci)
            if (ci.facing == Camera.CameraInfo.CAMERA_FACING_BACK) return i
        }
        return 0
    }

    private fun findFrontCamera(): Int {
        val ci = Camera.getCameraInfo()
        for (i in 0 until Camera.getNumberOfCameras()) {
            Camera.getCameraInfo(i, ci)
            if (ci.facing == Camera.CameraInfo.CAMERA_FACING_FRONT) return i
        }
        return -1
    }

    private fun switchCamera() {
        isFrontCamera = !isFrontCamera
        openCamera(isFrontCamera)
    }

    private fun toggleFlash() {
        if (isFrontCamera) {
            Toast.makeText(this, "Lampu tidak tersedia untuk kamera depan", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val params = camera?.parameters
            isFlashOn = !isFlashOn
            params?.flashMode = if (isFlashOn) Camera.Parameters.FLASH_MODE_TORCH
                                else Camera.Parameters.FLASH_MODE_OFF
            camera?.parameters = params
            Toast.makeText(this, if (isFlashOn) "Lampu ON" else "Lampu OFF", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Lampu tidak tersedia", Toast.LENGTH_SHORT).show()
        }
    }

    private fun captureImage() {
        camera?.takePicture(null, null, { data, _ ->
            try {
                val filename = "IMG_${System.currentTimeMillis()}.jpg"
                val dir = getExternalStoragePublicDirectory("TimestampGallery")
                if (!dir.exists()) dir.mkdirs()
                val file = File(dir, filename)
                val fos = FileOutputStream(file)
                fos.write(data)
                fos.flush()
                fos.close()
                MediaStore.Images.Media.insertImage(contentResolver, file.absolutePath, filename, "")
                Toast.makeText(this, "Tersimpan: $filename", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Gagal menyimpan", Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun surfaceCreated(holder: SurfaceHolder) { openCamera(isFrontCamera) }
    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {}
    override fun surfaceDestroyed(holder: SurfaceHolder) { camera?.release() }

    override fun onResume() {
        super.onResume()
        sensorManager.registerListener(
            this, sensorManager.getDefaultSensor(Sensor.TYPE_ORIENTATION),
            SensorManager.SENSOR_DELAY_GAME
        )
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            openCamera(isFrontCamera)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
        camera?.release()
        camera = null
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == Sensor.TYPE_ORIENTATION) {
            rotation = event.values[0]
            compassView.bearing = rotation
        }
    }
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onDestroy() {
        super.onDestroy()
        locationHelper.stopUpdates()
        camera?.release()
    }
}
