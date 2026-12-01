package zip.nebula.client.ui.hud.layout;

import java.util.Objects;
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
import kotlinx.serialization.internal.StringSerializer;
@Serializable
public final class LegacyHudState {
   public final String id;
   public final float normalizedX;
   public final float normalizedY;
   public final float scale;
   public final float widthOffset;
   public final float heightOffset;

   public final String getId() {
      return this.id;
   }

   public final float getNormalizedX() {
      return this.normalizedX;
   }

   public final float getNormalizedY() {
      return this.normalizedY;
   }

   public final float getScale() {
      return this.scale;
   }

   public final float getWidthOffset() {
      return this.widthOffset;
   }

   public final float getHeightOffset() {
      return this.heightOffset;
   }

   @Override
   public String toString() {
      float heightOffset2 = this.heightOffset;
      float widthOffset2 = this.widthOffset;
      float scale2 = this.scale;
      float normalizedY2 = this.normalizedY;
      float normalizedX2 = this.normalizedX;
      String id2 = this.id;
      return "LegacyHudState(id="
         + id2
         + ", normalizedX="
         + normalizedX2
         + ", normalizedY="
         + normalizedY2
         + ", scale="
         + scale2
         + ", widthOffset="
         + widthOffset2
         + ", heightOffset="
         + heightOffset2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.id.hashCode();
      idx = idx * 31 + Float.hashCode(this.normalizedX);
      idx = idx * 31 + Float.hashCode(this.normalizedY);
      idx = idx * 31 + Float.hashCode(this.scale);
      idx = idx * 31 + Float.hashCode(this.widthOffset);
      return idx * 31 + Float.hashCode(this.heightOffset);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof LegacyHudState)) {
         return false;
      } else {
         LegacyHudState legacyHudState = (LegacyHudState)other;
         if (!Objects.equals(this.id, legacyHudState.id)) {
            return false;
         } else if (Float.compare(this.normalizedX, legacyHudState.normalizedX) != 0) {
            return false;
         } else if (Float.compare(this.normalizedY, legacyHudState.normalizedY) != 0) {
            return false;
         } else if (Float.compare(this.scale, legacyHudState.scale) != 0) {
            return false;
         } else {
            return !(Float.compare(this.widthOffset, legacyHudState.widthOffset) != 0) && (Float.compare(this.heightOffset, legacyHudState.heightOffset) == 0);
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(LegacyHudState legacyHudState, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      compositeEncoder.encodeStringElement(serialDescriptor, 0, legacyHudState.id);
      compositeEncoder.encodeFloatElement(serialDescriptor, 1, legacyHudState.normalizedX);
      compositeEncoder.encodeFloatElement(serialDescriptor, 2, legacyHudState.normalizedY);
      compositeEncoder.encodeFloatElement(serialDescriptor, 3, legacyHudState.scale);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (Float.compare(legacyHudState.widthOffset, 0.0F) != 0)) {
         compositeEncoder.encodeFloatElement(serialDescriptor, 4, legacyHudState.widthOffset);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 5)) || (Float.compare(legacyHudState.heightOffset, 0.0F) != 0)) {
         compositeEncoder.encodeFloatElement(serialDescriptor, 5, legacyHudState.heightOffset);
      }
   }

   public LegacyHudState(int idx, String id2, float normalizedX2, float normalizedY2, float scale2, float floatVal, float floatVal2, SerializationConstructorMarker serializationMarker) {
      if (15 != (15 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 15, LegacyHudState.Serializer.INSTANCE.getDescriptor());
      }

      super();
      this.id = id2;
      this.normalizedX = normalizedX2;
      this.normalizedY = normalizedY2;
      this.scale = scale2;
      if ((idx & 16) == 0) {
         this.widthOffset = 0.0F;
      } else {
         this.widthOffset = floatVal;
      }

      if ((idx & 32) == 0) {
         this.heightOffset = 0.0F;
      } else {
         this.heightOffset = floatVal2;
      }
   }


   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final LegacyHudState.Serializer INSTANCE = new LegacyHudState.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final LegacyHudState deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         float amount = 0.0F;
         float amount2 = 0.0F;
         float amount3 = 0.0F;
         float amount4 = 0.0F;
         float amount5 = 0.0F;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            amount = compositeDecoder.decodeFloatElement(serialDescriptor, 1);
            idx |= 2;
            amount2 = compositeDecoder.decodeFloatElement(serialDescriptor, 2);
            idx |= 4;
            amount3 = compositeDecoder.decodeFloatElement(serialDescriptor, 3);
            idx |= 8;
            amount4 = compositeDecoder.decodeFloatElement(serialDescriptor, 4);
            idx |= 16;
            amount5 = compositeDecoder.decodeFloatElement(serialDescriptor, 5);
            idx |= 32;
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
                     amount = compositeDecoder.decodeFloatElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  case 2:
                     amount2 = compositeDecoder.decodeFloatElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  case 3:
                     amount3 = compositeDecoder.decodeFloatElement(serialDescriptor, 3);
                     idx |= 8;
                     break;
                  case 4:
                     amount4 = compositeDecoder.decodeFloatElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  case 5:
                     amount5 = compositeDecoder.decodeFloatElement(serialDescriptor, 5);
                     idx |= 32;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new LegacyHudState(idx, str, amount, amount2, amount3, amount4, amount5, null);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.ui.hud.LegacyHudState", INSTANCE, 6
         );
         pluginGeneratedSerialDescriptor.addElement("id", false);
         pluginGeneratedSerialDescriptor.addElement("normalizedX", false);
         pluginGeneratedSerialDescriptor.addElement("normalizedY", false);
         pluginGeneratedSerialDescriptor.addElement("scale", false);
         pluginGeneratedSerialDescriptor.addElement("widthOffset", true);
         pluginGeneratedSerialDescriptor.addElement("heightOffset", true);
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
         this.serializeTyped(encoder, (LegacyHudState)obj);
      }

      public final void serializeTyped(Encoder encoder, LegacyHudState legacyHudState) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         LegacyHudState.writeSelf(legacyHudState, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }


      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{
            StringSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE
         };
      }
   }
}
