package zip.nebula.client.feature.rift.farming;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.painter.Painter;
import java.util.Arrays;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;

import zip.nebula.client.feature.rift.WiltedBerberisMacroFeature;
public final class WiltedBerberisHudOverlay {
   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderWiltedBerberis(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-843823263);
      if (composer2.shouldExecute(idx != 0, idx & 1)) {
         MacroStatsTracker.NamedEntry collectedStat = WiltedBerberisMacroFeature.INSTANCE.getCollectedStat();
         SkillXpTracker.DataHolder dataHolder = (SkillXpTracker.DataHolder)SkillXpTracker.INSTANCE.getSnapshotStateMap().get(SkillXpTracker.CombatOption.Farming);
         long color = ColorKt.Color(4290620014L);
         String text = WiltedBerberisMacroFeature.INSTANCE.getText();
         String str = "Wilted Berberis Macro";
         String text2 = "dead_bush.png";
         Object obj = null;
         String text3 = text;
         long val = color;
         boolean flag = composer2.changedInstance(collectedStat);
         Object cachedValue = composer2.rememberedValue();
         Object item;
         if (!flag && cachedValue != Composer.Companion.getEmpty()) {
            item = cachedValue;
         } else {
            Object item2 = null;
            String text4 = "dead_bush.png";
            String text5 = "Wilted Berberis Macro";
            Function0 action = () -> WiltedBerberisHudOverlay.resolveNamedEntry(collectedStat);
            str = text5;
            text2 = text4;
            obj = item2;
            text3 = text;
            val = color;
            composer2.updateRememberedValue(action);
            item = action;
         }

         MacroHudComponents.renderSection(
            str,
            text2,
            (Painter)obj,
            text3,
            val,
            (Function0)item,
            null,
            0.0F,
            false,
            false,
            ComposableLambdaKt.rememberComposableLambda(1410855616, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> WiltedBerberisHudOverlay.renderWiltedBerberis(collectedStat, dataHolder, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
            composer2,
            24630,
            6,
            964
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> WiltedBerberisHudOverlay.renderWiltedBerberis(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final float resolveNamedEntry(MacroStatsTracker.NamedEntry namedEntry) {
      return (float)((int)namedEntry.getDistance() % 100) / 100.0F;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderWiltedBerberis(MacroStatsTracker.NamedEntry namedEntry, SkillXpTracker.DataHolder dataHolder, ColumnScope columnScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         HudStat[] hudStats;
         HudStat[] hudStats2;
         byte sizeDp;
         String str;
         String text;
         label18: {
            String text2 = "%,.0f";
            Object[] objs = new Object[]{namedEntry.getDistancePrimary()};
            MacroHudComponents.renderSection("Collected / HR", String.format(text2, objs), 0L, composer, 6, 4);
            hudStats = new HudStat[3];
            String text3 = "%,d";
            Object[] objs2 = new Object[]{(int)namedEntry.getDistance()};
            hudStats[0] = new HudStat("Collected", String.format(text3, objs2));
            hudStats2 = hudStats;
            sizeDp = 1;
            str = "XP / HR";
            if (dataHolder != null) {
               String text4 = "XP / HR";
               byte sizeDp2 = 1;
               String text5 = "%,d";
               Object[] objs3 = new Object[]{dataHolder.getCount()};
               String formatted = String.format(text5, objs3);
               hudStats2 = hudStats;
               sizeDp = sizeDp2;
               str = text4;
               text = formatted;
               if (formatted != null) {
                  break label18;
               }
            }

            text = "N/A";
         }

         Object obj = null;
         byte sizeDp3 = 28;
         Object item = null;
         boolean flag = false;
         Object item2 = null;
         String text6 = text;
         String text7 = str;
         hudStats2[sizeDp] = new HudStat(text7, text6, (Color)item2, flag, (String)item, sizeDp3, (DefaultConstructorMarker)obj);
         hudStats[2] = MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Farming);
         List list = CollectionsKt.listOf(hudStats);
         hudStats = new HudStat[]{
            MacroHudComponents.createSessionTime(WiltedBerberisMacroFeature.INSTANCE.getSessionStats()),
            MacroHudComponents.resolveTarget(),
            MacroHudComponents.getState(SkillXpTracker.CombatOption.Farming)
         };
         MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOfNotNull(hudStats), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderWiltedBerberis(int idx, Composer composer, int changed) {
      renderWiltedBerberis(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }
}
