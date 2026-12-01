package zip.nebula.client.feature.dungeonutils.qol;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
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
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;

public final class BonzoHelperFeature implements FeatureBase {
   public static final BonzoHelperFeature INSTANCE = new BonzoHelperFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory bonzoHelperCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Bonzo Helper", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Enable Bonzo Helper",
      "Briefly releases movement keys when right clicking with a Bonzo's Staff while on the ground.",
      null,
      ((kotlin.jvm.functions.Function1) boolVal -> BonzoHelperFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())),
      8,
      null
   );
   public static final SliderSetting releaseTicksSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      1,
      "Release Ticks",
      "How many ticks to release movement keys for each Bonzo's Staff use.",
      1,
      5,
      0,
      null,
      ((kotlin.jvm.functions.Function0) BonzoHelperFeature::shouldBonzoReady),
      null,
      352,
      null
   );
   public static int count;

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateCount();
   }





   private Number getReleaseTicks() {
      return (Number)releaseTicksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public static final boolean shouldBonzoReady() {
      return !INSTANCE.getEnabled();
   }


   @Override
   public SettingCategory getSettingCategory() {
      return bonzoHelperCategory;
   }











   @Subscribe(
      priority = Integer.MIN_VALUE
   )
   private void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
      if (!startUseItem.isCancelled() && this.getEnabled()) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            if (player2.onGround()
               && SkyBlockItemUtils.resolveText(player2.getMainHandItem()).contains("BONZO_STAFF")) {
               count = RangesKt.coerceIn(this.getReleaseTicks().intValue(), 1, 5);
               MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
            }
         }
      }
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(BonzoHelperFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(BonzoHelperFeature.class, "releaseTicks", "getReleaseTicks()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   @Subscribe(
      priority = Integer.MIN_VALUE
   )
   private void onStart(ClientTickEvent.Start start) {
      if (count != 0) {
         if (!this.getEnabled()) {
            this.updateCount();
         } else {
            MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
         }
      }
   }

   public static final Unit resolveEnabled(boolean flag) {
      if (!flag) {
         INSTANCE.updateCount();
      }

      return Unit.INSTANCE;
   }

   public final void updateCount() {
      if (count != 0) {
         count = 0;
         MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
      }
   }


   @Subscribe
   private void onEnd(ClientTickEvent.End end) {
      if (count != 0) {
         if (count == 1) {
            this.updateCount();
         } else {
            int idx = count;
            count = idx + -1;
         }
      }
   }
}
