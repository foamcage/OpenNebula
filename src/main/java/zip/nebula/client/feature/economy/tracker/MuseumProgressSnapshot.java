package zip.nebula.client.feature.economy.tracker;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import zip.nebula.client.network.packet.BinaryPacketCodec;
import zip.nebula.client.util.io.BinaryCodec;

import zip.nebula.client.feature.economy.auction.AuctionListingSummary;
public final class MuseumProgressSnapshot {
   public static final MuseumProgressSnapshot.Companion COMPANION = new MuseumProgressSnapshot.Companion(null);
   public final List items;
   public final Map lookupMap;

   public MuseumProgressSnapshot(List items2, Map lookupMap2) {
      this.items = items2;
      this.lookupMap = lookupMap2;
   }

   public final List getItems() {
      return this.items;
   }

   public final Map getLookupMap() {
      return this.lookupMap;
   }

   public static final class Companion {
      public Companion() {
      }

      public final MuseumProgressSnapshot computeMuseumProgressSnapshot(byte[] byteVals) {
         ByteBuffer byteBuffer = BinaryPacketCodec.resolveByteBuffer(byteVals);
         int idx = BinaryPacketCodec.resolveCount(byteBuffer);
         ArrayList list = new ArrayList(idx);

         for (int i = 0; i < idx; i++) {
            int index = BinaryPacketCodec.resolveCount(byteBuffer);
            String str = BinaryPacketCodec.createText(byteBuffer);
            ArrayList list2 = new ArrayList(index);

            for (int j = 0; j < index; j++) {
               String text = BinaryPacketCodec.createText(byteBuffer);
               String text2 = BinaryPacketCodec.createText(byteBuffer);
               CharSequence text3 = BinaryPacketCodec.createText(byteBuffer);
               CharSequence text4;
               if (text3.length() == 0) {
                  String text5 = text2;
                  String text6 = text;
                  Object obj = null;
                  text = text6;
                  text2 = text5;
                  text4 = (CharSequence)obj;
               } else {
                  text4 = text3;
               }

               String text7 = (String)text4;
               long val = BinaryCodec.readLong(byteBuffer);
               String text8 = text7;
               String text9 = text2;
               String text10 = text;
               list2.add(new AuctionListingSummary(text10, text9, text8, val));
            }

            List list3 = list2;
            long val2 = BinaryCodec.readLong(byteBuffer);
            List list4 = BinaryPacketCodec.resolveItems(byteBuffer);
            int index2 = BinaryCodec.readInt(byteBuffer);
            long val3 = val2;
            List list5 = list3;
            list.add(new MuseumDonationEntry(str, list5, val3, index2, list4));
         }

         List list6 = list;
         Iterable intRange = new IntRange(1, BinaryPacketCodec.resolveCount(byteBuffer));
         int index3 = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(intRange, 10)), 16);
         Map map = new LinkedHashMap(index3);
         Iterator it = intRange.iterator();

         while (it.hasNext()) {
            int index4 = ((IntIterator)it).nextInt();
            Pair pair = TuplesKt.to(BinaryPacketCodec.createText(byteBuffer), BinaryCodec.readInt(byteBuffer));
            map.put(pair.getFirst(), pair.getSecond());
         }

         return new MuseumProgressSnapshot(list6, map);
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
