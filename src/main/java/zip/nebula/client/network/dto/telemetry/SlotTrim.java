package zip.nebula.client.network.dto.telemetry;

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
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class SlotTrim {
   public static final SlotTrim.CompanionAlt Companion = new SlotTrim.CompanionAlt(null);
   public final String material;
   public final String pattern;

   public final String getMaterial() {
      return this.material;
   }

   public final String getPattern() {
      return this.pattern;
   }

   @Override
   public String toString() {
      return "SlotTrim(material=" + this.material + ", pattern=" + this.pattern + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.material.hashCode();
      return idx * 31 + this.pattern.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SlotTrim)) {
         return false;
      } else {
         SlotTrim slotTrim = (SlotTrim)other;
         return (Objects.equals(this.material, slotTrim.material)) && (Objects.equals(this.pattern, slotTrim.pattern));
      }
   }

   @JvmStatic
   public static final void write$Self$zip_nebula_protocol(SlotTrim slotTrim, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeStringElement(serialDescriptor, 0, slotTrim.material);
      compositeEncoder.encodeStringElement(serialDescriptor, 1, slotTrim.pattern);
   }

   public SlotTrim(int idx, String material2, String pattern2, SerializationConstructorMarker serializationMarker) {
      if (3 != (3 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 3, SlotTrim.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.material = material2;
      this.pattern = pattern2;
   }

   public static final class CompanionAlt {
      public CompanionAlt() {
      }

      public CompanionAlt(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public final static class Serializer implements GeneratedSerializer {
      public static final SlotTrim.Serializer INSTANCE = new SlotTrim.Serializer();
      public static final SerialDescriptor descriptor;

      public final void serialize(Encoder encoder, SlotTrim slotTrim) {
         SerialDescriptor serialDescriptor = descriptor;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         SlotTrim.write$Self$zip_nebula_protocol(slotTrim, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final SlotTrim deserialize(Decoder decoder) {
         SerialDescriptor serialDescriptor = descriptor;
         boolean flag = true;
         int idx = 0;
         String str = null;
         String text = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
            idx |= 2;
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
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new SlotTrim(idx, str, text, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{StringSerializer.INSTANCE, StringSerializer.INSTANCE};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serialize(encoder, (SlotTrim)obj);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("zip.nebula.client.SlotTrim", INSTANCE, 2);
         pluginGeneratedSerialDescriptor.addElement("material", false);
         pluginGeneratedSerialDescriptor.addElement("pattern", false);
         descriptor = pluginGeneratedSerialDescriptor;
      }
   }
}
