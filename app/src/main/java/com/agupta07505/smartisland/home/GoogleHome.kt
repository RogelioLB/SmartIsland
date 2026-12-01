/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.home

import android.content.Context
import android.util.Log
import com.google.home.ConnectivityState
import com.google.home.DeviceType
import com.google.home.FactoryRegistry
import com.google.home.Home
import com.google.home.HomeClient
import com.google.home.HomeConfig
import com.google.home.HomeDevice
import com.google.home.HomeException
import com.google.home.PermissionsState
import com.google.home.google.GoogleTVDevice
import com.google.home.matter.standard.ColorTemperatureLightDevice
import com.google.home.matter.standard.DimmableLightDevice
import com.google.home.matter.standard.DimmablePlugInUnitDevice
import com.google.home.matter.standard.ExtendedColorLightDevice
import com.google.home.matter.standard.FanDevice
import com.google.home.matter.standard.MountedDimmableLoadControlDevice
import com.google.home.matter.standard.MountedOnOffControlDevice
import com.google.home.matter.standard.OnOff
import com.google.home.matter.standard.OnOffLightDevice
import com.google.home.matter.standard.OnOffLightSwitchDevice
import com.google.home.matter.standard.OnOffPluginUnitDevice
import com.google.home.matter.standard.SpeakerDevice
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/** One Google Home device that can be switched on and off. [isOn] is null while its state is unknown. */
data class SmartHomeDevice(
    val id: String,
    val name: String,
    val room: String?,
    val isOn: Boolean?,
    val online: Boolean
)

/** Where the Google Home link stands, as the panel shows it. */
enum class GoogleHomeAccess { Checking, Granted, NotGranted, Unavailable }

/**
 * Smart Island's link to the Google Home APIs: one client for the whole app (Google asks for a single instance),
 * created on first use from the application context. Every call catches [HomeException] so a failing device or a
 * revoked permission never takes the island down.
 */
object GoogleHome {
    private const val TAG = "GoogleHome"

    /** Device types the island knows how to switch; all of them carry the Matter OnOff trait. */
    private val registry = FactoryRegistry(
        traits = listOf(OnOff),
        types = listOf(
            OnOffLightDevice,
            DimmableLightDevice,
            ColorTemperatureLightDevice,
            ExtendedColorLightDevice,
            OnOffPluginUnitDevice,
            DimmablePlugInUnitDevice,
            OnOffLightSwitchDevice,
            MountedOnOffControlDevice,
            MountedDimmableLoadControlDevice,
            FanDevice,
            SpeakerDevice,
            GoogleTVDevice
        )
    )

    @Volatile private var client: HomeClient? = null

    fun client(context: Context): HomeClient =
        client ?: synchronized(this) {
            client ?: Home.getClient(
                context.applicationContext,
                HomeConfig(
                    coroutineContext = Dispatchers.IO,
                    factoryRegistry = registry,
                    // Version 2 of the scope needs partner approval from Google; version 1 is open to any project.
                    homePlatformScope = HomeConfig.HomePlatformScope.HOME_PLATFORM_SCOPE_VERSION_1
                )
            ).also { client = it }
        }

    /** The permission state, mapped for the panel; [GoogleHomeAccess.Unavailable] on any failure. */
    fun access(context: Context): Flow<GoogleHomeAccess> =
        client(context).hasPermissions()
            .map { state ->
                when (state) {
                    PermissionsState.GRANTED -> GoogleHomeAccess.Granted
                    PermissionsState.NOT_GRANTED -> GoogleHomeAccess.NotGranted
                    PermissionsState.PERMISSIONS_STATE_UNINITIALIZED -> GoogleHomeAccess.Checking
                    else -> GoogleHomeAccess.Unavailable
                }
            }
            .catch { e ->
                Log.w(TAG, "hasPermissions failed", e)
                emit(GoogleHomeAccess.Unavailable)
            }

    /**
     * Every device that has an on/off switch, kept up to date while collected: names, rooms, connectivity and the
     * switch state all follow what Google Home reports.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun devices(context: Context): Flow<List<SmartHomeDevice>> {
        val home = client(context)
        val roomNames: Flow<Map<String, String>> = home.rooms()
            .map { rooms -> rooms.associate { it.id.id to it.name } }
            .catch { emit(emptyMap()) }
        val switchable: Flow<List<SmartHomeDevice>> = home.devices()
            .flatMapLatest { all ->
                val usable = all.filter { it.has(OnOff) }
                if (usable.isEmpty()) {
                    flowOf(emptyList())
                } else {
                    combine(usable.map { device -> deviceState(device) }) { it.toList() }
                }
            }
        return combine(switchable, roomNames) { list, rooms ->
            list.map { it.copy(room = it.room?.let { id -> rooms[id] }) }
                .sortedWith(compareBy<SmartHomeDevice>({ it.room ?: "￿" }, { it.name.lowercase() }))
        }.catch { e ->
            Log.w(TAG, "devices failed", e)
            emit(emptyList())
        }
    }

    /** One device's live state; [SmartHomeDevice.room] carries the room id until [devices] swaps in its name. */
    private fun deviceState(device: HomeDevice): Flow<SmartHomeDevice> =
        device.types()
            .map { types ->
                val onOff = onOffOf(types)
                SmartHomeDevice(
                    id = device.id.id,
                    name = device.name,
                    room = device.roomId?.id,
                    isOn = onOff?.onOff,
                    online = device.sourceConnectivity.connectivityState != ConnectivityState.OFFLINE
                )
            }
            .catch { e ->
                Log.w(TAG, "state of ${device.name} failed", e)
                emit(SmartHomeDevice(device.id.id, device.name, device.roomId?.id, isOn = null, online = false))
            }

    /** The OnOff trait of the device's primary type, else of any of its types that has one. */
    private fun onOffOf(types: Set<DeviceType>): OnOff? {
        val ordered = types.sortedByDescending { it.metadata.isPrimaryType }
        for (type in ordered) {
            val trait = runCatching { type.trait(OnOff) }.getOrNull()
            if (trait != null) return trait
        }
        return null
    }

    /** One device's live state, or null while it is unknown (or the device was removed from Google Home). */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun device(context: Context, id: String): Flow<SmartHomeDevice?> =
        client(context).devices()
            .map { all -> all.firstOrNull { it.id.id == id } }
            .distinctUntilChanged { a, b -> a?.id?.id == b?.id?.id }
            .flatMapLatest { found -> if (found == null) flowOf(null) else deviceState(found) }
            .catch { e ->
                Log.w(TAG, "state of $id failed", e)
                emit(null)
            }

    /**
     * Flips device [id]: off when Google Home reports it on, else on. Returns the new state, or null when the command
     * failed or the device is gone.
     */
    suspend fun toggle(context: Context, id: String): Boolean? = try {
        val device = client(context).devices().list().firstOrNull { it.id.id == id }
        val trait = device?.let { onOffOf(it.types().first()) }
        if (trait == null) {
            null
        } else {
            val turnOn = trait.onOff != true
            if (turnOn) trait.on() else trait.off()
            turnOn
        }
    } catch (e: HomeException) {
        Log.w(TAG, "toggling $id failed", e)
        null
    } catch (e: IllegalStateException) {
        Log.w(TAG, "toggling $id failed", e)
        null
    }

    /** Switches device [id] on or off. Returns false (and logs) when Google Home refuses or the device is gone. */
    suspend fun setOn(context: Context, id: String, on: Boolean): Boolean = try {
        val device = client(context).devices().list().firstOrNull { it.id.id == id }
        val trait = device?.let { onOffOf(it.types().first()) }
        if (trait == null) {
            false
        } else {
            if (on) trait.on() else trait.off()
            true
        }
    } catch (e: HomeException) {
        Log.w(TAG, "switching $id failed", e)
        false
    } catch (e: IllegalStateException) {
        Log.w(TAG, "switching $id failed", e)
        false
    }
}
