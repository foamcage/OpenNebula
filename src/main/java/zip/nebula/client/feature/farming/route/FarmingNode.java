package zip.nebula.client.feature.farming.route;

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
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import zip.nebula.client.feature.farming.macro.FarmingInput;
@Serializable
public final class FarmingNode {
   public final FarmingPosition pos;
   public final FarmingRotation rotation;
   public final FarmingInput input;

   public FarmingNode(FarmingPosition pos2, FarmingRotation rotation2, FarmingInput input2) {
      this.pos = pos2;
      this.rotation = rotation2;
      this.input = input2;
   }

   public final FarmingPosition getPos() {
      return this.pos;
   }

   public final FarmingRotation getRotation() {
      return this.rotation;
   }

   public final FarmingInput getInput() {
      return this.input;
   }

   public final FarmingNode copy(FarmingPosition farmingPosition, FarmingRotation farmingRotation, FarmingInput farmingInput) {
      return new FarmingNode(farmingPosition, farmingRotation, farmingInput);
   }

   public static FarmingNode copyWithDefaults(FarmingNode farmingNode, FarmingPosition farmingPosition, FarmingRotation farmingRotation, FarmingInput farmingInput, int idx, Object obj) {
      if ((idx & 1) != 0) {
         farmingPosition = farmingNode.pos;
      }

      if ((idx & 2) != 0) {
         farmingRotation = farmingNode.rotation;
      }

      if ((idx & 4) != 0) {
         farmingInput = farmingNode.input;
      }

      return farmingNode.copy(farmingPosition, farmingRotation, farmingInput);
   }

   @Override
   public String toString() {
      FarmingInput input2 = this.input;
      FarmingRotation rotation2 = this.rotation;
      FarmingPosition pos2 = this.pos;
      return "FarmingNode(pos=" + pos2 + ", rotation=" + rotation2 + ", input=" + input2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.pos.hashCode();
      idx = idx * 31 + this.rotation.hashCode();
      return idx * 31 + this.input.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FarmingNode)) {
         return false;
      } else {
         FarmingNode farmingNode = (FarmingNode)other;
         if (!Objects.equals(this.pos, farmingNode.pos)) {
            return false;
         } else {
            return (Objects.equals(this.rotation, farmingNode.rotation)) && (Objects.equals(this.input, farmingNode.input));
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(FarmingNode farmingNode, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeSerializableElement(serialDescriptor, 0, FarmingPosition.Serializer.INSTANCE, farmingNode.pos);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 1, FarmingRotation.Serializer.INSTANCE, farmingNode.rotation);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 2, FarmingInput.Serializer.INSTANCE, farmingNode.input);
   }

   public FarmingNode(int idx, FarmingPosition pos2, FarmingRotation rotation2, FarmingInput input2, SerializationConstructorMarker serializationMarker) {
      if (7 != (7 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 7, FarmingNode.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.pos = pos2;
      this.rotation = rotation2;
      this.input = input2;
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final FarmingNode.Serializer INSTANCE = new FarmingNode.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, FarmingNode farmingNode) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         FarmingNode.writeSelf(farmingNode, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final FarmingNode deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         FarmingPosition farmingPosition = null;
         FarmingRotation farmingRotation = null;
         FarmingInput farmingInput = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            farmingPosition = (FarmingPosition)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, FarmingPosition.Serializer.INSTANCE, farmingPosition);
            idx |= 1;
            farmingRotation = (FarmingRotation)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, FarmingRotation.Serializer.INSTANCE, farmingRotation);
            idx |= 2;
            farmingInput = (FarmingInput)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, FarmingInput.Serializer.INSTANCE, farmingInput);
            idx |= 4;
         } else {
            while (flag) {
               int index = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     farmingPosition = (FarmingPosition)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, FarmingPosition.Serializer.INSTANCE, farmingPosition);
                     idx |= 1;
                     break;
                  case 1:
                     farmingRotation = (FarmingRotation)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, FarmingRotation.Serializer.INSTANCE, farmingRotation);
                     idx |= 2;
                     break;
                  case 2:
                     farmingInput = (FarmingInput)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, FarmingInput.Serializer.INSTANCE, farmingInput);
                     idx |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new FarmingNode(idx, farmingPosition, farmingRotation, farmingInput, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{FarmingPosition.Serializer.INSTANCE, FarmingRotation.Serializer.INSTANCE, FarmingInput.Serializer.INSTANCE};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (FarmingNode)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.farming.FarmingNode", INSTANCE, 3
         );
         pluginGeneratedSerialDescriptor.addElement("pos", false);
         pluginGeneratedSerialDescriptor.addElement("rotation", false);
         pluginGeneratedSerialDescriptor.addElement("input", false);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

}
