package zip.nebula.client.ui.widget.core;

import androidx.compose.animation.core.Easing;
import androidx.compose.animation.core.EasingFunctionsKt;
import androidx.compose.animation.core.FiniteAnimationSpec;
import androidx.compose.animation.core.Transition;
import androidx.compose.animation.core.Transition.Segment;
import androidx.compose.animation.core.TransitionKt;
import androidx.compose.animation.core.TransitionState;
import androidx.compose.animation.core.TweenSpec;
import androidx.compose.animation.core.TwoWayConverter;
import androidx.compose.animation.core.VectorConvertersKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.snapshots.Snapshot;
import androidx.compose.runtime.snapshots.Snapshot.Companion;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.geometry.RoundRectKt;
import androidx.compose.ui.geometry.Size;
import androidx.compose.ui.graphics.Brush;
import androidx.compose.ui.graphics.ClipOp;
import androidx.compose.ui.graphics.PaintingStyle;
import androidx.compose.ui.graphics.Path;
import androidx.compose.ui.graphics.PathMeasure;
import androidx.compose.ui.graphics.PathMeasure_nonAndroidKt;
import androidx.compose.ui.graphics.Path_nonAndroidKt;
import androidx.compose.ui.graphics.drawscope.ContentDrawScope;
import androidx.compose.ui.graphics.drawscope.DrawContext;
import androidx.compose.ui.graphics.drawscope.Stroke;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.unit.Density;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.FloatCompanionObject;
import kotlin.ranges.RangesKt;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.render.canvas.NebulaPaint;
import zip.nebula.client.ui.render.world.NebulaBlurFilter;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class AnimatedGlowBorder {

    @Composable
    public static final Modifier renderGlowBorder(
        Modifier modifier,
        TransitionState transitionState,
        Function0 glowBrushProvider,
        Function0 strokeBrushProvider,
        float borderWidthDp,
        float glowBlurDp,
        float glowStrokeDp,
        float glowAlpha,
        float cornerRadiusDp,
        int durationMillis,
        Easing easing,
        Composer composer2,
        int offset,
        int changed,
        int defaultFlags
    ) {
        if ((defaultFlags & 4) != 0) {
            strokeBrushProvider = glowBrushProvider;
        }
        if ((defaultFlags & 8) != 0) {
            borderWidthDp = ComposeUnits.dp(1.0F);
        }
        if ((defaultFlags & 16) != 0) {
            glowBlurDp = ComposeUnits.dp(14.0F);
        }
        if ((defaultFlags & 32) != 0) {
            glowStrokeDp = ComposeUnits.dp(6.0F);
        }
        if ((defaultFlags & 64) != 0) {
            glowAlpha = 0.7F;
        }
        if ((defaultFlags & 256) != 0) {
            durationMillis = 1200;
        }
        if ((defaultFlags & 512) != 0) {
            easing = EasingFunctionsKt.getEaseInOutExpo();
        }

        Transition transition = TransitionKt.rememberTransition(
            transitionState, "animatedGlowBorder", composer2, 48 | TransitionState.$stable | 14 & offset >> 3, 0
        );
        final int capDuration = durationMillis;
        final Easing capEasing = easing;
        Function3 specFactory = (segment, composer, number) -> renderGlowBorder(
            capDuration, capEasing, (Segment) segment, (Composer) composer, KotlinReflectBridge.unboxInt(number)
        );
        short mask = 384;
        TwoWayConverter vectorConverter = VectorConvertersKt.getVectorConverter(FloatCompanionObject.INSTANCE);
        int animFlags = 14 & mask | 896 & mask << 3 | 7168 & mask << 3 | 57344 & mask << 3;
        Object currentStateVal;
        if (!transition.isSeeking()) {
            composer2.startReplaceGroup(1666573488);
            boolean transDirty = ((animFlags & 14 ^ 6) > 4 && composer2.changed(transition)) || (animFlags & 6) == 4;
            Object cachedCurrent = composer2.rememberedValue();
            if (!transDirty && cachedCurrent != Composer.Companion.getEmpty()) {
                currentStateVal = cachedCurrent;
            } else {
                Companion snapshotCompanion = Snapshot.Companion;
                Snapshot threadSnapshot = snapshotCompanion.getCurrentThreadSnapshot();
                Function1 readObs = threadSnapshot != null ? threadSnapshot.getReadObserver() : null;
                Snapshot nonObs = snapshotCompanion.makeCurrentNonObservable(threadSnapshot);
                try {
                    currentStateVal = transition.getCurrentState();
                } finally {
                    snapshotCompanion.restoreNonObservable(threadSnapshot, nonObs, readObs);
                }
                composer2.updateRememberedValue(currentStateVal);
            }
            composer2.endReplaceGroup();
        } else {
            composer2.startReplaceGroup(1666827533);
            composer2.endReplaceGroup();
            currentStateVal = transition.getCurrentState();
        }

        composer2.startReplaceGroup(1494260765);
        Float initialProgress = ((Boolean) currentStateVal) ? 1.0F : 0.0F;
        composer2.endReplaceGroup();

        boolean transDirty2 = ((animFlags & 14 ^ 6) > 4 && composer2.changed(transition)) || (animFlags & 6) == 4;
        Object cachedTarget = composer2.rememberedValue();
        State targetDerived;
        if (!transDirty2 && cachedTarget != Composer.Companion.getEmpty()) {
            targetDerived = (State) cachedTarget;
        } else {
            targetDerived = SnapshotStateKt.derivedStateOf(new TransformCallback(transition));
            composer2.updateRememberedValue(targetDerived);
        }

        composer2.startReplaceGroup(1494260765);
        Float targetProgress = ((Boolean) targetDerived.getValue()) ? 1.0F : 0.0F;
        composer2.endReplaceGroup();

        Object cachedSegment = composer2.rememberedValue();
        State segmentDerived;
        if (!transDirty2 && cachedSegment != Composer.Companion.getEmpty()) {
            segmentDerived = (State) cachedSegment;
        } else {
            segmentDerived = SnapshotStateKt.derivedStateOf(new SegmentMapper(transition));
            composer2.updateRememberedValue(segmentDerived);
        }

        FiniteAnimationSpec animSpec = (FiniteAnimationSpec) specFactory.invoke(
            segmentDerived.getValue(), composer2, 112 & animFlags >> 3
        );
        State progressState = TransitionKt.createTransitionAnimation(
            transition, initialProgress, targetProgress, animSpec, vectorConverter, "glowProgress",
            composer2, 14 & animFlags | 57344 & animFlags << 9 | 458752 & animFlags << 6
        );

        Density density = (Density) composer2.consume(CompositionLocalsKt.getLocalDensity());
        float borderPx = ComposeUnits.densityToPx(density, borderWidthDp);
        float glowBlurPx = ComposeUnits.densityToPx(density, glowBlurDp);
        float glowStrokePx = ComposeUnits.densityToPx(density, glowStrokeDp);
        float cornerPx = ComposeUnits.densityToPx(density, cornerRadiusDp);

        NebulaPaint paint = rememberOrInit(composer2, NebulaPaint::new);
        PathMeasure pathMeasure = rememberOrInit(composer2, PathMeasure_nonAndroidKt::PathMeasure);
        Path segPathA = rememberOrInit(composer2, Path_nonAndroidKt::Path);
        Path segPathB = rememberOrInit(composer2, Path_nonAndroidKt::Path);
        Path combinedPath = rememberOrInit(composer2, Path_nonAndroidKt::Path);
        MutableState fullPathState = rememberOrInit(composer2, () -> ComposeStateUtils.mutableStateOf(null));
        MutableState lastSizeState = rememberOrInit(
            composer2, () -> ComposeStateUtils.mutableStateOf(ComposeUnits.sizeBox(ComposeUnits.sizeZero()))
        );

        boolean glowProviderDirty = ((offset & 896 ^ 384) > 256 && composer2.changed(glowBrushProvider))
            || (offset & 384) == 256;
        boolean alphaDirty = ((offset & 29360128 ^ 12582912) > 8388608 && composer2.changed(glowAlpha))
            || (offset & 12582912) == 8388608;
        boolean strokeProviderDirty = ((offset & 7168 ^ 3072) > 2048 && composer2.changed(strokeBrushProvider))
            || (offset & 3072) == 2048;
        boolean drawDirty = composer2.changed(progressState)
            | composer2.changed(borderPx)
            | composer2.changed(cornerPx)
            | composer2.changedInstance(pathMeasure)
            | composer2.changedInstance(segPathA)
            | composer2.changedInstance(segPathB)
            | composer2.changedInstance(combinedPath)
            | glowProviderDirty
            | composer2.changedInstance(paint)
            | alphaDirty
            | composer2.changed(glowStrokePx)
            | composer2.changed(glowBlurPx)
            | strokeProviderDirty;

        Object cachedDraw = composer2.rememberedValue();
        Function1 drawCallback;
        if (!drawDirty && cachedDraw != Composer.Companion.getEmpty()) {
            drawCallback = (Function1) cachedDraw;
        } else {
            final float capGlowAlpha = glowAlpha;
            final Function0 capStrokeBrush = strokeBrushProvider;
            final State capProgress = progressState;
            drawCallback = contentDrawScope -> drawPathMeasure(
                pathMeasure, segPathA, segPathB, combinedPath, glowBrushProvider, paint,
                capGlowAlpha, borderPx, capStrokeBrush, capProgress, lastSizeState,
                cornerPx, fullPathState, glowStrokePx, glowBlurPx,
                (ContentDrawScope) contentDrawScope
            );
            composer2.updateRememberedValue(drawCallback);
        }
        return DrawModifierKt.drawWithContent(modifier, drawCallback);
    }

    @SuppressWarnings("unchecked")
    private static <T> T rememberOrInit(Composer composer, Function0<T> factory) {
        Object cached = composer.rememberedValue();
        if (cached == Composer.Companion.getEmpty()) {
            T created = factory.invoke();
            composer.updateRememberedValue(created);
            return created;
        }
        return (T) cached;
    }

    private static float resolveProgress(State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    private static Path resolvePath(MutableState state) {
        return (Path) state.getValue();
    }

    private static void setCachedPath(MutableState state, Path path) {
        state.setValue(path);
    }

    private static long resolveCachedSize(MutableState state) {
        return ComposeUnits.sizeUnbox((Size) state.getValue());
    }

    private static void setCachedSize(MutableState state, long rawSize) {
        state.setValue(ComposeUnits.sizeBox(rawSize));
    }

    @Composable
    public static final FiniteAnimationSpec renderGlowBorder(
        int durationMillis, Easing easing, Segment segment, Composer composer, int changed
    ) {
        composer.startReplaceGroup(-1138693512);
        TweenSpec tweenSpec = ComposeInteraction.tween(durationMillis, 0, easing, 2);
        composer.endReplaceGroup();
        return tweenSpec;
    }

    public static final Unit drawPathMeasure(
        PathMeasure pathMeasure,
        Path segPathA,
        Path segPathB,
        Path combinedPath,
        Function0 glowBrushProvider,
        NebulaPaint nebulaPaint,
        float glowAlpha,
        float borderPx,
        Function0 strokeBrushProvider,
        State progressState,
        MutableState lastSizeState,
        float cornerPx,
        MutableState fullPathState,
        float glowStrokePx,
        float glowBlurPx,
        ContentDrawScope contentDrawScope
    ) {
        float progress = resolveProgress(progressState);
        if (progress == 0.0F) {
            contentDrawScope.drawContent();
            return Unit.INSTANCE;
        }
        rebuildBorderPathIfNeeded(pathMeasure, borderPx, cornerPx, lastSizeState, fullPathState, contentDrawScope);
        Path fullPath = resolvePath(fullPathState);
        float totalLen = fullPath != null ? pathMeasure.getLength() : 0.0F;
        if (fullPath == null || totalLen == 0.0F) {
            contentDrawScope.drawContent();
            return Unit.INSTANCE;
        }
        Path activePath = buildActiveSegmentPath(
            pathMeasure, fullPath, segPathA, segPathB, combinedPath, totalLen, progress
        );
        configureGlowPaint(
            nebulaPaint, (Brush) glowBrushProvider.invoke(),
            ComposeGraphics.contentDrawScopeSize(contentDrawScope),
            glowAlpha, glowStrokePx, glowBlurPx, progress
        );
        if (!activePath.isEmpty()) {
            contentDrawScope.getDrawContext().getCanvas().drawPath(activePath, nebulaPaint);
        }
        contentDrawScope.drawContent();
        if (!activePath.isEmpty()) {
            drawClippedGlowAndStroke(
                contentDrawScope, fullPath, activePath, nebulaPaint,
                strokeBrushProvider, borderPx, progress
            );
        }
        return Unit.INSTANCE;
    }

    private static void rebuildBorderPathIfNeeded(
        PathMeasure pathMeasure,
        float borderPx,
        float cornerPx,
        MutableState lastSizeState,
        MutableState fullPathState,
        ContentDrawScope contentDrawScope
    ) {
        long currentSize = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
        if (ComposeTextUnitReflectBridge.Size_equals_impl0(currentSize, resolveCachedSize(lastSizeState))) {
            return;
        }
        Path newPath = Path_nonAndroidKt.Path();
        float inset = borderPx / 2.0F;
        float width = Float.intBitsToFloat((int) (currentSize >> 32)) - inset * 2.0F;
        float height = Float.intBitsToFloat((int) (currentSize & 0xFFFFFFFFL)) - inset * 2.0F;
        float clampedCorner = RangesKt.coerceAtMost(cornerPx, Math.min(width, height) / 2.0F);
        ComposeGraphicsReflectBridge.Path_addRoundRect$default(
            newPath,
            RoundRectKt.RoundRect(inset, inset, inset + width, inset + height, clampedCorner, clampedCorner),
            null, 2, null
        );
        setCachedPath(fullPathState, newPath);
        pathMeasure.setPath(newPath, false);
        setCachedSize(lastSizeState, currentSize);
    }

    private static Path buildActiveSegmentPath(
        PathMeasure pathMeasure,
        Path fullPath,
        Path segPathA,
        Path segPathB,
        Path combinedPath,
        float totalLen,
        float progress
    ) {
        if (progress >= 0.999F) {
            return fullPath;
        }
        float halfSpan = totalLen / 2.0F * progress;
        segPathA.reset();
        segPathB.reset();
        pathMeasure.getSegment(0.0F, halfSpan, segPathA, true);
        pathMeasure.getSegment(totalLen - halfSpan, totalLen, segPathB, true);
        combinedPath.reset();
        ComposeGraphicsReflectBridge.Path_addPath_Uv8p0NA$default(combinedPath, segPathA, 0L, 2, null);
        ComposeGraphicsReflectBridge.Path_addPath_Uv8p0NA$default(combinedPath, segPathB, 0L, 2, null);
        return combinedPath;
    }

    private static void configureGlowPaint(
        NebulaPaint nebulaPaint,
        Brush glowBrush,
        long scopeSize,
        float glowAlpha,
        float glowStrokePx,
        float glowBlurPx,
        float progress
    ) {
        ComposeGraphicsReflectBridge.Brush_applyTo_Pq9zytI(
            glowBrush, scopeSize, nebulaPaint, glowAlpha * progress
        );
        nebulaPaint.setStyle_k9PVt8s(
            ComposeGraphicsReflectBridge.PaintingStyle$Companion_getStroke_TiuSbCo(PaintingStyle.Companion)
        );
        nebulaPaint.setStrokeWidth(glowStrokePx);
        nebulaPaint.setStrokeCap_BeK7IIE(ComposeGraphics.strokeCapRound());
        nebulaPaint.setStrokeJoin_Ww9F2mQ(ComposeGraphics.strokeJoinRound());
        nebulaPaint.setAntiAlias(true);
        nebulaPaint.setStrokeStyle(new NebulaBlurFilter(glowBlurPx / 3.0F * progress));
    }

    private static void drawClippedGlowAndStroke(
        ContentDrawScope contentDrawScope,
        Path clipPath,
        Path activePath,
        NebulaPaint nebulaPaint,
        Function0 strokeBrushProvider,
        float borderPx,
        float progress
    ) {
        int intersectOp = ComposeGraphicsReflectBridge.ClipOp$Companion_getIntersect_rtfAjoo(ClipOp.Companion);
        DrawContext ctx = contentDrawScope.getDrawContext();
        long savedSize = ComposeGraphicsReflectBridge.DrawContext_getSize_NH_jbRc(ctx);
        ctx.getCanvas().save();
        try {
            ComposeGraphicsReflectBridge.DrawTransform_clipPath_mtrdD_E(ctx.getTransform(), clipPath, intersectOp);
            ctx.getCanvas().drawPath(activePath, nebulaPaint);
        } finally {
            ctx.getCanvas().restore();
            ComposeGraphicsReflectBridge.DrawContext_setSize_uvyYCjk(ctx, savedSize);
        }
        if (borderPx > 0.0F) {
            Stroke borderStroke = KotlinReflectBridge.newSynthetic(
                Stroke.class,
                "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V",
                borderPx, 0.0F, ComposeGraphics.strokeCapRound(), ComposeGraphics.strokeJoinRound(), null, 18, null
            );
            ComposeGraphicsReflectBridge.DrawScope_drawPath_GBMwjPU$default(
                contentDrawScope, activePath, (Brush) strokeBrushProvider.invoke(),
                progress, borderStroke, null, 0, 48, null
            );
        }
    }

    public static final class SegmentMapper implements Function0 {

        public final Transition transition;

        public SegmentMapper(Transition transition2) {
            this.transition = transition2;
        }

        public final Segment getSegment() {
            return this.transition.getSegment();
        }

        @Override
        public Object invoke() {
            return this.getSegment();
        }
    }

    public static final class TransformCallback implements Function0 {

        public final Transition transition;

        public TransformCallback(Transition transition2) {
            this.transition = transition2;
        }

        @Override
        public final Object invoke() {
            return this.transition.getTargetState();
        }
    }
}
