package zip.nebula.client.network.packet;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.Instant;
import zip.nebula.client.util.io.BinaryCodec;
import zip.nebula.client.util.kotlin.KotlinResultUtils;

/** Consolidated ModerationPackets family. */
public final class ModerationPackets {
    private ModerationPackets() {}

    public static final class BanwavePacket extends InboundPacket {
        public static final short PACKET_ID = 8214;

        public BanwavePacket() {
            super(null);
        }

        public static BanwavePacket decode(ByteBuffer byteBuffer) {
            return new BanwavePacket();
        }

        @Override
        public byte[] encodePayload() {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            BinaryCodec.writeShort(out, this.getPacketId());
            return out.toByteArray();
        }

        @Override
        public short getPacketId() {
            return PACKET_ID;
        }
    }

    public static final class ForceDisconnectPacket extends InboundPacket {
       public static final ForceDisconnectPacket.Companion COMPANION = new ForceDisconnectPacket.Companion(null);
       public final String reason;
       public final String requiresModule;
       public final short code;

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.reason);
          BinaryCodec.writeString(byteArrayOutputStream, this.requiresModule);
          return byteArrayOutputStream.toByteArray();
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       public ForceDisconnectPacket(String reason2, String requiresModule2) {
          super(null);
          this.reason = reason2;
          this.requiresModule = requiresModule2;
          this.code = 8194;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof ForceDisconnectPacket)) {
             return false;
          } else {
             ForceDisconnectPacket forceDisconnectPacket = (ForceDisconnectPacket)other;
             return (Objects.equals(this.reason, forceDisconnectPacket.reason)) && (Objects.equals(this.requiresModule, forceDisconnectPacket.requiresModule));
          }
       }

       @Override
       public String toString() {
          return "ForceDisconnectPacket(reason=" + this.reason + ", requiresModule=" + this.requiresModule + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.reason.hashCode();
          return idx * 31 + this.requiresModule.hashCode();
       }

       public static final class Companion {
          public final ForceDisconnectPacket resolveForceDisconnect(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             String text = BinaryCodec.readString(byteBuffer);
             return new ForceDisconnectPacket(str, text);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }

          public Companion() {
          }
       }
    }

    public static final class FailsafeTriggeredPacket extends OutboundPacket {
       public static final FailsafeTriggeredPacket.Companion COMPANION = new FailsafeTriggeredPacket.Companion(null);
       public final String failSafeType;
       public final Instant failSafeTriggered;
       public final String extraData;
       public final short code;

       public FailsafeTriggeredPacket(String failSafeType2, Instant failSafeTriggered2, String extraData2) {
          super(null);
          this.failSafeType = failSafeType2;
          this.failSafeTriggered = failSafeTriggered2;
          this.extraData = extraData2;
          this.code = 4103;
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.failSafeType);
          BinaryCodec.writeString(byteArrayOutputStream, this.failSafeTriggered.toString());
          BinaryCodec.writeString(byteArrayOutputStream, this.extraData);
          return byteArrayOutputStream.toByteArray();
       }

       @Override
       public String toString() {
          String extraData2 = this.extraData;
          Instant failSafeTriggered2 = this.failSafeTriggered;
          String failSafeType2 = this.failSafeType;
          return "FailsafeTriggeredPacket(failSafeType=" + failSafeType2 + ", failSafeTriggered=" + failSafeTriggered2 + ", extraData=" + extraData2 + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.failSafeType.hashCode();
          idx = idx * 31 + this.failSafeTriggered.hashCode();
          return idx * 31 + this.extraData.hashCode();
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof FailsafeTriggeredPacket)) {
             return false;
          } else {
             FailsafeTriggeredPacket failsafeTriggeredPacket = (FailsafeTriggeredPacket)other;
             if (!Objects.equals(this.failSafeType, failsafeTriggeredPacket.failSafeType)) {
                return false;
             } else {
                return (Objects.equals(this.failSafeTriggered, failsafeTriggeredPacket.failSafeTriggered)) && (Objects.equals(this.extraData, failsafeTriggeredPacket.extraData));
             }
          }
       }

       public static final class Companion {
          public Companion() {
          }

          public final FailsafeTriggeredPacket parseFailsafeTriggered(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             Instant instant = Instant.Companion.parse(BinaryCodec.readString(byteBuffer));
             String text = BinaryCodec.readString(byteBuffer);
             return new FailsafeTriggeredPacket(str, instant, text);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }

    public static final class LoadFailsafeReactionsPacket extends InboundPacket {
       public static final LoadFailsafeReactionsPacket.Companion COMPANION = new LoadFailsafeReactionsPacket.Companion(null);
       public final List recordings;
       public final short code;

       public LoadFailsafeReactionsPacket(List recordings2) {
          super(null);
          this.recordings = recordings2;
          this.code = 8215;
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       @Override
       public byte[] encodePayload() {
          try {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeInt(byteArrayOutputStream, this.recordings.size());

          for (byte[] byteVals : ((Iterable<byte[]>)(this.recordings))) {
             BinaryCodec.writeInt(byteArrayOutputStream, byteVals.length);
             byteArrayOutputStream.write(byteVals);
          }

          return byteArrayOutputStream.toByteArray();

          } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
       }

       @Override
       public String toString() {
          return "LoadFailsafeReactionsPacket(recordings=" + this.recordings + ")";
       }

       @Override
       public int hashCode() {
          return this.recordings.hashCode();
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof LoadFailsafeReactionsPacket)) {
             return false;
          } else {
             LoadFailsafeReactionsPacket loadFailsafeReactionsPacket = (LoadFailsafeReactionsPacket)other;
             return Objects.equals(this.recordings, loadFailsafeReactionsPacket.recordings);
          }
       }

       public static final class Companion {
          public Companion() {
          }

          public final LoadFailsafeReactionsPacket findLoadFailsafe(ByteBuffer byteBuffer) {
             int intVal = byteBuffer.getInt();
             ArrayList list = new ArrayList(intVal);

             for (int i = 0; i < intVal; i++) {
                int intValue = byteBuffer.getInt();
                byte[] byteVals = new byte[intValue];
                byteBuffer.get(byteVals);
                list.add(byteVals);
             }

             List list2 = list;
             return new LoadFailsafeReactionsPacket(list2);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }
}
