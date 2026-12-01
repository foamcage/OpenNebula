package zip.nebula.client.feature.slayer.inferno;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.functions.Function1;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.ActionLockRegistry;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.util.pathfinding.search.EntityFollowGoal;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.slayer.BlazeSlayerInfernoSkipper;
import zip.nebula.client.feature.slayer.InfernoBossController;
import zip.nebula.client.feature.slayer.InfernoHazardTracker;
import zip.nebula.client.feature.slayer.InfernoMover;
import zip.nebula.client.feature.slayer.InfernoPillarTracker;
import zip.nebula.client.feature.slayer.InfernoSlayerFeature;
import zip.nebula.client.feature.slayer.core.HellionShieldManager;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
public final class InfernoDodgeController {
   public static final InfernoDodgeController INSTANCE = new InfernoDodgeController();
   public static EntityFollowGoal entry;
   public static long timestamp;
   public static String text;
   public static RotationHandle secondaryEntry;
   public static final InputController.CpsClicker altEntry = new InputController.CpsClicker(10, 13);
   public static long secondaryTimestamp;
   public static long altTimestamp;
   public static float factor;
   public static long fallbackTimestamp;
   public static LivingEntity livingEntity;

   public final void updateInfernoDodge() {
      if (SlayerBossEntityTracker.INSTANCE.getLivingEntity() == null) {
         this.resetState();
      } else if (this.shouldDodgeReady()) {
         this.resetState();
         SkyblockMacroBase.swapLobbyWithDefaults(InfernoSlayerFeature.INSTANCE, null, null, null, 7, null);
      } else {
         InfernoRagnarockHandler.INSTANCE.updateActive();
         this.updateInfernoDodgeAlt();
         InfernoRagnarockHandler.INSTANCE.updateActiveSecondary();
      }
   }

   public final void updateInfernoDodgeSecondary() {
      if (MacroLifecycleManager.INSTANCE.getActiveMacro() == InfernoSlayerFeature.INSTANCE && !InfernoSlayerFeature.INSTANCE.isPaused()) {
         InfernoHazardTracker.INSTANCE.processTarget();
         InfernoMover.INSTANCE.updatePitTracking();
      }
   }

   private void updateInfernoDodgeAlt() {
      InfernoPillarTracker.EntitySnapshot entry2 = InfernoSlayerFeature.INSTANCE.getEntry();
      if (entry2 != null) {
         INSTANCE.updateBreakingPillar(entry2);
      } else {
         LivingEntity secondaryLivingEntity = InfernoBossController.INSTANCE.getSecondaryLivingEntity();
         if (entry == null || !InfernoMover.INSTANCE.isAirborneOutsideLiquid()) {
            if (secondaryLivingEntity != null && this.canHandleLivingEntity(secondaryLivingEntity)) {
               if (entry == null) {
                  this.updateWalkingTarget(secondaryLivingEntity, ((kotlin.jvm.functions.Function1) livingEntity -> InfernoDodgeController.resolvePosition((LivingEntity) livingEntity)));
               } else {
                  PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, entry, null, this.resolveEntry(), null, 10, null);
               }
            } else {
               if (entry != null) {
                  boolean hasUrgentHazard = InfernoMover.INSTANCE.hasUrgentHazard();
                  String str = hasUrgentHazard ? "dodging" : (secondaryLivingEntity != null && InfernoMover.INSTANCE.canHitInIdealRange(secondaryLivingEntity) ? "in reach" : "not needed");
                  this.updateEntry(str, !hasUrgentHazard);
               }

               InfernoSlayerFeature.INSTANCE.getFootworkTookThe().setStateValue(InfernoMover.INSTANCE.tickAndComputeInput());
               if (BlazeSlayerInfernoSkipper.INSTANCE.isReadySecondary()) {
                  this.updateTextSecondary("Demon Skip");
               } else {
                  LivingEntity entitySecondary = BlazeSlayerInfernoSkipper.INSTANCE.getEntitySecondary();
                  if (entitySecondary != null) {
                     text = null;
                     secondaryEntry = null;
                     INSTANCE.updateLivingEntity(entitySecondary);
                  } else {
                     EntityAim entityAim = BlazeSlayerInfernoSkipper.INSTANCE.getEntityAim();
                     if (entityAim != null) {
                        INSTANCE.updateText("waiting on the demon skip");
                        secondaryEntry = RotationController.invokeWithDefaults(
                           RotationController.INSTANCE,
                           entityAim,
                           new AimSettings(SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue()),
                           false,
                           4,
                           null
                        );
                     } else {
                        Vec3 vec = BlazeSlayerInfernoSkipper.INSTANCE.getVec();
                        if (vec != null) {
                           INSTANCE.updateText("waiting on the demon skip");
                           INSTANCE.updateSecondaryEntry(vec, 0.1);
                        } else if (secondaryLivingEntity == null || secondaryLivingEntity.getVehicle() != null && !InfernoBossController.INSTANCE.shouldSecondaryLiving(secondaryLivingEntity)) {
                           if (secondaryLivingEntity != null) {
                              this.updateText("waiting for the demon to land");
                              HellionShieldManager.Tag tag = HellionShieldManager.INSTANCE.resolveEntity(secondaryLivingEntity);
                              if (tag != null) {
                                 HellionShieldManager.PrimaryMode attunement = tag.getAttunement();
                                 if (attunement != null) {
                                    HellionShieldManager.PrimaryMode primaryMode = attunement;
                                    InfernoShieldController.INSTANCE.setEntry(primaryMode);
                                 }
                              }
                           } else {
                              this.updateText("nothing to fight while " + InfernoBossController.INSTANCE.getEntryAlt());
                              HellionShieldManager.PrimaryMode entry3 = InfernoBossController.INSTANCE.getEntry();
                              if (entry3 != null) {
                                 HellionShieldManager.PrimaryMode primaryMode2 = entry3;
                                 InfernoShieldController.INSTANCE.setEntry(primaryMode2);
                              }
                           }

                           invokeWithDefaults(this, this.getPosition(), 0.0, 2, null);
                        } else {
                           text = null;
                           secondaryEntry = null;
                           this.updateLivingEntity(secondaryLivingEntity);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public final void resetState() {
      invokeWithDefaultsAlt(this, "reset", false, 2, null);
      this.updateTextSecondary("reset");
      if (secondaryEntry != null) {
         secondaryEntry.processTarget();
      }

      secondaryEntry = null;
      InfernoMover.INSTANCE.reset();
      InfernoSlayerFeature.INSTANCE.getFootworkTookThe().processTarget();
      InfernoHazardTracker.INSTANCE.resetState();
      InfernoRagnarockHandler.INSTANCE.updateActiveAlt();
      InfernoSlayerFeature.INSTANCE.getMoodygrappleshot().resetStatePrimary();
      BlazeSlayerInfernoSkipper.INSTANCE.updateState();
      altEntry.reset();
      timestamp = 0L;
      secondaryTimestamp = 0L;
      livingEntity = null;
      text = null;
   }

   private boolean shouldDodgeReady() {
      LivingEntity livingEntity2 = InfernoBossController.INSTANCE.getLivingEntity();
      if (livingEntity2 != null) {
         LivingEntity livingEntity3 = livingEntity2;
         livingEntity2 = livingEntity3.getVehicle() == null ? livingEntity3 : null;
      } else {
         livingEntity2 = null;
      }

      LivingEntity livingEntity4 = livingEntity2;
      if (livingEntity4 == null) {
         livingEntity = null;
         return false;
      } else {
         if (livingEntity4 != livingEntity) {
            livingEntity = livingEntity4;
            altTimestamp = InfernoBossController.INSTANCE.getTimestamp();
            factor = livingEntity4.getHealth();
            fallbackTimestamp = InfernoBossController.INSTANCE.getTimestamp();
         }

         if (livingEntity4.hurtTime > 0) {
            fallbackTimestamp = InfernoBossController.INSTANCE.getTimestamp();
         }

         if (!InfernoBossController.INSTANCE.canHandleLivingEntity(livingEntity4) || (double)livingEntity4.getHealth() <= (double)factor * 0.9) {
            altTimestamp = InfernoBossController.INSTANCE.getTimestamp();
            factor = livingEntity4.getHealth();
         }

         boolean flag = InfernoBossController.INSTANCE.getTimestamp() - altTimestamp >= 60L;
         if (!flag && InfernoBossController.INSTANCE.getTimestamp() - fallbackTimestamp < 200L) {
            return false;
         } else {
            String str = flag ? "inside a wall where it can't be hit" : "where it hasn't been hit for 10s";
            NebulaChatLogger.processTextPrimary(
               InfernoSlayerFeature.INSTANCE.getMacroName(),
               "Our " + livingEntity4.getType().getDescription().getString() + " is stuck " + str + ", swapping lobby."
            );
            return true;
         }
      }
   }

   public final Vec3 getPosition() {
      InfernoBossController.QuaziiKind secondaryCount = InfernoBossController.INSTANCE.getSecondaryCount();
      double value = InfernoBossController.INSTANCE.getAltEntries().contains(secondaryCount) ? 1.5 : 3.0;
      Vec3 vec = (Vec3)InfernoBossController.INSTANCE.getSecondaryEntries().get(secondaryCount);
      if (vec != null) {
         vec = vec.add(0.0, value, 0.0);
         if (vec != null) {
            return vec;
         }
      }

      vec = InfernoBossController.INSTANCE.getPosition();
      return vec != null ? vec.add(0.0, 1.5, 0.0) : null;
   }

   private boolean canHandleLivingEntity(LivingEntity livingEntity2) {
      if (livingEntity2.getVehicle() != null || BlazeSlayerInfernoSkipper.INSTANCE.hasVecHolder()) {
         return false;
      } else if (InfernoMover.INSTANCE.hasUrgentHazard()) {
         return false;
      } else if (entry != null) {
         return entry.getEntity() == livingEntity2
            && PathfindingEngine.INSTANCE.hasPathfindingEngine()
            && !InfernoMover.INSTANCE.canHitInIdealRange(livingEntity2)
            && InfernoMover.INSTANCE.findSafeMeleeStandSpot(livingEntity2) != null;
      } else {
         double horizDist = WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), livingEntity2.position());
         double value = livingEntity2.onGround() && MinecraftAccessor.getPlayer().onGround()
            ? Math.abs(livingEntity2.getY() - MinecraftAccessor.getPlayer().getY())
            : 0.0;
         return !InfernoMover.INSTANCE.isAirborneOutsideLiquid()
            && InfernoBossController.INSTANCE.getTimestamp() >= timestamp
            && (horizDist > 12.0 || value > 3.0 && InfernoMover.INSTANCE.isFocusStagnant() && !InfernoMover.INSTANCE.canHitInIdealRange(livingEntity2) || InfernoMover.INSTANCE.isReachStalled())
            && InfernoMover.INSTANCE.findSafeMeleeStandSpot(livingEntity2) != null;
      }
   }

   private void updateSecondaryEntry(Vec3 vec, double doubleVal) {
      if (vec == null) {
         if (secondaryEntry != null) {
            secondaryEntry.processTarget();
         }

         secondaryEntry = null;
      } else {
         Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
         float amount = (float)Math.toDegrees(Math.atan2(eyePosition.y - vec.y, Math.max(WorldUtils.horizontalDistance(eyePosition, vec), 1.7)));
         secondaryEntry = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new PositionAim(vec, doubleVal, amount),
            new AimSettings(SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue() * 2.0),
            false,
            4,
            null
         );
      }
   }

   public static void invokeWithDefaults(InfernoDodgeController infernoDodgeController, Vec3 vec, double doubleVal, int idx, Object obj) {
      if ((idx & 2) != 0) {
         doubleVal = 0.5;
      }

      infernoDodgeController.updateSecondaryEntry(vec, doubleVal);
   }

   private void updateText(String str) {
      if (!Objects.equals(str, text)) {
         text = str;
         NebulaChatLogger.logText(InfernoSlayerFeature.INSTANCE.getMacroName(), "Idle: " + str);
      }

      this.updateTextSecondary(str);
   }

   private void updateBreakingPillar(InfernoPillarTracker.EntitySnapshot entitySnapshot) {
      text = null;
      this.updateTextSecondary("breaking our pillar");
      Vec3 vec = InfernoPillarTracker.INSTANCE.resolvePosition(entitySnapshot);
      if (vec == null) {
         if (secondaryEntry != null) {
            secondaryEntry.processTarget();
         }

         secondaryEntry = null;
         this.updateSecondaryTimestamp(entitySnapshot);
         if (entry == null) {
            InfernoSlayerFeature.INSTANCE.getFootworkTookThe().setStateValue(InfernoMover.INSTANCE.tickAndComputeInput());
         }
      } else {
         invokeWithDefaultsAlt(this, "in reach of our pillar", false, 2, null);
         InfernoSlayerFeature.INSTANCE.getFootworkTookThe().setStateValue(InfernoMover.INSTANCE.tickAndComputeInput());
         secondaryEntry = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new PositionAim(vec, 0.1),
            new AimSettings(SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue()),
            false,
            4,
            null
         );
         if (!ActionLockRegistry.INSTANCE.isAnyLockActive() && InfernoPillarTracker.INSTANCE.canHandleEntry(entitySnapshot, MinecraftAccessor.getInstance().hitResult)) {
            altEntry.tickLeftClick();
         }
      }
   }

   private void updateSecondaryTimestamp(InfernoPillarTracker.EntitySnapshot entitySnapshot) {
      if (InfernoMover.INSTANCE.hasUrgentHazard()) {
         secondaryTimestamp = 0L;
         invokeWithDefaultsAlt(this, "dodging before our pillar", false, 2, null);
      } else if ((entry != null ? (LivingEntity)entry.getEntity() : null) != entitySnapshot.getArmorStand() || !PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
         if (InfernoBossController.INSTANCE.getTimestamp() >= secondaryTimestamp) {
            secondaryTimestamp = InfernoBossController.INSTANCE.getTimestamp() + 20L;
            this.updateWalkingTarget(entitySnapshot.getArmorStand(), ((kotlin.jvm.functions.Function1) livingEntity -> InfernoDodgeController.resolvePosition(entitySnapshot, (LivingEntity) livingEntity)));
         }
      }
   }

   private void updateWalkingTarget(LivingEntity livingEntity2, Function1 callback) {
      this.updateTextSecondary("walking to the target");
      InfernoMover.INSTANCE.reset();
      entry = new EntityFollowGoal(livingEntity2, callback);
      Vec3 targetPosition = entry.getTargetPosition();
      String str;
      if (Objects.equals(targetPosition, livingEntity2.position())) {
         str = "";
      } else {
         double value = NebulaRuntime.computeDistance(targetPosition.x, 1);
         double value2 = NebulaRuntime.computeDistance(targetPosition.z, 1);
         double value3 = value;
         str = ", to stand at " + value3 + ", " + value2;
      }

      String text2 = str;
      str = InfernoSlayerFeature.INSTANCE.getMacroName();
      double value4 = NebulaRuntime.computeDistance(WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), livingEntity2.position()), 1);
      int id = livingEntity2.getId();
      NebulaChatLogger.logText(str, "Walking to #" + id + " (" + value4 + " away" + text2 + ")");
      PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, entry, null, this.resolveEntry(), null, 10, null);
   }

   private PathfindingEngine.Settings resolveEntry() {
      return new PathfindingEngine.Settings(2.0, new WalkSettings(null, false, null, false, false, false, ((kotlin.jvm.functions.Function1) vec -> InfernoDodgeController.canHandlePosition((Vec3) vec)), null, false, 0.0, null, 1983, null), InfernoHazardTracker.INSTANCE.resolveItems(100, entry.getTargetPosition()), false);
   }

   private void updateEntry(String str, boolean flag) {
      if (entry != null) {
         entry = null;
         if (flag) {
            timestamp = InfernoBossController.INSTANCE.getTimestamp() + 20L;
         }

         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         NebulaChatLogger.logText(InfernoSlayerFeature.INSTANCE.getMacroName(), "Walk ended (" + str + ")");
      }
   }

   public static void invokeWithDefaultsAlt(InfernoDodgeController infernoDodgeController, String str, boolean flag, int idx, Object obj) {
      if ((idx & 2) != 0) {
         flag = true;
      }

      infernoDodgeController.updateEntry(str, flag);
   }

   private void updateLivingEntity(LivingEntity livingEntity2) {
      if (!FireVeilController.INSTANCE.isRunning()) {
         NebulaChatLogger.logText(InfernoSlayerFeature.INSTANCE.getMacroName(), "Attacking #" + livingEntity2.getId());
      }

      FireVeilController.INSTANCE.updateFB(CombatTargetExtensions.asCombatTarget(livingEntity2), this.resolveEntrySecondary());
   }

   private void updateTextSecondary(String str) {
      if (FireVeilController.INSTANCE.isRunning()) {
         NebulaChatLogger.logText(InfernoSlayerFeature.INSTANCE.getMacroName(), "Attack stopped (" + str + ")");
         FireVeilController.INSTANCE.stopTask();
      }
   }

   private FireVeilController.CombatSettings resolveEntrySecondary() {
      return new FireVeilController.CombatSettings(InfernoShieldController.INSTANCE, SlayerMainFeature.INSTANCE.getFireVeilUsage(), SlayerMainFeature.INSTANCE.getFireVeilNearMobs(), true, new RotationSettings(SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue(), true, false, null, null, null, null, 124, null), ((Runnable) InfernoDodgeController::updateInfernoDodgeFallback));
   }

   public static final Vec3 resolvePosition(LivingEntity livingEntity2) {
      Vec3 vec = InfernoMover.INSTANCE.findSafeMeleeStandSpot(livingEntity2);
      if (vec == null) {
         vec = livingEntity2.position();
      }

      return vec;
   }

   public static final Vec3 resolvePosition(InfernoPillarTracker.EntitySnapshot entitySnapshot, LivingEntity livingEntity2) {
      return InfernoPillarTracker.INSTANCE.resolvePositionSecondary(entitySnapshot);
   }

   public static final boolean canHandlePosition(Vec3 vec) {
      return !MinecraftAccessor.getLevel().getFluidState(BlockPos.containing(vec)).is(FluidTags.LAVA);
   }

   public static final void updateInfernoDodgeFallback() {
      NebulaChatLogger.logText(InfernoSlayerFeature.INSTANCE.getMacroName(), "Combat gave up on the target");
   }
}
