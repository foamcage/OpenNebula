package zip.nebula.client.feature.visuals.environment;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.nio.ByteBuffer;
import kotlin.jvm.internal.DefaultConstructorMarker;
import org.lwjgl.system.MemoryUtil;

public final class WeatherUniformBuffer {
   public final String label;
   public final int count;
   public final float[] ratioArray;
   public int tickCounter;
   public GpuTexture gpuTexture;
   public ByteBuffer pixelBuffer;
   public GpuTextureView textureView;
   public static final int COUNT = 8;

   public final void setTickCounter(int tickCounter2) {
      this.tickCounter = tickCounter2;
   }

   public final void applyRatio(float floatVal, float floatVal2) {
      this.ratioArray[this.tickCounter * 2] = floatVal;
      this.ratioArray[this.tickCounter * 2 + 1] = floatVal2;
      int idx = this.tickCounter++;
   }

   public final GpuTextureView getTextureView() {
      return this.textureView;
   }

   public final void updateState() {
      if (this.textureView != null) {
         this.textureView.close();
      }

      if (this.gpuTexture != null) {
         this.gpuTexture.close();
      }

      if (this.pixelBuffer != null) {
         ByteBuffer pixelBuffer2 = this.pixelBuffer;
         MemoryUtil.memFree(pixelBuffer2);
      }

      this.textureView = null;
      this.gpuTexture = null;
      this.pixelBuffer = null;
   }

   public static final String computeLabel(WeatherUniformBuffer weatherUniformBuffer) {
      return weatherUniformBuffer.label;
   }

   public final int getTickCounter() {
      return this.tickCounter;
   }

   public WeatherUniformBuffer(String label2, int count2) {
      this.label = label2;
      this.count = count2;
      this.ratioArray = new float[256 * this.count * 2];
   }

   public final void updateStatePrimary() {
      if (this.tickCounter != 0) {
         GpuDevice device = RenderSystem.getDevice();
         GpuTexture gpuTexture2 = this.gpuTexture;
         if (this.gpuTexture == null) {
            GpuTexture gpuTexture3 = device.createTexture(((java.util.function.Supplier) () -> WeatherUniformBuffer.computeLabel(this)), 5, GpuFormat.RG32_FLOAT, 256, this.count, 1, 1);
            this.gpuTexture = gpuTexture3;
            this.textureView = device.createTextureView(gpuTexture3);
            gpuTexture2 = gpuTexture3;
         }

         GpuTexture gpuTexture4 = gpuTexture2;
         int idx = (this.tickCounter + 256 - 1) / 256;
         int index = idx * 256 * 2;
         ByteBuffer pixelBuffer2 = this.pixelBuffer;
         if (this.pixelBuffer == null) {
            ByteBuffer byteBuffer = MemoryUtil.memAlloc(this.ratioArray.length * 4);
            this.pixelBuffer = byteBuffer;
            pixelBuffer2 = byteBuffer;
         }

         ByteBuffer byteBuffer2 = pixelBuffer2;
         byteBuffer2.clear();
         byteBuffer2.asFloatBuffer().put(this.ratioArray, 0, index);
         byteBuffer2.limit(index * 4);
         device.createCommandEncoder().writeToTexture(gpuTexture4, byteBuffer2, 0, 0, 0, 0, 256, idx);
      }
   }

}
