package zip.nebula.client.feature.combat.crimson;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.feature.dojo.DojoChallengeType;
import zip.nebula.client.feature.fishing.mechanics.TrophyFishType;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.combat.core.TrophyFishingSpot;
public final class CrimsonQuestDispatcher {

    public static final CrimsonQuestDispatcher INSTANCE = new CrimsonQuestDispatcher();

    public final CrimsonQuestPlanner resolveCrimsonQuestPlanner(CrimsonQuestDispatcher.Input input) {
        CrimsonQuestPlanner crimsonQuestPlanner = this.resolveCrimsonQuestPlannerNow(input);
        return input.isKitAway() && !(crimsonQuestPlanner instanceof CrimsonQuestPlanner.Dojo) ? CrimsonQuestPlanner.RestoreKit.INSTANCE : crimsonQuestPlanner;
    }

    private CrimsonQuestPlanner resolveCrimsonQuestPlannerNow(CrimsonQuestDispatcher.Input input) {
        if (input.isNeedsBoard()) {
            return CrimsonQuestPlanner.ReadBoard.INSTANCE;
        } else {
            Object retryBoss = input.getRetryBoss();
            if (retryBoss != null) {
                CrimsonMinibossType crimsonMinibossType = ((CrimsonMinibossType) retryBoss);
                CrimsonQuestPlanner crimsonQuestPlanner = INSTANCE.resolveCrimsonQuestPlanner(crimsonMinibossType, input);
                if (crimsonQuestPlanner != null) {
                    CrimsonQuestPlanner crimsonQuestPlanner2 = crimsonQuestPlanner;
                    return crimsonQuestPlanner2;
                }
            }
            Iterable quests = input.getQuests();
            Collection list = new ArrayList();
            for (Object item : quests) {
                CrimsonFactionQuest crimsonFactionQuest = (CrimsonFactionQuest) item;
                if (!input.getBlocked().containsKey(crimsonFactionQuest.getText())) {
                    list.add(item);
                }
            }
            List list2 = (List) list;
            if (input.isFetch()) {
                Iterable iterable = list2;
                Iterator it = iterable.iterator();
                retryBoss = null;
                while (it.hasNext()) {
                    Object obj = it.next();
                    CrimsonFactionQuest crimsonFactionQuest2 = (CrimsonFactionQuest) obj;
                    if (crimsonFactionQuest2.getCategory() == CrimsonQuestCategory.FETCH && crimsonFactionQuest2.getStage() == FactionQuestStatus.MISSING_ITEMS) {
                        retryBoss = obj;
                        break;
                    }
                }
                Object crimsonFactionQuest3 = (retryBoss);
                if (crimsonFactionQuest3 != null) {
                    return new CrimsonQuestPlanner.Fetch(((CrimsonFactionQuest) crimsonFactionQuest3));
                }
            }
            Iterable iterable2 = list2;
            boolean flag;
            if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                flag = false;
            } else {
                Iterator it2 = iterable2.iterator();
                flag = false;
                while (it2.hasNext()) {
                    Object item2 = it2.next();
                    CrimsonFactionQuest crimsonFactionQuest4 = (CrimsonFactionQuest) item2;
                    if (crimsonFactionQuest4.getStage().isEnabled()) {
                        flag = true;
                        break;
                    }
                }
            }
            boolean matched = flag;
            if (matched && input.isAtBoard()) {
                return CrimsonQuestPlanner.Claim.INSTANCE;
            } else {
                Iterable iterable3 = list2;
                Iterator it3 = iterable3.iterator();
                retryBoss = null;
                while (it3.hasNext()) {
                    Object item3 = it3.next();
                    CrimsonFactionQuest crimsonFactionQuest5 = (CrimsonFactionQuest) item3;
                    if (input.isFishing() && crimsonFactionQuest5.getCategory() == CrimsonQuestCategory.FISHING && crimsonFactionQuest5.getStage() == FactionQuestStatus.ACTIVE) {
                        retryBoss = item3;
                        break;
                    }
                }
                Object crimsonFactionQuest6 = (retryBoss);
                TrophyFishType trophyFishType;
                if (crimsonFactionQuest6 != null) {
                    trophyFishType = TrophyFishType.Companion.saveData(((CrimsonFactionQuest) crimsonFactionQuest6).getName());
                } else {
                    trophyFishType = null;
                }
                TrophyFishType trophyFishType2 = trophyFishType;
                TrophyFishingSpot trophyFishingSpot = trophyFishType2 != null ? trophyFishType2.getContext() : null;
                if (crimsonFactionQuest6 == null || trophyFishType2 == null || trophyFishingSpot == null) {
                    Iterable iterable4 = list2;
                    Iterator it4 = iterable4.iterator();
                    retryBoss = null;
                    while (it4.hasNext()) {
                        Object item4 = it4.next();
                        CrimsonFactionQuest crimsonFactionQuest7 = (CrimsonFactionQuest) item4;
                        if (input.isDojo() && crimsonFactionQuest7.getCategory() == CrimsonQuestCategory.DOJO && crimsonFactionQuest7.getStage() == FactionQuestStatus.ACTIVE) {
                            retryBoss = item4;
                            break;
                        }
                    }
                    Object crimsonFactionQuest8 = (retryBoss);
                    DojoChallengeType dojoChallengeType;
                    if (crimsonFactionQuest8 != null) {
                        dojoChallengeType = FactionQuestData.INSTANCE.parseDojoChallenge(((CrimsonFactionQuest) crimsonFactionQuest8).getName());
                    } else {
                        dojoChallengeType = null;
                    }
                    DojoChallengeType dojoChallengeType2 = dojoChallengeType;
                    if (crimsonFactionQuest8 != null && dojoChallengeType2 != null) {
                        return new CrimsonQuestPlanner.Dojo(((CrimsonFactionQuest) crimsonFactionQuest8), dojoChallengeType2);
                    } else {
                        Iterable iterable5 = list2;
                        Iterator it5 = iterable5.iterator();
                        retryBoss = null;
                        while (it5.hasNext()) {
                            Object item5 = it5.next();
                            CrimsonFactionQuest crimsonFactionQuest9 = (CrimsonFactionQuest) item5;
                            if (input.isRescue() && crimsonFactionQuest9.getCategory() == CrimsonQuestCategory.RESCUE && crimsonFactionQuest9.getStage() == FactionQuestStatus.ACTIVE) {
                                retryBoss = item5;
                                break;
                            }
                        }
                        Object crimsonFactionQuest10 = (retryBoss);
                        Character character = crimsonFactionQuest10 != null ? ((CrimsonFactionQuest) crimsonFactionQuest10).getTier() : null;
                        if (crimsonFactionQuest10 != null && character != null && CrimsonIsleLandmarks.INSTANCE.getENTRIES_BY_KEY().containsKey(character)) {
                            return new CrimsonQuestPlanner.Rescue(((CrimsonFactionQuest) crimsonFactionQuest10), character);
                        } else {
                            Iterable iterable6 = list2;
                            Iterator it6 = iterable6.iterator();
                            retryBoss = null;
                            while (it6.hasNext()) {
                                Object item6 = it6.next();
                                CrimsonFactionQuest crimsonFactionQuest11 = (CrimsonFactionQuest) item6;
                                if (input.isBossQuests() && crimsonFactionQuest11.getCategory() == CrimsonQuestCategory.MINIBOSS && crimsonFactionQuest11.getStage() == FactionQuestStatus.ACTIVE && !input.getBlocked().containsKey(crimsonFactionQuest11.getName()) && !input.getAwayBosses().contains(crimsonFactionQuest11.getName())) {
                                    retryBoss = item6;
                                    break;
                                }
                            }
                            Object crimsonFactionQuest12 = (retryBoss);
                            if (crimsonFactionQuest12 != null) {
                                retryBoss = CrimsonMinibossType.Companion.saveData(((CrimsonFactionQuest) crimsonFactionQuest12).getName());
                                if (retryBoss != null) {
                                    CrimsonMinibossType crimsonMinibossType2 = ((CrimsonMinibossType) retryBoss);
                                    CrimsonQuestPlanner crimsonQuestPlanner3 = INSTANCE.resolveCrimsonQuestPlanner(crimsonMinibossType2, input);
                                    if (crimsonQuestPlanner3 != null) {
                                        CrimsonQuestPlanner crimsonQuestPlanner4 = crimsonQuestPlanner3;
                                        return crimsonQuestPlanner4;
                                    }
                                }
                            }
                            if (matched) {
                                return CrimsonQuestPlanner.Claim.INSTANCE;
                            } else {
                                CrimsonFetchNpc crimsonFetchNpc = (CrimsonFetchNpc) CollectionsKt.firstOrNull(input.getNpcs());
                                if (crimsonFetchNpc != null) {
                                    return crimsonFetchNpc.isEnabledPrimary() && INSTANCE.canInput(input) ? new CrimsonQuestPlanner.WearLoadout(input.getFightLoadout(), crimsonFetchNpc.getBlockPosPrimary(), crimsonFetchNpc.getLabel()) : new CrimsonQuestPlanner.Visit(crimsonFetchNpc);
                                } else if (input.isHunt()) {
                                    CrimsonFetchNpc SUUS = CrimsonFetchNpc.SUUS;
                                    return this.canInput(input) ? new CrimsonQuestPlanner.WearLoadout(input.getFightLoadout(), SUUS.getBlockPosPrimary(), SUUS.getLabel()) : CrimsonQuestPlanner.Hunt.INSTANCE;
                                } else {
                                    retryBoss = CollectionsKt.firstOrNull(input.getDailyBosses());
                                    if (retryBoss != null) {
                                        CrimsonMinibossType crimsonMinibossType3 = ((CrimsonMinibossType) retryBoss);
                                        CrimsonQuestPlanner crimsonQuestPlanner5 = INSTANCE.resolveCrimsonQuestPlanner(crimsonMinibossType3, input);
                                        if (crimsonQuestPlanner5 != null) {
                                            CrimsonQuestPlanner crimsonQuestPlanner6 = crimsonQuestPlanner5;
                                            return crimsonQuestPlanner6;
                                        }
                                    }
                                    return input.getAwayBosses().isEmpty() ? CrimsonQuestPlanner.Done.INSTANCE : CrimsonQuestPlanner.Wait.INSTANCE;
                                }
                            }
                        }
                    }
                } else if (trophyFishType2.isEnabled() && input.isVolcanoErupting()) {
                    return CrimsonQuestPlanner.SwapLobby.INSTANCE;
                } else {
                    return input.getFishingLoadout() > 0 && input.getWorn() != input.getFishingLoadout() ? new CrimsonQuestPlanner.WearLoadout(input.getFishingLoadout(), trophyFishingSpot.getPrimaryTargetPos(), ((CrimsonFactionQuest) crimsonFactionQuest6).getText()) : new CrimsonQuestPlanner.Fish(((CrimsonFactionQuest) crimsonFactionQuest6), trophyFishType2);
                }
            }
        }
    }

    private CrimsonQuestPlanner resolveCrimsonQuestPlanner(CrimsonMinibossType crimsonMinibossType, CrimsonQuestDispatcher.Input input) {
        BlockPos blockPos = crimsonMinibossType.getBlockPos();
        if (blockPos == null) {
            return null;
        } else {
            BlockPos pos = blockPos;
            return this.canInput(input) ? new CrimsonQuestPlanner.WearLoadout(input.getFightLoadout(), pos, crimsonMinibossType.getLabel()) : new CrimsonQuestPlanner.Boss(crimsonMinibossType);
        }
    }

    private boolean canInput(CrimsonQuestDispatcher.Input input) {
        return input.getFightLoadout() > 0 && input.getWorn() != input.getFightLoadout();
    }

    public final List collectItems(Collection collection, Map map, boolean flag) {
        boolean matched = false;
        boolean matched2 = false;
        Iterable iterable = collection;
        Collection list = new ArrayList();
        for (Object item : iterable) {
            CrimsonFactionQuest crimsonFactionQuest = (CrimsonFactionQuest) item;
            if (crimsonFactionQuest.getStage() != FactionQuestStatus.COLLECTED) {
                list.add(item);
            }
        }
        iterable = (List) list;
        list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item2 : iterable) {
            CrimsonFactionQuest crimsonFactionQuest2 = (CrimsonFactionQuest) item2;
            String str = (String) map.get(crimsonFactionQuest2.getText());
            if (str == null) {
                str = (String) map.get(crimsonFactionQuest2.getName());
                if (str == null) {
                    String text;
                    label181: {
                        text = "The macro can't catch it yet";
                        if (crimsonFactionQuest2.getCategory() == CrimsonQuestCategory.FISHING) {
                            TrophyFishType trophyFishType = TrophyFishType.Companion.saveData(crimsonFactionQuest2.getName());
                            if ((trophyFishType != null ? trophyFishType.getContext() : null) == null) {
                                matched = true;
                                break label181;
                            }
                        }
                        matched = false;
                    }
                    str = matched ? text : null;
                    if ((matched ? text : null) == null) {
                        String text2 = "The macro can't take this test";
                        str = crimsonFactionQuest2.getCategory() == CrimsonQuestCategory.DOJO && FactionQuestData.INSTANCE.parseDojoChallenge(crimsonFactionQuest2.getName()) == null ? text2 : null;
                        if (str == null) {
                            String text3;
                            label166: {
                                text3 = "The macro can't fight it yet";
                                if (crimsonFactionQuest2.getCategory() == CrimsonQuestCategory.MINIBOSS) {
                                    CrimsonMinibossType crimsonMinibossType = CrimsonMinibossType.Companion.saveData(crimsonFactionQuest2.getName());
                                    if ((crimsonMinibossType != null ? crimsonMinibossType.getBlockPos() : null) == null) {
                                        matched2 = true;
                                        break label166;
                                    }
                                }
                                matched2 = false;
                            }
                            str = matched2 ? text3 : null;
                            if ((matched2 ? text3 : null) == null) {
                                text3 = "The macro doesn't do it";
                                str = crimsonFactionQuest2.getCategory() == CrimsonQuestCategory.RESCUE && !flag ? text3 : null;
                            }
                        }
                    }
                }
            }
            String text4 = str;
            str = crimsonFactionQuest2.getCategory().getLabel();
            String name = crimsonFactionQuest2.getName();
            String text5;
            if (text4 != null) {
                String text6 = name;
                String text7 = str;
                String text8 = " (" + text4 + ")";
                str = text7;
                name = text6;
                text5 = text8;
            } else {
                text5 = null;
            }
            if (text5 == null) {
                text5 = "";
            }
            String text9 = text5;
            String text10 = name;
            list.add(str + ": " + text10 + text9);
        }
        Collection collection2 = (List) list;
        iterable = CrimsonFetchNpc.getEntries();
        Collection collection3 = collection2;
        list = new ArrayList();
        for (Object item3 : iterable) {
            CrimsonFetchNpc crimsonFetchNpc = (CrimsonFetchNpc) item3;
            String text11 = (String) map.get(crimsonFetchNpc.getLabel());
            String text12;
            if (text11 != null) {
                String text13 = text11;
                text12 = crimsonFetchNpc.getLabel() + " (" + text13 + ")";
            } else {
                text12 = null;
            }
            if (text12 != null) {
                String text14 = text12;
                list.add(text14);
            }
        }
        collection2 = CollectionsKt.plus(collection3, (List) list);
        iterable = CrimsonMinibossType.getEntries();
        collection3 = collection2;
        list = new ArrayList();
        for (Object item4 : iterable) {
            CrimsonMinibossType crimsonMinibossType2 = (CrimsonMinibossType) item4;
            Iterable iterable2 = collection;
            boolean matched3;
            if (((Collection) iterable2).isEmpty()) {
                matched3 = true;
            } else {
                Iterator it = iterable2.iterator();
                matched3 = true;
                while (it.hasNext()) {
                    Object obj = it.next();
                    CrimsonFactionQuest crimsonFactionQuest3 = (CrimsonFactionQuest) obj;
                    if (Objects.equals(crimsonFactionQuest3.getName(), crimsonMinibossType2.getLabel())) {
                        matched3 = false;
                        break;
                    }
                }
            }
            if (matched3) {
                list.add(item4);
            }
        }
        iterable = (List) list;
        list = new ArrayList();
        for (Object item5 : iterable) {
            CrimsonMinibossType crimsonMinibossType3 = (CrimsonMinibossType) item5;
            String text15 = (String) map.get(crimsonMinibossType3.getLabel());
            String text16;
            if (text15 != null) {
                String text17 = text15;
                text16 = crimsonMinibossType3.getLabel() + " (" + text17 + ")";
            } else {
                text16 = null;
            }
            if (text16 != null) {
                String text18 = text16;
                list.add(text18);
            }
        }
        return CollectionsKt.plus(collection3, (List) list);
    }

    public static final class Input {

        public final boolean needsBoard;

        public final Collection quests;

        public final Map blocked;

        public final boolean fetch;

        public final boolean dojo;

        public final boolean rescue;

        public final CrimsonMinibossType retryBoss;

        public final boolean bossQuests;

        public final List dailyBosses;

        public final Set awayBosses;

        public final boolean fishing;

        public final List npcs;

        public final boolean hunt;

        public final int fishingLoadout;

        public final int fightLoadout;

        public final int worn;

        public final boolean atBoard;

        public final boolean kitAway;

        public final boolean volcanoErupting;

        public Input(boolean needsBoard2, Collection quests2, Map blocked2, boolean fetch2, boolean dojo2, boolean rescue2, CrimsonMinibossType retryBoss2, boolean bossQuests2, List dailyBosses2, Set awayBosses2, boolean fishing2, List npcs2, boolean hunt2, int fishingLoadout2, int fightLoadout2, int worn2, boolean atBoard2, boolean kitAway2, boolean volcanoErupting2) {
            this.needsBoard = needsBoard2;
            this.quests = quests2;
            this.blocked = blocked2;
            this.fetch = fetch2;
            this.dojo = dojo2;
            this.rescue = rescue2;
            this.retryBoss = retryBoss2;
            this.bossQuests = bossQuests2;
            this.dailyBosses = dailyBosses2;
            this.awayBosses = awayBosses2;
            this.fishing = fishing2;
            this.npcs = npcs2;
            this.hunt = hunt2;
            this.fishingLoadout = fishingLoadout2;
            this.fightLoadout = fightLoadout2;
            this.worn = worn2;
            this.atBoard = atBoard2;
            this.kitAway = kitAway2;
            this.volcanoErupting = volcanoErupting2;
        }

        public final boolean isNeedsBoard() {
            return this.needsBoard;
        }

        public final Collection getQuests() {
            return this.quests;
        }

        public final Map getBlocked() {
            return this.blocked;
        }

        public final boolean isFetch() {
            return this.fetch;
        }

        public final boolean isDojo() {
            return this.dojo;
        }

        public final boolean isRescue() {
            return this.rescue;
        }

        public final CrimsonMinibossType getRetryBoss() {
            return this.retryBoss;
        }

        public final boolean isBossQuests() {
            return this.bossQuests;
        }

        public final List getDailyBosses() {
            return this.dailyBosses;
        }

        public final Set getAwayBosses() {
            return this.awayBosses;
        }

        public final boolean isFishing() {
            return this.fishing;
        }

        public final List getNpcs() {
            return this.npcs;
        }

        public final boolean isHunt() {
            return this.hunt;
        }

        public final int getFishingLoadout() {
            return this.fishingLoadout;
        }

        public final int getFightLoadout() {
            return this.fightLoadout;
        }

        public final int getWorn() {
            return this.worn;
        }

        public final boolean isAtBoard() {
            return this.atBoard;
        }

        public final boolean isKitAway() {
            return this.kitAway;
        }

        public final boolean isVolcanoErupting() {
            return this.volcanoErupting;
        }

        @Override
        public String toString() {
            boolean volcanoErupting2 = this.volcanoErupting;
            boolean kitAway2 = this.kitAway;
            boolean atBoard2 = this.atBoard;
            int worn2 = this.worn;
            int fightLoadout2 = this.fightLoadout;
            int fishingLoadout2 = this.fishingLoadout;
            boolean hunt2 = this.hunt;
            List npcs2 = this.npcs;
            boolean fishing2 = this.fishing;
            Set awayBosses2 = this.awayBosses;
            List dailyBosses2 = this.dailyBosses;
            boolean bossQuests2 = this.bossQuests;
            CrimsonMinibossType retryBoss2 = this.retryBoss;
            boolean rescue2 = this.rescue;
            boolean dojo2 = this.dojo;
            boolean fetch2 = this.fetch;
            Map blocked2 = this.blocked;
            Collection quests2 = this.quests;
            boolean needsBoard2 = this.needsBoard;
            return "Input(needsBoard=" + needsBoard2 + ", quests=" + quests2 + ", blocked=" + blocked2 + ", fetch=" + fetch2 + ", dojo=" + dojo2 + ", rescue=" + rescue2 + ", retryBoss=" + retryBoss2 + ", bossQuests=" + bossQuests2 + ", dailyBosses=" + dailyBosses2 + ", awayBosses=" + awayBosses2 + ", fishing=" + fishing2 + ", npcs=" + npcs2 + ", hunt=" + hunt2 + ", fishingLoadout=" + fishingLoadout2 + ", fightLoadout=" + fightLoadout2 + ", worn=" + worn2 + ", atBoard=" + atBoard2 + ", kitAway=" + kitAway2 + ", volcanoErupting=" + volcanoErupting2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = Boolean.hashCode(this.needsBoard);
            idx = idx * 31 + this.quests.hashCode();
            idx = idx * 31 + this.blocked.hashCode();
            idx = idx * 31 + Boolean.hashCode(this.fetch);
            idx = idx * 31 + Boolean.hashCode(this.dojo);
            idx = idx * 31 + Boolean.hashCode(this.rescue);
            idx = idx * 31 + (this.retryBoss == null ? 0 : this.retryBoss.hashCode());
            idx = idx * 31 + Boolean.hashCode(this.bossQuests);
            idx = idx * 31 + this.dailyBosses.hashCode();
            idx = idx * 31 + this.awayBosses.hashCode();
            idx = idx * 31 + Boolean.hashCode(this.fishing);
            idx = idx * 31 + this.npcs.hashCode();
            idx = idx * 31 + Boolean.hashCode(this.hunt);
            idx = idx * 31 + Integer.hashCode(this.fishingLoadout);
            idx = idx * 31 + Integer.hashCode(this.fightLoadout);
            idx = idx * 31 + Integer.hashCode(this.worn);
            idx = idx * 31 + Boolean.hashCode(this.atBoard);
            idx = idx * 31 + Boolean.hashCode(this.kitAway);
            return idx * 31 + Boolean.hashCode(this.volcanoErupting);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof CrimsonQuestDispatcher.Input)) {
                return false;
            } else {
                CrimsonQuestDispatcher.Input input = (CrimsonQuestDispatcher.Input) other;
                if (this.needsBoard != input.needsBoard) {
                    return false;
                } else if (!Objects.equals(this.quests, input.quests)) {
                    return false;
                } else if (!Objects.equals(this.blocked, input.blocked)) {
                    return false;
                } else if (this.fetch != input.fetch) {
                    return false;
                } else if (this.dojo != input.dojo) {
                    return false;
                } else if (this.rescue != input.rescue) {
                    return false;
                } else if (this.retryBoss != input.retryBoss) {
                    return false;
                } else if (this.bossQuests != input.bossQuests) {
                    return false;
                } else if (!Objects.equals(this.dailyBosses, input.dailyBosses)) {
                    return false;
                } else if (!Objects.equals(this.awayBosses, input.awayBosses)) {
                    return false;
                } else if (this.fishing != input.fishing) {
                    return false;
                } else if (!Objects.equals(this.npcs, input.npcs)) {
                    return false;
                } else if (this.hunt != input.hunt) {
                    return false;
                } else if (this.fishingLoadout != input.fishingLoadout) {
                    return false;
                } else if (this.fightLoadout != input.fightLoadout) {
                    return false;
                } else if (this.worn != input.worn) {
                    return false;
                } else if (this.atBoard != input.atBoard) {
                    return false;
                } else {
                    return !(this.kitAway != input.kitAway) && (this.volcanoErupting == input.volcanoErupting);
                }
            }
        }
    }
}
