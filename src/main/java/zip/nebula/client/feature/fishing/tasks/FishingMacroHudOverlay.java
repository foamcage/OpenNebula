package zip.nebula.client.feature.fishing.tasks;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.graphics.painter.Painter;
import java.util.Arrays;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;

import zip.nebula.client.feature.fishing.FishingMacroFeature;
import zip.nebula.client.feature.fishing.SeaCreatureCombatManager;
public final class FishingMacroHudOverlay {
   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderFishingMacro(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(832917335);
      if (composer2.shouldExecute(idx != 0, idx & 1)) {
         boolean flag = FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.TROPHY)
            || FishingMacroFeature.INSTANCE.isFishingMode(FishingMacroFeature.FishingMode.HOTSPOT_WORMHOLE) && FishingMacroFeature.INSTANCE.getHotspotChangerTarget() == 1;
         String str = FishingMacroFeature.INSTANCE.getText() + " Fishing Macro";
         String text = "fishing_rod.png";
         Object obj = null;
         String textNow = FishingMacroFeature.INSTANCE.getTextNow();
         long val = 0L;
         Object cachedValue = composer2.rememberedValue();
         Object item;
         if (cachedValue == Composer.Companion.getEmpty()) {
            long val2 = 0L;
            String text2 = textNow;
            Object item2 = null;
            String text3 = "fishing_rod.png";
            String text4 = str;
            Function0 action = FishingMacroHudOverlay::resolveMacroHud;
            str = text4;
            text = text3;
            obj = item2;
            textNow = text2;
            val = val2;
            composer2.updateRememberedValue(action);
            item = action;
         } else {
            item = cachedValue;
         }

         MacroHudComponents.renderSection(
            str,
            text,
            (Painter)obj,
            textNow,
            val,
            (Function0)item,
            null,
            0.0F,
            true,
            false,
            ComposableLambdaKt.rememberComposableLambda(1589951734, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> FishingMacroHudOverlay.renderTrophiesHr(flag, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
            composer2,
            100859952,
            6,
            724
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FishingMacroHudOverlay.renderFishingMacro(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final float resolveMacroHud() {
      return MacroHudComponents.getFactor(SkillXpTracker.CombatOption.Fishing);
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderTrophiesHr(boolean flag, ColumnScope columnScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         String str = flag ? "Trophies / HR" : "Kills / HR";
         String text = "%,.0f";
         Object[] objs = new Object[]{flag ? FishingMacroFeature.INSTANCE.getFishingMacro() : FishingMacroFeature.INSTANCE.getFishingMacroNow()};
         MacroHudComponents.renderSection(str, String.format(text, objs), 0L, composer, 0, 4);
         HudStat[] hudStats = new HudStat[3];
         String text2 = "%,d";
         Object[] objs2 = new Object[]{FishingMacroFeature.INSTANCE.getFishingMacroSafe()};
         hudStats[0] = new HudStat("Sea Creatures", String.format(text2, objs2) + (SeaCreatureCombatManager.INSTANCE.getCreatureCombat() > 0 ? " +" + SeaCreatureCombatManager.INSTANCE.getCreatureCombat() : ""));
         hudStats[1] = MacroHudComponents.rememberUiValuePrimary(FishingMacroFeature.INSTANCE.getSessionStats(), composer, MacroStatsTracker.COUNT);
         hudStats[2] = MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Fishing);
         List list = CollectionsKt.listOf(hudStats);
         HudStat[] hudStats2 = new HudStat[]{
            MacroHudComponents.createSessionTime(FishingMacroFeature.INSTANCE.getSessionStats()),
            MacroHudComponents.resolveTarget(),
            MacroHudComponents.getState(SkillXpTracker.CombatOption.Fishing)
         };
         MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOfNotNull(hudStats2), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderFishingMacro(int idx, Composer composer, int changed) {
      renderFishingMacro(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }
}
