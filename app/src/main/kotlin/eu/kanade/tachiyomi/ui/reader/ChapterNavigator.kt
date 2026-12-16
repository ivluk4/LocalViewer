package eu.kanade.tachiyomi.ui.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderDefaults.drawStopIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastRoundToInt
import com.ehviewer.core.ui.component.defaultMaxTickCount
import com.ehviewer.core.ui.util.HapticFeedbackType
import com.ehviewer.core.ui.util.LocalWindowSizeClass
import com.ehviewer.core.ui.util.isExpanded
import com.ehviewer.core.ui.util.rememberHapticFeedback

@Composable
fun ChapterNavigator(
    isRtl: Boolean,
    currentPage: Int,
    totalPages: Int,
    onSliderValueChange: (Int) -> Unit,
    containerColor: Color,
) = CompositionLocalProvider(LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
    val windowSizeClass = LocalWindowSizeClass.current
    val horizontalPadding = if (windowSizeClass.isExpanded) 16.dp else 8.dp
    Row(
        modifier = Modifier
            .padding(horizontal = horizontalPadding)
            .height(38.dp)
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = "$currentPage", style = MaterialTheme.typography.labelMedium)
        val steps = (totalPages - 2).coerceAtLeast(0)
        val maxTickCount = defaultMaxTickCount()
        // A step per page on a long book makes the Material slider snap and stick.
        val sliderSteps = if (steps < maxTickCount) steps else 0
        val interactionSource = remember { MutableInteractionSource() }
        if (sliderSteps > 0) {
            val sliderDragged by interactionSource.collectIsDraggedAsState()
            val hapticFeedback = rememberHapticFeedback()
            LaunchedEffect(currentPage) {
                if (sliderDragged) {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.MOVE)
                }
            }
        }
        val colors = SliderDefaults.colors()
        Slider(
            modifier = Modifier.weight(1f).padding(horizontal = 6.dp).height(34.dp),
            value = currentPage.toFloat(),
            valueRange = 1f..totalPages.toFloat(),
            steps = sliderSteps,
            onValueChange = { onSliderValueChange(it.fastRoundToInt()) },
            colors = colors,
            interactionSource = interactionSource,
            thumb = {
                SliderDefaults.Thumb(
                    interactionSource = interactionSource,
                    colors = colors,
                    thumbSize = DpSize(3.dp, 28.dp),
                )
            },
            track = { sliderState ->
                SliderDefaults.Track(
                    sliderState = sliderState,
                    modifier = Modifier.height(10.dp),
                    trackCornerSize = Dp.Unspecified,
                    colors = colors,
                    thumbTrackGapSize = 4.dp,
                    drawTick = if (sliderSteps < maxTickCount) {
                        { offset, color ->
                            drawStopIndicator(offset = offset, color = color, size = 2.5.dp)
                        }
                    } else {
                        { _, _ -> }
                    },
                )
            },
        )
        Text(text = "$totalPages", style = MaterialTheme.typography.labelMedium)
    }
}
