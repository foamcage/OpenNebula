package zip.nebula.client.util.pathfinding.etherwarp;

import kotlin.jvm.functions.Function1;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.rotation.human.MouseGcdGrid;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

import net.minecraft.core.BlockPos;
public final class EtherwarpTarget {
   public final BlockPos targetPos;
   public Vec3 targetPosition;
   public float threshold;

   public static final boolean canEtherwarpTarget(EtherwarpTarget etherwarpTarget, Vec3 vec, float floatVal, Rotation rotation) {
      return RaycastUtil.INSTANCE.canEtherwarpToBlock(rotation, etherwarpTarget.targetPos, vec, floatVal);
   }

   public final float getThreshold() {
      return this.threshold;
   }

   public final Rotation resolveRotation(Vec3 vec) {
      MouseGcdGrid mouseGcdGrid = MouseGcdGrid.Companion.forRotationDefault(MouseGcdGrid.COMPANION, null, 1, null);
      if (this.targetPosition != null) {
         Vec3 targetPosition2 = this.targetPosition;
         Rotation rotation2 = resolveRotation(mouseGcdGrid, Rotation.COMPANION.resolveRotationSecondary(targetPosition2, vec));
         Rotation rotation3 = RaycastUtil.INSTANCE.canEtherwarpToBlock(rotation2, this.targetPos, vec, this.threshold) ? rotation2 : null;
         if (rotation3 != null) {
            Rotation rotation4 = rotation3;
            return rotation4;
         }
      }

      float[] floatVals = new float[]{0.04F, 0.0F};
      float[] floatVals2 = floatVals;
      int idx = 0;
      int length = floatVals.length;

      float amount;
      Rotation rotation5;
      for (; ; idx++) {
         if (idx >= length) {
            return null;
         }

         amount = floatVals2[idx];
         final float captured1 = amount;
         Function1 callback = rotation -> EtherwarpTarget.canEtherwarpTarget(this, vec, captured1, (Rotation) rotation);
         Rotation rotation6 = resolveRotation(
            mouseGcdGrid, Rotation.COMPANION.resolveRotationSecondary(WorldUtils.topCenterOf(this.targetPos).add(0.0, -0.05, 0.0), vec)
         );
         rotation5 = ((Boolean)(callback.invoke(rotation6))).booleanValue() ? rotation6 : null;
         if (rotation5 != null) {
            break;
         }

         rotation5 = mouseGcdGrid != null ? mouseGcdGrid.sampleInteriorRotation(new AABB(this.targetPos), vec, callback) : null;
         if (rotation5 != null) {
            break;
         }

         rotation5 = Rotation.Companion.applyWithDefaults(Rotation.COMPANION, this.targetPos, vec, false, 0.0, amount, 12, null);
         if (rotation5 != null) {
            break;
         }

         }

      Rotation rotation7 = rotation5;
      this.threshold = amount;
      this.targetPosition = (Vec3)new AABB(this.targetPos)
         .clip(vec, vec.add(rotation7.getPosition().scale(vec.distanceTo(WorldUtils.centerOf(this.targetPos)) + 2.0)))
         .orElse(WorldUtils.centerOf(this.targetPos));
      return rotation7;
   }

   public final BlockPos getTargetPos() {
      return this.targetPos;
   }

   private static final Rotation resolveRotation(MouseGcdGrid mouseGcdGrid, Rotation rotation) {
      if (mouseGcdGrid != null) {
         Rotation rotation2 = mouseGcdGrid.snapRotation(rotation);
         if (rotation2 != null) {
            return rotation2;
         }
      }

      return rotation;
   }

   public EtherwarpTarget(BlockPos targetPos2) {
      this.targetPos = targetPos2;
      this.threshold = 0.04F;
   }
}
