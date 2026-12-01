package zip.nebula.client.feature.dungeonutils.room;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.feature.dungeonutils.map.DungeonDoor;
import zip.nebula.client.feature.dungeonutils.map.DungeonDoorType;
import zip.nebula.client.feature.dungeonutils.map.DungeonGridCell;
import zip.nebula.client.feature.dungeonutils.map.DungeonMainPathResolver;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
public final class DungeonSplitsFeature implements FeatureBase {

    public static final DungeonSplitsFeature INSTANCE = new DungeonSplitsFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory dungeonSplitsCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Dungeon Splits", null, 2, null);

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Split Detection", null, null, null, 28, null);

    public static final ToggleSetting showOutlinesSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Split Outlines", null, ((kotlin.jvm.functions.Function0) DungeonSplitsFeature::shouldSplitsReadyAlt), null, 20, null);

    public static final ToggleSetting autoRoutesSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Continue Split Routes", "After an end node, runs the remaining rooms toward the main path. Stops at the split boundary.", ((kotlin.jvm.functions.Function0) DungeonSplitsFeature::shouldSplitsReadyAuxiliary), null, 16, null);

    public static final ToggleSetting skipUnclearedSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Skip Uncleared Rooms", "Applies to automatic and manual room queues. Only enters rooms with a white or green checkmark.", null, null, 24, null);

    public static final ColorSetting branchColorSetting = FeatureBase.colorSettingWithDefaults(INSTANCE, new Color(85, 220, 255), "Current Split Color", null, ((kotlin.jvm.functions.Function0) DungeonSplitsFeature::shouldSplitsReady), null, 20, null);

    public static final ColorSetting mainBranchColorSetting = FeatureBase.colorSettingWithDefaults(INSTANCE, new Color(255, 125, 100), "Main Branch Color", null, ((kotlin.jvm.functions.Function0) DungeonSplitsFeature::shouldSplitsReadyFallback), null, 20, null);

    public static final ColorSetting siblingColorSetting = FeatureBase.colorSettingWithDefaults(INSTANCE, new Color(255, 205, 85), "Same Depth Color", null, ((kotlin.jvm.functions.Function0) DungeonSplitsFeature::shouldSplitsReadyExtra), null, 20, null);

    public static final ColorSetting nextColorSetting = FeatureBase.colorSettingWithDefaults(INSTANCE, new Color(180, 110, 255), "Next Rooms Color", null, ((kotlin.jvm.functions.Function0) DungeonSplitsFeature::shouldSplitsReadySecondary), null, 20, null);

    public static DungeonMainPathResolver.Split entry;

    public static DungeonMainPathResolver dungeonMainPath;

    public static long TIMESTAMP = -1L;

    public static Integer count;

    public static final int resolveCount(Pair pair) {
        int idx = ((Number) pair.component1()).intValue();
        int index = ((Number) pair.component2()).intValue();
        return idx + index * 11;
    }

    public final DungeonMainPathResolver getDungeonMainPath() {
        return dungeonMainPath;
    }

    private DungeonMainPathResolver resolveDungeonMain() {
        Integer intVal = null;
        List list = CollectionsKt.toList(DungeonScannerFeature.CannotRenameState.INSTANCE.getPrintDungeon());
        Iterable iterable = list;
        LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16));
        Map map2 = map;
        for (Object item : iterable) {
            DungeonRoomNameUtil dungeonRoomNameUtil = (DungeonRoomNameUtil) item;
            Integer intVal2 = this.resolveCountAlt(dungeonRoomNameUtil);
            map2.put(item, intVal2);
        }
        Map map3 = map2;
        DungeonGridCell[] clientInterfaceArray = DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray();
        LinkedHashSet set = new LinkedHashSet();
        LinkedHashSet set2 = new LinkedHashSet();
        Set set3 = new LinkedHashSet();
        int idx = 0;
        for (int i = clientInterfaceArray.length; idx < i; idx++) {
            DungeonGridCell dungeonGridCell = clientInterfaceArray[idx];
            if (dungeonGridCell instanceof DungeonDoor) {
                int index = idx % 11;
                int index2 = idx / 11;
                List list2;
                if (index % 2 == 1 && index2 % 2 == 0) {
                    Integer[] intVals = new Integer[] { idx - 1, idx + 1 };
                    list2 = CollectionsKt.listOf(intVals);
                } else {
                    if (index % 2 != 0 || index2 % 2 != 1) {
                        continue;
                    }
                    Integer[] intVals2 = new Integer[] { idx - 11, idx + 11 };
                    list2 = CollectionsKt.listOf(intVals2);
                }
                List list3 = list2;
                Iterable iterable2 = list3;
                Collection list4 = new ArrayList();
                for (Object item2 : iterable2) {
                    label282: {
                        int index3 = ((Number) item2).intValue();
                        Object orNull = ArraysKt.getOrNull(clientInterfaceArray, index3);
                        DungeonRoom dungeonRoom = orNull instanceof DungeonRoom ? (DungeonRoom) orNull : null;
                        if (orNull instanceof DungeonRoom) {
                            DungeonRoomNameUtil unknown = dungeonRoom.getUnknown();
                            if (unknown != null) {
                                DungeonRoomNameUtil dungeonRoomNameUtil2 = unknown;
                                intVal = (Integer) map3.get(dungeonRoomNameUtil2);
                                break label282;
                            }
                        }
                        intVal = null;
                    }
                    if (intVal != null) {
                        Integer intVal3 = intVal;
                        list4.add(intVal3);
                    }
                }
                List list5 = (List) list4;
                if (list5.size() == 2) {
                    Pair pair = TuplesKt.to(list5.get(0), list5.get(1));
                    set.add(pair);
                    if (((DungeonDoor) dungeonGridCell).getType() == DungeonDoorType.WITHER || ((DungeonDoor) dungeonGridCell).getType() == DungeonDoorType.BLOOD) {
                        set2.add(pair);
                    }
                } else {
                    set3.addAll(list5);
                }
            }
        }
        Iterable iterable3 = list;
        int index4 = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable3, 10)), 16);
        Map map4 = new LinkedHashMap(index4);
        for (Object item3 : iterable3) {
            DungeonRoomNameUtil dungeonRoomNameUtil3 = (DungeonRoomNameUtil) item3;
            int index5 = ((Number) MapsKt.getValue(map3, dungeonRoomNameUtil3)).intValue();
            Iterable items = dungeonRoomNameUtil3.getItems();
            boolean flag = false;
            Collection list6 = new ArrayList();
            for (Object item4 : items) {
                Pair pair2 = (Pair) item4;
                DungeonRoom dungeonRoom2 = (DungeonRoom) pair2.component1();
                if (!dungeonRoom2.isEnabled()) {
                    list6.add(item4);
                }
            }
            boolean matched;
            label252: {
                List list7 = (List) list6;
                boolean matched2 = dungeonRoomNameUtil3.getRoom().getData().getCount() > 0 && list7.size() == dungeonRoomNameUtil3.getRoom().getData().getCount();
                if (matched2 && !set3.contains(index5)) {
                    Iterable iterable4 = list7;
                    if (iterable4 instanceof Collection && ((Collection) iterable4).isEmpty()) {
                        matched = true;
                    } else {
                        Iterator it = iterable4.iterator();
                        while (true) {
                            if (!it.hasNext()) {
                                matched = true;
                                break;
                            }
                            Object obj = it.next();
                            Pair pair3 = (Pair) obj;
                            Pair pair4 = (Pair) pair3.component2();
                            Pair[] pairs = new Pair[] { TuplesKt.to(1, 0), TuplesKt.to(-1, 0), TuplesKt.to(0, 1), TuplesKt.to(0, -1) };
                            Iterable iterable5 = CollectionsKt.listOf(pairs);
                            if (iterable5 instanceof Collection && ((Collection) iterable5).isEmpty()) {
                                matched = true;
                            } else {
                                label329: {
                                    for (Object item5 : iterable5) {
                                        Pair pair5 = (Pair) item5;
                                        int index6 = ((Number) pair5.component1()).intValue();
                                        int index7 = ((Number) pair5.component2()).intValue();
                                        int index8 = ((Number) pair4.getFirst()).intValue() + index6;
                                        int index9 = ((Number) pair4.getSecond()).intValue() + index7;
                                        int index10 = index8 + index9 * 11;
                                        if (((0 <= index8) && (index8 < 11)) && ((0 <= index9) && (index9 < 11)) && clientInterfaceArray[index10] instanceof UnknownDungeonRoom && !DungeonInfoPrinter.INSTANCE.shouldEnabledArray(index10)) {
                                            matched = false;
                                            break label329;
                                        }
                                    }
                                    matched = true;
                                }
                            }
                            if (!matched) {
                                matched = false;
                                break;
                            }
                        }
                    }
                    if (matched) {
                        matched = true;
                        break label252;
                    }
                }
                matched = false;
            }
            flag = matched;
            DungeonRoomCategory type = dungeonRoomNameUtil3.getRoom().getData().getType();
            boolean matched3 = type == DungeonRoomCategory.PUZZLE || type == DungeonRoomCategory.TRAP;
            Pair pair6 = TuplesKt.to(index5, new DungeonMainPathResolver.Room(matched3, flag));
            map4.put(pair6.getFirst(), pair6.getSecond());
        }
        Collection collection = set;
        Iterable iterable6 = list;
        Collection collection2 = collection;
        Object item6 = null;
        boolean matched4 = false;
        Iterator it2 = iterable6.iterator();
        Object item7;
        while (true) {
            if (!it2.hasNext()) {
                item7 = !matched4 ? null : item6;
                break;
            }
            Object item8 = it2.next();
            DungeonRoomNameUtil dungeonRoomNameUtil4 = (DungeonRoomNameUtil) item8;
            if (dungeonRoomNameUtil4.getRoom().getData().getType() == DungeonRoomCategory.ENTRANCE) {
                if (matched4) {
                    item7 = null;
                    break;
                }
                item6 = item8;
                matched4 = true;
            }
        }
        Object item9 = item7;
        item7 = map4;
        collection = collection2;
        DungeonRoomNameUtil dungeonRoomNameUtil5 = (DungeonRoomNameUtil) item9;
        Integer intVal4;
        if ((DungeonRoomNameUtil) item9 != null) {
            DungeonRoomNameUtil dungeonRoomNameUtil6 = dungeonRoomNameUtil5;
            item9 = (Integer) map3.get(dungeonRoomNameUtil6);
            item7 = map4;
            collection = collection2;
            intVal4 = (Integer) item9;
        } else {
            intVal4 = null;
        }
        Iterable iterable7 = list;
        item9 = intVal4;
        collection2 = collection;
        Map map5 = (Map) item7;
        item6 = null;
        boolean matched5 = false;
        Iterator it3 = iterable7.iterator();
        while (true) {
            if (!it3.hasNext()) {
                item7 = !matched5 ? null : item6;
                break;
            }
            Object item10 = it3.next();
            DungeonRoomNameUtil dungeonRoomNameUtil7 = (DungeonRoomNameUtil) item10;
            if (dungeonRoomNameUtil7.getRoom().getData().getType() == DungeonRoomCategory.BLOOD) {
                if (matched5) {
                    item7 = null;
                    break;
                }
                item6 = item10;
                matched5 = true;
            }
        }
        Object item11 = item7;
        item7 = map5;
        collection = collection2;
        Integer intVal5 = (Integer) item9;
        DungeonRoomNameUtil dungeonRoomNameUtil8 = (DungeonRoomNameUtil) item11;
        Integer intVal6;
        if ((DungeonRoomNameUtil) item11 != null) {
            DungeonRoomNameUtil dungeonRoomNameUtil9 = dungeonRoomNameUtil8;
            item11 = (Integer) map3.get(dungeonRoomNameUtil9);
            item7 = map5;
            collection = collection2;
            intVal5 = (Integer) item9;
            intVal6 = (Integer) item11;
        } else {
            intVal6 = null;
        }
        Collection collection3 = set2;
        Integer intVal7 = intVal6;
        Integer intVal8 = intVal5;
        Collection collection4 = collection;
        Map map6 = (Map) item7;
        return new DungeonMainPathResolver(map6, collection4, intVal8, intVal7, collection3);
    }

    public static final boolean shouldSplitsReady() {
        return !INSTANCE.getEnabled() || !INSTANCE.getShowOutlines();
    }

    public final int resolveCountAlt(DungeonRoomNameUtil dungeonRoomNameUtil) {
        Integer intVal = SequencesKt.minOrNull((Sequence<Integer>) SequencesKt.map(SequencesKt.filter(SequencesKt.map(CollectionsKt.asSequence(dungeonRoomNameUtil.getItems()), ((kotlin.jvm.functions.Function1) pair -> DungeonSplitsFeature.resolvePair((kotlin.Pair) pair))), ((kotlin.jvm.functions.Function1) pair -> DungeonSplitsFeature.canHandlePair((kotlin.Pair) pair))), ((kotlin.jvm.functions.Function1) pair -> DungeonSplitsFeature.resolveCount((kotlin.Pair) pair))));
        return intVal != null ? intVal : ((Number) dungeonRoomNameUtil.getPair().getFirst()).intValue() + ((Number) dungeonRoomNameUtil.getPair().getSecond()).intValue() * 11;
    }

    public final Color resolveColor(DungeonRoomNameUtil dungeonRoomNameUtil) {
        if (this.getEnabled() && this.getShowOutlines()) {
            int idx = this.resolveCountAlt(dungeonRoomNameUtil);
            DungeonMainPathResolver dungeonMainPathResolver = dungeonMainPath;
            if ((dungeonMainPathResolver != null ? dungeonMainPathResolver.getText() : null) == null) {
                Set set = dungeonMainPathResolver != null ? dungeonMainPathResolver.getOrderedSet() : null;
                if (set == null) {
                    set = SetsKt.emptySet();
                }
                if (set.contains(idx)) {
                    return this.getMainBranchColor();
                }
            }
            if (entry == null) {
                return null;
            } else {
                DungeonMainPathResolver.Split split = entry;
                return split.getBranch().contains(idx) ? this.getBranchColor() : (split.getSiblings().contains(idx) ? this.getSiblingColor() : (split.getNext().contains(idx) ? this.getNextColor() : null));
            }
        } else {
            return null;
        }
    }

    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.updateDungeonMain();
    }


    public final DungeonRoomNameUtil resolveEntry(int idx) {
        Object orNull = ArraysKt.getOrNull(DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray(), idx);
        return orNull instanceof DungeonRoom ? (orNull instanceof DungeonRoom ? (DungeonRoom) orNull : null).getUnknown() : null;
    }

    public static final boolean shouldSplitsReadySecondary() {
        return !INSTANCE.getEnabled() || !INSTANCE.getShowOutlines();
    }

    public static final boolean canHandlePair(Pair pair) {
        int idx = ((Number) pair.component1()).intValue();
        int index = ((Number) pair.component2()).intValue();
        return idx % 2 == 0 && index % 2 == 0;
    }

    public static final boolean canHandlePairSecondary(Pair pair) {
        return !((DungeonRoom) pair.getFirst()).isEnabled();
    }


    public final boolean getSkipUncleared() {
        return (Boolean) skipUnclearedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }



    public static final boolean shouldSplitsReadyAlt() {
        return !INSTANCE.getEnabled();
    }

    public final boolean canHandleEntry(DungeonRoomNameUtil dungeonRoomNameUtil) {
        RoomData data = dungeonRoomNameUtil.getRoom().getData();
        return (data.getType() == DungeonRoomCategory.NORMAL || data.getType() == DungeonRoomCategory.RARE) && data.getSecrets() > 0 && !dungeonRoomNameUtil.getUnknown().startsWith("Unknown");
    }

    public final boolean getShowOutlines() {
        return (Boolean) showOutlinesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public final void updateDungeonMain() {
        dungeonMainPath = null;
        entry = null;
        TIMESTAMP = -1L;
        count = null;
    }

    public final boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }


    public static final DungeonRoomCheckmark resolveGreen(Pair pair) {
        return ((DungeonRoom) pair.getFirst()).getCheckmark();
    }

    public static final Pair resolvePair(Pair pair) {
        return (Pair) pair.getSecond();
    }

    public final DungeonRoomCheckmark resolveGreenAlt(DungeonRoomNameUtil dungeonRoomNameUtil) {
        Sequence sequence = SequencesKt.map(SequencesKt.filter(CollectionsKt.asSequence(dungeonRoomNameUtil.getItems()), ((kotlin.jvm.functions.Function1) pair -> DungeonSplitsFeature.canHandlePairSecondary((kotlin.Pair) pair))), ((kotlin.jvm.functions.Function1) pair -> DungeonSplitsFeature.resolveGreen((kotlin.Pair) pair)));
        Iterator it = sequence.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item = it.next();
            if (!it.hasNext()) {
                obj = (DungeonRoomCheckmark) item;
            } else {
                DungeonRoomCheckmark dungeonRoomCheckmark = (DungeonRoomCheckmark) item;
                int idx = dungeonRoomCheckmark.ordinal();
                do {
                    Object item2 = it.next();
                    DungeonRoomCheckmark dungeonRoomCheckmark2 = (DungeonRoomCheckmark) item2;
                    int index = dungeonRoomCheckmark2.ordinal();
                    if (idx > index) {
                        item = item2;
                        idx = index;
                    }
                } while (it.hasNext());
                obj = (DungeonRoomCheckmark) item;
            }
        }
        if (obj == null) {
            obj = dungeonRoomNameUtil.getRoom().getCheckmark();
        }
        return ((DungeonRoomCheckmark)(obj));
    }

    @Override
    public SettingCategory getSettingCategory() {
        return dungeonSplitsCategory;
    }











    @Subscribe(priority = -2147483638)
    private void onStart(ClientTickEvent.Start start) {
        this.updateDungeonSplits();
    }

    public final DungeonMainPathResolver.Split getEntry() {
        return entry;
    }

    public static final boolean shouldSplitsReadyFallback() {
        return !INSTANCE.getEnabled() || !INSTANCE.getShowOutlines();
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(DungeonSplitsFeature.class, "enabled", "getEnabled()Z", 0), new PropertyReference1Impl(DungeonSplitsFeature.class, "showOutlines", "getShowOutlines()Z", 0), new PropertyReference1Impl(DungeonSplitsFeature.class, "autoRoutes", "getAutoRoutes()Z", 0), new PropertyReference1Impl(DungeonSplitsFeature.class, "skipUncleared", "getSkipUncleared()Z", 0), new PropertyReference1Impl(DungeonSplitsFeature.class, "branchColor", "getBranchColor()Ljava/awt/Color;", 0), new PropertyReference1Impl(DungeonSplitsFeature.class, "mainBranchColor", "getMainBranchColor()Ljava/awt/Color;", 0), new PropertyReference1Impl(DungeonSplitsFeature.class, "siblingColor", "getSiblingColor()Ljava/awt/Color;", 0), new PropertyReference1Impl(DungeonSplitsFeature.class, "nextColor", "getNextColor()Ljava/awt/Color;", 0) };
        DELEGATED_PROPERTIES = kPropertys;
    }

    public final void updateDungeonSplits() {
        if (this.getEnabled() && DungeonBossPhaseTracker.INSTANCE.isActive() && !DungeonBossPhaseTracker.INSTANCE.isSecondaryActive() && !DungeonScannerFeature.CannotRenameState.INSTANCE.isDungeonScanner()) {
            DungeonRoomNameUtil entryAlt = this.getEntryAlt();
            Integer intVal;
            if (entryAlt != null) {
                DungeonRoomNameUtil dungeonRoomNameUtil = entryAlt;
                intVal = this.resolveCountAlt(dungeonRoomNameUtil);
            } else {
                intVal = null;
            }
            Integer intVal2 = intVal;
            long timestamp = DungeonScannerFeature.CannotRenameState.INSTANCE.getTimestamp();
            boolean flag = timestamp != TIMESTAMP;
            if (flag) {
                dungeonMainPath = this.resolveDungeonMain();
                TIMESTAMP = timestamp;
            }
            if (flag || !Objects.equals(intVal2, count)) {
                count = intVal2;
                DungeonMainPathResolver.Split split;
                if (intVal2 != null) {
                    int idx = intVal2.intValue();
                    split = dungeonMainPath != null ? dungeonMainPath.extractText(idx) : null;
                } else {
                    split = null;
                }
                entry = split;
            }
        } else {
            this.updateDungeonMain();
        }
    }

    public final Color getBranchColor() {
        return (Color) branchColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    public static final boolean shouldSplitsReadyExtra() {
        return !INSTANCE.getEnabled() || !INSTANCE.getShowOutlines();
    }

    public final Color getMainBranchColor() {
        return (Color) mainBranchColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    public final Color getNextColor() {
        return (Color) nextColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    public static final boolean shouldSplitsReadyAuxiliary() {
        return !INSTANCE.getEnabled();
    }

    public final DungeonRoomNameUtil getEntryAlt() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            BlockPos pos = player.blockPosition();
            if (pos != null) {
                BlockPos pos2 = pos;
                DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(pos2);
                if (dungeonRoom != null) {
                    return dungeonRoom.getUnknown();
                }
            }
        }
        return null;
    }

    public final boolean getAutoRoutes() {
        return (Boolean) autoRoutesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    public final Color getSiblingColor() {
        return (Color) siblingColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

}
