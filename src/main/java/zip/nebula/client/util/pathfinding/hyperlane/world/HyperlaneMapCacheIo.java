package zip.nebula.client.util.pathfinding.hyperlane.world;

import java.io.File;
import java.io.FileInputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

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
        byte[] header = new byte[20];
        try (FileInputStream fis = new FileInputStream(file)) {
            int total = 0;
            while (total < 20) {
                int n = fis.read(header, total, 20 - total);
                if (n <= 0) {
                    return buildVersionResponse(false, 0);
                }
                total += n;
            }
        } catch (Exception ex) {
            return buildVersionResponse(false, 0);
        }
        ByteBuffer buf = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN);
        int magic = buf.getInt(0);
        int formatRev = buf.getInt(4);
        int mapVersion = buf.getInt(16);
        if ((magic != MAGIC_HLW2 && magic != MAGIC_HLW3) || formatRev != FORMAT_REVISION) {
            return buildVersionResponse(false, 0);
        }
        return buildVersionResponse(true, mapVersion);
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
        List<HyperlaneChunkStore.ChunkColumn> chunks = worldState.getChunkStore().snapshotAllChunks();
        if (chunks.isEmpty()) {
            return new HyperlaneBinaryCodec.Writer(4).writeI32(0).toByteArray();
        }

        try {
            byte[] nameBytes = worldState.getActiveWorldName().getBytes(StandardCharsets.UTF_8);
            HyperlaneBinaryCodec.Writer chunkWriter = new HyperlaneBinaryCodec.Writer(Math.max(256, chunks.size() * 512));
            chunkWriter.writeI32(chunks.size());
            for (int i = 0, n = chunks.size(); i < n; i++) {
                HyperlaneChunkStore.ChunkColumn col = chunks.get(i);
                HyperlaneChunkStore.SectionData[] sections = col.getSections();
                chunkWriter.writeI32(col.chunkX);
                chunkWriter.writeI32(col.chunkZ);
                chunkWriter.writeI32(col.getMinSectionY());
                chunkWriter.writeU16(sections.length);
                for (int s = 0; s < sections.length; s++) {
                    HyperlaneChunkStore.SectionData sec = sections[s];
                    if (sec == null) {
                        chunkWriter.writeU8(0).writeU16(worldState.getAirStateId());
                    } else if (sec.isUniform()) {
                        chunkWriter.writeU8(0).writeU16(sec.getUniformStateId());
                    } else {
                        short[] states = sec.copyStatesArray();
                        chunkWriter.writeU8(1);
                        for (int k = 0; k < 4096; k++) {
                            chunkWriter.writeU16(states[k] & 0xFFFF);
                        }
                    }
                }
            }
            byte[] chnkPayload = chunkWriter.toByteArray();

            int entryCount = 2;
            int headerAndDirSize = 24 + entryCount * 16;
            HyperlaneBinaryCodec.Writer fileWriter = new HyperlaneBinaryCodec.Writer(
                headerAndDirSize + nameBytes.length + chnkPayload.length
            );
            fileWriter.writeI32(MAGIC_HLW3);
            fileWriter.writeI32(FORMAT_REVISION);
            fileWriter.writeI64(worldState.getPaletteHash());
            fileWriter.writeI32(MAP_VERSION);
            fileWriter.writeI32(entryCount);

            fileWriter.writeI32(TAG_NAME);
            fileWriter.writeI32(CODEC_RAW);
            fileWriter.writeI32(nameBytes.length);
            fileWriter.writeI32(nameBytes.length);

            fileWriter.writeI32(TAG_CHNK);
            fileWriter.writeI32(CODEC_RAW);
            fileWriter.writeI32(chnkPayload.length);
            fileWriter.writeI32(chnkPayload.length);

            fileWriter.writeBytes(nameBytes);
            fileWriter.writeBytes(chnkPayload);

            Path target = Path.of(filePath);
            Path parent = target.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Path tmp = target.resolveSibling(target.getFileName().toString() + ".tmp");
            Files.write(tmp, fileWriter.toByteArray());
            try {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (Exception atomicEx) {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
            }
            return new HyperlaneBinaryCodec.Writer(4).writeI32(chunks.size()).toByteArray();
        } catch (Exception ex) {
            return new HyperlaneBinaryCodec.Writer(4).writeI32(0).toByteArray();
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
            if (allBytes.length < 24) {
                return buildLoadResponse(false, 0);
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
                || filePaletteHash != worldState.getPaletteHash()
                || entryCount <= 0
                || entryCount > 32) {
                return buildLoadResponse(false, 0);
            }
            if (!fReader.hasRemaining(entryCount * 16)) {
                return buildLoadResponse(false, 0);
            }
            int[] tags = new int[entryCount];
            int[] codecs = new int[entryCount];
            int[] storedSizes = new int[entryCount];
            for (int i = 0; i < entryCount; i++) {
                tags[i] = fReader.readI32();
                codecs[i] = fReader.readI32();
                storedSizes[i] = fReader.readI32();
                fReader.readI32(); // rawSize
                if (storedSizes[i] < 0) {
                    return buildLoadResponse(false, 0);
                }
            }

            byte[] chnkBytes = null;
            for (int i = 0; i < entryCount; i++) {
                if (!fReader.hasRemaining(storedSizes[i])) {
                    return buildLoadResponse(false, 0);
                }
                byte[] sectionBytes = fReader.readBytes(storedSizes[i]);
                if (tags[i] == TAG_CHNK) {
                    if (codecs[i] != CODEC_RAW) {
                        return buildLoadResponse(false, 0);
                    }
                    chnkBytes = sectionBytes;
                }
            }
            if (chnkBytes == null) {
                return buildLoadResponse(false, 0);
            }

            HyperlaneBinaryCodec.Reader cReader = new HyperlaneBinaryCodec.Reader(chnkBytes);
            int chunkCount = cReader.readI32();
            if (chunkCount < 0 || chunkCount > 65536) {
                return buildLoadResponse(false, 0);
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
                    store.clearAll();
                    return buildLoadResponse(false, 0);
                }
                HyperlaneChunkStore.SectionData[] sections = new HyperlaneChunkStore.SectionData[secCount];
                for (int s = 0; s < secCount; s++) {
                    int kind = cReader.readU8();
                    if (kind == 0) {
                        int st = cReader.readU16();
                        if (st >= paletteSize) {
                            st = airId;
                        }
                        sections[s] = HyperlaneChunkStore.SectionData.ofUniform(st);
                    } else if (kind == 1) {
                        short[] raw = new short[4096];
                        for (int k = 0; k < 4096; k++) {
                            int st = cReader.readU16();
                            if (st >= paletteSize) {
                                st = airId;
                            }
                            raw[k] = (short) (st & 0xFFFF);
                        }
                        sections[s] = HyperlaneChunkStore.SectionData.ofArray(raw);
                    } else {
                        store.clearAll();
                        return buildLoadResponse(false, 0);
                    }
                }
                store.putChunkColumn(new HyperlaneChunkStore.ChunkColumn(cx, cz, minSecY, sections));
            }
            return buildLoadResponse(true, store.getChunkCount());
        } catch (Exception ex) {
            worldState.getChunkStore().clearAll();
            return buildLoadResponse(false, 0);
        }
    }

    private static byte[] buildLoadResponse(boolean loaded, int chunkCount) {
        return new HyperlaneBinaryCodec.Writer(5)
            .writeBool(loaded)
            .writeI32(loaded ? chunkCount : 0)
            .toByteArray();
    }
}
