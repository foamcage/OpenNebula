package zip.nebula.client.feature.combat.crimson;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.MapsKt;
import kotlin.text.MatchResult;
import kotlin.text.MatchResult.Destructured;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.ChatEvents.TabListUpdateEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.skyblock.area.CrimsonFaction;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.ScreenSyncTracker;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.text.StateLogger;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class FactionQuestTracker {

    public static final FactionQuestTracker INSTANCE = new FactionQuestTracker();

    public static final long TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);

    public static final Regex REPUTATION_REGEX = new Regex("(Barbarian|Mage) Reputation:");

    public static final Regex NUMERIC_REGEX = new Regex("([\\d,]+)");

    public static final Regex ACTIVE_NUMERIC_REGEX = new Regex(".*\\((\\d+(?:\\.\\d+)?)%\\)");

    public static final Regex MATCH_REGEX = new Regex("(\\w+)\\s{2,}(\\w+)");

    public static final Regex CURRENT_NUMERIC_REGEX = new Regex(" ([\u2716\u2714]) (.+?)(?: x(\\d+))?");

    public static final Regex DURATION_SECONDS_REGEX = new Regex("(\\S+)\\s+(.+?)(?:\\s+x(\\d+))?");

    public static final Map ENTRIES_BY_KEY;

    public static final Regex ACTIVE_REPUTATION_REGEX = new Regex("\\+(\\d+) (Barbarian|Mage) Reputation");

    public static final Regex ACTIVE_DURATION_SECONDS_REGEX = new Regex("Kill the .+ miniboss (\\d+) times?!");

    public static final Regex ACTIVE_MATCH_REGEX = new Regex("You completed your (\\w+) quest!.*");

    public static final Regex CURRENT_REPUTATION_REGEX = new Regex("You gained \\d+ Reputation for killing the miniboss!");

    public static final Regex CURRENT_MATCH_REGEX = new Regex("(.+) DOWN!");

    public static final Regex FACTION_REGEX = new Regex("Your Damage: ([\\d,]+).*");

    public static final List ITEMS;

    public static CrimsonFaction crimsonFaction;

    public static Integer count;

    public static String label;

    public static String activeLabel;

    public static Float scale;

    public static boolean active;

    public static boolean currentActive;

    public static int counter;

    public static final HashMap cacheMap = new HashMap();

    public static List items = CollectionsKt.emptyList();

    public static List activeItems;

    public static int activeCounter;

    public static long lastTimestamp;

    public static final CooldownTimer cooldownTimer = new CooldownTimer(TIMEOUT_DURATION);

    public static long activeLastTimestamp;

    public static CrimsonMinibossType crimsonBoss;

    public static long currentLastTimestamp;

    public static final StateLogger factionQuests = new StateLogger("Faction Quests");

    private Set collectTrackedSet() {
        Iterable iterable = items;
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item : iterable) {
            FactionQuestTracker.TabQuest tabQuest = (FactionQuestTracker.TabQuest) item;
            list.add(tabQuest.getName());
        }
        return CollectionsKt.toSet((List) list);
    }

    public final int getCounter() {
        return counter;
    }

    private void handleItems(List list) {
        Iterator it = CollectionsKt.withIndex(list).iterator();
        Pair pair;
        while (true) {
            if (it.hasNext()) {
                IndexedValue indexed = (IndexedValue) it.next();
                int idx = indexed.component1();
                String str = (String) indexed.component2();
                MatchResult match = REPUTATION_REGEX.matchEntire(StringsKt.trim(str).toString());
                if (match != null) {
                    MatchResult match2 = match;
                    pair = TuplesKt.to(idx, match2.getGroupValues().get(1));
                } else {
                    pair = null;
                }
                Pair pair2 = pair;
                if (pair2 == null) {
                    continue;
                }
                pair = pair2;
                break;
            }
            pair = null;
            break;
        }
        if (pair != null) {
            Pair pair3 = pair;
            int index = ((Number) pair3.component1()).intValue();
            String text = (String) pair3.component2();
            this.handleTextSafe(text);
            Integer intVal = count;
            String orNull = (String) CollectionsKt.getOrNull(list, index + 1);
            if (orNull != null) {
                String text2 = orNull;
                MatchResult match3 = NUMERIC_REGEX.matchEntire(StringsKt.trim(text2).toString());
                if (match3 != null) {
                    MatchResult match4 = match3;
                    count = StringsKt.toIntOrNull(((String) match4.getGroupValues().get(1)).replace(",", ""));
                }
            }
            if (!Objects.equals(count, intVal)) {
                NebulaChatLogger.logText("Faction Quests", "Reputation " + intVal + " -> " + count);
            }
            String orNull2 = (String) CollectionsKt.getOrNull(list, index + 2);
            if (orNull2 != null) {
                String text3 = orNull2;
                MatchResult match5 = ACTIVE_NUMERIC_REGEX.matchEntire(StringsKt.trim(text3).toString());
                if (match5 != null) {
                    MatchResult match6 = match5;
                    scale = Float.parseFloat((String) match6.getGroupValues().get(1)) / 100.0F;
                }
            }
            String orNull3 = (String) CollectionsKt.getOrNull(list, index + 3);
            if (orNull3 != null) {
                String text4 = orNull3;
                MatchResult match7 = MATCH_REGEX.matchEntire(StringsKt.trim(text4).toString());
                if (match7 != null) {
                    MatchResult match8 = match7;
                    label = (String) match8.getGroupValues().get(1);
                    activeLabel = (String) match8.getGroupValues().get(2);
                }
            }
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (activeItems != null) {
            List list = activeItems;
            activeCounter++;
            if (activeCounter >= 40) {
                activeItems = null;
                NebulaChatLogger.logText("Faction Quests", "The other quests stayed, " + (!items.isEmpty() ? "a new day" : "the first ones read"));
                if (!items.isEmpty()) {
                    this.updateFactionQuests();
                }
                this.handleFactionQuests(list);
            }
        }
    }

    public final boolean hasFactionQuest() {
        return CrimsonFactionProgressStore.INSTANCE.getTimestamp() != null;
    }

    private CrimsonFactionQuest resolveQuestEntry(FactionQuestTracker.TabQuest tabQuest, CrimsonQuestCategory crimsonQuestCategory, Set set) {
        CrimsonFactionQuest crimsonFactionQuest = (CrimsonFactionQuest) cacheMap.get(crimsonQuestCategory);
        if (crimsonFactionQuest != null) {
            CrimsonFactionQuest crimsonFactionQuest2 = crimsonFactionQuest;
            crimsonFactionQuest = Objects.equals(crimsonFactionQuest2.getName(), tabQuest.getName()) ? crimsonFactionQuest2 : null;
        } else {
            crimsonFactionQuest = null;
        }
        CrimsonFactionQuest crimsonFactionQuest3 = crimsonFactionQuest;
        FactionQuestStatus factionQuestStatus;
        if (set.contains(tabQuest.getName())) {
            factionQuestStatus = FactionQuestStatus.COLLECTED;
        } else {
            label65: if (!tabQuest.isDone()) {
                if (crimsonFactionQuest3 != null) {
                    factionQuestStatus = crimsonFactionQuest3.getStage();
                    if (factionQuestStatus != null) {
                        break label65;
                    }
                }
                factionQuestStatus = crimsonQuestCategory == CrimsonQuestCategory.FETCH ? FactionQuestStatus.MISSING_ITEMS : FactionQuestStatus.ACTIVE;
            } else {
                factionQuestStatus = (crimsonFactionQuest3 != null ? crimsonFactionQuest3.getStage() : null) != FactionQuestStatus.CLAIMABLE && (crimsonFactionQuest3 != null ? crimsonFactionQuest3.getStage() : null) != FactionQuestStatus.COLLECTED ? (crimsonQuestCategory == CrimsonQuestCategory.FETCH ? FactionQuestStatus.COLLECTED : FactionQuestStatus.CLAIMABLE) : crimsonFactionQuest3.getStage();
            }
        }
        FactionQuestStatus factionQuestStatus2 = factionQuestStatus;
        if (crimsonFactionQuest3 != null) {
            crimsonFactionQuest = CrimsonFactionQuest.copyWithDefaults(crimsonFactionQuest3, null, null, 0, null, factionQuestStatus2, null, 47, null);
            if (crimsonFactionQuest != null) {
                return crimsonFactionQuest;
            }
        }
        return new CrimsonFactionQuest(crimsonQuestCategory, tabQuest.getName(), tabQuest.getAmount(), null, factionQuestStatus2);
    }

    private void updateFactionQuests() {
        NebulaChatLogger.logText("Faction Quests", "New day: " + this.collectTrackedSet() + " are gone");
        long nowMs = System.currentTimeMillis();
        if (nowMs - lastTimestamp <= 60000L) {
            CrimsonFactionProgressStore.INSTANCE.applyTimestamp(nowMs % 86400000L);
        }
        cacheMap.clear();
        int idx = counter++;
    }

    public final Map getCacheMap() {
        return cacheMap;
    }

    public final Map getEntriesByKey() {
        return active ? CrimsonFactionProgressStore.INSTANCE.resolveLookupMap(this.collectTrackedSet()) : MapsKt.emptyMap();
    }

    public final CrimsonFaction getCrimsonFaction() {
        return crimsonFaction;
    }

    @Subscribe
    public final void onTabListUpdateEvent(TabListUpdateEvent tabListUpdateEvent) {
        if (tabListUpdateEvent.isState() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRIMSON_ISLE) {
            List strippedLines = TabListManager.INSTANCE.getStrippedLines();
            this.handleItems(strippedLines);
            this.handleItemsNow(strippedLines);
        }
    }

    private void handleItemsNow(List list) {
        int idx = 0;
        Iterator it = list.iterator();
        int index;
        index = -1;
        while (it.hasNext()) {
            Object obj = it.next();
            String str = (String) obj;
            if (Objects.equals(StringsKt.trim(str).toString(), "Faction Quests:")) {
                index = idx;
                break;
            }
            idx++;
        }
        int index2 = index;
        if (index2 >= 0) {
            Iterable iterable = CollectionsKt.drop(list, index2 + 1);
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item : iterable) {
                String text = (String) item;
                list2.add(StringsKt.trimEnd(text).toString());
            }
            List list3 = (List) list2;
            Iterable iterable2 = list3;
            Regex regex = CURRENT_NUMERIC_REGEX;
            ArrayList list4 = new ArrayList();
            for (Object item2 : iterable2) {
                CharSequence text2 = (CharSequence) item2;
                if (!regex.matches(text2)) {
                    break;
                }
                list4.add(item2);
            }
            List list5 = list4;
            if (!list5.isEmpty()) {
                String orNull = (String) CollectionsKt.getOrNull(list3, list5.size());
                if ((orNull != null) && (orNull.length() == 0)) {
                    Iterable iterable3 = list5;
                    Regex regex2 = CURRENT_NUMERIC_REGEX;
                    Collection list6 = new ArrayList();
                    for (Object item3 : iterable3) {
                        CharSequence text3 = (CharSequence) item3;
                        MatchResult match = regex2.matchEntire(text3);
                        if (match != null) {
                            MatchResult match2 = match;
                            list6.add(match2);
                        }
                    }
                    Iterable iterable4 = (List) list6;
                    Collection list7 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable4, 10));
                    for (Object item4 : iterable4) {
                        MatchResult match3 = (MatchResult) item4;
                        Destructured destructured = match3.getDestructured();
                        String text4 = (String) destructured.getMatch().getGroupValues().get(1);
                        String text5 = (String) destructured.getMatch().getGroupValues().get(2);
                        String text6 = (String) destructured.getMatch().getGroupValues().get(3);
                        Integer parsedInt = StringsKt.toIntOrNull(text6);
                        list7.add(new FactionQuestTracker.TabQuest(text5, parsedInt != null ? parsedInt : 1, Objects.equals(text4, "\u2714")));
                    }
                    List list8 = (List) list7;
                    Iterable iterable5 = list8;
                    list7 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable5, 10));
                    for (Object item5 : iterable5) {
                        FactionQuestTracker.TabQuest tabQuest = (FactionQuestTracker.TabQuest) item5;
                        list7.add(tabQuest.getName());
                    }
                    if (Objects.equals(CollectionsKt.toSet((List) list7), this.collectTrackedSet())) {
                        activeItems = null;
                        lastTimestamp = System.currentTimeMillis();
                        this.handleFactionQuests(list8);
                    } else if (!Objects.equals(list8, activeItems)) {
                        NebulaChatLogger.logText("Faction Quests", "Tab shows other quests than " + this.collectTrackedSet() + ": " + list8 + ", taken once they stay for 40 ticks");
                        activeItems = list8;
                        activeCounter = 0;
                    }
                    return;
                }
            }
        }
    }

    public final String getLabel() {
        return label;
    }

    private void handleText(String str) {
        long nowMs = System.currentTimeMillis();
        if (CURRENT_REPUTATION_REGEX.matches(str)) {
            long val = nowMs - currentLastTimestamp;
            Object obj = crimsonBoss;
            if (crimsonBoss == null) {
                obj = "no boss";
            }
            Object item = obj;
            long val2 = val;
            NebulaChatLogger.logText("Faction Quests", "A mini-boss reward came, " + val2 + " ms after " + item + " went down");
            activeLastTimestamp = nowMs;
        }
        Object match = CURRENT_MATCH_REGEX.matchEntire(str);
        if (match != null) {
            MatchResult match2 = ((MatchResult) match);
            Iterable entries = CrimsonMinibossType.getEntries();
            Iterator it = entries.iterator();
            match = null;
            while (it.hasNext()) {
                Object item2 = it.next();
                CrimsonMinibossType crimsonMinibossType = (CrimsonMinibossType) item2;
                if (Objects.equals(crimsonMinibossType.getLabel().toUpperCase(Locale.ROOT), match2.getGroupValues().get(1))) {
                    match = item2;
                    break;
                }
            }
            Object crimsonMinibossType2 = (match);
            if ((CrimsonMinibossType)(match) != null) {
                CrimsonMinibossType crimsonMinibossType3 = ((CrimsonMinibossType) crimsonMinibossType2);
                long val3 = nowMs - activeLastTimestamp;
                boolean hasCrimsonMinibossType = INSTANCE.hasCrimsonMinibossType(crimsonMinibossType3);
                long val4 = val3;
                NebulaChatLogger.logText("Faction Quests", crimsonMinibossType3 + " went down, " + val4 + " ms after the last reward, paid today already " + hasCrimsonMinibossType);
                crimsonBoss = crimsonMinibossType3;
                currentLastTimestamp = nowMs;
            }
        }
        if (crimsonBoss != null) {
            CrimsonMinibossType crimsonMinibossType4 = crimsonBoss;
            if (Math.abs(activeLastTimestamp - currentLastTimestamp) <= 2000L) {
                this.handleCrimsonMinibossType(crimsonMinibossType4, crimsonMinibossType4.getLabel() + "'s reward for today is taken");
            } else {
                match = FACTION_REGEX.matchEntire(str);
                if (match != null) {
                    List groups = ((MatchResult) match).getGroupValues();
                    if (groups != null) {
                        String text = (String) groups.get(1);
                        if (text != null) {
                            String text2 = text.replace(",", "");
                            if (text2 != null) {
                                Long parsedLong = StringsKt.toLongOrNull(text2);
                                if (parsedLong != null) {
                                    long val5 = parsedLong;
                                    if (nowMs - currentLastTimestamp > 2000L) {
                                        return;
                                    }
                                    if (val5 >= 250000L) {
                                        String label2 = crimsonMinibossType4.getLabel();
                                        this.handleCrimsonMinibossType(crimsonMinibossType4, "No reward for " + label2 + " after " + val5 + " damage, today's was taken before");
                                        return;
                                    }
                                    crimsonBoss = null;
                                    NebulaChatLogger.logText("Faction Quests", val5 + " damage to " + crimsonMinibossType4.getLabel() + " is under the 250000 a reward needs");
                                    return;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public final Integer getCount() {
        return count;
    }

    public final void updateFactionQuestsNow() {
        NebulaChatLogger.logText("Faction Quests", "Forgetting " + cacheMap.values());
        cacheMap.clear();
    }

    private void handleTextNow(String str) {
        Iterable iterable = ITEMS;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = true;
        } else {
            Iterator it = iterable.iterator();
            flag = true;
            while (it.hasNext()) {
                Object obj = it.next();
                String text = (String) obj;
                if (str.startsWith(text)) {
                    flag = false;
                    break;
                }
            }
        }
        if (!flag) {
            CrimsonFetchNpc PABLO = CrimsonFetchNpc.PABLO;
            NebulaChatLogger.logText("Faction Quests", "Pablo got his flower, the next one is due in " + KotlinStdlib.durationToString(PABLO.getTimestamp()));
            CrimsonFactionProgressStore.INSTANCE.processAVORIUSEnum(PABLO, PABLO.getTimestamp());
        }
    }

    public final void handleCrimsonQuestCategory(CrimsonQuestCategory crimsonQuestCategory, FactionQuestStatus factionQuestStatus) {
        Object crimsonFactionQuest;
        label20: {
            crimsonFactionQuest = cacheMap.get(crimsonQuestCategory);
            if (crimsonFactionQuest != null) {
                crimsonFactionQuest = ((((CrimsonFactionQuest) crimsonFactionQuest).getStage()));
                if (crimsonFactionQuest != null) {
                    break label20;
                }
            }
            crimsonFactionQuest = (("not known"));
        }
        NebulaChatLogger.logText("Faction Quests", crimsonQuestCategory + ": " + crimsonFactionQuest + " -> " + factionQuestStatus);
        CrimsonFactionQuest crimsonFactionQuest2 = (CrimsonFactionQuest) cacheMap.get(crimsonQuestCategory);
        if (crimsonFactionQuest2 != null) {
            CrimsonFactionQuest crimsonFactionQuest3 = crimsonFactionQuest2;
            cacheMap.put(crimsonQuestCategory, CrimsonFactionQuest.copyWithDefaults(crimsonFactionQuest3, null, null, 0, null, factionQuestStatus, null, 47, null));
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        this.handleText(str);
        this.handleTextDirect(str);
        this.handleTextNow(str);
        MatchResult match = ACTIVE_MATCH_REGEX.matchEntire(str);
        if (match != null) {
            List groups = match.getGroupValues();
            if (groups != null) {
                String text = (String) groups.get(1);
                if (text != null) {
                    String text2 = text;
                    NebulaChatLogger.logText("Faction Quests", "Chat says the " + text2 + " quest is completed, which is " + CrimsonQuestCategory.Companion.saveData(text2));
                    CrimsonQuestCategory crimsonQuestCategory = CrimsonQuestCategory.Companion.saveData(text2);
                    if (crimsonQuestCategory != null) {
                        CrimsonQuestCategory crimsonQuestCategory2 = crimsonQuestCategory;
                        INSTANCE.handleCrimsonQuestCategory(crimsonQuestCategory2, FactionQuestStatus.CLAIMABLE);
                    }
                    return;
                }
            }
        }
    }

    public final void handleCrimsonQuestCategoryAlt(CrimsonQuestCategory crimsonQuestCategory, BlockPos pos) {
        if (active) {
            CrimsonFactionProgressStore.INSTANCE.processItemSet(this.collectTrackedSet(), crimsonQuestCategory, pos);
        }
    }

    private void handleCrimsonMinibossType(CrimsonMinibossType crimsonMinibossType, String str) {
        crimsonBoss = null;
        activeLastTimestamp = 0L;
        if (!this.hasCrimsonMinibossType(crimsonMinibossType)) {
            NebulaChatLogger.logText("Faction Quests", str);
        }
        this.setCrimsonMinibossType(crimsonMinibossType);
    }

    public final boolean shouldFactionQuest() {
        return active || CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null);
    }

    private void handleTextSafe(String str) {
        CrimsonFaction crimsonFaction2 = CrimsonFaction.Companion.saveData(str);
        if (crimsonFaction2 != null) {
            CrimsonFaction crimsonFaction3 = crimsonFaction2;
            if (crimsonFaction != crimsonFaction3) {
                CrimsonFaction crimsonFaction4 = crimsonFaction;
                CrimsonFaction barbarianEnum = CrimsonFactionProgressStore.INSTANCE.getBARBARIANEnum();
                CrimsonFaction crimsonFaction5 = crimsonFaction4;
                NebulaChatLogger.logText("Faction Quests", "Faction " + crimsonFaction5 + " -> " + crimsonFaction3 + ", saved " + barbarianEnum);
            }
            crimsonFaction = crimsonFaction3;
            if (CrimsonFactionProgressStore.INSTANCE.getBARBARIANEnum() != crimsonFaction3) {
                CrimsonFactionProgressStore.INSTANCE.applyBARBARIANEnum(crimsonFaction3);
            }
        }
    }

    static {
        Pair[] pairs = new Pair[] { TuplesKt.to('\u24b9', 'D'), TuplesKt.to('\u24b8', 'C'), TuplesKt.to('\u24b7', 'B'), TuplesKt.to('\u24b6', 'A'), TuplesKt.to('\u24c8', 'S') };
        ENTRIES_BY_KEY = MapsKt.mapOf(pairs);
        String[] strs = new String[] { "[NPC] Pablo: Thank you for supporting my passion.", "[NPC] Pablo: Great, back to painting!" };
        ITEMS = CollectionsKt.listOf(strs);
    }

    public final boolean hasCrimsonMinibossType(CrimsonMinibossType crimsonMinibossType) {
        CrimsonFactionQuest crimsonFactionQuest = (CrimsonFactionQuest) cacheMap.get(CrimsonQuestCategory.MINIBOSS);
        if (crimsonFactionQuest != null) {
            CrimsonFactionQuest crimsonFactionQuest2 = crimsonFactionQuest;
            crimsonFactionQuest = Objects.equals(crimsonFactionQuest2.getName(), crimsonMinibossType.getLabel()) ? crimsonFactionQuest2 : null;
        } else {
            crimsonFactionQuest = null;
        }
        CrimsonFactionQuest crimsonFactionQuest3 = crimsonFactionQuest;
        return !((crimsonFactionQuest3 != null ? crimsonFactionQuest3.getStage() : null) != FactionQuestStatus.CLAIMABLE && (crimsonFactionQuest3 != null ? crimsonFactionQuest3.getStage() : null) != FactionQuestStatus.COLLECTED) || (CrimsonFactionProgressStore.INSTANCE.resolveItemSet(this.collectTrackedSet()).contains(crimsonMinibossType.getLabel() + " kill"));
    }

    private void handleFactionQuests(List list) {
        if (!Objects.equals(list, items)) {
            NebulaChatLogger.logText("Faction Quests", "Tab: " + list);
        }
        items = list;
        active = true;
        Iterable iterable = list;
        Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item : iterable) {
            FactionQuestTracker.TabQuest tabQuest = (FactionQuestTracker.TabQuest) item;
            Iterable values = cacheMap.values();
            Iterator it = values.iterator();
            Object obj;
            obj = null;
            while (it.hasNext()) {
                Object item3 = it.next();
                CrimsonFactionQuest crimsonFactionQuest = (CrimsonFactionQuest) item3;
                if (Objects.equals(crimsonFactionQuest.getName(), tabQuest.getName())) {
                    obj = (CrimsonFactionQuest) item3;
                    break;
                }
            }
            label46: {
                if (obj != null) {
                    obj = ((CrimsonFactionQuest)(obj)).getCategory();
                    if (obj != null) {
                        break label46;
                    }
                }
                obj = CrimsonQuestCategory.Companion.computeCrimsonQuestCategory(tabQuest.getName());
            }
            list2.add(obj);
        }
        List list3 = (List) list2;
        currentActive = list3.contains(null);
        Set set = CrimsonFactionProgressStore.INSTANCE.resolveItemSet(this.collectTrackedSet());
        Iterable iterable2 = CollectionsKt.zip(list, list3);
        for (Object item2 : iterable2) {
            Pair pair = (Pair) item2;
            FactionQuestTracker.TabQuest tabQuest2 = (FactionQuestTracker.TabQuest) pair.component1();
            CrimsonQuestCategory crimsonQuestCategory = (CrimsonQuestCategory) pair.component2();
            if (crimsonQuestCategory != null) {
                cacheMap.put(crimsonQuestCategory, INSTANCE.resolveQuestEntry(tabQuest2, crimsonQuestCategory, set));
            }
        }
        StateLogger stateLogger = factionQuests;
        Collection values2 = cacheMap.values();
        boolean flag = currentActive;
        Collection collection = values2;
        stateLogger.log("Known: " + collection + ", collected " + set + ", a quest tab can't tell " + flag + " (categories " + list3 + ")");
    }

    public final String getActiveLabel() {
        return activeLabel;
    }

    public final long getFactionQuest() {
        Long timestamp = CrimsonFactionProgressStore.INSTANCE.getTimestamp();
        return Math.floorMod((timestamp != null ? timestamp : 0L) - System.currentTimeMillis(), 86400000L);
    }

    public final boolean isCurrentActive() {
        return currentActive;
    }

    public final void setCrimsonMinibossType(CrimsonMinibossType crimsonMinibossType) {
        CrimsonFactionProgressStore.INSTANCE.processItemSet(this.collectTrackedSet(), crimsonMinibossType.getLabel() + " kill");
    }

    public final Float getScale() {
        return scale;
    }

    private void handleTextDirect(String str) {
        if (str.startsWith("[NPC] Suus: Thanks for finding his toy again")) {
            CrimsonFetchNpc SUUS = CrimsonFetchNpc.SUUS;
            NebulaChatLogger.logText("Faction Quests", "Suus got his Toy, the next one is due in " + KotlinStdlib.durationToString(SUUS.getTimestamp()));
            CrimsonFactionProgressStore.INSTANCE.processAVORIUSEnum(SUUS, SUUS.getTimestamp());
            CrimsonFactionProgressStore.INSTANCE.logText(null);
        }
    }

    private CrimsonFactionQuest resolveQuestEntry(ScreenSyncTracker.NamedEntry namedEntry) {
        MatchResult match = null;
        MatchResult match2 = null;
        Object obj = null;
        FactionQuestStatus factionQuestStatus = null;
        Object crimsonQuestCategory = CrimsonQuestCategory.Companion.saveData(StringsKt.trim(namedEntry.getText()).toString());
        if (crimsonQuestCategory == null) {
            return null;
        } else {
            CrimsonQuestCategory crimsonQuestCategory2 = ((CrimsonQuestCategory) crimsonQuestCategory);
            ItemStack stack = (ItemStack) namedEntry.getLookupMap().get(22);
            if (stack != null) {
                int idx = 0;
                ItemStack stack2 = Objects.equals(stack.getItem(), Items.BOOK) ? stack : null;
                if (stack2 != null) {
                    ItemStack stack3 = stack2;
                    Iterable iterable = SkyBlockItemUtils.resolveItems(stack3);
                    Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                    for (Object item : iterable) {
                        String str = (String) item;
                        list.add(StringsKt.trim(NebulaRuntime.parseTextSecondary(str)).toString());
                    }
                    List list2 = (List) list;
                    String text = StringsKt.trim(NebulaRuntime.parseTextSecondary(stack3.getHoverName().getString())).toString();
                    NebulaChatLogger.logText("Faction Quests", "The " + crimsonQuestCategory2 + " menu's book is '" + text + "' with " + list2);
                    Iterable iterable2 = list2;
                    Regex regex = ACTIVE_REPUTATION_REGEX;
                    Iterator it = iterable2.iterator();
                    match = null;
                    while (it.hasNext()) {
                            CharSequence text2 = (CharSequence) it.next();
                            MatchResult match3 = KotlinStringUtils.regexFind(regex, text2);
                            if (match3 == null) {
                                continue;
                            }
                            match = match3;
                            break;
                        }
                    if (match == null) {
                        Object item2 = null;
                        NebulaChatLogger.logText("Faction Quests", "No reward line in the book");
                        return (CrimsonFactionQuest) item2;
                    }
                    MatchResult match4 = match;
                    MatchResult match5 = DURATION_SECONDS_REGEX.matchEntire(StringsKt.trim(NebulaRuntime.parseTextSecondary(stack3.getHoverName().getString())).toString());
                    if (match5 == null) {
                        Object item3 = null;
                        NebulaChatLogger.logText("Faction Quests", "The book's name isn't a quest's");
                        return (CrimsonFactionQuest) item3;
                    }
                    MatchResult match6 = match5;
                    Integer parsedInt = StringsKt.toIntOrNull((String) match6.getGroupValues().get(3));
                    int index;
                    if (parsedInt != null) {
                        index = parsedInt;
                    } else {
                        Iterable iterable3 = list2;
                        Regex regex2 = ACTIVE_DURATION_SECONDS_REGEX;
                        Iterator it2 = iterable3.iterator();
                        match2 = null;
                        while (it2.hasNext()) {
                            CharSequence text3 = (CharSequence) it2.next();
                            MatchResult match7 = regex2.matchEntire(text3);
                            if (match7 != null) {
                                match2 = match7;
                                break;
                            }
                        }
                        label116: {
                            if (match2 != null) {
                                List groups = match2.getGroupValues();
                                if (groups != null) {
                                    String text4 = (String) groups.get(1);
                                    if (text4 != null) {
                                        obj = Integer.parseInt(text4);
                                        break label116;
                                    }
                                }
                            }
                            obj = null;
                        }
                        index = obj != null ? ((Number)(obj)).intValue() : 1;
                    }
                    idx = index;
                    ListIterator listIterator = list2.listIterator(list2.size());
                    while (true) {
                        if (listIterator.hasPrevious()) {
                            Object item4 = listIterator.previous();
                            String text5 = (String) item4;
                            if (text5.length() <= 0) {
                                continue;
                            }
                            crimsonQuestCategory = item4;
                            break;
                        }
                        crimsonQuestCategory = null;
                        break;
                    }
                    label101: {
                        Object text6 = (crimsonQuestCategory);
                        if (text6 != null) {
                            switch(text6.hashCode()) {
                                case 183181625:
                                    if (text6.equals("COMPLETE")) {
                                        factionQuestStatus = FactionQuestStatus.COLLECTED;
                                        break label101;
                                    }
                                    break;
                                case 404233292:
                                    if (text6.equals("You don't have the required items!")) {
                                        factionQuestStatus = FactionQuestStatus.MISSING_ITEMS;
                                        break label101;
                                    }
                                    break;
                                case 936480347:
                                    if (text6.equals("Click to complete!")) {
                                        factionQuestStatus = FactionQuestStatus.DELIVERABLE;
                                        break label101;
                                    }
                                    break;
                                case 2055515246:
                                    if (text6.equals("Click to claim rewards!")) {
                                        factionQuestStatus = FactionQuestStatus.CLAIMABLE;
                                        break label101;
                                    }
                            }
                        }
                        factionQuestStatus = FactionQuestStatus.ACTIVE;
                    }
                    FactionQuestStatus factionQuestStatus2 = factionQuestStatus;
                    this.handleTextSafe((String) match4.getGroupValues().get(2));
                    return new CrimsonFactionQuest(crimsonQuestCategory2, (String) match6.getGroupValues().get(2), idx, Integer.parseInt((String) match4.getGroupValues().get(1)), factionQuestStatus2, (Character) ENTRIES_BY_KEY.get(StringsKt.firstOrNull((CharSequence) match6.getGroupValues().get(1))));
                }
            }
            Object item5;
            String text7;
            label152: {
                item5 = null;
                if (stack != null) {
                    Component hoverName = stack.getHoverName();
                    if (hoverName != null) {
                        text7 = hoverName.getString();
                        if (text7 != null) {
                            text7 = NebulaRuntime.parseTextSecondary(text7);
                            break label152;
                        }
                    }
                }
                text7 = null;
            }
            NebulaChatLogger.logText("Faction Quests", "The " + crimsonQuestCategory2 + " menu has no book in slot 22, but " + text7);
            return (CrimsonFactionQuest) item5;
        }
    }

    public final boolean isActive() {
        return active;
    }

    @Subscribe
    public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRIMSON_ISLE) {
            CrimsonFactionQuest crimsonFactionQuest = this.resolveQuestEntry(inventoryOpened.getInventory());
            if (crimsonFactionQuest != null) {
                CrimsonFactionQuest crimsonFactionQuest2 = crimsonFactionQuest;
                NebulaChatLogger.logText("Faction Quests", "Board: " + crimsonFactionQuest2 + ", it was " + cacheMap.get(crimsonFactionQuest2.getCategory()));
                cacheMap.put(crimsonFactionQuest2.getCategory(), crimsonFactionQuest2);
                if (crimsonFactionQuest2.getStage() == FactionQuestStatus.COLLECTED && active) {
                    CrimsonFactionProgressStore.INSTANCE.processItemSet(this.collectTrackedSet(), crimsonFactionQuest2.getName());
                }
            }
        }
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        if (active) {
            NebulaChatLogger.logText("Faction Quests", "A new world, tab isn't read yet");
        }
        active = false;
        activeItems = null;
        cooldownTimer.reset();
    }

   public final static class TabQuest {
      public final String name;
      public final int amount;
      public final boolean done;

      public TabQuest(String name2, int amount2, boolean done2) {
         this.name = name2;
         this.amount = amount2;
         this.done = done2;
      }

      public final String getName() {
         return this.name;
      }

      public final int getAmount() {
         return this.amount;
      }

      public final boolean isDone() {
         return this.done;
      }

      @Override
      public String toString() {
         boolean done2 = this.done;
         int amount2 = this.amount;
         String name2 = this.name;
         return "TabQuest(name=" + name2 + ", amount=" + amount2 + ", done=" + done2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.name.hashCode();
         idx = idx * 31 + Integer.hashCode(this.amount);
         return idx * 31 + Boolean.hashCode(this.done);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FactionQuestTracker.TabQuest)) {
            return false;
         } else {
            FactionQuestTracker.TabQuest tabQuest = (FactionQuestTracker.TabQuest)other;
            if (!Objects.equals(this.name, tabQuest.name)) {
               return false;
            } else {
               return !(this.amount != tabQuest.amount) && (this.done == tabQuest.done);
            }
         }
      }
   }
}
