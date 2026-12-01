@file:JvmName("ComposeGraphics")

package zip.nebula.client.ui.compose.facade

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp

// --- Color ---
@JvmName("colorCopy")
fun colorCopy(color: Color, alpha: Float, red: Float, green: Float, blue: Float, mask: Int): Color =
    color.copy(
        alpha = if ((mask and 1) != 0) color.alpha else alpha,
        red = if ((mask and 2) != 0) color.red else red,
        green = if ((mask and 4) != 0) color.green else green,
        blue = if ((mask and 8) != 0) color.blue else blue
    )

@JvmName("colorWithAlpha")
fun colorWithAlpha(color: Color, alpha: Float): Color = color.copy(alpha = alpha)

@JvmName("colorBox")
fun colorBox(color: Color): Color? = color

@JvmName("colorUnbox")
fun colorUnbox(color: Color?): Color = color!!

@JvmName("colorEquals")
fun colorEquals(a: Color, b: Color): Boolean = a == b

@JvmName("colorHashCode")
fun colorHashCode(color: Color): Int = color.hashCode()

@JvmName("colorToString")
fun colorToString(color: Color): String = color.toString()

@JvmName("colorAlpha")
fun colorAlpha(color: Color): Float = color.alpha

@JvmName("colorRed")
fun colorRed(color: Color): Float = color.red

@JvmName("colorGreen")
fun colorGreen(color: Color): Float = color.green

@JvmName("colorBlue")
fun colorBlue(color: Color): Float = color.blue

@JvmName("colorTransparent")
fun colorTransparent(): Color = Color.Transparent

@JvmName("colorBlack")
fun colorBlack(): Color = Color.Black

@JvmName("colorWhite")
fun colorWhite(): Color = Color.White

@JvmName("colorUnspecified")
fun colorUnspecified(): Color = Color.Unspecified

// --- Background / Border / Shape ---
@JvmName("background")
fun background(modifier: Modifier, color: Color, shape: Shape): Modifier = modifier.background(color, shape)

@JvmName("backgroundDefault")
fun backgroundDefault(modifier: Modifier, color: Color, shape: Shape?, mask: Int): Modifier =
    modifier.background(color, if ((mask and 2) != 0 || shape == null) RectangleShape else shape)

@JvmName("border")
fun border(modifier: Modifier, width: Dp, color: Color, shape: Shape): Modifier =
    modifier.border(width, color, shape)

@JvmName("borderBrush")
fun borderBrush(modifier: Modifier, width: Dp, brush: Brush, shape: Shape): Modifier =
    modifier.border(width, brush, shape)

@JvmName("roundedCornerShape")
fun roundedCornerShape(size: Dp): RoundedCornerShape = RoundedCornerShape(size)

@JvmName("roundedCornerShapeCorners")
fun roundedCornerShapeCorners(topStart: Dp, topEnd: Dp, bottomEnd: Dp, bottomStart: Dp): RoundedCornerShape =
    RoundedCornerShape(topStart, topEnd, bottomEnd, bottomStart)

// --- Brush ---
@JvmName("linearGradient")
fun linearGradient(colors: List<Color>, start: Offset, end: Offset, tileMode: TileMode, mask: Int): Brush =
    Brush.linearGradient(
        colors = colors,
        start = if ((mask and 2) != 0) Offset.Zero else start,
        end = if ((mask and 4) != 0) Offset.Infinite else end,
        tileMode = if ((mask and 8) != 0) TileMode.Clamp else tileMode
    )

// --- DrawScope / ContentDrawScope ---
@JvmName("drawScopeSize")
fun drawScopeSize(scope: DrawScope): Size = scope.size

@JvmName("contentDrawScopeSize")
fun contentDrawScopeSize(scope: ContentDrawScope): Size = scope.size

@JvmName("drawScopeToPx")
fun drawScopeToPx(scope: DrawScope, dp: Dp): Float = with(scope) { dp.toPx() }

@JvmName("drawRoundRect")
fun drawRoundRect(
    scope: DrawScope,
    color: Color,
    topLeft: Offset,
    size: Size,
    cornerRadius: CornerRadius,
    style: DrawStyle?,
    alpha: Float,
    colorFilter: ColorFilter?,
    blendMode: BlendMode,
    mask: Int
) {
    val resolvedTopLeft = if ((mask and 2) != 0) Offset.Zero else topLeft
    val resolvedSize = if ((mask and 4) != 0) Size(scope.size.width - resolvedTopLeft.x, scope.size.height - resolvedTopLeft.y) else size
    scope.drawRoundRect(
        color = color,
        topLeft = resolvedTopLeft,
        size = resolvedSize,
        cornerRadius = if ((mask and 8) != 0) CornerRadius.Zero else cornerRadius,
        style = if ((mask and 16) != 0 || style == null) Fill else style,
        alpha = if ((mask and 32) != 0) 1.0f else alpha,
        colorFilter = if ((mask and 64) != 0) null else colorFilter,
        blendMode = if ((mask and 128) != 0) DrawScope.DefaultBlendMode else blendMode
    )
}

@JvmName("drawLine")
fun drawLine(
    scope: DrawScope,
    color: Color,
    start: Offset,
    end: Offset,
    strokeWidth: Float,
    cap: StrokeCap,
    pathEffect: PathEffect?,
    alpha: Float,
    colorFilter: ColorFilter?,
    blendMode: BlendMode,
    mask: Int
) {
    scope.drawLine(
        color = color,
        start = start,
        end = end,
        strokeWidth = if ((mask and 8) != 0) Stroke.HairlineWidth else strokeWidth,
        cap = if ((mask and 16) != 0) Stroke.DefaultCap else cap,
        pathEffect = if ((mask and 32) != 0) null else pathEffect,
        alpha = if ((mask and 64) != 0) 1.0f else alpha,
        colorFilter = if ((mask and 128) != 0) null else colorFilter,
        blendMode = if ((mask and 256) != 0) DrawScope.DefaultBlendMode else blendMode
    )
}

@JvmName("drawCircle")
fun drawCircle(
    scope: DrawScope,
    color: Color,
    radius: Float,
    center: Offset,
    alpha: Float,
    style: DrawStyle?,
    colorFilter: ColorFilter?,
    blendMode: BlendMode,
    mask: Int
) {
    scope.drawCircle(
        color = color,
        radius = if ((mask and 2) != 0) scope.size.minDimension / 2.0f else radius,
        center = if ((mask and 4) != 0) scope.center else center,
        alpha = if ((mask and 8) != 0) 1.0f else alpha,
        style = if ((mask and 16) != 0 || style == null) Fill else style,
        colorFilter = if ((mask and 32) != 0) null else colorFilter,
        blendMode = if ((mask and 64) != 0) DrawScope.DefaultBlendMode else blendMode
    )
}

// --- StrokeCap / TextOverflow / TextAlign ---
@JvmName("strokeCapRound")
fun strokeCapRound(): StrokeCap = StrokeCap.Round

@JvmName("strokeCapButt")
fun strokeCapButt(): StrokeCap = StrokeCap.Butt

@JvmName("strokeCapSquare")
fun strokeCapSquare(): StrokeCap = StrokeCap.Square

@JvmName("strokeJoinRound")
fun strokeJoinRound(): StrokeJoin = StrokeJoin.Round

@JvmName("textOverflowEllipsis")
fun textOverflowEllipsis(): TextOverflow = TextOverflow.Ellipsis

@JvmName("textOverflowClip")
fun textOverflowClip(): TextOverflow = TextOverflow.Clip

@JvmName("textOverflowVisible")
fun textOverflowVisible(): TextOverflow = TextOverflow.Visible

@JvmName("textAlignStart")
fun textAlignStart(): TextAlign = TextAlign.Start

@JvmName("textAlignCenter")
fun textAlignCenter(): TextAlign = TextAlign.Center

@JvmName("textAlignEnd")
fun textAlignEnd(): TextAlign = TextAlign.End

@JvmName("textAlignLeft")
fun textAlignLeft(): TextAlign = TextAlign.Left

@JvmName("textAlignRight")
fun textAlignRight(): TextAlign = TextAlign.Right

@JvmName("textAlignBox")
fun textAlignBox(value: TextAlign): TextAlign? = value

// --- BlendMode ---
@JvmName("blendModeBox")
fun blendModeBox(mode: BlendMode): BlendMode? = mode

@JvmName("blendModeClear") fun blendModeClear(): BlendMode = BlendMode.Clear
@JvmName("blendModeColor") fun blendModeColor(): BlendMode = BlendMode.Color
@JvmName("blendModeColorBurn") fun blendModeColorBurn(): BlendMode = BlendMode.ColorBurn
@JvmName("blendModeColorDodge") fun blendModeColorDodge(): BlendMode = BlendMode.ColorDodge
@JvmName("blendModeDarken") fun blendModeDarken(): BlendMode = BlendMode.Darken
@JvmName("blendModeDifference") fun blendModeDifference(): BlendMode = BlendMode.Difference
@JvmName("blendModeDst") fun blendModeDst(): BlendMode = BlendMode.Dst
@JvmName("blendModeDstAtop") fun blendModeDstAtop(): BlendMode = BlendMode.DstAtop
@JvmName("blendModeDstIn") fun blendModeDstIn(): BlendMode = BlendMode.DstIn
@JvmName("blendModeDstOut") fun blendModeDstOut(): BlendMode = BlendMode.DstOut
@JvmName("blendModeDstOver") fun blendModeDstOver(): BlendMode = BlendMode.DstOver
@JvmName("blendModeExclusion") fun blendModeExclusion(): BlendMode = BlendMode.Exclusion
@JvmName("blendModeHardlight") fun blendModeHardlight(): BlendMode = BlendMode.Hardlight
@JvmName("blendModeHue") fun blendModeHue(): BlendMode = BlendMode.Hue
@JvmName("blendModeLighten") fun blendModeLighten(): BlendMode = BlendMode.Lighten
@JvmName("blendModeLuminosity") fun blendModeLuminosity(): BlendMode = BlendMode.Luminosity
@JvmName("blendModeModulate") fun blendModeModulate(): BlendMode = BlendMode.Modulate
@JvmName("blendModeMultiply") fun blendModeMultiply(): BlendMode = BlendMode.Multiply
@JvmName("blendModeOverlay") fun blendModeOverlay(): BlendMode = BlendMode.Overlay
@JvmName("blendModePlus") fun blendModePlus(): BlendMode = BlendMode.Plus
@JvmName("blendModeSaturation") fun blendModeSaturation(): BlendMode = BlendMode.Saturation
@JvmName("blendModeScreen") fun blendModeScreen(): BlendMode = BlendMode.Screen
@JvmName("blendModeSoftlight") fun blendModeSoftlight(): BlendMode = BlendMode.Softlight
@JvmName("blendModeSrc") fun blendModeSrc(): BlendMode = BlendMode.Src
@JvmName("blendModeSrcAtop") fun blendModeSrcAtop(): BlendMode = BlendMode.SrcAtop
@JvmName("blendModeSrcIn") fun blendModeSrcIn(): BlendMode = BlendMode.SrcIn
@JvmName("blendModeSrcOut") fun blendModeSrcOut(): BlendMode = BlendMode.SrcOut
@JvmName("blendModeSrcOver") fun blendModeSrcOver(): BlendMode = BlendMode.SrcOver
@JvmName("blendModeXor") fun blendModeXor(): BlendMode = BlendMode.Xor
