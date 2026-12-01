package zip.nebula.client.util.rotation.core;

import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.RaycastUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.util.rotation.human.AimPointSampler;
public final class BlockAim implements RotationTarget {
   public final BlockPos pos;
   public final Vec3 point;
   public final double reach;
   public final Double radius;
   public final boolean fullBlocks;
   public final boolean clearOfEntities;
   public Vec3 position;

   @Override
   public ResolvedAimTarget resolveAimPoint(Vec3 vec, float floatVal) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         return null;
      } else {
         ClientLevel level2 = level;
         VoxelShape shape = level2.getBlockState(this.pos).getShape(level2, this.pos);
         AABB bounds = shape.isEmpty() ? new AABB(this.pos) : shape.bounds().move(this.pos);
         Vec3 point2 = this.point;
         if (this.point == null) {
            point2 = this.position;
            if (this.position == null) {
               Vec3 vec2 = this.resolvePosition(vec, bounds);
               this.position = vec2;
               point2 = vec2;
            }
         }

         Vec3 vec3 = point2;
         double distance = vec.distanceTo(vec3);
         float amount = this.radius != null && this.point != null
            ? AimPointSampler.angularDiameter(this.radius * 2.0, distance)
            : AimPointSampler.angularDiameter(bounds.getSize(), distance);
         return new ResolvedAimTarget(Rotation.COMPANION.resolveRotationSecondary(vec3, vec), amount, 0.0F, true);
      }
   }

   @Override
   public boolean isSameTargetType(RotationTarget rotationTarget) {
      return rotationTarget instanceof BlockAim && Objects.equals(((BlockAim)rotationTarget).pos, this.pos);
   }

   @Override
   public boolean isInstantSnap() {
      if (this.position == null) {
         return false;
      } else {
         this.position = null;
         return true;
      }
   }

   private Vec3 resolvePosition(Vec3 vec, AABB bounds) {
      Rotation rotation = Rotation.Companion.applyWithDefaults(
         Rotation.COMPANION, this.pos, this.reach, vec, false, false, false, !this.clearOfEntities, false, true, this.fullBlocks, null, 1192, null
      );
      if (rotation == null) {
         return bounds.getCenter();
      } else {
         Rotation rotation2 = rotation;
         BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE, vec, rotation2, this.reach, false, false, this.fullBlocks, false, null, 208, null
         );
         return blockHitResult.getType() == HitResult.Type.BLOCK && Objects.equals(blockHitResult.getBlockPos(), this.pos)
            ? blockHitResult.getLocation()
            : bounds.getCenter();
      }
   }

   @Override
   public boolean isAimWithinTolerance(Vec3 vec, Rotation rotation) {
      BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(
         RaycastUtil.INSTANCE, vec, rotation, this.reach, false, false, this.fullBlocks, false, null, 216, null
      );
      if (blockHitResult.getType() == HitResult.Type.BLOCK && Objects.equals(blockHitResult.getBlockPos(), this.pos)) {
         return !(this.clearOfEntities && RaycastUtil.raycastEntityDefault(RaycastUtil.INSTANCE, vec, blockHitResult.getLocation(), null, 4, null) != null) && (this.radius == null || this.point == null || blockHitResult.getLocation().distanceTo(this.point) <= this.radius);
      } else {
         return false;
      }
   }

   public BlockAim(
      BlockPos pos2, Vec3 vec, double doubleVal, Double doubleVal2, boolean flag, boolean flag2, int idx, DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 2) != 0) {
         vec = null;
      }

      if ((idx & 4) != 0) {
         doubleVal = 4.5;
      }

      if ((idx & 8) != 0) {
         doubleVal2 = null;
      }

      if ((idx & 16) != 0) {
         flag = false;
      }

      if ((idx & 32) != 0) {
         flag2 = false;
      }

      this(pos2, vec, doubleVal, doubleVal2, flag, flag2);
   }

   public BlockAim(BlockPos pos2, Vec3 point2, double reach2, Double radius2, boolean fullBlocks2, boolean clearOfEntities2) {
      super();
      this.pos = pos2;
      this.point = point2;
      this.reach = reach2;
      this.radius = radius2;
      this.fullBlocks = fullBlocks2;
      this.clearOfEntities = clearOfEntities2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof BlockAim)) {
         return false;
      } else {
         BlockAim blockAim = (BlockAim)other;
         if (!Objects.equals(this.pos, blockAim.pos)) {
            return false;
         } else if (!Objects.equals(this.point, blockAim.point)) {
            return false;
         } else if (Double.compare(this.reach, blockAim.reach) != 0) {
            return false;
         } else if (!Intrinsics.areEqual(this.radius, blockAim.radius)) {
            return false;
         } else {
            return !(this.fullBlocks != blockAim.fullBlocks) && (this.clearOfEntities == blockAim.clearOfEntities);
         }
      }
   }

   @Override
   public String toString() {
      boolean clearOfEntities2 = this.clearOfEntities;
      boolean fullBlocks2 = this.fullBlocks;
      Double radius2 = this.radius;
      double reach2 = this.reach;
      Vec3 point2 = this.point;
      BlockPos pos2 = this.pos;
      return "BlockAim(pos=" + pos2 + ", point=" + point2 + ", reach=" + reach2 + ", radius=" + radius2 + ", fullBlocks=" + fullBlocks2 + ", clearOfEntities=" + clearOfEntities2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.pos.hashCode();
      idx = idx * 31 + (this.point == null ? 0 : this.point.hashCode());
      idx = idx * 31 + Double.hashCode(this.reach);
      idx = idx * 31 + (this.radius == null ? 0 : this.radius.hashCode());
      idx = idx * 31 + Boolean.hashCode(this.fullBlocks);
      return idx * 31 + Boolean.hashCode(this.clearOfEntities);
   }

   public final BlockPos getPos() {
      return this.pos;
   }

   public BlockAim(BlockPos pos2) {
      this(pos2, (Vec3) null, 0.0, (Double) null, false, false, 62, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public BlockAim(BlockPos pos2, Vec3 vec) {
      this(pos2, vec, 0.0, (Double) null, false, false, 60, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public BlockAim(BlockPos pos2, double doubleVal) {
      this(pos2, (Vec3) null, doubleVal, (Double) null, false, false, 58, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public BlockAim(BlockPos pos2, double doubleVal, boolean flag) {
      this(pos2, (Vec3) null, doubleVal, (Double) null, false, flag, 26, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public BlockAim(BlockPos pos2, Vec3 vec, double doubleVal) {
      this(pos2, vec, doubleVal, (Double) null, false, false, 56, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public BlockAim(BlockPos pos2, boolean flag) {
      this(pos2, (Vec3) null, 0.0, (Double) null, false, flag, 30, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public BlockAim(BlockPos pos2, Vec3 vec, double doubleVal, Double doubleVal2) {
      this(pos2, vec, doubleVal, doubleVal2, false, false, 48, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public BlockAim(BlockPos pos2, Vec3 vec, double doubleVal, boolean flag) {
      this(pos2, vec, doubleVal, (Double) null, false, flag, 24, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
