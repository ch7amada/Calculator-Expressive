package org.fossify.math.compose.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

private const val BINARY_SEARCH_STEPS = 10

@Composable
fun AutoResizeNumberText(
    text: String,
    style: TextStyle,
    color: Color,
    maxFontSize: TextUnit,
    minFontSize: TextUnit,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.End,
) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val scrollState = rememberScrollState()

    LaunchedEffect(text) {
        scrollState.scrollTo(scrollState.maxValue)
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = if (textAlign == TextAlign.End) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        val availableWidthPx = with(density) { maxWidth.toPx() }.toInt().coerceAtLeast(1)
        val fittedSize = remember(text, availableWidthPx, maxFontSize, minFontSize, style) {
            calculateFittedFontSize(
                text = text,
                maxSizeSp = maxFontSize.value,
                minSizeSp = minFontSize.value,
                maxWidthPx = availableWidthPx,
                measureWidth = { candidateSp ->
                    textMeasurer.measure(
                        text = text.ifEmpty { "0" },
                        style = style.copy(fontSize = candidateSp.sp),
                        maxLines = 1,
                        softWrap = false,
                    ).size.width
                },
            )
        }

        Text(
            text = text,
            color = color,
            style = style.copy(
                fontSize = fittedSize.sp,
                lineHeight = (fittedSize * 1.15f).sp,
                fontFeatureSettings = "tnum",
            ),
            textAlign = textAlign,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.horizontalScroll(scrollState),
        )
    }
}

private fun calculateFittedFontSize(
    text: String,
    maxSizeSp: Float,
    minSizeSp: Float,
    maxWidthPx: Int,
    measureWidth: (Float) -> Int,
): Float {
    if (text.isEmpty() || maxSizeSp <= minSizeSp) return maxSizeSp
    if (measureWidth(maxSizeSp) <= maxWidthPx) return maxSizeSp

    var low = minSizeSp
    var high = maxSizeSp
    repeat(BINARY_SEARCH_STEPS) {
        val mid = (low + high) / 2f
        if (measureWidth(mid) <= maxWidthPx) {
            low = mid
        } else {
            high = mid
        }
    }
    return low.coerceIn(minSizeSp, maxSizeSp)
}
