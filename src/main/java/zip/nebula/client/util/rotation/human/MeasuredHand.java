package zip.nebula.client.util.rotation.human;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.RangesKt;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;

@Serializable
public final class MeasuredHand {
   public static final MeasuredHand.Companion COMPANION = new MeasuredHand.Companion(null);
   public final double speed;
   public final double overshoot;
   public final double corrections;
   public final double curve;
   public final double steadiness;
   public final boolean leftHanded;
   public static final ClosedFloatingPointRange DOUBLE_RANGE = RangesKt.rangeTo(18.0, 78.0);
   public static final ClosedFloatingPointRange ACTIVE_DOUBLE_RANGE = RangesKt.rangeTo(5.0, 30.0);
   public static final ClosedFloatingPointRange CURRENT_DOUBLE_RANGE = RangesKt.rangeTo(5.0, 37.5);
   public static final ClosedFloatingPointRange PRIMARY_DOUBLE_RANGE = RangesKt.rangeTo(10.0, 60.0);
   public static final ClosedFloatingPointRange SECONDARY_DOUBLE_RANGE = RangesKt.rangeTo(62.5, 95.0);

   public final double getSpeed() {
      return this.speed;
   }

   public final double getOvershoot() {
      return this.overshoot;
   }

   public final boolean isLeftHanded() {
      return this.leftHanded;
   }

   public final double getCorrections() {
      return this.corrections;
   }

   public final MeasuredHand getMeasuredHand() {
      double value = ((Number)RangesKt.coerceIn(this.speed, DOUBLE_RANGE)).doubleValue();
      return copyWithDefaults(
         this,
         value,
         RangesKt.coerceAtLeast(((Number)RangesKt.coerceIn(this.overshoot, ACTIVE_DOUBLE_RANGE)).doubleValue(), HandTraits.COMPANION.resolveCompanionCached(value)),
         ((Number)RangesKt.coerceIn(this.corrections, CURRENT_DOUBLE_RANGE)).doubleValue(),
         ((Number)RangesKt.coerceIn(this.curve, PRIMARY_DOUBLE_RANGE)).doubleValue(),
         RangesKt.coerceAtMost(((Number)RangesKt.coerceIn(this.steadiness, SECONDARY_DOUBLE_RANGE)).doubleValue(), HandTraits.COMPANION.resolveCompanion(value)),
         false,
         32,
         null
      );
   }

   public MeasuredHand(int idx, double speed2, double overshoot2, double corrections2, double curve2, double steadiness2, boolean leftHanded2, SerializationConstructorMarker serializationMarker) {
      if (63 != (63 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 63, MeasuredHand.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.speed = speed2;
      this.overshoot = overshoot2;
      this.corrections = corrections2;
      this.curve = curve2;
      this.steadiness = steadiness2;
      this.leftHanded = leftHanded2;
   }

   public MeasuredHand(double speed2, double overshoot2, double corrections2, double curve2, double steadiness2, boolean leftHanded2) {
      super();
      this.speed = speed2;
      this.overshoot = overshoot2;
      this.corrections = corrections2;
      this.curve = curve2;
      this.steadiness = steadiness2;
      this.leftHanded = leftHanded2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof MeasuredHand)) {
         return false;
      } else {
         MeasuredHand measuredHand = (MeasuredHand)other;
         if (Double.compare(this.speed, measuredHand.speed) != 0) {
            return false;
         } else if (Double.compare(this.overshoot, measuredHand.overshoot) != 0) {
            return false;
         } else if (Double.compare(this.corrections, measuredHand.corrections) != 0) {
            return false;
         } else if (Double.compare(this.curve, measuredHand.curve) != 0) {
            return false;
         } else {
            return !(Double.compare(this.steadiness, measuredHand.steadiness) != 0) && (this.leftHanded == measuredHand.leftHanded);
         }
      }
   }

   @Override
   public String toString() {
      boolean leftHanded2 = this.leftHanded;
      double steadiness2 = this.steadiness;
      double curve2 = this.curve;
      double corrections2 = this.corrections;
      double overshoot2 = this.overshoot;
      double speed2 = this.speed;
      return "MeasuredHand(speed="
         + speed2
         + ", overshoot="
         + overshoot2
         + ", corrections="
         + corrections2
         + ", curve="
         + curve2
         + ", steadiness="
         + steadiness2
         + ", leftHanded="
         + leftHanded2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Double.hashCode(this.speed);
      idx = idx * 31 + Double.hashCode(this.overshoot);
      idx = idx * 31 + Double.hashCode(this.corrections);
      idx = idx * 31 + Double.hashCode(this.curve);
      idx = idx * 31 + Double.hashCode(this.steadiness);
      return idx * 31 + Boolean.hashCode(this.leftHanded);
   }

   public static MeasuredHand copyWithDefaults(
      MeasuredHand measuredHand, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, double doubleVal5, boolean flag, int idx, Object obj
   ) {
      if ((idx & 1) != 0) {
         doubleVal = measuredHand.speed;
      }

      if ((idx & 2) != 0) {
         doubleVal2 = measuredHand.overshoot;
      }

      if ((idx & 4) != 0) {
         doubleVal3 = measuredHand.corrections;
      }

      if ((idx & 8) != 0) {
         doubleVal4 = measuredHand.curve;
      }

      if ((idx & 16) != 0) {
         doubleVal5 = measuredHand.steadiness;
      }

      if ((idx & 32) != 0) {
         flag = measuredHand.leftHanded;
      }

      return measuredHand.copy(doubleVal, doubleVal2, doubleVal3, doubleVal4, doubleVal5, flag);
   }

   public final MeasuredHand resolveMeasuredHand(MeasuredHand measuredHand, double doubleVal) {
      return new MeasuredHand(
         resolveMeasuredHand(doubleVal, measuredHand.speed, this.speed),
         resolveMeasuredHand(doubleVal, measuredHand.overshoot, this.overshoot),
         resolveMeasuredHand(doubleVal, measuredHand.corrections, this.corrections),
         resolveMeasuredHand(doubleVal, measuredHand.curve, this.curve),
         resolveMeasuredHand(doubleVal, measuredHand.steadiness, this.steadiness),
         doubleVal >= 0.5 ? this.leftHanded : measuredHand.leftHanded
      );
   }

   public final MeasuredHand copy(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, double doubleVal5, boolean flag) {
      return new MeasuredHand(doubleVal, doubleVal2, doubleVal3, doubleVal4, doubleVal5, flag);
   }

   @JvmStatic
   public static final void writeSelf(MeasuredHand measuredHand, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeDoubleElement(serialDescriptor, 0, measuredHand.speed);
      compositeEncoder.encodeDoubleElement(serialDescriptor, 1, measuredHand.overshoot);
      compositeEncoder.encodeDoubleElement(serialDescriptor, 2, measuredHand.corrections);
      compositeEncoder.encodeDoubleElement(serialDescriptor, 3, measuredHand.curve);
      compositeEncoder.encodeDoubleElement(serialDescriptor, 4, measuredHand.steadiness);
      compositeEncoder.encodeBooleanElement(serialDescriptor, 5, measuredHand.leftHanded);
   }

   public final double getSteadiness() {
      return this.steadiness;
   }

   public final double getCurve() {
      return this.curve;
   }

   public static final ClosedFloatingPointRange getCURRENT_DOUBLE_RANGE() {
      return CURRENT_DOUBLE_RANGE;
   }

   public static final ClosedFloatingPointRange getACTIVE_DOUBLE_RANGE() {
      return ACTIVE_DOUBLE_RANGE;
   }

   private static final double resolveMeasuredHand(double doubleVal, double doubleVal2, double doubleVal3) {
      return doubleVal2 + (doubleVal3 - doubleVal2) * doubleVal;
   }

   public static final ClosedFloatingPointRange getSECONDARY_DOUBLE_RANGE() {
      return SECONDARY_DOUBLE_RANGE;
   }

   public static final class Companion {
      public Companion() {
      }

      public final ClosedFloatingPointRange getDoubleRange() {
         return MeasuredHand.getACTIVE_DOUBLE_RANGE();
      }

      public final ClosedFloatingPointRange getDoubleRangeNow() {
         return MeasuredHand.getCURRENT_DOUBLE_RANGE();
      }

      public final ClosedFloatingPointRange getDoubleRangeSafe() {
         return MeasuredHand.getSECONDARY_DOUBLE_RANGE();
      }

      public final MeasuredHand resolveMeasuredHand(HandTraits handTraits) {
         return new MeasuredHand(
            handTraits.getSpeed(), handTraits.getOvershoot(), 100.0 - handTraits.getPrecision(), handTraits.getCurve(), handTraits.getSteadiness(), handTraits.isLeftHanded()
         );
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
      public static final MeasuredHand.Serializer INSTANCE = new MeasuredHand.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, MeasuredHand measuredHand) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         MeasuredHand.writeSelf(measuredHand, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final MeasuredHand deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         double value = 0.0;
         double value2 = 0.0;
         double value3 = 0.0;
         double value4 = 0.0;
         double value5 = 0.0;
         boolean matched = false;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            value = compositeDecoder.decodeDoubleElement(serialDescriptor, 0);
            idx |= 1;
            value2 = compositeDecoder.decodeDoubleElement(serialDescriptor, 1);
            idx |= 2;
            value3 = compositeDecoder.decodeDoubleElement(serialDescriptor, 2);
            idx |= 4;
            value4 = compositeDecoder.decodeDoubleElement(serialDescriptor, 3);
            idx |= 8;
            value5 = compositeDecoder.decodeDoubleElement(serialDescriptor, 4);
            idx |= 16;
            matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 5);
            idx |= 32;
         } else {
            while (flag) {
               int index = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     value = compositeDecoder.decodeDoubleElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     value2 = compositeDecoder.decodeDoubleElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  case 2:
                     value3 = compositeDecoder.decodeDoubleElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  case 3:
                     value4 = compositeDecoder.decodeDoubleElement(serialDescriptor, 3);
                     idx |= 8;
                     break;
                  case 4:
                     value5 = compositeDecoder.decodeDoubleElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  case 5:
                     matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 5);
                     idx |= 32;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new MeasuredHand(idx, value, value2, value3, value4, value5, matched, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            BooleanSerializer.INSTANCE
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (MeasuredHand)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.util.rotation.MeasuredHand", INSTANCE, 6
         );
         pluginGeneratedSerialDescriptor.addElement("speed", false);
         pluginGeneratedSerialDescriptor.addElement("overshoot", false);
         pluginGeneratedSerialDescriptor.addElement("corrections", false);
         pluginGeneratedSerialDescriptor.addElement("curve", false);
         pluginGeneratedSerialDescriptor.addElement("steadiness", false);
         pluginGeneratedSerialDescriptor.addElement("leftHanded", false);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }
}
