package zip.nebula.client.command;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.ResultKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.StringsKt;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.EnumsKt;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.config.setting.KeybindContext;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
@Serializable
public final class CommandKeybind {
   public static final CommandKeybind.Companion COMPANION = new CommandKeybind.Companion(null);
   public final String keyType;
   public final int keyCode;
   public final String command;
   public final KeybindContext mode;
   public final int modifiers;
   public final Keybind entry;
   public final String text;
   public static final int count = Keybind.STABILITY_FLAGS;
   public static final Lazy[] childSerializers;

   public final CommandKeybind copy(String str, int idx, String str2, KeybindContext keybindContext, int index) {
      return new CommandKeybind(str, idx, str2, keybindContext, index);
   }

   public final String getText() {
      return this.text;
   }

   public final Keybind getEntry() {
      return this.entry;
   }

   public static CommandKeybind copyWithDefaults(CommandKeybind commandKeybind, String str, int idx, String str2, KeybindContext keybindContext, int index, int offset, Object obj) {
      if ((offset & 1) != 0) {
         str = commandKeybind.keyType;
      }

      if ((offset & 2) != 0) {
         idx = commandKeybind.keyCode;
      }

      if ((offset & 4) != 0) {
         str2 = commandKeybind.command;
      }

      if ((offset & 8) != 0) {
         keybindContext = commandKeybind.mode;
      }

      if ((offset & 16) != 0) {
         index = commandKeybind.modifiers;
      }

      return commandKeybind.copy(str, idx, str2, keybindContext, index);
   }

   public CommandKeybind(String keyType2, int keyCode2, String command2, KeybindContext mode2, int modifiers2) {
      this.keyType = keyType2;
      this.keyCode = keyCode2;
      this.command = command2;
      this.mode = mode2;
      this.modifiers = modifiers2;

      Object obj;
      try {
         obj = this;
         obj = KotlinResultUtils.of(com.mojang.blaze3d.platform.InputConstants.Type.valueOf(((CommandKeybind)obj).keyType).getOrCreate(((CommandKeybind)obj).keyCode));
      } catch (Throwable throwable) {
         obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      Key UNKNOWN = InputConstants.UNKNOWN;
      Key key = (Key)(KotlinResultUtils.isFailure(obj) ? UNKNOWN : obj);
      int modifiers3 = this.modifiers;
      Key key2 = key;
      this.entry = new Keybind(key2, modifiers3);
      this.text = StringsKt.isBlank(this.command)
         ? "Empty command"
         : (this.command.startsWith("/") ? this.command : "/" + this.command);
   }

   public CommandKeybind(int idx, String str, int index, String str2, KeybindContext keybindContext, int offset, SerializationConstructorMarker serializationMarker) {
      if ((0 & idx) != 0) {
         PluginExceptionsKt.throwMissingFieldException(idx, 0, CommandKeybind.Serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((idx & 1) == 0) {
         this.keyType = "KEYSYM";
      } else {
         this.keyType = str;
      }

      if ((idx & 2) == 0) {
         this.keyCode = -1;
      } else {
         this.keyCode = index;
      }

      if ((idx & 4) == 0) {
         this.command = "";
      } else {
         this.command = str2;
      }

      if ((idx & 8) == 0) {
         this.mode = KeybindContext.OUTSIDE_GUI;
      } else {
         this.mode = keybindContext;
      }

      if ((idx & 16) == 0) {
         this.modifiers = 0;
      } else {
         this.modifiers = offset;
      }


      Object obj;
      try {
         obj = this;
         obj = KotlinResultUtils.of(com.mojang.blaze3d.platform.InputConstants.Type.valueOf(((CommandKeybind)obj).keyType).getOrCreate(((CommandKeybind)obj).keyCode));
      } catch (Throwable throwable) {
         obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      Key UNKNOWN = InputConstants.UNKNOWN;
      Key key = (Key)(KotlinResultUtils.isFailure(obj) ? UNKNOWN : obj);
      int modifiers2 = this.modifiers;
      Key key2 = key;
      this.entry = new Keybind(key2, modifiers2);
      this.text = StringsKt.isBlank(this.command)
         ? "Empty command"
         : (this.command.startsWith("/") ? this.command : "/" + this.command);
   }

   public CommandKeybind(String str, int idx, String str2, KeybindContext keybindContext, int index, int offset, DefaultConstructorMarker defaultMarker) {
      if ((offset & 1) != 0) {
         str = "KEYSYM";
      }

      if ((offset & 2) != 0) {
         idx = -1;
      }

      if ((offset & 4) != 0) {
         str2 = "";
      }

      if ((offset & 8) != 0) {
         keybindContext = KeybindContext.OUTSIDE_GUI;
      }

      if ((offset & 16) != 0) {
         index = 0;
      }

      this(str, idx, str2, keybindContext, index);
   }

   public CommandKeybind() {
      this(null, 0, null, null, 0, 31, null);
   }

   static {
      Lazy[] lazys = new Lazy[]{null, null, null, LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) CommandKeybind::createSerializer)), null};
      childSerializers = lazys;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof CommandKeybind)) {
         return false;
      } else {
         CommandKeybind commandKeybind = (CommandKeybind)other;
         if (!Objects.equals(this.keyType, commandKeybind.keyType)) {
            return false;
         } else if (this.keyCode != commandKeybind.keyCode) {
            return false;
         } else if (!Objects.equals(this.command, commandKeybind.command)) {
            return false;
         } else {
            return !(this.mode != commandKeybind.mode) && (this.modifiers == commandKeybind.modifiers);
         }
      }
   }

   @Override
   public String toString() {
      int modifiers2 = this.modifiers;
      KeybindContext mode2 = this.mode;
      String command2 = this.command;
      int keyCode2 = this.keyCode;
      String keyType2 = this.keyType;
      return "CommandKeybind(keyType=" + keyType2 + ", keyCode=" + keyCode2 + ", command=" + command2 + ", mode=" + mode2 + ", modifiers=" + modifiers2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.keyType.hashCode();
      idx = idx * 31 + Integer.hashCode(this.keyCode);
      idx = idx * 31 + this.command.hashCode();
      idx = idx * 31 + this.mode.hashCode();
      return idx * 31 + Integer.hashCode(this.modifiers);
   }

   public static final KSerializer createSerializer() {
      return EnumsKt.createSimpleEnumSerializer("zip.nebula.client.config.setting.KeybindContext", KeybindContext.values());
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   @JvmStatic
   public static final void writeSelf(CommandKeybind commandKeybind, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = childSerializers;
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (!Objects.equals(commandKeybind.keyType, "KEYSYM"))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 0, commandKeybind.keyType);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (commandKeybind.keyCode != -1)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 1, commandKeybind.keyCode);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (!Objects.equals(commandKeybind.command, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 2, commandKeybind.command);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (commandKeybind.mode != KeybindContext.OUTSIDE_GUI)) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 3, (SerializationStrategy)lazys[3].getValue(), commandKeybind.mode);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (commandKeybind.modifiers != 0)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 4, commandKeybind.modifiers);
      }
   }

   public final String getCommand() {
      return this.command;
   }

   public final KeybindContext getMode() {
      return this.mode;
   }

   public final CommandKeybind resolveCommandKeybind(Keybind keybind) {
      Keybind keybind2 = keybind.getKeybind();
      return copyWithDefaults(this, keybind2.getKey().getType().name(), keybind2.getKey().getValue(), null, null, keybind2.getModifiers(), 12, null);
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final CommandKeybind.Serializer INSTANCE = new CommandKeybind.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, CommandKeybind commandKeybind) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         CommandKeybind.writeSelf(commandKeybind, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final CommandKeybind deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         int index = 0;
         String text2 = null;
         KeybindContext keybindContext = null;
         int index2 = 0;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = CommandKeybind.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            index = compositeDecoder.decodeIntElement(serialDescriptor, 1);
            idx |= 2;
            text2 = compositeDecoder.decodeStringElement(serialDescriptor, 2);
            idx |= 4;
            keybindContext = (KeybindContext)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)childSerializers2[3].getValue(), keybindContext);
            idx |= 8;
            index2 = compositeDecoder.decodeIntElement(serialDescriptor, 4);
            idx |= 16;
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
                     text2 = compositeDecoder.decodeStringElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  case 3:
                     keybindContext = (KeybindContext)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)childSerializers2[3].getValue(), keybindContext);
                     idx |= 8;
                     break;
                  case 4:
                     index2 = compositeDecoder.decodeIntElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  default:
                     throw new UnknownFieldException(index3);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new CommandKeybind(idx, str, index, text2, keybindContext, index2, null);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.command.CommandKeybind", INSTANCE, 5
         );
         pluginGeneratedSerialDescriptor.addElement("keyType", true);
         pluginGeneratedSerialDescriptor.addElement("keyCode", true);
         pluginGeneratedSerialDescriptor.addElement("command", true);
         pluginGeneratedSerialDescriptor.addElement("mode", true);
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
         this.serializeTyped(encoder, (CommandKeybind)obj);
      }


      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = CommandKeybind.getChildSerializers();
         return new KSerializer[]{
            StringSerializer.INSTANCE, IntSerializer.INSTANCE, StringSerializer.INSTANCE, (KSerializer)childSerializers2[3].getValue(), IntSerializer.INSTANCE
         };
      }
   }

   public static final class Companion {
      public final KSerializer createSerializer() {
         return CommandKeybind.Serializer.INSTANCE;
      }

      public Companion() {
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
