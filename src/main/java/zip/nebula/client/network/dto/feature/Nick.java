package zip.nebula.client.network.dto.feature;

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
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class Nick {
   public static final Nick.CompanionAlt Companion = new Nick.CompanionAlt(null);
   public final String nick;
   public final String prefix;
   public final int delay;

   public final int getDelay() {
      return this.delay;
   }

   @JvmStatic
   public static final void write$Self$zip_nebula_protocol(Nick nick2, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeStringElement(serialDescriptor, 0, nick2.nick);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (nick2.prefix != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 1, StringSerializer.INSTANCE, nick2.prefix);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (nick2.delay != 0)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 2, nick2.delay);
      }
   }

   public final String getNick() {
      return this.nick;
   }

   public Nick(String nick2, String prefix2, int delay2) {
      this.nick = nick2;
      this.prefix = prefix2;
      this.delay = delay2;
   }

   public Nick(int idx, String nick2, String str, int index, SerializationConstructorMarker serializationMarker) {
      if (1 != (1 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 1, Nick.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.nick = nick2;
      if ((idx & 2) == 0) {
         this.prefix = null;
      } else {
         this.prefix = str;
      }

      if ((idx & 4) == 0) {
         this.delay = 0;
      } else {
         this.delay = index;
      }
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof Nick)) {
         return false;
      } else {
         Nick nick2 = (Nick)other;
         if (!Objects.equals(this.nick, nick2.nick)) {
            return false;
         } else {
            return (Objects.equals(this.prefix, nick2.prefix)) && (this.delay == nick2.delay);
         }
      }
   }

   @Override
   public String toString() {
      return "Nick(nick=" + this.nick + ", prefix=" + this.prefix + ", delay=" + this.delay + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.nick.hashCode();
      idx = idx * 31 + (this.prefix == null ? 0 : this.prefix.hashCode());
      return idx * 31 + Integer.hashCode(this.delay);
   }

   public final String getPrefix() {
      return this.prefix;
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
      public static final Nick.Serializer INSTANCE = new Nick.Serializer();
      public static final SerialDescriptor descriptor;

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("zip.nebula.client.Nick", INSTANCE, 3);
         pluginGeneratedSerialDescriptor.addElement("nick", false);
         pluginGeneratedSerialDescriptor.addElement("prefix", true);
         pluginGeneratedSerialDescriptor.addElement("delay", true);
         descriptor = pluginGeneratedSerialDescriptor;
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      public final Nick deserialize(Decoder decoder) {
         SerialDescriptor serialDescriptor = descriptor;
         boolean flag = true;
         int idx = 0;
         String str = null;
         String text = null;
         int index = 0;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            text = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, StringSerializer.INSTANCE, text);
            idx |= 2;
            index = compositeDecoder.decodeIntElement(serialDescriptor, 2);
            idx |= 4;
         } else {
            while (flag) {
               int index2 = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index2) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     text = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, StringSerializer.INSTANCE, text);
                     idx |= 2;
                     break;
                  case 2:
                     index = compositeDecoder.decodeIntElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(index2);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new Nick(idx, str, text, index, null);
      }

      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serialize(encoder, (Nick)obj);
      }

      public final void serialize(Encoder encoder, Nick nick2) {
         SerialDescriptor serialDescriptor = descriptor;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         Nick.write$Self$zip_nebula_protocol(nick2, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }


      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{StringSerializer.INSTANCE, BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE), IntSerializer.INSTANCE};
      }
   }
}
