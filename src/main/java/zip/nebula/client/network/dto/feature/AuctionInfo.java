package zip.nebula.client.network.dto.feature;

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
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class AuctionInfo {
   public static final AuctionInfo.CompanionAlt Companion = new AuctionInfo.CompanionAlt(null);
   public final String username;
   public final double price;
   public final String itemBytes;
   public final boolean listedByUser;

   public AuctionInfo(String username2, double price2, String itemBytes2, boolean listedByUser2) {
      this.username = username2;
      this.price = price2;
      this.itemBytes = itemBytes2;
      this.listedByUser = listedByUser2;
   }

   @Override
   public String toString() {
      return "AuctionInfo(username=" + this.username + ", price=" + this.price + ", itemBytes=" + this.itemBytes + ", listedByUser=" + this.listedByUser + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.username.hashCode();
      idx = idx * 31 + Double.hashCode(this.price);
      idx = idx * 31 + this.itemBytes.hashCode();
      return idx * 31 + Boolean.hashCode(this.listedByUser);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AuctionInfo)) {
         return false;
      } else {
         AuctionInfo auctionInfo = (AuctionInfo)other;
         if (!Objects.equals(this.username, auctionInfo.username)) {
            return false;
         } else if (Double.compare(this.price, auctionInfo.price) != 0) {
            return false;
         } else {
            return (Objects.equals(this.itemBytes, auctionInfo.itemBytes)) && (this.listedByUser == auctionInfo.listedByUser);
         }
      }
   }

   @JvmStatic
   public static final void write$Self$zip_nebula_protocol(AuctionInfo auctionInfo, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeStringElement(serialDescriptor, 0, auctionInfo.username);
      compositeEncoder.encodeDoubleElement(serialDescriptor, 1, auctionInfo.price);
      compositeEncoder.encodeStringElement(serialDescriptor, 2, auctionInfo.itemBytes);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (auctionInfo.listedByUser)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 3, auctionInfo.listedByUser);
      }
   }

   public AuctionInfo(int idx, String username2, double price2, String itemBytes2, boolean flag, SerializationConstructorMarker serializationMarker) {
      if (7 != (7 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 7, AuctionInfo.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.username = username2;
      this.price = price2;
      this.itemBytes = itemBytes2;
      if ((idx & 8) == 0) {
         this.listedByUser = false;
      } else {
         this.listedByUser = flag;
      }
   }

   public static final class CompanionAlt {
      public CompanionAlt() {
      }

      public final KSerializer serializer() {
         return AuctionInfo.Serializer.INSTANCE;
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
      public static final AuctionInfo.Serializer INSTANCE = new AuctionInfo.Serializer();
      public static final SerialDescriptor descriptor;

      public final void serialize(Encoder encoder, AuctionInfo auctionInfo) {
         SerialDescriptor serialDescriptor = descriptor;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         AuctionInfo.write$Self$zip_nebula_protocol(auctionInfo, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final AuctionInfo deserialize(Decoder decoder) {
         SerialDescriptor serialDescriptor = descriptor;
         boolean flag = true;
         int idx = 0;
         String str = null;
         double value = 0.0;
         String text = null;
         boolean matched = false;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            value = compositeDecoder.decodeDoubleElement(serialDescriptor, 1);
            idx |= 2;
            text = compositeDecoder.decodeStringElement(serialDescriptor, 2);
            idx |= 4;
            matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 3);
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
                     value = compositeDecoder.decodeDoubleElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  case 2:
                     text = compositeDecoder.decodeStringElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  case 3:
                     matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 3);
                     idx |= 8;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new AuctionInfo(idx, str, value, text, matched, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{StringSerializer.INSTANCE, DoubleSerializer.INSTANCE, StringSerializer.INSTANCE, BooleanSerializer.INSTANCE};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serialize(encoder, (AuctionInfo)obj);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("zip.nebula.client.AuctionInfo", INSTANCE, 4);
         pluginGeneratedSerialDescriptor.addElement("username", false);
         pluginGeneratedSerialDescriptor.addElement("price", false);
         pluginGeneratedSerialDescriptor.addElement("itemBytes", false);
         pluginGeneratedSerialDescriptor.addElement("listedByUser", true);
         descriptor = pluginGeneratedSerialDescriptor;
      }
   }
}
