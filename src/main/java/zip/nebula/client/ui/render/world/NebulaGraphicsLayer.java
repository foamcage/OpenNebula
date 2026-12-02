package zip.nebula.client.ui.render.world;

import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.geometry.RoundRect;
import androidx.compose.ui.graphics.BlendMode;
import androidx.compose.ui.graphics.Canvas;
import androidx.compose.ui.graphics.ClipOp;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorFilter;
import androidx.compose.ui.graphics.Outline.Generic;
import androidx.compose.ui.graphics.Outline.Rectangle;
import androidx.compose.ui.graphics.Outline.Rounded;
import androidx.compose.ui.graphics.Outline;
import androidx.compose.ui.graphics.Paint;
import androidx.compose.ui.graphics.RenderEffect;
import androidx.compose.ui.graphics.TileMode;
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope;
import androidx.compose.ui.graphics.drawscope.DrawContext;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.layer.CompositingStrategy;
import androidx.compose.ui.graphics.layer.GraphicsLayer;
import androidx.compose.ui.graphics.platform.PlatformRenderEffect;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.LayoutDirection;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.properties.ReadWriteProperty;
import kotlin.reflect.KProperty;
import zip.nebula.client.ui.compose.adapter.PlatformGraphicsLayerAdapter;
import zip.nebula.client.ui.compose.bridge.LayerRenderCache;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.NebulaComposeCanvas;
import zip.nebula.client.ui.compose.runtime.NebulaGraphicsContext;
import zip.nebula.client.ui.render.canvas.CanvasDisplayList;
import zip.nebula.client.ui.render.canvas.NebulaCanvasBase;
import zip.nebula.client.ui.render.canvas.NebulaPaint;
import zip.nebula.client.ui.render.canvas.RecordingCanvas;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class NebulaGraphicsLayer extends PlatformGraphicsLayerAdapter {
    private static final long LOWER_32_BIT_MASK = 0xFFFFFFFFL;
    private static final long OFFSET_UNSPECIFIED_MASK = 0x7FFFFFFF7FFFFFFFL;
    private static final long OFFSET_UNSPECIFIED_BITS = 0x7FC000007FC00000L;
    private static final float CAMERA_DISTANCE_SCALE = 72.0F;
    private static final float DEFAULT_CAMERA_DISTANCE = 8.0F;

    public static final KProperty<?>[] DELEGATED_PROPERTIES = new KProperty<?>[] {
        new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "compositingStrategy", "getCompositingStrategy-ke2Ky5w()I", 0),
        new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "pivotOffset", "getPivotOffset-F1C5BW0()J", 0),
        new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "alpha", "getAlpha()F", 0),
        new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "scaleX", "getScaleX()F", 0),
        new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "scaleY", "getScaleY()F", 0),
        new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "translationX", "getTranslationX()F", 0),
        new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "translationY", "getTranslationY()F", 0),
        new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "shadowElevation", "getShadowElevation()F", 0),
        new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "ambientShadowColor", "getAmbientShadowColor-0d7_KjU()J", 0),
        new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "spotShadowColor", "getSpotShadowColor-0d7_KjU()J", 0),
        new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "blendMode", "getBlendMode-0nO6VwU()I", 0),
        new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "colorFilter", "getColorFilter()Landroidx/compose/ui/graphics/ColorFilter;", 0),
        new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "rotationX", "getRotationX()F", 0),
        new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "rotationY", "getRotationY()F", 0),
        new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "rotationZ", "getRotationZ()F", 0),
        new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "cameraDistance", "getCameraDistance()F", 0),
        new MutablePropertyReference1Impl(NebulaGraphicsLayer.class, "renderEffect", "getRenderEffect()Landroidx/compose/ui/graphics/RenderEffect;", 0)
    };

    public final NebulaGraphicsContext layerSurface;
    public CanvasDisplayList renderTexture;
    public int counter;
    public LayerRenderCache.CachedLayerEntry component;
    public LayerRenderCache.CacheProbeState activeComponent;
    public final CanvasDrawScope canvasDrawScope;
    public long lastTimestamp;
    public long activeLastTimestamp;
    public Outline outline;
    public boolean active;
    public int activeCounter;
    public int currentCounter;
    public int primaryCounter;
    public int secondaryCounter;
    public final InvalidatingProperty compositingStrategyDelegate;
    public final InvalidatingProperty pivotOffsetDelegate;
    public final InvalidatingProperty alphaDelegate;
    public final InvalidatingProperty scaleXDelegate;
    public final InvalidatingProperty scaleYDelegate;
    public final InvalidatingProperty translationXDelegate;
    public final InvalidatingProperty translationYDelegate;
    public final InvalidatingProperty shadowElevationDelegate;
    public final InvalidatingProperty ambientShadowColorDelegate;
    public final InvalidatingProperty spotShadowColorDelegate;
    public final InvalidatingProperty blendModeDelegate;
    public final InvalidatingProperty colorFilterDelegate;
    public final InvalidatingProperty rotationXDelegate;
    public final InvalidatingProperty rotationYDelegate;
    public final InvalidatingProperty rotationZDelegate;
    public final InvalidatingProperty cameraDistanceDelegate;
    public final InvalidatingProperty renderEffectDelegate;

    public NebulaGraphicsLayer(NebulaGraphicsContext layerSurface) {
        this.layerSurface = layerSurface;
        this.canvasDrawScope = new CanvasDrawScope();
        this.lastTimestamp = ComposeUnits.intOffsetZero();
        this.activeLastTimestamp = ComposeUnits.intSizeZero();
        this.compositingStrategyDelegate = this.resolveInvalidatingProperty(
            ComposeGraphicsReflectBridge.CompositingStrategy_box_impl(
                ComposeGraphicsReflectBridge.CompositingStrategy$Companion_getAuto_ke2Ky5w(CompositingStrategy.Companion)
            )
        );
        this.pivotOffsetDelegate = this.resolveInvalidatingProperty(ComposeUnits.offsetBox(ComposeUnits.offsetUnspecified()));
        this.alphaDelegate = this.resolveInvalidatingProperty(1.0F);
        this.scaleXDelegate = this.resolveInvalidatingProperty(1.0F);
        this.scaleYDelegate = this.resolveInvalidatingProperty(1.0F);
        this.translationXDelegate = this.resolveInvalidatingProperty(0.0F);
        this.translationYDelegate = this.resolveInvalidatingProperty(0.0F);
        this.shadowElevationDelegate = this.resolveInvalidatingProperty(0.0F);
        this.ambientShadowColorDelegate = this.resolveInvalidatingProperty(ComposeGraphics.colorBox(ComposeGraphics.colorBlack()));
        this.spotShadowColorDelegate = this.resolveInvalidatingProperty(ComposeGraphics.colorBox(ComposeGraphics.colorBlack()));
        this.blendModeDelegate = this.resolveInvalidatingProperty(ComposeGraphics.blendModeBox(ComposeGraphics.blendModeSrcOver()));
        this.colorFilterDelegate = this.resolveInvalidatingProperty(null);
        this.rotationXDelegate = this.resolveInvalidatingProperty(0.0F);
        this.rotationYDelegate = this.resolveInvalidatingProperty(0.0F);
        this.rotationZDelegate = this.resolveInvalidatingProperty(0.0F);
        this.cameraDistanceDelegate = this.resolveInvalidatingProperty(DEFAULT_CAMERA_DISTANCE);
        this.renderEffectDelegate = this.resolveInvalidatingProperty(null);
    }

    public long getAmbientShadowColor_0d7_KjU() {
        return ComposeGraphics.colorUnbox((Color) this.ambientShadowColorDelegate.getValue(this, DELEGATED_PROPERTIES[8]));
    }

    public void setAmbientShadowColor_8_81llA(long color) {
        this.ambientShadowColorDelegate.setValue(this, DELEGATED_PROPERTIES[8], ComposeGraphics.colorBox(color));
    }

    @Override
    public void setOutline(Outline outline, boolean clip) {
        if (!Objects.equals(outline, this.outline) || clip != this.active) {
            this.outline = outline;
            this.active = clip;
            this.counter++;
        }
    }

    @Override
    public void draw(Canvas canvas) {
        if (canvas instanceof NebulaCanvasBase nebulaCanvas) {
            nebulaCanvas.drawGraphicsLayer(this);
        }
    }

    @Override
    public void setScaleX(float scaleX) {
        this.scaleXDelegate.setValue(this, DELEGATED_PROPERTIES[3], scaleX);
    }

    @Override
    public float getScaleX() {
        return KotlinReflectBridge.unboxFloat(this.scaleXDelegate.getValue(this, DELEGATED_PROPERTIES[3]));
    }

    @Override
    public void setScaleY(float scaleY) {
        this.scaleYDelegate.setValue(this, DELEGATED_PROPERTIES[4], scaleY);
    }

    @Override
    public float getScaleY() {
        return KotlinReflectBridge.unboxFloat(this.scaleYDelegate.getValue(this, DELEGATED_PROPERTIES[4]));
    }

    @Override
    public void setOutsets(int left, int top, int right, int bottom) {
        if (left != this.activeCounter
            || top != this.currentCounter
            || right != this.primaryCounter
            || bottom != this.secondaryCounter) {
            this.activeCounter = left;
            this.currentCounter = top;
            this.primaryCounter = right;
            this.secondaryCounter = bottom;
            this.counter++;
        }
    }

    @Override
    public void setTranslationX(float translationX) {
        this.translationXDelegate.setValue(this, DELEGATED_PROPERTIES[5], translationX);
    }

    @Override
    public float getTranslationX() {
        return KotlinReflectBridge.unboxFloat(this.translationXDelegate.getValue(this, DELEGATED_PROPERTIES[5]));
    }

    @Override
    public void setTranslationY(float translationY) {
        this.translationYDelegate.setValue(this, DELEGATED_PROPERTIES[6], translationY);
    }

    @Override
    public float getTranslationY() {
        return KotlinReflectBridge.unboxFloat(this.translationYDelegate.getValue(this, DELEGATED_PROPERTIES[6]));
    }

    @Override
    public float getShadowElevation() {
        return KotlinReflectBridge.unboxFloat(this.shadowElevationDelegate.getValue(this, DELEGATED_PROPERTIES[7]));
    }

    @Override
    public void setShadowElevation(float elevation) {
        this.shadowElevationDelegate.setValue(this, DELEGATED_PROPERTIES[7], elevation);
    }

    public long getSpotShadowColor_0d7_KjU() {
        return ComposeGraphics.colorUnbox((Color) this.spotShadowColorDelegate.getValue(this, DELEGATED_PROPERTIES[9]));
    }

    public void setSpotShadowColor_8_81llA(long color) {
        this.spotShadowColorDelegate.setValue(this, DELEGATED_PROPERTIES[9], ComposeGraphics.colorBox(color));
    }

    @Override
    public float getRotationX() {
        return KotlinReflectBridge.unboxFloat(this.rotationXDelegate.getValue(this, DELEGATED_PROPERTIES[12]));
    }

    @Override
    public void setRotationX(float rotationX) {
        this.rotationXDelegate.setValue(this, DELEGATED_PROPERTIES[12], rotationX);
    }

    @Override
    public float getRotationY() {
        return KotlinReflectBridge.unboxFloat(this.rotationYDelegate.getValue(this, DELEGATED_PROPERTIES[13]));
    }

    @Override
    public void setRotationY(float rotationY) {
        this.rotationYDelegate.setValue(this, DELEGATED_PROPERTIES[13], rotationY);
    }

    @Override
    public float getRotationZ() {
        return KotlinReflectBridge.unboxFloat(this.rotationZDelegate.getValue(this, DELEGATED_PROPERTIES[14]));
    }

    @Override
    public void setRotationZ(float rotationZ) {
        this.rotationZDelegate.setValue(this, DELEGATED_PROPERTIES[14], rotationZ);
    }

    public int getBlendMode_0nO6VwU() {
        return ComposeGraphicsReflectBridge.BlendMode_unbox_impl((BlendMode) this.blendModeDelegate.getValue(this, DELEGATED_PROPERTIES[10]));
    }

    public void setBlendMode_s9anfk8(int blendMode) {
        this.blendModeDelegate.setValue(this, DELEGATED_PROPERTIES[10], ComposeGraphics.blendModeBox(blendMode));
    }

    @Override
    public ColorFilter getColorFilter() {
        return (ColorFilter) this.colorFilterDelegate.getValue(this, DELEGATED_PROPERTIES[11]);
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        this.colorFilterDelegate.setValue(this, DELEGATED_PROPERTIES[11], colorFilter);
    }

    @Override
    public float getCameraDistance() {
        return KotlinReflectBridge.unboxFloat(this.cameraDistanceDelegate.getValue(this, DELEGATED_PROPERTIES[15]));
    }

    @Override
    public void setCameraDistance(float cameraDistance) {
        this.cameraDistanceDelegate.setValue(this, DELEGATED_PROPERTIES[15], cameraDistance);
    }

    @Override
    public RenderEffect getRenderEffect() {
        return (RenderEffect) this.renderEffectDelegate.getValue(this, DELEGATED_PROPERTIES[16]);
    }

    @Override
    public void setRenderEffect(RenderEffect renderEffect) {
        this.renderEffectDelegate.setValue(this, DELEGATED_PROPERTIES[16], renderEffect);
    }

    @Override
    public void setAlpha(float alpha) {
        this.alphaDelegate.setValue(this, DELEGATED_PROPERTIES[2], alpha);
    }

    @Override
    public float getAlpha() {
        return KotlinReflectBridge.unboxFloat(this.alphaDelegate.getValue(this, DELEGATED_PROPERTIES[2]));
    }

    public void setCompositingStrategy_Wpw9cng(int strategy) {
        this.compositingStrategyDelegate.setValue(
            this,
            DELEGATED_PROPERTIES[0],
            ComposeGraphicsReflectBridge.CompositingStrategy_box_impl(strategy)
        );
    }

    public int getCompositingStrategy_ke2Ky5w() {
        return ComposeGraphicsReflectBridge.CompositingStrategy_unbox_impl(
            (CompositingStrategy) this.compositingStrategyDelegate.getValue(this, DELEGATED_PROPERTIES[0])
        );
    }

    public void setPivotOffset_k_4lQ0M(long pivotOffset) {
        this.pivotOffsetDelegate.setValue(this, DELEGATED_PROPERTIES[1], ComposeUnits.offsetBox(pivotOffset));
    }

    public long getPivotOffset_F1C5BW0() {
        return ComposeUnits.offsetUnbox((Offset) this.pivotOffsetDelegate.getValue(this, DELEGATED_PROPERTIES[1]));
    }

    public Outline getOutline() {
        if (this.outline != null) {
            return this.outline;
        }
        float width = (float) ((int) (this.activeLastTimestamp >> 32));
        float height = (float) ((int) (this.activeLastTimestamp & LOWER_32_BIT_MASK));
        return new Rectangle(new Rect(0.0F, 0.0F, width, height));
    }

    public LayerRenderCache.CacheProbeState getActiveComponent() {
        return this.activeComponent;
    }

    public void setActiveComponent(LayerRenderCache.CacheProbeState activeComponent) {
        this.activeComponent = activeComponent;
    }

    public void setComponent(LayerRenderCache.CachedLayerEntry component) {
        this.component = component;
    }

    public LayerRenderCache.CachedLayerEntry getComponentAlt() {
        return this.component;
    }

    public int getCounter() {
        return this.counter;
    }

    public static void handleNebulaGraphicsLayer(NebulaGraphicsLayer layer, int nextCounter) {
        layer.counter = nextCounter;
    }

    public boolean isGraphicsLayer() {
        if (this.isGraphicsLayerNow()) {
            return !ComposeGraphicsReflectBridge.BlendMode_equals_impl0(
                this.getBlendMode_0nO6VwU(),
                ComposeGraphics.blendModeSrcOver()
            );
        }
        return this.renderTexture != null && this.renderTexture.needsOffscreenLayer();
    }

    public void setImmediateCanvas(NebulaComposeCanvas canvas) {
        if (!this.active) {
            return;
        }
        int intersectOp = ComposeGraphicsReflectBridge.ClipOp$Companion_getIntersect_rtfAjoo(ClipOp.Companion);
        Outline currentOutline = this.outline;
        switch (currentOutline) {
            case null -> {
                float width = (float) ((int) (this.activeLastTimestamp >> 32));
                float height = (float) ((int) (this.activeLastTimestamp & LOWER_32_BIT_MASK));
                canvas.clipRect_N_I0leg(0.0F, 0.0F, width, height, intersectOp);
            }
            case Rectangle rectOutline -> {
                Rect rect = rectOutline.getRect();
                canvas.clipRect_N_I0leg(rect.getLeft(), rect.getTop(), rect.getRight(), rect.getBottom(), intersectOp);
            }
            case Rounded roundedOutline -> applyRoundedOutlineClip(canvas, roundedOutline.getRoundRect());
            case Generic genericOutline -> canvas.clipPath_mtrdD_E(genericOutline.getPath(), intersectOp);
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    private static void applyRoundedOutlineClip(NebulaComposeCanvas canvas, RoundRect roundRect) {
        long topLeft = ComposeUnits.roundRectTopLeftCornerRadius(roundRect);
        long topRight = ComposeTextUnitReflectBridge.RoundRect_getTopRightCornerRadius_kKHJgLs(roundRect);
        long bottomRight = ComposeTextUnitReflectBridge.RoundRect_getBottomRightCornerRadius_kKHJgLs(roundRect);
        long bottomLeft = ComposeTextUnitReflectBridge.RoundRect_getBottomLeftCornerRadius_kKHJgLs(roundRect);

        float[] radiiX = new float[] {
            Float.intBitsToFloat((int) (topLeft >> 32)),
            Float.intBitsToFloat((int) (topRight >> 32)),
            Float.intBitsToFloat((int) (bottomRight >> 32)),
            Float.intBitsToFloat((int) (bottomLeft >> 32))
        };
        float[] radiiY = new float[] {
            Float.intBitsToFloat((int) (topLeft & LOWER_32_BIT_MASK)),
            Float.intBitsToFloat((int) (topRight & LOWER_32_BIT_MASK)),
            Float.intBitsToFloat((int) (bottomRight & LOWER_32_BIT_MASK)),
            Float.intBitsToFloat((int) (bottomLeft & LOWER_32_BIT_MASK))
        };
        canvas.applyRoundedClip(
            roundRect.getLeft(),
            roundRect.getTop(),
            roundRect.getRight(),
            roundRect.getBottom(),
            radiiX,
            radiiY
        );
    }

    public Rect getRect() {
        float left = -((float) this.activeCounter);
        float top = -((float) this.currentCounter);
        float right = (float) ((int) (this.activeLastTimestamp >> 32) + this.primaryCounter);
        float bottom = (float) ((int) (this.activeLastTimestamp & LOWER_32_BIT_MASK) + this.secondaryCounter);
        return new Rect(left, top, right, bottom);
    }

    public float[] getScaleArray() {
        float[] matrix = ComposeGraphicsReflectBridge.Matrix_constructor_impl$default(null, 1, null);
        long pivot = this.getPivotOffset_F1C5BW0();
        boolean pivotUnspecified = (pivot & OFFSET_UNSPECIFIED_MASK) == OFFSET_UNSPECIFIED_BITS;
        float pivotX = pivotUnspecified
            ? (float) ((int) (this.activeLastTimestamp >> 32)) / 2.0F
            : Float.intBitsToFloat((int) (pivot >> 32));
        float pivotY = pivotUnspecified
            ? (float) ((int) (this.activeLastTimestamp & LOWER_32_BIT_MASK)) / 2.0F
            : Float.intBitsToFloat((int) (pivot & LOWER_32_BIT_MASK));

        float tx = (float) ComposeTextUnitReflectBridge.IntOffset_getX_impl(this.lastTimestamp) + this.getTranslationX() + pivotX;
        float ty = (float) ComposeTextUnitReflectBridge.IntOffset_getY_impl(this.lastTimestamp) + this.getTranslationY() + pivotY;
        ComposeGraphicsReflectBridge.Matrix_translate_impl$default(matrix, tx, ty, 0.0F, 4, null);

        if (this.getRotationX() != 0.0F || this.getRotationY() != 0.0F) {
            ComposeGraphicsReflectBridge.Matrix_timesAssign_58bKbWc(matrix, this.resolveScaleArray());
        }
        if (this.getRotationZ() != 0.0F) {
            ComposeGraphicsReflectBridge.Matrix_rotateZ_impl(matrix, this.getRotationZ());
        }

        ComposeGraphicsReflectBridge.Matrix_scale_impl$default(matrix, this.getScaleX(), this.getScaleY(), 0.0F, 4, null);
        ComposeGraphicsReflectBridge.Matrix_translate_impl$default(matrix, -pivotX, -pivotY, 0.0F, 4, null);
        return matrix;
    }

    public ResolvedRenderEffect getComponent() {
        RenderEffect effect = this.getRenderEffect();
        if (effect == null) {
            return null;
        }
        float sumBlurXSq = 0.0F;
        float sumBlurYSq = 0.0F;
        boolean decalEdge = false;
        float offsetX = 0.0F;
        float offsetY = 0.0F;
        int decalMode = ComposeGraphicsReflectBridge.TileMode$Companion_getDecal_3opZhB0(TileMode.Companion);

        while (effect != null) {
            PlatformRenderEffect platformEffect = effect.getPlatformRenderEffect();
            effect = switch (platformEffect) {
                case NebulaRenderEffect.BlurRenderEffect blur -> {
                    sumBlurXSq += blur.getThreshold() * blur.getThreshold();
                    sumBlurYSq += blur.getActiveThreshold() * blur.getActiveThreshold();
                    if (ComposeGraphicsReflectBridge.TileMode_equals_impl0(blur.getCounter(), decalMode)) {
                        decalEdge = true;
                    }
                    yield blur.getRenderEffect();
                }
                case NebulaRenderEffect.OffsetRenderEffect offset -> {
                    long packedOffset = offset.getLastTimestamp();
                    offsetX += Float.intBitsToFloat((int) (packedOffset >> 32));
                    offsetY += Float.intBitsToFloat((int) (packedOffset & LOWER_32_BIT_MASK));
                    yield offset.getRenderEffect();
                }
                case null, default -> null;
            };
        }
        return new ResolvedRenderEffect(
            (float) Math.sqrt((double) sumBlurXSq),
            (float) Math.sqrt((double) sumBlurYSq),
            decalEdge,
            offsetX,
            offsetY
        );
    }

    private InvalidatingProperty resolveInvalidatingProperty(Object initialValue) {
        return new InvalidatingProperty(initialValue, this);
    }

    public void setBounds_VbeCjmY(long position, long size) {
        if (!ComposeTextUnitReflectBridge.IntOffset_equals_impl0(position, this.lastTimestamp)
            || !ComposeTextUnitReflectBridge.IntSize_equals_impl0(size, this.activeLastTimestamp)) {
            this.lastTimestamp = position;
            this.activeLastTimestamp = size;
            this.counter++;
        }
    }

    @Override
    public void discardDisplayList() {
        this.renderTexture = null;
        this.component = null;
        this.activeComponent = null;
        this.counter++;
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void record(Density density, LayoutDirection layoutDirection, GraphicsLayer graphicsLayer, Function1 callback) {
        CanvasDisplayList displayList = new CanvasDisplayList();
        DrawScope scope = this.canvasDrawScope;
        Canvas recordingCanvas = new RecordingCanvas(displayList);
        long targetSize = ComposeTextUnitReflectBridge.IntSizeKt_toSize_ozmzZPI(
            ComposeGraphicsReflectBridge.GraphicsLayer_getSize_YbymL2g(graphicsLayer)
        );

        DrawContext drawContext = scope.getDrawContext();
        Density prevDensity = drawContext.getDensity();
        LayoutDirection prevDirection = drawContext.getLayoutDirection();
        Canvas prevCanvas = drawContext.getCanvas();
        long prevSize = ComposeGraphicsReflectBridge.DrawContext_getSize_NH_jbRc(drawContext);
        GraphicsLayer prevLayer = drawContext.getGraphicsLayer();

        drawContext.setDensity(density);
        drawContext.setLayoutDirection(layoutDirection);
        drawContext.setCanvas(recordingCanvas);
        ComposeGraphicsReflectBridge.DrawContext_setSize_uvyYCjk(drawContext, targetSize);
        drawContext.setGraphicsLayer(graphicsLayer);
        recordingCanvas.save();

        try {
            callback.invoke(scope);
        } finally {
            recordingCanvas.restore();
            DrawContext restoreContext = scope.getDrawContext();
            restoreContext.setDensity(prevDensity);
            restoreContext.setLayoutDirection(prevDirection);
            restoreContext.setCanvas(prevCanvas);
            ComposeGraphicsReflectBridge.DrawContext_setSize_uvyYCjk(restoreContext, prevSize);
            restoreContext.setGraphicsLayer(prevLayer);
        }

        this.renderTexture = displayList;
        this.counter++;
    }

    private float[] resolveScaleArray() {
        float cameraZ = this.getCameraDistance() * CAMERA_DISTANCE_SCALE;
        float[] matrix = ComposeGraphicsReflectBridge.Matrix_constructor_impl$default(null, 1, null);
        ComposeGraphicsReflectBridge.Matrix_rotateX_impl(matrix, this.getRotationX());
        ComposeGraphicsReflectBridge.Matrix_rotateY_impl(matrix, this.getRotationY());
        matrix[3] = -matrix[2] / cameraZ;
        matrix[7] = -matrix[6] / cameraZ;
        matrix[2] = 0.0F;
        matrix[6] = 0.0F;
        matrix[10] = 1.0F;
        return matrix;
    }

    public CanvasDisplayList getRenderTexture() {
        return this.renderTexture;
    }

    public boolean isGraphicsLayerNow() {
        int strategy = this.getCompositingStrategy_ke2Ky5w();
        int modulateAlpha = ComposeGraphicsReflectBridge.CompositingStrategy$Companion_getModulateAlpha_ke2Ky5w(
            CompositingStrategy.Companion
        );
        boolean nonModulatedTranslucent = this.getAlpha() < 1.0F
            && !ComposeGraphicsReflectBridge.CompositingStrategy_equals_impl0(strategy, modulateAlpha);
        boolean hasCompositeEffects = nonModulatedTranslucent
            || this.getColorFilter() != null
            || !ComposeGraphicsReflectBridge.BlendMode_equals_impl0(
                this.getBlendMode_0nO6VwU(),
                ComposeGraphics.blendModeSrcOver()
            )
            || this.getRenderEffect() != null;
        if (hasCompositeEffects) {
            return true;
        }

        int offscreen = ComposeGraphicsReflectBridge.CompositingStrategy$Companion_getOffscreen_ke2Ky5w(
            CompositingStrategy.Companion
        );
        return ComposeGraphicsReflectBridge.CompositingStrategy_equals_impl0(strategy, offscreen)
            && this.renderTexture != null
            && this.renderTexture.needsOffscreenLayer();
    }

    public Paint getPaint() {
        NebulaPaint paint = new NebulaPaint();
        paint.setAlpha(this.getAlpha());
        paint.setColorFilter(this.getColorFilter());
        paint.setBlendMode_s9anfk8(this.getBlendMode_0nO6VwU());
        return paint;
    }

    @SuppressWarnings("rawtypes")
    public static final class InvalidatingProperty implements ReadWriteProperty {
        public Object value;
        public final NebulaGraphicsLayer this$0;

        public InvalidatingProperty(Object value, NebulaGraphicsLayer owner) {
            this.this$0 = owner;
            this.value = value;
        }

        @Override
        public Object getValue(Object thisRef, KProperty property) {
            return this.value;
        }

        @Override
        public void setValue(Object thisRef, KProperty property, Object newValue) {
            if (!Objects.equals(this.value, newValue)) {
                this.value = newValue;
                handleNebulaGraphicsLayer(this.this$0, this.this$0.getCounter() + 1);
            }
        }
    }
}
