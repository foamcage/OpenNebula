package zip.nebula.client.network.dto.telemetry;

import kotlinx.serialization.KSerializer;
import kotlinx.serialization.descriptors.PrimitiveKind.STRING;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.descriptors.SerialDescriptorsKt;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;

public final class UuidSerializer implements KSerializer {
   public static final UuidSerializer INSTANCE = new UuidSerializer();
   public static final SerialDescriptor uUID = SerialDescriptorsKt.PrimitiveSerialDescriptor("UUID", STRING.INSTANCE);

   static {
   }

   @Override
   public SerialDescriptor getDescriptor() {
      return uUID;
   }

   @Override
   public Object deserialize(Decoder decoder) {
      return this.computeUuidSerializer(decoder);
   }

   @Override
   public void serialize(Encoder encoder, Object obj) {
      this.applyEncoder(encoder, (java.util.UUID)obj);
   }

   public void applyEncoder(Encoder encoder, java.util.UUID uuid) {
      encoder.encodeString(uuid.toString());
   }

   public java.util.UUID computeUuidSerializer(Decoder decoder) {
      String str = decoder.decodeString();
      return java.util.UUID.fromString(
         str.length() == 32
            ? str.substring(0, 8) + "-" + str.substring(8, 12) + "-" + str.substring(12, 16) + "-" + str.substring(16, 20) + "-" + str.substring(20)
            : str
      );
   }


}
