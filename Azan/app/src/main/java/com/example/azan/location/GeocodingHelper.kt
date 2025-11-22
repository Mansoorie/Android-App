package com.example.azan.location

import android.content.Context
import android.location.Geocoder
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

/**
 * Helper class to get country information from coordinates using Android's Geocoder
 */
class GeocodingHelper(private val context: Context) {

    /**
     * Get country name from coordinates with timeout
     * @return country name or null if not found or timed out
     */
    suspend fun getCountryFromCoordinates(latitude: Double, longitude: Double): String? {
        return withContext(Dispatchers.IO) {
            try {
                // Add a timeout to prevent getting stuck in geocoding
                kotlinx.coroutines.withTimeoutOrNull(5000) { // 5 second timeout
                    val geocoder = Geocoder(context, Locale.getDefault())
                    
                    // Different implementation based on Android version
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        // For Android 13 and above, use the new API with callback
                        getCountryNameApi33(geocoder, latitude, longitude)
                    } else {
                        // For older Android versions
                        getCountryNameLegacy(geocoder, latitude, longitude)
                    }
                } ?: run {
                    android.util.Log.w("GeocodingHelper", "Geocoding timed out after 5 seconds")
                    null // Return null if timed out
                }
            } catch (e: Exception) {
                // Log the error and return null
                android.util.Log.e("GeocodingHelper", "Geocoding error: ${e.message}")
                e.printStackTrace()
                null
            }
        }
    }
    
    @Suppress("DEPRECATION")
    private fun getCountryNameLegacy(geocoder: Geocoder, latitude: Double, longitude: Double): String? {
        val addresses = geocoder.getFromLocation(latitude, longitude, 1)
        return if (!addresses.isNullOrEmpty()) {
            val countryName = addresses[0].countryName
            android.util.Log.d("GeocodingHelper", "Legacy API detected country: $countryName")
            countryName
        } else {
            android.util.Log.w("GeocodingHelper", "Legacy API could not detect country")
            null
        }
    }
    
    private suspend fun getCountryNameApi33(geocoder: Geocoder, latitude: Double, longitude: Double): String? {
        return suspendCancellableCoroutine { continuation ->
            geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                if (addresses.isNotEmpty()) {
                    val countryName = addresses[0].countryName
                    android.util.Log.d("GeocodingHelper", "API 33+ detected country: $countryName")
                    continuation.resume(countryName)
                } else {
                    android.util.Log.w("GeocodingHelper", "API 33+ could not detect country")
                    continuation.resume(null)
                }
            }
        }
    }
}