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
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class AssetGrant {
   public static final AssetGrant.CompanionAlt Companion = new AssetGrant.CompanionAlt(null);
   public final int version;
   public final String revision;
   public final String cacheId;
   public final String key;
   public final String context;

   public final String getCacheId() {
      return this.cacheId;
   }

   @JvmStatic
   public static final void write$Self$zip_nebula_protocol(AssetGrant assetGrant, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeIntElement(serialDescriptor, 0, assetGrant.version);
      compositeEncoder.encodeStringElement(serialDescriptor, 1, assetGrant.revision);
      compositeEncoder.encodeStringElement(serialDescriptor, 2, assetGrant.cacheId);
      compositeEncoder.encodeStringElement(serialDescriptor, 3, assetGrant.key);
      compositeEncoder.encodeStringElement(serialDescriptor, 4, assetGrant.context);
   }

   public AssetGrant(int idx, int version2, String revision2, String cacheId2, String key2, String context2, SerializationConstructorMarker serializationMarker) {
      if (31 != (31 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 31, AssetGrant.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.version = version2;
      this.revision = revision2;
      this.cacheId = cacheId2;
      this.key = key2;
      this.context = context2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AssetGrant)) {
         return false;
      } else {
         AssetGrant assetGrant = (AssetGrant)other;
         if (this.version != assetGrant.version) {
            return false;
         } else if (!Objects.equals(this.revision, assetGrant.revision)) {
            return false;
         } else if (!Objects.equals(this.cacheId, assetGrant.cacheId)) {
            return false;
         } else {
            return (Objects.equals(this.key, assetGrant.key)) && (Objects.equals(this.context, assetGrant.context));
         }
      }
   }

   @Override
   public String toString() {
      return "AssetGrant(version="
         + this.version
         + ", revision="
         + this.revision
         + ", cacheId="
         + this.cacheId
         + ", key="
         + this.key
         + ", context="
         + this.context
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.version);
      idx = idx * 31 + this.revision.hashCode();
      idx = idx * 31 + this.cacheId.hashCode();
      idx = idx * 31 + this.key.hashCode();
      return idx * 31 + this.context.hashCode();
   }

   public final String getKey() {
      return this.key;
   }

   public final int getVersion() {
      return this.version;
   }

   public final String getContext() {
      return this.context;
   }

   public final String getRevision() {
      return this.revision;
   }

   public static final class CompanionAlt {
      public CompanionAlt() {
      }

      public CompanionAlt(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public final KSerializer serializer() {
         return AssetGrant.Serializer.INSTANCE;
      }
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public final static class Serializer implements GeneratedSerializer {
      public static final AssetGrant.Serializer INSTANCE = new AssetGrant.Serializer();
      public static final SerialDescriptor descriptor;

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("zip.nebula.client.AssetGrant", INSTANCE, 5);
         pluginGeneratedSerialDescriptor.addElement("version", false);
         pluginGeneratedSerialDescriptor.addElement("revision", false);
         pluginGeneratedSerialDescriptor.addElement("cacheId", false);
         pluginGeneratedSerialDescriptor.addElement("key", false);
         pluginGeneratedSerialDescriptor.addElement("context", false);
         descriptor = pluginGeneratedSerialDescriptor;
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      public final AssetGrant deserialize(Decoder decoder) {
         SerialDescriptor serialDescriptor = descriptor;
         boolean flag = true;
         int idx = 0;
         int index = 0;
         String str = null;
         String text = null;
         String text2 = null;
         String text3 = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            index = compositeDecoder.decodeIntElement(serialDescriptor, 0);
            idx |= 1;
            str = compositeDecoder.decodeStringElement(serialDescriptor, 1);
            idx |= 2;
            text = compositeDecoder.decodeStringElement(serialDescriptor, 2);
            idx |= 4;
            text2 = compositeDecoder.decodeStringElement(serialDescriptor, 3);
            idx |= 8;
            text3 = compositeDecoder.decodeStringElement(serialDescriptor, 4);
            idx |= 16;
         } else {
            while (flag) {
               int index2 = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index2) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     index = compositeDecoder.decodeIntElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     str = compositeDecoder.decodeStringElement(serialDescriptor, 1);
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
                     text3 = compositeDecoder.decodeStringElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  default:
                     throw new UnknownFieldException(index2);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new AssetGrant(idx, index, str, text, text2, text3, null);
      }

      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serialize(encoder, (AssetGrant)obj);
      }

      public final void serialize(Encoder encoder, AssetGrant assetGrant) {
         SerialDescriptor serialDescriptor = descriptor;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         AssetGrant.write$Self$zip_nebula_protocol(assetGrant, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }


      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{
            IntSerializer.INSTANCE, StringSerializer.INSTANCE, StringSerializer.INSTANCE, StringSerializer.INSTANCE, StringSerializer.INSTANCE
         };
      }
   }
}
