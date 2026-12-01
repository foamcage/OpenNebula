package zip.nebula.client.feature.dungeonutils.qol;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MinMaxValue;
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
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class TerminatorClickerFeature implements FeatureBase {
   public static final TerminatorClickerFeature INSTANCE = new TerminatorClickerFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory terminatorClickerCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Terminator Clicker", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Terminator Clicker", "Left clicks while holding a Terminator and right click.", null, null, 24, null
   );
   public static final RangeSliderSetting cpsSetting = FeatureBase.minMaxSettingWithDefaults(INSTANCE, 10, 14, "CPS", null, 1, 20, 0, null, null, 456, null);
   public static final InputController.CpsClicker entry = new InputController.CpsClicker(0, 0);

   private boolean shouldClickerReady() {
      if (this.getEnabled() && !MacroLifecycleManager.INSTANCE.hasState() && MinecraftAccessor.getInstance().gui.screen() == null) {
         if (!InputController.INSTANCE.isMappingPhysicallyDown(MinecraftAccessor.getInstance().options.keyUse)) {
            return false;
         } else {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               ItemStack mainHandItem = player.getMainHandItem();
               if (mainHandItem != null) {
                  return Objects.equals(SkyBlockItemUtils.resolveText(mainHandItem), "TERMINATOR");
               }
            }

            return Objects.equals(null, "TERMINATOR");
         }
      } else {
         return false;
      }
   }


   private MinMaxValue getCps() {
      return (MinMaxValue)cpsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }





   @Override
   public SettingCategory getSettingCategory() {
      return terminatorClickerCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(TerminatorClickerFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(
            TerminatorClickerFeature.class, "cps", "getCps()Lzip/nebula/client/config/setting/MinMaxValue;", 0
         )
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   @Subscribe
   private void onPre(HandleKeybindsEvent.Pre pre) {
      if (!this.shouldClickerReady()) {
         entry.reset();
      } else {
         entry.setMinCps((int)this.getCps().getMin());
         entry.setMaxCps((int)this.getCps().getMax());
         entry.tickLeftClick();
      }
   }

}
