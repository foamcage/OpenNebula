package zip.nebula.client.util.rotation.human;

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

@Serializable
public final class RecordedTurn {
   public final float yaw;
   public final float pitch;
   public final float startPitch;

   public RecordedTurn(float yaw2, float pitch2, float startPitch2) {
      this.yaw = yaw2;
      this.pitch = pitch2;
      this.startPitch = startPitch2;
   }

   public final float getYaw() {
      return this.yaw;
   }

   public final float getPitch() {
      return this.pitch;
   }

   public final float getStartPitch() {
      return this.startPitch;
   }

   @Override
   public String toString() {
      float startPitch2 = this.startPitch;
      float pitch2 = this.pitch;
      float yaw2 = this.yaw;
      return "RecordedTurn(yaw=" + yaw2 + ", pitch=" + pitch2 + ", startPitch=" + startPitch2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Float.hashCode(this.yaw);
      idx = idx * 31 + Float.hashCode(this.pitch);
      return idx * 31 + Float.hashCode(this.startPitch);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof RecordedTurn)) {
         return false;
      } else {
         RecordedTurn recordedTurn = (RecordedTurn)other;
         if (Float.compare(this.yaw, recordedTurn.yaw) != 0) {
            return false;
         } else {
            return !(Float.compare(this.pitch, recordedTurn.pitch) != 0) && (Float.compare(this.startPitch, recordedTurn.startPitch) == 0);
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(RecordedTurn recordedTurn, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeFloatElement(serialDescriptor, 0, recordedTurn.yaw);
      compositeEncoder.encodeFloatElement(serialDescriptor, 1, recordedTurn.pitch);
      compositeEncoder.encodeFloatElement(serialDescriptor, 2, recordedTurn.startPitch);
   }

   public RecordedTurn(int idx, float yaw2, float pitch2, float startPitch2, SerializationConstructorMarker serializationMarker) {
      if (7 != (7 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 7, RecordedTurn.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.yaw = yaw2;
      this.pitch = pitch2;
      this.startPitch = startPitch2;
   }


   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final RecordedTurn.Serializer INSTANCE = new RecordedTurn.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, RecordedTurn recordedTurn) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         RecordedTurn.writeSelf(recordedTurn, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final RecordedTurn deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         float amount = 0.0F;
         float amount2 = 0.0F;
         float amount3 = 0.0F;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            amount = compositeDecoder.decodeFloatElement(serialDescriptor, 0);
            idx |= 1;
            amount2 = compositeDecoder.decodeFloatElement(serialDescriptor, 1);
            idx |= 2;
            amount3 = compositeDecoder.decodeFloatElement(serialDescriptor, 2);
            idx |= 4;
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
                  case 2:
                     amount3 = compositeDecoder.decodeFloatElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new RecordedTurn(idx, amount, amount2, amount3, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{FloatSerializer.INSTANCE, FloatSerializer.INSTANCE, FloatSerializer.INSTANCE};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (RecordedTurn)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.util.rotation.RecordedTurn", INSTANCE, 3
         );
         pluginGeneratedSerialDescriptor.addElement("yaw", false);
         pluginGeneratedSerialDescriptor.addElement("pitch", false);
         pluginGeneratedSerialDescriptor.addElement("startPitch", false);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }
}
