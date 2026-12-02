/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.util

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import android.util.Log
import com.agupta07505.smartisland.service.SmartIslandOverlayService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Banking apps close themselves while an accessibility service they do not know is on (a guard against banking
 * malware). While one of [packages] is in front, the island really turns its accessibility service off, and turns it
 * back on once that app has left the screen.
 *
 * Only the island's own entry in the enabled-services list is ever added or removed; every other entry (other apps'
 * services) is kept exactly as it is. Writing that list needs WRITE_SECURE_SETTINGS, granted once over adb:
 * `adb shell pm grant <applicationId> android.permission.WRITE_SECURE_SETTINGS`. Without it nothing here does anything.
 */
object BankAppPause {
    private const val TAG = "BankAppPause"
    private const val PREFS = "bank_app_pause"
    private const val KEY_PAUSED = "paused"
    private const val KEY_PACKAGES = "packages"
    private const val POLL_MS = 700L

    /** Banking and wallet apps on the user's phone that are known to (or may) refuse to run next to the island. */
    val DEFAULT_PACKAGES: Set<String> = setOf(
        "com.bancomer.mbanking",          // BBVA México
        "com.nu.production",              // Nu
        "com.citibanamex.banamexmobile",  // Banamex
        "ai.powerup.stori",               // Stori
        "dif.tech.plata",                 // Plata
        "com.mercadopago.wallet",         // Mercado Pago
        "com.bitso.wallet",               // Bitso
        "com.didiglobal.cashloan"         // DiDi Préstamos
    )

    @Volatile private var watcher: Job? = null

    fun packages(context: Context): Set<String> =
        prefs(context).getStringSet(KEY_PACKAGES, null) ?: DEFAULT_PACKAGES

    fun isBankApp(context: Context, packageName: String?): Boolean =
        packageName != null && packageName in packages(context)

    fun canWrite(context: Context): Boolean =
        context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED

    /** True while the island has switched its accessibility service off for a banking app. */
    fun isPaused(context: Context): Boolean = prefs(context).getBoolean(KEY_PAUSED, false)

    /** Removes the island's accessibility service from the enabled list (all other services stay on). */
    @Synchronized
    fun pause(context: Context): Boolean {
        val app = context.applicationContext
        if (!canWrite(app)) return false
        val own = ownComponent(app)
        val current = enabledServices(app)
        if (current.none { it.equals(own, ignoreCase = true) }) {
            prefs(app).edit().putBoolean(KEY_PAUSED, true).apply()
            return true
        }
        val written = writeServices(app, current.filterNot { it.equals(own, ignoreCase = true) })
        if (written) {
            prefs(app).edit().putBoolean(KEY_PAUSED, true).apply()
            Log.i(TAG, "accessibility paused for a banking app")
        }
        return written
    }

    /** Puts the island's accessibility service back, after a pause. */
    @Synchronized
    fun resume(context: Context): Boolean {
        val app = context.applicationContext
        if (!canWrite(app)) return false
        val own = ownComponent(app)
        val current = enabledServices(app)
        val written = current.any { it.equals(own, ignoreCase = true) } || writeServices(app, current + own)
        if (written) {
            runCatching { Settings.Secure.putInt(app.contentResolver, Settings.Secure.ACCESSIBILITY_ENABLED, 1) }
            prefs(app).edit().putBoolean(KEY_PAUSED, false).apply()
            Log.i(TAG, "accessibility resumed")
        }
        return written
    }

    /**
     * Watches the app in front (usage access) from a service that keeps running while the island's accessibility
     * service is off: resumes the island once no banking app is in front, and pauses it when a banking app comes up
     * (a backup for the accessibility service's own, faster check).
     */
    fun startWatching(context: Context, scope: CoroutineScope) {
        val app = context.applicationContext
        if (watcher?.isActive == true) return
        watcher = scope.launch {
            val source = UsageForegroundSource(app)
            val ignored: (String) -> Boolean = { it == app.packageName || it == "com.android.systemui" }
            while (isActive) {
                delay(POLL_MS)
                if (!canWrite(app)) continue
                val front = runCatching { source.current(ignored) }.getOrNull() ?: continue
                val bank = isBankApp(app, front)
                if (isPaused(app)) {
                    if (!bank) runCatching { resume(app) }
                } else if (bank && isOwnServiceEnabled(app)) {
                    runCatching { pause(app) }
                }
            }
        }
    }

    fun stopWatching() {
        watcher?.cancel()
        watcher = null
    }

    private fun isOwnServiceEnabled(context: Context): Boolean {
        val own = ownComponent(context)
        return enabledServices(context).any { it.equals(own, ignoreCase = true) }
    }

    private fun ownComponent(context: Context): String =
        ComponentName(context.packageName, SmartIslandOverlayService::class.java.name).flattenToString()

    private fun enabledServices(context: Context): List<String> =
        Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            .orEmpty()
            .split(':')
            .map { it.trim() }
            .filter { it.isNotEmpty() && it != "null" }

    private fun writeServices(context: Context, services: List<String>): Boolean = runCatching {
        Settings.Secure.putString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            services.distinct().joinToString(":")
        )
    }.onFailure { Log.w(TAG, "could not write the accessibility list", it) }.getOrDefault(false)

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
