package zip.nebula.client.feature.mining.commissions;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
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
import zip.nebula.client.feature.miningqol.forge.ForgeSlot;
@Serializable
public final class ForgeState {
   public static final ForgeState.Companion COMPANION;
   public final List slots;
   public final long readAt;
   public final double quickForge;
   public static final int count;
   public static final Lazy[] childSerializers;


   public static boolean isSupported() {
      return true;
   }


   public final List getSlots() {
      return this.slots;
   }

   public static final KSerializer createSerializer() {
      return new ArrayListSerializer(ForgeSlot.Serializer.INSTANCE);
   }

   public final double getQuickForge() {
      return this.quickForge;
   }

   public ForgeState(int idx, List slots2, long readAt2, double doubleVal, SerializationConstructorMarker serializationMarker) {
      if (3 != (3 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 3, ForgeState.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.slots = slots2;
      this.readAt = readAt2;
      if ((idx & 4) == 0) {
         this.quickForge = 0.0;
      } else {
         this.quickForge = doubleVal;
      }
   }

   public ForgeState(List slots2, long readAt2, double quickForge2) {
      super();
      this.slots = slots2;
      this.readAt = readAt2;
      this.quickForge = quickForge2;
   }

   static {
      if (!isSupported()) {
      }

      COMPANION = new ForgeState.Companion(null);
      count = 8;
      Lazy[] lazys = new Lazy[]{LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) ForgeState::createSerializer)), null, null};
      childSerializers = lazys;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ForgeState)) {
         return false;
      } else {
         ForgeState forgeState = (ForgeState)other;
         if (!Objects.equals(this.slots, forgeState.slots)) {
            return false;
         } else {
            return !(this.readAt != forgeState.readAt) && (Double.compare(this.quickForge, forgeState.quickForge) == 0);
         }
      }
   }

   @Override
   public String toString() {
      double quickForge2 = this.quickForge;
      long readAt2 = this.readAt;
      List slots2 = this.slots;
      return "ForgeState(slots=" + slots2 + ", readAt=" + readAt2 + ", quickForge=" + quickForge2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.slots.hashCode();
      idx = idx * 31 + Long.hashCode(this.readAt);
      return idx * 31 + Double.hashCode(this.quickForge);
   }

   public final long getReadAt() {
      return this.readAt;
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   @JvmStatic
   public static final void writeSelf(ForgeState forgeState, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = childSerializers;
      compositeEncoder.encodeSerializableElement(serialDescriptor, 0, (SerializationStrategy)lazys[0].getValue(), forgeState.slots);
      compositeEncoder.encodeLongElement(serialDescriptor, 1, forgeState.readAt);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (Double.compare(forgeState.quickForge, 0.0) != 0)) {
         compositeEncoder.encodeDoubleElement(serialDescriptor, 2, forgeState.quickForge);
      }
   }

   public static final class Companion {
      public final KSerializer createSerializer() {
         return ForgeState.Serializer.INSTANCE;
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
      public static final ForgeState.Serializer INSTANCE = new ForgeState.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, ForgeState forgeState) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         ForgeState.writeSelf(forgeState, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final ForgeState deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         List list = null;
         long val = 0L;
         double value = 0.0;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = ForgeState.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)childSerializers2[0].getValue(), list);
            idx |= 1;
            val = compositeDecoder.decodeLongElement(serialDescriptor, 1);
            idx |= 2;
            value = compositeDecoder.decodeDoubleElement(serialDescriptor, 2);
            idx |= 4;
         } else {
            while (flag) {
               int index = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)childSerializers2[0].getValue(), list);
                     idx |= 1;
                     break;
                  case 1:
                     val = compositeDecoder.decodeLongElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  case 2:
                     value = compositeDecoder.decodeDoubleElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new ForgeState(idx, list, val, value, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = ForgeState.getChildSerializers();
         return new KSerializer[]{(KSerializer)childSerializers2[0].getValue(), LongSerializer.INSTANCE, DoubleSerializer.INSTANCE};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (ForgeState)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.mining.ForgeState", INSTANCE, 3
         );
         pluginGeneratedSerialDescriptor.addElement("slots", false);
         pluginGeneratedSerialDescriptor.addElement("readAt", false);
         pluginGeneratedSerialDescriptor.addElement("quickForge", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }
}
