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
import zip.nebula.client.feature.economy.auction.AuctionMacroFeature;
@Serializable
public final class AuctionWebSocketMessage {
   public static final AuctionWebSocketMessage.Companion COMPANION = new AuctionWebSocketMessage.Companion(null);
   public final String type;
   public final Object data;
   @JvmField
   public static final SerialDescriptor CACHED_DESCRIPTOR;

   public AuctionWebSocketMessage(String type2, Object data2) {
      this.type = type2;
      this.data = data2;
   }

   public final String getType() {
      return this.type;
   }

   public final Object getData() {
      return this.data;
   }

   @Override
   public String toString() {
      return "WebSocketMessage(type=" + this.type + ", data=" + this.data + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.type.hashCode();
      return idx * 31 + (this.data == null ? 0 : this.data.hashCode());
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AuctionWebSocketMessage)) {
         return false;
      } else {
         AuctionWebSocketMessage auctionWebSocketMessage = (AuctionWebSocketMessage)other;
         return (Objects.equals(this.type, auctionWebSocketMessage.type)) && (Objects.equals(this.data, auctionWebSocketMessage.data));
      }
   }

   @JvmStatic
   public static final void writeSelf(AuctionWebSocketMessage auctionWebSocketMessage, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor, KSerializer kSerializer) {
      compositeEncoder.encodeStringElement(serialDescriptor, 0, auctionWebSocketMessage.type);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 1, kSerializer, auctionWebSocketMessage.data);
   }

   public AuctionWebSocketMessage(int idx, String type2, Object data2, SerializationConstructorMarker serializationMarker) {
      if (3 != (3 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 3, CACHED_DESCRIPTOR);
      }

      super();
      this.type = type2;
      this.data = data2;
   }

   static {
      PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
         "zip.nebula.client.network.dto.AuctionWebSocketMessage", null, 2
      );
      pluginGeneratedSerialDescriptor.addElement("type", false);
      pluginGeneratedSerialDescriptor.addElement("data", false);
      CACHED_DESCRIPTOR = pluginGeneratedSerialDescriptor;
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public final SerialDescriptor DESCRIPTOR;
      public KSerializer dataSerializer;

      public Serializer() {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.network.dto.AuctionWebSocketMessage", this, 2
         );
         pluginGeneratedSerialDescriptor.addElement("type", false);
         pluginGeneratedSerialDescriptor.addElement("data", false);
         this.DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }

      public final void serializeTyped(Encoder encoder, AuctionWebSocketMessage auctionWebSocketMessage) {
         SerialDescriptor DESCRIPTOR2 = this.DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(DESCRIPTOR2);
         AuctionWebSocketMessage.writeSelf(auctionWebSocketMessage, compositeEncoder, DESCRIPTOR2, this.dataSerializer);
         compositeEncoder.endStructure(DESCRIPTOR2);
      }

      public final AuctionWebSocketMessage deserializeTyped(Decoder decoder) {
         SerialDescriptor DESCRIPTOR2 = this.DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         Object obj = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(DESCRIPTOR2);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(DESCRIPTOR2, 0);
            idx |= 1;
            obj = compositeDecoder.decodeSerializableElement(DESCRIPTOR2, 1, this.dataSerializer, obj);
            idx |= 2;
         } else {
            while (flag) {
               int index = compositeDecoder.decodeElementIndex(DESCRIPTOR2);
               switch (index) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     str = compositeDecoder.decodeStringElement(DESCRIPTOR2, 0);
                     idx |= 1;
                     break;
                  case 1:
                     obj = compositeDecoder.decodeSerializableElement(DESCRIPTOR2, 1, this.dataSerializer, obj);
                     idx |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(DESCRIPTOR2);
         return new AuctionWebSocketMessage(idx, str, obj, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return this.DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{StringSerializer.INSTANCE, this.dataSerializer};
      }

      @Override
      public final KSerializer[] typeParametersSerializers() {
         return new KSerializer[]{this.dataSerializer};
      }

      public Serializer(KSerializer dataSerializer2) {
         this();
         this.dataSerializer = dataSerializer2;
      }

      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (AuctionWebSocketMessage)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }
   }

   public static final class Companion {
      public Companion() {
      }

      public final KSerializer serializer(KSerializer kSerializer) {
         return new AuctionWebSocketMessage.Serializer(kSerializer);
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
