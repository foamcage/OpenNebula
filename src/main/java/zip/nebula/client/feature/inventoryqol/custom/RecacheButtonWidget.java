package zip.nebula.client.feature.inventoryqol.custom;

import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.layout.MeasurePolicy;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class RecacheButtonWidget {

   public static final Unit composeContent(boolean flag, boolean flag2, Function0 action, int idx, Composer composer, int changed) {
      renderSection(flag, flag2, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }



   static {
   }

   public static final void renderSection(boolean flag, boolean flag2, Function0 action, Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(1184596009);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer2.changed(flag) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changed(flag2) ? 32 : 16;
      }

      if ((idx & 384) == 0) {
         index |= composer2.changedInstance(action) ? 256 : 128;
      }

      if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
         byte sizeDp = 0;
         Modifier Companion = Modifier.Companion;
         Alignment topStart = Alignment.Companion.getTopStart();
         boolean matched = false;
         MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
         int index2 = 112 & sizeDp << 3;
         int index3 = 896 & index2 << 6;
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
         BoxScope boxScope = BoxScopeInstance.INSTANCE;
         NebulaUiPrimitives.renderSectionAlt("refresh-cw", "Recache", action, null, !flag2, false, false, 0.0F, 0.0F, composer2, 54 | 896 & index, 488);
         if (flag) {
            composer2.startReplaceGroup(718972389);
            Modifier modifier2 = boxScope.align(Modifier.Companion, Alignment.Companion.getTopEnd());
            byte sizeDp2 = 2;
            modifier2 = ComposeLayout.paddingAll(modifier2, ComposeUnits.dp((float)sizeDp2));
            sizeDp2 = 6;
            BoxKt.Box(
               ComposeGraphics.backgroundDefault(ClipKt.clip(
                     ComposeLayout.size(modifier2, ComposeUnits.dp((float)sizeDp2)),
                     RoundedCornerShapeKt.getCircleShape()
                  ), ThemeColors.INSTANCE.primary(composer2, 6), null, 2),
               composer2,
               0
            );
            composer2.endReplaceGroup();
         } else {
            composer2.startReplaceGroup(813420979);
            composer2.endReplaceGroup();
         }

         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RecacheButtonWidget.composeContent(flag, flag2, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }
}
