package zip.nebula.client.network.dto.telemetry;

import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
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

@Serializable
public final class SkillStatistics {
   public static final SkillStatistics.CompanionAlt Companion = new SkillStatistics.CompanionAlt(null);
   public final int level;
   public final double currentLevelXp;

   public SkillStatistics(int level2, double currentLevelXp2) {
      this.level = level2;
      this.currentLevelXp = currentLevelXp2;
   }

   @Override
   public String toString() {
      return "SkillStatistics(level=" + this.level + ", currentLevelXp=" + this.currentLevelXp + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.level);
      return idx * 31 + Double.hashCode(this.currentLevelXp);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SkillStatistics)) {
         return false;
      } else {
         SkillStatistics skillStatistics = (SkillStatistics)other;
         return !(this.level != skillStatistics.level) && (Double.compare(this.currentLevelXp, skillStatistics.currentLevelXp) == 0);
      }
   }

   @JvmStatic
   public static final void write$Self$zip_nebula_protocol(SkillStatistics skillStatistics, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeIntElement(serialDescriptor, 0, skillStatistics.level);
      compositeEncoder.encodeDoubleElement(serialDescriptor, 1, skillStatistics.currentLevelXp);
   }

   public SkillStatistics(int idx, int level2, double currentLevelXp2, SerializationConstructorMarker serializationMarker) {
      if (3 != (3 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 3, SkillStatistics.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.level = level2;
      this.currentLevelXp = currentLevelXp2;
   }

   public static final class CompanionAlt {
      public CompanionAlt() {
      }

      public CompanionAlt(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public final static class Serializer implements GeneratedSerializer {
      public static final SkillStatistics.Serializer INSTANCE = new SkillStatistics.Serializer();
      public static final SerialDescriptor descriptor;

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("zip.nebula.client.SkillStatistics", INSTANCE, 2);
         pluginGeneratedSerialDescriptor.addElement("level", false);
         pluginGeneratedSerialDescriptor.addElement("currentLevelXp", false);
         descriptor = pluginGeneratedSerialDescriptor;
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      public final SkillStatistics deserialize(Decoder decoder) {
         SerialDescriptor serialDescriptor = descriptor;
         boolean flag = true;
         int idx = 0;
         int index = 0;
         double value = 0.0;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            index = compositeDecoder.decodeIntElement(serialDescriptor, 0);
            idx |= 1;
            value = compositeDecoder.decodeDoubleElement(serialDescriptor, 1);
            idx |= 2;
         } else {
            while (flag) {
               int index2 = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index2) {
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
                  default:
                     throw new UnknownFieldException(index2);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new SkillStatistics(idx, index, value, null);
      }

      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serialize(encoder, (SkillStatistics)obj);
      }

      public final void serialize(Encoder encoder, SkillStatistics skillStatistics) {
         SerialDescriptor serialDescriptor = descriptor;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         SkillStatistics.write$Self$zip_nebula_protocol(skillStatistics, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }


      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{IntSerializer.INSTANCE, DoubleSerializer.INSTANCE};
      }
   }
}
