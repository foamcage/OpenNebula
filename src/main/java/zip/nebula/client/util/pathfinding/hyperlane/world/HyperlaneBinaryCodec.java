package zip.nebula.client.util.pathfinding.hyperlane.world;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.rotation.core.Rotation;

public final class HyperlaneBinaryCodec {
    public static final byte[] ERROR_RESPONSE = new byte[] { -1 };
    public static final byte[] EMPTY_RESPONSE = new byte[0];

    private HyperlaneBinaryCodec() {
    }

    public static final class Reader {
        private final ByteBuffer buf;

        public Reader(byte[] bytes) {
            byte[] safe = bytes != null ? bytes : EMPTY_RESPONSE;
            this.buf = ByteBuffer.wrap(safe).order(ByteOrder.LITTLE_ENDIAN);
        }

        public int remaining() {
            return this.buf.remaining();
        }

        public boolean hasRemaining(int count) {
            return count >= 0 && this.buf.remaining() >= count;
        }

        public int position() {
            return this.buf.position();
        }

        public int readU8() {
            if (this.buf.remaining() < 1) {
                throw new IllegalArgumentException("Unexpected EOF reading u8");
            }
            return this.buf.get() & 0xFF;
        }

        public boolean readBool() {
            return readU8() != 0;
        }

        public int readU16() {
            if (this.buf.remaining() < 2) {
                throw new IllegalArgumentException("Unexpected EOF reading u16");
            }
            return this.buf.getShort() & 0xFFFF;
        }

        public short readI16() {
            if (this.buf.remaining() < 2) {
                throw new IllegalArgumentException("Unexpected EOF reading i16");
            }
            return this.buf.getShort();
        }

        public int readI32() {
            if (this.buf.remaining() < 4) {
                throw new IllegalArgumentException("Unexpected EOF reading i32");
            }
            return this.buf.getInt();
        }

        public long readI64() {
            if (this.buf.remaining() < 8) {
                throw new IllegalArgumentException("Unexpected EOF reading i64");
            }
            return this.buf.getLong();
        }

        public float readF32() {
            if (this.buf.remaining() < 4) {
                throw new IllegalArgumentException("Unexpected EOF reading f32");
            }
            return this.buf.getFloat();
        }

        public float readFiniteF32() {
            float v = readF32();
            if (!Float.isFinite(v)) {
                throw new IllegalArgumentException("Non-finite f32 in opcode payload");
            }
            return v;
        }

        public double readF64() {
            if (this.buf.remaining() < 8) {
                throw new IllegalArgumentException("Unexpected EOF reading f64");
            }
            return this.buf.getDouble();
        }

        public double readFiniteF64() {
            double v = readF64();
            if (!Double.isFinite(v)) {
                throw new IllegalArgumentException("Non-finite f64 in opcode payload");
            }
            return v;
        }

        public String readUtf8() {
            int len = readU16();
            if (this.buf.remaining() < len) {
                throw new IllegalArgumentException("Unexpected EOF reading UTF-8 string of length " + len);
            }
            byte[] data = new byte[len];
            this.buf.get(data);
            return new String(data, StandardCharsets.UTF_8);
        }

        public BlockPos readBlockPos() {
            int x = readI32();
            int y = readI32();
            int z = readI32();
            return new BlockPos(x, y, z);
        }

        public Vec3 readFiniteVec3() {
            double x = readFiniteF64();
            double y = readFiniteF64();
            double z = readFiniteF64();
            return new Vec3(x, y, z);
        }

        public Rotation readFiniteRotation() {
            float yaw = readFiniteF32();
            float pitch = readFiniteF32();
            return new Rotation(yaw, pitch);
        }

        public byte[] readBytes(int len) {
            if (len < 0 || this.buf.remaining() < len) {
                throw new IllegalArgumentException("Unexpected EOF reading byte[" + len + "]");
            }
            byte[] out = new byte[len];
            this.buf.get(out);
            return out;
        }
    }

    public static final class Writer {
        private ByteBuffer buf;

        public Writer(int initialCapacity) {
            int cap = Math.max(16, initialCapacity);
            this.buf = ByteBuffer.allocate(cap).order(ByteOrder.LITTLE_ENDIAN);
        }

        private void ensureCapacity(int needed) {
            if (this.buf.remaining() >= needed) {
                return;
            }
            int pos = this.buf.position();
            int newCap = Math.max(16, this.buf.capacity() * 2);
            while (newCap - pos < needed) {
                newCap *= 2;
            }
            ByteBuffer next = ByteBuffer.allocate(newCap).order(ByteOrder.LITTLE_ENDIAN);
            this.buf.flip();
            next.put(this.buf);
            this.buf = next;
        }

        public Writer writeU8(int value) {
            ensureCapacity(1);
            this.buf.put((byte) (value & 0xFF));
            return this;
        }

        public Writer writeBool(boolean value) {
            return writeU8(value ? 1 : 0);
        }

        public Writer writeU16(int value) {
            ensureCapacity(2);
            this.buf.putShort((short) (value & 0xFFFF));
            return this;
        }

        public Writer writeI16(short value) {
            ensureCapacity(2);
            this.buf.putShort(value);
            return this;
        }

        public Writer writeI32(int value) {
            ensureCapacity(4);
            this.buf.putInt(value);
            return this;
        }

        public Writer writeI64(long value) {
            ensureCapacity(8);
            this.buf.putLong(value);
            return this;
        }

        public Writer writeF32(float value) {
            ensureCapacity(4);
            this.buf.putFloat(value);
            return this;
        }

        public Writer writeF64(double value) {
            ensureCapacity(8);
            this.buf.putDouble(value);
            return this;
        }

        public Writer writeUtf8(String value) {
            String safe = value != null ? value : "";
            byte[] bytes = safe.getBytes(StandardCharsets.UTF_8);
            int len = Math.min(bytes.length, 0xFFFF);
            writeU16(len);
            ensureCapacity(len);
            this.buf.put(bytes, 0, len);
            return this;
        }

        public Writer writeBlockPos(BlockPos pos) {
            return writeI32(pos.getX()).writeI32(pos.getY()).writeI32(pos.getZ());
        }

        public Writer writeVec3(Vec3 vec) {
            return writeF64(vec.x).writeF64(vec.y).writeF64(vec.z);
        }

        public Writer writeRotation(Rotation rot) {
            return writeF32(rot.getYaw()).writeF32(rot.getPitch());
        }

        public Writer writeBytes(byte[] bytes) {
            if (bytes != null && bytes.length > 0) {
                ensureCapacity(bytes.length);
                this.buf.put(bytes);
            }
            return this;
        }

        public int size() {
            return this.buf.position();
        }

        public byte[] toByteArray() {
            return Arrays.copyOf(this.buf.array(), this.buf.position());
        }
    }
}
