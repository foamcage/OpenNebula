package zip.nebula.client.feature.qol.fairysoul;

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
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.ClientEvent;
@Serializable
public final class FairySoulWaypoint {
   public final int id;
   public final List pos;
   public final String requires;
   public final boolean parkourAlso;
   public final List approach;
   public final List stages;
   public final boolean sneak;
   public final boolean noAotv;
   public final Vec3 position;
   public final Vec3 secondaryPosition;
   @JvmField
   public static final int count;
   @JvmField
   public static final Lazy[] childSerializers;

   public final int getId() {
      return this.id;
   }

   public final List getPos() {
      return this.pos;
   }

   public final String getRequires() {
      return this.requires;
   }

   public final boolean isParkourAlso() {
      return this.parkourAlso;
   }

   public final List getApproach() {
      return this.approach;
   }

   public final List getStages() {
      return this.stages;
   }

   public final boolean isSneak() {
      return this.sneak;
   }

   public final boolean isNoAotv() {
      return this.noAotv;
   }

   public final Vec3 getPosition() {
      return this.position;
   }

   public final Vec3 getSecondaryPosition() {
      return this.secondaryPosition;
   }

   @JvmStatic
   public static final void writeSelf(FairySoulWaypoint fairySoulWaypoint, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = childSerializers;
      compositeEncoder.encodeIntElement(serialDescriptor, 0, fairySoulWaypoint.id);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), fairySoulWaypoint.pos);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (!Objects.equals(fairySoulWaypoint.requires, "none"))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 2, fairySoulWaypoint.requires);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (fairySoulWaypoint.parkourAlso)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 3, fairySoulWaypoint.parkourAlso);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (fairySoulWaypoint.approach != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 4, (SerializationStrategy)lazys[4].getValue(), fairySoulWaypoint.approach);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 5)) || (!Objects.equals(fairySoulWaypoint.stages, CollectionsKt.emptyList()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 5, (SerializationStrategy)lazys[5].getValue(), fairySoulWaypoint.stages);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 6)) || (fairySoulWaypoint.sneak)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 6, fairySoulWaypoint.sneak);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 7)) || (fairySoulWaypoint.noAotv)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 7, fairySoulWaypoint.noAotv);
      }
   }

   public FairySoulWaypoint(
      int idx, int id2, List pos2, String str, boolean flag, List list, List list2, boolean flag2, boolean flag3, SerializationConstructorMarker serializationMarker
   ) {
      if (3 != (3 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 3, FairySoulWaypoint.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.id = id2;
      this.pos = pos2;
      if ((idx & 4) == 0) {
         this.requires = "none";
      } else {
         this.requires = str;
      }

      if ((idx & 8) == 0) {
         this.parkourAlso = false;
      } else {
         this.parkourAlso = flag;
      }

      if ((idx & 16) == 0) {
         this.approach = null;
      } else {
         this.approach = list;
      }

      if ((idx & 32) == 0) {
         this.stages = CollectionsKt.emptyList();
      } else {
         this.stages = list2;
      }

      if ((idx & 64) == 0) {
         this.sneak = false;
      } else {
         this.sneak = flag2;
      }

      if ((idx & 128) == 0) {
         this.noAotv = false;
      } else {
         this.noAotv = flag3;
      }

      this.position = new Vec3(
         ((Number)this.pos.get(0)).doubleValue() + 0.5,
         ((Number)this.pos.get(1)).doubleValue() - 1.45,
         ((Number)this.pos.get(2)).doubleValue() + 0.5
      );
      this.secondaryPosition = new Vec3(
         ((Number)this.pos.get(0)).doubleValue() + 0.5,
         ((Number)this.pos.get(1)).doubleValue() + 0.5,
         ((Number)this.pos.get(2)).doubleValue() + 0.5
      );
   }

   public static final KSerializer createSerializer() {
      return new ArrayListSerializer(IntSerializer.INSTANCE);
   }

   public static final KSerializer createSerializerSecondary() {
      return new ArrayListSerializer(IntSerializer.INSTANCE);
   }

   public static final KSerializer createSerializerAlt() {
      return new ArrayListSerializer(FairySoulNodeCatalog.Serializer.INSTANCE);
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   static {

      count = 8;
      Lazy[] lazys = new Lazy[]{
         null,
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) FairySoulWaypoint::createSerializer)),
         null,
         null,
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) FairySoulWaypoint::createSerializerSecondary)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) FairySoulWaypoint::createSerializerAlt)),
         null,
         null
      };
      childSerializers = lazys;
   }




   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final FairySoulWaypoint.Serializer INSTANCE = new FairySoulWaypoint.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, FairySoulWaypoint fairySoulWaypoint) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         FairySoulWaypoint.writeSelf(fairySoulWaypoint, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final FairySoulWaypoint deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         int index = 0;
         List list = null;
         String str = null;
         boolean matched = false;
         List list2 = null;
         List list3 = null;
         boolean matched2 = false;
         boolean matched3 = false;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = FairySoulWaypoint.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            index = compositeDecoder.decodeIntElement(serialDescriptor, 0);
            idx |= 1;
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), list);
            idx |= 2;
            str = compositeDecoder.decodeStringElement(serialDescriptor, 2);
            idx |= 4;
            matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 3);
            idx |= 8;
            list2 = (List)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 4, (DeserializationStrategy)childSerializers2[4].getValue(), list2);
            idx |= 16;
            list3 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 5, (DeserializationStrategy)childSerializers2[5].getValue(), list3);
            idx |= 32;
            matched2 = compositeDecoder.decodeBooleanElement(serialDescriptor, 6);
            idx |= 64;
            matched3 = compositeDecoder.decodeBooleanElement(serialDescriptor, 7);
            idx |= 128;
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
                     list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), list);
                     idx |= 2;
                     break;
                  case 2:
                     str = compositeDecoder.decodeStringElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  case 3:
                     matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 3);
                     idx |= 8;
                     break;
                  case 4:
                     list2 = (List)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 4, (DeserializationStrategy)childSerializers2[4].getValue(), list2);
                     idx |= 16;
                     break;
                  case 5:
                     list3 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 5, (DeserializationStrategy)childSerializers2[5].getValue(), list3);
                     idx |= 32;
                     break;
                  case 6:
                     matched2 = compositeDecoder.decodeBooleanElement(serialDescriptor, 6);
                     idx |= 64;
                     break;
                  case 7:
                     matched3 = compositeDecoder.decodeBooleanElement(serialDescriptor, 7);
                     idx |= 128;
                     break;
                  default:
                     throw new UnknownFieldException(index2);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new FairySoulWaypoint(idx, index, list, str, matched, list2, list3, matched2, matched3, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = FairySoulWaypoint.getChildSerializers();
         return new KSerializer[]{
            IntSerializer.INSTANCE,
            (KSerializer)childSerializers2[1].getValue(),
            StringSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable((KSerializer)childSerializers2[4].getValue()),
            (KSerializer)childSerializers2[5].getValue(),
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (FairySoulWaypoint)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.qol.FairySoulWaypoint", INSTANCE, 8
         );
         pluginGeneratedSerialDescriptor.addElement("id", false);
         pluginGeneratedSerialDescriptor.addElement("pos", false);
         pluginGeneratedSerialDescriptor.addElement("requires", true);
         pluginGeneratedSerialDescriptor.addElement("parkourAlso", true);
         pluginGeneratedSerialDescriptor.addElement("approach", true);
         pluginGeneratedSerialDescriptor.addElement("stages", true);
         pluginGeneratedSerialDescriptor.addElement("sneak", true);
         pluginGeneratedSerialDescriptor.addElement("noAotv", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }
}
