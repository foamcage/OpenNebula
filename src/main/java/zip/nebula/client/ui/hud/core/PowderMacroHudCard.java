package zip.nebula.client.ui.hud.core;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.feature.mining.hotm.HotmPowderType;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.graphics.painter.Painter;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import zip.nebula.client.assets.IconSource;
import zip.nebula.client.feature.mining.PowderMacroFeature;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.ui.image.AssetImageLoader;

import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
public final class PowderMacroHudCard {
   public static final List ICON_FILTER_TAGS = CollectionsKt.listOf(new IconSource("mining", true));

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderPowderMacroCard(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-2118387935);
      if (composer2.shouldExecute(idx != 0, idx & 1)) {
         HudLayoutRegistry.INSTANCE.getTimestamp();
         String str = "Powder Macro";
         String text = "amethyst_shard.png";
         Painter painter = AssetImageLoader.renderPanel("jade", ICON_FILTER_TAGS, null, 0, composer2, 6, 12);
         String statusSubtitle = PowderMacroFeature.INSTANCE.getStatusSubtitle();
         long val = 0L;
         Object obj = composer2.rememberedValue();
         Object item;
         if (obj == Composer.Companion.getEmpty()) {
            long val2 = 0L;
            String text2 = statusSubtitle;
            Painter painter2 = painter;
            String text3 = "amethyst_shard.png";
            String text4 = "Powder Macro";
            Function0 action = PowderMacroHudCard::getMiningProgress;
            str = text4;
            text = text3;
            painter = painter2;
            statusSubtitle = text2;
            val = val2;
            composer2.updateRememberedValue(action);
            item = action;
         } else {
            item = obj;
         }

         MacroHudComponents.renderSection(
            str,
            text,
            painter,
            statusSubtitle,
            val,
            (Function0)item,
            null,
            0.0F,
            true,
            false,
            PowderHudContent.INSTANCE.getPowderHudLambda(),
            composer2,
            100859958 | Painter.$stable << 6,
            6,
            720
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PowderMacroHudCard.recomposePowderMacroCard(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final float getMiningProgress() {
      return MacroHudComponents.getFactor(SkillXpTracker.CombatOption.Mining);
   }

   public static final Unit recomposePowderMacroCard(int idx, Composer composer, int changed) {
      renderPowderMacroCard(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

    public static final class PowderHudContent {
       public static final PowderHudContent INSTANCE = new PowderHudContent();
       public static Function3 powderHudLambda = ComposableLambdaKt.composableLambdaInstance(1086865536, false, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> PowderHudContent.renderPowderHudContent((androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

       public final Function3 getPowderHudLambda() {
          return powderHudLambda;
       }

       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final Unit renderPowderHudContent(ColumnScope columnScope, Composer composer, int idx) {
          if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
             MacroHudComponents.renderSection(PowderMacroFeature.INSTANCE.getSessionStats(), HotmPowderType.GEMSTONE, composer, 48 | MacroStatsTracker.COUNT);
             HudStat[] hudStats = new HudStat[]{
                MacroHudComponents.rememberUiValue(PowderMacroFeature.INSTANCE.getSessionStats(), HotmPowderType.GEMSTONE, composer, 48 | MacroStatsTracker.COUNT, 0),
                MacroHudComponents.createText("Chests", PowderMacroFeature.INSTANCE.getCHESTS_STAT_COUNTER()),
                MacroHudComponents.rememberUiValuePrimary(PowderMacroFeature.INSTANCE.getSessionStats(), composer, MacroStatsTracker.COUNT),
                MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Mining)
             };
             List list = CollectionsKt.listOf(hudStats);
             hudStats = new HudStat[]{
                MacroHudComponents.createSessionTime(PowderMacroFeature.INSTANCE.getSessionStats()),
                MacroHudComponents.resolveHR("Chests", PowderMacroFeature.INSTANCE.getCHESTS_STAT_COUNTER()),
                MacroHudComponents.resolveTarget(),
                MacroHudComponents.getState(SkillXpTracker.CombatOption.Mining)
             };
             MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOf(hudStats), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
          } else {
             composer.skipToGroupEnd();
          }

          return Unit.INSTANCE;
       }
    }
}
