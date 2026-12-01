package zip.nebula.client.network.packet;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import kotlin.text.Charsets;
import zip.nebula.client.util.io.BinaryCodec;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
public final class BinaryPacketCodec {

   public static final ByteBuffer resolveByteBuffer(byte[] byteVals) {
      return ByteBuffer.wrap(byteVals).order(ByteOrder.BIG_ENDIAN);
   }

   public static final void sendByteArrayOutputStream(ByteArrayOutputStream byteArrayOutputStream, byte[] byteVals) {
      try {
      BinaryCodec.writeInt(byteArrayOutputStream, byteVals.length);
      byteArrayOutputStream.write(byteVals);
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   public static final byte[] resolveFlagByte(ByteBuffer byteBuffer) {
      int intVal = byteBuffer.getInt();
      if (!(0 <= intVal) || (intVal > byteBuffer.remaining())) {
         String str = "Invalid length " + intVal;
         throw new IllegalArgumentException(str.toString());
      } else {
         byte[] byteVals = new byte[intVal];
         byteBuffer.get(byteVals);
         return byteVals;
      }
   }

   public static final String createText(ByteBuffer byteBuffer) {
      return new String(resolveFlagByte(byteBuffer), Charsets.UTF_8);
   }

   public static final void processByteArrayOutputStream(ByteArrayOutputStream byteArrayOutputStream, List list) {
      BinaryCodec.writeInt(byteArrayOutputStream, list.size());
      Iterable iterable = list;

      for (Object item : iterable) {
         String str = (String)item;
         BinaryCodec.writeString(byteArrayOutputStream, str);
      }
   }

   public static final List resolveItems(ByteBuffer byteBuffer) {
      int idx = resolveCount(byteBuffer);
      ArrayList list = new ArrayList(idx);

      for (int i = 0; i < idx; i++) {
         list.add(createText(byteBuffer));
      }

      return list;
   }

   public static final int resolveCount(ByteBuffer byteBuffer) {
      int intVal = byteBuffer.getInt();
      if (!(0 <= intVal) || (intVal > byteBuffer.remaining() / 4)) {
         String str = "Invalid count " + intVal;
         throw new IllegalArgumentException(str.toString());
      } else {
         return intVal;
      }
   }



   static {
   }
}
