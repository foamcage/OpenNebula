@file:JvmName("ComposeUnits")
@file:Suppress("NOTHING_TO_INLINE")

package zip.nebula.client.ui.compose.facade

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

// --- Dp ---
@JvmName("dp")
fun dp(value: Float): Dp = Dp(value)

@JvmName("dpBox")
fun dpBox(value: Dp): Dp? = value

@JvmName("dpUnbox")
fun dpUnbox(value: Dp?): Float = value!!.value

@JvmName("dpCompare")
fun dpCompare(a: Dp, b: Dp): Int = a.compareTo(b)

@JvmName("dpEquals")
fun dpEquals(a: Dp, b: Dp): Boolean = a == b

@JvmName("dpToString")
fun dpToString(value: Dp): String = value.toString()

// --- Offset ---
@JvmName("offset")
fun offset(packedValue: Long): Offset = Offset(packedValue)

@JvmName("offsetZero")
fun offsetZero(): Offset = Offset.Zero

@JvmName("offsetUnspecified")
fun offsetUnspecified(): Offset = Offset.Unspecified

@JvmName("offsetBox")
fun offsetBox(value: Offset): Offset? = value

@JvmName("offsetUnbox")
fun offsetUnbox(value: Offset?): Long = value!!.packedValue

@JvmName("offsetPlus")
fun offsetPlus(a: Offset, b: Offset): Offset = a + b

@JvmName("offsetMinus")
fun offsetMinus(a: Offset, b: Offset): Offset = a - b

@JvmName("offsetGetX")
fun offsetGetX(value: Offset): Float = value.x

@JvmName("offsetGetY")
fun offsetGetY(value: Offset): Float = value.y

@JvmName("offsetEquals")
fun offsetEquals(a: Offset, b: Offset): Boolean = a == b

// --- Size ---
@JvmName("sizeRaw")
fun sizeRaw(packedValue: Long): Size = Size(packedValue)

@JvmName("sizeZero")
fun sizeZero(): Size = Size.Zero

@JvmName("sizeUnspecified")
fun sizeUnspecified(): Size = Size.Unspecified

@JvmName("sizeBox")
fun sizeBox(value: Size): Size? = value

@JvmName("sizeUnbox")
fun sizeUnbox(value: Size?): Long = value!!.packedValue

@JvmName("sizeWidth")
fun sizeWidth(value: Size): Float = value.width

@JvmName("sizeHeight")
fun sizeHeight(value: Size): Float = value.height

// --- CornerRadius ---
@JvmName("cornerRadius")
fun cornerRadius(packedValue: Long): CornerRadius = CornerRadius(packedValue)

// --- IntSize ---
@JvmName("intSize")
fun intSize(packedValue: Long): IntSize = IntSize(packedValue)

@JvmName("intSizeZero")
fun intSizeZero(): IntSize = IntSize.Zero

@JvmName("intSizeBox")
fun intSizeBox(value: IntSize): IntSize? = value

@JvmName("intSizeUnbox")
fun intSizeUnbox(value: IntSize?): Long = value!!.packedValue

@JvmName("intSizeWidth")
fun intSizeWidth(value: IntSize): Int = value.width

@JvmName("intSizeHeight")
fun intSizeHeight(value: IntSize): Int = value.height

// --- IntOffset ---
@JvmName("intOffset")
fun intOffset(packedValue: Long): IntOffset = IntOffset(packedValue)

@JvmName("intOffsetZero")
fun intOffsetZero(): IntOffset = IntOffset.Zero

@JvmName("intOffsetBox")
fun intOffsetBox(value: IntOffset): IntOffset? = value

@JvmName("intOffsetUnbox")
fun intOffsetUnbox(value: IntOffset?): Long = value!!.packedValue

// --- Constraints ---
@JvmName("constraintsBox")
fun constraintsBox(value: Constraints): Constraints? = value

@JvmName("constraintsUnbox")
fun constraintsUnbox(value: Constraints?): Constraints = value!!

@JvmName("constraintsMaxWidth")
fun constraintsMaxWidth(value: Constraints): Int = value.maxWidth

@JvmName("constraintsMaxHeight")
fun constraintsMaxHeight(value: Constraints): Int = value.maxHeight

@JvmName("constraintsMinWidth")
fun constraintsMinWidth(value: Constraints): Int = value.minWidth

@JvmName("constraintsMinHeight")
fun constraintsMinHeight(value: Constraints): Int = value.minHeight

// --- Density / Rect / RoundRect ---
@JvmName("densityToPx")
fun densityToPx(density: Density, dp: Dp): Float = with(density) { dp.toPx() }

@JvmName("densityToDp")
fun densityToDp(density: Density, px: Float): Dp = with(density) { px.toDp() }

@JvmName("densityIntToDp")
fun densityIntToDp(density: Density, px: Int): Dp = with(density) { px.toDp() }

@JvmName("rectContains")
fun rectContains(rect: Rect, offset: Offset): Boolean = rect.contains(offset)

@JvmName("roundRectTopLeftCornerRadius")
fun roundRectTopLeftCornerRadius(roundRect: RoundRect): CornerRadius = roundRect.topLeftCornerRadius
