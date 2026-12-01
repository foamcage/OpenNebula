package zip.nebula.client.feature.routes.waypoint;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.Instant;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SerialName;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.DurationSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import zip.nebula.client.util.io.BlockPosSerializer;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.pathfinding.walk.WalkTaskStatus;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.routes.engine.RouteExecutionFallback;
@Serializable
@SerialName("WaitForPosition")
public final class WaitForPositionWaypoint extends RouteWaypoint {
   public final BlockPos pos;
   public final double distance;
   public final long timeout;
   public final RouteExecutionFallback timeoutFallback;
   public final boolean failOnTimeout;
   public final String text;

   public static WaitForPositionWaypoint copyWithDefaults(
      WaitForPositionWaypoint waitForPositionWaypoint, BlockPos pos2, double doubleVal, long longVal, RouteExecutionFallback routeExecutionFallback, boolean flag2, int idx, Object obj
   ) {
      if ((idx & 1) != 0) {
         pos2 = waitForPositionWaypoint.pos;
      }

      if ((idx & 2) != 0) {
         doubleVal = waitForPositionWaypoint.distance;
      }

      if ((idx & 4) != 0) {
         longVal = waitForPositionWaypoint.timeout;
      }

      if ((idx & 8) != 0) {
         routeExecutionFallback = waitForPositionWaypoint.timeoutFallback;
      }

      if ((idx & 16) != 0) {
         flag2 = waitForPositionWaypoint.failOnTimeout;
      }

      return waitForPositionWaypoint.copy(pos2, doubleVal, longVal, routeExecutionFallback, flag2);
   }

   @JvmStatic
   public static final void writeSelfAlt(WaitForPositionWaypoint waitForPositionWaypoint, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      RouteWaypoint.writeSelf(waitForPositionWaypoint, compositeEncoder, serialDescriptor);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 0, BlockPosSerializer.INSTANCE, waitForPositionWaypoint.getPos());
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (Double.compare(waitForPositionWaypoint.distance, 1.0) != 0)) {
         compositeEncoder.encodeDoubleElement(serialDescriptor, 1, waitForPositionWaypoint.distance);
      }

      compositeEncoder.encodeSerializableElement(serialDescriptor, 2, DurationSerializer.INSTANCE, KotlinStdlib.durationBox(waitForPositionWaypoint.timeout));
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (waitForPositionWaypoint.timeoutFallback != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 3, RouteExecutionFallback.Serializer.INSTANCE, waitForPositionWaypoint.timeoutFallback);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (waitForPositionWaypoint.failOnTimeout)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 4, waitForPositionWaypoint.failOnTimeout);
      }
   }

   @Override
   public BlockPos getPos() {
      return this.pos;
   }

   public final boolean isFailOnTimeout() {
      return this.failOnTimeout;
   }

   @Override
   public String getTypeName() {
      return this.text;
   }

   public WaitForPositionWaypoint(
      int idx, BlockPos pos2, double doubleVal, Duration duration, RouteExecutionFallback routeExecutionFallback, boolean flag2, SerializationConstructorMarker serializationMarker
   ) {
      if (5 != (5 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 5, WaitForPositionWaypoint.Serializer.INSTANCE.getDescriptor());
      }

      super(idx, serializationMarker);
      this.pos = pos2;
      if ((idx & 2) == 0) {
         this.distance = 1.0;
      } else {
         this.distance = doubleVal;
      }

      this.timeout = KotlinStdlib.durationUnbox(duration);
      if ((idx & 8) == 0) {
         this.timeoutFallback = null;
      } else {
         this.timeoutFallback = routeExecutionFallback;
      }

      if ((idx & 16) == 0) {
         this.failOnTimeout = false;
      } else {
         this.failOnTimeout = flag2;
      }

      this.text = "WaitForPosition";
   }

   public WaitForPositionWaypoint(BlockPos pos2, double distance2, long timeout2, RouteExecutionFallback timeoutFallback2, boolean failOnTimeout2) {
      super(null);
      this.pos = pos2;
      this.distance = distance2;
      this.timeout = timeout2;
      this.timeoutFallback = timeoutFallback2;
      this.failOnTimeout = failOnTimeout2;
      this.text = "WaitForPosition";
   }

   public WaitForPositionWaypoint(
      BlockPos pos2, double doubleVal, long longVal, RouteExecutionFallback routeExecutionFallback, boolean flag2, int idx, DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 2) != 0) {
         doubleVal = 1.0;
      }

      if ((idx & 8) != 0) {
         routeExecutionFallback = null;
      }

      if ((idx & 16) != 0) {
         flag2 = false;
      }

      this(pos2, doubleVal, longVal, routeExecutionFallback, flag2, null);
   }

   public WaitForPositionWaypoint(
      int idx,
      BlockPos pos2,
      double doubleVal,
      Duration duration,
      RouteExecutionFallback routeExecutionFallback,
      boolean flag2,
      SerializationConstructorMarker serializationMarker,
      DefaultConstructorMarker defaultMarker
   ) {
      this(idx, pos2, doubleVal, duration, routeExecutionFallback, flag2, serializationMarker);
   }

   public WaitForPositionWaypoint(BlockPos pos2, double doubleVal, long longVal, RouteExecutionFallback routeExecutionFallback, boolean flag2, DefaultConstructorMarker defaultMarker) {
      this(pos2, doubleVal, longVal, routeExecutionFallback, flag2);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof WaitForPositionWaypoint)) {
         return false;
      } else {
         WaitForPositionWaypoint waitForPositionWaypoint = (WaitForPositionWaypoint)other;
         if (!Objects.equals(this.pos, waitForPositionWaypoint.pos)) {
            return false;
         } else if (Double.compare(this.distance, waitForPositionWaypoint.distance) != 0) {
            return false;
         } else if (!KotlinStdlib.durationEquals(this.timeout, waitForPositionWaypoint.timeout)) {
            return false;
         } else {
            return (Objects.equals(this.timeoutFallback, waitForPositionWaypoint.timeoutFallback)) && (this.failOnTimeout == waitForPositionWaypoint.failOnTimeout);
         }
      }
   }

   @Override
   public String toString() {
      BlockPos pos2 = this.pos;
      double distance2 = this.distance;
      String str = KotlinStdlib.durationToString(this.timeout);
      boolean failOnTimeout2 = this.failOnTimeout;
      RouteExecutionFallback timeoutFallback2 = this.timeoutFallback;
      String text2 = str;
      double value = distance2;
      BlockPos pos3 = pos2;
      return "WaitForPositionWaypoint(pos=" + pos3 + ", distance=" + value + ", timeout=" + text2 + ", timeoutFallback=" + timeoutFallback2 + ", failOnTimeout=" + failOnTimeout2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.pos.hashCode();
      idx = idx * 31 + Double.hashCode(this.distance);
      idx = idx * 31 + KotlinReflectBridge.Duration_hashCode_impl(this.timeout);
      idx = idx * 31 + (this.timeoutFallback == null ? 0 : this.timeoutFallback.hashCode());
      return idx * 31 + Boolean.hashCode(this.failOnTimeout);
   }

   public final WaitForPositionWaypoint copy(BlockPos pos2, double doubleVal, long longVal, RouteExecutionFallback routeExecutionFallback, boolean flag2) {
      return new WaitForPositionWaypoint(pos2, doubleVal, longVal, routeExecutionFallback, flag2, null);
   }

   public final double getDistance() {
      return this.distance;
   }

   public final RouteExecutionFallback getTimeoutFallback() {
      return this.timeoutFallback;
   }

   public final WalkTaskStatus resolveRunning(Instant instant, BlockPos pos2) {
      long val = KotlinStdlib.instantMinus(System.INSTANCE.now(), instant);
      if (WorldUtils.blockDistance(this.getPos(), pos2) <= this.distance) {
         return WalkTaskStatus.Reached;
      } else {
         return KotlinStdlib.durationCompare(val, this.timeout) > 0 ? WalkTaskStatus.TimedOut : WalkTaskStatus.Running;
      }
   }

   public final long getTimeout() {
      return this.timeout;
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final WaitForPositionWaypoint.Serializer INSTANCE = new WaitForPositionWaypoint.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, WaitForPositionWaypoint waitForPositionWaypoint) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         WaitForPositionWaypoint.writeSelfAlt(waitForPositionWaypoint, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final WaitForPositionWaypoint deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean matched = true;
         int idx = 0;
         BlockPos pos2 = null;
         double value = 0.0;
         Duration duration = null;
         RouteExecutionFallback routeExecutionFallback = null;
         boolean matched2 = false;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            pos2 = (BlockPos)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, BlockPosSerializer.INSTANCE, pos2);
            idx |= 1;
            value = compositeDecoder.decodeDoubleElement(serialDescriptor, 1);
            idx |= 2;
            duration = (Duration)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, DurationSerializer.INSTANCE, duration);
            idx |= 4;
            routeExecutionFallback = (RouteExecutionFallback)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 3, RouteExecutionFallback.Serializer.INSTANCE, routeExecutionFallback);
            idx |= 8;
            matched2 = compositeDecoder.decodeBooleanElement(serialDescriptor, 4);
            idx |= 16;
         } else {
            while (matched) {
               int index = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index) {
                  case -1:
                     matched = false;
                     break;
                  case 0:
                     pos2 = (BlockPos)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, BlockPosSerializer.INSTANCE, pos2);
                     idx |= 1;
                     break;
                  case 1:
                     value = compositeDecoder.decodeDoubleElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  case 2:
                     duration = (Duration)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, DurationSerializer.INSTANCE, duration);
                     idx |= 4;
                     break;
                  case 3:
                     routeExecutionFallback = (RouteExecutionFallback)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 3, RouteExecutionFallback.Serializer.INSTANCE, routeExecutionFallback);
                     idx |= 8;
                     break;
                  case 4:
                     matched2 = compositeDecoder.decodeBooleanElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new WaitForPositionWaypoint(idx, pos2, value, duration, routeExecutionFallback, matched2, null, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{
            BlockPosSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DurationSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(RouteExecutionFallback.Serializer.INSTANCE),
            BooleanSerializer.INSTANCE
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (WaitForPositionWaypoint)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("WaitForPosition", INSTANCE, 5);
         pluginGeneratedSerialDescriptor.addElement("pos", false);
         pluginGeneratedSerialDescriptor.addElement("distance", true);
         pluginGeneratedSerialDescriptor.addElement("timeout", false);
         pluginGeneratedSerialDescriptor.addElement("timeoutFallback", true);
         pluginGeneratedSerialDescriptor.addElement("failOnTimeout", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }


   public WaitForPositionWaypoint(BlockPos pos2, double doubleVal, long longVal) {
      this(pos2, doubleVal, longVal, (RouteExecutionFallback) null, false, 24, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public WaitForPositionWaypoint(BlockPos pos2, double doubleVal, long longVal, RouteExecutionFallback routeExecutionFallback) {
      this(pos2, doubleVal, longVal, routeExecutionFallback, false, 16, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
