package zip.nebula.client.feature.dungeonutils.map;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.optionals.OptionalsKt;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.dungeonutils.qol.DungeonRuntimeFlags;
import zip.nebula.client.feature.dungeonutils.qol.DungeonTeamSummaryFormatter;
import zip.nebula.client.feature.dungeonutils.room.DungeonPlayer;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCategory;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCheckmark;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.room.DungeonTabTracker;
import zip.nebula.client.feature.dungeonutils.room.RoomData;
import zip.nebula.client.feature.dungeonutils.room.UnknownDungeonRoom;
public final class DungeonPartyScanner {

    public static final DungeonPartyScanner INSTANCE = new DungeonPartyScanner();

    public static boolean active;

    public static final Regex MATCH_PATTERN = new Regex("^\\[[^]]+]\\s+(?:\\[[^]]+]\\s+)*(\\w{1,16})(?:\\s+.*?)?\\s+\\((Archer|Berserk|Healer|Mage|Tank|DEAD)(?:\\s+[^)]*)?\\)\\s*$");

    public static final Regex ALT_MATCH_PATTERN = new Regex("\u00a7([0-9a-f])", RegexOption.IGNORE_CASE);

    public static List items;

    public static List entriesList = CollectionsKt.emptyList();

    public final void setItems(List list) {
        Pair pair = null;
        List list2 = this.resolveItems(list);
        if (!list2.isEmpty()) {
            this.processItems(list2);
            long val = System.currentTimeMillis() - DungeonScannerFeature.CannotRenameState.INSTANCE.getSecondaryTimestamp();
            int idx = 0;
            LocalPlayer player = MinecraftAccessor.getInstance().player;
            Iterable iterable = list2;
            for (Object item : iterable) {
                DungeonPartyScanner.TabPlayer tabPlayer = (DungeonPartyScanner.TabPlayer) item;
                String nameComponent = tabPlayer.getNameComponent();
                String dungeonClass = tabPlayer.getDungeonClass();
                Object dungeonPlayer = DungeonScannerFeature.INSTANCE.getEntriesMap().get(nameComponent);
                if (dungeonPlayer != null) {
                    DungeonPlayer dungeonPlayer2 = ((DungeonPlayer) dungeonPlayer);
                    dungeonPlayer2.setExtraEnabled(((player != null) && (MobHeadTextureUtil.matchesPlayerPrimary(player, nameComponent))));
                    boolean flag = Objects.equals(dungeonClass, "DEAD");
                    if (flag && !dungeonPlayer2.isFallbackEnabled()) {
                        int count = dungeonPlayer2.getCount();
                        dungeonPlayer2.setCount(count + 1);
                    }
                    dungeonPlayer2.setFallbackEnabled(flag);
                    if (dungeonPlayer2.isFallbackEnabled()) {
                        dungeonPlayer2.setSecondaryText("");
                    } else {
                        dungeonPlayer2.setSecondaryText(dungeonPlayer2.isExtraEnabled() ? "icon-" + DungeonScannerFeature.INSTANCE.getEntriesMap().size() : "icon-" + idx);
                        if (!dungeonPlayer2.isExtraEnabled()) {
                            idx++;
                        }
                        if (val > 1000L) {
                            Iterable entries = DungeonPlayer.ArcherKind.getEntries();
                            Iterator it = entries.iterator();
                            dungeonPlayer = null;
                            while (it.hasNext()) {
                                    Object obj = it.next();
                                    DungeonPlayer.ArcherKind archerKind = (DungeonPlayer.ArcherKind) obj;
                                    if (!Objects.equals(archerKind.name(), dungeonClass)) {
                                        continue;
                                    }
                                    dungeonPlayer = obj;
                                    break;
                                }
                            Object archerKind2 = (dungeonPlayer);
                            if ((DungeonPlayer.ArcherKind)(dungeonPlayer) == null) {
                                archerKind2 = DungeonPlayer.ArcherKind.EMPTY;
                            }
                            dungeonPlayer2.setEntry(((DungeonPlayer.ArcherKind) archerKind2));
                        }
                    }
                    if (!dungeonPlayer2.isSecondaryEnabled()) {
                        Iterable iterable2 = MinecraftAccessor.getLevel().players();
                        Iterator it2 = iterable2.iterator();
                        dungeonPlayer = null;
                        while (it2.hasNext()) {
                                Object item3 = it2.next();
                                AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer) item3;
                                if (!Objects.equals(abstractClientPlayer.getGameProfile().name(), nameComponent)) {
                                    continue;
                                }
                                dungeonPlayer = item3;
                                break;
                            }
                        Object abstractClientPlayer2 = (dungeonPlayer);
                        if ((AbstractClientPlayer)(dungeonPlayer) != null) {
                            AbstractClientPlayer abstractClientPlayer3 = ((AbstractClientPlayer) abstractClientPlayer2);
                            dungeonPlayer2.setAltEnabled(abstractClientPlayer3);
                        }
                    }
                    String dead = dungeonPlayer2.getDead();
                    if (!Objects.equals(dead, "Error") || val > 1000L) {
                        if (Objects.equals(dungeonPlayer2.getFallbackText(), "")) {
                            dungeonPlayer2.setFallbackText(dead);
                        } else if (!Objects.equals(dungeonPlayer2.getFallbackText(), dead)) {
                            dungeonPlayer2.getItems().add(new Pair(val - dungeonPlayer2.getTimestamp(), dungeonPlayer2.getFallbackText()));
                            dungeonPlayer2.setTimestamp(val);
                            dungeonPlayer2.setFallbackText(dead);
                        }
                    }
                }
            }
            List list3;
            label203: {
                MapItemSavedData mapData = DungeonMapCoordinateMapper.INSTANCE.getMapData();
                if (mapData != null) {
                    Iterable decorations = mapData.getDecorations();
                    if (decorations != null) {
                        list3 = CollectionsKt.toList(decorations);
                        break label203;
                    }
                }
                list3 = null;
            }
            if (list3 == null) {
                list3 = CollectionsKt.emptyList();
            }
            List list4 = list3;
            Iterable iterable3 = list4;
            Collection list5 = new ArrayList();
            for (Object item2 : iterable3) {
                label195: {
                    MapDecoration mapDecoration = (MapDecoration) item2;
                    Component orNull = (Component) OptionalsKt.getOrNull(mapDecoration.name());
                    if (orNull != null) {
                        String text = orNull.getString();
                        if (text != null) {
                            String str = text;
                            pair = TuplesKt.to(str, mapDecoration);
                            break label195;
                        }
                    }
                    pair = null;
                }
                if (pair != null) {
                    Pair pair2 = pair;
                    list5.add(pair2);
                }
            }
            Map map = MapsKt.toMap((List) list5);
            Map entriesMap = DungeonScannerFeature.INSTANCE.getEntriesMap();
            for (Entry entry : ((Iterable<java.util.Map.Entry>)(entriesMap.entrySet()))) {
                String key = (String) entry.getKey();
                DungeonPlayer value = (DungeonPlayer) entry.getValue();
                LocalPlayer player2 = MinecraftAccessor.getInstance().player;
                if (player2 != null) {
                    LocalPlayer player3 = player2;
                    value.setExtraEnabled(MobHeadTextureUtil.matchesPlayerPrimary(player3, key));
                    if (value.isExtraEnabled()) {
                        value.updateEnabled(DungeonMapCoordinateMapper.INSTANCE.resolveAmountSecondary(player3.getX()), DungeonMapCoordinateMapper.INSTANCE.resolveAmount(player3.getZ()), player3.getYRot(), 0, false);
                    } else if (!value.isFallbackEnabled() && value.getSecondaryText().length() != 0) {
                        ClientLevel level = MinecraftAccessor.getLevel();
                        if (level != null) {
                            list3 = level.players();
                            if (list3 != null) {
                                Iterable iterable4 = list3;
                                Iterator it3 = iterable4.iterator();
                                list3 = null;
                                while (it3.hasNext()) {
                                    Object item4 = it3.next();
                                    AbstractClientPlayer abstractClientPlayer4 = (AbstractClientPlayer) item4;
                                    if (Objects.equals(abstractClientPlayer4.getGameProfile().name(), key)) {
                                        list3 = (List) item4;
                                        break;
                                    }
                                }
                                AbstractClientPlayer abstractClientPlayer5 = (AbstractClientPlayer) list3;
                                if ((AbstractClientPlayer) list3 != null) {
                                    AbstractClientPlayer abstractClientPlayer6 = abstractClientPlayer5;
                                    value.updateEnabled(DungeonMapCoordinateMapper.INSTANCE.resolveAmountSecondary(abstractClientPlayer6.getX()), DungeonMapCoordinateMapper.INSTANCE.resolveAmount(abstractClientPlayer6.getZ()), abstractClientPlayer6.getYRot(), DungeonMapHudFeature.INSTANCE.getMovementSmoothing().intValue(), true);
                                    continue;
                                }
                            }
                        }
                        Integer parsedInt = StringsKt.toIntOrNull(StringsKt.substringAfter(value.getSecondaryText(), "icon-", ""));
                        MapDecoration mapDecoration2 = (MapDecoration) map.get(value.getSecondaryText());
                        if (mapDecoration2 == null) {
                            mapDecoration2 = parsedInt != null ? (MapDecoration) CollectionsKt.getOrNull(list4, parsedInt) : null;
                        }
                        MapDecoration mapDecoration3 = mapDecoration2;
                        if (mapDecoration3 != null) {
                            value.updateEnabled((float) DungeonMapCoordinateMapper.INSTANCE.resolveCountSecondary(mapDecoration3), (float) DungeonMapCoordinateMapper.INSTANCE.resolveCount(mapDecoration3), DungeonMapCoordinateMapper.INSTANCE.resolveFactor(mapDecoration3), DungeonMapHudFeature.INSTANCE.getMovementSmoothing().intValue(), true);
                        }
                    }
                }
            }
        }
    }

    private List resolveItems(int idx, int offset) {
        DungeonGridCell dungeonGridCell = DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray()[offset * 11 + idx];
        if (!(dungeonGridCell instanceof DungeonRoom)) {
            return CollectionsKt.emptyList();
        } else {
            Pair[] pairs = new Pair[] { new Pair(0, 1), new Pair(1, 0), new Pair(0, -1), new Pair(-1, 0) };
            List list = CollectionsKt.listOf(pairs);
            List list2 = new ArrayList();
            Pair[] pairs2 = new Pair[] { new Pair(idx, offset) };
            List list3 = CollectionsKt.mutableListOf(pairs2);
            while (!list3.isEmpty()) {
                Pair pair = (Pair) list3.removeFirst();
                if (!list2.contains(pair)) {
                    list2.add(pair);
                    Iterable iterable = list;
                    for (Object item : iterable) {
                        Pair pair2 = (Pair) item;
                        int index = ((Number) pair.getFirst()).intValue() + ((Number) pair2.getFirst()).intValue();
                        int index2 = ((Number) pair.getSecond()).intValue() + ((Number) pair2.getSecond()).intValue();
                        if (((0 <= index) && (index < 11)) && ((0 <= index2) && (index2 < 11)) && DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray()[index2 * 11 + index] instanceof DungeonRoom) {
                            list3.add(new Pair(index, index2));
                        }
                    }
                }
            }
            return list2;
        }
    }

    private void processItems(List list) {
        if (!list.isEmpty()) {
            Iterable iterable = list;
            Collection set = new LinkedHashSet();
            int idx = 0;
            for (Object item : iterable) {
                DungeonPartyScanner.TabPlayer tabPlayer = (DungeonPartyScanner.TabPlayer) item;
                set.add(tabPlayer.getName());
            }
            Set set2 = (Set) set;
            DungeonScannerFeature.INSTANCE.getEntriesMap().keySet().retainAll(set2);
            iterable = list;
            idx = 0;
            for (Object item2 : iterable) {
                int index = idx++;
                if (index < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                DungeonPartyScanner.TabPlayer tabPlayer2 = (DungeonPartyScanner.TabPlayer) item2;
                Map entriesMap = DungeonScannerFeature.INSTANCE.getEntriesMap();
                String name = tabPlayer2.getName();
                char ch = '\u0000';
                Object obj = entriesMap.get(name);
                Object item3;
                if (obj == null) {
                    DungeonPlayer dungeonPlayer = new DungeonPlayer(tabPlayer2.getInfo().getSkin());
                    entriesMap.put(name, dungeonPlayer);
                    item3 = dungeonPlayer;
                } else {
                    item3 = (DungeonPlayer) obj;
                }
                DungeonPlayer dungeonPlayer2 = ((DungeonPlayer)(item3));
                dungeonPlayer2.setSkin(tabPlayer2.getInfo().getSkin());
                dungeonPlayer2.setText(tabPlayer2.getName());
                item3 = dungeonPlayer2;
                CharSequence secondaryText = dungeonPlayer2.getSecondaryText();
                Object item4;
                if (secondaryText.length() == 0) {
                    item4 = "icon-" + index;
                    item3 = dungeonPlayer2;
                } else {
                    item4 = secondaryText;
                }
                ((DungeonPlayer)(item3)).setSecondaryText((String) item4);
                Character colorPrefix = tabPlayer2.getColorPrefix();
                if (colorPrefix != null) {
                    ch = colorPrefix;
                    dungeonPlayer2.setSymbol(ch);
                }
                if (!dungeonPlayer2.isSecondaryEnabled()) {
                    ClientLevel level = MinecraftAccessor.getLevel();
                    if (level != null) {
                        List list2 = level.players();
                        if (list2 != null) {
                            Iterable iterable2 = list2;
                            Iterator it = iterable2.iterator();
                            item3 = null;
                            while (it.hasNext()) {
                                Object item5 = it.next();
                                AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer) item5;
                                if (Objects.equals(abstractClientPlayer.getGameProfile().name(), tabPlayer2.getName())) {
                                    item3 = (DungeonPlayer) item5;
                                    break;
                                }
                            }
                            AbstractClientPlayer abstractClientPlayer2 = (AbstractClientPlayer) item3;
                            if ((AbstractClientPlayer) item3 != null) {
                                Player player = abstractClientPlayer2;
                                dungeonPlayer2.setAltEnabled(player);
                            }
                        }
                    }
                }
            }
        }
    }

    public final void updatePartyScanner() {
        if (!DungeonScannerFeature.CannotRenameState.INSTANCE.isDungeonScanner()) {
            DungeonPartyScanner.DungeonMapGrid dungeonMapGrid = null;
            MapItemSavedData mapData = DungeonMapCoordinateMapper.INSTANCE.getMapData();
            if (mapData != null && mapData.colors != null) {
                dungeonMapGrid = new DungeonPartyScanner.DungeonMapGrid(mapData.colors);
                DungeonPartyScanner.DungeonMapGrid dungeonMapGrid2 = dungeonMapGrid;
                DungeonScannerFeature.INSTANCE.getEntriesList().clear();
                for (int i = 0; i < 11; i++) {
                    for (int j = 0; j < 11; j++) {
                        DungeonGridCell dungeonGridCell = DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray()[j * 11 + i];
                        DungeonGridCell dungeonGridCell2 = dungeonMapGrid2.resolveEntry(i, j);
                        if (dungeonGridCell instanceof UnknownDungeonRoom) {
                            DungeonRuntimeFlags.INSTANCE.setActive(true);
                            active = true;
                            DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray()[j * 11 + i] = dungeonGridCell2;
                            if (!(dungeonGridCell2 instanceof UnknownDungeonRoom)) {
                                DungeonScannerFeature.CannotRenameState.INSTANCE.updateTimestamp();
                            }
                        } else {
                            boolean flag = dungeonGridCell2.getCheckmark() == DungeonRoomCheckmark.FAILED && dungeonGridCell instanceof DungeonRoom && DungeonScannerFeature.CannotRenameState.INSTANCE.resolveUnsolved((DungeonRoom) dungeonGridCell) != null;
                            if (!flag && dungeonGridCell2.getCheckmark().ordinal() < dungeonGridCell.getCheckmark().ordinal()) {
                                DungeonRuntimeFlags.INSTANCE.setActive(true);
                                DungeonTeamSummaryFormatter.INSTANCE.updateEntry(dungeonGridCell, dungeonGridCell.getCheckmark(), dungeonGridCell2.getCheckmark());
                                if (dungeonGridCell instanceof DungeonRoom && ((DungeonRoom) dungeonGridCell).getData().getType() == DungeonRoomCategory.BLOOD && dungeonGridCell2.getCheckmark() == DungeonRoomCheckmark.GREEN) {
                                    DungeonTabTracker.INSTANCE.setExtraUi(true);
                                }
                                dungeonGridCell.setCheckmark(dungeonGridCell2.getCheckmark());
                            }
                            if (dungeonGridCell2 instanceof DungeonRoom && dungeonGridCell instanceof DungeonRoom && ((DungeonRoom) dungeonGridCell).getData().getType() != ((DungeonRoom) dungeonGridCell2).getData().getType() && ((DungeonRoom) dungeonGridCell2).getData().getType() != DungeonRoomCategory.NORMAL) {
                                DungeonRuntimeFlags.INSTANCE.setActive(true);
                                ((DungeonRoom) dungeonGridCell).getData().setType(((DungeonRoom) dungeonGridCell2).getData().getType());
                                DungeonScannerFeature.CannotRenameState.INSTANCE.updateTimestamp();
                            }
                            if (dungeonGridCell2 instanceof DungeonDoor && dungeonGridCell instanceof DungeonDoor && ((DungeonDoor) dungeonGridCell2).getType() == DungeonDoorType.WITHER && ((DungeonDoor) dungeonGridCell).getType() != DungeonDoorType.WITHER) {
                                DungeonRuntimeFlags.INSTANCE.setActive(true);
                                ((DungeonDoor) dungeonGridCell).setType(((DungeonDoor) dungeonGridCell2).getType());
                                DungeonScannerFeature.CannotRenameState.INSTANCE.updateTimestamp();
                            }
                            if (dungeonGridCell instanceof DungeonDoor) {
                                DungeonDoorType type = ((DungeonDoor) dungeonGridCell).getType();
                                DungeonDoorType[] dungeonDoorTypes = new DungeonDoorType[] { DungeonDoorType.ENTRANCE, DungeonDoorType.WITHER, DungeonDoorType.BLOOD };
                                if (NebulaRuntime.isPayloadAlt(type, dungeonDoorTypes)) {
                                    if (dungeonGridCell2 instanceof DungeonDoor && ((DungeonDoor) dungeonGridCell2).getType() == DungeonDoorType.WITHER) {
                                        if (((DungeonDoor) dungeonGridCell).isOpened()) {
                                            DungeonRuntimeFlags.INSTANCE.setActive(true);
                                            ((DungeonDoor) dungeonGridCell).setOpened(false);
                                        }
                                    } else if (!((DungeonDoor) dungeonGridCell).isOpened() && MinecraftAccessor.getLevel().getChunkSource().hasChunk(((DungeonDoor) dungeonGridCell).getGridX() >> 4, ((DungeonDoor) dungeonGridCell).getGridZ() >> 4) && MinecraftAccessor.getLevel().getBlockState(new BlockPos(((DungeonDoor) dungeonGridCell).getGridX(), 69, ((DungeonDoor) dungeonGridCell).getGridZ())).isAir()) {
                                        DungeonRuntimeFlags.INSTANCE.setActive(true);
                                        ((DungeonDoor) dungeonGridCell).setOpened(true);
                                    }
                                    if (!((DungeonDoor) dungeonGridCell).isOpened()) {
                                        DungeonScannerFeature.INSTANCE.getEntriesList().add(dungeonGridCell);
                                    }
                                }
                            }
                        }
                    }
                }
                if (active) {
                    this.updatePartyScannerAlt();
                }
            }
        }
    }

    public final void setActive(boolean flag) {
        active = flag;
    }

    public final void updatePartyScannerSecondary() {
        List dungeonTabEntries = TabListManager.INSTANCE.getDungeonTabEntries();
        if (dungeonTabEntries != null) {
            List list = dungeonTabEntries;
            Iterable iterable = this.resolveItems(list);
            for (Object item : iterable) {
                DungeonPartyScanner.TabPlayer tabPlayer = (DungeonPartyScanner.TabPlayer) item;
                tabPlayer.getInfo().getSkin();
            }
        }
    }

    public final void updatePartyScannerAlt() {
        boolean flag = false;
        DungeonRoomNameUtil dungeonRoomNameUtil = null;
        boolean[] flags = new boolean[121];
        for (int i = 0; i < 11; i++) {
            for (int j = 0; j < 11; j++) {
                int idx = j * 11 + i;
                if (!flags[idx]) {
                    flags[idx] = true;
                    DungeonGridCell dungeonGridCell = DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray()[idx];
                    if (dungeonGridCell instanceof DungeonRoom) {
                        List list = this.resolveItems(i, j);
                        DungeonRoomNameUtil unknown = ((DungeonRoom) dungeonGridCell).getUnknown();
                        if (unknown == null || unknown.getUnknown().startsWith("Unknown")) {
                            Iterable iterable = list;
                            Object dungeonRoom;
                            label99: {
                                for (Object item : iterable) {
                                    label95: {
                                        Pair pair = (Pair) item;
                                        DungeonGridCell dungeonGridCell2 = DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray()[((Number) pair.getSecond()).intValue() * 11 + ((Number) pair.getFirst()).intValue()];
                                        dungeonRoom = dungeonGridCell2 instanceof DungeonRoom ? dungeonGridCell2 : null;
                                        if (dungeonGridCell2 instanceof DungeonRoom) {
                                            DungeonRoomNameUtil unknown2 = ((DungeonRoom) dungeonRoom).getUnknown();
                                            if (unknown2 != null) {
                                                String unknown3 = unknown2.getUnknown();
                                                if (unknown3 != null) {
                                                    flag = !unknown3.startsWith("Unknown");
                                                    break label95;
                                                }
                                            }
                                        }
                                        flag = false;
                                    }
                                    if (flag) {
                                        dungeonRoom = item;
                                        break label99;
                                    }
                                }
                                dungeonRoom = null;
                            }
                            label84: {
                                Object pair2 = (dungeonRoom);
                                if (pair2 != null) {
                                    DungeonGridCell dungeonGridCell3 = DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray()[((Number) ((Pair) pair2).getSecond()).intValue() * 11 + ((Number) ((Pair) pair2).getFirst()).intValue()];
                                    DungeonRoomNameUtil dungeonRoomNameUtil2 = dungeonGridCell3 instanceof DungeonRoom ? (dungeonGridCell3 instanceof DungeonRoom ? (DungeonRoom) dungeonGridCell3 : null).getUnknown() : null;
                                    if (dungeonRoomNameUtil2 != null) {
                                        dungeonRoomNameUtil = dungeonRoomNameUtil2;
                                        break label84;
                                    }
                                }
                                dungeonRoomNameUtil = unknown;
                            }
                            unknown = dungeonRoomNameUtil;
                        }
                        if (unknown == null) {
                            unknown = new DungeonRoomNameUtil(i, j, (DungeonRoom) dungeonGridCell);
                        }
                        unknown.applyIterable(list);
                        Iterable iterable2 = list;
                        for (Object item2 : iterable2) {
                            Pair pair3 = (Pair) item2;
                            flags[((Number) pair3.getSecond()).intValue() * 11 + ((Number) pair3.getFirst()).intValue()] = true;
                        }
                    }
                }
            }
        }
        active = false;
    }

    private List resolveItems(List list) {
        Character character = null;
        if (items == list) {
            return entriesList;
        } else {
            items = list;
            Iterable iterable = list;
            Collection list2 = new ArrayList();
            for (Object item : iterable) {
                Pair pair = (Pair) item;
                PlayerInfo playerInfo = (PlayerInfo) pair.component1();
                Component component = (Component) pair.component2();
                MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN, StringsKt.trim(component.getString()).toString());
                DungeonPartyScanner.TabPlayer tabPlayer;
                if (match == null) {
                    tabPlayer = null;
                } else {
                    MatchResult match2;
                    String str;
                    label41: {
                        match2 = match;
                        str = (String) match2.getGroupValues().get(1);
                        String trimmed = KotlinStringUtils.substringBefore(NebulaChatLogger.formatText(component), str);
                        match = (MatchResult) SequencesKt.lastOrNull(KotlinReflectBridge.Regex_findAll$default(ALT_MATCH_PATTERN, trimmed, 0, 2, null));
                        if (match != null) {
                            List groups = match.getGroupValues();
                            if (groups != null) {
                                String text = (String) groups.get(1);
                                if (text != null) {
                                    character = StringsKt.first(text);
                                    break label41;
                                }
                            }
                        }
                        character = null;
                    }
                    Character character2 = character;
                    tabPlayer = new DungeonPartyScanner.TabPlayer(playerInfo, component, str, (String) match2.getGroupValues().get(2), character2);
                }
                if (tabPlayer != null) {
                    DungeonPartyScanner.TabPlayer tabPlayer2 = tabPlayer;
                    list2.add(tabPlayer2);
                }
            }
            entriesList = (List) list2;
            return entriesList;
        }
    }

    public final void updatePartyScannerFallback() {
        List dungeonTabEntries = TabListManager.INSTANCE.getDungeonTabEntries();
        if (dungeonTabEntries != null) {
            List list = dungeonTabEntries;
            this.processItems(this.resolveItems(list));
        }
    }

    public final boolean isActive() {
        return active;
    }

    public static final class TabPlayer {

        public final PlayerInfo info;

        public final Component displayName;

        public final String name;

        public final String dungeonClass;

        public final Character colorPrefix;

        public TabPlayer(PlayerInfo info2, Component displayName2, String name2, String dungeonClass2, Character colorPrefix2) {
            this.info = info2;
            this.displayName = displayName2;
            this.name = name2;
            this.dungeonClass = dungeonClass2;
            this.colorPrefix = colorPrefix2;
        }

        public final PlayerInfo getInfo() {
            return this.info;
        }

        public final String getName() {
            return this.name;
        }

        public final Character getColorPrefix() {
            return this.colorPrefix;
        }

        public final String getNameComponent() {
            return this.name;
        }

        public final String getDungeonClass() {
            return this.dungeonClass;
        }

        @Override
        public String toString() {
            Character colorPrefix2 = this.colorPrefix;
            String dungeonClass2 = this.dungeonClass;
            String name2 = this.name;
            Component displayName2 = this.displayName;
            PlayerInfo info2 = this.info;
            return "TabPlayer(info=" + info2 + ", displayName=" + displayName2 + ", name=" + name2 + ", dungeonClass=" + dungeonClass2 + ", colorPrefix=" + colorPrefix2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = this.info.hashCode();
            idx = idx * 31 + this.displayName.hashCode();
            idx = idx * 31 + this.name.hashCode();
            idx = idx * 31 + this.dungeonClass.hashCode();
            return idx * 31 + (this.colorPrefix == null ? 0 : this.colorPrefix.hashCode());
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof DungeonPartyScanner.TabPlayer)) {
                return false;
            } else {
                DungeonPartyScanner.TabPlayer tabPlayer = (DungeonPartyScanner.TabPlayer) other;
                if (!Objects.equals(this.info, tabPlayer.info)) {
                    return false;
                } else if (!Objects.equals(this.displayName, tabPlayer.displayName)) {
                    return false;
                } else if (!Objects.equals(this.name, tabPlayer.name)) {
                    return false;
                } else {
                    return (Objects.equals(this.dungeonClass, tabPlayer.dungeonClass)) && (Objects.equals(this.colorPrefix, tabPlayer.colorPrefix));
                }
            }
        }
    }

   public final static class DungeonMapGrid {
      public final DungeonGridCell[] clientInterfaceArray;
      public final byte[] codeArray;
      public final byte[] secondaryCodeArray;

      public DungeonMapGrid(byte[] byteVals) {
         super();
         this.clientInterfaceArray = new DungeonGridCell[121];
         this.codeArray = new byte[121];
         this.secondaryCodeArray = new byte[121];
         int idx = DungeonMapCoordinateMapper.INSTANCE.getCount() / 2;
         int index = idx + 2;
         int index2 = ((Number)DungeonMapCoordinateMapper.INSTANCE.getPair().getFirst()).intValue() + idx;
         int index3 = ((Number)DungeonMapCoordinateMapper.INSTANCE.getPair().getSecond()).intValue() + idx;

         for (int i = 0; i < 11; i++) {
            for (int j = 0; j < 11; j++) {
               int index4 = index2 + j * index;
               int index5 = index3 + i * index;
               if (index4 < 128 && index5 < 128) {
                  this.codeArray[i * 11 + j] = byteVals[index5 * 128 + index4];
                  int index6;
                  if (j % 2 == 0 && i % 2 == 0) {
                     int index7 = index4 - idx;
                     int index8 = index5 - idx;
                     index6 = index8 * 128 + index7;
                  } else {
                     boolean flag = i % 2 == 1;
                     index6 = flag ? index5 * 128 + index4 - 4 : (index5 - 4) * 128 + index4;
                  }

                  int index9 = index6;
                  this.secondaryCodeArray[i * 11 + j] = byteVals[index9];
               }
            }
         }
      }

      public final DungeonGridCell resolveEntry(int idx, int offset) {
         int index = offset * 11 + idx;
         if (0 <= index && index < this.clientInterfaceArray.length) {
            if (this.clientInterfaceArray[index] == null) {
               int index2 = -185 + idx * 16;
               int index3 = -185 + offset * 16;
               this.clientInterfaceArray[index] = this.resolveCodeArray(idx, offset, index2, index3);
            }

            DungeonGridCell dungeonGridCell = this.clientInterfaceArray[index];
            if (this.clientInterfaceArray[index] == null) {
               dungeonGridCell = new UnknownDungeonRoom(0, 0);
            }

            return dungeonGridCell;
         } else {
            return new UnknownDungeonRoom(0, 0);
         }
      }

      private DungeonGridCell resolveCodeArray(int idx, int index, int offset, int step) {
         byte sizeDp = this.codeArray[index * 11 + idx];
         byte sizeDp2 = this.secondaryCodeArray[index * 11 + idx];
         if (sizeDp == 0) {
            return new UnknownDungeonRoom(offset, step);
         } else {
            DungeonGridCell dungeonGridCell;
            if (idx % 2 == 0 && index % 2 == 0) {
               DungeonRoomCategory dungeonRoomCategory = DungeonRoomCategory.Companion.computeDungeonRoomCategory(sizeDp2);
               if (dungeonRoomCategory == null) {
                  return new UnknownDungeonRoom(offset, step);
               }

               DungeonRoomCategory dungeonRoomCategory2 = dungeonRoomCategory;
               DungeonRoom dungeonRoom = new DungeonRoom(offset, step, RoomData.COMPANION.resolveUnknown(dungeonRoomCategory2));

               dungeonRoom.setCheckmark(switch (sizeDp) {
                  case 18 -> {
                     switch (dungeonRoomCategory2) {
                        case BLOOD:
                           yield DungeonRoomCheckmark.DISCOVERED;
                        case PUZZLE:
                           yield DungeonRoomCheckmark.FAILED;
                        default:
                           yield dungeonRoom.getCheckmark();
                     }
                  }
                  case 30 -> dungeonRoomCategory2 == DungeonRoomCategory.ENTRANCE ? DungeonRoomCheckmark.DISCOVERED : DungeonRoomCheckmark.GREEN;
                  case 34 -> DungeonRoomCheckmark.CLEARED;
                  case 85, 119 -> DungeonRoomCheckmark.UNOPENED;
                  default -> DungeonRoomCheckmark.DISCOVERED;
               });
               dungeonGridCell = dungeonRoom;
            } else if (sizeDp2 == 0) {
               DungeonDoorType dungeonDoorType = DungeonDoorType.Companion.computeDungeonDoorType(sizeDp);
               if (dungeonDoorType == null) {
                  return new UnknownDungeonRoom(offset, step);
               }

               DungeonDoorType dungeonDoorType2 = dungeonDoorType;
               DungeonDoor dungeonDoor = new DungeonDoor(offset, step, dungeonDoorType2);
               dungeonDoor.setCheckmark(sizeDp == 85 ? DungeonRoomCheckmark.UNOPENED : DungeonRoomCheckmark.DISCOVERED);
               dungeonGridCell = dungeonDoor;
            } else {
               DungeonRoomCategory dungeonRoomCategory3 = DungeonRoomCategory.Companion.computeDungeonRoomCategory(sizeDp2);
               if (dungeonRoomCategory3 == null) {
                  return new UnknownDungeonRoom(offset, step);
               }

               DungeonRoomCategory dungeonRoomCategory4 = dungeonRoomCategory3;
               DungeonRoom dungeonRoom2 = new DungeonRoom(offset, step, RoomData.COMPANION.resolveUnknown(dungeonRoomCategory4));
               dungeonRoom2.setCheckmark(DungeonRoomCheckmark.DISCOVERED);
               dungeonRoom2.setEnabled(true);
               dungeonGridCell = dungeonRoom2;
            }

            return dungeonGridCell;
         }
      }

      
   }
}
