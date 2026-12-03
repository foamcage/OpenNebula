package zip.nebula.client.util.pathfinding.hyperlane.world;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class HyperlaneChunkStore {
    public static final class SectionData {
        private volatile boolean uniform;
        private volatile short uniformState;
        private volatile short[] states;

        private SectionData(short uniformState) {
            this.uniform = true;
            this.uniformState = uniformState;
            this.states = null;
        }

        private SectionData(short[] states) {
            short first = states[0];
            boolean allSame = true;
            for (int i = 1; i < 4096; i++) {
                if (states[i] != first) {
                    allSame = false;
                    break;
                }
            }
            if (allSame) {
                this.uniform = true;
                this.uniformState = first;
                this.states = null;
            } else {
                this.uniform = false;
                this.uniformState = 0;
                this.states = states;
            }
        }

        public static SectionData ofUniform(int stateId) {
            return new SectionData((short) (stateId & 0xFFFF));
        }

        public static SectionData ofArray(short[] raw4096) {
            return new SectionData(raw4096);
        }

        public int getStateId(int lx, int ly, int lz) {
            if (this.uniform) {
                return this.uniformState & 0xFFFF;
            }
            short[] arr = this.states;
            if (arr == null) {
                return this.uniformState & 0xFFFF;
            }
            int idx = ((ly & 0xF) << 8) | ((lz & 0xF) << 4) | (lx & 0xF);
            return arr[idx] & 0xFFFF;
        }

        public synchronized void setStateId(int lx, int ly, int lz, int stateId) {
            short next = (short) (stateId & 0xFFFF);
            int idx = ((ly & 0xF) << 8) | ((lz & 0xF) << 4) | (lx & 0xF);
            if (this.uniform) {
                if (this.uniformState == next) {
                    return;
                }
                short[] expanded = new short[4096];
                Arrays.fill(expanded, this.uniformState);
                expanded[idx] = next;
                this.states = expanded;
                this.uniform = false;
                return;
            }
            short[] arr = this.states;
            if (arr == null) {
                arr = new short[4096];
                Arrays.fill(arr, this.uniformState);
                this.states = arr;
                this.uniform = false;
            }
            arr[idx] = next;
        }

        public boolean isUniform() {
            return this.uniform;
        }

        public int getUniformStateId() {
            return this.uniformState & 0xFFFF;
        }

        public short[] copyStatesArray() {
            if (this.uniform) {
                short[] out = new short[4096];
                Arrays.fill(out, this.uniformState);
                return out;
            }
            short[] arr = this.states;
            return arr != null ? Arrays.copyOf(arr, 4096) : new short[4096];
        }
    }

    public static final class ChunkColumn {
        public final int chunkX;
        public final int chunkZ;
        private volatile int minSectionY;
        private volatile SectionData[] sections;
        private volatile Set<Long> blockedEntityPositions = Collections.emptySet();

        public ChunkColumn(int chunkX, int chunkZ, int minSectionY, SectionData[] sections) {
            this.chunkX = chunkX;
            this.chunkZ = chunkZ;
            this.minSectionY = minSectionY;
            this.sections = sections != null ? sections : new SectionData[0];
        }

        public int getMinSectionY() {
            return this.minSectionY;
        }

        public SectionData[] getSections() {
            return this.sections;
        }

        public SectionData getSection(int sectionY) {
            SectionData[] arr = this.sections;
            int idx = sectionY - this.minSectionY;
            return (idx >= 0 && idx < arr.length) ? arr[idx] : null;
        }

        public synchronized void replaceSections(int newMinSectionY, SectionData[] newSections) {
            this.minSectionY = newMinSectionY;
            this.sections = newSections;
        }

        public synchronized void setBlockState(int lx, int y, int lz, int stateId, int airStateId) {
            int secY = y >> 4;
            SectionData[] arr = this.sections;
            if (arr.length == 0) {
                this.minSectionY = secY;
                SectionData sec = SectionData.ofUniform(airStateId);
                sec.setStateId(lx, y & 0xF, lz, stateId);
                this.sections = new SectionData[]{sec};
                return;
            }
            arr = this.ensureSectionRange(secY, airStateId);
            int idx = secY - this.minSectionY;
            SectionData sec = arr[idx];
            if (sec == null) {
                sec = SectionData.ofUniform(airStateId);
                arr[idx] = sec;
            }
            sec.setStateId(lx, y & 0xF, lz, stateId);
        }

        private SectionData[] ensureSectionRange(int secY, int airStateId) {
            SectionData[] arr = this.sections;
            int minSec = this.minSectionY;
            if (secY < minSec) {
                int shift = minSec - secY;
                SectionData[] expanded = new SectionData[arr.length + shift];
                for (int i = 0; i < shift; i++) {
                    expanded[i] = SectionData.ofUniform(airStateId);
                }
                System.arraycopy(arr, 0, expanded, shift, arr.length);
                this.minSectionY = secY;
                this.sections = expanded;
                return expanded;
            }
            if (secY >= minSec + arr.length) {
                int newLen = (secY - minSec) + 1;
                SectionData[] expanded = Arrays.copyOf(arr, newLen);
                for (int i = arr.length; i < newLen; i++) {
                    expanded[i] = SectionData.ofUniform(airStateId);
                }
                this.sections = expanded;
                return expanded;
            }
            return arr;
        }

        public void setBlockedPositions(Set<Long> positions) {
            this.blockedEntityPositions = positions != null && !positions.isEmpty()
                ? Collections.unmodifiableSet(positions)
                : Collections.emptySet();
        }

        public boolean isEntityBlocked(int x, int y, int z) {
            Set<Long> set = this.blockedEntityPositions;
            return !set.isEmpty() && set.contains(BlockPos.asLong(x, y, z));
        }

        public Set<Long> getBlockedPositions() {
            return this.blockedEntityPositions;
        }
    }

    private final ConcurrentHashMap<Long, ChunkColumn> chunks = new ConcurrentHashMap<>();
    private final AtomicLong mutationVersion = new AtomicLong(1L);

    public void clearAll() {
        this.chunks.clear();
        this.mutationVersion.incrementAndGet();
    }

    public int getChunkCount() {
        return this.chunks.size();
    }

    public long getMutationVersion() {
        return this.mutationVersion.get();
    }

    public void bumpMutationVersion() {
        this.mutationVersion.incrementAndGet();
    }

    public List<ChunkColumn> snapshotAllChunks() {
        return new ArrayList<>(this.chunks.values());
    }

    public void putChunkColumn(ChunkColumn column) {
        long key = ChunkPos.pack(column.chunkX, column.chunkZ);
        ChunkColumn existing = this.chunks.get(key);
        if (existing != null) {
            existing.replaceSections(column.getMinSectionY(), column.getSections());
        } else {
            this.chunks.put(key, column);
        }
        this.mutationVersion.incrementAndGet();
    }

    public ChunkColumn getOrPopulateChunk(int chunkX, int chunkZ, int airStateId) {
        ChunkColumn col = this.chunks.get(ChunkPos.pack(chunkX, chunkZ));
        return col != null ? col : tryPopulateFromLiveLevel(chunkX, chunkZ, airStateId);
    }

    private ChunkColumn tryPopulateFromLiveLevel(int chunkX, int chunkZ, int airStateId) {
        try {
            ClientLevel level = MinecraftAccessor.getLevel();
            if (level == null) {
                return null;
            }
            LevelChunk liveChunk = level.getChunkSource().getChunk(chunkX, chunkZ, false);
            if (liveChunk == null) {
                return null;
            }
            LevelChunkSection[] liveSections = liveChunk.getSections();
            if (liveSections == null || liveSections.length == 0) {
                return null;
            }
            SectionData[] built = new SectionData[liveSections.length];
            for (int s = 0; s < liveSections.length; s++) {
                built[s] = captureLiveSection(liveSections[s], airStateId);
            }
            long key = ChunkPos.pack(chunkX, chunkZ);
            ChunkColumn created = new ChunkColumn(chunkX, chunkZ, liveChunk.getMinSectionY(), built);
            ChunkColumn prev = this.chunks.putIfAbsent(key, created);
            if (prev != null) {
                return prev;
            }
            this.mutationVersion.incrementAndGet();
            return created;
        } catch (RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Live chunk capture skipped for ({}, {})", chunkX, chunkZ, ex);
            return null;
        }
    }

    private static SectionData captureLiveSection(LevelChunkSection section, int airStateId) {
        if (section == null || section.hasOnlyAir()) {
            return SectionData.ofUniform(airStateId);
        }
        short[] raw = new short[4096];
        int idx = 0;
        for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    BlockState bs = section.getBlockState(x, y, z);
                    raw[idx++] = (short) (Block.getId(bs) & 0xFFFF);
                }
            }
        }
        return SectionData.ofArray(raw);
    }

    public int getBlockStateId(int x, int y, int z, int airStateId, int paletteSize) {
        ChunkColumn col = getOrPopulateChunk(x >> 4, z >> 4, airStateId);
        if (col == null) {
            return -1;
        }
        SectionData sec = col.getSection(y >> 4);
        if (sec == null) {
            return airStateId;
        }
        int id = sec.getStateId(x & 0xF, y & 0xF, z & 0xF);
        if (paletteSize > 0 && (id < 0 || id >= paletteSize)) {
            return airStateId;
        }
        return id;
    }

    public boolean isEntityBlocked(int x, int y, int z) {
        ChunkColumn col = this.chunks.get(ChunkPos.pack(x >> 4, z >> 4));
        return col != null && col.isEntityBlocked(x, y, z);
    }

    public boolean isChunkLoaded(int chunkX, int chunkZ, int airStateId) {
        return getOrPopulateChunk(chunkX, chunkZ, airStateId) != null;
    }

    public byte[] handleUploadChunkBatch(byte[] payload, int airStateId, int paletteSize) {
        HyperlaneBinaryCodec.Reader reader = new HyperlaneBinaryCodec.Reader(payload);
        int chunkCount = reader.readI32();
        if (chunkCount < 0 || chunkCount > 65536) {
            return HyperlaneBinaryCodec.ERROR_RESPONSE;
        }
        for (int c = 0; c < chunkCount; c++) {
            if (!this.readAndStoreUploadedChunk(reader, airStateId, paletteSize)) {
                return HyperlaneBinaryCodec.ERROR_RESPONSE;
            }
        }
        if (chunkCount > 0) {
            this.mutationVersion.incrementAndGet();
        }
        return HyperlaneBinaryCodec.EMPTY_RESPONSE;
    }

    private boolean readAndStoreUploadedChunk(HyperlaneBinaryCodec.Reader reader, int airStateId, int paletteSize) {
        int chunkX = reader.readI32();
        int chunkZ = reader.readI32();
        int minSectionY = reader.readI32();
        int sectionCount = reader.readU16();
        if (sectionCount > 128) {
            return false;
        }
        SectionData[] sections = new SectionData[sectionCount];
        for (int s = 0; s < sectionCount; s++) {
            SectionData decoded = readUploadedSection(reader, airStateId, paletteSize);
            if (decoded == null) {
                return false;
            }
            sections[s] = decoded;
        }
        long key = ChunkPos.pack(chunkX, chunkZ);
        ChunkColumn existing = this.chunks.get(key);
        if (existing != null) {
            existing.replaceSections(minSectionY, sections);
        } else {
            this.chunks.put(key, new ChunkColumn(chunkX, chunkZ, minSectionY, sections));
        }
        return true;
    }

    private static SectionData readUploadedSection(
        HyperlaneBinaryCodec.Reader reader,
        int airStateId,
        int paletteSize
    ) {
        int kind = reader.readU8();
        if (kind == 0) {
            int stateId = reader.readU16();
            if (paletteSize > 0 && stateId >= paletteSize) {
                stateId = airStateId;
            }
            return SectionData.ofUniform(stateId);
        }
        if (kind == 1) {
            return readPalettedSection(reader, airStateId, paletteSize);
        }
        if (kind == 2) {
            return readDirectSection(reader, airStateId, paletteSize);
        }
        return null;
    }

    private static SectionData readPalettedSection(
        HyperlaneBinaryCodec.Reader reader,
        int airStateId,
        int paletteSize
    ) {
        int paletteLen = reader.readU16();
        if (paletteLen <= 0 || paletteLen > 4096) {
            return null;
        }
        int[] localPalette = new int[paletteLen];
        for (int p = 0; p < paletteLen; p++) {
            int st = reader.readU16();
            localPalette[p] = (paletteSize > 0 && st >= paletteSize) ? airStateId : st;
        }
        int bitsPerEntry = reader.readU8();
        long[] packed = readPackedLongs(reader, bitsPerEntry);
        if (packed == null) {
            return null;
        }
        return SectionData.ofArray(unpackPalettedSection(localPalette, bitsPerEntry, packed, airStateId));
    }

    private static SectionData readDirectSection(
        HyperlaneBinaryCodec.Reader reader,
        int airStateId,
        int paletteSize
    ) {
        int bitsPerEntry = reader.readU8();
        long[] packed = readPackedLongs(reader, bitsPerEntry);
        if (packed == null) {
            return null;
        }
        return SectionData.ofArray(unpackDirectSection(bitsPerEntry, packed, airStateId, paletteSize));
    }

    private static long[] readPackedLongs(HyperlaneBinaryCodec.Reader reader, int bitsPerEntry) {
        int longCount = reader.readI32();
        if (bitsPerEntry <= 0 || bitsPerEntry > 16 || longCount < 0 || longCount > 4096) {
            return null;
        }
        long[] packed = new long[longCount];
        for (int l = 0; l < longCount; l++) {
            packed[l] = reader.readI64();
        }
        return packed;
    }

    private static short[] unpackPalettedSection(int[] palette, int bitsPerEntry, long[] packed, int airStateId) {
        short[] out = new short[4096];
        int valuesPerLong = 64 / bitsPerEntry;
        if (valuesPerLong <= 0 || packed.length == 0) {
            short fill = (short) ((palette.length > 0 ? palette[0] : airStateId) & 0xFFFF);
            Arrays.fill(out, fill);
            return out;
        }
        long mask = (1L << bitsPerEntry) - 1L;
        int idx = 0;
        for (int longIdx = 0; longIdx < packed.length && idx < 4096; longIdx++) {
            long word = packed[longIdx];
            int limit = Math.min(valuesPerLong, 4096 - idx);
            for (int v = 0; v < limit; v++) {
                int palIdx = (int) ((word >>> (v * bitsPerEntry)) & mask);
                int stateId = (palIdx >= 0 && palIdx < palette.length) ? palette[palIdx] : airStateId;
                out[idx++] = (short) (stateId & 0xFFFF);
            }
        }
        while (idx < 4096) {
            out[idx++] = (short) (airStateId & 0xFFFF);
        }
        return out;
    }

    private static short[] unpackDirectSection(int bitsPerEntry, long[] packed, int airStateId, int paletteSize) {
        short[] out = new short[4096];
        int valuesPerLong = 64 / bitsPerEntry;
        if (valuesPerLong <= 0 || packed.length == 0) {
            Arrays.fill(out, (short) (airStateId & 0xFFFF));
            return out;
        }
        long mask = (1L << bitsPerEntry) - 1L;
        int idx = 0;
        for (int longIdx = 0; longIdx < packed.length && idx < 4096; longIdx++) {
            long word = packed[longIdx];
            int limit = Math.min(valuesPerLong, 4096 - idx);
            for (int v = 0; v < limit; v++) {
                int stateId = (int) ((word >>> (v * bitsPerEntry)) & mask);
                if (paletteSize > 0 && (stateId < 0 || stateId >= paletteSize)) {
                    stateId = airStateId;
                }
                out[idx++] = (short) (stateId & 0xFFFF);
            }
        }
        while (idx < 4096) {
            out[idx++] = (short) (airStateId & 0xFFFF);
        }
        return out;
    }

    public byte[] handlePushBlockUpdates(byte[] payload, int airStateId, int paletteSize) {
        HyperlaneBinaryCodec.Reader reader = new HyperlaneBinaryCodec.Reader(payload);
        int count = reader.readI32();
        if (count < 0 || count > 262144) {
            return HyperlaneBinaryCodec.ERROR_RESPONSE;
        }
        for (int i = 0; i < count; i++) {
            int x = reader.readI32();
            int y = reader.readI32();
            int z = reader.readI32();
            int stateId = reader.readU16();
            if (paletteSize > 0 && stateId >= paletteSize) {
                stateId = airStateId;
            }
            ChunkColumn col = this.ensureWritableColumn(x >> 4, z >> 4, y >> 4, airStateId);
            col.setBlockState(x & 0xF, y, z & 0xF, stateId, airStateId);
        }
        if (count > 0) {
            this.mutationVersion.incrementAndGet();
        }
        return HyperlaneBinaryCodec.EMPTY_RESPONSE;
    }

    private ChunkColumn ensureWritableColumn(int cx, int cz, int defaultMinSecY, int airStateId) {
        ChunkColumn col = getOrPopulateChunk(cx, cz, airStateId);
        if (col != null) {
            return col;
        }
        long key = ChunkPos.pack(cx, cz);
        ChunkColumn created = new ChunkColumn(cx, cz, defaultMinSecY, new SectionData[]{SectionData.ofUniform(airStateId)});
        ChunkColumn prev = this.chunks.putIfAbsent(key, created);
        return prev != null ? prev : created;
    }

    public byte[] handleUpdateChunkBlockedPositions(byte[] payload, int airStateId) {
        HyperlaneBinaryCodec.Reader reader = new HyperlaneBinaryCodec.Reader(payload);
        int chunkCount = reader.readI32();
        if (chunkCount < 0 || chunkCount > 65536) {
            return HyperlaneBinaryCodec.ERROR_RESPONSE;
        }
        for (int i = 0; i < chunkCount; i++) {
            int cx = reader.readI32();
            int cz = reader.readI32();
            int posCount = reader.readU16();
            Set<Long> positions = readBlockedPositionSet(reader, posCount);
            ChunkColumn col = getOrPopulateChunk(cx, cz, airStateId);
            if (col == null && !positions.isEmpty()) {
                long key = ChunkPos.pack(cx, cz);
                ChunkColumn created = new ChunkColumn(cx, cz, -4, new SectionData[0]);
                ChunkColumn prev = this.chunks.putIfAbsent(key, created);
                col = prev != null ? prev : created;
            }
            if (col != null) {
                col.setBlockedPositions(positions);
            }
        }
        if (chunkCount > 0) {
            this.mutationVersion.incrementAndGet();
        }
        return HyperlaneBinaryCodec.EMPTY_RESPONSE;
    }

    private static Set<Long> readBlockedPositionSet(HyperlaneBinaryCodec.Reader reader, int posCount) {
        if (posCount <= 0) {
            return Collections.emptySet();
        }
        Set<Long> positions = new HashSet<>(posCount * 2);
        for (int p = 0; p < posCount; p++) {
            positions.add(BlockPos.asLong(reader.readI32(), reader.readI32(), reader.readI32()));
        }
        return positions;
    }

    public byte[] handleReadChunkSectionStates(byte[] payload, int airStateId) {
        HyperlaneBinaryCodec.Reader reader = new HyperlaneBinaryCodec.Reader(payload);
        int chunkX = reader.readI32();
        int sectionY = reader.readI32();
        int chunkZ = reader.readI32();
        ChunkColumn col = getOrPopulateChunk(chunkX, chunkZ, airStateId);
        SectionData sec = col != null ? col.getSection(sectionY) : null;
        if (sec == null) {
            return new byte[]{0};
        }
        if (sec.isUniform()) {
            return new HyperlaneBinaryCodec.Writer(4)
                .writeU8(1)
                .writeU8(1)
                .writeU16(sec.getUniformStateId())
                .toByteArray();
        }
        short[] states = sec.copyStatesArray();
        HyperlaneBinaryCodec.Writer writer = new HyperlaneBinaryCodec.Writer(8194);
        writer.writeU8(1).writeU8(0);
        for (int i = 0; i < 4096; i++) {
            writer.writeU16(states[i] & 0xFFFF);
        }
        return writer.toByteArray();
    }

    public byte[] handleListCachedChunksInRect(byte[] payload, int airStateId) {
        HyperlaneBinaryCodec.Reader reader = new HyperlaneBinaryCodec.Reader(payload);
        int minX = reader.readI32();
        int minZ = reader.readI32();
        int maxX = reader.readI32();
        int maxZ = reader.readI32();
        if (minX > maxX || minZ > maxZ) {
            return new HyperlaneBinaryCodec.Writer(4).writeI32(0).toByteArray();
        }
        this.populateSmallChunkRect(minX, minZ, maxX, maxZ, airStateId);

        List<ChunkColumn> matching = new ArrayList<>();
        for (ChunkColumn col : this.chunks.values()) {
            if (col.chunkX >= minX && col.chunkX <= maxX && col.chunkZ >= minZ && col.chunkZ <= maxZ) {
                matching.add(col);
            }
        }
        HyperlaneBinaryCodec.Writer writer = new HyperlaneBinaryCodec.Writer(4 + matching.size() * 8);
        writer.writeI32(matching.size());
        for (int i = 0, n = matching.size(); i < n; i++) {
            ChunkColumn col = matching.get(i);
            writer.writeI32(col.chunkX).writeI32(col.chunkZ);
        }
        return writer.toByteArray();
    }

    private void populateSmallChunkRect(int minX, int minZ, int maxX, int maxZ, int airStateId) {
        var player = MinecraftAccessor.getPlayer();
        var mc = MinecraftAccessor.getInstance();
        int startX = minX;
        int endX = maxX;
        int startZ = minZ;
        int endZ = maxZ;
        if (player != null && mc != null) {
            int pcx = player.blockPosition().getX() >> 4;
            int pcz = player.blockPosition().getZ() >> 4;
            int viewRadius = ((Number) mc.options.renderDistance().get()).intValue() + 2;
            startX = Math.max(minX, pcx - viewRadius);
            endX = Math.min(maxX, pcx + viewRadius);
            startZ = Math.max(minZ, pcz - viewRadius);
            endZ = Math.min(maxZ, pcz + viewRadius);
        }
        if (startX > endX || startZ > endZ) {
            return;
        }
        long spanX = (long) endX - (long) startX + 1L;
        long spanZ = (long) endZ - (long) startZ + 1L;
        if (spanX * spanZ > 2048L) {
            return;
        }
        for (int cx = startX; cx <= endX; cx++) {
            for (int cz = startZ; cz <= endZ; cz++) {
                getOrPopulateChunk(cx, cz, airStateId);
            }
        }
    }
}
