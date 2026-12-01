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
@SerialName("RightClickItem")
public final class RightClickItemDungeonNode extends DungeonNode {
   public String itemName;
   public boolean awaitSecret;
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

   @Override
   public void setChain(boolean chain2) {
      this.chain = chain2;
   }

   public final RightClickItemDungeonNode copy(
      String str, boolean flag, BlockPos pos2, int idx, boolean flag2, int index, boolean flag3, boolean flag4, boolean flag5, boolean flag6
   ) {
      return new RightClickItemDungeonNode(str, flag, pos2, idx, flag2, index, flag3, flag4, flag5, flag6);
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

   public RightClickItemDungeonNode(
      String itemName2, boolean awaitSecret2, BlockPos pos2, int secretCounter2, boolean awaitBat2, int nextDelay2, boolean manual2, boolean chain2, boolean start2, boolean end2
   ) {
      super(null);
      this.itemName = itemName2;
      this.awaitSecret = awaitSecret2;
      this.pos = pos2;
      this.secretCounter = secretCounter2;
      this.awaitBat = awaitBat2;
      this.nextDelay = nextDelay2;
      this.manual = manual2;
      this.chain = chain2;
      this.start = start2;
      this.end = end2;
   }

   public RightClickItemDungeonNode(
      int idx,
      String itemName2,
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
      if (253 != (253 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 253, RightClickItemDungeonNode.Serializer.INSTANCE.getDescriptor());
      }

      super(idx, serializationMarker);
      this.itemName = itemName2;
      if ((idx & 2) == 0) {
         this.awaitSecret = false;
      } else {
         this.awaitSecret = flag;
      }

      this.pos = pos2;
      this.secretCounter = secretCounter2;
      this.awaitBat = awaitBat2;
      this.nextDelay = nextDelay2;
      this.manual = manual2;
      this.chain = chain2;
      if ((idx & 256) == 0) {
         this.start = false;
      } else {
         this.start = flag2;
      }

      if ((idx & 512) == 0) {
         this.end = false;
      } else {
         this.end = flag3;
      }
   }

   public RightClickItemDungeonNode(
      String str,
      boolean flag,
      BlockPos pos2,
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
         flag = false;
      }

      if ((offset & 256) != 0) {
         flag5 = false;
      }

      if ((offset & 512) != 0) {
         flag6 = false;
      }

      this(str, flag, pos2, idx, flag2, index, flag3, flag4, flag5, flag6);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof RightClickItemDungeonNode)) {
         return false;
      } else {
         RightClickItemDungeonNode rightClickItemDungeonNode = (RightClickItemDungeonNode)other;
         if (!Objects.equals(this.itemName, rightClickItemDungeonNode.itemName)) {
            return false;
         } else if (this.awaitSecret != rightClickItemDungeonNode.awaitSecret) {
            return false;
         } else if (!Objects.equals(this.pos, rightClickItemDungeonNode.pos)) {
            return false;
         } else if (this.secretCounter != rightClickItemDungeonNode.secretCounter) {
            return false;
         } else if (this.awaitBat != rightClickItemDungeonNode.awaitBat) {
            return false;
         } else if (this.nextDelay != rightClickItemDungeonNode.nextDelay) {
            return false;
         } else if (this.manual != rightClickItemDungeonNode.manual) {
            return false;
         } else if (this.chain != rightClickItemDungeonNode.chain) {
            return false;
         } else {
            return !(this.start != rightClickItemDungeonNode.start) && (this.end == rightClickItemDungeonNode.end);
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
      boolean awaitSecret2 = this.awaitSecret;
      String itemName2 = this.itemName;
      return "RightClickItemDungeonNode(itemName="
         + itemName2
         + ", awaitSecret="
         + awaitSecret2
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
      idx = idx * 31 + Boolean.hashCode(this.awaitSecret);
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

   public final boolean isAwaitSecret() {
      return this.awaitSecret;
   }

   @Override
   public void setAwaitBat(boolean awaitBat2) {
      this.awaitBat = awaitBat2;
   }

   @JvmStatic
   public static final void writeSelfAlt(RightClickItemDungeonNode rightClickItemDungeonNode, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      DungeonNode.writeSelf(rightClickItemDungeonNode, compositeEncoder, serialDescriptor);
      compositeEncoder.encodeStringElement(serialDescriptor, 0, rightClickItemDungeonNode.itemName);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (rightClickItemDungeonNode.awaitSecret)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 1, rightClickItemDungeonNode.awaitSecret);
      }

      compositeEncoder.encodeSerializableElement(serialDescriptor, 2, BlockPosSerializer.INSTANCE, rightClickItemDungeonNode.getPos());
      compositeEncoder.encodeIntElement(serialDescriptor, 3, rightClickItemDungeonNode.getSecretCounter());
      compositeEncoder.encodeBooleanElement(serialDescriptor, 4, rightClickItemDungeonNode.isAwaitBat());
      compositeEncoder.encodeIntElement(serialDescriptor, 5, rightClickItemDungeonNode.getNextDelay());
      compositeEncoder.encodeBooleanElement(serialDescriptor, 6, rightClickItemDungeonNode.isManual());
      compositeEncoder.encodeBooleanElement(serialDescriptor, 7, rightClickItemDungeonNode.isChain());
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 8)) || (rightClickItemDungeonNode.isStart())) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 8, rightClickItemDungeonNode.isStart());
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 9)) || (rightClickItemDungeonNode.isEnd())) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 9, rightClickItemDungeonNode.isEnd());
      }
   }

   @Override
   public void setNextDelay(int nextDelay2) {
      this.nextDelay = nextDelay2;
   }

   public final String getItemName() {
      return this.itemName;
   }

   public static RightClickItemDungeonNode copyWithDefaults(
      RightClickItemDungeonNode rightClickItemDungeonNode,
      String str,
      boolean flag,
      BlockPos pos2,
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
         str = rightClickItemDungeonNode.itemName;
      }

      if ((offset & 2) != 0) {
         flag = rightClickItemDungeonNode.awaitSecret;
      }

      if ((offset & 4) != 0) {
         pos2 = rightClickItemDungeonNode.pos;
      }

      if ((offset & 8) != 0) {
         idx = rightClickItemDungeonNode.secretCounter;
      }

      if ((offset & 16) != 0) {
         flag2 = rightClickItemDungeonNode.awaitBat;
      }

      if ((offset & 32) != 0) {
         index = rightClickItemDungeonNode.nextDelay;
      }

      if ((offset & 64) != 0) {
         flag3 = rightClickItemDungeonNode.manual;
      }

      if ((offset & 128) != 0) {
         flag4 = rightClickItemDungeonNode.chain;
      }

      if ((offset & 256) != 0) {
         flag5 = rightClickItemDungeonNode.start;
      }

      if ((offset & 512) != 0) {
         flag6 = rightClickItemDungeonNode.end;
      }

      return rightClickItemDungeonNode.copy(str, flag, pos2, idx, flag2, index, flag3, flag4, flag5, flag6);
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
      public static final RightClickItemDungeonNode.Serializer INSTANCE = new RightClickItemDungeonNode.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, RightClickItemDungeonNode rightClickItemDungeonNode) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         RightClickItemDungeonNode.writeSelfAlt(rightClickItemDungeonNode, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final RightClickItemDungeonNode deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         boolean matched = false;
         BlockPos pos2 = null;
         int index = 0;
         boolean matched2 = false;
         int index2 = 0;
         boolean matched3 = false;
         boolean matched4 = false;
         boolean matched5 = false;
         boolean matched6 = false;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 1);
            idx |= 2;
            pos2 = (BlockPos)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, BlockPosSerializer.INSTANCE, pos2);
            idx |= 4;
            index = compositeDecoder.decodeIntElement(serialDescriptor, 3);
            idx |= 8;
            matched2 = compositeDecoder.decodeBooleanElement(serialDescriptor, 4);
            idx |= 16;
            index2 = compositeDecoder.decodeIntElement(serialDescriptor, 5);
            idx |= 32;
            matched3 = compositeDecoder.decodeBooleanElement(serialDescriptor, 6);
            idx |= 64;
            matched4 = compositeDecoder.decodeBooleanElement(serialDescriptor, 7);
            idx |= 128;
            matched5 = compositeDecoder.decodeBooleanElement(serialDescriptor, 8);
            idx |= 256;
            matched6 = compositeDecoder.decodeBooleanElement(serialDescriptor, 9);
            idx |= 512;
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
                     matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  case 2:
                     pos2 = (BlockPos)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, BlockPosSerializer.INSTANCE, pos2);
                     idx |= 4;
                     break;
                  case 3:
                     index = compositeDecoder.decodeIntElement(serialDescriptor, 3);
                     idx |= 8;
                     break;
                  case 4:
                     matched2 = compositeDecoder.decodeBooleanElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  case 5:
                     index2 = compositeDecoder.decodeIntElement(serialDescriptor, 5);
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
                  case 9:
                     matched6 = compositeDecoder.decodeBooleanElement(serialDescriptor, 9);
                     idx |= 512;
                     break;
                  default:
                     throw new UnknownFieldException(index3);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new RightClickItemDungeonNode(idx, str, matched, pos2, index, matched2, index2, matched3, matched4, matched5, matched6, null);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("RightClickItem", INSTANCE, 10);
         pluginGeneratedSerialDescriptor.addElement("itemName", false);
         pluginGeneratedSerialDescriptor.addElement("awaitSecret", true);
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
         this.serializeTyped(encoder, (RightClickItemDungeonNode)obj);
      }


      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{
            StringSerializer.INSTANCE,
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


   public RightClickItemDungeonNode(String str, boolean flag, BlockPos pos2, int idx, boolean flag2, int index, boolean flag3, boolean flag4) {
      this(str, flag, pos2, idx, flag2, index, flag3, flag4, false, false, 768, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
