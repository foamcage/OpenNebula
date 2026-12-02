package zip.nebula.client.ui.screen;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import com.mojang.realmsclient.RealmsMainScreen;
import kotlin.Unit;
import kotlin.jvm.functions.Function2;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.KeyEvent;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.network.proxy.ProxyManagerScreen;
import zip.nebula.client.ui.screen.core.AltMainMenuContent;
import zip.nebula.client.ui.screen.core.ComposeScreen;
import zip.nebula.client.ui.screen.settings.NebulaMenuBackground;
import zip.nebula.client.ui.theme.NebulaTheme;

public final class AltMainMenuScreen extends ComposeScreen {
    public static final AltMainMenuScreen INSTANCE = new AltMainMenuScreen();

    public AltMainMenuScreen() {
        super("alt_main_menu", false);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean keyPressed(KeyEvent keyEvent) {
        try {
            Keybind keybind = (Keybind) ClientGeneralSettings.openGuiKeybindSetting.getValue();
            if (keybind != null
                    && keybind.getKey() != null
                    && keybind.getKey().getValue() >= 0
                    && keyEvent.key() == keybind.getKey().getValue()) {
                this.minecraft.gui.setScreen(ClientGuiScreen.INSTANCE);
                return true;
            }
        } catch (RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to handle GUI keybind on main menu", ex);
        }
        return super.keyPressed(keyEvent);
    }

    @Override
    public void renderBackground(GuiGraphicsExtractor graphics) {
        NebulaMenuBackground.INSTANCE.processGuiGraphics(graphics, true);
    }

    @Override
    public void renderContent(Composer composer, int changed) {
        composer = composer.startRestartGroup(-1091417117);
        if (composer.shouldExecute((changed & 1) != 0, changed & 1)) {
            NebulaTheme.provideTheme(null, null, null, AltMainMenuContent.INSTANCE.getRootContent(), composer, 3072, 7);
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scope = composer.endRestartGroup();
        if (scope != null) {
            scope.updateScope(
                    (Function2) (c, n) -> recomposeContent(this, changed, (Composer) c, ((Number) n).intValue())
            );
        }
    }

    public static final Unit recomposeContent(AltMainMenuScreen screen, int idx, Composer composer, int changed) {
        screen.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Minecraft getMinecraftClient(AltMainMenuScreen screen) {
        return screen.minecraft;
    }

    public static final void invokeOpenAccessibility(AltMainMenuScreen screen) {
        screen.openAccessibilityOptions();
    }

    public static final void invokeOpenLanguage(AltMainMenuScreen screen) {
        screen.openLanguageScreen();
    }

    public static final void invokeOpenSingleplayer(AltMainMenuScreen screen) {
        screen.openSingleplayerScreen();
    }

    public static final void invokeOpenRealms(AltMainMenuScreen screen) {
        screen.openRealmsScreen();
    }

    public static final void invokeOpenOptions(AltMainMenuScreen screen) {
        screen.openOptionsScreen();
    }

    public static final void invokeOpenMods(AltMainMenuScreen screen) {
        screen.openModsScreen();
    }

    public static final void invokeOpenProxyManager(AltMainMenuScreen screen) {
        screen.openProxyManager();
    }

    public static final void invokeOpenMultiplayer(AltMainMenuScreen screen) {
        screen.openMultiplayerScreen();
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

    private void openModsScreen() {
        try {
            Class<?> modsScreenClass = Class.forName("com.terraformersmc.modmenu.gui.ModsScreen");
            Screen screen = (Screen) modsScreenClass.getConstructor(Screen.class).newInstance(this);
            this.minecraft.gui.setScreen(screen);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to open ModMenu screen", ex);
        }
    }

    private void openSingleplayerScreen() {
        this.minecraft.gui.setScreen(new SelectWorldScreen(this));
    }

    private void openLanguageScreen() {
        this.minecraft.gui.setScreen(
                new LanguageSelectScreen(this, this.minecraft.options, this.minecraft.getLanguageManager())
        );
    }

    private void openRealmsScreen() {
        this.minecraft.gui.setScreen(new RealmsMainScreen(this));
    }

    private void openMultiplayerScreen() {
        this.minecraft.gui.setScreen(new JoinMultiplayerScreen(this));
    }
}
