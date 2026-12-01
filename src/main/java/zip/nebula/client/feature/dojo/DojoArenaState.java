package zip.nebula.client.feature.dojo;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.text.MatchGroup;
import kotlin.text.MatchGroupCollection;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.text.jdk8.RegexExtensionsJDK8Kt;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ScoreboardUpdateEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
public final class DojoArenaState {

    public static final DojoArenaState INSTANCE = new DojoArenaState();

    public static boolean enabled;

    public static DojoChallengeType dojoChallengeType = DojoChallengeType.None;

    public static int count;

    public static Integer index;

    public static final Regex CHALLENGE_NAME_PATTERN = new Regex("Challenge: (?<name>.*)");

    public static final Regex POINTS_POINTS_PATTERN = new Regex("Points: (?<points>[\\d,]+)");

    public final void setIndex(Integer intVal) {
        index = intVal;
    }

    public final DojoChallengeType getDojoChallengeType() {
        return dojoChallengeType;
    }

    public final Integer getIndex() {
        return index;
    }

    public final boolean isEnabled() {
        return enabled;
    }

    private void updateState() {
        enabled = false;
        dojoChallengeType = DojoChallengeType.None;
        count = 0;
        index = null;
    }

    @Subscribe
    public final void onScoreboardUpdateEvent(ScoreboardUpdateEvent scoreboardUpdateEvent) {
        MatchResult match = null;
        Object obj = null;
        DojoChallengeType dojoChallengeType2 = null;
        MatchResult match2 = null;
        Iterable secondaryItems = TabListStateTracker.INSTANCE.getSecondaryItems();
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(secondaryItems, 10));
        for (Object item : secondaryItems) {
            String str = (String) item;
            list.add(NebulaRuntime.parseTextPrimary(str));
        }
        List list2 = (List) list;
        Iterable iterable = list2;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = false;
        } else {
            Iterator it = iterable.iterator();
            flag = false;
            while (it.hasNext()) {
                Object item2 = it.next();
                String text = (String) item2;
                if (text.contains("Dojo Arena")) {
                    flag = true;
                    break;
                }
            }
        }
        boolean matched = flag;
        if (!matched) {
            if (enabled) {
                this.updateState();
            }
        } else {
            enabled = true;
            Iterator it2 = list2.iterator();
            match = null;
            while (it2.hasNext()) {
                    String text2 = (String) it2.next();
                    MatchResult match3 = KotlinStringUtils.regexFind(CHALLENGE_NAME_PATTERN, text2);
                    if (match3 == null) {
                        continue;
                    }
                    match = match3;
                    break;
                }
            label102: {
                MatchResult match4 = match;
                if (match4 != null) {
                    MatchGroupCollection groups = match4.getGroups();
                    if (groups != null) {
                        MatchGroup matchGroup = RegexExtensionsJDK8Kt.get(groups, "name");
                        if (matchGroup != null) {
                            String value = matchGroup.getValue();
                            if (value != null) {
                                String text3 = value;
                                Iterable entries = DojoChallengeType.getEntries();
                                Iterator it3 = entries.iterator();
                                obj = null;
                                while (it3.hasNext()) {
                                    Object item3 = it3.next();
                                    DojoChallengeType dojoChallengeType3 = (DojoChallengeType) item3;
                                    if (Objects.equals(dojoChallengeType3.name(), text3)) {
                                        obj = item3;
                                        break;
                                    }
                                }
                                DojoChallengeType dojoChallengeType4 = (DojoChallengeType) obj;
                                if (dojoChallengeType4 != null) {
                                    dojoChallengeType2 = dojoChallengeType4;
                                    break label102;
                                }
                            }
                        }
                    }
                }
                dojoChallengeType2 = DojoChallengeType.None;
            }
            dojoChallengeType = dojoChallengeType2;
            Iterator it4 = list2.iterator();
            match2 = null;
            while (it4.hasNext()) {
                    String text4 = (String) it4.next();
                    MatchResult match5 = KotlinStringUtils.regexFind(POINTS_POINTS_PATTERN, text4);
                    if (match5 == null) {
                        continue;
                    }
                    match2 = match5;
                    break;
                }
            if (match2 != null) {
                MatchGroupCollection groups2 = match2.getGroups();
                if (groups2 != null) {
                    MatchGroup matchGroup2 = RegexExtensionsJDK8Kt.get(groups2, "points");
                    if (matchGroup2 != null) {
                        String value2 = matchGroup2.getValue();
                        if (value2 != null) {
                            String text5 = value2.replace(",", "");
                            if (text5 != null) {
                                Integer parsedInt = StringsKt.toIntOrNull(text5);
                                if (parsedInt != null) {
                                    int idx = parsedInt.intValue();
                                    count = idx;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.updateState();
    }

    public final boolean isReady() {
        boolean flag;
        if (index != null) {
            int idx = index.intValue();
            flag = count >= idx;
        } else {
            flag = false;
        }
        return flag;
    }

    public final int getCount() {
        return count;
    }
}
