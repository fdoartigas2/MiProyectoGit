package com.astroeventos.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Build
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import com.astroeventos.model.UserLocation
import com.google.android.gms.location.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.io.IOException
import java.util.Locale

/**
 * Location manager for getting user GPS coordinates and reverse geocoding
 */
class LocationManager(private val context: Context) {

    private val fusedLocationClient: FusedLocationProviderClient by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }

    private var currentAddress: String? = null

    /**
     * Check if location permissions are granted
     */
    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Get current location once
     */
    suspend fun getCurrentLocation(): UserLocation? {
        if (!hasLocationPermission()) {
            return null
        }

        return try {
            val location = fusedLocationClient.lastLocation.await()
            location?.toUserLocation()?.also { userLocation ->
                // Perform reverse geocoding to get city name
                getAddressFromCoordinates(userLocation.latitude, userLocation.longitude)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Get location updates as a Flow
     */
    fun getLocationUpdates(): Flow<UserLocation> = callbackFlow {
        if (!hasLocationPermission()) {
            close()
            return@callbackFlow
        }

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            10000L // Update interval: 10 seconds
        ).apply {
            setMinUpdateIntervalMillis(5000L) // Fastest update: 5 seconds
        }.build()

        val locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { location ->
                    val userLocation = location.toUserLocation()
                    trySend(userLocation)
                    // Update address when location changes significantly
                    getAddressFromCoordinates(userLocation.latitude, userLocation.longitude)
                }
            }
        }

        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )

        awaitClose {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        }
    }

    /**
     * Request fresh location update
     */
    suspend fun requestFreshLocation(): UserLocation? {
        if (!hasLocationPermission()) {
            return null
        }

        return try {
            val locationRequest = LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                0L
            ).build()

            val tcs = com.google.android.gms.tasks.TaskCompletionSource<Location>()
            
            val locationCallback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    tcs.setResult(result.lastLocation)
                    fusedLocationClient.removeLocationUpdates(this)
                }
            }

            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )

            tcs.task.await()?.toUserLocation()?.also { userLocation ->
                getAddressFromCoordinates(userLocation.latitude, userLocation.longitude)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Get the current cached address
     */
    fun getCurrentAddress(): String? = currentAddress

    /**
     * Convert coordinates to human-readable address (City, Country)
     * Uses Geocoder API with support for different Android versions
     */
    fun getAddressFromCoordinates(latitude: Double, longitude: Double): String? {
        return try {
            val addresses: List<Address>? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // Android 13+ uses lambda callback
                val result = arrayOfNulls<List<Address>>(1)
                Geocoder(context, Locale.getDefault()).getFromLocation(
                    latitude,
                    longitude,
                    1
                ) { addressList ->
                    result[0] = addressList
                }
                result[0]
            } else {
                // Older versions (deprecated but still functional)
                @Suppress("DEPRECATION")
                Geocoder(context, Locale.getDefault()).getFromLocation(latitude, longitude, 1)
            }

            if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]
                val cityName = address.locality 
                    ?: address.subAdminArea 
                    ?: address.adminArea 
                    ?: "Ubicación desconocida"
                val countryName = address.countryName ?: ""
                
                val fullAddress = if (countryName.isNotEmpty()) {
                    "$cityName, $countryName"
                } else {
                    cityName
                }
                
                currentAddress = fullAddress
                Log.d("LocationManager", "Dirección obtenida: $fullAddress")
                fullAddress
            } else {
                Log.w("LocationManager", "No se encontró dirección para las coordenadas")
                currentAddress = "Coordenadas obtenidas"
                currentAddress
            }
        } catch (e: IOException) {
            Log.e("LocationManager", "Error de IO en Geocoder", e)
            currentAddress = "Ubicación no disponible"
            currentAddress
        } catch (e: IllegalArgumentException) {
            Log.e("LocationManager", "Coordenadas inválidas", e)
            currentAddress = "Coordenadas inválidas"
            currentAddress
        }
    }

    private fun Location.toUserLocation(): UserLocation {
        return UserLocation(
            latitude = latitude,
            longitude = longitude,
            altitude = altitude,
            accuracy = accuracy,
            timestamp = time
        )
    }
}
