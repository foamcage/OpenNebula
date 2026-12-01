package zip.nebula.client.feature.qol.action;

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
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.Keybind;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.RawKeyEvent;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.mixins.accessor.AbstractContainerScreenAccessor;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.QolModule;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.npc.SkyBlockWikiNpcLookup;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class SlotClickerFeature implements FeatureBase {
   public static final SlotClickerFeature INSTANCE = new SlotClickerFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory slotClickerCategory = ConfigManager.getOrCreateCategoryWithDefaults(QolModule.INSTANCE.getConfigManager(), "Slot Clicker", null, 2, null);
   public static final KeybindSetting keybindSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputConstants.UNKNOWN, "Toggle Slot Clicker", "Hover over a slot before toggling", null, null, null, 56, null
   );
   public static final DropdownSetting buttonDelegate;
   public static boolean active;
   public static Integer count;
   public static final CooldownTimer TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(100, DurationUnit.MILLISECONDS));

   @Subscribe
   private void onRawKeyEvent(RawKeyEvent rawKeyEvent) {
      if (rawKeyEvent.getAction() == 1 || rawKeyEvent.getAction() == 2) {
         if (Keybind.invokeWithDefaults(this.getKeybind(), rawKeyEvent.getKey(), 0, 2, null)) {
            if (MinecraftAccessor.getInstance().gui.screen() != null && MinecraftAccessor.getInstance().gui.screen() instanceof ContainerScreen) {
               if (active) {
                  active = false;
                  NebulaChatLogger.processTextSecondary("Slot Clicker", "Disabled");
               } else {
                  ContainerScreen containerScreen = (ContainerScreen)MinecraftAccessor.getInstance().gui.screen();
                  double scaledXPos = MinecraftAccessor.getInstance().mouseHandler.getScaledXPos(MinecraftAccessor.getInstance().getWindow());
                  double scaledYPos = MinecraftAccessor.getInstance().mouseHandler.getScaledYPos(MinecraftAccessor.getInstance().getWindow());
                  Slot slot = this.findSlot(containerScreen, scaledXPos, scaledYPos);
                  if (slot == null) {
                     NebulaChatLogger.processTextSecondary("Slot Clicker", "You're not hovering over a slot");
                     return;
                  }

                  active = true;
                  count = slot.index;
                  NebulaChatLogger.processTextAlternate("Slot Clicker", "Enabled for slot " + count);
               }
            }
         }
      }
   }

   private Slot findSlot(ContainerScreen containerScreen, double doubleVal, double doubleVal2) {

      for (Slot slot : ((ChestMenu)containerScreen.getMenu()).slots) {
         if (slot.isActive() && this.canHandleContainerScreen(containerScreen, slot, doubleVal, doubleVal2)) {
            return slot;
         }
      }

      return null;
   }

   @Subscribe
   private void onScreenOpenEvent(ScreenOpenEvent screenOpenEvent) {
      if (active && (screenOpenEvent.getScreen() == null || !(screenOpenEvent.getScreen() instanceof ContainerScreen))) {
         active = false;
         NebulaChatLogger.processTextSecondary("Slot Clicker", "Disabled due to screen close");
      }
   }


   private Keybind getKeybind() {
      return (Keybind)keybindSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }




   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (active && TIMEOUT_DURATION.hasElapsed(true)) {
         SkyBlockMenuHelper.INSTANCE.updateCount(count, this.getButton(), this.getButton() == 2 ? ContainerInput.CLONE : ContainerInput.PICKUP);
      }
   }


   @Override
   public SettingCategory getSettingCategory() {
      return slotClickerCategory;
   }

   private int getButton() {
      return ((Number)buttonDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
   }









   private boolean canHandleContainerScreen(ContainerScreen containerScreen, int idx, int offset, int step, int cursor, double doubleVal, double doubleVal2) {
      int index = ((AbstractContainerScreenAccessor)containerScreen).nebulaClient$getLeftPos();
      int index2 = ((AbstractContainerScreenAccessor)containerScreen).nebulaClient$getTopPos();
      double value = doubleVal - (double)index;
      double value2 = doubleVal2 - (double)index2;
      return value >= (double)(idx - 1) && value < (double)(idx + step + 1) && value2 >= (double)(offset - 1) && value2 < (double)(offset + cursor + 1);
   }

   private boolean canHandleContainerScreen(ContainerScreen containerScreen, Slot slot, double doubleVal, double doubleVal2) {
      return this.canHandleContainerScreen(containerScreen, slot.x, slot.y, 16, 16, doubleVal, doubleVal2);
   }



   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(
            SlotClickerFeature.class, "keybind", "getKeybind()Lzip/nebula/client/config/setting/Keybind;", 0
         ),
         new PropertyReference1Impl(SlotClickerFeature.class, "button", "getButton()I", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Left", "Right", "Middle"};
      buttonDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Click Button", null, strs, null, null, 52, null);
   }

}
