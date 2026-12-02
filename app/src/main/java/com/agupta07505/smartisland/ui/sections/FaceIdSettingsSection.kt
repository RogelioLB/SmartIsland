/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.ui.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.agupta07505.smartisland.R
import com.agupta07505.smartisland.data.SmartIslandSettings
import com.agupta07505.smartisland.data.SmartIslandSettingsRepository
import com.agupta07505.smartisland.ui.glass.Card
import kotlinx.coroutines.launch

@Composable
fun FaceIdSettingsSection(
    settings: SmartIslandSettings,
    repository: SmartIslandSettingsRepository
) {
    val scope = rememberCoroutineScope()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.about_faceid_lock_style),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            FaceStyleChips(
                selected = settings.faceIdStyle,
                onSelect = { style -> scope.launch { repository.setFaceIdStyle(style) } }
            )

            // Which unlocks end the lock screen scan with the tick: only face unlock, or any (PIN, pattern, password).
            Text(
                text = stringResource(R.string.faceid_unlock_mode_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            val unlockMode = com.agupta07505.smartisland.util.FaceUnlockMode.fromId(settings.faceUnlockMode)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.FilterChip(
                    selected = unlockMode == com.agupta07505.smartisland.util.FaceUnlockMode.FaceOnly,
                    onClick = {
                        scope.launch { repository.setFaceUnlockMode(com.agupta07505.smartisland.util.FaceUnlockMode.FaceOnly.id) }
                    },
                    label = { Text(stringResource(R.string.about_face_only), maxLines = 1) }
                )
                androidx.compose.material3.FilterChip(
                    selected = unlockMode == com.agupta07505.smartisland.util.FaceUnlockMode.Any,
                    onClick = {
                        scope.launch { repository.setFaceUnlockMode(com.agupta07505.smartisland.util.FaceUnlockMode.Any.id) }
                    },
                    label = { Text(stringResource(R.string.about_face_any_unlock), maxLines = 1) }
                )
            }
            Text(
                text = stringResource(R.string.faceid_unlock_mode_desc),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.about_faceid_fingerprint_anim),
                    modifier = Modifier.weight(1f).padding(end = 12.dp),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Switch(
                    checked = settings.fingerprintAnimationEnabled,
                    onCheckedChange = { value -> scope.launch { repository.setFingerprintAnimationEnabled(value) } }
                )
            }
            Text(
                text = stringResource(R.string.about_faceid_fingerprint_anim_desc),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.about_faceid_app_face_id),
                    modifier = Modifier.weight(1f).padding(end = 12.dp),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Switch(
                    checked = settings.appFaceIdEnabled,
                    onCheckedChange = { value -> scope.launch { repository.setAppFaceIdEnabled(value) } }
                )
            }
            Text(
                text = stringResource(R.string.about_faceid_app_face_id_desc),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (settings.appFaceIdEnabled) {
                Text(
                    text = stringResource(R.string.about_faceid_app_style),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                FaceStyleChips(
                    selected = settings.appFaceIdStyle,
                    onSelect = { style -> scope.launch { repository.setAppFaceIdStyle(style) } }
                )
            }
        }
    }
}
