package zip.nebula.client.util.pathfinding.engine;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import kotlin.text.Charsets;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.rotation.core.Rotation;

import net.minecraft.core.BlockPos;
public final class PathBinaryReader {
   public final ByteBuffer buffer;

   public final float getBinaryReader() {
      return this.buffer.getFloat();
   }

   public PathBinaryReader(byte[] byteVals) {
      this.buffer = ByteBuffer.wrap(byteVals).order(ByteOrder.LITTLE_ENDIAN);
   }

   public final boolean shouldBinaryReader() {
      return this.getBinaryReaderSafe() != 0;
   }

   public final Vec3 getPosition() {
      return new Vec3(this.getBinaryReaderCached(), this.getBinaryReaderCached(), this.getBinaryReaderCached());
   }

   public final int getBinaryReaderNow() {
      return this.buffer.getInt();
   }

   public final int getBinaryReaderSafe() {
      return this.buffer.get() & 0xFF;
   }

   public final int getBinaryReaderDirect() {
      return this.buffer.getInt();
   }

   public final String getText() {
      byte[] byteVals = new byte[this.getBinaryReaderFast()];
      this.buffer.get(byteVals);
      return new String(byteVals, Charsets.UTF_8);
   }

   public final boolean isBinaryReader() {
      return this.buffer.capacity() == 0;
   }

   public final int getBinaryReaderFast() {
      return this.buffer.getShort() & 65535;
   }

   public final BlockPos getBlockPos() {
      return new BlockPos(this.getBinaryReaderDirect(), this.getBinaryReaderDirect(), this.getBinaryReaderDirect());
   }

   public final Rotation getRotation() {
      return new Rotation(this.getBinaryReader(), this.getBinaryReader());
   }

   public final double getBinaryReaderCached() {
      return this.buffer.getDouble();
   }
}
