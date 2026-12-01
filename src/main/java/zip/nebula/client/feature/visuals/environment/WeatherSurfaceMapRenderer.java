package zip.nebula.client.feature.visuals.environment;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.FrustumIntersection;
import org.lwjgl.system.MemoryUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.render.WorldRender3D;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
public final class WeatherSurfaceMapRenderer {
   public static final WeatherSurfaceMapRenderer INSTANCE = new WeatherSurfaceMapRenderer();
   public static final float[] ratioArray;
   public static final float[] ratioArrayPrimary;
   public static final double[][] distanceArray;
   public static final IdentityHashMap identityHashMap;
   public static final LinkedHashSet orderedSet;
   public static final LinkedHashSet orderedSetPrimary;
   public static final MutableBlockPos mutableBlockPos;
   public static final float[] ratioArraySecondary;
   public static final WeatherSurfaceMapRenderer.CountArrayHolder countArrayHolder;
   public static final WeatherSurfaceMapRenderer.CountArrayHolder countArrayHolderPrimary;
   public static GpuTexture gpuTexture;
   public static ByteBuffer pixelBuffer;
   public static ClientLevel clientLevel;
   public static int count;
   public static int countPrimary;
   public static int countSecondary;
   public static int countFallback;
   public static int countExtra;
   public static int countAux;
   public static int countNext;
   public static long timestamp;
   public static boolean[] enabledArray;
   public static int tickCounter;
   public static int countAlt;
   public static int countActive;
   public static int countCached;
   public static int countPending;
   public static GpuTextureView textureView;

   private void applyCount(int idx, int index) {
      KotlinReflectBridge.ArraysKt_fill$default_7(ratioArrayPrimary, -100000.0F, 0, 0, 6, null);
      ratioArrayPrimary[1] = 0.0F;
      ratioArrayPrimary[11] = 0.0F;
      this.applyCountPrimary(idx, index);
   }

   private void applyCountPrimary(int idx, int offset) {
      int index = this.transformCount(idx, offset);
      if (!Arrays.equals(ratioArray, index, index + 12, ratioArrayPrimary, 0, 12)) {
         System.arraycopy(ratioArrayPrimary, 0, ratioArray, index, 12);
         int index2 = tickCounter++;
         this.applyCountAux(idx, offset);
      }
   }

   public final void applyDistance(double doubleVal, double doubleVal2, double doubleVal3, int idx, FrustumIntersection frustumIntersection, WeatherUniformBuffer weatherUniformBuffer, WeatherUniformBuffer weatherUniformBuffer2) {
      if (count != Integer.MIN_VALUE) {
         int index = (int)Math.floor(doubleVal);
         int index2 = (int)Math.floor(doubleVal3);
         if (countAlt != tickCounter || countActive != index || countCached != index2 || countPending != idx) {
            this.applyCount(index, index2, idx);
            countAlt = tickCounter;
            countActive = index;
            countCached = index2;
            countPending = idx;
         }

         float amount = -((float)(doubleVal - (double)index)) - 0.1F;
         float amount2 = -((float)(doubleVal3 - (double)index2)) - 0.1F;
         float amount3 = 1.2F;
         float amount4 = (float)doubleVal2;
         int index3 = 0;

         for (int i = countArrayHolder.getTickCounter(); index3 < i; index3++) {
            float amount5 = (float)countArrayHolder.getCountArray()[index3] + amount;
            float amount6 = (float)countArrayHolder.getCountArrayPrimary()[index3] + amount2;
            float amount7 = countArrayHolder.getRatioArray()[index3] - amount4;
            if (frustumIntersection.testAab(amount5, amount7 - 0.1F, amount6, amount5 + amount3, amount7 + 0.8F, amount6 + amount3)) {
               weatherUniformBuffer.applyRatio(
                  (float)(countArrayHolder.getCountArray()[index3] + countArrayHolder.getCountArraySecondary()[index3] * 1024), (float)countArrayHolder.getCountArrayPrimary()[index3]
               );
            }
         }

         index3 = 0;

         for (int j = countArrayHolderPrimary.getTickCounter(); index3 < j; index3++) {
            float amount8 = (float)countArrayHolderPrimary.getCountArray()[index3] + amount;
            float amount9 = (float)countArrayHolderPrimary.getCountArrayPrimary()[index3] + amount2;
            float amount10 = countArrayHolderPrimary.getRatioArray()[index3] - amount4;
            if (frustumIntersection.testAab(amount8, amount10 - 2.0F, amount9, amount8 + amount3, amount10 + 0.8F, amount9 + amount3)) {
               weatherUniformBuffer2.applyRatio((float)countArrayHolderPrimary.getCountArray()[index3], (float)countArrayHolderPrimary.getCountArrayPrimary()[index3]);
            }
         }
      }
   }

   private int resolveCountForLevelChunk(LevelChunk levelChunk, ClientLevel level, int idx, int offset, int step) {
      int index = Math.max(level.getMinY(), offset - 24);

      int index2;
      for (index2 = offset; index2 >= index; index2--) {
         BlockState blockState = levelChunk.getBlockState(mutableBlockPos.set(idx, index2, step));
         if (!blockState.getFluidState().isEmpty()) {
            return Integer.MIN_VALUE;
         }

         if (blockState.blocksMotion() && !this.computeRatioHolder(blockState, level).isEnabledPrimary()) {
            break;
         }
      }

      if (index2 >= index && index2 != offset) {
         WeatherSurfaceMapRenderer.RatioHolder ratioHolder = this.computeRatioHolder(levelChunk.getBlockState(mutableBlockPos.set(idx, index2, step)), level);
         ratioArraySecondary[0] = (float)index2 + (ratioHolder.isEnabled() ? ratioHolder.getRatioPrimary() : ratioHolder.getRatio());
         ratioArraySecondary[2] = (float)this.resolveCountForClientLevel(level, idx, index2 + 1, step);
         ratioArraySecondary[3] = ratioHolder.isEnabled() ? 0.0F : 1.0F;
         int index3 = this.resolveCountForLevelChunkPrimary(levelChunk, level, idx, index2 - 1, step);
         ratioArraySecondary[1] = (float)index3;
         return index3;
      } else {
         return Integer.MIN_VALUE;
      }
   }

   private int resolveCountForLevelChunkPrimary(LevelChunk levelChunk, ClientLevel level, int idx, int offset, int step) {
      int index = Math.max(level.getMinY(), offset - 16);
      int index2 = offset;

      while (index2 >= index && this.canHandleLevelChunk(levelChunk, level, idx, index2, step)) {
         index2--;
      }

      return index2 + 1;
   }

   private boolean canHandleCount(int idx, int offset, int step, int cursor) {

      for (int i = -1; i < 2; i++) {
         int index = (offset + i + step + 1) * cursor + idx + step + 1;
         if (enabledArray[index - 1] || enabledArray[index] || enabledArray[index + 1]) {
            return true;
         }
      }

      return false;
   }

   public final GpuTextureView getTextureView() {
      return textureView;
   }

   private boolean canHandleCount(int idx, int offset) {
      if (count != Integer.MIN_VALUE) {
         int index = idx - count;
         if ((0 <= index) && (index < 16)) {
            index = offset - countPrimary;
            if ((0 <= index) && (index < 16)) {
               return true;
            }
         }
      }

      return false;
   }

   public static final boolean matchesElapsedMs(Long longVal) {
      return !INSTANCE.canHandleCount((int)(longVal >> 32), (int)longVal.longValue());
   }

   private void applyCountSecondary(int idx, int offset) {
      int index = idx - 8;
      int index2 = offset - 8;
      if (index != count || index2 != countPrimary) {
         int index3 = count;
         int index4 = countPrimary;
         count = index;
         countPrimary = index2;
         final kotlin.jvm.functions.Function1 captured1 = longVal -> WeatherSurfaceMapRenderer.matchesElapsedMs((java.lang.Long) longVal);
         orderedSet.removeIf(((java.util.function.Predicate) arg -> WeatherSurfaceMapRenderer.matchesFunction(captured1, arg)));
         int index5 = index2;

         for (int i = index2 + 16; index5 < i; index5++) {
            int index6 = index;

            for (int j = index + 16; index6 < j; index6++) {
               boolean flag = index3 != Integer.MIN_VALUE && ((index3 <= index6) && (index6 < index3 + 16)) && ((index4 <= index5) && (index5 < index4 + 16));
               if (!flag) {
                  int index7 = index5 * 16;

                  for (int k = index5 * 16 + 16; index7 < k; index7++) {
                     int index8 = index6 * 16;

                     for (int m = index6 * 16 + 16; index8 < m; index8++) {
                        this.applyCount(index8, index7);
                     }
                  }

                  orderedSet.add(Long.valueOf(this.resolveTimestampForCount(index6, index5)));
               }
            }
         }
      }
   }

   public final void updateState() {
      clientLevel = null;
      count = Integer.MIN_VALUE;
      countPrimary = Integer.MIN_VALUE;
      orderedSet.clear();
      orderedSetPrimary.clear();
      identityHashMap.clear();
      countAlt = -1;
   }

   private void applyCount(int idx, int offset, int step, int cursor, int limit, float floatVal) {
      if (!(floatVal <= -100000.0F)) {
         for (int i = -1; i < 3; i++) {
            for (int j = -1; j < 3; j++) {
               int index = this.transformCount(idx + j, offset + i);
               if (ratioArray[index] <= -100000.0F || floatVal >= ratioArray[index + 2] - 0.05F) {
                  countArrayHolder.applyCount(step, cursor, limit, floatVal);
                  return;
               }
            }
         }
      }
   }

   private boolean canHandleLevelChunk(LevelChunk levelChunk, ClientLevel level, int idx, int index, int offset) {
      BlockState blockState = levelChunk.getBlockState(mutableBlockPos.set(idx, index, offset));
      return blockState.blocksMotion() && !this.computeRatioHolder(blockState, level).isEnabledPrimary();
   }

   private long resolveTimestampForCount(int idx, int index) {
      return (long)idx << 32 | (long)index & 4294967295L;
   }

   public final void applyCountFallback(int idx, int index) {
      if (this.canHandleCount(idx, index)) {
         orderedSet.add(Long.valueOf(this.resolveTimestampForCount(idx, index)));
      }
   }

   public final int getCount() {
      return count * 16;
   }

   private void applyClientLevel(ClientLevel level, int idx, int offset) {
      LevelChunk chunk = level.getChunkSource().getChunk(idx, offset, ChunkStatus.FULL, false);
      int index = offset * 16;

      for (int i = offset * 16 + 16; index < i; index++) {
         int index2 = idx * 16;

         for (int j = idx * 16 + 16; index2 < j; index2++) {
            this.applyClientLevel(level, chunk, index2, index);
         }
      }
   }

   public final void updateStatePrimary() {
      if (textureView != null) {
         textureView.close();
      }

      if (gpuTexture != null) {
         gpuTexture.close();
      }

      if (pixelBuffer != null) {
         ByteBuffer byteBuffer = pixelBuffer;
         MemoryUtil.memFree(byteBuffer);
      }

      textureView = null;
      gpuTexture = null;
      pixelBuffer = null;
      countSecondary = 0;
      countFallback = 255;
      countExtra = 0;
      countAux = 255;
   }

   public static final boolean matchesFunction(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public static final String getLabel() {
      return "Nebula weather surface map";
   }

   static {
      int idx = 0;

      float[] floatVals;
      for (floatVals = new float[786432]; idx < 786432; idx++) {
         floatVals[idx] = idx % 12 != 1 && idx % 12 != 11 ? -100000.0F : 0.0F;
      }

      ratioArray = floatVals;
      ratioArrayPrimary = new float[12];
      double[][] doubleValsArr = new double[4][];
      double[] doubleVals = new double[]{0.0, 0.0};
      doubleValsArr[0] = doubleVals;
      double[] doubleVals2 = new double[]{0.5, 0.0};
      doubleValsArr[1] = doubleVals2;
      double[] doubleVals3 = new double[]{0.0, 0.5};
      doubleValsArr[2] = doubleVals3;
      double[] doubleVals4 = new double[]{0.5, 0.5};
      doubleValsArr[3] = doubleVals4;
      distanceArray = doubleValsArr;
      identityHashMap = new IdentityHashMap();
      orderedSet = new LinkedHashSet();
      orderedSetPrimary = new LinkedHashSet();
      mutableBlockPos = new MutableBlockPos();
      ratioArraySecondary = new float[4];
      countArrayHolder = new WeatherSurfaceMapRenderer.CountArrayHolder(32768);
      countArrayHolderPrimary = new WeatherSurfaceMapRenderer.CountArrayHolder(4096);
      count = Integer.MIN_VALUE;
      countPrimary = Integer.MIN_VALUE;
      countFallback = 255;
      countAux = 255;
      enabledArray = new boolean[0];
      countAlt = -1;
      countActive = Integer.MIN_VALUE;
      countCached = Integer.MIN_VALUE;
      countPending = -1;
   }

   public final void applyCountExtra(int idx, int index) {
      orderedSetPrimary.add(Long.valueOf(this.resolveTimestampForCount(idx, index)));
   }

   private void applyCountAux(int idx, int offset) {
      int index = offset & 0xFF;
      int index2 = idx & 0xFF;
      if (countSecondary > countFallback) {
         countSecondary = index;
         countFallback = index;
         countExtra = index2;
         countAux = index2;
      } else {
         countSecondary = Math.min(countSecondary, index);
         countFallback = Math.max(countFallback, index);
         countExtra = Math.min(countExtra, index2);
         countAux = Math.max(countAux, index2);
      }
   }

   public final void applyClientLevelPrimary(ClientLevel level, int idx, int offset) {
      if (clientLevel != level) {
         this.updateState();
         clientLevel = level;
      }

      this.applyCountSecondary(idx >> 4, offset >> 4);
      Iterator it = orderedSetPrimary.iterator();

      while (it.hasNext()) {
         long val = ((Number)it.next()).longValue();
         int index = (int)(val >> 32);
         int index2 = (int)val;
         if (this.canHandleCount(index >> 4, index2 >> 4)) {
            this.applyClientLevel(level, level.getChunkSource().getChunk(index >> 4, index2 >> 4, ChunkStatus.FULL, false), index, index2);
         }
      }

      orderedSetPrimary.clear();
      long nowNanos = System.nanoTime();
      if (nowNanos - timestamp >= 66666666L) {
         timestamp = nowNanos;
         countNext = (countNext + 1) % 256;
         orderedSet.add(Long.valueOf(this.resolveTimestampForCount(count + countNext % 16, countPrimary + countNext / 16)));
      }

      byte sizeDp = 6;

      for (int i = 0; i < sizeDp; i++) {
         Long val2 = INSTANCE.resolveElapsedMsForCount(idx >> 4, offset >> 4);
         if (val2 != null) {
            long val3 = val2;
            orderedSet.remove(Long.valueOf(val3));
            INSTANCE.applyClientLevel(level, (int)(val3 >> 32), (int)val3);
         }
      }

      if (countSecondary <= countFallback) {
         this.updateStateSecondary();
      }
   }

   private WeatherSurfaceMapRenderer.RatioHolder computeRatioHolder(BlockState blockState, ClientLevel level) {
      Map map = identityHashMap;
      Object obj = map.get(blockState);
      Object item;
      if (obj == null) {
         VoxelShape shape = blockState.getShape(level, mutableBlockPos);
         if (!shape.isEmpty() && blockState.getRenderShape() != RenderShape.INVISIBLE) {
            double value = shape.max(Axis.Y);
            List list = shape.toAabbs();
            int idx = 0;
            int index = 0;

            for (int i = 0; i < 8; i++) {
               for (int j = 0; j < 8; j++) {
                  double value2 = ((double)i + 0.5) / (double)8;
                  double value3 = ((double)j + 0.5) / (double)8;
                  boolean flag = false;
                  boolean matched = false;

                  for (AABB bounds : ((Iterable<AABB>)(list))) {
                     if (!(value2 < bounds.minX) && !(value2 > bounds.maxX) && !(value3 < bounds.minZ) && !(value3 > bounds.maxZ)) {
                        flag = true;
                        if (bounds.maxY >= value - 0.01) {
                           matched = true;
                        }
                     }
                  }

                  if (flag) {
                     idx++;
                  }

                  if (matched) {
                     index++;
                  }
               }
            }

            double value4 = 64.0;
            int index2 = 0;

            float[] floatVals;
            for (floatVals = new float[4]; index2 < 4; index2++) {
               double value5 = distanceArray[index2][0];
               double value6 = distanceArray[index2][1];
               double value7 = -1.0;

               for (AABB bounds2 : ((Iterable<AABB>)(list))) {
                  if (!(bounds2.maxX <= value5 + 0.01) && !(bounds2.minX >= value5 + 0.49) && !(bounds2.maxZ <= value6 + 0.01) && !(bounds2.minZ >= value6 + 0.49)) {
                     value7 = Math.max(value7, Math.min(bounds2.maxY, 1.5));
                  }
               }

               floatVals[index2] = (float)value7;
            }

            item = new WeatherSurfaceMapRenderer.RatioHolder((float)Math.min(value, 1.5), (double)index / value4 < 0.7, (double)idx / value4 < 0.5, floatVals);
         } else {
            int index3 = 0;
            float[] floatVals2 = new float[4];
            boolean matched2 = true;
            boolean matched3 = true;

            float amount;
            for (amount = 1.0F; index3 < 4; index3++) {
               floatVals2[index3] = -1.0F;
            }

            item = new WeatherSurfaceMapRenderer.RatioHolder(amount, matched3, matched2, floatVals2);
         }

         WeatherSurfaceMapRenderer.RatioHolder ratioHolder = (WeatherSurfaceMapRenderer.RatioHolder)item;
         map.put(blockState, ratioHolder);
         item = ratioHolder;
      } else {
         item = obj;
      }

      return (WeatherSurfaceMapRenderer.RatioHolder)item;
   }

   private int resolveCountForClientLevel(ClientLevel level, int idx, int index, int offset) {
      mutableBlockPos.set(idx, index, offset);
      return level.getBrightness(LightLayer.BLOCK, mutableBlockPos) + level.getBrightness(LightLayer.SKY, mutableBlockPos) * 16;
   }

   private void applyCount(int idx, int offset, int step) {
      countArrayHolder.setTickCounter(0);
      countArrayHolderPrimary.setTickCounter(0);
      int index = step * 2 + 3;
      if (enabledArray.length < index * index) {
         enabledArray = new boolean[index * index];
      }

      int index2 = -step - 1;
      int index3 = step + 1;
      for (; index2 <= index3; index2++) {
            int index4 = -step - 1;
            int index5 = step + 1;
            for (; index4 <= index5; index4++) {
                  enabledArray[(index2 + step + 1) * index + index4 + step + 1] = this.canHandleCountPrimary(idx + index4, offset + index2);
            }

                  }

      index2 = -step;
      for (; index2 <= step; index2++) {
            index3 = -step;
            for (; index3 <= step; index3++) {
                  if (index3 * index3 + index2 * index2 <= step * step) {
                     int index6 = idx + index3;
                     int index7 = offset + index2;
                     int index8 = this.transformCount(index6, index7);
                     if (!(ratioArray[index8] <= -100000.0F)) {
                        int index9 = (int)ratioArray[index8 + 1] / 65536;
                        boolean flag = this.canHandleCount(index3, index2, step, index);
                        if (flag) {
                           countArrayHolderPrimary.applyCount(index3, index2, 0, ratioArray[index8]);
                        }

                        if (!flag && (index9 & 3) == 0) {
                           countArrayHolder.applyCount(index3, index2, 0, ratioArray[index8]);
                        }

                        if ((index9 & 4) != 0) {
                           this.applyCount(index6, index7, index3, index2, 1, ratioArray[index8 + 3]);
                        }

                        if ((index9 & 8) != 0) {
                           this.applyCount(index6, index7, index3, index2, 2, ratioArray[index8 + 9]);
                        }
                     }
                  }

                              }

                  }
   }

   private boolean canHandleCountPrimary(int idx, int offset) {
      int index = idx - this.getCount();
      if ((0 <= index) && (index < 256)) {
         index = offset - this.getCountPrimary();
         if ((0 <= index) && (index < 256)) {
            index = this.transformCount(idx, offset);
            if (ratioArray[index] <= -100000.0F) {
               return false;
            }

            int index2 = (int)ratioArray[index + 1] / 65536;
            return (index2 & 2) != 0 && (index2 & 1) == 0;
         }
      }

      return false;
   }

   private void updateStateSecondary() {
      GpuTexture gpuTexture2 = gpuTexture;
      if (gpuTexture == null) {
         GpuTexture gpuTexture3 = RenderSystem.getDevice().createTexture(((java.util.function.Supplier) WeatherSurfaceMapRenderer::getLabel), 5, GpuFormat.RGBA32_FLOAT, 768, 256, 1, 1);
         gpuTexture = gpuTexture3;
         textureView = RenderSystem.getDevice().createTextureView(gpuTexture3);
         countSecondary = 0;
         countFallback = 255;
         countExtra = 0;
         countAux = 255;
         gpuTexture2 = gpuTexture3;
      }

      GpuTexture gpuTexture4 = gpuTexture2;
      int idx = countFallback - countSecondary + 1;
      int index = countAux - countExtra + 1;
      int index2 = index * 12;
      ByteBuffer byteBuffer = pixelBuffer;
      if (pixelBuffer == null) {
         ByteBuffer byteBuffer2 = MemoryUtil.memAlloc(ratioArray.length * 4);
         pixelBuffer = byteBuffer2;
         byteBuffer = byteBuffer2;
      }

      ByteBuffer byteBuffer3 = byteBuffer;
      byteBuffer3.clear();
      FloatBuffer floatBuffer = byteBuffer3.asFloatBuffer();
      int index3 = countSecondary;
      int index4 = countFallback;
      for (; index3 <= index4; index3++) {
            floatBuffer.put(ratioArray, (index3 * 256 + countExtra) * 12, index2);
      }

      byteBuffer3.limit(idx * index2 * 4);
      RenderSystem.getDevice().createCommandEncoder().writeToTexture(gpuTexture4, byteBuffer3, 0, 0, countExtra * 3, countSecondary, index * 3, idx);
      countSecondary = 256;
      countFallback = -1;
   }

   private Long resolveElapsedMsForCount(int idx, int offset) {
      Long val = null;
      int MAX_VALUE = Integer.MAX_VALUE;
      Iterator it = orderedSet.iterator();

      while (it.hasNext()) {
         long val2 = ((Number)it.next()).longValue();
         int index = Math.max(Math.abs((int)(val2 >> 32) - idx), Math.abs((int)val2 - offset));
         if (index < MAX_VALUE) {
            MAX_VALUE = index;
            val = val2;
         }
      }

      return val;
   }

   public final int getCountPrimary() {
      return countPrimary * 16;
   }

   private int transformCount(int idx, int index) {
      return ((index & 0xFF) * 256 + (idx & 0xFF)) * 12;
   }

   private void applyClientLevel(ClientLevel level, LevelChunk levelChunk, int idx, int offset) {
      int index = levelChunk != null ? levelChunk.getHeight(Types.MOTION_BLOCKING, idx, offset) : Integer.MIN_VALUE;
      if (levelChunk != null && index >= level.getMinY()) {
         int index2 = Math.max(level.getMinY(), index - 32);
         int index3 = index;
         WeatherSurfaceMapRenderer.RatioHolder ratioHolder = null;

         float amount;
         for (amount = Float.NaN; index3 >= index2; index3--) {
            mutableBlockPos.set(idx, index3, offset);
            BlockState blockState = levelChunk.getBlockState(mutableBlockPos);
            FluidState fluidState = blockState.getFluidState();
            if (!fluidState.isEmpty()) {
               amount = (float)index3 + fluidState.getHeight(level, mutableBlockPos);
               ratioHolder = this.computeRatioHolder(blockState, level);
               break;
            }

            if (blockState.blocksMotion()) {
               WeatherSurfaceMapRenderer.RatioHolder ratioHolder2 = this.computeRatioHolder(blockState, level);
               if (!ratioHolder2.isEnabledPrimary()) {
                  ratioHolder = ratioHolder2;
                  break;
               }
            }
         }

         if (ratioHolder == null) {
            this.applyCount(idx, offset);
         } else {
            float amount2 = (float)index3 + ratioHolder.getRatio();
            int index4 = ratioHolder.isEnabled() ? 2 : 0;
            if (!Float.isNaN(amount) && (amount >= amount2 - 0.001F || ratioHolder.isEnabledPrimary())) {
               amount2 = amount;
               index4 = 1;
            }

            int index5 = this.resolveCountForClientLevel(level, idx, index3 + 1, offset);
            int index6 = (index4 & 1) == 0 ? this.resolveCountForLevelChunkPrimary(levelChunk, level, idx, index3 - 1, offset) : index3;
            ratioArrayPrimary[2] = (float)index6;
            ratioArrayPrimary[3] = -100000.0F;
            ratioArrayPrimary[8] = -100000.0F;
            ratioArrayPrimary[9] = -100000.0F;
            ratioArrayPrimary[10] = -100000.0F;
            ratioArrayPrimary[11] = 0.0F;
            int index7 = 0;
            if ((index4 & 1) == 0) {
               index6 = this.resolveCountForLevelChunk(levelChunk, level, idx, index6 - 1, offset);
               if (index6 != Integer.MIN_VALUE) {
                  ratioArrayPrimary[3] = ratioArraySecondary[0];
                  ratioArrayPrimary[8] = ratioArraySecondary[1];
                  index7 = (int)ratioArraySecondary[2];
                  if (ratioArraySecondary[3] > 0.0F) {
                     index4 |= 4;
                  }

                  index6 = this.resolveCountForLevelChunk(levelChunk, level, idx, index6 - 1, offset);
                  if (index6 != Integer.MIN_VALUE) {
                     ratioArrayPrimary[9] = ratioArraySecondary[0];
                     ratioArrayPrimary[10] = ratioArraySecondary[1];
                     ratioArrayPrimary[11] = ratioArraySecondary[2];
                     if (ratioArraySecondary[3] > 0.0F) {
                        index4 |= 8;
                     }
                  }
               }
            }

            ratioArrayPrimary[0] = amount2;
            ratioArrayPrimary[1] = (float)(index5 + index7 * 256 + index4 * 65536);

            for (int i = 0; i < 4; i++) {
               float amount3 = ratioHolder.getRatioArray()[i];
               ratioArrayPrimary[4 + i] = (index4 & 2) == 0 ? amount2 : (amount3 < 0.0F ? -100000.0F : (float)index3 + amount3);
            }

            this.applyCountPrimary(idx, offset);
         }
      } else {
         this.applyCount(idx, offset);
      }
   }

   public static final class RatioHolder {
      public final float ratio;
      public final boolean enabled;
      public final boolean enabledPrimary;
      public final float[] ratioArray;
      public final float ratioPrimary;

      public RatioHolder(float ratio2, boolean enabled2, boolean enabledPrimary2, float[] ratioArray2) {
         this.ratio = ratio2;
         this.enabled = enabled2;
         this.enabledPrimary = enabledPrimary2;
         this.ratioArray = ratioArray2;
         float[] ratioArray3 = this.ratioArray;
         float[] floatVals = ratioArray3;
         Collection list = new ArrayList();
         int idx = 0;

         for (int i = ratioArray3.length; idx < i; idx++) {
            float amount = floatVals[idx];
            if (amount >= 0.0F) {
               list.add(amount);
            }
         }

         Object amount2 = ((CollectionsKt.minOrNull(((Iterable<Comparable>)((List)list)))));
         this.ratioPrimary = amount2 != null ? ((Float) amount2) : this.ratio;
      }

      public final float getRatio() {
         return this.ratio;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final boolean isEnabledPrimary() {
         return this.enabledPrimary;
      }

      public final float[] getRatioArray() {
         return this.ratioArray;
      }

      public final float getRatioPrimary() {
         return this.ratioPrimary;
      }
   }

   public static final class CountArrayHolder {
      public final int count;
      public final int[] countArray;
      public final int[] countArrayPrimary;
      public final int[] countArraySecondary;
      public final float[] ratioArray;
      public int tickCounter;

      public final int[] getCountArray() {
         return this.countArray;
      }

      public final int[] getCountArrayPrimary() {
         return this.countArrayPrimary;
      }

      public final void applyCount(int idx, int offset, int step, float floatVal) {
         if (this.tickCounter != this.count) {
            this.countArray[this.tickCounter] = idx;
            this.countArrayPrimary[this.tickCounter] = offset;
            this.countArraySecondary[this.tickCounter] = step;
            this.ratioArray[this.tickCounter] = floatVal;
            int index = this.tickCounter++;
         }
      }

      public final void setTickCounter(int tickCounter2) {
         this.tickCounter = tickCounter2;
      }

      public CountArrayHolder(int count2) {
         this.count = count2;
         this.countArray = new int[this.count];
         this.countArrayPrimary = new int[this.count];
         this.countArraySecondary = new int[this.count];
         this.ratioArray = new float[this.count];
      }

      public final int[] getCountArraySecondary() {
         return this.countArraySecondary;
      }

      public final float[] getRatioArray() {
         return this.ratioArray;
      }

      public final int getTickCounter() {
         return this.tickCounter;
      }
   }
}
