package zip.nebula.client.util.pathfinding;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.feature.routes.waypoint.EtherwarpTarget;
import zip.nebula.client.util.io.LittleEndianByteWriter;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.aotv.AotvLanding;
import zip.nebula.client.util.pathfinding.engine.PathBinaryReader;
import zip.nebula.client.util.pathfinding.engine.PlayerPostureState;
import zip.nebula.client.util.pathfinding.engine.ReplanContext;
import zip.nebula.client.util.pathfinding.engine.SmoothRules;
import zip.nebula.client.util.pathfinding.engine.SurfaceInfo;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpStop;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneOpcodeRouter;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneOpcodes;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneWorldState;
import zip.nebula.client.util.pathfinding.search.PathPlan;
import zip.nebula.client.util.pathfinding.search.PlanRequest;
import zip.nebula.client.util.pathfinding.search.SearchBudget;
import zip.nebula.client.util.pathfinding.walk.WalkCosts;
import zip.nebula.client.util.pathfinding.walk.WalkPath;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.human.MouseGcdGrid;

public final class NativePathfinderBridge {
    public static final NativePathfinderBridge INSTANCE = new NativePathfinderBridge();
    public static volatile boolean engineReady = true;
    public static final AtomicInteger nextSearchId = new AtomicInteger(1);
    public static final AtomicInteger nextPlanId = new AtomicInteger(1);

    public final void pushBlockUpdates(long[] packedPositions, int[] stateIds, int count) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        writer.resolveCount(count);
        for (int i = 0; i < count; i++) {
            writer.resolveBlockPos(BlockPos.of(packedPositions[i]));
            writer.resolveCountSecondary(stateIds[i]);
        }
        this.invokeOpcode(HyperlaneOpcodes.OPC_PUSH_BLOCK_UPDATES, writer.getFlagByte());
    }

    public static final Unit writeBlockPosPair(LittleEndianByteWriter writer, Pair pair) {
        writer.resolveBlockPos((BlockPos) pair.getFirst());
        writer.resolveBlockPos((BlockPos) pair.getSecond());
        return Unit.INSTANCE;
    }

    public final Object initializeEngine(Continuation continuation) {
        engineReady = true;
        NebulaClient.INSTANCE.getLOGGER().info("Successfully loaded Hyperlane engine.");
        return Unit.INSTANCE;
    }

    public final void setActiveWorldName(String worldName) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        writer.resolveText(worldName);
        this.invokeOpcode(HyperlaneOpcodes.OPC_SET_ACTIVE_WORLD_NAME, writer.getFlagByte());
    }

    public static final Unit writeWalkTargetBlockPos(LittleEndianByteWriter writer, BlockPos pos) {
        writer.resolveBlockPos(pos);
        return Unit.INSTANCE;
    }

    public final int allocateSearchId() {
        int id = nextSearchId.getAndIncrement();
        return id == 0 ? nextSearchId.getAndIncrement() : id;
    }

    private PathBinaryReader invokeOpcode(int opcode, byte[] payload) {
        byte[] out = HyperlaneOpcodeRouter.dispatch(opcode, payload != null ? payload : new byte[0]);
        if (out == null || (out.length == 1 && out[0] == -1)) {
            return new PathBinaryReader(new byte[0]);
        }
        return new PathBinaryReader(out);
    }

    public final boolean loadBlockRegistryPalette(byte[] payload) {
        PathBinaryReader reader = this.invokeOpcode(HyperlaneOpcodes.OPC_LOAD_PALETTE, payload);
        boolean ok = !reader.isBinaryReader();
        if (ok) {
            engineReady = true;
        }
        return ok;
    }

    public final boolean isReady() {
        engineReady = true;
        return true;
    }

    private Object awaitEngineHandshake(Continuation continuation) {
        return Unit.INSTANCE;
    }

    public final void setEngineDataDirectory(String directory) {
        HyperlaneWorldState.INSTANCE.setDataDirectory(directory);
    }

    public final List applyTuningParams(Map map) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        writer.resolveCount(map.size());
        for (Map.Entry entry : ((Iterable<Map.Entry>) map.entrySet())) {
            String key = (String) entry.getKey();
            float amount = ((Number) entry.getValue()).floatValue();
            writer.resolveText(key).resolveFactor(amount);
        }
        PathBinaryReader reader = this.invokeOpcode(HyperlaneOpcodes.OPC_APPLY_OR_RESET_TUNING, writer.getFlagByte());
        if (reader.isBinaryReader()) {
            return CollectionsKt.toList(map.keySet());
        }
        int unknownCount = reader.getBinaryReaderNow();
        ArrayList<String> unknown = new ArrayList<>(unknownCount);
        for (int i = 0; i < unknownCount; i++) {
            unknown.add(reader.getText());
        }
        return unknown;
    }

    public final Vec3 raycastTeleportPoint(Vec3 feet, double eyeHeight, Rotation rotation, int distance) {
        AotvLanding landing = this.raycastTeleport(feet, eyeHeight, rotation, distance);
        return landing != null ? landing.getFeet() : null;
    }

    public static final Unit writeGoalVec3(LittleEndianByteWriter writer, Vec3 vec) {
        writer.resolvePosition(vec);
        return Unit.INSTANCE;
    }

    public final Pair computeHybridPlan(PlanRequest planRequest) {
        int planId = nextPlanId.getAndIncrement();
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        planRequest.getBudget().writeTo(writer);
        writer.resolveCount(planId);
        PathfinderBridgeCodec.serializePlanRequest(writer, planRequest);
        PathBinaryReader reader = this.invokeOpcode(HyperlaneOpcodes.OPC_COMPUTE_HYBRID_PLAN, writer.getFlagByte());
        return TuplesKt.to(planId, PathfinderBridgeCodec.readPlanResult(reader));
    }

    public final Pair loadMapCacheFile(String worldName, String filePath) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        writer.resolveText(worldName).resolveText(filePath);
        PathBinaryReader reader = this.invokeOpcode(HyperlaneOpcodes.OPC_LOAD_MAP_CACHE, writer.getFlagByte());
        if (reader.isBinaryReader()) {
            return TuplesKt.to(false, 0);
        }
        return TuplesKt.to(reader.shouldBinaryReader(), reader.getBinaryReaderNow());
    }

    public static final Unit writePlanBlockPos(LittleEndianByteWriter writer, BlockPos pos) {
        writer.resolveBlockPos(pos);
        return Unit.INSTANCE;
    }

    public final PathPlan retargetPlanPosition(
        int planId,
        Vec3 from,
        Vec3 goal,
        PlayerPostureState posture,
        SearchBudget budget
    ) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        budget.writeTo(writer);
        writer.resolveCount(planId);
        writer.resolvePosition(from);
        writer.resolvePosition(goal);
        writer.resolveCountPrimary(posture.getCount());
        PathBinaryReader reader = this.invokeOpcode(HyperlaneOpcodes.OPC_RETARGET_PLAN_POSITION, writer.getFlagByte());
        return PathfinderBridgeCodec.readPlanResult(reader);
    }

    public final int saveMapCacheFile(String filePath) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        writer.resolveText(filePath);
        PathBinaryReader reader = this.invokeOpcode(HyperlaneOpcodes.OPC_SAVE_MAP_CACHE, writer.getFlagByte());
        return reader.isBinaryReader() ? 0 : reader.getBinaryReaderNow();
    }

    public final Integer queryMapFileVersion(String filePath) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        writer.resolveText(filePath);
        PathBinaryReader reader = this.invokeOpcode(HyperlaneOpcodes.OPC_QUERY_MAP_FILE_VERSION, writer.getFlagByte());
        if (reader.isBinaryReader()) {
            throw new IllegalStateException("The pathfinder didn't answer a map's version");
        }
        boolean valid = reader.shouldBinaryReader();
        int version = reader.getBinaryReaderNow();
        return valid ? version : null;
    }

    public final void uploadChunkBatch(byte[] payload) {
        this.invokeOpcode(HyperlaneOpcodes.OPC_UPLOAD_CHUNK_BATCH, payload);
    }

    public static WalkPath findWalkPathDefault(
        NativePathfinderBridge bridge,
        Vec3 start,
        List goals,
        WalkCosts walkCosts,
        float radius,
        boolean smooth,
        SmoothRules smoothRules,
        SearchBudget searchBudget,
        List avoid,
        int mask,
        Object marker
    ) {
        if ((mask & 8) != 0) {
            radius = 0.0F;
        }
        if ((mask & 16) != 0) {
            smooth = true;
        }
        if ((mask & 32) != 0) {
            smoothRules = new SmoothRules(false, null, 3, null);
        }
        if ((mask & 64) != 0) {
            searchBudget = new SearchBudget(0, 0, 0, 7, null);
        }
        if ((mask & 128) != 0) {
            avoid = CollectionsKt.emptyList();
        }
        return bridge.findWalkPath(start, goals, walkCosts, radius, smooth, smoothRules, searchBudget, avoid);
    }

    public final AotvLanding raycastTeleport(Vec3 feet, double eyeHeight, Rotation rotation, int distance) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        writer.resolvePosition(feet);
        writer.resolveDistance(eyeHeight);
        writer.resolveTarget(rotation);
        writer.resolveCountAlternate(distance);
        PathBinaryReader reader = this.invokeOpcode(HyperlaneOpcodes.OPC_RAYCAST_TELEPORT, writer.getFlagByte());
        if (reader.isBinaryReader() || !reader.shouldBinaryReader()) {
            return null;
        }
        return new AotvLanding(reader.getPosition(), reader.shouldBinaryReader());
    }

    public final PathPlan retargetPlanFull(int planId, ReplanContext replanContext, SearchBudget searchBudget) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        PathfinderBridgeCodec.serializeReplanFull(writer, planId, replanContext, searchBudget);
        PathBinaryReader reader = this.invokeOpcode(HyperlaneOpcodes.OPC_RETARGET_PLAN_FULL, writer.getFlagByte());
        return PathfinderBridgeCodec.readPlanResult(reader);
    }

    public static final Unit writePlanExclusionRegion(LittleEndianByteWriter writer, SpatialRegion region) {
        writer.resolveTargetAlt(region);
        return Unit.INSTANCE;
    }

    public final List listTuningParams() {
        PathBinaryReader reader = this.invokeOpcode(HyperlaneOpcodes.OPC_LIST_TUNING_PARAMS, new byte[0]);
        if (reader.isBinaryReader()) {
            return CollectionsKt.emptyList();
        }
        int count = reader.getBinaryReaderNow();
        ArrayList<TuningParam> params = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            params.add(new TuningParam(
                reader.getText(),
                reader.getBinaryReader(),
                reader.getBinaryReader(),
                reader.shouldBinaryReader(),
                reader.getText()
            ));
        }
        return params;
    }

    public final void releasePlan(int planId) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        writer.resolveCount(planId);
        this.invokeOpcode(HyperlaneOpcodes.OPC_RELEASE_PLAN, writer.getFlagByte());
    }

    public final void cancelSearch(int requestId) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        writer.resolveCount(requestId);
        this.invokeOpcode(HyperlaneOpcodes.OPC_CANCEL_SEARCH, writer.getFlagByte());
    }

    public final void clearChunkPositions(Map map) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        writer.resolveCount(map.size());
        for (Map.Entry entry : ((Iterable<Map.Entry>) map.entrySet())) {
            long packedChunk = ((Number) entry.getKey()).longValue();
            Collection positions = (Collection) entry.getValue();
            writer.resolveCountAlternate(ChunkPos.getX(packedChunk));
            writer.resolveCountAlternate(ChunkPos.getZ(packedChunk));
            writer.resolveCountSecondary(positions.size());
            for (Object posObj : positions) {
                long packedPos = ((Number) posObj).longValue();
                writer.resolveBlockPos(BlockPos.of(packedPos));
            }
        }
        this.invokeOpcode(HyperlaneOpcodes.OPC_CLEAR_CHUNK_POSITIONS, writer.getFlagByte());
    }

    public final void resetTuningParams() {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        writer.resolveCount(-1);
        this.invokeOpcode(HyperlaneOpcodes.OPC_APPLY_OR_RESET_TUNING, writer.getFlagByte());
    }

    public final int getBlockStateId(BlockPos pos) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        writer.resolveBlockPos(pos);
        PathBinaryReader reader = this.invokeOpcode(HyperlaneOpcodes.OPC_GET_BLOCK_STATE_ID, writer.getFlagByte());
        return reader.isBinaryReader() ? -1 : reader.getBinaryReaderDirect();
    }

    public final Pair pollSearchProgress(int requestId) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        writer.resolveCount(requestId);
        PathBinaryReader reader = this.invokeOpcode(HyperlaneOpcodes.OPC_POLL_SEARCH_PROGRESS, writer.getFlagByte());
        if (reader.isBinaryReader() || !reader.shouldBinaryReader()) {
            return null;
        }
        return TuplesKt.to(reader.getBinaryReaderNow(), reader.getText());
    }

    public final EtherwarpStop raycastEtherwarp(Vec3 eyePos, Rotation rotation, double range, float jitterDeg) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        writer.resolvePosition(eyePos);
        writer.resolveTarget(rotation);
        writer.resolveDistance(range);
        writer.resolveFactor(jitterDeg);
        PathBinaryReader reader = this.invokeOpcode(HyperlaneOpcodes.OPC_RAYCAST_ETHERWARP, writer.getFlagByte());
        if (reader.isBinaryReader() || !reader.shouldBinaryReader()) {
            return null;
        }
        return new EtherwarpStop(reader.getBlockPos(), reader.shouldBinaryReader(), reader.shouldBinaryReader());
    }

    public final WalkPath findWalkPath(
        Vec3 start,
        List goals,
        WalkCosts walkCosts,
        float radius,
        boolean smooth,
        SmoothRules smoothRules,
        SearchBudget searchBudget,
        List avoid
    ) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        searchBudget.writeTo(writer);
        PathfinderBridgeCodec.serializeWalkRequest(writer, start, goals, walkCosts, radius, smooth, smoothRules, avoid);
        PathBinaryReader reader = this.invokeOpcode(HyperlaneOpcodes.OPC_FIND_WALK_PATH, writer.getFlagByte());
        return PathfinderBridgeCodec.readWalkPathResult(reader);
    }

    public static final Object accessAwaitEngineHandshake(NativePathfinderBridge bridge, Continuation continuation) {
        return bridge.awaitEngineHandshake(continuation);
    }

    public final SurfaceInfo querySurfaceAtBlock(BlockPos pos) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        writer.resolveBlockPos(pos);
        PathBinaryReader reader = this.invokeOpcode(HyperlaneOpcodes.OPC_QUERY_SURFACE_AT_BLOCK, writer.getFlagByte());
        if (reader.isBinaryReader() || !reader.shouldBinaryReader()) {
            return null;
        }
        return new SurfaceInfo(
            reader.getBlockPos(),
            (double) reader.getBinaryReader(),
            reader.getBinaryReaderFast(),
            reader.getPosition()
        );
    }

    public final short[] readChunkSectionStates(int chunkX, int sectionY, int chunkZ) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        writer.resolveCountAlternate(chunkX).resolveCountAlternate(sectionY).resolveCountAlternate(chunkZ);
        PathBinaryReader reader = this.invokeOpcode(HyperlaneOpcodes.OPC_READ_CHUNK_SECTION_STATES, writer.getFlagByte());
        if (reader.isBinaryReader() || !reader.shouldBinaryReader()) {
            return null;
        }
        if (reader.shouldBinaryReader()) {
            return new short[]{(short) reader.getBinaryReaderFast()};
        }
        short[] states = new short[4096];
        for (int i = 0; i < 4096; i++) {
            states[i] = (short) reader.getBinaryReaderFast();
        }
        return states;
    }

    public final Double measureLineWalkCost(Vec3 from, Vec3 to) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        writer.resolvePosition(from).resolvePosition(to);
        PathBinaryReader reader = this.invokeOpcode(HyperlaneOpcodes.OPC_MEASURE_LINE_WALK_COST, writer.getFlagByte());
        if (reader.isBinaryReader() || !reader.shouldBinaryReader()) {
            return null;
        }
        return reader.getBinaryReaderCached();
    }

    public static EtherwarpStop raycastEtherwarpDefault(
        NativePathfinderBridge bridge,
        Vec3 eyePos,
        Rotation rotation,
        double range,
        float jitterDeg,
        int mask,
        Object marker
    ) {
        if ((mask & 8) != 0) {
            jitterDeg = 0.0F;
        }
        return bridge.raycastEtherwarp(eyePos, rotation, range, jitterDeg);
    }

    public final LineCheck checkDirectLine(Vec3 from, Vec3 to) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        writer.resolvePosition(from).resolvePosition(to);
        PathBinaryReader reader = this.invokeOpcode(HyperlaneOpcodes.OPC_CHECK_DIRECT_LINE, writer.getFlagByte());
        if (reader.isBinaryReader()) {
            return new LineCheck(false, true, false);
        }
        return new LineCheck(reader.shouldBinaryReader(), reader.shouldBinaryReader(), reader.shouldBinaryReader());
    }

    public final WalkIndexStatus getWalkIndexStatus() {
        PathBinaryReader reader = this.invokeOpcode(HyperlaneOpcodes.OPC_GET_WALK_INDEX_STATUS, new byte[0]);
        if (reader.isBinaryReader()) {
            return null;
        }
        return new WalkIndexStatus(
            reader.shouldBinaryReader(),
            reader.shouldBinaryReader(),
            reader.shouldBinaryReader(),
            reader.shouldBinaryReader(),
            reader.shouldBinaryReader(),
            reader.shouldBinaryReader(),
            reader.getBinaryReaderNow(),
            reader.getBinaryReaderNow(),
            reader.getBinaryReaderNow()
        );
    }

    public final SurfaceInfo querySurfaceAtPoint(Vec3 point) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        writer.resolvePosition(point);
        PathBinaryReader reader = this.invokeOpcode(HyperlaneOpcodes.OPC_QUERY_SURFACE_AT_POINT, writer.getFlagByte());
        if (reader.isBinaryReader() || !reader.shouldBinaryReader()) {
            return null;
        }
        return new SurfaceInfo(
            reader.getBlockPos(),
            (double) reader.getBinaryReader(),
            reader.getBinaryReaderFast(),
            reader.getPosition()
        );
    }

    public static final Unit writeExclusionAabb(LittleEndianByteWriter writer, AABB bounds) {
        writer.resolveBoundingBox(bounds);
        return Unit.INSTANCE;
    }

    public static final Unit writeWalkExclusionRegion(LittleEndianByteWriter writer, SpatialRegion region) {
        writer.resolveTargetAlt(region);
        return Unit.INSTANCE;
    }

    public final boolean isEtherwarpLandingValid(BlockPos pos) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        writer.resolveBlockPos(pos);
        PathBinaryReader reader = this.invokeOpcode(HyperlaneOpcodes.OPC_IS_ETHERWARP_LANDING_VALID, writer.getFlagByte());
        return !reader.isBinaryReader() && reader.shouldBinaryReader();
    }

    public final void updateMovementProfile(WalkCosts walkCosts) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        walkCosts.writeCostsToBuffer(writer);
        this.invokeOpcode(HyperlaneOpcodes.OPC_UPDATE_MOVEMENT_PROFILE, writer.getFlagByte());
    }

    public final boolean hasDirectLineOfWalk(Vec3 from, Vec3 to) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        writer.resolvePosition(from).resolvePosition(to);
        PathBinaryReader reader = this.invokeOpcode(HyperlaneOpcodes.OPC_HAS_DIRECT_LINE_OF_WALK, writer.getFlagByte());
        return !reader.isBinaryReader() && reader.shouldBinaryReader();
    }

    public static final Unit writeWarpNode(LittleEndianByteWriter writer, EtherwarpTarget target) {
        target.writeToBuffer(writer);
        return Unit.INSTANCE;
    }

    public final long[] listCachedChunksInRect(int minX, int minZ, int maxX, int maxZ) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        writer.resolveCountAlternate(minX)
            .resolveCountAlternate(minZ)
            .resolveCountAlternate(maxX)
            .resolveCountAlternate(maxZ);
        PathBinaryReader reader = this.invokeOpcode(HyperlaneOpcodes.OPC_LIST_CACHED_CHUNKS_IN_RECT, writer.getFlagByte());
        if (reader.isBinaryReader()) {
            return new long[0];
        }
        int count = reader.getBinaryReaderNow();
        long[] chunks = new long[count];
        for (int i = 0; i < count; i++) {
            chunks[i] = ChunkPos.pack(reader.getBinaryReaderDirect(), reader.getBinaryReaderDirect());
        }
        return chunks;
    }

    public final List getWalkGraphEdges(BlockPos pos) {
        LittleEndianByteWriter writer = new LittleEndianByteWriter(0, 1, null);
        writer.resolveBlockPos(pos);
        PathBinaryReader reader = this.invokeOpcode(HyperlaneOpcodes.OPC_GET_WALK_GRAPH_EDGES, writer.getFlagByte());
        if (reader.isBinaryReader()) {
            return CollectionsKt.emptyList();
        }
        int count = reader.getBinaryReaderFast();
        ArrayList<EdgeInfo> edges = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            edges.add(new EdgeInfo(reader.getBlockPos(), reader.getBinaryReader(), reader.getBinaryReaderSafe()));
        }
        return edges;
    }

    public static final class InitializeEngineContinuation extends ContinuationImpl {
        public Object result;
        public final NativePathfinderBridge this$0;
        public int label;

        public InitializeEngineContinuation(NativePathfinderBridge this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.label |= Integer.MIN_VALUE;
            return this.this$0.initializeEngine(this);
        }
    }

    public record LineCheck(boolean exists, boolean hasBigYChange, boolean hasLiquid) {
        public boolean isExists() {
            return this.exists;
        }
    }

    public record TuningParam(String name, float value, float defaultValue, boolean baked, String doc) {
        public String getName() {
            return this.name;
        }

        public float getValue() {
            return this.value;
        }

        public float getDefaultValue() {
            return this.defaultValue;
        }

        public boolean isBaked() {
            return this.baked;
        }

        public String getDoc() {
            return this.doc;
        }
    }

    public record EdgeInfo(BlockPos to, float rise, int kind) {
        public BlockPos getTo() {
            return this.to;
        }

        public float getRise() {
            return this.rise;
        }

        public int getKind() {
            return this.kind;
        }
    }

    public static final class HandshakeContinuation extends ContinuationImpl {
        public Object spilledFirst;
        public Object spilledSecond;
        public Object spilledThird;
        public Object spilledFourth;
        public Object spilledFifth;
        public Object spilledSixth;
        public Object spilledSeventh;
        public Object result;
        public final NativePathfinderBridge this$0;
        public int label;

        public HandshakeContinuation(NativePathfinderBridge this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
        }

        @Override
        public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.label |= Integer.MIN_VALUE;
            return NativePathfinderBridge.accessAwaitEngineHandshake(this.this$0, this);
        }
    }

    public record WalkIndexStatus(
        boolean playerKnown,
        boolean hasWalkIndex,
        boolean walkIndexMatchesPlayer,
        boolean componentsReady,
        boolean roadmapBuilt,
        boolean roadmapRequested,
        int roadmapRowsBuilt,
        int roadmapTotalRows,
        int chunkCount
    ) {
        public boolean isWalkIndexReady() {
            return this.walkIndexMatchesPlayer && this.componentsReady;
        }

        public int getRoadmapTotalRows() {
            return this.roadmapTotalRows;
        }

        public boolean isRoadmapRequested() {
            return this.roadmapRequested;
        }

        public boolean isWalkIndexMatchesPlayer() {
            return this.walkIndexMatchesPlayer;
        }

        public boolean isRoadmapBuilt() {
            return this.roadmapBuilt;
        }

        public boolean isComponentsReady() {
            return this.componentsReady;
        }

        public int getRoadmapRowsBuilt() {
            return this.roadmapRowsBuilt;
        }

        @Override
        public String toString() {
            String playerLabel = this.playerKnown ? "player known" : "player unknown";
            return playerLabel
                + ", "
                + this.formatWalkIndexSummary()
                + ", "
                + this.formatRoadmapSummary()
                + ", "
                + this.chunkCount
                + " chunks";
        }

        private String formatWalkIndexSummary() {
            if (!this.hasWalkIndex) {
                return "no walk index";
            }
            if (!this.walkIndexMatchesPlayer) {
                return "a walk index not for this world or player yet";
            }
            if (!this.componentsReady) {
                return "a walk index for the player, components still being worked out";
            }
            return "a walk index for the player";
        }

        private String formatRoadmapSummary() {
            if (this.roadmapBuilt) {
                return "roadmap built (" + this.roadmapRowsBuilt + " rows)";
            }
            if (this.roadmapTotalRows > 0) {
                return "roadmap " + this.roadmapRowsBuilt + " of " + this.roadmapTotalRows + " rows";
            }
            return this.roadmapRequested ? "roadmap asked for" : "no roadmap";
        }
    }

    public static final class LookTargetApplier {
        public static final void applyLookTarget(LittleEndianByteWriter writer, MouseGcdGrid grid) {
            PathfinderBridgeCodec.applyLookTarget(writer, grid);
        }
    }
}
