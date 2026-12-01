package zip.nebula.client.feature.mining.vein.route;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.LongSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class FightRecord {
   public final String by;
   public final String mob;
   public final String end;
   public final Long ticksToStrike;
   public final Double walk;
   public final String approach;
   public final Long strikeTicks;

   public FightRecord(String by2, String mob2, String end2, Long ticksToStrike2, Double walk2, String approach2, Long strikeTicks2) {
      this.by = by2;
      this.mob = mob2;
      this.end = end2;
      this.ticksToStrike = ticksToStrike2;
      this.walk = walk2;
      this.approach = approach2;
      this.strikeTicks = strikeTicks2;
   }

   @Override
   public String toString() {
      Long strikeTicks2 = this.strikeTicks;
      String approach2 = this.approach;
      Double walk2 = this.walk;
      Long ticksToStrike2 = this.ticksToStrike;
      String end2 = this.end;
      String mob2 = this.mob;
      String by2 = this.by;
      return "FightRecord(by="
         + by2
         + ", mob="
         + mob2
         + ", end="
         + end2
         + ", ticksToStrike="
         + ticksToStrike2
         + ", walk="
         + walk2
         + ", approach="
         + approach2
         + ", strikeTicks="
         + strikeTicks2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.by.hashCode();
      idx = idx * 31 + this.mob.hashCode();
      idx = idx * 31 + this.end.hashCode();
      idx = idx * 31 + (this.ticksToStrike == null ? 0 : this.ticksToStrike.hashCode());
      idx = idx * 31 + (this.walk == null ? 0 : this.walk.hashCode());
      idx = idx * 31 + this.approach.hashCode();
      return idx * 31 + (this.strikeTicks == null ? 0 : this.strikeTicks.hashCode());
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FightRecord)) {
         return false;
      } else {
         FightRecord fightRecord = (FightRecord)other;
         if (!Objects.equals(this.by, fightRecord.by)) {
            return false;
         } else if (!Objects.equals(this.mob, fightRecord.mob)) {
            return false;
         } else if (!Objects.equals(this.end, fightRecord.end)) {
            return false;
         } else if (!Objects.equals(this.ticksToStrike, fightRecord.ticksToStrike)) {
            return false;
         } else if (!Intrinsics.areEqual(this.walk, fightRecord.walk)) {
            return false;
         } else {
            return (Objects.equals(this.approach, fightRecord.approach)) && (Objects.equals(this.strikeTicks, fightRecord.strikeTicks));
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(FightRecord fightRecord, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeStringElement(serialDescriptor, 0, fightRecord.by);
      compositeEncoder.encodeStringElement(serialDescriptor, 1, fightRecord.mob);
      compositeEncoder.encodeStringElement(serialDescriptor, 2, fightRecord.end);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (fightRecord.ticksToStrike != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 3, LongSerializer.INSTANCE, fightRecord.ticksToStrike);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (fightRecord.walk != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 4, DoubleSerializer.INSTANCE, fightRecord.walk);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 5)) || (!Objects.equals(fightRecord.approach, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 5, fightRecord.approach);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 6)) || (fightRecord.strikeTicks != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 6, LongSerializer.INSTANCE, fightRecord.strikeTicks);
      }
   }

   public FightRecord(int idx, String by2, String mob2, String end2, Long longVal, Double doubleVal, String str, Long longVal2, SerializationConstructorMarker serializationMarker) {
      if (7 != (7 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 7, FightRecord.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.by = by2;
      this.mob = mob2;
      this.end = end2;
      if ((idx & 8) == 0) {
         this.ticksToStrike = null;
      } else {
         this.ticksToStrike = longVal;
      }

      if ((idx & 16) == 0) {
         this.walk = null;
      } else {
         this.walk = doubleVal;
      }

      if ((idx & 32) == 0) {
         this.approach = "";
      } else {
         this.approach = str;
      }

      if ((idx & 64) == 0) {
         this.strikeTicks = null;
      } else {
         this.strikeTicks = longVal2;
      }
   }


   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final FightRecord.Serializer INSTANCE = new FightRecord.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, FightRecord fightRecord) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         FightRecord.writeSelf(fightRecord, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final FightRecord deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         String text = null;
         String text2 = null;
         Long val = null;
         Double value = null;
         String text3 = null;
         Long val2 = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
            idx |= 2;
            text2 = compositeDecoder.decodeStringElement(serialDescriptor, 2);
            idx |= 4;
            val = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 3, LongSerializer.INSTANCE, val);
            idx |= 8;
            value = (Double)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 4, DoubleSerializer.INSTANCE, value);
            idx |= 16;
            text3 = compositeDecoder.decodeStringElement(serialDescriptor, 5);
            idx |= 32;
            val2 = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 6, LongSerializer.INSTANCE, val2);
            idx |= 64;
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
                     val = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 3, LongSerializer.INSTANCE, val);
                     idx |= 8;
                     break;
                  case 4:
                     value = (Double)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 4, DoubleSerializer.INSTANCE, value);
                     idx |= 16;
                     break;
                  case 5:
                     text3 = compositeDecoder.decodeStringElement(serialDescriptor, 5);
                     idx |= 32;
                     break;
                  case 6:
                     val2 = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 6, LongSerializer.INSTANCE, val2);
                     idx |= 64;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new FightRecord(idx, str, text, text2, val, value, text3, val2, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(LongSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(DoubleSerializer.INSTANCE),
            StringSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(LongSerializer.INSTANCE)
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (FightRecord)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.mining.FightRecord", INSTANCE, 7
         );
         pluginGeneratedSerialDescriptor.addElement("by", false);
         pluginGeneratedSerialDescriptor.addElement("mob", false);
         pluginGeneratedSerialDescriptor.addElement("end", false);
         pluginGeneratedSerialDescriptor.addElement("ticksToStrike", true);
         pluginGeneratedSerialDescriptor.addElement("walk", true);
         pluginGeneratedSerialDescriptor.addElement("approach", true);
         pluginGeneratedSerialDescriptor.addElement("strikeTicks", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }
}
