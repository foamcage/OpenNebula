package zip.nebula.client.feature.inventoryqol.custom;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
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
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.config.setting.SerializedKeybind;
import zip.nebula.client.skyblock.wardrobe.WardrobeSlot;
@Serializable
public final class SetPrefs {
   public static final SetPrefs.Companion COMPANION = new SetPrefs.Companion(null);
   public final Map keys;
   public final Map profiles;
   public static final Lazy[] lazyValueArray;

   public static final KSerializer encodePayload() {
      return new LinkedHashMapSerializer(IntSerializer.INSTANCE, SerializedKeybind.Serializer.INSTANCE);
   }

   public static SetPrefs copyWithDefaults(SetPrefs setPrefs, Map map, Map map2, int idx, Object obj) {
      if ((idx & 1) != 0) {
         map = setPrefs.keys;
      }

      if ((idx & 2) != 0) {
         map2 = setPrefs.profiles;
      }

      return setPrefs.copy(map, map2);
   }

   public final Map getProfiles() {
      return this.profiles;
   }

   @JvmStatic
   public static final void writeSelf(SetPrefs setPrefs, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = lazyValueArray;
      boolean flag;
      if (compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) {
         flag = true;
      } else {
         Map keys2 = setPrefs.keys;
         Iterable intRange = new IntRange(1, 9);
         Map map = keys2;
         LinkedHashMap map2 = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(intRange, 10)), 16));
         Map map3 = map2;

         for (Object item : intRange) {
            int idx = ((Number)item).intValue();
            SerializedKeybind serializedKeybind = new SerializedKeybind("KEYSYM", 48 + idx);
            map3.put(item, serializedKeybind);
         }

         flag = !Objects.equals(map, map3);
      }

      if (flag) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 0, (SerializationStrategy)lazys[0].getValue(), setPrefs.keys);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (!Objects.equals(setPrefs.profiles, MapsKt.emptyMap()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), setPrefs.profiles);
      }
   }

   public final SetPrefs copy(Map map, Map map2) {
      return new SetPrefs(map, map2);
   }

   public static final KSerializer encodePayloadPrimary() {
      return new LinkedHashMapSerializer(StringSerializer.INSTANCE, SetProfilePrefs.Serializer.INSTANCE);
   }

   public static final Lazy[] getLazyValueArray() {
      return lazyValueArray;
   }

   public final Map getKeys() {
      return this.keys;
   }

   public SetPrefs(int idx, Map map, Map map2, SerializationConstructorMarker serializationMarker) {
      if ((0 & idx) != 0) {
         PluginExceptionsKt.throwMissingFieldException(idx, 0, SetPrefs.Serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((idx & 1) == 0) {
         Iterable intRange = new IntRange(1, 9);
         LinkedHashMap map3 = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(intRange, 10)), 16));
         Map map4 = map3;

         for (Object item : intRange) {
            int index = ((Number)item).intValue();
            SerializedKeybind serializedKeybind = new SerializedKeybind("KEYSYM", 48 + index);
            map4.put(item, serializedKeybind);
         }

         this.keys = map4;
      } else {
         this.keys = map;
      }

      if ((idx & 2) == 0) {
         this.profiles = MapsKt.emptyMap();
      } else {
         this.profiles = map2;
      }
   }

   public SetPrefs() {
      this(null, null, 3, null);
   }

   public SetPrefs(Map map, Map map2, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         Iterable intRange = new IntRange(1, 9);
         LinkedHashMap map3 = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(intRange, 10)), 16));
         Map map4 = map3;

         for (Object item : intRange) {
            int index = ((Number)item).intValue();
            SerializedKeybind serializedKeybind = new SerializedKeybind("KEYSYM", 48 + index);
            map4.put(item, serializedKeybind);
         }

         map = map4;
      }

      if ((idx & 2) != 0) {
         map2 = MapsKt.emptyMap();
      }

      this(map, map2);
   }

   public SetPrefs(Map keys2, Map profiles2) {
      super();
      this.keys = keys2;
      this.profiles = profiles2;
   }

   static {
      Lazy[] lazys = new Lazy[]{
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) SetPrefs::encodePayload)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) SetPrefs::encodePayloadPrimary))
      };
      lazyValueArray = lazys;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SetPrefs)) {
         return false;
      } else {
         SetPrefs setPrefs = (SetPrefs)other;
         return (Objects.equals(this.keys, setPrefs.keys)) && (Objects.equals(this.profiles, setPrefs.profiles));
      }
   }

   @Override
   public String toString() {
      return "SetPrefs(keys=" + this.keys + ", profiles=" + this.profiles + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.keys.hashCode();
      return idx * 31 + this.profiles.hashCode();
   }

   public static final class Companion {
      public final KSerializer getKSerializer() {
         return SetPrefs.Serializer.INSTANCE;
      }

      public Companion() {
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final SetPrefs.Serializer INSTANCE = new SetPrefs.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, SetPrefs setPrefs) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         SetPrefs.writeSelf(setPrefs, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final SetPrefs deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         Map map = null;
         Map map2 = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] lazyValueArray2 = SetPrefs.getLazyValueArray();
         if (compositeDecoder.decodeSequentially()) {
            map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)lazyValueArray2[0].getValue(), map);
            idx |= 1;
            map2 = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)lazyValueArray2[1].getValue(), map2);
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
                     map2 = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)lazyValueArray2[1].getValue(), map2);
                     idx |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new SetPrefs(idx, map, map2, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] lazyValueArray2 = SetPrefs.getLazyValueArray();
         return new KSerializer[]{(KSerializer)lazyValueArray2[0].getValue(), (KSerializer)lazyValueArray2[1].getValue()};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (SetPrefs)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.inventoryqol.SetPrefs", INSTANCE, 2
         );
         pluginGeneratedSerialDescriptor.addElement("keys", true);
         pluginGeneratedSerialDescriptor.addElement("profiles", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }
}
