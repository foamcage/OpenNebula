package zip.nebula.client.ui.screen.core;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterTransition;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import java.util.ArrayList;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.text.StringsKt;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.feature.routes.editor.RouteEditorFeature;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteBuilderCommand;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.GuiNavigationLocals;
import zip.nebula.client.ui.screen.routes.RoutesCardItemUi;
import zip.nebula.client.ui.screen.routes.RoutesDetailPanelUi;
import zip.nebula.client.ui.screen.routes.RoutesDialogsUi;
import zip.nebula.client.ui.screen.routes.RoutesWaypointBadgesUi;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

final class RoutesBrowserScreenSections {
    private RoutesBrowserScreenSections() {
    }

    private static List<NamedSettingOption> filterRoutes(List<?> routes, String query, String typeFilter) {
        List<NamedSettingOption> filtered = new ArrayList<>();
        for (Object item : routes) {
            NamedSettingOption option = (NamedSettingOption) item;
            boolean matchesQuery = query.isEmpty() || StringsKt.contains(option.getDisplayName(), query, true);
            if (matchesQuery && RoutesBrowserScreen.hasIsland(option, typeFilter)) {
                filtered.add(option);
            }
        }
        return filtered;
    }

    static void renderSection(Composer composer, int changed) {
        composer = composer.startRestartGroup(521175693);
        if (composer.shouldExecute(changed != 0, changed & 1)) {
            RoutesScreenState screenState = RoutesBrowserScreen.rememberUiValue(composer, 0);
            String query = (String) composer.consume(GuiNavigationLocals.getLOCAL_SEARCH_QUERY());
            Object rememberedTypeFilter = composer.rememberedValue();
            if (rememberedTypeFilter == Composer.Companion.getEmpty()) {
                rememberedTypeFilter = ComposeStateUtils.mutableStateOf("all");
                composer.updateRememberedValue(rememberedTypeFilter);
            }
            MutableState typeFilterState = (MutableState) rememberedTypeFilter;
            Object rememberedCreateOpen = composer.rememberedValue();
            if (rememberedCreateOpen == Composer.Companion.getEmpty()) {
                rememberedCreateOpen = ComposeStateUtils.mutableStateOf(false);
                composer.updateRememberedValue(rememberedCreateOpen);
            }
            MutableState createOpenState = (MutableState) rememberedCreateOpen;
            List routes = screenState.getRoutes();
            String typeFilter = RoutesBrowserScreen.resolveTextSecondary(typeFilterState);
            boolean filterDirty = composer.changed(routes)
                    | composer.changed(query)
                    | composer.changed(typeFilter);
            Object rememberedFiltered = composer.rememberedValue();
            if (filterDirty || rememberedFiltered == Composer.Companion.getEmpty()) {
                rememberedFiltered = filterRoutes(routes, query, typeFilter);
                composer.updateRememberedValue(rememberedFiltered);
            }
            List filteredRoutes = (List) rememberedFiltered;
            Modifier rootMod = ComposeGraphics.backgroundDefault(
                    ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                    ThemeColors.INSTANCE.surface(composer, 6),
                    null,
                    2
            );
            MeasurePolicy rootBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, rootBoxPolicy, rootMod);
            if (routes.isEmpty()) {
                composer.startReplaceGroup(1387109549);
                Function0 onReload = (Function0) ComposeStateUtils.remember(
                        composer,
                        composer.changed(screenState),
                        () -> (Function0) (() -> RoutesBrowserScreen.resolveTargetSecondary(screenState))
                );
                Function0 onOpenCreate = (Function0) ComposeStateUtils.remember(
                        composer,
                        () -> (Function0) (() -> RoutesBrowserScreen.resolveUiStatePrimary(createOpenState))
                );
                RoutesBrowserScreen.renderSection(onReload, onOpenCreate, composer, 48);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1387407056);
                renderPopulatedBrowserBody(screenState, typeFilterState, createOpenState, filteredRoutes, composer);
                composer.endReplaceGroup();
            }
            if (RoutesBrowserScreen.isUiStateSecondary(createOpenState)) {
                composer.startReplaceGroup(1391700246);
                Object onCloseCreate = composer.rememberedValue();
                if (onCloseCreate == Composer.Companion.getEmpty()) {
                    Function0 action = () -> RoutesBrowserScreen.resolveUiStateExtended(createOpenState);
                    composer.updateRememberedValue(action);
                    onCloseCreate = action;
                }
                Function2 onCreateConfirm = (Function2) ComposeStateUtils.remember(
                        composer,
                        () -> (Function2) ((mode, name) -> {
                            createOpenState.setValue(false);
                            MinecraftAccessor.getInstance().gui.setScreen(null);
                            RouteEditorFeature.INSTANCE.logRouteEditor(
                                    (RouteBuilderCommand.PrimaryMode) mode,
                                    (String) name
                            );
                            return Unit.INSTANCE;
                        })
                );
                RoutesDialogsUi.renderCreateRouteDialog(
                        screenState,
                        (Function0) onCloseCreate,
                        onCreateConfirm,
                        composer,
                        432
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1392031791);
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope(
                    (Function2) (c, n) -> RoutesBrowserScreen.renderContentAlt(
                            changed,
                            (Composer) c,
                            ((Number) n).intValue()
                    )
            );
        }
    }

    @Composable
    private static void renderPopulatedBrowserBody(
            RoutesScreenState screenState,
            MutableState typeFilterState,
            MutableState createOpenState,
            List filteredRoutes,
            Composer composer
    ) {
        MeasurePolicy splitRowPolicy = RowKt.rowMeasurePolicy(
                Arrangement.INSTANCE.getStart(),
                Alignment.Companion.getTop(),
                composer,
                0
        );
        ComposeLayoutHelpers.beginLayoutNode(
                composer,
                splitRowPolicy,
                ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1)
        );
        RowScope rowScope = RowScopeInstance.INSTANCE;
        Modifier leftPaneMod = ComposeLayout.fillMaxHeight(
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                0.0F,
                1
        );
        MeasurePolicy leftBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
        ComposeLayoutHelpers.beginLayoutNode(composer, leftBoxPolicy, leftPaneMod);
        LazyListState lazyListState = LazyListStateKt.rememberLazyListState(0, 0, composer, 0, 3);
        MeasurePolicy leftColPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(),
                Alignment.Companion.getStart(),
                composer,
                0
        );
        ComposeLayoutHelpers.beginLayoutNode(
                composer,
                leftColPolicy,
                ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1)
        );
        ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
        renderTopFilterToolbar(screenState, typeFilterState, createOpenState, filteredRoutes.size(), composer);
        Modifier listBoxMod = ComposeLayout.fillMaxWidth(
                ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2),
                0.0F,
                1
        );
        MeasurePolicy listBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
        ComposeLayoutHelpers.beginLayoutNode(composer, listBoxPolicy, listBoxMod);
        BoxScope boxScope = BoxScopeInstance.INSTANCE;
        if (filteredRoutes.isEmpty()) {
            composer.startReplaceGroup(293769492);
            NebulaUiPrimitives.renderSectionAlt(
                    "search",
                    "No routes match your filters",
                    "Try another name, or pick a different type.",
                    null,
                    null,
                    composer,
                    438,
                    24
            );
            composer.endReplaceGroup();
        } else {
            composer.startReplaceGroup(294166726);
            PaddingValues contentPadding = ComposeUiReflectBridge.PaddingKt_PaddingValues_YgX7TsA(
                    ComposeUnits.dp(24.0F),
                    ComposeUnits.dp(16.0F)
            );
            boolean listInvalid = composer.changedInstance(filteredRoutes) | composer.changed(screenState);
            Object listBuilderFn = composer.rememberedValue();
            if (listInvalid || listBuilderFn == Composer.Companion.getEmpty()) {
                Function1 cb = scope -> RoutesBrowserScreen.resolveItems(
                        filteredRoutes,
                        screenState,
                        (LazyListScope) scope
                );
                composer.updateRememberedValue(cb);
                listBuilderFn = cb;
            }
            LazyDslKt.LazyColumn(
                    ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                    lazyListState,
                    contentPadding,
                    false,
                    ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                    null,
                    null,
                    false,
                    null,
                    null,
                    (Function1) listBuilderFn,
                    composer,
                    24966,
                    0,
                    1000
            );
            composer.endReplaceGroup();
        }
        ThemedScrollbars.renderVerticalLazyListScrollbar(boxScope, lazyListState, null, null, 0.0F, 0.0F, null, composer, 6, 62);
        composer.endNode();
        composer.endNode();
        composer.endNode();
        boolean hasSelection = screenState.getSelectedRoute() != null;
        Object slideInFn = composer.rememberedValue();
        if (slideInFn == Composer.Companion.getEmpty()) {
            Function1 cb = width -> RoutesBrowserScreen.resolveCountPrimary(KotlinReflectBridge.unboxInt(width));
            composer.updateRememberedValue(cb);
            slideInFn = cb;
        }
        EnterTransition enter = ComposeUiReflectBridge.EnterExitTransitionKt_slideInHorizontally$default(
                null,
                (Function1) slideInFn,
                1,
                null
        ).plus(ComposeInteraction.fadeIn(null, 0.0F, 3));
        Object slideOutFn = composer.rememberedValue();
        if (slideOutFn == Composer.Companion.getEmpty()) {
            Function1 cb = width -> RoutesBrowserScreen.resolveCount(KotlinReflectBridge.unboxInt(width));
            composer.updateRememberedValue(cb);
            slideOutFn = cb;
        }
        AnimatedVisibilityKt.AnimatedVisibility(
                rowScope,
                hasSelection,
                null,
                enter,
                ComposeUiReflectBridge.EnterExitTransitionKt_slideOutHorizontally$default(
                        null,
                        (Function1) slideOutFn,
                        1,
                        null
                ).plus(ComposeInteraction.fadeOut(null, 0.0F, 3)),
                null,
                (Function3) ComposableLambdaKt.rememberComposableLambda(
                        75388915,
                        true,
                        (Function3) (scope, innerComposer, innerChanged) -> RoutesBrowserScreen.renderContentExtra(
                                screenState,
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
    }

    @Composable
    private static void renderTopFilterToolbar(
            RoutesScreenState screenState,
            MutableState typeFilterState,
            MutableState createOpenState,
            int filteredCount,
            Composer composer
    ) {
        String selectedType = RoutesBrowserScreen.resolveTextSecondary(typeFilterState);
        Object onTypeSelect = composer.rememberedValue();
        if (onTypeSelect == Composer.Companion.getEmpty()) {
            Function1 cb = str -> RoutesBrowserScreen.resolveUiStateAlt(typeFilterState, (String) str);
            composer.updateRememberedValue(cb);
            onTypeSelect = cb;
        }
        boolean stateChanged = composer.changed(screenState);
        Object onReload = composer.rememberedValue();
        if (stateChanged || onReload == Composer.Companion.getEmpty()) {
            Function0 action = () -> RoutesBrowserScreen.resolveTargetAlternate(screenState);
            composer.updateRememberedValue(action);
            onReload = action;
        }
        Object onOpenCreate = composer.rememberedValue();
        if (onOpenCreate == Composer.Companion.getEmpty()) {
            Function0 action = () -> RoutesBrowserScreen.resolveUiState(createOpenState);
            composer.updateRememberedValue(action);
            onOpenCreate = action;
        }
        Object onExport = composer.rememberedValue();
        if (onExport == Composer.Companion.getEmpty()) {
            Function0 action = RoutesBrowserScreen::resolveTargetPrimary;
            composer.updateRememberedValue(action);
            onExport = action;
        }
        Object onImport = composer.rememberedValue();
        if (onImport == Composer.Companion.getEmpty()) {
            Function0 action = RoutesBrowserScreen::resolveTarget;
            composer.updateRememberedValue(action);
            onImport = action;
        }
        RoutesBrowserScreen.renderSection(
                filteredCount,
                selectedType,
                (Function1) onTypeSelect,
                (Function0) onReload,
                (Function0) onOpenCreate,
                (Function0) onExport,
                (Function0) onImport,
                composer,
                1794432
        );
    }

    static void renderSection(
            NamedSettingOption option,
            boolean isSelected,
            boolean isPreviewed,
            boolean isRunning,
            Function0 onClick,
            Composer composer,
            int changed
    ) {
        RoutesCardItemUi.renderRouteCard(option, isSelected, isPreviewed, isRunning, onClick, composer, changed);
    }

    static void renderSectionItem(
            NamedSettingOption option,
            RoutesScreenState screenState,
            Function0 onClose,
            Composer composer,
            int changed
    ) {
        RoutesDetailPanelUi.renderRouteDetailPanel(option, screenState, onClose, composer, changed);
    }

    static void renderSectionExtra(RouteBase routeBase, boolean isRunning, int activeNodeIndex, Composer composer, int changed) {
        RoutesDetailPanelUi.renderSubRouteAccordion(routeBase, isRunning, activeNodeIndex, composer, changed);
    }

    static void renderSectionExtra(
            NamedSettingOption option,
            RoutesScreenState screenState,
            Function0 onOpenTest,
            Function0 onOpenDelete,
            Composer composer,
            int changed
    ) {
        RoutesDetailPanelUi.renderRouteActionToolbar(option, screenState, onOpenTest, onOpenDelete, composer, changed);
    }

    static Unit renderLoop(
            boolean showWarp,
            MutableState s1,
            MutableState s2,
            MutableState s3,
            MutableState s4,
            MutableState s5,
            MutableState s6,
            ColumnScope columnScope,
            Composer composer,
            int changed
    ) {
        return RoutesDialogsUi.composeTestToggleList(showWarp, s1, s2, s3, s4, s5, s6, columnScope, composer, changed);
    }

    static void renderSectionHelper(
            NamedSettingOption option,
            Function0 onCancel,
            Function1 onConfirm,
            Composer composer,
            int changed
    ) {
        RoutesDialogsUi.renderTestRouteDialog(option, onCancel, onConfirm, composer, changed);
    }

    static void renderSectionAlt(RouteWaypoint waypoint, boolean includeCooldown, Composer composer, int changed, int defaultFlags) {
        RoutesWaypointBadgesUi.renderWaypointBadges(waypoint, includeCooldown, composer, changed, defaultFlags);
    }

    static void renderSectionImpl(String label, boolean checked, Function1 onCheckedChange, Composer composer, int changed) {
        RoutesDialogsUi.renderTestToggleRow(label, checked, onCheckedChange, composer, changed);
    }

    static void renderSectionValue(String title, Function2 trailingSlot, Composer composer, int changed, int defaultFlags) {
        RoutesWaypointBadgesUi.renderSectionHeaderRow(title, trailingSlot, composer, changed, defaultFlags);
    }
}
