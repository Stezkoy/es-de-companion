package com.esde.companion.ui.retroachievements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.esde.companion.R
import com.esde.companion.domain.model.LeaderboardSortOrder

/**
 * The sort control above the leaderboard list - same [FlowRow]/[SingleSelectDropdownChip] shape
 * as [AchievementSortFilterRow], but with no filter/display chip (neither applies to
 * leaderboards - see [LeaderboardSortOrder]'s kdoc).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LeaderboardSortRow(
    sort: DropdownSelection<LeaderboardSortOrder>,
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
                LeaderboardSortOrder.entries.map { order ->
                    DropdownOption(order, stringResource(order.displayLabelRes()), order.icon())
                },
            selection = sort,
        )
    }
}

private fun LeaderboardSortOrder.displayLabelRes(): Int =
    when (this) {
        LeaderboardSortOrder.DisplayOrderFirst -> R.string.ra_sort_display_first
        LeaderboardSortOrder.DisplayOrderLast -> R.string.ra_sort_display_last
        LeaderboardSortOrder.TitleAToZ -> R.string.ra_sort_title_az
        LeaderboardSortOrder.TitleZToA -> R.string.ra_sort_title_za
        LeaderboardSortOrder.MyRankBest -> R.string.ra_sort_my_rank_best
        LeaderboardSortOrder.MyRankWorst -> R.string.ra_sort_my_rank_worst
    }

private fun LeaderboardSortOrder.icon(): ImageVector =
    when (this) {
        LeaderboardSortOrder.DisplayOrderFirst -> Icons.AutoMirrored.Filled.List
        LeaderboardSortOrder.DisplayOrderLast -> Icons.AutoMirrored.Filled.List
        LeaderboardSortOrder.TitleAToZ -> Icons.Filled.SortByAlpha
        LeaderboardSortOrder.TitleZToA -> Icons.Filled.SortByAlpha
        LeaderboardSortOrder.MyRankBest -> Icons.Filled.EmojiEvents
        LeaderboardSortOrder.MyRankWorst -> Icons.Filled.EmojiEvents
    }
