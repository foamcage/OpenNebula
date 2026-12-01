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
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.util.io.BlockPosSerializer;
import net.minecraft.core.BlockPos;
@Serializable
@SerialName("LeftClickItem")
public final class LeftClickItemDungeonNode extends DungeonNode {
   public String itemName;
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

   public final String getItemName() {
      return this.itemName;
   }

   public static LeftClickItemDungeonNode copyWithDefaults(
      LeftClickItemDungeonNode leftClickItemDungeonNode,
      String str,
      BlockPos pos2,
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
         str = leftClickItemDungeonNode.itemName;
      }

      if ((offset & 2) != 0) {
         pos2 = leftClickItemDungeonNode.pos;
      }

      if ((offset & 4) != 0) {
         idx = leftClickItemDungeonNode.secretCounter;
      }

      if ((offset & 8) != 0) {
         flag = leftClickItemDungeonNode.awaitBat;
      }

      if ((offset & 16) != 0) {
         index = leftClickItemDungeonNode.nextDelay;
      }

      if ((offset & 32) != 0) {
         flag2 = leftClickItemDungeonNode.manual;
      }

      if ((offset & 64) != 0) {
         flag3 = leftClickItemDungeonNode.chain;
      }

      if ((offset & 128) != 0) {
         flag4 = leftClickItemDungeonNode.start;
      }

      if ((offset & 256) != 0) {
         flag5 = leftClickItemDungeonNode.end;
      }

      return leftClickItemDungeonNode.copy(str, pos2, idx, flag, index, flag2, flag3, flag4, flag5);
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

   @JvmStatic
   public static final void writeSelfAlt(LeftClickItemDungeonNode leftClickItemDungeonNode, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      DungeonNode.writeSelf(leftClickItemDungeonNode, compositeEncoder, serialDescriptor);
      compositeEncoder.encodeStringElement(serialDescriptor, 0, leftClickItemDungeonNode.itemName);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 1, BlockPosSerializer.INSTANCE, leftClickItemDungeonNode.getPos());
      compositeEncoder.encodeIntElement(serialDescriptor, 2, leftClickItemDungeonNode.getSecretCounter());
      compositeEncoder.encodeBooleanElement(serialDescriptor, 3, leftClickItemDungeonNode.isAwaitBat());
      compositeEncoder.encodeIntElement(serialDescriptor, 4, leftClickItemDungeonNode.getNextDelay());
      compositeEncoder.encodeBooleanElement(serialDescriptor, 5, leftClickItemDungeonNode.isManual());
      compositeEncoder.encodeBooleanElement(serialDescriptor, 6, leftClickItemDungeonNode.isChain());
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 7)) || (leftClickItemDungeonNode.isStart())) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 7, leftClickItemDungeonNode.isStart());
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 8)) || (leftClickItemDungeonNode.isEnd())) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 8, leftClickItemDungeonNode.isEnd());
      }
   }

   @Override
   public boolean isAwaitBat() {
      return this.awaitBat;
   }

   @Override
   public void setEnd(boolean end2) {
      this.end = end2;
   }

   public LeftClickItemDungeonNode(
      int idx,
      String itemName2,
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
      if (127 != (127 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 127, LeftClickItemDungeonNode.Serializer.INSTANCE.getDescriptor());
      }

      super(idx, serializationMarker);
      this.itemName = itemName2;
      this.pos = pos2;
      this.secretCounter = secretCounter2;
      this.awaitBat = awaitBat2;
      this.nextDelay = nextDelay2;
      this.manual = manual2;
      this.chain = chain2;
      if ((idx & 128) == 0) {
         this.start = false;
      } else {
         this.start = flag;
      }

      if ((idx & 256) == 0) {
         this.end = false;
      } else {
         this.end = flag2;
      }
   }

   public LeftClickItemDungeonNode(
      String itemName2, BlockPos pos2, int secretCounter2, boolean awaitBat2, int nextDelay2, boolean manual2, boolean chain2, boolean start2, boolean end2
   ) {
      super(null);
      this.itemName = itemName2;
      this.pos = pos2;
      this.secretCounter = secretCounter2;
      this.awaitBat = awaitBat2;
      this.nextDelay = nextDelay2;
      this.manual = manual2;
      this.chain = chain2;
      this.start = start2;
      this.end = end2;
   }

   public LeftClickItemDungeonNode(
      String str,
      BlockPos pos2,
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
      if ((offset & 128) != 0) {
         flag4 = false;
      }

      if ((offset & 256) != 0) {
         flag5 = false;
      }

      this(str, pos2, idx, flag, index, flag2, flag3, flag4, flag5);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof LeftClickItemDungeonNode)) {
         return false;
      } else {
         LeftClickItemDungeonNode leftClickItemDungeonNode = (LeftClickItemDungeonNode)other;
         if (!Objects.equals(this.itemName, leftClickItemDungeonNode.itemName)) {
            return false;
         } else if (!Objects.equals(this.pos, leftClickItemDungeonNode.pos)) {
            return false;
         } else if (this.secretCounter != leftClickItemDungeonNode.secretCounter) {
            return false;
         } else if (this.awaitBat != leftClickItemDungeonNode.awaitBat) {
            return false;
         } else if (this.nextDelay != leftClickItemDungeonNode.nextDelay) {
            return false;
         } else if (this.manual != leftClickItemDungeonNode.manual) {
            return false;
         } else if (this.chain != leftClickItemDungeonNode.chain) {
            return false;
         } else {
            return !(this.start != leftClickItemDungeonNode.start) && (this.end == leftClickItemDungeonNode.end);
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
      String itemName2 = this.itemName;
      return "LeftClickItemDungeonNode(itemName="
         + itemName2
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
      int idx = this.itemName.hashCode();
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

   public final LeftClickItemDungeonNode copy(
      String str, BlockPos pos2, int idx, boolean flag, int index, boolean flag2, boolean flag3, boolean flag4, boolean flag5
   ) {
      return new LeftClickItemDungeonNode(str, pos2, idx, flag, index, flag2, flag3, flag4, flag5);
   }

   @Override
   public void setNextDelay(int nextDelay2) {
      this.nextDelay = nextDelay2;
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
      public static final LeftClickItemDungeonNode.Serializer INSTANCE = new LeftClickItemDungeonNode.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final LeftClickItemDungeonNode deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         BlockPos pos2 = null;
         int index = 0;
         boolean matched = false;
         int index2 = 0;
         boolean matched2 = false;
         boolean matched3 = false;
         boolean matched4 = false;
         boolean matched5 = false;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            pos2 = (BlockPos)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, BlockPosSerializer.INSTANCE, pos2);
            idx |= 2;
            index = compositeDecoder.decodeIntElement(serialDescriptor, 2);
            idx |= 4;
            matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 3);
            idx |= 8;
            index2 = compositeDecoder.decodeIntElement(serialDescriptor, 4);
            idx |= 16;
            matched2 = compositeDecoder.decodeBooleanElement(serialDescriptor, 5);
            idx |= 32;
            matched3 = compositeDecoder.decodeBooleanElement(serialDescriptor, 6);
            idx |= 64;
            matched4 = compositeDecoder.decodeBooleanElement(serialDescriptor, 7);
            idx |= 128;
            matched5 = compositeDecoder.decodeBooleanElement(serialDescriptor, 8);
            idx |= 256;
         } else {
            while (flag) {
               int index3 = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index3) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     pos2 = (BlockPos)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, BlockPosSerializer.INSTANCE, pos2);
                     idx |= 2;
                     break;
                  case 2:
                     index = compositeDecoder.decodeIntElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  case 3:
                     matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 3);
                     idx |= 8;
                     break;
                  case 4:
                     index2 = compositeDecoder.decodeIntElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  case 5:
                     matched2 = compositeDecoder.decodeBooleanElement(serialDescriptor, 5);
                     idx |= 32;
                     break;
                  case 6:
                     matched3 = compositeDecoder.decodeBooleanElement(serialDescriptor, 6);
                     idx |= 64;
                     break;
                  case 7:
                     matched4 = compositeDecoder.decodeBooleanElement(serialDescriptor, 7);
                     idx |= 128;
                     break;
                  case 8:
                     matched5 = compositeDecoder.decodeBooleanElement(serialDescriptor, 8);
                     idx |= 256;
                     break;
                  default:
                     throw new UnknownFieldException(index3);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new LeftClickItemDungeonNode(idx, str, pos2, index, matched, index2, matched2, matched3, matched4, matched5, null);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("LeftClickItem", INSTANCE, 9);
         pluginGeneratedSerialDescriptor.addElement("itemName", false);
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
         this.serializeTyped(encoder, (LeftClickItemDungeonNode)obj);
      }

      public final void serializeTyped(Encoder encoder, LeftClickItemDungeonNode leftClickItemDungeonNode) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         LeftClickItemDungeonNode.writeSelfAlt(leftClickItemDungeonNode, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }


      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{
            StringSerializer.INSTANCE,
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

   public LeftClickItemDungeonNode(String str, BlockPos pos2, int idx, boolean flag, int index, boolean flag2, boolean flag3) {
      this(str, pos2, idx, flag, index, flag2, flag3, false, false, 384, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
