package zip.nebula.client.util.pathfinding.hyperlane.search;

import zip.nebula.client.NebulaClient;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneOpcodes;
import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneWorldState;

public final class HyperlaneSearchDispatcher {
    public static final int OPCODE_FIND_WALK_PATH = HyperlaneOpcodes.OPC_FIND_WALK_PATH;
    public static final int OPCODE_COMPUTE_HYBRID_PLAN = HyperlaneOpcodes.OPC_COMPUTE_HYBRID_PLAN;
    public static final int OPCODE_RETARGET_PLAN_FULL = HyperlaneOpcodes.OPC_RETARGET_PLAN_FULL;
    public static final int OPCODE_RETARGET_PLAN_POSITION = HyperlaneOpcodes.OPC_RETARGET_PLAN_POSITION;
    public static final int OPCODE_RELEASE_PLAN = HyperlaneOpcodes.OPC_RELEASE_PLAN;
    public static final int OPCODE_CANCEL_SEARCH = HyperlaneOpcodes.OPC_CANCEL_SEARCH;
    public static final int OPCODE_POLL_SEARCH_PROGRESS = HyperlaneOpcodes.OPC_POLL_SEARCH_PROGRESS;

    private HyperlaneSearchDispatcher() {
    }

    public static byte[] dispatchSearchOpcode(int opcode, byte[] payload, HyperlaneWorldState world) {
        try {
            return switch (opcode) {
                case HyperlaneOpcodes.OPC_FIND_WALK_PATH -> WalkGraphSearch.executeOpcode9(payload, world);
                case HyperlaneOpcodes.OPC_COMPUTE_HYBRID_PLAN -> HybridRoutePlanner.executeOpcode13(payload, world);
                case HyperlaneOpcodes.OPC_RETARGET_PLAN_FULL -> HybridRoutePlanner.executeOpcode14(payload, world);
                case HyperlaneOpcodes.OPC_RETARGET_PLAN_POSITION -> HybridRoutePlanner.executeOpcode15(payload, world);
                case HyperlaneOpcodes.OPC_RELEASE_PLAN -> HybridRoutePlanner.executeOpcode16(payload);
                case HyperlaneOpcodes.OPC_CANCEL_SEARCH -> SearchProgressTracker.executeOpcode17(payload);
                case HyperlaneOpcodes.OPC_POLL_SEARCH_PROGRESS -> SearchProgressTracker.executeOpcode40(payload);
                default -> SearchBinaryCodec.NOT_READY_BYTES;
            };
        } catch (RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Hyperlane search opcode {} failed", opcode, ex);
            return SearchBinaryCodec.NOT_READY_BYTES;
        }
    }
}
