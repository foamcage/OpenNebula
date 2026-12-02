package zip.nebula.client.util.pathfinding.hyperlane.world;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneChunkStore.ChunkColumn;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneChunkStore.SectionData;

public final class HyperlaneMapCacheIo {
    public static final int MAGIC_HLW2 = 0x32574C48;
    public static final int MAGIC_HLW3 = 0x33574C48;
    public static final int FORMAT_REVISION = 1;
    public static final int MAP_VERSION = 22;
    private static final int TAG_NAME = 0x454D414E;
    private static final int TAG_CHNK = 0x4B4E4843;
    private static final int CODEC_RAW = 0;

    private HyperlaneMapCacheIo() {
    }

    public static byte[] handleQueryMapFileVersion(byte[] payload) {
        HyperlaneBinaryCodec.Reader reader = new HyperlaneBinaryCodec.Reader(payload);
        String filePath = reader.readUtf8();
        if (filePath == null || filePath.isEmpty()) {
            return buildVersionResponse(false, 0);
        }
        File file = new File(filePath);
        if (!file.isFile() || file.length() < 20L) {
            return buildVersionResponse(false, 0);
        }
        byte[] header = readHeaderBytes(file, 20);
        if (header == null) {
            return buildVersionResponse(false, 0);
        }
        ByteBuffer buf = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN);
        int magic = buf.getInt(0);
        int formatRev = buf.getInt(4);
        int mapVersion = buf.getInt(16);
        boolean valid = (magic == MAGIC_HLW2 || magic == MAGIC_HLW3) && formatRev == FORMAT_REVISION;
        return buildVersionResponse(valid, mapVersion);
    }

    private static byte[] readHeaderBytes(File file, int count) {
        byte[] header = new byte[count];
        try (FileInputStream fis = new FileInputStream(file)) {
            int total = 0;
            while (total < count) {
                int read = fis.read(header, total, count - total);
                if (read <= 0) {
                    return null;
                }
                total += read;
            }
            return header;
        } catch (IOException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed reading Hyperlane map header from {}", file, ex);
            return null;
        }
    }

    private static byte[] buildVersionResponse(boolean valid, int version) {
        return new HyperlaneBinaryCodec.Writer(5)
            .writeBool(valid)
            .writeI32(valid ? version : 0)
            .toByteArray();
    }

    public static byte[] handleSaveMapCacheFile(byte[] payload, HyperlaneWorldState worldState) {
        HyperlaneBinaryCodec.Reader reader = new HyperlaneBinaryCodec.Reader(payload);
        String filePath = reader.readUtf8();
        if (filePath == null || filePath.isEmpty() || !worldState.isPaletteLoaded()) {
            return new HyperlaneBinaryCodec.Writer(4).writeI32(0).toByteArray();
        }
        List<ChunkColumn> chunks = worldState.getChunkStore().snapshotAllChunks();
        if (chunks.isEmpty()) {
            return new HyperlaneBinaryCodec.Writer(4).writeI32(0).toByteArray();
        }
        try {
            byte[] nameBytes = worldState.getActiveWorldName().getBytes(StandardCharsets.UTF_8);
            byte[] chnkPayload = encodeChunkTablePayload(chunks, worldState.getAirStateId());
            byte[] archiveBytes = encodeHlw3Archive(worldState.getPaletteHash(), nameBytes, chnkPayload);
            atomicWriteBytes(Path.of(filePath), archiveBytes);
            return new HyperlaneBinaryCodec.Writer(4).writeI32(chunks.size()).toByteArray();
        } catch (IOException | RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed saving Hyperlane map cache to {}", filePath, ex);
            return new HyperlaneBinaryCodec.Writer(4).writeI32(0).toByteArray();
        }
    }

    private static byte[] encodeChunkTablePayload(List<ChunkColumn> chunks, int airStateId) {
        HyperlaneBinaryCodec.Writer writer = new HyperlaneBinaryCodec.Writer(Math.max(256, chunks.size() * 512));
        writer.writeI32(chunks.size());
        for (int i = 0, n = chunks.size(); i < n; i++) {
            ChunkColumn col = chunks.get(i);
            SectionData[] sections = col.getSections();
            writer.writeI32(col.chunkX);
            writer.writeI32(col.chunkZ);
            writer.writeI32(col.getMinSectionY());
            writer.writeU16(sections.length);
            for (int s = 0; s < sections.length; s++) {
                writeSectionData(writer, sections[s], airStateId);
            }
        }
        return writer.toByteArray();
    }

    private static void writeSectionData(HyperlaneBinaryCodec.Writer writer, SectionData sec, int airStateId) {
        if (sec == null) {
            writer.writeU8(0).writeU16(airStateId);
            return;
        }
        if (sec.isUniform()) {
            writer.writeU8(0).writeU16(sec.getUniformStateId());
            return;
        }
        short[] states = sec.copyStatesArray();
        writer.writeU8(1);
        for (int k = 0; k < 4096; k++) {
            writer.writeU16(states[k] & 0xFFFF);
        }
    }

    private static byte[] encodeHlw3Archive(long paletteHash, byte[] nameBytes, byte[] chnkPayload) {
        int entryCount = 2;
        int headerAndDirSize = 24 + entryCount * 16;
        HyperlaneBinaryCodec.Writer writer = new HyperlaneBinaryCodec.Writer(
            headerAndDirSize + nameBytes.length + chnkPayload.length
        );
        writer.writeI32(MAGIC_HLW3)
            .writeI32(FORMAT_REVISION)
            .writeI64(paletteHash)
            .writeI32(MAP_VERSION)
            .writeI32(entryCount);

        writer.writeI32(TAG_NAME).writeI32(CODEC_RAW).writeI32(nameBytes.length).writeI32(nameBytes.length);
        writer.writeI32(TAG_CHNK).writeI32(CODEC_RAW).writeI32(chnkPayload.length).writeI32(chnkPayload.length);
        writer.writeBytes(nameBytes);
        writer.writeBytes(chnkPayload);
        return writer.toByteArray();
    }

    private static void atomicWriteBytes(Path target, byte[] bytes) throws IOException {
        Path parent = target.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Path tmp = target.resolveSibling(target.getFileName().toString() + ".tmp");
        Files.write(tmp, bytes);
        try {
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException atomicEx) {
            NebulaClient.INSTANCE.getLOGGER().debug("Atomic move unavailable for {}, falling back", target, atomicEx);
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public static byte[] handleLoadMapCacheFile(byte[] payload, HyperlaneWorldState worldState) {
        HyperlaneBinaryCodec.Reader reader = new HyperlaneBinaryCodec.Reader(payload);
        String worldName = reader.readUtf8();
        String filePath = reader.readUtf8();

        worldState.resetWorldForMapLoad(worldName);
        if (filePath == null || filePath.isEmpty() || !worldState.isPaletteLoaded()) {
            return buildLoadResponse(false, 0);
        }
        File file = new File(filePath);
        if (!file.isFile() || file.length() < 24L || file.length() > 256L * 1024L * 1024L) {
            return buildLoadResponse(false, 0);
        }
        try {
            byte[] allBytes = Files.readAllBytes(file.toPath());
            byte[] chnkBytes = extractChnkSectionBytes(allBytes, worldState.getPaletteHash());
            if (chnkBytes == null) {
                return buildLoadResponse(false, 0);
            }
            if (!decodeAndStoreChunks(chnkBytes, worldState)) {
                worldState.getChunkStore().clearAll();
                return buildLoadResponse(false, 0);
            }
            return buildLoadResponse(true, worldState.getChunkStore().getChunkCount());
        } catch (IOException | RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed loading Hyperlane map cache from {}", filePath, ex);
            worldState.getChunkStore().clearAll();
            return buildLoadResponse(false, 0);
        }
    }

    private static byte[] extractChnkSectionBytes(byte[] allBytes, long expectedPaletteHash) {
        if (allBytes.length < 24) {
            return null;
        }
        HyperlaneBinaryCodec.Reader fReader = new HyperlaneBinaryCodec.Reader(allBytes);
        int magic = fReader.readI32();
        int formatRev = fReader.readI32();
        long filePaletteHash = fReader.readI64();
        int mapVersion = fReader.readI32();
        int entryCount = fReader.readI32();
        if (magic != MAGIC_HLW3
            || formatRev != FORMAT_REVISION
            || mapVersion != MAP_VERSION
            || filePaletteHash != expectedPaletteHash
            || entryCount <= 0
            || entryCount > 32
            || !fReader.hasRemaining(entryCount * 16)) {
            return null;
        }
        int[] tags = new int[entryCount];
        int[] codecs = new int[entryCount];
        int[] storedSizes = new int[entryCount];
        for (int i = 0; i < entryCount; i++) {
            tags[i] = fReader.readI32();
            codecs[i] = fReader.readI32();
            storedSizes[i] = fReader.readI32();
            fReader.readI32();
            if (storedSizes[i] < 0) {
                return null;
            }
        }
        return readTargetDirectorySection(fReader, tags, codecs, storedSizes);
    }

    private static byte[] readTargetDirectorySection(
        HyperlaneBinaryCodec.Reader fReader,
        int[] tags,
        int[] codecs,
        int[] storedSizes
    ) {
        byte[] chnkBytes = null;
        for (int i = 0; i < tags.length; i++) {
            if (!fReader.hasRemaining(storedSizes[i])) {
                return null;
            }
            byte[] sectionBytes = fReader.readBytes(storedSizes[i]);
            if (tags[i] != TAG_CHNK) {
                continue;
            }
            if (codecs[i] != CODEC_RAW) {
                return null;
            }
            chnkBytes = sectionBytes;
        }
        return chnkBytes;
    }

    private static boolean decodeAndStoreChunks(byte[] chnkBytes, HyperlaneWorldState worldState) {
        HyperlaneBinaryCodec.Reader cReader = new HyperlaneBinaryCodec.Reader(chnkBytes);
        int chunkCount = cReader.readI32();
        if (chunkCount < 0 || chunkCount > 65536) {
            return false;
        }
        int paletteSize = worldState.getStateCount();
        int airId = worldState.getAirStateId();
        HyperlaneChunkStore store = worldState.getChunkStore();

        for (int c = 0; c < chunkCount; c++) {
            int cx = cReader.readI32();
            int cz = cReader.readI32();
            int minSecY = cReader.readI32();
            int secCount = cReader.readU16();
            if (secCount > 128) {
                return false;
            }
            SectionData[] sections = new SectionData[secCount];
            for (int s = 0; s < secCount; s++) {
                SectionData decoded = decodeCachedSection(cReader, paletteSize, airId);
                if (decoded == null) {
                    return false;
                }
                sections[s] = decoded;
            }
            store.putChunkColumn(new ChunkColumn(cx, cz, minSecY, sections));
        }
        return true;
    }

    private static SectionData decodeCachedSection(
        HyperlaneBinaryCodec.Reader reader,
        int paletteSize,
        int airId
    ) {
        int kind = reader.readU8();
        if (kind == 0) {
            int st = reader.readU16();
            return SectionData.ofUniform(st >= paletteSize ? airId : st);
        }
        if (kind != 1) {
            return null;
        }
        short[] raw = new short[4096];
        for (int k = 0; k < 4096; k++) {
            int st = reader.readU16();
            raw[k] = (short) ((st >= paletteSize ? airId : st) & 0xFFFF);
        }
        return SectionData.ofArray(raw);
    }

    private static byte[] buildLoadResponse(boolean loaded, int chunkCount) {
        return new HyperlaneBinaryCodec.Writer(5)
            .writeBool(loaded)
            .writeI32(loaded ? chunkCount : 0)
            .toByteArray();
    }
}
