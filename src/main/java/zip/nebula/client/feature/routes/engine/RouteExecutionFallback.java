package zip.nebula.client.feature.routes.engine;

import androidx.compose.runtime.internal.StabilityInferred;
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
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
@Serializable
public final class RouteExecutionFallback {
   public final RouteWaypoint action;
   public final boolean retryPrevious;
   public static final Lazy[] lazyValueArray;

   public final RouteWaypoint getAction() {
      return this.action;
   }

   public RouteExecutionFallback(int idx, RouteWaypoint routeWaypoint, boolean flag, SerializationConstructorMarker serializationMarker) {
      if ((0 & idx) != 0) {
         PluginExceptionsKt.throwMissingFieldException(idx, 0, RouteExecutionFallback.Serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((idx & 1) == 0) {
         this.action = null;
      } else {
         this.action = routeWaypoint;
      }

      if ((idx & 2) == 0) {
         this.retryPrevious = true;
      } else {
         this.retryPrevious = flag;
      }
   }

   public RouteExecutionFallback() {
      this(null, false, 3, null);
   }

   public RouteExecutionFallback(RouteWaypoint action2, boolean retryPrevious2) {
      super();
      this.action = action2;
      this.retryPrevious = retryPrevious2;
   }

   public RouteExecutionFallback(RouteWaypoint routeWaypoint, boolean flag, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         routeWaypoint = null;
      }

      if ((idx & 2) != 0) {
         flag = true;
      }

      this(routeWaypoint, flag);
   }

   static {
      Lazy[] lazys = new Lazy[]{LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) RouteExecutionFallback::resolveKSerializer)), null};
      lazyValueArray = lazys;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof RouteExecutionFallback)) {
         return false;
      } else {
         RouteExecutionFallback routeExecutionFallback = (RouteExecutionFallback)other;
         return (Objects.equals(this.action, routeExecutionFallback.action)) && (this.retryPrevious == routeExecutionFallback.retryPrevious);
      }
   }

   @Override
   public String toString() {
      return "RouteExecutionFallback(action=" + this.action + ", retryPrevious=" + this.retryPrevious + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.action == null ? 0 : this.action.hashCode();
      return idx * 31 + Boolean.hashCode(this.retryPrevious);
   }

   @JvmStatic
   public static final void writeSelf(RouteExecutionFallback routeExecutionFallback, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = lazyValueArray;
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (routeExecutionFallback.action != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 0, (SerializationStrategy)lazys[0].getValue(), routeExecutionFallback.action);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (!routeExecutionFallback.retryPrevious)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 1, routeExecutionFallback.retryPrevious);
      }
   }

   public static final Lazy[] getLazyValueArray() {
      return lazyValueArray;
   }

   public static final KSerializer resolveKSerializer() {
      return RouteWaypoint.COMPANION.createSerializer();
   }

   public final boolean isRetryPrevious() {
      return this.retryPrevious;
   }


   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final RouteExecutionFallback.Serializer INSTANCE = new RouteExecutionFallback.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, RouteExecutionFallback routeExecutionFallback) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         RouteExecutionFallback.writeSelf(routeExecutionFallback, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final RouteExecutionFallback deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         RouteWaypoint routeWaypoint = null;
         boolean matched = false;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] lazyValueArray2 = RouteExecutionFallback.getLazyValueArray();
         if (compositeDecoder.decodeSequentially()) {
            routeWaypoint = (RouteWaypoint)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 0, (DeserializationStrategy)lazyValueArray2[0].getValue(), routeWaypoint);
            idx |= 1;
            matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 1);
            idx |= 2;
         } else {
            while (flag) {
               int index = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     routeWaypoint = (RouteWaypoint)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 0, (DeserializationStrategy)lazyValueArray2[0].getValue(), routeWaypoint);
                     idx |= 1;
                     break;
                  case 1:
                     matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new RouteExecutionFallback(idx, routeWaypoint, matched, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] lazyValueArray2 = RouteExecutionFallback.getLazyValueArray();
         return new KSerializer[]{BuiltinSerializersKt.getNullable((KSerializer)lazyValueArray2[0].getValue()), BooleanSerializer.INSTANCE};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (RouteExecutionFallback)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.routes.RouteExecutionFallback", INSTANCE, 2
         );
         pluginGeneratedSerialDescriptor.addElement("action", true);
         pluginGeneratedSerialDescriptor.addElement("retryPrevious", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }
}
