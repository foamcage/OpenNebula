package zip.nebula.client.feature.farming.visitor;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.network.packet.BinaryPacketCodec;
import zip.nebula.client.util.io.BinaryCodec;

public final class VisitorOfferRequirements {
   public static final VisitorOfferRequirements.Companion COMPANION = new VisitorOfferRequirements.Companion(null);
   public final List items;
   public final List itemsPrimary;
   public static int count;

   public VisitorOfferRequirements(List items2, List itemsPrimary2) {
      this.items = items2;
      this.itemsPrimary = itemsPrimary2;
   }

   public final List getItems() {
      return this.items;
   }

   public final List getItemsPrimary() {
      return this.itemsPrimary;
   }

   public static void setCount(int idx) {
      count = idx;
   }

   public static int getCount() {
      return count;
   }


   public static final class Companion {
      public Companion() {
      }

      public final VisitorOfferRequirements computeVisitorOfferRequirements(byte[] byteVals) {
         ByteBuffer byteBuffer = BinaryPacketCodec.resolveByteBuffer(byteVals);
         int idx = BinaryPacketCodec.resolveCount(byteBuffer);
         ArrayList list = new ArrayList(idx);

         for (int i = 0; i < idx; i++) {
            list.add(new VisitorOfferRequirements.VisitorRequiredItem(BinaryPacketCodec.createText(byteBuffer), BinaryCodec.readDouble(byteBuffer)));
         }

         List list2 = list;
         idx = BinaryPacketCodec.resolveCount(byteBuffer);
         List list3 = list2;
         list = new ArrayList(idx);

         for (int j = 0; j < idx; j++) {
            list.add(BinaryCodec.readDouble(byteBuffer));
         }

         List list4 = list;
         return new VisitorOfferRequirements(list3, list4);
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public final static class VisitorRequiredItem {
      public final String label;
      public final double distance;

      public VisitorRequiredItem(String label2, double distance2) {
         this.label = label2;
         this.distance = distance2;
      }

      public final String getLabel() {
         return this.label;
      }

      public final double getDistance() {
         return this.distance;
      }
   }
}
