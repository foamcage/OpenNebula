package zip.nebula.client.network.dto.telemetry;

import java.io.ByteArrayOutputStream;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.io.BinaryCodec;

public final class NamedVectorPayload {
   public final String label;
   public final double x;
   public final double y;
   public final double z;
   public final double weight;

   public NamedVectorPayload(String label2, double x2, double y2, double z2, double weight2) {
      this.label = label2;
      this.x = x2;
      this.y = y2;
      this.z = z2;
      this.weight = weight2;
   }

   public final byte[] encodeToBytes() {
      ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
      BinaryCodec.writeString(byteArrayOutputStream, this.label);
      BinaryCodec.writeDouble(byteArrayOutputStream, this.x);
      BinaryCodec.writeDouble(byteArrayOutputStream, this.y);
      BinaryCodec.writeDouble(byteArrayOutputStream, this.z);
      BinaryCodec.writeDouble(byteArrayOutputStream, this.weight);
      return byteArrayOutputStream.toByteArray();
   }

}
