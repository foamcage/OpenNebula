package zip.nebula.client.feature.mining.vein.route;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Map;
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
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class KeysRecord {
   public final Map atStart;
   public final Map stored;
   public final Map fetched;
   public final Map used;
   public final List tries;
   @JvmField
   public static final Lazy[] childSerializers;

   public KeysRecord(Map atStart2, Map stored2, Map fetched2, Map used2, List tries2) {
      this.atStart = atStart2;
      this.stored = stored2;
      this.fetched = fetched2;
      this.used = used2;
      this.tries = tries2;
   }

   @Override
   public String toString() {
      List tries2 = this.tries;
      Map used2 = this.used;
      Map fetched2 = this.fetched;
      Map stored2 = this.stored;
      Map atStart2 = this.atStart;
      return "KeysRecord(atStart=" + atStart2 + ", stored=" + stored2 + ", fetched=" + fetched2 + ", used=" + used2 + ", tries=" + tries2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.atStart.hashCode();
      idx = idx * 31 + this.stored.hashCode();
      idx = idx * 31 + this.fetched.hashCode();
      idx = idx * 31 + this.used.hashCode();
      return idx * 31 + this.tries.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof KeysRecord)) {
         return false;
      } else {
         KeysRecord keysRecord = (KeysRecord)other;
         if (!Objects.equals(this.atStart, keysRecord.atStart)) {
            return false;
         } else if (!Objects.equals(this.stored, keysRecord.stored)) {
            return false;
         } else if (!Objects.equals(this.fetched, keysRecord.fetched)) {
            return false;
         } else {
            return (Objects.equals(this.used, keysRecord.used)) && (Objects.equals(this.tries, keysRecord.tries));
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(KeysRecord keysRecord, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = childSerializers;
      compositeEncoder.encodeSerializableElement(serialDescriptor, 0, (SerializationStrategy)lazys[0].getValue(), keysRecord.atStart);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), keysRecord.stored);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 2, (SerializationStrategy)lazys[2].getValue(), keysRecord.fetched);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 3, (SerializationStrategy)lazys[3].getValue(), keysRecord.used);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (!Objects.equals(keysRecord.tries, CollectionsKt.emptyList()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 4, (SerializationStrategy)lazys[4].getValue(), keysRecord.tries);
      }
   }

   public KeysRecord(int idx, Map atStart2, Map stored2, Map fetched2, Map used2, List list, SerializationConstructorMarker serializationMarker) {
      if (15 != (15 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 15, KeysRecord.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.atStart = atStart2;
      this.stored = stored2;
      this.fetched = fetched2;
      this.used = used2;
      if ((idx & 16) == 0) {
         this.tries = CollectionsKt.emptyList();
      } else {
         this.tries = list;
      }
   }

   public static final KSerializer createSerializer() {
      return new LinkedHashMapSerializer(StringSerializer.INSTANCE, IntSerializer.INSTANCE);
   }

   public static final KSerializer createSerializerSecondary() {
      return new LinkedHashMapSerializer(StringSerializer.INSTANCE, IntSerializer.INSTANCE);
   }

   public static final KSerializer createSerializerAlt() {
      return new LinkedHashMapSerializer(StringSerializer.INSTANCE, IntSerializer.INSTANCE);
   }

   public static final KSerializer createSerializerFallback() {
      return new LinkedHashMapSerializer(StringSerializer.INSTANCE, IntSerializer.INSTANCE);
   }

   public static final KSerializer createSerializerExtra() {
      return new ArrayListSerializer(StringSerializer.INSTANCE);
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   static {
      Lazy[] lazys = new Lazy[]{
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) KeysRecord::createSerializer)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) KeysRecord::createSerializerSecondary)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) KeysRecord::createSerializerAlt)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) KeysRecord::createSerializerFallback)),
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) KeysRecord::createSerializerExtra))
      };
      childSerializers = lazys;
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final KeysRecord.Serializer INSTANCE = new KeysRecord.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, KeysRecord keysRecord) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         KeysRecord.writeSelf(keysRecord, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final KeysRecord deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         Map map = null;
         Map map2 = null;
         Map map3 = null;
         Map map4 = null;
         List list = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = KeysRecord.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)childSerializers2[0].getValue(), map);
            idx |= 1;
            map2 = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), map2);
            idx |= 2;
            map3 = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), map3);
            idx |= 4;
            map4 = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)childSerializers2[3].getValue(), map4);
            idx |= 8;
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 4, (DeserializationStrategy)childSerializers2[4].getValue(), list);
            idx |= 16;
         } else {
            while (flag) {
               int index = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)childSerializers2[0].getValue(), map);
                     idx |= 1;
                     break;
                  case 1:
                     map2 = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), map2);
                     idx |= 2;
                     break;
                  case 2:
                     map3 = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, (DeserializationStrategy)childSerializers2[2].getValue(), map3);
                     idx |= 4;
                     break;
                  case 3:
                     map4 = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)childSerializers2[3].getValue(), map4);
                     idx |= 8;
                     break;
                  case 4:
                     list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 4, (DeserializationStrategy)childSerializers2[4].getValue(), list);
                     idx |= 16;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new KeysRecord(idx, map, map2, map3, map4, list, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = KeysRecord.getChildSerializers();
         return new KSerializer[]{
            (KSerializer)childSerializers2[0].getValue(),
            (KSerializer)childSerializers2[1].getValue(),
            (KSerializer)childSerializers2[2].getValue(),
            (KSerializer)childSerializers2[3].getValue(),
            (KSerializer)childSerializers2[4].getValue()
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (KeysRecord)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.mining.KeysRecord", INSTANCE, 5
         );
         pluginGeneratedSerialDescriptor.addElement("atStart", false);
         pluginGeneratedSerialDescriptor.addElement("stored", false);
         pluginGeneratedSerialDescriptor.addElement("fetched", false);
         pluginGeneratedSerialDescriptor.addElement("used", false);
         pluginGeneratedSerialDescriptor.addElement("tries", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

}
