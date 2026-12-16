package com.skywatch.app.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.location.LocationListener
import android.os.Build
import android.os.CancellationSignal
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.atomic.AtomicReference
import kotlin.coroutines.resume

class LocationRepository(private val context: Context, private val settings: SkyWatchSettingsStore) {
    @Suppress("MissingPermission")
    suspend fun currentLocation(): Location? {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!fine && !coarse) return null
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = manager.getProviders(true).filter { provider ->
            (provider != LocationManager.GPS_PROVIDER || fine) && (provider != LocationManager.NETWORK_PROVIDER || fine || coarse)
        }
        val freshCached = providers.mapNotNull { provider -> runCatching { manager.getLastKnownLocation(provider) }.getOrNull() }
            .filter { System.currentTimeMillis() - it.time <= 120_000 }
            .minByOrNull { it.accuracy }
        val current = freshCached ?: withTimeoutOrNull(12_000) {
            if (providers.isEmpty()) null
            else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                suspendCancellableCoroutine { continuation ->
                    val cancellation = CancellationSignal()
                    continuation.invokeOnCancellation { cancellation.cancel() }
                    manager.getCurrentLocation(providers.first(), cancellation, context.mainExecutor) { location -> if (continuation.isActive) continuation.resume(location) }
                }
            } else {
                suspendCancellableCoroutine { continuation ->
                    val best = AtomicReference<Location?>(null)
                    val finish = Runnable { if (continuation.isActive) continuation.resume(best.get()) }
                    val handler = Handler(Looper.getMainLooper())
                    val listener = object : LocationListener {
                        override fun onLocationChanged(location: Location) {
                            val old = best.get()
                            if (old == null || location.accuracy < old.accuracy) best.set(location)
                            handler.removeCallbacks(finish)
                            handler.postDelayed(finish, 1_500)
                        }
                    }
                    continuation.invokeOnCancellation { handler.removeCallbacks(finish); manager.removeUpdates(listener) }
                    providers.forEach { provider -> runCatching { manager.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper()) } }
                    handler.postDelayed(finish, 10_000)
                }
            }
        } ?: freshCached
        if (current != null) settings.saveLocation(current.latitude, current.longitude)
        return current
    }
}
