package com.esde.companion.ui.widgets.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.esde.companion.R
import com.esde.companion.domain.model.NoRatingBehavior
import com.esde.companion.domain.model.PlaytimeStatsMode
import com.esde.companion.domain.model.WidgetType
import com.esde.companion.ui.SegmentedButtonLabel
import kotlin.math.roundToInt

private const val PERCENT_MULTIPLIER = 100

@Composable
internal fun GameDescriptionConfig(
    current: WidgetType.GameDescription,
    onChange: (WidgetType.GameDescription) -> Unit,
) {
    val hapticFeedback = LocalHapticFeedback.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.widget_config_text_size, current.fontSizeSp.roundToInt()),
                style = MaterialTheme.typography.titleSmall,
            )
            Slider(
                value = current.fontSizeSp,
                onValueChange = { onChange(current.copy(fontSizeSp = it)) },
                valueRange = 10f..36f,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = stringResource(R.string.widget_config_text_color), style = MaterialTheme.typography.titleSmall)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                COLOR_PRESETS.forEach { colorArgb ->
                    Box(
                        modifier =
                            Modifier
                                .padding(4.dp)
                                .size(36.dp)
                                .background(Color(colorArgb), CircleShape)
                                .then(
                                    if (colorArgb == current.textColorArgb) {
                                        Modifier.border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                    } else {
                                        Modifier
                                    },
                                )
                                .clickable {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onChange(current.copy(textColorArgb = colorArgb))
                                },
                    )
                }
            }
            HexColorInput(current = current.textColorArgb) { onChange(current.copy(textColorArgb = it)) }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.widget_config_background_color),
                style = MaterialTheme.typography.titleSmall,
            )
            Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                COLOR_PRESETS.forEach { colorArgb ->
                    Box(
                        modifier =
                            Modifier
                                .padding(4.dp)
                                .size(36.dp)
                                .background(Color(colorArgb), CircleShape)
                                .then(
                                    if (colorArgb == current.backgroundColorArgb) {
                                        Modifier.border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                    } else {
                                        Modifier
                                    },
                                )
                                .clickable {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onChange(current.copy(backgroundColorArgb = colorArgb))
                                },
                    )
                }
            }
            HexColorInput(current = current.backgroundColorArgb) { onChange(current.copy(backgroundColorArgb = it)) }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text =
                    stringResource(
                        R.string.widget_config_background_transparency,
                        (current.backgroundAlpha * PERCENT_MULTIPLIER).roundToInt(),
                    ),
                style = MaterialTheme.typography.titleSmall,
            )
            Slider(
                value = current.backgroundAlpha,
                onValueChange = { onChange(current.copy(backgroundAlpha = it)) },
                valueRange = 0f..1f,
            )
        }
    }
}

/** Same Text Size slider as [GameDescriptionConfig]'s. Uses [ColorSwatchPicker] (the shared
 * swatch-row-plus-hex-input control [RatingConfig] already uses) rather than duplicating
 * [GameDescriptionConfig]'s own inlined swatch rows. */
@Composable
internal fun AchievementSummaryConfig(
    current: WidgetType.AchievementSummary,
    onChange: (WidgetType.AchievementSummary) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.widget_config_text_size, current.fontSizeSp.roundToInt()),
                style = MaterialTheme.typography.titleSmall,
            )
            Slider(
                value = current.fontSizeSp,
                onValueChange = { onChange(current.copy(fontSizeSp = it)) },
                valueRange = 10f..36f,
            )
        }
        ColorSwatchPicker(
            label = stringResource(R.string.widget_config_text_color),
            current = current.textColorArgb,
        ) { onChange(current.copy(textColorArgb = it)) }
        ColorSwatchPicker(
            label = stringResource(R.string.widget_config_background_color),
            current = current.backgroundColorArgb,
        ) { onChange(current.copy(backgroundColorArgb = it)) }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text =
                    stringResource(
                        R.string.widget_config_background_transparency,
                        (current.backgroundAlpha * PERCENT_MULTIPLIER).roundToInt(),
                    ),
                style = MaterialTheme.typography.titleSmall,
            )
            Slider(
                value = current.backgroundAlpha,
                onValueChange = { onChange(current.copy(backgroundAlpha = it)) },
                valueRange = 0f..1f,
            )
        }
    }
}

private fun PlaytimeStatsMode.displayLabelRes(): Int =
    when (this) {
        PlaytimeStatsMode.Casual -> R.string.widget_playtime_casual
        PlaytimeStatsMode.Hardcore -> R.string.widget_playtime_hardcore
    }

/** Same Text Size slider as [GameDescriptionConfig]'s, plus [mode] picking Casual vs
 * Hardcore (see [PlaytimeStatsMode]'s kdoc for what each shows). */
@Composable
internal fun PlaytimeStatsConfig(
    current: WidgetType.PlaytimeStats,
    onChange: (WidgetType.PlaytimeStats) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = stringResource(R.string.widget_config_mode), style = MaterialTheme.typography.titleSmall)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val modeCount = PlaytimeStatsMode.entries.size
                PlaytimeStatsMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = mode == current.mode,
                        onClick = { onChange(current.copy(mode = mode)) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = modeCount),
                        label = { SegmentedButtonLabel(stringResource(mode.displayLabelRes())) },
                    )
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.widget_config_text_size, current.fontSizeSp.roundToInt()),
                style = MaterialTheme.typography.titleSmall,
            )
            Slider(
                value = current.fontSizeSp,
                onValueChange = { onChange(current.copy(fontSizeSp = it)) },
                valueRange = 10f..36f,
            )
        }
        ColorSwatchPicker(
            label = stringResource(R.string.widget_config_text_color),
            current = current.textColorArgb,
        ) { onChange(current.copy(textColorArgb = it)) }
        ColorSwatchPicker(
            label = stringResource(R.string.widget_config_background_color),
            current = current.backgroundColorArgb,
        ) { onChange(current.copy(backgroundColorArgb = it)) }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text =
                    stringResource(
                        R.string.widget_config_background_transparency,
                        (current.backgroundAlpha * PERCENT_MULTIPLIER).roundToInt(),
                    ),
                style = MaterialTheme.typography.titleSmall,
            )
            Slider(
                value = current.backgroundAlpha,
                onValueChange = { onChange(current.copy(backgroundAlpha = it)) },
                valueRange = 0f..1f,
            )
        }
    }
}

/**
 * What a Rating widget shows for a game with no <rating> at all in gamelist.xml - see
 * [WidgetType.Rating.noRatingBehavior]'s kdoc for why this is distinct from a rating of
 * exactly 0.
 */
private fun NoRatingBehavior.displayLabelRes(): Int =
    when (this) {
        NoRatingBehavior.Hide -> R.string.widget_rating_hide
        NoRatingBehavior.ShowEmptyStars -> R.string.widget_rating_show_empty
    }

@Composable
internal fun RatingConfig(
    current: WidgetType.Rating,
    onChange: (WidgetType.Rating) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = stringResource(R.string.widget_rating_no_rating), style = MaterialTheme.typography.titleSmall)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                NoRatingBehavior.entries.forEachIndexed { index, behavior ->
                    SegmentedButton(
                        selected = behavior == current.noRatingBehavior,
                        onClick = { onChange(current.copy(noRatingBehavior = behavior)) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = NoRatingBehavior.entries.size),
                        label = { SegmentedButtonLabel(stringResource(behavior.displayLabelRes())) },
                    )
                }
            }
        }
        ColorSwatchPicker(
            label = stringResource(R.string.widget_rating_star_fill),
            current = current.filledColorArgb,
        ) { onChange(current.copy(filledColorArgb = it)) }
        ColorSwatchPicker(
            label = stringResource(R.string.widget_rating_star_outline),
            current = current.outlineColorArgb,
        ) { onChange(current.copy(outlineColorArgb = it)) }
        ColorSwatchPicker(
            label = stringResource(R.string.widget_config_background_color),
            current = current.backgroundColorArgb,
        ) { onChange(current.copy(backgroundColorArgb = it)) }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text =
                    stringResource(
                        R.string.widget_config_background_transparency,
                        (current.backgroundAlpha * PERCENT_MULTIPLIER).roundToInt(),
                    ),
                style = MaterialTheme.typography.titleSmall,
            )
            Slider(
                value = current.backgroundAlpha,
                onValueChange = { onChange(current.copy(backgroundAlpha = it)) },
                valueRange = 0f..1f,
            )
        }
    }
}
