package zip.nebula.client.ui.screen;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import com.mojang.realmsclient.RealmsMainScreen;
import kotlin.Unit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import zip.nebula.client.network.proxy.ProxyManagerScreen;
import zip.nebula.client.ui.theme.NebulaTheme;

import zip.nebula.client.ui.screen.core.AltMainMenuContent;
import zip.nebula.client.ui.screen.core.ComposeScreen;
import zip.nebula.client.ui.screen.settings.NebulaMenuBackground;
public final class AltMainMenuScreen extends ComposeScreen {
   public static final AltMainMenuScreen INSTANCE = new AltMainMenuScreen();

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   @Override
   public boolean keyPressed(net.minecraft.client.input.KeyEvent keyEvent) {
      try {
         zip.nebula.client.config.setting.Keybind kb = (zip.nebula.client.config.setting.Keybind) zip.nebula.client.config.ClientGeneralSettings.openGuiKeybindSetting.getValue();
         if (kb != null && kb.getKey() != null && kb.getKey().getValue() >= 0 && keyEvent.key() == kb.getKey().getValue()) {
            this.minecraft.gui.setScreen(ClientGuiScreen.INSTANCE);
            return true;
         }
      } catch (Throwable ignored) {
      }
      return super.keyPressed(keyEvent);
   }

   private void openAccessibilityOptions() {
      this.minecraft.gui.setScreen(new AccessibilityOptionsScreen(this, this.minecraft.options));
   }

   private void openOptionsScreen() {
      this.minecraft.gui.setScreen(new OptionsScreen(this, this.minecraft.options, false));
   }

   private void openProxyManager() {
      ProxyManagerScreen.invokeWithDefaults(ProxyManagerScreen.INSTANCE, null, 1, null);
   }

   @Override
   public void renderBackground(GuiGraphicsExtractor graphics) {
      NebulaMenuBackground.INSTANCE.processGuiGraphics(graphics, true);
   }

   public static final void invokeOpenAccessibility(AltMainMenuScreen altMainMenuScreen) {
      altMainMenuScreen.openAccessibilityOptions();
   }

   public static final void invokeOpenLanguage(AltMainMenuScreen altMainMenuScreen) {
      altMainMenuScreen.openLanguageScreen();
   }

   public static final void invokeOpenSingleplayer(AltMainMenuScreen altMainMenuScreen) {
      altMainMenuScreen.openSingleplayerScreen();
   }

   @Override
   public void renderContent(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-1091417117);
      if (composer2.shouldExecute((idx & 1) != 0, idx & 1)) {
         NebulaTheme.provideTheme(null, null, null, AltMainMenuContent.INSTANCE.getRootContent(), composer2, 3072, 7);
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> AltMainMenuScreen.recomposeContent(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   private void openModsScreen() {
      try {
         Class<?> modsScreenClass = Class.forName("com.terraformersmc.modmenu.gui.ModsScreen");
         Screen screen = (Screen) modsScreenClass.getConstructor(Screen.class).newInstance(this);
         this.minecraft.gui.setScreen(screen);
      } catch (Throwable ignored) {
      }
   }

   private void openSingleplayerScreen() {
      this.minecraft.gui.setScreen(new SelectWorldScreen(this));
   }

   public static final Minecraft getMinecraftClient(AltMainMenuScreen altMainMenuScreen) {
      return altMainMenuScreen.minecraft;
   }

   public static final void invokeOpenRealms(AltMainMenuScreen altMainMenuScreen) {
      altMainMenuScreen.openRealmsScreen();
   }

   public static final Unit recomposeContent(AltMainMenuScreen altMainMenuScreen, int idx, Composer composer, int changed) {
      altMainMenuScreen.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public AltMainMenuScreen() {
      super("alt_main_menu", false);
   }

   public static final void invokeOpenOptions(AltMainMenuScreen altMainMenuScreen) {
      altMainMenuScreen.openOptionsScreen();
   }

   public static final void invokeOpenMods(AltMainMenuScreen altMainMenuScreen) {
      altMainMenuScreen.openModsScreen();
   }

   private void openLanguageScreen() {
      this.minecraft.gui.setScreen(new LanguageSelectScreen(this, this.minecraft.options, this.minecraft.getLanguageManager()));
   }

   public static final void invokeOpenProxyManager(AltMainMenuScreen altMainMenuScreen) {
      altMainMenuScreen.openProxyManager();
   }

   public static final void invokeOpenMultiplayer(AltMainMenuScreen altMainMenuScreen) {
      altMainMenuScreen.openMultiplayerScreen();
   }

   private void openRealmsScreen() {
      this.minecraft.gui.setScreen(new RealmsMainScreen(this));
   }

   private void openMultiplayerScreen() {
      this.minecraft.gui.setScreen(new JoinMultiplayerScreen(this));
   }
}
