package zip.nebula.client.feature.dungeonutils.room;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.collections.ArraysKt;
import kotlin.collections.SetsKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.functions.Function1;
import kotlin.math.MathKt;
import kotlin.text.Charsets;
import kotlinx.serialization.SerializationException;
import kotlinx.serialization.internal.LinkedHashSetSerializer;
import kotlinx.serialization.json.Json;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.dungeonutils.map.DungeonGridCell;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class DungeonRoomCatalog {
    public static final DungeonRoomCatalog INSTANCE = new DungeonRoomCatalog();
    public static final Set<RoomData> entries;
    public static final Map<Integer, RoomData> secondaryEntries;

    private static final int DUNGEON_ORIGIN_XZ = -185;
    private static final int ROOM_STRIDE = 32;
    private static final int GRID_DIMENSION = 6;

    static {
        try {
            entries = loadRoomDataSet();
            Map<Integer, RoomData> coreMap = new LinkedHashMap<>();
            for (RoomData roomData : entries) {
                for (Object coreObj : roomData.getCores()) {
                    coreMap.put(((Number) coreObj).intValue(), roomData);
                }
            }
            secondaryEntries = Map.copyOf(coreMap);
        } catch (Throwable ex) {
            throw KotlinResultUtils.sneakyThrow(ex);
        }
    }

    private DungeonRoomCatalog() {
    }

    private static Set<RoomData> loadRoomDataSet() {
        try {
            Json json = NebulaRuntime.getJSON();
            Resource resource = MinecraftAccessor.getInstance()
                .getResourceManager()
                .getResource(NebulaRuntime.resolveNebula("dungeons/rooms.json"))
                .get();
            try (InputStream stream = resource.open();
                 BufferedReader reader = new BufferedReader(new InputStreamReader(stream, Charsets.UTF_8), 8192)) {
                String text = TextStreamsKt.readText(reader);
                json.getSerializersModule();
                @SuppressWarnings("unchecked")
                Set<RoomData> decoded = (Set<RoomData>) json.decodeFromString(
                    new LinkedHashSetSerializer<>(RoomData.COMPANION.createSerializer()),
                    text
                );
                return decoded;
            }
        } catch (SerializationException ex) {
            NebulaClient.INSTANCE.getLOGGER().error("Error parsing room data.", ex);
            return SetsKt.emptySet();
        } catch (IllegalArgumentException | NoSuchElementException ex) {
            NebulaClient.INSTANCE.getLOGGER().error("Error parsing rooms data.", ex);
            return SetsKt.emptySet();
        } catch (Exception ex) {
            NebulaClient.INSTANCE.getLOGGER().error("Error reading rooms data.", ex);
            return SetsKt.emptySet();
        }
    }

    public final RoomData resolveSecondaryEntries(int coreHash) {
        return secondaryEntries.get(coreHash);
    }

    public final Pair<Integer, Integer> resolvePair(int worldX, int worldZ) {
        int gridX = MathKt.roundToInt((float) (worldX - DUNGEON_ORIGIN_XZ) / (float) ROOM_STRIDE);
        int gridZ = MathKt.roundToInt((float) (worldZ - DUNGEON_ORIGIN_XZ) / (float) ROOM_STRIDE);
        return new Pair<>(gridX * ROOM_STRIDE + DUNGEON_ORIGIN_XZ, gridZ * ROOM_STRIDE + DUNGEON_ORIGIN_XZ);
    }

    public final DungeonRoom resolveEntry(BlockPos pos) {
        int cellX = (pos.getX() - DUNGEON_ORIGIN_XZ + 15) >> 5;
        int cellZ = (pos.getZ() - DUNGEON_ORIGIN_XZ + 15) >> 5;
        if (cellX < 0 || cellX >= GRID_DIMENSION || cellZ < 0 || cellZ >= GRID_DIMENSION) {
            return null;
        }
        DungeonGridCell cell = ArraysKt.getOrNull(
            DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray(),
            cellX * 2 + cellZ * 22
        );
        return cell instanceof DungeonRoom room ? room : null;
    }

    public final LevelChunk resolveLevelChunk(int worldX, int worldZ) {
        ClientLevel level = MinecraftAccessor.getLevel();
        ChunkAccess chunk = level != null ? level.getChunk(worldX >> 4, worldZ >> 4, ChunkStatus.FULL, false) : null;
        return chunk instanceof LevelChunk levelChunk ? levelChunk : null;
    }

    public final boolean canHandleCount(int worldX, int worldZ) {
        return this.resolveLevelChunk(worldX, worldZ) != null;
    }

    public final Integer resolveCount(int worldX, int worldZ) {
        LevelChunk chunk = this.resolveLevelChunk(worldX, worldZ);
        if (chunk == null) {
            return null;
        }
        MutableBlockPos cursor = new MutableBlockPos(worldX, 0, worldZ);
        return RoomColumnHasher.INSTANCE.hashColumn(y -> resolveBlock(chunk, cursor, KotlinReflectBridge.unboxInt(y)));
    }

    public final Integer resolveCountSecondary(int worldX, int worldZ) {
        LevelChunk chunk = this.resolveLevelChunk(worldX, worldZ);
        if (chunk == null) {
            return null;
        }
        MutableBlockPos cursor = new MutableBlockPos(worldX, 0, worldZ);
        for (int y = 256; y >= 0; y--) {
            BlockState state = chunk.getBlockState(cursor.setY(y));
            if (!state.isAir() && !Objects.equals(state.getBlock(), Blocks.GOLD_BLOCK)) {
                return y;
            }
        }
        return 0;
    }

    public static final Block resolveBlock(LevelChunk chunk, MutableBlockPos cursor, int y) {
        return chunk.getBlockState(cursor.setY(y)).getBlock();
    }

    public static final class RoomColumnHasher {
        public static final RoomColumnHasher INSTANCE = new RoomColumnHasher();
        public static final IdentityHashMap<Block, Integer> BLOCK_HASH_CACHE = new IdentityHashMap<>();
        public static final Set<String> IGNORED_BLOCK_IDS = SetsKt.setOf(
            "minecraft:chest",
            "minecraft:trapped_chest",
            "minecraft:piston_head",
            "minecraft:moving_piston",
            "minecraft:water",
            "minecraft:lava",
            "minecraft:fire",
            "minecraft:soul_fire"
        );

        private RoomColumnHasher() {
        }

        public final int hashColumn(Function1 blockAtY) {
            int hash = 1;
            for (int y = 140; y > 11; y--) {
                Block block = (Block) blockAtY.invoke(y);
                Integer blockHash = BLOCK_HASH_CACHE.get(block);
                if (blockHash == null) {
                    String id = BuiltInRegistries.BLOCK.getKey(block).toString();
                    String normalized = (!IGNORED_BLOCK_IDS.contains(id) && !id.endsWith("_planks")) ? id : "minecraft:air";
                    blockHash = normalized.hashCode();
                    BLOCK_HASH_CACHE.put(block, blockHash);
                }
                hash = hash * 31 + blockHash;
            }
            return hash;
        }
    }
}
