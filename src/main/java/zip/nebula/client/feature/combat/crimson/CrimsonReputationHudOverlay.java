package zip.nebula.client.feature.combat.crimson;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.painter.Painter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.skyblock.area.CrimsonFaction;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;

public final class CrimsonReputationHudOverlay {

    public static final long LAST_TIMESTAMP = ColorKt.Color(4294924854L);

    public static final List ITEMS;

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderCrimsonReputation(Composer composer2, int idx) {
        String str = null;
        composer2 = composer2.startRestartGroup(-1665097733);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            HudLayoutRegistry.INSTANCE.getTimestamp();
            CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
            boolean flag = false;
            Object obj = composer2.consume(local_hud_edit_mode);
            boolean matched = (Boolean) obj;
            CrimsonFaction crimsonFaction = matched ? CrimsonFaction.BARBARIAN : FactionQuestTracker.INSTANCE.getCrimsonFaction();
            Integer intVal = matched ? 3600 : FactionQuestTracker.INSTANCE.getCount();
            flag = MacroLifecycleManager.INSTANCE.getActiveMacro() == CrimsonReputationMacroFeature.INSTANCE;
            String text = matched ? "Trusted" : FactionQuestTracker.INSTANCE.getLabel();
            obj = matched ? "Honored" : FactionQuestTracker.INSTANCE.getActiveLabel();
            Float amount = matched ? 0.514F : FactionQuestTracker.INSTANCE.getScale();
            Object list;
            if (matched) {
                list = ITEMS;
            } else {
                Iterable values = FactionQuestTracker.INSTANCE.getCacheMap().values();
                list = CollectionsKt.sortedWith(values, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         CrimsonFactionQuest cmpCrimsonFactionQuest = (CrimsonFactionQuest)_cmpA1;
         Comparable cmpComparable = cmpCrimsonFactionQuest.getCategory().ordinal();
         cmpCrimsonFactionQuest = (CrimsonFactionQuest)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, cmpCrimsonFactionQuest.getCategory().ordinal());
      }));
            }
            List list2 = ((List) list);
            String text2 = matched ? "5h 12m" : formatText();
            if (matched) {
                Pair[] pairs = new Pair[] { TuplesKt.to("Pomtair", "Ready"), TuplesKt.to("Suus", "1d 22h"), TuplesKt.to("Bladesoul", "5h 12m") };
                list = CollectionsKt.listOf(pairs);
            } else {
                list = collectItems(crimsonFaction, text2);
            }
            List list3;
            label91: {
                list3 = ((List) list);
                if (crimsonFaction != null) {
                    str = crimsonFaction.getLabel();
                    if (str != null) {
                        break label91;
                    }
                }
                str = "Faction";
            }
            String text3 = str + " Reputation";
            Object item = null;
            Object item2 = null;
            String text4 = matched ? "Claiming at the Town Board" : (flag ? CrimsonReputationMacroFeature.INSTANCE.getText() : null);
            long val = LAST_TIMESTAMP;
            Function0 action;
            if (amount == null) {
                composer2.startReplaceGroup(1946847596);
                composer2.endReplaceGroup();
                action = null;
            } else {
                composer2.startReplaceGroup(1946847597);
                float amount2 = amount.floatValue();
                long val2 = val;
                String text5 = text4;
                Object item3 = null;
                Object item4 = null;
                String text6 = text3;
                boolean changed = composer2.changed(amount2);
                Object cachedValue = composer2.rememberedValue();
                if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                    list = cachedValue;
                } else {
                    Object action2 = (kotlin.jvm.functions.Function0) (() -> CrimsonReputationHudOverlay.resolveReputationHud(amount2));
                    composer2.updateRememberedValue(action2);
                    list = ((action2));
                }
                Function0 action3 = (Function0) list;
                text3 = text6;
                item = item4;
                item2 = item3;
                text4 = text5;
                val = val2;
                composer2.endReplaceGroup();
                action = action3;
            }
            final java.lang.String captured1 = (String) obj;
            final java.util.List captured2 = list3;
            final boolean captured3 = flag;
            MacroHudComponents.renderSection(text3, (String) item, (Painter) item2, text4, val, action, null, 0.0F, false, false, ComposableLambdaKt.rememberComposableLambda(-908063334, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> CrimsonReputationHudOverlay.renderCrimsonReputation(intVal, text, captured1, captured2, matched, captured3, list2, text2, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 805330992, 6, 452);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CrimsonReputationHudOverlay.renderCrimsonReputation(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final List collectItems(CrimsonFaction crimsonFaction, String str) {
        Iterable entries = CrimsonFetchNpc.getEntries();
        Collection list = new ArrayList();
        for (Object item : entries) {
            CrimsonFetchNpc crimsonFetchNpc = (CrimsonFetchNpc) item;
            if (crimsonFetchNpc.getCrimsonFaction() == crimsonFaction) {
                list.add(item);
            }
        }
        entries = (List) list;
        list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));
        for (Object item2 : entries) {
            CrimsonFetchNpc crimsonFetchNpc2 = (CrimsonFetchNpc) item2;
            list.add(TuplesKt.to(crimsonFetchNpc2.getLabel(), formatReady(CrimsonFactionProgressStore.INSTANCE.getTimestamp(crimsonFetchNpc2))));
        }
        Collection collection = (List) list;
        entries = CrimsonMinibossType.getEntries();
        Collection collection2 = collection;
        list = new ArrayList();
        for (Object item3 : entries) {
            CrimsonMinibossType crimsonMinibossType = (CrimsonMinibossType) item3;
            if (crimsonMinibossType.getBlockPos() != null) {
                list.add(item3);
            }
        }
        entries = (List) list;
        list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));
        for (Object item4 : entries) {
            CrimsonMinibossType crimsonMinibossType2 = (CrimsonMinibossType) item4;
            list.add(TuplesKt.to(crimsonMinibossType2.getLabel(), FactionQuestTracker.INSTANCE.hasCrimsonMinibossType(crimsonMinibossType2) ? str : formatReady(0L)));
        }
        return CollectionsKt.plus(collection2, (List) list);
    }

    private static final String formatText() {
        String str = formatReady(FactionQuestTracker.INSTANCE.getFactionQuest());
        return FactionQuestTracker.INSTANCE.hasFactionQuest() ? str : "~" + str;
    }

    private static final String formatReady(long longVal) {
        if (longVal <= 0L) {
            return "Ready";
        } else {
            long val = longVal / 60000L + 1L;
            return val >= 1440L ? val / (long) 1440 + "d " + val % (long) 1440 / (long) 60 + "h" : (val >= 60L ? val / (long) 60 + "h " + val % (long) 60 + "m" : val + "m");
        }
    }

    private static final String formatText(CrimsonFactionQuest crimsonFactionQuest, String str) {
        return switch(crimsonFactionQuest.getStage()) {
            case ACTIVE, MISSING_ITEMS ->
                {
                    Integer reputation = crimsonFactionQuest.getReputation();
                    if (reputation != null) {
                        int idx = reputation.intValue();
                        yield "+" + idx;
                    }
                    yield "To do";
                }
            case DELIVERABLE, CLAIMABLE ->
                {
                    Integer reputation2 = crimsonFactionQuest.getReputation();
                    String text;
                    if (reputation2 != null) {
                        int index = reputation2.intValue();
                        text = " +" + index;
                    } else {
                        text = null;
                    }
                    if (text == null) {
                        text = "";
                    }
                    yield "Claim" + text;
                }
            case COLLECTED ->
                "Done, " + str;
            default ->
                throw new NoWhenBranchMatchedException();
        };
    }

    public static final float resolveReputationHud(float floatVal) {
        return floatVal;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderCrimsonReputation(List list, String str, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            for (CrimsonFactionQuest crimsonFactionQuest : ((Iterable<CrimsonFactionQuest>)(list))) {
                MacroHudComponents.renderSectionPrimary(crimsonFactionQuest.getName(), formatText(crimsonFactionQuest, str), 0L, composer, 0, 4);
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderCrimsonReputation(List list, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            for (Pair pair : ((Iterable<kotlin.Pair>)(list))) {
                String str = (String) pair.component1();
                String text = (String) pair.component2();
                MacroHudComponents.renderSectionPrimary(str, text, 0L, composer, 0, 4);
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderCrimsonReputationNow(List list, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            for (String str : ((Iterable<java.lang.String>)(list))) {
                MacroHudComponents.renderSectionPrimary(str, null, 0L, composer, 0, 6);
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderCrimsonReputation(Integer intVal, String str, String str2, List list, boolean flag, boolean flag2, List list2, String str3, ColumnScope columnScope2, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            String text;
            String text2;
            label55: {
                text = "Reputation";
                if (intVal != null) {
                    int index = intVal.intValue();
                    String text3 = "Reputation";
                    String text4 = "%,d";
                    Object[] objs = new Object[] { index };
                    text2 = String.format(text4, objs);
                    text = text3;
                    if (text2 != null) {
                        break label55;
                    }
                }
                text2 = "-";
            }
            MacroHudComponents.renderSection(text, text2, 0L, composer2, 6, 4);
            HudStat[] hudStats = new HudStat[2];
            HudStat[] hudStats2 = hudStats;
            byte sizeDp = 0;
            HudStat hudStat;
            if (str != null) {
                byte sizeDp2 = 0;
                HudStat hudStat2 = new HudStat("Rank", str);
                hudStats2 = hudStats;
                sizeDp = sizeDp2;
                hudStat = hudStat2;
            } else {
                hudStat = null;
            }
            hudStats2[sizeDp] = hudStat;
            HudStat[] hudStats3 = hudStats;
            byte sizeDp3 = 1;
            if (str2 != null) {
                byte sizeDp4 = 1;
                HudStat hudStat3 = new HudStat("Next", str2);
                hudStats3 = hudStats;
                sizeDp3 = sizeDp4;
                hudStat = hudStat3;
            } else {
                hudStat = null;
            }
            hudStats3[sizeDp3] = hudStat;
            List list3 = CollectionsKt.listOfNotNull(hudStats);
            hudStats = new HudStat[] { MacroHudComponents.createText("Gained", CrimsonReputationMacroFeature.INSTANCE.getReputationStat()), MacroHudComponents.createSessionTime(CrimsonReputationMacroFeature.INSTANCE.getSessionStats()) };
            MacroHudComponents.renderSectionExtra(list3, CollectionsKt.listOf(hudStats), composer2, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
            MacroHudComponents.renderSectionSecondary("Quests", ComposableLambdaKt.rememberComposableLambda(-678930660, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> CrimsonReputationHudOverlay.renderCrimsonReputation(list2, str3, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
            if (!list.isEmpty()) {
                composer2.startReplaceGroup(1884804800);
                MacroHudComponents.renderSectionSecondary("Next Up", ComposableLambdaKt.rememberComposableLambda(39230881, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> CrimsonReputationHudOverlay.renderCrimsonReputation(list, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1884935496);
                composer2.endReplaceGroup();
            }
            List list4 = !flag && !flag2 ? CrimsonReputationMacroFeature.INSTANCE.getItems() : CollectionsKt.emptyList();
            if (!list4.isEmpty()) {
                composer2.startReplaceGroup(1885048522);
                MacroHudComponents.renderSectionSecondary("Left For You", ComposableLambdaKt.rememberComposableLambda(-544316278, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> CrimsonReputationHudOverlay.renderCrimsonReputationNow(list4, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1885169608);
                composer2.endReplaceGroup();
            }
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderCrimsonReputation(int idx, Composer composer, int changed) {
        renderCrimsonReputation(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    static {
        CrimsonFactionQuest[] crimsonFactionQuests = new CrimsonFactionQuest[] { new CrimsonFactionQuest(CrimsonQuestCategory.FETCH, "Spectre Dust", 20, 50, FactionQuestStatus.COLLECTED), new CrimsonFactionQuest(CrimsonQuestCategory.DOJO, "Discipline Rank B", 1, 100, FactionQuestStatus.CLAIMABLE), new CrimsonFactionQuest(CrimsonQuestCategory.MINIBOSS, "Bladesoul", 1, 50, FactionQuestStatus.ACTIVE) };
        ITEMS = CollectionsKt.listOf(crimsonFactionQuests);
    }

    

}
