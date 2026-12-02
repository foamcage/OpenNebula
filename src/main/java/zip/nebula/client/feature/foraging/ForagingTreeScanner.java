package zip.nebula.client.feature.foraging;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Scheduler;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import net.minecraft.core.BlockPos;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.network.dto.telemetry.CoordinatePairListPayload;
import zip.nebula.client.network.dto.telemetry.TimestampPacketPayload;
import zip.nebula.client.network.ws.BackendRpcClient;

public final class ForagingTreeScanner {
    public static final ForagingTreeScanner INSTANCE = new ForagingTreeScanner();
    public static final List items = new ArrayList();
    public static final Cache entryCache = Caffeine.newBuilder()
        .maximumSize(1L)
        .expireAfterWrite(2L, TimeUnit.MINUTES)
        .scheduler(Scheduler.systemScheduler())
        .build();
    public static ForagingBlock foragingBlock;
    public static final Map lookupMap = MapsKt.mapOf(
        new Pair[]{
            TuplesKt.to(ForagingTreeRegistry.GalateaTrees.INSTANCE.getFIG(), 4779954852333918891L),
            TuplesKt.to(ForagingTreeRegistry.GalateaTrees.INSTANCE.getMANGROVE(), -4567563509048164085L),
            TuplesKt.to(ForagingTreeRegistry.GalateaTrees.INSTANCE.getHELIX(), -3648123483863469900L)
        }
    );

    public final List getItems() {
        return items;
    }

    public final List resolveItems(ForagingBlock targetBlock) {
        List<MappedTree> matching = new ArrayList<>();
        for (Object item : items) {
            MappedTree tree = (MappedTree) item;
            if (Objects.equals(tree.getBlockName(), targetBlock.getText())
                && !ForagingTreeBlacklist.INSTANCE.canHandleForagingBlock(targetBlock, tree.getBlocks())) {
                matching.add(tree);
            }
        }
        return matching;
    }

    public final void scanTreesForBlockType(ForagingBlock targetBlock) {
        List cached = (List) entryCache.getIfPresent(targetBlock.getText());
        if (cached != null) {
            entryCache.invalidate(targetBlock.getText());
            items.clear();
            items.addAll(cached);
        }
    }

    public final void scanTreesWithFilter(ForagingBlock targetBlock, Function1 callback) {
        if (Objects.equals(foragingBlock, targetBlock)) {
            return;
        }
        foragingBlock = targetBlock;
        long timestampMs = ((Number) MapsKt.getValue(lookupMap, targetBlock)).longValue();
        byte[] payload = new TimestampPacketPayload(timestampMs).encodeToBytes();
        BackendRpcClient.INSTANCE.sendRpcRequest(
            (short) 3,
            payload,
            (Function2) (statusObj, bytesObj) -> resolveForagingBlock(
                targetBlock, callback, ((Number) statusObj).byteValue(), (byte[]) bytesObj
            )
        );
    }

    private String decodeTreeScanResponse(ForagingBlock targetBlock, byte status, byte[] payloadBytes) {
        if (status == 1) {
            return "Unable to find any " + targetBlock.getText() + " tree!";
        }
        if (status == 2) {
            return "Failed to load tree data! Restart the client and try again.";
        }
        if (status != 0) {
            return "Failed to load tree data!";
        }
        CoordinatePairListPayload decoded;
        try {
            decoded = CoordinatePairListPayload.COMPANION.decode(payloadBytes);
        } catch (RuntimeException ex) {
            NebulaClient.INSTANCE.getLOGGER().debug("Failed to decode foraging tree scan payload", ex);
            return "Failed to load tree data!";
        }
        Arrays.fill(payloadBytes, (byte) 0);
        List entries = decoded.getEntries();
        if (entries.isEmpty()) {
            return "Unable to find any " + targetBlock.getText() + " tree!";
        }
        populateScannedTrees(targetBlock.getText(), entries);
        return null;
    }

    private void populateScannedTrees(String blockName, List<?> entries) {
        items.clear();
        for (Object item : entries) {
            CoordinatePairListPayload.SplitListsPair splitPair = (CoordinatePairListPayload.SplitListsPair) item;
            List<BlockPos> blockPositions = toBlockPosList(splitPair.getItems());
            List<BlockPos> groundPositions = toBlockPosList(splitPair.getPrimaryItems());
            items.add(new MappedTree(blockName, blockPositions, groundPositions));
        }
    }

    private List<BlockPos> toBlockPosList(List<?> rawCoordLists) {
        List<BlockPos> positions = new ArrayList<>(rawCoordLists.size());
        for (Object item : rawCoordLists) {
            List<?> coords = (List<?>) item;
            positions.add(new BlockPos(
                ((Number) coords.get(0)).intValue(),
                ((Number) coords.get(1)).intValue(),
                ((Number) coords.get(2)).intValue()
            ));
        }
        return positions;
    }

    public final void invalidateTreeScanCache() {
        foragingBlock = null;
        MappedTree first = (MappedTree) CollectionsKt.firstOrNull(items);
        if (first != null) {
            entryCache.put(first.getBlockName(), CollectionsKt.toList(items));
        }
        items.clear();
    }

    private static Unit resolveForagingBlock(ForagingBlock targetBlock, Function1 callback, byte status, byte[] payloadBytes) {
        if (Objects.equals(foragingBlock, targetBlock)) {
            String error = INSTANCE.decodeTreeScanResponse(targetBlock, status, payloadBytes);
            if (error != null) {
                callback.invoke(error);
            }
        }
        return Unit.INSTANCE;
    }

    public static final class MappedTree {
        public final String blockName;
        public final List blocks;
        public final List groundPositions;

        public MappedTree(String blockName, List blocks, List groundPositions) {
            this.blockName = blockName;
            this.blocks = blocks;
            this.groundPositions = groundPositions;
        }

        public final String getBlockName() { return this.blockName; }
        public final List getBlocks() { return this.blocks; }
        public final List getGroundPositions() { return this.groundPositions; }

        @Override
        public String toString() {
            return "MappedTree(blockName=" + this.blockName + ", blocks=" + this.blocks + ", groundPositions=" + this.groundPositions + ")";
        }

        @Override
        public int hashCode() {
            int result = this.blockName.hashCode();
            result = result * 31 + this.blocks.hashCode();
            return result * 31 + this.groundPositions.hashCode();
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof MappedTree that)) {
                return false;
            }
            return Objects.equals(this.blockName, that.blockName)
                && Objects.equals(this.blocks, that.blocks)
                && Objects.equals(this.groundPositions, that.groundPositions);
        }
    }
}
