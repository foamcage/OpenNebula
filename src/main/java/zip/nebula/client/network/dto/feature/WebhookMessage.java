package zip.nebula.client.network.dto.feature;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmField;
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
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.config.EventBinding;
@Serializable
public final class WebhookMessage {
   public final String content;
   public final String username;
   public final String avatarUrl;
   public final WebhookEmbed embed;
   @JvmField
   public static final int COMPOSE_STABILITY = 8;

   public WebhookMessage(String content2, String username2, String avatarUrl2, WebhookEmbed embed2) {
      this.content = content2;
      this.username = username2;
      this.avatarUrl = avatarUrl2;
      this.embed = embed2;
   }

   public WebhookMessage(String str, String str2, String str3, WebhookEmbed webhookEmbed, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         str = "";
      }

      if ((idx & 2) != 0) {
         str2 = "";
      }

      if ((idx & 4) != 0) {
         str3 = "";
      }

      if ((idx & 8) != 0) {
         webhookEmbed = new WebhookEmbed(null, null, null, null, false, null, null, null, null, null, null, null, false, null, 16383, null);
      }

      this(str, str2, str3, webhookEmbed);
   }

   public final String getContent() {
      return this.content;
   }

   public final String getUsername() {
      return this.username;
   }

   public final String getAvatarUrl() {
      return this.avatarUrl;
   }

   public final WebhookEmbed getEmbed() {
      return this.embed;
   }

   @Override
   public String toString() {
      WebhookEmbed embed2 = this.embed;
      String avatarUrl2 = this.avatarUrl;
      String username2 = this.username;
      String content2 = this.content;
      return "WebhookMessage(content=" + content2 + ", username=" + username2 + ", avatarUrl=" + avatarUrl2 + ", embed=" + embed2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.content.hashCode();
      idx = idx * 31 + this.username.hashCode();
      idx = idx * 31 + this.avatarUrl.hashCode();
      return idx * 31 + (this.embed == null ? 0 : this.embed.hashCode());
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof WebhookMessage)) {
         return false;
      } else {
         WebhookMessage webhookMessage = (WebhookMessage)other;
         if (!Objects.equals(this.content, webhookMessage.content)) {
            return false;
         } else if (!Objects.equals(this.username, webhookMessage.username)) {
            return false;
         } else {
            return (Objects.equals(this.avatarUrl, webhookMessage.avatarUrl)) && (Objects.equals(this.embed, webhookMessage.embed));
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(WebhookMessage webhookMessage, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (!Objects.equals(webhookMessage.content, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 0, webhookMessage.content);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (!Objects.equals(webhookMessage.username, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 1, webhookMessage.username);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (!Objects.equals(webhookMessage.avatarUrl, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 2, webhookMessage.avatarUrl);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (!Objects.equals(
            webhookMessage.embed, new WebhookEmbed(null, null, null, null, false, null, null, null, null, null, null, null, false, null, 16383, null)
         ))) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 3, WebhookEmbed.Serializer.INSTANCE, webhookMessage.embed);
      }
   }

   public WebhookMessage(int idx, String str, String str2, String str3, WebhookEmbed webhookEmbed, SerializationConstructorMarker serializationMarker) {
      if ((0 & idx) != 0) {
         PluginExceptionsKt.throwMissingFieldException(idx, 0, WebhookMessage.Serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((idx & 1) == 0) {
         this.content = "";
      } else {
         this.content = str;
      }

      if ((idx & 2) == 0) {
         this.username = "";
      } else {
         this.username = str2;
      }

      if ((idx & 4) == 0) {
         this.avatarUrl = "";
      } else {
         this.avatarUrl = str3;
      }

      if ((idx & 8) == 0) {
         this.embed = new WebhookEmbed(null, null, null, null, false, null, null, null, null, null, null, null, false, null, 16383, null);
      } else {
         this.embed = webhookEmbed;
      }
   }

   public WebhookMessage() {
      this(null, null, null, null, 15, null);
   }


   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final WebhookMessage.Serializer INSTANCE = new WebhookMessage.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, WebhookMessage webhookMessage) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         WebhookMessage.writeSelf(webhookMessage, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final WebhookMessage deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         String text = null;
         String text2 = null;
         WebhookEmbed webhookEmbed = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
            idx |= 2;
            text2 = compositeDecoder.decodeStringElement(serialDescriptor, 2);
            idx |= 4;
            webhookEmbed = (WebhookEmbed)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 3, WebhookEmbed.Serializer.INSTANCE, webhookEmbed);
            idx |= 8;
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
                     text2 = compositeDecoder.decodeStringElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  case 3:
                     webhookEmbed = (WebhookEmbed)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 3, WebhookEmbed.Serializer.INSTANCE, webhookEmbed);
                     idx |= 8;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new WebhookMessage(idx, str, text, text2, webhookEmbed, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(WebhookEmbed.Serializer.INSTANCE)
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (WebhookMessage)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.network.dto.WebhookMessage", INSTANCE, 4
         );
         pluginGeneratedSerialDescriptor.addElement("content", true);
         pluginGeneratedSerialDescriptor.addElement("username", true);
         pluginGeneratedSerialDescriptor.addElement("avatarUrl", true);
         pluginGeneratedSerialDescriptor.addElement("embed", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }
}
