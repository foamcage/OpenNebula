package zip.nebula.client.util.pathfinding.engine;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterExitTransitionKt;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.ExitTransition;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.animation.core.FiniteAnimationSpec;
import androidx.compose.animation.core.MutableTransitionState;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.feature.routes.engine.WorldCachingHudFeature;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;

public final class PathfindingHudOverlay {
    private static String formatFinishingWalk(NativePathfinderBridge.WalkIndexStatus walkIndexStatus) {
        return resolveWalkIndexLabel(walkIndexStatus) + resolveRoadmapSuffix(walkIndexStatus);
    }

    private static String resolveWalkIndexLabel(NativePathfinderBridge.WalkIndexStatus walkIndexStatus) {
        if (!walkIndexStatus.hasWalkIndex() || !walkIndexStatus.isWalkIndexMatchesPlayer()) {
            return "Building walk index";
        }
        if (!walkIndexStatus.isComponentsReady()) {
            return "Finishing walk index";
        }
        return "Walk index ready";
    }

    private static String resolveRoadmapSuffix(NativePathfinderBridge.WalkIndexStatus walkIndexStatus) {
        if (walkIndexStatus.isRoadmapBuilt()) {
            return ", roadmap ready";
        }
        int totalRows = walkIndexStatus.getRoadmapTotalRows();
        if (totalRows <= 0) {
            return "";
        }
        int percent = walkIndexStatus.getRoadmapRowsBuilt() * 100 / totalRows;
        return ", roadmap " + percent + "%";
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderPathfinding(Composer composerInput, int changedFlags) {
        Composer composer = composerInput.startRestartGroup(-981063021);
        if (composer.shouldExecute(changedFlags != 0, changedFlags & 1)) {
            CompositionLocal editModeLocal = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
            boolean editMode = (Boolean) composer.consume(editModeLocal);
            HudResizeLayout.hudResizeContainer(
                    null,
                    null,
                    ComposableLambdaKt.rememberComposableLambda(
                            -689077765,
                            true,
                            (Function3) (boxScope, innerComposer, flags) -> PathfindingHudOverlay.renderPathfinding(
                                    editMode,
                                    (BoxScope) boxScope,
                                    (Composer) innerComposer,
                                    ((Number) flags).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    384,
                    3
            );
        } else {
            composer.skipToGroupEnd();
        }

        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                    (Function2) (recomposeComposer, flags) -> PathfindingHudOverlay.renderPathfinding(
                            changedFlags,
                            (Composer) recomposeComposer,
                            ((Number) flags).intValue()
                    )
            );
        }
    }

    private static float resolveUiState(State state) {
        return ((Number) state.getValue()).floatValue();
    }

    public static final int resolvePathfindingHud(int width) {
        return -width / 3;
    }

    public static final int resolvePathfindingHudNow(int width) {
        return -width / 3;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderPathfinding(
            boolean editMode,
            State progressState,
            AnimatedVisibilityScope visibilityScope,
            Composer composer,
            int changedFlags
    ) {
        if (composer.shouldExecute((changedFlags & 17) != 16, changedFlags & 1)) {
            Modifier rowModifier = ComposeLayout.paddingHV(
                    Modifier.Companion,
                    ComposeUnits.dp(12.0F),
                    ComposeUnits.dp(8.0F)
            );
            Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            Arrangement.Horizontal rowSpacing = ComposeLayout.spacedBy(ComposeUnits.dp(10.0F));
            short rowMask = 438;
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    rowSpacing,
                    centerVertically,
                    composer,
                    (14 & (rowMask >> 3)) | (112 & (rowMask >> 3))
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, rowModifier);

            Painter iconPainter = ComposeImageResources.rememberIconPainter("earth", composer, 6);
            long iconColor = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
            Modifier iconModifier = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(20.0F));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    iconPainter,
                    "World Caching",
                    iconModifier,
                    iconColor,
                    composer,
                    432 | Painter.$stable,
                    0
            );

            Arrangement.Vertical columnSpacing = ComposeLayout.spacedBy(ComposeUnits.dp(4.0F));
            byte columnMask = 48;
            MeasurePolicy columnPolicy = ColumnKt.columnMeasurePolicy(
                    columnSpacing,
                    Alignment.Companion.getStart(),
                    composer,
                    (14 & (columnMask >> 3)) | (112 & (columnMask >> 3))
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, columnPolicy, Modifier.Companion);

            String titleLabel = "Caching " + (editMode ? "Hub" : WorldCachingHudFeature.INSTANCE.getText());
            TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
            long titleFontSize = TextUnitKt.getSp(11);
            long titleColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.hudTextPrimary(composer, 6), 0.7F);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    titleLabel,
                    null,
                    titleColor,
                    null,
                    titleFontSize,
                    null,
                    null,
                    null,
                    0L,
                    null,
                    null,
                    0L,
                    0,
                    false,
                    0,
                    0,
                    null,
                    bodyStyle,
                    composer,
                    24576,
                    0,
                    131050
            );

            Modifier trackSize = ComposeLayout.height(
                    ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(120.0F)),
                    ComposeUnits.dp(4.0F)
            );
            Modifier trackModifier = ComposeGraphics.backgroundDefault(
                    ClipKt.clip(trackSize, ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))),
                    ThemeColors.INSTANCE.progressTrack(composer, 6),
                    null,
                    2
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, trackModifier);

            float fillWidth = ComposeUnits.dp(120.0F) * resolveUiState(progressState);
            Modifier fillSize = ComposeLayout.width(
                    ComposeLayout.fillMaxHeight(Modifier.Companion, 0.0F, 1),
                    ComposeUnits.dp(fillWidth)
            );
            Modifier fillModifier = ComposeGraphics.backgroundDefault(
                    ClipKt.clip(fillSize, ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))),
                    ThemeColors.INSTANCE.primary(composer, 6),
                    null,
                    2
            );
            BoxKt.Box(fillModifier, composer, 0);
            composer.endNode();

            String statusSubtitle = resolveStatusSubtitle(editMode);
            if (statusSubtitle != null) {
                composer.startReplaceGroup(973993775);
                TextStyle subtitleStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
                long subtitleFontSize = TextUnitKt.getSp(9);
                long subtitleColor = ComposeGraphics.colorWithAlpha(
                        ThemeColors.INSTANCE.hudTextPrimary(composer, 6),
                        0.5F
                );
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        statusSubtitle,
                        null,
                        subtitleColor,
                        null,
                        subtitleFontSize,
                        null,
                        null,
                        null,
                        0L,
                        null,
                        null,
                        0L,
                        0,
                        false,
                        0,
                        0,
                        null,
                        subtitleStyle,
                        composer,
                        24576,
                        0,
                        131050
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(974290569);
                composer.endReplaceGroup();
            }

            composer.endNode();
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }

        return Unit.INSTANCE;
    }

    private static String resolveStatusSubtitle(boolean editMode) {
        if (editMode) {
            return "Walk index ready";
        }
        NativePathfinderBridge.WalkIndexStatus status = WorldCachingHudFeature.INSTANCE.getComponent();
        return status != null ? formatFinishingWalk(status) : null;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderPathfinding(
            MutableTransitionState transitionState,
            boolean editMode,
            State progressState,
            BoxScope boxScope,
            Composer composer,
            int changedFlags
    ) {
        if (composer.shouldExecute((changedFlags & 17) != 16, changedFlags & 1)) {
            EnterTransition baseEnter = ComposeInteraction.fadeIn(ComposeInteraction.tween(300, 0, null, 6), 0.0F, 2);
            FiniteAnimationSpec slideInSpec = ComposeInteraction.tween(400, 0, EasingKt.getFastOutSlowInEasing(), 2);
            Object cachedEnterOffset = composer.rememberedValue();
            Object enterOffsetFn;
            if (cachedEnterOffset == Composer.Companion.getEmpty()) {
                Function1 callback = width -> PathfindingHudOverlay.resolvePathfindingHud(KotlinReflectBridge.unboxInt(width));
                composer.updateRememberedValue(callback);
                enterOffsetFn = callback;
            } else {
                enterOffsetFn = cachedEnterOffset;
            }

            EnterTransition enterTransition = baseEnter.plus(
                    EnterExitTransitionKt.slideInHorizontally(slideInSpec, (Function1) enterOffsetFn)
            );
            ExitTransition baseExit = ComposeInteraction.fadeOut(ComposeInteraction.tween(300, 0, null, 6), 0.0F, 2);
            FiniteAnimationSpec slideOutSpec = ComposeInteraction.tween(400, 0, EasingKt.getFastOutSlowInEasing(), 2);
            Object exitOffsetFn = ComposeStateUtils.remember(
                    composer,
                    () -> (Function1) (width -> PathfindingHudOverlay.resolvePathfindingHudNow(KotlinReflectBridge.unboxInt(width)))
            );

            AnimatedVisibilityKt.AnimatedVisibility(
                    transitionState,
                    null,
                    enterTransition,
                    baseExit.plus(EnterExitTransitionKt.slideOutHorizontally(slideOutSpec, (Function1) exitOffsetFn)),
                    null,
                    (Function3) ComposableLambdaKt.rememberComposableLambda(
                            -325012833,
                            true,
                            (Function3) (animScope, innerComposer, flags) -> PathfindingHudOverlay.renderPathfinding(
                                    editMode,
                                    progressState,
                                    (AnimatedVisibilityScope) animScope,
                                    (Composer) innerComposer,
                                    ((Number) flags).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    196608 | MutableTransitionState.$stable,
                    18
            );
        } else {
            composer.skipToGroupEnd();
        }

        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderPathfinding(
            boolean editMode,
            BoxScope boxScope,
            Composer composer,
            int changedFlags
    ) {
        if (composer.shouldExecute((changedFlags & 17) != 16, changedFlags & 1)) {
            State progressState = AnimateAsStateKt.animateFloatAsState(
                    editMode ? 0.6F : WorldCachingHudFeature.INSTANCE.getShowHudNow(),
                    ComposeInteraction.tween(400, 0, EasingKt.getFastOutSlowInEasing(), 2),
                    0.0F,
                    "caching_progress",
                    null,
                    composer,
                    3072,
                    20
            );
            MutableTransitionState transitionState = (MutableTransitionState) ComposeStateUtils.remember(
                    composer,
                    () -> new MutableTransitionState(false)
            );
            transitionState.setTargetState(WorldCachingHudFeature.INSTANCE.shouldShowHud() || editMode);

            MacroHudComponents.renderSection(
                    null,
                    0.0F,
                    0.0F,
                    ComposableLambdaKt.rememberComposableLambda(
                            -594303033,
                            true,
                            (Function3) (innerBoxScope, innerComposer, flags) -> PathfindingHudOverlay.renderPathfinding(
                                    transitionState,
                                    editMode,
                                    progressState,
                                    (BoxScope) innerBoxScope,
                                    (Composer) innerComposer,
                                    ((Number) flags).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    3072,
                    7
            );
        } else {
            composer.skipToGroupEnd();
        }

        return Unit.INSTANCE;
    }

    public static final Unit renderPathfinding(int changedFlags, Composer composer, int recomposeFlags) {
        renderPathfinding(composer, RecomposeScopeImplKt.updateChangedFlags(changedFlags | 1));
        return Unit.INSTANCE;
    }
}
