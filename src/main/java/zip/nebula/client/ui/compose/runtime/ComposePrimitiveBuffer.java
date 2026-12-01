package zip.nebula.client.ui.compose.runtime;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.Arrays;
import java.util.function.Supplier;
import kotlin.collections.ArraysKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import org.lwjgl.system.MemoryUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class ComposePrimitiveBuffer implements AutoCloseable {
   public float[] ratioArray = new float[65536];
   public int count;
   public GpuTexture gpuTexture;
   public GpuTextureView textureView;
   public ByteBuffer pixelBuffer;
   public GpuBuffer gpuBuffer;
   public static final int COUNT = 8;

   public final void updateState() {
      this.count = 0;
   }

   public final GpuTextureView getTextureView() {
      this.applyCount(Math.max(this.count, 1));
      return this.textureView;
   }

   private GpuBuffer resolveGpuBufferForTimestamp(long longVal) {
      GpuBuffer gpuBuffer2 = this.gpuBuffer;
      if (gpuBuffer2 != null && gpuBuffer2.size() >= longVal) {
         return gpuBuffer2;
      } else {
         if (gpuBuffer2 != null) {
            RenderSystem.queueFencedTask(((Runnable) () -> ComposePrimitiveBuffer.processGpuBuffer(gpuBuffer2)));
         }

         GpuDevice device = RenderSystem.getDevice();
         Supplier supplier = ComposePrimitiveBuffer::getLabel;
         long val = (gpuBuffer2 != null ? gpuBuffer2.size() : 0L) * (long)2;
         GpuBuffer gpuBuffer3 = device.createBuffer(supplier, 24, Math.max(longVal, val));
         this.gpuBuffer = gpuBuffer3;
         return gpuBuffer3;
      }
   }

   public final int transformCount(int idx) {
      int count2 = this.count;
      this.count += idx;
      if (this.count * 4 > this.ratioArray.length) {
         this.ratioArray = Arrays.copyOf(this.ratioArray, Math.max(this.ratioArray.length * 2, this.count * 4));
      }

      return count2;
   }

   public final int getCount() {
      return this.count;
   }

   private int transformCountPrimary(int idx) {
      return (idx + 1024 - 1) / 1024;
   }

   public final int resolveCountForRatioArray(float[] floatVals) {
      int idx = this.transformCount(floatVals.length / 4);
      KotlinReflectBridge.ArraysKt_copyInto$default_2(floatVals, this.ratioArray, idx * 4, 0, 0, 12, null);
      return idx;
   }

   public final float[] resolveRatioArrayForCount(int idx, int index) {
      return ArraysKt.copyOfRange(this.ratioArray, idx * 4, index * 4);
   }

   @Override
   public void close() {
      if (this.textureView != null) {
         this.textureView.close();
      }

      if (this.gpuTexture != null) {
         this.gpuTexture.close();
      }

      this.textureView = null;
      this.gpuTexture = null;
      if (this.pixelBuffer != null) {
         ByteBuffer pixelBuffer2 = this.pixelBuffer;
         MemoryUtil.memFree(pixelBuffer2);
      }

      this.pixelBuffer = null;
      if (this.gpuBuffer != null) {
         this.gpuBuffer.close();
      }

      this.gpuBuffer = null;
   }

   public static final void processGpuBuffer(GpuBuffer gpuBuffer2) {
      gpuBuffer2.close();
   }

   private void applyCount(int idx) {
      int index = this.transformCountPrimary(idx);
      GpuTexture gpuTexture2 = this.gpuTexture;
      if (gpuTexture2 == null || gpuTexture2.getHeight(0) < index) {
         int index2 = gpuTexture2 != null ? gpuTexture2.getHeight(0) : 16;

         while (index2 < index) {
            index2 *= 2;
         }

         if (index2 > 16384) {
            String str = "Compose primitive data overflow: " + idx + " texels";
            throw new IllegalStateException(str.toString());
         } else {
            GpuTexture gpuTexture3 = this.gpuTexture;
            GpuTextureView textureView2 = this.textureView;
            if (gpuTexture3 != null) {
               RenderSystem.queueFencedTask(((Runnable) () -> ComposePrimitiveBuffer.processTextureView(textureView2, gpuTexture3)));
            }

            GpuDevice device = RenderSystem.getDevice();
            GpuTexture gpuTexture4 = device.createTexture("Nebula compose primitives", 5, GpuFormat.RGBA32_FLOAT, 1024, index2, 1, 1);
            this.gpuTexture = gpuTexture4;
            this.textureView = device.createTextureView(gpuTexture4);
         }
      }
   }

   public final void applyCount(int idx, float floatVal, float floatVal2, float floatVal3, float floatVal4) {
      int index = idx * 4;
      this.ratioArray[index] = floatVal;
      this.ratioArray[index + 1] = floatVal2;
      this.ratioArray[index + 2] = floatVal3;
      this.ratioArray[index + 3] = floatVal4;
   }

   public static final void processTextureView(GpuTextureView gpuTextureView, GpuTexture gpuTexture2) {
      if (gpuTextureView != null) {
         gpuTextureView.close();
      }

      gpuTexture2.close();
   }

   public final void updateStatePrimary() {
      this.applyCount(Math.max(this.count, 1));
      if (this.count != 0) {
         if (this.gpuTexture == null) {
            String str = "Required value was null.";
            throw new IllegalStateException(str.toString());
         } else {
            GpuTexture gpuTexture2 = this.gpuTexture;
            int idx = this.transformCountPrimary(this.count);
            int index = idx * 1024 * 16;
            ByteBuffer pixelBuffer2 = this.pixelBuffer;
            if (pixelBuffer2 == null || pixelBuffer2.capacity() < index) {
               if (pixelBuffer2 != null) {
                  MemoryUtil.memFree(pixelBuffer2);
               }

               int index2 = (pixelBuffer2 != null ? pixelBuffer2.capacity() : 0) * 2;
               pixelBuffer2 = MemoryUtil.memAlloc(Math.max(index, index2));
               this.pixelBuffer = pixelBuffer2;
            }

            pixelBuffer2.clear();
            FloatBuffer floatBuffer = pixelBuffer2.asFloatBuffer();
            floatBuffer.put(this.ratioArray, 0, Math.min(idx * 1024 * 4, this.ratioArray.length));
            pixelBuffer2.limit(index);
            GpuBuffer gpuBuffer2 = this.resolveGpuBufferForTimestamp((long)index);
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
            GpuBufferSlice gpuBufferSlice = gpuBuffer2.slice(0L, (long)index);
            commandEncoder.writeToBuffer(gpuBufferSlice, pixelBuffer2);
            commandEncoder.copyBufferToTexture(gpuBufferSlice, 0, 0, 1024, idx, gpuTexture2, 0, 0, 1024, idx, 0, 0);
         }
      }
   }

   public static final String getLabel() {
      return "Nebula compose primitive staging";
   }

}
