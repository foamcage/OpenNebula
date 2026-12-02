package zip.nebula.client.util.pathfinding.hyperlane.world;

public final class HyperlaneOpcodes {
    public static final int OPC_LOAD_PALETTE = 1;
    public static final int OPC_SET_ACTIVE_WORLD_NAME = 2;
    public static final int OPC_LOAD_MAP_CACHE = 3;
    public static final int OPC_SAVE_MAP_CACHE = 4;
    public static final int OPC_UPLOAD_CHUNK_BATCH = 5;
    public static final int OPC_PUSH_BLOCK_UPDATES = 6;
    public static final int OPC_CLEAR_CHUNK_POSITIONS = 7;
    public static final int OPC_GET_BLOCK_STATE_ID = 8;
    public static final int OPC_FIND_WALK_PATH = 9;
    public static final int OPC_RAYCAST_TELEPORT = 11;
    public static final int OPC_COMPUTE_HYBRID_PLAN = 13;
    public static final int OPC_RETARGET_PLAN_FULL = 14;
    public static final int OPC_RETARGET_PLAN_POSITION = 15;
    public static final int OPC_RELEASE_PLAN = 16;
    public static final int OPC_CANCEL_SEARCH = 17;
    public static final int OPC_RAYCAST_ETHERWARP = 18;
    public static final int OPC_QUERY_SURFACE_AT_POINT = 19;
    public static final int OPC_WORLD_STATS = 20;
    public static final int OPC_GET_WALK_GRAPH_EDGES = 21;
    public static final int OPC_READ_CHUNK_SECTION_STATES = 22;
    public static final int OPC_IS_ETHERWARP_LANDING_VALID = 23;
    public static final int OPC_CHECK_DIRECT_LINE = 24;
    public static final int OPC_MEASURE_LINE_WALK_COST = 25;
    public static final int OPC_HAS_DIRECT_LINE_OF_WALK = 26;
    public static final int OPC_LIST_CACHED_CHUNKS_IN_RECT = 27;
    public static final int OPC_CONFIGURE_THREADS = 36;
    public static final int OPC_REQUEST_ROADMAP = 37;
    public static final int OPC_APPLY_OR_RESET_TUNING = 38;
    public static final int OPC_LIST_TUNING_PARAMS = 39;
    public static final int OPC_POLL_SEARCH_PROGRESS = 40;
    public static final int OPC_QUERY_SURFACE_AT_BLOCK = 42;
    public static final int OPC_QUERY_MAP_FILE_VERSION = 43;
    public static final int OPC_UPDATE_MOVEMENT_PROFILE = 44;
    public static final int OPC_GET_WALK_INDEX_STATUS = 45;

    private HyperlaneOpcodes() {
    }
}
