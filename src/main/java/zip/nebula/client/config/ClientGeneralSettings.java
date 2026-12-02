package zip.nebula.client.config;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.bootstrap.ClientBootstrap;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ShutdownHookManager;
import zip.nebula.client.feature.visuals.NickProtectFormatter;
import zip.nebula.client.ui.screen.AltMainMenuScreen;
import zip.nebula.client.ui.screen.ClientGuiScreen;
import zip.nebula.client.ui.screen.core.ComposeScreen;
import zip.nebula.client.ui.screen.settings.CustomBackgroundManager;
import zip.nebula.client.ui.screen.PictureInPictureManager;
import zip.nebula.client.ui.screen.core.SpotlightScreen;
import zip.nebula.client.ui.theme.CustomThemeRepository;
import zip.nebula.client.ui.theme.SeasonalThemePreset;
import zip.nebula.client.ui.theme.ThemeEditorView;
import zip.nebula.client.ui.theme.UiThemeMode;
import zip.nebula.client.ui.theme.UiThemePreferences;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MouseUngrabController;

import zip.nebula.client.util.kotlin.ComposeStateUtils;
public final class ClientGeneralSettings {
   public static final ClientGeneralSettings INSTANCE = new ClientGeneralSettings();
   public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
         new PropertyReference1Impl(ClientGeneralSettings.class, "showIrc", "getShowIrc()Z", 0),
         new PropertyReference1Impl(ClientGeneralSettings.class, "asyncWindowEvents", "getAsyncWindowEvents()Z", 0),
         new PropertyReference1Impl(
            ClientGeneralSettings.class, "openGuiKeybind", "getOpenGuiKeybind()Lzip/nebula/client/config/setting/Keybind;", 0
         ),
         new PropertyReference1Impl(
            ClientGeneralSettings.class,
            "openSpotlightKeybind",
            "getOpenSpotlightKeybind()Lzip/nebula/client/config/setting/Keybind;",
            0
         ),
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
         new PropertyReference1Impl(
            ClientGeneralSettings.class,
            "mouseUngrabKeybind",
            "getMouseUngrabKeybind()Lzip/nebula/client/config/setting/Keybind;",
            0
         ),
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
         new PropertyReference1Impl(
            ClientGeneralSettings.class, "pipToggleKeybind", "getPipToggleKeybind()Lzip/nebula/client/config/setting/Keybind;", 0
         ),
         new PropertyReference1Impl(ClientGeneralSettings.class, "showDebugLogHud", "getShowDebugLogHud()Z", 0),
         new PropertyReference1Impl(ClientGeneralSettings.class, "showRotationDebugHud", "getShowRotationDebugHud()Z", 0),
         new PropertyReference1Impl(ClientGeneralSettings.class, "showPathfinderDebugHud", "getShowPathfinderDebugHud()Z", 0),
         new PropertyReference1Impl(ClientGeneralSettings.class, "showCollectionDebugMessages", "getShowCollectionDebugMessages()Z", 0),
         new PropertyReference1Impl(ClientGeneralSettings.class, "showNebulaBadges", "getShowNebulaBadges()Z", 0)
      };
   public static final ConfigManager client = new ConfigManager("Client");
   public static boolean ENABLED;
   public static final SettingCategory generalCategory = ConfigManager.getOrCreateCategoryWithDefaults(client, "General", null, 2, null);
   public static final ToggleSetting showIrcSetting = SettingCategory.invokeWithDefaults(
      generalCategory, true, "Show IRC Chat", "Show IRC messages in chat", null, null, 24, null
   );
   public static final ToggleSetting context = generalCategory.createEnabled(
      ClientBootstrap.isReadyExtra(),
      "Async Window Events",
      "Experimental: handles window events on their own thread so moving, resizing or a lagging game doesn't freeze the window. Requires restart after changing.",
      ((kotlin.jvm.functions.Function0) ClientGeneralSettings::isReadyPrimary),
      ((kotlin.jvm.functions.Function1) (_a0) -> { ClientBootstrap.processEnabledSecondary(((Boolean) _a0).booleanValue()); return kotlin.Unit.INSTANCE; })
   );
   public static final SettingCategory guiCategory = ConfigManager.getOrCreateCategoryWithDefaults(client, "GUI", null, 2, null);
   public static final KeybindSetting openGuiKeybindSetting = SettingCategory.invokeWithDefaultsItem(
      guiCategory,
      InputController.INSTANCE.getKeyFromCode(344),
      "Open GUI Keybind",
      "Keybind to open the client GUI",
      ((kotlin.jvm.functions.Function1) boolVal -> ClientGeneralSettings.onEnabledPrimary(((java.lang.Boolean) boolVal).booleanValue())),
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
      ((kotlin.jvm.functions.Function1) boolVal -> ClientGeneralSettings.onEnabledSecondary(((java.lang.Boolean) boolVal).booleanValue())),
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
      ((kotlin.jvm.functions.Function1) boolVal -> ClientGeneralSettings.onEnabledNext(((java.lang.Boolean) boolVal).booleanValue())),
      8,
      null
   );
   public static final TextSetting customBackgroundSourceDelegate = guiCategory.createText(
      "",
      "Custom Background Source",
      "Direct image/GIF URL, absolute file path, or path relative to .minecraft/Nebula",
      1024,
      ((kotlin.jvm.functions.Function0) ClientGeneralSettings::isInactiveExtra),
      ((kotlin.jvm.functions.Function1) str -> ClientGeneralSettings.onLabel((java.lang.String) str))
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
      ((kotlin.jvm.functions.Function0) ClientGeneralSettings::isInactivePrimary),
      ((kotlin.jvm.functions.Function1) number -> ClientGeneralSettings.onNumber((java.lang.Number) number)),
      64,
      null
   );
   public static final ToggleSetting customBackgroundBlurDelegate = guiCategory.createEnabled(
      true,
      "Custom Background Blur",
      "Blur the custom background on Nebula's main menu and splash using Minecraft's menu blur radius.",
      ((kotlin.jvm.functions.Function0) ClientGeneralSettings::isInactiveFallback),
      ((kotlin.jvm.functions.Function1) boolVal -> ClientGeneralSettings.onEnabled(((java.lang.Boolean) boolVal).booleanValue()))
   );
   public static final ActionSetting reloadCustomBackgroundSetting = SettingCategory.invokeWithDefaultsAlt(
      guiCategory,
      ((kotlin.jvm.functions.Function0) () -> { ((ClientGeneralSettings)(INSTANCE)).updateState(); return kotlin.Unit.INSTANCE; }),
      "Reload Custom Background",
      "Reloads the configured custom background source",
      null,
      ((kotlin.jvm.functions.Function0) ClientGeneralSettings::isInactive),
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
      ((kotlin.jvm.functions.Function0) ClientGeneralSettings::isReady),
      null,
      40,
      null
   );
   public static final SettingCategory themeCategory = ConfigManager.getOrCreateCategoryWithDefaults(client, "Theme", null, 2, null);
   public static final DropdownSetting guiThemeDelegate;
   public static final DropdownSetting nonePrimary;
   public static final DropdownSetting customThemeSelectionDelegate;
   public static final ActionSetting contextPrimary;
   public static final SettingCategory discordRPC;
   public static final ToggleSetting discordRpcDelegate;
   public static final SliderSetting statsIntervalDelegate;
   public static final SettingCategory mouseUngrab;
   public static final ToggleSetting mouseUngrabOnMacroStartDelegate;
   public static final KeybindSetting contextSecondary;
   public static final SettingCategory pictureinPicture;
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
   public static final SettingCategory debug;
   public static final ToggleSetting showDebugLogHudDelegate;
   public static final ToggleSetting showRotationDebugHudDelegate;
   public static final ToggleSetting showPathfinderDebugHudDelegate;
   public static final ToggleSetting showCollectionDebugMessagesDelegate;
   public static final ToggleSetting showNebulaBadgesDelegate;

   public final boolean getShowNebulaBadges() {
      return (Boolean)showNebulaBadgesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[34]);
   }

   public static final boolean isReady() {
      Integer index = NebulaRuntime.getIndex();
      byte sizeDp = 3;
      return index == null || index != sizeDp;
   }

   public final Number getCustomBackgroundDim() {
      return (Number)customBackgroundDimSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   public static final boolean isInactive() {
      return !INSTANCE.getCustomBackgroundEnabled2();
   }

   public static final Unit onNumber(Number number) {
      if (ENABLED) {
         CustomBackgroundManager.INSTANCE.applyNumber(number);
         client.saveConfig();
      }

      return Unit.INSTANCE;
   }

   public static final Unit onEnabled(boolean flag) {
      if (ENABLED) {
         CustomBackgroundManager.INSTANCE.applyEnabled(flag);
         client.saveConfig();
      }

      return Unit.INSTANCE;
   }

   private int getCustomThemeSelection() {
      return ((Number)customThemeSelectionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[13])).intValue();
   }

   public final void updateState() {
      CustomBackgroundManager.INSTANCE.applyText(this.getCustomBackgroundSource());
   }

   public final Number getPipWindowWidth() {
      return (Number)pipWindowWidthDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[19]);
   }

   public final ToggleSetting getCustomBackgroundBlur() {
      return customBackgroundBlurDelegate;
   }

   public final DropdownSetting getNone() {
      return none;
   }

   public final void applyLabel(String str) {
      CustomThemeRepository.INSTANCE.processTarget();
      customThemeSelectionDelegate.updateString(CustomThemeRepository.INSTANCE.getText());
      int idx;
      if (str != null) {
         String text2 = str;
         String[] text = customThemeSelectionDelegate.getText();
         int index = 0;
         int length = text.length;

         idx = -1;
         for (; index < length; index++) {

            String text3 = text[index];
            if (StringsKt.equals(text3, text2, true)) {
               idx = index;
               break;
            }

            }
      } else {
         idx = -1;
      }

      int index2 = idx;
      int index3;
      if (index2 >= 0) {
         index3 = index2;
      } else {
         int length2 = customThemeSelectionDelegate.getText().length;
         int customThemeSelection = this.getCustomThemeSelection();
         index3 = ((0 <= customThemeSelection) && (customThemeSelection < length2)) ? this.getCustomThemeSelection() : 0;
      }

      customThemeSelectionDelegate.setValue(Integer.valueOf(index3));
   }

   public final boolean getDiscordRpc() {
      return (Boolean)discordRpcDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[15]);
   }

   public final Number getPipWindowHeight() {
      return (Number)pipWindowHeightDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[20]);
   }

   public final void setPipWindowX(Number number) {
      pipWindowXDelegate.setValueDelegate(this, DELEGATED_PROPERTIES[21], number);
   }

   public final void setPipWindowY(Number number) {
      pipWindowYDelegate.setValueDelegate(this, DELEGATED_PROPERTIES[22], number);
   }

   public final boolean getPipWindowScalable() {
      return (Boolean)pipWindowScalableDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[24]);
   }

   public final String getCustomBackgroundSource() {
      return (String)customBackgroundSourceDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   public final Number getPipWindowX() {
      return (Number)pipWindowXDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[21]);
   }

   public final boolean getPipWindowRemoveRoundCorners() {
      return (Boolean)pipWindowRemoveRoundCornersDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[27]);
   }

   public final boolean getShowIrc() {
      return (Boolean)showIrcSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public final boolean getPipEnableOnMacroStart() {
      return (Boolean)pipEnableOnMacroStartDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[28]);
   }

   public final boolean getShowDebugLogHud() {
      return (Boolean)showDebugLogHudDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[30]);
   }

   public final boolean getEnableBlur() {
      return (Boolean)enableBlurSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   public final TextSetting getCustomBackgroundSource2() {
      return customBackgroundSourceDelegate;
   }

   public final Number getPipInternalResolutionScale() {
      return (Number)pipInternalResolutionScaleDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[23]);
   }

   public final boolean getMouseUngrabOnMacroStart() {
      return (Boolean)mouseUngrabOnMacroStartDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[17]);
   }

   public final boolean getPipWindowTransparent() {
      return (Boolean)pipWindowTransparentDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[25]);
   }

   public final Number getPipWindowOpacity() {
      return (Number)pipWindowOpacityDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[26]);
   }

   public static void processClientGeneralSettings(ClientGeneralSettings clientGeneralSettings, String str, int idx, Object obj) {
      if ((idx & 1) != 0) {
         str = null;
      }

      clientGeneralSettings.applyLabel(str);
   }

   public final boolean getShowRotationDebugHud() {
      return (Boolean)showRotationDebugHudDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[31]);
   }

   public final boolean getShowPathfinderDebugHud() {
      return (Boolean)showPathfinderDebugHudDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[32]);
   }

   public final boolean getShowCollectionDebugMessages() {
      return (Boolean)showCollectionDebugMessagesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[33]);
   }

   public static final boolean isReadyPrimary() {
      return !ClientBootstrap.isReadyAux();
   }

   public static final Unit onEnabledPrimary(boolean flag) {
      if (flag) {
         net.minecraft.client.gui.screens.Screen current = MinecraftAccessor.getInstance().gui.screen();
         if (current == null || current instanceof AltMainMenuScreen) {
            MinecraftAccessor.getInstance().gui.setScreen(ClientGuiScreen.INSTANCE);
         }
      }

      return Unit.INSTANCE;
   }

   public final ConfigManager getClient() {
      return client;
   }

   public static final Unit onEnabledSecondary(boolean flag) {
      if (flag && MinecraftAccessor.getInstance().gui.screen() == null) {
         MinecraftAccessor.getInstance().gui.setScreen(SpotlightScreen.INSTANCE);
      }

      return Unit.INSTANCE;
   }

   public final void setPipWindowWidth(Number number) {
      pipWindowWidthDelegate.setValueDelegate(this, DELEGATED_PROPERTIES[19], number);
   }

   public static final boolean isReadySecondary() {
      return true;
   }

   public final ToggleSetting getCustomBackgroundEnabled() {
      return customBackgroundEnabledSetting;
   }

   private int getGuiTheme() {
      return ((Number)guiThemeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[11])).intValue();
   }

   public final SliderSetting getCustomBackgroundDim2() {
      return customBackgroundDimSetting;
   }

   public final boolean getCustomBackgroundBlur2() {
      return (Boolean)customBackgroundBlurDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   public final Number getStatsInterval() {
      return (Number)statsIntervalDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
   }

   public final boolean getCustomBackgroundEnabled2() {
      return (Boolean)customBackgroundEnabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   public final String getNotificationLinuxCommand() {
      return (String)notificationLinuxCommandSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   public static final Unit onEnabledFallback(boolean flag) {
      if (flag && MinecraftAccessor.getInstance().gui.screen() == null) {
         PictureInPictureManager.INSTANCE.togglePip();
      }

      return Unit.INSTANCE;
   }

   public static final boolean isReadyFallback() {
      return true;
   }

   public static final boolean isReadyExtra() {
      return !NebulaClient.INSTANCE.isDevUser();
   }

   public static final Unit onEnabledExtra(boolean flag) {
      if (flag && MinecraftAccessor.getLevel() != null && MinecraftAccessor.getInstance().gui.screen() == null) {
         MouseUngrabController.INSTANCE.toggleUngrab();
      }

      return Unit.INSTANCE;
   }

   public static final boolean isInactivePrimary() {
      return !INSTANCE.getCustomBackgroundEnabled2();
   }

   public static final boolean isReadyAux() {
      return INSTANCE.getGuiTheme() != SeasonalThemePreset.Custom.ordinal();
   }

   public static final boolean isReadyNext() {
      return !NebulaClient.INSTANCE.isAlphaUser();
   }

   public static final Unit onNumberPrimary(Number number) {
      PictureInPictureManager.INSTANCE.refreshPipLayout();
      return Unit.INSTANCE;
   }

   public static final boolean isReadyAlt() {
      return !NebulaClient.INSTANCE.isAlphaUser();
   }

   public static final Unit onEnabledAux(boolean flag) {
      NickProtectFormatter.INSTANCE.applyEnabled(flag);
      return Unit.INSTANCE;
   }

   public static final Unit onEnabledNext(boolean flag) {
      if (ENABLED) {
         CustomBackgroundManager.INSTANCE.processEnabled(flag, INSTANCE.getCustomBackgroundSource());
         client.saveConfig();
      }

      return Unit.INSTANCE;
   }

   public static final String resolveOpenEditor() {
      return "Open Editor";
   }

   public static final boolean isReadyActive() {
      return true;
   }

   public static final boolean isInactiveSecondary() {
      return !INSTANCE.getPipWindowTransparent();
   }

   public static final Unit runCallback() {
      MinecraftAccessor.getInstance().gui.setScreen(ClientGeneralSettings.ThemeEditorScreen.INSTANCE);
      return Unit.INSTANCE;
   }

   public static final boolean isReadyCached() {
      return !NebulaClient.INSTANCE.isAlphaUser();
   }

   public static final Unit onLabel(String str) {
      if (ENABLED) {
         CustomBackgroundManager.INSTANCE.applyText(str);
         client.saveConfig();
      }

      return Unit.INSTANCE;
   }

   public static final boolean isReadyPending() {
      return !NebulaClient.INSTANCE.isDevUser();
   }

   public static final boolean isInactiveFallback() {
      return !INSTANCE.getCustomBackgroundEnabled2();
   }

   public final void setPipWindowHeight(Number number) {
      pipWindowHeightDelegate.setValueDelegate(this, DELEGATED_PROPERTIES[20], number);
   }

   static {
SettingCategory settingCategory = guiCategory;
      String[] strs = new String[]{"ANSI", "ISO"};
      none = SettingCategory.invokeWithDefaultsExtra(
         settingCategory, 0, "Bound Keys Layout", "The keyboard layout drawn in the Bound Keys tab", strs, ((kotlin.jvm.functions.Function0) ClientGeneralSettings::isReadySecondary), null, 32, null
      );
      settingCategory = themeCategory;
      int idx = SeasonalThemePreset.Default.ordinal();
      Iterable entries = SeasonalThemePreset.getEntries();
      String str = "Changes the client GUI color theme";
      String str2 = "GUI Theme";
      int index = idx;
      SettingCategory settingCategory2 = settingCategory;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));

      for (Object item : entries) {
         SeasonalThemePreset seasonalThemePreset = (SeasonalThemePreset)item;
         list.add(seasonalThemePreset.name());
      }

      List list2 = (List)list;
      Collection collection = list2;
      guiThemeDelegate = SettingCategory.invokeWithDefaultsExtra(
         settingCategory2, index, str2, str, (String[])collection.toArray(new String[0]), null, ((kotlin.jvm.functions.Function1) (_a0) -> { ((UiThemePreferences)(UiThemePreferences.INSTANCE)).applyCount(KotlinReflectBridge.unboxInt(_a0)); return kotlin.Unit.INSTANCE; }), 16, null
      );
      settingCategory = themeCategory;
      idx = UiThemeMode.Dark.ordinal();
      Iterable entries2 = UiThemeMode.getEntries();
      str = "Switches the client GUI between dark and light colors";
      str2 = "GUI Appearance";
      index = idx;
      settingCategory2 = settingCategory;
      list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries2, 10));

      for (Object item2 : entries2) {
         UiThemeMode uiThemeMode = (UiThemeMode)item2;
         list.add(uiThemeMode.name());
      }

      list2 = (List)list;
      Collection collection2 = list2;
      nonePrimary = SettingCategory.invokeWithDefaultsExtra(
         settingCategory2, index, str2, str, (String[])collection2.toArray(new String[0]), null, ((kotlin.jvm.functions.Function1) (_a0) -> { ((UiThemePreferences)(UiThemePreferences.INSTANCE)).applyCountPrimary(KotlinReflectBridge.unboxInt(_a0)); return kotlin.Unit.INSTANCE; }), 16, null
      );
      customThemeSelectionDelegate = themeCategory.createNone(
         0,
         "Custom Theme",
         "Selects a theme saved in Nebula/themes",
         CustomThemeRepository.INSTANCE.getText(),
         ((kotlin.jvm.functions.Function0) ClientGeneralSettings::isReadyAux),
         ((kotlin.jvm.functions.Function1) (_a0) -> { ((CustomThemeRepository)(CustomThemeRepository.INSTANCE)).applyCount(KotlinReflectBridge.unboxInt(_a0)); return kotlin.Unit.INSTANCE; })
      );
      contextPrimary = SettingCategory.invokeWithDefaultsAlt(
         themeCategory,
         ((kotlin.jvm.functions.Function0) ClientGeneralSettings::runCallback),
         "Custom Theme Editor",
         "Create and preview custom themes",
         ((kotlin.jvm.functions.Function0) ClientGeneralSettings::resolveOpenEditor),
         null,
         null,
         48,
         null
      );
      discordRPC = ConfigManager.getOrCreateCategoryWithDefaults(client, "Discord RPC", null, 2, null);
      discordRpcDelegate = SettingCategory.invokeWithDefaults(discordRPC, true, "Enable Nebula Discord RPC", null, null, null, 28, null);
      statsIntervalDelegate = SettingCategory.invokeWithDefaults(
         discordRPC, 30, "Interval between reoccurring stats", null, 1, 90, 0, DurationUnit.MINUTES, null, null, 420, null
      );
      mouseUngrab = ConfigManager.getOrCreateCategoryWithDefaults(client, "Mouse Ungrab", null, 2, null);
      mouseUngrabOnMacroStartDelegate = SettingCategory.invokeWithDefaults(mouseUngrab, true, "Ungrab Mouse on Macro Startup", null, null, null, 28, null);
      contextSecondary = SettingCategory.invokeWithDefaultsItem(
         mouseUngrab, InputController.INSTANCE.getKeyFromCode(-1), "Ungrab Mouse Keybind", null, ((kotlin.jvm.functions.Function1) boolVal -> ClientGeneralSettings.onEnabledExtra(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
      );
      pictureinPicture = ConfigManager.getOrCreateCategoryWithDefaults(client, "Picture in Picture", null, 2, null);
      pipWindowWidthDelegate = SettingCategory.invokeWithDefaults(pictureinPicture, 400, "Window Width", null, 200, 1920, 0, null, null, null, 484, null);
      pipWindowHeightDelegate = SettingCategory.invokeWithDefaults(pictureinPicture, 300, "Window Height", null, 150, 1080, 0, null, null, null, 484, null);
      pipWindowXDelegate = SettingCategory.invokeWithDefaults(
         pictureinPicture, -1000000, "Window X", null, -1000000, 1000000, 0, null, ((kotlin.jvm.functions.Function0) ClientGeneralSettings::isReadyActive), null, 356, null
      );
      pipWindowYDelegate = SettingCategory.invokeWithDefaults(
         pictureinPicture, -1000000, "Window Y", null, -1000000, 1000000, 0, null, ((kotlin.jvm.functions.Function0) ClientGeneralSettings::isReadyFallback), null, 356, null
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
         ((kotlin.jvm.functions.Function1) number -> ClientGeneralSettings.onNumberPrimary((java.lang.Number) number)),
         224,
         null
      );
      pipWindowScalableDelegate = SettingCategory.invokeWithDefaults(pictureinPicture, true, "Resizable", null, null, null, 28, null);
      pipWindowTransparentDelegate = SettingCategory.invokeWithDefaults(pictureinPicture, false, "Transparent", null, null, null, 28, null);
      pipWindowOpacityDelegate = SettingCategory.invokeWithDefaults(
         pictureinPicture, 200, "Opacity", null, 50, 255, 0, null, ((kotlin.jvm.functions.Function0) ClientGeneralSettings::isInactiveSecondary), null, 356, null
      );
      pipWindowRemoveRoundCornersDelegate = SettingCategory.invokeWithDefaults(pictureinPicture, false, "Remove Round Corners", null, null, null, 28, null);
      pipEnableOnMacroStartDelegate = SettingCategory.invokeWithDefaults(pictureinPicture, false, "Enable on Macro Start", null, null, null, 28, null);
      contextFallback = SettingCategory.invokeWithDefaultsItem(
         pictureinPicture, InputController.INSTANCE.getKeyFromCode(-1), "Toggle PiP Keybind", null, ((kotlin.jvm.functions.Function1) boolVal -> ClientGeneralSettings.onEnabledFallback(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
      );
      debug = ConfigManager.getOrCreateCategoryWithDefaults(client, "Debug", null, 2, null);
      showDebugLogHudDelegate = SettingCategory.invokeWithDefaults(debug, false, "Debug Log HUD", null, ((kotlin.jvm.functions.Function0) ClientGeneralSettings::isReadyAlt), null, 20, null);
      showRotationDebugHudDelegate = SettingCategory.invokeWithDefaults(
         debug,
         true,
         "Rotation Debug HUD",
         "Show the rotation debug HUD while a rotation is running.",
         ((kotlin.jvm.functions.Function0) ClientGeneralSettings::isReadyCached),
         null,
         16,
         null
      );
      showPathfinderDebugHudDelegate = SettingCategory.invokeWithDefaults(
         debug,
         true,
         "Pathfinder Debug HUD",
         "Show the pathfinder debug HUD while a path is being walked.",
         ((kotlin.jvm.functions.Function0) ClientGeneralSettings::isReadyNext),
         null,
         16,
         null
      );
      showCollectionDebugMessagesDelegate = SettingCategory.invokeWithDefaults(
         debug, false, "Show Collection Debug Messages", null, ((kotlin.jvm.functions.Function0) ClientGeneralSettings::isReadyPending), null, 20, null
      );
      showNebulaBadgesDelegate = debug.createEnabled(
         true,
         "Show Nebula Badges",
         "Show a badge next to connected Nebula users' names.",
         ((kotlin.jvm.functions.Function0) ClientGeneralSettings::isReadyExtra),
         ((kotlin.jvm.functions.Function1) boolVal -> ClientGeneralSettings.onEnabledAux(((java.lang.Boolean) boolVal).booleanValue()))
      );
   }

public static final boolean isInactiveExtra() {
      return !INSTANCE.getCustomBackgroundEnabled2();
   }

   public final ToggleSetting getDisableMainMenu() {
      return disableMainMenuSetting;
   }

   public final Number getPipWindowY() {
      return (Number)pipWindowYDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[22]);
   }

   public final void runNativeAction() {
      client.loadConfig();
      try {
         UiThemePreferences.INSTANCE.applyCount(this.getGuiTheme());
         UiThemePreferences.INSTANCE.applyCountPrimary(((Number) nonePrimary.getValue()).intValue());
         this.applyLabel(null);
      } catch (Throwable t) {
         NebulaClient.LOGGER.warn("Failed to apply saved theme preferences", t);
      }

      ENABLED = true;

      try {
         CustomBackgroundManager.INSTANCE.applyNumber(this.getCustomBackgroundDim());
         CustomBackgroundManager.INSTANCE.applyEnabled(this.getCustomBackgroundBlur2());
         CustomBackgroundManager.INSTANCE.processEnabled(this.getCustomBackgroundEnabled2(), this.getCustomBackgroundSource());
      } catch (Throwable t) {
         NebulaClient.LOGGER.warn("Failed to initialize custom background manager", t);
      }

      ShutdownHookManager.INSTANCE.registerShutdownHook(new ClientGeneralSettings.AsyncTask(null));
   }




   public static final class AsyncTask extends SuspendLambda implements Function1<Object, Object> {
      public int label;

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               CustomBackgroundManager.INSTANCE.processTarget();
               ClientGeneralSettings.INSTANCE.getClient().saveConfig();
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      public final Object executeAsync(Continuation continuation) {
         return ((ClientGeneralSettings.AsyncTask)this.create(continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj) {
         return this.executeAsync((Continuation)obj);
      }

      public AsyncTask(Continuation continuation) {
         super(1, continuation);
      }

      @Override
      public final Continuation create(Continuation continuation) {
         return new ClientGeneralSettings.AsyncTask(continuation);
      }
   }



   public final static class ThemeEditorScreen extends ComposeScreen {
      public static final ClientGeneralSettings.ThemeEditorScreen INSTANCE = new ClientGeneralSettings.ThemeEditorScreen();

      public ThemeEditorScreen() {
         super("theme-editor", true);
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      @Override
      public void renderContent(Composer composer2, int idx) {
         composer2 = composer2.startRestartGroup(2091018403);
         if (composer2.shouldExecute((idx & 1) != 0, idx & 1)) {
            Object remembered = ComposeStateUtils.remember(composer2, () -> (Function0) (ClientGeneralSettings.ThemeEditorScreen::runCallback));

            ThemeEditorView.renderSection((Function0)remembered, composer2, 6);
         } else {
            composer2.skipToGroupEnd();
         }

         ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
         if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ClientGeneralSettings.ThemeEditorScreen.composeContent(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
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

      public static final Unit runCallback() {
         MinecraftAccessor.getInstance().gui.setScreen(ClientGuiScreen.INSTANCE);
         return Unit.INSTANCE;
      }

      public static final Unit composeContent(ClientGeneralSettings.ThemeEditorScreen themeEditorScreen, int idx, Composer composer, int changed) {
         themeEditorScreen.renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
         return Unit.INSTANCE;
      }
   }
}
