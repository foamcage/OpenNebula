package zip.nebula.client.ui.screen.routes;

import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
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
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.engine.MultiRoute;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;

public final class RoutesTestDialogUi {
    private RoutesTestDialogUi() {
    }

    private static boolean readBool(State state) {
        return Boolean.TRUE.equals(state.getValue());
    }

    private static boolean supportsWarpOption(NamedSettingOption option) {
        if (option instanceof WarpRoute || option instanceof IslandRoute) {
            return true;
        }
        if (option instanceof MultiRoute multiRoute) {
            for (Object item : multiRoute.getRoutes()) {
                RouteBase sub = (RouteBase) item;
                if (sub instanceof WarpRoute || sub instanceof IslandRoute) {
                    return true;
                }
            }
        }
        return false;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderDeleteRouteDialog(
            String routeDisplayName,
            Function0 onCancel,
            Function0 onConfirmDelete,
            Composer composer,
            int changed
    ) {
        composer = composer.startRestartGroup(1478542379);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(routeDisplayName) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changedInstance(onCancel) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changedInstance(onConfirmDelete) ? 256 : 128;
        }
        if (composer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            NebulaUiPrimitives.renderSection(
                    "Delete route?",
                    onCancel,
                    null,
                    null,
                    ComposeUnits.dp(380.0F),
                    false,
                    ComposableLambdaKt.rememberComposableLambda(
                            964224073,
                            true,
                            (Function3) (rowScope, innerComposer, innerChanged) -> composeDeleteActions(
                                    onCancel,
                                    onConfirmDelete,
                                    (RowScope) rowScope,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    ComposableLambdaKt.rememberComposableLambda(
                            -205070016,
                            true,
                            (Function3) (columnScope, innerComposer, innerChanged) -> composeDeleteBody(
                                    routeDisplayName,
                                    (ColumnScope) columnScope,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    14180358 | 112 & dirty,
                    44
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderDeleteRouteDialog(
                        routeDisplayName,
                        onCancel,
                        onConfirmDelete,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit composeDeleteActions(
            Function0 onCancel,
            Function0 onConfirmDelete,
            RowScope rowScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            NebulaUiPrimitives.renderSection(
                    "Cancel",
                    onCancel,
                    null,
                    null,
                    ButtonStyleVariant.Ghost,
                    false,
                    composer,
                    24582,
                    44
            );
            NebulaUiPrimitives.renderSection(
                    "Delete",
                    onConfirmDelete,
                    null,
                    "delete",
                    ButtonStyleVariant.Danger,
                    false,
                    composer,
                    27654,
                    36
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit composeDeleteBody(
            String routeName,
            ColumnScope columnScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "This will permanently delete '" + routeName + "' and cannot be undone.",
                    null,
                    ThemeColors.INSTANCE.onSurface(composer, 6),
                    null,
                    TextUnitKt.getSp(13),
                    null,
                    null,
                    null,
                    0L,
                    null,
                    null,
                    TextUnitKt.getSp(18),
                    0,
                    false,
                    0,
                    0,
                    null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
                    composer,
                    24576,
                    48,
                    129002
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderTestRouteDialog(
            NamedSettingOption option,
            Function0 onCancel,
            Function1 onConfirmTest,
            Composer composer,
            int changed
    ) {
        composer = composer.startRestartGroup(96486244);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | RoutesWaypointBadgesUi.dirtyObjectBit(composer, option, changed, 8, 4, 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changedInstance(onCancel) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changedInstance(onConfirmTest) ? 256 : 128;
        }
        if (composer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            MutableState loopState = (MutableState) ComposeStateUtils.remember(
                    composer,
                    () -> ComposeStateUtils.mutableStateOf(false)
            );
            MutableState oneWaypointState = (MutableState) ComposeStateUtils.remember(
                    composer,
                    () -> ComposeStateUtils.mutableStateOf(false)
            );
            MutableState detectIndexState = (MutableState) ComposeStateUtils.remember(
                    composer,
                    () -> ComposeStateUtils.mutableStateOf(true)
            );
            MutableState tryAnyVisibleState = (MutableState) ComposeStateUtils.remember(
                    composer,
                    () -> ComposeStateUtils.mutableStateOf(false)
            );
            MutableState tryLastPointState = (MutableState) ComposeStateUtils.remember(
                    composer,
                    () -> ComposeStateUtils.mutableStateOf(false)
            );
            MutableState shouldWarpState = (MutableState) ComposeStateUtils.remember(
                    composer,
                    () -> ComposeStateUtils.mutableStateOf(false)
            );
            boolean showWarpToggle = supportsWarpOption(option);
            String shortName = KotlinStringUtils.substringAfterLast(option.getDisplayName(), "/");
            NebulaUiPrimitives.renderSection(
                    "Test Route",
                    onCancel,
                    null,
                    shortName,
                    ComposeUnits.dp(400.0F),
                    false,
                    ComposableLambdaKt.rememberComposableLambda(
                            -242166782,
                            true,
                            (Function3) (rowScope, innerComposer, innerChanged) -> composeTestActions(
                                    onCancel,
                                    onConfirmTest,
                                    loopState,
                                    oneWaypointState,
                                    detectIndexState,
                                    tryAnyVisibleState,
                                    tryLastPointState,
                                    shouldWarpState,
                                    (RowScope) rowScope,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    ComposableLambdaKt.rememberComposableLambda(
                            1347645241,
                            true,
                            (Function3) (columnScope, innerComposer, innerChanged) -> composeTestBodyCard(
                                    showWarpToggle,
                                    loopState,
                                    oneWaypointState,
                                    detectIndexState,
                                    tryAnyVisibleState,
                                    tryLastPointState,
                                    shouldWarpState,
                                    (ColumnScope) columnScope,
                                    (Composer) innerComposer,
                                    ((Number) innerChanged).intValue()
                            ),
                            composer,
                            54
                    ),
                    composer,
                    14180358 | 112 & dirty,
                    36
            );
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderTestRouteDialog(
                        option,
                        onCancel,
                        onConfirmTest,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit composeTestActions(
            Function0 onCancel,
            Function1 onConfirmTest,
            MutableState loopState,
            MutableState oneWaypointState,
            MutableState detectIndexState,
            MutableState tryAnyVisibleState,
            MutableState tryLastPointState,
            MutableState shouldWarpState,
            RowScope rowScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            NebulaUiPrimitives.renderSection(
                    "Cancel",
                    onCancel,
                    null,
                    null,
                    ButtonStyleVariant.Ghost,
                    false,
                    composer,
                    24582,
                    44
            );
            Function0 onTest = (Function0) ComposeStateUtils.remember(
                    composer,
                    composer.changed(onConfirmTest),
                    () -> (Function0) (() -> {
                        onConfirmTest.invoke(new RouteExecutor.RouteExecutorSettings(
                                readBool(loopState),
                                readBool(oneWaypointState),
                                readBool(detectIndexState),
                                readBool(tryAnyVisibleState),
                                readBool(tryLastPointState),
                                readBool(shouldWarpState)
                        ));
                        return Unit.INSTANCE;
                    })
            );
            NebulaUiPrimitives.renderSection(
                    "Test",
                    onTest,
                    null,
                    "power",
                    ButtonStyleVariant.Primary,
                    false,
                    composer,
                    27654,
                    36
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit composeTestBodyCard(
            boolean showWarpToggle,
            MutableState loopState,
            MutableState oneWaypointState,
            MutableState detectIndexState,
            MutableState tryAnyVisibleState,
            MutableState tryLastPointState,
            MutableState shouldWarpState,
            ColumnScope columnScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            NebulaUiPrimitives.renderSectionExtra(
                    null,
                    ComposableLambdaKt.rememberComposableLambda(
                            -2068903694,
                            true,
                            (Function3) (innerScope, innerComposer, innerChanged) -> composeTestToggleList(
                                    showWarpToggle,
                                    loopState,
                                    oneWaypointState,
                                    detectIndexState,
                                    tryAnyVisibleState,
                                    tryLastPointState,
                                    shouldWarpState,
                                    (ColumnScope) innerScope,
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
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeTestToggleList(
            boolean showWarpToggle,
            MutableState loopState,
            MutableState oneWaypointState,
            MutableState detectIndexState,
            MutableState tryAnyVisibleState,
            MutableState tryLastPointState,
            MutableState shouldWarpState,
            ColumnScope columnScope,
            Composer composer,
            int changed
    ) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            renderBoundToggleRow("Loop", loopState, composer);
            NebulaUiPrimitives.renderSectionAlt(ComposeUnits.dp(16.0F), ComposeUnits.dp(16.0F), composer, 54, 0);
            renderBoundToggleRow("One Waypoint", oneWaypointState, composer);
            NebulaUiPrimitives.renderSectionAlt(ComposeUnits.dp(16.0F), ComposeUnits.dp(16.0F), composer, 54, 0);
            renderBoundToggleRow("Detect Index", detectIndexState, composer);
            NebulaUiPrimitives.renderSectionAlt(ComposeUnits.dp(16.0F), ComposeUnits.dp(16.0F), composer, 54, 0);
            renderBoundToggleRow("Try Any Visible", tryAnyVisibleState, composer);
            NebulaUiPrimitives.renderSectionAlt(ComposeUnits.dp(16.0F), ComposeUnits.dp(16.0F), composer, 54, 0);
            renderBoundToggleRow("Try To Last Point", tryLastPointState, composer);
            if (showWarpToggle) {
                composer.startReplaceGroup(-1928618634);
                NebulaUiPrimitives.renderSectionAlt(ComposeUnits.dp(16.0F), ComposeUnits.dp(16.0F), composer, 54, 0);
                renderBoundToggleRow("Should Warp", shouldWarpState, composer);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1928470640);
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderBoundToggleRow(String label, MutableState boolState, Composer composer) {
        Object onToggle = composer.rememberedValue();
        if (onToggle == Composer.Companion.getEmpty()) {
            Function1 cb = val -> {
                boolState.setValue((Boolean) val);
                return Unit.INSTANCE;
            };
            composer.updateRememberedValue(cb);
            onToggle = cb;
        }
        renderTestToggleRow(label, readBool(boolState), (Function1) onToggle, composer, 390);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderTestToggleRow(
            String label,
            boolean checked,
            Function1 onCheckedChange,
            Composer composer,
            int changed
    ) {
        composer = composer.startRestartGroup(1230261875);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(label) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changed(checked) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changedInstance(onCheckedChange) ? 256 : 128;
        }
        if (composer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            Object rememberedSource = composer.rememberedValue();
            if (rememberedSource == Composer.Companion.getEmpty()) {
                rememberedSource = InteractionSourceKt.MutableInteractionSource();
                composer.updateRememberedValue(rememberedSource);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) rememberedSource;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer, 6);
            long bgTarget;
            if (readBool(hoveredState)) {
                composer.startReplaceGroup(1165665606);
                bgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.04F);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1165666590);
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
            boolean clickInvalid = (dirty & 896) == 256 | (dirty & 112) == 32;
            Object onClick = composer.rememberedValue();
            if (clickInvalid || onClick == Composer.Companion.getEmpty()) {
                Function0 action = () -> {
                    onCheckedChange.invoke(!checked);
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(action);
                onClick = action;
            }
            Modifier rowMod = ComposeLayout.paddingHVDefault(
                    ComposeInteraction.pointerHoverIcon(
                            ComposeInteraction.clickable(
                                    ComposeGraphics.backgroundDefault(
                                            ComposeLayout.height(
                                                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                                                    ComposeUnits.dp(44.0F)
                                            ),
                                            ComposeGraphics.colorUnbox((Color) animatedBg.getValue()),
                                            null,
                                            2
                                    ),
                                    interactionSource,
                                    null,
                                    false,
                                    null,
                                    null,
                                    (Function0) onClick,
                                    28
                            ),
                            PointerIcon.Companion.getHand(),
                            false,
                            2
                    ),
                    ComposeUnits.dp(16.0F),
                    0.0F,
                    2
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    Arrangement.INSTANCE.getSpaceBetween(),
                    Alignment.Companion.getCenterVertically(),
                    composer,
                    54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, rowMod);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    label,
                    null,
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
                    0,
                    false,
                    0,
                    0,
                    null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
                    composer,
                    24576 | 14 & dirty,
                    0,
                    131050
            );
            NebulaUiPrimitives.renderSection(checked, onCheckedChange, null, false, composer, 14 & dirty >> 3 | 112 & dirty >> 3, 12);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderTestToggleRow(
                        label,
                        checked,
                        onCheckedChange,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }
}
