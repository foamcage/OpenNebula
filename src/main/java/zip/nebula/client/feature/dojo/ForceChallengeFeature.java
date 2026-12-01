package zip.nebula.client.feature.dojo;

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
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.DojoModule;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class ForceChallengeFeature implements FeatureBase {
   public static final ForceChallengeFeature INSTANCE = new ForceChallengeFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory forceChallengeCategory = ConfigManager.getOrCreateCategoryWithDefaults(DojoModule.INSTANCE.getConfigManager(), "Force Challenge", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Auto Clicker", "Automatically clicks on good zombies in the force challenge, whilst hiding bad ones.", null, null, 24, null
   );
   public static final SliderSetting minCpsSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 9.0, "Min CPS", null, 5.0, 20.0, 0, null, null, null, 484, null
   );
   public static final SliderSetting maxCpsSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 13.0, "Max CPS", null, 5.0, 20.0, 0, null, null, null, 484, null
   );
   public static final InputController.CpsClicker consumerCallback = new InputController.CpsClicker(0, 0);

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private Number getMaxCps() {
      return (Number)maxCpsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }





   private void applyEntity(Entity entity) {
      if (!(entity.getY() <= -100.0)) {
         entity.setPos(entity.getX(), -100.0, entity.getZ());
         entity.setOldPosAndRot();
      }
   }

   private Number getMinCps() {
      return (Number)minCpsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }


   @Override
   public SettingCategory getSettingCategory() {
      return forceChallengeCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(ForceChallengeFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(ForceChallengeFeature.class, "minCps", "getMinCps()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(ForceChallengeFeature.class, "maxCps", "getMaxCps()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (MinecraftAccessor.getPlayer() != null
         && this.getEnabled()
         && DojoArenaState.INSTANCE.isEnabled()
         && DojoArenaState.INSTANCE.getDojoChallengeType() == DojoChallengeType.Force) {
         Vec3 vec = MinecraftAccessor.getPlayer().position();
         double value = 60.0;
         AABB bounds = new AABB(
            vec.x - value - (double)1,
            vec.y - value - (double)1,
            vec.z - value - (double)1,
            vec.x + value + (double)1,
            vec.y + value + (double)1,
            vec.z + value + (double)1
         );
         Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);

         for (Zombie zombie : ((Iterable<Zombie>)(KotlinResultUtils.iterable(SequencesKt.filter(SequencesKt.filter(sequence, ForceChallengeFeature.ConsumerCallback.INSTANCE), new ForceChallengeFeature.ConsumerCallbackPrimary(vec, value)))))) {
            if (Objects.equals(zombie.getItemBySlot(EquipmentSlot.HEAD).getItem(), Items.LEATHER_HELMET)) {
               this.applyEntity(zombie);
            }
         }

         vec = MinecraftAccessor.getPlayer().position();
         value = 60.0;
         bounds = new AABB(
            vec.x - value - (double)1,
            vec.y - value - (double)1,
            vec.z - value - (double)1,
            vec.x + value + (double)1,
            vec.y + value + (double)1,
            vec.z + value + (double)1
         );
         sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);

         for (ArmorStand armorStand : ((Iterable<ArmorStand>)(KotlinResultUtils.iterable(SequencesKt.filter(SequencesKt.filter(sequence, ForceChallengeFeature.ConsumerCallbackSecondary.INSTANCE), new ForceChallengeFeature.ConsumerCallbackFallback(vec, value)))))) {
            boolean matched;
            label61: {
               Component customName = armorStand.getCustomName();
               if (customName != null) {
                  String text = customName.getString();
                  if (text != null) {
                     matched = text.startsWith("-");
                     break label61;
                  }
               }

               matched = false;
            }

            if (matched) {
               this.applyEntity(armorStand);
            }
         }

         HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
         Entity entity = hitResult instanceof EntityHitResult
            ? (hitResult instanceof EntityHitResult ? (EntityHitResult)hitResult : null).getEntity()
            : null;
         if (!(entity instanceof Zombie)) {
            consumerCallback.reset();
         } else {
            int idx = this.getMinCps().intValue();
            consumerCallback.setMinCps(idx);
            consumerCallback.setMaxCps(Math.max(idx, this.getMaxCps().intValue()));
            consumerCallback.tickLeftClick();
         }
      } else {
         consumerCallback.reset();
      }
   }


   public static final class ConsumerCallback implements Function1 {
      public static final ForceChallengeFeature.ConsumerCallback INSTANCE = new ForceChallengeFeature.ConsumerCallback();

      public final Boolean resolveFlagForPayload(Object obj) {
         return obj instanceof Zombie;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForPayload(obj);
      }
   }

   public static final class ConsumerCallbackPrimary implements Function1 {
      public final Vec3 vec;
      public final double distance;

      public ConsumerCallbackPrimary(Vec3 vec2, double distance2) {
         this.vec = vec2;
         this.distance = distance2;
      }

      public final Boolean resolveFlagForEntity(Entity entity) {
         return entity.position().distanceTo(this.vec) < this.distance;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForEntity((Entity)obj);
      }
   }

   public static final class ConsumerCallbackSecondary implements Function1 {
      public static final ForceChallengeFeature.ConsumerCallbackSecondary INSTANCE = new ForceChallengeFeature.ConsumerCallbackSecondary();

      public final Boolean resolveFlagForPayload(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForPayload(obj);
      }
   }

   public static final class ConsumerCallbackFallback implements Function1 {
      public final Vec3 vec;
      public final double distance;

      public ConsumerCallbackFallback(Vec3 vec2, double distance2) {
         this.vec = vec2;
         this.distance = distance2;
      }

      public final Boolean resolveFlagForEntity(Entity entity) {
         return entity.position().distanceTo(this.vec) < this.distance;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForEntity((Entity)obj);
      }
   }
}
