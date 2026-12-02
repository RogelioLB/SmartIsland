/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.ui

import com.agupta07505.smartisland.R
import com.agupta07505.smartisland.model.IslandEvent

/** Translated names of [IslandEvent]; the enum keeps its English text for ids, search keys and logs. */
internal fun eventLabelRes(event: IslandEvent): Int = when (event) {
    IslandEvent.PLUGGED_IN -> R.string.event_label_battery_plugged_in
    IslandEvent.PLUGGED_OUT -> R.string.event_label_battery_plugged_out
    IslandEvent.FULLY_CHARGED -> R.string.event_label_battery_full
    IslandEvent.LOW_BATTERY -> R.string.event_label_battery_low
    IslandEvent.BATTERY_SAVER -> R.string.event_label_battery_saver
    IslandEvent.WIFI -> R.string.event_label_wifi
    IslandEvent.VPN -> R.string.event_label_vpn
    IslandEvent.WIFI_DISCONNECTED -> R.string.event_label_wifi_disconnected
    IslandEvent.VPN_DISCONNECTED -> R.string.event_label_vpn_disconnected
    IslandEvent.BLUETOOTH -> R.string.event_label_bluetooth
    IslandEvent.USB_CONNECTED -> R.string.event_label_usb_connected
    IslandEvent.USB_DISCONNECTED -> R.string.event_label_usb_disconnected
    IslandEvent.HEADPHONES_CONNECTED -> R.string.event_label_headphones_connected
    IslandEvent.HEADPHONES_DISCONNECTED -> R.string.event_label_headphones_disconnected
    IslandEvent.HOTSPOT -> R.string.event_label_hotspot
    IslandEvent.CALL -> R.string.event_label_call
    IslandEvent.MUSIC -> R.string.event_label_music
    IslandEvent.NOTIFICATION -> R.string.event_label_notification
    IslandEvent.NAVIGATION -> R.string.event_label_navigation
    IslandEvent.LIVE_ACTIVITY -> R.string.event_label_live_activity
    IslandEvent.DOWNLOAD -> R.string.event_label_download
    IslandEvent.UPLOAD -> R.string.event_label_upload
    IslandEvent.BACKUP -> R.string.event_label_backup
    IslandEvent.FILE_COPY_MOVE -> R.string.event_label_file_copy_move
    IslandEvent.FILE_DELETE -> R.string.event_label_file_delete
    IslandEvent.APP_INSTALL -> R.string.event_label_app_install
    IslandEvent.FLASHLIGHT -> R.string.event_label_flashlight
    IslandEvent.SCREEN_RECORDING -> R.string.event_label_screen_recording
    IslandEvent.AUDIO_RECORDING -> R.string.event_label_audio_recording
    IslandEvent.TIMER -> R.string.event_label_timer
    IslandEvent.STOPWATCH -> R.string.event_label_stopwatch
    IslandEvent.FACE_UNLOCK -> R.string.event_label_face_unlock
}

internal fun eventShortLabelRes(event: IslandEvent): Int = when (event) {
    IslandEvent.PLUGGED_IN -> R.string.event_short_battery_plugged_in
    IslandEvent.PLUGGED_OUT -> R.string.event_short_battery_plugged_out
    IslandEvent.FULLY_CHARGED -> R.string.event_short_battery_full
    IslandEvent.LOW_BATTERY -> R.string.event_short_battery_low
    IslandEvent.BATTERY_SAVER -> R.string.event_short_battery_saver
    IslandEvent.WIFI -> R.string.event_short_wifi
    IslandEvent.VPN -> R.string.event_short_vpn
    IslandEvent.WIFI_DISCONNECTED -> R.string.event_short_wifi_disconnected
    IslandEvent.VPN_DISCONNECTED -> R.string.event_short_vpn_disconnected
    IslandEvent.BLUETOOTH -> R.string.event_short_bluetooth
    IslandEvent.USB_CONNECTED -> R.string.event_short_usb_connected
    IslandEvent.USB_DISCONNECTED -> R.string.event_short_usb_disconnected
    IslandEvent.HEADPHONES_CONNECTED -> R.string.event_short_headphones_connected
    IslandEvent.HEADPHONES_DISCONNECTED -> R.string.event_short_headphones_disconnected
    IslandEvent.HOTSPOT -> R.string.event_short_hotspot
    IslandEvent.CALL -> R.string.event_short_call
    IslandEvent.MUSIC -> R.string.event_short_music
    IslandEvent.NOTIFICATION -> R.string.event_short_notification
    IslandEvent.NAVIGATION -> R.string.event_short_navigation
    IslandEvent.LIVE_ACTIVITY -> R.string.event_short_live_activity
    IslandEvent.DOWNLOAD -> R.string.event_short_download
    IslandEvent.UPLOAD -> R.string.event_short_upload
    IslandEvent.BACKUP -> R.string.event_short_backup
    IslandEvent.FILE_COPY_MOVE -> R.string.event_short_file_copy_move
    IslandEvent.FILE_DELETE -> R.string.event_short_file_delete
    IslandEvent.APP_INSTALL -> R.string.event_short_app_install
    IslandEvent.FLASHLIGHT -> R.string.event_short_flashlight
    IslandEvent.SCREEN_RECORDING -> R.string.event_short_screen_recording
    IslandEvent.AUDIO_RECORDING -> R.string.event_short_audio_recording
    IslandEvent.TIMER -> R.string.event_short_timer
    IslandEvent.STOPWATCH -> R.string.event_short_stopwatch
    IslandEvent.FACE_UNLOCK -> R.string.event_short_face_unlock
}

/** Translated title of an [IslandEvent.group] ("Power", "Connectivity", "Activities"); 0 for an unknown group. */
internal fun eventGroupRes(group: String): Int = when (group) {
    "Power" -> R.string.event_group_power
    "Connectivity" -> R.string.event_group_connectivity
    "Activities" -> R.string.event_group_activities
    else -> 0
}
