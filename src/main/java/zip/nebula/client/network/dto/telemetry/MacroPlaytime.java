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
import kotlinx.serialization.internal.LongSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class MacroPlaytime {
   public static final MacroPlaytime.CompanionAlt Companion = new MacroPlaytime.CompanionAlt(null);
   public final String location;
   public final String macro;
   public final long durationMs;

   public MacroPlaytime(String location2, String macro2, long durationMs2) {
      this.location = location2;
      this.macro = macro2;
      this.durationMs = durationMs2;
   }

   @Override
   public String toString() {
      return "MacroPlaytime(location=" + this.location + ", macro=" + this.macro + ", durationMs=" + this.durationMs + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.location.hashCode();
      idx = idx * 31 + this.macro.hashCode();
      return idx * 31 + Long.hashCode(this.durationMs);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof MacroPlaytime)) {
         return false;
      } else {
         MacroPlaytime macroPlaytime = (MacroPlaytime)other;
         if (!Objects.equals(this.location, macroPlaytime.location)) {
            return false;
         } else {
            return (Objects.equals(this.macro, macroPlaytime.macro)) && (this.durationMs == macroPlaytime.durationMs);
         }
      }
   }

   @JvmStatic
   public static final void write$Self$zip_nebula_protocol(MacroPlaytime macroPlaytime, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeStringElement(serialDescriptor, 0, macroPlaytime.location);
      compositeEncoder.encodeStringElement(serialDescriptor, 1, macroPlaytime.macro);
      compositeEncoder.encodeLongElement(serialDescriptor, 2, macroPlaytime.durationMs);
   }

   public MacroPlaytime(int idx, String location2, String macro2, long durationMs2, SerializationConstructorMarker serializationMarker) {
      if (7 != (7 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 7, MacroPlaytime.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.location = location2;
      this.macro = macro2;
      this.durationMs = durationMs2;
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
      public static final MacroPlaytime.Serializer INSTANCE = new MacroPlaytime.Serializer();
      public static final SerialDescriptor descriptor;

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("zip.nebula.client.MacroPlaytime", INSTANCE, 3);
         pluginGeneratedSerialDescriptor.addElement("location", false);
         pluginGeneratedSerialDescriptor.addElement("macro", false);
         pluginGeneratedSerialDescriptor.addElement("durationMs", false);
         descriptor = pluginGeneratedSerialDescriptor;
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      public final MacroPlaytime deserialize(Decoder decoder) {
         SerialDescriptor serialDescriptor = descriptor;
         boolean flag = true;
         int idx = 0;
         String str = null;
         String text = null;
         long val = 0L;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
            idx |= 2;
            val = compositeDecoder.decodeLongElement(serialDescriptor, 2);
            idx |= 4;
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
                     val = compositeDecoder.decodeLongElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new MacroPlaytime(idx, str, text, val, null);
      }

      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serialize(encoder, (MacroPlaytime)obj);
      }

      public final void serialize(Encoder encoder, MacroPlaytime macroPlaytime) {
         SerialDescriptor serialDescriptor = descriptor;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         MacroPlaytime.write$Self$zip_nebula_protocol(macroPlaytime, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }


      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{StringSerializer.INSTANCE, StringSerializer.INSTANCE, LongSerializer.INSTANCE};
      }
   }
}
