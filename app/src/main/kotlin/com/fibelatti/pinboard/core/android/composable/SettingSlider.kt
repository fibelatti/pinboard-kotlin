package com.fibelatti.pinboard.core.android.composable

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.fibelatti.ui.components.ListItem
import com.fibelatti.ui.components.defaultListItemColors
import com.fibelatti.ui.foundation.Shapes
import com.fibelatti.ui.preview.PreviewAccessibility
import com.fibelatti.ui.preview.PreviewThemesAndColors
import com.fibelatti.ui.theme.ExtendedTheme
import kotlin.math.roundToInt

@Composable
fun SettingSlider(
    title: String,
    value: Int,
    valueRange: IntRange,
    valueLabel: @Composable (Int) -> String,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    shape: Shape = Shapes.StandaloneShape,
) {
    val localHapticFeedback: HapticFeedback = LocalHapticFeedback.current
    val interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }

    val sliderState: SliderState = remember(valueRange) {
        SliderState(
            value = value.toFloat(),
            steps = (valueRange.last - valueRange.first - 1).coerceAtLeast(0),
            trackRange = valueRange.first.toFloat()..valueRange.last.toFloat(),
        )
    }

    SideEffect(sliderState, value) {
        sliderState.value = value.toFloat()
    }

    val currentLabel: String = valueLabel(sliderState.value.roundToInt())

    androidx.compose.material3.ListItem(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = ListItem.MinHeight),
        supportingContent = {
            Column(
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (!description.isNullOrEmpty()) {
                    Text(
                        text = description,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Slider(
                        state = sliderState,
                        onValueChange = { newValue ->
                            val previousValue: Int = sliderState.value.roundToInt()
                            sliderState.value = newValue

                            if (sliderState.value.roundToInt() != previousValue) {
                                localHapticFeedback.performHapticFeedback(HapticFeedbackType.SegmentTick)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .systemGestureExclusion()
                            .semantics {
                                contentDescription = title
                                stateDescription = currentLabel
                            }
                            .testTag("setting-slider-$title"),
                        onValueChangeFinished = { onValueChange(sliderState.value.roundToInt()) },
                        colors = SliderDefaults.colors(
                            activeTickColor = Color.Transparent,
                            inactiveTickColor = Color.Transparent,
                        ),
                        interactionSource = interactionSource,
                        thumb = { SliderSmallThumb(interactionSource = interactionSource) },
                    )

                    Box(
                        modifier = Modifier.clearAndSetSemantics {},
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        // Reserves the width of the longest label so that the slider doesn't resize while dragging
                        Text(
                            text = valueLabel(valueRange.last),
                            modifier = Modifier.alpha(0f),
                            maxLines = 1,
                            style = MaterialTheme.typography.labelLarge,
                        )

                        Text(
                            text = currentLabel,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        },
        shapes = ListItemDefaults.shapes(shape = shape),
        colors = defaultListItemColors(),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
private fun SliderSmallThumb(
    interactionSource: MutableInteractionSource,
    modifier: Modifier = Modifier,
    colors: SliderColors = SliderDefaults.colors(),
    enabled: Boolean = true,
    thumbSize: DpSize = DpSize(width = 4.dp, 22.dp),
) {
    SliderDefaults.Thumb(
        interactionSource = interactionSource,
        modifier = modifier,
        colors = colors,
        enabled = enabled,
        thumbSize = thumbSize,
    )
}

@Composable
@PreviewThemesAndColors
@PreviewAccessibility
private fun SettingSliderPreview() {
    ExtendedTheme {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .safeDrawingPadding(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SettingSlider(
                title = "Setting",
                value = 5,
                valueRange = 0..50,
                valueLabel = { "$it lines" },
                onValueChange = {},
                description = "Setting description",
            )

            SettingSlider(
                title = "Setting - no description",
                value = 50,
                valueRange = 0..50,
                valueLabel = { "$it lines" },
                onValueChange = {},
            )
        }
    }
}
