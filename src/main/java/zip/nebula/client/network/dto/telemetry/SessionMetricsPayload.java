package zip.nebula.client.network.dto.telemetry;

import java.io.ByteArrayOutputStream;
import java.util.List;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.feature.economy.auction.AuctionListingSummary;
import zip.nebula.client.network.packet.BinaryPacketCodec;
import zip.nebula.client.util.io.BinaryCodec;

public final class SessionMetricsPayload {
   public final List entries;
   public final long startTimestampMs;
   public final long endTimestampMs;
   public final long durationMs;

   public SessionMetricsPayload(List entries2, long startTimestampMs2, long endTimestampMs2, long durationMs2) {
      this.entries = entries2;
      this.startTimestampMs = startTimestampMs2;
      this.endTimestampMs = endTimestampMs2;
      this.durationMs = durationMs2;
   }

   public final byte[] encodeToBytes() {
      ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
      BinaryPacketCodec.processByteArrayOutputStream(byteArrayOutputStream, this.entries);
      BinaryCodec.writeLong(byteArrayOutputStream, this.startTimestampMs);
      BinaryCodec.writeLong(byteArrayOutputStream, this.endTimestampMs);
      BinaryCodec.writeLong(byteArrayOutputStream, this.durationMs);
      return byteArrayOutputStream.toByteArray();
   }

}
