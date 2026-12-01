package zip.nebula.client.ui.image;

import androidx.compose.ui.unit.IntRect;
import com.twelvemonkeys.imageio.plugins.webp.WebPImageReaderSpi;
import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.DataBuffer;
import java.awt.image.DataBufferByte;
import java.awt.image.PixelInterleavedSampleModel;
import java.awt.image.SampleModel;
import java.awt.image.WritableRaster;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;
import kotlin.Triple;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.io.CloseableKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlin.text.Charsets;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
public final class WebpAnimationDecoder implements AnimatedImageDecoder {
   public static final WebpAnimationDecoder.Companion COMPANION = new WebpAnimationDecoder.Companion(null);
   public final byte[] codeArray;
   public final int count;
   public final int countPrimary;
   public final int countSecondary;
   public final int countFallback;
   public final ArrayList entries;
   public final int[] countArray;
   public int countExtra;
   public ImageReader imageReader;
   public static final int COUNT = 8;
   public static final WebPImageReaderSpi webPImageReaderSpi = new WebPImageReaderSpi();

   @Override
   public int getHeight() {
      return this.countPrimary;
   }

   @Override
   public int decodeNextFrame(int[] idxs) {
      int[] countArray2 = this.countArray;
      if (countArray2 != null) {
         KotlinReflectBridge.ArraysKt_copyInto$default(countArray2, idxs, 0, 0, 0, 14, null);
         return 0;
      } else {
         if (this.countExtra >= 0) {
            WebpAnimationDecoder.ItemsHolder itemsHolder = (WebpAnimationDecoder.ItemsHolder)this.entries.get(this.countExtra);
            if (itemsHolder.isEnabledPrimary()) {
               WebpAnimationDecoder.ItemsHolder itemsHolder2 = itemsHolder;
               int idx = RangesKt.coerceAtMost(itemsHolder.getCount() + itemsHolder.getCountSecondary(), this.getWidth());
               if (idx > itemsHolder.getCount()) {
                  int countPrimary2 = itemsHolder.getCountPrimary();

                  for (int i = RangesKt.coerceAtMost(itemsHolder.getCountPrimary() + itemsHolder.getCountFallback(), this.getHeight()); countPrimary2 < i; countPrimary2++) {
                     int index = countPrimary2 * this.getWidth();
                     int index2 = countPrimary2 - itemsHolder2.getCountPrimary();
                     int count2 = itemsHolder2.getCount();
                     int index3 = index;
                     ArraysKt.fill(idxs, 0, index3 + count2, index3 + idx);
                  }
               }
            }
         }

         this.countExtra = this.countExtra + 1 < this.entries.size() ? this.countExtra + 1 : 0;
         if (this.countExtra == 0) {
            KotlinReflectBridge.ArraysKt_fill$default_2(idxs, 0, 0, 0, 6, null);
         }

         WebpAnimationDecoder.ItemsHolder itemsHolder3 = (WebpAnimationDecoder.ItemsHolder)this.entries.get(this.countExtra);
         Triple triple = this.resolveTripleForCodeArray(this.saveData(itemsHolder3));
         int index4 = ((Number)triple.component1()).intValue();
         int index5 = ((Number)triple.component2()).intValue();
         int[] idxs2 = (int[])triple.component3();
         WebpAnimationDecoder.ItemsHolder itemsHolder4 = itemsHolder3;
         int index6 = RangesKt.coerceAtMost(itemsHolder3.getCount() + itemsHolder3.getCountSecondary(), this.getWidth());
         if (index6 > itemsHolder3.getCount()) {
            int countPrimary3 = itemsHolder3.getCountPrimary();

            for (int j = RangesKt.coerceAtMost(itemsHolder3.getCountPrimary() + itemsHolder3.getCountFallback(), this.getHeight()); countPrimary3 < j; countPrimary3++) {
               int index7 = countPrimary3 * this.getWidth();
               int index8 = countPrimary3 - itemsHolder4.getCountPrimary();
               int count3 = itemsHolder4.getCount();
               int index9 = index7;
               if (index8 < index5) {
                  int index10 = Math.min(index6, itemsHolder3.getCount() + index4);
                  int index11 = index8 * index4 - itemsHolder3.getCount();
                  if (itemsHolder3.isEnabled()) {
                     for (int k = count3; k < index10; k++) {
                        idxs[index9 + k] = ImagePixelBlender.blendArgbOver(idxs2[index11 + k], idxs[index9 + k]);
                     }
                  } else if (index10 > count3) {
                     ArraysKt.copyInto(idxs2, idxs, index9 + count3, index11 + count3, index11 + index10);
                  }
               }
            }
         }

         return itemsHolder3.getCountExtra();
      }
   }

   private byte[] saveData(WebpAnimationDecoder.ItemsHolder itemsHolder) {
      try {
      ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
      byteArrayOutputStream.write("WEBP".getBytes(Charsets.US_ASCII));
      Iterable items = itemsHolder.getItems();
      boolean flag;
      if (items instanceof Collection && ((Collection)items).isEmpty()) {
         flag = false;
      } else {
         Iterator it = items.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            WebpAnimationDecoder.LabelHolder labelHolder = (WebpAnimationDecoder.LabelHolder)obj;
            if (Objects.equals(labelHolder.getLabel(), "ALPH")) {
               flag = true;
               break;
            }
         }
      }

      if (flag) {
         byteArrayOutputStream.write("VP8X".getBytes(Charsets.US_ASCII));
         WebpAnimationDecoder.Companion.processContextPrimary(COMPANION, byteArrayOutputStream, 10);
         byte[] byteVals = new byte[]{16, 0, 0, 0};
         byteArrayOutputStream.write(byteVals);
         WebpAnimationDecoder.Companion.processContext(COMPANION, byteArrayOutputStream, itemsHolder.getCountSecondary() - 1);
         WebpAnimationDecoder.Companion.processContext(COMPANION, byteArrayOutputStream, itemsHolder.getCountFallback() - 1);
      }

      for (WebpAnimationDecoder.LabelHolder labelHolder2 : ((Iterable<WebpAnimationDecoder.LabelHolder>)(itemsHolder.getItems()))) {
         if (Objects.equals(labelHolder2.getLabel(), "ALPH")
            || Objects.equals(labelHolder2.getLabel(), "VP8 ")
            || Objects.equals(labelHolder2.getLabel(), "VP8L")) {
            byteArrayOutputStream.write(
               this.codeArray,
               labelHolder2.getCount(),
               RangesKt.coerceAtMost(8 + labelHolder2.getCountPrimary() + (labelHolder2.getCountPrimary() & 1), this.codeArray.length - labelHolder2.getCount())
            );
         }
      }

      ByteArrayOutputStream byteArrayOutputStream2 = new ByteArrayOutputStream(byteArrayOutputStream.size() + 8);
      byteArrayOutputStream2.write("RIFF".getBytes(Charsets.US_ASCII));
      WebpAnimationDecoder.Companion.processContextPrimary(COMPANION, byteArrayOutputStream2, byteArrayOutputStream.size());
      byteArrayOutputStream.writeTo(byteArrayOutputStream2);
      return byteArrayOutputStream2.toByteArray();
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   private int transformCount(int idx) {
      return idx < this.codeArray.length ? this.codeArray[idx] & 0xFF : 0;
   }

   private int transformCountPrimary(int idx) {
      return this.transformCount(idx) | this.transformCount(idx + 1) << 8;
   }

   @Override
   public IntRect getFrameBounds(int idx) {
      WebpAnimationDecoder.ItemsHolder orNull = (WebpAnimationDecoder.ItemsHolder)CollectionsKt.getOrNull(this.entries, idx);
      WebpAnimationDecoder.ItemsHolder itemsHolder = idx > 0 ? (WebpAnimationDecoder.ItemsHolder)this.entries.get(idx - 1) : null;
      if (orNull != null && itemsHolder != null) {
         return itemsHolder.isEnabledPrimary()
            ? ImagePixelBlender.clampRect(
               Math.min(orNull.getCount(), itemsHolder.getCount()),
               Math.min(orNull.getCountPrimary(), itemsHolder.getCountPrimary()),
               Math.max(orNull.getCount() + orNull.getCountSecondary(), itemsHolder.getCount() + itemsHolder.getCountSecondary()),
               Math.max(orNull.getCountPrimary() + orNull.getCountFallback(), itemsHolder.getCountPrimary() + itemsHolder.getCountFallback()),
               this.getWidth(),
               this.getHeight()
            )
            : ImagePixelBlender.clampRect(
               orNull.getCount(),
               orNull.getCountPrimary(),
               orNull.getCount() + orNull.getCountSecondary(),
               orNull.getCountPrimary() + orNull.getCountFallback(),
               this.getWidth(),
               this.getHeight()
            );
      } else {
         return new IntRect(0, 0, this.getWidth(), this.getHeight());
      }
   }

   private int transformCountSecondary(int idx) {
      return this.transformCountPrimary(idx) | this.transformCount(idx + 2) << 16;
   }

   @Override
   public int getLoopCount() {
      return this.countFallback;
   }

   public WebpAnimationDecoder(byte[] codeArray2) {
      this.codeArray = codeArray2;
      this.entries = new ArrayList();
      this.countExtra = -1;
      int idx = 0;
      int index = 0;
      int index2 = 0;
      byte sizeDp = 12;
      int length = this.codeArray.length;
      int index3 = sizeDp;

      while (index3 + 8 <= Math.min(length, this.codeArray.length)) {
         int index4 = this.transformCountFallback(index3 + 4);
         if (index4 < 0) {
            break;
         }

         WebpAnimationDecoder.LabelHolder labelHolder = new WebpAnimationDecoder.LabelHolder(new String(this.codeArray, index3, 4, Charsets.US_ASCII), index3, index4);
         int index5 = labelHolder.getCount() + 8;
         String label = labelHolder.getLabel();
         switch (label.hashCode()) {
            case 2013713:
               if (label.equals("ANIM")) {
                  index2 = this.transformCountPrimary(index5 + 4);
               }
               break;
            case 2013830:
               if (label.equals("ANMF")) {
                  int index6 = this.transformCount(index5 + 15);
                  ArrayList list = new ArrayList();
                  int index7 = index5 + 16;
                  int index8 = index5 + labelHolder.getCountPrimary();
                  int index9 = index7;

                  while (index9 + 8 <= Math.min(index8, this.codeArray.length)) {
                     int index10 = this.transformCountFallback(index9 + 4);
                     if (index10 < 0) {
                        break;
                     }

                     WebpAnimationDecoder.LabelHolder labelHolder2 = new WebpAnimationDecoder.LabelHolder(new String(this.codeArray, index9, 4, Charsets.US_ASCII), index9, index10);
                     list.add(labelHolder2);
                     index9 += 8 + index10 + (index10 & 1);
                  }

                  this.entries
                     .add(
                        new WebpAnimationDecoder.ItemsHolder(
                           this.transformCountSecondary(index5) * 2,
                           this.transformCountSecondary(index5 + 3) * 2,
                           this.transformCountSecondary(index5 + 6) + 1,
                           this.transformCountSecondary(index5 + 9) + 1,
                           ImageDecoderRegistry.INSTANCE.resolveCount(this.transformCountSecondary(index5 + 12)),
                           (index6 & 2) == 0,
                           (index6 & 1) != 0,
                           list
                        )
                     );
               }
               break;
            case 2640730:
               if (label.equals("VP8X")) {
                  idx = this.transformCountSecondary(index5 + 4) + 1;
                  index = this.transformCountSecondary(index5 + 7) + 1;
               }
         }

         index3 += 8 + index4 + (index4 & 1);
      }

      if (this.entries.isEmpty()) {
         Triple triple = this.resolveTripleForCodeArray(this.codeArray);
         this.close();
         this.count = ((Number)triple.getFirst()).intValue();
         this.countPrimary = ((Number)triple.getSecond()).intValue();
         this.countArray = (int[])triple.getThird();
         this.countSecondary = 1;
         this.countFallback = 1;
      } else {
         this.count = idx;
         this.countPrimary = index;
         this.countArray = null;
         this.countSecondary = this.entries.size();
         this.countFallback = index2;
      }
   }

   @Override
   public void close() {
      if (this.imageReader != null) {
         this.imageReader.dispose();
      }

      this.imageReader = null;
   }

   @Override
   public int getFrameCount() {
      return this.countSecondary;
   }

   private int transformCountFallback(int idx) {
      return this.transformCountSecondary(idx) | this.transformCount(idx + 3) << 24;
   }

   private Triple resolveTripleForCodeArray(byte[] byteVals) {
      try {
      ImageReader imageReader2 = this.imageReader;
      if (this.imageReader == null) {
         ImageReader imageReader3 = webPImageReaderSpi.createReaderInstance();
         this.imageReader = imageReader3;
         imageReader2 = imageReader3;
      }

      ImageReader imageReader4 = imageReader2;
      Closeable memoryCacheImageInputStream = new MemoryCacheImageInputStream(new ByteArrayInputStream(byteVals));
      Throwable ex = null;

      Triple triple;
      try {
         MemoryCacheImageInputStream memoryCacheImageInputStream2 = (MemoryCacheImageInputStream)memoryCacheImageInputStream;
         imageReader4.setInput(memoryCacheImageInputStream2);
         BufferedImage bufferedImage = imageReader4.read(0);
         imageReader4.setInput(null);
         triple = new Triple(bufferedImage.getWidth(), bufferedImage.getHeight(), WebpAnimationDecoder.Companion.resolveCountArrayForContext(COMPANION, bufferedImage));
      } catch (Throwable throwable) {
         ex = throwable;
         throw throwable;
      } finally {
         CloseableKt.closeFinally(memoryCacheImageInputStream, ex);
      }

      return triple;
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   @Override
   public int getWidth() {
      return this.count;
   }

   public static final class Companion {
      public static final void processContext(WebpAnimationDecoder.Companion companion, ByteArrayOutputStream byteArrayOutputStream, int idx) {
         companion.applyByteArrayOutputStreamPrimary(byteArrayOutputStream, idx);
      }

      public final boolean isRiff(byte[] byteVals) {
         return byteVals.length >= 16
            && Objects.equals(new String(byteVals, 0, 4, Charsets.US_ASCII), "RIFF")
            && Objects.equals(new String(byteVals, 8, 4, Charsets.US_ASCII), "WEBP");
      }

      public static final void processContextPrimary(WebpAnimationDecoder.Companion companion, ByteArrayOutputStream byteArrayOutputStream, int idx) {
         companion.applyByteArrayOutputStream(byteArrayOutputStream, idx);
      }

      public static final int[] resolveCountArrayForContext(WebpAnimationDecoder.Companion companion, BufferedImage bufferedImage) {
         return companion.computeCountArray(bufferedImage);
      }

      private void applyByteArrayOutputStream(ByteArrayOutputStream byteArrayOutputStream, int idx) {
         this.applyByteArrayOutputStreamPrimary(byteArrayOutputStream, idx);
         byteArrayOutputStream.write(idx >>> 24);
      }

      private void applyByteArrayOutputStreamPrimary(ByteArrayOutputStream byteArrayOutputStream, int idx) {
         byteArrayOutputStream.write(idx & 0xFF);
         byteArrayOutputStream.write(idx >> 8 & 0xFF);
         byteArrayOutputStream.write(idx >> 16 & 0xFF);
      }

      private int[] computeCountArray(BufferedImage bufferedImage) {
         int width = bufferedImage.getWidth();
         int height = bufferedImage.getHeight();
         WritableRaster raster = bufferedImage.getRaster();
         SampleModel sampleModel = raster.getSampleModel();
         PixelInterleavedSampleModel pixelInterleavedSampleModel = sampleModel instanceof PixelInterleavedSampleModel ? (PixelInterleavedSampleModel)sampleModel : null;
         DataBuffer dataBuffer = raster.getDataBuffer();
         DataBufferByte dataBufferByte = dataBuffer instanceof DataBufferByte ? (DataBufferByte)dataBuffer : null;
         ColorModel colorModel = bufferedImage.getColorModel();
         int numBands = raster.getNumBands();
         boolean flag = pixelInterleavedSampleModel != null
            && dataBufferByte != null
            && dataBufferByte.getNumBanks() == 1
            && pixelInterleavedSampleModel.getDataType() == 0
            && raster.getParent() == null
            && raster.getSampleModelTranslateX() == 0
            && raster.getSampleModelTranslateY() == 0
            && colorModel.getColorSpace().isCS_sRGB()
            && !colorModel.isAlphaPremultiplied()
            && (numBands == 3 || numBands == 4);
         if (!flag) {
            return bufferedImage.getRGB(0, 0, width, height, null, 0, width);
         } else {
            byte[] data = dataBufferByte.getData();
            int[] bandOffsets = pixelInterleavedSampleModel.getBandOffsets();
            int idx = bandOffsets[0];
            int index = bandOffsets[1];
            int index2 = bandOffsets[2];
            int index3 = numBands == 4 ? bandOffsets[3] : -1;
            int pixelStride = pixelInterleavedSampleModel.getPixelStride();
            int[] idxs = new int[width * height];
            int index4 = 0;

            for (int i = 0; i < height; i++) {
               int index5 = dataBufferByte.getOffset() + i * pixelInterleavedSampleModel.getScanlineStride();

               for (int j = 0; j < width; j++) {
                  int index6 = index3 < 0 ? 255 : data[index5 + index3] & 255;
                  idxs[index4++] = index6 << 24 | (data[index5 + idx] & 255) << 16 | (data[index5 + index] & 255) << 8 | data[index5 + index2] & 255;
                  index5 += pixelStride;
               }
            }

            return idxs;
         }
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public Companion() {
      }
   }

   public static final class ItemsHolder {
      public final int count;
      public final int countPrimary;
      public final int countSecondary;
      public final int countFallback;
      public final int countExtra;
      public final boolean enabled;
      public final boolean enabledPrimary;
      public final List items;

      public ItemsHolder(int count2, int countPrimary2, int countSecondary2, int countFallback2, int countExtra2, boolean enabled2, boolean enabledPrimary2, List items2) {
         this.count = count2;
         this.countPrimary = countPrimary2;
         this.countSecondary = countSecondary2;
         this.countFallback = countFallback2;
         this.countExtra = countExtra2;
         this.enabled = enabled2;
         this.enabledPrimary = enabledPrimary2;
         this.items = items2;
      }

      public final int getCount() {
         return this.count;
      }

      public final int getCountPrimary() {
         return this.countPrimary;
      }

      public final int getCountSecondary() {
         return this.countSecondary;
      }

      public final int getCountFallback() {
         return this.countFallback;
      }

      public final int getCountExtra() {
         return this.countExtra;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final boolean isEnabledPrimary() {
         return this.enabledPrimary;
      }

      public final List getItems() {
         return this.items;
      }
   }

   public static final class LabelHolder {
      public final String label;
      public final int count;
      public final int countPrimary;

      public LabelHolder(String label2, int count2, int countPrimary2) {
         this.label = label2;
         this.count = count2;
         this.countPrimary = countPrimary2;
      }

      public final String getLabel() {
         return this.label;
      }

      public final int getCount() {
         return this.count;
      }

      public final int getCountPrimary() {
         return this.countPrimary;
      }
   }
}
