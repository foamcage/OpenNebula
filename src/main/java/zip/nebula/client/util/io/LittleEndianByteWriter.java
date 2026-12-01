package zip.nebula.client.util.io;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.LongStream;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.Charsets;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO.PackedData;
import net.minecraft.world.level.chunk.Strategy;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.engine.PathSegment;
import zip.nebula.client.util.rotation.core.Rotation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainerRO;
public final class LittleEndianByteWriter {
   public ByteBuffer byteBuffer;
   public static final int AIR_BLOCK = Block.getId(Blocks.AIR.defaultBlockState());

   public final LittleEndianByteWriter resolveTarget(Rotation rotation) {
      return this.resolveFactor(rotation.getYaw()).resolveFactor(rotation.getPitch());
   }

   private void processCount(int idx) {
      if (this.byteBuffer.remaining() < idx) {
         int index = this.byteBuffer.capacity() * 2;

         while (index - this.byteBuffer.position() < idx) {
            index *= 2;
         }

         ByteBuffer byteBuffer2 = ByteBuffer.allocate(index).order(ByteOrder.LITTLE_ENDIAN);
         this.byteBuffer.flip();
         byteBuffer2.put(this.byteBuffer);
         this.byteBuffer = byteBuffer2;
      }
   }

   public LittleEndianByteWriter() {
      this(0, 1, null);
   }

   public LittleEndianByteWriter(int idx) {
      this.byteBuffer = ByteBuffer.allocate(idx).order(ByteOrder.LITTLE_ENDIAN);
   }

   public LittleEndianByteWriter(int idx, int index, DefaultConstructorMarker defaultMarker) {
      if ((index & 1) != 0) {
         idx = 256;
      }

      this(idx);
   }

   public final LittleEndianByteWriter resolvePosition(Vec3 vec) {
      return this.resolveDistance(vec.x).resolveDistance(vec.y).resolveDistance(vec.z);
   }

   public final LittleEndianByteWriter resolveCount(int idx) {
      return this.resolveCountAlternate(idx);
   }

   public final LittleEndianByteWriter resolveCountPrimary(int idx) {
      this.processCount(1);
      this.byteBuffer.put((byte)idx);
      return this;
   }

   public final LittleEndianByteWriter resolveCollection(Collection collection, Function2 block) {
      this.resolveCountSecondary(collection.size());

      for (Object item : collection) {
         block.invoke(this, item);
      }

      return this;
   }

   public final LittleEndianByteWriter resolveBlockPos(BlockPos pos) {
      return this.resolveCountAlternate(pos.getX()).resolveCountAlternate(pos.getY()).resolveCountAlternate(pos.getZ());
   }

   public final LittleEndianByteWriter resolveCountSecondary(int idx) {
      this.processCount(2);
      this.byteBuffer.putShort((short)idx);
      return this;
   }

   public final LittleEndianByteWriter resolveCountAlternate(int idx) {
      this.processCount(4);
      this.byteBuffer.putInt(idx);
      return this;
   }

   public final byte[] getFlagByte() {
      byte[] byteVals = this.byteBuffer.array();
      int idx = this.byteBuffer.position();
      return Arrays.copyOf(byteVals, idx);
   }

   public final LittleEndianByteWriter resolveEnabled(boolean flag) {
      return this.resolveCountPrimary(flag ? 1 : 0);
   }

   public final LittleEndianByteWriter resolveFactor(float floatVal) {
      this.processCount(4);
      this.byteBuffer.putFloat(floatVal);
      return this;
   }

   public final LittleEndianByteWriter resolveDistance(double doubleVal) {
      this.processCount(8);
      this.byteBuffer.putDouble(doubleVal);
      return this;
   }

   public final LittleEndianByteWriter resolveTargetAlt(SpatialRegion spatialRegion) {
      return switch ((Object) (spatialRegion)) {
         case zip.nebula.client.util.math.SpatialRegion.Box _ -> this.resolveCountPrimary(0).resolveBoundingBox(((SpatialRegion.Box)spatialRegion).getBox());
         case zip.nebula.client.util.math.SpatialRegion.Sphere _ -> this.resolveCountPrimary(1)
         .resolvePosition(((SpatialRegion.Sphere)spatialRegion).getCenter())
         .resolveDistance(((SpatialRegion.Sphere)spatialRegion).getRadius());
         case null, default -> throw new NoWhenBranchMatchedException();
      };
   }

   public final LittleEndianByteWriter resolveBoundingBox(AABB bounds) {
      return this.resolveDistance(bounds.minX)
         .resolveDistance(bounds.minY)
         .resolveDistance(bounds.minZ)
         .resolveDistance(bounds.maxX)
         .resolveDistance(bounds.maxY)
         .resolveDistance(bounds.maxZ);
   }

   public final LittleEndianByteWriter resolveCount(int idx, int offset, int step, PalettedContainer[] palettedContainers, Strategy strategy) {
      this.resolveCountAlternate(idx).resolveCountAlternate(offset).resolveCountAlternate(step).resolveCountSecondary(palettedContainers.length);
      int index = 0;

      for (int i = palettedContainers.length; index < i; index++) {
         PalettedContainer palettedContainer = palettedContainers[index];
         if (palettedContainer == null) {
            this.resolveCountPrimary(0).resolveCountSecondary(AIR_BLOCK);
         } else {
            PackedData packedData = palettedContainer.pack(strategy);
            List list = packedData.paletteEntries();
            Optional optional = packedData.storage();
            if (list.size() > 1 && !optional.isEmpty()) {
               long[] longVals = ((LongStream)optional.get()).toArray();
               this.resolveCountPrimary(1).resolveCountSecondary(list.size());

               for (BlockState blockState : ((Iterable<BlockState>)(list))) {
                  this.resolveCountSecondary(Block.getId(blockState));
               }

               int index2 = strategy.getConfigurationForPaletteSize(list.size()).bitsInStorage();
               this.resolveCountPrimary(index2).resolveCount(longVals.length).resolveLong(longVals);
            } else {
               LittleEndianByteWriter littleEndianByteWriter = this.resolveCountPrimary(0);
               BlockState blockState2 = (BlockState)CollectionsKt.firstOrNull(list);
               int index3;
               if (blockState2 != null) {
                  BlockState blockState3 = blockState2;
                  LittleEndianByteWriter littleEndianByteWriter2 = littleEndianByteWriter;
                  Integer id = Block.getId(blockState3);
                  littleEndianByteWriter = littleEndianByteWriter2;
                  index3 = id.intValue();
               } else {
                  index3 = AIR_BLOCK;
               }

               littleEndianByteWriter.resolveCountSecondary(index3);
            }
         }
      }

      return this;
   }

   public final LittleEndianByteWriter resolveLong(long[] longVals) {
      this.processCount(longVals.length * 8);
      int idx = 0;

      for (int i = longVals.length; idx < i; idx++) {
         long val = longVals[idx];
         this.byteBuffer.putLong(val);
      }

      return this;
   }

   public final LittleEndianByteWriter resolveText(String str) {
      byte[] bytes = str.getBytes(Charsets.UTF_8);
      this.resolveCountSecondary(bytes.length);
      this.processCount(bytes.length);
      this.byteBuffer.put(bytes);
      return this;
   }

}
