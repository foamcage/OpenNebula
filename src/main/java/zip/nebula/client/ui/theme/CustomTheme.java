package zip.nebula.client.ui.theme;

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
public final class CustomTheme {
   public static final CustomTheme.Companion COMPANION = new CustomTheme.Companion(null);
   public final String name;
   public final ThemePalette dark;
   public final ThemePalette light;
   public final int version;
   public static final int COMPOSE_STABILITY = 0;

   public final CustomTheme copy(String str, ThemePalette themePalette, ThemePalette themePalette2, int idx) {
      return new CustomTheme(str, themePalette, themePalette2, idx);
   }

   public static CustomTheme copyWithDefaults(
      CustomTheme customTheme, String str, ThemePalette themePalette, ThemePalette themePalette2, int idx, int index, Object obj
   ) {
      if ((index & 1) != 0) {
         str = customTheme.name;
      }

      if ((index & 2) != 0) {
         themePalette = customTheme.dark;
      }

      if ((index & 4) != 0) {
         themePalette2 = customTheme.light;
      }

      if ((index & 8) != 0) {
         idx = customTheme.version;
      }

      return customTheme.copy(str, themePalette, themePalette2, idx);
   }

   public final String getName() {
      return this.name;
   }

   public CustomTheme(String name2, ThemePalette dark2, ThemePalette light2, int version2) {
      this.name = name2;
      this.dark = dark2;
      this.light = light2;
      this.version = version2;
   }

   public CustomTheme(int idx, String name2, ThemePalette themePalette, ThemePalette themePalette2, int index, SerializationConstructorMarker serializationMarker) {
      if (1 != (1 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 1, CustomTheme.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.name = name2;
      if ((idx & 2) == 0) {
         this.dark = ThemePaletteFactory.createDarkPalette();
      } else {
         this.dark = themePalette;
      }

      if ((idx & 4) == 0) {
         this.light = ThemePaletteFactory.createLightPalette();
      } else {
         this.light = themePalette2;
      }

      if ((idx & 8) == 0) {
         this.version = 1;
      } else {
         this.version = index;
      }
   }

   public CustomTheme(String str, ThemePalette themePalette, ThemePalette themePalette2, int idx, int index, DefaultConstructorMarker defaultMarker) {
      if ((index & 2) != 0) {
         themePalette = ThemePaletteFactory.createDarkPalette();
      }

      if ((index & 4) != 0) {
         themePalette2 = ThemePaletteFactory.createLightPalette();
      }

      if ((index & 8) != 0) {
         idx = 1;
      }

      this(str, themePalette, themePalette2, idx);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof CustomTheme)) {
         return false;
      } else {
         CustomTheme customTheme = (CustomTheme)other;
         if (!Objects.equals(this.name, customTheme.name)) {
            return false;
         } else if (!Objects.equals(this.dark, customTheme.dark)) {
            return false;
         } else {
            return (Objects.equals(this.light, customTheme.light)) && (this.version == customTheme.version);
         }
      }
   }

   @Override
   public String toString() {
      int version2 = this.version;
      ThemePalette light2 = this.light;
      ThemePalette dark2 = this.dark;
      String name2 = this.name;
      return "CustomTheme(name=" + name2 + ", dark=" + dark2 + ", light=" + light2 + ", version=" + version2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.name.hashCode();
      idx = idx * 31 + this.dark.hashCode();
      idx = idx * 31 + this.light.hashCode();
      return idx * 31 + Integer.hashCode(this.version);
   }

   @JvmStatic
   public static final void writeSelf(CustomTheme customTheme, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeStringElement(serialDescriptor, 0, customTheme.name);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (!Objects.equals(customTheme.dark, ThemePaletteFactory.createDarkPalette()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 1, ThemePalette.Serializer.INSTANCE, customTheme.dark);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (!Objects.equals(customTheme.light, ThemePaletteFactory.createLightPalette()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 2, ThemePalette.Serializer.INSTANCE, customTheme.light);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (customTheme.version != 1)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 3, customTheme.version);
      }
   }

   public final ThemePalette getDark() {
      return this.dark;
   }

   public final ThemePalette getLight() {
      return this.light;
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final CustomTheme.Serializer INSTANCE = new CustomTheme.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, CustomTheme customTheme) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         CustomTheme.writeSelf(customTheme, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final CustomTheme deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         ThemePalette themePalette = null;
         ThemePalette themePalette2 = null;
         int index = 0;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            themePalette = (ThemePalette)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, ThemePalette.Serializer.INSTANCE, themePalette);
            idx |= 2;
            themePalette2 = (ThemePalette)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, ThemePalette.Serializer.INSTANCE, themePalette2);
            idx |= 4;
            index = compositeDecoder.decodeIntElement(serialDescriptor, 3);
            idx |= 8;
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
                     themePalette = (ThemePalette)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, ThemePalette.Serializer.INSTANCE, themePalette);
                     idx |= 2;
                     break;
                  case 2:
                     themePalette2 = (ThemePalette)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, ThemePalette.Serializer.INSTANCE, themePalette2);
                     idx |= 4;
                     break;
                  case 3:
                     index = compositeDecoder.decodeIntElement(serialDescriptor, 3);
                     idx |= 8;
                     break;
                  default:
                     throw new UnknownFieldException(index2);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new CustomTheme(idx, str, themePalette, themePalette2, index, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{StringSerializer.INSTANCE, ThemePalette.Serializer.INSTANCE, ThemePalette.Serializer.INSTANCE, IntSerializer.INSTANCE};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (CustomTheme)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.ui.theme.CustomTheme", INSTANCE, 4
         );
         pluginGeneratedSerialDescriptor.addElement("name", false);
         pluginGeneratedSerialDescriptor.addElement("dark", true);
         pluginGeneratedSerialDescriptor.addElement("light", true);
         pluginGeneratedSerialDescriptor.addElement("version", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

   public static final class Companion {
      public Companion() {
      }

      public final CustomTheme resolveCustomTheme(String str) {
         return new CustomTheme(str);
      }

      public static CustomTheme invokeWithDefaults(CustomTheme.Companion companion, String str, int idx, Object obj) {
         if ((idx & 1) != 0) {
            str = "New Theme";
         }

         return companion.resolveCustomTheme(str);
      }

      public final KSerializer createSerializer() {
         return CustomTheme.Serializer.INSTANCE;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public CustomTheme(String str) {
      this(str, (ThemePalette) null, (ThemePalette) null, 0, 14, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
