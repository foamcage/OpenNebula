package zip.nebula.client.feature.qol.fairysoul;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.collections.MapsKt;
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
import kotlinx.serialization.json.JsonObject;
import kotlinx.serialization.json.JsonObjectSerializer;
@Serializable
public final class FairySoulNodeCatalog {
   public final String name;
   public final JsonObject args;

   public final String getName() {
      return this.name;
   }

   public final JsonObject getArgs() {
      return this.args;
   }

   @JvmStatic
   public static final void writeSelf(FairySoulNodeCatalog fairySoulNodeCatalog, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeStringElement(serialDescriptor, 0, fairySoulNodeCatalog.name);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (!Objects.equals(fairySoulNodeCatalog.args, new JsonObject(MapsKt.emptyMap())))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 1, JsonObjectSerializer.INSTANCE, fairySoulNodeCatalog.args);
      }
   }

   public FairySoulNodeCatalog(int idx, String name2, JsonObject jsonObj, SerializationConstructorMarker serializationMarker) {
      if (1 != (1 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 1, FairySoulNodeCatalog.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.name = name2;
      if ((idx & 2) == 0) {
         this.args = new JsonObject(MapsKt.emptyMap());
      } else {
         this.args = jsonObj;
      }
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final FairySoulNodeCatalog.Serializer INSTANCE = new FairySoulNodeCatalog.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, FairySoulNodeCatalog fairySoulNodeCatalog) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         FairySoulNodeCatalog.writeSelf(fairySoulNodeCatalog, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final FairySoulNodeCatalog deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         JsonObject jsonObj = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            jsonObj = (JsonObject)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, JsonObjectSerializer.INSTANCE, jsonObj);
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
                     jsonObj = (JsonObject)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, JsonObjectSerializer.INSTANCE, jsonObj);
                     idx |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new FairySoulNodeCatalog(idx, str, jsonObj, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{StringSerializer.INSTANCE, JsonObjectSerializer.INSTANCE};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (FairySoulNodeCatalog)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.qol.FairySoulNodeCatalog", INSTANCE, 2
         );
         pluginGeneratedSerialDescriptor.addElement("name", false);
         pluginGeneratedSerialDescriptor.addElement("args", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

}
