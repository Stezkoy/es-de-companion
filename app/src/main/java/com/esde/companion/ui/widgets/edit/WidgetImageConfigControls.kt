package com.esde.companion.ui.widgets.edit

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.esde.companion.R
import com.esde.companion.data.storage.SafPathResolver
import com.esde.companion.domain.model.ImageEffects
import com.esde.companion.domain.model.MediaType
import com.esde.companion.domain.model.ScaleMode
import com.esde.companion.domain.model.WidgetType
import com.esde.companion.domain.model.fallbackMediaTypeOptions
import com.esde.companion.ui.SegmentedButtonLabel
import kotlin.math.roundToInt

private const val PERCENT_MULTIPLIER = 100

/** Shows the currently-picked file's name (or a prompt if none picked yet, e.g. this
 * widget was just added and the picker was cancelled) and a button to (re)launch the
 * same document picker used on add - see addCustomImageLauncher in EditWidgetsOverlay. */
@Composable
internal fun CustomImageConfig(
    current: WidgetType.CustomImage,
    onChange: (WidgetType.CustomImage) -> Unit,
) {
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let(SafPathResolver::resolveDocumentPath)?.let { path -> onChange(current.copy(path = path)) }
        }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = stringResource(R.string.widget_config_image), style = MaterialTheme.typography.titleSmall)
        Text(
            text =
                if (current.path.isNotBlank()) {
                    current.path.substringAfterLast('/')
                } else {
                    stringResource(R.string.widget_config_no_image)
                },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton(onClick = { launcher.launch(arrayOf("image/*")) }) {
            Text(
                if (current.path.isNotBlank()) {
                    stringResource(R.string.widget_config_change_image)
                } else {
                    stringResource(R.string.widget_config_choose_image)
                },
            )
        }
    }
}

private fun ScaleMode.displayLabelRes(): Int =
    when (this) {
        ScaleMode.Fit -> R.string.widget_config_scale_contain
        ScaleMode.Fill -> R.string.widget_config_scale_cover
    }

private fun ScaleMode.icon(): ImageVector =
    when (this) {
        ScaleMode.Fit -> Icons.Filled.CropFree // whole image visible, letterboxed
        ScaleMode.Fill -> Icons.Filled.Crop // cropped to fill the frame
    }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ScaleModeConfig(
    current: ScaleMode,
    onSelect: (ScaleMode) -> Unit,
) {
    Column {
        Text(text = stringResource(R.string.widget_config_image_scaling), style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(8.dp))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            ScaleMode.entries.forEachIndexed { index, mode ->
                SegmentedButton(
                    selected = mode == current,
                    onClick = { onSelect(mode) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = ScaleMode.entries.size),
                    icon = {
                        SegmentedButtonDefaults.Icon(active = mode == current) {
                            Icon(
                                imageVector = mode.icon(),
                                contentDescription = null,
                                modifier = Modifier.size(SegmentedButtonDefaults.IconSize),
                            )
                        }
                    },
                    label = { SegmentedButtonLabel(stringResource(mode.displayLabelRes())) },
                )
            }
        }
    }
}

/**
 * Blur + darken controls for image-backed widget types (SystemLogo, SystemMedia,
 * GameMedia). Both scale as simple 0f..1f sliders - see ImageEffects' kdoc for why, and
 * applyBlurEffect/DarkenOverlay in WidgetCanvas.kt for how these map to rendering.
 * Darken is a flat black overlay rather than a tint color - its main use is muting a
 * busy background image so a logo/widget placed on top reads more clearly.
 */
@Composable
internal fun ImageEffectsConfig(
    current: ImageEffects,
    onChange: (ImageEffects) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text =
                    stringResource(
                        R.string.widget_config_blur,
                        (current.blurAmount * PERCENT_MULTIPLIER).roundToInt(),
                    ),
                style = MaterialTheme.typography.titleSmall,
            )
            Slider(
                value = current.blurAmount,
                onValueChange = { onChange(current.copy(blurAmount = it)) },
                valueRange = 0f..1f,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text =
                    stringResource(
                        R.string.widget_config_darken,
                        (current.darkenAmount * PERCENT_MULTIPLIER).roundToInt(),
                    ),
                style = MaterialTheme.typography.titleSmall,
            )
            Slider(
                value = current.darkenAmount,
                onValueChange = { onChange(current.copy(darkenAmount = it)) },
                valueRange = 0f..1f,
            )
        }
    }
}

/**
 * Only shown when [WidgetType.supportsPanZoom] is true for the widget being configured -
 * eligible image-backed types with ScaleMode.Fill (see its kdoc for why Fit is excluded).
 * See PanZoomImage.kt for the animation this toggle drives.
 */
@Composable
internal fun PanZoomConfig(
    enabled: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = stringResource(R.string.widget_config_pan_zoom), style = MaterialTheme.typography.titleSmall)
            Text(
                text = stringResource(R.string.widget_config_pan_zoom_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = enabled, onCheckedChange = onChange)
    }
}

/**
 * Only shown when [WidgetType.supportsFallbackArtwork] is true - lets a Fan Art,
 * Screenshot, or 3D Box widget substitute a different MediaType (or nothing) when its
 * own primary artwork isn't available for the currently browsed system/game - see
 * [MediaType.fallbackMediaTypeOptions] for which choices apply to which [mediaType], and
 * resolveMediaWidgetContent for where this is actually applied at render time.
 */
@Composable
internal fun FallbackArtworkConfig(
    mediaType: MediaType,
    current: MediaType?,
    onSelected: (MediaType?) -> Unit,
) {
    val options = mediaType.fallbackMediaTypeOptions()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.widget_config_fallback_artwork),
            style = MaterialTheme.typography.titleSmall,
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, option ->
                SegmentedButton(
                    selected = option == current,
                    onClick = { onSelected(option) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                    label = { SegmentedButtonLabel(option.fallbackArtworkDisplayLabel()) },
                )
            }
        }
    }
}

/** Plain-English label for a Fallback Artwork choice - deliberately distinct from
 * MediaType.gameWidgetLabel()/systemWidgetLabel() (those describe what a whole widget
 * shows, e.g. "Random Game Fanart"; this describes a fallback target on its own, e.g.
 * just "Fan Art"). `null` is the explicit "None" choice. */
@Composable
private fun MediaType?.fallbackArtworkDisplayLabel(): String =
    when (this) {
        null -> stringResource(R.string.widget_fallback_none)
        MediaType.FanArt -> stringResource(R.string.widget_fallback_fan_art)
        MediaType.Screenshots -> stringResource(R.string.widget_fallback_screenshot)
        MediaType.Covers -> stringResource(R.string.widget_fallback_box_cover)
        else -> name
    }
