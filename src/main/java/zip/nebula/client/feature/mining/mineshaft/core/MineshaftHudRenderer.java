package zip.nebula.client.feature.mining.mineshaft.core;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.feature.mining.mineshaft.combat.LittlefootTrackingState;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobThreatEvaluator;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftLootCounter;
import zip.nebula.client.feature.mining.mineshaft.corpse.TabCorpse;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftCoordinatorFeature;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunPlan;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepAction;
public final class MineshaftHudRenderer {

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderContent(Composer composer2, int idx) {
        LittlefootTrackingState littlefootTrackingState = null;
        composer2 = composer2.startRestartGroup(1817749265);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            boolean flag;
            ShaftFacts shaftFacts;
            MineshaftLootCounter mineshaftLootCounter;
            label118: {
                CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
                Object obj = composer2.consume(local_hud_edit_mode);
                flag = (Boolean) obj;
                shaftFacts = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt();
                MineshaftController secondaryEntry = MineshaftCoordinatorFeature.INSTANCE.getSecondaryEntry();
                if (secondaryEntry != null) {
                    MineshaftRunState mineshaftTracker = secondaryEntry.getMineshaftTracker();
                    if (mineshaftTracker != null) {
                        mineshaftLootCounter = mineshaftTracker.getFossilTracker();
                        break label118;
                    }
                }
                mineshaftLootCounter = null;
            }
            MineshaftLootCounter mineshaftLootCounter2;
            label113: {
                mineshaftLootCounter2 = mineshaftLootCounter;
                MineshaftController secondaryEntry2 = MineshaftCoordinatorFeature.INSTANCE.getSecondaryEntry();
                if (secondaryEntry2 != null) {
                    MineshaftRunState mineshaftTracker2 = secondaryEntry2.getMineshaftTracker();
                    if (mineshaftTracker2 != null) {
                        littlefootTrackingState = mineshaftTracker2.getFossilSearchState();
                        break label113;
                    }
                }
                littlefootTrackingState = null;
            }
            LittlefootTrackingState littlefootTrackingState2 = littlefootTrackingState;
            MineshaftController secondaryEntry3 = MineshaftCoordinatorFeature.INSTANCE.getSecondaryEntry();
            MineshaftRunPlan mineshaftRunPlan = secondaryEntry3 != null ? secondaryEntry3.getMineshaftPlan() : null;
            int count = EnterMineshaftsFeature.INSTANCE.getCount();
            int index = flag ? 42 : shaftFacts.getCold();
            List list;
            if (flag) {
                Pair[] pairs = new Pair[] { TuplesKt.to("Prepare", "done"), TuplesKt.to("Loot", "running"), TuplesKt.to("Crystal", ""), TuplesKt.to("Leave", "") };
                list = CollectionsKt.listOf(pairs);
            } else {
                List list2 = mineshaftRunPlan != null ? mineshaftRunPlan.getSteps() : null;
                if (list2 == null) {
                    list2 = CollectionsKt.emptyList();
                }
                Iterable iterable = list2;
                Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                int index2 = 0;
                for (Object item : iterable) {
                    int index3 = index2++;
                    if (index3 < 0) {
                        CollectionsKt.throwIndexOverflow();
                    }
                    MineshaftStepAction mineshaftStepAction = (MineshaftStepAction) item;
                    list3.add(TuplesKt.to(mineshaftStepAction.getActionLabel(), resolveText(mineshaftStepAction, MineshaftCoordinatorFeature.INSTANCE.resolveSecondaryEntry(index3), MineshaftMobThreatEvaluator.INSTANCE.countTrackedThreatMobs(shaftFacts), mineshaftLootCounter2, littlefootTrackingState2)));
                }
                list = (List) list3;
            }
            List list4 = list;
            String str;
            if (flag) {
                str = "2/3";
            } else {
                Iterable tabCorpses = shaftFacts.getTabCorpses();
                int index4;
                if (tabCorpses instanceof Collection && ((Collection) tabCorpses).isEmpty()) {
                    index4 = 0;
                } else {
                    int index5 = 0;
                    for (Object item2 : tabCorpses) {
                        TabCorpse tabCorpse = (TabCorpse) item2;
                        if (tabCorpse.isLooted()) {
                            if (++index5 < 0) {
                                CollectionsKt.throwCountOverflow();
                            }
                        }
                    }
                    index4 = index5;
                }
                str = index4 + "/" + shaftFacts.getTabCorpses().size();
            }
            String text = str;
            int index6 = flag ? 14 : MineshaftMobThreatEvaluator.INSTANCE.calculateTotalColdExposure(shaftFacts);
            String text2 = flag ? "3/12" : MineshaftMobThreatEvaluator.INSTANCE.countTrackedThreatMobs(shaftFacts) + "/" + shaftFacts.getMobs().size();
            String text3;
            if (flag) {
                text3 = "Loot \u2190 Topaz, 1 Lapis < 4";
            } else {
                text3 = MineshaftCoordinatorFeature.INSTANCE.getAltEntry();
                if (text3 == null) {
                    text3 = resolveText(mineshaftRunPlan);
                }
            }
            final boolean captured1 = flag;
            final ShaftFacts captured2 = shaftFacts;
            MacroHudComponents.renderSection("Mineshaft", null, null, text3, 0L, null, null, 0.0F, false, false, ComposableLambdaKt.rememberComposableLambda(-88462032, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> MineshaftHudRenderer.renderContent(index, count, list4, captured1, captured2, text, index6, text2, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54, 6, 1012);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MineshaftHudRenderer.renderPanel(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final String resolveText(MineshaftStepAction mineshaftStepAction, String str, int idx, MineshaftLootCounter mineshaftLootCounter, LittlefootTrackingState littlefootTrackingState) {
        if (Objects.equals(mineshaftStepAction, MineshaftStepAction.Mine.INSTANCE) && mineshaftLootCounter != null && mineshaftLootCounter.getTimestamp() > 0L && Objects.equals(str, "running")) {
            return str + ", " + mineshaftLootCounter.resolveFossils(true);
        } else if (mineshaftStepAction instanceof MineshaftStepAction.Littlefoot && littlefootTrackingState != null && Objects.equals(str, "running")) {
            return str + ", " + littlefootTrackingState.getCount() + " killed";
        } else if (!Objects.equals(str, "running")) {
            return str;
        } else {
            Integer intVal;
            switch ((Object) (mineshaftStepAction)) {
               case zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepAction.Kill _ -> {
      intVal = ((MineshaftStepAction.Kill) mineshaftStepAction).getCount();
               }
               case zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepAction.Sweep _ -> {
      intVal = ((MineshaftStepAction.Sweep) mineshaftStepAction).getCount();
               }
               case null, default -> {
      return str;
               }
            }
            Integer intVal2 = intVal;
            String text = str;
            if (intVal2 != null) {
                int index = intVal2.intValue();
                Object obj = idx + "/" + index;
                text = str;
                if (obj != null) {
                    return str + ", " + obj + " killed";
                }
            }
            return text + ", " + idx + " killed";
        }
    }

    private static final String resolveText(MineshaftRunPlan mineshaftRunPlan) {
        if (MineshaftCoordinatorFeature.INSTANCE.isSecondaryEntrySecondary()) {
            return "Stopped: your call, it alerts when to leave";
        } else {
            return mineshaftRunPlan == null ? "Reading the shaft" : mineshaftRunPlan.getName() + " \u2190 " + mineshaftRunPlan.getRule();
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(int idx, int index, List list, boolean flag, ShaftFacts shaftFacts, String str, int offset, String str2, ColumnScope columnScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            MacroHudComponents.renderSection((float) idx / (float) index, "Cold " + idx + " / " + index, composer, 0, 0);
            composer.startReplaceGroup(887336248);
            Iterable iterable = list;
            for (Object item : iterable) {
                Pair pair = (Pair) item;
                String text = (String) pair.component1();
                String text2 = (String) pair.component2();
                String text3 = text;
                CharSequence text4 = text2;
                CharSequence text5;
                if (text4.length() == 0) {
                    text5 = null;
                    text3 = text;
                } else {
                    text5 = text4;
                }
                MacroHudComponents.renderSectionPrimary(text3, (String) text5, 0L, composer, 0, 4);
            }
            composer.endReplaceGroup();
            HudStat[] hudStats = new HudStat[3];
            HudStat hudStat = null;
            String text6;
            if (flag) {
                text6 = "TOPA_1";
            } else {
                label67: {
                    MineshaftCode code = shaftFacts.getCode();
                    if (code != null) {
                        text6 = code.toString();
                        if (text6 != null) {
                            break label67;
                        }
                    }
                    text6 = "-";
                }
            }
            hudStat = new HudStat("Shaft", text6);
            hudStats[0] = hudStat;
            hudStats[1] = new HudStat("Corpses", str);
            hudStats[2] = new HudStat("Threat", offset == 0 ? "-" : String.valueOf(offset));
            List list2 = CollectionsKt.listOf(hudStats);
            HudStat[] hudStats2 = new HudStat[] { new HudStat("Shafts", flag ? "4" : String.valueOf(MineshaftCoordinatorFeature.INSTANCE.getCount())), null, null };
            HudStat hudStat2 = null;
            String text7;
            if (flag) {
                text7 = "4,830";
            } else {
                String text8 = "%,d";
                Object[] objs = new Object[] { MineshaftCoordinatorFeature.INSTANCE.getSecondaryCount() };
                text7 = String.format(text8, objs);
            }
            hudStat2 = new HudStat("Exit Powder", text7);
            hudStats2[1] = hudStat2;
            hudStats2[2] = new HudStat("Kills", str2);
            MacroHudComponents.renderSectionExtra(list2, CollectionsKt.listOf(hudStats2), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanel(int idx, Composer composer, int changed) {
        renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }
}
