@file:Suppress("OVERRIDE_DEPRECATION", "DEPRECATION")

package zip.nebula.client.ui.compose.adapter

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageBitmapConfig
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StampedPathEffectStyle
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.Vertices
import androidx.compose.ui.graphics.colorspace.ColorSpace
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.layer.CompositingStrategy
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.platform.PlatformColorFilter
import androidx.compose.ui.graphics.platform.PlatformGraphics
import androidx.compose.ui.graphics.platform.PlatformGraphicsLayer
import androidx.compose.ui.graphics.platform.PlatformRenderEffect
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.node.TouchBoundsExpansion
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.ParagraphIntrinsics
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlatformParagraph
import androidx.compose.ui.text.TextGranularity
import androidx.compose.ui.text.TextInclusionStrategy
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.PlatformTypefacesLoader
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.platform.PlatformText
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.window.PopupPositionProvider

abstract class PopupPositionProviderAdapter : PopupPositionProvider {
    abstract fun calculatePosition_llwVHH4(
        anchorBounds: IntRect,
        windowSize: Long,
        layoutDirection: LayoutDirection,
        popupContentSize: Long
    ): Long

    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize
    ): IntOffset = IntOffset(
        calculatePosition_llwVHH4(
            anchorBounds,
            windowSize.packedValue,
            layoutDirection,
            popupContentSize.packedValue
        )
    )
}

abstract class ImageBitmapAdapter : ImageBitmap {
    abstract fun getConfig__sVssgQ(): Int

    override val config: ImageBitmapConfig
        get() = ValueClassBox.boxInt(ImageBitmapConfig::class.java, getConfig__sVssgQ())
}

abstract class PlatformGraphicsLayerAdapter : PlatformGraphicsLayer {
    abstract fun getCompositingStrategy_ke2Ky5w(): Int
    abstract fun setCompositingStrategy_Wpw9cng(value: Int)
    abstract fun getPivotOffset_F1C5BW0(): Long
    abstract fun setPivotOffset_k_4lQ0M(value: Long)
    abstract fun getAmbientShadowColor_0d7_KjU(): Long
    abstract fun setAmbientShadowColor_8_81llA(value: Long)
    abstract fun getSpotShadowColor_0d7_KjU(): Long
    abstract fun setSpotShadowColor_8_81llA(value: Long)
    abstract fun getBlendMode_0nO6VwU(): Int
    abstract fun setBlendMode_s9anfk8(value: Int)
    abstract fun setBounds_VbeCjmY(position: Long, size: Long)

    override var compositingStrategy: CompositingStrategy
        get() = ValueClassBox.boxInt(CompositingStrategy::class.java, getCompositingStrategy_ke2Ky5w())
        set(value) = setCompositingStrategy_Wpw9cng(ValueClassBox.unboxInt(CompositingStrategy::class.java, value))

    override var pivotOffset: Offset
        get() = Offset(getPivotOffset_F1C5BW0())
        set(value) = setPivotOffset_k_4lQ0M(value.packedValue)

    override var ambientShadowColor: Color
        get() = Color(getAmbientShadowColor_0d7_KjU().toULong())
        set(value) = setAmbientShadowColor_8_81llA(value.value.toLong())

    override var spotShadowColor: Color
        get() = Color(getSpotShadowColor_0d7_KjU().toULong())
        set(value) = setSpotShadowColor_8_81llA(value.value.toLong())

    override var blendMode: BlendMode
        get() = ValueClassBox.boxInt(BlendMode::class.java, getBlendMode_0nO6VwU())
        set(value) = setBlendMode_s9anfk8(ValueClassBox.unboxInt(BlendMode::class.java, value))

    override fun setBounds(position: IntOffset, size: IntSize) {
        setBounds_VbeCjmY(position.packedValue, size.packedValue)
    }
}

abstract class CanvasAdapter : Canvas {
    abstract fun concat_58bKbWc(matrix: FloatArray)
    open fun clipRect_mtrdD_E(rect: Rect, clipOp: Int) {
        clipRect_N_I0leg(rect.left, rect.top, rect.right, rect.bottom, clipOp)
    }
    abstract fun clipRect_N_I0leg(left: Float, top: Float, right: Float, bottom: Float, clipOp: Int)
    abstract fun clipPath_mtrdD_E(path: Path, clipOp: Int)
    abstract fun drawLine_Wko1d7g(p1: Long, p2: Long, paint: Paint)
    abstract fun drawCircle_9KIMszo(center: Long, radius: Float, paint: Paint)
    abstract fun drawImage_d_4ec7I(image: ImageBitmap, topLeftOffset: Long, paint: Paint)
    abstract fun drawImageRect_HPBpro0(
        image: ImageBitmap,
        srcOffset: Long,
        srcSize: Long,
        dstOffset: Long,
        dstSize: Long,
        paint: Paint
    )
    abstract fun drawPoints_O7TthRY(pointMode: Int, points: List<Offset>, paint: Paint)
    abstract fun drawRawPoints_O7TthRY(pointMode: Int, points: FloatArray, paint: Paint)
    abstract fun drawVertices_TPEHhCM(vertices: Vertices, blendMode: Int, paint: Paint)

    override fun concat(matrix: Matrix) = concat_58bKbWc(matrix.values)

    override fun clipRect(rect: Rect, clipOp: ClipOp) =
        clipRect_mtrdD_E(rect, ValueClassBox.unboxInt(ClipOp::class.java, clipOp))

    override fun clipRect(left: Float, top: Float, right: Float, bottom: Float, clipOp: ClipOp) =
        clipRect_N_I0leg(left, top, right, bottom, ValueClassBox.unboxInt(ClipOp::class.java, clipOp))

    override fun clipPath(path: Path, clipOp: ClipOp) =
        clipPath_mtrdD_E(path, ValueClassBox.unboxInt(ClipOp::class.java, clipOp))

    override fun drawLine(p1: Offset, p2: Offset, paint: Paint) =
        drawLine_Wko1d7g(p1.packedValue, p2.packedValue, paint)

    override fun drawCircle(center: Offset, radius: Float, paint: Paint) =
        drawCircle_9KIMszo(center.packedValue, radius, paint)

    override fun drawImage(image: ImageBitmap, topLeftOffset: Offset, paint: Paint) =
        drawImage_d_4ec7I(image, topLeftOffset.packedValue, paint)

    override fun drawImageRect(
        image: ImageBitmap,
        srcOffset: IntOffset,
        srcSize: IntSize,
        dstOffset: IntOffset,
        dstSize: IntSize,
        paint: Paint
    ) = drawImageRect_HPBpro0(
        image,
        srcOffset.packedValue,
        srcSize.packedValue,
        dstOffset.packedValue,
        dstSize.packedValue,
        paint
    )

    override fun drawPoints(pointMode: PointMode, points: List<Offset>, paint: Paint) =
        drawPoints_O7TthRY(ValueClassBox.unboxInt(PointMode::class.java, pointMode), points, paint)

    override fun drawRawPoints(pointMode: PointMode, points: FloatArray, paint: Paint) =
        drawRawPoints_O7TthRY(ValueClassBox.unboxInt(PointMode::class.java, pointMode), points, paint)

    override fun drawVertices(vertices: Vertices, blendMode: BlendMode, paint: Paint) =
        drawVertices_TPEHhCM(vertices, ValueClassBox.unboxInt(BlendMode::class.java, blendMode), paint)
}

abstract class PaintAdapter : Paint {
    abstract fun getColor_0d7_KjU(): Long
    abstract fun setColor_8_81llA(value: Long)
    abstract fun getBlendMode_0nO6VwU(): Int
    abstract fun setBlendMode_s9anfk8(value: Int)
    abstract fun getStyle_TiuSbCo(): Int
    abstract fun setStyle_k9PVt8s(value: Int)
    abstract fun getStrokeCap_KaPHkGw(): Int
    abstract fun setStrokeCap_BeK7IIE(value: Int)
    abstract fun getStrokeJoin_LxFBmk8(): Int
    abstract fun setStrokeJoin_Ww9F2mQ(value: Int)
    abstract fun getFilterQuality_f_v9h1I(): Int
    abstract fun setFilterQuality_vDHp3xo(value: Int)

    override var color: Color
        get() = Color(getColor_0d7_KjU().toULong())
        set(value) = setColor_8_81llA(value.value.toLong())

    override var blendMode: BlendMode
        get() = ValueClassBox.boxInt(BlendMode::class.java, getBlendMode_0nO6VwU())
        set(value) = setBlendMode_s9anfk8(ValueClassBox.unboxInt(BlendMode::class.java, value))

    override var style: PaintingStyle
        get() = ValueClassBox.boxInt(PaintingStyle::class.java, getStyle_TiuSbCo())
        set(value) = setStyle_k9PVt8s(ValueClassBox.unboxInt(PaintingStyle::class.java, value))

    override var strokeCap: StrokeCap
        get() = ValueClassBox.boxInt(StrokeCap::class.java, getStrokeCap_KaPHkGw())
        set(value) = setStrokeCap_BeK7IIE(ValueClassBox.unboxInt(StrokeCap::class.java, value))

    override var strokeJoin: StrokeJoin
        get() = ValueClassBox.boxInt(StrokeJoin::class.java, getStrokeJoin_LxFBmk8())
        set(value) = setStrokeJoin_Ww9F2mQ(ValueClassBox.unboxInt(StrokeJoin::class.java, value))

    override var filterQuality: FilterQuality
        get() = ValueClassBox.boxInt(FilterQuality::class.java, getFilterQuality_f_v9h1I())
        set(value) = setFilterQuality_vDHp3xo(ValueClassBox.unboxInt(FilterQuality::class.java, value))
}

abstract class PathAdapter : Path {
    abstract fun getFillType_Rg_k1Os(): Int
    abstract fun setFillType_oQ8Xj4U(value: Int)
    abstract fun addPath_Uv8p0NA(path: Path, offset: Long)
    abstract fun translate_k_4lQ0M(offset: Long)
    open fun transform_58bKbWc(matrix: FloatArray) {
        super.transform(Matrix(matrix))
    }
    abstract fun op_N5in7k0(path1: Path, path2: Path, operation: Int): Boolean

    override var fillType: PathFillType
        get() = ValueClassBox.boxInt(PathFillType::class.java, getFillType_Rg_k1Os())
        set(value) = setFillType_oQ8Xj4U(ValueClassBox.unboxInt(PathFillType::class.java, value))

    override fun addPath(path: Path, offset: Offset) = addPath_Uv8p0NA(path, offset.packedValue)

    override fun translate(offset: Offset) = translate_k_4lQ0M(offset.packedValue)

    override fun transform(matrix: Matrix) = transform_58bKbWc(matrix.values)

    override fun op(path1: Path, path2: Path, operation: PathOperation): Boolean =
        op_N5in7k0(path1, path2, ValueClassBox.unboxInt(PathOperation::class.java, operation))
}

abstract class ShaderBrushAdapter : ShaderBrush() {
    abstract fun createShader_uvyYCjk(size: Long): Shader

    override fun createShader(size: Size): Shader = createShader_uvyYCjk(size.packedValue)
}

abstract class PlatformParagraphAdapter : PlatformParagraph {
    abstract fun getOffsetForPosition_k_4lQ0M(position: Long): Int
    abstract fun getRangeForRect_8_6BmAI(rect: Rect, granularity: Int, inclusionStrategy: TextInclusionStrategy): Long
    abstract fun fillBoundingBoxes_8ffj60Q(range: Long, array: FloatArray, arrayStart: Int)
    abstract fun getWordBoundary__jx7JFs(offset: Int): Long
    abstract fun paint_RPmYEkk(canvas: Canvas, color: Long, shadow: Shadow?, textDecoration: TextDecoration?)
    abstract fun paint_LG529CI(
        canvas: Canvas,
        color: Long,
        shadow: Shadow?,
        textDecoration: TextDecoration?,
        drawStyle: DrawStyle?,
        blendMode: Int
    )
    abstract fun paint_hn5TExg(
        canvas: Canvas,
        brush: Brush,
        alpha: Float,
        shadow: Shadow?,
        textDecoration: TextDecoration?,
        drawStyle: DrawStyle?,
        blendMode: Int
    )

    override fun getOffsetForPosition(position: Offset): Int = getOffsetForPosition_k_4lQ0M(position.packedValue)

    override fun getRangeForRect(
        rect: Rect,
        granularity: TextGranularity,
        inclusionStrategy: TextInclusionStrategy
    ): TextRange = ValueClassBox.boxLong(
        TextRange::class.java,
        getRangeForRect_8_6BmAI(rect, ValueClassBox.unboxInt(TextGranularity::class.java, granularity), inclusionStrategy)
    )

    override fun fillBoundingBoxes(range: TextRange, array: FloatArray, arrayStart: Int) =
        fillBoundingBoxes_8ffj60Q(ValueClassBox.unboxLong(TextRange::class.java, range), array, arrayStart)

    override fun getWordBoundary(offset: Int): TextRange =
        ValueClassBox.boxLong(TextRange::class.java, getWordBoundary__jx7JFs(offset))

    override fun paint(canvas: Canvas, color: Color, shadow: Shadow?, textDecoration: TextDecoration?) =
        paint_RPmYEkk(canvas, color.value.toLong(), shadow, textDecoration)

    override fun paint(
        canvas: Canvas,
        color: Color,
        shadow: Shadow?,
        textDecoration: TextDecoration?,
        drawStyle: DrawStyle?,
        blendMode: BlendMode
    ) = paint_LG529CI(
        canvas,
        color.value.toLong(),
        shadow,
        textDecoration,
        drawStyle,
        ValueClassBox.unboxInt(BlendMode::class.java, blendMode)
    )

    override fun paint(
        canvas: Canvas,
        brush: Brush,
        alpha: Float,
        shadow: Shadow?,
        textDecoration: TextDecoration?,
        drawStyle: DrawStyle?,
        blendMode: BlendMode
    ) = paint_hn5TExg(
        canvas,
        brush,
        alpha,
        shadow,
        textDecoration,
        drawStyle,
        ValueClassBox.unboxInt(BlendMode::class.java, blendMode)
    )
}

abstract class ShapeAdapter : Shape {
    abstract fun createOutline_Pq9zytI(size: Long, layoutDirection: LayoutDirection, density: Density): Outline

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        createOutline_Pq9zytI(size.packedValue, layoutDirection, density)
}

abstract class PlatformGraphicsAdapter : PlatformGraphics {
    abstract fun isBlendModeSupported_s9anfk8(blendMode: Int): Boolean
    abstract fun isTileModeSupported_0vamqd0(tileMode: Int): Boolean
    abstract fun createImageBitmap_x___hDU(
        width: Int,
        height: Int,
        config: Int,
        hasAlpha: Boolean,
        colorSpace: ColorSpace
    ): ImageBitmap
    abstract fun createLinearGradientShader_VjE6UOU(
        from: Long,
        to: Long,
        colors: List<Color>,
        colorStops: List<Float>?,
        tileMode: Int
    ): Shader
    abstract fun createRadialGradientShader_8uybcMk(
        center: Long,
        radius: Float,
        colors: List<Color>,
        colorStops: List<Float>?,
        tileMode: Int
    ): Shader
    abstract fun createSweepGradientShader_9KIMszo(
        center: Long,
        colors: List<Color>,
        colorStops: List<Float>?
    ): Shader
    abstract fun createImageShader_F49vj9s(
        image: ImageBitmap,
        tileModeX: Int,
        tileModeY: Int
    ): Shader
    abstract fun createCompositeShader_7EN7VTw(dst: Shader, src: Shader, blendMode: Int): Shader
    abstract fun transformShader_EL8BTi8(shader: Shader, matrix: FloatArray): Shader
    abstract fun createBlurRenderEffect_8A_3gB4(
        renderEffect: RenderEffect?,
        radiusX: Float,
        radiusY: Float,
        edgeTreatment: Int
    ): PlatformRenderEffect
    abstract fun createOffsetRenderEffect_Uv8p0NA(
        renderEffect: RenderEffect?,
        offset: Long
    ): PlatformRenderEffect
    abstract fun createTintColorFilter_xETnrds(color: Long, blendMode: Int): PlatformColorFilter
    abstract fun createColorMatrixColorFilter_jHG_Opc(colorMatrix: FloatArray): PlatformColorFilter
    abstract fun createLightingColorFilter__OWjLjI(multiply: Long, add: Long): PlatformColorFilter
    abstract fun colorMatrixFromFilter_8unuwjk(filter: PlatformColorFilter): FloatArray
    abstract fun createStampedPathEffect_7aD1DOk(
        shape: Path,
        advance: Float,
        phase: Float,
        style: Int
    ): PathEffect

    override fun isBlendModeSupported(blendMode: BlendMode): Boolean =
        isBlendModeSupported_s9anfk8(ValueClassBox.unboxInt(BlendMode::class.java, blendMode))

    override fun isTileModeSupported(tileMode: TileMode): Boolean =
        isTileModeSupported_0vamqd0(ValueClassBox.unboxInt(TileMode::class.java, tileMode))

    override fun createImageBitmap(
        width: Int,
        height: Int,
        config: ImageBitmapConfig,
        hasAlpha: Boolean,
        colorSpace: ColorSpace
    ): ImageBitmap = createImageBitmap_x___hDU(
        width,
        height,
        ValueClassBox.unboxInt(ImageBitmapConfig::class.java, config),
        hasAlpha,
        colorSpace
    )

    override fun createLinearGradientShader(
        from: Offset,
        to: Offset,
        colors: List<Color>,
        colorStops: List<Float>?,
        tileMode: TileMode
    ): Shader = createLinearGradientShader_VjE6UOU(
        from.packedValue,
        to.packedValue,
        colors,
        colorStops,
        ValueClassBox.unboxInt(TileMode::class.java, tileMode)
    )

    override fun createRadialGradientShader(
        center: Offset,
        radius: Float,
        colors: List<Color>,
        colorStops: List<Float>?,
        tileMode: TileMode
    ): Shader = createRadialGradientShader_8uybcMk(
        center.packedValue,
        radius,
        colors,
        colorStops,
        ValueClassBox.unboxInt(TileMode::class.java, tileMode)
    )

    override fun createSweepGradientShader(
        center: Offset,
        colors: List<Color>,
        colorStops: List<Float>?
    ): Shader = createSweepGradientShader_9KIMszo(center.packedValue, colors, colorStops)

    override fun createImageShader(
        image: ImageBitmap,
        tileModeX: TileMode,
        tileModeY: TileMode
    ): Shader = createImageShader_F49vj9s(
        image,
        ValueClassBox.unboxInt(TileMode::class.java, tileModeX),
        ValueClassBox.unboxInt(TileMode::class.java, tileModeY)
    )

    override fun createCompositeShader(dst: Shader, src: Shader, blendMode: BlendMode): Shader =
        createCompositeShader_7EN7VTw(dst, src, ValueClassBox.unboxInt(BlendMode::class.java, blendMode))

    override fun transformShader(shader: Shader, matrix: Matrix): Shader =
        transformShader_EL8BTi8(shader, matrix.values)

    override fun createBlurRenderEffect(
        renderEffect: RenderEffect?,
        radiusX: Float,
        radiusY: Float,
        edgeTreatment: TileMode
    ): PlatformRenderEffect = createBlurRenderEffect_8A_3gB4(
        renderEffect,
        radiusX,
        radiusY,
        ValueClassBox.unboxInt(TileMode::class.java, edgeTreatment)
    )

    override fun createOffsetRenderEffect(renderEffect: RenderEffect?, offset: Offset): PlatformRenderEffect =
        createOffsetRenderEffect_Uv8p0NA(renderEffect, offset.packedValue)

    override fun createTintColorFilter(color: Color, blendMode: BlendMode): PlatformColorFilter =
        createTintColorFilter_xETnrds(color.value.toLong(), ValueClassBox.unboxInt(BlendMode::class.java, blendMode))

    override fun createColorMatrixColorFilter(colorMatrix: androidx.compose.ui.graphics.ColorMatrix): PlatformColorFilter =
        createColorMatrixColorFilter_jHG_Opc(colorMatrix.values)

    override fun createLightingColorFilter(multiply: Color, add: Color): PlatformColorFilter =
        createLightingColorFilter__OWjLjI(multiply.value.toLong(), add.value.toLong())

    override fun colorMatrixFromFilter(filter: PlatformColorFilter): androidx.compose.ui.graphics.ColorMatrix =
        androidx.compose.ui.graphics.ColorMatrix(colorMatrixFromFilter_8unuwjk(filter))

    override fun createStampedPathEffect(
        shape: Path,
        advance: Float,
        phase: Float,
        style: StampedPathEffectStyle
    ): PathEffect = createStampedPathEffect_7aD1DOk(
        shape,
        advance,
        phase,
        ValueClassBox.unboxInt(StampedPathEffectStyle::class.java, style)
    )
}

abstract class InputModeManagerAdapter : InputModeManager {
    abstract fun getInputMode_aOaMEAU(): Int
    abstract fun requestInputMode_iuPiT84(inputMode: Int): Boolean

    override val inputMode: InputMode
        get() = ValueClassBox.boxInt(InputMode::class.java, getInputMode_aOaMEAU())

    override fun requestInputMode(inputMode: InputMode): Boolean =
        requestInputMode_iuPiT84(ValueClassBox.unboxInt(InputMode::class.java, inputMode))
}

abstract class PointerInputModifierNodeAdapter : Modifier.Node(), PointerInputModifierNode {
    abstract fun onPointerEvent_H0pRuoY(pointerEvent: PointerEvent, pass: PointerEventPass, bounds: Long)
    open fun getTouchBoundsExpansion_RZrCHBk(): Long =
        ValueClassBox.unboxLong(TouchBoundsExpansion::class.java, super.touchBoundsExpansion)

    override fun onPointerEvent(pointerEvent: PointerEvent, pass: PointerEventPass, bounds: IntSize) =
        onPointerEvent_H0pRuoY(pointerEvent, pass, bounds.packedValue)

    override val touchBoundsExpansion: TouchBoundsExpansion
        get() = ValueClassBox.boxLong(TouchBoundsExpansion::class.java, getTouchBoundsExpansion_RZrCHBk())
}

abstract class MeasurePolicyAdapter : MeasurePolicy {
    abstract fun measure_3p2s80s(scope: MeasureScope, measurables: List<Measurable>, constraints: Long): MeasureResult

    override fun MeasureScope.measure(measurables: List<Measurable>, constraints: Constraints): MeasureResult =
        measure_3p2s80s(this, measurables, ValueClassBox.unboxLong(Constraints::class.java, constraints))
}

abstract class PlatformTextAdapter : PlatformText {
    abstract fun createParagraph_7BxP_2k(
        text: String,
        style: TextStyle,
        annotations: List<AnnotatedString.Range<out AnnotatedString.Annotation>>,
        placeholders: List<AnnotatedString.Range<Placeholder>>,
        maxLines: Int,
        overflow: Int,
        constraints: Long,
        density: Density,
        fontFamilyResolver: FontFamily.Resolver,
        defaultLocaleList: LocaleList
    ): PlatformParagraph

    abstract fun createParagraph_4FmOz70(
        paragraphIntrinsics: ParagraphIntrinsics,
        maxLines: Int,
        overflow: Int,
        constraints: Long
    ): PlatformParagraph

    override fun createParagraph(
        text: String,
        style: TextStyle,
        annotations: List<AnnotatedString.Range<out AnnotatedString.Annotation>>,
        placeholders: List<AnnotatedString.Range<Placeholder>>,
        maxLines: Int,
        overflow: TextOverflow,
        constraints: Constraints,
        density: Density,
        fontFamilyResolver: FontFamily.Resolver,
        defaultLocaleList: LocaleList
    ): PlatformParagraph = createParagraph_7BxP_2k(
        text,
        style,
        annotations,
        placeholders,
        maxLines,
        ValueClassBox.unboxInt(TextOverflow::class.java, overflow),
        ValueClassBox.unboxLong(Constraints::class.java, constraints),
        density,
        fontFamilyResolver,
        defaultLocaleList
    )

    override fun createParagraph(
        paragraphIntrinsics: ParagraphIntrinsics,
        maxLines: Int,
        overflow: TextOverflow,
        constraints: Constraints
    ): PlatformParagraph = createParagraph_4FmOz70(
        paragraphIntrinsics,
        maxLines,
        ValueClassBox.unboxInt(TextOverflow::class.java, overflow),
        ValueClassBox.unboxLong(Constraints::class.java, constraints)
    )
}

abstract class FontAdapter : Font {
    abstract fun getStyle___LCdwA(): Int
    open fun getLoadingStrategy_PKNRLFQ(): Int =
        ValueClassBox.unboxInt(FontLoadingStrategy::class.java, super.loadingStrategy)

    override val style: FontStyle
        get() = ValueClassBox.boxInt(FontStyle::class.java, getStyle___LCdwA())

    override val loadingStrategy: FontLoadingStrategy
        get() = ValueClassBox.boxInt(FontLoadingStrategy::class.java, getLoadingStrategy_PKNRLFQ())
}

abstract class PainterAdapter : Painter() {
    abstract fun getIntrinsicSize_NH_jbRc(): Long

    override val intrinsicSize: Size
        get() = Size(getIntrinsicSize_NH_jbRc())
}

abstract class PlatformTypefacesLoaderAdapter : PlatformTypefacesLoader {
    abstract fun loadPlatformTypes_RetOiIg(fontFamily: FontFamily, fontWeight: FontWeight, fontStyle: Int): Any

    override fun loadPlatformTypes(fontFamily: FontFamily, fontWeight: FontWeight, fontStyle: FontStyle): Any =
        loadPlatformTypes_RetOiIg(fontFamily, fontWeight, ValueClassBox.unboxInt(FontStyle::class.java, fontStyle))
}

abstract class PathMeasureAdapter : PathMeasure {
    abstract fun getPosition_tuRUvjQ(distance: Float): Long
    abstract fun getTangent_tuRUvjQ(distance: Float): Long

    override fun getPosition(distance: Float): Offset = Offset(getPosition_tuRUvjQ(distance))
    override fun getTangent(distance: Float): Offset = Offset(getTangent_tuRUvjQ(distance))
}
