package zip.nebula.client.network.packet;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.io.BinaryCodec;

/** Consolidated TelemetryPackets family. */
public final class TelemetryPackets {
    private TelemetryPackets() {}

    public static final class HudStatsPacket extends InboundPacket {
       public static final HudStatsPacket.Companion COMPANION = new HudStatsPacket.Companion(null);
       public final String account;
       public final short code;

       public HudStatsPacket(String account2) {
          super(null);
          this.account = account2;
          this.code = 8201;
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.account);
          return byteArrayOutputStream.toByteArray();
       }

       @Override
       public String toString() {
          return "HudStatsPacket(account=" + this.account + ")";
       }

       @Override
       public int hashCode() {
          return this.account.hashCode();
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof HudStatsPacket)) {
             return false;
          } else {
             HudStatsPacket hudStatsPacket = (HudStatsPacket)other;
             return Objects.equals(this.account, hudStatsPacket.account);
          }
       }

       public static final class Companion {
          public Companion() {
          }

          public final HudStatsPacket resolveHudStats(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             return new HudStatsPacket(str);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }

    public static final class PositionTelemetryPayload {
       public final byte flagByte;
       public final String text;
       public final double distance;
       public final double primaryDistance;
       public final double secondaryDistance;
       public final boolean enabled;

       public PositionTelemetryPayload(byte flagByte2, String text2, double distance2, double primaryDistance2, double secondaryDistance2, boolean enabled2) {
          this.flagByte = flagByte2;
          this.text = text2;
          this.distance = distance2;
          this.primaryDistance = primaryDistance2;
          this.secondaryDistance = secondaryDistance2;
          this.enabled = enabled2;
       }

       public final byte[] getFlagByte() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          byteArrayOutputStream.write(this.flagByte);
          BinaryCodec.writeString(byteArrayOutputStream, this.text);
          BinaryCodec.writeDouble(byteArrayOutputStream, this.distance);
          BinaryCodec.writeDouble(byteArrayOutputStream, this.primaryDistance);
          BinaryCodec.writeDouble(byteArrayOutputStream, this.secondaryDistance);
          BinaryCodec.writeBoolean(byteArrayOutputStream, this.enabled);
          return byteArrayOutputStream.toByteArray();
       }

    }

    public static final class SessionTelemetryPayload {
       public final String text;
       public final boolean enabled;
       public final boolean primaryEnabled;
       public final String primaryText;
       public final double distance;
       public final double primaryDistance;
       public final double secondaryDistance;

       public SessionTelemetryPayload(String text2, boolean enabled2, boolean primaryEnabled2, String primaryText2, double distance2, double primaryDistance2, double secondaryDistance2) {
          this.text = text2;
          this.enabled = enabled2;
          this.primaryEnabled = primaryEnabled2;
          this.primaryText = primaryText2;
          this.distance = distance2;
          this.primaryDistance = primaryDistance2;
          this.secondaryDistance = secondaryDistance2;
       }

       public final byte[] getFlagByte() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeString(byteArrayOutputStream, this.text);
          BinaryCodec.writeBoolean(byteArrayOutputStream, this.enabled);
          BinaryCodec.writeBoolean(byteArrayOutputStream, this.primaryEnabled);
          BinaryCodec.writeString(byteArrayOutputStream, this.primaryText);
          BinaryCodec.writeDouble(byteArrayOutputStream, this.distance);
          BinaryCodec.writeDouble(byteArrayOutputStream, this.primaryDistance);
          BinaryCodec.writeDouble(byteArrayOutputStream, this.secondaryDistance);
          return byteArrayOutputStream.toByteArray();
       }

       static {
       }



    }

    public static final class StringListsPayload {
       public final List items;
       public final List primaryItems;

       public StringListsPayload(List items2, List primaryItems2) {
          this.items = items2;
          this.primaryItems = primaryItems2;
       }

       public final byte[] getFlagByte() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryPacketCodec.processByteArrayOutputStream(byteArrayOutputStream, this.items);
          BinaryPacketCodec.processByteArrayOutputStream(byteArrayOutputStream, this.primaryItems);
          return byteArrayOutputStream.toByteArray();
       }

    }

    public static final class TimestampPayload {
       public final long timestamp;

       public TimestampPayload(long timestamp2) {
          super();
          this.timestamp = timestamp2;
       }

       public final byte[] getFlagByte() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeLong(byteArrayOutputStream, this.timestamp);
          return byteArrayOutputStream.toByteArray();
       }

       static {
          String[] strs = new String[3];
       }



    }

    public static final class ScreenshotPacket extends RemoteControlPacket {
       public static final ScreenshotPacket.Companion COMPANION = new ScreenshotPacket.Companion(null);
       public final String requestId;
       public final Boolean takeShot;
       public final String screenshot;
       public final short code;

       public final Boolean isTakeShot() {
          return this.takeShot;
       }

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.requestId);
          BinaryCodec.writeBoolean(byteArrayOutputStream, this.takeShot != null ? this.takeShot : true);
          String screenshot2 = this.screenshot;
          if (this.screenshot == null) {
             screenshot2 = "";
          }

          BinaryCodec.writeString(byteArrayOutputStream, screenshot2);
          return byteArrayOutputStream.toByteArray();
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       public ScreenshotPacket(String requestId2, Boolean takeShot2, String screenshot2) {
          super(null);
          this.requestId = requestId2;
          this.takeShot = takeShot2;
          this.screenshot = screenshot2;
          this.code = 16386;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof ScreenshotPacket)) {
             return false;
          } else {
             ScreenshotPacket screenshotPacket = (ScreenshotPacket)other;
             if (!Objects.equals(this.requestId, screenshotPacket.requestId)) {
                return false;
             } else {
                return (Objects.equals(this.takeShot, screenshotPacket.takeShot)) && (Objects.equals(this.screenshot, screenshotPacket.screenshot));
             }
          }
       }

       @Override
       public String toString() {
          String screenshot2 = this.screenshot;
          Boolean takeShot2 = this.takeShot;
          String requestId2 = this.requestId;
          return "ScreenshotPacket(requestId=" + requestId2 + ", takeShot=" + takeShot2 + ", screenshot=" + screenshot2 + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.requestId.hashCode();
          idx = idx * 31 + (this.takeShot == null ? 0 : this.takeShot.hashCode());
          return idx * 31 + (this.screenshot == null ? 0 : this.screenshot.hashCode());
       }

       public final String getRequestId() {
          return this.requestId;
       }

       public static final class Companion {
          public Companion() {
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }

          public final ScreenshotPacket resolveScreenshotPacket(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             boolean flag = BinaryCodec.readBoolean(byteBuffer);
             String text2 = BinaryCodec.readString(byteBuffer);
             String text3 = text2.length() > 0 ? text2 : null;
             return new ScreenshotPacket(str, flag, text3);
          }
       }
    }

    public static final class FileResponsePacket extends InboundPacket {
       public static final FileResponsePacket.Companion COMPANION = new FileResponsePacket.Companion(null);
       public final String url;
       public final short code;

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.url);
          return byteArrayOutputStream.toByteArray();
       }

       public final String getUrl() {
          return this.url;
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       public FileResponsePacket(String url2) {
          super(null);
          this.url = url2;
          this.code = 8208;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof FileResponsePacket)) {
             return false;
          } else {
             FileResponsePacket fileResponsePacket = (FileResponsePacket)other;
             return Objects.equals(this.url, fileResponsePacket.url);
          }
       }

       @Override
       public String toString() {
          return "FileResponsePacket(url=" + this.url + ")";
       }

       @Override
       public int hashCode() {
          return this.url.hashCode();
       }

       public static final class Companion {
          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }

          public Companion() {
          }

          public final FileResponsePacket resolveFileResponse(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             return new FileResponsePacket(str);
          }
       }
    }

    public static final class RequestFilePacket extends OutboundPacket {
       public static final RequestFilePacket.Companion COMPANION = new RequestFilePacket.Companion(null);
       public final String file;
       public final short code;

       public RequestFilePacket(String file2) {
          super(null);
          this.file = file2;
          this.code = 4111;
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.file);
          return byteArrayOutputStream.toByteArray();
       }

       @Override
       public String toString() {
          return "RequestFilePacket(file=" + this.file + ")";
       }

       @Override
       public int hashCode() {
          return this.file.hashCode();
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof RequestFilePacket)) {
             return false;
          } else {
             RequestFilePacket requestFilePacket = (RequestFilePacket)other;
             return Objects.equals(this.file, requestFilePacket.file);
          }
       }

       public static final class Companion {
          public Companion() {
          }

          public final RequestFilePacket resolveRequestFile(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             return new RequestFilePacket(str);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }
}
