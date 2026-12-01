package zip.nebula.client.feature.mining.vein.route;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class InterruptRecord {
   public final String name;
   public final double atSecond;
   public final double seconds;
   public final String status;
   public final String reason;
   public final int kills;

   public InterruptRecord(String name2, double atSecond2, double seconds2, String status2, String reason2, int kills2) {
      this.name = name2;
      this.atSecond = atSecond2;
      this.seconds = seconds2;
      this.status = status2;
      this.reason = reason2;
      this.kills = kills2;
   }

   @Override
   public String toString() {
      int kills2 = this.kills;
      String reason2 = this.reason;
      String status2 = this.status;
      double seconds2 = this.seconds;
      double atSecond2 = this.atSecond;
      String name2 = this.name;
      return "InterruptRecord(name=" + name2 + ", atSecond=" + atSecond2 + ", seconds=" + seconds2 + ", status=" + status2 + ", reason=" + reason2 + ", kills=" + kills2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.name.hashCode();
      idx = idx * 31 + Double.hashCode(this.atSecond);
      idx = idx * 31 + Double.hashCode(this.seconds);
      idx = idx * 31 + this.status.hashCode();
      idx = idx * 31 + (this.reason == null ? 0 : this.reason.hashCode());
      return idx * 31 + Integer.hashCode(this.kills);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof InterruptRecord)) {
         return false;
      } else {
         InterruptRecord interruptRecord = (InterruptRecord)other;
         if (!Objects.equals(this.name, interruptRecord.name)) {
            return false;
         } else if (Double.compare(this.atSecond, interruptRecord.atSecond) != 0) {
            return false;
         } else if (Double.compare(this.seconds, interruptRecord.seconds) != 0) {
            return false;
         } else if (!Objects.equals(this.status, interruptRecord.status)) {
            return false;
         } else {
            return (Objects.equals(this.reason, interruptRecord.reason)) && (this.kills == interruptRecord.kills);
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(InterruptRecord interruptRecord, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeStringElement(serialDescriptor, 0, interruptRecord.name);
      compositeEncoder.encodeDoubleElement(serialDescriptor, 1, interruptRecord.atSecond);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (Double.compare(interruptRecord.seconds, 0.0) != 0)) {
         compositeEncoder.encodeDoubleElement(serialDescriptor, 2, interruptRecord.seconds);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (!Objects.equals(interruptRecord.status, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 3, interruptRecord.status);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (interruptRecord.reason != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 4, StringSerializer.INSTANCE, interruptRecord.reason);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 5)) || (interruptRecord.kills != 0)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 5, interruptRecord.kills);
      }
   }

   public InterruptRecord(int idx, String name2, double atSecond2, double doubleVal, String str, String str2, int index, SerializationConstructorMarker serializationMarker) {
      if (3 != (3 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 3, InterruptRecord.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.name = name2;
      this.atSecond = atSecond2;
      if ((idx & 4) == 0) {
         this.seconds = 0.0;
      } else {
         this.seconds = doubleVal;
      }

      if ((idx & 8) == 0) {
         this.status = "";
      } else {
         this.status = str;
      }

      if ((idx & 16) == 0) {
         this.reason = null;
      } else {
         this.reason = str2;
      }

      if ((idx & 32) == 0) {
         this.kills = 0;
      } else {
         this.kills = index;
      }
   }


   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final InterruptRecord.Serializer INSTANCE = new InterruptRecord.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, InterruptRecord interruptRecord) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         InterruptRecord.writeSelf(interruptRecord, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final InterruptRecord deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         double value = 0.0;
         double value2 = 0.0;
         String text = null;
         String text2 = null;
         int index = 0;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            value = compositeDecoder.decodeDoubleElement(serialDescriptor, 1);
            idx |= 2;
            value2 = compositeDecoder.decodeDoubleElement(serialDescriptor, 2);
            idx |= 4;
            text = compositeDecoder.decodeStringElement(serialDescriptor, 3);
            idx |= 8;
            text2 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 4, StringSerializer.INSTANCE, text2);
            idx |= 16;
            index = compositeDecoder.decodeIntElement(serialDescriptor, 5);
            idx |= 32;
         } else {
            while (flag) {
               int index2 = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index2) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     value = compositeDecoder.decodeDoubleElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  case 2:
                     value2 = compositeDecoder.decodeDoubleElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  case 3:
                     text = compositeDecoder.decodeStringElement(serialDescriptor, 3);
                     idx |= 8;
                     break;
                  case 4:
                     text2 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 4, StringSerializer.INSTANCE, text2);
                     idx |= 16;
                     break;
                  case 5:
                     index = compositeDecoder.decodeIntElement(serialDescriptor, 5);
                     idx |= 32;
                     break;
                  default:
                     throw new UnknownFieldException(index2);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new InterruptRecord(idx, str, value, value2, text, text2, index, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{
            StringSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
            IntSerializer.INSTANCE
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (InterruptRecord)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.mining.InterruptRecord", INSTANCE, 6
         );
         pluginGeneratedSerialDescriptor.addElement("name", false);
         pluginGeneratedSerialDescriptor.addElement("atSecond", false);
         pluginGeneratedSerialDescriptor.addElement("seconds", true);
         pluginGeneratedSerialDescriptor.addElement("status", true);
         pluginGeneratedSerialDescriptor.addElement("reason", true);
         pluginGeneratedSerialDescriptor.addElement("kills", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }
}
