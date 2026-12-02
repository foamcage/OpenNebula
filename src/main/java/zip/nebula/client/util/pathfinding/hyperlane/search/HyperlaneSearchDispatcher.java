package zip.nebula.client.util.pathfinding.hyperlane.search;

import zip.nebula.client.util.pathfinding.hyperlane.world.HyperlaneWorldState;

public final class HyperlaneSearchDispatcher {
   public static final int OPCODE_FIND_WALK_PATH = 9;
   public static final int OPCODE_COMPUTE_HYBRID_PLAN = 13;
   public static final int OPCODE_RETARGET_PLAN_FULL = 14;
   public static final int OPCODE_RETARGET_PLAN_POSITION = 15;
   public static final int OPCODE_RELEASE_PLAN = 16;
   public static final int OPCODE_CANCEL_SEARCH = 17;
   public static final int OPCODE_POLL_SEARCH_PROGRESS = 40;

   private HyperlaneSearchDispatcher() {
   }

   public static byte[] dispatchSearchOpcode(int opcode, byte[] payload, HyperlaneWorldState world) {
      try {
         return switch (opcode) {
            case OPCODE_FIND_WALK_PATH -> WalkGraphSearch.executeOpcode9(payload, world);
            case OPCODE_COMPUTE_HYBRID_PLAN -> HybridRoutePlanner.executeOpcode13(payload, world);
            case OPCODE_RETARGET_PLAN_FULL -> HybridRoutePlanner.executeOpcode14(payload, world);
            case OPCODE_RETARGET_PLAN_POSITION -> HybridRoutePlanner.executeOpcode15(payload, world);
            case OPCODE_RELEASE_PLAN -> HybridRoutePlanner.executeOpcode16(payload);
            case OPCODE_CANCEL_SEARCH -> SearchProgressTracker.executeOpcode17(payload);
            case OPCODE_POLL_SEARCH_PROGRESS -> SearchProgressTracker.executeOpcode40(payload);
            default -> SearchBinaryCodec.NOT_READY_BYTES;
         };
      } catch (Throwable ignored) {
         return SearchBinaryCodec.NOT_READY_BYTES;
      }
   }
}
