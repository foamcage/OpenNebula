package zip.nebula.client.util.pathfinding.hyperlane.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.phys.AABB;
import zip.nebula.client.NebulaClient;

public final class HyperlaneBlockPalette {
    private static final int MAX_SHAPES = 0x40000;
    private static final int MAX_BOXES_PER_SHAPE = 0x1000;
    private static final int MAX_STATES = 0x10000;

    public final HyperlaneBlockEntry[] entries;
    public final List<AABB>[] shapes;
    public final int airStateId;
    public final long paletteHash;

    @SuppressWarnings("unchecked")
    public HyperlaneBlockPalette(
        HyperlaneBlockEntry[] entries,
        List<AABB>[] shapes,
        int airStateId,
        long paletteHash
    ) {
        this.entries = entries != null ? entries : new HyperlaneBlockEntry[0];
        this.shapes = shapes != null ? shapes : (List<AABB>[]) new List<?>[0];
        this.airStateId = airStateId;
        this.paletteHash = paletteHash;
    }

    public static HyperlaneBlockPalette parse(byte[] payload) {
        if (payload == null || payload.length < 10) {
            return null;
        }
        try {
            HyperlaneBinaryCodec.Reader reader = new HyperlaneBinaryCodec.Reader(payload);
            List<AABB>[] shapes = readShapeTable(reader);
            if (shapes == null) {
                return null;
            }
            HyperlaneBlockEntry[] entries = readEntryTable(reader, shapes);
            if (entries == null) {
                return null;
            }
            int airStateId = reader.readU16();
            if (airStateId < 0 || airStateId >= entries.length) {
                return null;
            }
            return new HyperlaneBlockPalette(entries, shapes, airStateId, fnv1a64(payload));
        } catch (RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Invalid Hyperlane block palette payload", ex);
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static List<AABB>[] readShapeTable(HyperlaneBinaryCodec.Reader reader) {
        int shapeCount = reader.readI32();
        if (shapeCount < 0 || shapeCount > MAX_SHAPES) {
            return null;
        }
        List<AABB>[] shapes = (List<AABB>[]) new List<?>[shapeCount];
        for (int i = 0; i < shapeCount; i++) {
            int boxCount = reader.readU16();
            if (boxCount > MAX_BOXES_PER_SHAPE) {
                return null;
            }
            shapes[i] = readSingleShapeBoxes(reader, boxCount);
        }
        return shapes;
    }

    private static List<AABB> readSingleShapeBoxes(HyperlaneBinaryCodec.Reader reader, int boxCount) {
        if (boxCount == 0) {
            return Collections.emptyList();
        }
        List<AABB> boxes = new ArrayList<>(boxCount);
        for (int b = 0; b < boxCount; b++) {
            boxes.add(new AABB(
                reader.readFiniteF64(),
                reader.readFiniteF64(),
                reader.readFiniteF64(),
                reader.readFiniteF64(),
                reader.readFiniteF64(),
                reader.readFiniteF64()
            ));
        }
        return Collections.unmodifiableList(boxes);
    }

    private static HyperlaneBlockEntry[] readEntryTable(
        HyperlaneBinaryCodec.Reader reader,
        List<AABB>[] shapes
    ) {
        int stateCount = reader.readI32();
        if (stateCount <= 0 || stateCount > MAX_STATES) {
            return null;
        }
        HyperlaneBlockEntry[] entries = new HyperlaneBlockEntry[stateCount];
        for (int stateId = 0; stateId < stateCount; stateId++) {
            HyperlaneBlockEntry entry = readSingleBlockEntry(reader, stateId, shapes);
            if (entry == null) {
                return null;
            }
            entries[stateId] = entry;
        }
        return entries;
    }

    private static HyperlaneBlockEntry readSingleBlockEntry(
        HyperlaneBinaryCodec.Reader reader,
        int stateId,
        List<AABB>[] shapes
    ) {
        int flags = reader.readI32();
        int walkabilityClass = reader.readU8();
        if (walkabilityClass > 2) {
            return null;
        }
        int stepHeightSixteenths = reader.readU8();
        int shapeIndex = reader.readI32();
        if (shapeIndex < 0 || shapeIndex >= shapes.length) {
            return null;
        }
        int stairMetadata = reader.readU8();
        float fluidHeight = reader.readFiniteF32();
        int offsetType = reader.readU8();
        if (offsetType > 2) {
            return null;
        }
        return new HyperlaneBlockEntry(
            stateId,
            flags,
            walkabilityClass,
            stepHeightSixteenths,
            shapeIndex,
            stairMetadata,
            fluidHeight,
            offsetType,
            reader.readFiniteF32(),
            reader.readFiniteF32(),
            reader.readFiniteF32(),
            reader.readFiniteF32(),
            reader.readFiniteF32(),
            reader.readFiniteF32(),
            reader.readUtf8(),
            shapes[shapeIndex]
        );
    }

    public HyperlaneBlockEntry getEntry(int stateId) {
        if (stateId >= 0 && stateId < this.entries.length) {
            HyperlaneBlockEntry e = this.entries[stateId];
            if (e != null) {
                return e;
            }
        }
        if (this.airStateId >= 0 && this.airStateId < this.entries.length) {
            HyperlaneBlockEntry air = this.entries[this.airStateId];
            if (air != null) {
                return air;
            }
        }
        return HyperlaneBlockEntry.AIR_ENTRY;
    }

    public int size() {
        return this.entries.length;
    }

    private static long fnv1a64(byte[] data) {
        long hash = 0xcbf29ce484222325L;
        for (int i = 0, n = data.length; i < n; i++) {
            hash ^= (data[i] & 0xFFL);
            hash *= 0x100000001b3L;
        }
        return hash == 0L ? 1L : hash;
    }
}
