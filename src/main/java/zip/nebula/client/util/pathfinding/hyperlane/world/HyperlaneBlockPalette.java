package zip.nebula.client.util.pathfinding.hyperlane.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.phys.AABB;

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

    @SuppressWarnings("unchecked")
    public static HyperlaneBlockPalette parse(byte[] payload) {
        if (payload == null || payload.length < 10) {
            return null;
        }
        try {
            HyperlaneBinaryCodec.Reader reader = new HyperlaneBinaryCodec.Reader(payload);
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
                if (boxCount == 0) {
                    shapes[i] = Collections.emptyList();
                } else {
                    List<AABB> boxes = new ArrayList<>(boxCount);
                    for (int b = 0; b < boxCount; b++) {
                        double minX = reader.readFiniteF64();
                        double minY = reader.readFiniteF64();
                        double minZ = reader.readFiniteF64();
                        double maxX = reader.readFiniteF64();
                        double maxY = reader.readFiniteF64();
                        double maxZ = reader.readFiniteF64();
                        boxes.add(new AABB(minX, minY, minZ, maxX, maxY, maxZ));
                    }
                    shapes[i] = Collections.unmodifiableList(boxes);
                }
            }

            int stateCount = reader.readI32();
            if (stateCount <= 0 || stateCount > MAX_STATES) {
                return null;
            }
            HyperlaneBlockEntry[] entries = new HyperlaneBlockEntry[stateCount];
            for (int stateId = 0; stateId < stateCount; stateId++) {
                int flags = reader.readI32();
                int walkabilityClass = reader.readU8();
                if (walkabilityClass > 2) {
                    return null;
                }
                int stepHeightSixteenths = reader.readU8();
                int shapeIndex = reader.readI32();
                if (shapeIndex < 0 || shapeIndex >= shapeCount) {
                    return null;
                }
                int stairMetadata = reader.readU8();
                float fluidHeight = reader.readFiniteF32();
                int offsetType = reader.readU8();
                if (offsetType > 2) {
                    return null;
                }
                float maxHorizontalOffset = reader.readFiniteF32();
                float maxVerticalOffset = reader.readFiniteF32();
                float friction = reader.readFiniteF32();
                float speedFactor = reader.readFiniteF32();
                float jumpFactor = reader.readFiniteF32();
                float bounceRestitution = reader.readFiniteF32();
                String name = reader.readUtf8();

                entries[stateId] = new HyperlaneBlockEntry(
                    stateId,
                    flags,
                    walkabilityClass,
                    stepHeightSixteenths,
                    shapeIndex,
                    stairMetadata,
                    fluidHeight,
                    offsetType,
                    maxHorizontalOffset,
                    maxVerticalOffset,
                    friction,
                    speedFactor,
                    jumpFactor,
                    bounceRestitution,
                    name,
                    shapes[shapeIndex]
                );
            }

            int airStateId = reader.readU16();
            if (airStateId < 0 || airStateId >= stateCount) {
                return null;
            }
            long hash = fnv1a64(payload);
            return new HyperlaneBlockPalette(entries, shapes, airStateId, hash);
        } catch (RuntimeException ex) {
            return null;
        }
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
