package zip.nebula.client.ui.screen.settings;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Modifier;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.ui.compose.runtime.GuiNavigationLocals;
import zip.nebula.client.ui.theme.ThemeColors;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class ClientSettingsScreen {
   public static String selectedCategoryName;

   public static final void setSelectedCategoryName(String str) {
      selectedCategoryName = str;
   }

   public static final Unit renderContent(int idx, Composer composer, int changed) {
      renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final Unit resolveText(String str) {
      selectedCategoryName = str;
      return Unit.INSTANCE;
   }

   public static final void renderSection(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(1535585499);
      if (composer2.shouldExecute(idx != 0, idx & 1)) {
         ConfigManager client = ClientGeneralSettings.INSTANCE.getClient();
         CompositionLocal local_search_query = GuiNavigationLocals.getLOCAL_SEARCH_QUERY();
         Object obj = composer2.consume(local_search_query);
         String text = (String)obj;
         CompositionLocal local_close_callback = GuiNavigationLocals.getLOCAL_CLOSE_CALLBACK();
         Object item = composer2.consume(local_close_callback);
         Function0 action = (Function0)item;
         String text2 = selectedCategoryName;
         Modifier modifier = ComposeGraphics.backgroundDefault(Modifier.Companion, ThemeColors.INSTANCE.surface(composer2, 6), null, 2);
         ConfigManager configManager = client;
         String text3 = text;
         Function0 action2 = action;
         String text4 = "Client Settings";
         String text5 = "Preferences for the client itself: general behavior, the GUI and global keybinds.";
         String text6 = "There are no client settings to configure.";
         Modifier modifier2 = modifier;
         String text7 = text2;
         Object item2 = null;
         Object cachedValue = composer2.rememberedValue();
         Object item3;
         if (cachedValue == Composer.Companion.getEmpty()) {
            Object item4 = null;
            String text8 = "There are no client settings to configure.";
            String text9 = "Preferences for the client itself: general behavior, the GUI and global keybinds.";
            String text10 = "Client Settings";
            Function1 callback = str -> ClientSettingsScreen.resolveText((java.lang.String) str);
            configManager = client;
            text3 = text;
            action2 = action;
            text4 = text10;
            text5 = text9;
            text6 = text8;
            modifier2 = modifier;
            text7 = text2;
            item2 = item4;
            composer2.updateRememberedValue(callback);
            item3 = callback;
         } else {
            item3 = cachedValue;
         }

         ModuleSettingsListUi.renderSection(
            configManager,
            text3,
            action2,
            text4,
            text5,
            text6,
            modifier2,
            text7,
            (Setting)item2,
            (Function1)item3,
            composer2,
            805530624 | ConfigManager.STABILITY_FLAGS,
            256
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ClientSettingsScreen.renderContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }
}
