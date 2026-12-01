package zip.nebula.client.feature.qol.fairysoul;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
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
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;

@Serializable
public final class FairySoulDataset {
   public static final FairySoulDataset.Companion COMPANION = new FairySoulDataset.Companion(null);
   public final String island;
   public final List souls;
   public final List noEtherwarp;
   public final List oneTry;
   public final List islands;
   public final List unreachable;
   public final int total;
   @JvmField
   public static final Lazy[] childSerializers;

   public final String getIsland() {
      return this.island;
   }

   public final List getSouls() {
      return this.souls;
   }

   public final List getNoEtherwarp() {
      return this.noEtherwarp;
   }

   public final List getOneTry() {
      return this.oneTry;
   }

   public final List getIslands() {
      return this.islands;
   }

   public final List getUnreachable() {
      return this.unreachable;
   }

   public final int getTotal() {
      return this.total;
   }

   @JvmStatic
   public static final void writeSelf(FairySoulDataset fairySoulDataset, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = childSerializers;
      compositeEncoder.encodeStringElement(serialDescriptor, 0, fairySoulDataset.island);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), fairySoulDataset.souls);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 2, (SerializationStrategy)lazys[2].getValue(), fairySoulDataset.noEtherwarp);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 3, (SerializationStrategy)lazys[3].getValue(), fairySoulDataset.oneTry);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 4, (SerializationStrategy)lazys[4].getValue(), fairySoulDataset.islands);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 5, (SerializationStrategy)lazys[5].getValue(), fairySoulDataset.unreachable);
      compositeEncoder.encodeIntElement(serialDescriptor, 6, fairySoulDataset.total);
   }

   public FairySoulDataset(int idx, String island2, List souls2, List noEtherwarp2, List oneTry2, List islands2, List unreachable2, int total2, SerializationConstructorMarker serializationMarker) {
      if (127 != (127 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 127, FairySoulDataset.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.island = island2;
      this.souls = souls2;
      this.noEtherwarp = noEtherwarp2;
      this.oneTry = oneTry2;
      this.islands = islands2;
      this.unreachable = unreachable2;
      this.total = total2;
   }

   public static final KSerializer createSerializer() {
      return new ArrayListSerializer(FairySoulWaypoint.Serializer.INSTANCE);
   }

   public static final KSerializer createSerializerSecondary() {
      return new ArrayListSerializer(IntSerializer.INSTANCE);
   }

   public static final KSerializer createSerializerAlt() {
      return new ArrayListSerializer(IntSerializer.INSTANCE);
   }

   public static final KSerializer createSerializerFallback() {
      return new ArrayListSerializer(StringSerializer.INSTANCE);
   }

   public static final KSerializer createSerializerExtra() {
      return new ArrayListSerializer(FairySoulDataset.IslandSoulGroup.Serializer.INSTANCE);
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   static {
      Lazy[] lazys = new Lazy[]{
         null,
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) FairySoulDataset::createSerializer)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) FairySoulDataset::createSerializerSecondary)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) FairySoulDataset::createSerializerAlt)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) FairySoulDataset::createSerializerFallback)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) FairySoulDataset::createSerializerExtra)),
         null
      };
      childSerializers = lazys;
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final FairySoulDataset.Serializer INSTANCE = new FairySoulDataset.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, FairySoulDataset fairySoulDataset) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         FairySoulDataset.writeSelf(fairySoulDataset, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final FairySoulDataset deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         List list = null;
         List list2 = null;
         List list3 = null;
         List list4 = null;
         List list5 = null;
         int index = 0;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = FairySoulDataset.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), list);
            idx |= 2;
            list2 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), list2);
            idx |= 4;
            list3 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)childSerializers2[3].getValue(), list3);
            idx |= 8;
            list4 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 4, (DeserializationStrategy)childSerializers2[4].getValue(), list4);
            idx |= 16;
            list5 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 5, (DeserializationStrategy)childSerializers2[5].getValue(), list5);
            idx |= 32;
            index = compositeDecoder.decodeIntElement(serialDescriptor, 6);
            idx |= 64;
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
                     list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), list);
                     idx |= 2;
                     break;
                  case 2:
                     list2 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), list2);
                     idx |= 4;
                     break;
                  case 3:
                     list3 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)childSerializers2[3].getValue(), list3);
                     idx |= 8;
                     break;
                  case 4:
                     list4 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 4, (DeserializationStrategy)childSerializers2[4].getValue(), list4);
                     idx |= 16;
                     break;
                  case 5:
                     list5 = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 5, (DeserializationStrategy)childSerializers2[5].getValue(), list5);
                     idx |= 32;
                     break;
                  case 6:
                     index = compositeDecoder.decodeIntElement(serialDescriptor, 6);
                     idx |= 64;
                     break;
                  default:
                     throw new UnknownFieldException(index2);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new FairySoulDataset(idx, str, list, list2, list3, list4, list5, index, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = FairySoulDataset.getChildSerializers();
         return new KSerializer[]{
            StringSerializer.INSTANCE,
            (KSerializer)childSerializers2[1].getValue(),
            (KSerializer)childSerializers2[2].getValue(),
            (KSerializer)childSerializers2[3].getValue(),
            (KSerializer)childSerializers2[4].getValue(),
            (KSerializer)childSerializers2[5].getValue(),
            IntSerializer.INSTANCE
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (FairySoulDataset)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.qol.FairySoulDataset", INSTANCE, 7
         );
         pluginGeneratedSerialDescriptor.addElement("island", false);
         pluginGeneratedSerialDescriptor.addElement("souls", false);
         pluginGeneratedSerialDescriptor.addElement("noEtherwarp", false);
         pluginGeneratedSerialDescriptor.addElement("oneTry", false);
         pluginGeneratedSerialDescriptor.addElement("islands", false);
         pluginGeneratedSerialDescriptor.addElement("unreachable", false);
         pluginGeneratedSerialDescriptor.addElement("total", false);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

   public static final class Companion {
      public Companion() {
      }

      public final KSerializer createSerializer() {
         return FairySoulDataset.Serializer.INSTANCE;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   @Serializable
   public final static class IslandSoulGroup {
      public final String island;
      public final int id;
      public final String reason;

      public final String getIsland() {
         return this.island;
      }

      public final int getId() {
         return this.id;
      }

      public final String getReason() {
         return this.reason;
      }

      @JvmStatic
      public static final void writeSelf(FairySoulDataset.IslandSoulGroup islandSoulGroup, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         compositeEncoder.encodeStringElement(serialDescriptor, 0, islandSoulGroup.island);
         compositeEncoder.encodeIntElement(serialDescriptor, 1, islandSoulGroup.id);
         compositeEncoder.encodeStringElement(serialDescriptor, 2, islandSoulGroup.reason);
      }

      public IslandSoulGroup(int idx, String island2, int id2, String reason2, SerializationConstructorMarker serializationMarker) {
         if (7 != (7 & idx)) {
            PluginExceptionsKt.throwMissingFieldException(idx, 7, FairySoulDataset.IslandSoulGroup.Serializer.INSTANCE.getDescriptor());
         }

         super();
         this.island = island2;
         this.id = id2;
         this.reason = reason2;
      }


      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final FairySoulDataset.IslandSoulGroup.Serializer INSTANCE = new FairySoulDataset.IslandSoulGroup.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(Encoder encoder, FairySoulDataset.IslandSoulGroup islandSoulGroup) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            FairySoulDataset.IslandSoulGroup.writeSelf(islandSoulGroup, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final FairySoulDataset.IslandSoulGroup deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            int idx = 0;
            String str = null;
            int index = 0;
            String text = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            if (compositeDecoder.decodeSequentially()) {
               str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
               idx |= 1;
               index = compositeDecoder.decodeIntElement(serialDescriptor, 1);
               idx |= 2;
               text = compositeDecoder.decodeStringElement(serialDescriptor, 2);
               idx |= 4;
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
                     case 2:
                        text = compositeDecoder.decodeStringElement(serialDescriptor, 2);
                        idx |= 4;
                        break;
                     default:
                        throw new UnknownFieldException(index2);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new FairySoulDataset.IslandSoulGroup(idx, str, index, text, null);
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public final KSerializer[] childSerializers() {
            return new KSerializer[]{StringSerializer.INSTANCE, IntSerializer.INSTANCE, StringSerializer.INSTANCE};
         }


         @Override
         public void serialize(Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (FairySoulDataset.IslandSoulGroup)obj);
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
               "zip.nebula.client.feature.qol.FairySoulDataset$IslandSoulGroup", INSTANCE, 3
            );
            pluginGeneratedSerialDescriptor.addElement("island", false);
            pluginGeneratedSerialDescriptor.addElement("id", false);
            pluginGeneratedSerialDescriptor.addElement("reason", false);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }
      }
   }
}
