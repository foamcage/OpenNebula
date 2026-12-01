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
import kotlin.jvm.internal.Intrinsics;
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
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.LongSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class LittlefootFightRecord {
   public final Long hitToAngerTicks;
   public final Double millionsPerSecond;
   public final List hits;
   public final double lowestHealth;
   public final String end;
   @JvmField
   public static final Lazy[] childSerializers;

   public LittlefootFightRecord(Long hitToAngerTicks2, Double millionsPerSecond2, List hits2, double lowestHealth2, String end2) {
      this.hitToAngerTicks = hitToAngerTicks2;
      this.millionsPerSecond = millionsPerSecond2;
      this.hits = hits2;
      this.lowestHealth = lowestHealth2;
      this.end = end2;
   }

   @Override
   public String toString() {
      String end2 = this.end;
      double lowestHealth2 = this.lowestHealth;
      List hits2 = this.hits;
      Double millionsPerSecond2 = this.millionsPerSecond;
      Long hitToAngerTicks2 = this.hitToAngerTicks;
      return "LittlefootFightRecord(hitToAngerTicks="
         + hitToAngerTicks2
         + ", millionsPerSecond="
         + millionsPerSecond2
         + ", hits="
         + hits2
         + ", lowestHealth="
         + lowestHealth2
         + ", end="
         + end2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.hitToAngerTicks == null ? 0 : this.hitToAngerTicks.hashCode();
      idx = idx * 31 + (this.millionsPerSecond == null ? 0 : this.millionsPerSecond.hashCode());
      idx = idx * 31 + this.hits.hashCode();
      idx = idx * 31 + Double.hashCode(this.lowestHealth);
      return idx * 31 + (this.end == null ? 0 : this.end.hashCode());
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof LittlefootFightRecord)) {
         return false;
      } else {
         LittlefootFightRecord littlefootFightRecord = (LittlefootFightRecord)other;
         if (!Objects.equals(this.hitToAngerTicks, littlefootFightRecord.hitToAngerTicks)) {
            return false;
         } else if (!Intrinsics.areEqual(this.millionsPerSecond, littlefootFightRecord.millionsPerSecond)) {
            return false;
         } else if (!Objects.equals(this.hits, littlefootFightRecord.hits)) {
            return false;
         } else {
            return !(Double.compare(this.lowestHealth, littlefootFightRecord.lowestHealth) != 0) && (Objects.equals(this.end, littlefootFightRecord.end));
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(LittlefootFightRecord littlefootFightRecord, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = childSerializers;
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (littlefootFightRecord.hitToAngerTicks != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 0, LongSerializer.INSTANCE, littlefootFightRecord.hitToAngerTicks);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (littlefootFightRecord.millionsPerSecond != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 1, DoubleSerializer.INSTANCE, littlefootFightRecord.millionsPerSecond);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (!Objects.equals(littlefootFightRecord.hits, CollectionsKt.emptyList()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 2, (SerializationStrategy)lazys[2].getValue(), littlefootFightRecord.hits);
      }

      compositeEncoder.encodeDoubleElement(serialDescriptor, 3, littlefootFightRecord.lowestHealth);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (littlefootFightRecord.end != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 4, StringSerializer.INSTANCE, littlefootFightRecord.end);
      }
   }

   public LittlefootFightRecord(int idx, Long longVal, Double doubleVal, List list, double lowestHealth2, String str, SerializationConstructorMarker serializationMarker) {
      if (8 != (8 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 8, LittlefootFightRecord.Serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((idx & 1) == 0) {
         this.hitToAngerTicks = null;
      } else {
         this.hitToAngerTicks = longVal;
      }

      if ((idx & 2) == 0) {
         this.millionsPerSecond = null;
      } else {
         this.millionsPerSecond = doubleVal;
      }

      if ((idx & 4) == 0) {
         this.hits = CollectionsKt.emptyList();
      } else {
         this.hits = list;
      }

      this.lowestHealth = lowestHealth2;
      if ((idx & 16) == 0) {
         this.end = null;
      } else {
         this.end = str;
      }
   }

   public static final KSerializer createSerializer() {
      return new ArrayListSerializer(LittlefootHitRecord.Serializer.INSTANCE);
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   static {
      Lazy[] lazys = new Lazy[]{null, null, LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) LittlefootFightRecord::createSerializer)), null, null};
      childSerializers = lazys;
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final LittlefootFightRecord.Serializer INSTANCE = new LittlefootFightRecord.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, LittlefootFightRecord littlefootFightRecord) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         LittlefootFightRecord.writeSelf(littlefootFightRecord, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final LittlefootFightRecord deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         Long val = null;
         Double value = null;
         List list = null;
         double value2 = 0.0;
         String str = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = LittlefootFightRecord.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            val = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 0, LongSerializer.INSTANCE, val);
            idx |= 1;
            value = (Double)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, DoubleSerializer.INSTANCE, value);
            idx |= 2;
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), list);
            idx |= 4;
            value2 = compositeDecoder.decodeDoubleElement(serialDescriptor, 3);
            idx |= 8;
            str = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 4, StringSerializer.INSTANCE, str);
            idx |= 16;
         } else {
            while (flag) {
               int index = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     val = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 0, LongSerializer.INSTANCE, val);
                     idx |= 1;
                     break;
                  case 1:
                     value = (Double)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, DoubleSerializer.INSTANCE, value);
                     idx |= 2;
                     break;
                  case 2:
                     list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), list);
                     idx |= 4;
                     break;
                  case 3:
                     value2 = compositeDecoder.decodeDoubleElement(serialDescriptor, 3);
                     idx |= 8;
                     break;
                  case 4:
                     str = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 4, StringSerializer.INSTANCE, str);
                     idx |= 16;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new LittlefootFightRecord(idx, val, value, list, value2, str, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = LittlefootFightRecord.getChildSerializers();
         return new KSerializer[]{
            BuiltinSerializersKt.getNullable(LongSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(DoubleSerializer.INSTANCE),
            (KSerializer)childSerializers2[2].getValue(),
            DoubleSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE)
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (LittlefootFightRecord)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.mining.LittlefootFightRecord", INSTANCE, 5
         );
         pluginGeneratedSerialDescriptor.addElement("hitToAngerTicks", true);
         pluginGeneratedSerialDescriptor.addElement("millionsPerSecond", true);
         pluginGeneratedSerialDescriptor.addElement("hits", true);
         pluginGeneratedSerialDescriptor.addElement("lowestHealth", false);
         pluginGeneratedSerialDescriptor.addElement("end", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

}
