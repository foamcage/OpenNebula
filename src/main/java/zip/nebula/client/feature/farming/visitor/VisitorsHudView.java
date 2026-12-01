package zip.nebula.client.feature.farming.visitor;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.painter.Painter;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map.Entry;
import kotlin.Triple;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;

import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.feature.farming.VisitorMenuParser;
import zip.nebula.client.feature.farming.VisitorServiceTask;
import zip.nebula.client.feature.farming.VisitorsMacroFeature;
public final class VisitorsHudView {
   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderSection(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(2098419489);
      if (composer2.shouldExecute(idx != 0, idx & 1)) {
         boolean flag;
         MacroStatsTracker macroStatsTracker;
         label94: {
            CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
            Object obj = composer2.consume(local_hud_edit_mode);
            flag = (Boolean)obj;
            HudLayoutRegistry.INSTANCE.getTimestamp();
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            if (activeMacro != null) {
               macroStatsTracker = activeMacro.getSessionStats();
               if (macroStatsTracker != null) {
                  break label94;
               }
            }

            macroStatsTracker = VisitorsMacroFeature.INSTANCE.getSessionStats();
         }

         MacroStatsTracker macroStatsTracker2 = macroStatsTracker;
         MacroStatsTracker.NamedEntry namedEntry = (MacroStatsTracker.NamedEntry)macroStatsTracker2.getObservableMap().get("Visitors Served");
         MacroStatsTracker.NamedEntry namedEntry2 = (MacroStatsTracker.NamedEntry)macroStatsTracker2.getObservableMap().get("Visitors Rejected");
         MacroStatsTracker.NamedEntry namedEntry3 = (MacroStatsTracker.NamedEntry)macroStatsTracker2.getObservableMap().get("Visitor Profit");
         int index;
         if (flag) {
            index = 3;
         } else {
            Iterable values = VisitorMenuParser.INSTANCE.getLookupMap().values();
            if (values instanceof Collection && ((Collection)values).isEmpty()) {
               index = 0;
            } else {
               int index2 = 0;

               for (Object item : values) {
                  VisitorRewardModel visitorRewardModel = (VisitorRewardModel)item;
                  if (visitorRewardModel.getNEWItemEnum() == VisitorOfferState.NEW || visitorRewardModel.getNEWItemEnum() == VisitorOfferState.HAS_ITEMS) {
                     if (++index2 < 0) {
                        CollectionsKt.throwCountOverflow();
                     }
                  }
               }

               index = index2;
            }
         }

         int index3 = index;
         List list;
         if (flag) {
            composer2.startReplaceGroup(-2053484119);
            composer2.endReplaceGroup();
            Triple[] triples = new Triple[]{
               new Triple("Overgrown Grass", 1.0, 7000000.0), new Triple("Jacob's Ticket", 12.0, 432000.0), new Triple("Random Rabbit", 1.0, Double.NaN)
            };
            list = CollectionsKt.listOf(triples);
         } else {
            composer2.startReplaceGroup(-2053464695);
            Sequence sequence = MapsKt.asSequence(macroStatsTracker2.getObservableMap());
            boolean matched = false;
            Object remembered = ComposeStateUtils.remember(composer2, () -> ((kotlin.jvm.functions.Function1) entry -> VisitorsHudView.matchesEntry((java.util.Map.Entry) entry)));

            Sequence sequence3 = SequencesKt.filter(sequence, (Function1)remembered);
            matched = composer2.changedInstance(macroStatsTracker2);
            remembered = ComposeStateUtils.remember(composer2, matched, () -> ((kotlin.jvm.functions.Function1) entry -> VisitorsHudView.computeTriple(macroStatsTracker2, (java.util.Map.Entry) entry)));

            Sequence sequence5 = SequencesKt.map(sequence3, (Function1)remembered);
            matched = false;
            List list2 = SequencesKt.toList(SequencesKt.sortedWith(sequence5, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Triple cmpTriple = (Triple)_cmpB1;
         Object cmpThird = cmpTriple.getThird();
         double cmpDoubleVal = ((Number)cmpThird).doubleValue();
         Double cmpDoubleVal2 = (Double)(Math.abs(cmpDoubleVal) <= Double.MAX_VALUE ? cmpThird : null);
         Comparable cmpComparable = cmpDoubleVal2 != null ? cmpDoubleVal2 : Double.NEGATIVE_INFINITY;
         cmpTriple = (Triple)_cmpA1;
         Comparable cmpComparable2 = cmpComparable;
         cmpThird = cmpTriple.getThird();
         cmpDoubleVal = ((Number)cmpThird).doubleValue();
         cmpDoubleVal2 = (Double)(Math.abs(cmpDoubleVal) <= Double.MAX_VALUE ? cmpThird : null);
         return ComparisonsKt.compareValues(cmpComparable2, cmpDoubleVal2 != null ? cmpDoubleVal2 : Double.NEGATIVE_INFINITY);
      })));
            composer2.endReplaceGroup();
            list = list2;
         }

         List list3 = list;
         String str = flag ? "Buying Items" : VisitorServiceTask.INSTANCE.getLabel();
         String text = "Visitors Macro";
         String text2 = "vanilla_mobs/villager.png";
         Object item2 = null;
         String text3 = str;
         long val = 0L;
         boolean changed = composer2.changed(index3);
         Object cachedValue = composer2.rememberedValue();
         Object item3;
         if (!changed && cachedValue != Composer.Companion.getEmpty()) {
            item3 = cachedValue;
         } else {
            long val2 = 0L;
            Object item4 = null;
            String text4 = "vanilla_mobs/villager.png";
            String text5 = "Visitors Macro";
            Function0 action = () -> VisitorsHudView.resolveRatioForCount(index3);
            text = text5;
            text2 = text4;
            item2 = item4;
            text3 = str;
            val = val2;
            composer2.updateRememberedValue(action);
            item3 = action;
         }

         final boolean captured1 = flag;
         MacroHudComponents.renderSection(
            text,
            text2,
            (Painter)item2,
            text3,
            val,
            (Function0)item3,
            "BETA",
            0.0F,
            false,
            false,
            ComposableLambdaKt.rememberComposableLambda(-535963392, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> VisitorsHudView.composeContent(captured1, macroStatsTracker2, namedEntry3, namedEntry, namedEntry2, list3, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
            composer2,
            1572918,
            6,
            916
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> VisitorsHudView.composeContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final boolean matchesEntry(Entry entry) {
      return ((String)entry.getKey()).startsWith("Visitor Item: ")
         && ((MacroStatsTracker.NamedEntry)entry.getValue()).getDistance() > 0.0;
   }

   public static final Triple computeTriple(MacroStatsTracker macroStatsTracker, Entry entry) {
      String trimmed = StringsKt.removePrefix((String)entry.getKey(), "Visitor Item: ");
      Double distance = ((MacroStatsTracker.NamedEntry)entry.getValue()).getDistance();
      MacroStatsTracker.NamedEntry namedEntry = (MacroStatsTracker.NamedEntry)macroStatsTracker.getObservableMap()
         .get("Visitor Item Value: " + StringsKt.removePrefix((String)entry.getKey(), "Visitor Item: "));
      return new Triple(trimmed, distance, namedEntry != null ? namedEntry.getDistance() : Double.NaN);
   }

   public static final float resolveRatioForCount(int idx) {
      return RangesKt.coerceIn(1.0F - (float)idx / 5.0F, 0.0F, 1.0F);
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit composeContent(List list, ColumnScope columnScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         if (list.isEmpty()) {
            composer.startReplaceGroup(427775586);
            MacroHudComponents.renderSectionPrimary("No items received", null, 0L, composer, 6, 6);
            composer.endReplaceGroup();
         } else {
            composer.startReplaceGroup(376172032);
            composer.endReplaceGroup();
         }

         Iterable iterable = list;

         for (Object item : iterable) {
            Triple triple = (Triple)item;
            String str = (String)triple.component1();
            double value = ((Number)triple.component2()).doubleValue();
            double value2 = ((Number)triple.component3()).doubleValue();
            String text = str + " x" + NebulaRuntime.computeText(value);
            Double value3 = value2;
            double value4 = value3.doubleValue();
            String text2 = text;
            Double value5 = Boolean.valueOf(Math.abs(value4) <= Double.MAX_VALUE) ? value3 : null;
            MacroHudComponents.renderSectionPrimary(text2, value5 != null ? NebulaRuntime.computeText(value5) : null, 0L, composer, 0, 4);
         }
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit composeContent(
      boolean flag,
      MacroStatsTracker macroStatsTracker,
      MacroStatsTracker.NamedEntry namedEntry,
      MacroStatsTracker.NamedEntry namedEntry2,
      MacroStatsTracker.NamedEntry namedEntry3,
      List list,
      ColumnScope columnScope2,
      Composer composer2,
      int idx
   ) {
      if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
         String str = "Profit/Loss (Est.)";
         String text;
         if (flag) {
            text = "+250,000";
         } else {
            MacroStatsTracker.NamedEntry namedEntry4 = (MacroStatsTracker.NamedEntry)macroStatsTracker.getObservableMap().get("Unpriced Visitor Offers");
            if ((namedEntry4 != null ? namedEntry4.getDistance() : 0.0) > 0.0) {
               text = "N/A";
            } else {
               label165: {
                  if (namedEntry != null) {
                     Double distance = namedEntry.getDistance();
                     double value = distance.doubleValue();
                     String text2 = "Profit/Loss (Est.)";
                     boolean matched = Math.abs(value) <= Double.MAX_VALUE && value != 0.0;
                     str = text2;
                     Double value2 = matched ? distance : null;
                     if ((matched ? distance : null) != null) {
                        double value3 = value2.doubleValue();
                        String text3 = "%+,.0f";
                        Object[] objs = new Object[]{value3};
                        text = String.format(text3, objs);
                        str = text2;
                        if (text != null) {
                           break label165;
                        }
                     }
                  }

                  text = "N/A";
               }
            }
         }

         MacroHudComponents.renderSection(str, text, 0L, composer2, 6, 4);
         HudStat[] hudStats = new HudStat[4];
         HudStat hudStat = null;
         String text4;
         if (flag) {
            text4 = "8";
         } else {
            String text5 = "%,.0f";
            Object[] objs2 = new Object[]{(namedEntry2 != null ? namedEntry2.getDistance() : 0.0) + (namedEntry3 != null ? namedEntry3.getDistance() : 0.0)};
            text4 = String.format(text5, objs2);
         }

         hudStat = new HudStat("Total Served", text4);
         hudStats[0] = hudStat;
         if (flag) {
            text4 = "6";
         } else {
            String text6 = "%,.0f";
            Object[] objs3 = new Object[]{namedEntry2 != null ? namedEntry2.getDistance() : 0.0};
            text4 = String.format(text6, objs3);
         }

         hudStat = new HudStat("Accepted", text4);
         hudStats[1] = hudStat;
         if (flag) {
            text4 = "2";
         } else {
            String text7 = "%,.0f";
            Object[] objs4 = new Object[]{namedEntry3 != null ? namedEntry3.getDistance() : 0.0};
            text4 = String.format(text7, objs4);
         }

         hudStat = new HudStat("Rejected", text4);
         hudStats[2] = hudStat;
         if (flag) {
            text4 = "1";
         } else {
            String text8 = "%,.0f";
            Object[] objs5 = new Object[1];
            MacroStatsTracker.NamedEntry namedEntry5 = (MacroStatsTracker.NamedEntry)macroStatsTracker.getObservableMap().get("Visitors Ignored");
            objs5[0] = namedEntry5 != null ? namedEntry5.getDistance() : 0.0;
            text4 = String.format(text8, objs5);
         }

         hudStat = new HudStat("Ignored", text4);
         hudStats[3] = hudStat;
         List list2 = CollectionsKt.listOf(hudStats);
         hudStats = new HudStat[4];
         HudStat hudStat2 = null;
         String text9;
         if (flag) {
            text9 = "Librarian";
         } else {
            label174: {
               VisitorRewardModel visitorRewardModel = VisitorServiceTask.INSTANCE.getVisitorRewardModel();
               if (visitorRewardModel != null) {
                  text9 = visitorRewardModel.getName();
                  if (text9 != null) {
                     break label174;
                  }
               }

               text9 = "N/A";
            }
         }

         hudStat2 = new HudStat("Current Visitor", text9);
         hudStats[0] = hudStat2;
         HudStat[] hudStats2 = hudStats;
         byte sizeDp = 1;
         String text10 = "Offer Cost";
         String text11;
         if (flag) {
            text11 = "125,000 coins";
         } else {
            label175: {
               VisitorRewardModel visitorRewardModel2 = VisitorServiceTask.INSTANCE.getVisitorRewardModel();
               if (visitorRewardModel2 != null) {
                  Double distanceAlt = visitorRewardModel2.getDistanceAlt();
                  double value4 = distanceAlt.doubleValue();
                  String text12 = "Offer Cost";
                  byte sizeDp2 = 1;
                  List list3 = list2;
                  boolean matched2 = Math.abs(value4) <= Double.MAX_VALUE;
                  list2 = list3;
                  hudStats2 = hudStats;
                  sizeDp = sizeDp2;
                  text10 = text12;
                  Double value5 = matched2 ? distanceAlt : null;
                  if (value5 != null) {
                     double value6 = value5.doubleValue();
                     String text13 = NebulaRuntime.formatTextExtra(value6) + " coins";
                     list2 = list3;
                     hudStats2 = hudStats;
                     sizeDp = sizeDp2;
                     text10 = text12;
                     if (text13 != null) {
                        text11 = text13;
                        break label175;
                     }
                  }
               }

               text11 = "N/A";
            }
         }

         Object obj = null;
         byte sizeDp3 = 28;
         Object item = null;
         boolean matched3 = false;
         Object item2 = null;
         String text14 = text11;
         String text15 = text10;
         hudStats2[sizeDp] = new HudStat(text15, text14, (Color)item2, matched3, (String)item, sizeDp3, (DefaultConstructorMarker)obj);
         hudStats[2] = flag ? new HudStat("Session Time", "30m 00s") : MacroHudComponents.createSessionTime(macroStatsTracker);
         hudStats[3] = flag ? new HudStat("Next Break", "15m 00s") : MacroHudComponents.resolveTarget();
         MacroHudComponents.renderSectionExtra(list2, CollectionsKt.listOf(hudStats), composer2, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
         MacroHudComponents.renderSectionSecondary(
            "Top Items", ComposableLambdaKt.rememberComposableLambda(617204226, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> VisitorsHudView.composeContent(list, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54
         );
      } else {
         composer2.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit composeContent(int idx, Composer composer, int changed) {
      renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

}
