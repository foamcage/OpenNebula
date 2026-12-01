package zip.nebula.client.feature.dungeonutils.brush;

import java.util.LinkedHashMap;
import java.util.Map;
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
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.LinkedHashSetSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import zip.nebula.client.util.io.BlockPosSerializer;
@Serializable
public final class BrushData {
   public static final BrushData.Companion COMPANION = new BrushData.Companion(null);
   public final Map preBlocks;
   public static final Lazy[] childSerializers;

   public final Map getPreBlocks() {
      return this.preBlocks;
   }

   public static final KSerializer createSerializer() {
      return new LinkedHashMapSerializer(BlockStateSerializer.INSTANCE, new LinkedHashSetSerializer(BlockPosSerializer.INSTANCE));
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   @JvmStatic
   public static final void writeSelf(BrushData brushData, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = childSerializers;
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (!Objects.equals(brushData.preBlocks, new LinkedHashMap()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 0, (SerializationStrategy)lazys[0].getValue(), brushData.preBlocks);
      }
   }

   public BrushData(int idx, Map map, SerializationConstructorMarker serializationMarker) {
      if ((0 & idx) != 0) {
         PluginExceptionsKt.throwMissingFieldException(idx, 0, BrushData.Serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((idx & 1) == 0) {
         this.preBlocks = new LinkedHashMap();
      } else {
         this.preBlocks = map;
      }
   }

   public BrushData() {
      this(null, 1, null);
   }

   public BrushData(Map map, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         map = new LinkedHashMap();
      }

      this(map);
   }

   public BrushData(Map preBlocks2) {
      super();
      this.preBlocks = preBlocks2;
   }

   static {
      Lazy[] lazys = new Lazy[]{LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) BrushData::createSerializer))};
      childSerializers = lazys;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof BrushData)) {
         return false;
      } else {
         BrushData brushData = (BrushData)other;
         return Objects.equals(this.preBlocks, brushData.preBlocks);
      }
   }

   @Override
   public String toString() {
      return "BrushData(preBlocks=" + this.preBlocks + ")";
   }

   @Override
   public int hashCode() {
      return this.preBlocks.hashCode();
   }

   public static final class Companion {
      public final KSerializer createSerializer() {
         return BrushData.Serializer.INSTANCE;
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
      public static final BrushData.Serializer INSTANCE = new BrushData.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.dungeonutils.BrushData", INSTANCE, 1
         );
         pluginGeneratedSerialDescriptor.addElement("preBlocks", true);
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
         this.serializeTyped(encoder, (BrushData)obj);
      }

      public final BrushData deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         byte sizeDp = 0;
         Map map = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = BrushData.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)childSerializers2[0].getValue(), map);
            sizeDp |= 1;
         } else {
            while (flag) {
               int idx = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (idx) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)childSerializers2[0].getValue(), map);
                     sizeDp |= 1;
                     break;
                  default:
                     throw new UnknownFieldException(idx);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new BrushData(sizeDp, map, null);
      }

      public final void serializeTyped(Encoder encoder, BrushData brushData) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         BrushData.writeSelf(brushData, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }


      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = BrushData.getChildSerializers();
         return new KSerializer[]{(KSerializer)childSerializers2[0].getValue()};
      }
   }
}
