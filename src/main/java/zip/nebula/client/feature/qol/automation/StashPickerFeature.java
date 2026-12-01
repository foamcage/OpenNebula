package zip.nebula.client.feature.qol.automation;

import com.mojang.blaze3d.platform.InputConstants;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.QolModule;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class StashPickerFeature implements FeatureBase {
   public static final StashPickerFeature INSTANCE = new StashPickerFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory stashPickerCategory = ConfigManager.getOrCreateCategoryWithDefaults(QolModule.INSTANCE.getConfigManager(), "Stash Picker", null, 2, null);
   public static final KeybindSetting toggleStashPickerSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputConstants.UNKNOWN, "Toggle Stash Picker", null, ((kotlin.jvm.functions.Function1) boolVal -> StashPickerFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static boolean active;
   public static final CooldownTimer TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(2137, DurationUnit.MILLISECONDS));

   public static final Unit resolveEnabled(boolean flag) {
      if (flag) {
         INSTANCE.updateActive();
      }

      return Unit.INSTANCE;
   }

   public static final void updateStashPicker() {
      SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (active && MinecraftAccessor.getPlayer() != null && MinecraftAccessor.getLevel() != null) {
         String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
         if (str.startsWith("You picked up all items from your material stash!")
            || str.startsWith("Your stash isn't holding any items or materials!")
            || str.startsWith("Couldn't unstash your material stash!")) {
            this.updateStashPickerSecondary();
         }
      }
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (active && MinecraftAccessor.getInstance().gui.screen() == null && TIMEOUT_DURATION.hasElapsed(true)) {
         NebulaChatLogger.valueWithDefaults("/pickupstash", false, 2, null);
      }
   }


   private void updateStashPickerSecondary() {
      if (active) {
         active = false;
         NebulaChatLogger.processTextSecondary("Stash Picker", "Disabled");
      }
   }




   private void updateStashPickerAlt() {
      if (MinecraftAccessor.getPlayer() != null && MinecraftAccessor.getLevel() != null) {
         active = true;
         NebulaChatLogger.processTextAlternate("Stash Picker", "Enabled");
         NebulaRuntime.processCompletionCallbackSecondary(((Runnable) StashPickerFeature::updateStashPicker));
         TickScheduler.COMPANION.getPostTickScheduler().scheduleDelayed(5, ((kotlin.jvm.functions.Function0) StashPickerFeature::resolvePickupstash));
      }
   }

   public final void updateActive() {
      if (active) {
         this.updateStashPickerSecondary();
      } else {
         this.updateStashPickerAlt();
      }
   }


   public static final Unit resolvePickupstash() {
      if (!active) {
         return Unit.INSTANCE;
      } else {
         NebulaChatLogger.valueWithDefaults("/pickupstash", false, 2, null);
         TIMEOUT_DURATION.reset();
         return Unit.INSTANCE;
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return stashPickerCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(
            StashPickerFeature.class, "keybind", "getKeybind()Lzip/nebula/client/config/setting/Keybind;", 0
         )
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateStashPickerSecondary();
   }

}
