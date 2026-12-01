package zip.nebula.client.ui.image;

import androidx.compose.ui.geometry.Size;
import androidx.compose.ui.graphics.ImageBitmap;
import androidx.compose.ui.unit.IntSize;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class SvgBitmapCache {
   public final SvgDocument svgDocument;
   public final long intrinsicSize;
   public final SvgBitmapCache.LruBitmapMap bitmapCache;

   public final long getIntrinsicSize() {
      return this.intrinsicSize;
   }

   public SvgBitmapCache(SvgDocument svgDocument2) {
      this.svgDocument = svgDocument2;
      long val;
      if (this.svgDocument.getWidth() == 0.0F && this.svgDocument.getHeight() == 0.0F) {
         val = ComposeUnits.sizeUnspecified();
      } else {
         float width = this.svgDocument.getWidth();
         float height = this.svgDocument.getHeight();
         long val2 = (long)Float.floatToRawIntBits(width);
         long val3 = (long)Float.floatToRawIntBits(height);
         val = ComposeUnits.sizeRaw(val2 << 32 | val3 & 4294967295L);
      }

      this.intrinsicSize = val;
      this.bitmapCache = new SvgBitmapCache.LruBitmapMap();
   }

   // $VF: Extended synchronized range to monitorexit
   public final ImageBitmap getOrRenderBitmap(long longVal) {
      SvgBitmapCache.LruBitmapMap bitmapCache2 = this.bitmapCache;
      synchronized (bitmapCache2) {
         Map bitmapCache3 = this.bitmapCache;
         IntSize intSize = ComposeUnits.intSizeBox(longVal);
         Object obj = bitmapCache3.get(intSize);
         Object item;
         if (obj == null) {
            int idx = (int)(longVal >> 32);
            NebulaComposeImage nebulaComposeImage = new NebulaComposeImage(idx, (int)(longVal & 4294967295L));
            idx = (int)(longVal >> 32);
            nebulaComposeImage.setCountArray(this.svgDocument.rasterizeToArgb(idx, (int)(longVal & 4294967295L)));
            ImageBitmap imageBitmap = nebulaComposeImage;
            bitmapCache3.put(intSize, imageBitmap);
            item = imageBitmap;
         } else {
            item = obj;
         }

         return (ImageBitmap)item;
      }
   }

   public static final class LruBitmapMap extends LinkedHashMap {
      public int getMapSize() {
         return super.size();
      }

      public ImageBitmap removeBySize(long longVal) {
         return (ImageBitmap)super.remove(ComposeUnits.intSizeBox(longVal));
      }

      public ImageBitmap getOrDefaultBySize(long longVal, ImageBitmap imageBitmap) {
         return (ImageBitmap)super.getOrDefault(ComposeUnits.intSizeBox(longVal), imageBitmap);
      }

      public boolean removeExactBySize(long longVal, ImageBitmap imageBitmap) {
         return super.remove(ComposeUnits.intSizeBox(longVal), imageBitmap);
      }

      public Set getMapEntries() {
         return super.entrySet();
      }

      public LruBitmapMap() {
         super(4, 0.75F, true);
      }

      @Override
      public final Object remove(Object obj) {
         return !(obj instanceof IntSize) ? null : this.removeBySize(ComposeUnits.intSizeUnbox((IntSize)obj));
      }

      @Override
      public final boolean remove(Object obj, Object obj2) {
         if (!(obj instanceof IntSize)) {
            return false;
         } else {
            return ((obj2 instanceof ImageBitmap)) && (this.removeExactBySize(ComposeUnits.intSizeUnbox((IntSize)obj), (ImageBitmap)obj2));
         }
      }

      @Override
      public final int size() {
         return this.getMapSize();
      }

      @Override
      public final Object get(Object obj) {
         return !(obj instanceof IntSize) ? null : this.getBySize(ComposeUnits.intSizeUnbox((IntSize)obj));
      }

      @Override
      public final Collection values() {
         return this.getMapValues();
      }

      @Override
      public final Set entrySet() {
         return this.getMapEntries();
      }

      @Override
      public final Set keySet() {
         return this.getMapKeys();
      }

      @Override
      public final boolean containsValue(Object obj) {
         return ((obj instanceof ImageBitmap)) && (this.containsBitmap((ImageBitmap)obj));
      }

      @Override
      public final boolean containsKey(Object obj) {
         return ((obj instanceof IntSize)) && (this.containsSize(ComposeUnits.intSizeUnbox((IntSize)obj)));
      }

      @Override
      public final Object getOrDefault(Object obj, Object obj2) {
         return !(obj instanceof IntSize) ? obj2 : this.getOrDefaultBySize(ComposeUnits.intSizeUnbox((IntSize)obj), (ImageBitmap)obj2);
      }

      @Override
      public boolean removeEldestEntry(Entry entry) {
         return this.size() > 8;
      }

      public boolean containsBitmap(ImageBitmap imageBitmap) {
         return super.containsValue(imageBitmap);
      }

      public Set getMapKeys() {
         return super.keySet();
      }

      public ImageBitmap getBySize(long longVal) {
         return (ImageBitmap)super.get(ComposeUnits.intSizeBox(longVal));
      }

      public Collection getMapValues() {
         return super.values();
      }

      public boolean containsSize(long longVal) {
         return super.containsKey(ComposeUnits.intSizeBox(longVal));
      }
   }
}
