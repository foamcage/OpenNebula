package zip.nebula.client.feature.dungeonutils.route;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Modifier;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.ui.compose.runtime.BooleanSettingState;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;

import zip.nebula.client.util.kotlin.ComposeStateUtils;
public final class RouteEditorToggleRow {
   public static final Unit resolveEntry(BooleanSettingState booleanSettingState, boolean flag) {
      booleanSettingState.updateValue(Boolean.valueOf(flag));
      return Unit.INSTANCE;
   }

   private static final boolean canHandleSnakeMessage(androidx.compose.runtime.State state) {
      return (Boolean)state.getValue();
   }

   public static final void renderPanel(BooleanSettingState booleanSettingState, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
      composer2 = composer2.startRestartGroup(-2033430413);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (((idx & 8) == 0 ? composer2.changed(booleanSettingState) : composer2.changedInstance(booleanSettingState)) ? 4 : 2);
      }

      if ((defaultFlags & 2) != 0) {
         index |= 48;
      } else if ((idx & 48) == 0) {
         index |= composer2.changed(modifier) ? 32 : 16;
      }

      if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
         if ((defaultFlags & 2) != 0) {
            modifier = Modifier.Companion;
         }

         androidx.compose.runtime.State state = booleanSettingState.observeAsState(composer2, BooleanSettingState.COMPOSE_STABILITY | 14 & index);
         boolean flag = canHandleSnakeMessage(state);
         boolean matched = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(booleanSettingState);
         Object remembered = ComposeStateUtils.remember(composer2, matched, () -> (Function1) (boolVal -> RouteEditorToggleRow.resolveEntry(booleanSettingState, ((java.lang.Boolean) boolVal).booleanValue())));

         NebulaUiPrimitives.renderSection(flag, (Function1)remembered, modifier, false, composer2, 896 & index << 3, 8);
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured1 = modifier;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorToggleRow.renderPanel(booleanSettingState, captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit renderPanel(BooleanSettingState booleanSettingState, Modifier modifier, int idx, int index, Composer composer, int changed) {
      renderPanel(booleanSettingState, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }
}
