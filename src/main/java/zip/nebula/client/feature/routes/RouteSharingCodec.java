package zip.nebula.client.feature.routes;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import kotlin.jvm.internal.DefaultConstructorMarker;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.text.StringsKt;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.sharing.SharingEntry;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.screen.settings.ConfigShareDialog;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.feature.routes.editor.RouteSharingComposables;
import zip.nebula.client.feature.routes.engine.MultiRoute;
import zip.nebula.client.feature.routes.engine.RouteBase;
public final class RouteSharingCodec {

    private static final String resolveSimple(RouteBase routeBase) {
        return switch ((Object) (routeBase)) {
         case zip.nebula.client.feature.routes.engine.SimpleRoute _ -> "Simple";
         case zip.nebula.client.feature.routes.engine.WarpRoute _ -> "Warp";
         case zip.nebula.client.feature.routes.engine.IslandRoute _ -> "Island";
         case zip.nebula.client.feature.routes.engine.MiningRoute _ -> "Mining";
         case zip.nebula.client.feature.routes.engine.ForagingRoute _ -> "Foraging";
         case null, default -> throw new NoWhenBranchMatchedException();
      };
    }

    private static final String resolveText(int idx, String str, String str2) {
        return idx + " " + (idx == 1 ? str : str2);
    }

    public static String valueWithDefaults(int idx, String str, String str2, int index, Object obj) {
        if ((index & 4) != 0) {
            str2 = str + "s";
        }
        return resolveText(idx, str, str2);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderSection(Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-239319880);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(action) ? 4 : 2);
        }
        if (!composer2.shouldExecute((index & 3) != 2, index & 1)) {
            composer2.skipToGroupEnd();
        } else {
            Object obj = composer2.rememberedValue();
            Object item4;
            if (obj == Composer.Companion.getEmpty()) {
                List listBuilder = CollectionsKt.createListBuilder();
                List list = listBuilder;
                for (NamedSettingOption namedSettingOption : ((Iterable<NamedSettingOption>)(RouteRegistry.INSTANCE.getItems()))) {
                    switch ((Object) (namedSettingOption)) {
                       case zip.nebula.client.feature.routes.engine.RouteBase _ -> {
      list.add(new SharingEntry(namedSettingOption.getDisplayName(), new RouteShareSummary((RouteBase) namedSettingOption, resolveSimple((RouteBase) namedSettingOption), ((RouteBase) namedSettingOption).getWaypoints().size(), null, false, 24, null)));
                       }
                       case zip.nebula.client.feature.routes.engine.MultiRoute _ -> {
      Iterable routes = ((MultiRoute) namedSettingOption).getRoutes();
      for (Object item : routes) {
                                RouteBase routeBase = (RouteBase) item;
                                list.add(new SharingEntry(((MultiRoute) namedSettingOption).getDisplayName() + "/" + routeBase.getDisplayName(), new RouteShareSummary(routeBase, resolveSimple(routeBase), routeBase.getWaypoints().size(), ((MultiRoute) namedSettingOption).getDisplayName(), false, 16, null)));
                            }
                       }
                       case null, default -> {
      throw new NoWhenBranchMatchedException();
                       }
                    }
                }
                Iterable iterable = CollectionsKt.build(listBuilder);
                List list2 = CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         SharingEntry cmpSharingEntry = (SharingEntry)_cmpA1;
         Comparable cmpComparable = ((RouteShareSummary)cmpSharingEntry.getData()).getMultiRoute() != null;
         cmpSharingEntry = (SharingEntry)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, ((RouteShareSummary)cmpSharingEntry.getData()).getMultiRoute() != null);
      }));
                composer2.updateRememberedValue(list2);
                item4 = list2;
            } else {
                item4 = obj;
            }
            List list3 = (List) item4;
            Object cachedValue = composer2.rememberedValue();
            boolean matched = false;
            if (cachedValue != Composer.Companion.getEmpty()) {
                item4 = cachedValue;
            } else {
                Iterable iterable2 = list3;
                boolean matched2;
                if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                    matched2 = false;
                } else {
                    label167: {
                        for (Object item2 : iterable2) {
                            SharingEntry sharingEntry2 = (SharingEntry) item2;
                            if (((RouteShareSummary) sharingEntry2.getData()).getMultiRoute() != null) {
                                matched2 = true;
                                break label167;
                            }
                        }
                        matched2 = false;
                    }
                }
                Boolean boolVal = matched2;
                composer2.updateRememberedValue(boolVal);
                item4 = boolVal;
            }
            boolean matched3 = (Boolean) item4;
            Object cachedValue2 = composer2.rememberedValue();
            if (cachedValue2 != Composer.Companion.getEmpty()) {
                item4 = cachedValue2;
            } else {
                SnapshotStateMap snapshotStateMap = SnapshotStateKt.mutableStateMapOf();
                SnapshotStateMap snapshotStateMap2 = snapshotStateMap;
                Iterable iterable3 = list3;
                for (Object item3 : iterable3) {
                    SharingEntry sharingEntry3 = (SharingEntry) item3;
                    snapshotStateMap2.put(sharingEntry3.getKey(), false);
                }
                composer2.updateRememberedValue(snapshotStateMap);
                item4 = snapshotStateMap;
            }
            SnapshotStateMap snapshotStateMap3 = (SnapshotStateMap) item4;
            matched = false;
            item4 = ComposeStateUtils.remember(composer2, () -> SnapshotStateKt.derivedStateOf(((kotlin.jvm.functions.Function0) () -> RouteSharingCodec.resolveCount(snapshotStateMap3))));
            androidx.compose.runtime.State state2 = (androidx.compose.runtime.State) item4;
            matched = false;
            Object cachedValue3 = composer2.rememberedValue();
            boolean matched4 = false;
            if (cachedValue3 == Composer.Companion.getEmpty()) {
                androidx.compose.runtime.State state3 = SnapshotStateKt.derivedStateOf(((kotlin.jvm.functions.Function0) () -> RouteSharingCodec.resolveCount(list3, snapshotStateMap3)));
                composer2.updateRememberedValue(state3);
                item4 = state3;
            } else {
                item4 = cachedValue3;
            }
            obj = item4;
            String str = state2.getValue() + " of " + valueWithDefaults(list3.size(), "route", null, 4, null) + " \u00b7 " + valueWithDefaults(((Number) ((androidx.compose.runtime.State) obj).getValue()).intValue(), "waypoint", null, 4, null);
            matched = ((Number) state2.getValue()).intValue() > 0;
            if (matched3) {
                composer2.startReplaceGroup(69135216);
                item4 = ComposeStateUtils.remember(composer2, () -> (Function1) (sharingEntry -> RouteSharingCodec.resolveText((SharingEntry) sharingEntry)));
                Function1 callback2 = (Function1) item4;
                composer2.endReplaceGroup();
                item4 = callback2;
            } else {
                composer2.startReplaceGroup(69197029);
                composer2.endReplaceGroup();
                item4 = null;
            }
            Function1 callback3 = (Function1) item4;
            item4 = "Export Routes";
            String text = "Choose which routes to include. They're copied to your clipboard as a share string.";
            List list4 = list3;
            Map map = snapshotStateMap3;
            String text2 = str;
            String text3 = "Export to Clipboard";
            boolean matched5 = matched;
            String text4 = "No routes found";
            matched4 = composer2.changedInstance(list3);
            Object cachedValue4 = composer2.rememberedValue();
            Object item5;
            if (!matched4 && cachedValue4 != Composer.Companion.getEmpty()) {
                item5 = cachedValue4;
            } else {
                String text5 = "No routes found";
                String text6 = "Export to Clipboard";
                Map map2 = map;
                String text7 = "Choose which routes to include. They're copied to your clipboard as a share string.";
                String text8 = "Export Routes";
                Function0 action2 = () -> RouteSharingCodec.resolveItems(list3, snapshotStateMap3);
                item4 = text8;
                text = text7;
                list4 = list3;
                map = map2;
                text2 = str;
                text3 = text6;
                matched5 = matched;
                text4 = text5;
                composer2.updateRememberedValue(action2);
                item5 = action2;
            }
            ConfigShareDialog.renderPanel((String) item4, text, list4, map, text2, text3, matched5, text4, (Function0) item5, action, false, null, false, "upload", "clipboard-copy", null, "milestone", "Create a route in the Routes screen to share it.", callback3, null, null, RouteSharingComposables.INSTANCE.getComposableLambda(), composer2, 12782646 | 1879048192 & index << 27, 14183424, 48, 1612800);
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteSharingCodec.renderContent(action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderSection(List list, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-190655299);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(action) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            boolean flag = false;
            Object obj = composer2.rememberedValue();
            int index2 = 0;
            Object item5;
            if (obj != Composer.Companion.getEmpty()) {
                item5 = obj;
            } else {
                Iterable items = RouteRegistry.INSTANCE.getItems();
                Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(items, 10));
                for (Object item : items) {
                    NamedSettingOption namedSettingOption = (NamedSettingOption) item;
                    list2.add(namedSettingOption.getDisplayName());
                }
                Set set = CollectionsKt.toSet((List) list2);
                composer2.updateRememberedValue(set);
                item5 = set;
            }
            Set set2 = (Set) item5;
            flag = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(list);
            Object cachedValue = composer2.rememberedValue();
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item5 = cachedValue;
            } else {
                Iterable iterable = list;
                Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item2 : iterable) {
                    RouteBase routeBase = (RouteBase) item2;
                    boolean matched = set2.contains(routeBase.getDisplayName());
                    list3.add(new SharingEntry(routeBase.getDisplayName(), new RouteShareSummary(routeBase, resolveSimple(routeBase), routeBase.getWaypoints().size(), null, matched, 8, null)));
                }
                iterable = (List) list3;
                List list4 = CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         SharingEntry cmpSharingEntry = (SharingEntry)_cmpA2;
         Comparable cmpIsReplacesExisting = ((RouteShareSummary)cmpSharingEntry.getData()).isReplacesExisting();
         cmpSharingEntry = (SharingEntry)_cmpB2;
         Comparable cmpComparable = cmpIsReplacesExisting;
         return ComparisonsKt.compareValues(cmpComparable, ((RouteShareSummary)cmpSharingEntry.getData()).isReplacesExisting());
      }));
                composer2.updateRememberedValue(list4);
                item5 = list4;
            }
            List list5 = (List) item5;
            index2 = 0;
            Object cachedValue2 = composer2.rememberedValue();
            boolean matched2 = false;
            if (cachedValue2 != Composer.Companion.getEmpty()) {
                item5 = cachedValue2;
            } else {
                SnapshotStateMap snapshotStateMap = SnapshotStateKt.mutableStateMapOf();
                SnapshotStateMap snapshotStateMap2 = snapshotStateMap;
                Iterable iterable2 = list5;
                for (Object item3 : iterable2) {
                    SharingEntry sharingEntry2 = (SharingEntry) item3;
                    snapshotStateMap2.put(sharingEntry2.getKey(), false);
                }
                composer2.updateRememberedValue(snapshotStateMap);
                item5 = snapshotStateMap;
            }
            SnapshotStateMap snapshotStateMap3 = (SnapshotStateMap) item5;
            index2 = 0;
            item5 = ComposeStateUtils.remember(composer2, () -> SnapshotStateKt.derivedStateOf(((kotlin.jvm.functions.Function0) () -> RouteSharingCodec.resolveCountPrimary(snapshotStateMap3))));
            androidx.compose.runtime.State state2 = (androidx.compose.runtime.State) item5;
            matched2 = false;
            item5 = ComposeStateUtils.remember(composer2, () -> SnapshotStateKt.derivedStateOf(((kotlin.jvm.functions.Function0) () -> RouteSharingCodec.resolveCountPrimary(list5, snapshotStateMap3))));
            obj = item5;
            matched2 = false;
            Object cachedValue3 = composer2.rememberedValue();
            if (cachedValue3 != Composer.Companion.getEmpty()) {
                item5 = cachedValue3;
            } else {
                Iterable iterable3 = list5;
                int index3;
                if (iterable3 instanceof Collection && ((Collection) iterable3).isEmpty()) {
                    index3 = 0;
                } else {
                    int index4 = 0;
                    for (Object item4 : iterable3) {
                        SharingEntry sharingEntry3 = (SharingEntry) item4;
                        if (((RouteShareSummary) sharingEntry3.getData()).isReplacesExisting()) {
                            if (++index4 < 0) {
                                CollectionsKt.throwCountOverflow();
                            }
                        }
                    }
                    index3 = index4;
                }
                Integer intVal = index3;
                composer2.updateRememberedValue(intVal);
                item5 = intVal;
            }
            index2 = ((Number) item5).intValue();
            String str = state2.getValue() + " of " + valueWithDefaults(list5.size(), "route", null, 4, null) + " \u00b7 " + valueWithDefaults(((Number) ((androidx.compose.runtime.State) obj).getValue()).intValue(), "waypoint", null, 4, null);
            matched2 = ((Number) state2.getValue()).intValue() > 0;
            String text = index2 > 0 ? valueWithDefaults(index2, "route", null, 4, null) + " " + (index2 == 1 ? "has" : "have") + " the same name as one you already have. Importing " + (index2 == 1 ? "it" : "them") + " overwrites your copy." : null;
            if (index2 > 0) {
                composer2.startReplaceGroup(-1863250547);
                item5 = ComposeStateUtils.remember(composer2, () -> (Function1) (sharingEntry -> RouteSharingCodec.resolveReplacesExisting((SharingEntry) sharingEntry)));
                Function1 callback2 = (Function1) item5;
                composer2.endReplaceGroup();
                item5 = callback2;
            } else {
                composer2.startReplaceGroup(-1863159904);
                composer2.endReplaceGroup();
                item5 = null;
            }
            Function1 callback3 = (Function1) item5;
            item5 = "Import Routes";
            String text2 = "Choose which routes to add from the share string in your clipboard.";
            List list6 = list5;
            Map map = snapshotStateMap3;
            String text3 = str;
            String text4 = "Import Routes";
            boolean matched3 = matched2;
            String text5 = "No routes found";
            boolean changed = composer2.changedInstance(list5);
            Object cachedValue4 = composer2.rememberedValue();
            Object item6;
            if (!changed && cachedValue4 != Composer.Companion.getEmpty()) {
                item6 = cachedValue4;
            } else {
                String text6 = "No routes found";
                String text7 = "Import Routes";
                Map map2 = map;
                String text8 = "Choose which routes to add from the share string in your clipboard.";
                String text9 = "Import Routes";
                Function0 action2 = () -> RouteSharingCodec.resolveItemsPrimary(list5, snapshotStateMap3);
                item5 = text9;
                text2 = text8;
                list6 = list5;
                map = map2;
                text3 = str;
                text4 = text7;
                matched3 = matched2;
                text5 = text6;
                composer2.updateRememberedValue(action2);
                item6 = action2;
            }
            ConfigShareDialog.renderPanel((String) item5, text2, list6, map, text3, text4, matched3, text5, (Function0) item6, action, false, null, false, "download", "download", text, "milestone", null, callback3, null, null, RouteSharingComposables.INSTANCE.getPrimaryComposableLambda(), composer2, 12782646 | 1879048192 & index << 24, 1600512, 48, 1711104);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteSharingCodec.renderContent(list, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderSectionAlt(RowScope rowScope, SharingEntry sharingEntry, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(399695096);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(rowScope) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(sharingEntry) : composer2.changedInstance(sharingEntry)) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Modifier modifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp = 2;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 48;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp3 = 8;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            short mask = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, Companion);
            RowScope rowScope2 = RowScopeInstance.INSTANCE;
            String str = ((RouteShareSummary) sharingEntry.getData()).getMultiRoute() != null ? ((RouteShareSummary) sharingEntry.getData()).getRoute().getDisplayName() : sharingEntry.getKey();
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(13);
            long sp2 = TextUnitKt.getSp(17);
            int index2 = ComposeGraphics.textOverflowEllipsis();
            Modifier modifier4 = rowScope2.weight(Modifier.Companion, 1.0F, false);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, modifier4, color, null, sp, null, null, null, 0L, null, null, sp2, index2, false, 1, 0, null, body_medium_style, composer2, 24576, 25008, 108520);
            if (((RouteShareSummary) sharingEntry.getData()).isReplacesExisting()) {
                composer2.startReplaceGroup(1044049580);
                NebulaUiPrimitives.renderSection("Overwrites", ConfigShareDialog.getTimestamp(), null, composer2, 6, 4);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1994157180);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            String text = valueWithDefaults(((RouteShareSummary) sharingEntry.getData()).getWaypointCount(), "waypoint", null, 4, null);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
            long sp3 = TextUnitKt.getSp(12);
            long sp4 = TextUnitKt.getSp(15);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, color2, null, sp3, null, null, null, 0L, null, null, sp4, 0, false, 1, 0, null, body_style, composer2, 24576, 24624, 112618);
            composer2.endNode();
            NebulaUiPrimitives.renderSection(((RouteShareSummary) sharingEntry.getData()).getTypeName(), ThemeColors.INSTANCE.onSurface(composer2, 6), null, composer2, 0, 4);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteSharingCodec.renderContentAlt(rowScope, sharingEntry, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final void exportRoutesToClipboard(List list) {
        String encodedShareString;
        try {
            byte[] cborBytes = NebulaRuntime.getCBOR().encodeToByteArray(
                    BuiltinSerializersKt.ListSerializer(RouteBase.COMPANION.createSerializerSecondary()),
                    list);
            byte[] compressed = ConfigShareDialog.saveData(cborBytes);
            encodedShareString = "nbroutes:" + Base64.getUrlEncoder().withoutPadding().encodeToString(compressed);
        } catch (Throwable ex) {
            NebulaChatLogger.processTextSecondary("Routes", "Failed to export: " + ex.getMessage());
            return;
        }
        MinecraftAccessor.getInstance().keyboardHandler.setClipboard(encodedShareString);
        int totalWaypoints = 0;
        for (Object item : list) {
            RouteBase route = (RouteBase) item;
            totalWaypoints += route.getWaypoints().size();
        }
        NebulaChatLogger.processTextAlternate(
                "Routes",
                "Exported " + list.size() + " route(s) to clipboard (" + totalWaypoints + " waypoints)");
    }

    private static final void importDecodedRoutes(List list) {
        for (Object item : list) {
            RouteBase route = (RouteBase) item;
            RouteRegistry.INSTANCE.saveRouteDefinition(route);
        }
        RouteRegistry.INSTANCE.initializeDefaultRoutes();
        int totalWaypoints = 0;
        for (Object item : list) {
            RouteBase route = (RouteBase) item;
            totalWaypoints += route.getWaypoints().size();
        }
        NebulaChatLogger.processTextAlternate(
                "Routes",
                "Imported " + list.size() + " route(s) (" + totalWaypoints + " waypoints)");
    }

    public static final List decodeRouteShareString(String str) {
        String trimmed = StringsKt.trim(str).toString();
        boolean isMulti;
        String payloadPart;
        if (trimmed.startsWith("nbroutes:")) {
            isMulti = true;
            payloadPart = StringsKt.removePrefix(trimmed, "nbroutes:");
        } else if (trimmed.startsWith("nbroute:")) {
            isMulti = false;
            payloadPart = StringsKt.removePrefix(trimmed, "nbroute:");
        } else {
            NebulaChatLogger.processTextSecondary("Routes", "Invalid route data. Expected string starting with 'nbroutes:' or 'nbroute:'");
            return null;
        }

        byte[] decodedBase64;
        try {
            decodedBase64 = Base64.getUrlDecoder().decode(payloadPart);
        } catch (Throwable ex) {
            NebulaChatLogger.processTextSecondary("Routes", "Failed to decode: invalid Base64");
            return null;
        }

        byte[] decompressed;
        try {
            decompressed = ConfigShareDialog.applyWithDefaults(decodedBase64, 0, 2, null);
        } catch (Throwable ex) {
            NebulaChatLogger.processTextSecondary("Routes", "Failed to decompress: " + ex.getMessage());
            return null;
        }

        List decodedRoutes;
        try {
            if (isMulti) {
                decodedRoutes = (List) NebulaRuntime.getCBOR().decodeFromByteArray(
                        BuiltinSerializersKt.ListSerializer(RouteBase.COMPANION.createSerializerSecondary()),
                        decompressed);
            } else {
                RouteBase single = (RouteBase) NebulaRuntime.getCBOR().decodeFromByteArray(
                        RouteBase.COMPANION.createSerializerSecondary(),
                        decompressed);
                decodedRoutes = CollectionsKt.listOf(single);
            }
        } catch (Throwable ex) {
            NebulaChatLogger.processTextSecondary("Routes", "Failed to parse route data: " + ex.getMessage());
            return null;
        }

        if (decodedRoutes == null || decodedRoutes.isEmpty()) {
            NebulaChatLogger.processTextSecondary("Routes", "No routes found in share data");
            return null;
        }
        return decodedRoutes;
    }

    public static final int resolveCount(SnapshotStateMap snapshotStateMap) {
        Map map = snapshotStateMap;
        int idx;
        if (map.isEmpty()) {
            idx = 0;
        } else {
            int index = 0;
            for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
                if ((Boolean) entry.getValue()) {
                    index++;
                }
            }
            idx = index;
        }
        return idx;
    }

    public static final int resolveCount(List list, SnapshotStateMap snapshotStateMap) {
        Iterable iterable = list;
        int idx = 0;
        Collection list2 = new ArrayList();
        for (Object item : iterable) {
            SharingEntry sharingEntry = (SharingEntry) item;
            if (Objects.equals(snapshotStateMap.get(sharingEntry.getKey()), true)) {
                list2.add(item);
            }
        }
        iterable = (List) list2;
        idx = 0;
        for (Object item2 : iterable) {
            SharingEntry sharingEntry2 = (SharingEntry) item2;
            int waypointCount = ((RouteShareSummary) sharingEntry2.getData()).getWaypointCount();
            idx += waypointCount;
        }
        return idx;
    }

    public static final String resolveText(SharingEntry sharingEntry) {
        String multiRoute = ((RouteShareSummary) sharingEntry.getData()).getMultiRoute();
        if (multiRoute == null) {
            multiRoute = "Routes";
        }
        return multiRoute;
    }

    public static final Unit resolveItems(List list, SnapshotStateMap snapshotStateMap) {
        Iterable iterable = list;
        Collection list2 = new ArrayList();
        for (Object item : iterable) {
            SharingEntry sharingEntry = (SharingEntry) item;
            if (Objects.equals(snapshotStateMap.get(sharingEntry.getKey()), true)) {
                list2.add(item);
            }
        }
        iterable = (List) list2;
        list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item2 : iterable) {
            SharingEntry sharingEntry2 = (SharingEntry) item2;
            list2.add(((RouteShareSummary) sharingEntry2.getData()).getRoute());
        }
        List list3 = (List) list2;
        exportRoutesToClipboard(list3);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(Function0 action, int idx, Composer composer, int changed) {
        renderSection(action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final int resolveCountPrimary(SnapshotStateMap snapshotStateMap) {
        Map map = snapshotStateMap;
        int idx;
        if (map.isEmpty()) {
            idx = 0;
        } else {
            int index = 0;
            for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
                if ((Boolean) entry.getValue()) {
                    index++;
                }
            }
            idx = index;
        }
        return idx;
    }

    public static final int resolveCountPrimary(List list, SnapshotStateMap snapshotStateMap) {
        Iterable iterable = list;
        int idx = 0;
        Collection list2 = new ArrayList();
        for (Object item : iterable) {
            SharingEntry sharingEntry = (SharingEntry) item;
            if (Objects.equals(snapshotStateMap.get(sharingEntry.getKey()), true)) {
                list2.add(item);
            }
        }
        iterable = (List) list2;
        idx = 0;
        for (Object item2 : iterable) {
            SharingEntry sharingEntry2 = (SharingEntry) item2;
            int waypointCount = ((RouteShareSummary) sharingEntry2.getData()).getWaypointCount();
            idx += waypointCount;
        }
        return idx;
    }

    public static final String resolveReplacesExisting(SharingEntry sharingEntry) {
        return ((RouteShareSummary) sharingEntry.getData()).isReplacesExisting() ? "Replaces existing" : "New";
    }

    public static final Unit resolveItemsPrimary(List list, SnapshotStateMap snapshotStateMap) {
        Iterable iterable = list;
        Collection list2 = new ArrayList();
        for (Object item : iterable) {
            SharingEntry sharingEntry = (SharingEntry) item;
            if (Objects.equals(snapshotStateMap.get(sharingEntry.getKey()), true)) {
                list2.add(item);
            }
        }
        iterable = (List) list2;
        list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item2 : iterable) {
            SharingEntry sharingEntry2 = (SharingEntry) item2;
            list2.add(((RouteShareSummary) sharingEntry2.getData()).getRoute());
        }
        List list3 = (List) list2;
        importDecodedRoutes(list3);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(List list, Function0 action, int idx, Composer composer, int changed) {
        renderSection(list, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(RowScope rowScope, SharingEntry sharingEntry, int idx, Composer composer, int changed) {
        renderSectionAlt(rowScope, sharingEntry, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final void renderSectionPrimary(Function0 action, Composer composer, int idx) {
        renderSection(action, composer, idx);
    }

    public static final void renderSectionPrimary(List list, Function0 action, Composer composer, int idx) {
        renderSection(list, action, composer, idx);
    }

    public static final void renderSectionPrimaryAlt(RowScope rowScope, SharingEntry sharingEntry, Composer composer, int idx) {
        renderSectionAlt(rowScope, sharingEntry, composer, idx);
    }

public static final class RouteShareSummary {
       public final RouteBase route;
       public final String typeName;
       public final int waypointCount;
       public final String multiRoute;
       public final boolean replacesExisting;

       public RouteShareSummary(RouteBase route2, String typeName2, int waypointCount2, String multiRoute2, boolean replacesExisting2) {
          this.route = route2;
          this.typeName = typeName2;
          this.waypointCount = waypointCount2;
          this.multiRoute = multiRoute2;
          this.replacesExisting = replacesExisting2;
       }

       public RouteShareSummary(RouteBase routeBase, String str, int idx, String str2, boolean flag, int index, DefaultConstructorMarker defaultMarker) {
          if ((index & 8) != 0) {
             str2 = null;
          }

          if ((index & 16) != 0) {
             flag = false;
          }

          this(routeBase, str, idx, str2, flag);
       }

       public final RouteBase getRoute() {
          return this.route;
       }

       public final String getTypeName() {
          return this.typeName;
       }

       public final int getWaypointCount() {
          return this.waypointCount;
       }

       public final String getMultiRoute() {
          return this.multiRoute;
       }

       public final boolean isReplacesExisting() {
          return this.replacesExisting;
       }

       @Override
       public String toString() {
          boolean replacesExisting2 = this.replacesExisting;
          String multiRoute2 = this.multiRoute;
          int waypointCount2 = this.waypointCount;
          String typeName2 = this.typeName;
          RouteBase route2 = this.route;
          return "RouteData(route=" + route2 + ", typeName=" + typeName2 + ", waypointCount=" + waypointCount2 + ", multiRoute=" + multiRoute2 + ", replacesExisting=" + replacesExisting2 + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.route.hashCode();
          idx = idx * 31 + this.typeName.hashCode();
          idx = idx * 31 + Integer.hashCode(this.waypointCount);
          idx = idx * 31 + (this.multiRoute == null ? 0 : this.multiRoute.hashCode());
          return idx * 31 + Boolean.hashCode(this.replacesExisting);
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof RouteShareSummary)) {
             return false;
          } else {
             RouteShareSummary routeShareSummary = (RouteShareSummary)other;
             if (!Objects.equals(this.route, routeShareSummary.route)) {
                return false;
             } else if (!Objects.equals(this.typeName, routeShareSummary.typeName)) {
                return false;
             } else if (this.waypointCount != routeShareSummary.waypointCount) {
                return false;
             } else {
                return (Objects.equals(this.multiRoute, routeShareSummary.multiRoute)) && (this.replacesExisting == routeShareSummary.replacesExisting);
             }
          }
       }

       public RouteShareSummary(RouteBase routeBase, String str, int idx) {
          this(routeBase, str, idx, (String) null, false, 24, (kotlin.jvm.internal.DefaultConstructorMarker) null);
       }

       public RouteShareSummary(RouteBase routeBase, String str, int idx, String str2) {
          this(routeBase, str, idx, str2, false, 16, (kotlin.jvm.internal.DefaultConstructorMarker) null);
       }

       public RouteShareSummary(RouteBase routeBase, String str, int idx, boolean flag) {
          this(routeBase, str, idx, (String) null, flag, 8, (kotlin.jvm.internal.DefaultConstructorMarker) null);
       }
    }
}
