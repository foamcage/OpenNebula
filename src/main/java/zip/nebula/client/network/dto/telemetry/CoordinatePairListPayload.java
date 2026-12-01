package zip.nebula.client.network.dto.telemetry;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.network.packet.BinaryPacketCodec;
import zip.nebula.client.util.io.BinaryCodec;

public final class CoordinatePairListPayload {
   public static final CoordinatePairListPayload.Companion COMPANION = new CoordinatePairListPayload.Companion(null);
   public final List entries;

   public CoordinatePairListPayload(List entries2) {
      this.entries = entries2;
   }

   public final List getEntries() {
      return this.entries;
   }

   public static final class Companion {

      public Companion() {
      }

      public final CoordinatePairListPayload decode(byte[] byteVals) {
         ByteBuffer byteBuffer = BinaryPacketCodec.resolveByteBuffer(byteVals);
         int idx = BinaryCodec.readInt(byteBuffer);
         ArrayList list = new ArrayList(idx);

         for (int i = 0; i < idx; i++) {
            list.add(new CoordinatePairListPayload.SplitListsPair(CoordinatePairListPayload.IntTripletListCodec.readTripletList(byteBuffer), CoordinatePairListPayload.IntTripletListCodec.readTripletList(byteBuffer)));
         }

         List list2 = list;
         return new CoordinatePairListPayload(list2);
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }



      static {
      }
   }

   public final static class IntTripletListCodec {
      private static final List readTripletListInternal(ByteBuffer byteBuffer) {
         int idx = BinaryCodec.readInt(byteBuffer);
         ArrayList list = new ArrayList(idx);

         for (int i = 0; i < idx; i++) {
            Integer[] intVals = new Integer[]{
               BinaryCodec.readInt(byteBuffer), BinaryCodec.readInt(byteBuffer), BinaryCodec.readInt(byteBuffer)
            };
            list.add(CollectionsKt.listOf(intVals));
         }

         return list;
      }

      public static final List readTripletList(ByteBuffer byteBuffer) {
         return readTripletListInternal(byteBuffer);
      }
   }

   public final static class SplitListsPair {
      public final List items;
      public final List primaryItems;

      public SplitListsPair(List items2, List primaryItems2) {
         this.items = items2;
         this.primaryItems = primaryItems2;
      }

      public final List getItems() {
         return this.items;
      }

      public final List getPrimaryItems() {
         return this.primaryItems;
      }
   }
}
