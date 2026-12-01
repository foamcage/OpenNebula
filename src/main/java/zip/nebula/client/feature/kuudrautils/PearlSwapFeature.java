package zip.nebula.client.feature.kuudrautils;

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
import net.minecraft.world.item.ItemStack;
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
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.combat.KuudraUtilsModule;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class PearlSwapFeature implements FeatureBase {
   public static final PearlSwapFeature INSTANCE = new PearlSwapFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory pearlSwapCategory = ConfigManager.getOrCreateCategoryWithDefaults(KuudraUtilsModule.INSTANCE.getConfigManager(), "Pearl Swap", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Pearl Swap on Crate Right Click", null, null, null, 28, null
   );

   public static final Unit updatePearlSwap() {
      InputController.INSTANCE.rightClick();
      return Unit.INSTANCE;
   }






   @Override
   public SettingCategory getSettingCategory() {
      return pearlSwapCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(PearlSwapFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

   @Subscribe
   private void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
      if (this.getEnabled() && MinecraftAccessor.getPlayer() != null && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.KUUDRAS_HOLLOW) {
         ItemStack mainHandItem = MinecraftAccessor.getPlayer().getMainHandItem();
         if (!mainHandItem.isEmpty() && Objects.equals(NebulaRuntime.parseTextSecondary(mainHandItem.getHoverName().getString()), "Elle's Supplies")) {
            String[] strs = new String[]{"Ender Pearl"};
            Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountExtra(strs);
            if (intVal != null) {
               int idx = intVal;
               startUseItem.cancel();
               HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, idx, false, ((kotlin.jvm.functions.Function0) PearlSwapFeature::updatePearlSwap), 2, null);
            }
         }
      }
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

}
