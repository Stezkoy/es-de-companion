package com.esde.companion.ui.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.BrandingWatermark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PermMedia
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.esde.companion.R
import com.esde.companion.data.storage.SafPathResolver
import com.esde.companion.domain.model.LogFolderValidation
import com.esde.companion.domain.model.MediaFolderValidation

@Composable
internal fun SetupSettingsContent(
    uiState: SettingsUiState,
    onLogFolderPicked: (String) -> Unit,
    onMediaFolderPicked: (String) -> Unit,
    onCustomSystemImagesFolderPicked: (String) -> Unit,
    onCustomSystemImagesFolderCleared: () -> Unit,
    onCustomLogosFolderPicked: (String) -> Unit,
    onCustomLogosFolderCleared: () -> Unit,
    onCustomMusicFolderPicked: (String) -> Unit,
    onCustomMusicFolderCleared: () -> Unit,
    onExportBackup: suspend () -> String,
    onRestoreBackup: suspend (String) -> Result<Unit>,
    onBackupMessage: (String) -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        if (!uiState.permissionGranted) {
            Text(stringResource(R.string.setup_permission_warning))
        }

        FolderSetting(
            label = { SettingsLabel(icon = Icons.Filled.Folder, text = stringResource(R.string.setup_esde_folder)) },
            path = uiState.logFolderPath,
            statusText = uiState.logFolderValidation.toStatusText().unlessValidating(uiState.isValidatingLogFolder),
            onPick = { uri -> SafPathResolver.resolvePath(uri)?.let(onLogFolderPicked) },
        )

        FolderSetting(
            label = {
                SettingsLabel(icon = Icons.Filled.PermMedia, text = stringResource(R.string.setup_media_folder))
            },
            path = uiState.mediaFolderPath,
            statusText = uiState.mediaFolderValidation.toStatusText().unlessValidating(uiState.isValidatingMediaFolder),
            onPick = { uri -> SafPathResolver.resolvePath(uri)?.let(onMediaFolderPicked) },
        )

        CustomFolderSettings(
            uiState = uiState,
            onCustomSystemImagesFolderPicked = onCustomSystemImagesFolderPicked,
            onCustomSystemImagesFolderCleared = onCustomSystemImagesFolderCleared,
            onCustomLogosFolderPicked = onCustomLogosFolderPicked,
            onCustomLogosFolderCleared = onCustomLogosFolderCleared,
            onCustomMusicFolderPicked = onCustomMusicFolderPicked,
            onCustomMusicFolderCleared = onCustomMusicFolderCleared,
        )

        BackupRestoreSetting(
            onExportBackup = onExportBackup,
            onRestoreBackup = onRestoreBackup,
            onMessage = onBackupMessage,
        )
    }
}

/** The three optional custom-media folder pickers on the Setup page, split out of
 * [SetupSettingsContent] purely to stay under detekt's LongMethod threshold. */
@Composable
private fun CustomFolderSettings(
    uiState: SettingsUiState,
    onCustomSystemImagesFolderPicked: (String) -> Unit,
    onCustomSystemImagesFolderCleared: () -> Unit,
    onCustomLogosFolderPicked: (String) -> Unit,
    onCustomLogosFolderCleared: () -> Unit,
    onCustomMusicFolderPicked: (String) -> Unit,
    onCustomMusicFolderCleared: () -> Unit,
) {
    OptionalFolderSetting(
        label = {
            SettingsLabel(icon = Icons.Filled.Image, text = stringResource(R.string.setup_custom_system_images_folder))
        },
        path = uiState.customSystemImagesFolderPath,
        statusText =
            uiState.customSystemImagesFolderValidation.toStatusText()
                .unlessValidating(uiState.isValidatingCustomSystemImagesFolder),
        onPick = { uri -> SafPathResolver.resolvePath(uri)?.let(onCustomSystemImagesFolderPicked) },
        onClear = onCustomSystemImagesFolderCleared,
    )

    OptionalFolderSetting(
        label = {
            SettingsLabel(
                icon = Icons.AutoMirrored.Filled.BrandingWatermark,
                text = stringResource(R.string.setup_custom_logos_folder),
            )
        },
        path = uiState.customLogosFolderPath,
        statusText =
            uiState.customLogosFolderValidation.toStatusText()
                .unlessValidating(uiState.isValidatingCustomLogosFolder),
        onPick = { uri -> SafPathResolver.resolvePath(uri)?.let(onCustomLogosFolderPicked) },
        onClear = onCustomLogosFolderCleared,
    )

    OptionalFolderSetting(
        label = {
            SettingsLabel(icon = Icons.Filled.MusicNote, text = stringResource(R.string.setup_custom_music_folder))
        },
        path = uiState.customMusicFolderPath,
        statusText =
            uiState.customMusicFolderValidation.toStatusText()
                .unlessValidating(uiState.isValidatingCustomMusicFolder),
        onPick = { uri -> SafPathResolver.resolvePath(uri)?.let(onCustomMusicFolderPicked) },
        onClear = onCustomMusicFolderCleared,
    )
}

/**
 * [FolderSetting] and [OptionalFolderSetting] take their name as a `label` slot (rather
 * than a plain `String` + `ImageVector` pair) and fold `isValidating`/`statusText` into one
 * nullable `statusText` (null means "still validating") purely to stay under detekt's
 * `LongParameterList` threshold once an icon joined the parameter list - not a design this
 * pair otherwise needed.
 */
@Composable
private fun FolderSetting(
    label: @Composable () -> Unit,
    path: String,
    statusText: String?,
    onPick: (Uri) -> Unit,
) {
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
            uri?.let(onPick)
        }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = SettingsItemShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = SETTINGS_PANEL_ALPHA),
    ) {
        Column(
            modifier = Modifier.padding(16.dp).animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            label()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = path,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { launcher.launch(null) }) {
                    Icon(
                        imageVector = Icons.Filled.Folder,
                        contentDescription = stringResource(R.string.setup_change_folder),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            FolderValidationStatus(statusText)
        }
    }
}

/**
 * The validating spinner <-> resolved status text swap shared by [FolderSetting] and
 * [OptionalFolderSetting] - crossfaded rather than a hard cut, with the containing Column's
 * `animateContentSize()` smoothing the accompanying height change between the two.
 */
@Composable
private fun FolderValidationStatus(statusText: String?) {
    Crossfade(targetState = statusText, label = "folderValidationStatus") { targetStatusText ->
        if (targetStatusText == null) {
            CircularProgressIndicator()
        } else {
            Text(text = targetStatusText, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun OptionalFolderSetting(
    label: @Composable () -> Unit,
    path: String?,
    statusText: String?,
    onPick: (Uri) -> Unit,
    onClear: () -> Unit,
) {
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
            uri?.let(onPick)
        }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = SettingsItemShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = SETTINGS_PANEL_ALPHA),
    ) {
        Column(
            modifier = Modifier.padding(16.dp).animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            label()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = path ?: stringResource(R.string.setup_not_set),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                if (path != null) {
                    IconButton(onClick = onClear) {
                        Icon(
                            imageVector = Icons.Filled.Clear,
                            contentDescription = stringResource(R.string.setup_clear_folder),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                IconButton(onClick = { launcher.launch(null) }) {
                    Icon(
                        imageVector = Icons.Filled.Folder,
                        contentDescription = stringResource(R.string.setup_choose_folder),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            if (path != null) {
                FolderValidationStatus(statusText)
            }
        }
    }
}

/**
 * Null while still validating (see [FolderSetting]/[OptionalFolderSetting]'s `statusText`),
 * the computed text otherwise.
 */
private fun String.unlessValidating(isValidating: Boolean): String? = if (isValidating) null else this

@Composable
private fun LogFolderValidation?.toStatusText(): String =
    when (this) {
        null -> ""
        is LogFolderValidation.FolderNotFound -> stringResource(R.string.setup_folder_not_found)
        is LogFolderValidation.FolderFound ->
            if (settingsFileFound) {
                stringResource(R.string.setup_settings_file_found)
            } else {
                stringResource(R.string.setup_folder_wrong)
            }
    }

@Composable
private fun MediaFolderValidation?.toStatusText(): String =
    when (this) {
        null -> ""
        is MediaFolderValidation.FolderNotFound -> stringResource(R.string.setup_folder_not_found)
        is MediaFolderValidation.FolderFound -> stringResource(R.string.setup_folder_found)
    }
