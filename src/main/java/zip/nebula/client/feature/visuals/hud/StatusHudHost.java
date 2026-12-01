package zip.nebula.client.feature.visuals.hud;

import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Modifier;
import kotlin.Unit;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
import zip.nebula.client.ui.theme.ThemeColors;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class StatusHudHost {
   public static final Unit composeContent(int idx, Composer composer, int changed) {
      renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final void renderSection(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-28414263);
      if (composer2.shouldExecute(idx != 0, idx & 1)) {
         HudResizeLayout.hudResizeContainer(null, null, StatusHudView.INSTANCE.getFunction(), composer2, 384, 3);
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StatusHudHost.composeContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit composeContentPrimary(int idx, Composer composer, int changed) {
      renderSectionPrimary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final void renderSectionPrimary(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-2085505070);
      if (composer2.shouldExecute(idx != 0, idx & 1)) {
         Modifier Companion = Modifier.Companion;
         byte sizeDp = 16;
         SpacerKt.Spacer(ComposeLayout.width(Companion, ComposeUnits.dp((float)sizeDp)), composer2, 6);
         Companion = Modifier.Companion;
         sizeDp = 1;
         Companion = ComposeLayout.width(Companion, ComposeUnits.dp((float)sizeDp));
         sizeDp = 22;
         BoxKt.Box(
            ComposeGraphics.backgroundDefault(ComposeLayout.height(Companion, ComposeUnits.dp((float)sizeDp)), ThemeColors.INSTANCE.divider(composer2, 6), null, 2),
            composer2,
            0
         );
         Companion = Modifier.Companion;
         sizeDp = 16;
         SpacerKt.Spacer(ComposeLayout.width(Companion, ComposeUnits.dp((float)sizeDp)), composer2, 6);
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StatusHudHost.composeContentPrimary(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }
}
