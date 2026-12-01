package zip.nebula.client.feature.mining.vein.route;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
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
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class MineRecord {
   public final int gems;
   public final double secondsRunning;
   public final int medianGemTicks;
   public final int givenUp;
   public final String end;
   public final Integer breakMedianTicks;
   public final int fossils;

   public MineRecord(int gems2, double secondsRunning2, int medianGemTicks2, int givenUp2, String end2, Integer breakMedianTicks2, int fossils2) {
      this.gems = gems2;
      this.secondsRunning = secondsRunning2;
      this.medianGemTicks = medianGemTicks2;
      this.givenUp = givenUp2;
      this.end = end2;
      this.breakMedianTicks = breakMedianTicks2;
      this.fossils = fossils2;
   }

   @Override
   public String toString() {
      int fossils2 = this.fossils;
      Integer breakMedianTicks2 = this.breakMedianTicks;
      String end2 = this.end;
      int givenUp2 = this.givenUp;
      int medianGemTicks2 = this.medianGemTicks;
      double secondsRunning2 = this.secondsRunning;
      int gems2 = this.gems;
      return "MineRecord(gems="
         + gems2
         + ", secondsRunning="
         + secondsRunning2
         + ", medianGemTicks="
         + medianGemTicks2
         + ", givenUp="
         + givenUp2
         + ", end="
         + end2
         + ", breakMedianTicks="
         + breakMedianTicks2
         + ", fossils="
         + fossils2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.gems);
      idx = idx * 31 + Double.hashCode(this.secondsRunning);
      idx = idx * 31 + Integer.hashCode(this.medianGemTicks);
      idx = idx * 31 + Integer.hashCode(this.givenUp);
      idx = idx * 31 + this.end.hashCode();
      idx = idx * 31 + (this.breakMedianTicks == null ? 0 : this.breakMedianTicks.hashCode());
      return idx * 31 + Integer.hashCode(this.fossils);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof MineRecord)) {
         return false;
      } else {
         MineRecord mineRecord = (MineRecord)other;
         if (this.gems != mineRecord.gems) {
            return false;
         } else if (Double.compare(this.secondsRunning, mineRecord.secondsRunning) != 0) {
            return false;
         } else if (this.medianGemTicks != mineRecord.medianGemTicks) {
            return false;
         } else if (this.givenUp != mineRecord.givenUp) {
            return false;
         } else if (!Objects.equals(this.end, mineRecord.end)) {
            return false;
         } else {
            return (Objects.equals(this.breakMedianTicks, mineRecord.breakMedianTicks)) && (this.fossils == mineRecord.fossils);
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(MineRecord mineRecord, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeIntElement(serialDescriptor, 0, mineRecord.gems);
      compositeEncoder.encodeDoubleElement(serialDescriptor, 1, mineRecord.secondsRunning);
      compositeEncoder.encodeIntElement(serialDescriptor, 2, mineRecord.medianGemTicks);
      compositeEncoder.encodeIntElement(serialDescriptor, 3, mineRecord.givenUp);
      compositeEncoder.encodeStringElement(serialDescriptor, 4, mineRecord.end);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 5)) || (mineRecord.breakMedianTicks != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 5, IntSerializer.INSTANCE, mineRecord.breakMedianTicks);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 6)) || (mineRecord.fossils != 0)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 6, mineRecord.fossils);
      }
   }

   public MineRecord(int idx, int gems2, double secondsRunning2, int medianGemTicks2, int givenUp2, String end2, Integer intVal, int index, SerializationConstructorMarker serializationMarker) {
      if (31 != (31 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 31, MineRecord.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.gems = gems2;
      this.secondsRunning = secondsRunning2;
      this.medianGemTicks = medianGemTicks2;
      this.givenUp = givenUp2;
      this.end = end2;
      if ((idx & 32) == 0) {
         this.breakMedianTicks = null;
      } else {
         this.breakMedianTicks = intVal;
      }

      if ((idx & 64) == 0) {
         this.fossils = 0;
      } else {
         this.fossils = index;
      }
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final MineRecord.Serializer INSTANCE = new MineRecord.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, MineRecord mineRecord) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         MineRecord.writeSelf(mineRecord, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final MineRecord deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         int index = 0;
         double value = 0.0;
         int index2 = 0;
         int index3 = 0;
         String str = null;
         Integer intVal = null;
         int index4 = 0;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            index = compositeDecoder.decodeIntElement(serialDescriptor, 0);
            idx |= 1;
            value = compositeDecoder.decodeDoubleElement(serialDescriptor, 1);
            idx |= 2;
            index2 = compositeDecoder.decodeIntElement(serialDescriptor, 2);
            idx |= 4;
            index3 = compositeDecoder.decodeIntElement(serialDescriptor, 3);
            idx |= 8;
            str = compositeDecoder.decodeStringElement(serialDescriptor, 4);
            idx |= 16;
            intVal = (Integer)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 5, IntSerializer.INSTANCE, intVal);
            idx |= 32;
            index4 = compositeDecoder.decodeIntElement(serialDescriptor, 6);
            idx |= 64;
         } else {
            while (flag) {
               int index5 = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index5) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     index = compositeDecoder.decodeIntElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     value = compositeDecoder.decodeDoubleElement(serialDescriptor, 1);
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
                     str = compositeDecoder.decodeStringElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  case 5:
                     intVal = (Integer)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 5, IntSerializer.INSTANCE, intVal);
                     idx |= 32;
                     break;
                  case 6:
                     index4 = compositeDecoder.decodeIntElement(serialDescriptor, 6);
                     idx |= 64;
                     break;
                  default:
                     throw new UnknownFieldException(index5);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new MineRecord(idx, index, value, index2, index3, str, intVal, index4, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{
            IntSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(IntSerializer.INSTANCE),
            IntSerializer.INSTANCE
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (MineRecord)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.mining.MineRecord", INSTANCE, 7
         );
         pluginGeneratedSerialDescriptor.addElement("gems", false);
         pluginGeneratedSerialDescriptor.addElement("secondsRunning", false);
         pluginGeneratedSerialDescriptor.addElement("medianGemTicks", false);
         pluginGeneratedSerialDescriptor.addElement("givenUp", false);
         pluginGeneratedSerialDescriptor.addElement("end", false);
         pluginGeneratedSerialDescriptor.addElement("breakMedianTicks", true);
         pluginGeneratedSerialDescriptor.addElement("fossils", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

}
