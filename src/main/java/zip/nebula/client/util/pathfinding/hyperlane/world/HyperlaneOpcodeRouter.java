package zip.nebula.client.util.pathfinding.hyperlane.world;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.util.pathfinding.aotv.AotvLanding;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpStop;
import zip.nebula.client.util.pathfinding.hyperlane.search.HyperlaneSearchDispatcher;
import zip.nebula.client.util.rotation.core.Rotation;

public final class HyperlaneOpcodeRouter {
    private HyperlaneOpcodeRouter() {
    }

    public static byte[] dispatch(int opcode, byte[] payload) {
        byte[] safePayload = payload != null ? payload : HyperlaneBinaryCodec.EMPTY_RESPONSE;
        HyperlaneWorldState world = HyperlaneWorldState.INSTANCE;
        try {
            byte[] prePalette = dispatchPrePaletteOpcode(opcode, safePayload, world);
            if (prePalette != null) {
                return prePalette;
            }
            if (!world.isPaletteLoaded()) {
                return HyperlaneBinaryCodec.ERROR_RESPONSE;
            }
            return dispatchWorldOpcode(opcode, safePayload, world);
        } catch (RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Hyperlane opcode {} dispatch failed", opcode, ex);
            return HyperlaneBinaryCodec.ERROR_RESPONSE;
        }
    }

    private static byte[] dispatchPrePaletteOpcode(int opcode, byte[] payload, HyperlaneWorldState world) {
        return switch (opcode) {
            case HyperlaneOpcodes.OPC_LOAD_PALETTE -> world.handleLoadPaletteOpcode(payload);
            case HyperlaneOpcodes.OPC_CANCEL_SEARCH, HyperlaneOpcodes.OPC_POLL_SEARCH_PROGRESS ->
                HyperlaneSearchDispatcher.dispatchSearchOpcode(opcode, payload, world);
            case HyperlaneOpcodes.OPC_CONFIGURE_THREADS -> handleConfigureThreads(payload, world);
            case HyperlaneOpcodes.OPC_APPLY_OR_RESET_TUNING -> world.getTuningRegistry().handleApplyOrResetOpcode(
                payload,
                world.getChunkStore()::bumpMutationVersion
            );
            case HyperlaneOpcodes.OPC_LIST_TUNING_PARAMS -> world.getTuningRegistry().serializeListOpcode();
            case HyperlaneOpcodes.OPC_QUERY_MAP_FILE_VERSION -> HyperlaneMapCacheIo.handleQueryMapFileVersion(payload);
            case HyperlaneOpcodes.OPC_UPDATE_MOVEMENT_PROFILE -> world.handleUpdateMovementProfileOpcode(payload);
            default -> null;
        };
    }

    private static byte[] handleConfigureThreads(byte[] payload, HyperlaneWorldState world) {
        HyperlaneBinaryCodec.Reader reader = new HyperlaneBinaryCodec.Reader(payload);
        if (!reader.hasRemaining(2)) {
            return HyperlaneBinaryCodec.ERROR_RESPONSE;
        }
        int workerThreads = reader.readU8();
        int searchThreads = reader.readU8();
        world.getTuningRegistry().configureThreads(workerThreads, searchThreads);
        return HyperlaneBinaryCodec.EMPTY_RESPONSE;
    }

    private static byte[] dispatchWorldOpcode(int opcode, byte[] payload, HyperlaneWorldState world) {
        return switch (opcode) {
            case HyperlaneOpcodes.OPC_SET_ACTIVE_WORLD_NAME -> world.handleSetActiveWorldNameOpcode(payload);
            case HyperlaneOpcodes.OPC_LOAD_MAP_CACHE -> HyperlaneMapCacheIo.handleLoadMapCacheFile(payload, world);
            case HyperlaneOpcodes.OPC_SAVE_MAP_CACHE -> HyperlaneMapCacheIo.handleSaveMapCacheFile(payload, world);
            case HyperlaneOpcodes.OPC_UPLOAD_CHUNK_BATCH ->
                world.getChunkStore().handleUploadChunkBatch(payload, world.getAirStateId(), world.getStateCount());
            case HyperlaneOpcodes.OPC_PUSH_BLOCK_UPDATES ->
                world.getChunkStore().handlePushBlockUpdates(payload, world.getAirStateId(), world.getStateCount());
            case HyperlaneOpcodes.OPC_CLEAR_CHUNK_POSITIONS ->
                world.getChunkStore().handleUpdateChunkBlockedPositions(payload, world.getAirStateId());
            case HyperlaneOpcodes.OPC_GET_BLOCK_STATE_ID -> world.handleGetBlockStateIdOpcode(payload);
            case HyperlaneOpcodes.OPC_FIND_WALK_PATH,
                HyperlaneOpcodes.OPC_COMPUTE_HYBRID_PLAN,
                HyperlaneOpcodes.OPC_RETARGET_PLAN_FULL,
                HyperlaneOpcodes.OPC_RETARGET_PLAN_POSITION,
                HyperlaneOpcodes.OPC_RELEASE_PLAN ->
                HyperlaneSearchDispatcher.dispatchSearchOpcode(opcode, payload, world);
            case HyperlaneOpcodes.OPC_RAYCAST_TELEPORT -> handleRaycastTeleport(payload, world);
            case HyperlaneOpcodes.OPC_RAYCAST_ETHERWARP -> handleRaycastEtherwarp(payload, world);
            case HyperlaneOpcodes.OPC_QUERY_SURFACE_AT_POINT -> handleQuerySurfaceAtPoint(payload, world);
            case HyperlaneOpcodes.OPC_WORLD_STATS -> world.handleWorldStatsOpcode();
            case HyperlaneOpcodes.OPC_GET_WALK_GRAPH_EDGES -> handleGetWalkGraphEdges(payload, world);
            case HyperlaneOpcodes.OPC_READ_CHUNK_SECTION_STATES ->
                world.getChunkStore().handleReadChunkSectionStates(payload, world.getAirStateId());
            case HyperlaneOpcodes.OPC_IS_ETHERWARP_LANDING_VALID -> handleIsEtherwarpLandingValid(payload, world);
            case HyperlaneOpcodes.OPC_CHECK_DIRECT_LINE -> handleCheckDirectLine(payload, world);
            case HyperlaneOpcodes.OPC_MEASURE_LINE_WALK_COST -> handleMeasureLineWalkCost(payload, world);
            case HyperlaneOpcodes.OPC_HAS_DIRECT_LINE_OF_WALK -> handleHasDirectLineOfWalk(payload, world);
            case HyperlaneOpcodes.OPC_LIST_CACHED_CHUNKS_IN_RECT ->
                world.getChunkStore().handleListCachedChunksInRect(payload, world.getAirStateId());
            case HyperlaneOpcodes.OPC_REQUEST_ROADMAP -> world.handleBuildWalkIndexOpcode();
            case HyperlaneOpcodes.OPC_QUERY_SURFACE_AT_BLOCK -> handleQuerySurfaceAtBlock(payload, world);
            case HyperlaneOpcodes.OPC_GET_WALK_INDEX_STATUS -> world.handleGetWalkIndexStatusOpcode();
            default -> HyperlaneBinaryCodec.ERROR_RESPONSE;
        };
    }

    private static byte[] handleRaycastTeleport(byte[] payload, HyperlaneWorldState world) {
        HyperlaneBinaryCodec.Reader reader = new HyperlaneBinaryCodec.Reader(payload);
        Vec3 feet = reader.readFiniteVec3();
        double eyeHeight = reader.readFiniteF64();
        Rotation rotation = reader.readFiniteRotation();
        int distance = reader.readI32();
        AotvLanding landing = world.raycastTeleport(feet, eyeHeight, rotation, distance);
        return HyperlaneRaycastEngine.serializeAotvResponse(landing);
    }

    private static byte[] handleRaycastEtherwarp(byte[] payload, HyperlaneWorldState world) {
        HyperlaneBinaryCodec.Reader reader = new HyperlaneBinaryCodec.Reader(payload);
        Vec3 eyePos = reader.readFiniteVec3();
        Rotation rotation = reader.readFiniteRotation();
        double range = reader.readFiniteF64();
        float jitterDeg = reader.readFiniteF32();
        EtherwarpStop stop = world.raycastEtherwarp(eyePos, rotation, range, jitterDeg);
        return HyperlaneRaycastEngine.serializeEtherwarpResponse(stop);
    }

    private static byte[] handleQuerySurfaceAtPoint(byte[] payload, HyperlaneWorldState world) {
        HyperlaneBinaryCodec.Reader reader = new HyperlaneBinaryCodec.Reader(payload);
        return HyperlaneSurfaceEvaluator.serializeSurfaceResponse(world.querySurfaceAtPoint(reader.readFiniteVec3()));
    }

    private static byte[] handleGetWalkGraphEdges(byte[] payload, HyperlaneWorldState world) {
        HyperlaneBinaryCodec.Reader reader = new HyperlaneBinaryCodec.Reader(payload);
        return HyperlaneSurfaceEvaluator.serializeWalkEdgesResponse(world.getWalkGraphEdges(reader.readBlockPos()));
    }

    private static byte[] handleIsEtherwarpLandingValid(byte[] payload, HyperlaneWorldState world) {
        HyperlaneBinaryCodec.Reader reader = new HyperlaneBinaryCodec.Reader(payload);
        BlockPos pos = reader.readBlockPos();
        return new byte[]{(byte) (world.isEtherwarpLandingValid(pos) ? 1 : 0)};
    }

    private static byte[] handleCheckDirectLine(byte[] payload, HyperlaneWorldState world) {
        HyperlaneBinaryCodec.Reader reader = new HyperlaneBinaryCodec.Reader(payload);
        Vec3 from = reader.readFiniteVec3();
        Vec3 to = reader.readFiniteVec3();
        return HyperlaneLineEvaluator.serializeLineCheckResponse(world.checkDirectLine(from, to));
    }

    private static byte[] handleMeasureLineWalkCost(byte[] payload, HyperlaneWorldState world) {
        HyperlaneBinaryCodec.Reader reader = new HyperlaneBinaryCodec.Reader(payload);
        Vec3 from = reader.readFiniteVec3();
        Vec3 to = reader.readFiniteVec3();
        return HyperlaneLineEvaluator.serializeMeasureLineWalkCostResponse(world.measureLineWalkCost(from, to));
    }

    private static byte[] handleHasDirectLineOfWalk(byte[] payload, HyperlaneWorldState world) {
        HyperlaneBinaryCodec.Reader reader = new HyperlaneBinaryCodec.Reader(payload);
        Vec3 from = reader.readFiniteVec3();
        Vec3 to = reader.readFiniteVec3();
        return new byte[]{(byte) (world.hasDirectLineOfWalk(from, to) ? 1 : 0)};
    }

    private static byte[] handleQuerySurfaceAtBlock(byte[] payload, HyperlaneWorldState world) {
        HyperlaneBinaryCodec.Reader reader = new HyperlaneBinaryCodec.Reader(payload);
        return HyperlaneSurfaceEvaluator.serializeSurfaceResponse(world.querySurfaceAtBlock(reader.readBlockPos()));
    }
}
