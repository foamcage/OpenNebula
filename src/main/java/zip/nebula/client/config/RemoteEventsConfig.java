package zip.nebula.client.config;

import java.util.List;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.collections.CollectionsKt;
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
@Serializable
public final class RemoteEventsConfig {
   public static final RemoteEventsConfig.Companion COMPANION = new RemoteEventsConfig.Companion(null);
   public final int version;
   public final List bindings;
   public static final Lazy[] childSerializers;

   public final RemoteEventsConfig copy(int idx, List list) {
      return new RemoteEventsConfig(idx, list);
   }

   public static final KSerializer createSerializer() {
      return new ArrayListSerializer(EventBinding.Serializer.INSTANCE);
   }

   public static RemoteEventsConfig copyWithDefaults(RemoteEventsConfig remoteEventsConfig, int idx, List list, int index, Object obj) {
      if ((index & 1) != 0) {
         idx = remoteEventsConfig.version;
      }

      if ((index & 2) != 0) {
         list = remoteEventsConfig.bindings;
      }

      return remoteEventsConfig.copy(idx, list);
   }

   @JvmStatic
   public static final void writeSelf(RemoteEventsConfig remoteEventsConfig, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = childSerializers;
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (remoteEventsConfig.version != 1)) {
         compositeEncoder.encodeIntElement(serialDescriptor, 0, remoteEventsConfig.version);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (!Objects.equals(remoteEventsConfig.bindings, CollectionsKt.emptyList()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), remoteEventsConfig.bindings);
      }
   }

   public final List getBindings() {
      return this.bindings;
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   public RemoteEventsConfig() {
      this(0, null, 3, null);
   }

   public RemoteEventsConfig(int idx, int index, List list, SerializationConstructorMarker serializationMarker) {
      if ((0 & idx) != 0) {
         PluginExceptionsKt.throwMissingFieldException(idx, 0, RemoteEventsConfig.Serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((idx & 1) == 0) {
         this.version = 1;
      } else {
         this.version = index;
      }

      if ((idx & 2) == 0) {
         this.bindings = CollectionsKt.emptyList();
      } else {
         this.bindings = list;
      }
   }

   public RemoteEventsConfig(int idx, List list, int index, DefaultConstructorMarker defaultMarker) {
      if ((index & 1) != 0) {
         idx = 1;
      }

      if ((index & 2) != 0) {
         list = CollectionsKt.emptyList();
      }

      this(idx, list);
   }

   public RemoteEventsConfig(int version2, List bindings2) {
      super();
      this.version = version2;
      this.bindings = bindings2;
   }

   static {
      Lazy[] lazys = new Lazy[]{null, LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) RemoteEventsConfig::createSerializer))};
      childSerializers = lazys;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof RemoteEventsConfig)) {
         return false;
      } else {
         RemoteEventsConfig remoteEventsConfig = (RemoteEventsConfig)other;
         return !(this.version != remoteEventsConfig.version) && (Objects.equals(this.bindings, remoteEventsConfig.bindings));
      }
   }

   @Override
   public String toString() {
      return "RemoteEventsConfig(version=" + this.version + ", bindings=" + this.bindings + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.version);
      return idx * 31 + this.bindings.hashCode();
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final RemoteEventsConfig.Serializer INSTANCE = new RemoteEventsConfig.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final RemoteEventsConfig deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         int index = 0;
         List list = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = RemoteEventsConfig.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            index = compositeDecoder.decodeIntElement(serialDescriptor, 0);
            idx |= 1;
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), list);
            idx |= 2;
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
                  default:
                     throw new UnknownFieldException(index2);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new RemoteEventsConfig(idx, index, list, null);
      }

      public final void serializeTyped(Encoder encoder, RemoteEventsConfig remoteEventsConfig) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         RemoteEventsConfig.writeSelf(remoteEventsConfig, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.config.RemoteEventsConfig", INSTANCE, 2
         );
         pluginGeneratedSerialDescriptor.addElement("version", true);
         pluginGeneratedSerialDescriptor.addElement("bindings", true);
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
         this.serializeTyped(encoder, (RemoteEventsConfig)obj);
      }


      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = RemoteEventsConfig.getChildSerializers();
         return new KSerializer[]{IntSerializer.INSTANCE, (KSerializer)childSerializers2[1].getValue()};
      }
   }

   public static final class Companion {
      public final KSerializer createSerializer() {
         return RemoteEventsConfig.Serializer.INSTANCE;
      }

      public Companion() {
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
