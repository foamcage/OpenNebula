package zip.nebula.client.feature.dojo;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.zombie.Zombie;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientCameraTickEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.DojoModule;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class ControlChallengeFeature implements FeatureBase {
   public static final ControlChallengeFeature INSTANCE = new ControlChallengeFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory controlChallengeCategory = ConfigManager.getOrCreateCategoryWithDefaults(DojoModule.INSTANCE.getConfigManager(), "Control Challenge", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      true,
      "Aimbot",
      "Keeps your view on the Control skeleton where the server will grade it, from its rail, its speed and your measured lag.",
      null,
      null,
      24,
      null
   );
   public static final ToggleSetting autoCenterSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Auto Center", "Returns to the center block after knockback.", null, null, 24, null
   );
   public static final ToggleSetting zombieDefenseSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Zombie Defense", "Hits zombies in reach between the grades that score.", null, null, 24, null
   );
   public static final SliderSetting rotSpeedSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 0.05, "Rotation Speed", null, 0.01, 1.0, 2, null, null, null, 452, null
   );
   public static final KeybindSetting pauseKeySetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE,
      InputController.INSTANCE.getKeyFromCode(-1),
      "Pause Key",
      "Press to pause/resume all Control challenge automation.",
      ((kotlin.jvm.functions.Function1) boolVal -> ControlChallengeFeature.onEnabled(((java.lang.Boolean) boolVal).booleanValue())),
      null,
      null,
      48,
      null
   );
   public static boolean enabled;
   public static Zombie zombie;
   public static final Map lookupMap = new LinkedHashMap();
   public static RotationHandle context;
   public static RotationHandle contextPrimary;
   public static RotationHandle contextSecondary;
   public static boolean ENABLED;
   public static boolean enabledPrimary;

   private void updateState() {
      this.updateStateExtra();
      if (context != null) {
         context.processTarget();
      }

      context = null;
      this.updateStateAux();
      if (contextSecondary != null) {
         contextSecondary.processTarget();
      }

      contextSecondary = null;
      zombie = null;
      lookupMap.clear();
      ControlScoreTickTracker.INSTANCE.setEnabled(false);
      enabled = false;
   }

   @Subscribe(
      priority = 100
   )
   private void onClientCameraTickEvent(ClientCameraTickEvent clientCameraTickEvent) {
      if (ControlScoreTickTracker.INSTANCE.isEnabled()) {
         this.updateStatePrimary();
      }
   }


   private void updateStatePrimary() {
      double value = ControlSkeletonTracker.INSTANCE.getDistance() + ControlScoreTickTracker.INSTANCE.getDistance();
      Vec3 vec = ControlSkeletonTracker.INSTANCE.resolveVecForDistancePrimary(value);
      if (vec == null) {
         this.updateStateAux();
      } else {
         Vec3 vec2 = vec;
         contextPrimary = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new PositionAim(vec2, 0.8),
            new AimSettings(this.getRotSpeed().doubleValue()),
            false,
            4,
            null
         );
      }
   }


   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }



   private void updateStateSecondary() {
      if (zombie != null) {
         zombie = null;
         if (context != null) {
            context.processTarget();
         }

         context = null;
      }
   }

   private Number getRotSpeed() {
      return (Number)rotSpeedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }


   private boolean getZombieDefense() {
      return (Boolean)zombieDefenseSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return controlChallengeCategory;
   }





   private void updateStateFallback() {
      if (contextSecondary == null) {
         this.updateState();
         enabled = true;
         NebulaChatLogger.logText(
            "Control", DojoArenaState.INSTANCE.getCount() + " points reach " + DojoArenaState.INSTANCE.getIndex() + ", looking away to end the test"
         );
         contextSecondary = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new ViewAim(new Rotation(MinecraftAccessor.getPlayer().getYRot(), -80.0F)),
            new AimSettings(this.getRotSpeed().doubleValue()),
            false,
            4,
            null
         );
      }
   }







   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(ControlChallengeFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(ControlChallengeFeature.class, "autoCenter", "getAutoCenter()Z", 0),
         new PropertyReference1Impl(ControlChallengeFeature.class, "zombieDefense", "getZombieDefense()Z", 0),
         new PropertyReference1Impl(ControlChallengeFeature.class, "rotSpeed", "getRotSpeed()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(
            ControlChallengeFeature.class, "pauseKey", "getPauseKey()Lzip/nebula/client/config/setting/Keybind;", 0
         )
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   public static final boolean matchesZombie(Zombie zombie2) {
      return zombie2.isAlive() && zombie2.isAttackable();
   }

   public static final Unit onEnabled(boolean flag) {
      if (flag) {
         ENABLED = !ENABLED;
         INSTANCE.updateState();
         NebulaChatLogger.processTextAlternate("Control automation " + (ENABLED ? "paused" : "resumed"));
      }

      return Unit.INSTANCE;
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (!ENABLED && ControlSkeletonTracker.INSTANCE.isEnabled()) {
         if (DojoArenaState.INSTANCE.isReady()) {
            this.updateStateFallback();
         } else {
            enabled = true;
            if (this.getAutoCenter()) {
               this.updateStateNext();
            } else {
               this.updateStateExtra();
            }

            boolean flag = this.getZombieDefense() && this.isReady();
            if (!this.getZombieDefense()) {
               this.updateStateSecondary();
            }

            ControlScoreTickTracker.INSTANCE.setEnabled(this.getEnabled() && !flag);
            if (!this.getEnabled() && !flag) {
               this.updateStateAux();
            }
         }
      } else {
         if (enabled) {
            this.updateState();
         }
      }
   }

   private void updateStateExtra() {
      if (enabledPrimary) {
         MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
         enabledPrimary = false;
      }
   }

   private void updateStateAux() {
      if (contextPrimary != null) {
         contextPrimary.processTarget();
      }

      contextPrimary = null;
   }

   private boolean isReady() {
      Vec3 vec = MinecraftAccessor.getPlayer().position();
      double value = 8.0;
      boolean flag = false;
      AABB bounds = new AABB(
         vec.x - value - (double)1,
         vec.y - value - (double)1,
         vec.z - value - (double)1,
         vec.x + value + (double)1,
         vec.y + value + (double)1,
         vec.z + value + (double)1
      );
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
      List list = SequencesKt.toList(
         SequencesKt.filter(
            SequencesKt.filter(SequencesKt.filter(sequence, ControlChallengeFeature.ConsumerCallbackPrimary.INSTANCE), new ControlChallengeFeature.ConsumerCallback(vec, value)),
            ((kotlin.jvm.functions.Function1) zombie -> ControlChallengeFeature.matchesZombie((Zombie) zombie))
         )
      );
      Iterable iterable = list;
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         Zombie zombie2 = (Zombie)item;
         Integer intVal = (Integer)lookupMap.get(zombie2.getUUID());
         boolean matched;
         if (intVal != null) {
            int idx = intVal;
            boolean matched2 = MinecraftAccessor.getPlayer().tickCount - idx >= 5
               && zombie2.onGround()
               && MinecraftAccessor.getPlayer().isWithinEntityInteractionRange(zombie2, 0.0);
            if (matched2) {
               lookupMap.remove(zombie2.getUUID());
            }

            matched = matched2;
         } else {
            matched = true;
         }

         if (matched) {
            list2.add(item);
         }
      }

      List list3 = (List)list2;
      Zombie zombie3;
      if (zombie != null) {
         Zombie zombie4 = zombie;
         zombie3 = !zombie4.isRemoved() && zombie4.isAlive() && !lookupMap.containsKey(zombie4.getUUID()) ? zombie4 : null;
      } else {
         zombie3 = null;
      }

      Zombie zombie5 = zombie3;
      if (zombie5 == null && zombie != null) {
         this.updateStateSecondary();
      }

      zombie3 = zombie5;
      if (zombie5 == null) {
         Iterable iterable2 = list3;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         Iterator it = iterable2.iterator();
         if (!it.hasNext()) {
            zombie3 = null;
         } else {
            Object obj = it.next();
            if (!it.hasNext()) {
               zombie3 = (Zombie)obj;
            } else {
               Entity entity = (Entity)obj;
               float distance2 = player.distanceTo(entity);

               do {
                  Object item2 = it.next();
                  Entity entity2 = (Entity)item2;
                  float distance3 = player.distanceTo(entity2);
                  if (Float.compare(distance2, distance3) > 0) {
                     obj = item2;
                     distance2 = distance3;
                  }
               } while (it.hasNext());

               zombie3 = (Zombie)obj;
            }
         }

      }

      Zombie zombie6 = zombie3;
      if (zombie6 == null) {
         this.updateStateSecondary();
         return false;
      } else {
         zombie = zombie6;
         flag = MinecraftAccessor.getPlayer().isWithinEntityInteractionRange(zombie6, 0.0);
         boolean hasLineOfSight = MinecraftAccessor.getPlayer().hasLineOfSight(zombie6);
         if (flag && hasLineOfSight) {
            Integer index = ControlScoreTickTracker.INSTANCE.getIndex();
            boolean matched3 = (double)MinecraftAccessor.getPlayer().distanceTo(zombie6) <= 1.5;
            if (!matched3 && index != null && index < 10) {
               return false;
            } else {
               context = RotationController.invokeWithDefaults(
                  RotationController.INSTANCE,
                  new EntityAim(zombie6, MinecraftAccessor.getPlayer().entityInteractionRange()),
                  new AimSettings(this.getRotSpeed().doubleValue()),
                  false,
                  4,
                  null
               );
               HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
               Entity entity3 = hitResult instanceof EntityHitResult
                  ? (hitResult instanceof EntityHitResult ? (EntityHitResult)hitResult : null).getEntity()
                  : null;
               if (entity3 != zombie6) {
                  return true;
               } else {
                  InputController.INSTANCE.leftClick();
                  lookupMap.put(zombie6.getUUID(), MinecraftAccessor.getPlayer().tickCount);
                  this.updateStateSecondary();
                  return true;
               }
            }
         } else {
            return false;
         }
      }
   }

   private boolean getAutoCenter() {
      return (Boolean)autoCenterSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }


   private void updateStateNext() {
      Vec3 vec = ControlAimPredictor.INSTANCE.getVec();
      double horizDist = WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), vec);
      if (Math.abs(MinecraftAccessor.getPlayer().getY() - vec.y) > 3.0) {
         this.updateStateExtra();
      } else if (horizDist <= (enabledPrimary ? 0.35 : 0.75)) {
         this.updateStateExtra();
      } else {
         enabledPrimary = true;
         float yaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec, null, 2, null).getYaw();
         MovementController.moveAlongYawDefault(MovementController.INSTANCE, yaw, MinecraftAccessor.getPlayer().getYRot(), false, false, false, 12, null);
      }
   }

   public static final class ConsumerCallback implements Function1 {
      public final Vec3 vec;
      public final double distance;

      public ConsumerCallback(Vec3 vec2, double distance2) {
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

   public static final class ConsumerCallbackPrimary implements Function1 {
      public static final ControlChallengeFeature.ConsumerCallbackPrimary INSTANCE = new ControlChallengeFeature.ConsumerCallbackPrimary();

      public final Boolean resolveFlagForPayload(Object obj) {
         return obj instanceof Zombie;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForPayload(obj);
      }
   }
}
