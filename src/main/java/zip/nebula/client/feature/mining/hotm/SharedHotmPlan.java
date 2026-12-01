package zip.nebula.client.feature.mining.hotm;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmField;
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
public final class SharedHotmPlan {
   public static final SharedHotmPlan.Companion COMPANION = new SharedHotmPlan.Companion(null);
   public final String name;
   public final HotmPlan plan;
   @JvmField
   public static final int count = HotmPlan.COMPOSE_STABILITY;

   public SharedHotmPlan(String name2, HotmPlan plan2) {
      this.name = name2;
      this.plan = plan2;
   }

   public final String getName() {
      return this.name;
   }

   public final HotmPlan getPlan() {
      return this.plan;
   }

   public final SharedHotmPlan copy(String str, HotmPlan hotmPlan) {
      return new SharedHotmPlan(str, hotmPlan);
   }

   public static SharedHotmPlan copyWithDefaults(SharedHotmPlan sharedHotmPlan, String str, HotmPlan hotmPlan, int idx, Object obj) {
      if ((idx & 1) != 0) {
         str = sharedHotmPlan.name;
      }

      if ((idx & 2) != 0) {
         hotmPlan = sharedHotmPlan.plan;
      }

      return sharedHotmPlan.copy(str, hotmPlan);
   }

   @Override
   public String toString() {
      return "SharedHotmPlan(name=" + this.name + ", plan=" + this.plan + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.name.hashCode();
      return idx * 31 + this.plan.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SharedHotmPlan)) {
         return false;
      } else {
         SharedHotmPlan sharedHotmPlan = (SharedHotmPlan)other;
         return (Objects.equals(this.name, sharedHotmPlan.name)) && (Objects.equals(this.plan, sharedHotmPlan.plan));
      }
   }

   @JvmStatic
   public static final void writeSelf(SharedHotmPlan sharedHotmPlan, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeStringElement(serialDescriptor, 0, sharedHotmPlan.name);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 1, HotmPlan.Serializer.INSTANCE, sharedHotmPlan.plan);
   }

   public SharedHotmPlan(int idx, String name2, HotmPlan plan2, SerializationConstructorMarker serializationMarker) {
      if (3 != (3 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 3, SharedHotmPlan.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.name = name2;
      this.plan = plan2;
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final SharedHotmPlan.Serializer INSTANCE = new SharedHotmPlan.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, SharedHotmPlan sharedHotmPlan) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         SharedHotmPlan.writeSelf(sharedHotmPlan, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final SharedHotmPlan deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         HotmPlan hotmPlan = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            hotmPlan = (HotmPlan)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, HotmPlan.Serializer.INSTANCE, hotmPlan);
            idx |= 2;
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
                     hotmPlan = (HotmPlan)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, HotmPlan.Serializer.INSTANCE, hotmPlan);
                     idx |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new SharedHotmPlan(idx, str, hotmPlan, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{StringSerializer.INSTANCE, HotmPlan.Serializer.INSTANCE};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (SharedHotmPlan)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.mining.SharedHotmPlan", INSTANCE, 2
         );
         pluginGeneratedSerialDescriptor.addElement("name", false);
         pluginGeneratedSerialDescriptor.addElement("plan", false);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

   public static final class Companion {
      public Companion() {
      }

      public final KSerializer createSerializer() {
         return SharedHotmPlan.Serializer.INSTANCE;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
