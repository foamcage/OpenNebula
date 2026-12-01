package zip.nebula.client.feature.dungeonutils.route;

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
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import zip.nebula.client.util.io.BlockPosSerializer;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.dungeonutils.qol.WalkDirection;
@Serializable
@SerialName("Walk")
public final class WalkDungeonNode extends DungeonNode {
   public WalkDirection direction;
   public double distance;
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

   @JvmStatic
   public static final void writeSelfAlt(WalkDungeonNode walkDungeonNode, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      DungeonNode.writeSelf(walkDungeonNode, compositeEncoder, serialDescriptor);
      Lazy[] lazys = childSerializers;
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (walkDungeonNode.direction != WalkDirection.Forward)) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 0, (SerializationStrategy)lazys[0].getValue(), walkDungeonNode.direction);
      }

      compositeEncoder.encodeDoubleElement(serialDescriptor, 1, walkDungeonNode.distance);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 2, BlockPosSerializer.INSTANCE, walkDungeonNode.getPos());
      compositeEncoder.encodeIntElement(serialDescriptor, 3, walkDungeonNode.getSecretCounter());
      compositeEncoder.encodeBooleanElement(serialDescriptor, 4, walkDungeonNode.isAwaitBat());
      compositeEncoder.encodeIntElement(serialDescriptor, 5, walkDungeonNode.getNextDelay());
      compositeEncoder.encodeBooleanElement(serialDescriptor, 6, walkDungeonNode.isManual());
      compositeEncoder.encodeBooleanElement(serialDescriptor, 7, walkDungeonNode.isChain());
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 8)) || (walkDungeonNode.isStart())) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 8, walkDungeonNode.isStart());
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 9)) || (walkDungeonNode.isEnd())) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 9, walkDungeonNode.isEnd());
      }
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

   public final double getDistance() {
      return this.distance;
   }

   @Override
   public void setChain(boolean chain2) {
      this.chain = chain2;
   }

   @Override
   public boolean isChain() {
      return this.chain;
   }

   public static WalkDungeonNode copyWithDefaults(
      WalkDungeonNode walkDungeonNode,
      WalkDirection walkDirection,
      double doubleVal,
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
         walkDirection = walkDungeonNode.direction;
      }

      if ((offset & 2) != 0) {
         doubleVal = walkDungeonNode.distance;
      }

      if ((offset & 4) != 0) {
         pos2 = walkDungeonNode.pos;
      }

      if ((offset & 8) != 0) {
         idx = walkDungeonNode.secretCounter;
      }

      if ((offset & 16) != 0) {
         flag = walkDungeonNode.awaitBat;
      }

      if ((offset & 32) != 0) {
         index = walkDungeonNode.nextDelay;
      }

      if ((offset & 64) != 0) {
         flag2 = walkDungeonNode.manual;
      }

      if ((offset & 128) != 0) {
         flag3 = walkDungeonNode.chain;
      }

      if ((offset & 256) != 0) {
         flag4 = walkDungeonNode.start;
      }

      if ((offset & 512) != 0) {
         flag5 = walkDungeonNode.end;
      }

      return walkDungeonNode.copy(walkDirection, doubleVal, pos2, idx, flag, index, flag2, flag3, flag4, flag5);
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

   public WalkDungeonNode(
      int idx,
      WalkDirection walkDirection,
      double distance2,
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
      if (254 != (254 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 254, WalkDungeonNode.Serializer.INSTANCE.getDescriptor());
      }

      super(idx, serializationMarker);
      if ((idx & 1) == 0) {
         this.direction = WalkDirection.Forward;
      } else {
         this.direction = walkDirection;
      }

      this.distance = distance2;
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

   public WalkDungeonNode(
      WalkDirection direction2,
      double distance2,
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
      this.direction = direction2;
      this.distance = distance2;
      this.pos = pos2;
      this.secretCounter = secretCounter2;
      this.awaitBat = awaitBat2;
      this.nextDelay = nextDelay2;
      this.manual = manual2;
      this.chain = chain2;
      this.start = start2;
      this.end = end2;
   }

   public WalkDungeonNode(
      WalkDirection walkDirection,
      double doubleVal,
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
      if ((offset & 1) != 0) {
         walkDirection = WalkDirection.Forward;
      }

      if ((offset & 256) != 0) {
         flag4 = false;
      }

      if ((offset & 512) != 0) {
         flag5 = false;
      }

      this(walkDirection, doubleVal, pos2, idx, flag, index, flag2, flag3, flag4, flag5);
   }

   static {
      Lazy[] lazys = new Lazy[]{
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) WalkDungeonNode::createSerializerAlt)), null, null, null, null, null, null, null, null, null
      };
      childSerializers = lazys;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof WalkDungeonNode)) {
         return false;
      } else {
         WalkDungeonNode walkDungeonNode = (WalkDungeonNode)other;
         if (this.direction != walkDungeonNode.direction) {
            return false;
         } else if (Double.compare(this.distance, walkDungeonNode.distance) != 0) {
            return false;
         } else if (!Objects.equals(this.pos, walkDungeonNode.pos)) {
            return false;
         } else if (this.secretCounter != walkDungeonNode.secretCounter) {
            return false;
         } else if (this.awaitBat != walkDungeonNode.awaitBat) {
            return false;
         } else if (this.nextDelay != walkDungeonNode.nextDelay) {
            return false;
         } else if (this.manual != walkDungeonNode.manual) {
            return false;
         } else if (this.chain != walkDungeonNode.chain) {
            return false;
         } else {
            return !(this.start != walkDungeonNode.start) && (this.end == walkDungeonNode.end);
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
      double distance2 = this.distance;
      WalkDirection direction2 = this.direction;
      return "WalkDungeonNode(direction="
         + direction2
         + ", distance="
         + distance2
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
      int idx = this.direction.hashCode();
      idx = idx * 31 + Double.hashCode(this.distance);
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

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   @Override
   public void setAwaitBat(boolean awaitBat2) {
      this.awaitBat = awaitBat2;
   }

   public final WalkDungeonNode copy(
      WalkDirection walkDirection,
      double doubleVal,
      BlockPos pos2,
      int idx,
      boolean flag,
      int index,
      boolean flag2,
      boolean flag3,
      boolean flag4,
      boolean flag5
   ) {
      return new WalkDungeonNode(walkDirection, doubleVal, pos2, idx, flag, index, flag2, flag3, flag4, flag5);
   }

   @Override
   public void setNextDelay(int nextDelay2) {
      this.nextDelay = nextDelay2;
   }

   public final WalkDirection getDirection() {
      return this.direction;
   }

   @Override
   public boolean isEnd() {
      return this.end;
   }

   public static final KSerializer createSerializerAlt() {
      return WalkDirection.Companion.createSerializer();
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
      public static final WalkDungeonNode.Serializer INSTANCE = new WalkDungeonNode.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final WalkDungeonNode deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         WalkDirection walkDirection = null;
         double value = 0.0;
         BlockPos pos2 = null;
         int index = 0;
         boolean matched = false;
         int index2 = 0;
         boolean matched2 = false;
         boolean matched3 = false;
         boolean matched4 = false;
         boolean matched5 = false;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = WalkDungeonNode.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            walkDirection = (WalkDirection)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)childSerializers2[0].getValue(), walkDirection);
            idx |= 1;
            value = compositeDecoder.decodeDoubleElement(serialDescriptor, 1);
            idx |= 2;
            pos2 = (BlockPos)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, BlockPosSerializer.INSTANCE, pos2);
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
                     walkDirection = (WalkDirection)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)childSerializers2[0].getValue(), walkDirection);
                     idx |= 1;
                     break;
                  case 1:
                     value = compositeDecoder.decodeDoubleElement(serialDescriptor, 1);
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
         return new WalkDungeonNode(idx, walkDirection, value, pos2, index, matched, index2, matched2, matched3, matched4, matched5, null);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("Walk", INSTANCE, 10);
         pluginGeneratedSerialDescriptor.addElement("direction", true);
         pluginGeneratedSerialDescriptor.addElement("distance", false);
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
         this.serializeTyped(encoder, (WalkDungeonNode)obj);
      }

      public final void serializeTyped(Encoder encoder, WalkDungeonNode walkDungeonNode) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         WalkDungeonNode.writeSelfAlt(walkDungeonNode, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }


      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = WalkDungeonNode.getChildSerializers();
         return new KSerializer[]{
            (KSerializer)childSerializers2[0].getValue(),
            DoubleSerializer.INSTANCE,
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


   public WalkDungeonNode(WalkDirection walkDirection, double doubleVal, BlockPos pos2, int idx, boolean flag, int index, boolean flag2, boolean flag3) {
      this(walkDirection, doubleVal, pos2, idx, flag, index, flag2, flag3, false, false, 768, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
