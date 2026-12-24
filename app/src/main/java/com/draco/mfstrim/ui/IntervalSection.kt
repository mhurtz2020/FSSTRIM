package com.draco.mfstrim.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.draco.mfstrim.R
import com.draco.mfstrim.data.TrimInterval
import com.draco.mfstrim.data.TrimInterval.Preset

@Composable
fun IntervalSection(selected: TrimInterval, onSelect: (TrimInterval) -> Unit) {
    SectionTitle(R.string.section_interval)
    Text(
        text = stringResource(R.string.interval_explainer),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
    )
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.selectableGroup()) {
            Preset.entries.forEach { preset ->
                IntervalRow(
                    title = stringResource(preset.title),
                    detail = preset.detail?.let { stringResource(it) },
                    selected = preset == selected,
                    onClick = { onSelect(preset) },
                )
            }
            if (selected is TrimInterval.Custom) {
                IntervalRow(
                    title = stringResource(R.string.interval_custom),
                    detail = stringResource(R.string.interval_custom_detail, selected.millis),
                    selected = true,
                    onClick = {},
                )
            }
        }
    }
}

@Composable
private fun IntervalRow(title: String, detail: String?, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The whole row is the control, so the button itself takes no clicks.
        RadioButton(selected = selected, onClick = null)
        Column(modifier = Modifier.padding(start = 16.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            if (detail != null) {
                Text(
                    text = detail,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@get:StringRes
private val Preset.title: Int
    get() = when (this) {
        Preset.SystemDefault -> R.string.interval_default
        Preset.Never -> R.string.interval_never
        Preset.EveryBoot -> R.string.interval_every_boot
        Preset.OneDay -> R.string.interval_1_day
        Preset.TwoDays -> R.string.interval_2_days
        Preset.ThreeDays -> R.string.interval_3_days
        Preset.OneWeek -> R.string.interval_7_days
        Preset.ThirtyDays -> R.string.interval_30_days
    }

@get:StringRes
private val Preset.detail: Int?
    get() = when (this) {
        Preset.SystemDefault -> R.string.interval_default_detail
        Preset.EveryBoot -> R.string.interval_every_boot_detail
        else -> null
    }
