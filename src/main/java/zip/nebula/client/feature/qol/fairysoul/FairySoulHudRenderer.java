package zip.nebula.client.feature.qol.fairysoul;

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
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;

import zip.nebula.client.feature.qol.FairySoulMacroFeature;
public final class FairySoulHudRenderer {
   public static final long timestamp = ColorKt.Color(4294286335L);

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderContent(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(1969931347);
      if (composer2.shouldExecute(idx != 0, idx & 1)) {
         HudLayoutRegistry.INSTANCE.getTimestampSecondary();
         CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
         Object obj = composer2.consume(local_hud_edit_mode);
         boolean flag = (Boolean)obj;
         MacroHudComponents.renderSection(
            FairySoulMacroFeature.INSTANCE.getMacroName(),
            "fairy_soul.png",
            null,
            flag ? "Travelling to soul #12" : FairySoulMacroFeature.INSTANCE.getFairySoul(),
            timestamp,
            null,
            null,
            0.0F,
            false,
            false,
            ComposableLambdaKt.rememberComposableLambda(63720050, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> FairySoulHudRenderer.renderFairySouls(flag, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
            composer2,
            24624,
            6,
            996
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FairySoulHudRenderer.renderPanel(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderFairySouls(boolean flag, ColumnScope columnScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         MacroHudComponents.renderSection(
            "Fairy Souls",
            flag ? "187 / 263" : FairySoulMacroFeature.INSTANCE.getCount() + " / " + FairySoulMacroFeature.INSTANCE.getFairySoulSecondary(),
            0L,
            composer,
            6,
            4
         );
         HudStat[] hudStats = new HudStat[]{
            new HudStat("Island", flag ? "Hub" : FairySoulMacroFeature.INSTANCE.getSecondaryEntry()),
            new HudStat("Found This Run", flag ? "14" : String.valueOf(FairySoulMacroFeature.INSTANCE.getFallbackCount())),
            new HudStat("Skipped", flag ? "3" : String.valueOf(FairySoulMacroFeature.INSTANCE.getAltEntries()))
         };
         List list = CollectionsKt.listOf(hudStats);
         hudStats = new HudStat[]{MacroHudComponents.createSessionTime(FairySoulMacroFeature.INSTANCE.getSessionStats()), MacroHudComponents.resolveTarget()};
         MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOf(hudStats), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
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
