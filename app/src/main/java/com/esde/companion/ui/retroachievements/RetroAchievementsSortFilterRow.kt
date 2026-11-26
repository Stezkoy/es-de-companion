package com.esde.companion.ui.retroachievements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.esde.companion.R
import com.esde.companion.domain.model.AchievementDisplayField
import com.esde.companion.domain.model.AchievementFilterOption
import com.esde.companion.domain.model.AchievementSortOrder

/**
 * The sort/filter/display controls above the achievement list - same options RetroAchievements'
 * own website offers (see [AchievementSortOrder]/[AchievementFilterOption]), presented as small
 * dropdown chips rather than a settings-style panel, since this is a transient view preference
 * for the current visit, not something worth a dedicated settings screen. A [FlowRow] rather
 * than a plain `Row` since three chips (four on the system games browser's own row, see
 * `SystemGamesSortFilterRow`) don't reliably fit one line on a phone-width screen - excess
 * chips wrap to a second line instead of being clipped or scrolled off undiscoverably.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AchievementSortFilterRow(
    sort: DropdownSelection<AchievementSortOrder>,
    filter: DropdownSelection<Set<AchievementFilterOption>>,
    display: DropdownSelection<AchievementDisplayField>,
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
                AchievementSortOrder.entries.map { order ->
                    DropdownOption(order, stringResource(order.displayLabelRes()), order.icon())
                },
            selection = sort,
        )
        MultiSelectDropdownChip(
            title = stringResource(R.string.ra_filter),
            options =
                AchievementFilterOption.entries.map { filterOption ->
                    DropdownOption(filterOption, stringResource(filterOption.displayLabelRes()), filterOption.icon())
                },
            selection = filter,
        )
        SingleSelectDropdownChip(
            title = stringResource(R.string.ra_display),
            options =
                AchievementDisplayField.entries.map { field ->
                    DropdownOption(field, stringResource(field.displayLabelRes()), field.icon())
                },
            selection = display,
        )
    }
}

private fun AchievementSortOrder.displayLabelRes(): Int =
    when (this) {
        AchievementSortOrder.UnlockedFirst -> R.string.ra_sort_unlocked_first
        AchievementSortOrder.DisplayOrderFirst -> R.string.ra_sort_display_first
        AchievementSortOrder.DisplayOrderLast -> R.string.ra_sort_display_last
        AchievementSortOrder.WonByMost -> R.string.ra_sort_won_by_most
        AchievementSortOrder.WonByLeast -> R.string.ra_sort_won_by_least
        AchievementSortOrder.PointsMost -> R.string.ra_sort_points_most
        AchievementSortOrder.PointsLeast -> R.string.ra_sort_points_least
        AchievementSortOrder.TitleAToZ -> R.string.ra_sort_title_az
        AchievementSortOrder.TitleZToA -> R.string.ra_sort_title_za
        AchievementSortOrder.TypeAscending -> R.string.ra_sort_type_asc
        AchievementSortOrder.TypeDescending -> R.string.ra_sort_type_desc
    }

private fun AchievementSortOrder.icon(): ImageVector =
    when (this) {
        AchievementSortOrder.UnlockedFirst -> Icons.Filled.LockOpen
        AchievementSortOrder.DisplayOrderFirst -> Icons.AutoMirrored.Filled.List
        AchievementSortOrder.DisplayOrderLast -> Icons.AutoMirrored.Filled.List
        AchievementSortOrder.WonByMost -> Icons.Filled.People
        AchievementSortOrder.WonByLeast -> Icons.Filled.People
        AchievementSortOrder.PointsMost -> Icons.Filled.Star
        AchievementSortOrder.PointsLeast -> Icons.Filled.Star
        AchievementSortOrder.TitleAToZ -> Icons.Filled.SortByAlpha
        AchievementSortOrder.TitleZToA -> Icons.Filled.SortByAlpha
        AchievementSortOrder.TypeAscending -> Icons.Filled.Category
        AchievementSortOrder.TypeDescending -> Icons.Filled.Category
    }

private fun AchievementFilterOption.displayLabelRes(): Int =
    when (this) {
        AchievementFilterOption.MissableOnly -> R.string.ra_filter_missable_only
        AchievementFilterOption.LockedOnly -> R.string.ra_filter_locked_only
    }

private fun AchievementFilterOption.icon(): ImageVector =
    when (this) {
        AchievementFilterOption.MissableOnly -> Icons.Filled.Warning
        AchievementFilterOption.LockedOnly -> Icons.Filled.Lock
    }

private fun AchievementDisplayField.displayLabelRes(): Int =
    when (this) {
        AchievementDisplayField.UnlockRate -> R.string.ra_display_unlock_rate
        AchievementDisplayField.Points -> R.string.ra_display_points
        AchievementDisplayField.TotalUnlocks -> R.string.ra_display_total_unlocks
        AchievementDisplayField.HardcoreUnlocks -> R.string.ra_display_hardcore_unlocks
    }

private fun AchievementDisplayField.icon(): ImageVector =
    when (this) {
        AchievementDisplayField.UnlockRate -> Icons.Filled.Percent
        AchievementDisplayField.Points -> Icons.Filled.Star
        AchievementDisplayField.TotalUnlocks -> Icons.Filled.People
        AchievementDisplayField.HardcoreUnlocks -> Icons.Filled.FitnessCenter
    }
