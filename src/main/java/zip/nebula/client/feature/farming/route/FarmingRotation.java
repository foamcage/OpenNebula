package zip.nebula.client.feature.farming.route;

import androidx.compose.runtime.internal.StabilityInferred;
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
import kotlinx.serialization.internal.FloatSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import zip.nebula.client.util.rotation.core.Rotation;

@Serializable
public final class FarmingRotation {
   public final float yaw;
   public final float pitch;

   public FarmingRotation(float yaw2, float pitch2) {
      this.yaw = yaw2;
      this.pitch = pitch2;
   }

   public final float getYaw() {
      return this.yaw;
   }

   public final float getPitch() {
      return this.pitch;
   }

   public final Rotation getRotation() {
      return new Rotation(this.yaw, this.pitch);
   }

   public final boolean isRotationReady() {
      if (Math.abs(this.yaw) <= Float.MAX_VALUE && Math.abs(this.pitch) <= Float.MAX_VALUE) {
         float pitch2 = this.pitch;
         if ((-90.0F <= pitch2) && (pitch2 <= 90.0F)) {
            return true;
         }
      }

      return false;
   }

   public final FarmingRotation copy(float floatVal, float floatVal2) {
      return new FarmingRotation(floatVal, floatVal2);
   }

   public static FarmingRotation copyWithDefaults(FarmingRotation farmingRotation, float floatVal, float floatVal2, int idx, Object obj) {
      if ((idx & 1) != 0) {
         floatVal = farmingRotation.yaw;
      }

      if ((idx & 2) != 0) {
         floatVal2 = farmingRotation.pitch;
      }

      return farmingRotation.copy(floatVal, floatVal2);
   }

   @Override
   public String toString() {
      return "FarmingRotation(yaw=" + this.yaw + ", pitch=" + this.pitch + ")";
   }

   @Override
   public int hashCode() {
      int idx = Float.hashCode(this.yaw);
      return idx * 31 + Float.hashCode(this.pitch);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FarmingRotation)) {
         return false;
      } else {
         FarmingRotation farmingRotation = (FarmingRotation)other;
         return !(Float.compare(this.yaw, farmingRotation.yaw) != 0) && (Float.compare(this.pitch, farmingRotation.pitch) == 0);
      }
   }

   @JvmStatic
   public static final void writeSelf(FarmingRotation farmingRotation, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeFloatElement(serialDescriptor, 0, farmingRotation.yaw);
      compositeEncoder.encodeFloatElement(serialDescriptor, 1, farmingRotation.pitch);
   }

   public FarmingRotation(int idx, float yaw2, float pitch2, SerializationConstructorMarker serializationMarker) {
      if (3 != (3 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 3, FarmingRotation.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.yaw = yaw2;
      this.pitch = pitch2;
   }


   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final FarmingRotation.Serializer INSTANCE = new FarmingRotation.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, FarmingRotation farmingRotation) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         FarmingRotation.writeSelf(farmingRotation, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final FarmingRotation deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         float amount = 0.0F;
         float amount2 = 0.0F;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            amount = compositeDecoder.decodeFloatElement(serialDescriptor, 0);
            idx |= 1;
            amount2 = compositeDecoder.decodeFloatElement(serialDescriptor, 1);
            idx |= 2;
         } else {
            while (flag) {
               int index = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     amount = compositeDecoder.decodeFloatElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     amount2 = compositeDecoder.decodeFloatElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new FarmingRotation(idx, amount, amount2, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{FloatSerializer.INSTANCE, FloatSerializer.INSTANCE};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (FarmingRotation)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.farming.FarmingRotation", INSTANCE, 2
         );
         pluginGeneratedSerialDescriptor.addElement("yaw", false);
         pluginGeneratedSerialDescriptor.addElement("pitch", false);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }
}
