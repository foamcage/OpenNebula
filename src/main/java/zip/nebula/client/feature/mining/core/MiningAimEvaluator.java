package zip.nebula.client.feature.mining.core;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.jvm.JvmField;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;

public final class MiningAimEvaluator {
   public static final MiningAimEvaluator INSTANCE = new MiningAimEvaluator();

   public final MiningAimEvaluator.VecHolder resolveVecHolderForPosition(
      PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec, boolean flag, boolean flag2, Integer intVal, int idx, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, int offset
   ) {
      double value = playerPhysicsSimulator.getDistanceAlternate() - doubleVal4;
      PlayerPhysicsSimulator positionPrimary = playerPhysicsSimulator.getPositionPrimary();
      double value2 = doubleVal;
      double value3 = this.resolveDistanceForPosition(positionPrimary, vec);
      double MAX_VALUE = Double.MAX_VALUE;
      MiningAimEvaluator.VecHolder vecHolder = null;
      int index = 0;

      while (true) {
         if (flag && idx + index >= (intVal != null ? intVal : idx)) {
            PlayerPhysicsSimulator playerPhysicsSimulator2 = this.transformPosition(positionPrimary, flag2, true, offset, doubleVal4);
            MiningAimEvaluator.VecHolder vecHolder2;
            if (playerPhysicsSimulator2 != null) {
               PlayerPhysicsSimulator playerPhysicsSimulator3 = playerPhysicsSimulator2;
               vecHolder2 = new MiningAimEvaluator.VecHolder(vec, idx + index, index + offset + 1, INSTANCE.resolveDistanceForPosition(playerPhysicsSimulator3, vec), flag2);
            } else {
               vecHolder2 = null;
            }

            MiningAimEvaluator.VecHolder vecHolder3 = vecHolder2;
            if (intVal != null) {
               return vecHolder3;
            }

            if (vecHolder3 != null && (vecHolder == null || this.canHandleVecHolder(vecHolder3, vecHolder, doubleVal3))) {
               vecHolder = vecHolder3;
            }

            if (vecHolder3 != null && vecHolder3.getDistance() > MAX_VALUE) {
               return vecHolder;
            }

            MAX_VALUE = vecHolder3 != null ? vecHolder3.getDistance() : MAX_VALUE;
         }

         Vec3 position = positionPrimary.getPosition();
         Pair pair = this.resolvePairForPosition(positionPrimary, vec, value2, flag2);
         WalkPathExecutor.Controls controls = (WalkPathExecutor.Controls)pair.component1();
         double value4 = ((Number)pair.component2()).doubleValue();
         value2 = value4;
         controls.applyPlayerPhysicsSimulator(positionPrimary);
         positionPrimary.processTargetExtended();
         index++;
         if (positionPrimary.isPrimaryEnabled() || positionPrimary.getDistanceAlternate() < value) {
            return vecHolder;
         }

         if (!flag && this.resolveDistanceForVec(position, positionPrimary.getPosition(), vec) < doubleVal2) {
            return new MiningAimEvaluator.VecHolder(vec, Integer.MAX_VALUE, index, 0.0, flag2);
         }

         double value5 = this.resolveDistanceForPosition(positionPrimary, vec);
         if (value5 >= value3) {
            return vecHolder;
         }

         value3 = value5;
      }
   }

   public final Pair resolvePairForPosition(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec, double doubleVal, boolean flag) {
      Pair pair = SlayerFootworkController.COMPANION.computePair(playerPhysicsSimulator.getFactorAlt(), vec.x - playerPhysicsSimulator.getDistanceSecondary(), vec.z - playerPhysicsSimulator.getDistanceInternal(), doubleVal);
      Pair pair2 = (Pair)pair.component1();
      double value = ((Number)pair.component2()).doubleValue();
      return TuplesKt.to(
         new WalkPathExecutor.Controls(((Number)pair2.getFirst()).intValue(), ((Number)pair2.getSecond()).intValue(), false, flag, false, false, 52, null), value
      );
   }

   public final boolean canHandleVecHolder(MiningAimEvaluator.VecHolder vecHolder, MiningAimEvaluator.VecHolder vecHolder2, double doubleVal) {
      boolean flag = vecHolder.getDistance() <= doubleVal;
      if (flag != vecHolder2.getDistance() <= doubleVal) {
         return flag;
      } else {
         return flag ? vecHolder.getCountPrimary() < vecHolder2.getCountPrimary() : vecHolder.getDistance() < vecHolder2.getDistance();
      }
   }

   public final double resolveDistanceForPosition(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec) {
      return playerPhysicsSimulator.getPosition().subtract(vec).horizontalDistance();
   }

   public final double resolveDistanceForVec(Vec3 vec, Vec3 vec2, Vec3 vec3) {
      Vec3 vec4 = new Vec3(vec2.x - vec.x, 0.0, vec2.z - vec.z);
      Vec3 vec5 = new Vec3(vec3.x - vec.x, 0.0, vec3.z - vec.z);
      double value = RangesKt.coerceIn(vec5.dot(vec4) / RangesKt.coerceAtLeast(vec4.lengthSqr(), 1.0E-9), 0.0, 1.0);
      return vec5.subtract(vec4.scale(value)).length();
   }

   public final PlayerPhysicsSimulator transformPosition(PlayerPhysicsSimulator playerPhysicsSimulator, boolean flag, boolean flag2, int idx, double doubleVal) {
      PlayerPhysicsSimulator positionPrimary = playerPhysicsSimulator.getPositionPrimary();
      WalkPathExecutor.Controls controls = new WalkPathExecutor.Controls(flag);
      double value = playerPhysicsSimulator.getDistanceAlternate() - doubleVal;
      int index = idx + 1;

      for (int i = 0; i < index; i++) {
         controls.applyPlayerPhysicsSimulator(positionPrimary);
         positionPrimary.processTargetExtended();
         if (flag2 && (positionPrimary.isPrimaryEnabled() || positionPrimary.getDistanceAlternate() < value)) {
            return null;
         }
      }

      return positionPrimary;
   }

   public static final class VecHolder {
      public final Vec3 vec;
      public final int count;
      public final int countPrimary;
      public final double distance;
      public final boolean enabled;

      public VecHolder(Vec3 vec2, int count2, int countPrimary2, double distance2, boolean enabled2) {
         this.vec = vec2;
         this.count = count2;
         this.countPrimary = countPrimary2;
         this.distance = distance2;
         this.enabled = enabled2;
      }

      public final Vec3 getVec() {
         return this.vec;
      }

      public final int getCount() {
         return this.count;
      }

      public final int getCountPrimary() {
         return this.countPrimary;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }
   }
}
