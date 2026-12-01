package zip.nebula.client.network.dto.telemetry;

import java.io.ByteArrayOutputStream;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.io.BinaryCodec;

public final class StringPacketPayload {
   public final String value;

   public StringPacketPayload(String value2) {
      this.value = value2;
   }

   public final byte[] encodeToBytes() {
      ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
      BinaryCodec.writeString(byteArrayOutputStream, this.value);
      return byteArrayOutputStream.toByteArray();
   }


   public final static class SessionAuthPayload {
      public final String sessionToken;
      public final long timestampMs;
      public final String signature;
      public static int protocolVersion;

      public SessionAuthPayload(String sessionToken2, long timestampMs2, String signature2) {
         this.sessionToken = sessionToken2;
         this.timestampMs = timestampMs2;
         this.signature = signature2;
      }

      public final byte[] toByteArray() {
         ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
         BinaryCodec.writeString(byteArrayOutputStream, this.sessionToken);
         BinaryCodec.writeLong(byteArrayOutputStream, this.timestampMs);
         BinaryCodec.writeString(byteArrayOutputStream, this.signature);
         return byteArrayOutputStream.toByteArray();
      }

      static {
         setProtocolVersion(0);
      }

      public static void setProtocolVersion(int idx) {
         protocolVersion = idx;
      }

      public static int getProtocolVersion() {
         return protocolVersion;
      }


   }
}
