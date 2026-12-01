package zip.nebula.client.ui.hud.layout;

import kotlin.Deprecated;
import kotlin.DeprecationLevel;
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
import kotlinx.serialization.internal.FloatSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;

@Serializable
public final class HudLayout {
   public final float x;
   public final float y;
   public final float anchorX;
   public final float anchorY;
   public final float scale;
   public final float extraWidth;
   public final float extraHeight;
   public static final int COMPOSE_STABILITY = 0;

   public final float getAnchorY() {
      return this.anchorY;
   }

   public final float getExtraWidth() {
      return this.extraWidth;
   }

   public final HudLayout copy(float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, float floatVal6, float floatVal7) {
      return new HudLayout(floatVal, floatVal2, floatVal3, floatVal4, floatVal5, floatVal6, floatVal7);
   }

   @JvmStatic
   public static final void writeSelf(HudLayout hudLayout, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeFloatElement(serialDescriptor, 0, hudLayout.x);
      compositeEncoder.encodeFloatElement(serialDescriptor, 1, hudLayout.y);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (Float.compare(hudLayout.anchorX, 0.0F) != 0)) {
         compositeEncoder.encodeFloatElement(serialDescriptor, 2, hudLayout.anchorX);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (Float.compare(hudLayout.anchorY, 0.0F) != 0)) {
         compositeEncoder.encodeFloatElement(serialDescriptor, 3, hudLayout.anchorY);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (Float.compare(hudLayout.scale, 1.0F) != 0)) {
         compositeEncoder.encodeFloatElement(serialDescriptor, 4, hudLayout.scale);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 5)) || (Float.compare(hudLayout.extraWidth, 0.0F) != 0)) {
         compositeEncoder.encodeFloatElement(serialDescriptor, 5, hudLayout.extraWidth);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 6)) || (Float.compare(hudLayout.extraHeight, 0.0F) != 0)) {
         compositeEncoder.encodeFloatElement(serialDescriptor, 6, hudLayout.extraHeight);
      }
   }

   public final float getY() {
      return this.y;
   }

   public final float getAnchorX() {
      return this.anchorX;
   }

   public static HudLayout copyWithDefaults(
      HudLayout hudLayout, float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, float floatVal6, float floatVal7, int idx, Object obj
   ) {
      if ((idx & 1) != 0) {
         floatVal = hudLayout.x;
      }

      if ((idx & 2) != 0) {
         floatVal2 = hudLayout.y;
      }

      if ((idx & 4) != 0) {
         floatVal3 = hudLayout.anchorX;
      }

      if ((idx & 8) != 0) {
         floatVal4 = hudLayout.anchorY;
      }

      if ((idx & 16) != 0) {
         floatVal5 = hudLayout.scale;
      }

      if ((idx & 32) != 0) {
         floatVal6 = hudLayout.extraWidth;
      }

      if ((idx & 64) != 0) {
         floatVal7 = hudLayout.extraHeight;
      }

      return hudLayout.copy(floatVal, floatVal2, floatVal3, floatVal4, floatVal5, floatVal6, floatVal7);
   }

   public final float getX() {
      return this.x;
   }

   public final float getExtraHeight() {
      return this.extraHeight;
   }

   public final float getScale() {
      return this.scale;
   }

   public HudLayout(int idx, float x2, float y2, float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, SerializationConstructorMarker serializationMarker) {
      if (3 != (3 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 3, HudLayout.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.x = x2;
      this.y = y2;
      if ((idx & 4) == 0) {
         this.anchorX = 0.0F;
      } else {
         this.anchorX = floatVal;
      }

      if ((idx & 8) == 0) {
         this.anchorY = 0.0F;
      } else {
         this.anchorY = floatVal2;
      }

      if ((idx & 16) == 0) {
         this.scale = 1.0F;
      } else {
         this.scale = floatVal3;
      }

      if ((idx & 32) == 0) {
         this.extraWidth = 0.0F;
      } else {
         this.extraWidth = floatVal4;
      }

      if ((idx & 64) == 0) {
         this.extraHeight = 0.0F;
      } else {
         this.extraHeight = floatVal5;
      }
   }

   public HudLayout(float x2, float y2, float anchorX2, float anchorY2, float scale2, float extraWidth2, float extraHeight2) {
      super();
      this.x = x2;
      this.y = y2;
      this.anchorX = anchorX2;
      this.anchorY = anchorY2;
      this.scale = scale2;
      this.extraWidth = extraWidth2;
      this.extraHeight = extraHeight2;
   }

   public HudLayout(float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, float floatVal6, float floatVal7, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 4) != 0) {
         floatVal3 = 0.0F;
      }

      if ((idx & 8) != 0) {
         floatVal4 = 0.0F;
      }

      if ((idx & 16) != 0) {
         floatVal5 = 1.0F;
      }

      if ((idx & 32) != 0) {
         floatVal6 = 0.0F;
      }

      if ((idx & 64) != 0) {
         floatVal7 = 0.0F;
      }

      this(floatVal, floatVal2, floatVal3, floatVal4, floatVal5, floatVal6, floatVal7);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof HudLayout)) {
         return false;
      } else {
         HudLayout hudLayout = (HudLayout)other;
         if (Float.compare(this.x, hudLayout.x) != 0) {
            return false;
         } else if (Float.compare(this.y, hudLayout.y) != 0) {
            return false;
         } else if (Float.compare(this.anchorX, hudLayout.anchorX) != 0) {
            return false;
         } else if (Float.compare(this.anchorY, hudLayout.anchorY) != 0) {
            return false;
         } else if (Float.compare(this.scale, hudLayout.scale) != 0) {
            return false;
         } else {
            return !(Float.compare(this.extraWidth, hudLayout.extraWidth) != 0) && (Float.compare(this.extraHeight, hudLayout.extraHeight) == 0);
         }
      }
   }

   @Override
   public String toString() {
      float extraHeight2 = this.extraHeight;
      float extraWidth2 = this.extraWidth;
      float scale2 = this.scale;
      float anchorY2 = this.anchorY;
      float anchorX2 = this.anchorX;
      float y2 = this.y;
      float x2 = this.x;
      return "HudLayout(x="
         + x2
         + ", y="
         + y2
         + ", anchorX="
         + anchorX2
         + ", anchorY="
         + anchorY2
         + ", scale="
         + scale2
         + ", extraWidth="
         + extraWidth2
         + ", extraHeight="
         + extraHeight2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Float.hashCode(this.x);
      idx = idx * 31 + Float.hashCode(this.y);
      idx = idx * 31 + Float.hashCode(this.anchorX);
      idx = idx * 31 + Float.hashCode(this.anchorY);
      idx = idx * 31 + Float.hashCode(this.scale);
      idx = idx * 31 + Float.hashCode(this.extraWidth);
      return idx * 31 + Float.hashCode(this.extraHeight);
   }


   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final HudLayout.Serializer INSTANCE = new HudLayout.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final HudLayout deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         float amount = 0.0F;
         float amount2 = 0.0F;
         float amount3 = 0.0F;
         float amount4 = 0.0F;
         float amount5 = 0.0F;
         float amount6 = 0.0F;
         float amount7 = 0.0F;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            amount = compositeDecoder.decodeFloatElement(serialDescriptor, 0);
            idx |= 1;
            amount2 = compositeDecoder.decodeFloatElement(serialDescriptor, 1);
            idx |= 2;
            amount3 = compositeDecoder.decodeFloatElement(serialDescriptor, 2);
            idx |= 4;
            amount4 = compositeDecoder.decodeFloatElement(serialDescriptor, 3);
            idx |= 8;
            amount5 = compositeDecoder.decodeFloatElement(serialDescriptor, 4);
            idx |= 16;
            amount6 = compositeDecoder.decodeFloatElement(serialDescriptor, 5);
            idx |= 32;
            amount7 = compositeDecoder.decodeFloatElement(serialDescriptor, 6);
            idx |= 64;
         } else {
            while (flag) {
               int index = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     amount = compositeDecoder.decodeFloatElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     amount2 = compositeDecoder.decodeFloatElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  case 2:
                     amount3 = compositeDecoder.decodeFloatElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  case 3:
                     amount4 = compositeDecoder.decodeFloatElement(serialDescriptor, 3);
                     idx |= 8;
                     break;
                  case 4:
                     amount5 = compositeDecoder.decodeFloatElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  case 5:
                     amount6 = compositeDecoder.decodeFloatElement(serialDescriptor, 5);
                     idx |= 32;
                     break;
                  case 6:
                     amount7 = compositeDecoder.decodeFloatElement(serialDescriptor, 6);
                     idx |= 64;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new HudLayout(idx, amount, amount2, amount3, amount4, amount5, amount6, amount7, null);
      }

      public final void serializeTyped(Encoder encoder, HudLayout hudLayout) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         HudLayout.writeSelf(hudLayout, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.ui.hud.HudLayout", INSTANCE, 7
         );
         pluginGeneratedSerialDescriptor.addElement("x", false);
         pluginGeneratedSerialDescriptor.addElement("y", false);
         pluginGeneratedSerialDescriptor.addElement("anchorX", true);
         pluginGeneratedSerialDescriptor.addElement("anchorY", true);
         pluginGeneratedSerialDescriptor.addElement("scale", true);
         pluginGeneratedSerialDescriptor.addElement("extraWidth", true);
         pluginGeneratedSerialDescriptor.addElement("extraHeight", true);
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
         this.serializeTyped(encoder, (HudLayout)obj);
      }


      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE
         };
      }
   }

   public HudLayout(float floatVal, float floatVal2) {
      this(floatVal, floatVal2, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 124, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HudLayout(float floatVal, float floatVal2, float floatVal3) {
      this(floatVal, floatVal2, floatVal3, 0.0F, 0.0F, 0.0F, 0.0F, 120, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HudLayout(float floatVal, float floatVal2, float floatVal3, float floatVal4) {
      this(floatVal, floatVal2, floatVal3, floatVal4, 0.0F, 0.0F, 0.0F, 112, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HudLayout(float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5) {
      this(floatVal, floatVal2, 0.0F, 0.0F, floatVal3, floatVal4, floatVal5, 12, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
