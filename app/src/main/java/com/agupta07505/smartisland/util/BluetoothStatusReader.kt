/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.util

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Context

/** Bluetooth for the idle widget: whether it is on and the names of the devices connected right now. */
data class BluetoothStatus(val on: Boolean, val connected: List<String>) {
    companion object {
        val Off = BluetoothStatus(on = false, connected = emptyList())
    }
}

object BluetoothStatusReader {
    /**
     * Reads the adapter and its paired devices. A paired device's live connection is `BluetoothDevice.isConnected()`,
     * a hidden method the app may call (see the hidden-API exemption in SmartIslandApp). Without the Bluetooth
     * permission, the names are left out and only on / off is told.
     */
    @SuppressLint("MissingPermission")
    fun read(context: Context): BluetoothStatus {
        val adapter = runCatching {
            (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter
        }.getOrNull() ?: return BluetoothStatus.Off
        val on = runCatching { adapter.isEnabled }.getOrDefault(false)
        if (!on) return BluetoothStatus.Off
        val names = runCatching {
            adapter.bondedDevices.orEmpty()
                .filter { isConnected(it) }
                .map { device -> (runCatching { device.alias }.getOrNull() ?: device.name).orEmpty().ifBlank { device.address } }
                .sorted()
        }.getOrDefault(emptyList())
        return BluetoothStatus(on = true, connected = names)
    }

    private fun isConnected(device: BluetoothDevice): Boolean = runCatching {
        BluetoothDevice::class.java.getMethod("isConnected").invoke(device) as? Boolean
    }.getOrNull() == true
}
