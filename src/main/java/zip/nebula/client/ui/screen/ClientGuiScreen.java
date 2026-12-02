package zip.nebula.client.ui.screen;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import kotlin.Unit;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.module.ModuleRegistry;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.screen.core.ClientNavigationShell;
import zip.nebula.client.ui.screen.core.ComposeScreen;
public final class ClientGuiScreen extends ComposeScreen {
   public static final ClientGuiScreen INSTANCE = new ClientGuiScreen();
   public static final MutableState uiState = ComposeStateUtils.mutableStateOf(0);

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public void renderContent(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(1989451361);
      if (composer2.shouldExecute((idx & 1) != 0, idx & 1)) {
         ClientNavigationShell.renderSection(null, null, null, composer2, 0, 7);
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ClientGuiScreen.renderContent(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public final MutableState getUiState() {
      return uiState;
   }

   public ClientGuiScreen() {
      super("client-gui", true);
   }

   @Override
   public void onClose() {
      MutableState state = uiState;
      int idx = ((Number)state.getValue()).intValue();
      state.setValue(idx + 1);
      Iterable registered_modules = ModuleRegistry.INSTANCE.getREGISTERED_MODULES();

      for (Object item : registered_modules) {
         ModuleBase moduleBase = (ModuleBase)item;
         moduleBase.getConfigManager().saveConfig();
      }

      ClientGeneralSettings.INSTANCE.getClient().saveConfig();
      super.onClose();
   }

   public static final Unit renderContent(ClientGuiScreen clientGuiScreen, int idx, Composer composer, int changed) {
      clientGuiScreen.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }
}
