package com.esde.companion.ui.settings

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.ui.graphics.vector.ImageVector
import com.esde.companion.R

/**
 * Top-level settings categories shown as a list on the long-press menu's home page - see
 * LongPressSettingsMenu. Selecting one shows its subpage in place of the list. Deliberately
 * a plain enum driving boolean-ish `selectedCategory` state rather than nav-compose
 * destinations, matching how the long-press popup itself is shown/hidden from MainActivity:
 * an extra NavHost graph here would hit the same predictive-back crash (b/384186542) that
 * keeps SETTINGS out of the main graph.
 *
 * Titles/descriptions are string resource ids rather than plain strings so the category
 * metadata can follow the device locale while the enum itself stays a locale-independent
 * piece of state.
 */
enum class SettingsCategory(
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    val icon: ImageVector,
) {
    Widgets(
        titleRes = R.string.settings_category_widgets_title,
        descriptionRes = R.string.settings_category_widgets_description,
        icon = Icons.Filled.Widgets,
    ),
    UI(
        titleRes = R.string.settings_category_ui_title,
        descriptionRes = R.string.settings_category_ui_description,
        icon = Icons.Filled.Palette,
    ),
    AppDrawer(
        titleRes = R.string.settings_category_app_drawer_title,
        descriptionRes = R.string.settings_category_app_drawer_description,
        icon = Icons.Filled.Apps,
    ),
    GameGuides(
        titleRes = R.string.settings_category_game_guides_title,
        descriptionRes = R.string.settings_category_game_guides_description,
        icon = Icons.Filled.LibraryBooks,
    ),
    RetroAchievements(
        titleRes = R.string.settings_category_retro_achievements_title,
        descriptionRes = R.string.settings_category_retro_achievements_description,
        icon = Icons.Filled.EmojiEvents,
    ),
    Sound(
        titleRes = R.string.settings_category_sound_title,
        descriptionRes = R.string.settings_category_sound_description,
        icon = Icons.Filled.MusicNote,
    ),
    Other(
        titleRes = R.string.settings_category_other_title,
        descriptionRes = R.string.settings_category_other_description,
        icon = Icons.Filled.Settings,
    ),
    Setup(
        titleRes = R.string.settings_category_setup_title,
        descriptionRes = R.string.settings_category_setup_description,
        icon = Icons.Filled.Folder,
    ),
    Thor(
        titleRes = R.string.settings_category_thor_title,
        descriptionRes = R.string.settings_category_thor_description,
        icon = Icons.Filled.Devices,
    ),
}
