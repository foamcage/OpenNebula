package zip.nebula.client.feature.inventoryqol.custom;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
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
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.LinkedHashSetSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.skyblock.wardrobe.WardrobeSlot;
@Serializable
public final class SetProfilePrefs {
   public final Map names;
   public final Set pinned;
   public static final Lazy[] lazyValueArray;

   @JvmStatic
   public static final void writeSelf(SetProfilePrefs setProfilePrefs, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = lazyValueArray;
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (!Objects.equals(setProfilePrefs.names, MapsKt.emptyMap()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 0, (SerializationStrategy)lazys[0].getValue(), setProfilePrefs.names);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (!Objects.equals(setProfilePrefs.pinned, SetsKt.emptySet()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), setProfilePrefs.pinned);
      }
   }

   public final Set getPinned() {
      return this.pinned;
   }

   public final Map getNames() {
      return this.names;
   }

   public static SetProfilePrefs copyWithDefaults(SetProfilePrefs setProfilePrefs, Map map, Set set, int idx, Object obj) {
      if ((idx & 1) != 0) {
         map = setProfilePrefs.names;
      }

      if ((idx & 2) != 0) {
         set = setProfilePrefs.pinned;
      }

      return setProfilePrefs.copy(map, set);
   }

   public final SetProfilePrefs copy(Map map, Set set) {
      return new SetProfilePrefs(map, set);
   }

   public static final Lazy[] getLazyValueArray() {
      return lazyValueArray;
   }

   public SetProfilePrefs(Map names2, Set pinned2) {
      this.names = names2;
      this.pinned = pinned2;
   }

   public SetProfilePrefs(int idx, Map map, Set set, SerializationConstructorMarker serializationMarker) {
      if ((0 & idx) != 0) {
         PluginExceptionsKt.throwMissingFieldException(idx, 0, SetProfilePrefs.Serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((idx & 1) == 0) {
         this.names = MapsKt.emptyMap();
      } else {
         this.names = map;
      }

      if ((idx & 2) == 0) {
         this.pinned = SetsKt.emptySet();
      } else {
         this.pinned = set;
      }
   }

   public SetProfilePrefs() {
      this(null, null, 3, null);
   }

   public SetProfilePrefs(Map map, Set set, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         map = MapsKt.emptyMap();
      }

      if ((idx & 2) != 0) {
         set = SetsKt.emptySet();
      }

      this(map, set);
   }

   static {
      Lazy[] lazys = new Lazy[]{
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) SetProfilePrefs::encodePayloadPrimary)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) SetProfilePrefs::encodePayload))
      };
      lazyValueArray = lazys;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SetProfilePrefs)) {
         return false;
      } else {
         SetProfilePrefs setProfilePrefs = (SetProfilePrefs)other;
         return (Objects.equals(this.names, setProfilePrefs.names)) && (Objects.equals(this.pinned, setProfilePrefs.pinned));
      }
   }

   @Override
   public String toString() {
      return "SetProfilePrefs(names=" + this.names + ", pinned=" + this.pinned + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.names.hashCode();
      return idx * 31 + this.pinned.hashCode();
   }

   public static final KSerializer encodePayload() {
      return new LinkedHashSetSerializer(IntSerializer.INSTANCE);
   }

   public static final KSerializer encodePayloadPrimary() {
      return new LinkedHashMapSerializer(IntSerializer.INSTANCE, StringSerializer.INSTANCE);
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final SetProfilePrefs.Serializer INSTANCE = new SetProfilePrefs.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, SetProfilePrefs setProfilePrefs) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         SetProfilePrefs.writeSelf(setProfilePrefs, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final SetProfilePrefs deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         Map map = null;
         Set set = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] lazyValueArray2 = SetProfilePrefs.getLazyValueArray();
         if (compositeDecoder.decodeSequentially()) {
            map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)lazyValueArray2[0].getValue(), map);
            idx |= 1;
            set = (Set)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)lazyValueArray2[1].getValue(), set);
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
                     set = (Set)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)lazyValueArray2[1].getValue(), set);
                     idx |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new SetProfilePrefs(idx, map, set, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] lazyValueArray2 = SetProfilePrefs.getLazyValueArray();
         return new KSerializer[]{(KSerializer)lazyValueArray2[0].getValue(), (KSerializer)lazyValueArray2[1].getValue()};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (SetProfilePrefs)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.inventoryqol.SetProfilePrefs", INSTANCE, 2
         );
         pluginGeneratedSerialDescriptor.addElement("names", true);
         pluginGeneratedSerialDescriptor.addElement("pinned", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

}
