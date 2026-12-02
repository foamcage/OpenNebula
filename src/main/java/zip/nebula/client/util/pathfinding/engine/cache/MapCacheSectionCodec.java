package zip.nebula.client.util.pathfinding.engine.cache;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.io.Closeable;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.io.CloseableKt;
import kotlin.text.StringsKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.Strategy;
import net.minecraft.world.phys.AABB;
import zip.nebula.client.util.io.LittleEndianByteWriter;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

/** Chunk section snapshots, binary map dumps, batch uploads, and Shulker obstacle tracking. */
public final class MapCacheSectionCodec {
    private MapCacheSectionCodec() {
    }

    public static ChunkSectionSnapshot snapshotUnloadedChunk(long generation, LevelChunk chunk) {
        LevelChunkSection[] sections = chunk.getSections();
        PalettedContainer[] containers = new PalettedContainer[sections.length];
        for (int i = 0; i < sections.length; i++) {
            LevelChunkSection section = sections[i];
            containers[i] = section.hasOnlyAir() ? null : section.getStates().copy();
        }
        return new ChunkSectionSnapshot(
                generation,
                chunk.getPos().x(),
                chunk.getPos().z(),
                chunk.getMinSectionY(),
                containers
        );
    }

    public static void uploadChunkBatch(List<ChunkSectionSnapshot> snapshots, Strategy strategy) {
        if (strategy == null) {
            return;
        }
        LittleEndianByteWriter writer = new LittleEndianByteWriter(snapshots.size() * 16 * 1024);
        writer.resolveCount(snapshots.size());
        for (ChunkSectionSnapshot snapshot : snapshots) {
            writer.resolveCount(
                    snapshot.getChunkX(),
                    snapshot.getChunkZ(),
                    snapshot.getMinSectionY(),
                    snapshot.getSections(),
                    strategy
            );
        }
        NativePathfinderBridge.INSTANCE.uploadChunkBatch(writer.getFlagByte());
    }

    public static void flushBlockUpdates(
            ConcurrentHashMap<Long, Integer> pendingUpdates,
            long expectedGeneration,
            long currentGeneration
    ) {
        LongArrayList positions = new LongArrayList();
        IntArrayList stateIds = new IntArrayList();
        for (Long packedPos : pendingUpdates.keySet()) {
            Integer stateId = pendingUpdates.remove(packedPos);
            if (stateId != null) {
                positions.add(packedPos.longValue());
                stateIds.add(stateId.intValue());
            }
        }
        if (!positions.isEmpty() && currentGeneration == expectedGeneration) {
            NativePathfinderBridge.INSTANCE.pushBlockUpdates(
                    positions.toLongArray(),
                    stateIds.toIntArray(),
                    positions.size()
            );
        }
    }

    public static void syncTrackedShulkerChunks(
            List<Long> trackedChunks,
            ConcurrentHashMap<Long, Set<Long>> activeShulkerMap
    ) {
        if (trackedChunks.isEmpty()) {
            return;
        }
        Map<Long, Collection<Long>> chunkObstacles = new HashMap<>();
        for (Long chunkKey : trackedChunks) {
            Set<Long> positions = activeShulkerMap.get(chunkKey);
            Collection<Long> snapshot = positions != null ? CollectionsKt.toList(positions) : CollectionsKt.emptyList();
            chunkObstacles.put(chunkKey, snapshot);
        }
        NativePathfinderBridge.INSTANCE.clearChunkPositions(chunkObstacles);
    }

    public static Pair<File, Integer> exportLoadedChunksAroundPlayer(File cacheDir, int chunkRadius) {
        try {
            ClientLevel level = MinecraftAccessor.getLevel();
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (level == null || player == null) {
                throw new IllegalStateException("Required value was null.");
            }
            BlockPos playerPos = player.blockPosition();
            List<ByteBuffer> encodedChunks = encodeLoadedChunkSquare(
                    level,
                    playerPos.getX() >> 4,
                    playerPos.getZ() >> 4,
                    chunkRadius
            );
            File outputFile = resolveNextMapDumpFile(cacheDir);
            writeEncodedChunkDump(outputFile, encodedChunks);
            return TuplesKt.to(outputFile, encodedChunks.size());
        } catch (Throwable sneaky) {
            throw KotlinResultUtils.sneakyThrow(sneaky);
        }
    }

    private static List<ByteBuffer> encodeLoadedChunkSquare(
            ClientLevel level,
            int centerChunkX,
            int centerChunkZ,
            int radius
    ) {
        List<ByteBuffer> buffers = new ArrayList<>();
        for (int chunkX = centerChunkX - radius; chunkX <= centerChunkX + radius; chunkX++) {
            for (int chunkZ = centerChunkZ - radius; chunkZ <= centerChunkZ + radius; chunkZ++) {
                LevelChunk chunk = level.getChunkSource().getChunk(chunkX, chunkZ, false);
                ByteBuffer encoded = chunk != null ? encodeSingleChunk(chunk, chunkX, chunkZ) : null;
                if (encoded != null) {
                    buffers.add(encoded);
                }
            }
        }
        return buffers;
    }

    private static ByteBuffer encodeSingleChunk(LevelChunk chunk, int chunkX, int chunkZ) {
        LevelChunkSection[] sections = chunk.getSections();
        List<Integer> nonEmptyIndices = findNonEmptySectionIndices(sections);
        if (nonEmptyIndices.isEmpty()) {
            return null;
        }
        int firstIndex = nonEmptyIndices.get(0);
        int spanCount = nonEmptyIndices.get(nonEmptyIndices.size() - 1) - firstIndex + 1;
        ByteBuffer buffer = ByteBuffer.allocate(14 + spanCount * 8192).order(ByteOrder.LITTLE_ENDIAN);
        buffer.putInt(chunkX)
                .putInt(chunkZ)
                .putInt(chunk.getMinSectionY() + firstIndex)
                .putShort((short) spanCount);
        for (int secIdx = firstIndex; secIdx < firstIndex + spanCount; secIdx++) {
            writeSectionStates(buffer, sections[secIdx]);
        }
        return buffer;
    }

    private static List<Integer> findNonEmptySectionIndices(LevelChunkSection[] sections) {
        List<Integer> nonEmpty = new ArrayList<>();
        for (Object indexObj : ArraysKt.getIndices(sections)) {
            int index = ((Number) indexObj).intValue();
            if (!sections[index].hasOnlyAir()) {
                nonEmpty.add(index);
            }
        }
        return nonEmpty;
    }

    private static void writeSectionStates(ByteBuffer buffer, LevelChunkSection section) {
        for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
                writeSectionRowX(buffer, section, y, z);
            }
        }
    }

    private static void writeSectionRowX(ByteBuffer buffer, LevelChunkSection section, int y, int z) {
        for (int x = 0; x < 16; x++) {
            buffer.putShort((short) Block.getId(section.getBlockState(x, y, z)));
        }
    }

    private static File resolveNextMapDumpFile(File cacheDir) {
        File[] files = cacheDir.listFiles();
        int maxIndex = 0;
        if (files != null) {
            for (File file : files) {
                String stripped = StringsKt.removeSuffix(StringsKt.removePrefix(file.getName(), "map-"), ".bin");
                Integer parsed = StringsKt.toIntOrNull(stripped);
                if (parsed != null && parsed > maxIndex) {
                    maxIndex = parsed;
                }
            }
        }
        return new File(cacheDir, "map-" + (maxIndex + 1) + ".bin");
    }

    private static void writeEncodedChunkDump(File outputFile, List<ByteBuffer> encodedChunks) throws IOException {
        Closeable closeable = new FileOutputStream(outputFile);
        Throwable primaryEx = null;
        try {
            FileOutputStream stream = (FileOutputStream) closeable;
            byte[] header = ByteBuffer.allocate(4)
                    .order(ByteOrder.LITTLE_ENDIAN)
                    .putInt(encodedChunks.size())
                    .array();
            stream.write(header);
            for (ByteBuffer chunkBuffer : encodedChunks) {
                stream.write(chunkBuffer.array());
            }
        } catch (Throwable throwable) {
            primaryEx = throwable;
            throw throwable;
        } finally {
            CloseableKt.closeFinally(closeable, primaryEx);
        }
    }

    public static String formatForgottenRegion(
            long sinceTimestamp,
            long oldestRetainedTimestamp,
            ArrayDeque<CachedChunkRegion> regionHistory,
            AABB bounds
    ) {
        if (sinceTimestamp < oldestRetainedTimestamp) {
            return "forgotten";
        }
        int minX = Mth.floor(bounds.minX);
        int minY = Mth.floor(bounds.minY);
        int minZ = Mth.floor(bounds.minZ);
        int maxX = Mth.floor(bounds.maxX);
        int maxY = Mth.floor(bounds.maxY);
        int maxZ = Mth.floor(bounds.maxZ);

        for (CachedChunkRegion region : CollectionsKt.asReversedMutable(regionHistory)) {
            if (region.getLastTimestamp() <= sinceTimestamp) {
                return null;
            }
            if (region.intersects(minX, minY, minZ, maxX, maxY, maxZ)) {
                return region.toString();
            }
        }
        return null;
    }

    public static boolean updateShulkerObstacles(
            ClientLevel level,
            long currentTickCounter,
            HashMap<Long, Long> observedChunkTicks,
            ConcurrentHashMap<Long, Set<Long>> activeShulkerMap,
            LongOpenHashSet fullyObservedChunks,
            Set<Long> dirtyTrackedSet
    ) {
        Map<Long, LongOpenHashSet> shulkersByChunk = collectVisibleShulkersByChunk(level);
        boolean anyChanged = mergeObservedShulkerChunks(
                shulkersByChunk,
                currentTickCounter,
                observedChunkTicks,
                activeShulkerMap,
                fullyObservedChunks,
                dirtyTrackedSet
        );
        if (evictClearedShulkerChunks(
                shulkersByChunk,
                currentTickCounter,
                observedChunkTicks,
                activeShulkerMap,
                fullyObservedChunks,
                dirtyTrackedSet
        )) {
            anyChanged = true;
        }
        return anyChanged;
    }

    private static Map<Long, LongOpenHashSet> collectVisibleShulkersByChunk(ClientLevel level) {
        Map<Long, LongOpenHashSet> byChunk = new HashMap<>();
        for (Entity entity : level.entitiesForRendering()) {
            if (entity instanceof Shulker) {
                BlockPos pos = entity.blockPosition();
                long chunkKey = ChunkPos.pack(pos.getX() >> 4, pos.getZ() >> 4);
                byChunk.computeIfAbsent(chunkKey, ignored -> new LongOpenHashSet()).add(pos.asLong());
            }
        }
        return byChunk;
    }

    private static boolean mergeObservedShulkerChunks(
            Map<Long, LongOpenHashSet> shulkersByChunk,
            long currentTickCounter,
            HashMap<Long, Long> observedChunkTicks,
            ConcurrentHashMap<Long, Set<Long>> activeShulkerMap,
            LongOpenHashSet fullyObservedChunks,
            Set<Long> dirtyTrackedSet
    ) {
        boolean changed = false;
        for (Map.Entry<Long, LongOpenHashSet> entry : shulkersByChunk.entrySet()) {
            long chunkKey = entry.getKey();
            LongOpenHashSet detected = entry.getValue();
            Set<Long> existing = activeShulkerMap.get(chunkKey);
            boolean matured = isChunkMatured(observedChunkTicks, chunkKey, currentTickCounter);
            if (matured) {
                fullyObservedChunks.add(chunkKey);
            }
            LongOpenHashSet merged;
            if (!matured && existing != null) {
                merged = new LongOpenHashSet(existing);
                merged.addAll(detected);
            } else {
                merged = detected;
            }
            if (!Objects.equals(merged, existing)) {
                activeShulkerMap.put(chunkKey, merged);
                dirtyTrackedSet.add(chunkKey);
                changed = true;
            }
        }
        return changed;
    }

    private static boolean evictClearedShulkerChunks(
            Map<Long, LongOpenHashSet> shulkersByChunk,
            long currentTickCounter,
            HashMap<Long, Long> observedChunkTicks,
            ConcurrentHashMap<Long, Set<Long>> activeShulkerMap,
            LongOpenHashSet fullyObservedChunks,
            Set<Long> dirtyTrackedSet
    ) {
        boolean changed = false;
        Iterator<Long> iterator = observedChunkTicks.keySet().iterator();
        while (iterator.hasNext()) {
            long chunkKey = iterator.next();
            if (!shulkersByChunk.containsKey(chunkKey) && isChunkMatured(observedChunkTicks, chunkKey, currentTickCounter)) {
                boolean hadShulkers = activeShulkerMap.remove(chunkKey) != null;
                if (fullyObservedChunks.add(chunkKey) || hadShulkers) {
                    dirtyTrackedSet.add(chunkKey);
                    changed = true;
                }
            }
        }
        return changed;
    }

    public static boolean isChunkLoadedWithinRadius(
            ClientLevel level,
            int chunkX,
            int chunkZ,
            double playerX,
            double playerZ
    ) {
        double maxDistX = Math.max(Math.abs(playerX - (double) (chunkX * 16)), Math.abs(playerX - (double) (chunkX * 16 + 16)));
        double maxDistZ = Math.max(Math.abs(playerZ - (double) (chunkZ * 16)), Math.abs(playerZ - (double) (chunkZ * 16 + 16)));
        return maxDistX * maxDistX + maxDistZ * maxDistZ <= 1024.0 && level.getChunkSource().hasChunk(chunkX, chunkZ);
    }

    public static void refreshNearbyLoadedChunkTimestamps(
            ClientLevel level,
            double playerX,
            double playerZ,
            long currentTick,
            HashMap<Long, Long> observedChunkTicks
    ) {
        observedChunkTicks.keySet().removeIf(
                packed -> !isChunkLoadedWithinRadius(level, ChunkPos.getX(packed), ChunkPos.getZ(packed), playerX, playerZ)
        );
        int minChunkX = Mth.floor((playerX - 32.0) / 16.0);
        int maxChunkX = Mth.floor((playerX + 32.0) / 16.0);
        int minChunkZ = Mth.floor((playerZ - 32.0) / 16.0);
        int maxChunkZ = Mth.floor((playerZ + 32.0) / 16.0);

        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                if (isChunkLoadedWithinRadius(level, chunkX, chunkZ, playerX, playerZ)) {
                    observedChunkTicks.putIfAbsent(ChunkPos.pack(chunkX, chunkZ), currentTick);
                }
            }
        }
    }

    public static boolean isChunkMatured(HashMap<Long, Long> observedChunkTicks, long chunkKey, long currentTick) {
        Long firstSeen = observedChunkTicks.get(chunkKey);
        return firstSeen != null && currentTick - firstSeen >= 10L;
    }

    public static final class ChunkSectionSnapshot {
        private final long generation;
        private final int chunkX;
        private final int chunkZ;
        private final int minSectionY;
        private final PalettedContainer[] sections;

        public ChunkSectionSnapshot(
                long generation,
                int chunkX,
                int chunkZ,
                int minSectionY,
                PalettedContainer[] sections
        ) {
            this.generation = generation;
            this.chunkX = chunkX;
            this.chunkZ = chunkZ;
            this.minSectionY = minSectionY;
            this.sections = sections;
        }

        public long getGeneration() {
            return this.generation;
        }

        public int getChunkX() {
            return this.chunkX;
        }

        public int getChunkZ() {
            return this.chunkZ;
        }

        public int getMinSectionY() {
            return this.minSectionY;
        }

        public PalettedContainer[] getSections() {
            return this.sections;
        }
    }

    public static final class CachedChunkRegion {
        private final long lastTimestamp;
        private final int minX;
        private final int minY;
        private final int minZ;
        private final int maxX;
        private final int maxY;
        private final int maxZ;

        public CachedChunkRegion(
                long lastTimestamp,
                int minX,
                int minY,
                int minZ,
                int maxX,
                int maxY,
                int maxZ
        ) {
            this.lastTimestamp = lastTimestamp;
            this.minX = minX;
            this.minY = minY;
            this.minZ = minZ;
            this.maxX = maxX;
            this.maxY = maxY;
            this.maxZ = maxZ;
        }

        public long getLastTimestamp() {
            return this.lastTimestamp;
        }

        public boolean intersects(int boxMinX, int boxMinY, int boxMinZ, int boxMaxX, int boxMaxY, int boxMaxZ) {
            return this.maxX >= boxMinX
                    && this.minX <= boxMaxX
                    && this.maxY >= boxMinY
                    && this.minY <= boxMaxY
                    && this.maxZ >= boxMinZ
                    && this.minZ <= boxMaxZ;
        }

        @Override
        public String toString() {
            if (this.minY == Integer.MIN_VALUE) {
                return "chunk " + this.minX + " " + this.minZ;
            }
            String blockName = resolveBlockNameAt(this.minX, this.minY, this.minZ);
            return blockName + " at " + this.minX + " " + this.minY + " " + this.minZ;
        }

        private static String resolveBlockNameAt(int x, int y, int z) {
            ClientLevel level = MinecraftAccessor.getLevel();
            if (level == null) {
                return null;
            }
            BlockState state = level.getBlockState(new BlockPos(x, y, z));
            if (state == null || state.getBlock() == null) {
                return null;
            }
            MutableComponent name = state.getBlock().getName();
            return name != null ? name.getString() : null;
        }
    }
}
