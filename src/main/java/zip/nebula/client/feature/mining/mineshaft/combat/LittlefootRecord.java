package zip.nebula.client.feature.mining.mineshaft.combat;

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
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class LittlefootRecord {
   public final boolean present;
   public final int kills;
   public final int cocoons;
   public final int shards;
   public final double seconds;
   public final Integer coldSpent;
   public final String end;
   public final List fights;
   @JvmField
   public static final Lazy[] childSerializers;

   public LittlefootRecord(boolean present2, int kills2, int cocoons2, int shards2, double seconds2, Integer coldSpent2, String end2, List fights2) {
      this.present = present2;
      this.kills = kills2;
      this.cocoons = cocoons2;
      this.shards = shards2;
      this.seconds = seconds2;
      this.coldSpent = coldSpent2;
      this.end = end2;
      this.fights = fights2;
   }

   @Override
   public String toString() {
      List fights2 = this.fights;
      String end2 = this.end;
      Integer coldSpent2 = this.coldSpent;
      double seconds2 = this.seconds;
      int shards2 = this.shards;
      int cocoons2 = this.cocoons;
      int kills2 = this.kills;
      boolean present2 = this.present;
      return "LittlefootRecord(present="
         + present2
         + ", kills="
         + kills2
         + ", cocoons="
         + cocoons2
         + ", shards="
         + shards2
         + ", seconds="
         + seconds2
         + ", coldSpent="
         + coldSpent2
         + ", end="
         + end2
         + ", fights="
         + fights2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Boolean.hashCode(this.present);
      idx = idx * 31 + Integer.hashCode(this.kills);
      idx = idx * 31 + Integer.hashCode(this.cocoons);
      idx = idx * 31 + Integer.hashCode(this.shards);
      idx = idx * 31 + Double.hashCode(this.seconds);
      idx = idx * 31 + (this.coldSpent == null ? 0 : this.coldSpent.hashCode());
      idx = idx * 31 + (this.end == null ? 0 : this.end.hashCode());
      return idx * 31 + this.fights.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof LittlefootRecord)) {
         return false;
      } else {
         LittlefootRecord littlefootRecord = (LittlefootRecord)other;
         if (this.present != littlefootRecord.present) {
            return false;
         } else if (this.kills != littlefootRecord.kills) {
            return false;
         } else if (this.cocoons != littlefootRecord.cocoons) {
            return false;
         } else if (this.shards != littlefootRecord.shards) {
            return false;
         } else if (Double.compare(this.seconds, littlefootRecord.seconds) != 0) {
            return false;
         } else if (!Objects.equals(this.coldSpent, littlefootRecord.coldSpent)) {
            return false;
         } else {
            return (Objects.equals(this.end, littlefootRecord.end)) && (Objects.equals(this.fights, littlefootRecord.fights));
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(LittlefootRecord littlefootRecord, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = childSerializers;
      compositeEncoder.encodeBooleanElement(serialDescriptor, 0, littlefootRecord.present);
      compositeEncoder.encodeIntElement(serialDescriptor, 1, littlefootRecord.kills);
      compositeEncoder.encodeIntElement(serialDescriptor, 2, littlefootRecord.cocoons);
      compositeEncoder.encodeIntElement(serialDescriptor, 3, littlefootRecord.shards);
      compositeEncoder.encodeDoubleElement(serialDescriptor, 4, littlefootRecord.seconds);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 5)) || (littlefootRecord.coldSpent != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 5, IntSerializer.INSTANCE, littlefootRecord.coldSpent);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 6)) || (littlefootRecord.end != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 6, StringSerializer.INSTANCE, littlefootRecord.end);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 7)) || (!Objects.equals(littlefootRecord.fights, CollectionsKt.emptyList()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 7, (SerializationStrategy)lazys[7].getValue(), littlefootRecord.fights);
      }
   }

   public LittlefootRecord(
      int idx, boolean present2, int kills2, int cocoons2, int shards2, double seconds2, Integer intVal, String str, List list, SerializationConstructorMarker serializationMarker
   ) {
      if (31 != (31 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 31, LittlefootRecord.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.present = present2;
      this.kills = kills2;
      this.cocoons = cocoons2;
      this.shards = shards2;
      this.seconds = seconds2;
      if ((idx & 32) == 0) {
         this.coldSpent = null;
      } else {
         this.coldSpent = intVal;
      }

      if ((idx & 64) == 0) {
         this.end = null;
      } else {
         this.end = str;
      }

      if ((idx & 128) == 0) {
         this.fights = CollectionsKt.emptyList();
      } else {
         this.fights = list;
      }
   }

   public static final KSerializer createSerializer() {
      return new ArrayListSerializer(LittlefootFightRecord.Serializer.INSTANCE);
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   static {
      Lazy[] lazys = new Lazy[]{null, null, null, null, null, null, null, LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) LittlefootRecord::createSerializer))};
      childSerializers = lazys;
   }


   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final LittlefootRecord.Serializer INSTANCE = new LittlefootRecord.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, LittlefootRecord littlefootRecord) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         LittlefootRecord.writeSelf(littlefootRecord, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final LittlefootRecord deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         boolean matched = false;
         int index = 0;
         int index2 = 0;
         int index3 = 0;
         double value = 0.0;
         Integer intVal = null;
         String str = null;
         List list = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = LittlefootRecord.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 0);
            idx |= 1;
            index = compositeDecoder.decodeIntElement(serialDescriptor, 1);
            idx |= 2;
            index2 = compositeDecoder.decodeIntElement(serialDescriptor, 2);
            idx |= 4;
            index3 = compositeDecoder.decodeIntElement(serialDescriptor, 3);
            idx |= 8;
            value = compositeDecoder.decodeDoubleElement(serialDescriptor, 4);
            idx |= 16;
            intVal = (Integer)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 5, IntSerializer.INSTANCE, intVal);
            idx |= 32;
            str = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 6, StringSerializer.INSTANCE, str);
            idx |= 64;
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 7, (DeserializationStrategy)childSerializers2[7].getValue(), list);
            idx |= 128;
         } else {
            while (flag) {
               int index4 = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index4) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     index = compositeDecoder.decodeIntElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  case 2:
                     index2 = compositeDecoder.decodeIntElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  case 3:
                     index3 = compositeDecoder.decodeIntElement(serialDescriptor, 3);
                     idx |= 8;
                     break;
                  case 4:
                     value = compositeDecoder.decodeDoubleElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  case 5:
                     intVal = (Integer)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 5, IntSerializer.INSTANCE, intVal);
                     idx |= 32;
                     break;
                  case 6:
                     str = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 6, StringSerializer.INSTANCE, str);
                     idx |= 64;
                     break;
                  case 7:
                     list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 7, (DeserializationStrategy)childSerializers2[7].getValue(), list);
                     idx |= 128;
                     break;
                  default:
                     throw new UnknownFieldException(index4);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new LittlefootRecord(idx, matched, index, index2, index3, value, intVal, str, list, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = LittlefootRecord.getChildSerializers();
         return new KSerializer[]{
            BooleanSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(IntSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
            (KSerializer)childSerializers2[7].getValue()
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (LittlefootRecord)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.mining.LittlefootRecord", INSTANCE, 8
         );
         pluginGeneratedSerialDescriptor.addElement("present", false);
         pluginGeneratedSerialDescriptor.addElement("kills", false);
         pluginGeneratedSerialDescriptor.addElement("cocoons", false);
         pluginGeneratedSerialDescriptor.addElement("shards", false);
         pluginGeneratedSerialDescriptor.addElement("seconds", false);
         pluginGeneratedSerialDescriptor.addElement("coldSpent", true);
         pluginGeneratedSerialDescriptor.addElement("end", true);
         pluginGeneratedSerialDescriptor.addElement("fights", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }
}
