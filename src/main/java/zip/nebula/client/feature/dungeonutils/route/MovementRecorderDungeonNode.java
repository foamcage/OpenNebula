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
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.feature.routes.engine.MovementRecordingCodec;
import zip.nebula.client.util.io.BlockPosSerializer;
import zip.nebula.client.util.rotation.core.Rotation;
import net.minecraft.core.BlockPos;
@Serializable
@SerialName("MovementRecorder")
public final class MovementRecorderDungeonNode extends DungeonNode {
   public boolean recordRotation;
   public Rotation startRotation;
   public String recording;
   public BlockPos pos;
   public int secretCounter;
   public boolean awaitBat;
   public int nextDelay;
   public boolean manual;
   public boolean chain;
   public boolean start;
   public boolean end;
   public String text;
   public MovementRecordingCodec.RecordingData entry;

   public static MovementRecorderDungeonNode copyWithDefaults(
      MovementRecorderDungeonNode movementRecorderDungeonNode,
      boolean flag,
      Rotation rotation,
      String str,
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
         flag = movementRecorderDungeonNode.recordRotation;
      }

      if ((offset & 2) != 0) {
         rotation = movementRecorderDungeonNode.startRotation;
      }

      if ((offset & 4) != 0) {
         str = movementRecorderDungeonNode.recording;
      }

      if ((offset & 8) != 0) {
         pos2 = movementRecorderDungeonNode.pos;
      }

      if ((offset & 16) != 0) {
         idx = movementRecorderDungeonNode.secretCounter;
      }

      if ((offset & 32) != 0) {
         flag2 = movementRecorderDungeonNode.awaitBat;
      }

      if ((offset & 64) != 0) {
         index = movementRecorderDungeonNode.nextDelay;
      }

      if ((offset & 128) != 0) {
         flag3 = movementRecorderDungeonNode.manual;
      }

      if ((offset & 256) != 0) {
         flag4 = movementRecorderDungeonNode.chain;
      }

      if ((offset & 512) != 0) {
         flag5 = movementRecorderDungeonNode.start;
      }

      if ((offset & 1024) != 0) {
         flag6 = movementRecorderDungeonNode.end;
      }

      return movementRecorderDungeonNode.copy(flag, rotation, str, pos2, idx, flag2, index, flag3, flag4, flag5, flag6);
   }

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

   public final MovementRecorderDungeonNode copy(
      boolean flag,
      Rotation rotation,
      String str,
      BlockPos pos2,
      int idx,
      boolean flag2,
      int index,
      boolean flag3,
      boolean flag4,
      boolean flag5,
      boolean flag6
   ) {
      return new MovementRecorderDungeonNode(flag, rotation, str, pos2, idx, flag2, index, flag3, flag4, flag5, flag6);
   }

   @JvmStatic
   public static final void writeSelfAlt(MovementRecorderDungeonNode movementRecorderDungeonNode, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      DungeonNode.writeSelf(movementRecorderDungeonNode, compositeEncoder, serialDescriptor);
      compositeEncoder.encodeBooleanElement(serialDescriptor, 0, movementRecorderDungeonNode.recordRotation);
      compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 1, Rotation.Serializer.INSTANCE, movementRecorderDungeonNode.startRotation);
      compositeEncoder.encodeStringElement(serialDescriptor, 2, movementRecorderDungeonNode.recording);
      compositeEncoder.encodeSerializableElement(serialDescriptor, 3, BlockPosSerializer.INSTANCE, movementRecorderDungeonNode.getPos());
      compositeEncoder.encodeIntElement(serialDescriptor, 4, movementRecorderDungeonNode.getSecretCounter());
      compositeEncoder.encodeBooleanElement(serialDescriptor, 5, movementRecorderDungeonNode.isAwaitBat());
      compositeEncoder.encodeIntElement(serialDescriptor, 6, movementRecorderDungeonNode.getNextDelay());
      compositeEncoder.encodeBooleanElement(serialDescriptor, 7, movementRecorderDungeonNode.isManual());
      compositeEncoder.encodeBooleanElement(serialDescriptor, 8, movementRecorderDungeonNode.isChain());
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 9)) || (movementRecorderDungeonNode.isStart())) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 9, movementRecorderDungeonNode.isStart());
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 10)) || (movementRecorderDungeonNode.isEnd())) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 10, movementRecorderDungeonNode.isEnd());
      }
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

   public final Rotation getStartRotation() {
      return this.startRotation;
   }

   public final boolean isRecordRotation() {
      return this.recordRotation;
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

   public MovementRecorderDungeonNode(
      boolean recordRotation2,
      Rotation startRotation2,
      String recording2,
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
      this.recordRotation = recordRotation2;
      this.startRotation = startRotation2;
      this.recording = recording2;
      this.pos = pos2;
      this.secretCounter = secretCounter2;
      this.awaitBat = awaitBat2;
      this.nextDelay = nextDelay2;
      this.manual = manual2;
      this.chain = chain2;
      this.start = start2;
      this.end = end2;
   }

   public MovementRecorderDungeonNode(
      int idx,
      boolean recordRotation2,
      Rotation startRotation2,
      String recording2,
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
      if (511 != (511 & idx)) {
         PluginExceptionsKt.throwMissingFieldException(idx, 511, MovementRecorderDungeonNode.Serializer.INSTANCE.getDescriptor());
      }

      super(idx, serializationMarker);
      this.recordRotation = recordRotation2;
      this.startRotation = startRotation2;
      this.recording = recording2;
      this.pos = pos2;
      this.secretCounter = secretCounter2;
      this.awaitBat = awaitBat2;
      this.nextDelay = nextDelay2;
      this.manual = manual2;
      this.chain = chain2;
      if ((idx & 512) == 0) {
         this.start = false;
      } else {
         this.start = flag;
      }

      if ((idx & 1024) == 0) {
         this.end = false;
      } else {
         this.end = flag2;
      }

      this.text = null;
      this.entry = null;
   }

   public MovementRecorderDungeonNode(
      boolean flag,
      Rotation rotation,
      String str,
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
      if ((offset & 512) != 0) {
         flag5 = false;
      }

      if ((offset & 1024) != 0) {
         flag6 = false;
      }

      this(flag, rotation, str, pos2, idx, flag2, index, flag3, flag4, flag5, flag6);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof MovementRecorderDungeonNode)) {
         return false;
      } else {
         MovementRecorderDungeonNode movementRecorderDungeonNode = (MovementRecorderDungeonNode)other;
         if (this.recordRotation != movementRecorderDungeonNode.recordRotation) {
            return false;
         } else if (!Objects.equals(this.startRotation, movementRecorderDungeonNode.startRotation)) {
            return false;
         } else if (!Objects.equals(this.recording, movementRecorderDungeonNode.recording)) {
            return false;
         } else if (!Objects.equals(this.pos, movementRecorderDungeonNode.pos)) {
            return false;
         } else if (this.secretCounter != movementRecorderDungeonNode.secretCounter) {
            return false;
         } else if (this.awaitBat != movementRecorderDungeonNode.awaitBat) {
            return false;
         } else if (this.nextDelay != movementRecorderDungeonNode.nextDelay) {
            return false;
         } else if (this.manual != movementRecorderDungeonNode.manual) {
            return false;
         } else if (this.chain != movementRecorderDungeonNode.chain) {
            return false;
         } else {
            return !(this.start != movementRecorderDungeonNode.start) && (this.end == movementRecorderDungeonNode.end);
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
      String recording2 = this.recording;
      Rotation startRotation2 = this.startRotation;
      boolean recordRotation2 = this.recordRotation;
      return "MovementRecorderDungeonNode(recordRotation="
         + recordRotation2
         + ", startRotation="
         + startRotation2
         + ", recording="
         + recording2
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
      int idx = Boolean.hashCode(this.recordRotation);
      idx = idx * 31 + (this.startRotation == null ? 0 : this.startRotation.hashCode());
      idx = idx * 31 + this.recording.hashCode();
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

   public final MovementRecordingCodec.RecordingData getText() {
      if (!Objects.equals(this.text, this.recording) || this.entry == null) {
         this.entry = MovementRecordingCodec.INSTANCE.decodeRecording(this.recording);
         this.text = this.recording;
      }

      MovementRecordingCodec.RecordingData entry2 = this.entry;
      if (entry2.hasRotation() != this.recordRotation || this.startRotation != null != this.recordRotation) {
         String str = "Record movement again after changing Record Rotation.";
         throw new IllegalArgumentException(str.toString());
      } else {
         if (this.startRotation != null) {
            boolean flag;
            label62: {
               Rotation startRotation2 = this.startRotation;
               if (Math.abs(startRotation2.getYaw()) <= Float.MAX_VALUE && Math.abs(startRotation2.getPitch()) <= Float.MAX_VALUE) {
                  float pitch = startRotation2.getPitch();
                  if ((-90.0F <= pitch) && (pitch <= 90.0F)) {
                     flag = true;
                     break label62;
                  }
               }

               flag = false;
            }

            if (!flag) {
               String text2 = "Invalid starting rotation.";
               throw new IllegalArgumentException(text2.toString());
            }
         }

         return entry2;
      }
   }

   public final String getRecording() {
      return this.recording;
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
      public static final MovementRecorderDungeonNode.Serializer INSTANCE = new MovementRecorderDungeonNode.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor("MovementRecorder", INSTANCE, 11);
         pluginGeneratedSerialDescriptor.addElement("recordRotation", false);
         pluginGeneratedSerialDescriptor.addElement("startRotation", false);
         pluginGeneratedSerialDescriptor.addElement("recording", false);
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
         this.serializeTyped(encoder, (MovementRecorderDungeonNode)obj);
      }

      public final void serializeTyped(Encoder encoder, MovementRecorderDungeonNode movementRecorderDungeonNode) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         MovementRecorderDungeonNode.writeSelfAlt(movementRecorderDungeonNode, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final MovementRecorderDungeonNode deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         boolean matched = false;
         Rotation rotation = null;
         String str = null;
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
            matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 0);
            idx |= 1;
            rotation = (Rotation)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, Rotation.Serializer.INSTANCE, rotation);
            idx |= 2;
            str = compositeDecoder.decodeStringElement(serialDescriptor, 2);
            idx |= 4;
            pos2 = (BlockPos)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, BlockPosSerializer.INSTANCE, pos2);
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
                     matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     rotation = (Rotation)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, Rotation.Serializer.INSTANCE, rotation);
                     idx |= 2;
                     break;
                  case 2:
                     str = compositeDecoder.decodeStringElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  case 3:
                     pos2 = (BlockPos)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, BlockPosSerializer.INSTANCE, pos2);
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
         return new MovementRecorderDungeonNode(idx, matched, rotation, str, pos2, index, matched2, index2, matched3, matched4, matched5, matched6, null);
      }


      @Override
      public final KSerializer[] childSerializers() {
         return new KSerializer[]{
            BooleanSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(Rotation.Serializer.INSTANCE),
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


   public MovementRecorderDungeonNode(boolean flag, Rotation rotation, String str, BlockPos pos2, int idx, boolean flag2, int index, boolean flag3, boolean flag4) {
      this(flag, rotation, str, pos2, idx, flag2, index, flag3, flag4, false, false, 1536, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
