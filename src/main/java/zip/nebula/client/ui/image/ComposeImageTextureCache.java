package zip.nebula.client.ui.image;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.ui.graphics.FilterQuality;
import androidx.compose.ui.graphics.ImageBitmap;
import androidx.compose.ui.unit.IntOffset;
import androidx.compose.ui.unit.IntRect;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import kotlin.Unit;
import org.lwjgl.system.MemoryUtil;
import zip.nebula.client.ui.compose.bridge.LayerRenderCache;
import zip.nebula.client.ui.compose.runtime.NebulaComposeCanvas;
import zip.nebula.client.ui.render.canvas.CanvasDisplayList;
import zip.nebula.client.ui.render.gpu.ComposeGpuResources;
import zip.nebula.client.ui.render.gpu.ComposeOffscreenBuffer;
import zip.nebula.client.ui.render.gpu.GpuTextureResource;
import zip.nebula.client.ui.render.canvas.NebulaPaint;
import zip.nebula.client.ui.render.world.OffscreenComposeSink;
import zip.nebula.client.ui.render.gpu.TextureBindingContent;

import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class ComposeImageTextureCache {
   public static final ComposeImageTextureCache INSTANCE = new ComposeImageTextureCache();
   public static final WeakHashMap weakHashMap = new WeakHashMap();

   public final TextureAtlasRegion resolveImageBitmap(ImageBitmap imageBitmap, int idx) {
      NebulaComposeImage nebulaComposeImage = imageBitmap instanceof NebulaComposeImage ? (NebulaComposeImage)imageBitmap : null;
      if (!(imageBitmap instanceof NebulaComposeImage)) {
         Map map = weakHashMap;
         Object obj = map.get(imageBitmap);
         if (obj == null) {
            NebulaComposeImage nebulaComposeImage2 = NebulaComposeImage.COMPANION.resolveNebulaComposeImage(imageBitmap);
            map.put(imageBitmap, nebulaComposeImage2);
            nebulaComposeImage = nebulaComposeImage2;
         } else {
            nebulaComposeImage = (NebulaComposeImage)obj;
         }

      }

      NebulaComposeImage nebulaComposeImage3 = nebulaComposeImage;
      LayerRenderCache.INSTANCE.recordImageDependency(nebulaComposeImage3);
      GpuSampler gpuSampler = ComposeGraphicsReflectBridge.FilterQuality_equals_impl0(idx, ComposeGraphicsReflectBridge.FilterQuality$Companion_getNone_f_v9h1I(FilterQuality.Companion))
         ? ComposeGpuResources.INSTANCE.getGpuSampler()
         : ComposeGpuResources.INSTANCE.getGpuSamplerPrimary();
      if (nebulaComposeImage3.getRenderTextureAlt() != null) {
         return this.resolveNebulaComposeImage(nebulaComposeImage3, gpuSampler);
      } else if (nebulaComposeImage3.isCurrentActive()) {
         return this.resolveNebulaComposeImagePrimary(nebulaComposeImage3, gpuSampler);
      } else if (nebulaComposeImage3.getCountArray() == null) {
         return null;
      } else if (nebulaComposeImage3.getWidth() <= 256 && nebulaComposeImage3.getHeight() <= 256) {
         ComposeImageTextureCache.StateData stateData = new ComposeImageTextureCache.StateData(nebulaComposeImage3, nebulaComposeImage3.getPrimaryCounter());
         TextureAtlasAllocator transientItem = ComposeGpuResources.INSTANCE.getTransientItem();
         TextureAtlasAllocator.GpuTextureHolderHolder gpuTextureHolderHolder = transientItem.computeGpuTextureHolderHolder(stateData);
         if (gpuTextureHolderHolder == null) {
            gpuTextureHolderHolder = transientItem.computeGpuTextureHolderHolderPrimary(stateData, nebulaComposeImage3.getWidth(), nebulaComposeImage3.getHeight(), nebulaComposeImage3.getBuffer());
         }

         TextureAtlasAllocator.GpuTextureHolderHolder gpuTextureHolderHolder2 = gpuTextureHolderHolder;
         return new TextureAtlasRegion(
            new TextureBindingContent(gpuTextureHolderHolder2.getGpuTextureHolder().getTextureView(), gpuSampler),
            gpuTextureHolderHolder2.getRatio(),
            gpuTextureHolderHolder2.getRatioPrimary(),
            gpuTextureHolderHolder2.getRatioSecondary(),
            gpuTextureHolderHolder2.getRatioFallback()
         );
      } else {
         NebulaComposeImage.GpuTextureResource gpuTextureResource = nebulaComposeImage3.getGpuTextureResource();
         GpuTextureView gpuTextureView = nebulaComposeImage3.resolveGpuTextureView(false);
         if (gpuTextureResource.getSelectedIndex() != nebulaComposeImage3.getPrimaryCounter()) {
            gpuTextureResource.setSelectedIndex(nebulaComposeImage3.getPrimaryCounter());
            ByteBuffer buffer = nebulaComposeImage3.getBuffer();
            ComposeGpuResources.INSTANCE.registerActionCallback(((kotlin.jvm.functions.Function0) () -> ComposeImageTextureCache.resolveTarget(gpuTextureResource, buffer, nebulaComposeImage3)));
         }

         return new TextureAtlasRegion(new TextureBindingContent(gpuTextureView, gpuSampler), 0.0F, 0.0F, 1.0F, 1.0F);
      }
   }

   private TextureAtlasRegion resolveNebulaComposeImage(NebulaComposeImage nebulaComposeImage, GpuSampler gpuSampler) {
      NebulaComposeImage.GpuTextureResource gpuTextureResource = nebulaComposeImage.getGpuTextureResource();
      GpuTextureView gpuTextureView = nebulaComposeImage.resolveGpuTextureView(true);
      if (gpuTextureResource.getActiveSelectedIndex() != nebulaComposeImage.getPrimaryCounter()) {
         gpuTextureResource.setActiveSelectedIndex(nebulaComposeImage.getPrimaryCounter());
         ComposeImageTextureCache.DrawCommand drawCommand = new ComposeImageTextureCache.DrawCommand(gpuTextureView, nebulaComposeImage);
         ComposeOffscreenBuffer composeOffscreenBuffer = new ComposeOffscreenBuffer(drawCommand, nebulaComposeImage.getWidth(), nebulaComposeImage.getHeight(), ComposeGpuResources.INSTANCE.getVertexBatch());
         NebulaComposeCanvas nebulaComposeCanvas = new NebulaComposeCanvas(new OffscreenComposeSink(composeOffscreenBuffer), nebulaComposeImage.getWidth(), nebulaComposeImage.getHeight());
         int[] countArray = nebulaComposeImage.getCountArray();
         if (countArray != null) {
            int[] idxs = countArray;
            NebulaComposeImage nebulaComposeImage2 = new NebulaComposeImage(nebulaComposeImage.getWidth(), nebulaComposeImage.getHeight(), nebulaComposeImage.getConfig__sVssgQ());
            nebulaComposeImage2.setCountArray(idxs);
            ImageBitmap imageBitmap = nebulaComposeImage2;
            long val = ComposeUnits.intOffsetZero();
            int width = nebulaComposeImage.getWidth();
            int height = nebulaComposeImage.getHeight();
            long val2 = ComposeUnits.intSize((long)width << 32 | (long)height & 4294967295L);
            long val3 = ComposeUnits.intOffsetZero();
            int width2 = nebulaComposeImage.getWidth();
            height = nebulaComposeImage.getHeight();
            nebulaComposeCanvas.drawImageRect_HPBpro0(
               imageBitmap,
               val,
               val2,
               val3,
               ComposeUnits.intSize((long)width2 << 32 | (long)height & 4294967295L),
               new NebulaPaint()
            );
         }

         CanvasDisplayList renderTextureAlt = nebulaComposeImage.getRenderTextureAlt();
         if (renderTextureAlt != null) {
            renderTextureAlt.replay(nebulaComposeCanvas);
         }

         nebulaComposeCanvas.flushAndRestoreAll();
         ComposeGpuResources.INSTANCE.registerOffscreenBuffer(composeOffscreenBuffer);
      }

      return new TextureAtlasRegion(new TextureBindingContent(gpuTextureView, gpuSampler), 0.0F, 1.0F, 1.0F, 0.0F);
   }

   public static final Unit resolveTarget(NebulaComposeImage.GpuTextureResource gpuTextureResource, List list) {
      GpuTexture gpuTexture = gpuTextureResource.getGpuTexture();
      if (gpuTexture == null) {
         String str = "Required value was null.";
         throw new IllegalStateException(str.toString());
      } else {
         GpuTexture gpuTexture2 = gpuTexture;
         CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();

         for (NebulaComposeImage.DirtyRegionUpload dirtyRegionUpload : ((Iterable<NebulaComposeImage.DirtyRegionUpload>)(list))) {
            IntRect intRect = dirtyRegionUpload.getIntRect();
            if (!intRect.isEmpty()) {
               commandEncoder.writeToTexture(gpuTexture2, dirtyRegionUpload.getBuffer(), 0, 0, intRect.getLeft(), intRect.getTop(), intRect.getWidth(), intRect.getHeight());
            }

            dirtyRegionUpload.dispatchRegionUpload();
         }

         return Unit.INSTANCE;
      }
   }

   private TextureAtlasRegion resolveNebulaComposeImagePrimary(NebulaComposeImage nebulaComposeImage, GpuSampler gpuSampler) {
      NebulaComposeImage.GpuTextureResource gpuTextureResource = nebulaComposeImage.getGpuTextureResource();
      List items = nebulaComposeImage.getItems();
      if (items.isEmpty() && gpuTextureResource.getSelectedIndex() < 0) {
         return null;
      } else {
         GpuTextureView gpuTextureView = nebulaComposeImage.resolveGpuTextureView(false);
         if (!items.isEmpty()) {
            gpuTextureResource.setSelectedIndex(nebulaComposeImage.getPrimaryCounter());
            ComposeGpuResources.INSTANCE.registerActionCallback(((kotlin.jvm.functions.Function0) () -> ComposeImageTextureCache.resolveTarget(gpuTextureResource, items)));
         }

         return new TextureAtlasRegion(new TextureBindingContent(gpuTextureView, gpuSampler), 0.0F, 0.0F, 1.0F, 1.0F);
      }
   }

   public static final Unit resolveTarget(NebulaComposeImage.GpuTextureResource gpuTextureResource, ByteBuffer byteBuffer, NebulaComposeImage nebulaComposeImage) {
      GpuTexture gpuTexture = gpuTextureResource.getGpuTexture();
      if (gpuTexture == null) {
         String str = "Required value was null.";
         throw new IllegalStateException(str.toString());
      } else {
         GpuTexture gpuTexture2 = gpuTexture;
         RenderSystem.getDevice().createCommandEncoder().writeToTexture(gpuTexture2, byteBuffer, 0, 0, 0, 0, nebulaComposeImage.getWidth(), nebulaComposeImage.getHeight());
         MemoryUtil.memFree(byteBuffer);
         return Unit.INSTANCE;
      }
   }

   public static final class StateData {
      public final NebulaComposeImage nebulaComposeImage;
      public final int count;

      public StateData(NebulaComposeImage nebulaComposeImage2, int count2) {
         this.nebulaComposeImage = nebulaComposeImage2;
         this.count = count2;
      }

      @Override
      public boolean equals(Object other) {
         return other instanceof ComposeImageTextureCache.StateData
            && ((ComposeImageTextureCache.StateData)other).nebulaComposeImage == this.nebulaComposeImage
            && ((ComposeImageTextureCache.StateData)other).count == this.count;
      }

      @Override
      public int hashCode() {
         return System.identityHashCode(this.nebulaComposeImage) * 31 + this.count;
      }
   }

   public static final class DrawCommand implements GpuTextureResource {
      public final GpuTextureView gpuTextureView;
      public final int count;
      public final int primaryCount;

      public DrawCommand(GpuTextureView gpuTextureView2, NebulaComposeImage nebulaComposeImage) {
         this.gpuTextureView = gpuTextureView2;
         this.count = nebulaComposeImage.getWidth();
         this.primaryCount = nebulaComposeImage.getHeight();
      }

      @Override
      public GpuTextureView getTextureView() {
         return this.gpuTextureView;
      }

      @Override
      public int getWidth() {
         return this.count;
      }

      @Override
      public int getHeight() {
         return this.primaryCount;
      }
   }
}
