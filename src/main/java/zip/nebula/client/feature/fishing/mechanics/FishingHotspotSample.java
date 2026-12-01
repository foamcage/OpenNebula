package zip.nebula.client.feature.fishing.mechanics;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.network.packet.BinaryPacketCodec;
import zip.nebula.client.util.io.BinaryCodec;

public final class FishingHotspotSample {
   public static final FishingHotspotSample.Companion COMPANION;
   public final double threshold;
   public final double activeThreshold;
   public final double currentThreshold;
   public final double primaryThreshold;
   public final boolean active;
   public final List items;
   public static boolean currentActive;

   public FishingHotspotSample(double threshold2, double activeThreshold2, double currentThreshold2, double primaryThreshold2, boolean active2, List items2) {
      this.threshold = threshold2;
      this.activeThreshold = activeThreshold2;
      this.currentThreshold = currentThreshold2;
      this.primaryThreshold = primaryThreshold2;
      this.active = active2;
      this.items = items2;
   }

   public final double getThreshold() {
      return this.threshold;
   }

   public final double getActiveThreshold() {
      return this.activeThreshold;
   }

   public final double getCurrentThreshold() {
      return this.currentThreshold;
   }

   public final double getPrimaryThreshold() {
      return this.primaryThreshold;
   }

   public final boolean isActive() {
      return this.active;
   }

   public final List getItems() {
      return this.items;
   }

   static {
      if (!isCurrentActive()) {
         setCurrentActive(true);
      }

      COMPANION = new FishingHotspotSample.Companion(null);
   }

   public static void setCurrentActive(boolean flag) {
      currentActive = flag;
   }

   public static boolean isCurrentActive() {
      return currentActive;
   }


   public static final class Companion {
      public Companion() {
      }

      public final FishingHotspotSample resolveFishingHotspotSample(byte[] byteVals) {
         ByteBuffer byteBuffer = BinaryPacketCodec.resolveByteBuffer(byteVals);
         double value = BinaryCodec.readDouble(byteBuffer);
         double value2 = BinaryCodec.readDouble(byteBuffer);
         double value3 = BinaryCodec.readDouble(byteBuffer);
         double value4 = BinaryCodec.readDouble(byteBuffer);
         int idx = BinaryCodec.readInt(byteBuffer);
         boolean flag = BinaryCodec.readBoolean(byteBuffer);
         double value5 = value4;
         double value6 = value3;
         double value7 = value2;
         double value8 = value;
         ArrayList list = new ArrayList(idx);

         for (int i = 0; i < idx; i++) {
            Integer[] intVals = new Integer[]{
               BinaryCodec.readInt(byteBuffer), BinaryCodec.readInt(byteBuffer), BinaryCodec.readInt(byteBuffer)
            };
            list.add(CollectionsKt.listOf(intVals));
         }

         List list2 = list;
         return new FishingHotspotSample(value8, value7, value6, value5, flag, list2);
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
