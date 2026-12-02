/*
 * Smart Island (2026)
 * © Animesh Gupta — github.com/agupta07505
 * Licensed under the GNU GPL v3 License
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */

package com.agupta07505.smartisland.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.agupta07505.smartisland.R
import com.agupta07505.smartisland.model.DndModes
import com.agupta07505.smartisland.model.ModeKind
import com.agupta07505.smartisland.model.ModeStatus

private fun modeNameRes(kind: ModeKind): Int = when (kind) {
    ModeKind.Dnd -> R.string.mode_name_dnd
    ModeKind.TotalSilence -> R.string.mode_name_total_silence
    ModeKind.AlarmsOnly -> R.string.mode_name_alarms_only
    ModeKind.Bedtime -> R.string.mode_name_bedtime
    ModeKind.Driving -> R.string.mode_name_driving
    ModeKind.Theater -> R.string.mode_name_theater
    ModeKind.Gaming -> R.string.mode_name_gaming
    ModeKind.Work -> R.string.mode_name_work
    ModeKind.Schedule -> R.string.mode_name_schedule
    ModeKind.Custom -> R.string.mode_name_custom
    ModeKind.Silent -> R.string.mode_name_silent
    ModeKind.Vibrate -> R.string.mode_name_vibrate
}

/** The mode's name to show: the system's own name for a named mode, else the translated name of its kind. */
@Composable
internal fun modeDisplayName(mode: ModeStatus): String =
    if (mode.fromRule && mode.name.isNotBlank()) mode.name else stringResource(modeNameRes(mode.kind))

/** Translated [DndModes.detail]. */
@Composable
internal fun modeDisplayDetail(mode: ModeStatus): String = stringResource(
    when {
        mode.kind == ModeKind.Silent -> R.string.mode_detail_silent
        mode.kind == ModeKind.Vibrate -> R.string.mode_detail_vibrate
        mode.fromRule -> R.string.mode_detail_rule
        mode.filter == DndModes.FILTER_NONE -> R.string.mode_detail_none
        mode.filter == DndModes.FILTER_ALARMS -> R.string.mode_detail_alarms
        else -> R.string.mode_detail_priority
    }
)
