package zip.nebula.client.ui.widget.input;

import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.animation.core.FiniteAnimationSpec;
import androidx.compose.animation.core.MutableTransitionState;
import androidx.compose.animation.core.Transition.Segment;
import androidx.compose.animation.core.Transition;
import androidx.compose.animation.core.TransitionKt;
import androidx.compose.animation.core.TwoWayConverter;
import androidx.compose.animation.core.VectorConvertersKt;
import androidx.compose.foundation.BorderStroke;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.PaddingKt;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.Snapshot;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Brush;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.TransformOriginKt;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.IntRect;
import androidx.compose.ui.unit.LayoutDirection;
import androidx.compose.ui.window.PopupProperties;
import androidx.compose.ui.window.Popup_skikoKt;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FloatCompanionObject;
import kotlin.ranges.RangesKt;
import zip.nebula.client.ui.compose.adapter.PopupPositionProviderAdapter;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class NebulaDropdownMenu {

    public static final float FACTOR = ComposeUnits.dp(160.0F);
    public static final float PRIMARY_FACTOR = ComposeUnits.dp(36.0F);
    public static final float SECONDARY_FACTOR = ComposeUnits.dp(PRIMARY_FACTOR * 8.5F);
    public static final float ALTERNATE_FACTOR = ComposeUnits.dp(16.0F);
    public static final float FALLBACK_FACTOR = ComposeUnits.dp(4.0F);
    public static final float EXTENDED_FACTOR = ComposeUnits.dp(4.0F);

    private NebulaDropdownMenu() {
    }

    public static FiniteAnimationSpec rememberTransitionSpec(Segment segment, Composer composer, int idx) {
        composer.startReplaceGroup(-1282254027);
        boolean expanding = (Boolean) segment.getTargetState();
        FiniteAnimationSpec spec = expanding
            ? ComposeInteraction.tween(110, 0, EasingKt.getFastOutSlowInEasing(), 2)
            : ComposeInteraction.tween(70, 0, EasingKt.getFastOutLinearInEasing(), 2);
        composer.endReplaceGroup();
        return spec;
    }

    private static Unit applyPopupTransform(
        DropdownPopupPositionProvider positionProvider,
        State progressState,
        GraphicsLayerScope layerScope
    ) {
        boolean openedAbove = positionProvider.isActive();
        float progress = KotlinReflectBridge.unboxFloat(progressState.getValue());
        layerScope.setAlpha(progress);
        layerScope.setScaleX(0.98F + 0.02F * progress);
        layerScope.setScaleY(0.94F + 0.06F * progress);
        float offsetPx = ComposeGraphicsReflectBridge.GraphicsLayerScope_toPx_0680j_4(layerScope, EXTENDED_FACTOR);
        layerScope.setTranslationY((1.0F - progress) * offsetPx * (openedAbove ? 1.0F : -1.0F));
        ComposeGraphicsReflectBridge.GraphicsLayerScope_setTransformOrigin___ExYCQ(
            layerScope, TransformOriginKt.TransformOrigin(0.5F, openedAbove ? 1.0F : 0.0F)
        );
        return Unit.INSTANCE;
    }

    public static void renderSection(
        boolean expanded,
        Function0 onDismissRequest,
        float widthDp,
        float maxHeightDp,
        long dpOffset,
        Shape shape,
        Function2 headerSlot,
        Function3 content,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-1395478455);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(expanded) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(onDismissRequest) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(widthDp) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(maxHeightDp) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(dpOffset) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= (defaultFlags & 32) == 0 && composer2.changed(shape) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((idx & 1572864) == 0) {
            index |= composer2.changedInstance(headerSlot) ? 1048576 : 524288;
        }
        if ((idx & 12582912) == 0) {
            index |= composer2.changedInstance(content) ? 8388608 : 4194304;
        }
        if (composer2.shouldExecute((index & 4793491) != 4793490, index & 1)) {
            composer2.startDefaults();
            if ((idx & 1) != 0 && !composer2.getDefaultsInvalid()) {
                composer2.skipToGroupEnd();
                if ((defaultFlags & 32) != 0) {
                    index &= -458753;
                }
            } else {
                if ((defaultFlags & 4) != 0) {
                    widthDp = FACTOR;
                }
                if ((defaultFlags & 8) != 0) {
                    maxHeightDp = SECONDARY_FACTOR;
                }
                if ((defaultFlags & 16) != 0) {
                    long xBits = (long) Float.floatToRawIntBits(ComposeUnits.dp(0.0F));
                    long yBits = (long) Float.floatToRawIntBits(ComposeUnits.dp(2.0F));
                    dpOffset = ComposeTextUnitReflectBridge.DpOffset_constructor_impl(xBits << 32 | yBits & 0xFFFFFFFFL);
                }
                if ((defaultFlags & 32) != 0) {
                    shape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F));
                    index &= -458753;
                }
                if ((defaultFlags & 64) != 0) {
                    headerSlot = null;
                }
            }
            composer2.endDefaults();

            Object cachedTransitionState = composer2.rememberedValue();
            if (cachedTransitionState == Composer.Companion.getEmpty()) {
                cachedTransitionState = new MutableTransitionState(false);
                composer2.updateRememberedValue(cachedTransitionState);
            }
            MutableTransitionState transitionState = (MutableTransitionState) cachedTransitionState;

            boolean sideEffectDeps = composer2.changedInstance(transitionState) | (index & 14) == 4;
            Object cachedSideEffect = composer2.rememberedValue();
            if (sideEffectDeps || cachedSideEffect == Composer.Companion.getEmpty()) {
                Function0 updateTarget = () -> {
                    transitionState.setTargetState(expanded);
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(updateTarget);
                cachedSideEffect = updateTarget;
            }
            EffectsKt.SideEffect((Function0) cachedSideEffect, composer2, 0);

            if (!expanded && !(Boolean) transitionState.getCurrentState() && transitionState.isIdle()) {
                ScopeUpdateScope earlyScope = composer2.endRestartGroup();
                if (earlyScope != null) {
                    final float capW = widthDp;
                    final float capH = maxHeightDp;
                    final long capOffset = dpOffset;
                    final Shape capShape = shape;
                    final Function2 capHeader = headerSlot;
                    earlyScope.updateScope((Function2) (composer, number) -> {
                        renderSection(
                            expanded, onDismissRequest, capW, capH, capOffset, capShape, capHeader, content,
                            (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                        );
                        return Unit.INSTANCE;
                    });
                }
                return;
            }

            Transition transition = TransitionKt.rememberTransition(
                transitionState, "NebulaDropdownMenu", composer2, 48 | MutableTransitionState.$stable, 0
            );
            Function3 specFactory = (segment, composer, number) -> rememberTransitionSpec(
                (Segment) segment, (Composer) composer, KotlinReflectBridge.unboxInt(number)
            );
            TwoWayConverter floatConverter = VectorConvertersKt.getVectorConverter(FloatCompanionObject.INSTANCE);
            int animFlags = 3072;

            Object currentStateVal;
            if (transition.isSeeking()) {
                composer2.startReplaceGroup(1666827533);
                composer2.endReplaceGroup();
                currentStateVal = transition.getCurrentState();
            } else {
                composer2.startReplaceGroup(1666573488);
                boolean transChanged = ((animFlags & 14 ^ 6) > 4 && composer2.changed(transition))
                    || (animFlags & 6) == 4;
                Object cachedCurrent = composer2.rememberedValue();
                if (transChanged || cachedCurrent == Composer.Companion.getEmpty()) {
                    Snapshot prevSnapshot = Snapshot.Companion.getCurrentThreadSnapshot();
                    Function1 observer = prevSnapshot != null ? prevSnapshot.getReadObserver() : null;
                    Snapshot nonObservable = Snapshot.Companion.makeCurrentNonObservable(prevSnapshot);
                    try {
                        cachedCurrent = transition.getCurrentState();
                    } finally {
                        Snapshot.Companion.restoreNonObservable(prevSnapshot, nonObservable, observer);
                    }
                    composer2.updateRememberedValue(cachedCurrent);
                }
                composer2.endReplaceGroup();
                currentStateVal = cachedCurrent;
            }

            composer2.startReplaceGroup(-1084408400);
            Float initialProgress = (Boolean) currentStateVal ? 1.0F : 0.0F;
            composer2.endReplaceGroup();

            boolean transChangedTarget = ((animFlags & 14 ^ 6) > 4 && composer2.changed(transition))
                || (animFlags & 6) == 4;
            Object cachedTargetState = composer2.rememberedValue();
            if (transChangedTarget || cachedTargetState == Composer.Companion.getEmpty()) {
                cachedTargetState = SnapshotStateKt.derivedStateOf(new TransitionTargetReader(transition));
                composer2.updateRememberedValue(cachedTargetState);
            }
            State targetStateHolder = (State) cachedTargetState;

            composer2.startReplaceGroup(-1084408400);
            Float targetProgress = (Boolean) targetStateHolder.getValue() ? 1.0F : 0.0F;
            composer2.endReplaceGroup();

            Object cachedSegmentState = composer2.rememberedValue();
            if (transChangedTarget || cachedSegmentState == Composer.Companion.getEmpty()) {
                cachedSegmentState = SnapshotStateKt.derivedStateOf(new TransitionSegmentReader(transition));
                composer2.updateRememberedValue(cachedSegmentState);
            }
            State segmentStateHolder = (State) cachedSegmentState;
            FiniteAnimationSpec animSpec = (FiniteAnimationSpec) specFactory.invoke(
                segmentStateHolder.getValue(), composer2, 112 & animFlags >> 3
            );
            final State progressState = TransitionKt.createTransitionAnimation(
                transition, initialProgress, targetProgress, animSpec, floatConverter,
                "NebulaDropdownMenuProgress", composer2,
                14 & animFlags | 57344 & animFlags << 9 | 458752 & animFlags << 6
            );

            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            Density density = (Density) composer2.consume(localDensity);
            final ScrollState scrollState = ScrollKt.rememberScrollState(0, composer2, 0, 1);

            boolean posDepsChanged = composer2.changed(density) | (index & 57344) == 16384;
            Object cachedProvider = composer2.rememberedValue();
            if (posDepsChanged || cachedProvider == Composer.Companion.getEmpty()) {
                int offsetX = ComposeTextUnitReflectBridge.Density_roundToPx_0680j_4(
                    density, ComposeTextUnitReflectBridge.DpOffset_getX_D9Ej5fM(dpOffset)
                );
                int offsetY = ComposeTextUnitReflectBridge.Density_roundToPx_0680j_4(
                    density, ComposeTextUnitReflectBridge.DpOffset_getY_D9Ej5fM(dpOffset)
                );
                int marginPx = ComposeTextUnitReflectBridge.Density_roundToPx_0680j_4(density, FALLBACK_FACTOR);
                cachedProvider = new DropdownPopupPositionProvider(
                    ComposeUnits.intOffset((long) offsetX << 32 | (long) offsetY & 0xFFFFFFFFL),
                    marginPx,
                    null
                );
                composer2.updateRememberedValue(cachedProvider);
            }
            final DropdownPopupPositionProvider positionProvider = (DropdownPopupPositionProvider) cachedProvider;
            final float resolvedWidth = widthDp;
            final Shape resolvedShape = shape;
            final Function2 resolvedHeader = headerSlot;
            final float resolvedMaxHeight = maxHeightDp;

            Popup_skikoKt.Popup(
                positionProvider,
                onDismissRequest,
                new PopupProperties(true, true, true, true, false),
                (Function2) ComposableLambdaKt.rememberComposableLambda(
                    -1783992469,
                    true,
                    (Function2) (composer, number) -> renderPopupSurface(
                        resolvedWidth, positionProvider, progressState, resolvedShape,
                        resolvedHeader, resolvedMaxHeight, scrollState, content,
                        (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                3456 | 112 & index,
                0
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final float capW = widthDp;
            final float capH = maxHeightDp;
            final long capOffset = dpOffset;
            final Shape capShape = shape;
            final Function2 capHeader = headerSlot;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderSection(
                    expanded, onDismissRequest, capW, capH, capOffset, capShape, capHeader, content,
                    (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    public static Unit renderPopupSurface(
        float widthDp,
        DropdownPopupPositionProvider positionProvider,
        State progressState,
        Shape shape,
        Function2 headerSlot,
        float maxHeightDp,
        ScrollState scrollState,
        Function3 content,
        Composer composer2,
        int idx
    ) {
        if (composer2.shouldExecute((idx & 3) != 2, idx & 1)) {
            Modifier widthMod = ComposeLayout.width(Modifier.Companion, widthDp);
            boolean layerDepsChanged = composer2.changed(positionProvider) | composer2.changed(progressState);
            Object cachedLayerCb = composer2.rememberedValue();
            if (layerDepsChanged || cachedLayerCb == Composer.Companion.getEmpty()) {
                Function1 layerCb = layerScope -> applyPopupTransform(
                    positionProvider, progressState, (GraphicsLayerScope) layerScope
                );
                composer2.updateRememberedValue(layerCb);
                cachedLayerCb = layerCb;
            }
            Modifier surfaceMod = GraphicsLayerModifierKt.graphicsLayer(widthMod, (Function1) cachedLayerCb);
            long surfaceColor = ThemeColors.INSTANCE.surface(composer2, 6);
            BorderStroke border = ComposeUiReflectBridge.BorderStrokeKt_BorderStroke_cXLIe8U(
                ComposeUnits.dp(1.0F), ThemeColors.INSTANCE.divider(composer2, 6)
            );
            ComposeUiReflectBridge.SurfaceKt_Surface_T9BRK9s(
                surfaceMod,
                shape,
                surfaceColor,
                0L,
                0.0F,
                ComposeUnits.dp(4.0F),
                border,
                ComposableLambdaKt.rememberComposableLambda(
                    -198768570,
                    true,
                    (Function2) (composer, number) -> renderScrollableMenuContent(
                        headerSlot, maxHeightDp, scrollState, content,
                        (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                12779520,
                24
            );
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderScrollableMenuContent(
        Function2 headerSlot,
        float maxHeightDp,
        ScrollState scrollState,
        Function3 content,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            MeasurePolicy outerColPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, outerColPolicy, Modifier.Companion);

            if (headerSlot != null) {
                composer.startReplaceGroup(-1149235612);
                headerSlot.invoke(composer, 0);
                BoxKt.Box(
                    ComposeGraphics.backgroundDefault(
                        ComposeLayout.height(
                            ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(1.0F)
                        ),
                        ThemeColors.INSTANCE.divider(composer, 6),
                        null, 2
                    ),
                    composer, 0
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1149099150);
                composer.endReplaceGroup();
            }

            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, Modifier.Companion);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;

            Modifier scrollColMod = ComposeLayout.verticalScroll(
                ComposeLayout.heightIn(Modifier.Companion, 0.0F, maxHeightDp, 1),
                scrollState, false, null, false, 14
            );
            MeasurePolicy innerColPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, innerColPolicy, scrollColMod);
            content.invoke(ColumnScopeInstance.INSTANCE, composer, 6);
            composer.endNode();

            State topFadeState = AnimateAsStateKt.animateFloatAsState(
                scrollState.getValue() > 0 ? 1.0F : 0.0F,
                ComposeInteraction.tween(150, 0, null, 6),
                0.0F, null, null, composer, 48, 28
            );
            State bottomFadeState = AnimateAsStateKt.animateFloatAsState(
                scrollState.getValue() < scrollState.getMaxValue() ? 1.0F : 0.0F,
                ComposeInteraction.tween(150, 0, null, 6),
                0.0F, null, null, composer, 48, 28
            );

            if (!(KotlinReflectBridge.unboxFloat(topFadeState.getValue()) > 0.0F)) {
                composer.startReplaceGroup(-392843112);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-393183306);
                Modifier topMod = boxScope.align(Modifier.Companion, Alignment.Companion.getTopCenter());
                boolean topChanged = composer.changed(topFadeState);
                Function1 topLayerFn = (Function1) ComposeStateUtils.remember(
                    composer,
                    topChanged,
                    () -> (Function1) (scope -> {
                        ((GraphicsLayerScope) scope).setAlpha(KotlinReflectBridge.unboxFloat(topFadeState.getValue()));
                        return Unit.INSTANCE;
                    })
                );
                Color[] topColors = new Color[] {
                    ComposeGraphics.colorBox(ThemeColors.INSTANCE.surface(composer, 6)),
                    ComposeGraphics.colorBox(ComposeGraphics.colorTransparent())
                };
                renderScrollFadeOverlay(
                    GraphicsLayerModifierKt.graphicsLayer(topMod, topLayerFn),
                    CollectionsKt.listOf(topColors),
                    composer,
                    0
                );
                composer.endReplaceGroup();
            }

            if (!(KotlinReflectBridge.unboxFloat(bottomFadeState.getValue()) > 0.0F)) {
                composer.startReplaceGroup(-392443336);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-392789296);
                Modifier bottomMod = boxScope.align(Modifier.Companion, Alignment.Companion.getBottomCenter());
                boolean bottomChanged = composer.changed(bottomFadeState);
                Function1 bottomLayerFn = (Function1) ComposeStateUtils.remember(
                    composer,
                    bottomChanged,
                    () -> (Function1) (scope -> {
                        ((GraphicsLayerScope) scope).setAlpha(
                            KotlinReflectBridge.unboxFloat(bottomFadeState.getValue())
                        );
                        return Unit.INSTANCE;
                    })
                );
                Color[] bottomColors = new Color[] {
                    ComposeGraphics.colorBox(ComposeGraphics.colorTransparent()),
                    ComposeGraphics.colorBox(ThemeColors.INSTANCE.surface(composer, 6))
                };
                renderScrollFadeOverlay(
                    GraphicsLayerModifierKt.graphicsLayer(bottomMod, bottomLayerFn),
                    CollectionsKt.listOf(bottomColors),
                    composer,
                    0
                );
                composer.endReplaceGroup();
            }

            composer.endNode();
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static void renderSection(
        Function0 onClick,
        Modifier modifier,
        boolean isSelected,
        PaddingValues paddingValues,
        Function3 content,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-923716071);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(onClick) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(isSelected) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(paddingValues) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(content) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 4) != 0) {
                isSelected = false;
            }
            if ((defaultFlags & 8) != 0) {
                paddingValues = ComposeUiReflectBridge.PaddingKt_PaddingValues_YgX7TsA(
                    ComposeUnits.dp(12.0F), ComposeUnits.dp(6.0F)
                );
            }
            Object cachedInteraction = composer2.rememberedValue();
            if (cachedInteraction == Composer.Companion.getEmpty()) {
                cachedInteraction = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(cachedInteraction);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) cachedInteraction;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);

            long rowBgTarget;
            if (isSelected) {
                composer2.startReplaceGroup(1367102572);
                rowBgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.15F);
                composer2.endReplaceGroup();
            } else if ((Boolean) hoveredState.getValue()) {
                composer2.startReplaceGroup(1367104652);
                rowBgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1367106116);
                composer2.endReplaceGroup();
                rowBgTarget = ComposeGraphics.colorTransparent();
            }
            State bgColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                rowBgTarget, ComposeInteraction.tween(90, 0, null, 6), null, null, composer2, 48, 12
            );

            Modifier itemMod = PaddingKt.padding(
                ComposeInteraction.clickable(
                    ComposeInteraction.pointerHoverIcon(
                        ComposeGraphics.backgroundDefault(
                            ComposeInteraction.hoverable(
                                ComposeLayout.defaultMinSize(
                                    ComposeLayout.fillMaxWidth(modifier, 0.0F, 1), 0.0F, PRIMARY_FACTOR, 1
                                ),
                                interactionSource, false, 2
                            ),
                            ComposeGraphics.colorUnbox((Color) bgColorState.getValue()),
                            null, 2
                        ),
                        PointerIcon.Companion.getHand(), false, 2
                    ),
                    interactionSource, null, false, null, null, onClick, 28
                ),
                paddingValues
            );
            int rowFlags = 384 | 7168 & index >> 3;
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                Arrangement.INSTANCE.getStart(),
                Alignment.Companion.getCenterVertically(),
                composer2,
                14 & rowFlags >> 3 | 112 & rowFlags >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, itemMod);
            content.invoke(RowScopeInstance.INSTANCE, composer2, 6 | 112 & rowFlags >> 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capMod = modifier;
            final boolean capSel = isSelected;
            final PaddingValues capPad = paddingValues;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderSection(
                    onClick, capMod, capSel, capPad, content,
                    (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    private static void renderScrollFadeOverlay(Modifier modifier, List gradientStops, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1407708590);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            boolean stopsChanged = (idx & 64) == 0
                ? composer2.changed(gradientStops)
                : composer2.changedInstance(gradientStops);
            index |= stopsChanged ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            BoxKt.Box(
                ComposeUiReflectBridge.BackgroundKt_background$default(
                    ComposeLayout.height(ComposeLayout.fillMaxWidth(modifier, 0.0F, 1), ALTERNATE_FACTOR),
                    ComposeGraphicsReflectBridge.Brush$Companion_verticalGradient_8A_3gB4$default(
                        Brush.Companion, gradientStops, 0.0F, 0.0F, 0, 14, null
                    ),
                    null, 0.0F, 6, null
                ),
                composer2, 0
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderScrollFadeOverlay(
                    modifier, gradientStops, (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    public static final class TransitionSegmentReader implements Function0 {

        private final Transition transition;

        public TransitionSegmentReader(Transition transition) {
            this.transition = transition;
        }

        @Override
        public Object invoke() {
            return this.transition.getSegment();
        }
    }

    public static final class TransitionTargetReader implements Function0 {

        private final Transition transition;

        public TransitionTargetReader(Transition transition) {
            this.transition = transition;
        }

        @Override
        public Object invoke() {
            return this.transition.getTargetState();
        }
    }

    public static final class DropdownPopupPositionProvider extends PopupPositionProviderAdapter {

        private final long contentOffset;
        private final int windowMarginPx;
        private boolean active;

        public DropdownPopupPositionProvider(long contentOffset, int windowMarginPx) {
            this.contentOffset = contentOffset;
            this.windowMarginPx = windowMarginPx;
        }

        public DropdownPopupPositionProvider(long contentOffset, int windowMarginPx, DefaultConstructorMarker marker) {
            this(contentOffset, windowMarginPx);
        }

        public boolean isActive() {
            return this.active;
        }

        @Override
        public long calculatePosition_llwVHH4(
            IntRect anchorBounds,
            long windowSize,
            LayoutDirection layoutDirection,
            long popupContentSize
        ) {
            int offsetX = ComposeTextUnitReflectBridge.IntOffset_getX_impl(this.contentOffset);
            int offsetY = ComposeTextUnitReflectBridge.IntOffset_getY_impl(this.contentOffset);
            int popupWidth = (int) (popupContentSize >> 32);
            int popupHeight = (int) (popupContentSize & 0xFFFFFFFFL);

            int rawX = switch (layoutDirection) {
                case Ltr -> anchorBounds.getLeft() + offsetX;
                case Rtl -> anchorBounds.getRight() - popupWidth - offsetX;
                default -> throw new NoWhenBranchMatchedException();
            };
            int maxAllowedX = RangesKt.coerceAtLeast(
                (int) (windowSize >> 32) - this.windowMarginPx - popupWidth, this.windowMarginPx
            );
            int clampedX = RangesKt.coerceIn(rawX, this.windowMarginPx, maxAllowedX);

            int belowY = anchorBounds.getBottom() + offsetY;
            int aboveY = anchorBounds.getTop() - offsetY - popupHeight;
            int maxAllowedY = RangesKt.coerceAtLeast(
                (int) (windowSize & 0xFFFFFFFFL) - this.windowMarginPx - popupHeight, this.windowMarginPx
            );

            int resolvedY;
            if (belowY <= maxAllowedY) {
                resolvedY = belowY;
            } else if (aboveY >= this.windowMarginPx) {
                resolvedY = aboveY;
            } else {
                resolvedY = RangesKt.coerceIn(belowY, this.windowMarginPx, maxAllowedY);
            }
            this.active = resolvedY == aboveY && resolvedY != belowY;
            return ComposeUnits.intOffset((long) clampedX << 32 | (long) resolvedY & 0xFFFFFFFFL);
        }
    }
}
