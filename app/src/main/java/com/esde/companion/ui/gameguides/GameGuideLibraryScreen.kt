@file:Suppress("TooManyFunctions")

package com.esde.companion.ui.gameguides

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.esde.companion.R
import com.esde.companion.domain.model.DownloadedGameGuide
import com.esde.companion.domain.model.GameGuideFormat
import com.esde.companion.ui.settings.SettingsLabel
import com.esde.companion.ui.theme.LocalIsDarkTheme
import com.esde.companion.ui.widgets.fallbackBackgroundAssetPath
import java.util.Locale
import kotlin.math.roundToInt

private const val BYTES_PER_KB = 1024.0
private const val BYTES_PER_MB = BYTES_PER_KB * 1024.0
private const val PERCENT_MULTIPLIER = 100

// Same 16dp rounding used for every other card-like row in the app (Settings' SettingsItemShape,
// the RetroAchievements/leaderboard tiles) so a guide's row reads as the same kind of surface.
private val GUIDE_ROW_SHAPE = RoundedCornerShape(16.dp)

/** Downloaded guides and the Game Manual for the current game (Game Guides FAB) - reopen a
 * saved guide/manual, delete a guide, or use the "+" dropdown to add another guide (Import a
 * file, or browse GameFAQs). Always shows both sections, even when one or both are empty
 * (see [GameGuidesUiState.Library]'s kdoc) - each empty section renders its own note rather
 * than this screen ever falling back to the Browser on its own. */
@Composable
fun GameGuideLibraryScreen(
    state: GameGuidesUiState.Library,
    actions: GameGuideLibraryActions,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = actions.onClose)

    // Surface with an explicit contentColor, not a plain Modifier.background - this screen
    // is drawn as an overlay above the main screen/widgets with no ancestor Surface of its
    // own to inherit a correct LocalContentColor from (unlike the long-press Settings menu,
    // whose wrapping Surface lives one level up in MainScreen.kt), so Text/Icons below would
    // otherwise fall back to Compose's default black content color regardless of theme (see
    // GameGuideViewerScreen's matching fix) - color is left transparent here specifically so
    // the wallpaper image behind it (same asset/light-dark selection as the Settings menu's
    // own backdrop) shows through, rather than being painted over by a solid background.
    Surface(
        modifier = modifier.fillMaxSize(),
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = fallbackBackgroundAssetPath(LocalIsDarkTheme.current),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                GuideLibraryHeader(gameName = state.gameName, actions = actions)
                GuideLibraryList(state = state, actions = actions)
            }
        }
    }
}

// No per-row icon/title here (deliberately removed, see GuideRow) - each row only ever needs
// the guide's own title, but the game name is still shown once, here in the header, so it's
// clear at a glance which game's guides this list belongs to.
@Composable
private fun GuideLibraryHeader(
    gameName: String,
    actions: GameGuideLibraryActions,
) {
    val importLauncher = rememberGuideImportLauncher(onImported = actions.onImportGuide)
    var showAddMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = gameName,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
        )
        Box {
            IconButton(onClick = { showAddMenu = true }) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.guides_library_add))
            }
            DropdownMenu(expanded = showAddMenu, onDismissRequest = { showAddMenu = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.guides_library_import)) },
                    onClick = {
                        showAddMenu = false
                        importLauncher()
                    },
                )
                DropdownMenuItem(
                    text = { Text("GameFAQs") },
                    onClick = {
                        showAddMenu = false
                        actions.onBrowseGameFaqs()
                    },
                )
            }
        }
        IconButton(onClick = actions.onClose) {
            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.common_close))
        }
    }
}

@Composable
private fun GuideLibraryList(
    state: GameGuidesUiState.Library,
    actions: GameGuideLibraryActions,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item { SectionHeader(icon = Icons.Filled.LibraryBooks, title = stringResource(R.string.guides_library_guides)) }
        if (state.guides.isEmpty()) {
            item { GuideSectionEmptyNote(stringResource(R.string.guides_library_empty)) }
        } else {
            items(state.guides, key = { it.id }) { guide ->
                GuideRow(
                    guide = guide,
                    readingProgressFraction = state.readingProgressByGuideId[guide.id] ?: 0f,
                    onOpen = { actions.onOpenGuide(guide) },
                    onDelete = { actions.onDeleteGuide(guide) },
                    modifier = Modifier.animateItem(),
                )
            }
        }
        item {
            SectionHeader(
                icon = Icons.AutoMirrored.Filled.MenuBook,
                title = stringResource(R.string.game_manual_title),
            )
        }
        if (state.manualPdfPath != null) {
            item { ManualRow(pdfPath = state.manualPdfPath, onOpen = actions.onOpenManual) }
        } else {
            item { GuideSectionEmptyNote(stringResource(R.string.guides_library_no_manual)) }
        }
    }
}

/** Same icon-in-accent-square + label style as the main long-press menu's category rows
 * (see [SettingsLabel]) - a "Guides"/"Game Manual" section reads as the same kind of named
 * group as a Settings category, rather than a plain unadorned heading. */
@Composable
private fun SectionHeader(
    icon: ImageVector,
    title: String,
) {
    SettingsLabel(
        icon = icon,
        text = title,
        style = MaterialTheme.typography.titleSmall,
        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
    )
}

@Composable
private fun GuideSectionEmptyNote(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.padding(vertical = 4.dp),
    )
}

@Composable
private fun GuideRow(
    guide: DownloadedGameGuide,
    readingProgressFraction: Float,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hapticFeedback = LocalHapticFeedback.current
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    // Surface's own onClick (not a plain Modifier.clickable) so the ripple is clipped to
    // GUIDE_ROW_SHAPE instead of the row's full rectangular bounds - the same shape/onClick
    // pairing SettingsCategoryRow/ToggleSettingRow use. [modifier] carries LazyItemScope's own
    // Modifier.animateItem() from the caller, so a delete animates the row out instead of
    // cutting it away instantly.
    Surface(
        onClick = onOpen,
        modifier = modifier.fillMaxWidth(),
        shape = GUIDE_ROW_SHAPE,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = guide.title,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = guideSubtitle(guide, readingProgressFraction),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            // weight(1f) above keeps this visible regardless of title length - guide.title
            // comes straight from the source page's own <title> (see
            // GameFaqsBrowserBridge.DETECT_SCRIPT), which for an in-line HTML guide is
            // often long enough (e.g. "... FAQ/Walkthrough by ... - GameFAQs") to otherwise
            // push this off the edge of the row instead of just truncating the title text.
            IconButton(
                onClick = {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                    showDeleteConfirmation = true
                },
            ) {
                Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.common_delete))
            }
        }
    }

    // Same confirmation Settings > Game Guides > Browse Downloaded Guides already gates its
    // own per-row delete behind (DeleteGuideConfirmationDialog) - this row sits right next to
    // the tappable Open row here too, so it gets the same mis-tap protection.
    if (showDeleteConfirmation) {
        DeleteGuideConfirmationDialog(
            guideTitle = guide.title,
            onConfirm = {
                showDeleteConfirmation = false
                onDelete()
            },
            onDismiss = { showDeleteConfirmation = false },
        )
    }
}

@Composable
private fun DeleteGuideConfirmationDialog(
    guideTitle: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.guides_delete_confirm_title)) },
        text = { Text(stringResource(R.string.guides_delete_confirm_text, guideTitle)) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.common_delete)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) } },
    )
}

/** The Game Manual section's row - same shape as [GuideRow] but with no delete affordance
 * (a manual isn't something this screen can remove) and disabled ([Surface.onClick] omitted)
 * when [onOpen] is null - see [GameGuideLibraryActions]'s kdoc for when that happens. Shows
 * [pdfPath]'s own filename rather than a generic "Game Manual" label, so a game with more than
 * one manual variant (e.g. a region- or revision-specific PDF) is actually distinguishable. */
@Composable
private fun ManualRow(
    pdfPath: String,
    onOpen: (() -> Unit)?,
) {
    Surface(
        onClick = onOpen ?: {},
        enabled = onOpen != null,
        modifier = Modifier.fillMaxWidth(),
        shape = GUIDE_ROW_SHAPE,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = pdfPath.substringAfterLast('/'),
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun guideSubtitle(
    guide: DownloadedGameGuide,
    readingProgressFraction: Float,
): String {
    val percent = (readingProgressFraction * PERCENT_MULTIPLIER).roundToInt().coerceIn(0, PERCENT_MULTIPLIER)
    return stringResource(
        R.string.guides_library_read_percent,
        guide.format.shortLabel(),
        formatGuideSize(guide.sizeBytes),
        percent,
    )
}

private fun GameGuideFormat.shortLabel(): String =
    when (this) {
        GameGuideFormat.PlainText -> "TXT"
        GameGuideFormat.Html -> "HTML"
        GameGuideFormat.Pdf -> "PDF"
        GameGuideFormat.Image -> "IMG"
    }

private fun formatGuideSize(bytes: Long): String =
    when {
        bytes < BYTES_PER_KB -> "$bytes B"
        bytes < BYTES_PER_MB -> "${(bytes / BYTES_PER_KB).roundToInt()} KB"
        else -> String.format(Locale.US, "%.1f MB", bytes / BYTES_PER_MB)
    }
