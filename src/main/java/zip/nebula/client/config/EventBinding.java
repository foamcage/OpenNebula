package zip.nebula.client.config;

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
import zip.nebula.client.network.dto.feature.WebhookMessage;
@Serializable
public final class EventBinding {
   public final String id;
   public final boolean enabled;
   public final String eventType;
   public final String webhookUrl;
   public final WebhookMessage message;
   public static final int count;

   public final String getId() {
      return this.id;
   }


   public static EventBinding copyWithDefaults(
      EventBinding eventBinding, String str, boolean flag, String str2, String str3, WebhookMessage webhookMessage, int idx, Object obj
   ) {
      if ((idx & 1) != 0) {
         str = eventBinding.id;
      }

      if ((idx & 2) != 0) {
         flag = eventBinding.enabled;
      }

      if ((idx & 4) != 0) {
         str2 = eventBinding.eventType;
      }

      if ((idx & 8) != 0) {
         str3 = eventBinding.webhookUrl;
      }

      if ((idx & 16) != 0) {
         webhookMessage = eventBinding.message;
      }

      return eventBinding.copy(str, flag, str2, str3, webhookMessage);
   }

   public final String getWebhookUrl() {
      return this.webhookUrl;
   }

   public final WebhookMessage getMessage() {
      return this.message;
   }


   public final String getEventType() {
      return this.eventType;
   }

   @JvmStatic
   public static final void writeSelf(EventBinding eventBinding, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (!Objects.equals(eventBinding.id, java.util.UUID.randomUUID().toString()))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 0, eventBinding.id);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (!eventBinding.enabled)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 1, eventBinding.enabled);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (!Objects.equals(eventBinding.eventType, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 2, eventBinding.eventType);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (!Objects.equals(eventBinding.webhookUrl, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 3, eventBinding.webhookUrl);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (!Objects.equals(eventBinding.message, new WebhookMessage(null, null, null, null, 15, null)))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 4, WebhookMessage.Serializer.INSTANCE, eventBinding.message);
      }
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final EventBinding copy(String str, boolean flag, String str2, String str3, WebhookMessage webhookMessage) {
      return new EventBinding(str, flag, str2, str3, webhookMessage);
   }

   public EventBinding() {
      this(null, false, null, null, null, 31, null);
   }

   public EventBinding(int idx, String str, boolean flag, String str2, String str3, WebhookMessage webhookMessage, SerializationConstructorMarker serializationMarker) {
      if ((0 & idx) != 0) {
         PluginExceptionsKt.throwMissingFieldException(idx, 0, EventBinding.Serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((idx & 1) == 0) {
         this.id = java.util.UUID.randomUUID().toString();
      } else {
         this.id = str;
      }

      if ((idx & 2) == 0) {
         this.enabled = true;
      } else {
         this.enabled = flag;
      }

      if ((idx & 4) == 0) {
         this.eventType = "";
      } else {
         this.eventType = str2;
      }

      if ((idx & 8) == 0) {
         this.webhookUrl = "";
      } else {
         this.webhookUrl = str3;
      }

      if ((idx & 16) == 0) {
         this.message = new WebhookMessage(null, null, null, null, 15, null);
      } else {
         this.message = webhookMessage;
      }
   }

   public EventBinding(String id2, boolean enabled2, String eventType2, String webhookUrl2, WebhookMessage message2) {
      super();
      this.id = id2;
      this.enabled = enabled2;
      this.eventType = eventType2;
      this.webhookUrl = webhookUrl2;
      this.message = message2;
   }

   public EventBinding(String str, boolean flag, String str2, String str3, WebhookMessage webhookMessage, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         str = java.util.UUID.randomUUID().toString();
      }

      if ((idx & 2) != 0) {
         flag = true;
      }

      if ((idx & 4) != 0) {
         str2 = "";
      }

      if ((idx & 8) != 0) {
         str3 = "";
      }

      if ((idx & 16) != 0) {
         webhookMessage = new WebhookMessage(null, null, null, null, 15, null);
      }

      this(str, flag, str2, str3, webhookMessage);
   }

   static {

      count = 8;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof EventBinding)) {
         return false;
      } else {
         EventBinding eventBinding = (EventBinding)other;
         if (!Objects.equals(this.id, eventBinding.id)) {
            return false;
         } else if (this.enabled != eventBinding.enabled) {
            return false;
         } else if (!Objects.equals(this.eventType, eventBinding.eventType)) {
            return false;
         } else {
            return (Objects.equals(this.webhookUrl, eventBinding.webhookUrl)) && (Objects.equals(this.message, eventBinding.message));
         }
      }
   }

   @Override
   public String toString() {
      WebhookMessage message2 = this.message;
      String webhookUrl2 = this.webhookUrl;
      String eventType2 = this.eventType;
      boolean enabled2 = this.enabled;
      String id2 = this.id;
      return "EventBinding(id=" + id2 + ", enabled=" + enabled2 + ", eventType=" + eventType2 + ", webhookUrl=" + webhookUrl2 + ", message=" + message2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.id.hashCode();
      idx = idx * 31 + Boolean.hashCode(this.enabled);
      idx = idx * 31 + this.eventType.hashCode();
      idx = idx * 31 + this.webhookUrl.hashCode();
      return idx * 31 + this.message.hashCode();
   }


   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final EventBinding.Serializer INSTANCE = new EventBinding.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final EventBinding deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         boolean matched = false;
         String text = null;
         String text2 = null;
         WebhookMessage webhookMessage = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 1);
            idx |= 2;
            text = compositeDecoder.decodeStringElement(serialDescriptor, 2);
            idx |= 4;
            text2 = compositeDecoder.decodeStringElement(serialDescriptor, 3);
            idx |= 8;
            webhookMessage = (WebhookMessage)compositeDecoder.decodeSerializableElement(serialDescriptor, 4, WebhookMessage.Serializer.INSTANCE, webhookMessage);
            idx |= 16;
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
                     matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  case 2:
                     text = compositeDecoder.decodeStringElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  case 3:
                     text2 = compositeDecoder.decodeStringElement(serialDescriptor, 3);
                     idx |= 8;
                     break;
                  case 4:
                     webhookMessage = (WebhookMessage)compositeDecoder.decodeSerializableElement(serialDescriptor, 4, WebhookMessage.Serializer.INSTANCE, webhookMessage);
                     idx |= 16;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new EventBinding(idx, str, matched, text, text2, webhookMessage, null);
      }

      public final void serializeTyped(Encoder encoder, EventBinding eventBinding) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         EventBinding.writeSelf(eventBinding, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.config.EventBinding", INSTANCE, 5
         );
         pluginGeneratedSerialDescriptor.addElement("id", true);
         pluginGeneratedSerialDescriptor.addElement("enabled", true);
         pluginGeneratedSerialDescriptor.addElement("eventType", true);
         pluginGeneratedSerialDescriptor.addElement("webhookUrl", true);
         pluginGeneratedSerialDescriptor.addElement("message", true);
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
         this.serializeTyped(encoder, (EventBinding)obj);
      }


      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{
            StringSerializer.INSTANCE, BooleanSerializer.INSTANCE, StringSerializer.INSTANCE, StringSerializer.INSTANCE, WebhookMessage.Serializer.INSTANCE
         };
      }
   }
}
