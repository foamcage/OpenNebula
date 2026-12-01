package zip.nebula.client.util.io;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import kotlin.text.Charsets;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
public final class BinaryCodec {



   public static final short readShort(ByteBuffer byteBuffer) {
      return byteBuffer.getShort();
   }

   public static final long readLong(ByteBuffer byteBuffer) {
      return byteBuffer.getLong();
   }

   public static final double readDouble(ByteBuffer byteBuffer) {
      return byteBuffer.getDouble();
   }

   public static final boolean readBoolean(ByteBuffer byteBuffer) {
      return byteBuffer.get() == 1;
   }


   public static final void writeInt(ByteArrayOutputStream byteArrayOutputStream, int idx) {
      try {
      ByteBuffer byteBuffer = ByteBuffer.allocate(4).order(ByteOrder.BIG_ENDIAN);
      byteBuffer.putInt(idx);
      byteArrayOutputStream.write(byteBuffer.array());
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   public static final void writeDouble(ByteArrayOutputStream byteArrayOutputStream, double doubleVal) {
      try {
      ByteBuffer byteBuffer = ByteBuffer.allocate(8).order(ByteOrder.BIG_ENDIAN);
      byteBuffer.putDouble(doubleVal);
      byteArrayOutputStream.write(byteBuffer.array());
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   public static final void writeLong(ByteArrayOutputStream byteArrayOutputStream, long longVal) {
      try {
      ByteBuffer byteBuffer = ByteBuffer.allocate(8).order(ByteOrder.BIG_ENDIAN);
      byteBuffer.putLong(longVal);
      byteArrayOutputStream.write(byteBuffer.array());
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   public static final void writeString(ByteArrayOutputStream byteArrayOutputStream, String str) {
      try {
      byte[] bytes = str.getBytes(Charsets.UTF_8);
      writeInt(byteArrayOutputStream, bytes.length);
      byteArrayOutputStream.write(bytes);
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   public static final int readInt(ByteBuffer byteBuffer) {
      return byteBuffer.getInt();
   }

   public static final void writeBoolean(ByteArrayOutputStream byteArrayOutputStream, boolean flag) {
      byteArrayOutputStream.write(flag ? 1 : 0);
   }

   public static final String readString(ByteBuffer byteBuffer) {
      int intVal = byteBuffer.getInt();
      byte[] byteVals = new byte[intVal];
      byteBuffer.get(byteVals);
      return new String(byteVals, Charsets.UTF_8);
   }

   static {
   }

   public static final void writeShort(ByteArrayOutputStream byteArrayOutputStream, short shortVal) {
      try {
      ByteBuffer byteBuffer = ByteBuffer.allocate(2).order(ByteOrder.BIG_ENDIAN);
      byteBuffer.putShort(shortVal);
      byteArrayOutputStream.write(byteBuffer.array());
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }
}
