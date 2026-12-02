package zip.nebula.client.ui.screen.routes;

import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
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
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.feature.routes.engine.ForagingRoute;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.engine.MiningRoute;
import zip.nebula.client.feature.routes.engine.MultiRoute;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.screen.core.RoutesBrowserScreen;
import zip.nebula.client.ui.screen.core.RoutesScreenState;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;

public final class RoutesDetailPanelUi {
    private RoutesDetailPanelUi() {
    }

    private static boolean isTrue(State state) {
        return Boolean.TRUE.equals(state.getValue());
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderRouteDetailPanel(
            NamedSettingOption option,
            RoutesScreenState screenState,
            Function0 onClose,
            Composer composer,
            int changed
    ) {
        composer = composer.startRestartGroup(1194653907);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | RoutesWaypointBadgesUi.dirtyObjectBit(composer, option, changed, 8, 4, 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changed(screenState) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changedInstance(onClose) ? 256 : 128;
        }
        if (composer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            MutableState testOpenState = (MutableState) ComposeStateUtils.remember(
                    composer,
                    () -> ComposeStateUtils.mutableStateOf(false)
            );
            MutableState deleteOpenState = (MutableState) ComposeStateUtils.remember(
                    composer,
                    () -> ComposeStateUtils.mutableStateOf(false)
            );
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer, 0, 1);
            Modifier panelMod = ComposeGraphics.backgroundDefault(
                    ComposeLayout.fillMaxHeight(
                            ComposeLayout.width(Modifier.Companion, RoutesBrowserScreen.FACTOR),
                            0.0F,
                            1
                    ),
                    ThemeColors.INSTANCE.background(composer, 6),
                    null,
                    2
            );
            MeasurePolicy outerBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, outerBoxPolicy, panelMod);
            MeasurePolicy mainColPolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(),
                    Alignment.Companion.getStart(),
                    composer,
                    0
            );
            ComposeLayoutHelpers.beginLayoutNode(
                    composer,
                    mainColPolicy,
                    ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1)
            );
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            RoutesBrowserScreen.bridgeRenderDetailHeader(
                    KotlinStringUtils.substringAfterLast(option.getDisplayName(), "/"),
                    RoutesBrowserScreen.resolveRouteTypeLabel(option),
                    RoutesBrowserScreen.resolveRouteAccentColor(option),
                    onClose,
                    composer,
                    7168 & dirty << 3
            );
            NebulaUiPrimitives.renderSection(null, composer, 0, 1);
            Object onOpenTest = composer.rememberedValue();
            if (onOpenTest == Composer.Companion.getEmpty()) {
                Function0 action = () -> {
                    testOpenState.setValue(true);
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(action);
                onOpenTest = action;
            }
            Object onOpenDelete = composer.rememberedValue();
            if (onOpenDelete == Composer.Companion.getEmpty()) {
                Function0 action = () -> {
                    deleteOpenState.setValue(true);
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(action);
                onOpenDelete = action;
            }
            RoutesSubRouteUi.renderRouteActionToolbar(
                    option,
                    screenState,
                    (Function0) onOpenTest,
                    (Function0) onOpenDelete,
                    composer,
                    3456 | 14 & dirty | 112 & dirty
            );
            NebulaUiPrimitives.renderSection(null, composer, 0, 1);
            Modifier scrollBoxMod = ComposeLayout.fillMaxWidth(
                    ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2),
                    0.0F,
                    1
            );
            MeasurePolicy scrollBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, scrollBoxPolicy, scrollBoxMod);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            Modifier scrollColMod = ComposeLayout.paddingAll(
                    ComposeLayout.verticalScroll(
                            ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                            scrollState,
                            false,
                            null,
                            false,
                            14
                    ),
                    ComposeUnits.dp(20.0F)
            );
            MeasurePolicy scrollColPolicy = ColumnKt.columnMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(20.0F)),
                    Alignment.Companion.getStart(),
                    composer,
                    6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, scrollColPolicy, scrollColMod);
            renderRouteMetadataByType(option, screenState, dirty, composer);
            if (!(option instanceof RouteBase routeBase)) {
                composer.startReplaceGroup(2042259751);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(2041940699);
                boolean isRunning = screenState.isExecuting()
                        && Objects.equals(screenState.getRunningRoute(), option);
                RoutesBrowserScreen.bridgeRenderWaypointsList(
                        routeBase.getWaypoints(),
                        isRunning,
                        screenState.getActiveNodeIndex(),
                        composer,
                        0
                );
                composer.endReplaceGroup();
            }
            composer.endNode();
            ThemedScrollbars.renderVerticalScrollStateBar(boxScope, scrollState, null, null, 0.0F, 0.0F, composer, 6, 30);
            composer.endNode();
            composer.endNode();
            renderDetailDialogsIfOpen(option, screenState, testOpenState, deleteOpenState, dirty, composer);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderRouteDetailPanel(
                        option,
                        screenState,
                        onClose,
                        (Composer) c,
                        RecomposeScopeImplKt.updateChangedFlags(changed | 1)
                );
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderRouteMetadataByType(
            NamedSettingOption option,
            RoutesScreenState screenState,
            int dirty,
            Composer composer
    ) {
        switch ((Object) option) {
            case WarpRoute warpRoute -> {
                composer.startReplaceGroup(2040261584);
                List builder = CollectionsKt.createListBuilder();
                builder.add(TuplesKt.to("Warp Command", warpRoute.getWarpCommand()));
                SkyBlockProfileTracker.Stage island = warpRoute.getIsland();
                if (island != null) {
                    builder.add(TuplesKt.to("Island", island.name()));
                }
                renderKeyValueCard(CollectionsKt.build(builder), composer, 0);
                composer.endReplaceGroup();
            }
            case IslandRoute islandRoute -> {
                composer.startReplaceGroup(2040637366);
                renderKeyValueCard(
                        CollectionsKt.listOf(TuplesKt.to("Island", islandRoute.getIsland().name())),
                        composer,
                        0
                );
                composer.endReplaceGroup();
            }
            case MiningRoute miningRoute -> {
                composer.startReplaceGroup(2040798225);
                List builder = CollectionsKt.createListBuilder();
                if (miningRoute.getWarpCommand() != null) {
                    builder.add(TuplesKt.to("Warp Command", miningRoute.getWarpCommand()));
                }
                int anchorCount = 0;
                for (Object listObj : miningRoute.getWaypointAnchors().values()) {
                    anchorCount += ((List) listObj).size();
                }
                builder.add(TuplesKt.to("Anchor Blocks", String.valueOf(anchorCount)));
                renderKeyValueCard(CollectionsKt.build(builder), composer, 0);
                composer.endReplaceGroup();
            }
            case ForagingRoute foragingRoute -> {
                composer.startReplaceGroup(2041149610);
                List builder = CollectionsKt.createListBuilder();
                if (foragingRoute.getWarpCommand() != null) {
                    builder.add(TuplesKt.to("Warp Command", foragingRoute.getWarpCommand()));
                }
                builder.add(TuplesKt.to("Tree Centers", String.valueOf(foragingRoute.getTreeCenters().size())));
                renderKeyValueCard(CollectionsKt.build(builder), composer, 0);
                composer.endReplaceGroup();
            }
            case MultiRoute multiRoute -> {
                composer.startReplaceGroup(2041474645);
                RoutesSubRouteUi.renderMultiRouteSubRoutes(
                        multiRoute,
                        screenState.getRunningRoute(),
                        screenState.getActiveNodeIndex(),
                        composer,
                        MultiRoute.COMPOSE_STABILITY | 14 & dirty | RouteBase.count << 3
                );
                composer.endReplaceGroup();
            }
            case null, default -> {
                composer.startReplaceGroup(2041801509);
                composer.endReplaceGroup();
            }
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static void renderDetailDialogsIfOpen(
            NamedSettingOption option,
            RoutesScreenState screenState,
            MutableState testOpenState,
            MutableState deleteOpenState,
            int dirty,
            Composer composer
    ) {
        boolean stateOrOptionDirty = (dirty & 112) == 32
                | ((dirty & 14) == 4 || (dirty & 8) != 0 && composer.changedInstance(option));
        if (isTrue(testOpenState)) {
            composer.startReplaceGroup(822205196);
            Object onCancelTest = composer.rememberedValue();
            if (onCancelTest == Composer.Companion.getEmpty()) {
                Function0 action = () -> {
                    testOpenState.setValue(false);
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(action);
                onCancelTest = action;
            }
            Object onStartTest = ComposeStateUtils.remember(
                    composer,
                    stateOrOptionDirty,
                    () -> (Function1) (settings -> {
                        screenState.startRoute(option, (RouteExecutor.RouteExecutorSettings) settings);
                        testOpenState.setValue(false);
                        return Unit.INSTANCE;
                    })
            );
            RoutesDialogsUi.renderTestRouteDialog(
                    option,
                    (Function0) onCancelTest,
                    (Function1) onStartTest,
                    composer,
                    48 | 14 & dirty
            );
            composer.endReplaceGroup();
        } else {
            composer.startReplaceGroup(822490613);
            composer.endReplaceGroup();
        }
        if (isTrue(deleteOpenState)) {
            composer.startReplaceGroup(822532215);
            String shortName = KotlinStringUtils.substringAfterLast(option.getDisplayName(), "/");
            Object onCancelDelete = composer.rememberedValue();
            if (onCancelDelete == Composer.Companion.getEmpty()) {
                Function0 action = () -> {
                    deleteOpenState.setValue(false);
                    return Unit.INSTANCE;
                };
                composer.updateRememberedValue(action);
                onCancelDelete = action;
            }
            Object onConfirmDelete = ComposeStateUtils.remember(
                    composer,
                    stateOrOptionDirty,
                    () -> (Function0) (() -> {
                        screenState.deleteRoute(option);
                        deleteOpenState.setValue(false);
                        return Unit.INSTANCE;
                    })
            );
            RoutesDialogsUi.renderDeleteRouteDialog(
                    shortName,
                    (Function0) onCancelDelete,
                    (Function0) onConfirmDelete,
                    composer,
                    48
            );
            composer.endReplaceGroup();
        } else {
            composer.startReplaceGroup(822837813);
            composer.endReplaceGroup();
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderKeyValueCard(List pairs, Composer composer, int changed) {
        composer = composer.startRestartGroup(1879113539);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | RoutesWaypointBadgesUi.dirtyObjectBit(composer, pairs, changed, 8, 4, 2);
        }
        if (composer.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            NebulaUiPrimitives.renderSectionExtra(
                    null,
                    ComposableLambdaKt.rememberComposableLambda(
                            549974762,
                            true,
                            (Function3) (columnScope, innerComposer, innerChanged) -> composeKeyValueRows(
                                    pairs,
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
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope((Function2) (c, n) -> {
                renderKeyValueCard(pairs, (Composer) c, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
                return Unit.INSTANCE;
            });
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit composeKeyValueRows(List pairs, ColumnScope columnScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            int rowIdx = 0;
            for (Object item : pairs) {
                int currentIdx = rowIdx++;
                if (currentIdx < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                Pair pair = (Pair) item;
                String key = (String) pair.component1();
                String value = (String) pair.component2();
                if (currentIdx > 0) {
                    composer.startReplaceGroup(587229950);
                    NebulaUiPrimitives.renderSectionAlt(ComposeUnits.dp(16.0F), ComposeUnits.dp(16.0F), composer, 54, 0);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(1024306357);
                    composer.endReplaceGroup();
                }
                RoutesBrowserScreen.bridgeRenderKeyValueRow(
                        key,
                        ComposableLambdaKt.rememberComposableLambda(
                                831344269,
                                true,
                                (Function2) (innerComposer, innerChanged) -> composeMonoValueText(
                                        value,
                                        (Composer) innerComposer,
                                        ((Number) innerChanged).intValue()
                                ),
                                composer,
                                54
                        ),
                        composer,
                        48
                );
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static Unit composeMonoValueText(String value, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    value,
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
                    NebulaTypography.INSTANCE.getMONO_STYLE(),
                    composer,
                    24576,
                    0,
                    131050
            );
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
        RoutesSubRouteUi.renderSubRouteAccordion(subRoute, isRunning, activeNodeIndex, composer, changed);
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
        RoutesSubRouteUi.renderRouteActionToolbar(option, screenState, onOpenTest, onOpenDelete, composer, changed);
    }
}
