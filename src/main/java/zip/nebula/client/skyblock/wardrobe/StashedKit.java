package zip.nebula.client.skyblock.wardrobe;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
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
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.feature.combat.crimson.CrimsonFactionProgressStore;
import zip.nebula.client.feature.combat.core.StashedItem;
@Serializable
public final class StashedKit {
   public final Integer armorSet;
   public final Integer equipmentSet;
   public final String pet;
   public final String petId;
   public final Integer backpack;
   public final List items;
   @JvmField
   public static final Lazy[] childSerializers;

   public StashedKit(Integer armorSet2, Integer equipmentSet2, String pet2, String petId2, Integer backpack2, List items2) {
      this.armorSet = armorSet2;
      this.equipmentSet = equipmentSet2;
      this.pet = pet2;
      this.petId = petId2;
      this.backpack = backpack2;
      this.items = items2;
   }

   public StashedKit(Integer intVal, Integer intVal2, String str, String str2, Integer intVal3, List list, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         intVal = null;
      }

      if ((idx & 2) != 0) {
         intVal2 = null;
      }

      if ((idx & 4) != 0) {
         str = null;
      }

      if ((idx & 8) != 0) {
         str2 = null;
      }

      if ((idx & 16) != 0) {
         intVal3 = null;
      }

      if ((idx & 32) != 0) {
         list = CollectionsKt.emptyList();
      }

      this(intVal, intVal2, str, str2, intVal3, list);
   }

   public final Integer getArmorSet() {
      return this.armorSet;
   }

   public final Integer getEquipmentSet() {
      return this.equipmentSet;
   }

   public final String getPet() {
      return this.pet;
   }

   public final String getPetId() {
      return this.petId;
   }

   public final Integer getBackpack() {
      return this.backpack;
   }

   public final List getItems() {
      return this.items;
   }

   public final boolean isKitReady() {
      return this.armorSet == null && this.equipmentSet == null && this.pet == null && this.items.isEmpty();
   }

   public final StashedKit copy(Integer intVal, Integer intVal2, String str, String str2, Integer intVal3, List list) {
      return new StashedKit(intVal, intVal2, str, str2, intVal3, list);
   }

   public static StashedKit copyWithDefaults(
      StashedKit stashedKit, Integer intVal, Integer intVal2, String str, String str2, Integer intVal3, List list, int idx, Object obj
   ) {
      if ((idx & 1) != 0) {
         intVal = stashedKit.armorSet;
      }

      if ((idx & 2) != 0) {
         intVal2 = stashedKit.equipmentSet;
      }

      if ((idx & 4) != 0) {
         str = stashedKit.pet;
      }

      if ((idx & 8) != 0) {
         str2 = stashedKit.petId;
      }

      if ((idx & 16) != 0) {
         intVal3 = stashedKit.backpack;
      }

      if ((idx & 32) != 0) {
         list = stashedKit.items;
      }

      return stashedKit.copy(intVal, intVal2, str, str2, intVal3, list);
   }

   @Override
   public String toString() {
      List items2 = this.items;
      Integer backpack2 = this.backpack;
      String petId2 = this.petId;
      String pet2 = this.pet;
      Integer equipmentSet2 = this.equipmentSet;
      Integer armorSet2 = this.armorSet;
      return "StashedKit(armorSet=" + armorSet2 + ", equipmentSet=" + equipmentSet2 + ", pet=" + pet2 + ", petId=" + petId2 + ", backpack=" + backpack2 + ", items=" + items2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.armorSet == null ? 0 : this.armorSet.hashCode();
      idx = idx * 31 + (this.equipmentSet == null ? 0 : this.equipmentSet.hashCode());
      idx = idx * 31 + (this.pet == null ? 0 : this.pet.hashCode());
      idx = idx * 31 + (this.petId == null ? 0 : this.petId.hashCode());
      idx = idx * 31 + (this.backpack == null ? 0 : this.backpack.hashCode());
      return idx * 31 + this.items.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof StashedKit)) {
         return false;
      } else {
         StashedKit stashedKit = (StashedKit)other;
         if (!Objects.equals(this.armorSet, stashedKit.armorSet)) {
            return false;
         } else if (!Objects.equals(this.equipmentSet, stashedKit.equipmentSet)) {
            return false;
         } else if (!Objects.equals(this.pet, stashedKit.pet)) {
            return false;
         } else if (!Objects.equals(this.petId, stashedKit.petId)) {
            return false;
         } else {
            return (Objects.equals(this.backpack, stashedKit.backpack)) && (Objects.equals(this.items, stashedKit.items));
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(StashedKit stashedKit, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = childSerializers;
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (stashedKit.armorSet != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 0, IntSerializer.INSTANCE, stashedKit.armorSet);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (stashedKit.equipmentSet != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 1, IntSerializer.INSTANCE, stashedKit.equipmentSet);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (stashedKit.pet != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 2, StringSerializer.INSTANCE, stashedKit.pet);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (stashedKit.petId != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 3, StringSerializer.INSTANCE, stashedKit.petId);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (stashedKit.backpack != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 4, IntSerializer.INSTANCE, stashedKit.backpack);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 5)) || (!Objects.equals(stashedKit.items, CollectionsKt.emptyList()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 5, (SerializationStrategy)lazys[5].getValue(), stashedKit.items);
      }
   }

   public StashedKit(int idx, Integer intVal, Integer intVal2, String str, String str2, Integer intVal3, List list, SerializationConstructorMarker serializationMarker) {
      if ((0 & idx) != 0) {
         PluginExceptionsKt.throwMissingFieldException(idx, 0, StashedKit.Serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((idx & 1) == 0) {
         this.armorSet = null;
      } else {
         this.armorSet = intVal;
      }

      if ((idx & 2) == 0) {
         this.equipmentSet = null;
      } else {
         this.equipmentSet = intVal2;
      }

      if ((idx & 4) == 0) {
         this.pet = null;
      } else {
         this.pet = str;
      }

      if ((idx & 8) == 0) {
         this.petId = null;
      } else {
         this.petId = str2;
      }

      if ((idx & 16) == 0) {
         this.backpack = null;
      } else {
         this.backpack = intVal3;
      }

      if ((idx & 32) == 0) {
         this.items = CollectionsKt.emptyList();
      } else {
         this.items = list;
      }
   }

   public StashedKit() {
      this(null, null, null, null, null, null, 63, null);
   }

   public static final KSerializer createSerializer() {
      return new ArrayListSerializer(StashedItem.Serializer.INSTANCE);
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   static {
      Lazy[] lazys = new Lazy[]{null, null, null, null, null, LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) StashedKit::createSerializer))};
      childSerializers = lazys;
   }


   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final StashedKit.Serializer INSTANCE = new StashedKit.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, StashedKit stashedKit) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         StashedKit.writeSelf(stashedKit, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final StashedKit deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         Integer intVal = null;
         Integer intVal2 = null;
         String str = null;
         String text = null;
         Integer intVal3 = null;
         List list = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = StashedKit.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            intVal = (Integer)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 0, IntSerializer.INSTANCE, intVal);
            idx |= 1;
            intVal2 = (Integer)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, IntSerializer.INSTANCE, intVal2);
            idx |= 2;
            str = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, StringSerializer.INSTANCE, str);
            idx |= 4;
            text = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 3, StringSerializer.INSTANCE, text);
            idx |= 8;
            intVal3 = (Integer)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 4, IntSerializer.INSTANCE, intVal3);
            idx |= 16;
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 5, (DeserializationStrategy)childSerializers2[5].getValue(), list);
            idx |= 32;
         } else {
            while (flag) {
               int index = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     intVal = (Integer)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 0, IntSerializer.INSTANCE, intVal);
                     idx |= 1;
                     break;
                  case 1:
                     intVal2 = (Integer)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, IntSerializer.INSTANCE, intVal2);
                     idx |= 2;
                     break;
                  case 2:
                     str = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, StringSerializer.INSTANCE, str);
                     idx |= 4;
                     break;
                  case 3:
                     text = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 3, StringSerializer.INSTANCE, text);
                     idx |= 8;
                     break;
                  case 4:
                     intVal3 = (Integer)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 4, IntSerializer.INSTANCE, intVal3);
                     idx |= 16;
                     break;
                  case 5:
                     list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 5, (DeserializationStrategy)childSerializers2[5].getValue(), list);
                     idx |= 32;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new StashedKit(idx, intVal, intVal2, str, text, intVal3, list, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = StashedKit.getChildSerializers();
         return new KSerializer[]{
            BuiltinSerializersKt.getNullable(IntSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(IntSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(IntSerializer.INSTANCE),
            (KSerializer)childSerializers2[5].getValue()
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (StashedKit)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.skyblock.wardrobe.StashedKit", INSTANCE, 6
         );
         pluginGeneratedSerialDescriptor.addElement("armorSet", true);
         pluginGeneratedSerialDescriptor.addElement("equipmentSet", true);
         pluginGeneratedSerialDescriptor.addElement("pet", true);
         pluginGeneratedSerialDescriptor.addElement("petId", true);
         pluginGeneratedSerialDescriptor.addElement("backpack", true);
         pluginGeneratedSerialDescriptor.addElement("items", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }
}
