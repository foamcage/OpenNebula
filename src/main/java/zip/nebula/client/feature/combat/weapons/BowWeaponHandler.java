package zip.nebula.client.feature.combat.weapons;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.rift.crux.CruxTeleportValidator;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.BowStats;
import zip.nebula.client.util.math.BowTrajectorySolver;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.search.EntityFollowGoal;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.core.CombatStrategy;
public class BowWeaponHandler extends CombatStrategy {
   public static final BowWeaponHandler.Companion COMPANION = new BowWeaponHandler.Companion(null);
   public final BowWeaponHandler.BowWeaponSettings settings;
   public final InputController.CpsClicker clickScheduler;
   public boolean alternateToLeftClick;
   public boolean holdingUseKey;
   public int holdUseTicks;
   public int releaseGraceTicks;
   public BowWeaponHandler.TargetMotionTracker motionTracker;
   public Vec3 desiredAimOffset;
   public Vec3 smoothedAimOffset;
   public int aimOffsetHoldTicks;
   public int offsetRescanCooldown;
   public BowWeaponHandler.ShotSolution cachedSolution;
   public int ticksWithoutShot;
   public int maxNoShotGraceTicks;
   public boolean standingInPosition;
   public int keepAimingTicks;
   public EntityFollowGoal entityPathTarget;
   public Vec3 cachedStandSpot;
   public LivingEntity cachedStandTarget;
   public int cachedStandTick;
   public List blacklistedAreas;
   public int collisionTicks;
   public boolean usingPathfinder;
   public boolean wasMovingMode;
   public String lastMoveDebugKey;
   public String lastFireDebugKey;
   public static final double[] FALLBACK_HEIGHT_FRACTIONS;
   public static final double[] FALLBACK_LATERAL_FRACTIONS;
   public static final double[] JUMP_ARC_HEIGHTS;
   public static final int JUMP_ARC_PEAK_TICK;

   private boolean landsOnBox(Vec3 vec, Vec3 vec2, AABB bounds, double doubleVal) {
      BowTrajectorySolver.TrajectoryImpact trajectoryImpact = BowTrajectorySolver.traceMovingTargetDefault(
         BowTrajectorySolver.INSTANCE, vec, vec2, ((kotlin.jvm.functions.Function1) number -> BowWeaponHandler.deflateTargetBox(bounds, doubleVal, KotlinReflectBridge.unboxInt(number))), 0, 8, null
      );
      if (trajectoryImpact == null) {
         return false;
      } else {
         BowTrajectorySolver.TrajectoryImpact trajectoryImpact2 = trajectoryImpact;
         return !trajectoryImpact2.isHitTarget() && this.settings.isExplosiveArrows()
            ? this.hasExplosiveSplashLine(trajectoryImpact2.getPreviousPoint(), bounds, bounds.getBottomCenter(), 3.0 - doubleVal)
            : trajectoryImpact2.isHitTarget();
      }
   }

   private void resetFireInputs() {
      this.clickScheduler.reset();
      this.releaseUseKey(true);
   }

   private String getHeldWeaponId() {
      return SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getSelectedItem());
   }

   public static void releaseUseKeyDefault(BowWeaponHandler bowWeaponHandler, boolean flag, int idx, Object obj) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: releaseUse");
      } else {
         if ((idx & 1) != 0) {
            flag = false;
         }

         bowWeaponHandler.releaseUseKey(flag);
      }
   }

   private void logBowState(String str, boolean flag, Function0 action) {
      if (flag ? !Objects.equals(str, this.lastMoveDebugKey) : !Objects.equals(str, this.lastFireDebugKey)) {
         if (flag) {
            this.lastMoveDebugKey = str;
         } else {
            this.lastFireDebugKey = str;
         }

         NebulaChatLogger.logText("Bow", (String)action.invoke());
      }
   }

   private Vec3 rollAimOffset(LivingEntity livingEntity) {
        return BowWeaponHandlerTasks.rollAimOffset(this, livingEntity);
    }

   public static final Unit onPathFailed(BowWeaponHandler bowWeaponHandler, PathfindingEngine.Settings settings2, FireVeilController.CombatSettings combatSettings, String str) {
        return BowWeaponHandlerTasks.onPathFailed(bowWeaponHandler, settings2, combatSettings, str);
    }

   public static final Vec3 predictTargetPoint(BowWeaponHandler.TargetMotionTracker targetMotionTracker, double doubleVal, Vec3 vec, double doubleVal2) {
      return targetMotionTracker.predictPosition(doubleVal + doubleVal2).add(vec);
   }

   private boolean isShotBlockedByOrb(BowWeaponHandler.ShotSolution shotSolution) {
      Rotation solvedRotation = shotSolution.getSolvedRotation();
      boolean flag;
      if (solvedRotation != null) {
         Rotation rotation = solvedRotation;
         flag = JumpTrajectorySimulator.INSTANCE.isPosition(MinecraftAccessor.getPlayer().getEyePosition(), rotation);
      } else {
         flag = false;
      }

      return flag;
   }

   private PathfindingEngine.Settings buildPathOptions(FireVeilController.CombatSettings combatSettings, double doubleVal, boolean flag, boolean flag2, Function0 action) {
        return BowWeaponHandlerTasks.buildPathOptions(this, combatSettings, doubleVal, flag, flag2, action);
    }

   public final Vec3 computeEntityAimPoint(LivingEntity livingEntity) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      Vec3 vec = player.position();
      Vec3 vec2 = livingEntity.position();
      double eyeHeight = (double)player.getEyeHeight();
      double speed = BowStats.COMPANION.resolveBowStatsForLabel(this.getHeldWeaponId()).getSpeed();
      AABB boundingBox = livingEntity.getBoundingBox();
      Vec3 desiredAimOffset2 = this.desiredAimOffset;
      if (this.desiredAimOffset == null) {
         desiredAimOffset2 = new Vec3(0.0, (double)livingEntity.getBbHeight() * 0.6, 0.0);
      }

      Vec3 vec3 = vec2.add(desiredAimOffset2);
      double value = (this.settings.getWeaponRange() - this.settings.getMinRange()) / 3.0;
      List list = value <= 0.0
         ? CollectionsKt.listOf(Double.valueOf(this.settings.getMinRange()))
         : SequencesKt.toList(
            SequencesKt.takeWhile(
               SequencesKt.generateSequence(Double.valueOf(this.settings.getMinRange()), ((kotlin.jvm.functions.Function1) number -> BowWeaponHandler.stepRangeRing(value, KotlinReflectBridge.unboxDouble(number)))),
               ((kotlin.jvm.functions.Function1) number -> BowWeaponHandler.isWithinMaxRange(this, KotlinReflectBridge.unboxDouble(number)))
            )
         );
      double value2 = Math.max(MobHeadTextureUtil.resolveDistanceForPlayer(player), 3.0);
      boolean flag = WorldUtils.horizontalDistance(vec, vec2) > this.settings.getWeaponRange() || vec2.y - player.getY() > value2;
      Double[] doubleVals = new Double[]{player.getY(), vec2.y, MobHeadTextureUtil.resolveVecForEntity(livingEntity).y};
      Iterable iterable = CollectionsKt.listOf(doubleVals);
      HashSet set = new HashSet();
      ArrayList list2 = new ArrayList();

      for (Object item : iterable) {
         double value3 = ((Number)item).doubleValue();
         Integer intVal = (int)value3;
         if (set.add(intVal)) {
            list2.add(item);
         }
      }

      List list3 = list2;
      ArrayList list4 = new ArrayList();
      Iterator it = list3.iterator();

      while (it.hasNext()) {
         double value4 = ((Number)it.next()).doubleValue();
         Iterator it2 = list.iterator();

         while (it2.hasNext()) {
            double value5 = ((Number)it2.next()).doubleValue();

            for (int i = 0; i < 24; i++) {
               double value6 = (Math.PI * 2) * (double)i / (double)24;
               Vec3 vec4 = this.resolveStandPosition(new Vec3(vec2.x + value5 * Math.cos(value6), value4, vec2.z + value5 * Math.sin(value6)));
               if (vec4 != null) {
                  Vec3 vec5 = vec4;
                  if (!this.isPositionBlacklisted(vec5)) {
                     Iterable blacklistedAreas2 = this.blacklistedAreas;
                     boolean matched;
                     if (blacklistedAreas2 instanceof Collection && ((Collection)blacklistedAreas2).isEmpty()) {
                        matched = false;
                     } else {
                        Iterator it3 = blacklistedAreas2.iterator();

                        matched = false;
                        while (it3.hasNext()) {

                           Object obj = it3.next();
                           SpatialRegion spatialRegion = (SpatialRegion)obj;
                           if (spatialRegion.containsPoint(vec5)) {
                              matched = true;
                              break;
                           }
                        }
                     }

                     if (!matched && (flag || !(vec5.y - player.getY() > value2))) {
                        double value7 = WorldUtils.horizontalDistance(vec5, vec) * 2.0 + Math.abs(vec5.y - player.getY()) * 22.0;
                        if (vec5.y > player.getY() + 0.75) {
                           value7 += 35.0;
                        }

                        if (vec5.y > player.getY() + value2) {
                           value7 += 120.0;
                        }

                        list4.add(new BowWeaponHandler.ScoredStandSpot(vec5, value7));
                     }
                  }
               }
            }
         }
      }

      List list5 = list4;
      if (list5.size() > 1) {
         CollectionsKt.sortWith(list5, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         BowWeaponHandler.ScoredStandSpot cmpScoredStandSpot = (BowWeaponHandler.ScoredStandSpot)_cmpA1;
         Comparable cmpCost = cmpScoredStandSpot.getCost();
         cmpScoredStandSpot = (BowWeaponHandler.ScoredStandSpot)_cmpB1;
         Comparable cmpComparable = cmpCost;
         return ComparisonsKt.compareValues(cmpComparable, cmpScoredStandSpot.getCost());
      }));
      }

      BowWeaponHandler.ScoredStandSpot scoredStandSpot = null;
      BowWeaponHandler.ScoredStandSpot scoredStandSpot2 = null;

      for (BowWeaponHandler.ScoredStandSpot scoredStandSpot3 : ((Iterable<BowWeaponHandler.ScoredStandSpot>)(list4))) {
         Double value8 = this.settings.isPreferFullVisibility() ? (scoredStandSpot2 != null ? scoredStandSpot2.getCost() : null) : (scoredStandSpot != null ? scoredStandSpot.getCost() : null);
         if (value8 != null && scoredStandSpot3.getCost() >= value8) {
            break;
         }

         Vec3 vec6 = scoredStandSpot3.getPosition().add(0.0, eyeHeight, 0.0);
         Vec3 vec7 = BowTrajectorySolver.INSTANCE.arrowSpawnOrigin(vec6);
         BowTrajectorySolver.AimSolution aimSolution = BowTrajectorySolver.INSTANCE.solveLeadingAim(vec7, speed, ((kotlin.jvm.functions.Function1) number -> BowWeaponHandler.constantTargetPoint(vec3, KotlinReflectBridge.unboxDouble(number))));
         if (aimSolution != null) {
            BowTrajectorySolver.AimSolution aimSolution2 = aimSolution;
            if (!JumpTrajectorySimulator.INSTANCE.isPosition(vec6, aimSolution2.getRotation()) && landsOnBoxDefault(this, vec7, aimSolution2.getVelocity(), boundingBox, 0.0, 8, null)) {
               double value9 = scoredStandSpot3.getCost() + (this.hasAdjacentStandableNeighbor(scoredStandSpot3.getPosition()) ? 0.0 : 140.0);
               if (scoredStandSpot == null || value9 < scoredStandSpot.getCost()) {
                  scoredStandSpot = new BowWeaponHandler.ScoredStandSpot(scoredStandSpot3.getPosition(), value9);
               }

               if (this.settings.isPreferFullVisibility() && this.hasFullBoxVisibility(vec6, boundingBox.inflate(0.3))) {
                  double value10 = value9 + Math.abs(scoredStandSpot3.getPosition().y - player.getY()) * 12.5;
                  if (scoredStandSpot2 == null || value10 < scoredStandSpot2.getCost()) {
                     scoredStandSpot2 = new BowWeaponHandler.ScoredStandSpot(scoredStandSpot3.getPosition(), value10);
                  }
               }
            }
         }
      }

      BowWeaponHandler.ScoredStandSpot scoredStandSpot4 = scoredStandSpot2;
      if (scoredStandSpot2 == null) {
         scoredStandSpot4 = scoredStandSpot;
      }

      return scoredStandSpot4 != null ? scoredStandSpot4.getPosition() : null;
   }

   private boolean isMotionTooUncertain(BowWeaponHandler.TargetMotionTracker targetMotionTracker, double doubleVal) {
      return !this.settings.isExplosiveArrows() && targetMotionTracker.getVelocityJitter() * doubleVal > 0.4;
   }

   public static final boolean testTrackedArrowLanding(BowWeaponHandler bowWeaponHandler, BowWeaponHandler.TargetMotionTracker targetMotionTracker, double doubleVal, double doubleVal2, Vec3 vec, Vec3 vec2, int idx) {
      return bowWeaponHandler.landsOnTrackedTarget(vec, vec2, targetMotionTracker, doubleVal + (double)idx, doubleVal2);
   }

   public static final String formatWaitingLog() {
      return "Waiting for the next click";
   }

   private void handleStationaryMode(BowWeaponHandler.ShotSolution shotSolution, FireVeilController.CombatSettings combatSettings) {
      if (this.wasMovingMode) {
         this.wasMovingMode = false;
         this.entityPathTarget = null;
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
      }

      MovementController.OverrideClientInput.setOverridesDefault(
         MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, (Boolean)this.settings.getShouldSneak().invoke(), null, 95, null
      );
      if (this.settings.isDontCountLos() || shotSolution.isWillHit() || this.ticksWithoutShot <= this.maxNoShotGraceTicks) {
         this.aimAtSolution(shotSolution, combatSettings);
      }
   }

   public static final BowWeaponHandler.Companion getCOMPANION() {
      return COMPANION;
   }

   public final boolean isShotClear(Rotation rotation, BowWeaponHandler.TargetMotionTracker targetMotionTracker, String str) {
      double value = BowTrajectorySolver.arrowSpawnOriginDefault(BowTrajectorySolver.INSTANCE, null, 1, null).distanceTo(targetMotionTracker.getInterpolatedPos())
         / BowStats.COMPANION.resolveBowStatsForLabel(str).getSpeed();
      return !this.isMotionTooUncertain(targetMotionTracker, this.computeLeadTicks(targetMotionTracker) + value) && this.checkArrowsLand(rotation, targetMotionTracker, str, false);
   }

   public static final String formatFiringLog() {
      return "Firing";
   }

   private boolean testMultiArrowSpread(Vec3 vec, Rotation rotation, BowStats bowStats, Function3 content) {
        return BowWeaponHandlerTasks.testMultiArrowSpread(this, vec, rotation, bowStats, content);
    }

   private boolean landsOnTrackedTarget(Vec3 vec, Vec3 vec2, BowWeaponHandler.TargetMotionTracker targetMotionTracker, double doubleVal, double doubleVal2) {
      BowTrajectorySolver.TrajectoryImpact trajectoryImpact = BowTrajectorySolver.traceMovingTargetDefault(
         BowTrajectorySolver.INSTANCE, vec, vec2, ((kotlin.jvm.functions.Function1) number -> BowWeaponHandler.predictDeflatedBox(targetMotionTracker, doubleVal, doubleVal2, KotlinReflectBridge.unboxInt(number))), 0, 8, null
      );
      if (trajectoryImpact == null) {
         return false;
      } else {
         BowTrajectorySolver.TrajectoryImpact trajectoryImpact2 = trajectoryImpact;
         if (!trajectoryImpact2.isHitTarget() && this.settings.isExplosiveArrows()) {
            Vec3 vec3 = targetMotionTracker.predictPosition(doubleVal + (double)trajectoryImpact2.getTick());
            return this.hasExplosiveSplashLine(trajectoryImpact2.getPreviousPoint(), targetMotionTracker.getBoundingBoxAt(vec3), vec3, 3.0 - doubleVal2);
         } else {
            return trajectoryImpact2.isHitTarget();
         }
      }
   }

   public final boolean hasClearShotToBox(Vec3 vec3, Rotation rotation, AABB bounds, String str) {
      Vec3 vec4 = BowTrajectorySolver.INSTANCE.arrowSpawnOrigin(vec3);
      BowStats bowStats = BowStats.COMPANION.resolveBowStatsForLabel(str);
      double value = this.computeInaccuracyDeflation(bounds.getXsize(), vec4.distanceTo(bounds.getBottomCenter()), bowStats.getScatter());
      return this.testMultiArrowSpread(vec4, rotation, bowStats, ((kotlin.jvm.functions.Function3) (vec, vec2, number) -> BowWeaponHandler.testStaticArrowLanding(this, bounds, value, (Vec3) vec, (Vec3) vec2, KotlinReflectBridge.unboxInt(number))));
   }

   public static boolean landsOnBoxDefault(BowWeaponHandler bowWeaponHandler, Vec3 vec, Vec3 vec2, AABB bounds, double doubleVal, int idx, Object obj) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: landsOn");
      } else {
         if ((idx & 8) != 0) {
            doubleVal = 0.0;
         }

         return bowWeaponHandler.landsOnBox(vec, vec2, bounds, doubleVal);
      }
   }

   public static final void onPathArrived(Function0 action, PathfindingEngine.Settings settings2) {
      action.invoke();
      Runnable callback = settings2.getCallback();
      if (callback != null) {
         callback.run();
      }
   }

   public static final Unit clearPathfinderFlag(BowWeaponHandler bowWeaponHandler) {
      bowWeaponHandler.usingPathfinder = false;
      return Unit.INSTANCE;
   }

   public static final Double stepRangeRing(double doubleVal, double doubleVal2) {
      return doubleVal2 + doubleVal;
   }

   @Override
   public void beginEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
      this.blacklistedAreas = combatSettings.getBlacklistedAreas();
      LivingEntity targetEntity = combatTarget.getTargetEntity();
      BowWeaponHandler.ShotSolution shotSolution = this.solveShotForEntity(targetEntity);
      boolean isShotBlockedByOrb = this.isShotBlockedByOrb(shotSolution);
      boolean flag = this.settings.isDontCountLos() || shotSolution.isWillHit() && !isShotBlockedByOrb;
      if (flag) {
         this.ticksWithoutShot = 0;
         this.maxNoShotGraceTicks = Random.Default.nextInt(5, 13);
      } else {
         int idx = this.ticksWithoutShot++;
      }

      if (combatSettings.isNoWalking()) {
         this.handleStationaryMode(shotSolution, combatSettings);
      } else {
         this.wasMovingMode = true;
         boolean matched = (Boolean)this.settings.getShouldSneak().invoke();
         Vec3 vec = MinecraftAccessor.getPlayer().position();
         double horizDist = WorldUtils.horizontalDistance(vec, targetEntity.position());
         boolean matched2 = horizDist <= this.settings.getWeaponRange();
         boolean matched3 = horizDist < this.settings.getMinRange();
         boolean matched4 = !flag && this.standingInPosition && this.ticksWithoutShot <= this.maxNoShotGraceTicks;
         if (!Objects.equals(this.entityPathTarget != null ? (LivingEntity)this.entityPathTarget.getEntity() : null, targetEntity)) {
            this.entityPathTarget = null;
         }

         this.logBowState(
            shotSolution.isWillHit() + " " + isShotBlockedByOrb + " " + matched2 + " " + matched3 + " " + this.standingInPosition + " " + this.usingPathfinder + " " + matched,
            true,
            ((kotlin.jvm.functions.Function0) () -> BowWeaponHandler.formatMoveStateLog(shotSolution, isShotBlockedByOrb, horizDist, this, matched))
         );
         if (isShotBlockedByOrb) {
            this.usingPathfinder = true;
         }

         if ((flag || matched4) && matched2 && !matched3) {
            this.enterStandingState(matched);
            this.aimAtSolution(shotSolution, combatSettings);
         } else {
            double value = this.settings.isExplosiveArrows() ? 0.45 : 0.75;
            double value2 = this.settings.isExplosiveArrows() ? 0.12 : 0.35;
            float yaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, targetEntity.position(), null, 2, null).getYaw();
            if (flag && matched3) {
               this.aimAtSolution(shotSolution, combatSettings);
               Float[] floatVals = new Float[]{yaw + 180.0F, yaw - 90.0F, yaw + 90.0F};
               Iterator it = CollectionsKt.listOf(floatVals).iterator();

               while (it.hasNext()) {
                  float amount = ((Number)it.next()).floatValue();
                  Pair pair = JumpTrajectorySimulator.invokeWithDefaultsPrimary(JumpTrajectorySimulator.INSTANCE, amount, 0.75, false, 0, 0.0, 0, null, 124, null);
                  if ((Boolean)pair.getFirst() && WorldUtils.horizontalDistance((Vec3)pair.getSecond(), targetEntity.position()) > horizDist) {
                     Iterable blacklistedAreas2 = this.blacklistedAreas;
                     boolean matched5;
                     if (blacklistedAreas2 instanceof Collection && ((Collection)blacklistedAreas2).isEmpty()) {
                        matched5 = true;
                     } else {
                        Iterator it2 = blacklistedAreas2.iterator();

                        matched5 = true;
                        while (it2.hasNext()) {

                           Object obj = it2.next();
                           SpatialRegion spatialRegion = (SpatialRegion)obj;
                           if (spatialRegion.containsPoint((Vec3)pair.getSecond())) {
                              matched5 = false;
                              break;
                           }
                        }
                     }

                     if (matched5) {
                        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                        this.entityPathTarget = null;
                        this.standingInPosition = false;
                        float yRot = MinecraftAccessor.getPlayer().getYRot();
                        boolean matched6 = !matched;
                        MovementController.moveAlongYawDefault(MovementController.INSTANCE, amount, yRot, false, matched, matched6, 4, null);
                        return;
                     }
                  }
               }

               this.enterStandingState(matched);
            } else {
               this.standingInPosition = false;
               this.keepAimingTicks = !this.settings.isDontCountLos() && !shotSolution.isWillHit() && !this.hasDirectEyeLine(targetEntity) ? this.keepAimingTicks - 1 : 10;
               boolean matched7 = this.keepAimingTicks > 0;
               if (matched7) {
                  this.aimAtSolution(shotSolution, combatSettings);
               }

               Vec3 cachedStandSpot2 = this.getCachedStandSpot(targetEntity);
               if (cachedStandSpot2 != null && this.entityPathTarget == null) {
                  this.entityPathTarget = this.createEntityFollowGoal(targetEntity, ((kotlin.jvm.functions.Function1) livingEntity -> BowWeaponHandler.resolveCachedStandSpot(this, cachedStandSpot2, (LivingEntity) livingEntity)));
               }

               if (cachedStandSpot2 == null) {
                  PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                  this.stopMovementAndApplySneak(matched);
                  this.entityPathTarget = null;
                  this.logBowState("no spot", true, ((kotlin.jvm.functions.Function0) BowWeaponHandler::formatNoSpotLog));
                  Runnable failCallback = combatSettings.getFailCallback();
                  if (failCallback != null) {
                     failCallback.run();
                  }
               } else {
                  Vec3 vec2;
                  label223: {
                     if (this.entityPathTarget != null) {
                        vec2 = this.entityPathTarget.getTargetPosition();
                        if (vec2 != null) {
                           break label223;
                        }
                     }

                     vec2 = cachedStandSpot2;
                  }

                  Vec3 vec3 = vec2;
                  if (vec.distanceTo(vec3) <= value) {
                     this.aimAtSolution(shotSolution, combatSettings);
                     PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                     if (vec.distanceTo(vec3) > value2) {
                        float yaw2 = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec3, null, 2, null).getYaw();
                        float yRot2 = MinecraftAccessor.getPlayer().getYRot();
                        MovementController.moveAlongYawDefault(MovementController.INSTANCE, yaw2, yRot2, false, matched, false, 4, null);
                     } else {
                        this.blacklistPosition(vec3);
                        this.cachedStandTick = Integer.MIN_VALUE;
                        this.entityPathTarget = null;
                        this.usingPathfinder = true;
                        this.stopMovementAndApplySneak(matched);
                        this.collisionTicks = 0;
                     }
                  } else {
                     if (!this.usingPathfinder && matched2) {
                        float yaw3 = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec3, null, 2, null).getYaw();
                        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                        float yRot3 = MinecraftAccessor.getPlayer().getYRot();
                        boolean matched8 = !matched;
                        MovementController.moveAlongYawDefault(MovementController.INSTANCE, yaw3, yRot3, false, matched, matched8, 4, null);
                        if (MinecraftAccessor.getPlayer().horizontalCollision) {
                           int index = this.collisionTicks++;
                        } else {
                           this.collisionTicks = 0;
                        }

                        if (this.collisionTicks > 5 || !JumpTrajectorySimulator.invokeWithDefaults(JumpTrajectorySimulator.INSTANCE, yaw3, 0.0, false, 0, 0.0, 0, null, 126, null)) {
                           this.usingPathfinder = true;
                           this.collisionTicks = 0;
                        }
                     } else {
                        PathfindingEngine.handlePathfindingEngineAlt(
                           PathfindingEngine.INSTANCE,
                           this.entityPathTarget,
                           null,
                           this.buildPathOptions(combatSettings, value, matched, matched7, ((kotlin.jvm.functions.Function0) () -> BowWeaponHandler.clearPathfinderFlag(this))),
                           null,
                           10,
                           null
                        );
                     }
                  }
               }
            }
         }
      }
   }

   public static final Vec3 resolveCachedStandSpot(BowWeaponHandler bowWeaponHandler, Vec3 vec, LivingEntity livingEntity) {
      Vec3 cachedStandSpot2 = bowWeaponHandler.getCachedStandSpot(livingEntity);
      if (cachedStandSpot2 == null) {
         cachedStandSpot2 = vec;
      }

      return cachedStandSpot2;
   }

   public final BowWeaponHandler.BowWeaponSettings getAimProfile() {
      return this.settings;
   }

   @Override
   public boolean tickEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
      LivingEntity targetEntity = combatTarget.getTargetEntity();
      BowWeaponHandler.ShotSolution shotSolution = this.solveShotForEntity(targetEntity);
      boolean flag = (Boolean)this.settings.getUseRightClick().invoke();
      boolean matched = (Boolean)this.settings.getUseLeftClick().invoke();
      boolean isStatePrimary = JumpTrajectorySimulator.INSTANCE.isStatePrimary();
      BowWeaponHandler.TargetMotionTracker orCreateMotionTracker = this.getOrCreateMotionTracker(targetEntity);
      boolean isMotionTooUncertain = this.isMotionTooUncertain(orCreateMotionTracker, shotSolution.getLeadTicks() + shotSolution.getFlightTicks());
      Rotation rotation = Rotation.COMPANION.resolveRotationAlt(MinecraftAccessor.getPlayer());
      Rotation rotation2 = Rotation.COMPANION.resolveRotation(MinecraftAccessor.getPlayer());
      boolean matched2 = this.settings.isPointBlank()
         && this.settings.isExplosiveArrows()
         && MinecraftAccessor.getPlayer().getEyePosition().distanceTo(targetEntity.position()) <= 3.0;
      boolean matched3 = flag && !isStatePrimary && !isMotionTooUncertain && (matched2 || this.willCurrentAimHit(targetEntity, rotation));
      boolean matched4 = matched && !isStatePrimary && !isMotionTooUncertain && (matched2 || this.willCurrentAimHit(targetEntity, rotation2));
      if (matched4 && MinecraftAccessor.getInstance().hitResult instanceof EntityHitResult && matched3) {
         matched4 = false;
      }

      if (!matched3) {
         releaseUseKeyDefault(this, false, 1, null);
      }

      boolean matched5 = false;
      if (matched3 && this.settings.isHoldRightClick() && this.holdRightClickTick()) {
         matched5 = true;
      }

      boolean matched6 = matched3 && !this.settings.isHoldRightClick();
      if (!matched6 && !matched4) {
         this.clickScheduler.chargeAccumulator();
      } else {
         boolean matched7 = matched4 && (!matched6 || this.alternateToLeftClick);
         int idx = this.clickScheduler.pollClickCount();

         for (int i = 0; i < idx; i++) {
            if (matched7) {
               InputController.INSTANCE.leftClick();
            } else {
               InputController.INSTANCE.rightClick();
            }
         }

         if (idx > 0) {
            matched5 = true;
            if (matched6 && matched4) {
               this.alternateToLeftClick = !matched7;
            }
         }
      }

      if (matched5) {
         this.logBowState("firing", false, ((kotlin.jvm.functions.Function0) BowWeaponHandler::formatFiringLog));
         if (combatSettings.isOneTap()) {
            Runnable onKillCallback = combatSettings.getOnKillCallback();
            if (onKillCallback != null) {
               onKillCallback.run();
            }

            FireVeilController.INSTANCE.stopTask();
         }

         FireVeilController.INSTANCE.setCount(combatSettings);
         return true;
      } else {
         if (matched3 || matched4) {
            this.logBowState("waiting", false, ((kotlin.jvm.functions.Function0) BowWeaponHandler::formatWaitingLog));
         } else if (isMotionTooUncertain) {
            this.logBowState("unsure", false, ((kotlin.jvm.functions.Function0) () -> BowWeaponHandler.formatUnsureLog(orCreateMotionTracker)));
         } else {
            this.logBowState("miss " + shotSolution.isWillHit(), false, ((kotlin.jvm.functions.Function0) () -> BowWeaponHandler.formatMissLog(shotSolution, flag, rotation, rotation2)));
         }

         return false;
      }
   }

   private Vec3 getCachedStandSpot(LivingEntity cachedStandTarget2) {
        return BowWeaponHandlerTasks.getCachedStandSpot(this, cachedStandTarget2);
    }

   public static final int getJUMP_ARC_PEAK_TICK() {
      return JUMP_ARC_PEAK_TICK;
   }

   public static final String formatMissLog(BowWeaponHandler.ShotSolution shotSolution, boolean flag, Rotation rotation, Rotation rotation2) {
      Rotation solvedRotation = shotSolution.getSolvedRotation();
      String str;
      if (solvedRotation != null) {
         Rotation rotation3 = solvedRotation;
         str = NebulaRuntime.formatTextAlt((flag ? rotation : rotation2).computeDistance(rotation3));
      } else {
         str = null;
      }

      return "Holding fire: no arrow from the view hits, view " + str + "\u00b0 off the solved one, which " + (shotSolution.isWillHit() ? "hits" : "misses");
   }

   private void stopMovementAndApplySneak(boolean flag) {
      MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
      MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, flag, null, 95, null);
   }

   private double computeInaccuracyDeflation(double doubleVal, double doubleVal2, double doubleVal3) {
      if (this.settings.isExplosiveArrows()) {
         return 0.5;
      } else {
         double value = doubleVal2 * Math.tan(Math.toRadians(doubleVal3));
         return Math.min(Math.max(0.2, value), doubleVal * 0.4);
      }
   }

   public static final String formatMoveStateLog(BowWeaponHandler.ShotSolution shotSolution, boolean flag, double doubleVal, BowWeaponHandler bowWeaponHandler, boolean flag2) {
        return BowWeaponHandlerTasks.formatMoveStateLog(shotSolution, flag, doubleVal, bowWeaponHandler, flag2);
    }

   private boolean hasExplosiveSplashLine(Vec3 vec, AABB bounds, Vec3 vec2, double doubleVal) {
        return BowWeaponHandlerTasks.hasExplosiveSplashLine(this, vec, bounds, vec2, doubleVal);
    }

   public static final AABB predictDeflatedBox(BowWeaponHandler.TargetMotionTracker targetMotionTracker, double doubleVal, double doubleVal2, int idx) {
      return targetMotionTracker.getBoundingBoxAt(targetMotionTracker.predictPosition(doubleVal + (double)idx)).deflate(doubleVal2);
   }

   public static final String formatNoSpotLog() {
      return "No standing spot has a shot at the target, failing";
   }

   private BowWeaponHandler.ShotSolution solveShotForEntity(LivingEntity livingEntity) {
      Pair pair = null;
      Pair pair2 = null;
      Rotation rotation = null;
      LocalPlayer player = MinecraftAccessor.getPlayer();
      int tickCount = player.tickCount;
      if (this.cachedSolution != null) {
         BowWeaponHandler.ShotSolution cachedSolution2 = this.cachedSolution;
         if (cachedSolution2.getTick() == tickCount && cachedSolution2.getEntity() == livingEntity) {
            return cachedSolution2;
         }
      }

      BowWeaponHandler.TargetMotionTracker targetMotionTracker;
      Vec3 vec;
      double value;
      Vec3 vec2;
      double value2;
      Vec3 vec3;
      label218: {
         targetMotionTracker = this.getOrCreateMotionTracker(livingEntity);
         targetMotionTracker.update(tickCount);
         vec = player.getEyePosition();
         vec2 = BowTrajectorySolver.INSTANCE.arrowSpawnOrigin(vec);
         value2 = BowStats.COMPANION.resolveBowStatsForLabel(this.getHeldWeaponId()).getSpeed();
         value = this.computeLeadTicks(targetMotionTracker) + (((Boolean)(this.settings.getUseLeftClick().invoke())).booleanValue() && (!((Boolean)(this.settings.getUseRightClick().invoke())).booleanValue()) ? 1.0 : 0.0);
         if (this.desiredAimOffset != null) {
            Vec3 desiredAimOffset2 = this.desiredAimOffset;
            this.aimOffsetHoldTicks += -1;
            vec3 = this.aimOffsetHoldTicks > 0 ? desiredAimOffset2 : null;
            if ((this.aimOffsetHoldTicks > 0 ? desiredAimOffset2 : null) != null) {
               break label218;
            }
         }

         Vec3 vec4 = this.rollAimOffset(livingEntity);
         this.desiredAimOffset = vec4;
         this.aimOffsetHoldTicks = Random.Default.nextInt(30, 81);
         vec3 = vec4;
      }

      Vec3 vec5;
      label212: {
         vec5 = vec3;
         if (this.smoothedAimOffset != null) {
            Vec3 smoothedAimOffset2 = this.smoothedAimOffset;
            vec3 = smoothedAimOffset2.add(vec5.subtract(smoothedAimOffset2).scale(0.3));
            if (vec3 != null) {
               break label212;
            }
         }

         vec3 = vec5;
      }

      Vec3 vec6 = vec3;
      Object obj = null;
      obj = vec6;
      Object item = null;
      item = this.solveCandidateOffset(vec2, value2, targetMotionTracker, value, vec6);
      boolean flag = false;
      if ((!(item != null) || (!((BowWeaponHandler.BallisticCandidate)item).isWillHit())) && !Objects.equals(vec6, vec5)) {
         BowWeaponHandler.BallisticCandidate ballisticCandidate = this.solveCandidateOffset(vec2, value2, targetMotionTracker, value, vec5);
         if (ballisticCandidate != null) {
            BowWeaponHandler.BallisticCandidate ballisticCandidate2 = ballisticCandidate;
            BowWeaponHandler.BallisticCandidate ballisticCandidate3 = ballisticCandidate2.isWillHit() ? ballisticCandidate2 : null;
            if (ballisticCandidate3 != null) {
               BowWeaponHandler.BallisticCandidate ballisticCandidate4 = ballisticCandidate3;
               obj = vec5;
               item = ballisticCandidate4;
            }
         }
      }

      if (!(item != null) || (!((BowWeaponHandler.BallisticCandidate)item).isWillHit())) {
         int offsetRescanCooldown2 = this.offsetRescanCooldown;
         this.offsetRescanCooldown = offsetRescanCooldown2 + -1;
         if (offsetRescanCooldown2 <= 0) {
            Iterator it = this.generateFallbackOffsets(livingEntity, vec5).iterator();

            pair = null;
            while (it.hasNext()) {

               label190: {
                  Vec3 vec7 = (Vec3)it.next();
                  BowWeaponHandler.BallisticCandidate ballisticCandidate5 = this.solveCandidateOffset(vec2, value2, targetMotionTracker, value, vec7);
                  if (ballisticCandidate5 != null) {
                     BowWeaponHandler.BallisticCandidate ballisticCandidate6 = ballisticCandidate5;
                     BowWeaponHandler.BallisticCandidate ballisticCandidate7 = ballisticCandidate6.isWillHit() ? ballisticCandidate6 : null;
                     if (ballisticCandidate7 != null) {
                        BowWeaponHandler.BallisticCandidate ballisticCandidate8 = ballisticCandidate7;
                        pair2 = TuplesKt.to(vec7, ballisticCandidate8);
                        break label190;
                     }
                  }

                  pair2 = null;
               }

               Pair pair3 = pair2;
               if (pair3 != null) {
                  pair = pair3;
                  break;
               }
            }

            Pair pair4 = pair;
            if (pair4 != null) {
               obj = pair4.getFirst();
               item = pair4.getSecond();
               this.desiredAimOffset = (Vec3)pair4.getFirst();
               this.aimOffsetHoldTicks = Random.Default.nextInt(30, 81);
               flag = true;
            } else {
               this.offsetRescanCooldown = 3;
            }
         }
      }

      BowWeaponHandler.BallisticCandidate ballisticCandidate9;
      label180: {
         this.smoothedAimOffset = (Vec3)obj;
         ballisticCandidate9 = (BowWeaponHandler.BallisticCandidate)item;
         if (ballisticCandidate9 != null) {
            BowTrajectorySolver.AimSolution trajectory = ballisticCandidate9.getTrajectory();
            if (trajectory != null) {
               rotation = trajectory.getRotation();
               break label180;
            }
         }

         rotation = null;
      }

      Rotation rotation2 = rotation;
      Rotation rotation3 = Rotation.COMPANION.resolveRotationSecondary(livingEntity.position().add((Vec3)obj), vec);
      BowWeaponHandler.ShotSolution shotSolution;
      if (this.cachedSolution != null) {
         BowWeaponHandler.ShotSolution cachedSolution3 = this.cachedSolution;
         shotSolution = cachedSolution3.getEntity() == livingEntity ? cachedSolution3 : null;
      } else {
         shotSolution = null;
      }

      BowWeaponHandler.ShotSolution shotSolution2 = shotSolution;
      if (rotation2 != null && (shotSolution2 != null ? shotSolution2.getSolvedRotation() : null) != null) {
         Rotation rotation4 = shotSolution2.getSolvedRotation().resolveRotationSecondary(rotation2);
         Rotation rotation5 = shotSolution2.getDirectRotation().resolveRotationSecondary(rotation3);
         if ((float)Math.hypot((double)(rotation4.getYaw() - rotation5.getYaw()), (double)(rotation4.getPitch() - rotation5.getPitch())) > 2.5F) {
            flag = true;
         }
      }

      int idx = tickCount;
      LivingEntity livingEntity2 = livingEntity;
      Rotation rotation6 = rotation2;
      Rotation rotation7 = rotation3;
      boolean matched = (ballisticCandidate9 != null) && (ballisticCandidate9.isWillHit());
      Vec3 vec8 = (Vec3)obj;
      Vec3 vec9;
      if (ballisticCandidate9 != null) {
         Vec3 vec10 = vec8;
         boolean matched2 = matched;
         Vec3 vec11 = vec.add(ballisticCandidate9.getTrajectory().getRotation().getPosition().scale(vec.distanceTo(ballisticCandidate9.getInterceptPos())));
         idx = tickCount;
         livingEntity2 = livingEntity;
         rotation6 = rotation2;
         rotation7 = rotation3;
         matched = matched2;
         vec8 = vec10;
         vec9 = vec11;
      } else {
         vec9 = null;
      }

      double value3;
      Vec3 vec12;
      label171: {
         vec12 = (Vec3)obj;
         if (ballisticCandidate9 != null) {
            BowTrajectorySolver.AimSolution trajectory2 = ballisticCandidate9.getTrajectory();
            if (trajectory2 != null) {
               value3 = trajectory2.getFlightTicks();
               break label171;
            }
         }

         value3 = 0.0;
      }

      double value4;
      double value5;
      label166: {
         value5 = this.computeAimToleranceRadius(livingEntity, vec12, value3);
         if (ballisticCandidate9 != null) {
            BowTrajectorySolver.AimSolution trajectory3 = ballisticCandidate9.getTrajectory();
            if (trajectory3 != null) {
               value4 = trajectory3.getFlightTicks();
               break label166;
            }
         }

         value4 = 0.0;
      }

      double value6 = value4;
      double value7 = value5;
      Vec3 vec13 = vec9;
      Vec3 vec14 = vec8;
      boolean matched3 = matched;
      Rotation rotation8 = rotation7;
      Rotation rotation9 = rotation6;
      LivingEntity livingEntity3 = livingEntity2;
      int index = idx;
      BowWeaponHandler.ShotSolution shotSolution3 = new BowWeaponHandler.ShotSolution(index, livingEntity3, rotation9, rotation8, matched3, vec14, vec13, value7, value6, value, flag);
      this.cachedSolution = shotSolution3;
      return shotSolution3;
   }

   private boolean hasAdjacentStandableNeighbor(Vec3 vec) {
        return BowWeaponHandlerTasks.hasAdjacentStandableNeighbor(this, vec);
    }

   private BowWeaponHandler.BallisticCandidate solveCandidateOffset(Vec3 vec, double doubleVal, BowWeaponHandler.TargetMotionTracker targetMotionTracker, double doubleVal2, Vec3 vec2) {
      BowTrajectorySolver.AimSolution aimSolution = BowTrajectorySolver.INSTANCE.solveLeadingAim(vec, doubleVal, ((kotlin.jvm.functions.Function1) number -> BowWeaponHandler.predictTargetPoint(targetMotionTracker, doubleVal2, vec2, KotlinReflectBridge.unboxDouble(number))));
      if (aimSolution == null) {
         return null;
      } else {
         BowTrajectorySolver.AimSolution aimSolution2 = aimSolution;
         Vec3 vec3 = targetMotionTracker.predictPosition(doubleVal2 + aimSolution2.getFlightTicks()).add(vec2);
         return new BowWeaponHandler.BallisticCandidate(aimSolution2, vec3, landsOnTrackedDefault(this, vec, aimSolution2.getVelocity(), targetMotionTracker, doubleVal2, 0.0, 16, null));
      }
   }

   public BowWeaponHandler() {
      this(null, 1, null);
   }

   public BowWeaponHandler(BowWeaponHandler.BowWeaponSettings settings2) {
      this.settings = settings2;
      this.clickScheduler = new InputController.CpsClicker(9, 12);
      this.maxNoShotGraceTicks = 5;
      this.cachedStandTick = Integer.MIN_VALUE;
      this.blacklistedAreas = CollectionsKt.emptyList();
      this.usingPathfinder = true;
   }

   public BowWeaponHandler(BowWeaponHandler.BowWeaponSettings bowWeaponSettings, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         bowWeaponSettings = new BowWeaponHandler.BowWeaponSettings(0.0, 0.0, null, false, null, null, false, false, false, false, null, false, 4095, null);
      }

      this(bowWeaponSettings);
   }

   static {
      double[] doubleVals = new double[]{0.9, 0.75, 0.6, 0.45, 0.3, 0.15};
      FALLBACK_HEIGHT_FRACTIONS = doubleVals;
      doubleVals = new double[]{0.0, -0.35, 0.35};
      FALLBACK_LATERAL_FRACTIONS = doubleVals;
      List listBuilder = CollectionsKt.createListBuilder();
      List list = listBuilder;
      double doubleVal = 0.0;
      double doubleVal2 = 0.42;
      listBuilder.add(doubleVal);

      while (doubleVal > 0.0 || list.size() == 1) {
         doubleVal = Math.max(doubleVal + doubleVal2, 0.0);
         doubleVal2 = (doubleVal2 - 0.08) * 0.98;
         list.add(doubleVal);
      }

      JUMP_ARC_HEIGHTS = CollectionsKt.toDoubleArray(CollectionsKt.build(listBuilder));
      Iterable indices = ArraysKt.getIndices(JUMP_ARC_HEIGHTS);
      Iterator it = indices.iterator();
      if (!it.hasNext()) {
         throw new NoSuchElementException();
      } else {
         int idx = ((IntIterator)it).nextInt();
         int index;
         if (!it.hasNext()) {
            index = idx;
         } else {
            double doubleVal3 = JUMP_ARC_HEIGHTS[idx];

            do {
               int offset = ((IntIterator)it).nextInt();
               double doubleVal4 = JUMP_ARC_HEIGHTS[offset];
               if (Double.compare(doubleVal3, doubleVal4) < 0) {
                  idx = offset;
                  doubleVal3 = doubleVal4;
               }
            } while (it.hasNext());

            index = idx;
         }

         JUMP_ARC_PEAK_TICK = index;
      }
   }

   private void aimAtSolution(BowWeaponHandler.ShotSolution shotSolution, FireVeilController.CombatSettings combatSettings) {
      Vec3 worldAimPoint = shotSolution.getWorldAimPoint();
      if (worldAimPoint != null) {
         Vec3 vec = worldAimPoint;
         FireVeilController.INSTANCE
            .resolveAltActive(
               new PositionAim(vec, shotSolution.getAimToleranceRadius()), FireVeilController.CombatSettings.invokeWithDefaults(combatSettings, 0.0, 1, null), shotSolution.isSnapRotation()
            );
      }
   }

   @Override
   public void resetStrategy() {
      this.entityPathTarget = null;
      this.lastMoveDebugKey = null;
      this.lastFireDebugKey = null;
      this.cachedStandSpot = null;
      this.cachedStandTarget = null;
      this.cachedStandTick = Integer.MIN_VALUE;
      this.resetFireInputs();
      this.alternateToLeftClick = false;
      this.motionTracker = null;
      this.desiredAimOffset = null;
      this.smoothedAimOffset = null;
      this.cachedSolution = null;
      this.ticksWithoutShot = 0;
      this.standingInPosition = false;
      this.keepAimingTicks = 0;
      this.blacklistedAreas = CollectionsKt.emptyList();
      this.clearPositionBlacklist();
      this.collisionTicks = 0;
      this.usingPathfinder = true;
      this.wasMovingMode = false;
      MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
   }

   private double computeAimToleranceRadius(LivingEntity livingEntity, Vec3 vec, double doubleVal) {
      if (this.settings.isExplosiveArrows()) {
         return 0.8;
      } else {
         double value = BowTrajectorySolver.INSTANCE.margin((int)Math.ceil(doubleVal));
         double value2 = (double)livingEntity.getBbWidth() / 2.0 + value - Math.hypot(vec.x, vec.z);
         double value3 = Math.min(vec.y, (double)livingEntity.getBbHeight() - vec.y) + value;
         return RangesKt.coerceIn(Math.min(value2, value3) * 0.45, 0.1, this.settings.isLeadTarget() ? 0.5 : 1.2);
      }
   }

   private double computeLeadTicks(BowWeaponHandler.TargetMotionTracker targetMotionTracker) {
      return ServerPingTracker.INSTANCE.getDistancePrimary() / 50.0 + (double)Math.min(targetMotionTracker.getTicksSinceMove(), targetMotionTracker.getUpdateIntervalTicks()) + 0.5;
   }

   public static boolean arrowsLandDefault(
      BowWeaponHandler bowWeaponHandler, Rotation rotation, BowWeaponHandler.TargetMotionTracker targetMotionTracker, String str, boolean flag, int idx, Object obj
   ) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: arrowsLand");
      } else {
         if ((idx & 8) != 0) {
            flag = true;
         }

         return bowWeaponHandler.checkArrowsLand(rotation, targetMotionTracker, str, flag);
      }
   }

   private void enterStandingState(boolean flag) {
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      this.usingPathfinder = false;
      this.collisionTicks = 0;
      this.entityPathTarget = null;
      this.standingInPosition = true;
      this.stopMovementAndApplySneak(flag);
   }

   private void releaseUseKey(boolean flag) {
        BowWeaponHandlerTasks.releaseUseKey(this, flag);
    }

   private boolean hasDirectEyeLine(LivingEntity livingEntity) {
        return BowWeaponHandlerTasks.hasDirectEyeLine(this, livingEntity);
    }

   public static final Vec3 constantTargetPoint(Vec3 vec, double doubleVal) {
      return vec;
   }

   private BowWeaponHandler.TargetMotionTracker getOrCreateMotionTracker(LivingEntity livingEntity) {
        return BowWeaponHandlerTasks.getOrCreateMotionTracker(this, livingEntity);
    }

   public static final double[] getJUMP_ARC_HEIGHTS() {
      return JUMP_ARC_HEIGHTS;
   }

   private boolean willCurrentAimHit(LivingEntity livingEntity, Rotation rotation) {
      return arrowsLandDefault(this, rotation, this.getOrCreateMotionTracker(livingEntity), this.getHeldWeaponId(), false, 8, null);
   }

   public static boolean landsOnTrackedDefault(
      BowWeaponHandler bowWeaponHandler, Vec3 vec, Vec3 vec2, BowWeaponHandler.TargetMotionTracker targetMotionTracker, double doubleVal, double doubleVal2, int idx, Object obj
   ) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: lands");
      } else {
         if ((idx & 16) != 0) {
            doubleVal2 = 0.0;
         }

         return bowWeaponHandler.landsOnTrackedTarget(vec, vec2, targetMotionTracker, doubleVal, doubleVal2);
      }
   }

   private List generateFallbackOffsets(LivingEntity livingEntity, Vec3 vec) {
        return BowWeaponHandlerTasks.generateFallbackOffsets(this, livingEntity, vec);
    }

   private boolean holdRightClickTick() {
      this.releaseGraceTicks = Random.Default.nextInt(2, 7);
      if (!this.holdingUseKey) {
         InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyUse);
         this.holdingUseKey = true;
         this.holdUseTicks = 0;
         return true;
      } else {
         this.holdUseTicks++;
         return this.holdUseTicks % 4 == 0;
      }
   }

   public static final String formatUnsureLog(BowWeaponHandler.TargetMotionTracker targetMotionTracker) {
      return "Holding fire: the target's way just changed by " + NebulaRuntime.formatText(targetMotionTracker.getVelocityJitter()) + " blocks a tick";
   }

   private boolean hasFullBoxVisibility(Vec3 vec, AABB bounds) {
        return BowWeaponHandlerTasks.hasFullBoxVisibility(this, vec, bounds);
    }

   public static final boolean testStaticArrowLanding(BowWeaponHandler bowWeaponHandler, AABB bounds, double doubleVal, Vec3 vec, Vec3 vec2, int idx) {
      return bowWeaponHandler.landsOnBox(vec, vec2, bounds, doubleVal);
   }

   public static final boolean isWithinMaxRange(BowWeaponHandler bowWeaponHandler, double doubleVal) {
      return doubleVal <= bowWeaponHandler.settings.getWeaponRange() + 0.01;
   }

   public static final AABB deflateTargetBox(AABB bounds, double doubleVal, int idx) {
      return bounds.deflate(doubleVal);
   }

   private boolean checkArrowsLand(Rotation rotation, BowWeaponHandler.TargetMotionTracker targetMotionTracker, String str, boolean flag) {
      Vec3 vec3 = BowTrajectorySolver.arrowSpawnOriginDefault(BowTrajectorySolver.INSTANCE, null, 1, null);
      BowStats bowStats = BowStats.COMPANION.resolveBowStatsForLabel(str);
      double value = this.computeLeadTicks(targetMotionTracker);
      double value2 = this.computeInaccuracyDeflation((double)targetMotionTracker.getEntity().getBbWidth(), vec3.distanceTo(targetMotionTracker.getEntity().position()), bowStats.getScatter());
      return !flag
         ? this.landsOnTrackedTarget(vec3, BowTrajectorySolver.INSTANCE.initialVelocity(rotation, bowStats.getSpeed()), targetMotionTracker, value, value2)
         : this.testMultiArrowSpread(vec3, rotation, bowStats, ((kotlin.jvm.functions.Function3) (vec, vec2, number) -> BowWeaponHandler.testTrackedArrowLanding(this, targetMotionTracker, value, value2, (Vec3) vec, (Vec3) vec2, KotlinReflectBridge.unboxInt(number))));
   }

   public static final class TargetMotionTracker {
      public final LivingEntity entity;
      public final boolean disableLead;
      public final boolean assumeFlying;
      public final ArrayDeque positionHistory;
      public int lastUpdateTick;
      public int airborneTicks;
      public double lastGroundY;
      public boolean ascending;
      public int ticksSinceMove;
      public int updateIntervalTicks;
      public double velocityJitter;
      public Vec3 estimatedVelocity;

      public TargetMotionTracker(LivingEntity entity2, boolean disableLead2, boolean assumeFlying2) {
         this.entity = entity2;
         this.disableLead = disableLead2;
         this.assumeFlying = assumeFlying2;
         this.positionHistory = new ArrayDeque();
         this.lastUpdateTick = Integer.MIN_VALUE;
         this.lastGroundY = this.entity.getY();
         this.updateIntervalTicks = 3;
         this.estimatedVelocity = Vec3.ZERO;
      }

      public TargetMotionTracker(LivingEntity livingEntity, boolean flag, boolean flag2, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 2) != 0) {
            flag = false;
         }

         if ((idx & 4) != 0) {
            flag2 = false;
         }

         this(livingEntity, flag, flag2);
      }

      public final LivingEntity getEntity() {
         return this.entity;
      }

      public final int getTicksSinceMove() {
         return this.ticksSinceMove;
      }

      public final int getUpdateIntervalTicks() {
         return this.updateIntervalTicks;
      }

      public final double getVelocityJitter() {
         return this.velocityJitter;
      }

      public final Vec3 getEstimatedVelocity() {
         return this.estimatedVelocity;
      }

      public final Vec3 getInterpolatedPos() {
         return this.entity.getInterpolation().position();
      }

      public final boolean isFlyingOrNoGravity() {
         return this.assumeFlying || this.entity.isNoGravity() || this.airborneTicks > 20;
      }

      public final void update(int idx) {
         if (idx != this.lastUpdateTick) {
            this.lastUpdateTick = idx;
            Vec3 interpolatedPos = this.getInterpolatedPos();
            Pair pair = (Pair)this.positionHistory.firstOrNull();
            Vec3 vec = pair != null ? (Vec3)pair.getSecond() : null;
            if (!Objects.equals(interpolatedPos, vec)) {
               if (vec != null && vec.distanceToSqr(interpolatedPos) > 16.0) {
                  this.positionHistory.clear();
               }

               if (vec != null && interpolatedPos.y != vec.y) {
                  this.ascending = interpolatedPos.y > vec.y;
               }

               this.positionHistory.addFirst(TuplesKt.to(idx, interpolatedPos));

               while (this.positionHistory.size() > 6) {
                  this.positionHistory.removeLast();
               }

               this.ticksSinceMove = 0;
               if (this.positionHistory.size() >= 3) {
                  Iterable positionHistory2 = this.positionHistory;
                  Iterator it = positionHistory2.iterator();
                  List list;
                  if (!it.hasNext()) {
                     list = CollectionsKt.emptyList();
                  } else {
                     List list2 = new ArrayList();
                     Object obj = it.next();

                     while (it.hasNext()) {
                        Object item = it.next();
                        Pair pair2 = (Pair)item;
                        Pair pair3 = (Pair)obj;
                        list2.add(((Number)pair3.getFirst()).intValue() - ((Number)pair2.getFirst()).intValue());
                        obj = item;
                     }

                     list = list2;
                  }

                  List list3 = CollectionsKt.sorted(list);
                  int index = ((Number)list3.get(list3.size() / 2)).intValue();
                  this.updateIntervalTicks = RangesKt.coerceIn(index, 1, 10);
               }
            } else {
               int index2 = this.ticksSinceMove++;
            }

            if (this.entity.onGround()) {
               this.airborneTicks = 0;
               this.lastGroundY = interpolatedPos.y;
            } else {
               int index3 = this.airborneTicks++;
            }

            this.estimatedVelocity = this.disableLead ? Vec3.ZERO : this.computeVelocity();
         }
      }

      private Vec3 computeVelocity() {
         this.velocityJitter = 0.0;
         if (this.positionHistory.size() >= 2 && this.ticksSinceMove <= this.updateIntervalTicks + 1) {
            Vec3 vec = this.filterVerticalComponent(
               ((Vec3)((Pair)this.positionHistory.get(0)).getSecond()).subtract((Vec3)((Pair)this.positionHistory.get(1)).getSecond()).scale(1.0 / (double)this.updateIntervalTicks)
            );
            if (this.positionHistory.size() >= 3
               && ((Number)((Pair)this.positionHistory.get(0)).getFirst()).intValue() - ((Number)((Pair)this.positionHistory.get(1)).getFirst()).intValue()
                  <= 2 * this.updateIntervalTicks) {
               Vec3 vec2 = this.filterVerticalComponent(
                  ((Vec3)((Pair)this.positionHistory.get(1)).getSecond()).subtract((Vec3)((Pair)this.positionHistory.get(2)).getSecond()).scale(1.0 / (double)this.updateIntervalTicks)
               );
               Vec3 vec3 = vec.add(vec2).scale(0.5);
               double horizDist = vec.subtract(vec2).horizontalDistance();
               if (horizDist <= Math.max(vec3.horizontalDistance() * 0.7, 0.08)) {
                  return vec3;
               } else {
                  this.velocityJitter = horizDist;
                  return vec;
               }
            } else {
               this.velocityJitter = vec.horizontalDistance();
               return vec;
            }
         } else {
            return Vec3.ZERO;
         }
      }

      private Vec3 filterVerticalComponent(Vec3 vec) {
         return this.isFlyingOrNoGravity() ? vec : new Vec3(vec.x, 0.0, vec.z);
      }

      public final Vec3 predictPosition(double doubleVal) {
         Vec3 interpolatedPos = this.getInterpolatedPos();
         if (this.disableLead) {
            return interpolatedPos;
         } else {
            Vec3 estimatedVelocity2 = this.estimatedVelocity;
            double value;
            if (this.isFlyingOrNoGravity()) {
               value = interpolatedPos.y + estimatedVelocity2.y * doubleVal;
            } else if (this.airborneTicks > 0) {
               Double value2 = BowWeaponHandler.getCOMPANION().findJumpArcTick(interpolatedPos.y - this.lastGroundY, this.ascending);
               if (value2 != null) {
                  double value3 = value2.doubleValue();
                  value = this.lastGroundY + BowWeaponHandler.getCOMPANION().sampleJumpArcHeight(value3 + doubleVal);
               } else {
                  value = interpolatedPos.y;
               }
            } else {
               value = interpolatedPos.y;
            }

            double value4 = value;
            return new Vec3(interpolatedPos.x + estimatedVelocity2.x * doubleVal, value4, interpolatedPos.z + estimatedVelocity2.z * doubleVal);
         }
      }

      public final AABB getBoundingBoxAt(Vec3 vec) {
         return this.entity.getBoundingBox().move(vec.subtract(this.entity.position()));
      }
   
      public TargetMotionTracker(LivingEntity livingEntity) {
         this(livingEntity, false, false, 6, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public TargetMotionTracker(LivingEntity livingEntity, boolean flag) {
         this(livingEntity, flag, false, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static enum AimBodyPart {
      AUTO,
      HEAD,
      CHEST,
      FEET;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class ShotSolution {
      public final int tick;
      public final LivingEntity entity;
      public final Rotation solvedRotation;
      public final Rotation directRotation;
      public final boolean willHit;
      public final Vec3 aimOffset;
      public final Vec3 worldAimPoint;
      public final double aimToleranceRadius;
      public final double flightTicks;
      public final double leadTicks;
      public final boolean snapRotation;

      public ShotSolution(
         int tick2,
         LivingEntity entity2,
         Rotation solvedRotation2,
         Rotation directRotation2,
         boolean willHit2,
         Vec3 aimOffset2,
         Vec3 worldAimPoint2,
         double aimToleranceRadius2,
         double flightTicks2,
         double leadTicks2,
         boolean snapRotation2
      ) {
         this.tick = tick2;
         this.entity = entity2;
         this.solvedRotation = solvedRotation2;
         this.directRotation = directRotation2;
         this.willHit = willHit2;
         this.aimOffset = aimOffset2;
         this.worldAimPoint = worldAimPoint2;
         this.aimToleranceRadius = aimToleranceRadius2;
         this.flightTicks = flightTicks2;
         this.leadTicks = leadTicks2;
         this.snapRotation = snapRotation2;
      }

      public final int getTick() {
         return this.tick;
      }

      public final LivingEntity getEntity() {
         return this.entity;
      }

      public final Rotation getSolvedRotation() {
         return this.solvedRotation;
      }

      public final Rotation getDirectRotation() {
         return this.directRotation;
      }

      public final boolean isWillHit() {
         return this.willHit;
      }

      public final Vec3 getAimOffset() {
         return this.aimOffset;
      }

      public final Vec3 getWorldAimPoint() {
         return this.worldAimPoint;
      }

      public final double getAimToleranceRadius() {
         return this.aimToleranceRadius;
      }

      public final double getFlightTicks() {
         return this.flightTicks;
      }

      public final double getLeadTicks() {
         return this.leadTicks;
      }

      public final boolean isSnapRotation() {
         return this.snapRotation;
      }
   }

   public static final class BowWeaponSettings {
      public final double weaponRange;
      public final double minRange;
      public final Function0 useRightClick;
      public final boolean holdRightClick;
      public final Function0 useLeftClick;
      public final BowWeaponHandler.AimBodyPart bodyPartToAim;
      public final boolean dontCountLos;
      public final boolean explosiveArrows;
      public final boolean pointBlank;
      public final boolean preferFullVisibility;
      public final Function0 shouldSneak;
      public final boolean leadTarget;

      public static final boolean defaultUseLeftClick() {
         return false;
      }

      public static final boolean defaultUseRightClick() {
         return true;
      }

      public final Function0 getShouldSneak() {
         return this.shouldSneak;
      }

      public final boolean isPointBlank() {
         return this.pointBlank;
      }

      public static BowWeaponHandler.BowWeaponSettings copyWithDefaults(
         BowWeaponHandler.BowWeaponSettings bowWeaponSettings,
         double doubleVal,
         double doubleVal2,
         Function0 action,
         boolean flag,
         Function0 action2,
         BowWeaponHandler.AimBodyPart aimBodyPart,
         boolean flag2,
         boolean flag3,
         boolean flag4,
         boolean flag5,
         Function0 action3,
         boolean flag6,
         int idx,
         Object obj
      ) {
         if ((idx & 1) != 0) {
            doubleVal = bowWeaponSettings.weaponRange;
         }

         if ((idx & 2) != 0) {
            doubleVal2 = bowWeaponSettings.minRange;
         }

         if ((idx & 4) != 0) {
            action = bowWeaponSettings.useRightClick;
         }

         if ((idx & 8) != 0) {
            flag = bowWeaponSettings.holdRightClick;
         }

         if ((idx & 16) != 0) {
            action2 = bowWeaponSettings.useLeftClick;
         }

         if ((idx & 32) != 0) {
            aimBodyPart = bowWeaponSettings.bodyPartToAim;
         }

         if ((idx & 64) != 0) {
            flag2 = bowWeaponSettings.dontCountLos;
         }

         if ((idx & 128) != 0) {
            flag3 = bowWeaponSettings.explosiveArrows;
         }

         if ((idx & 256) != 0) {
            flag4 = bowWeaponSettings.pointBlank;
         }

         if ((idx & 512) != 0) {
            flag5 = bowWeaponSettings.preferFullVisibility;
         }

         if ((idx & 1024) != 0) {
            action3 = bowWeaponSettings.shouldSneak;
         }

         if ((idx & 2048) != 0) {
            flag6 = bowWeaponSettings.leadTarget;
         }

         return bowWeaponSettings.copy(doubleVal, doubleVal2, action, flag, action2, aimBodyPart, flag2, flag3, flag4, flag5, action3, flag6);
      }

      public final double getWeaponRange() {
         return this.weaponRange;
      }

      public BowWeaponSettings(
         double weaponRange2,
         double minRange2,
         Function0 useRightClick2,
         boolean holdRightClick2,
         Function0 useLeftClick2,
         BowWeaponHandler.AimBodyPart bodyPartToAim2,
         boolean dontCountLos2,
         boolean explosiveArrows2,
         boolean pointBlank2,
         boolean preferFullVisibility2,
         Function0 shouldSneak2,
         boolean leadTarget2
      ) {
         this.weaponRange = weaponRange2;
         this.minRange = minRange2;
         this.useRightClick = useRightClick2;
         this.holdRightClick = holdRightClick2;
         this.useLeftClick = useLeftClick2;
         this.bodyPartToAim = bodyPartToAim2;
         this.dontCountLos = dontCountLos2;
         this.explosiveArrows = explosiveArrows2;
         this.pointBlank = pointBlank2;
         this.preferFullVisibility = preferFullVisibility2;
         this.shouldSneak = shouldSneak2;
         this.leadTarget = leadTarget2;
      }

      public BowWeaponSettings() {
         this(0.0, 0.0, null, false, null, null, false, false, false, false, null, false, 4095, null);
      }

      public BowWeaponSettings(
         double doubleVal,
         double doubleVal2,
         Function0 action,
         boolean flag,
         Function0 action2,
         BowWeaponHandler.AimBodyPart aimBodyPart,
         boolean flag2,
         boolean flag3,
         boolean flag4,
         boolean flag5,
         Function0 action3,
         boolean flag6,
         int idx,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((idx & 1) != 0) {
            doubleVal = 15.0;
         }

         if ((idx & 2) != 0) {
            doubleVal2 = 5.0;
         }

         if ((idx & 4) != 0) {
            action = ((kotlin.jvm.functions.Function0) BowWeaponHandler.BowWeaponSettings::defaultUseRightClick);
         }

         if ((idx & 8) != 0) {
            flag = false;
         }

         if ((idx & 16) != 0) {
            action2 = ((kotlin.jvm.functions.Function0) BowWeaponHandler.BowWeaponSettings::defaultShouldSneak);
         }

         if ((idx & 32) != 0) {
            aimBodyPart = BowWeaponHandler.AimBodyPart.AUTO;
         }

         if ((idx & 64) != 0) {
            flag2 = false;
         }

         if ((idx & 128) != 0) {
            flag3 = false;
         }

         if ((idx & 256) != 0) {
            flag4 = false;
         }

         if ((idx & 512) != 0) {
            flag5 = false;
         }

         if ((idx & 1024) != 0) {
            action3 = ((kotlin.jvm.functions.Function0) BowWeaponHandler.BowWeaponSettings::defaultUseLeftClick);
         }

         if ((idx & 2048) != 0) {
            flag6 = true;
         }

         this(doubleVal, doubleVal2, action, flag, action2, aimBodyPart, flag2, flag3, flag4, flag5, action3, flag6);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof BowWeaponHandler.BowWeaponSettings)) {
            return false;
         } else {
            BowWeaponHandler.BowWeaponSettings bowWeaponSettings = (BowWeaponHandler.BowWeaponSettings)other;
            if (Double.compare(this.weaponRange, bowWeaponSettings.weaponRange) != 0) {
               return false;
            } else if (Double.compare(this.minRange, bowWeaponSettings.minRange) != 0) {
               return false;
            } else if (!Objects.equals(this.useRightClick, bowWeaponSettings.useRightClick)) {
               return false;
            } else if (this.holdRightClick != bowWeaponSettings.holdRightClick) {
               return false;
            } else if (!Objects.equals(this.useLeftClick, bowWeaponSettings.useLeftClick)) {
               return false;
            } else if (this.bodyPartToAim != bowWeaponSettings.bodyPartToAim) {
               return false;
            } else if (this.dontCountLos != bowWeaponSettings.dontCountLos) {
               return false;
            } else if (this.explosiveArrows != bowWeaponSettings.explosiveArrows) {
               return false;
            } else if (this.pointBlank != bowWeaponSettings.pointBlank) {
               return false;
            } else if (this.preferFullVisibility != bowWeaponSettings.preferFullVisibility) {
               return false;
            } else {
               return (Objects.equals(this.shouldSneak, bowWeaponSettings.shouldSneak)) && (this.leadTarget == bowWeaponSettings.leadTarget);
            }
         }
      }

      @Override
      public String toString() {
         boolean leadTarget2 = this.leadTarget;
         Function0 shouldSneak2 = this.shouldSneak;
         boolean preferFullVisibility2 = this.preferFullVisibility;
         boolean pointBlank2 = this.pointBlank;
         boolean explosiveArrows2 = this.explosiveArrows;
         boolean dontCountLos2 = this.dontCountLos;
         BowWeaponHandler.AimBodyPart bodyPartToAim2 = this.bodyPartToAim;
         Function0 useLeftClick2 = this.useLeftClick;
         boolean holdRightClick2 = this.holdRightClick;
         Function0 useRightClick2 = this.useRightClick;
         double minRange2 = this.minRange;
         double weaponRange2 = this.weaponRange;
         return "BowWeaponSettings(weaponRange="
            + weaponRange2
            + ", minRange="
            + minRange2
            + ", useRightClick="
            + useRightClick2
            + ", holdRightClick="
            + holdRightClick2
            + ", useLeftClick="
            + useLeftClick2
            + ", bodyPartToAim="
            + bodyPartToAim2
            + ", dontCountLOS="
            + dontCountLos2
            + ", explosiveArrows="
            + explosiveArrows2
            + ", pointBlank="
            + pointBlank2
            + ", preferFullVisibility="
            + preferFullVisibility2
            + ", shouldSneak="
            + shouldSneak2
            + ", leadTarget="
            + leadTarget2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Double.hashCode(this.weaponRange);
         idx = idx * 31 + Double.hashCode(this.minRange);
         idx = idx * 31 + this.useRightClick.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.holdRightClick);
         idx = idx * 31 + this.useLeftClick.hashCode();
         idx = idx * 31 + this.bodyPartToAim.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.dontCountLos);
         idx = idx * 31 + Boolean.hashCode(this.explosiveArrows);
         idx = idx * 31 + Boolean.hashCode(this.pointBlank);
         idx = idx * 31 + Boolean.hashCode(this.preferFullVisibility);
         idx = idx * 31 + this.shouldSneak.hashCode();
         return idx * 31 + Boolean.hashCode(this.leadTarget);
      }

      public final BowWeaponHandler.AimBodyPart getBodyPartToAim() {
         return this.bodyPartToAim;
      }

      public static final boolean defaultShouldSneak() {
         return false;
      }

      public final boolean isPreferFullVisibility() {
         return this.preferFullVisibility;
      }

      public final boolean isLeadTarget() {
         return this.leadTarget;
      }

      public final boolean isHoldRightClick() {
         return this.holdRightClick;
      }

      public final Function0 getUseLeftClick() {
         return this.useLeftClick;
      }

      public final boolean isDontCountLos() {
         return this.dontCountLos;
      }

      public final double getMinRange() {
         return this.minRange;
      }

      public final BowWeaponHandler.BowWeaponSettings copy(
         double doubleVal,
         double doubleVal2,
         Function0 action,
         boolean flag,
         Function0 action2,
         BowWeaponHandler.AimBodyPart aimBodyPart,
         boolean flag2,
         boolean flag3,
         boolean flag4,
         boolean flag5,
         Function0 action3,
         boolean flag6
      ) {
         return new BowWeaponHandler.BowWeaponSettings(doubleVal, doubleVal2, action, flag, action2, aimBodyPart, flag2, flag3, flag4, flag5, action3, flag6);
      }

      public final boolean isExplosiveArrows() {
         return this.explosiveArrows;
      }

      public final Function0 getUseRightClick() {
         return this.useRightClick;
      }
   
      public BowWeaponSettings(kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function0 action2) {
         this(0.0, 0.0, action, false, action2, (BowWeaponHandler.AimBodyPart) null, false, false, false, false, (kotlin.jvm.functions.Function0) null, false, 4075, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public BowWeaponSettings(kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function0 action2, BowWeaponHandler.AimBodyPart aimBodyPart, kotlin.jvm.functions.Function0 action3, boolean flag) {
         this(0.0, 0.0, action, false, action2, aimBodyPart, false, false, false, false, action3, flag, 971, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public BowWeaponSettings(double doubleVal, double doubleVal2, boolean flag) {
         this(doubleVal, doubleVal2, (kotlin.jvm.functions.Function0) null, flag, (kotlin.jvm.functions.Function0) null, (BowWeaponHandler.AimBodyPart) null, false, false, false, false, (kotlin.jvm.functions.Function0) null, false, 4084, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public BowWeaponSettings(kotlin.jvm.functions.Function0 action) {
         this(0.0, 0.0, (kotlin.jvm.functions.Function0) null, false, (kotlin.jvm.functions.Function0) null, (BowWeaponHandler.AimBodyPart) null, false, false, false, false, action, false, 3071, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public BowWeaponSettings(boolean flag) {
         this(0.0, 0.0, (kotlin.jvm.functions.Function0) null, false, (kotlin.jvm.functions.Function0) null, (BowWeaponHandler.AimBodyPart) null, false, flag, false, false, (kotlin.jvm.functions.Function0) null, false, 3967, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public BowWeaponSettings(double doubleVal, kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function0 action2, BowWeaponHandler.AimBodyPart aimBodyPart, boolean flag, boolean flag2) {
         this(0.0, doubleVal, action, false, action2, aimBodyPart, flag, false, false, flag2, (kotlin.jvm.functions.Function0) null, false, 3465, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public BowWeaponSettings(double doubleVal, kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function0 action2, boolean flag) {
         this(doubleVal, 0.0, action, false, action2, (BowWeaponHandler.AimBodyPart) null, flag, false, false, false, (kotlin.jvm.functions.Function0) null, false, 4010, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static final class Companion {
      public final Double findJumpArcTick(double doubleVal, boolean flag) {
         IntRange intRange = flag ? RangesKt.until(0, this.getJumpArcPeakTick()) : RangesKt.until(this.getJumpArcPeakTick(), this.getJumpArcHeights().length - 1);
         int first = intRange.getFirst();
         int last = intRange.getLast();
         for (; first <= last; first++) {
               double value = this.getJumpArcHeights()[first];
               double value2 = this.getJumpArcHeights()[first + 1];
               double value3 = Math.min(value, value2);
               if ((doubleVal <= Math.max(value, value2)) && (value3 <= doubleVal)) {
                  return (double)first + (value2 == value ? 0.0 : (doubleVal - value) / (value2 - value));
               }

         }

         return null;
      }

      public final double[] getJumpArcHeights() {
         return BowWeaponHandler.getJUMP_ARC_HEIGHTS();
      }

      public final double sampleJumpArcHeight(double doubleVal) {
         if (!(doubleVal <= 0.0) && !(doubleVal >= (double)(this.getJumpArcHeights().length - 1))) {
            int idx = (int)doubleVal;
            return this.getJumpArcHeights()[idx] + (this.getJumpArcHeights()[idx + 1] - this.getJumpArcHeights()[idx]) * (doubleVal - (double)idx);
         } else {
            return 0.0;
         }
      }

      public Companion() {
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public final int getJumpArcPeakTick() {
         return BowWeaponHandler.getJUMP_ARC_PEAK_TICK();
      }
   }


   public static final class BallisticCandidate {
      public final BowTrajectorySolver.AimSolution trajectory;
      public final Vec3 interceptPos;
      public final boolean willHit;

      public BallisticCandidate(BowTrajectorySolver.AimSolution trajectory2, Vec3 interceptPos2, boolean willHit2) {
         this.trajectory = trajectory2;
         this.interceptPos = interceptPos2;
         this.willHit = willHit2;
      }

      public final BowTrajectorySolver.AimSolution getTrajectory() {
         return this.trajectory;
      }

      public final Vec3 getInterceptPos() {
         return this.interceptPos;
      }

      public final boolean isWillHit() {
         return this.willHit;
      }
   }

   public static final class ScoredStandSpot {
      public final Vec3 position;
      public final double cost;

      public ScoredStandSpot(Vec3 position2, double cost2) {
         this.position = position2;
         this.cost = cost2;
      }

      public final Vec3 getPosition() {
         return this.position;
      }

      public final double getCost() {
         return this.cost;
      }
   }

}
