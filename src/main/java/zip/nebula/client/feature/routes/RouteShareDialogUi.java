package zip.nebula.client.feature.routes;

import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.sharing.SharingEntry;
import zip.nebula.client.feature.routes.RouteSharingCodec.RouteShareSummary;
import zip.nebula.client.feature.routes.editor.RouteSharingComposables;
import zip.nebula.client.feature.routes.engine.MultiRoute;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.screen.settings.ConfigShareDialog;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class RouteShareDialogUi {

    private RouteShareDialogUi() {
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderExportSection(Function0 onClose, Composer composer, int idx) {
        Composer composer2 = composer.startRestartGroup(-239319880);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer2.changedInstance(onClose) ? 4 : 2);
        }
        if (!composer2.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            composer2.skipToGroupEnd();
        } else {
            Object rememberedEntries = composer2.rememberedValue();
            if (rememberedEntries == Composer.Companion.getEmpty()) {
                List<SharingEntry> builtEntries = buildExportSharingEntries();
                composer2.updateRememberedValue(builtEntries);
                rememberedEntries = builtEntries;
            }
            List<SharingEntry> entries = (List<SharingEntry>) rememberedEntries;

            Object rememberedHasMulti = composer2.rememberedValue();
            if (rememberedHasMulti == Composer.Companion.getEmpty()) {
                Boolean hasMulti = hasAnyMultiRoute(entries);
                composer2.updateRememberedValue(hasMulti);
                rememberedHasMulti = hasMulti;
            }
            boolean hasMultiRoutes = (Boolean) rememberedHasMulti;

            Object rememberedSelection = composer2.rememberedValue();
            if (rememberedSelection == Composer.Companion.getEmpty()) {
                SnapshotStateMap selectionMap = buildInitialSelectionMap(entries);
                composer2.updateRememberedValue(selectionMap);
                rememberedSelection = selectionMap;
            }
            SnapshotStateMap selectionState = (SnapshotStateMap) rememberedSelection;

            State selectedCountState = (State) ComposeStateUtils.remember(
                composer2,
                () -> SnapshotStateKt.derivedStateOf((Function0) () -> countSelectedEntries(selectionState))
            );

            Object rememberedWaypointState = composer2.rememberedValue();
            if (rememberedWaypointState == Composer.Companion.getEmpty()) {
                State waypointState = SnapshotStateKt.derivedStateOf(
                    (Function0) () -> countSelectedWaypoints(entries, selectionState)
                );
                composer2.updateRememberedValue(waypointState);
                rememberedWaypointState = waypointState;
            }
            State waypointCountState = (State) rememberedWaypointState;

            String summaryText = buildSelectionSummaryText(entries.size(), selectedCountState, waypointCountState);
            boolean canConfirm = ((Number) selectedCountState.getValue()).intValue() > 0;
            Function1 groupSelector;
            if (hasMultiRoutes) {
                composer2.startReplaceGroup(69135216);
                groupSelector = (Function1) ComposeStateUtils.remember(
                    composer2,
                    () -> (Function1) entry -> resolveMultiRouteGroupLabel((SharingEntry) entry)
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(69197029);
                composer2.endReplaceGroup();
                groupSelector = null;
            }

            boolean entriesChanged = composer2.changedInstance(entries);
            Object rememberedConfirm = composer2.rememberedValue();
            if (entriesChanged || rememberedConfirm == Composer.Companion.getEmpty()) {
                Function0 onConfirm = () -> exportSelectedRoutes(entries, selectionState);
                composer2.updateRememberedValue(onConfirm);
                rememberedConfirm = onConfirm;
            }

            ConfigShareDialog.renderPanel(
                "Export Routes",
                "Choose which routes to include. They're copied to your clipboard as a share string.",
                entries,
                selectionState,
                summaryText,
                "Export to Clipboard",
                canConfirm,
                "No routes found",
                (Function0) rememberedConfirm,
                onClose,
                false,
                null,
                false,
                "upload",
                "clipboard-copy",
                null,
                "milestone",
                "Create a route in the Routes screen to share it.",
                groupSelector,
                null,
                null,
                RouteSharingComposables.INSTANCE.getComposableLambda(),
                composer2,
                12782646 | (1879048192 & (dirty << 27)),
                14183424,
                48,
                1612800
            );
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (recomposer, changed) -> {
                    renderExportSection(onClose, (Composer) recomposer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
                    return Unit.INSTANCE;
                }
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderImportSection(List list, Function0 onClose, Composer composer, int idx) {
        Composer composer2 = composer.startRestartGroup(-190655299);
        int dirty = computeImportDirtyFlags(composer2, list, onClose, idx);
        if (composer2.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            Object rememberedExistingNames = composer2.rememberedValue();
            if (rememberedExistingNames == Composer.Companion.getEmpty()) {
                Set<String> existingNames = collectExistingRouteNames();
                composer2.updateRememberedValue(existingNames);
                rememberedExistingNames = existingNames;
            }
            Set<String> existingRouteNames = (Set<String>) rememberedExistingNames;

            boolean listChanged = (dirty & 14) == 4 || ((dirty & 8) != 0 && composer2.changed(list));
            Object rememberedEntries = composer2.rememberedValue();
            if (listChanged || rememberedEntries == Composer.Companion.getEmpty()) {
                List<SharingEntry> builtEntries = buildImportSharingEntries(list, existingRouteNames);
                composer2.updateRememberedValue(builtEntries);
                rememberedEntries = builtEntries;
            }
            List<SharingEntry> entries = (List<SharingEntry>) rememberedEntries;

            Object rememberedSelection = composer2.rememberedValue();
            if (rememberedSelection == Composer.Companion.getEmpty()) {
                SnapshotStateMap selectionMap = buildInitialSelectionMap(entries);
                composer2.updateRememberedValue(selectionMap);
                rememberedSelection = selectionMap;
            }
            SnapshotStateMap selectionState = (SnapshotStateMap) rememberedSelection;

            State selectedCountState = (State) ComposeStateUtils.remember(
                composer2,
                () -> SnapshotStateKt.derivedStateOf((Function0) () -> countSelectedEntries(selectionState))
            );
            State waypointCountState = (State) ComposeStateUtils.remember(
                composer2,
                () -> SnapshotStateKt.derivedStateOf((Function0) () -> countSelectedWaypoints(entries, selectionState))
            );

            Object rememberedOverwriteCount = composer2.rememberedValue();
            if (rememberedOverwriteCount == Composer.Companion.getEmpty()) {
                Integer count = countReplacingEntries(entries);
                composer2.updateRememberedValue(count);
                rememberedOverwriteCount = count;
            }
            int overwriteCount = ((Number) rememberedOverwriteCount).intValue();

            String summaryText = buildSelectionSummaryText(entries.size(), selectedCountState, waypointCountState);
            boolean canConfirm = ((Number) selectedCountState.getValue()).intValue() > 0;
            String warningText = buildOverwriteWarning(overwriteCount);
            Function1 groupSelector;
            if (overwriteCount > 0) {
                composer2.startReplaceGroup(-1863250547);
                groupSelector = (Function1) ComposeStateUtils.remember(
                    composer2,
                    () -> (Function1) entry -> resolveReplaceGroupLabel((SharingEntry) entry)
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1863159904);
                composer2.endReplaceGroup();
                groupSelector = null;
            }

            boolean entriesChanged = composer2.changedInstance(entries);
            Object rememberedConfirm = composer2.rememberedValue();
            if (entriesChanged || rememberedConfirm == Composer.Companion.getEmpty()) {
                Function0 onConfirm = () -> importSelectedRoutes(entries, selectionState);
                composer2.updateRememberedValue(onConfirm);
                rememberedConfirm = onConfirm;
            }

            ConfigShareDialog.renderPanel(
                "Import Routes",
                "Choose which routes to add from the share string in your clipboard.",
                entries,
                selectionState,
                summaryText,
                "Import Routes",
                canConfirm,
                "No routes found",
                (Function0) rememberedConfirm,
                onClose,
                false,
                null,
                false,
                "download",
                "download",
                warningText,
                "milestone",
                null,
                groupSelector,
                null,
                null,
                RouteSharingComposables.INSTANCE.getPrimaryComposableLambda(),
                composer2,
                12782646 | (1879048192 & (dirty << 24)),
                1600512,
                48,
                1711104
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (recomposer, changed) -> {
                    renderImportSection(list, onClose, (Composer) recomposer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
                    return Unit.INSTANCE;
                }
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderRouteRow(RowScope rowScope, SharingEntry sharingEntry, Composer composer, int idx) {
        Composer composer2 = composer.startRestartGroup(399695096);
        int dirty = computeRouteRowDirtyFlags(composer2, rowScope, sharingEntry, idx);
        if (composer2.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            Modifier columnModifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            Vertical columnArrangement = ComposeLayout.spacedBy(ComposeUnits.dp(2.0F));
            MeasurePolicy columnPolicy = ColumnKt.columnMeasurePolicy(
                columnArrangement,
                Alignment.Companion.getStart(),
                composer2,
                6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, columnPolicy, columnModifier);

            Horizontal rowArrangement = ComposeLayout.spacedBy(ComposeUnits.dp(8.0F));
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                rowArrangement,
                Alignment.Companion.getCenterVertically(),
                composer2,
                54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, Modifier.Companion);

            RouteShareSummary summary = (RouteShareSummary) sharingEntry.getData();
            String title = summary.getMultiRoute() != null
                ? summary.getRoute().getDisplayName()
                : sharingEntry.getKey();
            TextStyle titleStyle = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long titleColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
            Modifier titleModifier = RowScopeInstance.INSTANCE.weight(Modifier.Companion, 1.0F, false);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                title,
                titleModifier,
                titleColor,
                null,
                TextUnitKt.getSp(13),
                null,
                null,
                null,
                0L,
                null,
                null,
                TextUnitKt.getSp(17),
                ComposeGraphics.textOverflowEllipsis(),
                false,
                1,
                0,
                null,
                titleStyle,
                composer2,
                24576,
                25008,
                108520
            );

            if (summary.isReplacesExisting()) {
                composer2.startReplaceGroup(1044049580);
                NebulaUiPrimitives.renderSection("Overwrites", ConfigShareDialog.getTimestamp(), null, composer2, 6, 4);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1994157180);
                composer2.endReplaceGroup();
            }
            composer2.endNode();

            String waypointSubtitle = RouteSharingCodec.valueWithDefaults(
                summary.getWaypointCount(),
                "waypoint",
                null,
                4,
                null
            );
            long subtitleColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                waypointSubtitle,
                null,
                subtitleColor,
                null,
                TextUnitKt.getSp(12),
                null,
                null,
                null,
                0L,
                null,
                null,
                TextUnitKt.getSp(15),
                0,
                false,
                1,
                0,
                null,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer2,
                24576,
                24624,
                112618
            );
            composer2.endNode();

            NebulaUiPrimitives.renderSection(
                summary.getTypeName(),
                ThemeColors.INSTANCE.onSurface(composer2, 6),
                null,
                composer2,
                0,
                4
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (recomposer, changed) -> {
                    renderRouteRow(
                        rowScope,
                        sharingEntry,
                        (Composer) recomposer,
                        RecomposeScopeImplKt.updateChangedFlags(idx | 1)
                    );
                    return Unit.INSTANCE;
                }
            );
        }
    }

    private static int computeImportDirtyFlags(Composer composer, List list, Function0 onClose, int idx) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            boolean changedList;
            if ((idx & 8) == 0) {
                changedList = composer.changed(list);
            } else {
                changedList = composer.changedInstance(list);
            }
            dirty |= changedList ? 4 : 2;
        }
        if ((idx & 48) == 0) {
            dirty |= composer.changedInstance(onClose) ? 32 : 16;
        }
        return dirty;
    }

    private static int computeRouteRowDirtyFlags(
        Composer composer,
        RowScope rowScope,
        SharingEntry sharingEntry,
        int idx
    ) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= composer.changed(rowScope) ? 4 : 2;
        }
        if ((idx & 48) == 0) {
            boolean changedEntry;
            if ((idx & 64) == 0) {
                changedEntry = composer.changed(sharingEntry);
            } else {
                changedEntry = composer.changedInstance(sharingEntry);
            }
            dirty |= changedEntry ? 32 : 16;
        }
        return dirty;
    }

    private static List<SharingEntry> buildExportSharingEntries() {
        List listBuilder = CollectionsKt.createListBuilder();
        for (NamedSettingOption option : (Iterable<NamedSettingOption>) RouteRegistry.INSTANCE.getItems()) {
            switch (option) {
                case RouteBase route -> listBuilder.add(
                    new SharingEntry(
                        route.getDisplayName(),
                        new RouteShareSummary(
                            route,
                            RouteSharingCodec.resolveRouteTypeName(route),
                            route.getWaypoints().size(),
                            null,
                            false
                        )
                    )
                );
                case MultiRoute multiRoute -> {
                    for (Object subItem : multiRoute.getRoutes()) {
                        RouteBase subRoute = (RouteBase) subItem;
                        listBuilder.add(
                            new SharingEntry(
                                multiRoute.getDisplayName() + "/" + subRoute.getDisplayName(),
                                new RouteShareSummary(
                                    subRoute,
                                    RouteSharingCodec.resolveRouteTypeName(subRoute),
                                    subRoute.getWaypoints().size(),
                                    multiRoute.getDisplayName(),
                                    false
                                )
                            )
                        );
                    }
                }
                case null, default -> throw new NoWhenBranchMatchedException();
            }
        }
        Iterable built = CollectionsKt.build(listBuilder);
        return CollectionsKt.sortedWith(
            built,
            (Comparator) (first, second) -> ComparisonsKt.compareValues(
                ((RouteShareSummary) ((SharingEntry) first).getData()).getMultiRoute() != null,
                ((RouteShareSummary) ((SharingEntry) second).getData()).getMultiRoute() != null
            )
        );
    }

    private static Set<String> collectExistingRouteNames() {
        Iterable items = RouteRegistry.INSTANCE.getItems();
        List<String> names = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(items, 10));
        for (Object item : items) {
            names.add(((NamedSettingOption) item).getDisplayName());
        }
        return CollectionsKt.toSet(names);
    }

    private static List<SharingEntry> buildImportSharingEntries(List routes, Set<String> existingRouteNames) {
        List<SharingEntry> entries = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(routes, 10));
        for (Object item : routes) {
            RouteBase route = (RouteBase) item;
            boolean replacesExisting = existingRouteNames.contains(route.getDisplayName());
            entries.add(
                new SharingEntry(
                    route.getDisplayName(),
                    new RouteShareSummary(
                        route,
                        RouteSharingCodec.resolveRouteTypeName(route),
                        route.getWaypoints().size(),
                        null,
                        replacesExisting
                    )
                )
            );
        }
        return CollectionsKt.sortedWith(
            entries,
            (Comparator) (first, second) -> ComparisonsKt.compareValues(
                ((RouteShareSummary) ((SharingEntry) first).getData()).isReplacesExisting(),
                ((RouteShareSummary) ((SharingEntry) second).getData()).isReplacesExisting()
            )
        );
    }

    private static boolean hasAnyMultiRoute(List<SharingEntry> entries) {
        for (SharingEntry entry : entries) {
            if (((RouteShareSummary) entry.getData()).getMultiRoute() != null) {
                return true;
            }
        }
        return false;
    }

    private static SnapshotStateMap buildInitialSelectionMap(List<SharingEntry> entries) {
        SnapshotStateMap selectionMap = SnapshotStateKt.mutableStateMapOf();
        for (SharingEntry entry : entries) {
            selectionMap.put(entry.getKey(), false);
        }
        return selectionMap;
    }

    private static int countReplacingEntries(List<SharingEntry> entries) {
        int count = 0;
        for (SharingEntry entry : entries) {
            if (((RouteShareSummary) entry.getData()).isReplacesExisting()) {
                if (++count < 0) {
                    CollectionsKt.throwCountOverflow();
                }
            }
        }
        return count;
    }

    private static String buildSelectionSummaryText(
        int totalRoutes,
        State selectedCountState,
        State waypointCountState
    ) {
        int waypointCount = ((Number) waypointCountState.getValue()).intValue();
        return selectedCountState.getValue()
            + " of "
            + RouteSharingCodec.valueWithDefaults(totalRoutes, "route", null, 4, null)
            + " \u00b7 "
            + RouteSharingCodec.valueWithDefaults(waypointCount, "waypoint", null, 4, null);
    }

    private static String buildOverwriteWarning(int overwriteCount) {
        if (overwriteCount <= 0) {
            return null;
        }
        String verb = overwriteCount == 1 ? "has" : "have";
        String pronoun = overwriteCount == 1 ? "it" : "them";
        return RouteSharingCodec.valueWithDefaults(overwriteCount, "route", null, 4, null)
            + " "
            + verb
            + " the same name as one you already have. Importing "
            + pronoun
            + " overwrites your copy.";
    }

    private static int countSelectedEntries(SnapshotStateMap selectionMap) {
        int count = 0;
        for (Entry entry : (Iterable<Entry>) selectionMap.entrySet()) {
            if (Boolean.TRUE.equals(entry.getValue())) {
                count++;
            }
        }
        return count;
    }

    private static int countSelectedWaypoints(List<SharingEntry> entries, SnapshotStateMap selectionMap) {
        int totalWaypoints = 0;
        for (SharingEntry entry : entries) {
            if (Objects.equals(selectionMap.get(entry.getKey()), true)) {
                totalWaypoints += ((RouteShareSummary) entry.getData()).getWaypointCount();
            }
        }
        return totalWaypoints;
    }

    private static String resolveMultiRouteGroupLabel(SharingEntry sharingEntry) {
        String multiRoute = ((RouteShareSummary) sharingEntry.getData()).getMultiRoute();
        return multiRoute != null ? multiRoute : "Routes";
    }

    private static String resolveReplaceGroupLabel(SharingEntry sharingEntry) {
        return ((RouteShareSummary) sharingEntry.getData()).isReplacesExisting() ? "Replaces existing" : "New";
    }

    private static List<RouteBase> collectSelectedRoutes(List<SharingEntry> entries, SnapshotStateMap selectionMap) {
        List<RouteBase> selectedRoutes = new ArrayList<>();
        for (SharingEntry entry : entries) {
            if (Objects.equals(selectionMap.get(entry.getKey()), true)) {
                selectedRoutes.add(((RouteShareSummary) entry.getData()).getRoute());
            }
        }
        return selectedRoutes;
    }

    private static Unit exportSelectedRoutes(List<SharingEntry> entries, SnapshotStateMap selectionMap) {
        RouteSharingCodec.exportRoutesToClipboard(collectSelectedRoutes(entries, selectionMap));
        return Unit.INSTANCE;
    }

    private static Unit importSelectedRoutes(List<SharingEntry> entries, SnapshotStateMap selectionMap) {
        RouteSharingCodec.importDecodedRoutes(collectSelectedRoutes(entries, selectionMap));
        return Unit.INSTANCE;
    }
}
