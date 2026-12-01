package zip.nebula.client.config.setting;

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

@Serializable
public final class MinMaxValue {
   public static final MinMaxValue.Companion COMPANION = new MinMaxValue.Companion(null);
   public final double min;
   public final double max;
   public static final int COMPOSE_STABILITY = 0;

   public final double getMin() {
      return this.min;
   }

   @JvmStatic
   public static final void writeSelf(MinMaxValue minMaxValue, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeDoubleElement(serialDescriptor, 0, minMaxValue.min);
      compositeEncoder.encodeDoubleElement(serialDescriptor, 1, minMaxValue.max);
   }

   public static MinMaxValue copyWithDefaults(MinMaxValue minMaxValue, double doubleVal, double doubleVal2, int idx, Object obj) {
      if ((idx & 1) != 0) {
         doubleVal = minMaxValue.min;
      }

      if ((idx & 2) != 0) {
         doubleVal2 = minMaxValue.max;
      }

      return minMaxValue.copy(doubleVal, doubleVal2);
   }

   public final MinMaxValue copy(double doubleVal, double doubleVal2) {
      return new MinMaxValue(doubleVal, doubleVal2);
   }

   public final double getMax() {
      return this.max;
   }

   public MinMaxValue(int idx, double min2, double max2, SerializationConstructorMarker serializationMarker) {
      if (3 != (3 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 3, MinMaxValue.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.min = min2;
      this.max = max2;
   }

   public MinMaxValue(double min2, double max2) {
      super();
      this.min = min2;
      this.max = max2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof MinMaxValue)) {
         return false;
      } else {
         MinMaxValue minMaxValue = (MinMaxValue)other;
         return !(Double.compare(this.min, minMaxValue.min) != 0) && (Double.compare(this.max, minMaxValue.max) == 0);
      }
   }

   @Override
   public String toString() {
      double max2 = this.max;
      double min2 = this.min;
      return "MinMaxValue(min=" + min2 + ", max=" + max2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Double.hashCode(this.min);
      return idx * 31 + Double.hashCode(this.max);
   }

   public static final class Companion {
      public final KSerializer createSerializer() {
         return MinMaxValue.Serializer.INSTANCE;
      }

      public Companion() {
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final MinMaxValue.Serializer INSTANCE = new MinMaxValue.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.config.setting.MinMaxValue", INSTANCE, 2
         );
         pluginGeneratedSerialDescriptor.addElement("min", false);
         pluginGeneratedSerialDescriptor.addElement("max", false);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (MinMaxValue)obj);
      }

      public final void serializeTyped(Encoder encoder, MinMaxValue minMaxValue) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         MinMaxValue.writeSelf(minMaxValue, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final MinMaxValue deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         double value = 0.0;
         double value2 = 0.0;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            value = compositeDecoder.decodeDoubleElement(serialDescriptor, 0);
            idx |= 1;
            value2 = compositeDecoder.decodeDoubleElement(serialDescriptor, 1);
            idx |= 2;
         } else {
            while (flag) {
               int index = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     value = compositeDecoder.decodeDoubleElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     value2 = compositeDecoder.decodeDoubleElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new MinMaxValue(idx, value, value2, null);
      }


      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{DoubleSerializer.INSTANCE, DoubleSerializer.INSTANCE};
      }
   }
}
