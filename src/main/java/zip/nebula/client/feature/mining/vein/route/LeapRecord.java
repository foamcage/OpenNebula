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
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.LongSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class LeapRecord {
   public final String by;
   public final String launch;
   public final double yaw;
   public final double pitch;
   public final boolean jump;
   public final Long delay;
   public final Double vertical;
   public final String predicted;
   public final String rest;
   public final Double off;
   public final Double saving;
   public final String end;

   public LeapRecord(
      String by2,
      String launch2,
      double yaw2,
      double pitch2,
      boolean jump2,
      Long delay2,
      Double vertical2,
      String predicted2,
      String rest2,
      Double off2,
      Double saving2,
      String end2
   ) {
      this.by = by2;
      this.launch = launch2;
      this.yaw = yaw2;
      this.pitch = pitch2;
      this.jump = jump2;
      this.delay = delay2;
      this.vertical = vertical2;
      this.predicted = predicted2;
      this.rest = rest2;
      this.off = off2;
      this.saving = saving2;
      this.end = end2;
   }

   @Override
   public String toString() {
      String end2 = this.end;
      Double saving2 = this.saving;
      Double off2 = this.off;
      String rest2 = this.rest;
      String predicted2 = this.predicted;
      Double vertical2 = this.vertical;
      Long delay2 = this.delay;
      boolean jump2 = this.jump;
      double pitch2 = this.pitch;
      double yaw2 = this.yaw;
      String launch2 = this.launch;
      String by2 = this.by;
      return "LeapRecord(by="
         + by2
         + ", launch="
         + launch2
         + ", yaw="
         + yaw2
         + ", pitch="
         + pitch2
         + ", jump="
         + jump2
         + ", delay="
         + delay2
         + ", vertical="
         + vertical2
         + ", predicted="
         + predicted2
         + ", rest="
         + rest2
         + ", off="
         + off2
         + ", saving="
         + saving2
         + ", end="
         + end2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.by.hashCode();
      idx = idx * 31 + this.launch.hashCode();
      idx = idx * 31 + Double.hashCode(this.yaw);
      idx = idx * 31 + Double.hashCode(this.pitch);
      idx = idx * 31 + Boolean.hashCode(this.jump);
      idx = idx * 31 + (this.delay == null ? 0 : this.delay.hashCode());
      idx = idx * 31 + (this.vertical == null ? 0 : this.vertical.hashCode());
      idx = idx * 31 + (this.predicted == null ? 0 : this.predicted.hashCode());
      idx = idx * 31 + (this.rest == null ? 0 : this.rest.hashCode());
      idx = idx * 31 + (this.off == null ? 0 : this.off.hashCode());
      idx = idx * 31 + (this.saving == null ? 0 : this.saving.hashCode());
      return idx * 31 + this.end.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof LeapRecord)) {
         return false;
      } else {
         LeapRecord leapRecord = (LeapRecord)other;
         if (!Objects.equals(this.by, leapRecord.by)) {
            return false;
         } else if (!Objects.equals(this.launch, leapRecord.launch)) {
            return false;
         } else if (Double.compare(this.yaw, leapRecord.yaw) != 0) {
            return false;
         } else if (Double.compare(this.pitch, leapRecord.pitch) != 0) {
            return false;
         } else if (this.jump != leapRecord.jump) {
            return false;
         } else if (!Objects.equals(this.delay, leapRecord.delay)) {
            return false;
         } else if (!Intrinsics.areEqual(this.vertical, leapRecord.vertical)) {
            return false;
         } else if (!Objects.equals(this.predicted, leapRecord.predicted)) {
            return false;
         } else if (!Objects.equals(this.rest, leapRecord.rest)) {
            return false;
         } else if (!Intrinsics.areEqual(this.off, leapRecord.off)) {
            return false;
         } else {
            return (Intrinsics.areEqual(this.saving, leapRecord.saving)) && (Objects.equals(this.end, leapRecord.end));
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(LeapRecord leapRecord, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeStringElement(serialDescriptor, 0, leapRecord.by);
      compositeEncoder.encodeStringElement(serialDescriptor, 1, leapRecord.launch);
      compositeEncoder.encodeDoubleElement(serialDescriptor, 2, leapRecord.yaw);
      compositeEncoder.encodeDoubleElement(serialDescriptor, 3, leapRecord.pitch);
      compositeEncoder.encodeBooleanElement(serialDescriptor, 4, leapRecord.jump);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 5)) || (leapRecord.delay != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 5, LongSerializer.INSTANCE, leapRecord.delay);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 6)) || (leapRecord.vertical != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 6, DoubleSerializer.INSTANCE, leapRecord.vertical);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 7)) || (leapRecord.predicted != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 7, StringSerializer.INSTANCE, leapRecord.predicted);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 8)) || (leapRecord.rest != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 8, StringSerializer.INSTANCE, leapRecord.rest);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 9)) || (leapRecord.off != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 9, DoubleSerializer.INSTANCE, leapRecord.off);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 10)) || (leapRecord.saving != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 10, DoubleSerializer.INSTANCE, leapRecord.saving);
      }

      compositeEncoder.encodeStringElement(serialDescriptor, 11, leapRecord.end);
   }

   public LeapRecord(
      int idx,
      String by2,
      String launch2,
      double yaw2,
      double pitch2,
      boolean jump2,
      Long longVal,
      Double doubleVal,
      String str,
      String str2,
      Double doubleVal2,
      Double doubleVal3,
      String end2,
      SerializationConstructorMarker serializationMarker
   ) {
      if (2079 != (2079 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 2079, LeapRecord.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.by = by2;
      this.launch = launch2;
      this.yaw = yaw2;
      this.pitch = pitch2;
      this.jump = jump2;
      if ((idx & 32) == 0) {
         this.delay = null;
      } else {
         this.delay = longVal;
      }

      if ((idx & 64) == 0) {
         this.vertical = null;
      } else {
         this.vertical = doubleVal;
      }

      if ((idx & 128) == 0) {
         this.predicted = null;
      } else {
         this.predicted = str;
      }

      if ((idx & 256) == 0) {
         this.rest = null;
      } else {
         this.rest = str2;
      }

      if ((idx & 512) == 0) {
         this.off = null;
      } else {
         this.off = doubleVal2;
      }

      if ((idx & 1024) == 0) {
         this.saving = null;
      } else {
         this.saving = doubleVal3;
      }

      this.end = end2;
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final LeapRecord.Serializer INSTANCE = new LeapRecord.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, LeapRecord leapRecord) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         LeapRecord.writeSelf(leapRecord, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final LeapRecord deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         String text = null;
         double value = 0.0;
         double value2 = 0.0;
         boolean matched = false;
         Long val = null;
         Double value3 = null;
         String text2 = null;
         String text3 = null;
         Double value4 = null;
         Double value5 = null;
         String text4 = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
            idx |= 2;
            value = compositeDecoder.decodeDoubleElement(serialDescriptor, 2);
            idx |= 4;
            value2 = compositeDecoder.decodeDoubleElement(serialDescriptor, 3);
            idx |= 8;
            matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 4);
            idx |= 16;
            val = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 5, LongSerializer.INSTANCE, val);
            idx |= 32;
            value3 = (Double)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 6, DoubleSerializer.INSTANCE, value3);
            idx |= 64;
            text2 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 7, StringSerializer.INSTANCE, text2);
            idx |= 128;
            text3 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 8, StringSerializer.INSTANCE, text3);
            idx |= 256;
            value4 = (Double)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 9, DoubleSerializer.INSTANCE, value4);
            idx |= 512;
            value5 = (Double)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 10, DoubleSerializer.INSTANCE, value5);
            idx |= 1024;
            text4 = compositeDecoder.decodeStringElement(serialDescriptor, 11);
            idx |= 2048;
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
                     value = compositeDecoder.decodeDoubleElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  case 3:
                     value2 = compositeDecoder.decodeDoubleElement(serialDescriptor, 3);
                     idx |= 8;
                     break;
                  case 4:
                     matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  case 5:
                     val = (Long)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 5, LongSerializer.INSTANCE, val);
                     idx |= 32;
                     break;
                  case 6:
                     value3 = (Double)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 6, DoubleSerializer.INSTANCE, value3);
                     idx |= 64;
                     break;
                  case 7:
                     text2 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 7, StringSerializer.INSTANCE, text2);
                     idx |= 128;
                     break;
                  case 8:
                     text3 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 8, StringSerializer.INSTANCE, text3);
                     idx |= 256;
                     break;
                  case 9:
                     value4 = (Double)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 9, DoubleSerializer.INSTANCE, value4);
                     idx |= 512;
                     break;
                  case 10:
                     value5 = (Double)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 10, DoubleSerializer.INSTANCE, value5);
                     idx |= 1024;
                     break;
                  case 11:
                     text4 = compositeDecoder.decodeStringElement(serialDescriptor, 11);
                     idx |= 2048;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new LeapRecord(idx, str, text, value, value2, matched, val, value3, text2, text3, value4, value5, text4, null);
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
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(LongSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(DoubleSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(DoubleSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(DoubleSerializer.INSTANCE),
            StringSerializer.INSTANCE
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (LeapRecord)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.mining.LeapRecord", INSTANCE, 12
         );
         pluginGeneratedSerialDescriptor.addElement("by", false);
         pluginGeneratedSerialDescriptor.addElement("launch", false);
         pluginGeneratedSerialDescriptor.addElement("yaw", false);
         pluginGeneratedSerialDescriptor.addElement("pitch", false);
         pluginGeneratedSerialDescriptor.addElement("jump", false);
         pluginGeneratedSerialDescriptor.addElement("delay", true);
         pluginGeneratedSerialDescriptor.addElement("vertical", true);
         pluginGeneratedSerialDescriptor.addElement("predicted", true);
         pluginGeneratedSerialDescriptor.addElement("rest", true);
         pluginGeneratedSerialDescriptor.addElement("off", true);
         pluginGeneratedSerialDescriptor.addElement("saving", true);
         pluginGeneratedSerialDescriptor.addElement("end", false);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

}
