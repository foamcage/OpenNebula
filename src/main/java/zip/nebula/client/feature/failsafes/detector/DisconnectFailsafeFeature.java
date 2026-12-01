package zip.nebula.client.feature.failsafes.detector;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.FailsafeEvents.FailsafeDisconnectEvent;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.mixins.gui.MixinDisconnectedScreen;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.FailsafesModule;
import zip.nebula.client.util.text.NebulaChatLogger;

import zip.nebula.client.feature.failsafes.FailsafeGeneralFeature;
public final class DisconnectFailsafeFeature implements FailsafeDetector, FeatureBase {
   public static final DisconnectFailsafeFeature INSTANCE = new DisconnectFailsafeFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final String DISCONNECT_LABEL = "Disconnect";
   public static final SettingCategory failsafeSetting = ConfigManager.getOrCreateCategoryWithDefaults(
      FailsafesModule.INSTANCE.getConfigManager(), INSTANCE.getFailsafeName() + " Failsafe", null, 2, null
   );
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Enabled", null, null, null, 28, null);
   public static boolean active;
   public static final Set entries;

   @Override
   public String getFailsafeName() {
      return DISCONNECT_LABEL;
   }




   @Override
   public void triggerFailsafe(Object obj) {
      Component component = (Component)obj;
      NebulaChatLogger.logText(this.getFailsafeName(), "Disconnect failsafe triggered");
      NebulaChatLogger.logText(this.getFailsafeName(), "Reason: " + component.getString());
      active = false;
      WarpFailsafeFeature.INSTANCE.resetDetector();
      if (!new FailsafeDisconnectEvent(component).postEvent()) {
         FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(this, 0, obj);
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (activeMacro != null) {
            MacroBase macroBase = activeMacro;
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macroBase, MacroLifecycleManager.Mode.ERROR);
         }
      }
   }



   @Override
   public void resetDetector() {
      active = false;
   }

   @Override
   public boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   @Override
   public SettingCategory getSettingCategory() {
      return failsafeSetting;
   }












   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(DisconnectFailsafeFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
      MacroInterruptType[] macroInterruptTypes = new MacroInterruptType[]{MacroInterruptType.SCHEDULER, MacroInterruptType.BANWAVE, MacroInterruptType.RECONNECT};
      entries = SetsKt.setOf(macroInterruptTypes);
   }

   public final void setActive(boolean flag) {
      active = flag;
   }


   @Subscribe
   private void onScreenOpenEvent(ScreenOpenEvent screenOpenEvent) {
      Screen screen = screenOpenEvent.getScreen();
      if (screen instanceof DisconnectedScreen) {
         DisconnectedScreen disconnectedScreen = (screen instanceof DisconnectedScreen ? (DisconnectedScreen)screen : null);
         Iterable iterable = entries;
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (!CollectionsKt.contains(iterable, activeMacro != null ? activeMacro.getPauseReason() : null)) {
            if (active) {
               active = false;
            } else {
               this.triggerFailsafe(((MixinDisconnectedScreen)disconnectedScreen).getDetails().reason());
            }
         }
      }
   }
}
