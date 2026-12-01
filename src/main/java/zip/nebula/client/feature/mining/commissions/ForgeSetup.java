package zip.nebula.client.feature.mining.commissions;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.collections.CollectionsKt;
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
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class ForgeSetup {
   public static final ForgeSetup.Companion COMPANION = new ForgeSetup.Companion(null);
   public final boolean sameForAll;
   public final String all;
   public final List slots;
   public static final Lazy[] childSerializers;

   public final ForgeSetup copy(boolean flag, String str, List list) {
      return new ForgeSetup(flag, str, list);
   }

   @JvmStatic
   public static final void writeSelf(ForgeSetup forgeSetup, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = childSerializers;
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (!forgeSetup.sameForAll)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 0, forgeSetup.sameForAll);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (forgeSetup.all != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 1, StringSerializer.INSTANCE, forgeSetup.all);
      }

      boolean flag;
      if (compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) {
         flag = true;
      } else {
         byte sizeDp = 7;
         List slots2 = forgeSetup.slots;
         ArrayList list = new ArrayList(sizeDp);

         for (int i = 0; i < sizeDp; i++) {
            list.add(null);
         }

         flag = !Objects.equals(slots2, list);
      }

      if (flag) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 2, (SerializationStrategy)lazys[2].getValue(), forgeSetup.slots);
      }
   }

   public final boolean isSameForAll() {
      return this.sameForAll;
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   public final ForgeSetup getForgeSetup() {
      ForgeSetup forgeSetup;
      if (this.slots.size() == 7) {
         forgeSetup = this;
      } else {
         byte sizeDp = 7;
         Object obj = null;
         boolean flag = false;
         ArrayList list = new ArrayList(sizeDp);

         for (int i = 0; i < sizeDp; i++) {
            list.add((String)CollectionsKt.getOrNull(this.slots, i));
         }

         List list2 = list;
         forgeSetup = copyWithDefaults(this, flag, (String)obj, list2, 3, null);
      }

      return forgeSetup;
   }

   public ForgeSetup(boolean sameForAll2, String all2, List slots2) {
      this.sameForAll = sameForAll2;
      this.all = all2;
      this.slots = slots2;
   }

   public ForgeSetup(int idx, boolean flag, String str, List list, SerializationConstructorMarker serializationMarker) {
      if ((0 & idx) != 0) {
         PluginExceptionsKt.throwMissingFieldException(idx, 0, ForgeSetup.Serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((idx & 1) == 0) {
         this.sameForAll = true;
      } else {
         this.sameForAll = flag;
      }

      if ((idx & 2) == 0) {
         this.all = null;
      } else {
         this.all = str;
      }

      if ((idx & 4) == 0) {
         byte sizeDp = 7;
         ArrayList list2 = new ArrayList(sizeDp);

         for (int i = 0; i < sizeDp; i++) {
            list2.add(null);
         }

         this.slots = list2;
      } else {
         this.slots = list;
      }
   }

   public ForgeSetup() {
      this(false, null, null, 7, null);
   }

   public ForgeSetup(boolean flag, String str, List list, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         flag = true;
      }

      if ((idx & 2) != 0) {
         str = null;
      }

      if ((idx & 4) != 0) {
         byte sizeDp = 7;
         ArrayList list2 = new ArrayList(sizeDp);

         for (int i = 0; i < sizeDp; i++) {
            list2.add(null);
         }

         list = list2;
      }

      this(flag, str, list);
   }

   static {
      Lazy[] lazys = new Lazy[]{null, null, LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) ForgeSetup::createSerializer))};
      childSerializers = lazys;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ForgeSetup)) {
         return false;
      } else {
         ForgeSetup forgeSetup = (ForgeSetup)other;
         if (this.sameForAll != forgeSetup.sameForAll) {
            return false;
         } else {
            return (Objects.equals(this.all, forgeSetup.all)) && (Objects.equals(this.slots, forgeSetup.slots));
         }
      }
   }

   @Override
   public String toString() {
      List slots2 = this.slots;
      String all2 = this.all;
      boolean sameForAll2 = this.sameForAll;
      return "ForgeSetup(sameForAll=" + sameForAll2 + ", all=" + all2 + ", slots=" + slots2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Boolean.hashCode(this.sameForAll);
      idx = idx * 31 + (this.all == null ? 0 : this.all.hashCode());
      return idx * 31 + this.slots.hashCode();
   }

   public static ForgeSetup copyWithDefaults(ForgeSetup forgeSetup, boolean flag, String str, List list, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = forgeSetup.sameForAll;
      }

      if ((idx & 2) != 0) {
         str = forgeSetup.all;
      }

      if ((idx & 4) != 0) {
         list = forgeSetup.slots;
      }

      return forgeSetup.copy(flag, str, list);
   }

   public final List getSlots() {
      return this.slots;
   }

   public final String getAll() {
      return this.all;
   }

   public static final KSerializer createSerializer() {
      return new ArrayListSerializer(BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE));
   }

   public static final class Companion {
      public final KSerializer createSerializer() {
         return ForgeSetup.Serializer.INSTANCE;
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
      public static final ForgeSetup.Serializer INSTANCE = new ForgeSetup.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, ForgeSetup forgeSetup) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         ForgeSetup.writeSelf(forgeSetup, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final ForgeSetup deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         boolean matched = false;
         String str = null;
         List list = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = ForgeSetup.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 0);
            idx |= 1;
            str = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, StringSerializer.INSTANCE, str);
            idx |= 2;
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), list);
            idx |= 4;
         } else {
            while (flag) {
               int index = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     str = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, StringSerializer.INSTANCE, str);
                     idx |= 2;
                     break;
                  case 2:
                     list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), list);
                     idx |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new ForgeSetup(idx, matched, str, list, null);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.mining.ForgeSetup", INSTANCE, 3
         );
         pluginGeneratedSerialDescriptor.addElement("sameForAll", true);
         pluginGeneratedSerialDescriptor.addElement("all", true);
         pluginGeneratedSerialDescriptor.addElement("slots", true);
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
         this.serializeTyped(encoder, (ForgeSetup)obj);
      }


      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = ForgeSetup.getChildSerializers();
         return new KSerializer[]{BooleanSerializer.INSTANCE, BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE), (KSerializer)childSerializers2[2].getValue()};
      }
   }
}
