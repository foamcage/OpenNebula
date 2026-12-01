package zip.nebula.client.feature.combat.core;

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
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class StashedItem {
   public final int slot;
   public final int backpackSlot;
   public final String name;

   public StashedItem(int slot2, int backpackSlot2, String name2) {
      this.slot = slot2;
      this.backpackSlot = backpackSlot2;
      this.name = name2;
   }

   public final int getSlot() {
      return this.slot;
   }

   public final int getBackpackSlot() {
      return this.backpackSlot;
   }

   public final String getName() {
      return this.name;
   }

   @Override
   public String toString() {
      String name2 = this.name;
      int backpackSlot2 = this.backpackSlot;
      int slot2 = this.slot;
      return "StashedItem(slot=" + slot2 + ", backpackSlot=" + backpackSlot2 + ", name=" + name2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.slot);
      idx = idx * 31 + Integer.hashCode(this.backpackSlot);
      return idx * 31 + this.name.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof StashedItem)) {
         return false;
      } else {
         StashedItem stashedItem = (StashedItem)other;
         if (this.slot != stashedItem.slot) {
            return false;
         } else {
            return !(this.backpackSlot != stashedItem.backpackSlot) && (Objects.equals(this.name, stashedItem.name));
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(StashedItem stashedItem, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeIntElement(serialDescriptor, 0, stashedItem.slot);
      compositeEncoder.encodeIntElement(serialDescriptor, 1, stashedItem.backpackSlot);
      compositeEncoder.encodeStringElement(serialDescriptor, 2, stashedItem.name);
   }

   public StashedItem(int idx, int slot2, int backpackSlot2, String name2, SerializationConstructorMarker serializationMarker) {
      if (7 != (7 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 7, StashedItem.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.slot = slot2;
      this.backpackSlot = backpackSlot2;
      this.name = name2;
   }


   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final StashedItem.Serializer INSTANCE = new StashedItem.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, StashedItem stashedItem) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         StashedItem.writeSelf(stashedItem, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final StashedItem deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         int index = 0;
         int index2 = 0;
         String str = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            index = compositeDecoder.decodeIntElement(serialDescriptor, 0);
            idx |= 1;
            index2 = compositeDecoder.decodeIntElement(serialDescriptor, 1);
            idx |= 2;
            str = compositeDecoder.decodeStringElement(serialDescriptor, 2);
            idx |= 4;
         } else {
            while (flag) {
               int index3 = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index3) {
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
                     str = compositeDecoder.decodeStringElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(index3);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new StashedItem(idx, index, index2, str, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{IntSerializer.INSTANCE, IntSerializer.INSTANCE, StringSerializer.INSTANCE};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (StashedItem)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.combat.StashedItem", INSTANCE, 3
         );
         pluginGeneratedSerialDescriptor.addElement("slot", false);
         pluginGeneratedSerialDescriptor.addElement("backpackSlot", false);
         pluginGeneratedSerialDescriptor.addElement("name", false);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }
}
