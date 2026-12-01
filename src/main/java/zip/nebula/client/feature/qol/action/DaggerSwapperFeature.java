package zip.nebula.client.feature.qol.action;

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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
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
import zip.nebula.client.core.ActionLockRegistry;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.slayer.core.HellionShieldManager;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.QolModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class DaggerSwapperFeature implements FeatureBase {
   public static final DaggerSwapperFeature INSTANCE = new DaggerSwapperFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory daggerSwapperCategory = ConfigManager.getOrCreateCategoryWithDefaults(QolModule.INSTANCE.getConfigManager(), "Dagger Swapper", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Dagger Swapper", null, null, null, 28, null);

   @Subscribe
   private void onStartAttack(ClickInteractionEvent.StartAttack startAttack) {
      if (this.getEnabled()) {
         if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRIMSON_ISLE) {
            if (MacroLifecycleManager.INSTANCE.getActiveMacro() == null) {
               if (!(MinecraftAccessor.getPlayer().getMainHandItem().getItem() instanceof BowItem)) {
                  HitResult hitResult = startAttack.getHitResult();
                  if (hitResult instanceof EntityHitResult) {
                     Entity entity = (hitResult instanceof EntityHitResult ? (EntityHitResult)hitResult : null).getEntity();
                     if (entity != null) {
                        Entity entity2 = entity;
                        HellionShieldManager.Contract contract = HellionShieldManager.INSTANCE.resolveEntitySecondary(entity2);
                        if (contract == null) {
                           return;
                        }

                        HellionShieldManager.Contract contract2 = contract;
                        if (Objects.equals(contract2, HellionShieldManager.Contract.Ready.INSTANCE)) {
                           return;
                        }

                        startAttack.cancel();
                        if (!HotbarSwapManager.INSTANCE.isState() && !ActionLockRegistry.INSTANCE.isAnyLockActive()) {
                           if (Objects.equals(contract2, HellionShieldManager.Contract.Toggle.INSTANCE)) {
                              HellionShieldManager.INSTANCE.isState();
                           } else if (contract2 instanceof HellionShieldManager.Contract.Swap) {
                              if (((HellionShieldManager.Contract.Swap)contract2).isLeaveToggle()) {
                                 HellionShieldManager.INSTANCE.isState();
                              }

                              HotbarSwapManager.invokeWithDefaults(
                                 HotbarSwapManager.INSTANCE, ((HellionShieldManager.Contract.Swap)contract2).getSlot(), false, null, 6, null
                              );
                           }

                           return;
                        }

                        return;
                     }
                  }
               }
            }
         }
      }
   }





   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   @Override
   public SettingCategory getSettingCategory() {
      return daggerSwapperCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(DaggerSwapperFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

}
