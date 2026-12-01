package zip.nebula.client.network.dto.feature;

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
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.config.EventBinding;
@Serializable
public final class WebhookField {
   public final String name;
   public final String value;
   public final boolean inline;

   public WebhookField(String name2, String value2, boolean inline2) {
      this.name = name2;
      this.value = value2;
      this.inline = inline2;
   }

   public WebhookField(String str, String str2, boolean flag, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         str = "";
      }

      if ((idx & 2) != 0) {
         str2 = "";
      }

      if ((idx & 4) != 0) {
         flag = true;
      }

      this(str, str2, flag);
   }

   public final String getName() {
      return this.name;
   }

   public final String getValue() {
      return this.value;
   }

   public final boolean isInline() {
      return this.inline;
   }

   public final WebhookField copy(String str, String str2, boolean flag) {
      return new WebhookField(str, str2, flag);
   }

   public static WebhookField copyWithDefaults(WebhookField webhookField, String str, String str2, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         str = webhookField.name;
      }

      if ((idx & 2) != 0) {
         str2 = webhookField.value;
      }

      if ((idx & 4) != 0) {
         flag = webhookField.inline;
      }

      return webhookField.copy(str, str2, flag);
   }

   @Override
   public String toString() {
      boolean inline2 = this.inline;
      String value2 = this.value;
      String name2 = this.name;
      return "WebhookField(name=" + name2 + ", value=" + value2 + ", inline=" + inline2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.name.hashCode();
      idx = idx * 31 + this.value.hashCode();
      return idx * 31 + Boolean.hashCode(this.inline);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof WebhookField)) {
         return false;
      } else {
         WebhookField webhookField = (WebhookField)other;
         if (!Objects.equals(this.name, webhookField.name)) {
            return false;
         } else {
            return (Objects.equals(this.value, webhookField.value)) && (this.inline == webhookField.inline);
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(WebhookField webhookField, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (!Objects.equals(webhookField.name, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 0, webhookField.name);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (!Objects.equals(webhookField.value, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 1, webhookField.value);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (!webhookField.inline)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 2, webhookField.inline);
      }
   }

   public WebhookField(int idx, String str, String str2, boolean flag, SerializationConstructorMarker serializationMarker) {
      if ((0 & idx) != 0) {
         PluginExceptionsKt.throwMissingFieldException(idx, 0, WebhookField.Serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((idx & 1) == 0) {
         this.name = "";
      } else {
         this.name = str;
      }

      if ((idx & 2) == 0) {
         this.value = "";
      } else {
         this.value = str2;
      }

      if ((idx & 4) == 0) {
         this.inline = true;
      } else {
         this.inline = flag;
      }
   }

   public WebhookField() {
      this(null, null, false, 7, null);
   }


   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final WebhookField.Serializer INSTANCE = new WebhookField.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, WebhookField webhookField) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         WebhookField.writeSelf(webhookField, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final WebhookField deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         String text = null;
         boolean matched = false;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
            idx |= 2;
            matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 2);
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
                     matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new WebhookField(idx, str, text, matched, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{StringSerializer.INSTANCE, StringSerializer.INSTANCE, BooleanSerializer.INSTANCE};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (WebhookField)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.network.dto.WebhookField", INSTANCE, 3
         );
         pluginGeneratedSerialDescriptor.addElement("name", true);
         pluginGeneratedSerialDescriptor.addElement("value", true);
         pluginGeneratedSerialDescriptor.addElement("inline", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }
}
