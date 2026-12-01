package zip.nebula.client.ui.image;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.ui.graphics.ImageBitmap;
import androidx.compose.ui.graphics.ImageBitmapConfig;
import androidx.compose.ui.graphics.colorspace.ColorSpace;
import androidx.compose.ui.graphics.colorspace.ColorSpaces;
import androidx.compose.ui.unit.IntRect;
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.lang.ref.Cleaner;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import kotlin.Triple;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import org.lwjgl.system.MemoryUtil;
import zip.nebula.client.ui.compose.adapter.ImageBitmapAdapter;
import zip.nebula.client.ui.render.canvas.CanvasDisplayList;

public final class NebulaComposeImage extends ImageBitmapAdapter {
   public static final NebulaComposeImage.CompanionHandler COMPANION = new NebulaComposeImage.CompanionHandler(null);
   public final int counter;
   public final int activeCounter;
   public final int currentCounter;
   public final boolean active;
   public final ColorSpace colorSpace;
   public final boolean currentActive;
   public int[] countArray;
   public CanvasDisplayList renderTexture;
   public int primaryCounter;
   public final NebulaComposeImage.GpuTextureResource gpuTextureResource;
   public static final int COMPOSE_STABILITY = 8;
   public static final Cleaner cleaner = Cleaner.create();
   public static final ConcurrentLinkedQueue pendingQueue = new ConcurrentLinkedQueue();

   public final List getItems() {
      ArrayList entries = this.gpuTextureResource.getEntries();
      int[] idxs;
      if (this.countArray != null) {
         int[] countArray2 = this.countArray;
         idxs = this.gpuTextureResource.getSelectedIndex() != this.primaryCounter ? countArray2 : null;
      } else {
         idxs = null;
      }

      int[] idxs2 = idxs;
      if (idxs2 == null && entries.isEmpty()) {
         return CollectionsKt.emptyList();
      } else {
         ArrayList list = new ArrayList(entries.size() + 1);
         if (idxs2 != null) {
            list.add(
               new NebulaComposeImage.DirtyRegionUpload(
                  COMPANION.resolveBuffer(idxs2), new IntRect(0, 0, this.getWidth(), this.getHeight()), ((kotlin.jvm.functions.Function1) obj -> { MemoryUtil.memFree(((ByteBuffer)obj)); return kotlin.Unit.INSTANCE; })
               )
            );
         }

         CollectionsKt.addAll(list, entries);
         entries.clear();
         return list;
      }
   }

   public final GpuTextureView resolveGpuTextureView(boolean flag) {
      GpuTextureView gpuTextureView = this.gpuTextureResource.getGpuTextureView();
      if (gpuTextureView != null) {
         return gpuTextureView;
      } else {
         GpuDevice device = RenderSystem.getDevice();
         int idx = 7 | (flag ? 8 : 0);
         GpuTexture gpuTexture = device.createTexture(
            "Nebula compose image " + this.getWidth() + "x" + this.getHeight(), idx, GpuFormat.RGBA8_UNORM, this.getWidth(), this.getHeight(), 1, 1
         );
         this.gpuTextureResource.setGpuTexture(gpuTexture);
         this.gpuTextureResource.setGpuTextureView(device.createTextureView(gpuTexture));
         return this.gpuTextureResource.getGpuTextureView();
      }
   }

   @Override
   public void readPixels(int[] idxs, int idx, int index, int offset, int step, int cursor, int count) {
      int[] countArray2 = this.countArray;

      for (int i = 0; i < step; i++) {
         for (int j = 0; j < offset; j++) {
            idxs[cursor + i * count + j] = countArray2 != null ? countArray2[(index + i) * this.getWidth() + idx + j] : 0;
         }
      }
   }

   public static final ConcurrentLinkedQueue getPendingQueue() {
      return pendingQueue;
   }

   public final CanvasDisplayList getRenderTexture() {
      CanvasDisplayList renderTexture2 = this.renderTexture;
      if (this.renderTexture == null) {
         CanvasDisplayList canvasDisplayList = new CanvasDisplayList();
         this.renderTexture = canvasDisplayList;
         renderTexture2 = canvasDisplayList;
      }

      CanvasDisplayList canvasDisplayList2 = renderTexture2;
      int idx = this.primaryCounter++;
      return canvasDisplayList2;
   }

   public final void updateComposeImage() {
      int idx = this.primaryCounter++;
   }

   @Override
   public boolean getHasAlpha() {
      return this.active;
   }

   public int getConfig__sVssgQ() {
      return this.currentCounter;
   }

   @Override
   public void prepareToDraw() {
   }

   public final ByteBuffer getBuffer() {
      if (this.countArray == null) {
         String str = "Required value was null.";
         throw new IllegalStateException(str.toString());
      } else {
         return COMPANION.resolveBuffer(this.countArray);
      }
   }

   @Override
   public ColorSpace getColorSpace() {
      return this.colorSpace;
   }

   public final CanvasDisplayList getRenderTextureAlt() {
      return this.renderTexture;
   }

   public NebulaComposeImage(int counter2, int activeCounter2, int currentCounter2, boolean active2, ColorSpace colorSpace2, boolean currentActive2) {
      this.counter = counter2;
      this.activeCounter = activeCounter2;
      this.currentCounter = currentCounter2;
      this.active = active2;
      this.colorSpace = colorSpace2;
      this.currentActive = currentActive2;
      this.gpuTextureResource = new NebulaComposeImage.GpuTextureResource();
      cleaner.register(this, this.gpuTextureResource);
   }

   public NebulaComposeImage(int idx, int index, int offset, boolean flag, ColorSpace colorSpace2, boolean flag2, int step, DefaultConstructorMarker defaultMarker) {
      if ((step & 4) != 0) {
         offset = ComposeGraphicsReflectBridge.ImageBitmapConfig$Companion_getArgb8888__sVssgQ(ImageBitmapConfig.Companion);
      }

      if ((step & 8) != 0) {
         flag = true;
      }

      if ((step & 16) != 0) {
         colorSpace2 = ColorSpaces.INSTANCE.getSrgb();
      }

      if ((step & 32) != 0) {
         flag2 = false;
      }

      this(idx, index, offset, flag, colorSpace2, flag2, null);
   }

   public NebulaComposeImage(int idx, int index, int offset, boolean flag, ColorSpace colorSpace2, boolean flag2, DefaultConstructorMarker defaultMarker) {
      this(idx, index, offset, flag, colorSpace2, flag2);
   }

   public final boolean isCurrentActive() {
      return this.currentActive;
   }

   public final void setDirtyRegionUpload(NebulaComposeImage.DirtyRegionUpload dirtyRegionUpload) {
      if (!this.currentActive) {
         throw new IllegalStateException("Check failed.");
      } else {
         if (this.countArray != null) {
            int[] countArray2 = this.countArray;
            if (this.gpuTextureResource.getSelectedIndex() != this.primaryCounter) {
               this.gpuTextureResource
                  .getEntries()
                  .add(
                     new NebulaComposeImage.DirtyRegionUpload(
                        COMPANION.resolveBuffer(countArray2), new IntRect(0, 0, this.getWidth(), this.getHeight()), ((kotlin.jvm.functions.Function1) obj -> { MemoryUtil.memFree(((ByteBuffer)obj)); return kotlin.Unit.INSTANCE; })
                     )
                  );
            }
         }

         this.gpuTextureResource.getEntries().add(dirtyRegionUpload);
         this.countArray = null;
         int idx = this.primaryCounter++;
      }
   }

   public final int getPrimaryCounter() {
      return this.primaryCounter;
   }

   public final NebulaComposeImage.GpuTextureResource getGpuTextureResource() {
      return this.gpuTextureResource;
   }

   @Override
   public int getWidth() {
      return this.counter;
   }

   @Override
   public int getHeight() {
      return this.activeCounter;
   }

   public final boolean isComposeImage() {
      return this.gpuTextureResource.getSelectedIndex() == this.primaryCounter;
   }

   public final void setCountArray(int[] idxs) {
      if (idxs.length != this.getWidth() * this.getHeight()) {
         String str = "Failed requirement.";
         throw new IllegalArgumentException(str.toString());
      } else {
         this.countArray = idxs;
         this.gpuTextureResource.updateTextureResource();
         int idx = this.primaryCounter++;
      }
   }

   public final int[] getCountArray() {
      return this.countArray;
   }

   public static final class GpuTextureResource implements Runnable {
      public GpuTexture gpuTexture;
      public GpuTextureView gpuTextureView;
      public int selectedIndex = -1;
      public int activeSelectedIndex = -1;
      public final ArrayList entries = new ArrayList();

      public final int getActiveSelectedIndex() {
         return this.activeSelectedIndex;
      }

      public final GpuTextureView getGpuTextureView() {
         return this.gpuTextureView;
      }

      public static final Unit cancelGpuTextureView(GpuTextureView gpuTextureView2, GpuTexture gpuTexture2) {
         if (gpuTextureView2 != null) {
            gpuTextureView2.close();
         }

         gpuTexture2.close();
         return Unit.INSTANCE;
      }

      public final void setSelectedIndex(int selectedIndex2) {
         this.selectedIndex = selectedIndex2;
      }

      public final void setActiveSelectedIndex(int activeSelectedIndex2) {
         this.activeSelectedIndex = activeSelectedIndex2;
      }

      public final void setGpuTexture(GpuTexture gpuTexture2) {
         this.gpuTexture = gpuTexture2;
      }

      public final void setGpuTextureView(GpuTextureView gpuTextureView2) {
         this.gpuTextureView = gpuTextureView2;
      }

      public final ArrayList getEntries() {
         return this.entries;
      }

      @Override
      public void run() {
         this.updateTextureResource();
         if (this.gpuTexture != null) {
            GpuTexture gpuTexture2 = this.gpuTexture;
            GpuTextureView gpuTextureView2 = this.gpuTextureView;
            NebulaComposeImage.getPendingQueue().add(((kotlin.jvm.functions.Function0) () -> NebulaComposeImage.GpuTextureResource.cancelGpuTextureView(gpuTextureView2, gpuTexture2)));
         }
      }

      public final int getSelectedIndex() {
         return this.selectedIndex;
      }

      public final void updateTextureResource() {
         for (NebulaComposeImage.DirtyRegionUpload dirtyRegionUpload : ((Iterable<NebulaComposeImage.DirtyRegionUpload>)(this.entries))) {
            dirtyRegionUpload.dispatchRegionUpload();
         }

         this.entries.clear();
      }

      public final GpuTexture getGpuTexture() {
         return this.gpuTexture;
      }
   }

   public static final class DirtyRegionUpload {
      public final ByteBuffer buffer;
      public final IntRect intRect;
      public final Function1 handlerCallback;

      public DirtyRegionUpload(ByteBuffer buffer2, IntRect intRect2, Function1 handlerCallback2) {
         this.buffer = buffer2;
         this.intRect = intRect2;
         this.handlerCallback = handlerCallback2;
      }

      public final ByteBuffer getBuffer() {
         return this.buffer;
      }

      public final IntRect getIntRect() {
         return this.intRect;
      }

      public final void dispatchRegionUpload() {
         if (this.handlerCallback != null) {
            this.handlerCallback.invoke(this.buffer);
         }
      }
   }

   public static final class CompanionHandler {
      public final ByteBuffer resolveBuffer(int[] idxs, ByteBuffer byteBuffer) {
         return this.resolveBuffer(idxs, idxs.length, new IntRect(0, 0, idxs.length, 1), byteBuffer);
      }

      public final void updateCompanion() {
         while (true) {
            Function0 action = (Function0)NebulaComposeImage.getPendingQueue().poll();
            if (action == null) {
               return;
            }

            Function0 action2 = action;
            RenderSystem.queueFencedTask(((Runnable) () -> NebulaComposeImage.CompanionHandler.dispatchActionCallback(action2)));
         }
      }

      public final NebulaComposeImage resolveNebulaComposeImage(ImageBitmap imageBitmap) {
         int[] idxs = new int[imageBitmap.getWidth() * imageBitmap.getHeight()];
         ComposeGraphicsReflectBridge.ImageBitmap_readPixels$default(imageBitmap, idxs, 0, 0, 0, 0, 0, 0, 126, null);
         NebulaComposeImage nebulaComposeImage = new NebulaComposeImage(imageBitmap.getWidth(), imageBitmap.getHeight(), ComposeGraphicsReflectBridge.ImageBitmap_getConfig__sVssgQ(imageBitmap), imageBitmap.getHasAlpha(), imageBitmap.getColorSpace());
         nebulaComposeImage.setCountArray(idxs);
         return nebulaComposeImage;
      }

      public final NebulaComposeImage resolveNebulaComposeImageAlt(byte[] byteVals) {
         Triple triple = ImageDecoderRegistry.INSTANCE.resolveTriple(byteVals);
         int idx = ((Number)triple.component1()).intValue();
         int index = ((Number)triple.component2()).intValue();
         int[] idxs = (int[])triple.component3();
         NebulaComposeImage nebulaComposeImage = new NebulaComposeImage(idx, index);
         nebulaComposeImage.setCountArray(idxs);
         return nebulaComposeImage;
      }

      public final ByteBuffer resolveBuffer(int[] idxs, int idx, IntRect intRect, ByteBuffer byteBuffer) {
         int index = intRect.getWidth() * intRect.getHeight() * 4;
         if (!byteBuffer.isDirect() || byteBuffer.capacity() < index) {
            String str = "Failed requirement.";
            throw new IllegalArgumentException(str.toString());
         } else {
            byteBuffer.clear();
            IntBuffer intBuffer = byteBuffer.order(ByteOrder.LITTLE_ENDIAN).asIntBuffer();
            int[] idxs2 = new int[intRect.getWidth()];
            int top = intRect.getTop();

            for (int i = intRect.getBottom(); top < i; top++) {
               int index2 = top * idx + intRect.getLeft();
               int index3 = 0;

               for (int j = idxs2.length; index3 < j; index3++) {
                  idxs2[index3] = this.resolveCompanion(idxs[index2 + index3]);
               }

               intBuffer.put(idxs2);
            }

            byteBuffer.limit(index);
            return byteBuffer;
         }
      }

      public final ByteBuffer resolveBuffer(int[] idxs) {
         return this.resolveBuffer(idxs, MemoryUtil.memAlloc(idxs.length * 4));
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public CompanionHandler() {
      }

      public static final void dispatchActionCallback(Function0 action) {
         action.invoke();
      }

      public final int resolveCompanion(int idx) {
         int index = idx >>> 24;
         if ((index + 1 & 254) == 0) {
            return (idx & -16711936 | idx >> 16 & 0xFF | (idx & 0xFF) << 16) & idx >> 31;
         } else {
            int index2 = (idx >> 16 & 0xFF) * index * 32897 >>> 23;
            int index3 = (idx >> 8 & 0xFF) * index * 32897 >>> 23;
            int index4 = (idx & 0xFF) * index * 32897 >>> 23;
            return index << 24 | index4 << 16 | index3 << 8 | index2;
         }
      }
   }



   public NebulaComposeImage(int idx, int index) {
      this(idx, index, 0, false, (androidx.compose.ui.graphics.colorspace.ColorSpace) null, false, 60, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public NebulaComposeImage(int idx, int index, boolean flag) {
      this(idx, index, 0, false, (androidx.compose.ui.graphics.colorspace.ColorSpace) null, flag, 28, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public NebulaComposeImage(int idx, int index, int offset) {
      this(idx, index, offset, false, (androidx.compose.ui.graphics.colorspace.ColorSpace) null, false, 56, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public NebulaComposeImage(int idx, int index, int offset, boolean flag, androidx.compose.ui.graphics.colorspace.ColorSpace colorSpace2) {
      this(idx, index, offset, flag, colorSpace2, false, 32, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
