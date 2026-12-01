package zip.nebula.client.feature.misc.general;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.feature.carnival.ShinyPigMacroFeature;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;

public final class ShinyPigCardWidget {
   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void render(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-470501919);
      if (composer2.shouldExecute(idx != 0, idx & 1)) {
         MacroHudComponents.renderSection(
            ShinyPigMacroFeature.INSTANCE.getMacroName(),
            "vanilla_mobs/pig.png",
            null,
            ShinyPigMacroFeature.INSTANCE.getPhaseDisplayText(),
            0L,
            null,
            "BETA",
            0.0F,
            true,
            false,
            ShinyPigCardWidget.ShinyPigOverlayContent.INSTANCE.getOverlayContent(),
            composer2,
            102236208,
            6,
            692
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ShinyPigCardWidget.recompose(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit recompose(int idx, Composer composer, int changed) {
      render(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public final static class ShinyPigOverlayContent {
      public static final ShinyPigCardWidget.ShinyPigOverlayContent INSTANCE = new ShinyPigCardWidget.ShinyPigOverlayContent();
      public static Function3 overlayContent = ComposableLambdaKt.composableLambdaInstance(1190082496, false, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> ShinyPigCardWidget.ShinyPigOverlayContent.renderOverlay((androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function3 getOverlayContent() {
         return overlayContent;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderOverlay(ColumnScope columnScope, Composer composer, int idx) {
         if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            MacroHudComponents.renderSection(ShinyPigMacroFeature.INSTANCE.getSessionStats(), composer, MacroStatsTracker.COUNT);
            HudStat[] hudStats = new HudStat[]{
               MacroHudComponents.rememberUiValue(ShinyPigMacroFeature.INSTANCE.getSessionStats(), composer, MacroStatsTracker.COUNT),
               MacroHudComponents.resolveText("Pigs Caught", ShinyPigMacroFeature.INSTANCE.getPIGS_CAUGHT_COUNTER())
            };
            List list = CollectionsKt.listOf(hudStats);
            hudStats = new HudStat[]{MacroHudComponents.createSessionTime(ShinyPigMacroFeature.INSTANCE.getSessionStats()), MacroHudComponents.resolveTarget()};
            MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOf(hudStats), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
