package zip.nebula.client.feature.dungeonutils.route;

import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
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
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import zip.nebula.client.util.io.BlockPosSerializer;
import zip.nebula.client.util.rotation.core.Rotation;
import net.minecraft.core.BlockPos;
@Serializable
@SerialName("Rotate")
public final class RotateDungeonNode extends DungeonNode {
   public Rotation rotation;
   public BlockPos targetPos;
   public BlockPos pos;
   public int secretCounter;
   public boolean awaitBat;
   public int nextDelay;
   public boolean manual;
   public boolean chain;
   public boolean start;
   public boolean end;

   @Override
   public void setSecretCounter(int secretCounter2) {
      this.secretCounter = secretCounter2;
   }

   @Override
   public void setStart(boolean start2) {
      this.start = start2;
   }

   @Override
   public boolean isManual() {
      return this.manual;
   }

   @Override
   public BlockPos getPos() {
      return this.pos;
   }

   public final RotateDungeonNode copy(
      Rotation rotation2,
      BlockPos pos2,
      BlockPos pos3,
      int idx,
      boolean flag,
      int index,
      boolean flag2,
      boolean flag3,
      boolean flag4,
      boolean flag5
   ) {
      return new RotateDungeonNode(rotation2, pos2, pos3, idx, flag, index, flag2, flag3, flag4, flag5);
   }

   @Override
   public void setChain(boolean chain2) {
      this.chain = chain2;
   }

   @Override
   public boolean isChain() {
      return this.chain;
   }

   @Override
   public int getSecretCounter() {
      return this.secretCounter;
   }

   @Override
   public void setManual(boolean manual2) {
      this.manual = manual2;
   }

   @Override
   public boolean isAwaitBat() {
      return this.awaitBat;
   }

   @Override
   public void setEnd(boolean end2) {
      this.end = end2;
   }

   public RotateDungeonNode(
      Rotation rotation2,
      BlockPos targetPos2,
      BlockPos pos2,
      int secretCounter2,
      boolean awaitBat2,
      int nextDelay2,
      boolean manual2,
      boolean chain2,
      boolean start2,
      boolean end2
   ) {
      super(null);
      this.rotation = rotation2;
      this.targetPos = targetPos2;
      this.pos = pos2;
      this.secretCounter = secretCounter2;
      this.awaitBat = awaitBat2;
      this.nextDelay = nextDelay2;
      this.manual = manual2;
      this.chain = chain2;
      this.start = start2;
      this.end = end2;
   }

   public RotateDungeonNode(
      int idx,
      Rotation rotation2,
      BlockPos targetPos2,
      BlockPos pos2,
      int secretCounter2,
      boolean awaitBat2,
      int nextDelay2,
      boolean manual2,
      boolean chain2,
      boolean flag,
      boolean flag2,
      SerializationConstructorMarker serializationMarker
   ) {
      if (255 != (0xFF & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 255, RotateDungeonNode.Serializer.INSTANCE.getDescriptor());
      }

      super(idx, serializationMarker);
      this.rotation = rotation2;
      this.targetPos = targetPos2;
      this.pos = pos2;
      this.secretCounter = secretCounter2;
      this.awaitBat = awaitBat2;
      this.nextDelay = nextDelay2;
      this.manual = manual2;
      this.chain = chain2;
      if ((idx & 256) == 0) {
         this.start = false;
      } else {
         this.start = flag;
      }

      if ((idx & 512) == 0) {
         this.end = false;
      } else {
         this.end = flag2;
      }
   }

   public RotateDungeonNode(
      Rotation rotation2,
      BlockPos pos2,
      BlockPos pos3,
      int idx,
      boolean flag,
      int index,
      boolean flag2,
      boolean flag3,
      boolean flag4,
      boolean flag5,
      int offset,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((offset & 256) != 0) {
         flag4 = false;
      }

      if ((offset & 512) != 0) {
         flag5 = false;
      }

      this(rotation2, pos2, pos3, idx, flag, index, flag2, flag3, flag4, flag5);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof RotateDungeonNode)) {
         return false;
      } else {
         RotateDungeonNode rotateDungeonNode = (RotateDungeonNode)other;
         if (!Objects.equals(this.rotation, rotateDungeonNode.rotation)) {
            return false;
         } else if (!Objects.equals(this.targetPos, rotateDungeonNode.targetPos)) {
            return false;
         } else if (!Objects.equals(this.pos, rotateDungeonNode.pos)) {
            return false;
         } else if (this.secretCounter != rotateDungeonNode.secretCounter) {
            return false;
         } else if (this.awaitBat != rotateDungeonNode.awaitBat) {
            return false;
         } else if (this.nextDelay != rotateDungeonNode.nextDelay) {
            return false;
         } else if (this.manual != rotateDungeonNode.manual) {
            return false;
         } else if (this.chain != rotateDungeonNode.chain) {
            return false;
         } else {
            return !(this.start != rotateDungeonNode.start) && (this.end == rotateDungeonNode.end);
         }
      }
   }

   @Override
   public String toString() {
      boolean end2 = this.end;
      boolean start2 = this.start;
      boolean chain2 = this.chain;
      boolean manual2 = this.manual;
      int nextDelay2 = this.nextDelay;
      boolean awaitBat2 = this.awaitBat;
      int secretCounter2 = this.secretCounter;
      BlockPos pos2 = this.pos;
      BlockPos targetPos2 = this.targetPos;
      Rotation rotation2 = this.rotation;
      return "RotateDungeonNode(rotation="
         + rotation2
         + ", targetPos="
         + targetPos2
         + ", pos="
         + pos2
         + ", secretCounter="
         + secretCounter2
         + ", awaitBat="
         + awaitBat2
         + ", nextDelay="
         + nextDelay2
         + ", manual="
         + manual2
         + ", chain="
         + chain2
         + ", start="
         + start2
         + ", end="
         + end2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.rotation == null ? 0 : this.rotation.hashCode();
      idx = idx * 31 + (this.targetPos == null ? 0 : this.targetPos.hashCode());
      idx = idx * 31 + this.pos.hashCode();
      idx = idx * 31 + Integer.hashCode(this.secretCounter);
      idx = idx * 31 + Boolean.hashCode(this.awaitBat);
      idx = idx * 31 + Integer.hashCode(this.nextDelay);
      idx = idx * 31 + Boolean.hashCode(this.manual);
      idx = idx * 31 + Boolean.hashCode(this.chain);
      idx = idx * 31 + Boolean.hashCode(this.start);
      return idx * 31 + Boolean.hashCode(this.end);
   }

   @Override
   public int getNextDelay() {
      return this.nextDelay;
   }

   @Override
   public void setAwaitBat(boolean awaitBat2) {
      this.awaitBat = awaitBat2;
   }

   public static RotateDungeonNode copyWithDefaults(
      RotateDungeonNode rotateDungeonNode,
      Rotation rotation2,
      BlockPos pos2,
      BlockPos pos3,
      int idx,
      boolean flag,
      int index,
      boolean flag2,
      boolean flag3,
      boolean flag4,
      boolean flag5,
      int offset,
      Object obj
   ) {
      if ((offset & 1) != 0) {
         rotation2 = rotateDungeonNode.rotation;
      }

      if ((offset & 2) != 0) {
         pos2 = rotateDungeonNode.targetPos;
      }

      if ((offset & 4) != 0) {
         pos3 = rotateDungeonNode.pos;
      }

      if ((offset & 8) != 0) {
         idx = rotateDungeonNode.secretCounter;
      }

      if ((offset & 16) != 0) {
         flag = rotateDungeonNode.awaitBat;
      }

      if ((offset & 32) != 0) {
         index = rotateDungeonNode.nextDelay;
      }

      if ((offset & 64) != 0) {
         flag2 = rotateDungeonNode.manual;
      }

      if ((offset & 128) != 0) {
         flag3 = rotateDungeonNode.chain;
      }

      if ((offset & 256) != 0) {
         flag4 = rotateDungeonNode.start;
      }

      if ((offset & 512) != 0) {
         flag5 = rotateDungeonNode.end;
      }

      return rotateDungeonNode.copy(rotation2, pos2, pos3, idx, flag, index, flag2, flag3, flag4, flag5);
   }

   @Override
   public void setNextDelay(int nextDelay2) {
      this.nextDelay = nextDelay2;
   }

   @JvmStatic
   public static final void writeSelfAlt(RotateDungeonNode rotateDungeonNode, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      DungeonNode.writeSelf(rotateDungeonNode, compositeEncoder, serialDescriptor);
      compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 0, Rotation.Serializer.INSTANCE, rotateDungeonNode.rotation);
      compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 1, BlockPosSerializer.INSTANCE, rotateDungeonNode.targetPos);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 2, BlockPosSerializer.INSTANCE, rotateDungeonNode.getPos());
      compositeEncoder.encodeIntElement(serialDescriptor, 3, rotateDungeonNode.getSecretCounter());
      compositeEncoder.encodeBooleanElement(serialDescriptor, 4, rotateDungeonNode.isAwaitBat());
      compositeEncoder.encodeIntElement(serialDescriptor, 5, rotateDungeonNode.getNextDelay());
      compositeEncoder.encodeBooleanElement(serialDescriptor, 6, rotateDungeonNode.isManual());
      compositeEncoder.encodeBooleanElement(serialDescriptor, 7, rotateDungeonNode.isChain());
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 8)) || (rotateDungeonNode.isStart())) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 8, rotateDungeonNode.isStart());
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 9)) || (rotateDungeonNode.isEnd())) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 9, rotateDungeonNode.isEnd());
      }
   }

   @Override
   public boolean isEnd() {
      return this.end;
   }

   public final Rotation getRotation() {
      return this.rotation;
   }

   @Override
   public boolean isStart() {
      return this.start;
   }

   public final BlockPos getTargetPos() {
      return this.targetPos;
   }


   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final RotateDungeonNode.Serializer INSTANCE = new RotateDungeonNode.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("Rotate", INSTANCE, 10);
         pluginGeneratedSerialDescriptor.addElement("rotation", false);
         pluginGeneratedSerialDescriptor.addElement("targetPos", false);
         pluginGeneratedSerialDescriptor.addElement("pos", false);
         pluginGeneratedSerialDescriptor.addElement("secretCounter", false);
         pluginGeneratedSerialDescriptor.addElement("awaitBat", false);
         pluginGeneratedSerialDescriptor.addElement("nextDelay", false);
         pluginGeneratedSerialDescriptor.addElement("manual", false);
         pluginGeneratedSerialDescriptor.addElement("chain", false);
         pluginGeneratedSerialDescriptor.addElement("start", true);
         pluginGeneratedSerialDescriptor.addElement("end", true);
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
         this.serializeTyped(encoder, (RotateDungeonNode)obj);
      }

      public final void serializeTyped(Encoder encoder, RotateDungeonNode rotateDungeonNode) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         RotateDungeonNode.writeSelfAlt(rotateDungeonNode, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final RotateDungeonNode deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         Rotation rotation2 = null;
         BlockPos pos2 = null;
         BlockPos pos3 = null;
         int index = 0;
         boolean matched = false;
         int index2 = 0;
         boolean matched2 = false;
         boolean matched3 = false;
         boolean matched4 = false;
         boolean matched5 = false;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            rotation2 = (Rotation)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 0, Rotation.Serializer.INSTANCE, rotation2);
            idx |= 1;
            pos2 = (BlockPos)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, BlockPosSerializer.INSTANCE, pos2);
            idx |= 2;
            pos3 = (BlockPos)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, BlockPosSerializer.INSTANCE, pos3);
            idx |= 4;
            index = compositeDecoder.decodeIntElement(serialDescriptor, 3);
            idx |= 8;
            matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 4);
            idx |= 16;
            index2 = compositeDecoder.decodeIntElement(serialDescriptor, 5);
            idx |= 32;
            matched2 = compositeDecoder.decodeBooleanElement(serialDescriptor, 6);
            idx |= 64;
            matched3 = compositeDecoder.decodeBooleanElement(serialDescriptor, 7);
            idx |= 128;
            matched4 = compositeDecoder.decodeBooleanElement(serialDescriptor, 8);
            idx |= 256;
            matched5 = compositeDecoder.decodeBooleanElement(serialDescriptor, 9);
            idx |= 512;
         } else {
            while (flag) {
               int index3 = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index3) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     rotation2 = (Rotation)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 0, Rotation.Serializer.INSTANCE, rotation2);
                     idx |= 1;
                     break;
                  case 1:
                     pos2 = (BlockPos)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, BlockPosSerializer.INSTANCE, pos2);
                     idx |= 2;
                     break;
                  case 2:
                     pos3 = (BlockPos)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, BlockPosSerializer.INSTANCE, pos3);
                     idx |= 4;
                     break;
                  case 3:
                     index = compositeDecoder.decodeIntElement(serialDescriptor, 3);
                     idx |= 8;
                     break;
                  case 4:
                     matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  case 5:
                     index2 = compositeDecoder.decodeIntElement(serialDescriptor, 5);
                     idx |= 32;
                     break;
                  case 6:
                     matched2 = compositeDecoder.decodeBooleanElement(serialDescriptor, 6);
                     idx |= 64;
                     break;
                  case 7:
                     matched3 = compositeDecoder.decodeBooleanElement(serialDescriptor, 7);
                     idx |= 128;
                     break;
                  case 8:
                     matched4 = compositeDecoder.decodeBooleanElement(serialDescriptor, 8);
                     idx |= 256;
                     break;
                  case 9:
                     matched5 = compositeDecoder.decodeBooleanElement(serialDescriptor, 9);
                     idx |= 512;
                     break;
                  default:
                     throw new UnknownFieldException(index3);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new RotateDungeonNode(idx, rotation2, pos2, pos3, index, matched, index2, matched2, matched3, matched4, matched5, null);
      }


      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{
            BuiltinSerializersKt.getNullable(Rotation.Serializer.INSTANCE),
            BuiltinSerializersKt.getNullable(BlockPosSerializer.INSTANCE),
            BlockPosSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE
         };
      }
   }

   public RotateDungeonNode(Rotation rotation2, BlockPos pos2, BlockPos pos3, int idx, boolean flag, int index, boolean flag2, boolean flag3) {
      this(rotation2, pos2, pos3, idx, flag, index, flag2, flag3, false, false, 768, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
