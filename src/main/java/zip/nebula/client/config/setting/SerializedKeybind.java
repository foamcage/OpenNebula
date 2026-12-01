package zip.nebula.client.config.setting;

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
public final class SerializedKeybind {
   public static final SerializedKeybind.Companion COMPANION = new SerializedKeybind.Companion(null);
   public final String type;
   public final int code;
   public final int modifiers;

   @JvmStatic
   public static final void writeSelf(SerializedKeybind serializedKeybind, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeStringElement(serialDescriptor, 0, serializedKeybind.type);
      compositeEncoder.encodeIntElement(serialDescriptor, 1, serializedKeybind.code);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (serializedKeybind.modifiers != 0)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 2, serializedKeybind.modifiers);
      }
   }

   public final Keybind getEntry() {
      return new Keybind(com.mojang.blaze3d.platform.InputConstants.Type.valueOf(this.type).getOrCreate(this.code), this.modifiers);
   }

   public SerializedKeybind(int idx, String type2, int code2, int index, SerializationConstructorMarker serializationMarker) {
      if (3 != (3 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 3, SerializedKeybind.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.type = type2;
      this.code = code2;
      if ((idx & 4) == 0) {
         this.modifiers = 0;
      } else {
         this.modifiers = index;
      }
   }

   public SerializedKeybind(String type2, int code2, int modifiers2) {
      super();
      this.type = type2;
      this.code = code2;
      this.modifiers = modifiers2;
   }

   public SerializedKeybind(String str, int idx, int index, int offset, DefaultConstructorMarker defaultMarker) {
      if ((offset & 4) != 0) {
         index = 0;
      }

      this(str, idx, index);
   }

   public SerializedKeybind(Keybind keybind) {
      this(keybind.getKey().getType().name(), keybind.getKey().getValue(), keybind.getModifiers());
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SerializedKeybind)) {
         return false;
      } else {
         SerializedKeybind serializedKeybind = (SerializedKeybind)other;
         if (!Objects.equals(this.type, serializedKeybind.type)) {
            return false;
         } else {
            return !(this.code != serializedKeybind.code) && (this.modifiers == serializedKeybind.modifiers);
         }
      }
   }

   @Override
   public String toString() {
      int modifiers2 = this.modifiers;
      int code2 = this.code;
      String type2 = this.type;
      return "SerializedKeybind(type=" + type2 + ", code=" + code2 + ", modifiers=" + modifiers2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.type.hashCode();
      idx = idx * 31 + Integer.hashCode(this.code);
      return idx * 31 + Integer.hashCode(this.modifiers);
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final SerializedKeybind.Serializer INSTANCE = new SerializedKeybind.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, SerializedKeybind serializedKeybind) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         SerializedKeybind.writeSelf(serializedKeybind, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final SerializedKeybind deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         int index = 0;
         int index2 = 0;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            index = compositeDecoder.decodeIntElement(serialDescriptor, 1);
            idx |= 2;
            index2 = compositeDecoder.decodeIntElement(serialDescriptor, 2);
            idx |= 4;
         } else {
            while (flag) {
               int index3 = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index3) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     index = compositeDecoder.decodeIntElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  case 2:
                     index2 = compositeDecoder.decodeIntElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(index3);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new SerializedKeybind(idx, str, index, index2, null);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.config.setting.SerializedKeybind", INSTANCE, 3
         );
         pluginGeneratedSerialDescriptor.addElement("type", false);
         pluginGeneratedSerialDescriptor.addElement("code", false);
         pluginGeneratedSerialDescriptor.addElement("modifiers", true);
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
         this.serializeTyped(encoder, (SerializedKeybind)obj);
      }


      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{StringSerializer.INSTANCE, IntSerializer.INSTANCE, IntSerializer.INSTANCE};
      }
   }

   public static final class Companion {
      public final KSerializer createSerializer() {
         return SerializedKeybind.Serializer.INSTANCE;
      }

      public Companion() {
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public SerializedKeybind(String str, int idx) {
      this(str, idx, 0, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
