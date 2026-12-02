package zip.nebula.client.config;

import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import zip.nebula.client.bootstrap.ClientBootstrap;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.ui.screen.settings.CustomBackgroundManager;
import zip.nebula.client.ui.theme.CustomThemeRepository;
import zip.nebula.client.ui.theme.SeasonalThemePreset;
import zip.nebula.client.ui.theme.UiThemeMode;
import zip.nebula.client.util.player.InputController;

public final class ClientGeneralSettings {
    public static final ClientGeneralSettings INSTANCE = new ClientGeneralSettings();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(ClientGeneralSettings.class, "showIrc", "getShowIrc()Z", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "asyncWindowEvents", "getAsyncWindowEvents()Z", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "openGuiKeybind", "getOpenGuiKeybind()Lzip/nebula/client/config/setting/Keybind;", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "openSpotlightKeybind", "getOpenSpotlightKeybind()Lzip/nebula/client/config/setting/Keybind;", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "enableBlur", "getEnableBlur()Z", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "customBackgroundEnabled", "getCustomBackgroundEnabled()Z", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "customBackgroundSource", "getCustomBackgroundSource()Ljava/lang/String;", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "customBackgroundDim", "getCustomBackgroundDim()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "customBackgroundBlur", "getCustomBackgroundBlur()Z", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "reloadCustomBackgroundButton", "getReloadCustomBackgroundButton()Lkotlin/jvm/functions/Function0;", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "notificationLinuxCommand", "getNotificationLinuxCommand()Ljava/lang/String;", 0),
        new MutablePropertyReference1Impl(ClientGeneralSettings.class, "guiTheme", "getGuiTheme()I", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "guiAppearance", "getGuiAppearance()I", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "customThemeSelection", "getCustomThemeSelection()I", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "openThemeEditorButton", "getOpenThemeEditorButton()Lkotlin/jvm/functions/Function0;", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "discordRpc", "getDiscordRpc()Z", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "statsInterval", "getStatsInterval()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "mouseUngrabOnMacroStart", "getMouseUngrabOnMacroStart()Z", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "mouseUngrabKeybind", "getMouseUngrabKeybind()Lzip/nebula/client/config/setting/Keybind;", 0),
        new MutablePropertyReference1Impl(ClientGeneralSettings.class, "pipWindowWidth", "getPipWindowWidth()Ljava/lang/Number;", 0),
        new MutablePropertyReference1Impl(ClientGeneralSettings.class, "pipWindowHeight", "getPipWindowHeight()Ljava/lang/Number;", 0),
        new MutablePropertyReference1Impl(ClientGeneralSettings.class, "pipWindowX", "getPipWindowX()Ljava/lang/Number;", 0),
        new MutablePropertyReference1Impl(ClientGeneralSettings.class, "pipWindowY", "getPipWindowY()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "pipInternalResolutionScale", "getPipInternalResolutionScale()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "pipWindowScalable", "getPipWindowScalable()Z", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "pipWindowTransparent", "getPipWindowTransparent()Z", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "pipWindowOpacity", "getPipWindowOpacity()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "pipWindowRemoveRoundCorners", "getPipWindowRemoveRoundCorners()Z", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "pipEnableOnMacroStart", "getPipEnableOnMacroStart()Z", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "pipToggleKeybind", "getPipToggleKeybind()Lzip/nebula/client/config/setting/Keybind;", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "showDebugLogHud", "getShowDebugLogHud()Z", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "showRotationDebugHud", "getShowRotationDebugHud()Z", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "showPathfinderDebugHud", "getShowPathfinderDebugHud()Z", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "showCollectionDebugMessages", "getShowCollectionDebugMessages()Z", 0),
        new PropertyReference1Impl(ClientGeneralSettings.class, "showNebulaBadges", "getShowNebulaBadges()Z", 0)
    };
    public static final ConfigManager client = new ConfigManager("Client");
    public static boolean ENABLED;

    // All SettingCategory fields MUST remain declared above *Setting fields in <clinit>
    public static final SettingCategory generalCategory = ConfigManager.getOrCreateCategoryWithDefaults(client, "General", null, 2, null);
    public static final SettingCategory guiCategory = ConfigManager.getOrCreateCategoryWithDefaults(client, "GUI", null, 2, null);
    public static final SettingCategory themeCategory = ConfigManager.getOrCreateCategoryWithDefaults(client, "Theme", null, 2, null);
    public static final SettingCategory discordRPC = ConfigManager.getOrCreateCategoryWithDefaults(client, "Discord RPC", null, 2, null);
    public static final SettingCategory mouseUngrab = ConfigManager.getOrCreateCategoryWithDefaults(client, "Mouse Ungrab", null, 2, null);
    public static final SettingCategory pictureinPicture = ConfigManager.getOrCreateCategoryWithDefaults(client, "Picture in Picture", null, 2, null);
    public static final SettingCategory debug = ConfigManager.getOrCreateCategoryWithDefaults(client, "Debug", null, 2, null);

    public static final ToggleSetting showIrcSetting = SettingCategory.invokeWithDefaults(
        generalCategory, true, "Show IRC Chat", "Show IRC messages in chat", null, null, 24, null
    );
    public static final ToggleSetting context = generalCategory.createEnabled(
        ClientBootstrap.isReadyExtra(),
        "Async Window Events",
        "Experimental: handles window events on their own thread so moving, resizing or a lagging game doesn't freeze the window. Requires restart after changing.",
        ClientGeneralSettingsActions::isAsyncWindowEventsHidden,
        ClientGeneralSettingsActions::onAsyncWindowEventsChanged
    );
    public static final KeybindSetting openGuiKeybindSetting = SettingCategory.invokeWithDefaultsItem(
        guiCategory,
        InputController.INSTANCE.getKeyFromCode(344),
        "Open GUI Keybind",
        "Keybind to open the client GUI",
        ClientGeneralSettingsActions::onOpenGuiKeybind,
        null,
        null,
        48,
        null
    );
    public static final KeybindSetting openSpotlightKeybindSetting = SettingCategory.invokeWithDefaultsItem(
        guiCategory,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Open Spotlight Keybind",
        "Keybind to open Nebula Spotlight",
        ClientGeneralSettingsActions::onOpenSpotlightKeybind,
        null,
        null,
        48,
        null
    );
    public static final DropdownSetting none;
    public static final ToggleSetting disableMainMenuSetting = SettingCategory.invokeWithDefaults(
        guiCategory, false, "Disable Main Menu", "Disable Nebula's Ultra Sexy Fancy Main Menu :(", null, null, 24, null
    );
    public static final ToggleSetting enableBlurSetting = SettingCategory.invokeWithDefaults(
        guiCategory, true, "Enable Blur", "Enable blur effects on HUD elements. Disable for better performance.", null, null, 24, null
    );
    public static final ToggleSetting customBackgroundEnabledSetting = SettingCategory.invokeWithDefaults(
        guiCategory,
        false,
        "Custom Background",
        "Replace Nebula's animated shader with a custom image or GIF on menu screens.",
        null,
        ClientGeneralSettingsActions::onCustomBackgroundEnabledChanged,
        8,
        null
    );
    public static final TextSetting customBackgroundSourceDelegate = guiCategory.createText(
        "",
        "Custom Background Source",
        "Direct image/GIF URL, absolute file path, or path relative to .minecraft/Nebula",
        1024,
        ClientGeneralSettingsActions::isCustomBackgroundInactive,
        ClientGeneralSettingsActions::onCustomBackgroundSourceChanged
    );
    public static final SliderSetting customBackgroundDimSetting = SettingCategory.invokeWithDefaults(
        guiCategory,
        0,
        "Custom Background Dim",
        "Apply a gray dim overlay to the custom background on every screen.",
        0,
        100,
        0,
        null,
        ClientGeneralSettingsActions::isCustomBackgroundInactive,
        ClientGeneralSettingsActions::onCustomBackgroundDimChanged,
        64,
        null
    );
    public static final ToggleSetting customBackgroundBlurDelegate = guiCategory.createEnabled(
        true,
        "Custom Background Blur",
        "Blur the custom background on Nebula's main menu and splash using Minecraft's menu blur radius.",
        ClientGeneralSettingsActions::isCustomBackgroundInactive,
        ClientGeneralSettingsActions::onCustomBackgroundBlurChanged
    );
    public static final ActionSetting reloadCustomBackgroundSetting = SettingCategory.invokeWithDefaultsAlt(
        guiCategory,
        ClientGeneralSettingsActions::onReloadCustomBackground,
        "Reload Custom Background",
        "Reloads the configured custom background source",
        null,
        ClientGeneralSettingsActions::isCustomBackgroundInactive,
        null,
        40,
        null
    );
    public static final TextSetting notificationLinuxCommandSetting = SettingCategory.invokeWithDefaults(
        guiCategory,
        "paplay /usr/share/sounds/freedesktop/stereo/message.oga",
        "Linux Notification Command",
        "The command to use to send notifications on linux",
        0,
        ClientGeneralSettingsActions::isLinuxCommandHidden,
        null,
        40,
        null
    );
    public static final DropdownSetting guiThemeDelegate;
    public static final DropdownSetting nonePrimary;
    public static final DropdownSetting customThemeSelectionDelegate;
    public static final ActionSetting contextPrimary;
    public static final ToggleSetting discordRpcDelegate;
    public static final SliderSetting statsIntervalDelegate;
    public static final ToggleSetting mouseUngrabOnMacroStartDelegate;
    public static final KeybindSetting contextSecondary;
    public static final SliderSetting pipWindowWidthDelegate;
    public static final SliderSetting pipWindowHeightDelegate;
    public static final SliderSetting pipWindowXDelegate;
    public static final SliderSetting pipWindowYDelegate;
    public static final SliderSetting pipInternalResolutionScaleDelegate;
    public static final ToggleSetting pipWindowScalableDelegate;
    public static final ToggleSetting pipWindowTransparentDelegate;
    public static final SliderSetting pipWindowOpacityDelegate;
    public static final ToggleSetting pipWindowRemoveRoundCornersDelegate;
    public static final ToggleSetting pipEnableOnMacroStartDelegate;
    public static final KeybindSetting contextFallback;
    public static final ToggleSetting showDebugLogHudDelegate;
    public static final ToggleSetting showRotationDebugHudDelegate;
    public static final ToggleSetting showPathfinderDebugHudDelegate;
    public static final ToggleSetting showCollectionDebugMessagesDelegate;
    public static final ToggleSetting showNebulaBadgesDelegate;

    static {
        none = SettingCategory.invokeWithDefaultsExtra(
            guiCategory,
            0,
            "Bound Keys Layout",
            "The keyboard layout drawn in the Bound Keys tab",
            new String[]{"ANSI", "ISO"},
            ClientGeneralSettingsActions::alwaysHidden,
            null,
            32,
            null
        );
        guiThemeDelegate = SettingCategory.invokeWithDefaultsExtra(
            themeCategory,
            SeasonalThemePreset.Default.ordinal(),
            "GUI Theme",
            "Changes the client GUI color theme",
            ClientGeneralSettingsActions.enumNames(SeasonalThemePreset.getEntries()),
            null,
            ClientGeneralSettingsActions::onGuiThemeChanged,
            16,
            null
        );
        nonePrimary = SettingCategory.invokeWithDefaultsExtra(
            themeCategory,
            UiThemeMode.Dark.ordinal(),
            "GUI Appearance",
            "Switches the client GUI between dark and light colors",
            ClientGeneralSettingsActions.enumNames(UiThemeMode.getEntries()),
            null,
            ClientGeneralSettingsActions::onGuiAppearanceChanged,
            16,
            null
        );
        customThemeSelectionDelegate = themeCategory.createNone(
            0,
            "Custom Theme",
            "Selects a theme saved in Nebula/themes",
            CustomThemeRepository.INSTANCE.getText(),
            ClientGeneralSettingsActions::isCustomThemeHidden,
            ClientGeneralSettingsActions::onCustomThemeSelectionChanged
        );
        contextPrimary = SettingCategory.invokeWithDefaultsAlt(
            themeCategory,
            ClientGeneralSettingsActions::openThemeEditorScreen,
            "Custom Theme Editor",
            "Create and preview custom themes",
            ClientGeneralSettingsActions::resolveOpenEditorLabel,
            null,
            null,
            48,
            null
        );
        discordRpcDelegate = SettingCategory.invokeWithDefaults(
            discordRPC, true, "Enable Nebula Discord RPC", null, null, null, 28, null
        );
        statsIntervalDelegate = SettingCategory.invokeWithDefaults(
            discordRPC, 30, "Interval between reoccurring stats", null, 1, 90, 0, DurationUnit.MINUTES, null, null, 420, null
        );
        mouseUngrabOnMacroStartDelegate = SettingCategory.invokeWithDefaults(
            mouseUngrab, true, "Ungrab Mouse on Macro Startup", null, null, null, 28, null
        );
        contextSecondary = SettingCategory.invokeWithDefaultsItem(
            mouseUngrab,
            InputController.INSTANCE.getKeyFromCode(-1),
            "Ungrab Mouse Keybind",
            null,
            ClientGeneralSettingsActions::onMouseUngrabKeybind,
            null,
            null,
            52,
            null
        );
        pipWindowWidthDelegate = SettingCategory.invokeWithDefaults(
            pictureinPicture, 400, "Window Width", null, 200, 1920, 0, null, null, null, 484, null
        );
        pipWindowHeightDelegate = SettingCategory.invokeWithDefaults(
            pictureinPicture, 300, "Window Height", null, 150, 1080, 0, null, null, null, 484, null
        );
        pipWindowXDelegate = SettingCategory.invokeWithDefaults(
            pictureinPicture, -1000000, "Window X", null, -1000000, 1000000, 0, null, ClientGeneralSettingsActions::alwaysHidden, null, 356, null
        );
        pipWindowYDelegate = SettingCategory.invokeWithDefaults(
            pictureinPicture, -1000000, "Window Y", null, -1000000, 1000000, 0, null, ClientGeneralSettingsActions::alwaysHidden, null, 356, null
        );
        pipInternalResolutionScaleDelegate = SettingCategory.invokeWithDefaults(
            pictureinPicture,
            100,
            "Internal Resolution Scale",
            "Renders the game at a percentage of the pre-PiP framebuffer before downscaling it into the PiP window.",
            25,
            100,
            0,
            null,
            null,
            ClientGeneralSettingsActions::onPipResolutionScaleChanged,
            224,
            null
        );
        pipWindowScalableDelegate = SettingCategory.invokeWithDefaults(
            pictureinPicture, true, "Resizable", null, null, null, 28, null
        );
        pipWindowTransparentDelegate = SettingCategory.invokeWithDefaults(
            pictureinPicture, false, "Transparent", null, null, null, 28, null
        );
        pipWindowOpacityDelegate = SettingCategory.invokeWithDefaults(
            pictureinPicture, 200, "Opacity", null, 50, 255, 0, null, ClientGeneralSettingsActions::isPipOpacityHidden, null, 356, null
        );
        pipWindowRemoveRoundCornersDelegate = SettingCategory.invokeWithDefaults(
            pictureinPicture, false, "Remove Round Corners", null, null, null, 28, null
        );
        pipEnableOnMacroStartDelegate = SettingCategory.invokeWithDefaults(
            pictureinPicture, false, "Enable on Macro Start", null, null, null, 28, null
        );
        contextFallback = SettingCategory.invokeWithDefaultsItem(
            pictureinPicture,
            InputController.INSTANCE.getKeyFromCode(-1),
            "Toggle PiP Keybind",
            null,
            ClientGeneralSettingsActions::onPipToggleKeybind,
            null,
            null,
            52,
            null
        );
        showDebugLogHudDelegate = SettingCategory.invokeWithDefaults(
            debug, false, "Debug Log HUD", null, ClientGeneralSettingsActions::isAlphaHidden, null, 20, null
        );
        showRotationDebugHudDelegate = SettingCategory.invokeWithDefaults(
            debug,
            true,
            "Rotation Debug HUD",
            "Show the rotation debug HUD while a rotation is running.",
            ClientGeneralSettingsActions::isAlphaHidden,
            null,
            16,
            null
        );
        showPathfinderDebugHudDelegate = SettingCategory.invokeWithDefaults(
            debug,
            true,
            "Pathfinder Debug HUD",
            "Show the pathfinder debug HUD while a path is being walked.",
            ClientGeneralSettingsActions::isAlphaHidden,
            null,
            16,
            null
        );
        showCollectionDebugMessagesDelegate = SettingCategory.invokeWithDefaults(
            debug, false, "Show Collection Debug Messages", null, ClientGeneralSettingsActions::isDevHidden, null, 20, null
        );
        showNebulaBadgesDelegate = debug.createEnabled(
            true,
            "Show Nebula Badges",
            "Show a badge next to connected Nebula users' names.",
            ClientGeneralSettingsActions::isDevHidden,
            ClientGeneralSettingsActions::onNebulaBadgesChanged
        );
    }

    public final ConfigManager getClient() {
        return client;
    }

    public final boolean getShowIrc() {
        return (Boolean) showIrcSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public final DropdownSetting getNone() {
        return none;
    }

    public final ToggleSetting getDisableMainMenu() {
        return disableMainMenuSetting;
    }

    public final boolean getEnableBlur() {
        return (Boolean) enableBlurSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    public final ToggleSetting getCustomBackgroundEnabled() {
        return customBackgroundEnabledSetting;
    }

    public final boolean getCustomBackgroundEnabled2() {
        return (Boolean) customBackgroundEnabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    public final String getCustomBackgroundSource() {
        return (String) customBackgroundSourceDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    public final TextSetting getCustomBackgroundSource2() {
        return customBackgroundSourceDelegate;
    }

    public final Number getCustomBackgroundDim() {
        return (Number) customBackgroundDimSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    public final SliderSetting getCustomBackgroundDim2() {
        return customBackgroundDimSetting;
    }

    public final ToggleSetting getCustomBackgroundBlur() {
        return customBackgroundBlurDelegate;
    }

    public final boolean getCustomBackgroundBlur2() {
        return (Boolean) customBackgroundBlurDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    public final String getNotificationLinuxCommand() {
        return (String) notificationLinuxCommandSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
    }

    final int getGuiThemeIndex() {
        return ((Number) guiThemeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[11])).intValue();
    }

    final int getCustomThemeSelectionIndex() {
        return ((Number) customThemeSelectionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[13])).intValue();
    }

    public final boolean getDiscordRpc() {
        return (Boolean) discordRpcDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[15]);
    }

    public final Number getStatsInterval() {
        return (Number) statsIntervalDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
    }

    public final boolean getMouseUngrabOnMacroStart() {
        return (Boolean) mouseUngrabOnMacroStartDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[17]);
    }

    public final Number getPipWindowWidth() {
        return (Number) pipWindowWidthDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[19]);
    }

    public final void setPipWindowWidth(Number number) {
        pipWindowWidthDelegate.setValueDelegate(this, DELEGATED_PROPERTIES[19], number);
    }

    public final Number getPipWindowHeight() {
        return (Number) pipWindowHeightDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[20]);
    }

    public final void setPipWindowHeight(Number number) {
        pipWindowHeightDelegate.setValueDelegate(this, DELEGATED_PROPERTIES[20], number);
    }

    public final Number getPipWindowX() {
        return (Number) pipWindowXDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[21]);
    }

    public final void setPipWindowX(Number number) {
        pipWindowXDelegate.setValueDelegate(this, DELEGATED_PROPERTIES[21], number);
    }

    public final Number getPipWindowY() {
        return (Number) pipWindowYDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[22]);
    }

    public final void setPipWindowY(Number number) {
        pipWindowYDelegate.setValueDelegate(this, DELEGATED_PROPERTIES[22], number);
    }

    public final Number getPipInternalResolutionScale() {
        return (Number) pipInternalResolutionScaleDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[23]);
    }

    public final boolean getPipWindowScalable() {
        return (Boolean) pipWindowScalableDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[24]);
    }

    public final boolean getPipWindowTransparent() {
        return (Boolean) pipWindowTransparentDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[25]);
    }

    public final Number getPipWindowOpacity() {
        return (Number) pipWindowOpacityDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[26]);
    }

    public final boolean getPipWindowRemoveRoundCorners() {
        return (Boolean) pipWindowRemoveRoundCornersDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[27]);
    }

    public final boolean getPipEnableOnMacroStart() {
        return (Boolean) pipEnableOnMacroStartDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[28]);
    }

    public final boolean getShowDebugLogHud() {
        return (Boolean) showDebugLogHudDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[30]);
    }

    public final boolean getShowRotationDebugHud() {
        return (Boolean) showRotationDebugHudDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[31]);
    }

    public final boolean getShowPathfinderDebugHud() {
        return (Boolean) showPathfinderDebugHudDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[32]);
    }

    public final boolean getShowCollectionDebugMessages() {
        return (Boolean) showCollectionDebugMessagesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[33]);
    }

    public final boolean getShowNebulaBadges() {
        return (Boolean) showNebulaBadgesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[34]);
    }

    public final void updateState() {
        CustomBackgroundManager.INSTANCE.applyText(this.getCustomBackgroundSource());
    }

    public final void applyLabel(String label) {
        ClientGeneralSettingsActions.applyCustomThemeLabel(this, label);
    }

    public static void processClientGeneralSettings(ClientGeneralSettings settings, String label, int mask, Object marker) {
        if ((mask & 1) != 0) {
            label = null;
        }
        settings.applyLabel(label);
    }

    public final void runNativeAction() {
        ClientGeneralSettingsActions.initializeClientSettings(this);
    }
}
