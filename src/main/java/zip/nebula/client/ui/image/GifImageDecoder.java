package zip.nebula.client.ui.image;

import androidx.compose.ui.unit.IntRect;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;
import kotlin.collections.ArraysKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlin.text.Charsets;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
public final class GifImageDecoder implements AnimatedImageDecoder {
   public static final GifImageDecoder.Companion COMPANION = new GifImageDecoder.Companion(null);
   public final byte[] flagByteArray;
   public final int count;
   public final int primaryCount;
   public final int secondaryCount;
   public final int alternateCount;
   public int[] countArray;
   public final ArrayList entries;
   public int fallbackCount;
   public int[] primaryCountArray;
   public byte[] primaryFlagByteArray;
   public byte[] secondaryFlagByteArray;
   public final int[] secondaryCountArray;
   public final int[] alternateCountArray;
   public static final int[] COUNT_ARRAY;
   public static final int[] PRIMARY_COUNT_ARRAY;
   public static final int[] SECONDARY_COUNT_ARRAY;

   private int resolveCount(int idx) {
      return idx < this.flagByteArray.length ? this.flagByteArray[idx] & 0xFF : 0;
   }

   @Override
   public int getHeight() {
      return this.primaryCount;
   }

   private void processTarget(GifImageDecoder.StateData stateData, int[] idxs) {
      int idx = 0;
      idx = stateData.getCount() + 9;
      int index = this.resolveCount(idx);
      idx++;
      int[] idxs2;
      if ((index & 128) != 0) {
         int[] idxs3 = this.resolveCount(idx, index & 7);
         idx += idxs3.length * 3;
         idxs2 = idxs3;
      } else {
         idxs2 = this.countArray;
         if (this.countArray == null) {
            idxs2 = SECONDARY_COUNT_ARRAY;
         }
      }

      int[] idxs4 = idxs2;
      boolean flag = (index & 64) != 0;
      int index2 = this.resolveCount(idx);
      int index3 = stateData.getInternalCount() * stateData.getDirectCount();
      if (this.primaryFlagByteArray.length < index3) {
         this.primaryFlagByteArray = new byte[index3];
      }

      int index4 = this.resolveCount(index2, this.resolveCountAlternate(idx + 1), index3);
      int alternateCount2 = stateData.getAlternateCount();
      int length = idxs4.length;
      int index5 = RangesKt.coerceIn(this.getWidth() - stateData.getFallbackCount(), 0, stateData.getInternalCount());
      int index6 = 0;
      int index7 = 0;

      for (int i = flag ? 4 : 1; index7 < i; index7++) {
         int index8 = flag ? COUNT_ARRAY[index7] : 0;
         int index9 = flag ? PRIMARY_COUNT_ARRAY[index7] : 1;

         for (int j = index8; j < stateData.getDirectCount(); j += index9) {
            if (index6 >= index4) {
               return;
            }

            int index10 = stateData.getExtendedCount() + j;
            if (index10 < this.getHeight()) {
               int index11 = index10 * this.getWidth() + stateData.getFallbackCount();
               int index12 = Math.min(index5, index4 - index6);

               for (int k = 0; k < index12; k++) {
                  int index13 = this.primaryFlagByteArray[index6 + k] & 255;
                  if (index13 != alternateCount2 && index13 < length) {
                     idxs[index11 + k] = idxs4[index13];
                  }
               }
            }

            index6 += stateData.getInternalCount();
         }
      }
   }

   private int[] resolveCount(int idx, int offset) {
      int index = 2 << offset;
      int index2 = 0;

      int[] idxs;
      for (idxs = new int[index]; index2 < index; index2++) {
         int index3 = idx + index2 * 3;
         idxs[index2] = index3 + 2 >= this.flagByteArray.length
            ? -16777216
            : 0xFF000000 | this.resolveCount(index3) << 16 | this.resolveCount(index3 + 1) << 8 | this.resolveCount(index3 + 2);
      }

      return idxs;
   }

   private void processTargetPrimary(GifImageDecoder.StateData stateData, int[] idxs) {
      switch (stateData.getSecondaryCount()) {
         case 2:
            GifImageDecoder gifImageDecoder = this;
            boolean flag = false;
            int idx = RangesKt.coerceAtMost(stateData.getFallbackCount(), this.getWidth());
            int index = RangesKt.coerceAtMost(stateData.getFallbackCount() + stateData.getInternalCount(), this.getWidth());
            if (index > idx) {
               int extendedCount = stateData.getExtendedCount();

               for (int i = RangesKt.coerceAtMost(stateData.getExtendedCount() + stateData.getDirectCount(), this.getHeight()); extendedCount < i; extendedCount++) {
                  int index2 = extendedCount * gifImageDecoder.getWidth();
                  ArraysKt.fill(idxs, 0, index2 + idx, index2 + index);
               }
            }
            break;
         case 3:
            if (this.primaryCountArray == null) {
               return;
            }

            int[] primaryCountArray2 = this.primaryCountArray;
            int index3 = 0;
            GifImageDecoder gifImageDecoder2 = this;
            boolean matched = false;
            int index4 = RangesKt.coerceAtMost(stateData.getFallbackCount(), this.getWidth());
            int index5 = RangesKt.coerceAtMost(stateData.getFallbackCount() + stateData.getInternalCount(), this.getWidth());
            if (index5 > index4) {
               int extendedCount2 = stateData.getExtendedCount();

               for (int j = RangesKt.coerceAtMost(stateData.getExtendedCount() + stateData.getDirectCount(), this.getHeight()); extendedCount2 < j; extendedCount2++) {
                  int index6 = extendedCount2 * gifImageDecoder2.getWidth();
                  ArraysKt.copyInto(primaryCountArray2, idxs, index6 + index4, index3, index3 + index5 - index4);
                  index3 += index5 - index4;
               }
            }
      }
   }

   @Override
   public int decodeNextFrame(int[] idxs) {
      if (this.fallbackCount >= 0) {
         this.processTargetPrimary((GifImageDecoder.StateData)this.entries.get(this.fallbackCount), idxs);
      }

      this.fallbackCount = this.fallbackCount + 1 < this.entries.size() ? this.fallbackCount + 1 : 0;
      if (this.fallbackCount == 0) {
         KotlinReflectBridge.ArraysKt_fill$default_2(idxs, 0, 0, 0, 6, null);
      }

      GifImageDecoder.StateData stateData = (GifImageDecoder.StateData)this.entries.get(this.fallbackCount);
      if (stateData.getSecondaryCount() == 3) {
         this.processTargetSecondary(stateData, idxs);
      }

      this.processTarget(stateData, idxs);
      return stateData.getPrimaryCount();
   }

   private int resolveCountPrimary(int idx) {
      return this.resolveCount(idx) | this.resolveCount(idx + 1) << 8;
   }

   private int resolveCountSecondary(int idx) {
      int index = idx;

      while (index < this.flagByteArray.length) {
         int index2 = this.resolveCount(index);
         index += 1 + index2;
         if (index2 == 0) {
            return index;
         }
      }

      return this.flagByteArray.length + 1;
   }

   private void processTargetSecondary(GifImageDecoder.StateData stateData, int[] idxs) {
      int[] idxs2;
      label32: {
         int idx = stateData.getInternalCount() * stateData.getDirectCount();
         if (this.primaryCountArray != null) {
            int[] primaryCountArray2 = this.primaryCountArray;
            idxs2 = primaryCountArray2.length >= idx ? primaryCountArray2 : null;
            if ((primaryCountArray2.length >= idx ? primaryCountArray2 : null) != null) {
               break label32;
            }
         }

         int[] idxs3 = new int[idx];
         this.primaryCountArray = idxs3;
         idxs2 = idxs3;
      }

      int[] idxs4 = idxs2;
      int index = 0;
      int index2 = RangesKt.coerceAtMost(stateData.getFallbackCount(), this.getWidth());
      int index3 = RangesKt.coerceAtMost(stateData.getFallbackCount() + stateData.getInternalCount(), this.getWidth());
      if (index3 > index2) {
         int extendedCount = stateData.getExtendedCount();

         for (int i = RangesKt.coerceAtMost(stateData.getExtendedCount() + stateData.getDirectCount(), this.getHeight()); extendedCount < i; extendedCount++) {
            int index4 = extendedCount * this.getWidth();
            ArraysKt.copyInto(idxs, idxs4, index, index4 + index2, index4 + index3);
            index += index3 - index2;
         }
      }
   }

   @Override
   public IntRect getFrameBounds(int idx) {
      GifImageDecoder.StateData stateData = (GifImageDecoder.StateData)this.entries.get(idx);
      if (idx <= 0) {
         return new IntRect(0, 0, this.getWidth(), this.getHeight());
      } else {
         GifImageDecoder.StateData stateData2 = (GifImageDecoder.StateData)this.entries.get(idx - 1);
         return stateData2.getSecondaryCount() != 2 && stateData2.getSecondaryCount() != 3
            ? ImagePixelBlender.clampRect(
               stateData.getFallbackCount(),
               stateData.getExtendedCount(),
               stateData.getFallbackCount() + stateData.getInternalCount(),
               stateData.getExtendedCount() + stateData.getDirectCount(),
               this.getWidth(),
               this.getHeight()
            )
            : ImagePixelBlender.clampRect(
               Math.min(stateData.getFallbackCount(), stateData2.getFallbackCount()),
               Math.min(stateData.getExtendedCount(), stateData2.getExtendedCount()),
               Math.max(stateData.getFallbackCount() + stateData.getInternalCount(), stateData2.getFallbackCount() + stateData2.getInternalCount()),
               Math.max(stateData.getExtendedCount() + stateData.getDirectCount(), stateData2.getExtendedCount() + stateData2.getDirectCount()),
               this.getWidth(),
               this.getHeight()
            );
      }
   }

   private int resolveCount(int idx, int offset, int step) {
      if (!(1 <= idx) || (idx >= 12)) {
         return 0;
      } else {
         int index = 1 << idx;
         int index2 = index + 1;
         byte[] primaryFlagByteArray2 = this.primaryFlagByteArray;
         int index3 = idx + 1;
         int index4 = (1 << index3) - 1;
         int index5 = index + 2;
         int index6 = -1;
         int index7 = 0;
         int index8 = 0;
         int index9 = 0;
         int index10 = 0;
         int index11 = 0;

         while (index11 < step) {
            while (index9 < index3) {
               if (index10 >= offset) {
                  return index11;
               }

               index8 |= (this.secondaryFlagByteArray[index10++] & 255) << index9;
               index9 += 8;
            }

            int index12 = index8 & index4;
            index8 >>>= index3;
            index9 -= index3;
            if (index12 != index) {
               if (index12 == index2 || index12 > index5) {
                  return index11;
               }

               int index13 = index11;
               int index14 = 0;
               if (index12 < index) {
                  primaryFlagByteArray2[index11++] = (byte)index12;
                  index14 = 1;
               } else {
                  if (index6 < 0) {
                     return index11;
                  }

                  boolean flag = index12 < index5;
                  int index15 = flag ? this.secondaryCountArray[index12] : index6;
                  int index16 = flag ? this.alternateCountArray[index12] : index7;
                  int index17 = Math.min(index11 + index16, step);
                  if (index17 - index11 > 12) {
                     System.arraycopy(primaryFlagByteArray2, index15, primaryFlagByteArray2, index11, index17 - index11);
                     index11 = index17;
                  } else {
                     int index18 = index15;

                     while (index11 < index17) {
                        primaryFlagByteArray2[index11++] = primaryFlagByteArray2[index18++];
                     }
                  }

                  if (!flag && index11 < step) {
                     primaryFlagByteArray2[index11++] = primaryFlagByteArray2[index6];
                  }

                  index14 = flag ? index16 : index16 + 1;
               }

               if (index6 >= 0 && index5 < 4096) {
                  this.secondaryCountArray[index5] = index6;
                  this.alternateCountArray[index5] = index7 + 1;
                  index5++;
                  if ((index5 & index4) == 0 && index5 < 4096) {
                     index3++;
                     index4 += index5;
                  }
               }

               index6 = index13;
               index7 = index14;
            } else {
               index3 = idx + 1;
               index4 = (1 << index3) - 1;
               index5 = index + 2;
               index6 = -1;
            }
         }

         return index11;
      }
   }

   @Override
   public int getLoopCount() {
      return this.secondaryCount;
   }

   public GifImageDecoder(byte[] flagByteArray2) {
      this.flagByteArray = flagByteArray2;
      this.entries = new ArrayList();
      this.fallbackCount = -1;
      this.primaryFlagByteArray = new byte[0];
      this.secondaryFlagByteArray = new byte[0];
      this.secondaryCountArray = new int[4096];
      this.alternateCountArray = new int[4096];
      this.count = this.resolveCountPrimary(6);
      this.primaryCount = this.resolveCountPrimary(8);
      int idx = this.resolveCount(10);
      int index = 0;
      index = 13;
      GifImageDecoder gifImageDecoder = this;
      int[] idxs;
      if ((idx & 128) != 0) {
         int[] idxs2 = this.resolveCount(index, idx & 7);
         index += idxs2.length * 3;
         gifImageDecoder = this;
         idxs = idxs2;
      } else {
         idxs = null;
      }

      gifImageDecoder.countArray = idxs;
      int index2 = -1;
      int index3 = 0;
      int index4 = 0;
      int index5 = -1;

      label83:
      while (index < this.flagByteArray.length) {
         switch (this.resolveCount(index)) {
            case 33:
               int index6 = this.resolveCount(index + 1);
               index += 2;
               if (index6 == 249 && this.resolveCount(index) >= 4) {
                  int index7 = this.resolveCount(index + 1);
                  index4 = index7 >> 2 & 7;
                  index3 = this.resolveCountPrimary(index + 2) * 10;
                  index5 = (index7 & 1) != 0 ? this.resolveCount(index + 4) : -1;
               } else if (index6 == 255 && this.resolveCount(index) == 11) {
                  String str = new String(this.flagByteArray, index + 1, 11, Charsets.US_ASCII);
                  if (Objects.equals(str, "NETSCAPE2.0") || Objects.equals(str, "ANIMEXTS1.0")) {
                     int index8 = index + 12;
                     if (index8 + 3 < this.flagByteArray.length && this.resolveCount(index8) >= 3 && this.resolveCount(index8 + 1) == 1) {
                        index2 = this.resolveCountPrimary(index8 + 2);
                     }
                  }
               }

               index = this.resolveCountSecondary(index);
               break;
            case 44:
               GifImageDecoder.StateData stateData = new GifImageDecoder.StateData(index, ImageDecoderRegistry.INSTANCE.resolveCount(index3), index4, index5);
               stateData.setFallbackCount(this.resolveCountPrimary(index + 1));
               stateData.setExtendedCount(this.resolveCountPrimary(index + 3));
               stateData.setInternalCount(this.resolveCountPrimary(index + 5));
               stateData.setDirectCount(this.resolveCountPrimary(index + 7));
               int index9 = this.resolveCount(index + 9);
               index += 10;
               if ((index9 & 128) != 0) {
                  index += 3 * (2 << (index9 & 7));
               }

               index = this.resolveCountSecondary(index + 1);
               if (index <= this.flagByteArray.length) {
                  this.entries.add(stateData);
                  index3 = 0;
                  index4 = 0;
                  index5 = -1;
                  break;
               }
            case 59:
            default:
               break label83;
         }
      }

      if (this.entries.isEmpty()) {
         String text = "GIF has no frames";
         throw new IllegalArgumentException(text.toString());
      } else {
         this.alternateCount = this.entries.size();
         this.secondaryCount = index2 < 0 ? 1 : (index2 == 0 ? 0 : index2 + 1);
      }
   }

   static {
      int[] idxs = new int[]{0, 4, 2, 1};
      COUNT_ARRAY = idxs;
      idxs = new int[]{8, 8, 4, 2};
      PRIMARY_COUNT_ARRAY = idxs;
      int idx = 0;

      int[] idxs2;
      for (idxs2 = new int[256]; idx < 256; idx++) {
         idxs2[idx] = 0xFF000000 | idx << 16 | idx << 8 | idx;
      }

      SECONDARY_COUNT_ARRAY = idxs2;
   }

   @Override
   public int getFrameCount() {
      return this.alternateCount;
   }

   @Override
   public int getWidth() {
      return this.count;
   }

   private int resolveCountAlternate(int idx) {
      int index = idx;
      int index2 = 0;

      while (index < this.flagByteArray.length) {
         int index3 = this.resolveCount(index);
         if (index3 == 0) {
            break;
         }

         int index4 = Math.min(index + 1 + index3, this.flagByteArray.length);
         int index5 = index4 - index - 1;
         if (this.secondaryFlagByteArray.length < index2 + index5) {
            this.secondaryFlagByteArray = Arrays.copyOf(this.secondaryFlagByteArray, Math.max(this.secondaryFlagByteArray.length * 2, index2 + index5));
         }

         ArraysKt.copyInto(this.flagByteArray, this.secondaryFlagByteArray, index2, index + 1, index4);
         index2 += index5;
         index = index4;
      }

      return index2;
   }

   public static final class Companion {
      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public Companion() {
      }

      public final boolean isByte(byte[] byteVals) {
         return byteVals.length >= 13 && byteVals[0] == 71 && byteVals[1] == 73 && byteVals[2] == 70;
      }
   }

   public static final class StateData {
      public final int count;
      public final int primaryCount;
      public final int secondaryCount;
      public final int alternateCount;
      public int fallbackCount;
      public int extendedCount;
      public int internalCount;
      public int directCount;

      public StateData(int count2, int primaryCount2, int secondaryCount2, int alternateCount2) {
         this.count = count2;
         this.primaryCount = primaryCount2;
         this.secondaryCount = secondaryCount2;
         this.alternateCount = alternateCount2;
      }

      public final int getCount() {
         return this.count;
      }

      public final int getPrimaryCount() {
         return this.primaryCount;
      }

      public final int getSecondaryCount() {
         return this.secondaryCount;
      }

      public final int getAlternateCount() {
         return this.alternateCount;
      }

      public final int getFallbackCount() {
         return this.fallbackCount;
      }

      public final void setFallbackCount(int fallbackCount2) {
         this.fallbackCount = fallbackCount2;
      }

      public final int getExtendedCount() {
         return this.extendedCount;
      }

      public final void setExtendedCount(int extendedCount2) {
         this.extendedCount = extendedCount2;
      }

      public final int getInternalCount() {
         return this.internalCount;
      }

      public final void setInternalCount(int internalCount2) {
         this.internalCount = internalCount2;
      }

      public final int getDirectCount() {
         return this.directCount;
      }

      public final void setDirectCount(int directCount2) {
         this.directCount = directCount2;
      }
   }
}
