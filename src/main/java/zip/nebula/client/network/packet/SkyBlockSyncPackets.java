package zip.nebula.client.network.packet;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.json.Json;
import zip.nebula.client.network.dto.feature.AuctionInfo;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.io.BinaryCodec;
import zip.nebula.client.util.kotlin.KotlinStringUtils;

/** Consolidated SkyBlockSyncPackets family. */
public final class SkyBlockSyncPackets {
    private SkyBlockSyncPackets() {}

    public static final class AddServerStructurePacket extends OutboundPacket {
       public static final AddServerStructurePacket.Companion COMPANION = new AddServerStructurePacket.Companion(null);
       public final String serverId;
       public final String structureName;
       public final String coords;
       public final short shortVal;

       public AddServerStructurePacket(String serverId2, String structureName2, String coords2) {
          super(null);
          this.serverId = serverId2;
          this.structureName = structureName2;
          this.coords = coords2;
          this.shortVal = 4099;
       }

       @Override
       public short getPacketId() {
          return this.shortVal;
       }

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.serverId);
          BinaryCodec.writeString(byteArrayOutputStream, this.structureName);
          BinaryCodec.writeString(byteArrayOutputStream, this.coords);
          return byteArrayOutputStream.toByteArray();
       }

       @Override
       public String toString() {
          String coords2 = this.coords;
          String structureName2 = this.structureName;
          String serverId2 = this.serverId;
          return "AddServerStructurePacket(serverId=" + serverId2 + ", structureName=" + structureName2 + ", coords=" + coords2 + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.serverId.hashCode();
          idx = idx * 31 + this.structureName.hashCode();
          return idx * 31 + this.coords.hashCode();
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof AddServerStructurePacket)) {
             return false;
          } else {
             AddServerStructurePacket addServerStructurePacket = (AddServerStructurePacket)other;
             if (!Objects.equals(this.serverId, addServerStructurePacket.serverId)) {
                return false;
             } else {
                return (Objects.equals(this.structureName, addServerStructurePacket.structureName)) && (Objects.equals(this.coords, addServerStructurePacket.coords));
             }
          }
       }

       public static final class Companion {
          public Companion() {
          }

          public final AddServerStructurePacket resolveAddServerStructurePacket(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             String text = BinaryCodec.readString(byteBuffer);
             String text2 = BinaryCodec.readString(byteBuffer);
             return new AddServerStructurePacket(str, text, text2);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }

    public static final class GetServerStructuresPacket extends AbstractServerPacket {
       public static final GetServerStructuresPacket.Companion COMPANION = new GetServerStructuresPacket.Companion(null);
       public final String serverId;
       public final Map structures;
       public final short shortVal;

       public final Map getStructures() {
          return this.structures;
       }

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.serverId);
          BinaryCodec.writeString(
             byteArrayOutputStream,
             KotlinStringUtils.joinToString(this.structures.entrySet(), "||||", ((kotlin.jvm.functions.Function1) entry -> GetServerStructuresPacket.formatCharSequence((java.util.Map.Entry) entry)))
          );
          return byteArrayOutputStream.toByteArray();
       }

       public final String getServerId() {
          return this.serverId;
       }

       @Override
       public short getPacketId() {
          return this.shortVal;
       }

       public GetServerStructuresPacket(String serverId2, Map structures2) {
          super(null);
          this.serverId = serverId2;
          this.structures = structures2;
          this.shortVal = 12290;
       }

       public GetServerStructuresPacket(String str, Map map, int idx, DefaultConstructorMarker defaultMarker) {
          if ((idx & 2) != 0) {
             map = MapsKt.emptyMap();
          }

          this(str, map);
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof GetServerStructuresPacket)) {
             return false;
          } else {
             GetServerStructuresPacket getServerStructuresPacket = (GetServerStructuresPacket)other;
             return (Objects.equals(this.serverId, getServerStructuresPacket.serverId)) && (Objects.equals(this.structures, getServerStructuresPacket.structures));
          }
       }

       @Override
       public String toString() {
          return "GetServerStructuresPacket(serverId=" + this.serverId + ", structures=" + this.structures + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.serverId.hashCode();
          return idx * 31 + this.structures.hashCode();
       }

       public static final CharSequence formatCharSequence(Entry entry) {
          return entry.getKey() + ":" + entry.getValue();
       }

       public static final class Companion {
          public final GetServerStructuresPacket resolveGetServerStructuresPacket(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             String text = BinaryCodec.readString(byteBuffer);
             Map map;
             if (text.length() == 0) {
                map = MapsKt.emptyMap();
             } else {
                CharSequence text2 = text;
                String[] strs = new String[]{"||||"};
                Iterable iterable = KotlinStdlib.splitStrings(text2, strs, false, 0, 6);
                int idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16);
                Map map2 = new LinkedHashMap(idx);

                for (Object item : iterable) {
                   String text3 = (String)item;
                   CharSequence text4 = text3;
                   String[] strs2 = new String[]{":"};
                   List list = KotlinStdlib.splitStrings(text4, strs2, false, 0, 6);
                   Pair pair = TuplesKt.to(list.get(0), list.get(1));
                   map2.put(pair.getFirst(), pair.getSecond());
                }

                map = map2;
             }

             Map map3 = map;
             return new GetServerStructuresPacket(str, map3);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }

          public Companion() {
          }
       }

       public GetServerStructuresPacket(String str) {
          this(str, (java.util.Map) null, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
       }
    }

    public static final class AuctionInfoHintPacket extends OutboundPacket {
       public static final AuctionInfoHintPacket.Companion COMPANION = new AuctionInfoHintPacket.Companion(null);
       public final String username;
       public final short code;

       public AuctionInfoHintPacket(String username2) {
          super(null);
          this.username = username2;
          this.code = 4119;
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.username);
          return byteArrayOutputStream.toByteArray();
       }

       @Override
       public String toString() {
          return "AuctionInfoHintPacket(username=" + this.username + ")";
       }

       @Override
       public int hashCode() {
          return this.username.hashCode();
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof AuctionInfoHintPacket)) {
             return false;
          } else {
             AuctionInfoHintPacket auctionInfoHintPacket = (AuctionInfoHintPacket)other;
             return Objects.equals(this.username, auctionInfoHintPacket.username);
          }
       }

       public static final class Companion {
          public Companion() {
          }

          public final AuctionInfoHintPacket resolveAuctionInfo(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             return new AuctionInfoHintPacket(str);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }

    public static final class AuctionInfoPacket extends OutboundPacket {
       public static final AuctionInfoPacket.Companion COMPANION = new AuctionInfoPacket.Companion(null);
       public final List auctions;
       public final short code;

       public AuctionInfoPacket(List auctions2) {
          super(null);
          this.auctions = auctions2;
          this.code = 4118;
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          Json Default = Json.Default;
          List auctions2 = this.auctions;
          Default.getSerializersModule();
          String str = Default.encodeToString(new ArrayListSerializer(AuctionInfo.Companion.serializer()), auctions2);
          BinaryCodec.writeString(byteArrayOutputStream, str);
          return byteArrayOutputStream.toByteArray();
       }

       @Override
       public String toString() {
          return "AuctionInfoPacket(auctions=" + this.auctions + ")";
       }

       @Override
       public int hashCode() {
          return this.auctions.hashCode();
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof AuctionInfoPacket)) {
             return false;
          } else {
             AuctionInfoPacket auctionInfoPacket = (AuctionInfoPacket)other;
             return Objects.equals(this.auctions, auctionInfoPacket.auctions);
          }
       }

       public static final class Companion {
          public Companion() {
          }

          public final AuctionInfoPacket resolveAuctionInfo(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             Json Default = Json.Default;
             Default.getSerializersModule();
             List list = (List)Default.decodeFromString(new ArrayListSerializer(AuctionInfo.Companion.serializer()), str);
             return new AuctionInfoPacket(list);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }
}
