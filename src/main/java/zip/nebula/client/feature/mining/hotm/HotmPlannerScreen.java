package zip.nebula.client.feature.mining.hotm;

import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.Unit;
import zip.nebula.client.ui.compose.runtime.HotmPlanSettingState;
import zip.nebula.client.ui.screen.ClientGuiScreen;
import zip.nebula.client.ui.screen.core.ComposeScreen;
import zip.nebula.client.ui.screen.core.HotmPlannerOverlayContent;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class HotmPlannerScreen extends ComposeScreen {
   public static final HotmPlannerScreen INSTANCE = new HotmPlannerScreen();
   public static final MutableState uiState = ComposeStateUtils.mutableStateOf(null);
   public static final MutableIntState counterState = SnapshotIntStateKt.mutableIntStateOf(0);

   public HotmPlannerScreen() {
      super("hotm-planner", false);
   }

   public final void updateState(HotmPlanSettingState hotmPlanSettingState) {
      uiState.setValue(hotmPlanSettingState);
      MutableIntState intState = counterState;
      int intValue = intState.getIntValue();
      intState.setIntValue(intValue + 1);
      MinecraftAccessor.getInstance().gui.setScreen(this);
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   @Override
   public void renderContent(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-774455517);
      if (composer2.shouldExecute((idx & 1) != 0, idx & 1)) {
         NebulaTheme.provideTheme(null, null, null, HotmPlannerOverlayContent.INSTANCE.getOverlayContentLambda(), composer2, 3072, 7);
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmPlannerScreen.renderContent(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Override
   public void onClose() {
      MinecraftAccessor.getInstance().gui.setScreen(ClientGuiScreen.INSTANCE);
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   public static final Unit renderContent(HotmPlannerScreen hotmPlannerScreen, int idx, Composer composer, int changed) {
      hotmPlannerScreen.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final MutableIntState getCounterState() {
      return counterState;
   }

   public static final MutableState getUiState() {
      return uiState;
   }
}
