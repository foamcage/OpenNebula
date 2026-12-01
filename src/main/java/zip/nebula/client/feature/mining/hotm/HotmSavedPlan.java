package zip.nebula.client.feature.mining.hotm;

import androidx.compose.runtime.internal.StabilityInferred;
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
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class HotmSavedPlan {
   public final String id;
   public final String name;
   public final HotmPlan plan;

   public HotmSavedPlan(String id2, String name2, HotmPlan plan2) {
      this.id = id2;
      this.name = name2;
      this.plan = plan2;
   }

   public final String getId() {
      return this.id;
   }

   public final String getName() {
      return this.name;
   }

   public final HotmPlan getPlan() {
      return this.plan;
   }

   public final HotmSavedPlan copy(String str, String str2, HotmPlan hotmPlan) {
      return new HotmSavedPlan(str, str2, hotmPlan);
   }

   public static HotmSavedPlan copyWithDefaults(HotmSavedPlan hotmSavedPlan, String str, String str2, HotmPlan hotmPlan, int idx, Object obj) {
      if ((idx & 1) != 0) {
         str = hotmSavedPlan.id;
      }

      if ((idx & 2) != 0) {
         str2 = hotmSavedPlan.name;
      }

      if ((idx & 4) != 0) {
         hotmPlan = hotmSavedPlan.plan;
      }

      return hotmSavedPlan.copy(str, str2, hotmPlan);
   }

   @Override
   public String toString() {
      HotmPlan plan2 = this.plan;
      String name2 = this.name;
      String id2 = this.id;
      return "HotmSavedPlan(id=" + id2 + ", name=" + name2 + ", plan=" + plan2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.id.hashCode();
      idx = idx * 31 + this.name.hashCode();
      return idx * 31 + this.plan.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof HotmSavedPlan)) {
         return false;
      } else {
         HotmSavedPlan hotmSavedPlan = (HotmSavedPlan)other;
         if (!Objects.equals(this.id, hotmSavedPlan.id)) {
            return false;
         } else {
            return (Objects.equals(this.name, hotmSavedPlan.name)) && (Objects.equals(this.plan, hotmSavedPlan.plan));
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(HotmSavedPlan hotmSavedPlan, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeStringElement(serialDescriptor, 0, hotmSavedPlan.id);
      compositeEncoder.encodeStringElement(serialDescriptor, 1, hotmSavedPlan.name);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (!Objects.equals(hotmSavedPlan.plan, new HotmPlan(0, null, null, null, null, null, 63, null)))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 2, HotmPlan.Serializer.INSTANCE, hotmSavedPlan.plan);
      }
   }

   public HotmSavedPlan(int idx, String id2, String name2, HotmPlan hotmPlan, SerializationConstructorMarker serializationMarker) {
      if (3 != (3 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 3, HotmSavedPlan.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.id = id2;
      this.name = name2;
      if ((idx & 4) == 0) {
         this.plan = new HotmPlan(0, null, null, null, null, null, 63, null);
      } else {
         this.plan = hotmPlan;
      }
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final HotmSavedPlan.Serializer INSTANCE = new HotmSavedPlan.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final HotmSavedPlan deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         String text = null;
         HotmPlan hotmPlan = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
            idx |= 2;
            hotmPlan = (HotmPlan)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, HotmPlan.Serializer.INSTANCE, hotmPlan);
            idx |= 4;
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
                     hotmPlan = (HotmPlan)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, HotmPlan.Serializer.INSTANCE, hotmPlan);
                     idx |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new HotmSavedPlan(idx, str, text, hotmPlan, null);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.mining.HotmSavedPlan", INSTANCE, 3
         );
         pluginGeneratedSerialDescriptor.addElement("id", false);
         pluginGeneratedSerialDescriptor.addElement("name", false);
         pluginGeneratedSerialDescriptor.addElement("plan", true);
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
         this.serializeTyped(encoder, (HotmSavedPlan)obj);
      }

      public final void serializeTyped(Encoder encoder, HotmSavedPlan hotmSavedPlan) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         HotmSavedPlan.writeSelf(hotmSavedPlan, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }


      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{StringSerializer.INSTANCE, StringSerializer.INSTANCE, HotmPlan.Serializer.INSTANCE};
      }
   }

}
