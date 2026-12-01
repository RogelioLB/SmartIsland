/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.ui.pickers

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.IconButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.agupta07505.smartisland.R
import com.agupta07505.smartisland.home.GoogleHome
import com.agupta07505.smartisland.home.GoogleHomeAccess
import com.agupta07505.smartisland.home.GoogleHomeTiles
import com.agupta07505.smartisland.home.SmartHomeDevice
import com.google.home.ForcePermissionFlow
import com.google.home.HomeException
import com.google.home.PermissionsResultStatus
import kotlinx.coroutines.launch

/**
 * The Google Home panel the island's "Google Home" utility opens: every device with an on/off switch, grouped by
 * room, each with a switch that acts right away. The first time it asks for the Google Home permission.
 */
@Composable
internal fun GoogleHomeDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val access by remember { GoogleHome.access(context) }.collectAsState(initial = GoogleHomeAccess.Checking)
    var requesting by remember { mutableStateOf(false) }

    fun connect() {
        if (requesting) return
        requesting = true
        scope.launch {
            val status = try {
                GoogleHome.client(context).requestPermissions(ForcePermissionFlow.DO_NOT_FORCE_LAUNCH).status
            } catch (e: HomeException) {
                PermissionsResultStatus.ERROR
            }
            requesting = false
            if (status == PermissionsResultStatus.ERROR) {
                Toast.makeText(context, R.string.google_home_connect_failed, Toast.LENGTH_LONG).show()
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Home,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = stringResource(R.string.utility_google_home),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            when (access) {
                GoogleHomeAccess.Checking -> CenteredProgress()
                GoogleHomeAccess.Granted -> DeviceList()
                GoogleHomeAccess.NotGranted -> ConnectPrompt(requesting = requesting, onConnect = ::connect)
                GoogleHomeAccess.Unavailable -> Text(
                    text = stringResource(R.string.google_home_unavailable),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.google_home_close)) }
        }
    )
}

@Composable
private fun CenteredProgress() {
    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(modifier = Modifier.size(32.dp))
    }
}

@Composable
private fun ConnectPrompt(requesting: Boolean, onConnect: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = stringResource(R.string.google_home_connect_desc),
            style = MaterialTheme.typography.bodyMedium
        )
        Button(onClick = onConnect, enabled = !requesting, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.google_home_connect))
        }
    }
}

@Composable
private fun DeviceList() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val devices by remember { GoogleHome.devices(context) }.collectAsState(initial = null)
    // What the user just asked for, shown until Google Home reports the new state (or the command fails).
    val pending = remember { mutableStateMapOf<String, Boolean>() }
    // Devices that already have a tile on the island's Utilities page.
    var pinnedIds by remember { mutableStateOf(emptySet<String>()) }
    LaunchedEffect(Unit) { pinnedIds = runCatching { GoogleHomeTiles.pinnedIds(context) }.getOrDefault(emptySet()) }

    val list = devices
    when {
        list == null -> CenteredProgress()
        list.isEmpty() -> Text(
            text = stringResource(R.string.google_home_no_devices),
            style = MaterialTheme.typography.bodyMedium
        )
        else -> LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            var lastRoom: String? = "\u0000"
            for (device in list) {
                if (device.room != lastRoom) {
                    lastRoom = device.room
                    item(key = "room:${device.room}") { RoomHeader(device.room) }
                }
                item(key = device.id) {
                    val shown = pending[device.id] ?: device.isOn
                    // Google Home caught up with the request: its own state is shown again from here on.
                    LaunchedEffect(device.isOn) {
                        if (pending[device.id] == device.isOn) pending.remove(device.id)
                    }
                    DeviceRow(
                        device = device,
                        checked = shown == true,
                        pinned = device.id in pinnedIds,
                        onPin = {
                            scope.launch {
                                val result = runCatching { GoogleHomeTiles.pin(context, device) }
                                    .getOrDefault(GoogleHomeTiles.PinResult.GridFull)
                                if (result == GoogleHomeTiles.PinResult.Added) pinnedIds = pinnedIds + device.id
                                val message = when (result) {
                                    GoogleHomeTiles.PinResult.Added -> R.string.google_home_pinned
                                    GoogleHomeTiles.PinResult.AlreadyPinned -> R.string.google_home_already_pinned
                                    GoogleHomeTiles.PinResult.GridFull -> R.string.google_home_grid_full
                                }
                                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                            }
                        },
                        onToggle = { on ->
                            pending[device.id] = on
                            scope.launch {
                                val ok = GoogleHome.setOn(context, device.id, on)
                                if (!ok) {
                                    pending.remove(device.id)
                                    Toast.makeText(context, R.string.google_home_switch_failed, Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun RoomHeader(room: String?) {
    Text(
        text = room ?: stringResource(R.string.google_home_no_room),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
    )
}

@Composable
private fun DeviceRow(
    device: SmartHomeDevice,
    checked: Boolean,
    pinned: Boolean,
    onPin: () -> Unit,
    onToggle: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = device.name,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val status = when {
                    !device.online -> stringResource(R.string.google_home_offline)
                    device.isOn == null -> stringResource(R.string.google_home_unknown)
                    checked -> stringResource(R.string.google_home_on)
                    else -> stringResource(R.string.google_home_off)
                }
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onPin) {
                Icon(
                    imageVector = if (pinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                    contentDescription = stringResource(R.string.google_home_pin),
                    tint = if (pinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = checked,
                enabled = device.online,
                onCheckedChange = onToggle
            )
        }
    }
}
