package com.finfree.app.data.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * LocationService — Captures GPS coordinates and reverse geocodes via Ola Maps.
 *
 * Usage:
 * 1. Call `captureLocation(context)` — returns LocationData with lat, lng, placeName
 * 2. Requires ACCESS_FINE_LOCATION permission
 * 3. Uses FusedLocationProviderClient for GPS
 * 4. Uses Ola Maps reverse geocoding for place name
 */
@Singleton
class LocationService @Inject constructor(
    private val context: Context
) {
    companion object {
        private const val TAG = "LocationService"
    }

    private val fusedLocationClient by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }

    /**
     * Check if location permission is granted.
     */
    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Capture current GPS location and reverse geocode to place name.
     *
     * @return LocationData with coordinates + place name, or null if failed.
     */
    suspend fun captureLocation(): LocationData? {
        if (!hasLocationPermission()) {
            Log.w(TAG, "Location permission not granted")
            return null
        }

        return try {
            // Get current GPS location
            val location = getCurrentGpsLocation()
            if (location == null) {
                Log.w(TAG, "Could not get GPS location")
                return null
            }

            val lat = location.latitude
            val lng = location.longitude
            Log.d(TAG, "GPS: $lat, $lng")

            // Reverse geocode via Ola Maps
            val geocodeResult = withContext(Dispatchers.IO) {
                OlaMapsApiService.reverseGeocode(lat, lng)
            }

            if (geocodeResult != null) {
                LocationData(
                    latitude = lat,
                    longitude = lng,
                    placeName = geocodeResult.shortName,
                    fullAddress = geocodeResult.formattedAddress,
                    city = geocodeResult.city
                )
            } else {
                // Return coordinates even if geocoding fails
                LocationData(
                    latitude = lat,
                    longitude = lng,
                    placeName = "%.4f, %.4f".format(lat, lng),
                    fullAddress = "",
                    city = ""
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Location capture failed", e)
            null
        }
    }

    @Suppress("MissingPermission")
    private suspend fun getCurrentGpsLocation(): Location? {
        return try {
            val cancellationToken = CancellationTokenSource()
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationToken.token
            ).await()
        } catch (e: Exception) {
            Log.e(TAG, "FusedLocation failed, trying lastLocation", e)
            try {
                fusedLocationClient.lastLocation.await()
            } catch (e2: Exception) {
                Log.e(TAG, "LastLocation also failed", e2)
                null
            }
        }
    }
}

/**
 * Location data returned by LocationService.
 */
data class LocationData(
    val latitude: Double,
    val longitude: Double,
    val placeName: String,
    val fullAddress: String,
    val city: String
)
