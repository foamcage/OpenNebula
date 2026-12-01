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
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class StepRecord {
   public final String name;
   public final String status;
   public final String reason;
   public final double seconds;

   public StepRecord(String name2, String status2, String reason2, double seconds2) {
      this.name = name2;
      this.status = status2;
      this.reason = reason2;
      this.seconds = seconds2;
   }

   @Override
   public String toString() {
      double seconds2 = this.seconds;
      String reason2 = this.reason;
      String status2 = this.status;
      String name2 = this.name;
      return "StepRecord(name=" + name2 + ", status=" + status2 + ", reason=" + reason2 + ", seconds=" + seconds2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.name.hashCode();
      idx = idx * 31 + this.status.hashCode();
      idx = idx * 31 + (this.reason == null ? 0 : this.reason.hashCode());
      return idx * 31 + Double.hashCode(this.seconds);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof StepRecord)) {
         return false;
      } else {
         StepRecord stepRecord = (StepRecord)other;
         if (!Objects.equals(this.name, stepRecord.name)) {
            return false;
         } else if (!Objects.equals(this.status, stepRecord.status)) {
            return false;
         } else {
            return (Objects.equals(this.reason, stepRecord.reason)) && (Double.compare(this.seconds, stepRecord.seconds) == 0);
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(StepRecord stepRecord, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeStringElement(serialDescriptor, 0, stepRecord.name);
      compositeEncoder.encodeStringElement(serialDescriptor, 1, stepRecord.status);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (stepRecord.reason != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 2, StringSerializer.INSTANCE, stepRecord.reason);
      }

      compositeEncoder.encodeDoubleElement(serialDescriptor, 3, stepRecord.seconds);
   }

   public StepRecord(int idx, String name2, String status2, String str, double seconds2, SerializationConstructorMarker serializationMarker) {
      if (11 != (11 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 11, StepRecord.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.name = name2;
      this.status = status2;
      if ((idx & 4) == 0) {
         this.reason = null;
      } else {
         this.reason = str;
      }

      this.seconds = seconds2;
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final StepRecord.Serializer INSTANCE = new StepRecord.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, StepRecord stepRecord) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         StepRecord.writeSelf(stepRecord, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final StepRecord deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         String text = null;
         String text2 = null;
         double value = 0.0;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
            idx |= 2;
            text2 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, StringSerializer.INSTANCE, text2);
            idx |= 4;
            value = compositeDecoder.decodeDoubleElement(serialDescriptor, 3);
            idx |= 8;
         } else {
            while (flag) {
               int index = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  case 2:
                     text2 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, StringSerializer.INSTANCE, text2);
                     idx |= 4;
                     break;
                  case 3:
                     value = compositeDecoder.decodeDoubleElement(serialDescriptor, 3);
                     idx |= 8;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new StepRecord(idx, str, text, text2, value, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{
            StringSerializer.INSTANCE, StringSerializer.INSTANCE, BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE), DoubleSerializer.INSTANCE
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (StepRecord)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.mining.StepRecord", INSTANCE, 4
         );
         pluginGeneratedSerialDescriptor.addElement("name", false);
         pluginGeneratedSerialDescriptor.addElement("status", false);
         pluginGeneratedSerialDescriptor.addElement("reason", true);
         pluginGeneratedSerialDescriptor.addElement("seconds", false);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

}
