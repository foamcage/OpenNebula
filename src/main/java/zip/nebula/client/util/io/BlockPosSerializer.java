package zip.nebula.client.util.io;

import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SerializationException;
import kotlinx.serialization.descriptors.ClassSerialDescriptorBuilder;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.descriptors.SerialDescriptorsKt;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.IntSerializer;
import zip.nebula.client.util.math.CooldownTimer;

import net.minecraft.core.BlockPos;
public final class BlockPosSerializer implements KSerializer {
   public static final BlockPosSerializer INSTANCE = new BlockPosSerializer();
   public static final SerialDescriptor DESCRIPTOR = SerialDescriptorsKt.buildClassSerialDescriptor(
      "BlockPos", new SerialDescriptor[0], ((kotlin.jvm.functions.Function1) classSerialDescriptorBuilder -> BlockPosSerializer.buildDescriptor((kotlinx.serialization.descriptors.ClassSerialDescriptorBuilder) classSerialDescriptorBuilder))
   );

   public BlockPos deserializeBlockPos(Decoder decoder) {
      SerialDescriptor descriptor = this.getDescriptor();
      CompositeDecoder compositeDecoder = decoder.beginStructure(descriptor);
      CompositeDecoder compositeDecoder2 = compositeDecoder;
      Integer intVal = null;
      Integer intVal2 = null;
      Integer intVal3 = null;

      while (true) {
         int idx = compositeDecoder2.decodeElementIndex(INSTANCE.getDescriptor());
         switch (idx) {
            case -1:
               if (intVal != null && intVal2 != null && intVal3 != null) {
                  BlockPos pos = new BlockPos(intVal, intVal2, intVal3);
                  compositeDecoder.endStructure(descriptor);
                  return pos;
               }

               throw new SerializationException("None of the elements must be null: x=" + intVal + ", y=" + intVal2 + ", z=" + intVal3);
            case 0:
               intVal = compositeDecoder2.decodeIntElement(INSTANCE.getDescriptor(), 0);
               break;
            case 1:
               intVal2 = compositeDecoder2.decodeIntElement(INSTANCE.getDescriptor(), 1);
               break;
            case 2:
               intVal3 = compositeDecoder2.decodeIntElement(INSTANCE.getDescriptor(), 2);
               break;
            default:
               throw new SerializationException("Unexpected index " + idx);
         }
      }
   }

   @Override
   public SerialDescriptor getDescriptor() {
      return DESCRIPTOR;
   }

   @Override
   public Object deserialize(Decoder decoder) {
      return this.deserializeBlockPos(decoder);
   }

   @Override
   public void serialize(Encoder encoder, Object obj) {
      this.serializeBlockPos(encoder, (BlockPos)obj);
   }

   public void serializeBlockPos(Encoder encoder, BlockPos pos) {
      SerialDescriptor descriptor = this.getDescriptor();
      CompositeEncoder compositeEncoder = encoder.beginStructure(descriptor);
      compositeEncoder.encodeIntElement(INSTANCE.getDescriptor(), 0, pos.getX());
      compositeEncoder.encodeIntElement(INSTANCE.getDescriptor(), 1, pos.getY());
      compositeEncoder.encodeIntElement(INSTANCE.getDescriptor(), 2, pos.getZ());
      compositeEncoder.endStructure(descriptor);
   }

   public static final Unit buildDescriptor(ClassSerialDescriptorBuilder classSerialDescriptorBuilder) {
      String str = "x";
      List list = CollectionsKt.emptyList();
      boolean flag = false;
      SerialDescriptor descriptor = IntSerializer.INSTANCE.getDescriptor();
      classSerialDescriptorBuilder.element(str, descriptor, list, flag);
      str = "y";
      list = CollectionsKt.emptyList();
      flag = false;
      descriptor = IntSerializer.INSTANCE.getDescriptor();
      classSerialDescriptorBuilder.element(str, descriptor, list, flag);
      str = "z";
      list = CollectionsKt.emptyList();
      flag = false;
      descriptor = IntSerializer.INSTANCE.getDescriptor();
      classSerialDescriptorBuilder.element(str, descriptor, list, flag);
      return Unit.INSTANCE;
   }
}
