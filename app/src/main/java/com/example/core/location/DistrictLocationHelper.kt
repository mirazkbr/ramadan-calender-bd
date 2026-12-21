package com.example.core.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.core.data.BdDistrict
import com.example.core.data.DistrictRegistry
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure-Android, zero-Play-Services location helper that maps device coordinates
 * to the nearest Bangladesh district using least-privilege ACCESS_COARSE_LOCATION.
 */
object DistrictLocationHelper {

    private const val EARTH_RADIUS_KM = 6371.0
    private const val FIX_TIMEOUT_MS = 10_000L
    private const val MAX_LAST_KNOWN_AGE_MS = 30L * 60L * 1_000L

    fun hasLocationPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    /**
     * Returns the nearest Bangladesh district to the provided coordinates using Haversine distance.
     */
    fun findNearestDistrict(latitude: Double, longitude: Double): BdDistrict {
        return DistrictRegistry.all.minBy { district ->
            haversineKm(latitude, longitude, district.latitude, district.longitude)
        }
    }

    internal fun haversineKm(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return EARTH_RADIUS_KM * c
    }

    fun isLocationEnabled(context: Context): Boolean {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            manager.isLocationEnabled
        } else {
            @Suppress("DEPRECATION")
            manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) ||
                manager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        }
    }

    /**
     * Resolves the user's nearest district using coarse device location.
     * Falls back cleanly to a recent cached location fix before requesting a single fresh update.
     */
    @SuppressLint("MissingPermission")
    suspend fun detectNearestDistrict(context: Context): Result<BdDistrict> {
        if (!hasLocationPermission(context)) {
            return Result.failure(SecurityException("Location permission not granted"))
        }
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return Result.failure(IllegalStateException("Location service unavailable"))

        val freshLastKnown = bestLastKnownLocation(manager)
        if (freshLastKnown != null &&
            System.currentTimeMillis() - freshLastKnown.time <= MAX_LAST_KNOWN_AGE_MS
        ) {
            return Result.success(
                findNearestDistrict(freshLastKnown.latitude, freshLastKnown.longitude)
            )
        }

        if (!isLocationEnabled(context)) {
            return if (freshLastKnown != null) {
                Result.success(
                    findNearestDistrict(freshLastKnown.latitude, freshLastKnown.longitude)
                )
            } else {
                Result.failure(IllegalStateException("Location is turned off"))
            }
        }

        val liveFix = withTimeoutOrNull(FIX_TIMEOUT_MS) {
            requestSingleLocationFix(context, manager)
        }
        val resolved = liveFix ?: freshLastKnown
            ?: return Result.failure(IllegalStateException("Could not determine location"))

        return Result.success(findNearestDistrict(resolved.latitude, resolved.longitude))
    }

    @SuppressLint("MissingPermission")
    private fun bestLastKnownLocation(manager: LocationManager): Location? {
        val providers = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(LocationManager.FUSED_PROVIDER)
            }
            add(LocationManager.NETWORK_PROVIDER)
            add(LocationManager.GPS_PROVIDER)
            add(LocationManager.PASSIVE_PROVIDER)
        }
        return providers.mapNotNull { provider ->
            runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
        }.maxByOrNull { it.time }
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleLocationFix(
        context: Context,
        manager: LocationManager
    ): Location? = suspendCancellableCoroutine { cont ->
        val provider = pickActiveProvider(manager)
        if (provider == null) {
            if (cont.isActive) cont.resume(null)
            return@suspendCancellableCoroutine
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val cancellationSignal = CancellationSignal()
            cont.invokeOnCancellation { cancellationSignal.cancel() }
            try {
                manager.getCurrentLocation(
                    provider,
                    cancellationSignal,
                    ContextCompat.getMainExecutor(context)
                ) { location ->
                    if (cont.isActive) cont.resume(location)
                }
            } catch (_: Exception) {
                if (cont.isActive) cont.resume(null)
            }
        } else {
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    manager.removeUpdates(this)
                    if (cont.isActive) cont.resume(location)
                }
            }
            cont.invokeOnCancellation { manager.removeUpdates(listener) }
            try {
                @Suppress("DEPRECATION")
                manager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            } catch (_: Exception) {
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    private fun pickActiveProvider(manager: LocationManager): String? {
        val candidates = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(LocationManager.FUSED_PROVIDER)
            }
            add(LocationManager.NETWORK_PROVIDER)
            add(LocationManager.PASSIVE_PROVIDER)
        }
        return candidates.firstOrNull { provider ->
            runCatching { manager.isProviderEnabled(provider) }.getOrDefault(false)
        }
    }
}
