package com.esde.companion.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.esde.companion.R

/** Bundles the "Load game manual..." fallback toggle - keeps [GameGuidesSettingsContent]
 * under detekt's LongParameterList threshold, same reasoning as RetroAchievementsScreensaverToggle. */
internal data class GameGuidesManualFallbackToggle(
    val enabled: Boolean,
    val onEnabledChanged: (Boolean) -> Unit,
)

/** Bundles the "Update on Screensaver" toggle - same reasoning as [GameGuidesManualFallbackToggle]. */
internal data class GameGuidesScreensaverToggle(
    val enabled: Boolean,
    val onEnabledChanged: (Boolean) -> Unit,
)

/**
 * Settings > Game Guides. Text size lives in the guide viewer itself (its own toolbar's
 * text-size buttons, persisted the same way this used to duplicate) - not repeated here, so
 * there's exactly one place that controls it. Three independent sections, each its own card:
 * [onAddGuideClicked] opens the system -> game -> GameFAQs browser drill-down (Add Guide);
 * [onBrowseDownloadedGuidesClicked] opens the system -> game -> guide drill-down over what's
 * already downloaded (see `DownloadedGuidesScreens.kt`); [onClearAllGuidesClicked] is only
 * actually invoked after the confirmation dialog below.
 */
@Composable
internal fun GameGuidesSettingsContent(
    onAddGuideClicked: () -> Unit,
    onBrowseDownloadedGuidesClicked: () -> Unit,
    onClearAllGuidesClicked: () -> Unit,
    manualFallbackToggle: GameGuidesManualFallbackToggle,
    screensaverToggle: GameGuidesScreensaverToggle,
) {
    var showClearAllConfirmation by remember { mutableStateOf(false) }

    val columnModifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    Column(
        modifier = columnModifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        GameGuidesSettingsSection(
            icon = Icons.Filled.Add,
            title = stringResource(R.string.guides_settings_add_title),
            description = stringResource(R.string.guides_settings_add_description),
            buttonLabel = stringResource(R.string.guides_settings_add_title),
            onClick = onAddGuideClicked,
        )
        ToggleSettingRow(
            icon = Icons.AutoMirrored.Filled.MenuBook,
            title = stringResource(R.string.guides_settings_manual_fallback_title),
            description = stringResource(R.string.guides_settings_manual_fallback_description),
            enabled = manualFallbackToggle.enabled,
            onEnabledChanged = manualFallbackToggle.onEnabledChanged,
        )
        ToggleSettingRow(
            icon = Icons.Filled.Nightlight,
            title = stringResource(R.string.guides_settings_screensaver_title),
            description = stringResource(R.string.guides_settings_screensaver_description),
            enabled = screensaverToggle.enabled,
            onEnabledChanged = screensaverToggle.onEnabledChanged,
        )
        GameGuidesSettingsSection(
            icon = Icons.Filled.LibraryBooks,
            title = stringResource(R.string.guides_settings_downloaded_title),
            description = stringResource(R.string.guides_settings_downloaded_description),
            buttonLabel = stringResource(R.string.guides_settings_browse_downloaded),
            onClick = onBrowseDownloadedGuidesClicked,
        )
        GameGuidesSettingsSection(
            icon = Icons.Filled.LibraryBooks,
            title = stringResource(R.string.guides_settings_clear_title),
            description = stringResource(R.string.guides_settings_clear_description),
            buttonLabel = stringResource(R.string.guides_settings_clear_button),
            onClick = { showClearAllConfirmation = true },
        )
    }

    if (showClearAllConfirmation) {
        ClearAllGuidesConfirmationDialog(
            onConfirm = {
                showClearAllConfirmation = false
                onClearAllGuidesClicked()
            },
            onDismiss = { showClearAllConfirmation = false },
        )
    }
}

@Composable
private fun ClearAllGuidesConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.guides_settings_clear_confirm_title)) },
        text = {
            Text(stringResource(R.string.guides_settings_clear_confirm_text))
        },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.guides_settings_clear_all)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) } },
    )
}

@Composable
private fun GameGuidesSettingsSection(
    icon: ImageVector,
    title: String,
    description: String,
    buttonLabel: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = SettingsItemShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = SETTINGS_PANEL_ALPHA),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingsLabel(icon = icon, text = title)
            Text(text = description, style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = onClick) {
                Text(buttonLabel)
            }
        }
    }
}
