package zip.nebula.client.feature.dungeonutils.map;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.Regex;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.ClickEvent.Action;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.Style;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonsolvers.puzzle.DungeonPuzzleType;
import zip.nebula.client.feature.dungeonsolvers.puzzle.PuzzleCompletionState;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import net.minecraft.network.chat.FormattedText;
import zip.nebula.client.feature.dungeonutils.brush.BrushFeature;
import zip.nebula.client.feature.dungeonutils.qol.DungeonRuntimeFlags;
import zip.nebula.client.feature.dungeonutils.qol.DungeonTeamSummaryFormatter;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonCoordSyncHelper;
import zip.nebula.client.feature.dungeonutils.room.DungeonInfoPrinter;
import zip.nebula.client.feature.dungeonutils.room.DungeonPlayer;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCheckmark;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.room.DungeonTabTracker;
import zip.nebula.client.feature.dungeonutils.room.MimicDetectorFeature;
import zip.nebula.client.feature.dungeonutils.room.ScoreCalculationFeature;
import zip.nebula.client.feature.dungeonutils.room.UnknownDungeonRoom;
public final class DungeonScannerFeature implements FeatureBase {

    public static final DungeonScannerFeature INSTANCE = new DungeonScannerFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory dungeonScannerCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Dungeon Scanner", null, 2, null);

    public static final ToggleSetting printDungeonInfoSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Print Dungeon Info in Chat", null, null, null, 28, null);

    public static final ToggleSetting printTeamInfoSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Print Team Info in Chat After Dungeon End", null, null, null, 28, null);

    public static final Map entriesMap = new LinkedHashMap();

    public static final List entriesList = new ArrayList();

    public static final List items;

    public static final List secondaryItems;

    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.updateDungeonScanner();
    }

    @Subscribe
    private void onReceive(ChatEvent.Receive receive) {
        if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
            if ((Boolean) receive.getMessage().visit(new FormattedText.StyledContentConsumer() {
         @Override
         public java.util.Optional accept(Style style, java.lang.String str) {
            try {
               return DungeonScannerFeature.resolveOptional(style, str);
            } catch (Throwable _t) {
               throw KotlinResultUtils.sneakyThrow(_t);
            }
         }
      }, Style.EMPTY).orElse(false)) {
                DungeonScannerFeature.CannotRenameState.INSTANCE.setDungeonScanner(true);
                if (this.getPrintTeamInfo()) {
                    DungeonTeamSummaryFormatter.INSTANCE.updateSummaryFormatter();
                }
            } else {
                Iterable iterable = items;
                boolean matched;
                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                    matched = false;
                } else {
                    Iterator it = iterable.iterator();
                    matched = false;
                    while (it.hasNext()) {
                        Object obj = it.next();
                        Regex regex = (Regex) obj;
                        if (regex.matches(NebulaRuntime.parseTextSecondary(receive.getMessage().getString()))) {
                            matched = true;
                            break;
                        }
                    }
                }
                if (matched) {
                    int extraCount = DungeonScannerFeature.CannotRenameState.INSTANCE.getExtraCount();
                    DungeonScannerFeature.CannotRenameState.INSTANCE.setExtraCount(extraCount + 1);
                } else {
                    iterable = secondaryItems;
                    if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                        matched = false;
                    } else {
                        Iterator it2 = iterable.iterator();
                        matched = false;
                        while (it2.hasNext()) {
                            Object item = it2.next();
                            Regex regex2 = (Regex) item;
                            if (regex2.matches(NebulaRuntime.parseTextSecondary(receive.getMessage().getString()))) {
                                matched = true;
                                break;
                            }
                        }
                    }
                    if (matched) {
                        int extraCount2 = DungeonScannerFeature.CannotRenameState.INSTANCE.getExtraCount();
                        DungeonScannerFeature.CannotRenameState.INSTANCE.setExtraCount(extraCount2 + -1);
                    } else {
                        String text2 = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
                        if (Objects.equals(text2, "Starting in 4 seconds.")) {
                            DungeonPartyScanner.INSTANCE.updatePartyScannerSecondary();
                        } else if (Objects.equals(text2, "[NPC] Mort: Here, I found this map when I first entered the dungeon.")) {
                            DungeonPartyScanner.INSTANCE.updatePartyScannerFallback();
                            DungeonScannerFeature.CannotRenameState.INSTANCE.setSecondaryTimestamp(System.currentTimeMillis());
                        }
                    }
                }
            }
        }
    }

    public final DungeonPlayer getDungeonPlayer() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            List list = MobHeadTextureUtil.resolveItemsForPlayer(player);
            if (list != null) {
                for (String str : ((Iterable<java.lang.String>)(list))) {
                    DungeonPlayer dungeonPlayer = (DungeonPlayer) entriesMap.get(str);
                    if (dungeonPlayer != null) {
                        return dungeonPlayer;
                    }
                }
                return null;
            }
        }
        return null;
    }

    public final List getEntriesList() {
        return entriesList;
    }


    public static final Optional resolveOptional(Style style, String str) {
        ClickEvent clickEvent = style.getClickEvent();
        boolean flag;
        if (clickEvent != null) {
            ClickEvent clickEvent2 = clickEvent;
            flag = clickEvent2.action() == Action.RUN_COMMAND && Objects.equals(((RunCommand) clickEvent2).command(), "/showextrastats");
        } else {
            flag = false;
        }
        return flag ? Optional.of(true) : Optional.empty();
    }




    private boolean getPrintTeamInfo() {
        return (Boolean) printTeamInfoSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private boolean shouldScannerReady() {
        if (DungeonInfoPrinter.INSTANCE.isSecondaryActive() && !DungeonScannerFeature.CannotRenameState.INSTANCE.isActive()) {
            Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
            Integer[] intVals = new Integer[] { 6, 7 };
            if (NebulaRuntime.isPayloadAlt(secondaryUi, intVals)) {
                return true;
            }
        }
        return false;
    }

    public final boolean getPrintDungeonInfo() {
        return (Boolean) printDungeonInfoSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }


    @Override
    public SettingCategory getSettingCategory() {
        return dungeonScannerCategory;
    }











    public final Map getEntriesMap() {
        return entriesMap;
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(DungeonScannerFeature.class, "printDungeonInfo", "getPrintDungeonInfo()Z", 0), new PropertyReference1Impl(DungeonScannerFeature.class, "printTeamInfo", "getPrintTeamInfo()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        Regex[] regexs = new Regex[] { new Regex(".+ has obtained .+ Key!"), new Regex("A .+ Key was picked up!") };
        items = CollectionsKt.listOf(regexs);
        Regex[] regexs2 = new Regex[] { new Regex("The BLOOD DOOR has been opened!"), new Regex(".+ opened a WITHER door!") };
        secondaryItems = CollectionsKt.listOf(regexs2);
    }

    private void updateDungeonScanner() {
        DungeonCoordSyncHelper.INSTANCE.updateTimestamp();
        DungeonScannerFeature.CannotRenameState.INSTANCE.updateClientInterface();
        entriesMap.clear();
        entriesList.clear();
        DungeonTeamSummaryFormatter.INSTANCE.getEntriesMap().clear();
        DungeonMapCoordinateMapper.INSTANCE.setActive(false);
        DungeonMapCoordinateMapper.INSTANCE.setMapData(null);
        DungeonMapCoordinateMapper.INSTANCE.setSecondaryActive(false);
        DungeonPartyScanner.INSTANCE.setActive(false);
        DungeonInfoPrinter.INSTANCE.updateEnabledArray();
        DungeonTabTracker.INSTANCE.updateText();
    }


    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        if (SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && !DungeonBossPhaseTracker.INSTANCE.isActive() && BrushFeature.INSTANCE.getEnabled() && BrushFeature.INSTANCE.getGlobal()) {
            BrushFeature.INSTANCE.updateCountSecondary();
        }
        if (DungeonBossPhaseTracker.INSTANCE.isActive() && DungeonBossPhaseTracker.INSTANCE.getText() != null) {
            if (this.shouldScannerReady()) {
                if (MimicDetectorFeature.INSTANCE.getIntRange() != null) {
                    DungeonScannerFeature.CannotRenameState.INSTANCE.setActive(true);
                }
            }
            if (!DungeonMapCoordinateMapper.INSTANCE.isActive()) {
                DungeonMapCoordinateMapper.INSTANCE.setActive(DungeonMapCoordinateMapper.INSTANCE.isMapperReady());
            }
            if (DungeonMapCoordinateMapper.INSTANCE.isSecondaryActive()) {
                DungeonPartyScanner.INSTANCE.updatePartyScanner();
                DungeonMapCoordinateMapper.INSTANCE.setSecondaryActive(false);
            }
            Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
            Integer[] intVals = new Integer[] { 6, 7 };
            if (NebulaRuntime.isPayloadAlt(secondaryUi, intVals)) {
                MimicDetectorFeature.INSTANCE.updateTimestamp();
            }
            List dungeonTabEntries = TabListManager.INSTANCE.getDungeonTabEntries();
            if (dungeonTabEntries != null) {
                List list = dungeonTabEntries;
                DungeonPartyScanner.INSTANCE.setItems(list);
            }
            ScoreCalculationFeature.INSTANCE.updateScoreCalculation();
            if (DungeonInfoPrinter.INSTANCE.checkActive()) {
                DungeonInfoPrinter.INSTANCE.updateActive();
            }
            DungeonCoordSyncHelper.INSTANCE.updateCoordSync();
            if (BrushFeature.INSTANCE.getEnabled()) {
                BrushFeature.INSTANCE.updateCount();
            }
        }
    }

    public static final class CannotRenameState {

        public static final DungeonScannerFeature.CannotRenameState INSTANCE;

        public static final DungeonGridCell[] clientInterfaceArray;

        public static boolean dungeonScannerSetting;

        public static final LinkedHashMap printDungeonInfoSetting;

        public static long printTeamInfoSetting;

        public static long timestamp;

        public static int count;

        public static final Map entries;

        public static final Map secondaryEntries;

        public static String text;

        public static int secondaryCount;

        public static int altCount;

        public static int fallbackCount;

        public static boolean active;

        public static long secondaryTimestamp;

        public static int extraCount;

        public static int auxCount;

        public final void prunePrintDungeon(DungeonRoomNameUtil dungeonRoomNameUtil) {
            if (printDungeonInfoSetting.remove(dungeonRoomNameUtil.getUnknown(), dungeonRoomNameUtil)) {
                this.updatePrintTeam();
                this.updateTimestamp();
            }
        }

        public final long getPrintTeamInfo() {
            return printTeamInfoSetting;
        }

        public final PuzzleCompletionState resolveUnsolved(DungeonRoom dungeonRoom) {
            Object obj = null;
            DungeonPuzzleType dungeonPuzzleType = DungeonPuzzleType.Companion.computeDungeonPuzzleType(dungeonRoom.getData().getName());
            if (dungeonPuzzleType != null) {
                String labelPrimary = dungeonPuzzleType.getLabelPrimary();
                if (labelPrimary != null) {
                    String str = labelPrimary;
                    Iterable entries2 = secondaryEntries.entrySet();
                    Iterator it = entries2.iterator();
                    obj = null;
                    while (it.hasNext()) {
                            Object item = it.next();
                            Entry entry = (Entry) item;
                            if (!Objects.equals(((DungeonPuzzleType) entry.getKey()).getLabelPrimary(), str)) {
                                continue;
                            }
                            obj = item;
                            break;
                        }
                    return (Entry) obj != null ? (PuzzleCompletionState) ((Entry) obj).getValue() : null;
                }
            }
            return null;
        }

        public final Collection getPrintDungeon() {
            return printDungeonInfoSetting.values();
        }

        public final void setActive(boolean flag) {
            active = flag;
        }

        public final void recordPrintDungeon(DungeonRoomNameUtil dungeonRoomNameUtil) {
            if (printDungeonInfoSetting.get(dungeonRoomNameUtil.getUnknown()) != dungeonRoomNameUtil) {
                printDungeonInfoSetting.put(dungeonRoomNameUtil.getUnknown(), dungeonRoomNameUtil);
                this.updatePrintTeam();
                this.updateTimestamp();
            }
        }

        public final int getFallbackCount() {
            return fallbackCount;
        }

        public final void updateClientInterface() {
            KotlinReflectBridge.ArraysKt_fill$default(clientInterfaceArray, new UnknownDungeonRoom(0, 0), 0, 0, 6, null);
            dungeonScannerSetting = false;
            count = 0;
            printDungeonInfoSetting.clear();
            this.updatePrintTeam();
            this.updateTimestamp();
            entries.clear();
            secondaryEntries.clear();
            text = "";
            secondaryCount = 0;
            altCount = 0;
            fallbackCount = 0;
            active = false;
            secondaryTimestamp = 0L;
            extraCount = 0;
        }

        public final void setDungeonScanner(boolean flag) {
            dungeonScannerSetting = flag;
        }


        public final int getExtraCount() {
            return extraCount;
        }

        public final Map getSecondaryEntries() {
            return secondaryEntries;
        }

        public static int getAuxCount() {
            return auxCount;
        }

        public final void setText(String str) {
            text = str;
        }

        public final long getSecondaryTimestamp() {
            return secondaryTimestamp;
        }

        public final Map getEntries() {
            return entries;
        }

        public final int getSecondaryCount() {
            return secondaryCount;
        }

        public final long getTimestamp() {
            return timestamp;
        }

        public final void setSecondaryTimestamp(long longVal) {
            secondaryTimestamp = longVal;
        }

        public final Map getPrintDungeonInfo() {
            return printDungeonInfoSetting;
        }

        public static void setAuxCount(int idx) {
            auxCount = idx;
        }

        public final void updatePrintTeam() {
            int idx = ((int)(printTeamInfoSetting++));
        }

        public final void setAltCount(int idx) {
            altCount = idx;
        }

        public final DungeonGridCell[] getClientInterfaceArray() {
            return clientInterfaceArray;
        }

        static {
            if (getAuxCount() != 0) {
                setAuxCount(68);
            }
            INSTANCE = new DungeonScannerFeature.CannotRenameState();
            int idx = 0;
            DungeonGridCell[] dungeonGridCells;
            for (dungeonGridCells = new DungeonGridCell[121]; idx < 121; idx++) {
                dungeonGridCells[idx] = new UnknownDungeonRoom(0, 0);
            }
            clientInterfaceArray = dungeonGridCells;
            printDungeonInfoSetting = new LinkedHashMap();
            entries = new LinkedHashMap();
            secondaryEntries = new LinkedHashMap();
            text = "";
        }

        public final void pruneCannotRename(DungeonRoomNameUtil dungeonRoomNameUtil, String str) {
            if (!printDungeonInfoSetting.remove(str, dungeonRoomNameUtil)) {
                String text2 = "Cannot rename room '" + str + "' to '" + dungeonRoomNameUtil.getUnknown() + "': previous name is not registered to this room";
                throw new IllegalStateException(text2.toString());
            } else {
                this.recordPrintDungeon(dungeonRoomNameUtil);
            }
        }

        public final void setExtraCount(int idx) {
            extraCount = idx;
        }

        public final void setSecondaryCount(int idx) {
            secondaryCount = idx;
        }

        public final String getText() {
            return text;
        }

        public final boolean isActive() {
            return active;
        }

        public final void setFallbackCount(int idx) {
            fallbackCount = idx;
        }

        public final int getAltCount() {
            return altCount;
        }

        public final void setCount(int idx) {
            count = idx;
        }

        public final boolean isDungeonScanner() {
            return dungeonScannerSetting;
        }

        public final void recordSecondaryEntries(DungeonPuzzleType dungeonPuzzleType, PuzzleCompletionState puzzleCompletionState) {
            if (secondaryEntries.put(dungeonPuzzleType, puzzleCompletionState) != puzzleCompletionState) {
                DungeonGridCell[] dungeonGridCells = clientInterfaceArray;
                int idx = 0;
                for (int i = dungeonGridCells.length; idx < i; idx++) {
                    DungeonGridCell dungeonGridCell = dungeonGridCells[idx];
                    if (dungeonGridCell instanceof DungeonRoom) {
                        DungeonPuzzleType dungeonPuzzleType2 = DungeonPuzzleType.Companion.computeDungeonPuzzleType(((DungeonRoom) dungeonGridCell).getData().getName());
                        if (Objects.equals(dungeonPuzzleType2 != null ? dungeonPuzzleType2.getLabelPrimary() : null, dungeonPuzzleType.getLabelPrimary())) {
                            DungeonRoom dungeonRoom = (DungeonRoom) dungeonGridCell;
                            DungeonRoomCheckmark dungeonRoomCheckmark;
                            if (puzzleCompletionState == PuzzleCompletionState.FAILED && ((DungeonRoom) dungeonGridCell).getCheckmark().ordinal() > DungeonRoomCheckmark.FAILED.ordinal()) {
                                dungeonRoomCheckmark = DungeonRoomCheckmark.FAILED;
                            } else {
                                if (puzzleCompletionState != PuzzleCompletionState.UNSOLVED || ((DungeonRoom) dungeonGridCell).getCheckmark() != DungeonRoomCheckmark.FAILED) {
                                    continue;
                                }
                                dungeonRoomCheckmark = DungeonRoomCheckmark.DISCOVERED;
                            }
                            dungeonRoom.setCheckmark(dungeonRoomCheckmark);
                            DungeonRuntimeFlags.INSTANCE.setActive(true);
                        }
                    }
                }
            }
        }

        public final void updateTimestamp() {
            int idx = ((int)(timestamp++));
        }
    }
}
