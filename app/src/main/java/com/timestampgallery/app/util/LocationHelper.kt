package com.timestampgallery.app.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.core.app.ActivityCompat

class LocationHelper(private val context: Context) {
    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    var onLocationUpdated: ((Location) -> Unit)? = null
    
    var lastLocation: Location? = null
        private set

    private val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            lastLocation = location
            onLocationUpdated?.invoke(location)
        }
        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
    }

    fun startUpdates() {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) 
            == PackageManager.PERMISSION_GRANTED) {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 3000, 5f, listener)
            locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 3000, 5f, listener)
        }
    }

    fun stopUpdates() = locationManager.removeUpdates(listener)

    fun getLocationName(lat: Double, lng: Double): String {
        return try {
            val geocoder = android.location.Geocoder(context)
            val addresses = geocoder.getFromLocation(lat, lng, 1)
            if (!addresses.isNullOrEmpty()) {
                addresses[0].getAddressLine(0) ?: "Lokasi tidak diketahui"
            } else "Lokasi tidak diketahui"
        } catch (e: Exception) {
            "Lokasi tidak diketahui"
        }
    }
}
