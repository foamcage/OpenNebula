package zip.nebula.client.util.pathfinding.walk;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.VecPathTarget;
import zip.nebula.client.util.pathfinding.grid.BlockPathTarget;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;

public final class PredictiveGoal {
      public static final PredictiveGoal.Companion COMPANION = new PredictiveGoal.Companion(null);
      public final Vec3 position;
      public final BlockPos support;
      public final BlockPos water;

      public PredictiveGoal(Vec3 position2, BlockPos support2, BlockPos water2) {
         this.position = position2;
         this.support = support2;
         this.water = water2;
      }

      public PredictiveGoal(Vec3 vec, BlockPos pos, BlockPos pos2, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 2) != 0) {
            pos = null;
         }

         if ((idx & 4) != 0) {
            pos2 = null;
         }

         this(vec, pos, pos2);
      }

      public final Vec3 getPosition() {
         return this.position;
      }

      public final BlockPos getSupport() {
         return this.support;
      }

      public final BlockPos getWater() {
         return this.water;
      }

      public final boolean isPlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator, double doubleVal) {
         return playerPhysicsSimulator.getPosition().distanceTo(this.position) < doubleVal
            && (
               this.support == null
                  || playerPhysicsSimulator.isEnabled() && Objects.equals(playerPhysicsSimulator.getBlockPos(), this.support) && Math.abs(playerPhysicsSimulator.getDistanceAlternate() - this.position.y) < 1.0E-4
            )
            && (this.water == null || playerPhysicsSimulator.getActiveEnabledComponent() && Objects.equals(BlockPos.containing(playerPhysicsSimulator.getPosition()), this.water));
      }

      public final boolean isPlayerPhysicsSimulatorPrimary(PlayerPhysicsSimulator playerPhysicsSimulator, double doubleVal) {
         return this.water == null
            ? this.isPlayerPhysicsSimulator(playerPhysicsSimulator, doubleVal)
            : playerPhysicsSimulator.getActiveEnabledComponent()
               && Objects.equals(BlockPos.containing(playerPhysicsSimulator.getPosition()), this.water)
               && playerPhysicsSimulator.getPosition().subtract(this.position).horizontalDistance() < doubleVal;
      }

      @Override
      public String toString() {
         BlockPos water2 = this.water;
         BlockPos support2 = this.support;
         Vec3 position2 = this.position;
         return "PredictiveGoal(position=" + position2 + ", support=" + support2 + ", water=" + water2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.position.hashCode();
         idx = idx * 31 + (this.support == null ? 0 : this.support.hashCode());
         return idx * 31 + (this.water == null ? 0 : this.water.hashCode());
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PredictiveGoal)) {
            return false;
         } else {
            PredictiveGoal predictiveGoal = (PredictiveGoal)other;
            if (!Objects.equals(this.position, predictiveGoal.position)) {
               return false;
            } else {
               return (Objects.equals(this.support, predictiveGoal.support)) && (Objects.equals(this.water, predictiveGoal.water));
            }
         }
      }

      public static final class Companion {
         public Companion() {
         }

         public final PredictiveGoal resolveTarget(SpatialTarget spatialTarget, Vec3 vec, Level level) {
            if (spatialTarget instanceof BlockPathTarget) {
               BlockPos blockPos = ((BlockPathTarget)spatialTarget).getBlockPos();
               BlockState blockState = level.getBlockState(blockPos);
               Iterable iterable = blockState.getCollisionShape(level, blockPos).toAabbs();
               Collection list = new ArrayList();

               for (Object item : iterable) {
                  AABB bounds = (AABB)item;
                  if (bounds.minX <= 0.5 && bounds.maxX >= 0.5 && bounds.minZ <= 0.5 && bounds.maxZ >= 0.5) {
                     list.add(item);
                  }
               }

               Iterator it = ((List)list).iterator();
               Double value;
               if (!it.hasNext()) {
                  value = null;
               } else {
                  AABB bounds2 = (AABB)it.next();
                  double maxY = bounds2.maxY;

                  while (it.hasNext()) {
                     AABB bounds3 = (AABB)it.next();
                     double maxY2 = bounds3.maxY;
                     maxY = Math.max(maxY, maxY2);
                  }

                  value = maxY;
               }

               Double value2 = value;
               if (value2 != null) {
                  Vec3 vec2 = new Vec3((double)blockPos.getX() + 0.5, (double)blockPos.getY() + value2, (double)blockPos.getZ() + 0.5);
                  BlockPos pos = BlockPos.containing(vec2.add(0.0, 1.0E-4, 0.0));
                  FluidState fluidState = level.getFluidState(pos);
                  if (fluidState.is(FluidTags.WATER) && vec2.y + 1.0E-4 < (double)((float)pos.getY() + fluidState.getHeight(level, pos))) {
                     return new PredictiveGoal(vec2, blockPos);
                  }
               }

               if (value2 == null && blockState.getFluidState().is(FluidTags.WATER)) {
                  double height = (double)blockState.getFluidState().getHeight(level, blockPos);
                  return new PredictiveGoal(
                     new Vec3((double)blockPos.getX() + 0.5, (double)blockPos.getY() + Math.min(0.5, height * 0.5), (double)blockPos.getZ() + 0.5), null, blockPos, 2, null
                  );
               }
            }

            if (spatialTarget instanceof VecPathTarget) {
               Vec3 targetPosition = ((VecPathTarget)spatialTarget).getTargetPosition();
               if (level.getFluidState(BlockPos.containing(targetPosition)).is(FluidTags.WATER)
                  && level.noCollision(new AABB(targetPosition.x - 0.3, targetPosition.y, targetPosition.z - 0.3, targetPosition.x + 0.3, targetPosition.y + 0.6, targetPosition.z + 0.3))) {
                  return new PredictiveGoal(targetPosition);
               }
            }

            return new PredictiveGoal(vec);
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }
   
      public PredictiveGoal(Vec3 vec) {
         this(vec, (BlockPos) null, (BlockPos) null, 6, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public PredictiveGoal(Vec3 vec, BlockPos pos) {
         this(vec, pos, (BlockPos) null, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
