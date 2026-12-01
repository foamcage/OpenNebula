package zip.nebula.client.network.dto.feature;

import java.util.Objects;
import java.util.UUID;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.Instant;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.InstantSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.network.dto.telemetry.UuidSerializer;
@Serializable
public final class CosmeticDTO {
   public static final CosmeticDTO.CompanionAlt Companion = new CosmeticDTO.CompanionAlt(null);
   public final String id;
   public final String user;
   public final String account;
   public final UUID uuid;
   public final String name;
   public final CosmeticDataDTO data;
   public final CosmeticType type;
   public final CosmeticVisibility visibility;
   public final Instant createdAt;
   public final Instant updatedAt;
   public final Instant editableAt;
   public static final Lazy[] $childSerializers;

   public static final KSerializer _childSerializers$_anonymous_$0() {
      return CosmeticType.Companion.serializer();
   }

   public static final Lazy[] childSerializers() {
      return $childSerializers;
   }

   public static final KSerializer _childSerializers$_anonymous_() {
      return CosmeticDataDTO.Companion.serializer();
   }

   public final UUID getUuid() {
      return this.uuid;
   }

   public static final KSerializer _childSerializers$_anonymous_$1() {
      return CosmeticVisibility.Companion.serializer();
   }

   @JvmStatic
   public static final void write$Self$zip_nebula_protocol(CosmeticDTO cosmeticDTO, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = $childSerializers;
      compositeEncoder.encodeStringElement(serialDescriptor, 0, cosmeticDTO.id);
      compositeEncoder.encodeStringElement(serialDescriptor, 1, cosmeticDTO.user);
      compositeEncoder.encodeStringElement(serialDescriptor, 2, cosmeticDTO.account);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 3, UuidSerializer.INSTANCE, cosmeticDTO.uuid);
      compositeEncoder.encodeStringElement(serialDescriptor, 4, cosmeticDTO.name);
      compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 5, (SerializationStrategy)lazys[5].getValue(), cosmeticDTO.data);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 6, (SerializationStrategy)lazys[6].getValue(), cosmeticDTO.type);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 7, (SerializationStrategy)lazys[7].getValue(), cosmeticDTO.visibility);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 8, InstantSerializer.INSTANCE, cosmeticDTO.createdAt);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 9, InstantSerializer.INSTANCE, cosmeticDTO.updatedAt);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 10, InstantSerializer.INSTANCE, cosmeticDTO.editableAt);
   }

   public final String getName() {
      return this.name;
   }

   public CosmeticDTO(
      int idx,
      String id2,
      String user2,
      String account2,
      UUID uuid2,
      String name2,
      CosmeticDataDTO data2,
      CosmeticType type2,
      CosmeticVisibility visibility2,
      Instant createdAt2,
      Instant updatedAt2,
      Instant editableAt2,
      SerializationConstructorMarker serializationMarker
   ) {
      if (2047 != (2047 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 2047, CosmeticDTO.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.id = id2;
      this.user = user2;
      this.account = account2;
      this.uuid = uuid2;
      this.name = name2;
      this.data = data2;
      this.type = type2;
      this.visibility = visibility2;
      this.createdAt = createdAt2;
      this.updatedAt = updatedAt2;
      this.editableAt = editableAt2;
      if (this.data != null && this.type != this.data.getType()) {
         String str = "Cosmetic type must match its data type.";
         throw new IllegalArgumentException(str.toString());
      }
   }

   static {
      Lazy[] lazys = new Lazy[]{
         null,
         null,
         null,
         null,
         null,
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) CosmeticDTO::_childSerializers$_anonymous_)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) CosmeticDTO::_childSerializers$_anonymous_$0)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) CosmeticDTO::_childSerializers$_anonymous_$1)),
         null,
         null,
         null
      };
      $childSerializers = lazys;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof CosmeticDTO)) {
         return false;
      } else {
         CosmeticDTO cosmeticDTO = (CosmeticDTO)other;
         if (!Objects.equals(this.id, cosmeticDTO.id)) {
            return false;
         } else if (!Objects.equals(this.user, cosmeticDTO.user)) {
            return false;
         } else if (!Objects.equals(this.account, cosmeticDTO.account)) {
            return false;
         } else if (!Objects.equals(this.uuid, cosmeticDTO.uuid)) {
            return false;
         } else if (!Objects.equals(this.name, cosmeticDTO.name)) {
            return false;
         } else if (!Objects.equals(this.data, cosmeticDTO.data)) {
            return false;
         } else if (this.type != cosmeticDTO.type) {
            return false;
         } else if (this.visibility != cosmeticDTO.visibility) {
            return false;
         } else if (!Objects.equals(this.createdAt, cosmeticDTO.createdAt)) {
            return false;
         } else {
            return (Objects.equals(this.updatedAt, cosmeticDTO.updatedAt)) && (Objects.equals(this.editableAt, cosmeticDTO.editableAt));
         }
      }
   }

   @Override
   public String toString() {
      return "CosmeticDTO(id="
         + this.id
         + ", user="
         + this.user
         + ", account="
         + this.account
         + ", uuid="
         + this.uuid
         + ", name="
         + this.name
         + ", data="
         + this.data
         + ", type="
         + this.type
         + ", visibility="
         + this.visibility
         + ", createdAt="
         + this.createdAt
         + ", updatedAt="
         + this.updatedAt
         + ", editableAt="
         + this.editableAt
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.id.hashCode();
      idx = idx * 31 + this.user.hashCode();
      idx = idx * 31 + this.account.hashCode();
      idx = idx * 31 + this.uuid.hashCode();
      idx = idx * 31 + this.name.hashCode();
      idx = idx * 31 + (this.data == null ? 0 : this.data.hashCode());
      idx = idx * 31 + this.type.hashCode();
      idx = idx * 31 + this.visibility.hashCode();
      idx = idx * 31 + this.createdAt.hashCode();
      idx = idx * 31 + this.updatedAt.hashCode();
      return idx * 31 + this.editableAt.hashCode();
   }

   public final String getId() {
      return this.id;
   }

   public final CosmeticDataDTO getData() {
      return this.data;
   }

   public static final class CompanionAlt {
      public CompanionAlt() {
      }

      public CompanionAlt(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public final KSerializer serializer() {
         return CosmeticDTO.Serializer.INSTANCE;
      }
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public final static class Serializer implements GeneratedSerializer {
      public static final CosmeticDTO.Serializer INSTANCE = new CosmeticDTO.Serializer();
      public static final SerialDescriptor descriptor;

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("zip.nebula.client.CosmeticDTO", INSTANCE, 11);
         pluginGeneratedSerialDescriptor.addElement("id", false);
         pluginGeneratedSerialDescriptor.addElement("user", false);
         pluginGeneratedSerialDescriptor.addElement("account", false);
         pluginGeneratedSerialDescriptor.addElement("uuid", false);
         pluginGeneratedSerialDescriptor.addElement("name", false);
         pluginGeneratedSerialDescriptor.addElement("data", false);
         pluginGeneratedSerialDescriptor.addElement("type", false);
         pluginGeneratedSerialDescriptor.addElement("visibility", false);
         pluginGeneratedSerialDescriptor.addElement("createdAt", false);
         pluginGeneratedSerialDescriptor.addElement("updatedAt", false);
         pluginGeneratedSerialDescriptor.addElement("editableAt", false);
         descriptor = pluginGeneratedSerialDescriptor;
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      public final CosmeticDTO deserialize(Decoder decoder) {
         SerialDescriptor serialDescriptor = descriptor;
         boolean flag = true;
         int idx = 0;
         String str = null;
         String text = null;
         String text2 = null;
         UUID uuid2 = null;
         String text3 = null;
         CosmeticDataDTO cosmeticDataDTO = null;
         CosmeticType cosmeticType = null;
         CosmeticVisibility cosmeticVisibility = null;
         Instant instant = null;
         Instant instant2 = null;
         Instant instant3 = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] lazys = CosmeticDTO.childSerializers();
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
            idx |= 2;
            text2 = compositeDecoder.decodeStringElement(serialDescriptor, 2);
            idx |= 4;
            uuid2 = (UUID)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, UuidSerializer.INSTANCE, uuid2);
            idx |= 8;
            text3 = compositeDecoder.decodeStringElement(serialDescriptor, 4);
            idx |= 16;
            cosmeticDataDTO = (CosmeticDataDTO)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 5, (DeserializationStrategy)lazys[5].getValue(), cosmeticDataDTO);
            idx |= 32;
            cosmeticType = (CosmeticType)compositeDecoder.decodeSerializableElement(serialDescriptor, 6, (DeserializationStrategy)lazys[6].getValue(), cosmeticType);
            idx |= 64;
            cosmeticVisibility = (CosmeticVisibility)compositeDecoder.decodeSerializableElement(serialDescriptor, 7, (DeserializationStrategy)lazys[7].getValue(), cosmeticVisibility);
            idx |= 128;
            instant = (Instant)compositeDecoder.decodeSerializableElement(serialDescriptor, 8, InstantSerializer.INSTANCE, instant);
            idx |= 256;
            instant2 = (Instant)compositeDecoder.decodeSerializableElement(serialDescriptor, 9, InstantSerializer.INSTANCE, instant2);
            idx |= 512;
            instant3 = (Instant)compositeDecoder.decodeSerializableElement(serialDescriptor, 10, InstantSerializer.INSTANCE, instant3);
            idx |= 1024;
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
                     uuid2 = (UUID)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, UuidSerializer.INSTANCE, uuid2);
                     idx |= 8;
                     break;
                  case 4:
                     text3 = compositeDecoder.decodeStringElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  case 5:
                     cosmeticDataDTO = (CosmeticDataDTO)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 5, (DeserializationStrategy)lazys[5].getValue(), cosmeticDataDTO);
                     idx |= 32;
                     break;
                  case 6:
                     cosmeticType = (CosmeticType)compositeDecoder.decodeSerializableElement(serialDescriptor, 6, (DeserializationStrategy)lazys[6].getValue(), cosmeticType);
                     idx |= 64;
                     break;
                  case 7:
                     cosmeticVisibility = (CosmeticVisibility)compositeDecoder.decodeSerializableElement(serialDescriptor, 7, (DeserializationStrategy)lazys[7].getValue(), cosmeticVisibility);
                     idx |= 128;
                     break;
                  case 8:
                     instant = (Instant)compositeDecoder.decodeSerializableElement(serialDescriptor, 8, InstantSerializer.INSTANCE, instant);
                     idx |= 256;
                     break;
                  case 9:
                     instant2 = (Instant)compositeDecoder.decodeSerializableElement(serialDescriptor, 9, InstantSerializer.INSTANCE, instant2);
                     idx |= 512;
                     break;
                  case 10:
                     instant3 = (Instant)compositeDecoder.decodeSerializableElement(serialDescriptor, 10, InstantSerializer.INSTANCE, instant3);
                     idx |= 1024;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new CosmeticDTO(idx, str, text, text2, uuid2, text3, cosmeticDataDTO, cosmeticType, cosmeticVisibility, instant, instant2, instant3, null);
      }

      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serialize(encoder, (CosmeticDTO)obj);
      }

      public final void serialize(Encoder encoder, CosmeticDTO cosmeticDTO) {
         SerialDescriptor serialDescriptor = descriptor;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         CosmeticDTO.write$Self$zip_nebula_protocol(cosmeticDTO, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }


      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] lazys = CosmeticDTO.childSerializers();
         return new KSerializer[]{
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            UuidSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable((KSerializer)lazys[5].getValue()),
            (KSerializer)lazys[6].getValue(),
            (KSerializer)lazys[7].getValue(),
            InstantSerializer.INSTANCE,
            InstantSerializer.INSTANCE,
            InstantSerializer.INSTANCE
         };
      }
   }
}
