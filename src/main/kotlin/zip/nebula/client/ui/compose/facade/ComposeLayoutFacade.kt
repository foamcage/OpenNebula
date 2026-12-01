@file:JvmName("ComposeLayout")

package zip.nebula.client.ui.compose.facade

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// --- SizeKt ---
@JvmName("fillMaxWidth")
fun fillMaxWidth(modifier: Modifier, fraction: Float, mask: Int): Modifier =
    modifier.fillMaxWidth(if ((mask and 1) != 0) 1f else fraction)

@JvmName("fillMaxHeight")
fun fillMaxHeight(modifier: Modifier, fraction: Float, mask: Int): Modifier =
    modifier.fillMaxHeight(if ((mask and 1) != 0) 1f else fraction)

@JvmName("fillMaxSize")
fun fillMaxSize(modifier: Modifier, fraction: Float, mask: Int): Modifier =
    modifier.fillMaxSize(if ((mask and 1) != 0) 1f else fraction)

@JvmName("size")
fun size(modifier: Modifier, size: Dp): Modifier = modifier.size(size)

@JvmName("sizeWH")
fun sizeWH(modifier: Modifier, width: Dp, height: Dp): Modifier = modifier.size(width, height)

@JvmName("width")
fun width(modifier: Modifier, width: Dp): Modifier = modifier.width(width)

@JvmName("height")
fun height(modifier: Modifier, height: Dp): Modifier = modifier.height(height)

@JvmName("widthIn")
fun widthIn(modifier: Modifier, min: Dp, max: Dp, mask: Int): Modifier =
    modifier.widthIn(
        min = if ((mask and 1) != 0) Dp.Unspecified else min,
        max = if ((mask and 2) != 0) Dp.Unspecified else max
    )

@JvmName("heightIn")
fun heightIn(modifier: Modifier, min: Dp, max: Dp, mask: Int): Modifier =
    modifier.heightIn(
        min = if ((mask and 1) != 0) Dp.Unspecified else min,
        max = if ((mask and 2) != 0) Dp.Unspecified else max
    )

@JvmName("defaultMinSize")
fun defaultMinSize(modifier: Modifier, minWidth: Dp, minHeight: Dp, mask: Int): Modifier =
    modifier.defaultMinSize(
        minWidth = if ((mask and 1) != 0) Dp.Unspecified else minWidth,
        minHeight = if ((mask and 2) != 0) Dp.Unspecified else minHeight
    )

// --- PaddingKt ---
@JvmName("paddingAll")
fun paddingAll(modifier: Modifier, all: Dp): Modifier = modifier.padding(all)

@JvmName("paddingHV")
fun paddingHV(modifier: Modifier, horizontal: Dp, vertical: Dp): Modifier =
    modifier.padding(horizontal = horizontal, vertical = vertical)

@JvmName("paddingHVDefault")
fun paddingHVDefault(modifier: Modifier, horizontal: Dp, vertical: Dp, mask: Int): Modifier =
    modifier.padding(
        horizontal = if ((mask and 1) != 0) 0.dp else horizontal,
        vertical = if ((mask and 2) != 0) 0.dp else vertical
    )

@JvmName("paddingLTRB")
fun paddingLTRB(modifier: Modifier, start: Dp, top: Dp, end: Dp, bottom: Dp, mask: Int): Modifier =
    modifier.padding(
        start = if ((mask and 1) != 0) 0.dp else start,
        top = if ((mask and 2) != 0) 0.dp else top,
        end = if ((mask and 4) != 0) 0.dp else end,
        bottom = if ((mask and 8) != 0) 0.dp else bottom
    )

// --- Arrangement / Scopes ---
@JvmName("spacedBy")
fun spacedBy(space: Dp): Arrangement.HorizontalOrVertical = Arrangement.spacedBy(space)

@JvmName("rowWeight")
fun rowWeight(scope: RowScope, modifier: Modifier, weight: Float, fill: Boolean, mask: Int): Modifier =
    with(scope) { modifier.weight(weight, if ((mask and 2) != 0) true else fill) }

@JvmName("columnWeight")
fun columnWeight(scope: ColumnScope, modifier: Modifier, weight: Float, fill: Boolean, mask: Int): Modifier =
    with(scope) { modifier.weight(weight, if ((mask and 2) != 0) true else fill) }

// --- Offset / Scroll / Measure / Place ---
@JvmName("offsetDp")
fun offsetDp(modifier: Modifier, x: Dp, y: Dp): Modifier = modifier.offset(x, y)

@JvmName("absoluteOffsetDp")
fun absoluteOffsetDp(modifier: Modifier, x: Dp, y: Dp): Modifier = modifier.absoluteOffset(x, y)

@JvmName("verticalScroll")
fun verticalScroll(
    modifier: Modifier,
    state: ScrollState,
    enabled: Boolean,
    flingBehavior: FlingBehavior?,
    reverseScrolling: Boolean,
    mask: Int
): Modifier = modifier.verticalScroll(
    state = state,
    enabled = if ((mask and 2) != 0) true else enabled,
    flingBehavior = if ((mask and 4) != 0) null else flingBehavior,
    reverseScrolling = if ((mask and 8) != 0) false else reverseScrolling
)

@JvmName("horizontalScroll")
fun horizontalScroll(
    modifier: Modifier,
    state: ScrollState,
    enabled: Boolean,
    flingBehavior: FlingBehavior?,
    reverseScrolling: Boolean,
    mask: Int
): Modifier = modifier.horizontalScroll(
    state = state,
    enabled = if ((mask and 2) != 0) true else enabled,
    flingBehavior = if ((mask and 4) != 0) null else flingBehavior,
    reverseScrolling = if ((mask and 8) != 0) false else reverseScrolling
)

@JvmName("measure")
fun measure(measurable: Measurable, constraints: Constraints): Placeable = measurable.measure(constraints)

@JvmName("layout")
fun layout(
    scope: MeasureScope,
    width: Int,
    height: Int,
    alignmentLines: Map<AlignmentLine, Int>?,
    placementBlock: Placeable.PlacementScope.() -> Unit,
    mask: Int
): MeasureResult = scope.layout(
    width = width,
    height = height,
    alignmentLines = if ((mask and 4) != 0 || alignmentLines == null) emptyMap() else alignmentLines,
    placementBlock = placementBlock
)

@JvmName("place")
fun place(
    scope: Placeable.PlacementScope,
    placeable: Placeable,
    x: Int,
    y: Int,
    zIndex: Float,
    mask: Int
) {
    with(scope) {
        placeable.place(x, y, if ((mask and 4) != 0) 0f else zIndex)
    }
}
