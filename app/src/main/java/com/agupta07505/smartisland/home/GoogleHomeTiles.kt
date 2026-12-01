/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.home

import android.content.Context
import android.content.SharedPreferences
import com.agupta07505.smartisland.di.SmartIslandRepositories
import com.agupta07505.smartisland.model.UtilityLayout
import com.agupta07505.smartisland.model.UtilityPlacement
import com.agupta07505.smartisland.model.UtilityType
import kotlinx.coroutines.flow.first

/** A Google Home device pinned to the Utilities grid. */
data class PinnedHomeDevice(val slot: Int, val deviceId: String, val name: String)

/**
 * Which Google Home device each [UtilityType.HomeDevice] tile switches. The grid layout only stores a number per tile
 * (its slot, kept in [UtilityPlacement.widgetId]); the device id and name live here, so device ids never have to fit
 * the layout's comma-separated format.
 */
object GoogleHomeTiles {
    private const val PREFS = "google_home_tiles"
    private const val SEPARATOR = '\u0001'

    enum class PinResult { Added, AlreadyPinned, GridFull }

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun device(context: Context, slot: Int): PinnedHomeDevice? {
        val raw = prefs(context).getString(slot.toString(), null) ?: return null
        val cut = raw.indexOf(SEPARATOR)
        if (cut <= 0) return null
        return PinnedHomeDevice(slot, raw.substring(0, cut), raw.substring(cut + 1))
    }

    fun forget(context: Context, slot: Int) {
        prefs(context).edit().remove(slot.toString()).apply()
    }

    /** Device ids that have a tile on the grid right now. */
    suspend fun pinnedIds(context: Context): Set<String> {
        val layout = currentLayout(context)
        return layout.filter { it.type == UtilityType.HomeDevice }
            .mapNotNull { device(context, it.widgetId)?.deviceId }
            .toSet()
    }

    /** Adds a tile for [device] on the first free cell of the Utilities grid. */
    suspend fun pin(context: Context, device: SmartHomeDevice): PinResult {
        val repository = SmartIslandRepositories.settingsRepository(context)
        val layout = currentLayout(context)
        val tiles = layout.filter { it.type == UtilityType.HomeDevice }
        if (tiles.any { device(context, it.widgetId)?.deviceId == device.id }) return PinResult.AlreadyPinned
        val spot = UtilityLayout.firstFreeSpot(layout) ?: return PinResult.GridFull
        val slot = (tiles.maxOfOrNull { it.widgetId } ?: 0) + 1
        prefs(context).edit().putString(slot.toString(), device.id + SEPARATOR + device.name).apply()
        val placed = UtilityLayout.add(
            layout,
            UtilityPlacement(UtilityType.HomeDevice, spot.first, spot.second, widgetId = slot)
        )
        repository.setUtilityLayout(placed)
        return PinResult.Added
    }

    private suspend fun currentLayout(context: Context): List<UtilityPlacement> =
        UtilityLayout.decode(SmartIslandRepositories.settingsRepository(context).settings.first().utilityLayout)
}
