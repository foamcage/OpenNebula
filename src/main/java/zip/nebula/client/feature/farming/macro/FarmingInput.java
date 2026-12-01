package zip.nebula.client.feature.farming.macro;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.StringsKt;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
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
import zip.nebula.client.util.kotlin.KotlinStringUtils;
@Serializable
public final class FarmingInput {
   public final boolean forward;
   public final boolean backward;
   public final boolean left;
   public final boolean right;
   public final boolean jump;
   public final boolean sneak;
   public final boolean sprint;

   public final boolean isSprint() {
      return this.sprint;
   }

   public final FarmingInput copy(boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5, boolean flag6, boolean flag7) {
      return new FarmingInput(flag, flag2, flag3, flag4, flag5, flag6, flag7);
   }

   public final boolean isRight() {
      return this.right;
   }

   public final boolean isJump() {
      return this.jump;
   }

   public final boolean isForward() {
      return this.forward;
   }

   public final boolean isInputReady() {
      return this.forward || this.backward || this.left || this.right || this.jump || this.sneak || this.sprint;
   }

   public FarmingInput(
      int idx, boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5, boolean flag6, boolean flag7, SerializationConstructorMarker serializationMarker
   ) {
      if ((0 & idx) != 0) {
         PluginExceptionsKt.throwMissingFieldException(idx, 0, FarmingInput.Serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((idx & 1) == 0) {
         this.forward = false;
      } else {
         this.forward = flag;
      }

      if ((idx & 2) == 0) {
         this.backward = false;
      } else {
         this.backward = flag2;
      }

      if ((idx & 4) == 0) {
         this.left = false;
      } else {
         this.left = flag3;
      }

      if ((idx & 8) == 0) {
         this.right = false;
      } else {
         this.right = flag4;
      }

      if ((idx & 16) == 0) {
         this.jump = false;
      } else {
         this.jump = flag5;
      }

      if ((idx & 32) == 0) {
         this.sneak = false;
      } else {
         this.sneak = flag6;
      }

      if ((idx & 64) == 0) {
         this.sprint = false;
      } else {
         this.sprint = flag7;
      }
   }

   public FarmingInput(boolean forward2, boolean backward2, boolean left2, boolean right2, boolean jump2, boolean sneak2, boolean sprint2) {
      super();
      this.forward = forward2;
      this.backward = backward2;
      this.left = left2;
      this.right = right2;
      this.jump = jump2;
      this.sneak = sneak2;
      this.sprint = sprint2;
   }

   public FarmingInput() {
      this(false, false, false, false, false, false, false, 127, null);
   }

   public FarmingInput(boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5, boolean flag6, boolean flag7, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         flag = false;
      }

      if ((idx & 2) != 0) {
         flag2 = false;
      }

      if ((idx & 4) != 0) {
         flag3 = false;
      }

      if ((idx & 8) != 0) {
         flag4 = false;
      }

      if ((idx & 16) != 0) {
         flag5 = false;
      }

      if ((idx & 32) != 0) {
         flag6 = false;
      }

      if ((idx & 64) != 0) {
         flag7 = false;
      }

      this(flag, flag2, flag3, flag4, flag5, flag6, flag7);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FarmingInput)) {
         return false;
      } else {
         FarmingInput farmingInput = (FarmingInput)other;
         if (this.forward != farmingInput.forward) {
            return false;
         } else if (this.backward != farmingInput.backward) {
            return false;
         } else if (this.left != farmingInput.left) {
            return false;
         } else if (this.right != farmingInput.right) {
            return false;
         } else if (this.jump != farmingInput.jump) {
            return false;
         } else {
            return !(this.sneak != farmingInput.sneak) && (this.sprint == farmingInput.sprint);
         }
      }
   }

   @Override
   public String toString() {
      boolean sprint2 = this.sprint;
      boolean sneak2 = this.sneak;
      boolean jump2 = this.jump;
      boolean right2 = this.right;
      boolean left2 = this.left;
      boolean backward2 = this.backward;
      boolean forward2 = this.forward;
      return "FarmingInput(forward="
         + forward2
         + ", backward="
         + backward2
         + ", left="
         + left2
         + ", right="
         + right2
         + ", jump="
         + jump2
         + ", sneak="
         + sneak2
         + ", sprint="
         + sprint2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Boolean.hashCode(this.forward);
      idx = idx * 31 + Boolean.hashCode(this.backward);
      idx = idx * 31 + Boolean.hashCode(this.left);
      idx = idx * 31 + Boolean.hashCode(this.right);
      idx = idx * 31 + Boolean.hashCode(this.jump);
      idx = idx * 31 + Boolean.hashCode(this.sneak);
      return idx * 31 + Boolean.hashCode(this.sprint);
   }

   public static FarmingInput copyWithDefaults(
      FarmingInput farmingInput, boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5, boolean flag6, boolean flag7, int idx, Object obj
   ) {
      if ((idx & 1) != 0) {
         flag = farmingInput.forward;
      }

      if ((idx & 2) != 0) {
         flag2 = farmingInput.backward;
      }

      if ((idx & 4) != 0) {
         flag3 = farmingInput.left;
      }

      if ((idx & 8) != 0) {
         flag4 = farmingInput.right;
      }

      if ((idx & 16) != 0) {
         flag5 = farmingInput.jump;
      }

      if ((idx & 32) != 0) {
         flag6 = farmingInput.sneak;
      }

      if ((idx & 64) != 0) {
         flag7 = farmingInput.sprint;
      }

      return farmingInput.copy(flag, flag2, flag3, flag4, flag5, flag6, flag7);
   }

   public final boolean isSneak() {
      return this.sneak;
   }

   public final String getText() {
      String[] strs = new String[7];
      String str = "W";
      byte sizeDp = 0;
      boolean forward2 = this.forward;
      strs[sizeDp] = forward2 ? str : null;
      str = "S";
      sizeDp = 1;
      forward2 = this.backward;
      strs[sizeDp] = forward2 ? str : null;
      str = "A";
      sizeDp = 2;
      forward2 = this.left;
      strs[sizeDp] = forward2 ? str : null;
      str = "D";
      sizeDp = 3;
      forward2 = this.right;
      strs[sizeDp] = forward2 ? str : null;
      str = "Jump";
      sizeDp = 4;
      forward2 = this.jump;
      strs[sizeDp] = forward2 ? str : null;
      str = "Sneak";
      sizeDp = 5;
      forward2 = this.sneak;
      strs[sizeDp] = forward2 ? str : null;
      str = "Sprint";
      sizeDp = 6;
      forward2 = this.sprint;
      strs[sizeDp] = forward2 ? str : null;
      CharSequence formatted = KotlinStringUtils.joinToString(CollectionsKt.listOfNotNull(strs), "+");
      Object obj;
      if (StringsKt.isBlank(formatted)) {
         obj = "none";
      } else {
         obj = formatted;
      }

      return (String)obj;
   }

   public final boolean isLeft() {
      return this.left;
   }

   @JvmStatic
   public static final void writeSelf(FarmingInput farmingInput, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (farmingInput.forward)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 0, farmingInput.forward);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (farmingInput.backward)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 1, farmingInput.backward);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (farmingInput.left)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 2, farmingInput.left);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (farmingInput.right)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 3, farmingInput.right);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (farmingInput.jump)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 4, farmingInput.jump);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 5)) || (farmingInput.sneak)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 5, farmingInput.sneak);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 6)) || (farmingInput.sprint)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 6, farmingInput.sprint);
      }
   }

   public final boolean isBackward() {
      return this.backward;
   }

   public final boolean isInputReadySecondary() {
      return this.isInputReady() && (!this.forward || !this.backward) && (!this.left || !this.right);
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final FarmingInput.Serializer INSTANCE = new FarmingInput.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, FarmingInput farmingInput) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         FarmingInput.writeSelf(farmingInput, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final FarmingInput deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         boolean matched = false;
         boolean matched2 = false;
         boolean matched3 = false;
         boolean matched4 = false;
         boolean matched5 = false;
         boolean matched6 = false;
         boolean matched7 = false;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 0);
            idx |= 1;
            matched2 = compositeDecoder.decodeBooleanElement(serialDescriptor, 1);
            idx |= 2;
            matched3 = compositeDecoder.decodeBooleanElement(serialDescriptor, 2);
            idx |= 4;
            matched4 = compositeDecoder.decodeBooleanElement(serialDescriptor, 3);
            idx |= 8;
            matched5 = compositeDecoder.decodeBooleanElement(serialDescriptor, 4);
            idx |= 16;
            matched6 = compositeDecoder.decodeBooleanElement(serialDescriptor, 5);
            idx |= 32;
            matched7 = compositeDecoder.decodeBooleanElement(serialDescriptor, 6);
            idx |= 64;
         } else {
            while (flag) {
               int index = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     matched2 = compositeDecoder.decodeBooleanElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  case 2:
                     matched3 = compositeDecoder.decodeBooleanElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  case 3:
                     matched4 = compositeDecoder.decodeBooleanElement(serialDescriptor, 3);
                     idx |= 8;
                     break;
                  case 4:
                     matched5 = compositeDecoder.decodeBooleanElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  case 5:
                     matched6 = compositeDecoder.decodeBooleanElement(serialDescriptor, 5);
                     idx |= 32;
                     break;
                  case 6:
                     matched7 = compositeDecoder.decodeBooleanElement(serialDescriptor, 6);
                     idx |= 64;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new FarmingInput(idx, matched, matched2, matched3, matched4, matched5, matched6, matched7, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (FarmingInput)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.feature.farming.FarmingInput", INSTANCE, 7
         );
         pluginGeneratedSerialDescriptor.addElement("forward", true);
         pluginGeneratedSerialDescriptor.addElement("backward", true);
         pluginGeneratedSerialDescriptor.addElement("left", true);
         pluginGeneratedSerialDescriptor.addElement("right", true);
         pluginGeneratedSerialDescriptor.addElement("jump", true);
         pluginGeneratedSerialDescriptor.addElement("sneak", true);
         pluginGeneratedSerialDescriptor.addElement("sprint", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }


   public FarmingInput(boolean flag) {
      this(false, false, false, flag, false, false, false, 119, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
