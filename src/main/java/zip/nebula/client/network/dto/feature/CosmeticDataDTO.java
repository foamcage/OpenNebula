package zip.nebula.client.network.dto.feature;

import java.lang.annotation.Annotation;
import java.util.List;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KClass;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SealedClassSerializer;
import kotlinx.serialization.SerialName;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.network.dto.telemetry.SlotTrim;
@Serializable
public interface CosmeticDataDTO {
   CosmeticDataDTO.CompanionAlt Companion = CosmeticDataDTO.Companion.$$INSTANCE;

   CosmeticType getType();

   @Serializable
   @SerialName("cape")
   public static final class CapeData implements CosmeticDataDTO {
      public static final CosmeticDataDTO.CapeData.CompanionAlt Companion = new CosmeticDataDTO.CapeData.CompanionAlt(null);
      public final String cape;

      @JvmStatic
      public static final void write$Self$zip_nebula_protocol(CosmeticDataDTO.CapeData capeData, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         compositeEncoder.encodeStringElement(serialDescriptor, 0, capeData.cape);
      }

      public final String getCape() {
         return this.cape;
      }

      public CapeData(int idx, String cape2, SerializationConstructorMarker serializationMarker) {
         if (1 != (1 & idx)) {
            PluginExceptionsKt.throwMissingFieldException(idx, 1, CosmeticDataDTO.CapeData.Serializer.INSTANCE.getDescriptor());
         }

         super();
         this.cape = cape2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof CosmeticDataDTO.CapeData)) {
            return false;
         } else {
            CosmeticDataDTO.CapeData capeData = (CosmeticDataDTO.CapeData)other;
            return Objects.equals(this.cape, capeData.cape);
         }
      }

      @Override
      public String toString() {
         return "CapeData(cape=" + this.cape + ")";
      }

      @Override
      public int hashCode() {
         return this.cape.hashCode();
      }

      @Override
      public CosmeticType getType() {
         return CosmeticType.CAPE;
      }

      public static final class CompanionAlt {
         public CompanionAlt() {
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
      public static final CosmeticDataDTO.CapeData.Serializer INSTANCE = new CosmeticDataDTO.CapeData.Serializer();
      public static final SerialDescriptor descriptor;

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("cape", INSTANCE, 1);
         pluginGeneratedSerialDescriptor.addElement("cape", false);
         descriptor = pluginGeneratedSerialDescriptor;
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      public final CosmeticDataDTO.CapeData deserialize(Decoder decoder) {
         SerialDescriptor serialDescriptor = descriptor;
         boolean flag = true;
         byte sizeDp = 0;
         String str = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            sizeDp |= 1;
         } else {
            while (flag) {
               int idx = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (idx) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
                     sizeDp |= 1;
                     break;
                  default:
                     throw new UnknownFieldException(idx);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new CosmeticDataDTO.CapeData(sizeDp, str, null);
      }

      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serialize(encoder, (CosmeticDataDTO.CapeData)obj);
      }

      public final void serialize(Encoder encoder, CosmeticDataDTO.CapeData capeData) {
         SerialDescriptor serialDescriptor = descriptor;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         CosmeticDataDTO.CapeData.write$Self$zip_nebula_protocol(capeData, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }


      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{StringSerializer.INSTANCE};
      }
   }
}

   public static final class CompanionAlt {
      public static final CosmeticDataDTO.CompanionAlt $$INSTANCE = new CosmeticDataDTO.CompanionAlt();

      public final KSerializer serializer() {
         KClass orCreateKotlinClass = Reflection.getOrCreateKotlinClass(CosmeticDataDTO.class);
         KClass[] kClassArr = new KClass[]{
            Reflection.getOrCreateKotlinClass(CosmeticDataDTO.CapeData.class),
            Reflection.getOrCreateKotlinClass(CosmeticDataDTO.NickData.class),
            Reflection.getOrCreateKotlinClass(CosmeticDataDTO.TrimData.class)
         };
         KSerializer[] kSerializers = new KSerializer[]{
            CosmeticDataDTO.CapeData.Serializer.INSTANCE, CosmeticDataDTO.NickData.Serializer.INSTANCE, CosmeticDataDTO.TrimData.Serializer.INSTANCE
         };
         return new SealedClassSerializer("zip.nebula.client.CosmeticDataDTO", orCreateKotlinClass, kClassArr, kSerializers, new Annotation[0]);
      }
   }

   @Serializable
   @SerialName("nick")
   public static final class NickData implements CosmeticDataDTO {
      public static final CosmeticDataDTO.NickData.CompanionAlt Companion = new CosmeticDataDTO.NickData.CompanionAlt(null);
      public final List nicks;
      public static final Lazy[] $childSerializers;

      public static final Lazy[] childSerializers() {
         return $childSerializers;
      }

      public static final KSerializer _childSerializers$_anonymous_() {
         return new ArrayListSerializer(Nick.Serializer.INSTANCE);
      }

      @JvmStatic
      public static final void write$Self$zip_nebula_protocol(CosmeticDataDTO.NickData nickData, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         Lazy[] lazys = $childSerializers;
         compositeEncoder.encodeSerializableElement(serialDescriptor, 0, (SerializationStrategy)lazys[0].getValue(), nickData.nicks);
      }

      public final List getNicks() {
         return this.nicks;
      }

      public NickData(int idx, List nicks2, SerializationConstructorMarker serializationMarker) {
         if (1 != (1 & idx)) {
            PluginExceptionsKt.throwMissingFieldException(idx, 1, CosmeticDataDTO.NickData.Serializer.INSTANCE.getDescriptor());
         }

         super();
         this.nicks = nicks2;
      }

      static {
         Lazy[] lazys = new Lazy[]{LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) CosmeticDataDTO.NickData::_childSerializers$_anonymous_))};
         $childSerializers = lazys;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof CosmeticDataDTO.NickData)) {
            return false;
         } else {
            CosmeticDataDTO.NickData nickData = (CosmeticDataDTO.NickData)other;
            return Objects.equals(this.nicks, nickData.nicks);
         }
      }

      @Override
      public String toString() {
         return "NickData(nicks=" + this.nicks + ")";
      }

      @Override
      public int hashCode() {
         return this.nicks.hashCode();
      }

      @Override
      public CosmeticType getType() {
         return CosmeticType.NICK;
      }

      public static final class CompanionAlt {
         public CompanionAlt() {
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
      public static final CosmeticDataDTO.NickData.Serializer INSTANCE = new CosmeticDataDTO.NickData.Serializer();
      public static final SerialDescriptor descriptor;

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("nick", INSTANCE, 1);
         pluginGeneratedSerialDescriptor.addElement("nicks", false);
         descriptor = pluginGeneratedSerialDescriptor;
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      public final CosmeticDataDTO.NickData deserialize(Decoder decoder) {
         SerialDescriptor serialDescriptor = descriptor;
         boolean flag = true;
         byte sizeDp = 0;
         List list = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] lazys = CosmeticDataDTO.NickData.childSerializers();
         if (compositeDecoder.decodeSequentially()) {
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)lazys[0].getValue(), list);
            sizeDp |= 1;
         } else {
            while (flag) {
               int idx = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (idx) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)lazys[0].getValue(), list);
                     sizeDp |= 1;
                     break;
                  default:
                     throw new UnknownFieldException(idx);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new CosmeticDataDTO.NickData(sizeDp, list, null);
      }

      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serialize(encoder, (CosmeticDataDTO.NickData)obj);
      }

      public final void serialize(Encoder encoder, CosmeticDataDTO.NickData nickData) {
         SerialDescriptor serialDescriptor = descriptor;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         CosmeticDataDTO.NickData.write$Self$zip_nebula_protocol(nickData, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }


      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] lazys = CosmeticDataDTO.NickData.childSerializers();
         return new KSerializer[]{(KSerializer)lazys[0].getValue()};
      }
   }
}

   @Serializable
   @SerialName("trim")
   public static final class TrimData implements CosmeticDataDTO {
      public static final CosmeticDataDTO.TrimData.CompanionAlt Companion = new CosmeticDataDTO.TrimData.CompanionAlt(null);
      public final SlotTrim helmet;
      public final SlotTrim chestplate;
      public final SlotTrim leggings;
      public final SlotTrim boots;

      public final SlotTrim getChestplate() {
         return this.chestplate;
      }

      public final SlotTrim getLeggings() {
         return this.leggings;
      }

      @JvmStatic
      public static final void write$Self$zip_nebula_protocol(CosmeticDataDTO.TrimData trimData, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (trimData.helmet != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 0, SlotTrim.Serializer.INSTANCE, trimData.helmet);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (trimData.chestplate != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 1, SlotTrim.Serializer.INSTANCE, trimData.chestplate);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (trimData.leggings != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 2, SlotTrim.Serializer.INSTANCE, trimData.leggings);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (trimData.boots != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 3, SlotTrim.Serializer.INSTANCE, trimData.boots);
         }
      }

      public final SlotTrim getHelmet() {
         return this.helmet;
      }

      public final SlotTrim getBoots() {
         return this.boots;
      }

      public TrimData(SlotTrim helmet2, SlotTrim chestplate2, SlotTrim leggings2, SlotTrim boots2) {
         this.helmet = helmet2;
         this.chestplate = chestplate2;
         this.leggings = leggings2;
         this.boots = boots2;
      }

      public TrimData(int idx, SlotTrim slotTrim, SlotTrim slotTrim2, SlotTrim slotTrim3, SlotTrim slotTrim4, SerializationConstructorMarker serializationMarker) {
         if ((0 & idx) != 0) {
            PluginExceptionsKt.throwMissingFieldException(idx, 0, CosmeticDataDTO.TrimData.Serializer.INSTANCE.getDescriptor());
         }

         super();
         if ((idx & 1) == 0) {
            this.helmet = null;
         } else {
            this.helmet = slotTrim;
         }

         if ((idx & 2) == 0) {
            this.chestplate = null;
         } else {
            this.chestplate = slotTrim2;
         }

         if ((idx & 4) == 0) {
            this.leggings = null;
         } else {
            this.leggings = slotTrim3;
         }

         if ((idx & 8) == 0) {
            this.boots = null;
         } else {
            this.boots = slotTrim4;
         }
      }

      public TrimData() {
         this(null, null, null, null, 15, null);
      }

      public TrimData(SlotTrim slotTrim, SlotTrim slotTrim2, SlotTrim slotTrim3, SlotTrim slotTrim4, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            slotTrim = null;
         }

         if ((idx & 2) != 0) {
            slotTrim2 = null;
         }

         if ((idx & 4) != 0) {
            slotTrim3 = null;
         }

         if ((idx & 8) != 0) {
            slotTrim4 = null;
         }

         this(slotTrim, slotTrim2, slotTrim3, slotTrim4);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof CosmeticDataDTO.TrimData)) {
            return false;
         } else {
            CosmeticDataDTO.TrimData trimData = (CosmeticDataDTO.TrimData)other;
            if (!Objects.equals(this.helmet, trimData.helmet)) {
               return false;
            } else if (!Objects.equals(this.chestplate, trimData.chestplate)) {
               return false;
            } else {
               return (Objects.equals(this.leggings, trimData.leggings)) && (Objects.equals(this.boots, trimData.boots));
            }
         }
      }

      @Override
      public String toString() {
         return "TrimData(helmet=" + this.helmet + ", chestplate=" + this.chestplate + ", leggings=" + this.leggings + ", boots=" + this.boots + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.helmet == null ? 0 : this.helmet.hashCode();
         idx = idx * 31 + (this.chestplate == null ? 0 : this.chestplate.hashCode());
         idx = idx * 31 + (this.leggings == null ? 0 : this.leggings.hashCode());
         return idx * 31 + (this.boots == null ? 0 : this.boots.hashCode());
      }

      @Override
      public CosmeticType getType() {
         return CosmeticType.TRIM;
      }

      public static final class CompanionAlt {
         public CompanionAlt() {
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
      public static final CosmeticDataDTO.TrimData.Serializer INSTANCE = new CosmeticDataDTO.TrimData.Serializer();
      public static final SerialDescriptor descriptor;

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("trim", INSTANCE, 4);
         pluginGeneratedSerialDescriptor.addElement("helmet", true);
         pluginGeneratedSerialDescriptor.addElement("chestplate", true);
         pluginGeneratedSerialDescriptor.addElement("leggings", true);
         pluginGeneratedSerialDescriptor.addElement("boots", true);
         descriptor = pluginGeneratedSerialDescriptor;
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      public final CosmeticDataDTO.TrimData deserialize(Decoder decoder) {
         SerialDescriptor serialDescriptor = descriptor;
         boolean flag = true;
         int idx = 0;
         SlotTrim slotTrim = null;
         SlotTrim slotTrim2 = null;
         SlotTrim slotTrim3 = null;
         SlotTrim slotTrim4 = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            slotTrim = (SlotTrim)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 0, SlotTrim.Serializer.INSTANCE, slotTrim);
            idx |= 1;
            slotTrim2 = (SlotTrim)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, SlotTrim.Serializer.INSTANCE, slotTrim2);
            idx |= 2;
            slotTrim3 = (SlotTrim)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, SlotTrim.Serializer.INSTANCE, slotTrim3);
            idx |= 4;
            slotTrim4 = (SlotTrim)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 3, SlotTrim.Serializer.INSTANCE, slotTrim4);
            idx |= 8;
         } else {
            while (flag) {
               int index = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     slotTrim = (SlotTrim)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 0, SlotTrim.Serializer.INSTANCE, slotTrim);
                     idx |= 1;
                     break;
                  case 1:
                     slotTrim2 = (SlotTrim)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, SlotTrim.Serializer.INSTANCE, slotTrim2);
                     idx |= 2;
                     break;
                  case 2:
                     slotTrim3 = (SlotTrim)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, SlotTrim.Serializer.INSTANCE, slotTrim3);
                     idx |= 4;
                     break;
                  case 3:
                     slotTrim4 = (SlotTrim)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 3, SlotTrim.Serializer.INSTANCE, slotTrim4);
                     idx |= 8;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new CosmeticDataDTO.TrimData(idx, slotTrim, slotTrim2, slotTrim3, slotTrim4, null);
      }

      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serialize(encoder, (CosmeticDataDTO.TrimData)obj);
      }

      public final void serialize(Encoder encoder, CosmeticDataDTO.TrimData trimData) {
         SerialDescriptor serialDescriptor = descriptor;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         CosmeticDataDTO.TrimData.write$Self$zip_nebula_protocol(trimData, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }


      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{
            BuiltinSerializersKt.getNullable(SlotTrim.Serializer.INSTANCE),
            BuiltinSerializersKt.getNullable(SlotTrim.Serializer.INSTANCE),
            BuiltinSerializersKt.getNullable(SlotTrim.Serializer.INSTANCE),
            BuiltinSerializersKt.getNullable(SlotTrim.Serializer.INSTANCE)
         };
      }
   }
}
}
