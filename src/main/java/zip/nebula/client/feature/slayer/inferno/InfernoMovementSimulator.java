package zip.nebula.client.feature.slayer.inferno;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.collections.IntIterator;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import zip.nebula.client.feature.slayer.InfernoBossController;
import zip.nebula.client.feature.slayer.InfernoHazardTracker;
import zip.nebula.client.feature.slayer.InfernoSlayerFeature;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
public final class InfernoMovementSimulator {
   public static final InfernoMovementSimulator INSTANCE = new InfernoMovementSimulator();
   public static final MutableBlockPos scratchBlockPos = new MutableBlockPos();

   public final InfernoMovementSimulator.SimulationOutcome simulateWalkTo(Vec3 vec, Vec3 vec2, WalkPathExecutor.Controls controls, boolean flag, boolean flag2, boolean flag3) {
      PlayerPhysicsSimulator position = SlayerFootworkController.COMPANION.getPosition();
      AABB boundingBox = position.getBoundingBox();
      double value = this.resolveGroundY(position);
      boolean isStatePrimary = position.isStatePrimary();
      long timestamp = InfernoBossController.INSTANCE.getTimestamp();
      int idx = isStatePrimary ? 60 : Math.min(60, (int)(Math.hypot(vec.x - position.getDistanceSecondary(), vec.z - position.getDistanceInternal()) / 0.2) + 10);
      WalkPathExecutor.Controls controls2 = controls;
      int index = 0;
      int index2 = 1;
      for (; index2 <= idx; index2++) {
            if (vec2 != null && index2 > 1) {
               position.setFactor(
                  this.stepYawToward(
                     position.getFactorAlt(),
                     Rotation.COMPANION.resolveRotationSecondary(vec2, position.getPosition().add(0.0, (double)position.getFactor(), 0.0)).getYaw()
                  )
               );
            }

            AABB boundingBox2 = position.getBoundingBox();
            WalkPathExecutor.Controls controls3 = this.steerToward(position, vec, controls2, flag);
            controls2 = controls3;
            controls3.applyPlayerPhysicsSimulator(position);
            position.processTargetExtended();
            String str = this.checkTickHazard(position, boundingBox2, boundingBox, value, isStatePrimary, timestamp + (long)index2, index2, flag2);
            if (flag3 && Objects.equals(str, "beam")) {
            } else if (str != null) {
               return new InfernoMovementSimulator.SimulationOutcome(str, index2);
            }

            if (position.isEnabled()) {
               value = position.getDistanceAlternate();
            }

            boolean matched = controls3.getForward() != 0 || controls3.getStrafe() != 0;
            index = !isStatePrimary
                  && matched
                  && position.isEnabled()
                  && Math.hypot(position.getPosition().x - position.getPrimaryPosition().x, position.getPosition().z - position.getPrimaryPosition().z) < 0.03
               ? index + 1
               : 0;
            if (index >= 6) {
               return new InfernoMovementSimulator.SimulationOutcome("wall", index2);
            }

            if (!matched && position.isEnabled() && Math.hypot(position.getSecondaryPosition().x, position.getSecondaryPosition().z) < 0.01) {
               return new InfernoMovementSimulator.SimulationOutcome(this.validateArrivalSpot(position, vec, timestamp + (long)index2, flag2), index2);
            }

                  }

      return new InfernoMovementSimulator.SimulationOutcome(position.isEnabled() && Math.hypot(vec.x - position.getDistanceSecondary(), vec.z - position.getDistanceInternal()) <= 1.2
            ? this.validateArrivalSpot(position, vec, timestamp + (long)idx, flag2)
            : "stuck", idx);
   }

   public final InfernoMovementSimulator.TapSimulationResult simulateInputTap(WalkPathExecutor.Controls controls, int idx, boolean flag, boolean flag2) {
      PlayerPhysicsSimulator position = SlayerFootworkController.COMPANION.getPosition();
      AABB boundingBox = position.getBoundingBox();
      double value = this.resolveGroundY(position);
      boolean isStatePrimary = position.isStatePrimary();
      long timestamp = InfernoBossController.INSTANCE.getTimestamp();
      boolean matched = false;
      int index = 1;
      for (; index <= idx; index++) {
            AABB boundingBox2 = position.getBoundingBox();
            (position.isState() ? WalkPathExecutor.Controls.copyWithDefaults(controls, 0, 0, true, false, false, false, 59, null) : controls).applyPlayerPhysicsSimulator(position);
            position.processTargetExtended();
            if (position.isPrimaryEnabled()) {
               return new InfernoMovementSimulator.TapSimulationResult(new InfernoMovementSimulator.SimulationOutcome("wall", index), position.getPosition());
            }

            String str = this.checkTickHazard(position, boundingBox2, boundingBox, value, isStatePrimary, timestamp + (long)index, index, flag);
            if (flag2 && Objects.equals(str, "beam")) {
               matched = true;
            } else if (str != null) {
               return new InfernoMovementSimulator.TapSimulationResult(new InfernoMovementSimulator.SimulationOutcome(str, index), position.getPosition());
            }

            if (position.isEnabled()) {
               value = position.getDistanceAlternate();
            }

                  }

      return new InfernoMovementSimulator.TapSimulationResult(this.simulateCoastToStop(position, boundingBox, value, isStatePrimary, timestamp, idx, flag, flag2, matched), position.getPosition());
   }

   public final InfernoMovementSimulator.CustomTraceResult simulateCustomPath(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec, int idx, Function1 callback, Function2 block) {
      PlayerPhysicsSimulator positionPrimary = playerPhysicsSimulator.getPositionPrimary();
      double value = this.resolveGroundY(positionPrimary);
      boolean isStatePrimary = positionPrimary.isStatePrimary();
      ArrayList list = new ArrayList(idx);

      for (int i = 0; i < idx; i++) {
         if (vec != null && i > 0) {
            positionPrimary.setFactor(
               this.stepYawToward(
                  positionPrimary.getFactorAlt(),
                  Rotation.COMPANION.resolveRotationSecondary(vec, positionPrimary.getPosition().add(0.0, (double)positionPrimary.getFactor(), 0.0)).getYaw()
               )
            );
         }

         ((WalkPathExecutor.Controls)callback.invoke(i)).applyPlayerPhysicsSimulator(positionPrimary);
         positionPrimary.processTargetExtended();
         list.add(positionPrimary.getPosition());
         String str = this.checkBoundsViolation(positionPrimary, value, isStatePrimary);
         if (str == null) {
            String text = "bonk";
            str = positionPrimary.isSecondaryEnabled() && !positionPrimary.isEnabled() ? text : null;
         }

         String text2 = str;
         if (text2 != null) {
            return new InfernoMovementSimulator.CustomTraceResult(list, positionPrimary, text2);
         }

         if ((Boolean)block.invoke(positionPrimary, i)) {
            break;
         }
      }

      return new InfernoMovementSimulator.CustomTraceResult(list, positionPrimary, null);
   }

   public final WalkPathExecutor.Controls steerToward(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec, WalkPathExecutor.Controls controls, boolean flag) {
      WalkPathExecutor.Controls controls2 = this.computeDirectionalInput(playerPhysicsSimulator, vec, controls, flag);
      return (controls2.getForward() != 0 || controls2.getStrafe() != 0) && playerPhysicsSimulator.isState()
         ? WalkPathExecutor.Controls.copyWithDefaults(controls2, 0, 0, true, false, false, false, 59, null)
         : controls2.resolvePlayerPhysicsSimulator(playerPhysicsSimulator);
   }

   public final Double findStandableFloorY(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4) {
      int idx = (int)Math.floor(doubleVal);
      int index = (int)Math.floor(doubleVal2);
      int index2 = (int)Math.floor(doubleVal3 + 0.6);
      int index3 = (int)Math.floor(doubleVal3 - doubleVal4);
      for (; index2 >= index3; index2--) {
            scratchBlockPos.set(idx, index2, index);
            if (!MinecraftAccessor.getLevel().isLoaded(scratchBlockPos) || !MinecraftAccessor.getLevel().getFluidState(scratchBlockPos).isEmpty()
               )
             {
               return null;
            }

            Double blockTopY = this.getBlockTopY(idx, index2, index);
            if (blockTopY != null) {
               double value = blockTopY;
               if (!(value > doubleVal3 + 0.6 + 1.0E-6)) {
                  Double value2 = value;
                  double value3 = value2.doubleValue();
                  return INSTANCE.measureHeadroom(idx, index, value3) >= 1.8 ? value2 : null;
               }
            }

                  }

      return null;
   }

   public static Double findStandableFloorYDefault(InfernoMovementSimulator infernoMovementSimulator, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, int idx, Object obj) {
      if ((idx & 8) != 0) {
         doubleVal4 = 1.5;
      }

      return infernoMovementSimulator.findStandableFloorY(doubleVal, doubleVal2, doubleVal3, doubleVal4);
   }

   public final boolean isOverFluidEdge(AABB bounds) {
      int idx = (int)Math.floor(bounds.minX);
      int index = (int)Math.floor(bounds.maxX - 1.0E-6);
      for (; idx <= index; idx++) {
            int index2 = (int)Math.floor(bounds.minZ);
            int index3 = (int)Math.floor(bounds.maxZ - 1.0E-6);
            for (; index2 <= index3; index2++) {
                  int index4 = (int)Math.floor(bounds.minY);
                  int index5 = (int)Math.floor(bounds.minY - 1.5);
                  if (index5 <= index4) {
                     while (true) {
                        scratchBlockPos.set(idx, index4, index2);
                        if (!MinecraftAccessor.getLevel().getFluidState(scratchBlockPos).isEmpty()) {
                           return true;
                        }

                        if (this.getBlockTopY(idx, index4, index2) != null || index4 == index5) {
                           break;
                        }

                        index4--;
                     }
                  }

            }

      }

      return false;
   }

   private double resolveGroundY(PlayerPhysicsSimulator playerPhysicsSimulator) {
      double value;
      if (playerPhysicsSimulator.isEnabled()) {
         value = playerPhysicsSimulator.getDistanceAlternate();
      } else {
         Vec3 positionAlt = playerPhysicsSimulator.getPositionAlt();
         value = positionAlt != null ? positionAlt.y : playerPhysicsSimulator.getDistanceAlternate();
      }

      return value;
   }

   private String checkTickHazard(PlayerPhysicsSimulator playerPhysicsSimulator, AABB bounds, AABB bounds2, double doubleVal, boolean flag, long longVal, int idx, boolean flag2) {
      String str = this.checkBoundsViolation(playerPhysicsSimulator, doubleVal, flag);
      if (str != null) {
         return str;
      } else {
         double value = (double)longVal;
         if (InfernoHazardTracker.INSTANCE.isBoundingBox(bounds, playerPhysicsSimulator.getBoundingBox(), value, value + (double)1, bounds2, flag2)) {
            return "pit";
         } else if (InfernoHazardTracker.INSTANCE.isBoundingBoxPrimary(bounds, playerPhysicsSimulator.getBoundingBox(), value, value + (double)1, bounds2, flag2)) {
            return "fire";
         } else {
            return InfernoHazardTracker.invokeWithDefaults(InfernoHazardTracker.INSTANCE, bounds, playerPhysicsSimulator.getBoundingBox(), idx, false, 8, null)
                  && !InfernoHazardTracker.invokeWithDefaults(InfernoHazardTracker.INSTANCE, bounds2, bounds2, idx, false, 8, null)
               ? "beam"
               : null;
         }
      }
   }

   private InfernoMovementSimulator.SimulationOutcome simulateCoastToStop(
      PlayerPhysicsSimulator playerPhysicsSimulator, AABB bounds, double doubleVal, boolean flag, long longVal, int idx, boolean flag2, boolean flag3, boolean flag4
   ) {
      int index = idx;
      boolean matched = flag4;
      double value = doubleVal;
      int index2 = idx + (playerPhysicsSimulator.isEnabled() ? 10 : 40);

      while (index < index2 && (!playerPhysicsSimulator.isEnabled() || !(Math.hypot(playerPhysicsSimulator.getSecondaryPosition().x, playerPhysicsSimulator.getSecondaryPosition().z) < 0.01))) {
         index++;
         AABB boundingBox = playerPhysicsSimulator.getBoundingBox();
         new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null).applyPlayerPhysicsSimulator(playerPhysicsSimulator);
         playerPhysicsSimulator.processTargetExtended();
         if (playerPhysicsSimulator.isPrimaryEnabled()) {
            return new InfernoMovementSimulator.SimulationOutcome("wall", index);
         }

         String str = this.checkTickHazard(playerPhysicsSimulator, boundingBox, bounds, value, flag, longVal + (long)index, index, flag2);
         if (flag3 && Objects.equals(str, "beam")) {
            matched = true;
         } else if (str != null) {
            return new InfernoMovementSimulator.SimulationOutcome(str, index);
         }

         if (playerPhysicsSimulator.isEnabled()) {
            value = playerPhysicsSimulator.getDistanceAlternate();
         }
      }

      AABB boundingBox2 = playerPhysicsSimulator.getBoundingBox();
      if (!flag2 && this.isOverFluidEdge(boundingBox2)) {
         return new InfernoMovementSimulator.SimulationOutcome("edge", index);
      } else if (InfernoHazardTracker.invokeWithDefaults(
         InfernoHazardTracker.INSTANCE, boundingBox2, boundingBox2, (double)(longVal + (long)index), (double)(longVal + (long)index + (long)40), null, 16, null
      )) {
         return new InfernoMovementSimulator.SimulationOutcome("red", index);
      } else {
         if (InfernoSlayerFeature.INSTANCE.getDodgeBeam()) {
            Iterable intRange = new IntRange(index, index + 8);
            boolean matched2;
            if (intRange instanceof Collection && ((Collection)intRange).isEmpty()) {
               matched2 = false;
            } else {
               Iterator it = intRange.iterator();

               matched2 = false;
               while (it.hasNext()) {

                  int index3 = ((IntIterator)it).nextInt();
                  if (InfernoHazardTracker.invokeWithDefaults(InfernoHazardTracker.INSTANCE, boundingBox2, boundingBox2, index3, false, 8, null)) {
                     matched2 = true;
                     break;
                  }
               }
            }

            if (matched2) {
               return new InfernoMovementSimulator.SimulationOutcome("beam", index);
            }
         }

         return new InfernoMovementSimulator.SimulationOutcome(null, idx, matched);
      }
   }

   private String validateArrivalSpot(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec, long longVal, boolean flag) {
      AABB boundingBox = playerPhysicsSimulator.getBoundingBox();
      return Math.abs(playerPhysicsSimulator.getDistanceAlternate() - vec.y) > 0.6
         ? "stuck"
         : (
            !flag && this.isOverFluidEdge(boundingBox)
               ? "edge"
               : (InfernoHazardTracker.invokeWithDefaults(InfernoHazardTracker.INSTANCE, boundingBox, boundingBox, (double)longVal, (double)(longVal + (long)40), null, 16, null) ? "red" : null)
         );
   }

   private WalkPathExecutor.Controls computeDirectionalInput(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec, WalkPathExecutor.Controls controls, boolean flag) {
      double value = vec.x - playerPhysicsSimulator.getDistanceSecondary();
      double value2 = vec.z - playerPhysicsSimulator.getDistanceInternal();
      double value3 = Math.hypot(value, value2);
      if (!(value3 <= 0.6) && (!(value3 < 2.0) || !this.willCoastReachGoal(playerPhysicsSimulator, value / value3, value2 / value3, value3))) {
         Pair pair = SlayerFootworkController.COMPANION.resolvePair(playerPhysicsSimulator.getFactorAlt(), value, value2, controls);
         int idx = ((Number)pair.component1()).intValue();
         int index = ((Number)pair.component2()).intValue();
         return new WalkPathExecutor.Controls(idx, index, flag && idx > 0 && index == 0 && value3 > 3.0);
      } else {
         return new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
      }
   }

   private boolean willCoastReachGoal(PlayerPhysicsSimulator playerPhysicsSimulator, double doubleVal, double doubleVal2, double doubleVal3) {
      if (Math.hypot(playerPhysicsSimulator.getSecondaryPosition().x, playerPhysicsSimulator.getSecondaryPosition().z) < 0.01 && playerPhysicsSimulator.isEnabled()) {
         return false;
      } else {
         PlayerPhysicsSimulator positionPrimary = playerPhysicsSimulator.getPositionPrimary();
         int idx = 1;
         int index = playerPhysicsSimulator.isEnabled() ? 10 : 40;
         if (idx <= index) {
            for (; ; idx++) {
               new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null).applyPlayerPhysicsSimulator(positionPrimary);
               positionPrimary.processTargetExtended();
               if (positionPrimary.isEnabled() && Math.hypot(positionPrimary.getSecondaryPosition().x, positionPrimary.getSecondaryPosition().z) < 0.01 || idx == index) {
                  break;
               }

               }
         }

         return (positionPrimary.getDistanceSecondary() - playerPhysicsSimulator.getDistanceSecondary()) * doubleVal + (positionPrimary.getDistanceInternal() - playerPhysicsSimulator.getDistanceInternal()) * doubleVal2 >= doubleVal3 - 0.6;
      }
   }

   private float stepYawToward(float floatVal, float floatVal2) {
      return floatVal + RangesKt.coerceIn(Mth.wrapDegrees(floatVal2 - floatVal), -20.0F, 20.0F);
   }

   private String checkBoundsViolation(PlayerPhysicsSimulator playerPhysicsSimulator, double doubleVal, boolean flag) {
      return !(Math.abs(playerPhysicsSimulator.getDistanceSecondary()) <= Double.MAX_VALUE)
            || !(Math.abs(playerPhysicsSimulator.getDistanceAlternate()) <= Double.MAX_VALUE)
            || !(Math.abs(playerPhysicsSimulator.getDistanceInternal()) <= Double.MAX_VALUE)
         ? "non-finite"
         : (
            !MinecraftAccessor.getLevel().isLoaded(BlockPos.containing(playerPhysicsSimulator.getPosition()))
               ? "unloaded"
               : (
                  playerPhysicsSimulator.isStatePrimary() && !flag
                     ? "fluid"
                     : (
                        playerPhysicsSimulator.getDistanceAlternate() < (double)MinecraftAccessor.getLevel().getMinY()
                           ? "void"
                           : (doubleVal - playerPhysicsSimulator.getDistanceAlternate() > 1.5 ? "drop" : (!flag && playerPhysicsSimulator.isEnabled() && playerPhysicsSimulator.getDistanceAlternate() - doubleVal > 1.5 ? "rise" : null))
                     )
               )
         );
   }

   private double measureHeadroom(int idx, int offset, double doubleVal) {
      int index = (int)Math.floor(doubleVal);
      int index2 = (int)Math.floor(doubleVal + 1.8);
      for (; index <= index2; index++) {
            scratchBlockPos.set(idx, index, offset);
            VoxelShape collisionShape = MinecraftAccessor.getLevel()
               .getBlockState(scratchBlockPos)
               .getCollisionShape(MinecraftAccessor.getLevel(), scratchBlockPos);
            if (!collisionShape.isEmpty() && !((double)index + collisionShape.max(Axis.Y) <= doubleVal + 1.0E-6)) {
               return RangesKt.coerceIn((double)index + collisionShape.min(Axis.Y) - doubleVal, 0.0, 1.8);
            }

      }

      return 1.8;
   }

   private Double getBlockTopY(int idx, int index, int offset) {
      scratchBlockPos.set(idx, index, offset);
      VoxelShape collisionShape = MinecraftAccessor.getLevel()
         .getBlockState(scratchBlockPos)
         .getCollisionShape(MinecraftAccessor.getLevel(), scratchBlockPos);
      return collisionShape.isEmpty() ? null : (double)index + collisionShape.max(Axis.Y);
   }

   public static final class CustomTraceResult {
      public final List pathPoints;
      public final PlayerPhysicsSimulator finalState;
      public final String failureReason;
      @JvmField
      public static final int STABILITY = PlayerPhysicsSimulator.COUNT;

      public CustomTraceResult(List pathPoints2, PlayerPhysicsSimulator finalState2, String failureReason2) {
         this.pathPoints = pathPoints2;
         this.finalState = finalState2;
         this.failureReason = failureReason2;
      }

      public final List getPathPoints() {
         return this.pathPoints;
      }

      public final PlayerPhysicsSimulator getFinalState() {
         return this.finalState;
      }

      public final String getFailureReason() {
         return this.failureReason;
      }
   }

   public static final class TapSimulationResult {
      public final InfernoMovementSimulator.SimulationOutcome outcome;
      public final Vec3 endPosition;
      @JvmField
      public static final int STABILITY = 8;

      public TapSimulationResult(InfernoMovementSimulator.SimulationOutcome outcome2, Vec3 endPosition2) {
         this.outcome = outcome2;
         this.endPosition = endPosition2;
      }

      public final InfernoMovementSimulator.SimulationOutcome getOutcome() {
         return this.outcome;
      }

      public final Vec3 getEndPosition() {
         return this.endPosition;
      }
   }

   public static final class SimulationOutcome {
      public final String failureReason;
      public final int ticks;
      public final boolean crossedBeam;
      public final boolean safe;
      public final boolean avoidableHazard;

      public SimulationOutcome(String failureReason2, int ticks2, boolean crossedBeam2) {
         super();
         this.failureReason = failureReason2;
         this.ticks = ticks2;
         this.crossedBeam = crossedBeam2;
         this.safe = this.failureReason == null;
         this.avoidableHazard = Objects.equals(this.failureReason, "pit") || Objects.equals(this.failureReason, "fire") || Objects.equals(this.failureReason, "beam");
      }

      public SimulationOutcome(String str, int idx, boolean flag, int index, DefaultConstructorMarker defaultMarker) {
         if ((index & 4) != 0) {
            flag = false;
         }

         this(str, idx, flag);
      }

      public final String getFailureReason() {
         return this.failureReason;
      }

      public final int getTicks() {
         return this.ticks;
      }

      public final boolean isCrossedBeam() {
         return this.crossedBeam;
      }

      public final boolean isSafe() {
         return this.safe;
      }

      public final boolean isAvoidableHazard() {
         return this.avoidableHazard;
      }
   
      public SimulationOutcome(String str, int idx) {
         this(str, idx, false, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
