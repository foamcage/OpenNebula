package zip.nebula.client.util.pathfinding.hyperlane.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.aotv.AotvLanding;
import zip.nebula.client.util.pathfinding.engine.SurfaceInfo;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpStop;
import zip.nebula.client.util.pathfinding.grid.BlockStateTableSerializer;
import zip.nebula.client.util.pathfinding.walk.WalkCosts;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;

public final class HyperlaneWorldState {
    public static final HyperlaneWorldState INSTANCE = new HyperlaneWorldState();

    private static final WalkCosts DEFAULT_MOVEMENT_PROFILE = new WalkCosts(
        0.0F,
        3.5F,
        1.0F,
        1.2522F,
        0.42F,
        0.2806F,
        0.42F,
        0.08F,
        0.6F,
        true
    );

    private final HyperlaneChunkStore chunkStore = new HyperlaneChunkStore();
    private final HyperlaneTuningRegistry tuningRegistry = new HyperlaneTuningRegistry();

    private volatile HyperlaneBlockPalette palette;
    private volatile String activeWorldName = "";
    private volatile String dataDirectory = "";
    private volatile WalkCosts movementProfile = DEFAULT_MOVEMENT_PROFILE;
    private volatile boolean movementProfileKnown = false;
    private volatile boolean roadmapRequested = false;

    private HyperlaneWorldState() {
    }

    public HyperlaneChunkStore getChunkStore() {
        return this.chunkStore;
    }

    public HyperlaneTuningRegistry getTuningRegistry() {
        return this.tuningRegistry;
    }

    public synchronized byte[] handleLoadPaletteOpcode(byte[] payload) {
        HyperlaneBlockPalette parsed = HyperlaneBlockPalette.parse(payload);
        if (parsed == null) {
            return HyperlaneBinaryCodec.ERROR_RESPONSE;
        }
        this.palette = parsed;
        this.chunkStore.bumpMutationVersion();
        return new HyperlaneBinaryCodec.Writer(8).writeI64(parsed.paletteHash).toByteArray();
    }

    private HyperlaneBlockPalette ensurePalette() {
        HyperlaneBlockPalette cur = this.palette;
        if (cur != null) {
            return cur;
        }
        synchronized (this) {
            cur = this.palette;
            if (cur != null) {
                return cur;
            }
            try {
                if (Block.BLOCK_STATE_REGISTRY.size() > 0) {
                    byte[] table = BlockStateTableSerializer.INSTANCE.serializeBlockStateTable();
                    HyperlaneBlockPalette built = HyperlaneBlockPalette.parse(table);
                    if (built != null) {
                        this.palette = built;
                        return built;
                    }
                }
            } catch (Throwable ignored) {
            }
            return null;
        }
    }

    public boolean isPaletteLoaded() {
        return ensurePalette() != null;
    }

    public long getPaletteHash() {
        HyperlaneBlockPalette p = ensurePalette();
        return p != null ? p.paletteHash : 0L;
    }

    public int getAirStateId() {
        HyperlaneBlockPalette p = ensurePalette();
        return p != null ? p.airStateId : 0;
    }

    public int getStateCount() {
        HyperlaneBlockPalette p = ensurePalette();
        return p != null ? p.size() : 0;
    }

    public boolean isChunkLoaded(int chunkX, int chunkZ) {
        return this.chunkStore.isChunkLoaded(chunkX, chunkZ, getAirStateId());
    }

    public boolean isEntityBlocked(int x, int y, int z) {
        return this.chunkStore.isEntityBlocked(x, y, z);
    }

    public int getBlockStateId(int x, int y, int z) {
        HyperlaneBlockPalette p = ensurePalette();
        int airId = p != null ? p.airStateId : 0;
        int count = p != null ? p.size() : 0;
        return this.chunkStore.getBlockStateId(x, y, z, airId, count);
    }

    public int getBlockStateId(BlockPos pos) {
        if (pos == null) {
            return -1;
        }
        return getBlockStateId(pos.getX(), pos.getY(), pos.getZ());
    }

    public HyperlaneBlockEntry getBlockEntry(int stateId) {
        HyperlaneBlockPalette p = ensurePalette();
        if (p == null) {
            return HyperlaneBlockEntry.AIR_ENTRY;
        }
        return p.getEntry(stateId);
    }

    public HyperlaneBlockEntry getBlockEntryAt(int x, int y, int z) {
        HyperlaneBlockPalette p = ensurePalette();
        if (p == null) {
            return HyperlaneBlockEntry.AIR_ENTRY;
        }
        int id = this.chunkStore.getBlockStateId(x, y, z, p.airStateId, p.size());
        if (id < 0) {
            return p.getEntry(p.airStateId);
        }
        return p.getEntry(id);
    }

    public HyperlaneBlockEntry getBlockEntryAt(BlockPos pos) {
        if (pos == null) {
            return HyperlaneBlockEntry.AIR_ENTRY;
        }
        return getBlockEntryAt(pos.getX(), pos.getY(), pos.getZ());
    }

    public List<AABB> getCollisionBoxes(int stateId) {
        return getBlockEntry(stateId).collisionBoxes;
    }

    public List<AABB> getWorldCollisionBoxes(int x, int y, int z) {
        if (this.chunkStore.isEntityBlocked(x, y, z)) {
            return Collections.singletonList(new AABB(x, y, z, x + 1.0, y + 1.0, z + 1.0));
        }
        HyperlaneBlockEntry entry = getBlockEntryAt(x, y, z);
        if (entry.collisionBoxes.isEmpty()) {
            return Collections.emptyList();
        }
        List<AABB> local = entry.collisionBoxes;
        List<AABB> out = new ArrayList<>(local.size());
        for (int i = 0, n = local.size(); i < n; i++) {
            AABB b = local.get(i);
            out.add(new AABB(
                x + b.minX,
                y + b.minY,
                z + b.minZ,
                x + b.maxX,
                y + b.maxY,
                z + b.maxZ
            ));
        }
        return out;
    }

    public boolean intersectsCollision(AABB worldBox) {
        if (worldBox == null) {
            return false;
        }
        int minX = Mth.floor(worldBox.minX - 0.5);
        int maxX = Mth.floor(worldBox.maxX + 0.5);
        int minY = Mth.floor(worldBox.minY - 0.55);
        int maxY = Mth.floor(worldBox.maxY + 0.05);
        int minZ = Mth.floor(worldBox.minZ - 0.5);
        int maxZ = Mth.floor(worldBox.maxZ + 0.5);

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int y = minY; y <= maxY; y++) {
                    if (this.chunkStore.isEntityBlocked(x, y, z)) {
                        if (worldBox.maxX > x && worldBox.minX < x + 1.0
                            && worldBox.maxY > y && worldBox.minY < y + 1.0
                            && worldBox.maxZ > z && worldBox.minZ < z + 1.0) {
                            return true;
                        }
                    }
                    HyperlaneBlockEntry entry = getBlockEntryAt(x, y, z);
                    List<AABB> boxes = entry.collisionBoxes;
                    if (boxes.isEmpty()) {
                        continue;
                    }
                    for (int i = 0, n = boxes.size(); i < n; i++) {
                        AABB b = boxes.get(i);
                        if (worldBox.maxX > x + b.minX && worldBox.minX < x + b.maxX
                            && worldBox.maxY > y + b.minY && worldBox.minY < y + b.maxY
                            && worldBox.maxZ > z + b.minZ && worldBox.minZ < z + b.maxZ) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public boolean isPassableBody(double feetX, double feetY, double feetZ, double width, double height) {
        double halfW = width * 0.5;
        AABB body = new AABB(
            feetX - halfW + 1.0E-5,
            feetY + 1.0E-5,
            feetZ - halfW + 1.0E-5,
            feetX + halfW - 1.0E-5,
            feetY + height - 1.0E-5,
            feetZ + halfW - 1.0E-5
        );
        return !intersectsCollision(body);
    }

    public SurfaceInfo querySurfaceAtPoint(Vec3 point) {
        if (point == null) {
            return null;
        }
        return querySurfaceAtPoint(point.x, point.y, point.z);
    }

    public SurfaceInfo querySurfaceAtPoint(double x, double y, double z) {
        return HyperlaneSurfaceEvaluator.querySurfaceAtPoint(this, x, y, z);
    }

    public SurfaceInfo querySurfaceAtBlock(BlockPos pos) {
        if (pos == null) {
            return null;
        }
        return querySurfaceAtBlock(pos.getX(), pos.getY(), pos.getZ());
    }

    public SurfaceInfo querySurfaceAtBlock(int x, int y, int z) {
        return HyperlaneSurfaceEvaluator.querySurfaceAtBlock(this, x, y, z);
    }

    public List<NativePathfinderBridge.EdgeInfo> getWalkGraphEdges(BlockPos pos) {
        return getWalkGraphEdges(pos, this.movementProfile);
    }

    public List<NativePathfinderBridge.EdgeInfo> getWalkGraphEdges(BlockPos pos, WalkCosts costs) {
        return HyperlaneSurfaceEvaluator.getWalkGraphEdges(this, pos, costs != null ? costs : this.movementProfile);
    }

    public NativePathfinderBridge.LineCheck checkDirectLine(Vec3 from, Vec3 to) {
        return HyperlaneLineEvaluator.checkDirectLine(this, from, to);
    }

    public Double measureLineWalkCost(Vec3 from, Vec3 to) {
        return measureLineWalkCost(from, to, this.movementProfile);
    }

    public Double measureLineWalkCost(Vec3 from, Vec3 to, WalkCosts costs) {
        return HyperlaneLineEvaluator.measureLineWalkCost(this, from, to, costs);
    }

    public boolean hasDirectLineOfWalk(Vec3 from, Vec3 to) {
        return hasDirectLineOfWalk(from, to, this.movementProfile);
    }

    public boolean hasDirectLineOfWalk(Vec3 from, Vec3 to, WalkCosts costs) {
        return HyperlaneLineEvaluator.hasDirectLineOfWalk(this, from, to, costs);
    }

    public boolean hasClearFlightCorridor(Vec3 from, Vec3 to, double margin) {
        return HyperlaneLineEvaluator.hasClearFlightCorridor(this, from, to, margin);
    }

    public double minObstacleClearance(Vec3 feetPos, double maxRadius) {
        return HyperlaneLineEvaluator.minObstacleClearance(this, feetPos, maxRadius);
    }

    public AotvLanding raycastTeleport(Vec3 feet, double eyeHeight, Rotation rotation, int distance) {
        return HyperlaneRaycastEngine.raycastTeleport(this, feet, eyeHeight, rotation, distance);
    }

    public EtherwarpStop raycastEtherwarp(Vec3 eyePos, Rotation rotation, double range, float jitterDeg) {
        return HyperlaneRaycastEngine.raycastEtherwarp(this, eyePos, rotation, range, jitterDeg);
    }

    public boolean isEtherwarpLandingValid(BlockPos pos) {
        if (pos == null) {
            return false;
        }
        return isEtherwarpLandingValid(pos.getX(), pos.getY(), pos.getZ());
    }

    public boolean isEtherwarpLandingValid(int x, int y, int z) {
        return HyperlaneRaycastEngine.isEtherwarpLandingValid(this, x, y, z);
    }

    public float getTuningFloat(String name, float fallback) {
        return this.tuningRegistry.getFloat(name, fallback);
    }

    public boolean getTuningBool(String name, boolean fallback) {
        return this.tuningRegistry.getBool(name, fallback);
    }

    public WalkCosts getMovementProfile() {
        return this.movementProfile;
    }

    public String getActiveWorldName() {
        return this.activeWorldName;
    }

    public synchronized void setActiveWorldName(String name) {
        String safe = name != null ? name : "";
        if (!Objects.equals(this.activeWorldName, safe)) {
            this.activeWorldName = safe;
            this.chunkStore.clearAll();
        }
    }

    public synchronized void resetWorldForMapLoad(String name) {
        this.activeWorldName = name != null ? name : "";
        this.chunkStore.clearAll();
    }

    public String getDataDirectory() {
        return this.dataDirectory;
    }

    public void setDataDirectory(String dir) {
        this.dataDirectory = dir != null ? dir : "";
    }

    public int getLoadedChunkCount() {
        int count = this.chunkStore.getChunkCount();
        if (count == 0) {
            try {
                LocalPlayer player = MinecraftAccessor.getPlayer();
                if (player != null) {
                    BlockPos p = player.blockPosition();
                    this.chunkStore.getOrPopulateChunk(p.getX() >> 4, p.getZ() >> 4, getAirStateId());
                    count = this.chunkStore.getChunkCount();
                }
            } catch (Throwable ignored) {
            }
        }
        return count;
    }

    public long getWorldMutationVersion() {
        return this.chunkStore.getMutationVersion();
    }

    public byte[] handleSetActiveWorldNameOpcode(byte[] payload) {
        HyperlaneBinaryCodec.Reader reader = new HyperlaneBinaryCodec.Reader(payload);
        String name = reader.readUtf8();
        setActiveWorldName(name);
        return HyperlaneBinaryCodec.EMPTY_RESPONSE;
    }

    public byte[] handleGetBlockStateIdOpcode(byte[] payload) {
        HyperlaneBinaryCodec.Reader reader = new HyperlaneBinaryCodec.Reader(payload);
        int x = reader.readI32();
        int y = reader.readI32();
        int z = reader.readI32();
        int stateId = getBlockStateId(x, y, z);
        return new HyperlaneBinaryCodec.Writer(4).writeI32(stateId).toByteArray();
    }

    public byte[] handleWorldStatsOpcode() {
        int chunks = getLoadedChunkCount();
        long gen = getWorldMutationVersion();
        return new HyperlaneBinaryCodec.Writer(32)
            .writeI32(chunks)
            .writeI64(gen)
            .writeUtf8(this.activeWorldName)
            .toByteArray();
    }

    public byte[] handleUpdateMovementProfileOpcode(byte[] payload) {
        HyperlaneBinaryCodec.Reader reader = new HyperlaneBinaryCodec.Reader(payload);
        float leap = reader.readFiniteF32();
        float liquidStep = reader.readFiniteF32();
        float liquidTransition = reader.readFiniteF32();
        float jumpHeight = reader.readFiniteF32();
        float jumpVelocity = reader.readFiniteF32();
        float sprintSpeed = reader.readFiniteF32();
        float jumpStrength = reader.readFiniteF32();
        float gravity = reader.readFiniteF32();
        float stepHeight = reader.readFiniteF32();
        boolean parkour = reader.readBool();

        this.movementProfile = new WalkCosts(
            leap,
            liquidStep,
            liquidTransition,
            jumpHeight,
            jumpVelocity,
            sprintSpeed,
            jumpStrength,
            gravity,
            stepHeight,
            parkour
        );
        this.movementProfileKnown = true;
        return HyperlaneBinaryCodec.EMPTY_RESPONSE;
    }

    public byte[] handleBuildWalkIndexOpcode() {
        this.roadmapRequested = true;
        int chunks = getLoadedChunkCount();
        boolean ready = isPaletteLoaded() && chunks > 0;
        return new HyperlaneBinaryCodec.Writer(5)
            .writeBool(ready)
            .writeI32(chunks)
            .toByteArray();
    }

    public byte[] handleGetWalkIndexStatusOpcode() {
        int chunks = getLoadedChunkCount();
        boolean paletteReady = isPaletteLoaded();
        boolean playerKnown = this.movementProfileKnown || MinecraftAccessor.getPlayer() != null;
        boolean hasWalkIndex = paletteReady && chunks > 0;
        boolean matchesPlayer = hasWalkIndex && playerKnown;
        boolean componentsReady = hasWalkIndex;
        boolean roadmapBuilt = hasWalkIndex && this.roadmapRequested;
        int rows = roadmapBuilt ? chunks : 0;

        return new HyperlaneBinaryCodec.Writer(18)
            .writeBool(playerKnown)
            .writeBool(hasWalkIndex)
            .writeBool(matchesPlayer)
            .writeBool(componentsReady)
            .writeBool(roadmapBuilt)
            .writeBool(this.roadmapRequested)
            .writeI32(rows)
            .writeI32(chunks)
            .writeI32(chunks)
            .toByteArray();
    }
}
