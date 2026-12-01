package zip.nebula.client.feature.mining.hotm;

import java.util.Objects;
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
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class HotmMilestone {
   public final String perkId;
   public final int targetLevel;

   @JvmStatic
   public static final void writeSelf(HotmMilestone hotmMilestone, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeStringElement(serialDescriptor, 0, hotmMilestone.perkId);
      compositeEncoder.encodeIntElement(serialDescriptor, 1, hotmMilestone.targetLevel);
   }

   public final HotmMilestone copy(String str, int idx) {
      return new HotmMilestone(str, idx);
   }

   public HotmMilestone(String perkId2, int targetLevel2) {
      this.perkId = perkId2;
      this.targetLevel = targetLevel2;
   }

   public HotmMilestone(int idx, String perkId2, int targetLevel2, SerializationConstructorMarker serializationMarker) {
      if (3 != (3 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 3, HotmMilestone.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.perkId = perkId2;
      this.targetLevel = targetLevel2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof HotmMilestone)) {
         return false;
      } else {
         HotmMilestone hotmMilestone = (HotmMilestone)other;
         return (Objects.equals(this.perkId, hotmMilestone.perkId)) && (this.targetLevel == hotmMilestone.targetLevel);
      }
   }

   @Override
   public String toString() {
      return "HotmMilestone(perkId=" + this.perkId + ", targetLevel=" + this.targetLevel + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.perkId.hashCode();
      return idx * 31 + Integer.hashCode(this.targetLevel);
   }

   public final int getTargetLevel() {
      return this.targetLevel;
   }

   public static HotmMilestone copyWithDefaults(HotmMilestone hotmMilestone, String str, int idx, int index, Object obj) {
      if ((index & 1) != 0) {
         str = hotmMilestone.perkId;
      }

      if ((index & 2) != 0) {
         idx = hotmMilestone.targetLevel;
      }

      return hotmMilestone.copy(str, idx);
   }

   public final String getPerkId() {
      return this.perkId;
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final HotmMilestone.Serializer INSTANCE = new HotmMilestone.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.mining.HotmMilestone", INSTANCE, 2
         );
         pluginGeneratedSerialDescriptor.addElement("perkId", false);
         pluginGeneratedSerialDescriptor.addElement("targetLevel", false);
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
         this.serializeTyped(encoder, (HotmMilestone)obj);
      }

      public final void serializeTyped(Encoder encoder, HotmMilestone hotmMilestone) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         HotmMilestone.writeSelf(hotmMilestone, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final HotmMilestone deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         int index = 0;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            index = compositeDecoder.decodeIntElement(serialDescriptor, 1);
            idx |= 2;
         } else {
            while (flag) {
               int index2 = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index2) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     index = compositeDecoder.decodeIntElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(index2);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new HotmMilestone(idx, str, index, null);
      }


      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{StringSerializer.INSTANCE, IntSerializer.INSTANCE};
      }
   }

}
