package zip.nebula.client.ui.image;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;
public final class TextureAtlasAllocator implements AutoCloseable {
   public final String label;
   public final int count;
   public final int countPrimary;
   public int tickCounter;
   public Set itemSet;
   public final ArrayList entries;
   public final HashMap cacheMap;
   public final ArrayList entriesPrimary;
   public long timestamp;
   public TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder;
   public static final int COUNT = 8;

   public final void applyTimestamp(long timestamp2) {
      this.timestamp = timestamp2;
      if (this.gpuTextureHolder != null) {
         TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder2 = this.gpuTextureHolder;

         for (Object item : gpuTextureHolder2.getSeenSet()) {
            this.cacheMap.remove(item);
         }

         gpuTextureHolder2.getSeenSet().clear();
         gpuTextureHolder2.getContext().reset();
         CollectionsKt.removeAll(this.entriesPrimary, ((kotlin.jvm.functions.Function1) dataHolder -> TextureAtlasAllocator.matchesGpuTextureHolderPrimary(gpuTextureHolder2, (TextureAtlasAllocator.DataHolder) dataHolder)));
      }
   }

   private TextureAtlasAllocator.GpuTextureHolder computeGpuTextureHolder(boolean flag, boolean flag2) {
      GpuDevice device = RenderSystem.getDevice();
      GpuTexture gpuTexture = device.createTexture(
         flag2 ? this.label + " transient" : this.label + " " + this.entries.size(), 15, GpuFormat.RGBA8_UNORM, this.count, this.count, 1, 1
      );
      TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder2 = new TextureAtlasAllocator.GpuTextureHolder(flag2 ? -1 : this.entries.size(), gpuTexture, device.createTextureView(gpuTexture), this.count, flag);
      if (!flag2) {
         this.entries.add(gpuTextureHolder2);
      }

      CommandEncoder commandEncoder = device.createCommandEncoder();
      commandEncoder.clearColorTexture(gpuTexture, new Vector4f(0.0F));
      return gpuTextureHolder2;
   }

   public static final boolean matchesGpuTextureHolder(TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder2, TextureAtlasAllocator.DataHolder dataHolder) {
      boolean flag = dataHolder.getGpuTextureHolder() == gpuTextureHolder2;
      if (flag) {
         MemoryUtil.memFree(dataHolder.getPixelBuffer());
      }

      return flag;
   }

   public static TextureAtlasAllocator.GpuTextureHolder computeGpuTextureHolder(TextureAtlasAllocator textureAtlasAllocator, boolean flag, boolean flag2, int idx, Object obj) {
      if ((idx & 2) != 0) {
         flag2 = false;
      }

      return textureAtlasAllocator.computeGpuTextureHolder(flag, flag2);
   }

   public static final boolean matchesGpuTextureHolderPrimary(TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder2, TextureAtlasAllocator.DataHolder dataHolder) {
      boolean flag = dataHolder.getGpuTextureHolder() == gpuTextureHolder2;
      if (flag) {
         MemoryUtil.memFree(dataHolder.getPixelBuffer());
      }

      return flag;
   }

   public final void setItemSet(Set itemSet2) {
      this.itemSet = itemSet2;
   }

   private void applyGpuTextureHolder(TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder2) {
      int idx = this.tickCounter++;

      for (Object item : gpuTextureHolder2.getSeenSet()) {
         this.cacheMap.remove(item);
      }

      gpuTextureHolder2.getSeenSet().clear();
      gpuTextureHolder2.getContext().reset();
      CollectionsKt.removeAll(this.entriesPrimary, ((kotlin.jvm.functions.Function1) dataHolder -> TextureAtlasAllocator.matchesGpuTextureHolder(gpuTextureHolder2, (TextureAtlasAllocator.DataHolder) dataHolder)));
   }

   public final TextureAtlasAllocator.GpuTextureHolder getGpuTextureHolder() {
      Iterable entries2 = this.entries;
      Iterator it = entries2.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder2 = (TextureAtlasAllocator.GpuTextureHolder)item;
            if (gpuTextureHolder2.isEnabled()) {
               continue;
            }

            obj = (TextureAtlasAllocator.GpuTextureHolder)item;
            break;
         }

      if (obj == null) {
         obj = computeGpuTextureHolder(this, false, false, 2, null);
      }

      return ((TextureAtlasAllocator.GpuTextureHolder)(obj));
   }

   public final void updateState() {
      if (!this.entriesPrimary.isEmpty()) {
         CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();

         for (TextureAtlasAllocator.DataHolder dataHolder : ((Iterable<TextureAtlasAllocator.DataHolder>)(this.entriesPrimary))) {
            dataHolder.getPixelBuffer().rewind();
            commandEncoder.writeToTexture(
               dataHolder.getGpuTextureHolder().getGpuTexture(), dataHolder.getPixelBuffer(), 0, 0, dataHolder.getCount(), dataHolder.getCountPrimary(), dataHolder.getCountSecondary(), dataHolder.getCountFallback()
            );
            MemoryUtil.memFree(dataHolder.getPixelBuffer());
         }

         this.entriesPrimary.clear();
      }
   }

   public final void applyGpuTextureHolderPrimary(TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder2) {
      gpuTextureHolder2.setTimestamp(this.timestamp);
   }

   public final int getTickCounter() {
      return this.tickCounter;
   }

   public final TextureAtlasAllocator.GpuTextureHolderHolder computeGpuTextureHolderHolder(Object obj) {
      TextureAtlasAllocator.GpuTextureHolderHolder gpuTextureHolderHolder = (TextureAtlasAllocator.GpuTextureHolderHolder)this.cacheMap.get(obj);
      if (gpuTextureHolderHolder == null) {
         return null;
      } else {
         TextureAtlasAllocator.GpuTextureHolderHolder gpuTextureHolderHolder2 = gpuTextureHolderHolder;
         gpuTextureHolderHolder2.setTimestamp(this.timestamp);
         gpuTextureHolderHolder2.getGpuTextureHolder().setTimestamp(this.timestamp);
         if (this.itemSet != null) {
            this.itemSet.add(gpuTextureHolderHolder2.getGpuTextureHolder());
         }

         return gpuTextureHolderHolder2;
      }
   }

   public TextureAtlasAllocator(String str, int idx, int index, int offset, DefaultConstructorMarker defaultMarker) {
      if ((offset & 2) != 0) {
         idx = 2048;
      }

      if ((offset & 4) != 0) {
         index = 4;
      }

      this(str, idx, index);
   }

   public TextureAtlasAllocator(String label2, int count2, int countPrimary2) {
      super();
      this.label = label2;
      this.count = count2;
      this.countPrimary = countPrimary2;
      this.entries = new ArrayList();
      this.cacheMap = new HashMap();
      this.entriesPrimary = new ArrayList();
   }

   @Override
   public void close() {
      Iterable entriesPrimary2 = this.entriesPrimary;

      for (Object item : entriesPrimary2) {
         TextureAtlasAllocator.DataHolder dataHolder = (TextureAtlasAllocator.DataHolder)item;
         MemoryUtil.memFree(dataHolder.getPixelBuffer());
      }

      this.entriesPrimary.clear();
      entriesPrimary2 = CollectionsKt.plus(this.entries, CollectionsKt.listOfNotNull(this.gpuTextureHolder));

      for (Object item2 : entriesPrimary2) {
         TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder2 = (TextureAtlasAllocator.GpuTextureHolder)item2;
         gpuTextureHolder2.getTextureView().close();
         gpuTextureHolder2.getGpuTexture().close();
      }

      this.entries.clear();
      this.gpuTextureHolder = null;
      this.cacheMap.clear();
   }

   public final TextureAtlasAllocator.GpuTextureHolderHolder computeGpuTextureHolderHolder(Object obj, int idx, int offset, ByteBuffer byteBuffer) {
      if ((!(1 <= idx) || (idx > this.count)) || (!(1 <= offset) || (offset > this.count))) {
         String label2 = this.label;
         String str = "Atlas entry " + idx + " x " + offset + " does not fit " + label2;
         throw new IllegalArgumentException(str.toString());
      } else {
         TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder2 = this.gpuTextureHolder;
         if (this.gpuTextureHolder == null) {
            TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder3 = this.computeGpuTextureHolder(true, true);
            this.gpuTextureHolder = gpuTextureHolder3;
            gpuTextureHolder2 = gpuTextureHolder3;
         }

         TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder4 = gpuTextureHolder2;
         Pair pair = gpuTextureHolder4.getContext().allocate(idx + 1, offset + 1);
         if (pair == null) {
            return this.computeGpuTextureHolderHolderPrimary(obj, idx, offset, byteBuffer);
         } else {
            Pair pair2 = pair;
            TextureAtlasAllocator.GpuTextureHolderHolder gpuTextureHolderHolder = (TextureAtlasAllocator.GpuTextureHolderHolder)this.cacheMap.remove(obj);
            if (gpuTextureHolderHolder != null) {
               TextureAtlasAllocator.GpuTextureHolderHolder gpuTextureHolderHolder2 = gpuTextureHolderHolder;
               gpuTextureHolderHolder2.getGpuTextureHolder().getSeenSet().remove(obj);
               int index = this.tickCounter++;
            }

            TextureAtlasAllocator.GpuTextureHolderHolder gpuTextureHolderHolder3 = new TextureAtlasAllocator.GpuTextureHolderHolder(
               gpuTextureHolder4, ((Number)pair2.getFirst()).intValue(), ((Number)pair2.getSecond()).intValue(), idx, offset, this.count
            );
            gpuTextureHolderHolder3.setTimestamp(this.timestamp);
            gpuTextureHolder4.setTimestamp(this.timestamp);
            if (this.itemSet != null) {
               this.itemSet.add(gpuTextureHolder4);
            }

            gpuTextureHolder4.getSeenSet().add(obj);
            this.cacheMap.put(obj, gpuTextureHolderHolder3);
            this.entriesPrimary.add(new TextureAtlasAllocator.DataHolder(gpuTextureHolder4, ((Number)pair2.getFirst()).intValue(), ((Number)pair2.getSecond()).intValue(), idx, offset, byteBuffer));
            return gpuTextureHolderHolder3;
         }
      }
   }

   public final TextureAtlasAllocator.GpuTextureHolderHolder computeGpuTextureHolderHolderPrimary(Object obj, int idx, int offset, ByteBuffer byteBuffer) {
      if ((!(1 <= idx) || (idx > this.count)) || (!(1 <= offset) || (offset > this.count))) {
         String label2 = this.label;
         String str = "Atlas entry " + idx + " x " + offset + " does not fit " + label2;
         throw new IllegalArgumentException(str.toString());
      } else {
         TextureAtlasAllocator.GpuTextureHolderHolder gpuTextureHolderHolder = (TextureAtlasAllocator.GpuTextureHolderHolder)this.cacheMap.remove(obj);
         if (gpuTextureHolderHolder != null) {
            TextureAtlasAllocator.GpuTextureHolderHolder gpuTextureHolderHolder2 = gpuTextureHolderHolder;
            gpuTextureHolderHolder2.getGpuTextureHolder().getSeenSet().remove(obj);
            int index = this.tickCounter++;
         }

         Pair pair = this.resolvePairForCount(idx, offset);
         TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder2 = (TextureAtlasAllocator.GpuTextureHolder)pair.component1();
         Pair pair2 = (Pair)pair.component2();
         TextureAtlasAllocator.GpuTextureHolderHolder gpuTextureHolderHolder3 = new TextureAtlasAllocator.GpuTextureHolderHolder(
            gpuTextureHolder2, ((Number)pair2.getFirst()).intValue(), ((Number)pair2.getSecond()).intValue(), idx, offset, this.count
         );
         gpuTextureHolderHolder3.setTimestamp(this.timestamp);
         gpuTextureHolder2.setTimestamp(this.timestamp);
         if (this.itemSet != null) {
            this.itemSet.add(gpuTextureHolder2);
         }

         gpuTextureHolder2.getSeenSet().add(obj);
         this.cacheMap.put(obj, gpuTextureHolderHolder3);
         this.entriesPrimary.add(new TextureAtlasAllocator.DataHolder(gpuTextureHolder2, ((Number)pair2.getFirst()).intValue(), ((Number)pair2.getSecond()).intValue(), idx, offset, byteBuffer));
         return gpuTextureHolderHolder3;
      }
   }

   private Pair resolvePairForCount(int idx, int offset) {
      int index = idx + 1;
      int index2 = offset + 1;
      boolean flag = idx > 128 || offset > 128;

      for (TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder2 : ((Iterable<TextureAtlasAllocator.GpuTextureHolder>)(this.entries))) {
         if (gpuTextureHolder2.isEnabled() == flag) {
            Pair pair = gpuTextureHolder2.getContext().allocate(index, index2);
            if (pair != null) {
               return TuplesKt.to(gpuTextureHolder2, pair);
            }
         }
      }

      if (this.entries.size() < this.countPrimary) {
         TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder3 = computeGpuTextureHolder(this, flag, false, 2, null);
         Pair pair2 = gpuTextureHolder3.getContext().allocate(index, index2);
         if (pair2 == null) {
            String str = "Required value was null.";
            throw new IllegalStateException(str.toString());
         } else {
            return TuplesKt.to(gpuTextureHolder3, pair2);
         }
      } else {
         Iterable entries2 = this.entries;
         Collection list = new ArrayList();

         for (Object item : entries2) {
            TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder4 = (TextureAtlasAllocator.GpuTextureHolder)item;
            if (gpuTextureHolder4.getTimestamp() < this.timestamp) {
               list.add(item);
            }
         }

         List list2 = (List)list;
         Iterable iterable = list2;
         Collection list3 = new ArrayList();

         for (Object item2 : iterable) {
            TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder5 = (TextureAtlasAllocator.GpuTextureHolder)item2;
            if (gpuTextureHolder5.isEnabled() == flag) {
               list3.add(item2);
            }
         }

         iterable = (List)list3;
         Iterator it = iterable.iterator();
         Object obj;
         if (!it.hasNext()) {
            obj = null;
         } else {
            Object item3 = it.next();
            if (!it.hasNext()) {
               obj = item3;
            } else {
               TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder6 = (TextureAtlasAllocator.GpuTextureHolder)item3;
               long timestamp2 = gpuTextureHolder6.getTimestamp();

               do {
                  Object item4 = it.next();
                  TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder7 = (TextureAtlasAllocator.GpuTextureHolder)item4;
                  long timestamp3 = gpuTextureHolder7.getTimestamp();
                  if (timestamp2 > timestamp3) {
                     item3 = item4;
                     timestamp2 = timestamp3;
                  }
               } while (it.hasNext());

               obj = item3;
            }
         }

         obj = (TextureAtlasAllocator.GpuTextureHolder)obj;
         if ((TextureAtlasAllocator.GpuTextureHolder)obj == null) {
            iterable = list2;
            Iterator it2 = iterable.iterator();
            if (!it2.hasNext()) {
               obj = null;
            } else {
               Object item5 = it2.next();
               if (!it2.hasNext()) {
                  obj = item5;
               } else {
                  TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder8 = (TextureAtlasAllocator.GpuTextureHolder)item5;
                  long timestamp4 = gpuTextureHolder8.getTimestamp();

                  do {
                     Object item6 = it2.next();
                     TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder9 = (TextureAtlasAllocator.GpuTextureHolder)item6;
                     long timestamp5 = gpuTextureHolder9.getTimestamp();
                     if (timestamp4 > timestamp5) {
                        item5 = item6;
                        timestamp4 = timestamp5;
                     }
                  } while (it2.hasNext());

                  obj = item5;
               }
            }

            obj = (TextureAtlasAllocator.GpuTextureHolder)obj;
         }

         TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder10 = (TextureAtlasAllocator.GpuTextureHolder)obj;
         if (gpuTextureHolder10 != null) {
            this.applyGpuTextureHolder(gpuTextureHolder10);
            gpuTextureHolder10.setEnabled(flag);
            Pair pair3 = gpuTextureHolder10.getContext().allocate(index, index2);
            if (pair3 != null) {
               return TuplesKt.to(gpuTextureHolder10, pair3);
            }
         }

         TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder11 = computeGpuTextureHolder(this, flag, false, 2, null);
         Pair pair4 = gpuTextureHolder11.getContext().allocate(index, index2);
         if (pair4 == null) {
            String text = "Required value was null.";
            throw new IllegalStateException(text.toString());
         } else {
            return TuplesKt.to(gpuTextureHolder11, pair4);
         }
      }
   }

   public static final class DataHolder {
      public final TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder;
      public final int count;
      public final int countPrimary;
      public final int countSecondary;
      public final int countFallback;
      public final ByteBuffer pixelBuffer;

      public final int getCount() {
         return this.count;
      }

      public final int getCountSecondary() {
         return this.countSecondary;
      }

      public final ByteBuffer getPixelBuffer() {
         return this.pixelBuffer;
      }

      public DataHolder(TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder2, int count2, int countPrimary2, int countSecondary2, int countFallback2, ByteBuffer pixelBuffer2) {
         this.gpuTextureHolder = gpuTextureHolder2;
         this.count = count2;
         this.countPrimary = countPrimary2;
         this.countSecondary = countSecondary2;
         this.countFallback = countFallback2;
         this.pixelBuffer = pixelBuffer2;
      }

      public final int getCountPrimary() {
         return this.countPrimary;
      }

      public final TextureAtlasAllocator.GpuTextureHolder getGpuTextureHolder() {
         return this.gpuTextureHolder;
      }

      public final int getCountFallback() {
         return this.countFallback;
      }
   }


   public static final class GpuTextureHolder {
      public final int count;
      public final GpuTexture gpuTexture;
      public final GpuTextureView textureView;
      public boolean enabled;
      public final boolean enabledPrimary;
      public final TextureAtlasAllocator.SkylineAtlasPacker context;
      public final HashSet seenSet;
      public long timestamp;
      public static final int COUNT = 8;

      public final TextureAtlasAllocator.SkylineAtlasPacker getContext() {
         return this.context;
      }

      public final void setTimestamp(long timestamp2) {
         this.timestamp = timestamp2;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final boolean isEnabledPrimary() {
         return this.enabledPrimary;
      }

      public GpuTextureHolder(int count2, GpuTexture gpuTexture2, GpuTextureView textureView2, int idx, boolean enabled2) {
         this.count = count2;
         this.gpuTexture = gpuTexture2;
         this.textureView = textureView2;
         this.enabled = enabled2;
         this.enabledPrimary = this.count < 0;
         this.context = new TextureAtlasAllocator.SkylineAtlasPacker(idx, idx);
         this.seenSet = new HashSet();
      }

      public final GpuTexture getGpuTexture() {
         return this.gpuTexture;
      }

      public final HashSet getSeenSet() {
         return this.seenSet;
      }

      public final GpuTextureView getTextureView() {
         return this.textureView;
      }

      public final void setEnabled(boolean enabled2) {
         this.enabled = enabled2;
      }
   }

   public static final class GpuTextureHolderHolder {
      public final TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder;
      public final int count;
      public final int countPrimary;
      public final int countSecondary;
      public final int countFallback;
      public final float ratio;
      public final float ratioPrimary;
      public final float ratioSecondary;
      public final float ratioFallback;
      public long timestamp;
      public static final int COUNT = 8;

      public final float getRatioPrimary() {
         return this.ratioPrimary;
      }

      public final void setTimestamp(long timestamp2) {
         this.timestamp = timestamp2;
      }

      public final TextureAtlasAllocator.GpuTextureHolder getGpuTextureHolder() {
         return this.gpuTextureHolder;
      }

      public final float getRatio() {
         return this.ratio;
      }

      public final float getRatioSecondary() {
         return this.ratioSecondary;
      }

      public final float getRatioFallback() {
         return this.ratioFallback;
      }

      public GpuTextureHolderHolder(TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder2, int count2, int countPrimary2, int countSecondary2, int countFallback2, int idx) {
         this.gpuTextureHolder = gpuTextureHolder2;
         this.count = count2;
         this.countPrimary = countPrimary2;
         this.countSecondary = countSecondary2;
         this.countFallback = countFallback2;
         this.ratio = (float)this.count / (float)idx;
         this.ratioPrimary = (float)this.countPrimary / (float)idx;
         this.ratioSecondary = (float)(this.count + this.countSecondary) / (float)idx;
         this.ratioFallback = (float)(this.countPrimary + this.countFallback) / (float)idx;
      }

      public final int getCount() {
         return this.count;
      }

      public final int getCountPrimary() {
         return this.countPrimary;
      }
   }

   public final static class SkylineAtlasPacker {
      public final int atlasWidth;
      public final int atlasHeight;
      public final ArrayList skylineX;
      public final ArrayList skylineY;
      public final ArrayList skylineWidth;

      public SkylineAtlasPacker(int atlasWidth2, int atlasHeight2) {
         this.atlasWidth = atlasWidth2;
         this.atlasHeight = atlasHeight2;
         this.skylineX = new ArrayList();
         this.skylineY = new ArrayList();
         this.skylineWidth = new ArrayList();
         this.reset();
      }

      public final void reset() {
         this.skylineX.clear();
         this.skylineY.clear();
         this.skylineWidth.clear();
         this.skylineX.add(0);
         this.skylineY.add(0);
         this.skylineWidth.add(this.atlasWidth);
      }

      private int findFitY(int idx, int offset, int step) {
         int index = ((Number)this.skylineX.get(idx)).intValue();
         if (index + offset > this.atlasWidth) {
            return -1;
         } else {
            int index2 = offset;
            int index3 = idx;

            int index4;
            for (index4 = 0; index2 > 0; index3++) {
               if (index3 >= this.skylineX.size()) {
                  return -1;
               }

               int index5 = ((Number)this.skylineY.get(index3)).intValue();
               index4 = Math.max(index4, index5);
               if (index4 + step > this.atlasHeight) {
                  return -1;
               }

               index2 -= ((Number)this.skylineWidth.get(index3)).intValue();
            }

            return index4;
         }
      }

      private void insertSkylineSegment(int idx, int offset, int step, int cursor) {
         this.skylineX.add(idx, offset);
         this.skylineY.add(idx, step);
         this.skylineWidth.add(idx, cursor);
         int index = idx + 1;

         while (index < this.skylineX.size()) {
            int index2 = ((Number)this.skylineX.get(index - 1)).intValue() + ((Number)this.skylineWidth.get(index - 1)).intValue();
            if (((Number)this.skylineX.get(index)).intValue() >= index2) {
               break;
            }

            int index3 = index2 - ((Number)this.skylineX.get(index)).intValue();
            ArrayList skylineX2 = this.skylineX;
            skylineX2.set(index, ((Number)skylineX2.get(index)).intValue() + index3);
            skylineX2 = this.skylineWidth;
            skylineX2.set(index, ((Number)skylineX2.get(index)).intValue() - index3);
            if (((Number)this.skylineWidth.get(index)).intValue() > 0) {
               break;
            }

            this.skylineX.remove(index);
            this.skylineY.remove(index);
            Integer intVal = (Integer)this.skylineWidth.remove(index);
         }

         index = 0;

         while (index < this.skylineX.size() - 1) {
            if (Objects.equals(this.skylineY.get(index), this.skylineY.get(index + 1))) {
               ArrayList skylineWidth2 = this.skylineWidth;
               skylineWidth2.set(index, ((Number)skylineWidth2.get(index)).intValue() + ((Number)this.skylineWidth.get(index + 1)).intValue());
               this.skylineX.remove(index + 1);
               this.skylineY.remove(index + 1);
               Integer intVal2 = (Integer)this.skylineWidth.remove(index + 1);
            } else {
               Integer.valueOf(index++);
            }
         }
      }

      public final Pair allocate(int idx, int offset) {
         int index = -1;
         int MAX_VALUE = Integer.MAX_VALUE;
         int MAX_VALUE2 = Integer.MAX_VALUE;
         int index2 = 0;

         for (int i = this.skylineX.size(); index2 < i; index2++) {
            int index3 = this.findFitY(index2, idx, offset);
            if (index3 >= 0 && (index3 < MAX_VALUE || index3 == MAX_VALUE && ((Number)this.skylineWidth.get(index2)).intValue() < MAX_VALUE2)) {
               index = index2;
               MAX_VALUE = index3;
               MAX_VALUE2 = ((Number)this.skylineWidth.get(index2)).intValue();
            }
         }

         if (index < 0) {
            return null;
         } else {
            index2 = ((Number)this.skylineX.get(index)).intValue();
            this.insertSkylineSegment(index, index2, MAX_VALUE + offset, idx);
            return TuplesKt.to(index2, MAX_VALUE);
         }
      }
   }

   public TextureAtlasAllocator(String str) {
      this(str, 0, 0, 6, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
