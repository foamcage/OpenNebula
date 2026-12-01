package zip.nebula.client.feature.fishing.mechanics;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
public final class BobberTrajectorySimulator {
   public static final BobberTrajectorySimulator.Companion COMPANION = new BobberTrajectorySimulator.Companion(null);
   public final Level world;
   public Entity entity;
   public double threshold;
   public double activeThreshold;
   public double currentThreshold;
   public double primaryThreshold;
   public double secondaryThreshold;
   public double cachedThreshold;
   public double nextThreshold;
   public double pendingThreshold;
   public double targetThreshold;
   public AABB regionBounds;
   public boolean active;
   public float latestThreshold;
   public boolean currentActive;
   public boolean primaryActive;
   public boolean secondaryActive;
   public float previousThreshold;
   public float initialThreshold;
   public float defaultThreshold;
   public float fallbackThreshold;
   public boolean cachedActive;
   public int counter;
   public int activeCounter;
   public Entity activeEntity;
   public float effectiveThreshold;
   public float resolvedThreshold;
   public double trackedThreshold;
   public double updatedThreshold;
   public double filteredThreshold;

   public BobberTrajectorySimulator(Level world2, Entity entity2, float floatVal, float floatVal2, Vec3 vec) {
      this.world = world2;
      this.entity = entity2;
      this.regionBounds = new AABB(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
      this.effectiveThreshold = 0.25F;
      this.resolvedThreshold = 0.25F;
      this.handleTrajectorySimulator(vec.x, vec.y, vec.z, floatVal, floatVal2);
      this.threshold = this.threshold - Math.cos((double)this.previousThreshold / 180.0 * Math.PI) * 0.16;
      this.currentThreshold -= 0.1F;
      this.secondaryThreshold = this.secondaryThreshold - Math.sin((double)this.previousThreshold / 180.0 * Math.PI) * 0.16;
      this.handleTrajectorySimulatorNow(this.threshold, this.currentThreshold, this.secondaryThreshold);
      float amount = 0.4F;
      this.nextThreshold = -Math.sin((double)this.previousThreshold / 180.0 * Math.PI) * Math.cos((double)this.defaultThreshold / 180.0 * Math.PI) * (double)amount;
      this.targetThreshold = Math.cos((double)this.previousThreshold / 180.0 * Math.PI) * Math.cos((double)this.defaultThreshold / 180.0 * Math.PI) * (double)amount;
      this.pendingThreshold = -Math.sin((double)this.defaultThreshold / 180.0 * Math.PI) * (double)amount;
      this.handleTrajectorySimulator(this.nextThreshold, this.pendingThreshold, this.targetThreshold);
   }

   public BobberTrajectorySimulator(Level level, Entity entity2, float floatVal, float floatVal2, Vec3 vec, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 16) != 0) {
         vec = entity2.getEyePosition();
      }

      this(level, entity2, floatVal, floatVal2, vec);
   }

   public final double getThreshold() {
      return this.threshold;
   }

   public final double getCurrentThreshold() {
      return this.currentThreshold;
   }

   public final double getSecondaryThreshold() {
      return this.secondaryThreshold;
   }

   public final double getNextThreshold() {
      return this.nextThreshold;
   }

   public final double getPendingThreshold() {
      return this.pendingThreshold;
   }

   public final double getTargetThreshold() {
      return this.targetThreshold;
   }

   public final AABB getRegionBounds() {
      return this.regionBounds;
   }

   public final boolean isCurrentActive() {
      return this.currentActive;
   }

   public final boolean isCachedActive() {
      return this.cachedActive;
   }

   public final Entity getActiveEntity() {
      return this.activeEntity;
   }

   private void handleTrajectorySimulator(double doubleVal, double doubleVal2, double doubleVal3) {
      double value = Math.sqrt(doubleVal * doubleVal + doubleVal2 * doubleVal2 + doubleVal3 * doubleVal3);
      double value2 = doubleVal / value;
      double value3 = doubleVal2 / value;
      double value4 = doubleVal3 / value;
      value2 += 0.00375F;
      value3 += 0.00375F;
      value4 += 0.00375F;
      value2 *= 1.5;
      value3 *= 1.5;
      value4 *= 1.5;
      this.nextThreshold = value2;
      this.pendingThreshold = value3;
      this.targetThreshold = value4;
      double value5 = Math.sqrt(value2 * value2 + value4 * value4);
      this.previousThreshold = (float)(Mth.atan2(value2, value4) * 180.0 / Math.PI);
      this.initialThreshold = this.previousThreshold;
      this.defaultThreshold = (float)(Mth.atan2(value3, value5) * 180.0 / Math.PI);
      this.fallbackThreshold = this.defaultThreshold;
   }

   private void handleTrajectorySimulator(double threshold2, double currentThreshold2, double secondaryThreshold2, float previousThreshold2, float defaultThreshold2) {
      this.threshold = threshold2;
      this.activeThreshold = this.threshold;
      this.trackedThreshold = this.activeThreshold;
      this.currentThreshold = currentThreshold2;
      this.primaryThreshold = this.currentThreshold;
      this.updatedThreshold = this.primaryThreshold;
      this.secondaryThreshold = secondaryThreshold2;
      this.cachedThreshold = this.secondaryThreshold;
      this.filteredThreshold = this.cachedThreshold;
      this.previousThreshold = previousThreshold2;
      this.defaultThreshold = defaultThreshold2;
      this.handleTrajectorySimulatorNow(this.threshold, this.currentThreshold, this.secondaryThreshold);
   }

   private void handleTrajectorySimulatorNow(double threshold2, double currentThreshold2, double secondaryThreshold2) {
      this.threshold = threshold2;
      this.currentThreshold = currentThreshold2;
      this.secondaryThreshold = secondaryThreshold2;
      float amount = this.effectiveThreshold / 2.0F;
      this.regionBounds = new AABB(threshold2 - (double)amount, currentThreshold2, secondaryThreshold2 - (double)amount, threshold2 + (double)amount, currentThreshold2 + (double)this.resolvedThreshold, secondaryThreshold2 + (double)amount);
   }

   private void updateTrajectorySimulator() {
      this.threshold = (this.regionBounds.minX + this.regionBounds.maxX) / 2.0;
      this.currentThreshold = this.regionBounds.minY;
      this.secondaryThreshold = (this.regionBounds.minZ + this.regionBounds.maxZ) / 2.0;
   }

   private void updateTrajectorySimulatorNow() {
      this.activeThreshold = this.threshold;
      this.primaryThreshold = this.currentThreshold;
      this.cachedThreshold = this.secondaryThreshold;
      this.fallbackThreshold = this.defaultThreshold;
      this.initialThreshold = this.previousThreshold;
   }

   public final void updateTrajectorySimulatorSafe() {
      this.updateTrajectorySimulatorNow();
      if (this.counter > 0) {
         this.counter += -1;
      }

      if (this.cachedActive) {
         this.cachedActive = false;
         this.nextThreshold *= 0.1;
         this.pendingThreshold *= 0.1;
         this.targetThreshold *= 0.1;
         this.activeCounter = 0;
      } else {
         this.activeCounter++;
      }

      Vec3 vec = new Vec3(this.threshold, this.currentThreshold, this.secondaryThreshold);
      Vec3 vec2 = new Vec3(this.threshold + this.nextThreshold, this.currentThreshold + this.pendingThreshold, this.secondaryThreshold + this.targetThreshold);
      BlockHitResult blockHitResult = this.world.clip(new BobberTrajectorySimulator.BobberClipContext(vec, vec2, Block.COLLIDER, Fluid.NONE, this.entity));
      vec = new Vec3(this.threshold, this.currentThreshold, this.secondaryThreshold);
      vec2 = blockHitResult.getType() != HitResult.Type.MISS
         ? blockHitResult.getLocation()
         : new Vec3(this.threshold + this.nextThreshold, this.currentThreshold + this.pendingThreshold, this.secondaryThreshold + this.targetThreshold);
      Entity entity2 = null;
      AABB bounds = this.regionBounds.expandTowards(this.nextThreshold, this.pendingThreshold, this.targetThreshold).inflate(1.0);
      List entities = this.world.getEntities(null, bounds);
      double value = 0.0;

      for (Entity entity3 : ((Iterable<Entity>)(entities))) {
         if (entity3.canBeCollidedWith(entity3) && (entity3 != this.entity || this.activeCounter >= 5)) {
            AABB bounds2 = entity3.getBoundingBox().inflate(0.3);
            Optional optional = bounds2.clip(vec, vec2);
            if (optional.isPresent()) {
               double distSq = vec.distanceToSqr((Vec3)optional.get());
               if (distSq < value || value == 0.0) {
                  entity2 = entity3;
                  value = distSq;
               }
            }
         }
      }

      if (entity2 != null) {
         if (entity2 != this.entity) {
            this.activeEntity = entity2;
         }
      } else if (blockHitResult.getType() != HitResult.Type.MISS) {
         this.cachedActive = true;
      }

      if (!this.cachedActive) {
         this.handleTrajectorySimulatorSafe(this.nextThreshold, this.pendingThreshold, this.targetThreshold);
         double value2 = Math.sqrt(this.nextThreshold * this.nextThreshold + this.targetThreshold * this.targetThreshold);
         this.previousThreshold = (float)(Mth.atan2(this.nextThreshold, this.targetThreshold) * 180.0 / Math.PI);
         this.defaultThreshold = (float)(Mth.atan2(this.pendingThreshold, value2) * 180.0 / Math.PI);

         while (this.defaultThreshold - this.fallbackThreshold < -180.0F) {
            this.fallbackThreshold -= 360.0F;
         }

         while (this.defaultThreshold - this.fallbackThreshold >= 180.0F) {
            this.fallbackThreshold += 360.0F;
         }

         while (this.previousThreshold - this.initialThreshold < -180.0F) {
            this.initialThreshold -= 360.0F;
         }

         while (this.previousThreshold - this.initialThreshold >= 180.0F) {
            this.initialThreshold += 360.0F;
         }

         this.defaultThreshold = this.fallbackThreshold + (this.defaultThreshold - this.fallbackThreshold) * 0.2F;
         this.previousThreshold = this.initialThreshold + (this.previousThreshold - this.initialThreshold) * 0.2F;
         float amount = 0.92F;
         if (this.active || this.primaryActive) {
            amount = 0.5F;
         }

         byte sizeDp = 5;
         double value3 = 0.0;

         for (int i = 0; i < sizeDp; i++) {
            AABB regionBounds2 = this.regionBounds;
            double value4 = regionBounds2.maxY - regionBounds2.minY;
            double value5 = regionBounds2.minY + value4 * (double)i / (double)sizeDp;
            double value6 = regionBounds2.minY + value4 * (double)(i + 1) / (double)sizeDp;
            AABB bounds3 = new AABB(regionBounds2.minX, value5, regionBounds2.minZ, regionBounds2.maxX, value6, regionBounds2.maxZ);
            if (this.canBounds(bounds3)) {
               value3 += 1.0 / (double)sizeDp;
            }
         }

         double value7 = value3 * 2.0 - 1.0;
         this.pendingThreshold += 0.04F * value7;
         if (value3 > 0.0) {
            amount = (float)((double)amount * 0.9);
            this.pendingThreshold *= 0.8;
         }

         this.nextThreshold *= (double)amount;
         this.pendingThreshold *= (double)amount;
         this.targetThreshold *= (double)amount;
         this.handleTrajectorySimulatorNow(this.threshold, this.currentThreshold, this.secondaryThreshold);
      }
   }

   private boolean canBounds(AABB bounds) {
      int idx = Mth.floor(bounds.minX);
      int index = Mth.ceil(bounds.maxX);
      int index2 = Mth.floor(bounds.minY);
      int index3 = Mth.ceil(bounds.maxY);
      int index4 = Mth.floor(bounds.minZ);
      int index5 = Mth.ceil(bounds.maxZ);
      MutableBlockPos mutableBlockPos = new MutableBlockPos();

      for (int i = idx; i < index; i++) {
         for (int j = index2; j < index3; j++) {
            for (int k = index4; k < index5; k++) {
               mutableBlockPos.set(i, j, k);
               if (!this.world.getFluidState(mutableBlockPos).isEmpty()) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private void handleTrajectorySimulatorSafe(double doubleVal, double doubleVal2, double doubleVal3) {
      Vec3 vec = new Vec3(doubleVal, doubleVal2, doubleVal3);
      Vec3 vec2 = Entity.collideBoundingBox(CollisionContext.empty(), vec, this.regionBounds, this.world, this.collectItems(this.regionBounds.expandTowards(vec)));
      double x = vec2.x;
      double y = vec2.y;
      double z = vec2.z;
      if (vec2.lengthSqr() > 1.0E-7) {
         this.regionBounds = this.regionBounds.move(x, y, z);
      }

      this.updateTrajectorySimulator();
      this.primaryActive = doubleVal != x || doubleVal3 != z;
      this.secondaryActive = doubleVal2 != y;
      this.active = this.secondaryActive && doubleVal2 < 0.0;
      this.currentActive = this.primaryActive || this.secondaryActive;
      if (doubleVal != x) {
         this.nextThreshold = 0.0;
      }

      if (doubleVal3 != z) {
         this.targetThreshold = 0.0;
      }

      if (doubleVal2 != y) {
         this.pendingThreshold = 0.0;
      }

      if (this.active) {
         if (this.latestThreshold > 0.0F) {
            this.latestThreshold = 0.0F;
         }
      } else if (y < 0.0) {
         this.latestThreshold = (float)((double)this.latestThreshold - y);
      }
   }

   private List collectItems(AABB bounds) {
      List list = new ArrayList();
      MutableBlockPos mutableBlockPos = new MutableBlockPos();
      int idx = Mth.floor(bounds.minX);

      for (int i = Mth.ceil(bounds.maxX); idx < i; idx++) {
         int index = Mth.floor(bounds.minY);

         for (int j = Mth.ceil(bounds.maxY); index < j; index++) {
            int index2 = Mth.floor(bounds.minZ);

            for (int k = Mth.ceil(bounds.maxZ); index2 < k; index2++) {
               mutableBlockPos.set(idx, index, index2);
               VoxelShape voxelShape = BobberTrajectorySimulator.Companion.resolveVoxelShape(COMPANION, this.world.getBlockState(mutableBlockPos), this.world, mutableBlockPos);
               if (!voxelShape.isEmpty()) {
                  list.add(voxelShape.move((double)idx, (double)index, (double)index2));
               }
            }
         }
      }

      return list;
   }

   public static final class BobberClipContext extends ClipContext {
      public BobberClipContext(Vec3 vec, Vec3 vec2, Block block2, Fluid fluid2, Entity entity2) {
         super(vec, vec2, block2, fluid2, entity2);
      }

      @Override
      public VoxelShape getBlockShape(BlockState blockState, BlockGetter blockGetter, BlockPos pos) {
         VoxelShape voxelShape = BobberTrajectorySimulator.Companion.resolveVoxelShape(BobberTrajectorySimulator.COMPANION, blockState, blockGetter, pos);
         return voxelShape.isEmpty() ? super.getBlockShape(blockState, blockGetter, pos) : voxelShape;
      }
   }

   public static final class Companion {
      public Companion() {
      }

      private VoxelShape resolveVoxelShape(BlockState blockState, BlockGetter blockGetter, BlockPos pos) {
         net.minecraft.world.level.block.Block block = blockState.getBlock();
         if (!Objects.equals(block, Blocks.SHORT_GRASS)
            && !Objects.equals(block, Blocks.TALL_GRASS)
            && !Objects.equals(block, Blocks.SUGAR_CANE)
            && !Objects.equals(block, Blocks.FROGSPAWN)
            && !Objects.equals(block, Blocks.CAVE_VINES)) {
            BlockPos pos2 = pos.below();
            BlockState blockState2 = blockGetter.getBlockState(pos2);
            net.minecraft.world.level.block.Block block2 = blockState2.getBlock();
            return (
                     Objects.equals(block2, Blocks.TALL_GRASS)
                        || Objects.equals(block2, Blocks.SUGAR_CANE)
                        || Objects.equals(block2, Blocks.FROGSPAWN)
                        || Objects.equals(block2, Blocks.CAVE_VINES)
                  )
                  && !Objects.equals(blockGetter.getBlockState(pos.below(2)).getBlock(), block2)
               ? blockState2.getShape(blockGetter, pos2, CollisionContext.empty())
               : Shapes.empty();
         } else {
            return blockState.getShape(blockGetter, pos, CollisionContext.empty());
         }
      }

      public static final VoxelShape resolveVoxelShape(
         BobberTrajectorySimulator.Companion companion, BlockState blockState, BlockGetter blockGetter, BlockPos pos
      ) {
         return companion.resolveVoxelShape(blockState, blockGetter, pos);
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public BobberTrajectorySimulator(Level level, Entity entity2, float floatVal, float floatVal2) {
      this(level, entity2, floatVal, floatVal2, (Vec3) null, 16, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
