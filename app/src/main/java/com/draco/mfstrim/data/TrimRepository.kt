package com.draco.mfstrim.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.provider.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withContext
import java.io.IOException

class TrimRepository(private val context: Context) {
    private val resolver = context.contentResolver

    /** The current interval, followed by every later change, including ones made outside the app. */
    val interval: Flow<TrimInterval> = callbackFlow {
        val observer = object : ContentObserver(null) {
            override fun onChange(selfChange: Boolean) {
                trySend(Unit)
            }
        }
        resolver.registerContentObserver(Settings.Global.getUriFor(KEY), false, observer)
        trySend(Unit)
        awaitClose { resolver.unregisterContentObserver(observer) }
    }
        .conflate()
        .map { TrimInterval.parse(Settings.Global.getString(resolver, KEY)) }
        .distinctUntilChanged()
        .flowOn(Dispatchers.IO)

    fun hasPermission(): Boolean =
        context.checkSelfPermission(PERMISSION) == PackageManager.PERMISSION_GRANTED

    /** Returns false if Android refused the change. */
    suspend fun setInterval(interval: TrimInterval): Boolean = withContext(Dispatchers.IO) {
        try {
            Settings.Global.putString(resolver, KEY, interval.rawValue)
        } catch (_: SecurityException) {
            false
        }
    }

    /** Asks for root and grants the permission with it. Returns false if that didn't work. */
    suspend fun grantWithRoot(): Boolean {
        val granted = try {
            runInterruptible(Dispatchers.IO) {
                val process = ProcessBuilder("su", "-c", "pm grant ${context.packageName} $PERMISSION")
                    .redirectErrorStream(true)
                    .start()
                try {
                    process.inputStream.use { it.readBytes() }
                    process.waitFor() == 0
                } finally {
                    process.destroy()
                }
            }
        } catch (_: IOException) {
            false
        }
        return granted && hasPermission()
    }

    private companion object {
        /** Settings.Global.FSTRIM_MANDATORY_INTERVAL, which is hidden from the public SDK. */
        const val KEY = "fstrim_mandatory_interval"
        const val PERMISSION = Manifest.permission.WRITE_SECURE_SETTINGS
    }
}
