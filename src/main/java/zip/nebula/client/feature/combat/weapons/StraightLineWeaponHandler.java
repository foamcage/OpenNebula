package zip.nebula.client.feature.combat.weapons;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.mixins.world.MixinEntity;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.search.EntityFollowGoal;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.core.CombatStrategy;
public class StraightLineWeaponHandler extends CombatStrategy {
   public final StraightLineWeaponHandler.StraightLineWeaponSettings settings;
   public final InputController.CpsClicker clickScheduler;
   public EntityFollowGoal entityPathTarget;
   public List blacklistedAreas;
   public int collisionTicks;
   public boolean usingPathfinder;
   public boolean inRangeAndVisible;
   public int visibilityGraceTicks;
   public EntityAim leadAimTarget;
   public final Function2 solidBlockPredicate;
   public final double aimTolerance;
   public final int maxGraceTicks;

   private boolean canHitPoint(LivingEntity livingEntity, Vec3 vec, Vec3 vec2, double doubleVal) {
      HitResult hitResult = RaycastUtil.raycastCombinedDefault(RaycastUtil.INSTANCE, vec, vec2, doubleVal, doubleVal, null, true, false, this.getBlockCollisionFilter(), 80, null);
      return MobHeadTextureUtil.matchesEntityAlt(
            livingEntity,
            hitResult instanceof EntityHitResult
               ? (hitResult instanceof EntityHitResult ? (EntityHitResult)hitResult : null).getEntity()
               : null
         )
         && (this.settings.getRayCastThickness() <= 0.0 || this.hasThickRayClearance(vec, vec2, hitResult.getLocation()));
   }

   private void aimAtEntity(LivingEntity livingEntity, FireVeilController.CombatSettings combatSettings) {
      Function1 lead = this.settings.getLead();
      if (lead == null) {
         FireVeilController.invokeWithDefaults(
            FireVeilController.INSTANCE,
            new PositionAim(this.getTargetAimPoint(livingEntity), this.aimTolerance),
            FireVeilController.CombatSettings.invokeWithDefaults(combatSettings, 0.0, 1, null),
            false,
            4,
            null
         );
      } else {
         EntityAim entityAim;
         label28: {
            if (this.leadAimTarget != null) {
               EntityAim leadAimTarget2 = this.leadAimTarget;
               entityAim = leadAimTarget2.getEntity() == livingEntity ? leadAimTarget2 : null;
               if (entityAim != null) {
                  break label28;
               }
            }

            EntityAim entityAim2 = new EntityAim(livingEntity, this.settings.getWeaponRange() + 2.0, ((kotlin.jvm.functions.Function0) () -> StraightLineWeaponHandler.computeLeadOffset(lead, livingEntity)), this.getBlockCollisionFilter());
            this.leadAimTarget = entityAim2;
            entityAim = entityAim2;
         }

         EntityAim entityAim3 = entityAim;
         FireVeilController.invokeWithDefaults(FireVeilController.INSTANCE, entityAim3, FireVeilController.CombatSettings.invokeWithDefaults(combatSettings, 0.0, 1, null), false, 4, null);
      }
   }

   public final Vec3 predictAimPosition(LivingEntity livingEntity) {
      Vec3 vec = MinecraftAccessor.getPlayer().position();
      double eyeHeight = (double)MinecraftAccessor.getPlayer().getEyeHeight();
      double value = !livingEntity.isInLiquid() && !(vec.distanceTo(livingEntity.position()) < this.settings.getMinRange())
         ? this.getPreferredRange()
         : this.settings.getMinRange() + this.getArrivalTolerance();
      Vec3 vec2 = null;
      double MAX_VALUE = Double.MAX_VALUE;

      for (int i = 0; i < 24; i++) {
         double value2 = (Math.PI * 2) * (double)i / (double)24;
         Vec3 vec3 = new Vec3(livingEntity.position().x + value * Math.cos(value2), livingEntity.position().y, livingEntity.position().z + value * Math.sin(value2));
         Vec3 vec4;
         if (WorldUtils.getLoadedBlockState(WorldUtils.toBlockPos(vec3)).getFluidState().isEmpty()) {
            vec4 = this.resolveStandPosition(vec3);
         } else {
            vec4 = livingEntity.level()
                  .noBlockCollision(
                     MinecraftAccessor.getPlayer(),
                     ((MixinEntity)MinecraftAccessor.getPlayer()).nebulaClient$getDimensions().makeBoundingBox(vec3)
                  )
               ? vec3
               : null;
         }

         Vec3 vec5 = vec4;
         if (vec5 != null && !this.isPositionBlacklisted(vec5) && this.hasLineOfSight(livingEntity, vec5.add(0.0, eyeHeight, 0.0), this.settings.getWeaponRange() + 2.0)) {
            Iterable blacklistedAreas2 = this.blacklistedAreas;
            boolean flag;
            if (blacklistedAreas2 instanceof Collection && ((Collection)blacklistedAreas2).isEmpty()) {
               flag = false;
            } else {
               Iterator it = blacklistedAreas2.iterator();

               flag = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  SpatialRegion spatialRegion = (SpatialRegion)obj;
                  if (spatialRegion.containsPoint(vec5)) {
                     flag = true;
                     break;
                  }
               }
            }

            if (!flag) {
               double distance = vec5.distanceTo(vec);
               double value3 = distance + Math.abs(vec5.y - MinecraftAccessor.getPlayer().getY()) * 2.5;
               if (value3 < MAX_VALUE) {
                  MAX_VALUE = value3;
                  vec2 = vec5;
               }
            }
         }
      }

      return vec2;
   }

   @Override
   public void beginEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
      this.blacklistedAreas = combatSettings.getBlacklistedAreas();
      LivingEntity targetEntity = combatTarget.getTargetEntity();
      Vec3 vec = MinecraftAccessor.getPlayer().position();
      double distance = vec.distanceTo(targetEntity.position());
      double minRange = this.settings.getMinRange();
      boolean flag = (distance <= this.settings.getWeaponRange()) && (minRange <= distance);
      Vec3 vec2 = this.predictAimPosition(targetEntity);
      if (this.entityPathTarget == null || !Objects.equals(this.entityPathTarget.getEntity(), targetEntity)) {
         this.entityPathTarget = this.createEntityFollowGoal(targetEntity, ((kotlin.jvm.functions.Function1) livingEntity -> StraightLineWeaponHandler.resolveStandingSpot(this, (LivingEntity) livingEntity)));
      }

      boolean matched = this.settings.isDontCountLos()
         || this.hasLineOfSight(targetEntity, MinecraftAccessor.getPlayer().getEyePosition(), this.settings.getWeaponRange() + 2.0);
      this.inRangeAndVisible = flag && matched;
      if (this.inRangeAndVisible) {
         this.visibilityGraceTicks = this.maxGraceTicks;
      } else if (this.visibilityGraceTicks > 0) {
         int visibilityGraceTicks2 = this.visibilityGraceTicks;
         this.visibilityGraceTicks = visibilityGraceTicks2 + -1;
      }

      if (!this.inRangeAndVisible && this.visibilityGraceTicks <= 0) {
         Vec3 vec3;
         label165: {
            if (this.entityPathTarget != null) {
               vec3 = this.entityPathTarget.getTargetPosition();
               if (vec3 != null) {
                  break label165;
               }
            }

            vec3 = targetEntity.position();
         }

         Vec3 vec4 = vec3;
         float yaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec4, null, 2, null).getYaw();
         boolean matched2 = this.settings.isDontCountLos()
            || this.hasLineOfSight(targetEntity, MinecraftAccessor.getPlayer().getEyePosition(), this.settings.getWeaponRange() + 2.0);
         if (matched2) {
            this.aimAtEntity(targetEntity, combatSettings);
         }

         if (combatSettings.isNoWalking()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            Runnable failCallback = combatSettings.getFailCallback();
            if (failCallback != null) {
               failCallback.run();
            }
         } else if (vec2 == null && distance < this.settings.getMinRange()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
         } else if (vec.distanceTo(vec4) <= this.getArrivalTolerance()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            if (vec2 != null
               && vec.distanceTo(vec4) > RangesKt.coerceAtMost(this.getArrivalTolerance(), 0.35)
               && JumpTrajectorySimulator.invokeWithDefaults(JumpTrajectorySimulator.INSTANCE, yaw, 0.0, false, 0, 0.0, 0, null, 126, null)) {
               MovementController.moveAlongYawDefault(
                  MovementController.INSTANCE, yaw, MinecraftAccessor.getPlayer().getYRot(), false, false, false, 12, null
               );
            } else {
               if (vec2 != null) {
                  this.blacklistPosition(vec4);
               }

               this.entityPathTarget = null;
               MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
            }
         } else {
            if (!this.usingPathfinder) {
               PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
               MovementController.moveAlongYawDefault(
                  MovementController.INSTANCE, yaw, MinecraftAccessor.getPlayer().getYRot(), false, false, true, 12, null
               );
               if (MinecraftAccessor.getPlayer().horizontalCollision) {
                  int idx = this.collisionTicks++;
               } else {
                  this.collisionTicks = 0;
               }

               if (this.collisionTicks > 5
                  || !JumpTrajectorySimulator.invokeWithDefaults(JumpTrajectorySimulator.INSTANCE, yaw, 0.0, false, 0, 0.0, 0, null, 126, null)
                  || MinecraftAccessor.getPlayer().isInLiquid() && Math.abs(vec4.y - vec.y) > 1.0) {
                  this.usingPathfinder = true;
                  this.collisionTicks = 0;
               }
            } else {
               SpatialTarget entityPathTarget2 = this.entityPathTarget;
               PathfindingEngine.Settings pathfindingSettings = combatSettings.getPathfindingSettings();
               double arrivalTolerance = this.getArrivalTolerance();
               Vec3 targetAimPoint = this.getTargetAimPoint(targetEntity);
               WalkSettings walkSettings = WalkSettings.copyWithDefaults(
                  combatSettings.getPathfindingSettings().getWalk(), null, false, null, false, false, matched2, null, null, false, 0.0, null, 2015, null
               );
               Runnable task = () -> StraightLineWeaponHandler.onPathArrived(combatSettings);
               PathfindingEngine.handlePathfindingEngineAlt(
                  PathfindingEngine.INSTANCE,
                  entityPathTarget2,
                  null,
                  PathfindingEngine.Settings.copyWithDefaults(
                     pathfindingSettings,
                     task,
                     ((kotlin.jvm.functions.Function1) str -> StraightLineWeaponHandler.onPathFailed(this, combatSettings, (java.lang.String) str)),
                     null,
                     arrivalTolerance,
                     targetAimPoint,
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
                     130532,
                     null
                  ),
                  null,
                  10,
                  null
               );
            }
         }
      } else {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         this.usingPathfinder = false;
         this.collisionTicks = 0;
         MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
         if (this.settings.getLead() == null
            && this.isLookVectorHitting(
               targetEntity,
               MinecraftAccessor.getPlayer().getEyePosition(),
               Rotation.COMPANION.resolveRotationAlt(MinecraftAccessor.getPlayer()),
               this.settings.getWeaponRange()
            )) {
            FireVeilController.INSTANCE.updateAltActive();
         } else {
            this.aimAtEntity(targetEntity, combatSettings);
         }
      }
   }

   private Function2 getBlockCollisionFilter() {
      Function2 solidBlockPredicate2 = this.solidBlockPredicate;
      return this.settings.isThroughPassableBlocks() ? solidBlockPredicate2 : null;
   }

   @Override
   public boolean tickEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
      if (!this.inRangeAndVisible) {
         this.clickScheduler.reset();
         return false;
      } else {
         LivingEntity targetEntity = combatTarget.getTargetEntity();
         Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
         Function1 lead = this.settings.getLead();
         boolean flag;
         if (lead != null) {
            Function1 callback = lead;
            flag = this.isLookVectorHittingLead(targetEntity, eyePosition, Rotation.COMPANION.getRotationSecondary(), (Vec3)callback.invoke(targetEntity));
         } else {
            flag = this.isLookVectorHitting(targetEntity, eyePosition, Rotation.COMPANION.getRotationSecondary(), this.settings.getWeaponRange());
         }

         boolean matched = flag;
         if (!matched) {
            this.clickScheduler.reset();
            return false;
         } else {
            boolean matched2 = false;
            if (this.settings.isUseRightClick() && this.clickScheduler.tickRightClick()) {
               matched2 = true;
            }

            if (this.settings.isUseLeftClick() && this.clickScheduler.tickLeftClick()) {
               matched2 = true;
            }

            if (matched2 && combatSettings.isOneTap()) {
               Runnable onKillCallback = combatSettings.getOnKillCallback();
               if (onKillCallback != null) {
                  onKillCallback.run();
               }

               FireVeilController.INSTANCE.stopTask();
            }

            if (matched2) {
               FireVeilController.INSTANCE.setCount(combatSettings);
            }

            return matched2;
         }
      }
   }

   public final StraightLineWeaponHandler.StraightLineWeaponSettings getProjectileConfig() {
      return this.settings;
   }

   private boolean hasLineOfSight(LivingEntity livingEntity, Vec3 vec, double doubleVal) {
      Vec3[] candidateAimPoints = this.getCandidateAimPoints(livingEntity);
      int idx = 0;
      int length = candidateAimPoints.length;

      boolean flag;
      flag = false;
      for (; idx < length; idx++) {

         Vec3 vec2 = candidateAimPoints[idx];
         if (this.canHitPoint(livingEntity, vec, vec2, doubleVal)) {
            flag = true;
            break;
         }

         }

      return flag;
   }

   public static final Vec3 resolveStandingSpot(StraightLineWeaponHandler straightLineWeaponHandler, LivingEntity livingEntity) {
      return straightLineWeaponHandler.predictAimPosition(livingEntity);
   }

   private Vec3[] getCandidateAimPoints(LivingEntity livingEntity) {
      AABB boundingBox = livingEntity.getBoundingBox();
      double eyeHeight = (double)livingEntity.getEyeHeight();
      double value = (boundingBox.minX + boundingBox.maxX) / 2.0;
      double value2 = (boundingBox.minZ + boundingBox.maxZ) / 2.0;
      Vec3[] vecs;
      switch (this.settings.getBodyPartToAim()) {
         case AUTO:
            Vec3[] vecs2 = new Vec3[]{
               new Vec3(value, livingEntity.position().y + eyeHeight * 0.55, value2),
               new Vec3(value, livingEntity.position().y + eyeHeight * 0.85, value2),
               new Vec3(value, livingEntity.position().y + eyeHeight * 0.25, value2),
               new Vec3(boundingBox.minX + 0.1, livingEntity.position().y + eyeHeight * 0.55, value2),
               new Vec3(boundingBox.maxX - 0.1, livingEntity.position().y + eyeHeight * 0.55, value2),
               new Vec3(value, livingEntity.position().y + eyeHeight * 0.55, boundingBox.minZ + 0.1),
               new Vec3(value, livingEntity.position().y + eyeHeight * 0.55, boundingBox.maxZ - 0.1),
               livingEntity.getEyePosition()
            };
            vecs = vecs2;
            break;
         case HEAD:
            Vec3[] vecs3 = new Vec3[]{livingEntity.getEyePosition()};
            vecs = vecs3;
            break;
         case CHEST:
            Vec3[] vecs4 = new Vec3[]{new Vec3(livingEntity.position().x, livingEntity.position().y + (double)livingEntity.getEyeHeight() * 0.5, livingEntity.position().z)};
            vecs = vecs4;
            break;
         case FEET:
            Vec3[] vecs5 = new Vec3[]{livingEntity.position().add(0.0, 0.1, 0.0)};
            vecs = vecs5;
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }

      return vecs;
   }

   private boolean hasThickRayClearance(Vec3 vec, Vec3 vec2, Vec3 vec3) {
      Vec3 vec4 = vec2.subtract(vec).normalize();
      Vec3 vec5 = vec4.x * vec4.x + vec4.z * vec4.z < 1.0E-6 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(-vec4.z, 0.0, vec4.x).normalize();
      Vec3 vec6 = vec4.cross(vec5).normalize();
      double distSq = vec.distanceToSqr(vec3);
      Vec3[] vecs = new Vec3[]{vec5, vec5.scale(-1.0), vec6, vec6.scale(-1.0)};
      Vec3[] vecs2 = vecs;
      int idx = 0;
      int length = vecs.length;

      boolean flag;
      flag = true;
      for (; idx < length; idx++) {

         Vec3 vec7 = vecs2[idx];
         if (!(
            RaycastUtil.raycastBlockDefault(
                        RaycastUtil.INSTANCE,
                        vec.add(vec7.scale(this.settings.getRayCastThickness())),
                        vec2.add(vec7.scale(this.settings.getRayCastThickness())),
                        false,
                        false,
                        true,
                        false,
                        null,
                        108,
                        null
                     )
                     .getLocation()
                     .distanceToSqr(vec.add(vec7.scale(this.settings.getRayCastThickness())))
                  + 1.0E-6
               >= distSq
         )) {
            flag = false;
            break;
         }

         }

      return flag;
   }

   public StraightLineWeaponHandler() {
      this(null, 1, null);
   }

   public StraightLineWeaponHandler(StraightLineWeaponHandler.StraightLineWeaponSettings settings2) {
      this.settings = settings2;
      this.clickScheduler = new InputController.CpsClicker(9, 12);
      this.blacklistedAreas = CollectionsKt.emptyList();
      this.usingPathfinder = true;
      this.solidBlockPredicate = ((kotlin.jvm.functions.Function2) (pos, blockState) -> StraightLineWeaponHandler.hasBlockCollisionShape((BlockPos) pos, (BlockState) blockState));
      this.aimTolerance = 0.1;
      this.maxGraceTicks = 10;
   }

   public StraightLineWeaponHandler(StraightLineWeaponHandler.StraightLineWeaponSettings straightLineWeaponSettings, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         straightLineWeaponSettings = new StraightLineWeaponHandler.StraightLineWeaponSettings(0.0, 0.0, false, false, null, false, 0.0, null, false, 511, null);
      }

      this(straightLineWeaponSettings);
   }

   public static final void onPathArrived(FireVeilController.CombatSettings combatSettings) {
      Runnable callback = combatSettings.getPathfindingSettings().getCallback();
      if (callback != null) {
         callback.run();
      }
   }

   private double getArrivalTolerance() {
      return RangesKt.coerceIn(this.settings.getWeaponRange() - this.settings.getMinRange(), 0.0, this.settings.getRayCastThickness() > 0.0 ? 0.35 : 1.0);
   }

   @Override
   public void resetStrategy() {
      this.entityPathTarget = null;
      this.clickScheduler.reset();
      this.inRangeAndVisible = false;
      this.visibilityGraceTicks = 0;
      this.leadAimTarget = null;
      this.blacklistedAreas = CollectionsKt.emptyList();
      this.clearPositionBlacklist();
      this.collisionTicks = 0;
      this.usingPathfinder = true;
      MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
   }

   public static final Unit onPathFailed(StraightLineWeaponHandler straightLineWeaponHandler, FireVeilController.CombatSettings combatSettings, String str) {
      if (straightLineWeaponHandler.entityPathTarget != null) {
         Vec3 targetPosition = straightLineWeaponHandler.entityPathTarget.getTargetPosition();
         if (targetPosition != null) {
            Vec3 vec = targetPosition;
            straightLineWeaponHandler.blacklistPosition(vec);
         }
      }

      straightLineWeaponHandler.entityPathTarget = null;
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

   private boolean isLookVectorHitting(LivingEntity livingEntity, Vec3 vec, Rotation rotation, double doubleVal) {
      return this.canHitPoint(livingEntity, vec, vec.add(rotation.getPosition().scale(doubleVal)), doubleVal);
   }

   private Vec3 selectClosestVisiblePoint(LivingEntity livingEntity) {
      Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
      Vec3[] candidateAimPoints = this.getCandidateAimPoints(livingEntity);
      Vec3 vec = candidateAimPoints[0];
      Vec3 vec2 = null;
      double MAX_VALUE = Double.MAX_VALUE;
      int idx = 0;

      for (int i = candidateAimPoints.length; idx < i; idx++) {
         Vec3 vec3 = candidateAimPoints[idx];
         if (this.canHitPoint(livingEntity, eyePosition, vec3, this.settings.getWeaponRange() + 2.0)) {
            double distSq = vec3.distanceToSqr(vec);
            if (distSq < MAX_VALUE) {
               MAX_VALUE = distSq;
               vec2 = vec3;
            }
         }
      }

      Vec3 vec4 = vec2;
      if (vec2 == null) {
         vec4 = vec;
      }

      return vec4;
   }

   public static final Vec3 computeLeadOffset(Function1 callback, LivingEntity livingEntity) {
      return (Vec3)callback.invoke(livingEntity);
   }

   public static final boolean hasBlockCollisionShape(BlockPos pos, BlockState blockState) {
      return !blockState.getCollisionShape(MinecraftAccessor.getLevel(), pos).isEmpty();
   }

   private Vec3 getTargetAimPoint(LivingEntity livingEntity) {
      return switch (this.settings.getBodyPartToAim()) {
         case AUTO -> this.selectClosestVisiblePoint(livingEntity);
         case HEAD -> livingEntity.getEyePosition();
         case CHEST -> new Vec3(livingEntity.position().x, livingEntity.position().y + (double)livingEntity.getEyeHeight() * 0.5, livingEntity.position().z);
         case FEET -> livingEntity.position().add(0.0, 0.1, 0.0);
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   private boolean isLookVectorHittingLead(LivingEntity livingEntity, Vec3 vec, Rotation rotation, Vec3 vec2) {
      Vec3 vec3 = vec.add(rotation.getPosition().scale(this.settings.getWeaponRange()));
      Vec3 vec4 = (Vec3)livingEntity.getBoundingBox().move(vec2).clip(vec, vec3).orElse(null);
      if (vec4 == null) {
         return false;
      } else {
         Vec3 vec5 = vec4;
         return RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, vec, vec5, false, false, true, false, this.getBlockCollisionFilter(), 44, null).getType()
               == HitResult.Type.MISS
            && (this.settings.getRayCastThickness() <= 0.0 || this.hasThickRayClearance(vec, vec3, vec5));
      }
   }

   private double getPreferredRange() {
      return (this.settings.getWeaponRange() + this.settings.getMinRange()) / (double)2;
   }

   

   public static enum AimBodyPart {
      AUTO,
      HEAD,
      CHEST,
      FEET;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class StraightLineWeaponSettings {
      public final double weaponRange;
      public final double minRange;
      public final boolean useRightClick;
      public final boolean useLeftClick;
      public final StraightLineWeaponHandler.AimBodyPart bodyPartToAim;
      public final boolean dontCountLos;
      public final double rayCastThickness;
      public final Function1 lead;
      public final boolean throughPassableBlocks;

      public final boolean isDontCountLos() {
         return this.dontCountLos;
      }

      public final double getWeaponRange() {
         return this.weaponRange;
      }

      public final Function1 getLead() {
         return this.lead;
      }

      public final boolean isUseLeftClick() {
         return this.useLeftClick;
      }

      public StraightLineWeaponSettings(
         double weaponRange2, double minRange2, boolean useRightClick2, boolean useLeftClick2, StraightLineWeaponHandler.AimBodyPart bodyPartToAim2, boolean dontCountLos2, double rayCastThickness2, Function1 lead2, boolean throughPassableBlocks2
      ) {
         this.weaponRange = weaponRange2;
         this.minRange = minRange2;
         this.useRightClick = useRightClick2;
         this.useLeftClick = useLeftClick2;
         this.bodyPartToAim = bodyPartToAim2;
         this.dontCountLos = dontCountLos2;
         this.rayCastThickness = rayCastThickness2;
         this.lead = lead2;
         this.throughPassableBlocks = throughPassableBlocks2;
      }

      public StraightLineWeaponSettings() {
         this(0.0, 0.0, false, false, null, false, 0.0, null, false, 511, null);
      }

      public StraightLineWeaponSettings(
         double doubleVal,
         double doubleVal2,
         boolean flag,
         boolean flag2,
         StraightLineWeaponHandler.AimBodyPart aimBodyPart,
         boolean flag3,
         double doubleVal3,
         Function1 callback,
         boolean flag4,
         int idx,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((idx & 1) != 0) {
            doubleVal = 15.0;
         }

         if ((idx & 2) != 0) {
            doubleVal2 = 3.0;
         }

         if ((idx & 4) != 0) {
            flag = true;
         }

         if ((idx & 8) != 0) {
            flag2 = false;
         }

         if ((idx & 16) != 0) {
            aimBodyPart = StraightLineWeaponHandler.AimBodyPart.AUTO;
         }

         if ((idx & 32) != 0) {
            flag3 = false;
         }

         if ((idx & 64) != 0) {
            doubleVal3 = 0.0;
         }

         if ((idx & 128) != 0) {
            callback = null;
         }

         if ((idx & 256) != 0) {
            flag4 = false;
         }

         this(doubleVal, doubleVal2, flag, flag2, aimBodyPart, flag3, doubleVal3, callback, flag4);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof StraightLineWeaponHandler.StraightLineWeaponSettings)) {
            return false;
         } else {
            StraightLineWeaponHandler.StraightLineWeaponSettings straightLineWeaponSettings = (StraightLineWeaponHandler.StraightLineWeaponSettings)other;
            if (Double.compare(this.weaponRange, straightLineWeaponSettings.weaponRange) != 0) {
               return false;
            } else if (Double.compare(this.minRange, straightLineWeaponSettings.minRange) != 0) {
               return false;
            } else if (this.useRightClick != straightLineWeaponSettings.useRightClick) {
               return false;
            } else if (this.useLeftClick != straightLineWeaponSettings.useLeftClick) {
               return false;
            } else if (this.bodyPartToAim != straightLineWeaponSettings.bodyPartToAim) {
               return false;
            } else if (this.dontCountLos != straightLineWeaponSettings.dontCountLos) {
               return false;
            } else if (Double.compare(this.rayCastThickness, straightLineWeaponSettings.rayCastThickness) != 0) {
               return false;
            } else {
               return (Objects.equals(this.lead, straightLineWeaponSettings.lead)) && (this.throughPassableBlocks == straightLineWeaponSettings.throughPassableBlocks);
            }
         }
      }

      @Override
      public String toString() {
         boolean throughPassableBlocks2 = this.throughPassableBlocks;
         Function1 lead2 = this.lead;
         double rayCastThickness2 = this.rayCastThickness;
         boolean dontCountLos2 = this.dontCountLos;
         StraightLineWeaponHandler.AimBodyPart bodyPartToAim2 = this.bodyPartToAim;
         boolean useLeftClick2 = this.useLeftClick;
         boolean useRightClick2 = this.useRightClick;
         double minRange2 = this.minRange;
         double weaponRange2 = this.weaponRange;
         return "StraightLineWeaponSettings(weaponRange="
            + weaponRange2
            + ", minRange="
            + minRange2
            + ", useRightClick="
            + useRightClick2
            + ", useLeftClick="
            + useLeftClick2
            + ", bodyPartToAim="
            + bodyPartToAim2
            + ", dontCountLOS="
            + dontCountLos2
            + ", rayCastThickness="
            + rayCastThickness2
            + ", lead="
            + lead2
            + ", throughPassableBlocks="
            + throughPassableBlocks2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Double.hashCode(this.weaponRange);
         idx = idx * 31 + Double.hashCode(this.minRange);
         idx = idx * 31 + Boolean.hashCode(this.useRightClick);
         idx = idx * 31 + Boolean.hashCode(this.useLeftClick);
         idx = idx * 31 + this.bodyPartToAim.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.dontCountLos);
         idx = idx * 31 + Double.hashCode(this.rayCastThickness);
         idx = idx * 31 + (this.lead == null ? 0 : this.lead.hashCode());
         return idx * 31 + Boolean.hashCode(this.throughPassableBlocks);
      }

      public final boolean isUseRightClick() {
         return this.useRightClick;
      }

      public final StraightLineWeaponHandler.AimBodyPart getBodyPartToAim() {
         return this.bodyPartToAim;
      }

      public final boolean isThroughPassableBlocks() {
         return this.throughPassableBlocks;
      }

      public final double getRayCastThickness() {
         return this.rayCastThickness;
      }

      public final double getMinRange() {
         return this.minRange;
      }
   
      public StraightLineWeaponSettings(double doubleVal, double doubleVal2, boolean flag, boolean flag2) {
         this(doubleVal, doubleVal2, flag, flag2, (StraightLineWeaponHandler.AimBodyPart) null, false, 0.0, (kotlin.jvm.functions.Function1) null, false, 496, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
