package com.timestampgallery.app

import android.Manifest
import android.content.pm.PackageManager
import android.hardware.Camera
import android.os.Bundle
import android.os.Environment
import android.view.Surface
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.timestampgallery.app.ui.TimestampOverlayView
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

class CameraActivity : AppCompatActivity(), SurfaceHolder.Callback {

    private var camera: Camera? = null
    private lateinit var surfaceView: SurfaceView
    private lateinit var timestampOverlay: TimestampOverlayView
    private var isFrontCamera = false
    private var isFlashOn = false

    private val requiredPermissions = arrayOf(
        Manifest.permission.CAMERA,
        Manifest.permission.WRITE_EXTERNAL_STORAGE
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_camera)

        surfaceView = findViewById(R.id.surface_view)
        timestampOverlay = findViewById(R.id.timestamp_overlay)

        if (checkPermissions()) {
            initCamera()
        } else {
            requestPermissions()
        }

        findViewById<View>(R.id.btn_flash)?.setOnClickListener { toggleFlash() }
        findViewById<View>(R.id.btn_switch_camera)?.setOnClickListener { switchCamera() }
        findViewById<View>(R.id.btn_capture)?.setOnClickListener { capturePhoto() }
    }

    private fun checkPermissions(): Boolean {
        return requiredPermissions.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestPermissions() {
        ActivityCompat.requestPermissions(this, requiredPermissions, 100)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
            initCamera()
        } else {
            Toast.makeText(this, "Izin diperlukan", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun initCamera() {
        try {
            val numberOfCameras = Camera.getNumberOfCameras()
            if (numberOfCameras == 0) {
                Toast.makeText(this, "Kamera tidak tersedia", Toast.LENGTH_SHORT).show()
                return
            }
            val cameraId = if (isFrontCamera && numberOfCameras > 1) 1 else 0
            camera = Camera.open(cameraId)
            val holder = surfaceView.holder
            holder.addCallback(this)
        } catch (e: Exception) {
            Toast.makeText(this, "Kamera tidak tersedia: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setCameraDisplayOrientation(cameraId: Int) {
        val info = Camera.CameraInfo()
        Camera.getCameraInfo(cameraId, info)
        val rotation = windowManager.defaultDisplay.rotation
        var degrees = 0
        when (rotation) {
            Surface.ROTATION_0 -> degrees = 0
            Surface.ROTATION_90 -> degrees = 90
            Surface.ROTATION_180 -> degrees = 180
            Surface.ROTATION_270 -> degrees = 270
        }
        val result: Int = if (info.facing == Camera.CameraInfo.CAMERA_FACING_FRONT) {
            (info.orientation + degrees) % 360
            (360 - ((info.orientation + degrees) % 360)) % 360
        } else {
            (info.orientation - degrees + 360) % 360
        }
        camera?.setDisplayOrientation(result)
    }

    private fun switchCamera() {
        camera?.stopPreview()
        camera?.release()
        camera = null
        isFrontCamera = !isFrontCamera
        initCamera()
        updateTimestamp()
    }

    private fun toggleFlash() {
        camera?.parameters?.let { params ->
            val supportedFlash = params.supportedFlashModes
            val targetMode = if (isFlashOn) Camera.Parameters.FLASH_MODE_OFF 
                            else Camera.Parameters.FLASH_MODE_TORCH
            
            if (supportedFlash != null && supportedFlash.contains(targetMode)) {
                params.flashMode = targetMode
                isFlashOn = !isFlashOn
                camera?.parameters = params
            } else {
                Toast.makeText(this, "Flash tidak tersedia", Toast.LENGTH_SHORT).show()
            }
        } ?: run {
            Toast.makeText(this, "Kamera belum siap", Toast.LENGTH_SHORT).show()
        }
    }

    private fun capturePhoto() {
        camera?.takePicture(null, null, photoCallback)
    }

    private val photoCallback = Camera.PictureCallback { data, _ ->
        data ?: return@PictureCallback
        try {
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val publicDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
            val storageDir = File(publicDir, "TimestampGallery")
            if (!storageDir.exists()) storageDir.mkdirs()
            val imageFile = File(storageDir, "IMG_$timeStamp.jpg")
            val fos = FileOutputStream(imageFile)
            fos.write(data)
            fos.close()
            Toast.makeText(this, "Tersimpan: ${imageFile.name}", Toast.LENGTH_SHORT).show()
        } catch (e: IOException) {
            e.printStackTrace()
            Toast.makeText(this, "Gagal menyimpan: ${e.message}", Toast.LENGTH_SHORT).show()
        }

        try {
            camera?.startPreview()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun updateTimestamp() {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
        val dateTime = sdf.format(Date())
        timestampOverlay.timestampText = "Tanggal: $dateTime"
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        try {
            camera?.setPreviewDisplay(holder)
            setCameraDisplayOrientation(if (isFrontCamera) 1 else 0)
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        if (holder.surface == null || camera == null) return
        try {
            camera?.stopPreview()
            camera?.setPreviewDisplay(holder)
            camera?.startPreview()
            updateTimestamp()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        camera?.stopPreview()
        camera?.release()
        camera = null
    }

    override fun onDestroy() {
        super.onDestroy()
        camera?.release()
        camera = null
    }
}
