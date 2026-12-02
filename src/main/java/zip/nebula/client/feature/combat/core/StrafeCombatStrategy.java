package zip.nebula.client.feature.combat.core;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.search.EntityFollowGoal;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
public class StrafeCombatStrategy extends CombatStrategy {
   public final StrafeCombatStrategy.FlayWeaponSettings nestedState;
   public final double distance;
   public final double primaryDistance;
   public final double secondaryDistance;
   public final double alternateDistance;
   public final InputController.CpsClicker primaryNestedState;
   public EntityFollowGoal clientClass;
   public List items;
   public int count;
   public boolean enabled;

   public static final Vec3 createPosition(LivingEntity livingEntity, double doubleVal, int idx) {
      double value = (Math.PI * 2) * (double)idx / (double)24;
      return new Vec3(livingEntity.position().x + doubleVal * Math.cos(value), livingEntity.position().y, livingEntity.position().z + doubleVal * Math.sin(value));
   }

   public static final Double resolveValue(double doubleVal, double doubleVal2) {
      return doubleVal2 + doubleVal;
   }

   public static final boolean isStrafeCombatStrategy(StrafeCombatStrategy strafeCombatStrategy, Vec3 vec) {
      return !strafeCombatStrategy.isPositionBlacklisted(vec);
   }

   public static final Vec3 resolvePositionAlt(StrafeCombatStrategy strafeCombatStrategy, Vec3 vec) {
      return strafeCombatStrategy.resolveStandPosition(vec);
   }

   @Override
   public void beginEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
      LivingEntity livingEntity2;
      label108: {
         this.items = combatSettings.getBlacklistedAreas();
         livingEntity2 = combatTarget.getTargetEntity();
         Vec3 vec = MinecraftAccessor.getPlayer().position();
         double distance2 = vec.distanceTo(livingEntity2.position());
         if (this.clientClass != null && Objects.equals(this.clientClass.getEntity(), livingEntity2)) {
            Vec3 vec2 = this.computePreferredOrbitPoint(livingEntity2);
            boolean flag;
            if (vec2 != null) {
               Vec3 vec3 = vec2;
               flag = !Objects.equals(vec3, this.clientClass.getTargetPosition());
            } else {
               flag = false;
            }

            if (!flag) {
               break label108;
            }
         }

         this.clientClass = this.createEntityFollowGoal(livingEntity2, ((kotlin.jvm.functions.Function1) livingEntity -> StrafeCombatStrategy.resolvePositionExtra(this, (LivingEntity) livingEntity)));
      }

      boolean isPosition = JumpTrajectorySimulator.INSTANCE
         .isPosition(
            MinecraftAccessor.getPlayer().getEyePosition(),
            Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, this.resolvePosition(livingEntity2), null, 2, null)
         );
      if (isPosition) {
         this.enabled = true;
      }

      if (hasStrafeCombatStrategy(this, livingEntity2, null, false, 6, null)) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         this.enabled = false;
         this.count = 0;
         MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
         this.processPosition(this.resolvePosition(livingEntity2), combatSettings);
      } else {
         Rotation rotation = Rotation.Companion.invokeWithDefaultsSecondary(
            Rotation.COMPANION, FlamingFlayController.INSTANCE.resolvePosition(livingEntity2, MinecraftAccessor.getPlayer().getEyePosition()), null, 2, null
         );
         boolean matched = FlamingFlayController.INSTANCE
               .canHandlePosition(
                  MinecraftAccessor.getPlayer().getEyePosition(),
                  rotation,
                  livingEntity2.getBoundingBox(),
                  FlamingFlayController.INSTANCE.getBiHandler(),
                  livingEntity2.getBoundingBox()
               )
            && !this.isPosition(MinecraftAccessor.getPlayer().getEyePosition(), rotation, livingEntity2);
         if (matched) {
            this.processPosition(this.resolvePosition(livingEntity2), combatSettings);
         }

         if (combatSettings.isNoWalking()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            if (!matched) {
               Runnable failCallback = combatSettings.getFailCallback();
               if (failCallback != null) {
                  failCallback.run();
               }
            }
         } else if (this.enabled) {
            SpatialTarget clientClass2 = this.clientClass;
            PathfindingEngine.Settings pathfindingSettings = combatSettings.getPathfindingSettings();
            WalkSettings walkSettings = WalkSettings.copyWithDefaults(
               combatSettings.getPathfindingSettings().getWalk(), null, false, null, false, false, matched, null, null, false, 0.0, null, 2015, null
            );
            Runnable task = () -> StrafeCombatStrategy.processTarget(combatSettings);
            PathfindingEngine.handlePathfindingEngineAlt(
               PathfindingEngine.INSTANCE,
               clientClass2,
               null,
               PathfindingEngine.Settings.copyWithDefaults(
                  pathfindingSettings,
                  task,
                  ((kotlin.jvm.functions.Function1) str -> StrafeCombatStrategy.resolveStrafeCombatStrategy(this, combatSettings, (java.lang.String) str)),
                  null,
                  1.5,
                  null,
                  null,
                  0.0,
                  false,
                  0L,
                  walkSettings,
                  null,
                  null,
                  null,
                  null,
                  null,
                  null,
                  false,
                  130548,
                  null
               ),
               null,
               10,
               null
            );
         } else {
            Vec3 vec4;
            label89: {
               if (this.clientClass != null) {
                  vec4 = this.clientClass.getTargetPosition();
                  if (vec4 != null) {
                     break label89;
                  }
               }

               vec4 = livingEntity2.position();
            }

            Vec3 vec5 = vec4;
            float yaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec5, null, 2, null).getYaw();
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            MovementController.moveAlongYawDefault(MovementController.INSTANCE, yaw, MinecraftAccessor.getPlayer().getYRot(), false, false, true, 12, null);
            if (MinecraftAccessor.getPlayer().horizontalCollision) {
               int idx = this.count++;
            } else {
               this.count = 0;
            }

            if (this.count > 5 || !JumpTrajectorySimulator.invokeWithDefaults(JumpTrajectorySimulator.INSTANCE, yaw, 0.0, false, 0, 0.0, 0, null, 126, null)) {
               this.enabled = true;
               this.count = 0;
            }
         }
      }
   }

   @Override
   public boolean tickEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
      if (!this.isTargetEntity(combatTarget.getTargetEntity(), Rotation.COMPANION.getRotationAlt(), true)) {
         this.primaryNestedState.reset();
         return false;
      } else if (JumpTrajectorySimulator.INSTANCE.isStatePrimary()) {
         this.primaryNestedState.reset();
         return false;
      } else if (!this.primaryNestedState.tickRightClick()) {
         return false;
      } else {
         if (combatSettings.isOneTap()) {
            Runnable onKillCallback = combatSettings.getOnKillCallback();
            if (onKillCallback != null) {
               onKillCallback.run();
            }

            FireVeilController.INSTANCE.stopTask();
         }

         FireVeilController.INSTANCE.setCount(combatSettings);
         return true;
      }
   }

   public static boolean hasStrafeCombatStrategy(StrafeCombatStrategy strafeCombatStrategy, LivingEntity livingEntity, Rotation rotation, boolean flag, int idx, Object obj) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: canShoot");
      } else {
         if ((idx & 2) != 0) {
            rotation = Rotation.COMPANION.getRotationAlt();
         }

         if ((idx & 4) != 0) {
            flag = false;
         }

         return strafeCombatStrategy.isTargetEntity(livingEntity, rotation, flag);
      }
   }

   public static final boolean isArmorStand(ArmorStand armorStand) {
      return JumpTrajectorySimulator.INSTANCE.hasArmorStand(armorStand);
   }

   private boolean isTargetEntity(LivingEntity livingEntity, Rotation rotation, boolean flag) {
      double distance2 = MinecraftAccessor.getPlayer().position().distanceTo(livingEntity.position());
      if (!flag) {
         double primaryDistance2 = this.primaryDistance;
         if (!(distance2 <= this.distance) || (!(primaryDistance2 <= distance2))) {
            return false;
         }
      }

      if (!FlamingFlayController.INSTANCE
         .canHandlePosition(
            MinecraftAccessor.getPlayer().getEyePosition(), rotation, livingEntity.getBoundingBox(), FlamingFlayController.INSTANCE.getBiHandler(), livingEntity.getBoundingBox()
         )) {
         return false;
      } else {
         return !(JumpTrajectorySimulator.INSTANCE
               .isPosition(
                  MinecraftAccessor.getPlayer().getEyePosition(),
                  Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, this.resolvePosition(livingEntity), null, 2, null)
               )) && (!this.isPosition(MinecraftAccessor.getPlayer().getEyePosition(), rotation, livingEntity));
      }
   }

   public static final boolean isStrafeCombatStrategyAlt(StrafeCombatStrategy strafeCombatStrategy, double doubleVal) {
      return doubleVal <= strafeCombatStrategy.distance + 0.01 && doubleVal >= strafeCombatStrategy.primaryDistance - 0.01;
   }

   public static final boolean isDistance(double doubleVal, LivingEntity livingEntity, StrafeCombatStrategy strafeCombatStrategy, Vec3 vec) {
      Vec3 vec2 = vec.add(0.0, doubleVal, 0.0);
      Rotation rotation = Rotation.COMPANION.resolveRotationSecondary(FlamingFlayController.INSTANCE.resolvePosition(livingEntity, vec2), vec2);
      Iterable items2 = strafeCombatStrategy.items;
      boolean flag;
      if (items2 instanceof Collection && ((Collection)items2).isEmpty()) {
         flag = true;
      } else {
         Iterator it = items2.iterator();

         flag = true;
         while (it.hasNext()) {

            Object obj = it.next();
            SpatialRegion spatialRegion = (SpatialRegion)obj;
            if (spatialRegion.containsPoint(vec)) {
               flag = false;
               break;
            }
         }
      }

      return flag
         && !JumpTrajectorySimulator.INSTANCE.isPosition(vec2, Rotation.COMPANION.resolveRotationSecondary(vec2, FlamingFlayController.INSTANCE.resolvePosition(livingEntity, vec2)))
         && FlamingFlayController.INSTANCE.canHandlePosition(vec2, rotation, livingEntity.getBoundingBox(), FlamingFlayController.INSTANCE.getBiHandler(), livingEntity.getBoundingBox())
         && !strafeCombatStrategy.isPosition(vec2, rotation, livingEntity);
   }

   public static final Vec3 resolvePositionExtra(StrafeCombatStrategy strafeCombatStrategy, LivingEntity livingEntity) {
      return strafeCombatStrategy.computePreferredOrbitPoint(livingEntity);
   }

   public static final Sequence resolveSequence(LivingEntity livingEntity, double doubleVal) {
      return SequencesKt.map(CollectionsKt.asSequence(RangesKt.until(0, 24)), ((kotlin.jvm.functions.Function1) number -> StrafeCombatStrategy.createPosition(livingEntity, doubleVal, KotlinReflectBridge.unboxInt(number))));
   }

   public static final void processTarget(FireVeilController.CombatSettings combatSettings) {
      Runnable callback = combatSettings.getPathfindingSettings().getCallback();
      if (callback != null) {
         callback.run();
      }
   }

   public StrafeCombatStrategy(StrafeCombatStrategy.FlayWeaponSettings flayWeaponSettings, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         flayWeaponSettings = new StrafeCombatStrategy.FlayWeaponSettings(0.0, null, 3, null);
      }

      this(flayWeaponSettings);
   }

   public StrafeCombatStrategy(StrafeCombatStrategy.FlayWeaponSettings nestedState2) {
      super();
      this.nestedState = nestedState2;
      this.distance = 13.0;
      this.primaryDistance = this.nestedState.getMinDistance();
      this.secondaryDistance = (this.distance + this.primaryDistance) / 2.0;
      this.alternateDistance = 0.1;
      this.primaryNestedState = new InputController.CpsClicker(6, 7);
      this.items = CollectionsKt.emptyList();
      this.enabled = true;
   }

   public StrafeCombatStrategy() {
      this(null, 1, null);
   }

   private Vec3 resolvePosition(LivingEntity livingEntity) {
      return FlamingFlayController.INSTANCE.resolvePosition(livingEntity, MinecraftAccessor.getPlayer().getEyePosition());
   }

   @Override
   public void resetStrategy() {
      this.clientClass = null;
      this.primaryNestedState.reset();
      this.items = CollectionsKt.emptyList();
      this.clearPositionBlacklist();
      this.count = 0;
      this.enabled = true;
      MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
   }

   public final Vec3 computePreferredOrbitPoint(LivingEntity livingEntity) {
      Vec3 vec2 = MinecraftAccessor.getPlayer().position();
      double eyeHeight = (double)MinecraftAccessor.getPlayer().getEyeHeight();
      double value = (this.distance - this.primaryDistance) / 3.0;
      List list = SequencesKt.toList(
         SequencesKt.takeWhile(
            SequencesKt.generateSequence(Double.valueOf(this.primaryDistance), ((kotlin.jvm.functions.Function1) number -> StrafeCombatStrategy.resolveValue(value, KotlinReflectBridge.unboxDouble(number)))), ((kotlin.jvm.functions.Function1) number -> StrafeCombatStrategy.isStrafeCombatStrategyAlt(this, KotlinReflectBridge.unboxDouble(number)))
         )
      );
      Vec3 vec3 = livingEntity.position();
      double value2 = this.distance + 5.0;
      AABB bounds = new AABB(
         vec3.x - value2 - (double)1,
         vec3.y - value2 - (double)1,
         vec3.z - value2 - (double)1,
         vec3.x + value2 + (double)1,
         vec3.y + value2 + (double)1,
         vec3.z + value2 + (double)1
      );
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
      List list2 = SequencesKt.toList(
         SequencesKt.filter(
            SequencesKt.filter(SequencesKt.filter(sequence, StrafeCombatStrategy.Holder.INSTANCE), new StrafeCombatStrategy.PositionEntry(vec3, value2)),
            ((kotlin.jvm.functions.Function1) armorStand -> StrafeCombatStrategy.isArmorStand((ArmorStand) armorStand))
         )
      );
      Sequence sequence2 = SequencesKt.filter(
         SequencesKt.filter(
            SequencesKt.mapNotNull(
               SequencesKt.flatMap(CollectionsKt.asSequence(list), ((kotlin.jvm.functions.Function1) number -> StrafeCombatStrategy.resolveSequence(livingEntity, KotlinReflectBridge.unboxDouble(number)))), ((kotlin.jvm.functions.Function1) vec -> StrafeCombatStrategy.resolvePositionAlt(this, (Vec3) vec))
            ),
            ((kotlin.jvm.functions.Function1) vec -> StrafeCombatStrategy.isStrafeCombatStrategy(this, (Vec3) vec))
         ),
         ((kotlin.jvm.functions.Function1) vec -> StrafeCombatStrategy.isDistance(eyeHeight, livingEntity, this, (Vec3) vec))
      );
      Iterator it = sequence2.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            Vec3 vec4 = (Vec3)item;
            double distance2 = vec4.distanceTo(livingEntity.position());
            double value3 = Math.abs(distance2 - this.secondaryDistance);
            double distance3 = vec4.distanceTo(vec2);
            double value4 = Math.abs(vec4.y - MinecraftAccessor.getPlayer().getY()) * 3.0;
            Iterator it2 = list2.iterator();
            if (!it2.hasNext()) {
               obj = null;
            } else {
               ArmorStand armorStand2 = (ArmorStand)it2.next();
               double value5 = RangesKt.coerceAtMost(vec4.distanceTo(armorStand2.position()), 5.0);

               while (it2.hasNext()) {
                  ArmorStand armorStand3 = (ArmorStand)it2.next();
                  double value6 = RangesKt.coerceAtMost(vec4.distanceTo(armorStand3.position()), 5.0);
                  value5 = Math.min(value5, value6);
               }

               obj = value5;
            }

            Double value7 = (Double)obj;
            double value8;
            if (value7 != null) {
               double value9 = value7.doubleValue();
               value8 = (5.0 - value9) * 2.0;
            } else {
               value8 = 0.0;
            }

            double value10 = value8;
            double value11 = distance3 * 0.6 + value3 * 1.5 + value4 + value10 + Random.Default.nextDouble(-0.2, 0.2);

            do {
               Object item2 = it.next();
               Vec3 vec5 = (Vec3)item2;
               double distance4 = vec5.distanceTo(livingEntity.position());
               value3 = Math.abs(distance4 - this.secondaryDistance);
               distance3 = vec5.distanceTo(vec2);
               value4 = Math.abs(vec5.y - MinecraftAccessor.getPlayer().getY()) * 3.0;
               it2 = list2.iterator();
               if (!it2.hasNext()) {
                  obj = null;
               } else {
                  ArmorStand armorStand4 = (ArmorStand)it2.next();
                  double value12 = RangesKt.coerceAtMost(vec5.distanceTo(armorStand4.position()), 5.0);

                  while (it2.hasNext()) {
                     ArmorStand armorStand5 = (ArmorStand)it2.next();
                     double value13 = RangesKt.coerceAtMost(vec5.distanceTo(armorStand5.position()), 5.0);
                     value12 = Math.min(value12, value13);
                  }

                  obj = value12;
               }

               value7 = (Double)obj;
               double value14;
               if (value7 != null) {
                  double value15 = value7.doubleValue();
                  value14 = (5.0 - value15) * 2.0;
               } else {
                  value14 = 0.0;
               }

               value10 = value14;
               double value16 = distance3 * 0.6 + value3 * 1.5 + value4 + value10 + Random.Default.nextDouble(-0.2, 0.2);
               if (Double.compare(value11, value16) > 0) {
                  item = item2;
                  value11 = value16;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      return (Vec3)obj;
   }

   private void processPosition(Vec3 vec, FireVeilController.CombatSettings combatSettings) {
      FireVeilController.invokeWithDefaults(
         FireVeilController.INSTANCE,
         new PositionAim(vec, this.alternateDistance),
         FireVeilController.CombatSettings.invokeWithDefaults(combatSettings, 0.0, 1, null),
         false,
         4,
         null
      );
   }

   public static final Unit resolveStrafeCombatStrategy(StrafeCombatStrategy strafeCombatStrategy, FireVeilController.CombatSettings combatSettings, String str) {
      if (strafeCombatStrategy.clientClass != null) {
         Vec3 targetPosition = strafeCombatStrategy.clientClass.getTargetPosition();
         if (targetPosition != null) {
            Vec3 vec = targetPosition;
            strafeCombatStrategy.blacklistPosition(vec);
         }
      }

      strafeCombatStrategy.clientClass = null;
      Function1 handlerCallback = combatSettings.getPathfindingSettings().getHandlerCallback();
      if (handlerCallback != null) {
         handlerCallback.invoke(str);
      }

      Runnable pathFailCallback = combatSettings.getPathFailCallback();
      if (pathFailCallback != null) {
         pathFailCallback.run();
      }

      return Unit.INSTANCE;
   }

   private boolean isPosition(Vec3 vec, Rotation rotation, LivingEntity livingEntity) {
      Function1 entityAvoidFilter = this.nestedState.getEntityAvoidFilter();
      if (entityAvoidFilter == null) {
         return false;
      } else {
         Function1 callback = entityAvoidFilter;
         Iterable iterable = FlamingFlayController.INSTANCE.resolveItems(vec, rotation, FlamingFlayController.INSTANCE.getBiHandler());
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               LivingEntity livingEntity2 = (LivingEntity)obj;
               if (!Objects.equals(livingEntity2, livingEntity) && (Boolean)callback.invoke(livingEntity2)) {
                  flag = true;
                  break;
               }
            }
         }

         return flag;
      }
   }

   public static final class PositionEntry implements Function1 {
      public final Vec3 position;
      public final double distance;

      public PositionEntry(Vec3 position2, double distance2) {
         this.position = position2;
         this.distance = distance2;
      }

      public final Boolean resolveActive(Entity entity) {
         return entity.position().distanceTo(this.position) < this.distance;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveActive((Entity)obj);
      }
   }

   public static final class FlayWeaponSettings {
      public final double minDistance;
      public final Function1 entityAvoidFilter;

      public final double getMinDistance() {
         return this.minDistance;
      }

      public FlayWeaponSettings() {
         this(0.0, null, 3, null);
      }

      public FlayWeaponSettings(double minDistance2, Function1 entityAvoidFilter2) {
         this.minDistance = minDistance2;
         this.entityAvoidFilter = entityAvoidFilter2;
      }

      public FlayWeaponSettings(double doubleVal, Function1 callback, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            doubleVal = 1.75;
         }

         if ((idx & 2) != 0) {
            callback = null;
         }

         this(doubleVal, callback);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof StrafeCombatStrategy.FlayWeaponSettings)) {
            return false;
         } else {
            StrafeCombatStrategy.FlayWeaponSettings flayWeaponSettings = (StrafeCombatStrategy.FlayWeaponSettings)other;
            return !(Double.compare(this.minDistance, flayWeaponSettings.minDistance) != 0) && (Objects.equals(this.entityAvoidFilter, flayWeaponSettings.entityAvoidFilter));
         }
      }

      @Override
      public String toString() {
         Function1 entityAvoidFilter2 = this.entityAvoidFilter;
         double minDistance2 = this.minDistance;
         return "FlayWeaponSettings(minDistance=" + minDistance2 + ", entityAvoidFilter=" + entityAvoidFilter2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Double.hashCode(this.minDistance);
         return idx * 31 + (this.entityAvoidFilter == null ? 0 : this.entityAvoidFilter.hashCode());
      }

      public final Function1 getEntityAvoidFilter() {
         return this.entityAvoidFilter;
      }
   }

   public static final class Holder implements Function1 {
      public static final StrafeCombatStrategy.Holder INSTANCE = new StrafeCombatStrategy.Holder();

      public final Boolean resolveActive(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveActive(obj);
      }
   }
}
