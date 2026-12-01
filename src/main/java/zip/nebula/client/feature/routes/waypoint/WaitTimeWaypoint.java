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
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.DurationSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import zip.nebula.client.util.io.BlockPosSerializer;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
@Serializable
@SerialName("WaitTime")
public final class WaitTimeWaypoint extends RouteWaypoint {
   public final BlockPos pos;
   public final long delay;
   public final String text;

   @JvmStatic
   public static final void writeSelfAlt(WaitTimeWaypoint waitTimeWaypoint, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      RouteWaypoint.writeSelf(waitTimeWaypoint, compositeEncoder, serialDescriptor);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 0, BlockPosSerializer.INSTANCE, waitTimeWaypoint.getPos());
      compositeEncoder.encodeSerializableElement(serialDescriptor, 1, DurationSerializer.INSTANCE, KotlinStdlib.durationBox(waitTimeWaypoint.delay));
   }

   @Override
   public BlockPos getPos() {
      return this.pos;
   }

   @Override
   public String getTypeName() {
      return this.text;
   }

   public static WaitTimeWaypoint copyWithDefaults(WaitTimeWaypoint waitTimeWaypoint, BlockPos pos2, long longVal, int idx, Object obj) {
      if ((idx & 1) != 0) {
         pos2 = waitTimeWaypoint.pos;
      }

      if ((idx & 2) != 0) {
         longVal = waitTimeWaypoint.delay;
      }

      return waitTimeWaypoint.copy(pos2, longVal);
   }

   public final WaitTimeWaypoint copy(BlockPos pos2, long longVal) {
      return new WaitTimeWaypoint(pos2, longVal, null);
   }

   public WaitTimeWaypoint(int idx, BlockPos pos2, Duration duration, SerializationConstructorMarker serializationMarker) {
      if (3 != (3 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 3, WaitTimeWaypoint.Serializer.INSTANCE.getDescriptor());
      }

      super(idx, serializationMarker);
      this.pos = pos2;
      this.delay = KotlinStdlib.durationUnbox(duration);
      this.text = "WaitTime";
   }

   public WaitTimeWaypoint(BlockPos pos2, long delay2) {
      super(null);
      this.pos = pos2;
      this.delay = delay2;
      this.text = "WaitTime";
   }

   public WaitTimeWaypoint(BlockPos pos2, long longVal, DefaultConstructorMarker defaultMarker) {
      this(pos2, longVal);
   }

   public WaitTimeWaypoint(int idx, BlockPos pos2, Duration duration, SerializationConstructorMarker serializationMarker, DefaultConstructorMarker defaultMarker) {
      this(idx, pos2, duration, serializationMarker);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof WaitTimeWaypoint)) {
         return false;
      } else {
         WaitTimeWaypoint waitTimeWaypoint = (WaitTimeWaypoint)other;
         return (Objects.equals(this.pos, waitTimeWaypoint.pos)) && (KotlinStdlib.durationEquals(this.delay, waitTimeWaypoint.delay));
      }
   }

   @Override
   public String toString() {
      return "WaitTimeWaypoint(pos=" + this.pos + ", delay=" + KotlinStdlib.durationToString(this.delay) + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.pos.hashCode();
      return idx * 31 + KotlinReflectBridge.Duration_hashCode_impl(this.delay);
   }

   public final boolean canHandleInstant(Instant instant) {
      return KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), instant), this.delay) > 0;
   }

   public final long getDelay() {
      return this.delay;
   }


   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final WaitTimeWaypoint.Serializer INSTANCE = new WaitTimeWaypoint.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, WaitTimeWaypoint waitTimeWaypoint) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         WaitTimeWaypoint.writeSelfAlt(waitTimeWaypoint, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final WaitTimeWaypoint deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean matched = true;
         int idx = 0;
         BlockPos pos2 = null;
         Duration duration = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            pos2 = (BlockPos)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, BlockPosSerializer.INSTANCE, pos2);
            idx |= 1;
            duration = (Duration)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, DurationSerializer.INSTANCE, duration);
            idx |= 2;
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
                     duration = (Duration)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, DurationSerializer.INSTANCE, duration);
                     idx |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new WaitTimeWaypoint(idx, pos2, duration, null, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{BlockPosSerializer.INSTANCE, DurationSerializer.INSTANCE};
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (WaitTimeWaypoint)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("WaitTime", INSTANCE, 2);
         pluginGeneratedSerialDescriptor.addElement("pos", false);
         pluginGeneratedSerialDescriptor.addElement("delay", false);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }
}
