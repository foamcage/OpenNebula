package zip.nebula.client.network.dto.feature;

import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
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
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.assets.AssetRepository;
@Serializable
public final class ChangelogResponse {
   public static final ChangelogResponse.Companion COMPANION = new ChangelogResponse.Companion(null);
   public final String id;
   public final String version;
   public final String title;
   public final String description;
   public final String content;
   public final boolean published;
   public final String createdAt;
   public final String publishedAt;

   @JvmStatic
   public static final void writeSelf(ChangelogResponse changelogResponse, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeStringElement(serialDescriptor, 0, changelogResponse.id);
      compositeEncoder.encodeStringElement(serialDescriptor, 1, changelogResponse.version);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (changelogResponse.title != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 2, StringSerializer.INSTANCE, changelogResponse.title);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (changelogResponse.description != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 3, StringSerializer.INSTANCE, changelogResponse.description);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (changelogResponse.content != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 4, StringSerializer.INSTANCE, changelogResponse.content);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 5)) || (changelogResponse.published)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 5, changelogResponse.published);
      }

      compositeEncoder.encodeStringElement(serialDescriptor, 6, changelogResponse.createdAt);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 7)) || (changelogResponse.publishedAt != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 7, StringSerializer.INSTANCE, changelogResponse.publishedAt);
      }
   }

   public final String getPublishedAt() {
      return this.publishedAt;
   }

   public final String getDescription() {
      return this.description;
   }

   public final String getContent() {
      return this.content;
   }

   public final String getTitle() {
      return this.title;
   }

   public final boolean isPublished() {
      return this.published;
   }

   public ChangelogResponse(
      int idx, String id2, String version2, String str, String str2, String str3, boolean flag, String createdAt2, String str4, SerializationConstructorMarker serializationMarker
   ) {
      if (67 != (67 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 67, ChangelogResponse.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.id = id2;
      this.version = version2;
      if ((idx & 4) == 0) {
         this.title = null;
      } else {
         this.title = str;
      }

      if ((idx & 8) == 0) {
         this.description = null;
      } else {
         this.description = str2;
      }

      if ((idx & 16) == 0) {
         this.content = null;
      } else {
         this.content = str3;
      }

      if ((idx & 32) == 0) {
         this.published = false;
      } else {
         this.published = flag;
      }

      this.createdAt = createdAt2;
      if ((idx & 128) == 0) {
         this.publishedAt = null;
      } else {
         this.publishedAt = str4;
      }
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ChangelogResponse)) {
         return false;
      } else {
         ChangelogResponse changelogResponse = (ChangelogResponse)other;
         if (!Objects.equals(this.id, changelogResponse.id)) {
            return false;
         } else if (!Objects.equals(this.version, changelogResponse.version)) {
            return false;
         } else if (!Objects.equals(this.title, changelogResponse.title)) {
            return false;
         } else if (!Objects.equals(this.description, changelogResponse.description)) {
            return false;
         } else if (!Objects.equals(this.content, changelogResponse.content)) {
            return false;
         } else if (this.published != changelogResponse.published) {
            return false;
         } else {
            return (Objects.equals(this.createdAt, changelogResponse.createdAt)) && (Objects.equals(this.publishedAt, changelogResponse.publishedAt));
         }
      }
   }

   @Override
   public String toString() {
      String publishedAt2 = this.publishedAt;
      String createdAt2 = this.createdAt;
      boolean published2 = this.published;
      String content2 = this.content;
      String description2 = this.description;
      String title2 = this.title;
      String version2 = this.version;
      String id2 = this.id;
      return "ChangelogResponse(id="
         + id2
         + ", version="
         + version2
         + ", title="
         + title2
         + ", description="
         + description2
         + ", content="
         + content2
         + ", published="
         + published2
         + ", createdAt="
         + createdAt2
         + ", publishedAt="
         + publishedAt2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.id.hashCode();
      idx = idx * 31 + this.version.hashCode();
      idx = idx * 31 + (this.title == null ? 0 : this.title.hashCode());
      idx = idx * 31 + (this.description == null ? 0 : this.description.hashCode());
      idx = idx * 31 + (this.content == null ? 0 : this.content.hashCode());
      idx = idx * 31 + Boolean.hashCode(this.published);
      idx = idx * 31 + this.createdAt.hashCode();
      return idx * 31 + (this.publishedAt == null ? 0 : this.publishedAt.hashCode());
   }

   public final String getId() {
      return this.id;
   }

   public final String getCreatedAt() {
      return this.createdAt;
   }

   public final String getVersion() {
      return this.version;
   }

   public static final class Companion {
      public Companion() {
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public final KSerializer createSerializer() {
         return ChangelogResponse.Serializer.INSTANCE;
      }
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final ChangelogResponse.Serializer INSTANCE = new ChangelogResponse.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final ChangelogResponse deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         String text = null;
         String text2 = null;
         String text3 = null;
         String text4 = null;
         boolean matched = false;
         String text5 = null;
         String text6 = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
            idx |= 2;
            text2 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, StringSerializer.INSTANCE, text2);
            idx |= 4;
            text3 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 3, StringSerializer.INSTANCE, text3);
            idx |= 8;
            text4 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 4, StringSerializer.INSTANCE, text4);
            idx |= 16;
            matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 5);
            idx |= 32;
            text5 = compositeDecoder.decodeStringElement(serialDescriptor, 6);
            idx |= 64;
            text6 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 7, StringSerializer.INSTANCE, text6);
            idx |= 128;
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
                     text2 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, StringSerializer.INSTANCE, text2);
                     idx |= 4;
                     break;
                  case 3:
                     text3 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 3, StringSerializer.INSTANCE, text3);
                     idx |= 8;
                     break;
                  case 4:
                     text4 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 4, StringSerializer.INSTANCE, text4);
                     idx |= 16;
                     break;
                  case 5:
                     matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 5);
                     idx |= 32;
                     break;
                  case 6:
                     text5 = compositeDecoder.decodeStringElement(serialDescriptor, 6);
                     idx |= 64;
                     break;
                  case 7:
                     text6 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 7, StringSerializer.INSTANCE, text6);
                     idx |= 128;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new ChangelogResponse(idx, str, text, text2, text3, text4, matched, text5, text6, null);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.network.dto.ChangelogResponse", INSTANCE, 8
         );
         pluginGeneratedSerialDescriptor.addElement("id", false);
         pluginGeneratedSerialDescriptor.addElement("version", false);
         pluginGeneratedSerialDescriptor.addElement("title", true);
         pluginGeneratedSerialDescriptor.addElement("description", true);
         pluginGeneratedSerialDescriptor.addElement("content", true);
         pluginGeneratedSerialDescriptor.addElement("published", true);
         pluginGeneratedSerialDescriptor.addElement("createdAt", false);
         pluginGeneratedSerialDescriptor.addElement("publishedAt", true);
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
         this.serializeTyped(encoder, (ChangelogResponse)obj);
      }

      public final void serializeTyped(Encoder encoder, ChangelogResponse changelogResponse) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         ChangelogResponse.writeSelf(changelogResponse, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }


      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
            BooleanSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE)
         };
      }
   }
}
