package zip.nebula.client.feature.rift.vampire;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.InventoryEvents.AutoItemUseEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class AutoTubaFeature implements FeatureBase {
   public static final AutoTubaFeature INSTANCE = new AutoTubaFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory autoTubaCategory = ConfigManager.getOrCreateCategoryWithDefaults(RiftModule.INSTANCE.getConfigManager(), "Auto Tuba", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Auto Tuba", "Automatically uses the Tuba item from the hotbar periodically", null, null, 24, null
   );
   public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(25, DurationUnit.SECONDS));
   public static boolean active;





   @Subscribe
   private void onPauseChanged(MacroLifecycleEvent.PauseChanged pauseChanged) {
      if (pauseChanged.getPreviousReason() == MacroInterruptType.TUBA) {
         active = false;
         HotbarSlotStack.INSTANCE.setENABLED(false);
      }
   }


   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      timeoutTimer.reset();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return autoTubaCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(AutoTubaFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

   public static final Unit handleAutoTuba(boolean flag) {
      if (!active) {
         return Unit.INSTANCE;
      } else {
         if (flag) {
            InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyAttack);
         }

         active = false;
         HotbarSlotStack.INSTANCE.setENABLED(false);
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (activeMacro != null) {
            activeMacro.unpause(MacroInterruptType.TUBA);
         }

         return Unit.INSTANCE;
      }
   }

   public static final Unit handleAutoTuba(int idx, boolean flag) {
      if (!active) {
         return Unit.INSTANCE;
      } else {
         InputController.INSTANCE.rightClick();
         HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, idx, false, ((kotlin.jvm.functions.Function0) () -> AutoTubaFeature.handleAutoTuba(flag)), 2, null);
         return Unit.INSTANCE;
      }
   }


   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.getEnabled() && !active && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT && !HotbarSwapManager.INSTANCE.isState()) {
         if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
            String[] strs = new String[]{"Tuba"};
            Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountExtra(strs);
            if (intVal != null) {
               int idx = intVal;
               if (new AutoItemUseEvent(MinecraftAccessor.getPlayer().getInventory().getItem(idx), AutoItemUseEvent.Source.AUTO_TUBA).postEvent()) {
                  timeoutTimer.rewindByDuration(AutoItemUseEvent.COMPANION.getDefaultRetryDelay());
               } else if (MinecraftAccessor.getInstance().gui.screen() == null) {
                  timeoutTimer.reset();
                  MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
                  if (activeMacro != null) {
                     MacroBase macroBase = activeMacro;
                     if (macroBase.isPaused() || !macroBase.shouldReturnBack()) {
                        return;
                     }

                     macroBase.pause(MacroInterruptType.TUBA);
                  }

                  active = true;
                  HotbarSlotStack.INSTANCE.setENABLED(true);
                  int selectedSlot = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
                  boolean isDown = MinecraftAccessor.getInstance().options.keyAttack.isDown();
                  InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
                  HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, idx, false, ((kotlin.jvm.functions.Function0) () -> AutoTubaFeature.handleAutoTuba(selectedSlot, isDown)), 2, null);
               }
            }
         }
      }
   }
}
