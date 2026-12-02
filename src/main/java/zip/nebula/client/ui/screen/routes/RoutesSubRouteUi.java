package zip.nebula.client.ui.screen.routes;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.feature.routes.editor.RouteEditorFeature;
import zip.nebula.client.feature.routes.engine.MultiRoute;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.screen.core.RoutesBrowserScreen;
import zip.nebula.client.ui.screen.core.RoutesScreenState;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class RoutesSubRouteUi {
    private RoutesSubRouteUi() {
    }

    private static boolean isTrue(State state) {
        return Boolean.TRUE.equals(state.getValue());
    }

    private static long unboxColor(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderMultiRouteSubRoutes(
            MultiRoute multiRoute,
            RouteBase runningRoute,
            int activeNodeIndex,
            Composer composer,
            int changed
    ) {
        composer = composer.startRestartGroup(1918039352);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | RoutesWaypointBadgesUi.dirtyObjectBit(composer, multiRoute, changed, 8, 4, 2);
        }
        if ((changed & 48) == 0) {
            dirty |= RoutesWaypointBadgesUi.dirtyObjectBit(composer, runningRoute, changed, 64, 32, 16);
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changed(activeNodeIndex) ? 256 : 128;
        }
        if (composer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                    Alignment.Companion.getStart(),
                    composer,
                    6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, Modifier.Companion);
            RoutesWaypointBadgesUi.renderSectionHeaderRow(
                    "Sub-Routes (" + multiRoute.getRoutes().size() + ")",
                    null,
                    composer,
                    0,
                    2
            );
            NebulaUiPrimitives.renderSectionExtra(
                    null,
                    ComposableLambdaKt.rememberComposableLambda(
                            -1729892267,
                            true,
                            (Function3) (columnScope, innerComposer, innerChanged) -> composeSubRoutesList(
                                    multiRoute,
                                    runningRoute,
                                    activeNodeIndex,
                                    (ColumnScope) columnScope,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    48,
                    1
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderMultiRouteSubRoutes(
                        multiRoute,
                        runningRoute,
                        activeNodeIndex,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit composeSubRoutesList(
            MultiRoute multiRoute,
            RouteBase runningRoute,
            int activeNodeIndex,
            ColumnScope columnScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            int idx = 0;
            for (Object item : multiRoute.getRoutes()) {
                int currentIdx = idx++;
                if (currentIdx < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                RouteBase subRoute = (RouteBase) item;
                if (currentIdx > 0) {
                    composer.startReplaceGroup(1040756966);
                    NebulaUiPrimitives.renderSectionAlt(ComposeUnits.dp(0.0F), ComposeUnits.dp(0.0F), composer, 54, 0);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-2096227253);
                    composer.endReplaceGroup();
                }
                renderSubRouteAccordion(
                        subRoute,
                        Objects.equals(runningRoute, subRoute),
                        activeNodeIndex,
                        composer,
                        RouteBase.count
                );
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSubRouteAccordion(
            RouteBase subRoute,
            boolean isRunning,
            int activeNodeIndex,
            Composer composer,
            int changed
    ) {
        composer = composer.startRestartGroup(-759918541);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | RoutesWaypointBadgesUi.dirtyObjectBit(composer, subRoute, changed, 8, 4, 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changed(isRunning) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changed(activeNodeIndex) ? 256 : 128;
        }
        if (composer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            Object rememberedOpen = composer.rememberedValue();
            if (rememberedOpen == Composer.Companion.getEmpty()) {
                rememberedOpen = ComposeStateUtils.mutableStateOf(false);
                composer.updateRememberedValue(rememberedOpen);
            }
            MutableState expandedState = (MutableState) rememberedOpen;
            MutableInteractionSource interactionSource = (MutableInteractionSource) ComposeStateUtils.remember(
                    composer,
                    InteractionSourceKt::MutableInteractionSource
            );
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer, 6);
            long bgTarget;
            if (isRunning) {
                composer.startReplaceGroup(-137264986);
                bgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer, 6), 0.06F);
                composer.endReplaceGroup();
            } else if (isTrue(hoveredState)) {
                composer.startReplaceGroup(-137262906);
                bgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.04F);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-137261442);
                composer.endReplaceGroup();
                bgTarget = ComposeGraphics.colorTransparent();
            }
            State animatedBg = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    bgTarget,
                    null,
                    null,
                    null,
                    composer,
                    0,
                    14
            );
            boolean expanded = isTrue(expandedState);
            State chevronRot = AnimateAsStateKt.animateFloatAsState(
                    expanded ? 90.0F : 0.0F,
                    null,
                    0.0F,
                    null,
                    null,
                    composer,
                    0,
                    30
            );
            Modifier outerMod = ComposeGraphics.backgroundDefault(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    unboxColor(animatedBg),
                    null,
                    2
            );
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(),
                    Alignment.Companion.getStart(),
                    composer,
                    0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, colPolicy, outerMod);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            Object onToggle = composer.rememberedValue();
            if (onToggle == Composer.Companion.getEmpty()) {
                Function0 action = () -> {
                    expandedState.setValue(!isTrue(expandedState));
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(action);
                onToggle = action;
            }
            Modifier headerRowMod = ComposeLayout.paddingHV(
                    ComposeInteraction.pointerHoverIcon(
                            ComposeInteraction.clickable(
                                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                                    interactionSource,
                                    null,
                                    false,
                                    null,
                                    null,
                                    (Function0) onToggle,
                                    28
                            ),
                            PointerIcon.Companion.getHand(),
                            false,
                            2
                    ),
                    ComposeUnits.dp(16.0F),
                    ComposeUnits.dp(12.0F)
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                    Alignment.Companion.getCenterVertically(),
                    composer,
                    54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, headerRowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            BoxKt.Box(
                    ComposeGraphics.backgroundDefault(
                            ClipKt.clip(
                                    ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(8.0F)),
                                    RoundedCornerShapeKt.getCircleShape()
                            ),
                            RoutesBrowserScreen.resolveRouteAccentColor(subRoute),
                            null,
                            2
                    ),
                    composer,
                    0
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    KotlinStringUtils.substringAfterLast(subRoute.getDisplayName(), "/"),
                    ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                    ThemeColors.INSTANCE.onBackground(composer, 6),
                    null,
                    TextUnitKt.getSp(13),
                    null,
                    null,
                    null,
                    0L,
                    null,
                    null,
                    0L,
                    ComposeGraphics.textOverflowEllipsis(),
                    false,
                    1,
                    0,
                    null,
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                    composer,
                    24576,
                    24960,
                    110568
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    subRoute.getWaypoints().size() + " wp",
                    null,
                    ThemeColors.INSTANCE.onSurface(composer, 6),
                    null,
                    TextUnitKt.getSp(12),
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
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
                    composer,
                    24576,
                    0,
                    131050
            );
            if (isRunning) {
                composer.startReplaceGroup(-810887007);
                RoutesBrowserScreen.bridgeRenderStatusPill("Running", RoutesBrowserScreen.TIMESTAMP, true, composer, 438);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-810787063);
                composer.endReplaceGroup();
            }
            Painter chevron = ComposeImageResources.rememberIconPainter("chevron-right", composer, 6);
            boolean rotChanged = composer.changed(chevronRot);
            Object rotLayer = composer.rememberedValue();
            if (rotChanged || rotLayer == Composer.Companion.getEmpty()) {
                Function1 cb = scope -> {
                    ((GraphicsLayerScope) scope).setRotationZ(KotlinReflectBridge.unboxFloat(chevronRot.getValue()));
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(cb);
                rotLayer = cb;
            }
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    chevron,
                    null,
                    GraphicsLayerModifierKt.graphicsLayer(
                            ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(12.0F)),
                            (Function1) rotLayer
                    ),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.5F),
                    composer,
                    48 | Painter.$stable,
                    0
            );
            composer.endNode();
            AnimatedVisibilityKt.AnimatedVisibility(
                    columnScope,
                    isTrue(expandedState),
                    null,
                    ComposeUiReflectBridge.EnterExitTransitionKt_expandVertically$default(null, null, false, null, 15, null)
                            .plus(ComposeInteraction.fadeIn(null, 0.0F, 3)),
                    ComposeUiReflectBridge.EnterExitTransitionKt_shrinkVertically$default(null, null, false, null, 15, null)
                            .plus(ComposeInteraction.fadeOut(null, 0.0F, 3)),
                    null,
                    (Function3) ComposableLambdaKt.rememberComposableLambda(
                            948795173,
                            true,
                            (Function3) (scope, innerComposer, innerChanged) -> RoutesBrowserScreen.renderContentAlt(
                                    subRoute,
                                    isRunning,
                                    activeNodeIndex,
                                    (AnimatedVisibilityScope) scope,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    1600518,
                    18
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderSubRouteAccordion(
                        subRoute,
                        isRunning,
                        activeNodeIndex,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderRouteActionToolbar(
            NamedSettingOption option,
            RoutesScreenState screenState,
            Function0 onOpenTest,
            Function0 onOpenDelete,
            Composer composer,
            int changed
    ) {
        composer = composer.startRestartGroup(-1257491114);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | RoutesWaypointBadgesUi.dirtyObjectBit(composer, option, changed, 8, 4, 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changed(screenState) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changedInstance(onOpenTest) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            dirty |= composer.changedInstance(onOpenDelete) ? 2048 : 1024;
        }
        if (composer.shouldExecute((dirty & 1171) != 1170, dirty & 1)) {
            boolean isRunning = screenState.isExecuting()
                    && ((option instanceof RouteBase && Objects.equals(screenState.getRunningRoute(), option))
                    || (option instanceof MultiRoute multi && CollectionsKt.contains(multi.getRoutes(), screenState.getRunningRoute())));
            boolean isPreviewed = option instanceof RouteBase && Objects.equals(screenState.getPreviewRoute(), option);
            Modifier barMod = ComposeLayout.paddingHV(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    ComposeUnits.dp(20.0F),
                    ComposeUnits.dp(12.0F)
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                    Alignment.Companion.getTop(),
                    composer,
                    6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, barMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            if (isRunning) {
                composer.startReplaceGroup(856664091);
                boolean stateDirty = (dirty & 112) == 32;
                Object onStop = composer.rememberedValue();
                if (stateDirty || onStop == Composer.Companion.getEmpty()) {
                    Function0 action = () -> {
                        screenState.stopExecution();
                        return Unit.INSTANCE;
                    };
                    composer.updateRememberedValue(action);
                    onStop = action;
                }
                NebulaUiPrimitives.renderSection(
                        "Stop",
                        (Function0) onStop,
                        null,
                        "power",
                        ButtonStyleVariant.Danger,
                        false,
                        composer,
                        27654,
                        36
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(856801731);
                NebulaUiPrimitives.renderSection(
                        "Test",
                        onOpenTest,
                        null,
                        "power",
                        ButtonStyleVariant.Primary,
                        false,
                        composer,
                        27654 | 112 & dirty >> 3,
                        36
                );
                composer.endReplaceGroup();
            }
            boolean stateOrOptionDirty = (dirty & 112) == 32
                    | ((dirty & 14) == 4 || (dirty & 8) != 0 && composer.changedInstance(option));
            if (option instanceof RouteBase routeBase) {
                composer.startReplaceGroup(857004161);
                String previewLabel = isPreviewed ? "Hide" : "Render";
                Object onTogglePreview = composer.rememberedValue();
                if (stateOrOptionDirty || onTogglePreview == Composer.Companion.getEmpty()) {
                    Function0 action = () -> {
                        screenState.togglePreviewRoute(routeBase);
                        return Unit.INSTANCE;
                    };
                    composer.updateRememberedValue(action);
                    onTogglePreview = action;
                }
                NebulaUiPrimitives.renderSection(
                        previewLabel,
                        (Function0) onTogglePreview,
                        null,
                        "square-dashed-top-solid",
                        null,
                        false,
                        composer,
                        3072,
                        52
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(857205320);
                composer.endReplaceGroup();
            }
            if (!(option instanceof RouteBase)) {
                composer.startReplaceGroup(857447368);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(857277271);
                boolean optionDirty = (dirty & 14) == 4 || (dirty & 8) != 0 && composer.changedInstance(option);
                Object onEdit = composer.rememberedValue();
                if (optionDirty || onEdit == Composer.Companion.getEmpty()) {
                    Function0 action = () -> {
                        MinecraftAccessor.getInstance().gui.setScreen(null);
                        RouteEditorFeature.INSTANCE.logRouteEditor(option);
                        return Unit.INSTANCE;
                    };
                    composer.updateRememberedValue(action);
                    onEdit = action;
                }
                NebulaUiPrimitives.renderSection("Edit", (Function0) onEdit, null, "grid-edit", null, false, composer, 3078, 52);
                composer.endReplaceGroup();
            }
            Object onClone = composer.rememberedValue();
            if (stateOrOptionDirty || onClone == Composer.Companion.getEmpty()) {
                Function0 action = () -> {
                    screenState.duplicateRoute(option);
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(action);
                onClone = action;
            }
            NebulaUiPrimitives.renderSection("Clone", (Function0) onClone, null, "copy", null, false, composer, 3078, 52);
            SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer, 0);
            NebulaUiPrimitives.renderSectionAlt(
                    "delete",
                    "Delete route",
                    onOpenDelete,
                    null,
                    false,
                    true,
                    false,
                    0.0F,
                    0.0F,
                    composer,
                    196662 | 896 & dirty >> 3,
                    472
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderRouteActionToolbar(
                        option,
                        screenState,
                        onOpenTest,
                        onOpenDelete,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }
}
