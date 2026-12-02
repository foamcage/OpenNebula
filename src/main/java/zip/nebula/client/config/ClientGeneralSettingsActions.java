package zip.nebula.client.config;

import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import java.util.ArrayList;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import net.minecraft.client.gui.screens.Screen;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.bootstrap.ClientBootstrap;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ShutdownHookManager;
import zip.nebula.client.feature.visuals.NickProtectFormatter;
import zip.nebula.client.ui.screen.AltMainMenuScreen;
import zip.nebula.client.ui.screen.ClientGuiScreen;
import zip.nebula.client.ui.screen.PictureInPictureManager;
import zip.nebula.client.ui.screen.core.ComposeScreen;
import zip.nebula.client.ui.screen.core.SpotlightScreen;
import zip.nebula.client.ui.screen.settings.CustomBackgroundManager;
import zip.nebula.client.ui.theme.CustomThemeRepository;
import zip.nebula.client.ui.theme.SeasonalThemePreset;
import zip.nebula.client.ui.theme.ThemeEditorView;
import zip.nebula.client.ui.theme.UiThemePreferences;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MouseUngrabController;

final class ClientGeneralSettingsActions {
    private ClientGeneralSettingsActions() {
    }

    static String[] enumNames(Iterable<?> entries) {
        List<String> names = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(entries, 10));
        for (Object item : entries) {
            names.add(((Enum<?>) item).name());
        }
        return names.toArray(new String[0]);
    }

    static boolean isLinuxCommandHidden() {
        Integer index = NebulaRuntime.getIndex();
        return index == null || index != 3;
    }

    static boolean isAsyncWindowEventsHidden() {
        return !ClientBootstrap.isReadyAux();
    }

    static boolean isCustomBackgroundInactive() {
        return !ClientGeneralSettings.INSTANCE.getCustomBackgroundEnabled2();
    }

    static boolean alwaysHidden() {
        return true;
    }

    static boolean isDevHidden() {
        return !NebulaClient.INSTANCE.isDevUser();
    }

    static boolean isAlphaHidden() {
        return !NebulaClient.INSTANCE.isAlphaUser();
    }

    static boolean isCustomThemeHidden() {
        return ClientGeneralSettings.INSTANCE.getGuiThemeIndex() != SeasonalThemePreset.Custom.ordinal();
    }

    static boolean isPipOpacityHidden() {
        return !ClientGeneralSettings.INSTANCE.getPipWindowTransparent();
    }

    static String resolveOpenEditorLabel() {
        return "Open Editor";
    }

    static Unit onAsyncWindowEventsChanged(Object value) {
        ClientBootstrap.processEnabledSecondary((Boolean) value);
        return Unit.INSTANCE;
    }

    static Unit onOpenGuiKeybind(Object value) {
        if ((Boolean) value) {
            Screen current = MinecraftAccessor.getInstance().gui.screen();
            if (current == null || current instanceof AltMainMenuScreen) {
                MinecraftAccessor.getInstance().gui.setScreen(ClientGuiScreen.INSTANCE);
            }
        }
        return Unit.INSTANCE;
    }

    static Unit onOpenSpotlightKeybind(Object value) {
        if ((Boolean) value && MinecraftAccessor.getInstance().gui.screen() == null) {
            MinecraftAccessor.getInstance().gui.setScreen(SpotlightScreen.INSTANCE);
        }
        return Unit.INSTANCE;
    }

    static Unit onCustomBackgroundEnabledChanged(Object value) {
        boolean enabled = (Boolean) value;
        if (ClientGeneralSettings.ENABLED) {
            CustomBackgroundManager.INSTANCE.processEnabled(
                enabled,
                ClientGeneralSettings.INSTANCE.getCustomBackgroundSource()
            );
            ClientGeneralSettings.client.saveConfig();
        }
        return Unit.INSTANCE;
    }

    static Unit onCustomBackgroundSourceChanged(Object value) {
        if (ClientGeneralSettings.ENABLED) {
            CustomBackgroundManager.INSTANCE.applyText((String) value);
            ClientGeneralSettings.client.saveConfig();
        }
        return Unit.INSTANCE;
    }

    static Unit onCustomBackgroundDimChanged(Object value) {
        if (ClientGeneralSettings.ENABLED) {
            CustomBackgroundManager.INSTANCE.applyNumber((Number) value);
            ClientGeneralSettings.client.saveConfig();
        }
        return Unit.INSTANCE;
    }

    static Unit onCustomBackgroundBlurChanged(Object value) {
        if (ClientGeneralSettings.ENABLED) {
            CustomBackgroundManager.INSTANCE.applyEnabled((Boolean) value);
            ClientGeneralSettings.client.saveConfig();
        }
        return Unit.INSTANCE;
    }

    static Unit onReloadCustomBackground() {
        ClientGeneralSettings.INSTANCE.updateState();
        return Unit.INSTANCE;
    }

    static Unit onGuiThemeChanged(Object value) {
        UiThemePreferences.INSTANCE.applyCount(KotlinReflectBridge.unboxInt(value));
        return Unit.INSTANCE;
    }

    static Unit onGuiAppearanceChanged(Object value) {
        UiThemePreferences.INSTANCE.applyCountPrimary(KotlinReflectBridge.unboxInt(value));
        return Unit.INSTANCE;
    }

    static Unit onCustomThemeSelectionChanged(Object value) {
        CustomThemeRepository.INSTANCE.applyCount(KotlinReflectBridge.unboxInt(value));
        return Unit.INSTANCE;
    }

    static Unit openThemeEditorScreen() {
        MinecraftAccessor.getInstance().gui.setScreen(ThemeEditorScreen.INSTANCE);
        return Unit.INSTANCE;
    }

    static Unit onMouseUngrabKeybind(Object value) {
        if ((Boolean) value && MinecraftAccessor.getLevel() != null && MinecraftAccessor.getInstance().gui.screen() == null) {
            MouseUngrabController.INSTANCE.toggleUngrab();
        }
        return Unit.INSTANCE;
    }

    static Unit onPipResolutionScaleChanged(Object ignored) {
        PictureInPictureManager.INSTANCE.refreshPipLayout();
        return Unit.INSTANCE;
    }

    static Unit onPipToggleKeybind(Object value) {
        if ((Boolean) value && MinecraftAccessor.getInstance().gui.screen() == null) {
            PictureInPictureManager.INSTANCE.togglePip();
        }
        return Unit.INSTANCE;
    }

    static Unit onNebulaBadgesChanged(Object value) {
        NickProtectFormatter.INSTANCE.applyEnabled((Boolean) value);
        return Unit.INSTANCE;
    }

    static void applyCustomThemeLabel(ClientGeneralSettings settings, String label) {
        CustomThemeRepository.INSTANCE.processTarget();
        String[] options = CustomThemeRepository.INSTANCE.getText();
        ClientGeneralSettings.customThemeSelectionDelegate.updateString(options);

        int matchedIndex = findThemeIndex(options, label);
        int selectedIndex;
        if (matchedIndex >= 0) {
            selectedIndex = matchedIndex;
        } else {
            int current = settings.getCustomThemeSelectionIndex();
            selectedIndex = (current >= 0 && current < options.length) ? current : 0;
        }
        ClientGeneralSettings.customThemeSelectionDelegate.setValue(selectedIndex);
    }

    private static int findThemeIndex(String[] options, String label) {
        if (label == null) {
            return -1;
        }
        for (int i = 0; i < options.length; i++) {
            if (StringsKt.equals(options[i], label, true)) {
                return i;
            }
        }
        return -1;
    }

    static void initializeClientSettings(ClientGeneralSettings settings) {
        ClientGeneralSettings.client.loadConfig();
        try {
            UiThemePreferences.INSTANCE.applyCount(settings.getGuiThemeIndex());
            int appearance = ((Number) ClientGeneralSettings.nonePrimary.getValue()).intValue();
            UiThemePreferences.INSTANCE.applyCountPrimary(appearance);
            settings.applyLabel(null);
        } catch (Throwable t) {
            NebulaClient.LOGGER.warn("Failed to apply saved theme preferences", t);
        }

        ClientGeneralSettings.ENABLED = true;

        try {
            CustomBackgroundManager.INSTANCE.applyNumber(settings.getCustomBackgroundDim());
            CustomBackgroundManager.INSTANCE.applyEnabled(settings.getCustomBackgroundBlur2());
            CustomBackgroundManager.INSTANCE.processEnabled(
                settings.getCustomBackgroundEnabled2(),
                settings.getCustomBackgroundSource()
            );
        } catch (Throwable t) {
            NebulaClient.LOGGER.warn("Failed to initialize custom background manager", t);
        }

        ShutdownHookManager.INSTANCE.registerShutdownHook(new ShutdownSaveTask(null));
    }

    static final class ShutdownSaveTask extends SuspendLambda implements kotlin.jvm.functions.Function1<Object, Object> {
        public int label;

        ShutdownSaveTask(Continuation continuation) {
            super(1, continuation);
        }

        @Override
        public final Object invokeSuspend(Object result) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(result);
            CustomBackgroundManager.INSTANCE.processTarget();
            ClientGeneralSettings.INSTANCE.getClient().saveConfig();
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Continuation continuation) {
            return new ShutdownSaveTask(continuation);
        }

        public final Object executeAsync(Continuation continuation) {
            return ((ShutdownSaveTask) this.create(continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object continuation) {
            return this.executeAsync((Continuation) continuation);
        }
    }

    public static final class ThemeEditorScreen extends ComposeScreen {
        public static final ThemeEditorScreen INSTANCE = new ThemeEditorScreen();

        public ThemeEditorScreen() {
            super("theme-editor", true);
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        @Override
        public void renderContent(Composer composer, int changed) {
            composer = composer.startRestartGroup(2091018403);
            if (composer.shouldExecute((changed & 1) != 0, changed & 1)) {
                Object remembered = ComposeStateUtils.remember(composer, () -> (Function0) ThemeEditorScreen::closeToClientGui);
                ThemeEditorView.renderSection((Function0) remembered, composer, 6);
            } else {
                composer.skipToGroupEnd();
            }

            ScopeUpdateScope scope = composer.endRestartGroup();
            if (scope != null) {
                scope.updateScope((Function2) (recomposer, flags) ->
                    composeContent(this, changed, (Composer) recomposer, ((Number) flags).intValue())
                );
            }
        }

        @Override
        public void added() {
            ClientGeneralSettings.processClientGeneralSettings(ClientGeneralSettings.INSTANCE, null, 1, null);
            super.added();
        }

        @Override
        public void onClose() {
            MinecraftAccessor.getInstance().gui.setScreen(ClientGuiScreen.INSTANCE);
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        public static Unit closeToClientGui() {
            MinecraftAccessor.getInstance().gui.setScreen(ClientGuiScreen.INSTANCE);
            return Unit.INSTANCE;
        }

        public static Unit composeContent(ThemeEditorScreen screen, int changed, Composer composer, int unused) {
            screen.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
            return Unit.INSTANCE;
        }
    }
}
