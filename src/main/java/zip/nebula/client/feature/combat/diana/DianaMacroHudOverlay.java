package zip.nebula.client.feature.combat.diana;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.graphics.painter.Painter;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;

import zip.nebula.client.feature.combat.DianaMacroFeature;
public final class DianaMacroHudOverlay {
   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderDianaMacro(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-1068296351);
      if (composer2.shouldExecute(idx != 0, idx & 1)) {
         String str = "Diana Macro";
         String text2 = "wooden_shovel.png";
         Object obj = null;
         String text = DianaMacroFeature.INSTANCE.getText();
         long val = 0L;
         Object cachedValue = composer2.rememberedValue();
         Object item;
         if (cachedValue == Composer.Companion.getEmpty()) {
            long val2 = 0L;
            String text3 = text;
            Object item2 = null;
            String text4 = "wooden_shovel.png";
            String text5 = "Diana Macro";
            Function0 action = DianaMacroHudOverlay::resolveMacroHud;
            str = text5;
            text2 = text4;
            obj = item2;
            text = text3;
            val = val2;
            composer2.updateRememberedValue(action);
            item = action;
         } else {
            item = cachedValue;
         }

         MacroHudComponents.renderSection(
            str,
            text2,
            (Painter)obj,
            text,
            val,
            (Function0)item,
            null,
            0.0F,
            true,
            false,
            DianaMacroHudOverlay.DianaBurrowsRow.INSTANCE.getComposableContent(),
            composer2,
            100859958,
            6,
            724
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DianaMacroHudOverlay.renderDianaMacro(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final float resolveMacroHud() {
      return DianaMacroFeature.INSTANCE.getDianaMacro();
   }

   public static final Unit renderDianaMacro(int idx, Composer composer, int changed) {
      renderDianaMacro(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public final static class DianaBurrowsRow {
      public static final DianaMacroHudOverlay.DianaBurrowsRow INSTANCE = new DianaMacroHudOverlay.DianaBurrowsRow();
      public static Function3 composableContent = ComposableLambdaKt.composableLambdaInstance(173026432, false, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> DianaMacroHudOverlay.DianaBurrowsRow.renderBurrowsRow((androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function3 getComposableContent() {
         return composableContent;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderBurrowsRow(ColumnScope columnScope, Composer composer, int idx) {
         if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            MacroHudComponents.renderSection(DianaMacroFeature.INSTANCE.getSessionStats(), composer, MacroStatsTracker.COUNT);
            HudStat[] hudStats = new HudStat[]{
               MacroHudComponents.rememberUiValue(DianaMacroFeature.INSTANCE.getSessionStats(), composer, MacroStatsTracker.COUNT),
               MacroHudComponents.resolveText("Burrows", DianaMacroFeature.INSTANCE.getBurrowsStat()),
               MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Combat)
            };
            List list = CollectionsKt.listOf(hudStats);
            hudStats = new HudStat[]{
               MacroHudComponents.createSessionTime(DianaMacroFeature.INSTANCE.getSessionStats()),
               MacroHudComponents.resolveTarget(),
               MacroHudComponents.getState(SkillXpTracker.CombatOption.Combat)
            };
            MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOf(hudStats), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
