package zip.nebula.client.feature.dungeonutils.room;

import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotIntStateKt;
import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchGroup;
import kotlin.text.MatchGroupCollection;
import kotlin.text.MatchResult;
import kotlin.text.MatchResult.Destructured;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import kotlin.text.jdk8.RegexExtensionsJDK8Kt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.EntityDeathEvent;
import zip.nebula.client.event.ChatEvents.ScoreboardUpdateEvent;
import zip.nebula.client.event.ChatEvents.TabListUpdateEvent;
import zip.nebula.client.feature.dungeonsolvers.puzzle.DungeonPuzzleType;
import zip.nebula.client.feature.dungeonsolvers.puzzle.PuzzleCompletionState;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.feature.dungeonutils.map.DungeonGridCell;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.qol.DungeonTeamSummaryFormatter;
public final class DungeonTabTracker {

    public static final DungeonTabTracker INSTANCE = new DungeonTabTracker();

    public static final MutableIntState mutableIntState = SnapshotIntStateKt.mutableIntStateOf(0);

    public static final MutableIntState secondaryMutableIntState = SnapshotIntStateKt.mutableIntStateOf(0);

    public static final MutableIntState altMutableIntState = SnapshotIntStateKt.mutableIntStateOf(0);

    public static final MutableIntState fallbackMutableIntState = SnapshotIntStateKt.mutableIntStateOf(0);

    public static final MutableState uiState = ComposeStateUtils.mutableStateOf(0.0F);

    public static final MutableIntState extraMutableIntState = SnapshotIntStateKt.mutableIntStateOf(0);

    public static final MutableState secondaryUiState = ComposeStateUtils.mutableStateOf(false);

    public static final MutableState altUiState = ComposeStateUtils.mutableStateOf(false);

    public static final MutableState fallbackUiState = ComposeStateUtils.mutableStateOf(SetsKt.emptySet());

    public static final MutableIntState auxMutableIntState = SnapshotIntStateKt.mutableIntStateOf(0);

    public static final MutableState extraUiState = ComposeStateUtils.mutableStateOf(false);

    public static final MutableState auxUiState = ComposeStateUtils.mutableStateOf(0.0F);

    public static final MutableIntState extendedMutableIntState = SnapshotIntStateKt.mutableIntStateOf(0);

    public static String text;

    public static final Regex TEAM_DEATHS_PATTERN = new Regex("Team Deaths: (?<deaths>\\d+)");

    public static final Regex PUZZLES_COUNT_PATTERN = new Regex("Puzzles: \\((?<count>\\d)\\)");

    public static final Regex MATCH_PATTERN = new Regex("^ (?<puzzle>.+): \\[(?<state>[\u2726\u2714\u2716])](?: .*)?$");

    public static final Regex CRYPTS_CRYPTS_PATTERN = new Regex(" Crypts: (?<crypts>\\d+)");

    public static final Regex SECRETS_FOUND_PATTERN = new Regex(" Secrets Found: (?<secrets>\\d+)");

    public static final Regex ALT_SECRETS_FOUND_PATTERN = new Regex(" Secrets Found: (?<percentage>[\\d.]+)%");

    public static final Regex COMPLETED_ROOMS_PATTERN = new Regex(" Completed Rooms: (?<count>\\d+)");

    public static final Regex CLEARED_PERCENTAGE_PATTERN = new Regex("^Cleared: (?<percentage>\\d+)%");

    public static final Regex ALT_MATCH_PATTERN = new Regex("Time Elapsed: (?:(?<hrs>\\d+)h\\s*)?(?:(?<min>\\d+)m\\s*)?(?:(?<sec>\\d+)s)?");

    public static final Regex SECONDARY_MATCH_PATTERN = new Regex("CHARM You charmed a mimic and captured (?:its shard|\\d+ shards from it)\\.", RegexOption.IGNORE_CASE);

    public static final Regex FALLBACK_MATCH_PATTERN = new Regex("^Party > (?:\\[[^]]+] )?(\\w{1,16}): (.+)$");

    public static final List items;

    public static final List secondaryItems;

    public final int getMutableInt() {
        IntState intState = mutableIntState;
        return intState.getIntValue();
    }

    public final float getFactor() {
        if (this.resolveAuxMutable() > 0 && !(this.resolveAuxUi() <= 0.0F)) {
            int idx = (int) ((float) this.resolveAuxMutable() / (this.resolveAuxUi() + 1.0E-4F) + 0.4F);
            if (idx <= 0) {
                return 0.0F;
            } else {
                int index = this.resolveAuxMutable() + (DungeonBossPhaseTracker.INSTANCE.isSecondaryActive() ? 0 : 1) + (this.isExtraUi() ? 0 : 1);
                return RangesKt.coerceIn((float) index / (float) idx, 0.0F, 1.0F);
            }
        } else {
            return 0.0F;
        }
    }

    private void updateText(String str) {
        int idx = 0;
        int index = 0;
        int index2 = 0;
        String text2 = StringsKt.trim(NebulaRuntime.parseTextPrimary(str)).toString();
        if (text2.startsWith("Cleared: ")) {
            MatchResult match = KotlinStringUtils.regexFind(CLEARED_PERCENTAGE_PATTERN, text2);
            if (match == null) {
                return;
            }
            MatchGroupCollection groups = match.getGroups();
            if (groups == null) {
                return;
            }
            float amount;
            label75: {
                MatchGroupCollection matchGroupCollection = groups;
                MatchGroup matchGroup = RegexExtensionsJDK8Kt.get(matchGroupCollection, "percentage");
                if (matchGroup != null) {
                    String value = matchGroup.getValue();
                    if (value != null) {
                        Float amount2 = StringsKt.toFloatOrNull(value);
                        if (amount2 != null) {
                            amount = amount2 / 100.0F;
                            break label75;
                        }
                    }
                }
                amount = this.resolveAuxUi();
            }
            this.updateAuxUi(amount);
        } else if (text2.startsWith("Time Elapsed:")) {
            MatchResult match2 = ALT_MATCH_PATTERN.matchEntire(text2);
            if (match2 == null) {
                return;
            }
            MatchGroupCollection groups2 = match2.getGroups();
            if (groups2 == null) {
                return;
            }
            MatchGroupCollection matchGroupCollection2;
            label69: {
                matchGroupCollection2 = groups2;
                MatchGroup matchGroup2 = RegexExtensionsJDK8Kt.get(matchGroupCollection2, "hrs");
                if (matchGroup2 != null) {
                    String value2 = matchGroup2.getValue();
                    if (value2 != null) {
                        Integer parsedInt = StringsKt.toIntOrNull(value2);
                        if (parsedInt != null) {
                            idx = parsedInt;
                            break label69;
                        }
                    }
                }
                idx = 0;
            }
            int index3;
            label63: {
                index3 = idx;
                MatchGroup matchGroup3 = RegexExtensionsJDK8Kt.get(matchGroupCollection2, "min");
                if (matchGroup3 != null) {
                    String value3 = matchGroup3.getValue();
                    if (value3 != null) {
                        Integer parsedInt2 = StringsKt.toIntOrNull(value3);
                        if (parsedInt2 != null) {
                            index = parsedInt2;
                            break label63;
                        }
                    }
                }
                index = 0;
            }
            int index4;
            label57: {
                index4 = index;
                MatchGroup matchGroup4 = RegexExtensionsJDK8Kt.get(matchGroupCollection2, "sec");
                if (matchGroup4 != null) {
                    String value4 = matchGroup4.getValue();
                    if (value4 != null) {
                        Integer parsedInt3 = StringsKt.toIntOrNull(value4);
                        if (parsedInt3 != null) {
                            index2 = parsedInt3;
                            break label57;
                        }
                    }
                }
                index2 = 0;
            }
            int index5 = index2;
            this.setExtendedMutable(index3 * 3600 + index4 * 60 + index5);
        }
    }

    private String resolveText(Regex regex, CharSequence str) {
        MatchResult match = regex.matchEntire(str);
        if (match != null) {
            MatchGroupCollection groups = match.getGroups();
            if (groups != null) {
                MatchGroup matchGroup = groups.get(1);
                if (matchGroup != null) {
                    return matchGroup.getValue();
                }
            }
        }
        return null;
    }

    private float resolveAuxUi() {
        androidx.compose.runtime.State state = auxUiState;
        return ((Number) state.getValue()).floatValue();
    }

    public final void setAltMutable(int idx) {
        MutableIntState intState = altMutableIntState;
        intState.setIntValue(idx);
    }

    public final int getCount() {
        Map entries = DungeonScannerFeature.CannotRenameState.INSTANCE.getEntries();
        int idx;
        if (entries.isEmpty()) {
            idx = 0;
        } else {
            int index = 0;
            for (Entry entry : ((Iterable<java.util.Map.Entry>)(entries.entrySet()))) {
                if ((Boolean) entry.getValue()) {
                    index++;
                }
            }
            idx = index;
        }
        return RangesKt.coerceAtMost(idx, this.getSecondaryMutable());
    }

    private void updateItems(List list) {
        int secondaryMutable = this.getSecondaryMutable();
        Iterable iterable = list;
        Iterator it = iterable.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item2 = it.next();
                String str = (String) item2;
                if (!str.contains("Puzzles:")) {
                    continue;
                }
                obj = (DungeonTabTracker) item2;
                break;
            }
        obj = (String) obj;
        if ((String) obj != null) {
            int idx;
            label36: {
                String text2 = (String) obj;
                obj = INSTANCE;
                String text3 = INSTANCE.resolveText(PUZZLES_COUNT_PATTERN, text2);
                if (text3 != null) {
                    Integer parsedInt = StringsKt.toIntOrNull(text3);
                    if (parsedInt != null) {
                        idx = parsedInt;
                        break label36;
                    }
                }
                idx = INSTANCE.getSecondaryMutable();
            }
            ((DungeonTabTracker)(obj)).setSecondaryMutable(idx);
        }
        Iterable iterable2 = this.getSecondaryMutable() != secondaryMutable ? TabListManager.INSTANCE.getStrippedLines() : list;
        for (Object item : iterable2) {
            String text4 = (String) item;
            this.updateTextAlt(text4);
        }
    }

    public final void setSecondaryUi(boolean flag) {
        MutableState state = secondaryUiState;
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    @Subscribe
    public final void onEntityDeathEvent(EntityDeathEvent entityDeathEvent) {
        if (MimicDetectorFeature.INSTANCE.isDetectorReady() && !this.isSecondaryUi()) {
            if (MimicDetectorFeature.INSTANCE.canHandleEntity(entityDeathEvent.getEntity())) {
                MimicDetectorFeature.INSTANCE.updateMimicDetector();
            }
        }
    }

    public final boolean isAltUi() {
        androidx.compose.runtime.State state = altUiState;
        return (Boolean) state.getValue();
    }

    public final void setAltUi(boolean flag) {
        MutableState state = altUiState;
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    public final void setSecondaryMutable(int idx) {
        MutableIntState intState = secondaryMutableIntState;
        intState.setIntValue(idx);
    }

    public final int getCountSecondary() {
        return (int) ((double) ((float) this.getFallbackMutable() / (this.getUiState() + 1.0E-4F)) + 0.5);
    }

    public final void setExtraMutable(int idx) {
        MutableIntState intState = extraMutableIntState;
        intState.setIntValue(idx);
    }

    public final void setUiState(float floatVal) {
        MutableState state = uiState;
        Float amount = floatVal;
        state.setValue(amount);
    }

    public final void setExtendedMutable(int idx) {
        MutableIntState intState = extendedMutableIntState;
        intState.setIntValue(idx);
    }

    public final int getFallbackMutable() {
        IntState intState = fallbackMutableIntState;
        return intState.getIntValue();
    }

    private int resolveAuxMutable() {
        IntState intState = auxMutableIntState;
        return intState.getIntValue();
    }

    @Subscribe
    public final void onScoreboardUpdateEvent(ScoreboardUpdateEvent scoreboardUpdateEvent) {
        if (DungeonBossPhaseTracker.INSTANCE.isActive() && DungeonBossPhaseTracker.INSTANCE.getText() != null) {
            Iterable items2 = scoreboardUpdateEvent.getItems();
            for (Object item : items2) {
                String str = (String) item;
                this.updateText(str);
            }
        }
    }

    public final void setFallbackMutable(int idx) {
        MutableIntState intState = fallbackMutableIntState;
        intState.setIntValue(idx);
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        DungeonGridCell dungeonGridCell = null;
        boolean flag = false;
        if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
            String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
            if (Objects.equals(str, "A Prince falls. +1 Bonus Score")) {
                this.setAltUi(true);
            } else if (Objects.equals(str, "A Bat has been slain. +1 Bonus Score")) {
                LocalPlayer player = MinecraftAccessor.getPlayer();
                if (player != null) {
                    GameProfile gameProfile = player.getGameProfile();
                    if (gameProfile != null) {
                        String text2 = gameProfile.name();
                        if (text2 != null) {
                            String text3 = text2;
                            this.updateTextSecondary(text3);
                        }
                    }
                }
            } else {
                Object match = FALLBACK_MATCH_PATTERN.matchEntire(str);
                if (match != null) {
                    String text4;
                    String text5;
                    String text6;
                    label174: {
                        MatchResult match2 = ((MatchResult) match);
                        Destructured destructured = match2.getDestructured();
                        text4 = (String) destructured.getMatch().getGroupValues().get(1);
                        text5 = (String) destructured.getMatch().getGroupValues().get(2);
                        LocalPlayer player2 = MinecraftAccessor.getPlayer();
                        if (player2 != null) {
                            GameProfile gameProfile2 = player2.getGameProfile();
                            if (gameProfile2 != null) {
                                text6 = gameProfile2.name();
                                break label174;
                            }
                        }
                        text6 = null;
                    }
                    if (!StringsKt.equals(text4, text6, true) && NebulaRuntime.isCharSequenceAlt(text5, items, true)) {
                        INSTANCE.updateTextSecondary(text4);
                        return;
                    }
                }
                boolean matched = str.startsWith("Party > ") || str.contains(":") && !str.contains(">");
                if (!this.isSecondaryUi()) {
                    Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
                    Integer[] intVals = new Integer[] { 6, 7 };
                    if (NebulaRuntime.isPayloadAlt(secondaryUi, intVals)) {
                        if (SECONDARY_MATCH_PATTERN.matches(StringsKt.trim(str).toString())) {
                            MimicDetectorFeature.INSTANCE.updateMimicDetector();
                            return;
                        }
                        if (matched && NebulaRuntime.isCharSequenceAlt(StringsKt.substringAfter(str, ":", ""), secondaryItems, true)) {
                            this.setSecondaryUi(true);
                            return;
                        }
                    }
                }
                if (matched) {
                    CharSequence text7 = str;
                    String[] strs = new String[] { "blaze done", "blaze puzzle finished" };
                    if (NebulaRuntime.isCharSequence(text7, strs, true)) {
                        Iterable keys = DungeonScannerFeature.CannotRenameState.INSTANCE.getEntries().keySet();
                        Iterator it = keys.iterator();
                        match = null;
                        while (it.hasNext()) {
                                Object obj = it.next();
                                DungeonPuzzleType dungeonPuzzleType = (DungeonPuzzleType) obj;
                                if (!Objects.equals(dungeonPuzzleType.getLabelPrimary(), "Higher Or Lower")) {
                                    continue;
                                }
                                match = obj;
                                break;
                            }
                        Object dungeonPuzzleType2 = (match);
                        if ((DungeonPuzzleType)(match) == null) {
                            return;
                        }
                        DungeonPuzzleType dungeonPuzzleType3 = ((DungeonPuzzleType) dungeonPuzzleType2);
                        DungeonScannerFeature.CannotRenameState.INSTANCE.getEntries().put(dungeonPuzzleType3, true);
                        DungeonGridCell[] clientInterfaceArray = DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray();
                        int idx = 0;
                        int length = clientInterfaceArray.length;
                        dungeonGridCell = null;
                        for (; idx < length; idx++) {
                            DungeonGridCell dungeonGridCell2;
                            label132: {
                                dungeonGridCell2 = clientInterfaceArray[idx];
                                if (dungeonGridCell2 instanceof DungeonRoom) {
                                    String name = ((DungeonRoom) dungeonGridCell2).getData().getName();
                                    String[] strs2 = new String[] { "Lower Blaze", "Higher Blaze" };
                                    if (NebulaRuntime.isPayloadAlt(name, strs2)) {
                                        flag = true;
                                        break label132;
                                    }
                                }
                                flag = false;
                            }
                            if (flag) {
                                dungeonGridCell = dungeonGridCell2;
                                break;
                            }
                            }
                        if (dungeonGridCell == null) {
                            return;
                        }
                        DungeonGridCell dungeonGridCell3 = dungeonGridCell;
                        DungeonTeamSummaryFormatter.INSTANCE.updateEntry(dungeonGridCell3, dungeonGridCell3.getCheckmark(), DungeonRoomCheckmark.CLEARED);
                        dungeonGridCell3.setCheckmark(DungeonRoomCheckmark.CLEARED);
                        return;
                    }
                }
                if (str.startsWith("\u2620 You") && str.contains("and became a ghost")) {
                    Object dungeonPlayer = DungeonScannerFeature.INSTANCE.getDungeonPlayer();
                    if (dungeonPlayer == null) {
                        Iterable values = DungeonScannerFeature.INSTANCE.getEntriesMap().values();
                        Iterator it2 = values.iterator();
                        match = null;
                        while (it2.hasNext()) {
                            Object item = it2.next();
                            DungeonPlayer dungeonPlayer2 = (DungeonPlayer) item;
                            if (dungeonPlayer2.isExtraEnabled()) {
                                match = item;
                                break;
                            }
                        }
                        dungeonPlayer = (match);
                        if ((DungeonPlayer)(match) == null) {
                            return;
                        }
                    }
                    DungeonPlayer dungeonPlayer3 = ((DungeonPlayer) dungeonPlayer);
                    int count = dungeonPlayer3.getCount();
                    dungeonPlayer3.setCount(count + 1);
                }
            }
        }
    }

    public final Set getFallbackUi() {
        androidx.compose.runtime.State state = fallbackUiState;
        return (Set) state.getValue();
    }

    public final void setMutableInt(int idx) {
        MutableIntState intState = mutableIntState;
        intState.setIntValue(idx);
    }

    static {
        String[] strs = new String[] { "$SKYTILS-DUNGEON-SCORE-BAT$", "bat dead", "bat killed", "bat slain" };
        items = CollectionsKt.listOf(strs);
        strs = new String[] { "$SKYTILS-DUNGEON-SCORE-MIMIC$", "mimic dead", "mimic killed", "child destroyed", "mimic obliterated", "mimic exorcised", "mimic destroyed", "mimic annihilated", "mimic annhilated", "breefing killed", "breefing dead" };
        secondaryItems = CollectionsKt.listOf(strs);
    }

    public final int getAltMutable() {
        IntState intState = altMutableIntState;
        return intState.getIntValue();
    }

    private void updateFallbackUi(Set set) {
        MutableState state = fallbackUiState;
        state.setValue(set);
    }

    public final float getUiState() {
        androidx.compose.runtime.State state = uiState;
        return ((Number) state.getValue()).floatValue();
    }

    private void updateAuxMutable(int idx) {
        MutableIntState intState = auxMutableIntState;
        intState.setIntValue(idx);
    }

    @Subscribe
    public final void onTabListUpdateEvent(TabListUpdateEvent tabListUpdateEvent) {
        if (DungeonBossPhaseTracker.INSTANCE.isActive() && DungeonBossPhaseTracker.INSTANCE.getText() != null && tabListUpdateEvent.isState()) {
            Iterable items2 = tabListUpdateEvent.getItems();
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items2, 10));
            for (Object item : items2) {
                Component component = (Component) item;
                list.add(NebulaRuntime.parseTextSecondary(component.getString()));
            }
            this.updateItems((List) list);
        }
    }

    public final void updateText() {
        text = null;
        this.setExtraMutable(0);
        this.setMutableInt(0);
        this.setSecondaryMutable(0);
        this.setAltMutable(0);
        this.setFallbackMutable(0);
        this.setUiState(0.0F);
        this.setSecondaryUi(false);
        this.setAltUi(false);
        this.updateFallbackUi(SetsKt.emptySet());
        this.updateAuxMutable(0);
        this.setExtraUi(false);
        this.updateAuxUi(0.0F);
        this.setExtendedMutable(0);
        ScoreCalculationFeature.INSTANCE.updateScoreCalculationSecondary();
        MimicDetectorFeature.INSTANCE.setBlockPos(null);
        MimicDetectorFeature.INSTANCE.setTimestamp(0L);
    }

    private void updateTextSecondary(String str) {
        if (this.getFallbackUi().size() < 5) {
            this.updateFallbackUi(SetsKt.plus(this.getFallbackUi(), str.toLowerCase(Locale.ROOT)));
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        String text2 = DungeonBossPhaseTracker.INSTANCE.getText();
        String str = DungeonBossPhaseTracker.INSTANCE.isActive() ? text2 : null;
        if (str != null) {
            String text3 = str;
            if (!Objects.equals(text, text3)) {
                text = text3;
                Iterable secondaryItems2 = TabListStateTracker.INSTANCE.getSecondaryItems();
                for (Object item : secondaryItems2) {
                    String text4 = (String) item;
                    this.updateText(text4);
                }
                this.updateItems(TabListManager.INSTANCE.getStrippedLines());
            }
            float amount = (float) Math.ceil((double) ((float) this.getCountSecondary() * ScoreCalculationFeature.INSTANCE.getFactor()));
            this.setExtraMutable((int) ((float) Math.ceil((double) (amount * (float) (40 - ScoreCalculationFeature.INSTANCE.getCountFallback() + ScoreCalculationFeature.INSTANCE.getCountSecondary()) / (float) 40))));
        }
    }

    private void updateTextAlt(String str) {
        Pair pair = this.resolveMatchPattern(str);
        if (pair != null) {
            String text2 = (String) pair.component1();
            char ch = (Character) pair.component2();
            if (!Objects.equals(text2, "???")) {
                Iterable keys = DungeonScannerFeature.CannotRenameState.INSTANCE.getEntries().keySet();
                Iterator it = keys.iterator();
                Object obj;
                obj = null;
                while (it.hasNext()) {
                        Object item = it.next();
                        DungeonPuzzleType dungeonPuzzleType = (DungeonPuzzleType) item;
                        if (!Objects.equals(dungeonPuzzleType.getLabelPrimary(), text2)) {
                            continue;
                        }
                        obj = item;
                        break;
                    }
                obj = (DungeonPuzzleType) obj;
                if ((DungeonPuzzleType) obj == null) {
                    obj = DungeonPuzzleType.Companion.computeDungeonPuzzleType(text2);
                    if (obj == null) {
                        return;
                    }
                }
                DungeonPuzzleType dungeonPuzzleType2 = (DungeonPuzzleType) obj;
                PuzzleCompletionState puzzleCompletionState = switch(ch) {
                    case '\u2714' ->
                        PuzzleCompletionState.SOLVED;
                    default ->
                        PuzzleCompletionState.UNSOLVED;
                    case '\u2716' ->
                        PuzzleCompletionState.FAILED;
                };
                DungeonScannerFeature.CannotRenameState.INSTANCE.recordSecondaryEntries(dungeonPuzzleType2, puzzleCompletionState);
                if (DungeonScannerFeature.CannotRenameState.INSTANCE.getEntries().containsKey(dungeonPuzzleType2) || DungeonScannerFeature.CannotRenameState.INSTANCE.getEntries().size() < INSTANCE.getSecondaryMutable()) {
                    DungeonScannerFeature.CannotRenameState.INSTANCE.getEntries().put(dungeonPuzzleType2, puzzleCompletionState == PuzzleCompletionState.SOLVED);
                }
            }
        } else {
            if (str.contains("Team Deaths:")) {
                int idx;
                label137: {
                    String text3 = this.resolveText(TEAM_DEATHS_PATTERN, str);
                    if (text3 != null) {
                        Integer parsedInt = StringsKt.toIntOrNull(text3);
                        if (parsedInt != null) {
                            idx = parsedInt;
                            break label137;
                        }
                    }
                    idx = this.getMutableInt();
                }
                this.setMutableInt(idx);
            } else if (str.contains("Crypts:")) {
                int index;
                label131: {
                    String text4 = this.resolveText(CRYPTS_CRYPTS_PATTERN, str);
                    if (text4 != null) {
                        Integer parsedInt2 = StringsKt.toIntOrNull(text4);
                        if (parsedInt2 != null) {
                            index = parsedInt2;
                            break label131;
                        }
                    }
                    index = this.getAltMutable();
                }
                this.setAltMutable(index);
            } else if (str.contains("Secrets Found:")) {
                if (str.contains("%")) {
                    float amount;
                    label124: {
                        String text5 = this.resolveText(ALT_SECRETS_FOUND_PATTERN, str);
                        if (text5 != null) {
                            Float amount2 = StringsKt.toFloatOrNull(text5);
                            if (amount2 != null) {
                                amount = amount2 / 100.0F;
                                break label124;
                            }
                        }
                        amount = this.getUiState();
                    }
                    this.setUiState(amount);
                } else {
                    int index2;
                    label119: {
                        String text6 = this.resolveText(SECRETS_FOUND_PATTERN, str);
                        if (text6 != null) {
                            Integer parsedInt3 = StringsKt.toIntOrNull(text6);
                            if (parsedInt3 != null) {
                                index2 = parsedInt3;
                                break label119;
                            }
                        }
                        index2 = this.getFallbackMutable();
                    }
                    this.setFallbackMutable(index2);
                }
            } else if (str.contains("Completed Rooms")) {
                int index3;
                label113: {
                    String text7 = this.resolveText(COMPLETED_ROOMS_PATTERN, str);
                    if (text7 != null) {
                        Integer parsedInt4 = StringsKt.toIntOrNull(text7);
                        if (parsedInt4 != null) {
                            index3 = parsedInt4;
                            break label113;
                        }
                    }
                    index3 = this.resolveAuxMutable();
                }
                this.updateAuxMutable(index3);
            }
        }
    }

    public final boolean isSecondaryUi() {
        androidx.compose.runtime.State state = secondaryUiState;
        return (Boolean) state.getValue();
    }

    public final int getSecondaryMutable() {
        IntState intState = secondaryMutableIntState;
        return intState.getIntValue();
    }

    private Pair resolveMatchPattern(String str) {
        MatchResult match = MATCH_PATTERN.matchEntire(str);
        if (match != null) {
            MatchGroupCollection groups = match.getGroups();
            if (groups != null) {
                MatchGroupCollection matchGroupCollection = groups;
                MatchGroup matchGroup = RegexExtensionsJDK8Kt.get(matchGroupCollection, "puzzle");
                if (matchGroup != null) {
                    String value = matchGroup.getValue();
                    if (value != null) {
                        String text2 = value;
                        MatchGroup matchGroup2 = RegexExtensionsJDK8Kt.get(matchGroupCollection, "state");
                        if (matchGroup2 != null) {
                            String value2 = matchGroup2.getValue();
                            if (value2 != null) {
                                Character character = StringsKt.singleOrNull(value2);
                                if (character != null) {
                                    char ch = character;
                                    return new Pair(text2, ch);
                                }
                            }
                        }
                        return null;
                    }
                }
                return null;
            }
        }
        return null;
    }

    private void updateAuxUi(float floatVal) {
        MutableState state = auxUiState;
        Float amount = floatVal;
        state.setValue(amount);
    }

    public final boolean isExtraUi() {
        androidx.compose.runtime.State state = extraUiState;
        return (Boolean) state.getValue();
    }

    public final int getExtendedMutable() {
        IntState intState = extendedMutableIntState;
        return intState.getIntValue();
    }

    public final void setExtraUi(boolean flag) {
        MutableState state = extraUiState;
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }
}
