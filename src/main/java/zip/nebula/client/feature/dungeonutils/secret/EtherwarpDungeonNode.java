package zip.nebula.client.feature.dungeonutils.secret;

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
import zip.nebula.client.feature.dungeonutils.route.DungeonNode;
@Serializable
@SerialName("Etherwarp")
public final class EtherwarpDungeonNode extends DungeonNode {
   public BlockPos targetPos;
   public Rotation rotation;
   public boolean awaitLOS;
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

   public final boolean isAwaitLOS() {
      return this.awaitLOS;
   }

   @Override
   public void setChain(boolean chain2) {
      this.chain = chain2;
   }

   @JvmStatic
   public static final void writeSelfAlt(EtherwarpDungeonNode etherwarpDungeonNode, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      DungeonNode.writeSelf(etherwarpDungeonNode, compositeEncoder, serialDescriptor);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 0, BlockPosSerializer.INSTANCE, etherwarpDungeonNode.targetPos);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (etherwarpDungeonNode.rotation != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 1, Rotation.Serializer.INSTANCE, etherwarpDungeonNode.rotation);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (etherwarpDungeonNode.awaitLOS)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 2, etherwarpDungeonNode.awaitLOS);
      }

      compositeEncoder.encodeSerializableElement(serialDescriptor, 3, BlockPosSerializer.INSTANCE, etherwarpDungeonNode.getPos());
      compositeEncoder.encodeIntElement(serialDescriptor, 4, etherwarpDungeonNode.getSecretCounter());
      compositeEncoder.encodeBooleanElement(serialDescriptor, 5, etherwarpDungeonNode.isAwaitBat());
      compositeEncoder.encodeIntElement(serialDescriptor, 6, etherwarpDungeonNode.getNextDelay());
      compositeEncoder.encodeBooleanElement(serialDescriptor, 7, etherwarpDungeonNode.isManual());
      compositeEncoder.encodeBooleanElement(serialDescriptor, 8, etherwarpDungeonNode.isChain());
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 9)) || (etherwarpDungeonNode.isStart())) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 9, etherwarpDungeonNode.isStart());
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 10)) || (etherwarpDungeonNode.isEnd())) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 10, etherwarpDungeonNode.isEnd());
      }
   }

   public final Rotation getRotation() {
      return this.rotation;
   }

   @Override
   public boolean isChain() {
      return this.chain;
   }

   @Override
   public int getSecretCounter() {
      return this.secretCounter;
   }

   public final EtherwarpDungeonNode copy(
      BlockPos pos2,
      Rotation rotation2,
      boolean flag,
      BlockPos pos3,
      int idx,
      boolean flag2,
      int index,
      boolean flag3,
      boolean flag4,
      boolean flag5,
      boolean flag6
   ) {
      return new EtherwarpDungeonNode(pos2, rotation2, flag, pos3, idx, flag2, index, flag3, flag4, flag5, flag6);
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

   public EtherwarpDungeonNode(
      int idx,
      BlockPos targetPos2,
      Rotation rotation2,
      boolean flag,
      BlockPos pos2,
      int secretCounter2,
      boolean awaitBat2,
      int nextDelay2,
      boolean manual2,
      boolean chain2,
      boolean flag2,
      boolean flag3,
      SerializationConstructorMarker serializationMarker
   ) {
      if (505 != (505 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 505, EtherwarpDungeonNode.Serializer.INSTANCE.getDescriptor());
      }

      super(idx, serializationMarker);
      this.targetPos = targetPos2;
      if ((idx & 2) == 0) {
         this.rotation = null;
      } else {
         this.rotation = rotation2;
      }

      if ((idx & 4) == 0) {
         this.awaitLOS = false;
      } else {
         this.awaitLOS = flag;
      }

      this.pos = pos2;
      this.secretCounter = secretCounter2;
      this.awaitBat = awaitBat2;
      this.nextDelay = nextDelay2;
      this.manual = manual2;
      this.chain = chain2;
      if ((idx & 512) == 0) {
         this.start = false;
      } else {
         this.start = flag2;
      }

      if ((idx & 1024) == 0) {
         this.end = false;
      } else {
         this.end = flag3;
      }
   }

   public EtherwarpDungeonNode(
      BlockPos pos2,
      Rotation rotation2,
      boolean flag,
      BlockPos pos3,
      int idx,
      boolean flag2,
      int index,
      boolean flag3,
      boolean flag4,
      boolean flag5,
      boolean flag6,
      int offset,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((offset & 2) != 0) {
         rotation2 = null;
      }

      if ((offset & 4) != 0) {
         flag = false;
      }

      if ((offset & 512) != 0) {
         flag5 = false;
      }

      if ((offset & 1024) != 0) {
         flag6 = false;
      }

      this(pos2, rotation2, flag, pos3, idx, flag2, index, flag3, flag4, flag5, flag6);
   }

   public EtherwarpDungeonNode(
      BlockPos targetPos2,
      Rotation rotation2,
      boolean awaitLOS2,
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
      this.targetPos = targetPos2;
      this.rotation = rotation2;
      this.awaitLOS = awaitLOS2;
      this.pos = pos2;
      this.secretCounter = secretCounter2;
      this.awaitBat = awaitBat2;
      this.nextDelay = nextDelay2;
      this.manual = manual2;
      this.chain = chain2;
      this.start = start2;
      this.end = end2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof EtherwarpDungeonNode)) {
         return false;
      } else {
         EtherwarpDungeonNode etherwarpDungeonNode = (EtherwarpDungeonNode)other;
         if (!Objects.equals(this.targetPos, etherwarpDungeonNode.targetPos)) {
            return false;
         } else if (!Objects.equals(this.rotation, etherwarpDungeonNode.rotation)) {
            return false;
         } else if (this.awaitLOS != etherwarpDungeonNode.awaitLOS) {
            return false;
         } else if (!Objects.equals(this.pos, etherwarpDungeonNode.pos)) {
            return false;
         } else if (this.secretCounter != etherwarpDungeonNode.secretCounter) {
            return false;
         } else if (this.awaitBat != etherwarpDungeonNode.awaitBat) {
            return false;
         } else if (this.nextDelay != etherwarpDungeonNode.nextDelay) {
            return false;
         } else if (this.manual != etherwarpDungeonNode.manual) {
            return false;
         } else if (this.chain != etherwarpDungeonNode.chain) {
            return false;
         } else {
            return !(this.start != etherwarpDungeonNode.start) && (this.end == etherwarpDungeonNode.end);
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
      boolean awaitLOS2 = this.awaitLOS;
      Rotation rotation2 = this.rotation;
      BlockPos targetPos2 = this.targetPos;
      return "EtherwarpDungeonNode(targetPos="
         + targetPos2
         + ", rotation="
         + rotation2
         + ", awaitLOS="
         + awaitLOS2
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
      int idx = this.targetPos.hashCode();
      idx = idx * 31 + (this.rotation == null ? 0 : this.rotation.hashCode());
      idx = idx * 31 + Boolean.hashCode(this.awaitLOS);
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

   @Override
   public void setNextDelay(int nextDelay2) {
      this.nextDelay = nextDelay2;
   }

   public static EtherwarpDungeonNode copyWithDefaults(
      EtherwarpDungeonNode etherwarpDungeonNode,
      BlockPos pos2,
      Rotation rotation2,
      boolean flag,
      BlockPos pos3,
      int idx,
      boolean flag2,
      int index,
      boolean flag3,
      boolean flag4,
      boolean flag5,
      boolean flag6,
      int offset,
      Object obj
   ) {
      if ((offset & 1) != 0) {
         pos2 = etherwarpDungeonNode.targetPos;
      }

      if ((offset & 2) != 0) {
         rotation2 = etherwarpDungeonNode.rotation;
      }

      if ((offset & 4) != 0) {
         flag = etherwarpDungeonNode.awaitLOS;
      }

      if ((offset & 8) != 0) {
         pos3 = etherwarpDungeonNode.pos;
      }

      if ((offset & 16) != 0) {
         idx = etherwarpDungeonNode.secretCounter;
      }

      if ((offset & 32) != 0) {
         flag2 = etherwarpDungeonNode.awaitBat;
      }

      if ((offset & 64) != 0) {
         index = etherwarpDungeonNode.nextDelay;
      }

      if ((offset & 128) != 0) {
         flag3 = etherwarpDungeonNode.manual;
      }

      if ((offset & 256) != 0) {
         flag4 = etherwarpDungeonNode.chain;
      }

      if ((offset & 512) != 0) {
         flag5 = etherwarpDungeonNode.start;
      }

      if ((offset & 1024) != 0) {
         flag6 = etherwarpDungeonNode.end;
      }

      return etherwarpDungeonNode.copy(pos2, rotation2, flag, pos3, idx, flag2, index, flag3, flag4, flag5, flag6);
   }

   public final BlockPos getTargetPos() {
      return this.targetPos;
   }

   @Override
   public boolean isEnd() {
      return this.end;
   }

   @Override
   public boolean isStart() {
      return this.start;
   }


   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final EtherwarpDungeonNode.Serializer INSTANCE = new EtherwarpDungeonNode.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final EtherwarpDungeonNode deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         BlockPos pos2 = null;
         Rotation rotation2 = null;
         boolean matched = false;
         BlockPos pos3 = null;
         int index = 0;
         boolean matched2 = false;
         int index2 = 0;
         boolean matched3 = false;
         boolean matched4 = false;
         boolean matched5 = false;
         boolean matched6 = false;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            pos2 = (BlockPos)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, BlockPosSerializer.INSTANCE, pos2);
            idx |= 1;
            rotation2 = (Rotation)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, Rotation.Serializer.INSTANCE, rotation2);
            idx |= 2;
            matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 2);
            idx |= 4;
            pos3 = (BlockPos)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, BlockPosSerializer.INSTANCE, pos3);
            idx |= 8;
            index = compositeDecoder.decodeIntElement(serialDescriptor, 4);
            idx |= 16;
            matched2 = compositeDecoder.decodeBooleanElement(serialDescriptor, 5);
            idx |= 32;
            index2 = compositeDecoder.decodeIntElement(serialDescriptor, 6);
            idx |= 64;
            matched3 = compositeDecoder.decodeBooleanElement(serialDescriptor, 7);
            idx |= 128;
            matched4 = compositeDecoder.decodeBooleanElement(serialDescriptor, 8);
            idx |= 256;
            matched5 = compositeDecoder.decodeBooleanElement(serialDescriptor, 9);
            idx |= 512;
            matched6 = compositeDecoder.decodeBooleanElement(serialDescriptor, 10);
            idx |= 1024;
         } else {
            while (flag) {
               int index3 = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index3) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     pos2 = (BlockPos)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, BlockPosSerializer.INSTANCE, pos2);
                     idx |= 1;
                     break;
                  case 1:
                     rotation2 = (Rotation)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, Rotation.Serializer.INSTANCE, rotation2);
                     idx |= 2;
                     break;
                  case 2:
                     matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  case 3:
                     pos3 = (BlockPos)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, BlockPosSerializer.INSTANCE, pos3);
                     idx |= 8;
                     break;
                  case 4:
                     index = compositeDecoder.decodeIntElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  case 5:
                     matched2 = compositeDecoder.decodeBooleanElement(serialDescriptor, 5);
                     idx |= 32;
                     break;
                  case 6:
                     index2 = compositeDecoder.decodeIntElement(serialDescriptor, 6);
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
                  case 10:
                     matched6 = compositeDecoder.decodeBooleanElement(serialDescriptor, 10);
                     idx |= 1024;
                     break;
                  default:
                     throw new UnknownFieldException(index3);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new EtherwarpDungeonNode(idx, pos2, rotation2, matched, pos3, index, matched2, index2, matched3, matched4, matched5, matched6, null);
      }

      public final void serializeTyped(Encoder encoder, EtherwarpDungeonNode etherwarpDungeonNode) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         EtherwarpDungeonNode.writeSelfAlt(etherwarpDungeonNode, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("Etherwarp", INSTANCE, 11);
         pluginGeneratedSerialDescriptor.addElement("targetPos", false);
         pluginGeneratedSerialDescriptor.addElement("rotation", true);
         pluginGeneratedSerialDescriptor.addElement("awaitLOS", true);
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
         this.serializeTyped(encoder, (EtherwarpDungeonNode)obj);
      }


      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{
            BlockPosSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(Rotation.Serializer.INSTANCE),
            BooleanSerializer.INSTANCE,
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

   public EtherwarpDungeonNode(BlockPos pos2, Rotation rotation2, boolean flag, BlockPos pos3, int idx, boolean flag2, int index, boolean flag3, boolean flag4) {
      this(pos2, rotation2, flag, pos3, idx, flag2, index, flag3, flag4, false, false, 1536, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
