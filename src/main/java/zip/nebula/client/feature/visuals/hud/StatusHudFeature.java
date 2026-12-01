package zip.nebula.client.feature.visuals.hud;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.SettingsOwner;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.VisualsModule;
import zip.nebula.client.ui.hud.layout.HudLayout;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
public final class StatusHudFeature implements FeatureBase, SettingsOwner {
   public static final StatusHudFeature INSTANCE = new StatusHudFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory statusHudCategory = ConfigManager.getOrCreateCategoryWithDefaults(VisualsModule.INSTANCE.getConfigManager(), "Status HUD", null, 2, null);
   public static final HudLayout hudLayout = new HudLayout(0.5F, 0.005F, 0.5F);
   public static final HudPanelEntry status = new HudPanelEntry("Status", ((kotlin.jvm.functions.Function0) StatusHudFeature::isReady), hudLayout, StatusHudFeature.StatusHudComposables.INSTANCE.getFunction());
   public static final List items = CollectionsKt.listOf(status);
   public static final ToggleSetting showStatusHudSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Show Status HUD", "Display a status bar with client info, FPS, TPS, day, and server", null, null, 24, null
   );
   public static final ActionSetting resetPositionSetting = FeatureBase.buttonSettingWithDefaults(
      INSTANCE,
      ((kotlin.jvm.functions.Function0) StatusHudFeature::runCallback),
      "Reset Position",
      "Move the status bar back to the top center of the screen",
      ((kotlin.jvm.functions.Function0) StatusHudFeature::resolveReset),
      ((kotlin.jvm.functions.Function0) StatusHudFeature::isInactiveFallback),
      null,
      32,
      null
   );
   public static final MutableState uiState = ComposeStateUtils.mutableStateOf(true);
   public static final MutableState uiStatePrimary = ComposeStateUtils.mutableStateOf(true);
   public static final MutableState uiStateSecondary = ComposeStateUtils.mutableStateOf(true);
   public static final MutableState uiStateFallback = ComposeStateUtils.mutableStateOf(true);
   public static final MutableState uiStateExtra = ComposeStateUtils.mutableStateOf(true);
   public static final MutableState uiStateAux = ComposeStateUtils.mutableStateOf(false);
   public static final MutableState uiStateNext = ComposeStateUtils.mutableStateOf(true);
   public static final MutableState uiStateAlt = ComposeStateUtils.mutableStateOf(true);
   public static final MutableState uiStateActive = ComposeStateUtils.mutableStateOf(true);
   public static final MutableState uiStateCached = ComposeStateUtils.mutableStateOf(false);
   public static final ToggleSetting showBranch = INSTANCE.toggleSetting(
      true, "Show Branch", "Show client branch name", ((kotlin.jvm.functions.Function0) StatusHudFeature::isInactiveNext), ((kotlin.jvm.functions.Function1) boolVal -> StatusHudFeature.onEnabledActive(((java.lang.Boolean) boolVal).booleanValue()))
   );
   public static final ToggleSetting showVersion = INSTANCE.toggleSetting(
      true, "Show Version", "Show client version", ((kotlin.jvm.functions.Function0) StatusHudFeature::isInactiveAux), ((kotlin.jvm.functions.Function1) boolVal -> StatusHudFeature.onEnabledAux(((java.lang.Boolean) boolVal).booleanValue()))
   );
   public static final ToggleSetting showFPS = INSTANCE.toggleSetting(
      true, "Show FPS", "Show frames per second", ((kotlin.jvm.functions.Function0) StatusHudFeature::isInactiveCached), ((kotlin.jvm.functions.Function1) boolVal -> StatusHudFeature.onEnabledFallback(((java.lang.Boolean) boolVal).booleanValue()))
   );
   public static final ToggleSetting showTPS = INSTANCE.toggleSetting(
      true, "Show TPS", "Show server ticks per second", ((kotlin.jvm.functions.Function0) StatusHudFeature::isInactiveActive), ((kotlin.jvm.functions.Function1) boolVal -> StatusHudFeature.onEnabledPrimary(((java.lang.Boolean) boolVal).booleanValue()))
   );
   public static final ToggleSetting showDayDelegate = INSTANCE.toggleSetting(
      true, "Show Day", "Show the current Minecraft day", ((kotlin.jvm.functions.Function0) StatusHudFeature::isInactive), ((kotlin.jvm.functions.Function1) boolVal -> StatusHudFeature.onEnabledExtra(((java.lang.Boolean) boolVal).booleanValue()))
   );
   public static final ToggleSetting context = INSTANCE.toggleSetting(
      false,
      "Only in the crystal hollows",
      "Only show the day while in the Crystal Hollows",
      ((kotlin.jvm.functions.Function0) StatusHudFeature::isInactiveSecondary),
      ((kotlin.jvm.functions.Function1) boolVal -> StatusHudFeature.onEnabledNext(((java.lang.Boolean) boolVal).booleanValue()))
   );
   public static final ToggleSetting showServer = INSTANCE.toggleSetting(
      true, "Show Server", "Show current server address", ((kotlin.jvm.functions.Function0) StatusHudFeature::isInactiveAlt), ((kotlin.jvm.functions.Function1) boolVal -> StatusHudFeature.onEnabled(((java.lang.Boolean) boolVal).booleanValue()))
   );
   public static final ToggleSetting showPing = INSTANCE.toggleSetting(
      true, "Show Ping", "Show server ping", ((kotlin.jvm.functions.Function0) StatusHudFeature::isInactivePrimary), ((kotlin.jvm.functions.Function1) boolVal -> StatusHudFeature.onEnabledAlt(((java.lang.Boolean) boolVal).booleanValue()))
   );
   public static final ToggleSetting showBanwave = INSTANCE.toggleSetting(
      true, "Show Banwave", "Show active banwave status", ((kotlin.jvm.functions.Function0) StatusHudFeature::isInactiveExtra), ((kotlin.jvm.functions.Function1) boolVal -> StatusHudFeature.onEnabledSecondary(((java.lang.Boolean) boolVal).booleanValue()))
   );

   public final boolean isUiStateNext() {
      State state = uiStateNext;
      return (Boolean)state.getValue();
   }


   public static final boolean isInactive() {
      return !INSTANCE.getShowStatusHud();
   }

   public static final Unit onEnabled(boolean flag) {
      INSTANCE.setUiStateNext(flag);
      return Unit.INSTANCE;
   }

   public final void setUiStateActive(boolean flag) {
      MutableState state = uiStateActive;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }




   public static final Unit onEnabledPrimary(boolean flag) {
      INSTANCE.setUiStateFallback(flag);
      return Unit.INSTANCE;
   }

   public static final Unit onEnabledSecondary(boolean flag) {
      INSTANCE.setUiStateActive(flag);
      return Unit.INSTANCE;
   }

   public final void setUiStateAlt(boolean flag) {
      MutableState state = uiStateAlt;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }


   public static final boolean isInactivePrimary() {
      return !INSTANCE.getShowStatusHud();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return statusHudCategory;
   }







   public static final Unit onEnabledFallback(boolean flag) {
      INSTANCE.setUiStateSecondary(flag);
      return Unit.INSTANCE;
   }





   public static final boolean isInactiveSecondary() {
      return !INSTANCE.getShowStatusHud() || !INSTANCE.getShowDay();
   }

   @Override
   public List getFeatureSettings() {
      return items;
   }

   private boolean getShowDay() {
      return (Boolean)showDayDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   public static final String resolveReset() {
      return "Reset";
   }

   public final void setUiStateExtra(boolean flag) {
      MutableState state = uiStateExtra;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   public static final boolean isInactiveFallback() {
      return !INSTANCE.getShowStatusHud();
   }

   public static final Unit onEnabledExtra(boolean flag) {
      INSTANCE.setUiStateExtra(flag);
      return Unit.INSTANCE;
   }

   public static final Unit onEnabledAux(boolean flag) {
      INSTANCE.setUiStatePrimary(flag);
      return Unit.INSTANCE;
   }

   public final boolean isUiStateAux() {
      State state = uiStateAux;
      return (Boolean)state.getValue();
   }

   public final boolean isUiStateFallback() {
      State state = uiStateFallback;
      return (Boolean)state.getValue();
   }

   public static final boolean isInactiveExtra() {
      return !INSTANCE.getShowStatusHud();
   }

   public static final Unit onEnabledNext(boolean flag) {
      INSTANCE.setUiStateAux(flag);
      return Unit.INSTANCE;
   }

   public final boolean isUiState() {
      State state = uiState;
      return (Boolean)state.getValue();
   }

   public final void setUiStatePrimary(boolean flag) {
      MutableState state = uiStatePrimary;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   public final boolean isUiStateAlt() {
      State state = uiStateAlt;
      return (Boolean)state.getValue();
   }

   public final void setUiStateNext(boolean flag) {
      MutableState state = uiStateNext;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   public static final boolean isInactiveAux() {
      return !INSTANCE.getShowStatusHud();
   }

   public static final boolean isInactiveNext() {
      return !INSTANCE.getShowStatusHud();
   }

   public static final boolean isInactiveAlt() {
      return !INSTANCE.getShowStatusHud();
   }

   public final void setUiStateCached(boolean flag) {
      MutableState state = uiStateCached;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   public final void setUiState(boolean flag) {
      MutableState state = uiState;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   public static final Unit onEnabledAlt(boolean flag) {
      INSTANCE.setUiStateAlt(flag);
      return Unit.INSTANCE;
   }

   public static final Unit onEnabledActive(boolean flag) {
      INSTANCE.setUiState(flag);
      return Unit.INSTANCE;
   }

   public final void setUiStateFallback(boolean flag) {
      MutableState state = uiStateFallback;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   public final boolean isUiStatePrimary() {
      State state = uiStatePrimary;
      return (Boolean)state.getValue();
   }

   public final boolean getShowStatusHud() {
      return (Boolean)showStatusHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public final void setUiStateAux(boolean flag) {
      MutableState state = uiStateAux;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   public final boolean isUiStateCached() {
      State state = uiStateCached;
      return (Boolean)state.getValue();
   }

   public static final boolean isInactiveActive() {
      return !INSTANCE.getShowStatusHud();
   }

   public final boolean isUiStateSecondary() {
      State state = uiStateSecondary;
      return (Boolean)state.getValue();
   }

   public final boolean isUiStateExtra() {
      State state = uiStateExtra;
      return (Boolean)state.getValue();
   }

   public static final boolean isReady() {
      return INSTANCE.getShowStatusHud();
   }

   public static final Unit runCallback() {
      HudPanelEntry hudPanelEntry = status;
      HudLayout hudLayout2 = hudLayout;
      HudLayout state = status.getState();
      hudPanelEntry.updateState(
         HudLayout.copyWithDefaults(
            hudLayout2, 0.0F, 0.0F, 0.0F, 0.0F, state != null ? state.getScale() : hudLayout.getScale(), 0.0F, 0.0F, 111, null
         )
      );
      status.applyEnabled(false);
      return Unit.INSTANCE;
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(StatusHudFeature.class, "showStatusHud", "getShowStatusHud()Z", 0),
         new PropertyReference1Impl(StatusHudFeature.class, "resetPosition", "getResetPosition()Lkotlin/jvm/functions/Function0;", 0),
         new PropertyReference1Impl(StatusHudFeature.class, "showBranch", "getShowBranch()Z", 0),
         new PropertyReference1Impl(StatusHudFeature.class, "showVersion", "getShowVersion()Z", 0),
         new PropertyReference1Impl(StatusHudFeature.class, "showFps", "getShowFps()Z", 0),
         new PropertyReference1Impl(StatusHudFeature.class, "showTps", "getShowTps()Z", 0),
         new PropertyReference1Impl(StatusHudFeature.class, "showDay", "getShowDay()Z", 0),
         new PropertyReference1Impl(StatusHudFeature.class, "onlyInCrystalHollowsSetting", "getOnlyInCrystalHollowsSetting()Z", 0),
         new PropertyReference1Impl(StatusHudFeature.class, "showServer", "getShowServer()Z", 0),
         new PropertyReference1Impl(StatusHudFeature.class, "showPing", "getShowPing()Z", 0),
         new PropertyReference1Impl(StatusHudFeature.class, "showBanwave", "getShowBanwave()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   public final boolean isUiStateActive() {
      State state = uiStateActive;
      return (Boolean)state.getValue();
   }

   public static final boolean isInactiveCached() {
      return !INSTANCE.getShowStatusHud();
   }

   public final void setUiStateSecondary(boolean flag) {
      MutableState state = uiStateSecondary;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }


   public final static class StatusHudComposables {
      public static final StatusHudFeature.StatusHudComposables INSTANCE = new StatusHudFeature.StatusHudComposables();
      public static Function2 function = ComposableLambdaKt.composableLambdaInstance(797571379, false, ((kotlin.jvm.functions.Function2) (composer, number) -> StatusHudFeature.StatusHudComposables.composeContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit composeContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            StatusHudHost.renderSection(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getFunction() {
         return function;
      }
   }
}
