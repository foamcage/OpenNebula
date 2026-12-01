package zip.nebula.client.feature.farming.route;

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
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.feature.farming.macro.SkyblockCropType;
@Serializable
public final class FarmSetup {
   public final String name;
   public final SkyblockCropType farmType;
   public final List nodes;
   public final FarmingPosition rewarp;
   public final boolean sameRotation;
   @JvmField
   public static final int COMPOSE_STABILITY = 8;
   @JvmField
   public static final Lazy[] childSerializers;

   public FarmSetup(String name2, SkyblockCropType farmType2, List nodes2, FarmingPosition rewarp2, boolean sameRotation2) {
      this.name = name2;
      this.farmType = farmType2;
      this.nodes = nodes2;
      this.rewarp = rewarp2;
      this.sameRotation = sameRotation2;
   }

   public FarmSetup(String str, SkyblockCropType skyblockCropType, List list, FarmingPosition farmingPosition, boolean flag, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         skyblockCropType = null;
      }

      if ((idx & 4) != 0) {
         list = CollectionsKt.emptyList();
      }

      if ((idx & 8) != 0) {
         farmingPosition = null;
      }

      if ((idx & 16) != 0) {
         flag = true;
      }

      this(str, skyblockCropType, list, farmingPosition, flag);
   }

   public final String getName() {
      return this.name;
   }

   public final SkyblockCropType getFarmType() {
      return this.farmType;
   }

   public final List getNodes() {
      return this.nodes;
   }

   public final FarmingPosition getRewarp() {
      return this.rewarp;
   }

   public final boolean isSameRotation() {
      return this.sameRotation;
   }

   public final FarmingPosition getFarmingPosition() {
      FarmingNode farmingNode = (FarmingNode)CollectionsKt.firstOrNull(this.nodes);
      return farmingNode != null ? farmingNode.getPos() : null;
   }

   public final boolean isSetupReady() {
      return this.nodes.size() > 2
         && Objects.equals(
            ((FarmingNode)CollectionsKt.last(this.nodes)).getPos(), ((FarmingNode)CollectionsKt.first(this.nodes)).getPos()
         );
   }

   public final FarmSetup copy(String str, SkyblockCropType skyblockCropType, List list, FarmingPosition farmingPosition, boolean flag) {
      return new FarmSetup(str, skyblockCropType, list, farmingPosition, flag);
   }

   public static FarmSetup copyWithDefaults(
      FarmSetup farmSetup, String str, SkyblockCropType skyblockCropType, List list, FarmingPosition farmingPosition, boolean flag, int idx, Object obj
   ) {
      if ((idx & 1) != 0) {
         str = farmSetup.name;
      }

      if ((idx & 2) != 0) {
         skyblockCropType = farmSetup.farmType;
      }

      if ((idx & 4) != 0) {
         list = farmSetup.nodes;
      }

      if ((idx & 8) != 0) {
         farmingPosition = farmSetup.rewarp;
      }

      if ((idx & 16) != 0) {
         flag = farmSetup.sameRotation;
      }

      return farmSetup.copy(str, skyblockCropType, list, farmingPosition, flag);
   }

   @Override
   public String toString() {
      boolean sameRotation2 = this.sameRotation;
      FarmingPosition rewarp2 = this.rewarp;
      List nodes2 = this.nodes;
      SkyblockCropType farmType2 = this.farmType;
      String name2 = this.name;
      return "FarmSetup(name=" + name2 + ", farmType=" + farmType2 + ", nodes=" + nodes2 + ", rewarp=" + rewarp2 + ", sameRotation=" + sameRotation2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.name.hashCode();
      idx = idx * 31 + (this.farmType == null ? 0 : this.farmType.hashCode());
      idx = idx * 31 + this.nodes.hashCode();
      idx = idx * 31 + (this.rewarp == null ? 0 : this.rewarp.hashCode());
      return idx * 31 + Boolean.hashCode(this.sameRotation);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FarmSetup)) {
         return false;
      } else {
         FarmSetup farmSetup = (FarmSetup)other;
         if (!Objects.equals(this.name, farmSetup.name)) {
            return false;
         } else if (this.farmType != farmSetup.farmType) {
            return false;
         } else if (!Objects.equals(this.nodes, farmSetup.nodes)) {
            return false;
         } else {
            return (Objects.equals(this.rewarp, farmSetup.rewarp)) && (this.sameRotation == farmSetup.sameRotation);
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(FarmSetup farmSetup, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = childSerializers;
      compositeEncoder.encodeStringElement(serialDescriptor, 0, farmSetup.name);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (farmSetup.farmType != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), farmSetup.farmType);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (!Objects.equals(farmSetup.nodes, CollectionsKt.emptyList()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 2, (SerializationStrategy)lazys[2].getValue(), farmSetup.nodes);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (farmSetup.rewarp != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 3, FarmingPosition.Serializer.INSTANCE, farmSetup.rewarp);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (!farmSetup.sameRotation)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 4, farmSetup.sameRotation);
      }
   }

   public FarmSetup(int idx, String name2, SkyblockCropType skyblockCropType, List list, FarmingPosition farmingPosition, boolean flag, SerializationConstructorMarker serializationMarker) {
      if (1 != (1 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 1, FarmSetup.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.name = name2;
      if ((idx & 2) == 0) {
         this.farmType = null;
      } else {
         this.farmType = skyblockCropType;
      }

      if ((idx & 4) == 0) {
         this.nodes = CollectionsKt.emptyList();
      } else {
         this.nodes = list;
      }

      if ((idx & 8) == 0) {
         this.rewarp = null;
      } else {
         this.rewarp = farmingPosition;
      }

      if ((idx & 16) == 0) {
         this.sameRotation = true;
      } else {
         this.sameRotation = flag;
      }
   }

   public static final KSerializer createSerializer() {
      return SkyblockCropType.Companion.getKSerializer();
   }

   public static final KSerializer createSerializerSecondary() {
      return new ArrayListSerializer(FarmingNode.Serializer.INSTANCE);
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   static {
      Lazy[] lazys = new Lazy[]{
         null,
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) FarmSetup::createSerializer)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) FarmSetup::createSerializerSecondary)),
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
      public static final FarmSetup.Serializer INSTANCE = new FarmSetup.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, FarmSetup farmSetup) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         FarmSetup.writeSelf(farmSetup, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final FarmSetup deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         SkyblockCropType skyblockCropType = null;
         List list = null;
         FarmingPosition farmingPosition = null;
         boolean matched = false;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = FarmSetup.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            skyblockCropType = (SkyblockCropType)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), skyblockCropType);
            idx |= 2;
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), list);
            idx |= 4;
            farmingPosition = (FarmingPosition)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 3, FarmingPosition.Serializer.INSTANCE, farmingPosition);
            idx |= 8;
            matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 4);
            idx |= 16;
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
                     skyblockCropType = (SkyblockCropType)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), skyblockCropType);
                     idx |= 2;
                     break;
                  case 2:
                     list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), list);
                     idx |= 4;
                     break;
                  case 3:
                     farmingPosition = (FarmingPosition)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 3, FarmingPosition.Serializer.INSTANCE, farmingPosition);
                     idx |= 8;
                     break;
                  case 4:
                     matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new FarmSetup(idx, str, skyblockCropType, list, farmingPosition, matched, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = FarmSetup.getChildSerializers();
         return new KSerializer[]{
            StringSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable((KSerializer)childSerializers2[1].getValue()),
            (KSerializer)childSerializers2[2].getValue(),
            BuiltinSerializersKt.getNullable(FarmingPosition.Serializer.INSTANCE),
            BooleanSerializer.INSTANCE
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (FarmSetup)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.farming.FarmSetup", INSTANCE, 5
         );
         pluginGeneratedSerialDescriptor.addElement("name", false);
         pluginGeneratedSerialDescriptor.addElement("farmType", true);
         pluginGeneratedSerialDescriptor.addElement("nodes", true);
         pluginGeneratedSerialDescriptor.addElement("rewarp", true);
         pluginGeneratedSerialDescriptor.addElement("sameRotation", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

   public FarmSetup(String str, SkyblockCropType skyblockCropType, java.util.List list) {
      this(str, skyblockCropType, list, (FarmingPosition) null, false, 24, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public FarmSetup(String str, SkyblockCropType skyblockCropType) {
      this(str, skyblockCropType, (java.util.List) null, (FarmingPosition) null, false, 28, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
