package zip.nebula.client.feature.combat.weapons;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.melee.MeleeHitTracker;
import zip.nebula.client.feature.hunting.MobMotionTracker;
import zip.nebula.client.feature.rift.crux.CruxTeleportValidator;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.math.JitterRandomizer;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.VecPathTarget;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.player.MovementInputTracker;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

/** Extracted helper routines for {@link MeleeCombatStrategy}. */
final class MeleeCombatStrategyTasks {
    private MeleeCombatStrategyTasks() {}

    static void beginEngagement(MeleeCombatStrategy self, CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
      Object obj = null;
      MeleeMovementPlanner meleeMovementPlanner = null;
      MobMotionTracker mobMotionTracker = null;
      Vec3 vec2 = null;
      boolean flag = false;
      self.items = combatSettings.getBlacklistedAreas();
      LocalPlayer player = MinecraftAccessor.getPlayer();
      LivingEntity targetEntity2 = combatTarget.getTargetEntity();
      if (self.targetEntity != null && !Objects.equals(self.targetEntity, targetEntity2)) {
         self.processTarget();
      }

      self.targetEntity = targetEntity2;
      int tickCount = player.tickCount;
      if ((long)tickCount - self.timestamp > 2L) {
         self.processTargetPrimary();
      }

      MobMotionTracker mobMotionTracker2;
      label941: {
         self.timestamp = (long)tickCount;
         if (self.clientClass != null) {
            MobMotionTracker clientClass2 = self.clientClass;
            mobMotionTracker2 = clientClass2.getEntity() == targetEntity2 ? clientClass2 : null;
            if (mobMotionTracker2 != null) {
               break label941;
            }
         }

         MobMotionTracker mobMotionTracker3 = new MobMotionTracker(targetEntity2);
         self.clientClass = mobMotionTracker3;
         mobMotionTracker2 = mobMotionTracker3;
      }

      MobMotionTracker mobMotionTracker4 = mobMotionTracker2;
      mobMotionTracker4.update(tickCount, player.position());
      self.primaryClientClass.processTargetEntity(targetEntity2, combatSettings.isOneTap());
      EntityAim fallbackClientClass2 = self.fallbackClientClass;
      if (self.fallbackClientClass == null) {
         EntityAim entityAim = new EntityAim(targetEntity2, 30.0, self.transformCallback);
         self.fallbackClientClass = entityAim;
         fallbackClientClass2 = entityAim;
      }

      EntityAim entityAim2 = fallbackClientClass2;
      if (combatSettings.isNoWalking()) {
         self.meleeCombat.resetState();
         self.processTargetSecondary();
         self.secondaryNestedState = null;
         FireVeilController.invokeWithDefaults(FireVeilController.INSTANCE, entityAim2, FireVeilController.CombatSettings.invokeWithDefaults(combatSettings, 0.0, 1, null), false, 4, null);
      } else {
         double value = SkyBlockItemUtils.resolveEntries(player.getInventory().getSelectedItem());
         Vec3 eyePosition = player.getEyePosition();
         Vec3 vec3 = JumpTrajectorySimulator.INSTANCE.resolvePosition(targetEntity2, eyePosition, 30.0, self.transformCallback);
         Rotation rotation = Rotation.COMPANION.resolveRotationSecondary(vec3, eyePosition);
         float yaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, targetEntity2.position(), null, 2, null).getYaw();
         double horizDist = WorldUtils.horizontalDistance(player.position(), targetEntity2.position());
         boolean matched = CruxTeleportValidator.canCruxTeleportValidator(CruxTeleportValidator.INSTANCE, eyePosition, combatTarget, value, rotation, null, self.transformCallback, 8, null);
         boolean matched2 = matched || CruxTeleportValidator.canCruxTeleportValidator(CruxTeleportValidator.INSTANCE, eyePosition, combatTarget, value + 1.0, rotation, null, self.transformCallback, 8, null);
         boolean matched3 = matched2 || CruxTeleportValidator.canCruxTeleportValidator(CruxTeleportValidator.INSTANCE, eyePosition, combatTarget, 8.5, rotation, null, self.transformCallback, 8, null);
         self.primaryCount = matched3 ? 0 : self.primaryCount + 1;
         boolean isForceSneaking = combatSettings.isForceSneaking();
         boolean matched4 = mobMotionTracker4.getBehaviorState() == MobMotionTracker.MotionState.FLEEING;
         boolean matched5 = self.primaryClientClass.getNestedState() == MeleeHitTracker.Mode.TANKY;
         boolean matched6 = (Boolean)self.nestedState.getBackUp().invoke() && !combatSettings.isOneTap();
         Vec3 vec4 = self.resolvePositionAlt(targetEntity2);
         double value2 = targetEntity2.getY() - vec4.y;
         int cachedCount2 = self.cachedCount;
         self.cachedCount = value2 > 0.5 ? self.cachedCount + 1 : 0;
         int cachedCount3 = self.cachedCount;
         double value3 = ((1 <= cachedCount3) && (cachedCount3 < 16)) ? value2 : 0.0;
         double value4 = NebulaRuntime.computeDistance(value2, 1);
         double value5 = NebulaRuntime.computeDistance(targetEntity2.getY() - player.getY(), 1);
         double value6 = NebulaRuntime.computeDistance(player.getDeltaMovement().horizontalDistance(), 2);
         double value7 = value5;
         double value8 = value4;
         self.text = "up " + value8 + ", dy " + value7 + ", v " + value6;
         MeleeMovementPlanner.DistanceBand distanceBand = self.computeTargetEntity(targetEntity2, value, matched5, matched4, matched6, player.getEyeY() + value3);
         boolean matched7 = self.cachedCount > 15 && !matched && horizDist <= 3.0;
         boolean matched8 = (Boolean)self.nestedState.getSneakNear().invoke() && !combatSettings.isOneTap() && !JumpTrajectorySimulator.INSTANCE.isState();
         boolean matched9 = horizDist - Math.max(0.0, (double)targetEntity2.getBbWidth() / 2.0 - 0.3) < distanceBand.getMinDistance();
         if (!matched9 && self.resolvedCount > 0) {
            self.checkedCount = self.secondaryClientClass.nextIntInRange(MeleeCombatStrategy.FALLBACK_INDEX_RANGE);
         }

         self.resolvedCount = matched9 ? self.resolvedCount + 1 : 0;
         double value9 = horizDist - Math.max(0.0, (double)targetEntity2.getBbWidth() / 2.0 - 0.3) - distanceBand.getMaxDistance();
         boolean matched10 = matched3 && (matched2 || value9 > 0.0);
         if (cachedCount2 == 0 && self.cachedCount == 1) {
            value4 = NebulaRuntime.computeDistance(value2, 1);
            double value10 = NebulaRuntime.computeDistance(horizDist, 1);
            double value11 = value4;
            NebulaChatLogger.logText("Melee Combat", "Target " + value11 + " up, keeping the distance for it to come down (d=" + value10 + ")");
         }

         if (cachedCount2 == 15 && self.cachedCount > 15) {
            value4 = NebulaRuntime.computeDistance(value2, 1);
            value5 = NebulaRuntime.computeDistance(horizDist, 1);
            double value12 = NebulaRuntime.computeDistance(distanceBand.getMaxDistance(), 1);
            double value13 = NebulaRuntime.computeDistance(distanceBand.getMinDistance(), 1);
            double value14 = value5;
            double value15 = value4;
            NebulaChatLogger.logText(
               "Melee Combat", "Target stays " + value15 + " up, going under it (d=" + value14 + ", band " + value13 + "-" + value12 + ")"
            );
         }

         self.processTarget(mobMotionTracker4);
         if (self.meleeCombat.hasState()) {
            WalkPathExecutor.Controls controls = self.meleeCombat.resolveTargetEntity(targetEntity2, mobMotionTracker4, value);
            if (controls != null) {
               self.processTarget(controls, targetEntity2, combatSettings);
               return;
            }

            self.processTargetSecondary();
         }

         if (mobMotionTracker4.getBehaviorState() == MobMotionTracker.MotionState.TELEPORTED && self.extendedCount == 0 && self.fallbackNestedState != null) {
            self.extendedCount = self.secondaryClientClass.nextIntInRange(MeleeCombatStrategy.ALTERNATE_INDEX_RANGE);
            self.fallbackNestedState = null;
         }

         if (self.extendedCount > 0) {
            int extendedCount2 = self.extendedCount;
            self.extendedCount = extendedCount2 + -1;
         }

         label883:
         if (self.extendedCount == 0) {
            if (self.fallbackNestedState != null) {
               self.alternateCount += -1;
               if (self.alternateCount > 0) {
                  break label883;
               }
            }

            self.alternateCount = 4;
            self.fallbackNestedState = self.resolveTargetEntity(targetEntity2, combatTarget, mobMotionTracker4, value, matched5, matched4, value3);
         }

         MeleeBandEvaluator.PositionEntry fallbackNestedState2 = self.fallbackNestedState;
         boolean matched11 = fallbackNestedState2 != null && WorldUtils.horizontalDistance(player.position(), fallbackNestedState2.getPosition()) <= 1.0;
         if (targetEntity2.position().y >= targetEntity2.yo) {
            int idx = self.normalizedCount++;
            Integer.valueOf(idx);
         } else {
            self.normalizedCount = 0;
         }

         boolean isTargetEntity = self.isTargetEntity(targetEntity2, value, vec4);
         boolean matched12 = targetEntity2.getY() - player.getY() > 1.0;
         boolean matched13 = matched12 && (horizDist <= 1.4 && (targetEntity2.isPassenger() || self.isTargetEntity(targetEntity2)) || ((fallbackNestedState2 != null) && (fallbackNestedState2.isEnabled())));
         boolean matched14 = !matched && (isTargetEntity || matched13);
         if (matched14 && player.onGround()) {
            WalkPathExecutor.Controls controls2 = self.meleeCombat.resolveTargetEntity(targetEntity2, mobMotionTracker4, value, isForceSneaking, self.stateValue);
            if (controls2 != null) {
               self.internalCount = 0;
               if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                  PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
               }

               self.processTarget(controls2, targetEntity2, combatSettings);
               return;
            }

            if (player.position().distanceTo(vec4) < 2.0) {
               int index = self.internalCount++;
               if (self.internalCount >= self.directCount) {
                  NebulaChatLogger.logText("Melee Combat", "Couldn't reach target with jumps, resetting.");
                  self.internalCount = 0;
                  Runnable failCallback = combatSettings.getFailCallback();
                  if (failCallback != null) {
                     failCallback.run();
                  } else {
                     mobMotionTracker2 = null;
                  }

                  FireVeilController.INSTANCE.stopTask();
                  return;
               }

               if (isTargetEntity) {
                  if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                     PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                  }

                  self.processNone(MeleeCombatStrategy.Mode.WAIT, horizDist);
                  self.processTargetAlt(new WalkPathExecutor.Controls(isForceSneaking));
                  FireVeilController.invokeWithDefaults(FireVeilController.INSTANCE, entityAim2, FireVeilController.CombatSettings.invokeWithDefaults(combatSettings, 0.0, 1, null), false, 4, null);
                  return;
               }
            } else {
               self.internalCount = 0;
            }
         } else if (!matched14) {
            self.internalCount = 0;
         }

         if (fallbackNestedState2 == null && !matched) {
            if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
               PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            }

            self.position = null;
            FireVeilController.invokeWithDefaults(FireVeilController.INSTANCE, entityAim2, FireVeilController.CombatSettings.invokeWithDefaults(combatSettings, 0.0, 1, null), false, 4, null);
            if (self.isTargetEntityAlt(targetEntity2, false)) {
               self.processNone(MeleeCombatStrategy.Mode.SWIM, horizDist);
               MeleeCombatStrategy meleeCombatStrategy = self;
               WalkPathExecutor.Controls controls3;
               if (horizDist > 1.4) {
                  Pair pair = SlayerFootworkController.COMPANION
                     .resolvePair(
                        player.getYRot(), targetEntity2.getX() - player.getX(), targetEntity2.getZ() - player.getZ(), new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null)
                     );
                  int index2 = ((Number)pair.component1()).intValue();
                  int index3 = ((Number)pair.component2()).intValue();
                  controls3 = new WalkPathExecutor.Controls(index2, index3, true, false, false, false, 56, null);
                  meleeCombatStrategy = self;
               } else {
                  controls3 = new WalkPathExecutor.Controls(0, 0, true, false, false, false, 59, null);
               }

               meleeCombatStrategy.processTargetAlt(controls3);
            } else {
               self.processTargetSecondary();
               if (self.extendedCount == 0 && (player.onGround() || player.isInLiquid()) && !mobMotionTracker4.isHurtOrDead()) {
                  String text2 = targetEntity2.getName().getString();
                  value5 = NebulaRuntime.computeDistance(targetEntity2.getY() - vec4.y, 1);
                  String text = isTargetEntity ? ", out of reach from it" : "";
                  double value16 = value5;
                  String text3 = text2;
                  NebulaChatLogger.logText("Melee Combat", "No spot to hit " + text3 + " from, it is " + value16 + " over the ground" + text);
                  Runnable failCallback2 = combatSettings.getFailCallback();
                  if (failCallback2 != null) {
                     failCallback2.run();
                  } else {
                     mobMotionTracker2 = null;
                  }
               }
            }
         } else {
            self.fallbackCount = matched11 && !matched && !isTargetEntity && !fallbackNestedState2.isEnabled() && value3 == 0.0 && player.onGround() ? self.fallbackCount + 1 : 0;
            if (self.fallbackCount >= 5 && fallbackNestedState2 != null) {
               NebulaChatLogger.logText(
                  "Melee Combat", "No hit from the spot at " + NebulaRuntime.resolveTextEntry(fallbackNestedState2.getPosition()) + ", picking another"
               );
               self.oOnQ.registerPosition(fallbackNestedState2.getPosition());
               self.fallbackNestedState = null;
               self.fallbackCount = 0;
            }

            double value17 = RangesKt.coerceIn(horizDist - distanceBand.getMaxDistance(), 0.65, 4.5);
            boolean matched15 = matched || JumpTrajectorySimulator.invokeWithDefaults(JumpTrajectorySimulator.INSTANCE, yaw, value17, false, 0, 0.0, 0, null, 124, null);
            double value18 = RangesKt.coerceAtMost(Math.max(4.5, distanceBand.getMaxDistance() + 3.0 * player.getDeltaMovement().horizontalDistance() + 1.0), 6.5);
            boolean matched16 = horizDist <= value18 && matched3 && matched15 && (!self.primaryEnabled || matched);
            int index4 = self.count++;
            MeleeCombatStrategy.Mode secondaryNestedState2 = self.secondaryNestedState;
            if (secondaryNestedState2 == null) {
               self.processTargetAlt(matched16 ? MeleeCombatStrategy.Mode.FOOTWORK : MeleeCombatStrategy.Mode.TRAVEL, "start", horizDist);
            } else if (player.onGround() || player.isInLiquid()) {
               if (secondaryNestedState2 != MeleeCombatStrategy.Mode.TRAVEL || !matched16 || self.primaryEnabled && self.count < 6) {
                  if (self.count >= 6 && secondaryNestedState2 == MeleeCombatStrategy.Mode.FOOTWORK && !matched && !matched11) {
                     if (self.alternateClientClass.isForwardBlocked()) {
                        self.primaryEnabled = true;
                        self.processTargetAlt(MeleeCombatStrategy.Mode.TRAVEL, "blocked", horizDist);
                     } else if (self.alternateClientClass.getStalledTicks() >= self.secondaryCount) {
                        self.primaryEnabled = true;
                        self.processTargetAlt(MeleeCombatStrategy.Mode.TRAVEL, "no progress", horizDist);
                     } else if (horizDist > 6.5) {
                        self.processTargetAlt(MeleeCombatStrategy.Mode.TRAVEL, "target far", horizDist);
                     } else if (self.primaryCount >= self.secondaryCount) {
                        self.processTargetAlt(MeleeCombatStrategy.Mode.TRAVEL, "target out of sight", horizDist);
                     }
                  }
               } else {
                  self.processTargetAlt(MeleeCombatStrategy.Mode.FOOTWORK, "way clear", horizDist);
               }
            }

            if (self.secondaryNestedState == MeleeCombatStrategy.Mode.FOOTWORK) {
               if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                  PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
               }

               self.position = null;
               if (!matched && matched12 && horizDist <= 1.4 && self.isTargetEntityAlt(targetEntity2, false)) {
                  self.processNone(MeleeCombatStrategy.Mode.SWIM, horizDist);
                  self.processTargetAlt(new WalkPathExecutor.Controls(0, 0, true, false, false, false, 59, null));
               } else {
                  label1022: {
                     if (combatSettings.isOneTap() && !isForceSneaking && matched) {
                        WalkPathExecutor.Controls controls4 = self.resolveTargetEntity(targetEntity2, combatTarget, value, combatSettings.getNextTarget());
                        WalkPathExecutor.Controls controls5;
                        if (controls4 != null) {
                           WalkPathExecutor.Controls controls6 = controls4;
                           self.processTargetAlt(controls6);
                           controls5 = controls6;
                        } else {
                           controls5 = null;
                        }

                        if (controls5 != null) {
                           if (!self.alternateEnabled) {
                              NebulaChatLogger.logText("Melee Combat", "Leaving for the next target (d=" + NebulaRuntime.computeDistance(horizDist, 1) + ")");
                           }

                           self.alternateEnabled = true;
                           self.alternateClientClass.reset();
                           self.processNone(MeleeCombatStrategy.Mode.FOOTWORK, horizDist);
                           break label1022;
                        }
                     }

                     if (combatSettings.isOneTap() && !isForceSneaking && horizDist > 1.2) {
                        WalkPathExecutor.Controls controls7 = self.resolveTargetEntity(targetEntity2, mobMotionTracker4);
                        WalkPathExecutor.Controls controls8;
                        if (controls7 != null) {
                           WalkPathExecutor.Controls controls9 = controls7;
                           self.processTargetAlt(controls9);
                           controls8 = controls9;
                        } else {
                           controls8 = null;
                        }

                        if (controls8 != null) {
                           if (!self.secondaryEnabled) {
                              NebulaChatLogger.logText("Melee Combat", "Charging (d=" + NebulaRuntime.computeDistance(horizDist, 1) + ")");
                           }

                           self.secondaryEnabled = true;
                           self.alternateClientClass.reset();
                           self.processNone(MeleeCombatStrategy.Mode.FOOTWORK, horizDist);
                           break label1022;
                        }
                     }

                     double value19;
                     Vec3 vec5;
                     MeleeMovementPlanner.DistanceBand distanceBand2;
                     label711: {
                        self.secondaryEnabled = false;
                        self.processNone(MeleeCombatStrategy.Mode.FOOTWORK, horizDist);
                        obj = self;
                        meleeMovementPlanner = self.alternateClientClass;
                        mobMotionTracker = mobMotionTracker4;
                        value19 = value;
                        distanceBand2 = distanceBand;
                        if (fallbackNestedState2 != null) {
                           vec5 = fallbackNestedState2.getPosition();
                           if (vec5 != null) {
                              Vec3 vec6 = vec5;
                              MeleeMovementPlanner meleeMovementPlanner2 = meleeMovementPlanner;
                              boolean matched17 = !matched10;
                              obj = self;
                              meleeMovementPlanner = meleeMovementPlanner2;
                              mobMotionTracker = mobMotionTracker4;
                              value19 = value;
                              distanceBand2 = distanceBand;
                              vec5 = matched17 ? vec6 : null;
                              break label711;
                           }
                        }

                        vec5 = null;
                     }

                     boolean matched18 = (Boolean)self.nestedState.getUsePredictedLookVec().invoke() && mobMotionTracker4.getBehaviorState() != MobMotionTracker.MotionState.TELEPORTED;
                     boolean matched19 = matched6 && self.resolvedCount >= self.checkedCount;
                     boolean isInWater = targetEntity2.isInWater();
                     double value20;
                     double value21;
                     if (matched4) {
                        value20 = 0.1;
                        value21 = 0.2;
                     } else if (matched5) {
                        value20 = 0.6;
                        value21 = 0.04;
                     } else {
                        value20 = 0.4;
                        value21 = 0.1;
                     }
                     Function1 transformCallback2 = self.transformCallback;
                     double value22 = value21;
                     double value23 = value20;
                     boolean matched20 = isInWater;
                     boolean matched21 = matched19;
                     boolean matched22 = matched18;
                     Vec3 vec7 = vec5;
                     MeleeMovementPlanner.DistanceBand distanceBand3 = distanceBand2;
                     double value24 = value19;
                     MobMotionTracker mobMotionTracker5 = mobMotionTracker;
                     ((MeleeCombatStrategy)(obj)).processTargetAlt(
                        meleeMovementPlanner.tick(
                           new MeleeMovementPlanner.PlanRequest(mobMotionTracker5, value24, distanceBand3, vec7, matched, matched22, matched21, matched8, isForceSneaking, matched7, matched20, value23, value22, transformCallback2)
                        )
                     );
                  }
               }

               FireVeilController.invokeWithDefaults(FireVeilController.INSTANCE, entityAim2, FireVeilController.CombatSettings.invokeWithDefaults(combatSettings, 0.0, 1, null), false, 4, null);
               self.fallbackEnabled = true;
            } else {
               self.processTargetSecondary();
               self.processNone(MeleeCombatStrategy.Mode.TRAVEL, horizDist);
               if (fallbackNestedState2 == null) {
                  FireVeilController.invokeWithDefaults(FireVeilController.INSTANCE, entityAim2, FireVeilController.CombatSettings.invokeWithDefaults(combatSettings, 0.0, 1, null), false, 4, null);
               } else {
                  label798: {
                     if (self.position != null) {
                        Vec3 position2 = self.position;
                        vec2 = position2.distanceTo(fallbackNestedState2.getPosition()) <= 0.75 ? position2 : null;
                        if (vec2 != null) {
                           break label798;
                        }
                     }

                     Vec3 position3 = fallbackNestedState2.getPosition();
                     self.position = position3;
                     vec2 = position3;
                  }

                  Vec3 vec8;
                  label792: {
                     vec8 = vec2;
                     Vec3 position4 = PathfindingEngine.INSTANCE.getPosition();
                     if (position4 != null) {
                        Vec3 vec9 = position4;
                        Vec3 vec10 = PathfindingEngine.INSTANCE.hasPathfindingEngine() ? vec9 : null;
                        if (vec10 != null) {
                           Vec3 vec11 = vec10;
                           flag = Math.abs(
                                 Rotation.COMPANION
                                    .resolveFactorAlt(rotation.getYaw() - Rotation.COMPANION.resolveRotationSecondary(vec11, eyePosition).getYaw())
                              )
                              <= 60.0F;
                           break label792;
                        }
                     }

                     flag = true;
                  }

                  boolean matched23 = flag;
                  boolean matched24 = combatSettings.isUseAotvAbility()
                     && matched23
                     && eyePosition.distanceToSqr(self.resolvePositionPrimary(targetEntity2)) > 16.0
                     && CruxTeleportValidator.canCruxTeleportValidator(
                        CruxTeleportValidator.INSTANCE,
                        eyePosition,
                        combatTarget,
                        30.0,
                        Rotation.COMPANION.resolveRotationSecondary(self.resolvePositionPrimary(targetEntity2), eyePosition),
                        null,
                        null,
                        24,
                        null
                     );
                  boolean matched25 = matched2
                     || CruxTeleportValidator.canCruxTeleportValidator(CruxTeleportValidator.INSTANCE, eyePosition, combatTarget, 30.0, rotation, null, self.transformCallback, 8, null);
                  boolean matched26 = self.fallbackEnabled && !player.onGround() && !player.isInLiquid();
                  boolean matched27 = matched25 && (matched23 || horizDist <= 6.5 || matched26);
                  boolean matched28 = matched27 || matched24;
                  if (matched28 != self.fallbackEnabled) {
                     String text4;
                     if (matched28) {
                        text4 = "target";
                     } else if (matched25) {
                        text4 = "path, the target is off it";
                     } else {
                        text4 = "path, the target is out of sight";
                     }
                     double value25 = NebulaRuntime.computeDistance(horizDist, 1);
                     NebulaChatLogger.logText("Melee Combat", "View on the " + text4 + " (d=" + value25 + ")");
                  }

                  self.fallbackEnabled = matched28;
                  RotationHandle rotationHandle = matched28
                     ? FireVeilController.invokeWithDefaults(FireVeilController.INSTANCE, entityAim2, FireVeilController.CombatSettings.invokeWithDefaults(combatSettings, 0.0, 1, null), false, 4, null)
                     : null;
                  SpatialTarget vecPathTarget = new VecPathTarget(vec8);
                  PathfindingEngine.Settings pathfindingSettings = combatSettings.getPathfindingSettings();
                  Vec3 vec12;
                  if (!matched27 && !matched24) {
                     vec12 = null;
                  } else {
                     label1003: {
                        RotationTarget rotationTarget = rotationHandle != null ? rotationHandle.getClientInterface() : null;
                        if (rotationTarget instanceof EntityAim) {
                           vec12 = (rotationTarget instanceof EntityAim ? (EntityAim)rotationTarget : null).getLastAimPoint();
                           if (vec12 != null) {
                              break label1003;
                           }
                        }

                        vec12 = vec3;
                     }
                  }

                  Vec3 vec13 = vec12;
                  PathfindingEngine.SneakPolicy sneakPolicy;
                  if (isForceSneaking) {
                     sneakPolicy = PathfindingEngine.SneakPolicy.ALWAYS;
                  } else if (!((Boolean) self.nestedState.getSneakNear().invoke()).booleanValue()) {
                     sneakPolicy = PathfindingEngine.SneakPolicy.NEVER;
                  } else {
                     sneakPolicy = combatSettings.getPathfindingSettings().getWalk().getSneakPolicy();
                  }
                  WalkSettings walkSettings = WalkSettings.copyWithDefaults(
                     combatSettings.getPathfindingSettings().getWalk(),
                     new PathRotationSettings(0.0, 0.0, 0.0, 0.0, combatSettings.getRotationSettings().getDurationModifier(), 0.0, false, 111, null),
                     false,
                     sneakPolicy,
                     false,
                     false,
                     matched27 || matched24,
                     ((kotlin.jvm.functions.Function1) vec -> MeleeCombatStrategy.isMeleeStrategy(self, (Vec3) vec)),
                     null,
                     false,
                     0.0,
                     null,
                     1946,
                     null
                  );
                  final Vec3 captured1 = vec8;
                  Runnable task = () -> MeleeCombatStrategy.processEnabled(matched2, isTargetEntity, fallbackNestedState2, self, captured1, combatSettings, horizDist);
                  final Vec3 captured2 = vec8;
                  PathfindingEngine.handlePathfindingEngine(
                     PathfindingEngine.INSTANCE,
                     vecPathTarget,
                     null,
                     PathfindingEngine.Settings.copyWithDefaults(
                        pathfindingSettings,
                        task,
                        ((kotlin.jvm.functions.Function1) str -> MeleeCombatStrategy.resolveMeleeStrategy(self, captured2, combatTarget, value, horizDist, combatSettings, (java.lang.String) str)),
                        null,
                        0.75,
                        vec13,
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
                     2,
                     null
                  );
               }
            }
         }
      }
   }

    static boolean tickEngagement(MeleeCombatStrategy self, CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
      double value = SkyBlockItemUtils.resolveEntries(MinecraftAccessor.getPlayer().getInventory().getSelectedItem());
      Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
      Rotation rotation = Rotation.COMPANION.resolveRotationAlt(MinecraftAccessor.getPlayer());
      HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
      Entity entity = null;
      if (hitResult instanceof EntityHitResult entityHitResult) {
         entity = entityHitResult.getEntity();
      }
      boolean flag = combatTarget.matchesEntity(entity) || CruxTeleportValidator.canCruxTeleportValidator(CruxTeleportValidator.INSTANCE, eyePosition, combatTarget, value, rotation, null, null, 24, null);
      self.filteredCount = !flag && entity != null && self.isEntity(entity, combatTarget, eyePosition, value, rotation) ? self.filteredCount + 1 : 0;
      boolean matched = !flag
         && entity != null
         && (Boolean)self.nestedState.getHitsInTheWay().invoke(entity)
         && CruxTeleportValidator.canCruxTeleportValidator(CruxTeleportValidator.INSTANCE, eyePosition, combatTarget, value, rotation, null, self.primaryTransformCallback, 8, null);
      if (flag) {
         if (self.nestedState.isUseLeftClick() && self.primaryNestedState.tickLeftClick() || self.nestedState.isUseRightClick() && self.primaryNestedState.tickRightClick()) {
            self.primaryClientClass.processTargetPrimary();
            self.meleeCombat.processTarget();
            FireVeilController.INSTANCE.setCount(combatSettings);
            if (combatSettings.isOneTap() && combatTarget.matchesEntity(entity)) {
               NebulaChatLogger.logText("One tapped: " + entity);
               Runnable onKillCallback = combatSettings.getOnKillCallback();
               if (onKillCallback != null) {
                  onKillCallback.run();
               }

               FireVeilController.INSTANCE.stopTask();
               return true;
            } else {
               return true;
            }
         }
      } else if (!matched && self.filteredCount < 4) {
         self.primaryNestedState.reset();
      } else if (self.nestedState.isUseLeftClick() && self.primaryNestedState.tickLeftClick() || self.nestedState.isUseRightClick() && self.primaryNestedState.tickRightClick()) {
         String str;
         label129: {
            if (entity != null) {
               Component name = entity.getName();
               if (name != null) {
                  str = name.getString();
                  break label129;
               }
            }

            str = null;
         }

         NebulaChatLogger.logText("Melee Combat", "Hitting " + str + " out of the way");
         return true;
      }

      if (self.nestedState.isUseGemstoneGauntletAbility()
         && CooldownTimer.hasElapsedWithDefaults(self.cooldownTimer, false, 1, null)
         && Objects.equals(SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getSelectedItem()), "GEMSTONE_GAUNTLET")) {
         Iterable iterable = SkyBlockItemUtils.resolveItems(MinecraftAccessor.getPlayer().getInventory().getSelectedItem());
         boolean matched2;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            matched2 = false;
         } else {
            Iterator it = iterable.iterator();

            matched2 = false;
            while (it.hasNext()) {

               Object obj = it.next();
               String text = (String)obj;
               if (text.contains("Gemstone Infusion")) {
                  matched2 = true;
                  break;
               }
            }
         }

         if (matched2) {
            InputController.INSTANCE.rightClick();
            self.cooldownTimer.reset();
            return true;
         }
      }

      return false;
   }
}
