package zip.nebula.client.feature.combat.weapons;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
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

/** Extracted helper routines for {@link BowWeaponHandler}. */
final class BowWeaponHandlerTasks {
    private BowWeaponHandlerTasks() {}

    static boolean hasAdjacentStandableNeighbor(BowWeaponHandler self, Vec3 vec) {
      Vec3[] vecs = new Vec3[]{vec.add(1.0, 0.0, 0.0), vec.add(-1.0, 0.0, 0.0), vec.add(0.0, 0.0, 1.0), vec.add(0.0, 0.0, -1.0)};
      Iterable iterable = CollectionsKt.listOf(vecs);
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         Iterator it = iterable.iterator();

         while (true) {
            if (!it.hasNext()) {
               flag = false;
               break;
            }

            Object obj = it.next();
            Vec3 vec2 = (Vec3)obj;
            Vec3 vec3 = self.resolveStandPosition(vec2);
            if (vec3 == null) {
               flag = false;
            } else {
               label62: {
                  Vec3 vec4 = vec3;
                  if (Math.abs(vec4.y - vec.y) <= 0.75 && !self.isPositionBlacklisted(vec4)) {
                     Iterable blacklistedAreas2 = self.blacklistedAreas;
                     if (blacklistedAreas2 instanceof Collection && ((Collection)blacklistedAreas2).isEmpty()) {
                        flag = true;
                     } else {
                        Iterator it2 = blacklistedAreas2.iterator();

                        flag = true;
                        while (it2.hasNext()) {

                           Object item = it2.next();
                           SpatialRegion spatialRegion = (SpatialRegion)item;
                           if (spatialRegion.containsPoint(vec4)) {
                              flag = false;
                              break;
                           }
                        }
                     }

                     if (flag) {
                        flag = true;
                        break label62;
                     }
                  }

                  flag = false;
               }

            }

            if (flag) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

    static boolean testMultiArrowSpread(BowWeaponHandler self, Vec3 vec, Rotation rotation, BowStats bowStats, Function3 content) {
      Vec3 vec2 = BowTrajectorySolver.INSTANCE.initialVelocity(rotation, bowStats.getSpeed());
      if ((Boolean)content.invoke(vec, vec2, 0)) {
         return true;
      } else {
         BowStats.SideArrows sideArrows = bowStats.getSideArrows();
         if (sideArrows == null) {
            return false;
         } else {
            BowStats.SideArrows sideArrows2 = sideArrows;
            Vec3 vec3 = BowTrajectorySolver.INSTANCE.simulateUnobstructedPosition(vec, vec2, sideArrows2.getDelay());
            if (vec3 != null) {
               Vec3 vec4 = vec3.subtract(0.0, sideArrows2.getDrop(), 0.0);
               if (vec4 != null) {
                  Vec3 vec5 = vec4;
                  Iterable yaws = sideArrows2.getYaws();
                  boolean flag;
                  if (yaws instanceof Collection && ((Collection)yaws).isEmpty()) {
                     flag = false;
                  } else {
                     Iterator it = yaws.iterator();

                     flag = false;
                     while (it.hasNext()) {

                        Object obj = it.next();
                        float amount = ((Number)obj).floatValue();
                        if ((Boolean)content.invoke(
                           vec5,
                           BowTrajectorySolver.INSTANCE.initialVelocity(new Rotation(rotation.getYaw() + amount, rotation.getPitch()), bowStats.getSpeed()),
                           sideArrows2.getDelay()
                        )) {
                           flag = true;
                           break;
                        }
                     }
                  }

                  return flag;
               }
            }

            return false;
         }
      }
   }

    static String formatMoveStateLog(BowWeaponHandler.ShotSolution shotSolution, boolean flag, double doubleVal, BowWeaponHandler bowWeaponHandler, boolean flag2) {
      boolean isWillHit = shotSolution.isWillHit();
      String str = NebulaRuntime.formatText(doubleVal);
      String text = NebulaRuntime.formatText(shotSolution.getLeadTicks());
      String text2 = NebulaRuntime.formatText(shotSolution.getFlightTicks());
      Vec3 aimOffset = shotSolution.getAimOffset();
      String text3 = aimOffset != null ? NebulaRuntime.resolveTextEntry(aimOffset) : null;
      String text4 = NebulaRuntime.formatText(shotSolution.getAimToleranceRadius());
      boolean usingPathfinder2 = bowWeaponHandler.usingPathfinder;
      int ticksWithoutShot2 = bowWeaponHandler.ticksWithoutShot;
      boolean standingInPosition2 = bowWeaponHandler.standingInPosition;
      String text5 = text4;
      String text6 = text3;
      String text7 = text2;
      String text8 = text;
      String text9 = str;
      boolean matched = isWillHit;
      return "shot="
         + matched
         + " orb="
         + flag
         + " dist="
         + text9
         + " lead="
         + text8
         + " flight="
         + text7
         + " spot="
         + text6
         + " radius="
         + text5
         + " standing="
         + standingInPosition2
         + " noShot="
         + ticksWithoutShot2
         + " pathfinding="
         + usingPathfinder2
         + " sneak="
         + flag2;
   }

    static List generateFallbackOffsets(BowWeaponHandler self, LivingEntity livingEntity, Vec3 vec) {
      double bbHeight = (double)livingEntity.getBbHeight();
      double bbWidth = (double)livingEntity.getBbWidth();
      Vec3 vec2 = livingEntity.position().subtract(MinecraftAccessor.getPlayer().position());
      Vec3 vec3 = new Vec3(-vec2.z, 0.0, vec2.x);
      int idx = 0;
      Vec3 vec4 = vec3.lengthSqr() < 1.0E-6 ? new Vec3(1.0, 0.0, 0.0) : vec3.normalize();
      ArrayList list = new ArrayList();
      double[] doubleVals = BowWeaponHandler.FALLBACK_HEIGHT_FRACTIONS;
      idx = 0;

      for (int i = doubleVals.length; idx < i; idx++) {
         double value = doubleVals[idx];
         double[] doubleVals2 = BowWeaponHandler.FALLBACK_LATERAL_FRACTIONS;
         int index = 0;

         for (int j = doubleVals2.length; index < j; index++) {
            double value2 = doubleVals2[index];
            list.add(vec4.scale(value2 * bbWidth).add(0.0, value * bbHeight, 0.0));
         }
      }

      if (self.settings.isExplosiveArrows()) {
         for (int k = 0; k < 8; k++) {
            double value3 = (Math.PI / 4) * (double)k;
            list.add(new Vec3(1.5 * Math.cos(value3), 0.225, 1.5 * Math.sin(value3)));
         }
      }

      Iterable iterable = list;
      return CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         Vec3 cmpVec = (Vec3)_cmpA2;
         Comparable cmpComparable = cmpVec.distanceToSqr((vec));
         cmpVec = (Vec3)_cmpB2;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, cmpVec.distanceToSqr((vec)));
      }));
   }

    static boolean hasFullBoxVisibility(BowWeaponHandler self, Vec3 vec, AABB bounds) {
      Vec3[] vecs = new Vec3[]{
         new Vec3(bounds.minX, bounds.minY, bounds.minZ),
         new Vec3(bounds.maxX, bounds.minY, bounds.minZ),
         new Vec3(bounds.minX, bounds.maxY, bounds.minZ),
         new Vec3(bounds.maxX, bounds.maxY, bounds.minZ),
         new Vec3(bounds.minX, bounds.minY, bounds.maxZ),
         new Vec3(bounds.maxX, bounds.minY, bounds.maxZ),
         new Vec3(bounds.minX, bounds.maxY, bounds.maxZ),
         new Vec3(bounds.maxX, bounds.maxY, bounds.maxZ),
         bounds.getCenter()
      };
      List list = CollectionsKt.listOf(vecs);
      Iterable iterable = list;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = true;
      } else {
         for (Object item : iterable) {
            Vec3 vec2 = (Vec3)item;
            if (RaycastUtil.raycastBlockDefault(
                     RaycastUtil.INSTANCE, vec, vec2, false, false, false, false, CruxTeleportValidator.INSTANCE.getComposeContent(), 60, null
                  )
                  .getType()
               != HitResult.Type.MISS) {
               return false;
            }
         }

         flag = true;
      }

      return flag;
   }

    static PathfindingEngine.Settings buildPathOptions(BowWeaponHandler self, FireVeilController.CombatSettings combatSettings, double doubleVal, boolean flag, boolean flag2, Function0 action) {
      PathfindingEngine.Settings pathfindingSettings = combatSettings.getPathfindingSettings();
      WalkSettings walk = pathfindingSettings.getWalk();
      PathfindingEngine.SneakPolicy sneakPolicy = flag ? PathfindingEngine.SneakPolicy.ALWAYS : pathfindingSettings.getWalk().getSneakPolicy();
      boolean matched = flag || pathfindingSettings.getWalk().isContinueSneakWhenDone();
      WalkSettings walkSettings = WalkSettings.copyWithDefaults(walk, null, false, sneakPolicy, false, false, flag2, null, null, matched, 0.0, null, 1755, null);
      Runnable task = () -> BowWeaponHandler.onPathArrived(action, pathfindingSettings);
      return PathfindingEngine.Settings.copyWithDefaults(
         pathfindingSettings,
         task,
         ((kotlin.jvm.functions.Function1) str -> BowWeaponHandler.onPathFailed(self, pathfindingSettings, combatSettings, (java.lang.String) str)),
         null,
         doubleVal,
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
      );
   }

    static boolean hasExplosiveSplashLine(BowWeaponHandler self, Vec3 vec, AABB bounds, Vec3 vec2, double doubleVal) {
      if (vec.distanceTo(vec2) > doubleVal) {
         return false;
      } else {
         Vec3 center = bounds.getCenter();
         Vec3[] vecs = new Vec3[]{new Vec3(center.x, bounds.minY + 0.1, center.z), center, new Vec3(center.x, bounds.maxY - 0.1, center.z)};
         List list = CollectionsKt.listOf(vecs);
         Iterable iterable = list;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            for (Object item : iterable) {
               Vec3 vec3 = (Vec3)item;
               if (RaycastUtil.raycastBlockDefault(
                        RaycastUtil.INSTANCE, vec, vec3, false, false, false, false, CruxTeleportValidator.INSTANCE.getComposeContent(), 60, null
                     )
                     .getType()
                  == HitResult.Type.MISS) {
                  return true;
               }
            }

            flag = false;
         }

         return flag;
      }
   }

    static Unit onPathFailed(BowWeaponHandler bowWeaponHandler, PathfindingEngine.Settings settings2, FireVeilController.CombatSettings combatSettings, String str) {
      if (bowWeaponHandler.entityPathTarget != null) {
         Vec3 targetPosition = bowWeaponHandler.entityPathTarget.getTargetPosition();
         if (targetPosition != null) {
            Vec3 vec = targetPosition;
            bowWeaponHandler.blacklistPosition(vec);
         }
      }

      bowWeaponHandler.cachedStandTick = Integer.MIN_VALUE;
      bowWeaponHandler.entityPathTarget = null;
      Function1 handlerCallback = settings2.getHandlerCallback();
      if (handlerCallback != null) {
         handlerCallback.invoke(str);
      }

      Runnable pathFailCallback = combatSettings.getPathFailCallback();
      if (pathFailCallback != null) {
         pathFailCallback.run();
      }

      return Unit.INSTANCE;
   }

    static boolean hasDirectEyeLine(BowWeaponHandler self, LivingEntity livingEntity) {
      Vec3 vec = livingEntity.position();
      Vec3 smoothedAimOffset2 = self.smoothedAimOffset;
      if (self.smoothedAimOffset == null) {
         smoothedAimOffset2 = new Vec3(0.0, (double)livingEntity.getBbHeight() * 0.6, 0.0);
      }

      Vec3 vec2 = vec.add(smoothedAimOffset2);
      return RaycastUtil.raycastBlockDefault(
               RaycastUtil.INSTANCE,
               MinecraftAccessor.getPlayer().getEyePosition(),
               vec2,
               false,
               false,
               false,
               false,
               CruxTeleportValidator.INSTANCE.getComposeContent(),
               60,
               null
            )
            .getType()
         == HitResult.Type.MISS;
   }

    static Vec3 rollAimOffset(BowWeaponHandler self, LivingEntity livingEntity) {
      double bbHeight = (double)livingEntity.getBbHeight();
      double value = self.settings.isExplosiveArrows()
         ? 0.225
         : (
            self.settings.getBodyPartToAim() == BowWeaponHandler.AimBodyPart.HEAD
               ? (double)livingEntity.getEyeHeight()
               : (
                  self.settings.getBodyPartToAim() == BowWeaponHandler.AimBodyPart.CHEST
                     ? (double)livingEntity.getEyeHeight() * 0.6
                     : (self.settings.getBodyPartToAim() == BowWeaponHandler.AimBodyPart.FEET ? 0.15 : bbHeight * 0.62)
               )
         );
      double value2 = (double)livingEntity.getBbWidth() * 0.12;
      double value3 = Math.min(bbHeight * 0.06, 0.12);
      return new Vec3(
         Random.Default.nextDouble(-value2, value2 + 1.0E-6),
         RangesKt.coerceIn(value + Random.Default.nextDouble(-value3, value3 + 1.0E-6), Math.min(0.05, bbHeight / (double)2), Math.max(bbHeight - 0.05, bbHeight / (double)2)),
         Random.Default.nextDouble(-value2, value2 + 1.0E-6)
      );
   }

    static BowWeaponHandler.TargetMotionTracker getOrCreateMotionTracker(BowWeaponHandler self, LivingEntity livingEntity) {
      if (self.motionTracker != null) {
         BowWeaponHandler.TargetMotionTracker motionTracker2 = self.motionTracker;
         BowWeaponHandler.TargetMotionTracker targetMotionTracker = motionTracker2.getEntity() == livingEntity ? motionTracker2 : null;
         if (targetMotionTracker != null) {
            return targetMotionTracker;
         }
      }

      BowWeaponHandler.TargetMotionTracker targetMotionTracker2 = new BowWeaponHandler.TargetMotionTracker(livingEntity, !self.settings.isLeadTarget());
      self.motionTracker = targetMotionTracker2;
      self.desiredAimOffset = null;
      self.smoothedAimOffset = null;
      self.offsetRescanCooldown = 0;
      return targetMotionTracker2;
   }

    static Vec3 getCachedStandSpot(BowWeaponHandler self, LivingEntity cachedStandTarget2) {
      int tickCount = MinecraftAccessor.getPlayer().tickCount;
      if (self.cachedStandTarget == cachedStandTarget2) {
         int idx = tickCount - self.cachedStandTick;
         if ((0 <= idx) && (idx < 10)) {
            return self.cachedStandSpot;
         }
      }

      self.cachedStandTarget = cachedStandTarget2;
      self.cachedStandTick = tickCount;
      Vec3 vec = self.computeEntityAimPoint(cachedStandTarget2);
      self.cachedStandSpot = vec;
      return vec;
   }

    static void releaseUseKey(BowWeaponHandler self, boolean flag) {
      if (self.holdingUseKey) {
         if (!flag) {
            int releaseGraceTicks2 = self.releaseGraceTicks;
            self.releaseGraceTicks = releaseGraceTicks2 + -1;
            if (releaseGraceTicks2 > 0) {
               releaseGraceTicks2 = self.holdUseTicks++;
               return;
            }
         }

         InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
         self.holdingUseKey = false;
      }
   }
}
