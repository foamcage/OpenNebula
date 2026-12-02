package zip.nebula.client.util.pathfinding.hyperlane.world;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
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
            switch (opcode) {
                case 1:
                    return world.handleLoadPaletteOpcode(safePayload);
                case 17:
                case 40:
                    return HyperlaneSearchDispatcher.dispatchSearchOpcode(opcode, safePayload, world);
                case 36: {
                    HyperlaneBinaryCodec.Reader r = new HyperlaneBinaryCodec.Reader(safePayload);
                    if (!r.hasRemaining(2)) {
                        return HyperlaneBinaryCodec.ERROR_RESPONSE;
                    }
                    int workerThreads = r.readU8();
                    int searchThreads = r.readU8();
                    world.getTuningRegistry().configureThreads(workerThreads, searchThreads);
                    return HyperlaneBinaryCodec.EMPTY_RESPONSE;
                }
                case 38:
                    return world.getTuningRegistry().handleApplyOrResetOpcode(
                        safePayload,
                        world.getChunkStore()::bumpMutationVersion
                    );
                case 39:
                    return world.getTuningRegistry().serializeListOpcode();
                case 43:
                    return HyperlaneMapCacheIo.handleQueryMapFileVersion(safePayload);
                case 44:
                    return world.handleUpdateMovementProfileOpcode(safePayload);
                default:
                    break;
            }

            if (!world.isPaletteLoaded()) {
                return HyperlaneBinaryCodec.ERROR_RESPONSE;
            }

            return switch (opcode) {
                case 2 -> world.handleSetActiveWorldNameOpcode(safePayload);
                case 3 -> HyperlaneMapCacheIo.handleLoadMapCacheFile(safePayload, world);
                case 4 -> HyperlaneMapCacheIo.handleSaveMapCacheFile(safePayload, world);
                case 5 -> world.getChunkStore().handleUploadChunkBatch(
                    safePayload,
                    world.getAirStateId(),
                    world.getStateCount()
                );
                case 6 -> world.getChunkStore().handlePushBlockUpdates(
                    safePayload,
                    world.getAirStateId(),
                    world.getStateCount()
                );
                case 7 -> world.getChunkStore().handleUpdateChunkBlockedPositions(
                    safePayload,
                    world.getAirStateId()
                );
                case 8 -> world.handleGetBlockStateIdOpcode(safePayload);
                case 9, 13, 14, 15, 16 -> HyperlaneSearchDispatcher.dispatchSearchOpcode(opcode, safePayload, world);
                case 11 -> {
                    HyperlaneBinaryCodec.Reader r = new HyperlaneBinaryCodec.Reader(safePayload);
                    Vec3 feet = r.readFiniteVec3();
                    double eyeHeight = r.readFiniteF64();
                    Rotation rotation = r.readFiniteRotation();
                    int distance = r.readI32();
                    AotvLanding landing = world.raycastTeleport(feet, eyeHeight, rotation, distance);
                    yield HyperlaneRaycastEngine.serializeAotvResponse(landing);
                }
                case 18 -> {
                    HyperlaneBinaryCodec.Reader r = new HyperlaneBinaryCodec.Reader(safePayload);
                    Vec3 eyePos = r.readFiniteVec3();
                    Rotation rotation = r.readFiniteRotation();
                    double range = r.readFiniteF64();
                    float jitterDeg = r.readFiniteF32();
                    EtherwarpStop stop = world.raycastEtherwarp(eyePos, rotation, range, jitterDeg);
                    yield HyperlaneRaycastEngine.serializeEtherwarpResponse(stop);
                }
                case 19 -> {
                    HyperlaneBinaryCodec.Reader r = new HyperlaneBinaryCodec.Reader(safePayload);
                    Vec3 point = r.readFiniteVec3();
                    yield HyperlaneSurfaceEvaluator.serializeSurfaceResponse(world.querySurfaceAtPoint(point));
                }
                case 20 -> world.handleWorldStatsOpcode();
                case 21 -> {
                    HyperlaneBinaryCodec.Reader r = new HyperlaneBinaryCodec.Reader(safePayload);
                    BlockPos pos = r.readBlockPos();
                    yield HyperlaneSurfaceEvaluator.serializeWalkEdgesResponse(world.getWalkGraphEdges(pos));
                }
                case 22 -> world.getChunkStore().handleReadChunkSectionStates(safePayload, world.getAirStateId());
                case 23 -> {
                    HyperlaneBinaryCodec.Reader r = new HyperlaneBinaryCodec.Reader(safePayload);
                    BlockPos pos = r.readBlockPos();
                    yield new byte[] { (byte) (world.isEtherwarpLandingValid(pos) ? 1 : 0) };
                }
                case 24 -> {
                    HyperlaneBinaryCodec.Reader r = new HyperlaneBinaryCodec.Reader(safePayload);
                    Vec3 from = r.readFiniteVec3();
                    Vec3 to = r.readFiniteVec3();
                    yield HyperlaneLineEvaluator.serializeLineCheckResponse(world.checkDirectLine(from, to));
                }
                case 25 -> {
                    HyperlaneBinaryCodec.Reader r = new HyperlaneBinaryCodec.Reader(safePayload);
                    Vec3 from = r.readFiniteVec3();
                    Vec3 to = r.readFiniteVec3();
                    yield HyperlaneLineEvaluator.serializeMeasureLineWalkCostResponse(world.measureLineWalkCost(from, to));
                }
                case 26 -> {
                    HyperlaneBinaryCodec.Reader r = new HyperlaneBinaryCodec.Reader(safePayload);
                    Vec3 from = r.readFiniteVec3();
                    Vec3 to = r.readFiniteVec3();
                    yield new byte[] { (byte) (world.hasDirectLineOfWalk(from, to) ? 1 : 0) };
                }
                case 27 -> world.getChunkStore().handleListCachedChunksInRect(safePayload, world.getAirStateId());
                case 37 -> world.handleBuildWalkIndexOpcode();
                case 42 -> {
                    HyperlaneBinaryCodec.Reader r = new HyperlaneBinaryCodec.Reader(safePayload);
                    BlockPos pos = r.readBlockPos();
                    yield HyperlaneSurfaceEvaluator.serializeSurfaceResponse(world.querySurfaceAtBlock(pos));
                }
                case 45 -> world.handleGetWalkIndexStatusOpcode();
                default -> HyperlaneBinaryCodec.ERROR_RESPONSE;
            };
        } catch (Throwable ex) {
            return HyperlaneBinaryCodec.ERROR_RESPONSE;
        }
    }
}
