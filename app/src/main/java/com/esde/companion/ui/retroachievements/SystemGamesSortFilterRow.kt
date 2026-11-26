// Multiple top-level declarations (a data class plus several functions) here - naming the file
// after any single one of them would be misleading.
@file:Suppress("MatchingDeclarationName")

package com.esde.companion.ui.retroachievements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cottage
import androidx.compose.material.icons.filled.DonutLarge
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.HighlightOff
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Timelapse
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.esde.companion.R
import com.esde.companion.domain.model.HasAchievementsFilter
import com.esde.companion.domain.model.ProgressFilter
import com.esde.companion.domain.model.RetroGameType
import com.esde.companion.domain.model.SystemGameFilters
import com.esde.companion.domain.model.SystemGameSortOrder

/**
 * Bundles the system-wide games browser's four dropdown selections - see
 * [AchievementListControls]'s kdoc for why this bundling exists (keeping the functions below
 * under detekt's parameter-count limit despite four independent controls).
 */
internal data class SystemGamesFilterControls(
    val sort: DropdownSelection<SystemGameSortOrder>,
    val gameTypes: DropdownSelection<Set<RetroGameType>>,
    val hasAchievements: DropdownSelection<HasAchievementsFilter>,
    val progress: DropdownSelection<ProgressFilter>,
)

/** Builds each field's [DropdownSelection] from one [SystemGameFilters] value + setter pair. */
internal fun systemGamesFilterControls(
    filters: SystemGameFilters,
    onFiltersChanged: (SystemGameFilters) -> Unit,
): SystemGamesFilterControls {
    val hasAchievementsSelection =
        DropdownSelection(filters.hasAchievements) { onFiltersChanged(filters.copy(hasAchievements = it)) }
    return SystemGamesFilterControls(
        sort = DropdownSelection(filters.sortOrder) { onFiltersChanged(filters.copy(sortOrder = it)) },
        gameTypes = DropdownSelection(filters.gameTypes) { onFiltersChanged(filters.copy(gameTypes = it)) },
        hasAchievements = hasAchievementsSelection,
        progress = DropdownSelection(filters.progress) { onFiltersChanged(filters.copy(progress = it)) },
    )
}

/**
 * Forced into its own file - [RetroAchievementsSystemGamesScreen] is already at detekt's
 * 10-function-per-file ceiling.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SystemGamesSortFilterRow(
    controls: SystemGamesFilterControls,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SingleSelectDropdownChip(
            title = stringResource(R.string.ra_sort_order),
            options =
                SystemGameSortOrder.entries.map { order ->
                    DropdownOption(order, stringResource(order.displayLabelRes()), order.icon())
                },
            selection = controls.sort,
        )
        MultiSelectDropdownChip(
            title = stringResource(R.string.ra_game_type),
            options = RetroGameType.entries.map { DropdownOption(it, stringResource(it.displayLabelRes()), it.icon()) },
            selection = controls.gameTypes,
        )
        SingleSelectDropdownChip(
            title = stringResource(R.string.ra_has_achievements),
            options =
                HasAchievementsFilter.entries.map { filterOption ->
                    DropdownOption(filterOption, stringResource(filterOption.displayLabelRes()), filterOption.icon())
                },
            selection = controls.hasAchievements,
        )
        SingleSelectDropdownChip(
            title = stringResource(R.string.ra_progress),
            options =
                ProgressFilter.entries.map { filterOption ->
                    DropdownOption(filterOption, stringResource(filterOption.displayLabelRes()), filterOption.icon())
                },
            selection = controls.progress,
        )
    }
}

private fun SystemGameSortOrder.displayLabelRes(): Int =
    when (this) {
        SystemGameSortOrder.AchievementsMost -> R.string.ra_sort_achievements_most
        SystemGameSortOrder.AchievementsLeast -> R.string.ra_sort_achievements_least
        SystemGameSortOrder.PointsMost -> R.string.ra_sort_points_most
        SystemGameSortOrder.PointsLeast -> R.string.ra_sort_points_least
        SystemGameSortOrder.ProgressMost -> R.string.ra_sort_progress_most
        SystemGameSortOrder.ProgressLeast -> R.string.ra_sort_progress_least
        SystemGameSortOrder.TitleAToZ -> R.string.ra_sort_title_az
        SystemGameSortOrder.TitleZToA -> R.string.ra_sort_title_za
    }

private fun SystemGameSortOrder.icon(): ImageVector =
    when (this) {
        SystemGameSortOrder.AchievementsMost -> Icons.Filled.EmojiEvents
        SystemGameSortOrder.AchievementsLeast -> Icons.Filled.EmojiEvents
        SystemGameSortOrder.PointsMost -> Icons.Filled.Star
        SystemGameSortOrder.PointsLeast -> Icons.Filled.Star
        SystemGameSortOrder.ProgressMost -> Icons.Filled.DonutLarge
        SystemGameSortOrder.ProgressLeast -> Icons.Filled.DonutLarge
        SystemGameSortOrder.TitleAToZ -> Icons.Filled.SortByAlpha
        SystemGameSortOrder.TitleZToA -> Icons.Filled.SortByAlpha
    }

private fun RetroGameType.displayLabelRes(): Int =
    when (this) {
        RetroGameType.Retail -> R.string.ra_game_type_retail
        RetroGameType.Hack -> R.string.ra_game_type_hack
        RetroGameType.Homebrew -> R.string.ra_game_type_homebrew
        RetroGameType.Prototype -> R.string.ra_game_type_prototype
        RetroGameType.Unlicensed -> R.string.ra_game_type_unlicensed
        RetroGameType.Demo -> R.string.ra_game_type_demo
    }

private fun RetroGameType.icon(): ImageVector =
    when (this) {
        RetroGameType.Retail -> Icons.Filled.Storefront
        RetroGameType.Hack -> Icons.Filled.Extension
        RetroGameType.Homebrew -> Icons.Filled.Cottage
        RetroGameType.Prototype -> Icons.Filled.Science
        RetroGameType.Unlicensed -> Icons.Filled.Block
        RetroGameType.Demo -> Icons.Filled.PlayCircleOutline
    }

private fun HasAchievementsFilter.displayLabelRes(): Int =
    when (this) {
        HasAchievementsFilter.Yes -> R.string.common_yes
        HasAchievementsFilter.No -> R.string.common_no
        HasAchievementsFilter.Both -> R.string.ra_both
    }

private fun HasAchievementsFilter.icon(): ImageVector =
    when (this) {
        HasAchievementsFilter.Yes -> Icons.Filled.CheckCircle
        HasAchievementsFilter.No -> Icons.Filled.HighlightOff
        HasAchievementsFilter.Both -> Icons.Filled.AllInclusive
    }

private fun ProgressFilter.displayLabelRes(): Int =
    when (this) {
        ProgressFilter.AllGames -> R.string.ra_progress_all_games
        ProgressFilter.None -> R.string.ra_progress_none
        ProgressFilter.Some -> R.string.ra_progress_some
        ProgressFilter.Beaten -> R.string.ra_progress_completed
        ProgressFilter.Mastered -> R.string.ra_progress_mastered
    }

private fun ProgressFilter.icon(): ImageVector =
    when (this) {
        ProgressFilter.AllGames -> Icons.Filled.Apps
        ProgressFilter.None -> Icons.Filled.RadioButtonUnchecked
        ProgressFilter.Some -> Icons.Filled.Timelapse
        ProgressFilter.Beaten -> Icons.Filled.CheckCircle
        ProgressFilter.Mastered -> Icons.Filled.EmojiEvents
    }
