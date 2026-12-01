package zip.nebula.client.feature.miningqol.forge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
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
import kotlinx.serialization.internal.EnumsKt;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.LongSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.feature.mining.commissions.ForgeState;
@Serializable
public final class ForgeSlot {
   public final ForgeSlotState state;
   public final String item;
   public final long endsAt;
   @JvmField
   public static final Lazy[] CHILD_SERIALIZERS;

   public ForgeSlot(ForgeSlotState state2, String item2, long endsAt2) {
      this.state = state2;
      this.item = item2;
      this.endsAt = endsAt2;
   }

   public ForgeSlot(ForgeSlotState forgeSlotState, String str, long longVal, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         str = null;
      }

      if ((idx & 4) != 0) {
         longVal = 0L;
      }

      this(forgeSlotState, str, longVal);
   }

   public final ForgeSlotState getState() {
      return this.state;
   }

   public final String getItem() {
      return this.item;
   }

   public final long getEndsAt() {
      return this.endsAt;
   }

   @Override
   public String toString() {
      long endsAt2 = this.endsAt;
      String item2 = this.item;
      ForgeSlotState state2 = this.state;
      return "ForgeSlot(state=" + state2 + ", item=" + item2 + ", endsAt=" + endsAt2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.state.hashCode();
      idx = idx * 31 + (this.item == null ? 0 : this.item.hashCode());
      return idx * 31 + Long.hashCode(this.endsAt);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ForgeSlot)) {
         return false;
      } else {
         ForgeSlot forgeSlot = (ForgeSlot)other;
         if (this.state != forgeSlot.state) {
            return false;
         } else {
            return (Objects.equals(this.item, forgeSlot.item)) && (this.endsAt == forgeSlot.endsAt);
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(ForgeSlot forgeSlot, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = CHILD_SERIALIZERS;
      compositeEncoder.encodeSerializableElement(serialDescriptor, 0, (SerializationStrategy)lazys[0].getValue(), forgeSlot.state);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (forgeSlot.item != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 1, StringSerializer.INSTANCE, forgeSlot.item);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (forgeSlot.endsAt != 0L)) {
         compositeEncoder.encodeLongElement(serialDescriptor, 2, forgeSlot.endsAt);
      }
   }

   public ForgeSlot(int idx, ForgeSlotState state2, String str, long longVal, SerializationConstructorMarker serializationMarker) {
      if (1 != (1 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 1, ForgeSlot.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.state = state2;
      if ((idx & 2) == 0) {
         this.item = null;
      } else {
         this.item = str;
      }

      if ((idx & 4) == 0) {
         this.endsAt = 0L;
      } else {
         this.endsAt = longVal;
      }
   }

   public static final KSerializer resolveSerializer() {
      return EnumsKt.createSimpleEnumSerializer("zip.nebula.client.feature.miningqol.ForgeSlotState", ForgeSlotState.values());
   }

   public static final Lazy[] getCHILD_SERIALIZERS() {
      return CHILD_SERIALIZERS;
   }

   static {
      Lazy[] lazys = new Lazy[]{LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) ForgeSlot::resolveSerializer)), null, null};
      CHILD_SERIALIZERS = lazys;
   }


   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final ForgeSlot.Serializer INSTANCE = new ForgeSlot.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, ForgeSlot forgeSlot) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         ForgeSlot.writeSelf(forgeSlot, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final ForgeSlot deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         ForgeSlotState forgeSlotState = null;
         String str = null;
         long val = 0L;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] child_serializers = ForgeSlot.getCHILD_SERIALIZERS();
         if (compositeDecoder.decodeSequentially()) {
            forgeSlotState = (ForgeSlotState)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)child_serializers[0].getValue(), forgeSlotState);
            idx |= 1;
            str = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, StringSerializer.INSTANCE, str);
            idx |= 2;
            val = compositeDecoder.decodeLongElement(serialDescriptor, 2);
            idx |= 4;
         } else {
            while (flag) {
               int index = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     forgeSlotState = (ForgeSlotState)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)child_serializers[0].getValue(), forgeSlotState);
                     idx |= 1;
                     break;
                  case 1:
                     str = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, StringSerializer.INSTANCE, str);
                     idx |= 2;
                     break;
                  case 2:
                     val = compositeDecoder.decodeLongElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new ForgeSlot(idx, forgeSlotState, str, val, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] child_serializers = ForgeSlot.getCHILD_SERIALIZERS();
         return new KSerializer[]{(KSerializer)child_serializers[0].getValue(), BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE), LongSerializer.INSTANCE};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (ForgeSlot)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.miningqol.ForgeSlot", INSTANCE, 3
         );
         pluginGeneratedSerialDescriptor.addElement("state", false);
         pluginGeneratedSerialDescriptor.addElement("item", true);
         pluginGeneratedSerialDescriptor.addElement("endsAt", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

   public ForgeSlot(ForgeSlotState forgeSlotState) {
      this(forgeSlotState, (String) null, 0L, 6, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public ForgeSlot(ForgeSlotState forgeSlotState, String str) {
      this(forgeSlotState, str, 0L, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
