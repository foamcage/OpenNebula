package zip.nebula.client.feature.routes.engine;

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
import kotlinx.serialization.SerialName;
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
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
@Serializable
@SerialName("SimpleRoute")
public final class SimpleRoute extends RouteBase {
   public final String name;
   public final List waypoints;
   public static final Lazy[] childSerializers;

   @Override
   public String getDisplayName() {
      return this.name;
   }

   @Override
   public List getWaypoints() {
      return this.waypoints;
   }

   public static final KSerializer createSerializerAlt() {
      return new ArrayListSerializer(RouteWaypoint.COMPANION.createSerializer());
   }

   public static SimpleRoute copyWithDefaults(SimpleRoute simpleRoute, String str, List list, int idx, Object obj) {
      if ((idx & 1) != 0) {
         str = simpleRoute.name;
      }

      if ((idx & 2) != 0) {
         list = simpleRoute.waypoints;
      }

      return simpleRoute.copy(str, list);
   }

   public SimpleRoute(int idx, String name2, List waypoints2, SerializationConstructorMarker serializationMarker) {
      if (3 != (3 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 3, SimpleRoute.Serializer.INSTANCE.getDescriptor());
      }

      super(idx, serializationMarker);
      this.name = name2;
      this.waypoints = waypoints2;
   }

   public SimpleRoute(String name2, List waypoints2) {
      super(null);
      this.name = name2;
      this.waypoints = waypoints2;
   }

   static {
      Lazy[] lazys = new Lazy[]{null, LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) SimpleRoute::createSerializerAlt))};
      childSerializers = lazys;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SimpleRoute)) {
         return false;
      } else {
         SimpleRoute simpleRoute = (SimpleRoute)other;
         return (Objects.equals(this.name, simpleRoute.name)) && (Objects.equals(this.waypoints, simpleRoute.waypoints));
      }
   }

   @Override
   public String toString() {
      return "SimpleRoute(name=" + this.name + ", waypoints=" + this.waypoints + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.name.hashCode();
      return idx * 31 + this.waypoints.hashCode();
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   @JvmStatic
   public static final void writeSelfAlt(SimpleRoute simpleRoute, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      RouteBase.writeSelf(simpleRoute, compositeEncoder, serialDescriptor);
      Lazy[] lazys = childSerializers;
      compositeEncoder.encodeStringElement(serialDescriptor, 0, simpleRoute.getDisplayName());
      compositeEncoder.encodeSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), simpleRoute.getWaypoints());
   }

   public final SimpleRoute copy(String str, List list) {
      return new SimpleRoute(str, list);
   }


   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final SimpleRoute.Serializer INSTANCE = new SimpleRoute.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, SimpleRoute simpleRoute) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         SimpleRoute.writeSelfAlt(simpleRoute, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final SimpleRoute deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         List list = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = SimpleRoute.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), list);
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
                     list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), list);
                     idx |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new SimpleRoute(idx, str, list, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = SimpleRoute.getChildSerializers();
         return new KSerializer[]{StringSerializer.INSTANCE, (KSerializer)childSerializers2[1].getValue()};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (SimpleRoute)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("SimpleRoute", INSTANCE, 2);
         pluginGeneratedSerialDescriptor.addElement("name", false);
         pluginGeneratedSerialDescriptor.addElement("waypoints", false);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }
}
