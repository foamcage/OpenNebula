package zip.nebula.client.feature.rift.crux;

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
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;

import zip.nebula.client.feature.rift.CruxMacroFeature;
public final class CruxMacroHudOverlay {
   public static final long LAST_TIMESTAMP = ColorKt.Color(4289948671L);
   public static final CruxTalismanState cruxTalismanState;

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderCruxMacro(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(707504641);
      if (composer2.shouldExecute(idx != 0, idx & 1)) {
         boolean flag;
         CruxTalismanState cruxTalismanState2;
         RiftCruxMobType riftCruxMobType;
         Object cruxProgress;
         label75: {
            HudLayoutRegistry.INSTANCE.getTimestamp();
            CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
            Object cruxProgress2 = composer2.consume(local_hud_edit_mode);
            flag = (java.lang.Boolean)(cruxProgress2);
            riftCruxMobType = flag ? RiftCruxMobType.SHADOW : CruxMacroFeature.INSTANCE.getCruxMob();
            cruxTalismanState2 = flag ? cruxTalismanState : CruxMacroFeature.INSTANCE.getCruxTalismanState();
            if (riftCruxMobType != null) {
               cruxProgress = cruxTalismanState2 != null ? cruxTalismanState2.resolveMAXED(riftCruxMobType) : null;
               if (cruxProgress != null) {
                  cruxProgress2 = ((CruxProgress) cruxProgress);
                  cruxProgress = !((CruxProgress) cruxProgress2).isMaxed() && ((CruxProgress) cruxProgress2).getGoal() > 0 ? ((CruxProgress) cruxProgress2) : null;
                  break label75;
               }
            }

            cruxProgress = null;
         }

         CruxProgress cruxProgress3 = ((CruxProgress) cruxProgress);
         MacroStatsTracker.NamedEntry kills = CruxMacroFeature.INSTANCE.getKills();
         String macroName = CruxMacroFeature.INSTANCE.getMacroName();
         RiftCruxMobType riftCruxMobType2 = riftCruxMobType;
         if (riftCruxMobType == null) {
            riftCruxMobType2 = RiftCruxMobType.SHY;
         }

         String str = "hypixel_heads/" + riftCruxMobType2.getLabel().toLowerCase(Locale.ROOT) + ".png";
         Object obj = null;
         String text = flag ? "Fighting Shadow" : CruxMacroFeature.INSTANCE.getText();
         long val = LAST_TIMESTAMP;
         Function0 action;
         if (cruxProgress3 == null) {
            composer2.startReplaceGroup(1866912376);
            composer2.endReplaceGroup();
            action = null;
         } else {
            composer2.startReplaceGroup(1866912377);
            long val2 = val;
            String text2 = text;
            Object item = null;
            String text3 = str;
            String text4 = macroName;
            boolean changed = composer2.changedInstance(cruxProgress3);
            Object cachedValue = composer2.rememberedValue();
            if (!changed && cachedValue != Composer.Companion.getEmpty()) {
               cruxProgress = cachedValue;
            } else {
               Object action2 = (kotlin.jvm.functions.Function0) (() -> CruxMacroHudOverlay.resolveCruxProgress(cruxProgress3));
               composer2.updateRememberedValue(action2);
               cruxProgress = ((action2));
            }

            Object action3 = (cruxProgress);
            macroName = text4;
            str = text3;
            obj = item;
            text = text2;
            val = val2;
            composer2.endReplaceGroup();
            action = ((Function0) action3);
         }

         final CruxTalismanState captured1 = cruxTalismanState2;
         final boolean captured2 = flag;
         MacroHudComponents.renderSection(
            macroName,
            str,
            (Painter)obj,
            text,
            val,
            action,
            null,
            0.0F,
            false,
            false,
            ComposableLambdaKt.rememberComposableLambda(1213823712, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> CruxMacroHudOverlay.renderCruxMacro(kills, captured1, captured2, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
            composer2,
            24576,
            6,
            964
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CruxMacroHudOverlay.renderCruxMacro(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   private static final String formatText(int idx) {
      String str = "%d:%02d";
      Object[] objs = new Object[]{idx / 60, idx % 60};
      return String.format(str, objs);
   }

   public static final float resolveCruxProgress(CruxProgress cruxProgress) {
      return (float)cruxProgress.getKills() / (float)cruxProgress.getGoal();
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderCruxMacro(CruxTalismanState cruxTalismanState2, ColumnScope columnScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         for (CruxProgress cruxProgress : ((Iterable<CruxProgress>)(cruxTalismanState2.getProgress()))) {
            MacroHudComponents.renderSectionPrimary(cruxProgress.getMob().getLabel(), cruxProgress.getText(), 0L, composer, 0, 4);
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
   public static final Unit renderCruxMacro(
      MacroStatsTracker.NamedEntry namedEntry, CruxTalismanState cruxTalismanState2, boolean flag, ColumnScope columnScope2, Composer composer2, int idx
   ) {
      if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
         HudStat[] hudStats;
         String str;
         HudStat hudStat;
         label37: {
            String text = "%,.0f";
            Object[] objs = new Object[]{namedEntry.getDistancePrimary()};
            MacroHudComponents.renderSection("Kills / HR", String.format(text, objs), 0L, composer2, 6, 4);
            hudStats = new HudStat[3];
            String text2 = "%,d";
            Object[] objs2 = new Object[]{(int)namedEntry.getDistance()};
            hudStats[0] = new HudStat("Kills", String.format(text2, objs2));
            String text3 = "%,d";
            objs2 = new Object[]{(int)CruxMacroFeature.INSTANCE.getCruxes().getDistance()};
            hudStats[1] = new HudStat("Cruxes", String.format(text3, objs2));
            if (cruxTalismanState2 != null) {
               CruxAccessoryTier tier = cruxTalismanState2.getTier();
               if (tier != null) {
                  str = tier.getLabel();
                  if (str != null) {
                     break label37;
                  }
               }
            }

            str = "-";
         }

         hudStat = new HudStat("Talisman", str);
         hudStats[2] = hudStat;
         List list = CollectionsKt.listOf(hudStats);
         hudStats = new HudStat[]{
            MacroHudComponents.createSessionTime(CruxMacroFeature.INSTANCE.getSessionStats()),
            new HudStat("Rift Time", formatText(flag ? 754 : CruxMacroFeature.INSTANCE.getCruxMacro())),
            MacroHudComponents.resolveTarget()
         };
         MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOfNotNull(hudStats), composer2, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
         if (cruxTalismanState2 != null && !cruxTalismanState2.getProgress().isEmpty()) {
            composer2.startReplaceGroup(1693200524);
            MacroHudComponents.renderSectionSecondary(
               "Kill Milestones", ComposableLambdaKt.rememberComposableLambda(14834727, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> CruxMacroHudOverlay.renderCruxMacro(cruxTalismanState2, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54
            );
            composer2.endReplaceGroup();
         } else {
            composer2.startReplaceGroup(1693375426);
            composer2.endReplaceGroup();
         }
      } else {
         composer2.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderCruxMacro(int idx, Composer composer, int changed) {
      renderCruxMacro(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   static {
      CruxAccessoryTier ARTIFACT = CruxAccessoryTier.ARTIFACT;
      CruxProgress[] cruxProgressArr = new CruxProgress[]{new CruxProgress(RiftCruxMobType.SHY, 4, 0, 0, true), new CruxProgress(RiftCruxMobType.SHADOW, 2, 31, 50, false), new CruxProgress(RiftCruxMobType.VOLT, 0, 6, 10, false)};
      cruxTalismanState = new CruxTalismanState(ARTIFACT, CollectionsKt.listOf(cruxProgressArr));
   }
}
