package zip.nebula.client.feature.mining.hotm.ui;

import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxWithConstraintsKt;
import androidx.compose.foundation.layout.BoxWithConstraintsScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableFloatState;
import androidx.compose.runtime.PrimitiveSnapshotStateKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.feature.mining.hotm.HotmPerkId;
import zip.nebula.client.feature.mining.hotm.HotmPlan;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerView;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerViewComponents;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class HotmTreeViewportUi {
    private HotmTreeViewportUi() {
    }

    @Composable
    public static Unit composeZoomableViewport(
        Density density,
        Function1 onZoomDelta,
        State updatedZoomState,
        State animatedZoomState,
        MutableFloatState panXState,
        MutableFloatState panYState,
        HotmPlan plan,
        HotmPerkId selectedPerk,
        Function1 onSelectPerk,
        BoxWithConstraintsScope constraintsScope,
        Composer composer,
        int idx
    ) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= composer.changed(constraintsScope) ? 4 : 2;
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            float maxWidthPx = ComposeUnits.densityToPx(density, ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxWidth_D9Ej5fM(constraintsScope));
            float maxHeightPx = ComposeUnits.densityToPx(density, ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxHeight_D9Ej5fM(constraintsScope));
            Modifier wheelModifier = ComposeInteraction.pointerHoverIcon(
                HotmTreePlannerViewComponents.bridgeTransformWheelZoom(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), onZoomDelta),
                PointerIcon.Companion.getHand(),
                false,
                2
            );
            boolean dragChanged = composer.changed(maxWidthPx) | composer.changed(updatedZoomState) | composer.changed(maxHeightPx);
            Object rememberedHandler = composer.rememberedValue();
            if (dragChanged || rememberedHandler == Composer.Companion.getEmpty()) {
                rememberedHandler = new HotmTreePlannerView.RatioHolder(maxWidthPx, maxHeightPx, updatedZoomState, panXState, panYState);
                composer.updateRememberedValue(rememberedHandler);
            }
            Modifier dragModifier = SuspendingPointerInputFilterKt.pointerInput(
                wheelModifier,
                Float.valueOf(maxWidthPx),
                Float.valueOf(maxHeightPx),
                (PointerInputEventHandler) rememberedHandler
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false), dragModifier);

            Modifier layerBase = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            boolean layerChanged = composer.changed(animatedZoomState);
            Object rememberedLayer = composer.rememberedValue();
            if (layerChanged || rememberedLayer == Composer.Companion.getEmpty()) {
                rememberedLayer = (Function1) (layerScope ->
                    HotmTreePlannerView.onSnakeMessage(animatedZoomState, panXState, panYState, (GraphicsLayerScope) layerScope));
                composer.updateRememberedValue(rememberedLayer);
            }
            HotmTreePlannerViewComponents.renderSectionAlt(
                plan,
                selectedPerk,
                GraphicsLayerModifierKt.graphicsLayer(layerBase, (Function1) rememberedLayer),
                onSelectPerk,
                composer,
                HotmPlan.COMPOSE_STABILITY,
                0
            );
            composer.endNode();

            Float currentScale = HotmTreePlannerViewComponents.bridgeReadAnimatedFloat(animatedZoomState);
            boolean clampChanged = composer.changed(maxWidthPx) | composer.changed(animatedZoomState) | composer.changed(maxHeightPx);
            Function2 clampTask = (Function2) ComposeStateUtils.remember(
                composer,
                clampChanged,
                () -> new HotmTreePlannerView.RatioTask(maxWidthPx, maxHeightPx, animatedZoomState, panXState, panYState, null)
            );
            EffectsKt.LaunchedEffect(currentScale, Float.valueOf(maxWidthPx), Float.valueOf(maxHeightPx), clampTask, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    public static void renderZoomPercentButton(float zoomFactor, Function0 onResetZoom, Composer composer, int idx) {
        composer = composer.startRestartGroup(-860330539);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= composer.changed(zoomFactor) ? 4 : 2;
        }
        if ((idx & 48) == 0) {
            dirty |= composer.changedInstance(onResetZoom) ? 32 : 16;
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            MutableInteractionSource interactionSource = (MutableInteractionSource) ComposeStateUtils.remember(
                composer,
                () -> InteractionSourceKt.MutableInteractionSource()
            );
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer, 6);
            Modifier clipped = ClipKt.clip(
                ComposeLayout.widthIn(ComposeLayout.fillMaxHeight(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(44.0F), 0.0F, 2),
                NebulaUiPrimitives.getCORNER_SHAPE()
            );
            long hoverBg;
            if (HotmTreePlannerViewComponents.bridgeIsHovered(hoveredState)) {
                composer.startReplaceGroup(-2143915640);
                hoverBg = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.08F);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-2143914656);
                composer.endReplaceGroup();
                hoverBg = ComposeGraphics.colorTransparent();
            }
            Modifier buttonModifier = ComposeLayout.paddingHVDefault(
                ComposeInteraction.pointerHoverIcon(
                    ComposeInteraction.clickable(
                        ComposeGraphics.backgroundDefault(clipped, hoverBg, null, 2),
                        interactionSource,
                        null,
                        false,
                        null,
                        null,
                        onResetZoom,
                        28
                    ),
                    PointerIcon.Companion.getHand(),
                    false,
                    2
                ),
                ComposeUnits.dp(6.0F),
                0.0F,
                2
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false), buttonModifier);

            String percentLabel = (int) (zoomFactor * 100.0F) + "%";
            TextStyle labelStyle = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long textColor;
            if (HotmTreePlannerViewComponents.bridgeIsHovered(hoveredState)) {
                composer.startReplaceGroup(1134491686);
                textColor = ThemeColors.INSTANCE.onBackground(composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1134492616);
                textColor = ThemeColors.INSTANCE.onSurface(composer, 6);
                composer.endReplaceGroup();
            }
            HotmTreePlannerView.renderSectionAlt(percentLabel, labelStyle, textColor, TextUnitKt.getSp(12), null, null, 0, composer, 3072, 112);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, changed) ->
                HotmTreePlannerView.composeContent(zoomFactor, onResetZoom, idx, (Composer) recomposer, ((Number) changed).intValue()));
        }
    }

    @Composable
    public static void renderAnimatedTreeContainer(
        HotmPlan plan,
        HotmPerkId selectedPerk,
        float zoomFactor,
        Function1 onZoomDelta,
        Modifier modifier,
        Function1 onSelectPerk,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        composer = composer.startRestartGroup(112783757);
        int dirty = computeAnimatedTreeDirty(composer, plan, selectedPerk, zoomFactor, onZoomDelta, modifier, onSelectPerk, idx, defaultFlags);
        if (composer.shouldExecute((dirty & 74899) != 74898, dirty & 1)) {
            if ((defaultFlags & 16) != 0) {
                modifier = Modifier.Companion;
            }
            State animatedZoom = AnimateAsStateKt.animateFloatAsState(
                zoomFactor,
                ComposeInteraction.tween(140, 0, null, 6),
                0.0F,
                null,
                null,
                composer,
                48 | (14 & (dirty >> 6)),
                28
            );
            State updatedZoom = SnapshotStateKt.rememberUpdatedState(
                HotmTreePlannerViewComponents.bridgeReadAnimatedFloat(animatedZoom),
                composer,
                0
            );
            MutableFloatState panXState = (MutableFloatState) ComposeStateUtils.remember(
                composer,
                () -> PrimitiveSnapshotStateKt.mutableFloatStateOf(0.0F)
            );
            MutableFloatState panYState = (MutableFloatState) ComposeStateUtils.remember(
                composer,
                () -> PrimitiveSnapshotStateKt.mutableFloatStateOf(0.0F)
            );
            Density density = (Density) composer.consume(CompositionLocalsKt.getLocalDensity());
            Function3 viewportLambda = (Function3) ComposableLambdaKt.rememberComposableLambda(
                1029744483,
                true,
                (Function3) (constraintsScope, innerComposer, innerChanged) ->
                    HotmTreePlannerView.composeContent(
                        density,
                        onZoomDelta,
                        updatedZoom,
                        animatedZoom,
                        panXState,
                        panYState,
                        plan,
                        selectedPerk,
                        onSelectPerk,
                        (BoxWithConstraintsScope) constraintsScope,
                        (Composer) innerComposer,
                        ((Number) innerChanged).intValue()
                    ),
                composer,
                54
            );
            BoxWithConstraintsKt.BoxWithConstraints(
                ClipKt.clip(modifier, NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()),
                null,
                false,
                viewportLambda,
                composer,
                3072,
                6
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedModifier = modifier;
            scopeUpdateScope.updateScope((Function2) (recomposer, changed) ->
                HotmTreePlannerView.composeContentAlt(
                    plan,
                    selectedPerk,
                    zoomFactor,
                    onZoomDelta,
                    capturedModifier,
                    onSelectPerk,
                    idx,
                    defaultFlags,
                    (Composer) recomposer,
                    ((Number) changed).intValue()
                ));
        }
    }

    @Composable
    public static void renderZoomControlsBar(
        float zoomFactor,
        Function0 onZoomOut,
        Function0 onResetZoom,
        Function0 onZoomIn,
        Composer composer,
        int idx
    ) {
        composer = composer.startRestartGroup(-928685022);
        int dirty = computeZoomBarDirty(composer, zoomFactor, onZoomOut, onResetZoom, onZoomIn, idx);
        if (composer.shouldExecute((dirty & 1171) != 1170, dirty & 1)) {
            Modifier barModifier = ComposeLayout.paddingAll(
                ComposeGraphics.border(
                    ClipKt.clip(ComposeLayout.height(Modifier.Companion, NebulaUiPrimitives.getFACTOR()), NebulaUiPrimitives.getCORNER_SHAPE()),
                    ComposeUnits.dp(1.0F),
                    ThemeColors.INSTANCE.divider(composer, 6),
                    NebulaUiPrimitives.getCORNER_SHAPE()
                ),
                ComposeUnits.dp(1.0F)
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(Arrangement.INSTANCE.getStart(), Alignment.Companion.getCenterVertically(), composer, 48);
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, barModifier);
            NebulaUiPrimitives.renderSectionAlt("minus", "Zoom out", onZoomOut, null, zoomFactor > 1.0F, false, false, ComposeUnits.dp(30.0F), ComposeUnits.dp(13.0F), composer, 113246262 | (896 & (dirty << 3)), 104);
            HotmTreePlannerViewComponents.renderSection(zoomFactor, onResetZoom, composer, (14 & dirty) | (112 & (dirty >> 3)));
            NebulaUiPrimitives.renderSectionAlt("plus", "Zoom in", onZoomIn, null, zoomFactor < 1.5F, false, false, ComposeUnits.dp(30.0F), ComposeUnits.dp(13.0F), composer, 113246262 | (896 & (dirty >> 3)), 104);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, changed) ->
                HotmTreePlannerView.composeContentEntry(zoomFactor, onZoomOut, onResetZoom, onZoomIn, idx, (Composer) recomposer, ((Number) changed).intValue()));
        }
    }

    private static int computeAnimatedTreeDirty(
        Composer composer,
        HotmPlan plan,
        HotmPerkId selectedPerk,
        float zoomFactor,
        Function1 onZoomDelta,
        Modifier modifier,
        Function1 onSelectPerk,
        int idx,
        int defaultFlags
    ) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            boolean planChanged = (idx & 8) == 0 ? composer.changed(plan) : composer.changedInstance(plan);
            dirty |= planChanged ? 4 : 2;
        }
        if ((idx & 48) == 0) {
            int perkOrdinal = selectedPerk == null ? -1 : selectedPerk.ordinal();
            dirty |= composer.changed(perkOrdinal) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            dirty |= composer.changed(zoomFactor) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            dirty |= composer.changedInstance(onZoomDelta) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            dirty |= 24576;
        } else if ((idx & 24576) == 0) {
            dirty |= composer.changed(modifier) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            dirty |= composer.changedInstance(onSelectPerk) ? 131072 : 65536;
        }
        return dirty;
    }

    private static int computeZoomBarDirty(
        Composer composer,
        float zoomFactor,
        Function0 onZoomOut,
        Function0 onResetZoom,
        Function0 onZoomIn,
        int idx
    ) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= composer.changed(zoomFactor) ? 4 : 2;
        }
        if ((idx & 48) == 0) {
            dirty |= composer.changedInstance(onZoomOut) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            dirty |= composer.changedInstance(onResetZoom) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            dirty |= composer.changedInstance(onZoomIn) ? 2048 : 1024;
        }
        return dirty;
    }
}
