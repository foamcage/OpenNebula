package zip.nebula.client.feature.dungeonutils.secret;

import java.util.List;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SerialName;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import zip.nebula.client.util.io.BlockPosSerializer;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.dungeonutils.route.DungeonNode;
@Serializable
@SerialName("DungeonBreaker")
public final class DungeonBreakerDungeonNode extends DungeonNode {
   public List blocks;
   public boolean tunnel;
   public BlockPos pos;
   public int secretCounter;
   public boolean awaitBat;
   public int nextDelay;
   public boolean manual;
   public boolean chain;
   public boolean start;
   public boolean end;
   public static final Lazy[] childSerializers;

   @Override
   public void setSecretCounter(int secretCounter2) {
      this.secretCounter = secretCounter2;
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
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

   public static DungeonBreakerDungeonNode copyWithDefaults(
      DungeonBreakerDungeonNode dungeonBreakerDungeonNode,
      List list,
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
         list = dungeonBreakerDungeonNode.blocks;
      }

      if ((offset & 2) != 0) {
         flag = dungeonBreakerDungeonNode.tunnel;
      }

      if ((offset & 4) != 0) {
         pos2 = dungeonBreakerDungeonNode.pos;
      }

      if ((offset & 8) != 0) {
         idx = dungeonBreakerDungeonNode.secretCounter;
      }

      if ((offset & 16) != 0) {
         flag2 = dungeonBreakerDungeonNode.awaitBat;
      }

      if ((offset & 32) != 0) {
         index = dungeonBreakerDungeonNode.nextDelay;
      }

      if ((offset & 64) != 0) {
         flag3 = dungeonBreakerDungeonNode.manual;
      }

      if ((offset & 128) != 0) {
         flag4 = dungeonBreakerDungeonNode.chain;
      }

      if ((offset & 256) != 0) {
         flag5 = dungeonBreakerDungeonNode.start;
      }

      if ((offset & 512) != 0) {
         flag6 = dungeonBreakerDungeonNode.end;
      }

      return dungeonBreakerDungeonNode.copy(list, flag, pos2, idx, flag2, index, flag3, flag4, flag5, flag6);
   }

   public final boolean isTunnel() {
      return this.tunnel;
   }

   @Override
   public void setChain(boolean chain2) {
      this.chain = chain2;
   }

   @JvmStatic
   public static final void writeSelfAlt(DungeonBreakerDungeonNode dungeonBreakerDungeonNode, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      DungeonNode.writeSelf(dungeonBreakerDungeonNode, compositeEncoder, serialDescriptor);
      Lazy[] lazys = childSerializers;
      compositeEncoder.encodeSerializableElement(serialDescriptor, 0, (SerializationStrategy)lazys[0].getValue(), dungeonBreakerDungeonNode.blocks);
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (dungeonBreakerDungeonNode.tunnel)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 1, dungeonBreakerDungeonNode.tunnel);
      }

      compositeEncoder.encodeSerializableElement(serialDescriptor, 2, BlockPosSerializer.INSTANCE, dungeonBreakerDungeonNode.getPos());
      compositeEncoder.encodeIntElement(serialDescriptor, 3, dungeonBreakerDungeonNode.getSecretCounter());
      compositeEncoder.encodeBooleanElement(serialDescriptor, 4, dungeonBreakerDungeonNode.isAwaitBat());
      compositeEncoder.encodeIntElement(serialDescriptor, 5, dungeonBreakerDungeonNode.getNextDelay());
      compositeEncoder.encodeBooleanElement(serialDescriptor, 6, dungeonBreakerDungeonNode.isManual());
      compositeEncoder.encodeBooleanElement(serialDescriptor, 7, dungeonBreakerDungeonNode.isChain());
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 8)) || (dungeonBreakerDungeonNode.isStart())) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 8, dungeonBreakerDungeonNode.isStart());
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 9)) || (dungeonBreakerDungeonNode.isEnd())) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 9, dungeonBreakerDungeonNode.isEnd());
      }
   }

   @Override
   public boolean isChain() {
      return this.chain;
   }

   public final DungeonBreakerDungeonNode copy(
      List list, boolean flag, BlockPos pos2, int idx, boolean flag2, int index, boolean flag3, boolean flag4, boolean flag5, boolean flag6
   ) {
      return new DungeonBreakerDungeonNode(list, flag, pos2, idx, flag2, index, flag3, flag4, flag5, flag6);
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

   public static final KSerializer createSerializerAlt() {
      return new ArrayListSerializer(BlockPosSerializer.INSTANCE);
   }

   public DungeonBreakerDungeonNode(
      int idx,
      List blocks2,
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
         PluginExceptionsKt.throwMissingFieldException(idx, 253, DungeonBreakerDungeonNode.Serializer.INSTANCE.getDescriptor());
      }

      super(idx, serializationMarker);
      this.blocks = blocks2;
      if ((idx & 2) == 0) {
         this.tunnel = false;
      } else {
         this.tunnel = flag;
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

   public DungeonBreakerDungeonNode(
      List list,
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

      this(list, flag, pos2, idx, flag2, index, flag3, flag4, flag5, flag6);
   }

   public DungeonBreakerDungeonNode(
      List blocks2, boolean tunnel2, BlockPos pos2, int secretCounter2, boolean awaitBat2, int nextDelay2, boolean manual2, boolean chain2, boolean start2, boolean end2
   ) {
      super(null);
      this.blocks = blocks2;
      this.tunnel = tunnel2;
      this.pos = pos2;
      this.secretCounter = secretCounter2;
      this.awaitBat = awaitBat2;
      this.nextDelay = nextDelay2;
      this.manual = manual2;
      this.chain = chain2;
      this.start = start2;
      this.end = end2;
   }

   static {
      Lazy[] lazys = new Lazy[]{
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) DungeonBreakerDungeonNode::createSerializerAlt)), null, null, null, null, null, null, null, null, null
      };
      childSerializers = lazys;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof DungeonBreakerDungeonNode)) {
         return false;
      } else {
         DungeonBreakerDungeonNode dungeonBreakerDungeonNode = (DungeonBreakerDungeonNode)other;
         if (!Objects.equals(this.blocks, dungeonBreakerDungeonNode.blocks)) {
            return false;
         } else if (this.tunnel != dungeonBreakerDungeonNode.tunnel) {
            return false;
         } else if (!Objects.equals(this.pos, dungeonBreakerDungeonNode.pos)) {
            return false;
         } else if (this.secretCounter != dungeonBreakerDungeonNode.secretCounter) {
            return false;
         } else if (this.awaitBat != dungeonBreakerDungeonNode.awaitBat) {
            return false;
         } else if (this.nextDelay != dungeonBreakerDungeonNode.nextDelay) {
            return false;
         } else if (this.manual != dungeonBreakerDungeonNode.manual) {
            return false;
         } else if (this.chain != dungeonBreakerDungeonNode.chain) {
            return false;
         } else {
            return !(this.start != dungeonBreakerDungeonNode.start) && (this.end == dungeonBreakerDungeonNode.end);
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
      boolean tunnel2 = this.tunnel;
      List blocks2 = this.blocks;
      return "DungeonBreakerDungeonNode(blocks="
         + blocks2
         + ", tunnel="
         + tunnel2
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
      int idx = this.blocks.hashCode();
      idx = idx * 31 + Boolean.hashCode(this.tunnel);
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

   @Override
   public boolean isEnd() {
      return this.end;
   }

   public final List getBlocks() {
      return this.blocks;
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
      public static final DungeonBreakerDungeonNode.Serializer INSTANCE = new DungeonBreakerDungeonNode.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, DungeonBreakerDungeonNode dungeonBreakerDungeonNode) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         DungeonBreakerDungeonNode.writeSelfAlt(dungeonBreakerDungeonNode, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final DungeonBreakerDungeonNode deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         List list = null;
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
         Lazy[] childSerializers2 = DungeonBreakerDungeonNode.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)childSerializers2[0].getValue(), list);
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
                     list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)childSerializers2[0].getValue(), list);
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
         return new DungeonBreakerDungeonNode(idx, list, matched, pos2, index, matched2, index2, matched3, matched4, matched5, matched6, null);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("DungeonBreaker", INSTANCE, 10);
         pluginGeneratedSerialDescriptor.addElement("blocks", false);
         pluginGeneratedSerialDescriptor.addElement("tunnel", true);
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
         this.serializeTyped(encoder, (DungeonBreakerDungeonNode)obj);
      }


      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = DungeonBreakerDungeonNode.getChildSerializers();
         return new KSerializer[]{
            (KSerializer)childSerializers2[0].getValue(),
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

}
