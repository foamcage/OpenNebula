package zip.nebula.client.feature.misc.general;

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
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;

import zip.nebula.client.feature.misc.AlchemyMacroFeature;
public final class AlchemyMacroHudOverlay {
   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderAlchemyMacro(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(1601684357);
      if (composer2.shouldExecute(idx != 0, idx & 1)) {
         SkillXpTracker.DataHolder dataHolder = (SkillXpTracker.DataHolder)SkillXpTracker.INSTANCE.getSnapshotStateMap().get(SkillXpTracker.CombatOption.Alchemy);
         String str = "Alchemy Macro";
         String text2 = "honey_bottle.png";
         Object obj = null;
         String text = AlchemyMacroFeature.INSTANCE.getText();
         long val = 0L;
         Object cachedValue = composer2.rememberedValue();
         Object item;
         if (cachedValue == Composer.Companion.getEmpty()) {
            long val2 = 0L;
            String text3 = text;
            Object item2 = null;
            String text4 = "honey_bottle.png";
            String text5 = "Alchemy Macro";
            Function0 action = AlchemyMacroHudOverlay::resolveMacroHud;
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
            ComposableLambdaKt.rememberComposableLambda(-1936248540, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> AlchemyMacroHudOverlay.renderAlchemyMacro(dataHolder, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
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
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> AlchemyMacroHudOverlay.renderAlchemyMacro(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final float resolveMacroHud() {
      return MacroHudComponents.getFactor(SkillXpTracker.CombatOption.Alchemy);
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderAlchemyMacro(SkillXpTracker.DataHolder dataHolder, ColumnScope columnScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         String str = "%,d";
         Object[] objs = new Object[]{dataHolder != null ? dataHolder.getCount() : 0};
         MacroHudComponents.renderSection("XP / HR", String.format(str, objs), 0L, composer, 6, 4);
         HudStat[] hudStats = new HudStat[3];
         String text = "%,d";
         Object[] objs2 = new Object[]{dataHolder != null ? (int)dataHolder.getDistance() : 0};
         hudStats[0] = new HudStat("Total XP", String.format(text, objs2));
         hudStats[1] = MacroHudComponents.resolveText("Brews", AlchemyMacroFeature.INSTANCE.getBrewsStartedStat());
         hudStats[2] = MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Alchemy);
         List list = CollectionsKt.listOf(hudStats);
         HudStat[] hudStats2 = new HudStat[]{
            MacroHudComponents.createSessionTime(AlchemyMacroFeature.INSTANCE.getSessionStats()),
            MacroHudComponents.resolveTarget(),
            MacroHudComponents.getState(SkillXpTracker.CombatOption.Alchemy)
         };
         MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOfNotNull(hudStats2), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit renderAlchemyMacro(int idx, Composer composer, int changed) {
      renderAlchemyMacro(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }
}
