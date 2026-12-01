package zip.nebula.client.network.dto.telemetry;

import java.io.ByteArrayOutputStream;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.io.BinaryCodec;

public final class TimestampPacketPayload {
   public final long timestampMs;

   public TimestampPacketPayload(long timestampMs2) {
      this.timestampMs = timestampMs2;
   }

   public final byte[] encodeToBytes() {
      ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
      BinaryCodec.writeLong(byteArrayOutputStream, this.timestampMs);
      return byteArrayOutputStream.toByteArray();
   }

}
