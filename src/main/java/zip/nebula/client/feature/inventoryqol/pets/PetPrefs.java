package zip.nebula.client.feature.inventoryqol.pets;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Map;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.EnumsKt;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.config.setting.SerializedKeybind;
import zip.nebula.client.skyblock.pet.SkyBlockPet;
@Serializable
public final class PetPrefs {
   public static final PetPrefs.Companion COMPANION = new PetPrefs.Companion(null);
   public final Map keys;
   public final PetSortMode sort;
   public static final Lazy[] lazyValueArray;

   public static PetPrefs copyWithDefaults(PetPrefs petPrefs, Map map, PetSortMode petSortMode, int idx, Object obj) {
      if ((idx & 1) != 0) {
         map = petPrefs.keys;
      }

      if ((idx & 2) != 0) {
         petSortMode = petPrefs.sort;
      }

      return petPrefs.copy(map, petSortMode);
   }

   public final PetSortMode getSort() {
      return this.sort;
   }

   public final Map getKeys() {
      return this.keys;
   }

   public static final KSerializer encodePayload() {
      return EnumsKt.createSimpleEnumSerializer("zip.nebula.client.feature.inventoryqol.PetSortMode", PetSortMode.values());
   }

   public final PetPrefs copy(Map map, PetSortMode petSortMode) {
      return new PetPrefs(map, petSortMode);
   }

   @JvmStatic
   public static final void writeSelf(PetPrefs petPrefs, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = lazyValueArray;
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (!Objects.equals(petPrefs.keys, MapsKt.emptyMap()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 0, (SerializationStrategy)lazys[0].getValue(), petPrefs.keys);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (petPrefs.sort != PetSortMode.RARITY)) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), petPrefs.sort);
      }
   }

   public PetPrefs(int idx, Map map, PetSortMode petSortMode, SerializationConstructorMarker serializationMarker) {
      if ((0 & idx) != 0) {
         PluginExceptionsKt.throwMissingFieldException(idx, 0, PetPrefs.Serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((idx & 1) == 0) {
         this.keys = MapsKt.emptyMap();
      } else {
         this.keys = map;
      }

      if ((idx & 2) == 0) {
         this.sort = PetSortMode.RARITY;
      } else {
         this.sort = petSortMode;
      }
   }

   public PetPrefs() {
      this(null, null, 3, null);
   }

   public PetPrefs(Map map, PetSortMode petSortMode, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         map = MapsKt.emptyMap();
      }

      if ((idx & 2) != 0) {
         petSortMode = PetSortMode.RARITY;
      }

      this(map, petSortMode);
   }

   public PetPrefs(Map keys2, PetSortMode sort2) {
      super();
      this.keys = keys2;
      this.sort = sort2;
   }

   static {
      Lazy[] lazys = new Lazy[]{
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) PetPrefs::encodePayloadPrimary)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) PetPrefs::encodePayload))
      };
      lazyValueArray = lazys;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof PetPrefs)) {
         return false;
      } else {
         PetPrefs petPrefs = (PetPrefs)other;
         return (Objects.equals(this.keys, petPrefs.keys)) && (this.sort == petPrefs.sort);
      }
   }

   @Override
   public String toString() {
      return "PetPrefs(keys=" + this.keys + ", sort=" + this.sort + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.keys.hashCode();
      return idx * 31 + this.sort.hashCode();
   }

   public static final KSerializer encodePayloadPrimary() {
      return new LinkedHashMapSerializer(StringSerializer.INSTANCE, SerializedKeybind.Serializer.INSTANCE);
   }

   public static final Lazy[] getLazyValueArray() {
      return lazyValueArray;
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final PetPrefs.Serializer INSTANCE = new PetPrefs.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, PetPrefs petPrefs) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         PetPrefs.writeSelf(petPrefs, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final PetPrefs deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         Map map = null;
         PetSortMode petSortMode = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] lazyValueArray2 = PetPrefs.getLazyValueArray();
         if (compositeDecoder.decodeSequentially()) {
            map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)lazyValueArray2[0].getValue(), map);
            idx |= 1;
            petSortMode = (PetSortMode)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)lazyValueArray2[1].getValue(), petSortMode);
            idx |= 2;
         } else {
            while (flag) {
               int index = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)lazyValueArray2[0].getValue(), map);
                     idx |= 1;
                     break;
                  case 1:
                     petSortMode = (PetSortMode)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)lazyValueArray2[1].getValue(), petSortMode);
                     idx |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new PetPrefs(idx, map, petSortMode, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] lazyValueArray2 = PetPrefs.getLazyValueArray();
         return new KSerializer[]{(KSerializer)lazyValueArray2[0].getValue(), (KSerializer)lazyValueArray2[1].getValue()};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (PetPrefs)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.inventoryqol.PetPrefs", INSTANCE, 2
         );
         pluginGeneratedSerialDescriptor.addElement("keys", true);
         pluginGeneratedSerialDescriptor.addElement("sort", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

   public static final class Companion {
      public final KSerializer getKSerializer() {
         return PetPrefs.Serializer.INSTANCE;
      }

      public Companion() {
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
