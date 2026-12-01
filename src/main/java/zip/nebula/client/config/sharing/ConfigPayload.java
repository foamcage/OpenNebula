package zip.nebula.client.config.sharing;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Map;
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
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.ByteArraySerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class ConfigPayload {
   public static final ConfigPayload.Companion COMPANION = new ConfigPayload.Companion(null);
   public final Map m;
   @JvmField
   public static final Lazy[] childSerializers;

   public ConfigPayload(Map m2) {
      this.m = m2;
   }

   public final Map getM() {
      return this.m;
   }

   @Override
   public String toString() {
      return "ConfigPayload(m=" + this.m + ")";
   }

   @Override
   public int hashCode() {
      return this.m.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ConfigPayload)) {
         return false;
      } else {
         ConfigPayload configPayload = (ConfigPayload)other;
         return Objects.equals(this.m, configPayload.m);
      }
   }

   @JvmStatic
   public static final void writeSelf(ConfigPayload configPayload, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = childSerializers;
      compositeEncoder.encodeSerializableElement(serialDescriptor, 0, (SerializationStrategy)lazys[0].getValue(), configPayload.m);
   }

   public ConfigPayload(int idx, Map m2, SerializationConstructorMarker serializationMarker) {
      if (1 != (1 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 1, ConfigPayload.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.m = m2;
   }

   public static final KSerializer createSerializer() {
      return new LinkedHashMapSerializer(
         StringSerializer.INSTANCE,
         new LinkedHashMapSerializer(StringSerializer.INSTANCE, new LinkedHashMapSerializer(StringSerializer.INSTANCE, ByteArraySerializer.INSTANCE))
      );
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   static {
      Lazy[] lazys = new Lazy[]{LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) ConfigPayload::createSerializer))};
      childSerializers = lazys;
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final ConfigPayload.Serializer INSTANCE = new ConfigPayload.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, ConfigPayload configPayload) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         ConfigPayload.writeSelf(configPayload, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final ConfigPayload deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         byte sizeDp = 0;
         Map map = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = ConfigPayload.getChildSerializers();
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
         return new ConfigPayload(sizeDp, map, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = ConfigPayload.getChildSerializers();
         return new KSerializer[]{(KSerializer)childSerializers2[0].getValue()};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (ConfigPayload)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.config.sharing.ConfigPayload", INSTANCE, 1
         );
         pluginGeneratedSerialDescriptor.addElement("m", false);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

   public static final class Companion {
      public Companion() {
      }

      public final KSerializer createSerializer() {
         return ConfigPayload.Serializer.INSTANCE;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
