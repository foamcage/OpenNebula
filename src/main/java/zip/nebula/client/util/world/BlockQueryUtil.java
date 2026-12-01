package zip.nebula.client.util.world;

import java.util.Set;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequenceScope;
import kotlin.sequences.SequencesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class BlockQueryUtil {
   @FunctionalInterface
   public interface BlockConsumer {
      void accept(int x, int y, int z, BlockState state);
   }

   @FunctionalInterface
   public interface BlockEntryConsumer {
      void accept(MutableBlockEntry entry);
   }

   @FunctionalInterface
   public interface BlockEntryPredicate {
      boolean test(MutableBlockEntry entry);
   }

   public static void forEachBlockInBox(
      CachedBlockAccessor accessor,
      int minX, int minY, int minZ,
      int maxX, int maxY, int maxZ,
      BlockConsumer consumer
   ) {
      if (minX > maxX || minY > maxY || minZ > maxZ) {
         return;
      }
      int minSecX = minX >> 4;
      int maxSecX = maxX >> 4;
      int minSecY = minY >> 4;
      int maxSecY = maxY >> 4;
      int minSecZ = minZ >> 4;
      int maxSecZ = maxZ >> 4;
      for (int secY = minSecY; secY <= maxSecY; secY++) {
         int yStart = Math.max(minY, secY << 4);
         int yEnd = Math.min(maxY, (secY << 4) + 15);
         for (int secX = minSecX; secX <= maxSecX; secX++) {
            int xStart = Math.max(minX, secX << 4);
            int xEnd = Math.min(maxX, (secX << 4) + 15);
            for (int secZ = minSecZ; secZ <= maxSecZ; secZ++) {
               int zStart = Math.max(minZ, secZ << 4);
               int zEnd = Math.min(maxZ, (secZ << 4) + 15);
               for (int y = yStart; y <= yEnd; y++) {
                  for (int x = xStart; x <= xEnd; x++) {
                     for (int z = zStart; z <= zEnd; z++) {
                        consumer.accept(x, y, z, accessor.getBlockState(x, y, z));
                     }
                  }
               }
            }
         }
      }
   }

   public static void forEachBlockInBox(
      CachedBlockAccessor accessor,
      int minX, int minY, int minZ,
      int maxX, int maxY, int maxZ,
      BlockEntryConsumer consumer
   ) {
      if (minX > maxX || minY > maxY || minZ > maxZ) {
         return;
      }
      MutableBlockEntry entry = new MutableBlockEntry();
      int minSecX = minX >> 4;
      int maxSecX = maxX >> 4;
      int minSecY = minY >> 4;
      int maxSecY = maxY >> 4;
      int minSecZ = minZ >> 4;
      int maxSecZ = maxZ >> 4;
      for (int secY = minSecY; secY <= maxSecY; secY++) {
         int yStart = Math.max(minY, secY << 4);
         int yEnd = Math.min(maxY, (secY << 4) + 15);
         for (int secX = minSecX; secX <= maxSecX; secX++) {
            int xStart = Math.max(minX, secX << 4);
            int xEnd = Math.min(maxX, (secX << 4) + 15);
            for (int secZ = minSecZ; secZ <= maxSecZ; secZ++) {
               int zStart = Math.max(minZ, secZ << 4);
               int zEnd = Math.min(maxZ, (secZ << 4) + 15);
               for (int y = yStart; y <= yEnd; y++) {
                  for (int x = xStart; x <= xEnd; x++) {
                     for (int z = zStart; z <= zEnd; z++) {
                        entry.set(x, y, z, accessor.getBlockState(x, y, z));
                        consumer.accept(entry);
                     }
                  }
               }
            }
         }
      }
   }

   public static boolean forEachBlockInBoxWhile(
      CachedBlockAccessor accessor,
      int minX, int minY, int minZ,
      int maxX, int maxY, int maxZ,
      BlockEntryPredicate visitor
   ) {
      if (minX > maxX || minY > maxY || minZ > maxZ) {
         return true;
      }
      MutableBlockEntry entry = new MutableBlockEntry();
      int minSecX = minX >> 4;
      int maxSecX = maxX >> 4;
      int minSecY = minY >> 4;
      int maxSecY = maxY >> 4;
      int minSecZ = minZ >> 4;
      int maxSecZ = maxZ >> 4;
      for (int secY = minSecY; secY <= maxSecY; secY++) {
         int yStart = Math.max(minY, secY << 4);
         int yEnd = Math.min(maxY, (secY << 4) + 15);
         for (int secX = minSecX; secX <= maxSecX; secX++) {
            int xStart = Math.max(minX, secX << 4);
            int xEnd = Math.min(maxX, (secX << 4) + 15);
            for (int secZ = minSecZ; secZ <= maxSecZ; secZ++) {
               int zStart = Math.max(minZ, secZ << 4);
               int zEnd = Math.min(maxZ, (secZ << 4) + 15);
               for (int y = yStart; y <= yEnd; y++) {
                  for (int x = xStart; x <= xEnd; x++) {
                     for (int z = zStart; z <= zEnd; z++) {
                        entry.set(x, y, z, accessor.getBlockState(x, y, z));
                        if (!visitor.test(entry)) {
                           return false;
                        }
                     }
                  }
               }
            }
         }
      }
      return true;
   }

   public static final boolean matchesBlockSet(Set set, BlockPos pos, BlockState blockState) {
      return set.contains(blockState.getBlock());
   }

   public static final Sequence spherePositions(Vec3 vec, double doubleVal) {
      return SequencesKt.sequence(new BlockQueryUtil.SpherePositionsSequence(doubleVal, vec, null));
   }

   public static final boolean evaluateAndPredicate(
      Function2 block, Function2 block2, BlockPos pos, BlockState blockState
   ) {
      return (Boolean)block.invoke(pos, blockState) && (Boolean)block2.invoke(pos, blockState);
   }

   public static final Function2 andPredicate(Function2 block, Function2 block2) {
      return ((kotlin.jvm.functions.Function2) (pos, blockState) -> BlockQueryUtil.evaluateAndPredicate(block, block2, (BlockPos) pos, (BlockState) blockState));
   }

   public static final Function2 isAnyBlock(Block... blocks) {
      return isBlockInSet(ArraysKt.toSet(blocks));
   }

   public static final Sequence boxPositions(BlockPos pos, BlockPos pos2) {
      return SequencesKt.sequence(new BlockQueryUtil.BoxPositionsSequence(pos, pos2, null));
   }

   public static final Function2 isBlockInSet(Set set) {
      return ((kotlin.jvm.functions.Function2) (pos, blockState) -> BlockQueryUtil.matchesBlockSet(set, (BlockPos) pos, (BlockState) blockState));
   }

   public static final class SpherePositionsSequence extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {
      public int intRadius;
      public int centerX;
      public int centerY;
      public int centerZ;
      public int currentX;
      public int maxX;
      public int currentY;
      public int maxY;
      public int currentZ;
      public int maxZ;
      public double radiusSquared;
      public double deltaX;
      public double deltaY;
      public double deltaZ;
      public int coroutineLabel;
      public Object receiver;
      public final double radius;
      public final Vec3 center;

      public SpherePositionsSequence(double radius2, Vec3 center2, Continuation continuation) {
         super(2, continuation);
         this.radius = radius2;
         this.center = center2;
      }

      @Override
      public final Object invokeSuspend(Object param1) {
         SequenceScope scope = (SequenceScope)this.receiver;
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         int r;
         int cx;
         int cy;
         int cz;
         double rSq;
         int x;
         int xMax;
         int y;
         int yMax;
         int z;
         int zMax;
         boolean resuming;

         switch (this.coroutineLabel) {
            case 0:
               ResultKt.throwOnFailure(param1);
               r = (int)this.radius + 1;
               cx = (int)this.center.x;
               cy = (int)this.center.y;
               cz = (int)this.center.z;
               rSq = this.radius * this.radius;
               x = cx - r;
               xMax = cx + r;
               y = cy - r;
               yMax = cy + r;
               z = cz - r;
               zMax = cz + r;
               resuming = false;
               break;
            case 1:
               zMax = this.maxZ;
               z = this.currentZ;
               yMax = this.maxY;
               y = this.currentY;
               xMax = this.maxX;
               x = this.currentX;
               rSq = this.radiusSquared;
               cz = this.centerZ;
               cy = this.centerY;
               cx = this.centerX;
               r = this.intRadius;
               ResultKt.throwOnFailure(param1);
               resuming = true;
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         for (; x <= xMax; x++) {
            if (!resuming) {
               y = cy - r;
               yMax = cy + r;
            }
            for (; y <= yMax; y++) {
               if (!resuming) {
                  z = cz - r;
                  zMax = cz + r;
               }
               for (; z <= zMax; z++) {
                  if (resuming) {
                     resuming = false;
                     continue;
                  }
                  double dx = (double)x + 0.5 - this.center.x;
                  double dy = (double)y + 0.5 - this.center.y;
                  double dz = (double)z + 0.5 - this.center.z;
                  if (dx * dx + dy * dy + dz * dz <= rSq) {
                     this.receiver = scope;
                     this.intRadius = r;
                     this.centerX = cx;
                     this.centerY = cy;
                     this.centerZ = cz;
                     this.radiusSquared = rSq;
                     this.currentX = x;
                     this.maxX = xMax;
                     this.currentY = y;
                     this.maxY = yMax;
                     this.currentZ = z;
                     this.maxZ = zMax;
                     this.deltaX = dx;
                     this.deltaY = dy;
                     this.deltaZ = dz;
                     this.coroutineLabel = 1;
                     if (scope.yield(new BlockPos(x, y, z), this) == coroutineSuspended) {
                        return coroutineSuspended;
                     }
                  }
               }
            }
         }

         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         BlockQueryUtil.SpherePositionsSequence spherePositionsSequence = new BlockQueryUtil.SpherePositionsSequence(this.radius, this.center, continuation);
         spherePositionsSequence.receiver = obj;
         return spherePositionsSequence;
      }

      public final Object invokeSequence(SequenceScope sequenceScope, Continuation continuation) {
         return ((BlockQueryUtil.SpherePositionsSequence)this.create(sequenceScope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeSequence((SequenceScope)obj, (Continuation)obj2);
      }
   }

   public static final class BoxPositionsSequence extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {
      public int currentX;
      public int maxX;
      public int currentY;
      public int maxY;
      public int currentZ;
      public int maxZ;
      public int coroutineLabel;
      public Object receiver;
      public final BlockPos fromPos;
      public final BlockPos toPos;

      @Override
      public final Object invokeSuspend(Object param1) {
         SequenceScope scope = (SequenceScope)this.receiver;
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         int x;
         int xMax;
         int y;
         int yMax;
         int z;
         int zMax;
         boolean resuming;

         switch (this.coroutineLabel) {
            case 0:
               ResultKt.throwOnFailure(param1);
               x = Math.min(this.fromPos.getX(), this.toPos.getX());
               xMax = Math.max(this.fromPos.getX(), this.toPos.getX());
               y = 0;
               yMax = -1;
               z = 0;
               zMax = -1;
               resuming = false;
               break;
            case 1:
               zMax = this.maxZ;
               z = this.currentZ;
               yMax = this.maxY;
               y = this.currentY;
               xMax = this.maxX;
               x = this.currentX;
               ResultKt.throwOnFailure(param1);
               resuming = true;
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         for (; x <= xMax; x++) {
            if (!resuming) {
               y = Math.min(this.fromPos.getY(), this.toPos.getY());
               yMax = Math.max(this.fromPos.getY(), this.toPos.getY());
            }
            for (; y <= yMax; y++) {
               if (!resuming) {
                  z = Math.min(this.fromPos.getZ(), this.toPos.getZ());
                  zMax = Math.max(this.fromPos.getZ(), this.toPos.getZ());
               }
               for (; z <= zMax; z++) {
                  if (resuming) {
                     resuming = false;
                     continue;
                  }
                  this.receiver = scope;
                  this.currentX = x;
                  this.maxX = xMax;
                  this.currentY = y;
                  this.maxY = yMax;
                  this.currentZ = z;
                  this.maxZ = zMax;
                  this.coroutineLabel = 1;
                  if (scope.yield(new BlockPos(x, y, z), this) == coroutineSuspended) {
                     return coroutineSuspended;
                  }
               }
            }
         }

         return Unit.INSTANCE;
      }

      public final Object invokeSequence(SequenceScope sequenceScope, Continuation continuation) {
         return ((BlockQueryUtil.BoxPositionsSequence)this.create(sequenceScope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeSequence((SequenceScope)obj, (Continuation)obj2);
      }

      public BoxPositionsSequence(BlockPos fromPos2, BlockPos toPos2, Continuation continuation) {
         super(2, continuation);
         this.fromPos = fromPos2;
         this.toPos = toPos2;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         BlockQueryUtil.BoxPositionsSequence boxPositionsSequence = new BlockQueryUtil.BoxPositionsSequence(this.fromPos, this.toPos, continuation);
         boxPositionsSequence.receiver = obj;
         return boxPositionsSequence;
      }
   }
}
