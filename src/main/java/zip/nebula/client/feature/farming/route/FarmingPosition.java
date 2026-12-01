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
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;

import net.minecraft.core.BlockPos;
@Serializable
public final class FarmingPosition {
   public final int x;
   public final int y;
   public final int z;

   public FarmingPosition(int x2, int y2, int z2) {
      this.x = x2;
      this.y = y2;
      this.z = z2;
   }

   public final int getX() {
      return this.x;
   }

   public final int getY() {
      return this.y;
   }

   public final int getZ() {
      return this.z;
   }

   public final BlockPos getBlockPos() {
      return new BlockPos(this.x, this.y, this.z);
   }

   @Override
   public String toString() {
      int z2 = this.z;
      int y2 = this.y;
      int x2 = this.x;
      return "FarmingPosition(x=" + x2 + ", y=" + y2 + ", z=" + z2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.x);
      idx = idx * 31 + Integer.hashCode(this.y);
      return idx * 31 + Integer.hashCode(this.z);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FarmingPosition)) {
         return false;
      } else {
         FarmingPosition farmingPosition = (FarmingPosition)other;
         if (this.x != farmingPosition.x) {
            return false;
         } else {
            return !(this.y != farmingPosition.y) && (this.z == farmingPosition.z);
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(FarmingPosition farmingPosition, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeIntElement(serialDescriptor, 0, farmingPosition.x);
      compositeEncoder.encodeIntElement(serialDescriptor, 1, farmingPosition.y);
      compositeEncoder.encodeIntElement(serialDescriptor, 2, farmingPosition.z);
   }

   public FarmingPosition(int idx, int x2, int y2, int z2, SerializationConstructorMarker serializationMarker) {
      if (7 != (7 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 7, FarmingPosition.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.x = x2;
      this.y = y2;
      this.z = z2;
   }

   static {
   }



   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final FarmingPosition.Serializer INSTANCE = new FarmingPosition.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, FarmingPosition farmingPosition) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         FarmingPosition.writeSelf(farmingPosition, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final FarmingPosition deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         int index = 0;
         int index2 = 0;
         int index3 = 0;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            index = compositeDecoder.decodeIntElement(serialDescriptor, 0);
            idx |= 1;
            index2 = compositeDecoder.decodeIntElement(serialDescriptor, 1);
            idx |= 2;
            index3 = compositeDecoder.decodeIntElement(serialDescriptor, 2);
            idx |= 4;
         } else {
            while (flag) {
               int index4 = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index4) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     index = compositeDecoder.decodeIntElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     index2 = compositeDecoder.decodeIntElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  case 2:
                     index3 = compositeDecoder.decodeIntElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(index4);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new FarmingPosition(idx, index, index2, index3, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{IntSerializer.INSTANCE, IntSerializer.INSTANCE, IntSerializer.INSTANCE};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (FarmingPosition)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.farming.FarmingPosition", INSTANCE, 3
         );
         pluginGeneratedSerialDescriptor.addElement("x", false);
         pluginGeneratedSerialDescriptor.addElement("y", false);
         pluginGeneratedSerialDescriptor.addElement("z", false);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

}
