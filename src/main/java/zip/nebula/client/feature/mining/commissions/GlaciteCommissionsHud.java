package zip.nebula.client.feature.mining.commissions;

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
import zip.nebula.client.feature.mining.GlaciteCommissionsMacroFeature;
import zip.nebula.client.feature.mining.hotm.HotmPowderType;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;

public final class GlaciteCommissionsHud {
   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderSection(Composer composer, int changed) {
      composer = composer.startRestartGroup(2072941473);
      if (composer.shouldExecute(changed != 0, changed & 1)) {
         String statusText = GlaciteCommissionsMacroFeature.INSTANCE.getText();
         Object cachedAction = composer.rememberedValue();
         if (cachedAction == Composer.Companion.getEmpty()) {
            Function0 factorSupplier = GlaciteCommissionsHud::resolveFactor;
            composer.updateRememberedValue(factorSupplier);
            cachedAction = factorSupplier;
         }

         MacroHudComponents.renderSection(
            "Glacite Commissions Macro",
            "packed_ice.png",
            (Painter)null,
            statusText,
            0L,
            (Function0)cachedAction,
            null,
            0.0F,
            false,
            false,
            GlaciteCommissionsHud.HudContent.INSTANCE.getPrimaryComposableLambda(),
            composer,
            196662,
            6,
            980
         );
      } else {
         composer.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (recomposeComposer, number) -> GlaciteCommissionsHud.renderContent(changed, (androidx.compose.runtime.Composer) recomposeComposer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final float resolveFactor() {
      return GlaciteCommissionsMacroFeature.INSTANCE.getFactor();
   }

   public static final Unit renderContent(int changed, Composer composer, int unusedFlags) {
      renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
      return Unit.INSTANCE;
   }

   public final static class HudContent {
      public static final GlaciteCommissionsHud.HudContent INSTANCE = new GlaciteCommissionsHud.HudContent();
      public static Function3 composableLambda = ComposableLambdaKt.composableLambdaInstance(1544014850, false, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> GlaciteCommissionsHud.HudContent.renderContent((androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function3 primaryComposableLambda = ComposableLambdaKt.composableLambdaInstance(-1434685440, false, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> GlaciteCommissionsHud.HudContent.renderContentPrimary((androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function3 getPrimaryComposableLambda() {
         return primaryComposableLambda;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderContent(ColumnScope columnScope, Composer composer, int changed) {
         if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            DwarvenCommissionsHud.renderSection(GlaciteCommissionsMacroFeature.INSTANCE.getTextPrimary(), composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderContentPrimary(ColumnScope columnScope, Composer composer, int changed) {
         if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            String xpPerHour = String.format("%,.0f", GlaciteCommissionsMacroFeature.INSTANCE.getPrimaryNestedState().getDistancePrimary());
            MacroHudComponents.renderSection("HOTM XP / HR", xpPerHour, 0L, composer, 6, 4);
            MacroHudComponents.renderSectionSecondary("Current Commission", composableLambda, composer, 54);
            String totalXp = String.format("%,d", (int)GlaciteCommissionsMacroFeature.INSTANCE.getPrimaryNestedState().getDistance());
            HudStat[] leftStats = new HudStat[]{
               new HudStat("Total XP", totalXp),
               new HudStat("Done", String.valueOf((int)GlaciteCommissionsMacroFeature.INSTANCE.getNestedState().getDistance())),
               MacroHudComponents.rememberUiValue(
                  GlaciteCommissionsMacroFeature.INSTANCE.getSessionStats(), HotmPowderType.GLACITE, composer, 48 | MacroStatsTracker.COUNT, 0
               ),
               MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Mining)
            };
            List leftStatList = CollectionsKt.listOf(leftStats);
            HudStat[] rightStats = new HudStat[]{
               MacroHudComponents.createSessionTime(GlaciteCommissionsMacroFeature.INSTANCE.getSessionStats()),
               MacroHudComponents.resolveTarget(),
               MacroHudComponents.rememberUiValuePrimary(
                  GlaciteCommissionsMacroFeature.INSTANCE.getSessionStats(), HotmPowderType.GLACITE, composer, 48 | MacroStatsTracker.COUNT, 0
               ),
               MacroHudComponents.getState(SkillXpTracker.CombatOption.Mining)
            };
            MacroHudComponents.renderSectionExtra(leftStatList, CollectionsKt.listOf(rightStats), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
