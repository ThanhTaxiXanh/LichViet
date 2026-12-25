package com.lichviet.calendar.data.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

data class Coordinates(val latitude: Double, val longitude: Double)

/**
 * Reads the last known location. Falls back to Ho Chi Minh City when the user
 * has not granted permission, so the weather screen never crashes.
 */
class LocationProvider(private val context: Context) {

    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    suspend fun currentCoordinates(timeoutMillis: Long = 8000): Coordinates? {
        if (!hasPermission()) return null
        val client = LocationServices.getFusedLocationProviderClient(context)
        return withTimeoutOrNull(timeoutMillis) {
            suspendCancellableCoroutine { continuation ->
                try {
                    client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                        .addOnSuccessListener { location ->
                            continuation.resume(
                                location?.let { Coordinates(it.latitude, it.longitude) },
                            )
                        }
                        .addOnFailureListener { continuation.resume(null) }
                } catch (error: SecurityException) {
                    continuation.resume(null)
                }
            }
        } ?: lastKnown()
    }

    @Suppress("MissingPermission")
    private suspend fun lastKnown(): Coordinates? = suspendCancellableCoroutine { continuation ->
        if (!hasPermission()) {
            continuation.resume(null)
            return@suspendCancellableCoroutine
        }
        try {
            LocationServices.getFusedLocationProviderClient(context).lastLocation
                .addOnSuccessListener { location ->
                    continuation.resume(location?.let { Coordinates(it.latitude, it.longitude) })
                }
                .addOnFailureListener { continuation.resume(null) }
        } catch (error: SecurityException) {
            continuation.resume(null)
        }
    }

    companion object {
        /** Ho Chi Minh City, used when there is no permission and no saved place. */
        val DEFAULT = Coordinates(10.7769, 106.7009)
        const val DEFAULT_NAME = "TP. Hồ Chí Minh"
    }
}
