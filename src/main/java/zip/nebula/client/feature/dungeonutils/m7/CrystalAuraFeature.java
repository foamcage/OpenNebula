package zip.nebula.client.feature.dungeonutils.m7;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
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
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;

import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
public final class CrystalAuraFeature implements FeatureBase {
   public static final CrystalAuraFeature INSTANCE = new CrystalAuraFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory crystalAuraCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Crystal Aura", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Crystal Aura", null, null, null, 28, null);
   public static final CooldownTimer TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(200, DurationUnit.MILLISECONDS));

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.getEnabled() && this.shouldAuraReady() && CooldownTimer.hasElapsedWithDefaults(TIMEOUT_DURATION, false, 1, null)) {
         Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
         double value = 4.0;
         AABB bounds = new AABB(
            eyePosition.x - value - (double)1,
            eyePosition.y - value - (double)1,
            eyePosition.z - value - (double)1,
            eyePosition.x + value + (double)1,
            eyePosition.y + value + (double)1,
            eyePosition.z + value + (double)1
         );
         Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
         Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, CrystalAuraFeature.SecondaryActionCallback.INSTANCE), new CrystalAuraFeature.ActionCallback(eyePosition, value));
         Iterator it = sequence2.iterator();
         Object obj;
         if (!it.hasNext()) {
            obj = null;
         } else {
            Object item = it.next();
            if (!it.hasNext()) {
               obj = item;
            } else {
               EndCrystal endCrystal = (EndCrystal)item;
               double distance = endCrystal.position().distanceTo(eyePosition);

               do {
                  Object item2 = it.next();
                  EndCrystal endCrystal2 = (EndCrystal)item2;
                  double distance2 = endCrystal2.position().distanceTo(eyePosition);
                  if (Double.compare(distance, distance2) > 0) {
                     item = item2;
                     distance = distance2;
                  }
               } while (it.hasNext());

               obj = item;
            }
         }

         obj = (EndCrystal)obj;
         if ((EndCrystal)obj != null) {
            EndCrystal endCrystal3 = (EndCrystal)obj;
            AABB boundingBox = endCrystal3.getBoundingBox();
            Optional optional = boundingBox.clip(eyePosition, boundingBox.getCenter());
            if (optional.isPresent()) {
               obj = optional.get();
            } else {
               obj = boundingBox.getCenter();
            }

            Vec3 vec = (Vec3)obj;
            if (!(vec.distanceTo(eyePosition) > 3.0)) {
               PlayerInteractionUtil.interactEntityDefault(new EntityHitResult(endCrystal3, vec), null, 2, null);
               TIMEOUT_DURATION.reset();
            }
         }
      }
   }


   private boolean shouldAuraReady() {
      if (DungeonBossPhaseTracker.INSTANCE.isActive() && DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()) {
         Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
         byte sizeDp = 7;
         if (secondaryUi != null && secondaryUi == sizeDp) {
            secondaryUi = DungeonBossPhaseTracker.INSTANCE.getAltUi();
            sizeDp = 1;
            if (secondaryUi != null && secondaryUi == sizeDp) {
               return true;
            }
         }
      }

      return false;
   }





   @Override
   public SettingCategory getSettingCategory() {
      return crystalAuraCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(CrystalAuraFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   public static final class ActionCallback implements Function1 {
      public final Vec3 position;
      public final double amount;

      public ActionCallback(Vec3 position2, double amount2) {
         this.position = position2;
         this.amount = amount2;
      }

      public final Boolean computeDistance(Entity entity) {
         return entity.position().distanceTo(this.position) < this.amount;
      }

      @Override
      public Object invoke(Object obj) {
         return this.computeDistance((Entity)obj);
      }
   }

   public static final class SecondaryActionCallback implements Function1 {
      public static final CrystalAuraFeature.SecondaryActionCallback INSTANCE = new CrystalAuraFeature.SecondaryActionCallback();

      public final Boolean resolveFlag(Object obj) {
         return obj instanceof EndCrystal;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlag(obj);
      }
   }
}
