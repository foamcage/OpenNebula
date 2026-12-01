package zip.nebula.client.feature.mining.hotm;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function5;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import zip.nebula.client.config.sharing.SharingEntry;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.screen.settings.ConfigShareDialog;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class HotmPlanSharingCodec {

    private static final List resolveItems(HotmPlannerConfig hotmPlannerConfig) {
        List listBuilder = CollectionsKt.createListBuilder();
        List list = listBuilder;
        Iterable items = HotmTreePlannerView.getItems();
        for (Object item : items) {
            HotmPresetPlanType hotmPresetPlanType = (HotmPresetPlanType) item;
            SharedHotmPlan sharedHotmPlan = null;
            String label = hotmPresetPlanType.getLabel();
            HotmPlan hotmPlan = (HotmPlan) hotmPlannerConfig.getPresetOverrides().get(hotmPresetPlanType);
            if (hotmPlan == null) {
                hotmPlan = hotmPresetPlanType.getHotmPlan();
            }
            sharedHotmPlan = new SharedHotmPlan(label, hotmPlan);
            list.add(sharedHotmPlan);
        }
        items = hotmPlannerConfig.getCustomPlans();
        for (Object item2 : items) {
            HotmSavedPlan hotmSavedPlan = (HotmSavedPlan) item2;
            list.add(new SharedHotmPlan(hotmSavedPlan.getName(), hotmSavedPlan.getPlan()));
        }
        return CollectionsKt.build(listBuilder);
    }

    private static final String resolveNoHOTM(List list) {
        if (list.isEmpty()) {
            String str = "No HOTM plans selected";
            throw new IllegalArgumentException(str.toString());
        } else {
            byte[] byteVals = NebulaRuntime.getCBOR().encodeToByteArray(BuiltinSerializersKt.ListSerializer(SharedHotmPlan.COMPANION.createSerializer()), list);
            return "nbhotm:" + Base64.getUrlEncoder().withoutPadding().encodeToString(ConfigShareDialog.saveData(byteVals));
        }
    }

    private static final List resolveItemsAlt(String str) {
        String text = StringsKt.trim(str).toString();
        if (!text.startsWith("nbhotm:")) {
            String text2 = "Invalid HOTM plan data. Expected string starting with 'nbhotm:'";
            throw new IllegalArgumentException(text2.toString());
        } else {
            byte[] byteVals;
            try {
                byteVals = Base64.getUrlDecoder().decode(StringsKt.removePrefix(text, "nbhotm:"));
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException("Invalid Base64", ex);
            }
            byte[] byteVals2 = byteVals;
            byte[] byteVals3;
            try {
                byteVals3 = ConfigShareDialog.applyWithDefaults(byteVals2, 0, 2, null);
            } catch (Exception ex2) {
                throw new IllegalArgumentException("Invalid compressed data", ex2);
            }
            byteVals = byteVals3;
            List list;
            try {
                list = (List) NebulaRuntime.getCBOR().decodeFromByteArray(BuiltinSerializersKt.ListSerializer(SharedHotmPlan.COMPANION.createSerializer()), byteVals);
            } catch (Exception ex3) {
                throw new IllegalArgumentException("Invalid HOTM plan payload", ex3);
            }
            if (list.isEmpty()) {
                String text3 = "HOTM plan payload is empty";
                throw new IllegalArgumentException(text3.toString());
            } else {
                Iterable iterable = list;
                Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item : iterable) {
                    SharedHotmPlan sharedHotmPlan = (SharedHotmPlan) item;
                    list2.add(SharedHotmPlan.copyWithDefaults(sharedHotmPlan, resolveText(sharedHotmPlan.getName()), null, 2, null));
                }
                return (List) list2;
            }
        }
    }

    public static final HotmImportMerge resolveCustomPlan(HotmPlannerConfig hotmPlannerConfig, HotmPlannerConfig hotmPlannerConfig2, List list) {
        Set set = SetsKt.createSetBuilder();
        Set set2 = set;
        Iterable items = HotmTreePlannerView.getItems();
        for (Object item : items) {
            HotmPresetPlanType hotmPresetPlanType = (HotmPresetPlanType) item;
            String label = hotmPresetPlanType.getLabel();
            set2.add(label.toLowerCase(Locale.ROOT));
        }
        items = CollectionsKt.plus(hotmPlannerConfig.getCustomPlans(), hotmPlannerConfig2.getCustomPlans());
        for (Object item2 : items) {
            HotmSavedPlan hotmSavedPlan = (HotmSavedPlan) item2;
            String name = hotmSavedPlan.getName();
            set2.add(name.toLowerCase(Locale.ROOT));
        }
        Set set3 = CollectionsKt.toMutableSet(SetsKt.build(set));
        Iterable iterable = CollectionsKt.plus(hotmPlannerConfig.getCustomPlans(), hotmPlannerConfig2.getCustomPlans());
        Collection set4 = new LinkedHashSet();
        for (Object item3 : iterable) {
            HotmSavedPlan hotmSavedPlan2 = (HotmSavedPlan) item3;
            set4.add(hotmSavedPlan2.getId());
        }
        set = (Set) set4;
        IntRef intRef = new IntRef();
        intRef.element = 1;
        items = list;
        Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(items, 10));
        for (Object item4 : items) {
            SharedHotmPlan sharedHotmPlan = (SharedHotmPlan) item4;
            list2.add(new HotmSavedPlan(resolveCustom(intRef, set), resolveText(set3, sharedHotmPlan.getName()), sharedHotmPlan.getPlan().getHotmPlan()));
        }
        List list3 = (List) list2;
        return new HotmImportMerge(HotmPlannerConfig.copyWithDefaults(hotmPlannerConfig, 0, null, null, null, CollectionsKt.plus(hotmPlannerConfig.getCustomPlans(), list3), null, 47, null), HotmPlannerConfig.copyWithDefaults(hotmPlannerConfig2, 0, null, null, null, CollectionsKt.plus(hotmPlannerConfig2.getCustomPlans(), list3), null, 47, null), list3);
    }

    public static final List resolveItems() {
        Object obj;
        try {
            obj = KotlinResultUtils.of(resolveItemsAlt(MinecraftAccessor.getInstance().keyboardHandler.getClipboard()));
        } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
        }
        Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
        if (ex == null) {
            ex = (Throwable) obj;
        } else {
            Throwable ex2 = ex;
            String message = ex2.getMessage();
            if (message == null) {
                message = "unknown error";
            }
            NebulaChatLogger.processTextSecondary("HOTM Planner", "Failed to import: " + message);
            ex = null;
        }
        return (List) ex;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(HotmPlannerConfig hotmPlannerConfig, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1995309819);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(hotmPlannerConfig) : composer2.changedInstance(hotmPlannerConfig)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(action) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            boolean flag = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(hotmPlannerConfig);
            boolean matched = false;
            Object obj = composer2.rememberedValue();
            int index2 = 0;
            Object item4;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item4 = obj;
            } else {
                List list = resolveItems(hotmPlannerConfig);
                composer2.updateRememberedValue(list);
                item4 = list;
            }
            List list2 = (List) item4;
            matched = composer2.changed(list2);
            Object cachedValue = composer2.rememberedValue();
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item4 = cachedValue;
            } else {
                Iterable iterable = list2;
                Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                int index3 = 0;
                for (Object item : iterable) {
                    int index4 = index3++;
                    if (index4 < 0) {
                        CollectionsKt.throwIndexOverflow();
                    }
                    SharedHotmPlan sharedHotmPlan = (SharedHotmPlan) item;
                    list3.add(new SharingEntry(sharedHotmPlan.getName() + " [" + index4 + "]", sharedHotmPlan));
                }
                List list4 = (List) list3;
                composer2.updateRememberedValue(list4);
                item4 = list4;
            }
            List list5 = (List) item4;
            boolean changed = composer2.changed(list5);
            index2 = 0;
            Object cachedValue2 = composer2.rememberedValue();
            if (!changed && cachedValue2 != Composer.Companion.getEmpty()) {
                item4 = cachedValue2;
            } else {
                SnapshotStateMap snapshotStateMap = SnapshotStateKt.mutableStateMapOf();
                SnapshotStateMap snapshotStateMap2 = snapshotStateMap;
                Iterable iterable2 = list5;
                for (Object item2 : iterable2) {
                    SharingEntry sharingEntry = (SharingEntry) item2;
                    snapshotStateMap2.put(sharingEntry.getKey(), false);
                }
                composer2.updateRememberedValue(snapshotStateMap);
                item4 = snapshotStateMap;
            }
            SnapshotStateMap snapshotStateMap3 = (SnapshotStateMap) item4;
            index2 = 0;
            item4 = ComposeStateUtils.remember(composer2, () -> SnapshotStateKt.derivedStateOf(((kotlin.jvm.functions.Function0) () -> HotmPlanSharingCodec.resolveItems(list5, snapshotStateMap3))));
            androidx.compose.runtime.State state2 = (androidx.compose.runtime.State) item4;
            Map map = snapshotStateMap3;
            int count = getItems(state2).size();
            obj = getItems(state2);
            int index5 = count;
            Map map2 = map;
            String str = "Choose which plans to include";
            String text = "Export HOTM Plans";
            index2 = 0;
            for (Object item3 : ((Iterable)(obj))) {
                SharedHotmPlan sharedHotmPlan2 = (SharedHotmPlan) item3;
                int index6 = HotmTreePlannerView.resolveCountForHotmPlan(sharedHotmPlan2.getPlan());
                index2 += index6;
            }
            item4 = text;
            String text2 = str;
            List list6 = list5;
            map = map2;
            String text3 = index5 + " plans \u00b7 " + index2 + " actions";
            String text4 = "Export to Clipboard";
            boolean matched2 = !getItems(state2).isEmpty();
            Object item5 = null;
            Object cachedValue3 = composer2.rememberedValue();
            Object item6;
            if (cachedValue3 == Composer.Companion.getEmpty()) {
                Object item7 = null;
                boolean matched3 = matched2;
                String text5 = "Export to Clipboard";
                String text6 = text3;
                Function0 action2 = () -> HotmPlanSharingCodec.resolveStateHolder(state2);
                item4 = text;
                text2 = str;
                list6 = list5;
                map = map2;
                text3 = text6;
                text4 = text5;
                matched2 = matched3;
                item5 = item7;
                composer2.updateRememberedValue(action2);
                item6 = action2;
            } else {
                item6 = cachedValue3;
            }
            ConfigShareDialog.renderPanel((String) item4, text2, list6, map, text3, text4, matched2, (String) item5, (Function0) item6, action, true, null, false, null, null, null, null, null, null, null, null, HotmPlanSharingCodec.PlanRowComposables.INSTANCE.getComposableLambda(), composer2, 100859958 | 1879048192 & index << 24, 6, 48, 2095232);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmPlanSharingCodec.renderContent(hotmPlannerConfig, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(List list, Function1 callback, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1007758197);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            boolean flag = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(list);
            boolean matched = false;
            Object obj = composer2.rememberedValue();
            Object item4;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item4 = obj;
            } else {
                Iterable iterable = list;
                Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                int index2 = 0;
                for (Object item : iterable) {
                    int index3 = index2++;
                    if (index3 < 0) {
                        CollectionsKt.throwIndexOverflow();
                    }
                    SharedHotmPlan sharedHotmPlan = (SharedHotmPlan) item;
                    list2.add(new SharingEntry(sharedHotmPlan.getName() + " [" + index3 + "]", sharedHotmPlan));
                }
                List list3 = (List) list2;
                composer2.updateRememberedValue(list3);
                item4 = list3;
            }
            List list4 = (List) item4;
            matched = composer2.changed(list4);
            Object cachedValue = composer2.rememberedValue();
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item4 = cachedValue;
            } else {
                SnapshotStateMap snapshotStateMap = SnapshotStateKt.mutableStateMapOf();
                SnapshotStateMap snapshotStateMap2 = snapshotStateMap;
                Iterable iterable2 = list4;
                for (Object item2 : iterable2) {
                    SharingEntry sharingEntry = (SharingEntry) item2;
                    snapshotStateMap2.put(sharingEntry.getKey(), false);
                }
                composer2.updateRememberedValue(snapshotStateMap);
                item4 = snapshotStateMap;
            }
            SnapshotStateMap snapshotStateMap3 = (SnapshotStateMap) item4;
            item4 = ComposeStateUtils.remember(composer2, () -> SnapshotStateKt.derivedStateOf(((kotlin.jvm.functions.Function0) () -> HotmPlanSharingCodec.resolveItemsPrimary(list4, snapshotStateMap3))));
            androidx.compose.runtime.State state2 = (androidx.compose.runtime.State) item4;
            Map map = snapshotStateMap3;
            int count = getItemsPrimary(state2).size();
            Iterable itemsPrimary = getItemsPrimary(state2);
            int index4 = count;
            Map map2 = map;
            String str = "Choose plans to import; name conflicts will be renamed";
            String text = "Import HOTM Plans";
            int index5 = 0;
            for (Object item3 : itemsPrimary) {
                SharedHotmPlan sharedHotmPlan2 = (SharedHotmPlan) item3;
                int index6 = HotmTreePlannerView.resolveCountForHotmPlan(sharedHotmPlan2.getPlan());
                index5 += index6;
            }
            item4 = text;
            String text2 = str;
            List list5 = list4;
            map = map2;
            String text3 = index4 + " plans \u00b7 " + index5 + " actions";
            String text4 = "Import Plans";
            boolean matched2 = !getItemsPrimary(state2).isEmpty();
            Object item5 = null;
            boolean matched3 = (index & 112) == 32;
            Object cachedValue2 = composer2.rememberedValue();
            Object item6;
            if (!matched3 && cachedValue2 != Composer.Companion.getEmpty()) {
                item6 = cachedValue2;
            } else {
                Object item7 = null;
                boolean matched4 = matched2;
                String text5 = "Import Plans";
                String text6 = text3;
                Function0 action2 = () -> HotmPlanSharingCodec.resolveHOTMPlanner(callback, state2);
                item4 = text;
                text2 = str;
                list5 = list4;
                map = map2;
                text3 = text6;
                text4 = text5;
                matched2 = matched4;
                item5 = item7;
                composer2.updateRememberedValue(action2);
                item6 = action2;
            }
            ConfigShareDialog.renderPanel((String) item4, text2, list5, map, text3, text4, matched2, (String) item5, (Function0) item6, action, true, null, false, null, null, null, null, null, null, null, null, HotmPlanSharingCodec.PlanRowComposables.INSTANCE.getPrimaryComposableLambda(), composer2, 196662 | 1879048192 & index << 21, 6, 48, 2095232);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmPlanSharingCodec.renderContent(list, callback, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderSectionAlt(RowScope rowScope, SharedHotmPlan sharedHotmPlan, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1779453534);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(rowScope) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(sharedHotmPlan) : composer2.changedInstance(sharedHotmPlan)) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Modifier modifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp = 1;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 48;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            String name = sharedHotmPlan.getName();
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(14);
            int index2 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(name, null, color, null, sp, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, body_medium_style, composer2, 24576, 24960, 110570);
            name = HotmTreePlannerView.resolveCountForHotmPlan(sharedHotmPlan.getPlan()) + " planned actions";
            body_medium_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
            sp = TextUnitKt.getSp(11);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(name, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, body_medium_style, composer2, 24576, 24576, 114666);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmPlanSharingCodec.renderContentAlt(rowScope, sharedHotmPlan, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final String resolveText(String str) {
        CharSequence text = StringsKt.take(StringsKt.trim(str).toString(), 40);
        Object obj;
        if (text.length() == 0) {
            obj = "Imported Plan";
        } else {
            obj = text;
        }
        return (String) obj;
    }

    private static final String resolveCustom(IntRef intRef, Set set) {
        String str;
        do {
            int idx = intRef.element++;
            str = "custom-" + idx;
        } while (!set.add(str));
        return str;
    }

    private static final String resolveText(Set set, String str) {
        String text = resolveText(str);
        if (set.add(text.toLowerCase(Locale.ROOT))) {
            return text;
        } else {
            int idx = 2;
            while (true) {
                String text2 = " (" + idx + ")";
                String text3 = StringsKt.trimEnd(StringsKt.take(text, RangesKt.coerceAtLeast(40 - text2.length(), 0))).toString() + text2;
                if (set.add(text3.toLowerCase(Locale.ROOT))) {
                    return text3;
                }
                idx++;
            }
        }
    }

    private static final List getItems(androidx.compose.runtime.State state) {
        return (List) state.getValue();
    }

    private static final List getItemsPrimary(androidx.compose.runtime.State state) {
        return (List) state.getValue();
    }

    public static final List resolveItems(List list, SnapshotStateMap snapshotStateMap) {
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
            list2.add((SharedHotmPlan) sharingEntry2.getData());
        }
        return (List) list2;
    }

    public static final Unit resolveStateHolder(androidx.compose.runtime.State state) {
        Object obj;
        try {
            obj = KotlinResultUtils.of(resolveNoHOTM(getItems(state)));
        } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
        }
        if (KotlinStdlib.resultIsSuccess(obj)) {
            String str = (String) obj;
            MinecraftAccessor.getInstance().keyboardHandler.setClipboard(str);
            NebulaChatLogger.processTextAlternate("HOTM Planner", "Exported " + getItems(state).size() + " HOTM plan(s) to clipboard");
        }
        Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
        if (ex != null) {
            Throwable ex2 = ex;
            String message = ex2.getMessage();
            if (message == null) {
                message = "unknown error";
            }
            NebulaChatLogger.processTextSecondary("HOTM Planner", "Failed to export: " + message);
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(HotmPlannerConfig hotmPlannerConfig, Function0 action, int idx, Composer composer, int changed) {
        renderSection(hotmPlannerConfig, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final List resolveItemsPrimary(List list, SnapshotStateMap snapshotStateMap) {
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
            list2.add((SharedHotmPlan) sharingEntry2.getData());
        }
        return (List) list2;
    }

    public static final Unit resolveHOTMPlanner(Function1 callback, androidx.compose.runtime.State state) {
        callback.invoke(getItemsPrimary(state));
        NebulaChatLogger.processTextAlternate("HOTM Planner", "Imported " + getItemsPrimary(state).size() + " HOTM plan(s)");
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(List list, Function1 callback, Function0 action, int idx, Composer composer, int changed) {
        renderSection(list, callback, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(RowScope rowScope, SharedHotmPlan sharedHotmPlan, int idx, Composer composer, int changed) {
        renderSectionAlt(rowScope, sharedHotmPlan, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final void renderSectionPrimary(RowScope rowScope, SharedHotmPlan sharedHotmPlan, Composer composer, int idx) {
        renderSectionAlt(rowScope, sharedHotmPlan, composer, idx);
    }

   public final static class PlanRowComposables {
      public static final HotmPlanSharingCodec.PlanRowComposables INSTANCE = new HotmPlanSharingCodec.PlanRowComposables();
      public static Function5 composableLambda = ComposableLambdaKt.composableLambdaInstance(766283709, false, ((kotlin.jvm.functions.Function5) (rowScope, sharingEntry, boolVal, composer, number) -> HotmPlanSharingCodec.PlanRowComposables.renderContent((androidx.compose.foundation.layout.RowScope) rowScope, (SharingEntry) sharingEntry, ((java.lang.Boolean) boolVal).booleanValue(), (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function5 primaryComposableLambda = ComposableLambdaKt.composableLambdaInstance(-978955331, false, ((kotlin.jvm.functions.Function5) (rowScope, sharingEntry, boolVal, composer, number) -> HotmPlanSharingCodec.PlanRowComposables.renderContentPrimary((androidx.compose.foundation.layout.RowScope) rowScope, (SharingEntry) sharingEntry, ((java.lang.Boolean) boolVal).booleanValue(), (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function5 getComposableLambda() {
         return composableLambda;
      }

      public final Function5 getPrimaryComposableLambda() {
         return primaryComposableLambda;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderContent(RowScope rowScope, SharingEntry sharingEntry, boolean flag, Composer composer, int idx) {
         int index = idx;
         if ((idx & 6) == 0) {
            index = idx | (composer.changed(rowScope) ? 4 : 2);
         }

         if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer.changed(sharingEntry) : composer.changedInstance(sharingEntry)) ? 32 : 16;
         }

         if (composer.shouldExecute((index & 1043) != 1042, index & 1)) {
            HotmPlanSharingCodec.renderSectionPrimary(rowScope, (SharedHotmPlan)sharingEntry.getData(), composer, 14 & index | HotmPlan.COMPOSE_STABILITY << 3);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderContentPrimary(RowScope rowScope, SharingEntry sharingEntry, boolean flag, Composer composer, int idx) {
         int index = idx;
         if ((idx & 6) == 0) {
            index = idx | (composer.changed(rowScope) ? 4 : 2);
         }

         if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer.changed(sharingEntry) : composer.changedInstance(sharingEntry)) ? 32 : 16;
         }

         if (composer.shouldExecute((index & 1043) != 1042, index & 1)) {
            HotmPlanSharingCodec.renderSectionPrimary(rowScope, (SharedHotmPlan)sharingEntry.getData(), composer, 14 & index | HotmPlan.COMPOSE_STABILITY << 3);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
