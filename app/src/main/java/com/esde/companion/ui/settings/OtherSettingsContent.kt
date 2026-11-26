package com.esde.companion.ui.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.esde.companion.R
import com.esde.companion.domain.model.UpdateCheckResult

@Composable
internal fun OtherSettingsContent(
    updateCheckResult: UpdateCheckResult?,
    isCheckingForUpdate: Boolean,
    onCheckForUpdatesClicked: () -> Unit,
    closeCompanionOnQuitEnabled: Boolean,
    onCloseCompanionOnQuitEnabledChanged: (Boolean) -> Unit,
    launchEsdeOnStartEnabled: Boolean,
    onLaunchEsdeOnStartEnabledChanged: (Boolean) -> Unit,
    debugLoggingEnabled: Boolean,
    onDebugLoggingEnabledChanged: (Boolean) -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        CheckForUpdatesRow(updateCheckResult, isCheckingForUpdate, onCheckForUpdatesClicked)
        CloseCompanionOnQuitSetting(
            enabled = closeCompanionOnQuitEnabled,
            onEnabledChanged = onCloseCompanionOnQuitEnabledChanged,
        )
        LaunchEsdeOnStartSetting(
            enabled = launchEsdeOnStartEnabled,
            onEnabledChanged = onLaunchEsdeOnStartEnabledChanged,
        )
        DebugLoggingSetting(
            enabled = debugLoggingEnabled,
            onEnabledChanged = onDebugLoggingEnabledChanged,
        )
    }
}

/**
 * Top item of Other Settings - manual "Check for Updates" entry. [checkResult] is null
 * until the first manual check completes (the silent startup check never sets it - see
 * UpdateUiState's kdoc), in which case no status text is shown yet.
 */
@Composable
internal fun CheckForUpdatesRow(
    checkResult: UpdateCheckResult?,
    isChecking: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = SettingsItemShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = SETTINGS_PANEL_ALPHA),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SettingsLabel(icon = Icons.Filled.SystemUpdate, text = stringResource(R.string.other_check_updates))
            CheckForUpdatesStatus(checkResult = checkResult, isChecking = isChecking)
        }
    }
}

/**
 * A standalone composable (not inlined into [Row]'s own content lambda) so its `AnimatedContent`
 * call has no ambient `RowScope` receiver in lexical scope - the same overload-ambiguity compile
 * error already hit and fixed this way elsewhere in this app (see `GameGuidesBrowserScreen.kt`'s
 * `DownloadButton`).
 */
@Composable
private fun CheckForUpdatesStatus(
    checkResult: UpdateCheckResult?,
    isChecking: Boolean,
) {
    AnimatedContent(targetState = isChecking to checkResult, label = "checkForUpdatesStatus") { (checking, result) ->
        when {
            checking -> CircularProgressIndicator(modifier = Modifier.size(20.dp))
            result != null -> Text(text = result.statusText(), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun UpdateCheckResult.statusText(): String =
    when (this) {
        is UpdateCheckResult.UpdateAvailable -> stringResource(R.string.other_update_available)
        UpdateCheckResult.UpToDate -> stringResource(R.string.other_up_to_date)
        is UpdateCheckResult.Failed -> stringResource(R.string.other_check_failed)
    }

@Composable
private fun CloseCompanionOnQuitSetting(
    enabled: Boolean,
    onEnabledChanged: (Boolean) -> Unit,
) {
    val hapticFeedback = LocalHapticFeedback.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = SettingsItemShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = SETTINGS_PANEL_ALPHA),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SettingsLabel(
                icon = Icons.AutoMirrored.Filled.ExitToApp,
                text = stringResource(R.string.other_close_on_quit_title),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.other_close_on_quit_description),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = enabled,
                    onCheckedChange = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                        onEnabledChanged(it)
                    },
                )
            }
        }
    }
}

@Composable
private fun LaunchEsdeOnStartSetting(
    enabled: Boolean,
    onEnabledChanged: (Boolean) -> Unit,
) {
    val hapticFeedback = LocalHapticFeedback.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = SettingsItemShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = SETTINGS_PANEL_ALPHA),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SettingsLabel(icon = Icons.Filled.RocketLaunch, text = stringResource(R.string.other_launch_esde_title))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.other_launch_esde_description),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = enabled,
                    onCheckedChange = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                        onEnabledChanged(it)
                    },
                )
            }
        }
    }
}

@Composable
private fun DebugLoggingSetting(
    enabled: Boolean,
    onEnabledChanged: (Boolean) -> Unit,
) {
    val hapticFeedback = LocalHapticFeedback.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = SettingsItemShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = SETTINGS_PANEL_ALPHA),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SettingsLabel(icon = Icons.Filled.BugReport, text = stringResource(R.string.other_debug_logging_title))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.other_debug_logging_description),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = enabled,
                    onCheckedChange = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                        onEnabledChanged(it)
                    },
                )
            }
        }
    }
}
