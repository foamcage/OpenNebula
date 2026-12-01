package zip.nebula.client.feature.mining.mineshaft.combat;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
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
public final class LittlefootHitRecord {
   public final String by;
   public final double size;
   public final double distance;
   public final double healthAfter;

   public LittlefootHitRecord(String by2, double size2, double distance2, double healthAfter2) {
      this.by = by2;
      this.size = size2;
      this.distance = distance2;
      this.healthAfter = healthAfter2;
   }

   @Override
   public String toString() {
      double healthAfter2 = this.healthAfter;
      double distance2 = this.distance;
      double size2 = this.size;
      String by2 = this.by;
      return "LittlefootHitRecord(by=" + by2 + ", size=" + size2 + ", distance=" + distance2 + ", healthAfter=" + healthAfter2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.by.hashCode();
      idx = idx * 31 + Double.hashCode(this.size);
      idx = idx * 31 + Double.hashCode(this.distance);
      return idx * 31 + Double.hashCode(this.healthAfter);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof LittlefootHitRecord)) {
         return false;
      } else {
         LittlefootHitRecord littlefootHitRecord = (LittlefootHitRecord)other;
         if (!Objects.equals(this.by, littlefootHitRecord.by)) {
            return false;
         } else if (Double.compare(this.size, littlefootHitRecord.size) != 0) {
            return false;
         } else {
            return !(Double.compare(this.distance, littlefootHitRecord.distance) != 0) && (Double.compare(this.healthAfter, littlefootHitRecord.healthAfter) == 0);
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(LittlefootHitRecord littlefootHitRecord, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeStringElement(serialDescriptor, 0, littlefootHitRecord.by);
      compositeEncoder.encodeDoubleElement(serialDescriptor, 1, littlefootHitRecord.size);
      compositeEncoder.encodeDoubleElement(serialDescriptor, 2, littlefootHitRecord.distance);
      compositeEncoder.encodeDoubleElement(serialDescriptor, 3, littlefootHitRecord.healthAfter);
   }

   public LittlefootHitRecord(int idx, String by2, double size2, double distance2, double healthAfter2, SerializationConstructorMarker serializationMarker) {
      if (15 != (15 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 15, LittlefootHitRecord.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.by = by2;
      this.size = size2;
      this.distance = distance2;
      this.healthAfter = healthAfter2;
   }


   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final LittlefootHitRecord.Serializer INSTANCE = new LittlefootHitRecord.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, LittlefootHitRecord littlefootHitRecord) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         LittlefootHitRecord.writeSelf(littlefootHitRecord, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final LittlefootHitRecord deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         double value = 0.0;
         double value2 = 0.0;
         double value3 = 0.0;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            value = compositeDecoder.decodeDoubleElement(serialDescriptor, 1);
            idx |= 2;
            value2 = compositeDecoder.decodeDoubleElement(serialDescriptor, 2);
            idx |= 4;
            value3 = compositeDecoder.decodeDoubleElement(serialDescriptor, 3);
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
                     value = compositeDecoder.decodeDoubleElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  case 2:
                     value2 = compositeDecoder.decodeDoubleElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  case 3:
                     value3 = compositeDecoder.decodeDoubleElement(serialDescriptor, 3);
                     idx |= 8;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new LittlefootHitRecord(idx, str, value, value2, value3, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{StringSerializer.INSTANCE, DoubleSerializer.INSTANCE, DoubleSerializer.INSTANCE, DoubleSerializer.INSTANCE};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (LittlefootHitRecord)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.mining.LittlefootHitRecord", INSTANCE, 4
         );
         pluginGeneratedSerialDescriptor.addElement("by", false);
         pluginGeneratedSerialDescriptor.addElement("size", false);
         pluginGeneratedSerialDescriptor.addElement("distance", false);
         pluginGeneratedSerialDescriptor.addElement("healthAfter", false);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }
}
