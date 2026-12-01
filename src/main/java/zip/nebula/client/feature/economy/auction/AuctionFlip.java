package zip.nebula.client.feature.economy.auction;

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
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.LongSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class AuctionFlip {
   public static final AuctionFlip.Companion COMPANION = new AuctionFlip.Companion(null);
   public final String id;
   public final long startingBid;
   public final long purchaseAt;
   public final String itemName;
   public final long target;
   public final double exactVolume;
   public final double globalVolume;
   public final String finder;
   public final String tag;

   public final String getId() {
      return this.id;
   }

   public final long getStartingBid() {
      return this.startingBid;
   }

   public final String getItemName() {
      return this.itemName;
   }

   public final long getTarget() {
      return this.target;
   }

   public final String getFinder() {
      return this.finder;
   }

   @Override
   public String toString() {
      String tag2 = this.tag;
      String finder2 = this.finder;
      double globalVolume2 = this.globalVolume;
      double exactVolume2 = this.exactVolume;
      long target2 = this.target;
      String itemName2 = this.itemName;
      long purchaseAt2 = this.purchaseAt;
      long startingBid2 = this.startingBid;
      String id2 = this.id;
      return "AuctionFlip(id="
         + id2
         + ", startingBid="
         + startingBid2
         + ", purchaseAt="
         + purchaseAt2
         + ", itemName="
         + itemName2
         + ", target="
         + target2
         + ", exactVolume="
         + exactVolume2
         + ", globalVolume="
         + globalVolume2
         + ", finder="
         + finder2
         + ", tag="
         + tag2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.id.hashCode();
      idx = idx * 31 + Long.hashCode(this.startingBid);
      idx = idx * 31 + Long.hashCode(this.purchaseAt);
      idx = idx * 31 + this.itemName.hashCode();
      idx = idx * 31 + Long.hashCode(this.target);
      idx = idx * 31 + Double.hashCode(this.exactVolume);
      idx = idx * 31 + Double.hashCode(this.globalVolume);
      idx = idx * 31 + this.finder.hashCode();
      return idx * 31 + this.tag.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AuctionFlip)) {
         return false;
      } else {
         AuctionFlip auctionFlip = (AuctionFlip)other;
         if (!Objects.equals(this.id, auctionFlip.id)) {
            return false;
         } else if (this.startingBid != auctionFlip.startingBid) {
            return false;
         } else if (this.purchaseAt != auctionFlip.purchaseAt) {
            return false;
         } else if (!Objects.equals(this.itemName, auctionFlip.itemName)) {
            return false;
         } else if (this.target != auctionFlip.target) {
            return false;
         } else if (Double.compare(this.exactVolume, auctionFlip.exactVolume) != 0) {
            return false;
         } else if (Double.compare(this.globalVolume, auctionFlip.globalVolume) != 0) {
            return false;
         } else {
            return (Objects.equals(this.finder, auctionFlip.finder)) && (Objects.equals(this.tag, auctionFlip.tag));
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(AuctionFlip auctionFlip, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeStringElement(serialDescriptor, 0, auctionFlip.id);
      compositeEncoder.encodeLongElement(serialDescriptor, 1, auctionFlip.startingBid);
      compositeEncoder.encodeLongElement(serialDescriptor, 2, auctionFlip.purchaseAt);
      compositeEncoder.encodeStringElement(serialDescriptor, 3, auctionFlip.itemName);
      compositeEncoder.encodeLongElement(serialDescriptor, 4, auctionFlip.target);
      compositeEncoder.encodeDoubleElement(serialDescriptor, 5, auctionFlip.exactVolume);
      compositeEncoder.encodeDoubleElement(serialDescriptor, 6, auctionFlip.globalVolume);
      compositeEncoder.encodeStringElement(serialDescriptor, 7, auctionFlip.finder);
      compositeEncoder.encodeStringElement(serialDescriptor, 8, auctionFlip.tag);
   }

   public AuctionFlip(
      int idx,
      String id2,
      long startingBid2,
      long purchaseAt2,
      String itemName2,
      long target2,
      double exactVolume2,
      double globalVolume2,
      String finder2,
      String tag2,
      SerializationConstructorMarker serializationMarker
   ) {
      if (511 != (511 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 511, AuctionFlip.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.id = id2;
      this.startingBid = startingBid2;
      this.purchaseAt = purchaseAt2;
      this.itemName = itemName2;
      this.target = target2;
      this.exactVolume = exactVolume2;
      this.globalVolume = globalVolume2;
      this.finder = finder2;
      this.tag = tag2;
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final AuctionFlip.Serializer INSTANCE = new AuctionFlip.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, AuctionFlip auctionFlip) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         AuctionFlip.writeSelf(auctionFlip, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final AuctionFlip deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         long val = 0L;
         long val2 = 0L;
         String text = null;
         long val3 = 0L;
         double value = 0.0;
         double value2 = 0.0;
         String text2 = null;
         String text3 = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            val = compositeDecoder.decodeLongElement(serialDescriptor, 1);
            idx |= 2;
            val2 = compositeDecoder.decodeLongElement(serialDescriptor, 2);
            idx |= 4;
            text = compositeDecoder.decodeStringElement(serialDescriptor, 3);
            idx |= 8;
            val3 = compositeDecoder.decodeLongElement(serialDescriptor, 4);
            idx |= 16;
            value = compositeDecoder.decodeDoubleElement(serialDescriptor, 5);
            idx |= 32;
            value2 = compositeDecoder.decodeDoubleElement(serialDescriptor, 6);
            idx |= 64;
            text2 = compositeDecoder.decodeStringElement(serialDescriptor, 7);
            idx |= 128;
            text3 = compositeDecoder.decodeStringElement(serialDescriptor, 8);
            idx |= 256;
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
                     val = compositeDecoder.decodeLongElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  case 2:
                     val2 = compositeDecoder.decodeLongElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  case 3:
                     text = compositeDecoder.decodeStringElement(serialDescriptor, 3);
                     idx |= 8;
                     break;
                  case 4:
                     val3 = compositeDecoder.decodeLongElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  case 5:
                     value = compositeDecoder.decodeDoubleElement(serialDescriptor, 5);
                     idx |= 32;
                     break;
                  case 6:
                     value2 = compositeDecoder.decodeDoubleElement(serialDescriptor, 6);
                     idx |= 64;
                     break;
                  case 7:
                     text2 = compositeDecoder.decodeStringElement(serialDescriptor, 7);
                     idx |= 128;
                     break;
                  case 8:
                     text3 = compositeDecoder.decodeStringElement(serialDescriptor, 8);
                     idx |= 256;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new AuctionFlip(idx, str, val, val2, text, val3, value, value2, text2, text3, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{
            StringSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (AuctionFlip)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.economy.AuctionFlip", INSTANCE, 9
         );
         pluginGeneratedSerialDescriptor.addElement("id", false);
         pluginGeneratedSerialDescriptor.addElement("startingBid", false);
         pluginGeneratedSerialDescriptor.addElement("purchaseAt", false);
         pluginGeneratedSerialDescriptor.addElement("itemName", false);
         pluginGeneratedSerialDescriptor.addElement("target", false);
         pluginGeneratedSerialDescriptor.addElement("exactVolume", false);
         pluginGeneratedSerialDescriptor.addElement("globalVolume", false);
         pluginGeneratedSerialDescriptor.addElement("finder", false);
         pluginGeneratedSerialDescriptor.addElement("tag", false);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

   public static final class Companion {
      public Companion() {
      }

      public final KSerializer serializer() {
         return AuctionFlip.Serializer.INSTANCE;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
