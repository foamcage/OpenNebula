package zip.nebula.client.network.packet;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.json.Json;
import zip.nebula.client.network.dto.feature.CosmeticDTO;
import zip.nebula.client.util.io.BinaryCodec;

/** Consolidated CosmeticPackets family. */
public final class CosmeticPackets {
    private CosmeticPackets() {}

    public static final class AllCosmeticsPacket extends InboundPacket {
       public static final AllCosmeticsPacket.Companion COMPANION = new AllCosmeticsPacket.Companion(null);
       public final List cosmetics;
       public final short code;

       public final List getCosmetics() {
          return this.cosmetics;
       }

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          Json Default = Json.Default;
          List cosmetics2 = this.cosmetics;
          Default.getSerializersModule();
          String str = Default.encodeToString(new ArrayListSerializer(CosmeticDTO.Companion.serializer()), cosmetics2);
          BinaryCodec.writeString(byteArrayOutputStream, str);
          return byteArrayOutputStream.toByteArray();
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       public AllCosmeticsPacket(List cosmetics2) {
          super(null);
          this.cosmetics = cosmetics2;
          this.code = 8195;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof AllCosmeticsPacket)) {
             return false;
          } else {
             AllCosmeticsPacket allCosmeticsPacket = (AllCosmeticsPacket)other;
             return Objects.equals(this.cosmetics, allCosmeticsPacket.cosmetics);
          }
       }

       @Override
       public String toString() {
          return "AllCosmeticsPacket(cosmetics=" + this.cosmetics + ")";
       }

       @Override
       public int hashCode() {
          return this.cosmetics.hashCode();
       }

       public static final class Companion {
          public final AllCosmeticsPacket resolveAllCosmetics(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             Json Default = Json.Default;
             Default.getSerializersModule();
             List list = (List)Default.decodeFromString(new ArrayListSerializer(CosmeticDTO.Companion.serializer()), str);
             return new AllCosmeticsPacket(list);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }

          public Companion() {
          }
       }
    }

    public static final class CosmeticUpdatePacket extends InboundPacket {
       public static final CosmeticUpdatePacket.Companion COMPANION = new CosmeticUpdatePacket.Companion(null);
       public final CosmeticDTO cosmetic;
       public final boolean deleted;
       public final short code;

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          Json Default = Json.Default;
          CosmeticDTO cosmetic2 = this.cosmetic;
          Default.getSerializersModule();
          String str = Default.encodeToString(CosmeticDTO.Companion.serializer(), cosmetic2);
          BinaryCodec.writeString(byteArrayOutputStream, str);
          BinaryCodec.writeBoolean(byteArrayOutputStream, this.deleted);
          return byteArrayOutputStream.toByteArray();
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       public CosmeticUpdatePacket(CosmeticDTO cosmetic2, boolean deleted2) {
          super(null);
          this.cosmetic = cosmetic2;
          this.deleted = deleted2;
          this.code = 8196;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof CosmeticUpdatePacket)) {
             return false;
          } else {
             CosmeticUpdatePacket cosmeticUpdatePacket = (CosmeticUpdatePacket)other;
             return (Objects.equals(this.cosmetic, cosmeticUpdatePacket.cosmetic)) && (this.deleted == cosmeticUpdatePacket.deleted);
          }
       }

       @Override
       public String toString() {
          return "CosmeticUpdatePacket(cosmetic=" + this.cosmetic + ", deleted=" + this.deleted + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.cosmetic.hashCode();
          return idx * 31 + Boolean.hashCode(this.deleted);
       }

       public final boolean isDeleted() {
          return this.deleted;
       }

       public final CosmeticDTO getCosmetic() {
          return this.cosmetic;
       }

       public static final class Companion {
          public final CosmeticUpdatePacket resolveCosmeticUpdate(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             Json Default = Json.Default;
             Default.getSerializersModule();
             CosmeticDTO cosmeticDTO = (CosmeticDTO)Default.decodeFromString(CosmeticDTO.Companion.serializer(), str);
             boolean flag = BinaryCodec.readBoolean(byteBuffer);
             return new CosmeticUpdatePacket(cosmeticDTO, flag);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }

          public Companion() {
          }
       }
    }

    public static final class RequestCosmeticsPacket extends OutboundPacket {
       public static final RequestCosmeticsPacket.Companion COMPANION = new RequestCosmeticsPacket.Companion(null);
       public final short empty;
       public final short code;

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeShort(byteArrayOutputStream, this.empty);
          return byteArrayOutputStream.toByteArray();
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       public RequestCosmeticsPacket() {
          this((short)0, 1, null);
       }

       public RequestCosmeticsPacket(short shortVal, int idx, DefaultConstructorMarker defaultMarker) {
          if ((idx & 1) != 0) {
             shortVal = 0;
          }

          this(shortVal);
       }

       public RequestCosmeticsPacket(short empty2) {
          super(null);
          this.empty = empty2;
          this.code = 4112;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof RequestCosmeticsPacket)) {
             return false;
          } else {
             RequestCosmeticsPacket requestCosmeticsPacket = (RequestCosmeticsPacket)other;
             return this.empty == requestCosmeticsPacket.empty;
          }
       }

       @Override
       public String toString() {
          return "RequestCosmeticsPacket(empty=" + this.empty + ")";
       }

       @Override
       public int hashCode() {
          return Short.hashCode(this.empty);
       }

       public static final class Companion {
          public final RequestCosmeticsPacket resolveRequestCosmetics(ByteBuffer byteBuffer) {
             short mask = BinaryCodec.readShort(byteBuffer);
             return new RequestCosmeticsPacket(mask);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }

          public Companion() {
          }
       }
    }
}
