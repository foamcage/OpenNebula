package zip.nebula.client.feature.debug;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.config.ConfigManager;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dev.DebugModule;

public final class TickLoggerFeature implements FeatureBase {
   public static final TickLoggerFeature INSTANCE = new TickLoggerFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory tickLoggerCategory = ConfigManager.getOrCreateCategoryWithDefaults(DebugModule.INSTANCE.getConfigManager(), "Tick Logger", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Enable Tick Logger", null, null, ((kotlin.jvm.functions.Function1) boolVal -> TickLoggerFeature.onEnabledPrimary(((java.lang.Boolean) boolVal).booleanValue())), 12, null
   );
   public static final ToggleSetting logGameSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Log Game Ticks", null, null, ((kotlin.jvm.functions.Function1) boolVal -> TickLoggerFeature.onEnabledSecondary(((java.lang.Boolean) boolVal).booleanValue())), 12, null
   );
   public static final ToggleSetting logClientSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Log Client Ticks", null, null, ((kotlin.jvm.functions.Function1) boolVal -> TickLoggerFeature.onEnabled(((java.lang.Boolean) boolVal).booleanValue())), 12, null
   );
   public static int tickCounter;
   public static int tickCounterPrimary;

   private void handleTickLogger(String str, String str2) {
      this.applyLabel(str);
      DebugLogStore.INSTANCE.resetDebug("TickLogger", str2);
   }

   public static final Unit onEnabled(boolean flag) {
      tickCounter = 0;
      return Unit.INSTANCE;
   }





   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.getEnabled() && this.getLogGame()) {
         int idx = tickCounterPrimary++;
         int index = tickCounterPrimary;
         long nowMs = System.currentTimeMillis();
         int index2 = index;
         this.handleTickLogger("Game tick ", "Game tick " + index2 + " start at " + nowMs);
      }
   }

   public static final Unit onEnabledPrimary(boolean flag) {
      tickCounter = 0;
      tickCounterPrimary = 0;
      return Unit.INSTANCE;
   }

   private void applyLabel(String str) {
      NebulaRuntime.processCompletionCallbackPrimary(((Runnable) () -> TickLoggerFeature.processLabel(str)));
   }


   @Override
   public SettingCategory getSettingCategory() {
      return tickLoggerCategory;
   }


   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }










   private boolean getLogClient() {
      return (Boolean)logClientSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(TickLoggerFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(TickLoggerFeature.class, "logGame", "getLogGame()Z", 0),
         new PropertyReference1Impl(TickLoggerFeature.class, "logClient", "getLogClient()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   @Subscribe
   private void onPre(MinecraftTickEvent.Pre pre) {
      if (this.getEnabled() && this.getLogClient()) {
         int idx = tickCounter++;
         int index = tickCounter;
         long nowMs = System.currentTimeMillis();
         int index2 = index;
         this.handleTickLogger("Client tick ", "Client tick " + index2 + " start at " + nowMs);
      }
   }

   private boolean getLogGame() {
      return (Boolean)logGameSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public static final Unit onEnabledSecondary(boolean flag) {
      tickCounterPrimary = 0;
      return Unit.INSTANCE;
   }


   public static final void processLabel(String str) {
      int idx = RangesKt.coerceAtLeast(DebugLogStore.INSTANCE.getObservableList().size() - 15, 0);
      int lastIndex = CollectionsKt.getLastIndex(DebugLogStore.INSTANCE.getObservableList());
      for (; lastIndex >= idx; lastIndex--) {
            if ((((DebugLogEntry)DebugLogStore.INSTANCE.getObservableList().get(lastIndex)).getMessage()).contains(str)) {
               DebugLogStore.INSTANCE.getObservableList().remove(lastIndex);
            }

                  }
   }
}
