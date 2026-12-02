package zip.nebula.client.feature.foraging;

import androidx.compose.runtime.internal.StabilityInferred;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Scheduler;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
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
import zip.nebula.client.network.dto.telemetry.CoordinatePairListPayload;
import zip.nebula.client.network.dto.telemetry.TimestampPacketPayload;
import zip.nebula.client.network.ws.BackendRpcClient;
public final class ForagingTreeScanner {
   public static final ForagingTreeScanner INSTANCE = new ForagingTreeScanner();
   public static final List items = new ArrayList();
   public static final com.github.benmanes.caffeine.cache.Cache entryCache = Caffeine.newBuilder()
      .maximumSize(1L)
      .expireAfterWrite(2L, TimeUnit.MINUTES)
      .scheduler(Scheduler.systemScheduler())
      .build();
   public static ForagingBlock foragingBlock;
   public static final Map lookupMap;

   public final List getItems() {
      return items;
   }

   public final List resolveItems(ForagingBlock foragingBlock2) {
      Iterable iterable = items;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         ForagingTreeScanner.MappedTree mappedTree = (ForagingTreeScanner.MappedTree)item;
         if (Objects.equals(mappedTree.getBlockName(), foragingBlock2.getText()) && !ForagingTreeBlacklist.INSTANCE.canHandleForagingBlock(foragingBlock2, mappedTree.getBlocks())) {
            list.add(item);
         }
      }

      return (List)list;
   }

   public final void scanTreesForBlockType(ForagingBlock foragingBlock2) {
      List cached = (List)entryCache.getIfPresent(foragingBlock2.getText());
      if (cached != null) {
         entryCache.invalidate(foragingBlock2.getText());
         items.clear();
         items.addAll(cached);
      }
   }

   public final void scanTreesWithFilter(ForagingBlock foragingBlock2, Function1 callback) {
      if (!Objects.equals(foragingBlock, foragingBlock2)) {
         foragingBlock = foragingBlock2;
         long timestampMs = ((Number)MapsKt.getValue(lookupMap, foragingBlock2)).longValue();
         byte[] payload = new TimestampPacketPayload(timestampMs).encodeToBytes();
         BackendRpcClient.INSTANCE.sendRpcRequest(
            (short)3,
            payload,
            ((Function2) (statusObj, bytesObj) -> ForagingTreeScanner.resolveForagingBlock(
               foragingBlock2, callback, ((Number)statusObj).byteValue(), (byte[])bytesObj
            ))
         );
      }
   }

   private final String computeTreeCacheKey(ForagingBlock foragingBlock2, byte byteVal, byte[] byteVals) {
      if (byteVal == 1) {
         return "Unable to find any " + foragingBlock2.getText() + " tree!";
      } else if (byteVal == 2) {
         return "Failed to load tree data! Restart the client and try again.";
      } else if (byteVal != 0) {
         return "Failed to load tree data!";
      } else {
         CoordinatePairListPayload decoded;
         try {
            decoded = CoordinatePairListPayload.COMPANION.decode(byteVals);
         } catch (Throwable ignored) {
            return "Failed to load tree data!";
         }

         Arrays.fill(byteVals, (byte)0);
         List entries = decoded.getEntries();
         if (entries.isEmpty()) {
            return "Unable to find any " + foragingBlock2.getText() + " tree!";
         }

         items.clear();
         for (Object item : entries) {
            CoordinatePairListPayload.SplitListsPair splitPair = (CoordinatePairListPayload.SplitListsPair)item;
            List rawBlocks = splitPair.getItems();
            List<BlockPos> blockPositions = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(rawBlocks, 10));
            for (Object coords : rawBlocks) {
               blockPositions.add(this.createBlockPos((List)coords));
            }

            List rawGround = splitPair.getPrimaryItems();
            List<BlockPos> groundPositions = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(rawGround, 10));
            for (Object coords : rawGround) {
               groundPositions.add(this.createBlockPos((List)coords));
            }

            items.add(new ForagingTreeScanner.MappedTree(foragingBlock2.getText(), blockPositions, groundPositions));
         }

         return null;
      }
   }

   private BlockPos createBlockPos(List list) {
      return new BlockPos(((Number)list.get(0)).intValue(), ((Number)list.get(1)).intValue(), ((Number)list.get(2)).intValue());
   }

   public final void invalidateTreeScanCache() {
      foragingBlock = null;
      ForagingTreeScanner.MappedTree first = (ForagingTreeScanner.MappedTree)CollectionsKt.firstOrNull(items);
      if (first != null) {
         entryCache.put(first.getBlockName(), CollectionsKt.toList(items));
      }

      items.clear();
   }

   private static final Unit resolveForagingBlock(ForagingBlock foragingBlock2, Function1 callback, byte byteVal, byte[] byteVals) {
      if (Objects.equals(foragingBlock, foragingBlock2)) {
         String str = INSTANCE.computeTreeCacheKey(foragingBlock2, byteVal, byteVals);
         if (str != null) {
            callback.invoke(str);
         }
      }

      return Unit.INSTANCE;
   }

   static {
      Pair[] pairs = new Pair[]{
         TuplesKt.to(ForagingTreeRegistry.GalateaTrees.INSTANCE.getFIG(), 4779954852333918891L),
         TuplesKt.to(ForagingTreeRegistry.GalateaTrees.INSTANCE.getMANGROVE(), -4567563509048164085L),
         TuplesKt.to(ForagingTreeRegistry.GalateaTrees.INSTANCE.getHELIX(), -3648123483863469900L)
      };
      lookupMap = MapsKt.mapOf(pairs);
   }

public static final class MappedTree {
      public final String blockName;
      public final List blocks;
      public final List groundPositions;

      public MappedTree(String blockName2, List blocks2, List groundPositions2) {
         this.blockName = blockName2;
         this.blocks = blocks2;
         this.groundPositions = groundPositions2;
      }

      public final String getBlockName() {
         return this.blockName;
      }

      public final List getBlocks() {
         return this.blocks;
      }

      public final List getGroundPositions() {
         return this.groundPositions;
      }

      @Override
      public String toString() {
         List groundPositions2 = this.groundPositions;
         List blocks2 = this.blocks;
         String blockName2 = this.blockName;
         return "MappedTree(blockName=" + blockName2 + ", blocks=" + blocks2 + ", groundPositions=" + groundPositions2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.blockName.hashCode();
         idx = idx * 31 + this.blocks.hashCode();
         return idx * 31 + this.groundPositions.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ForagingTreeScanner.MappedTree)) {
            return false;
         } else {
            ForagingTreeScanner.MappedTree mappedTree = (ForagingTreeScanner.MappedTree)other;
            if (!Objects.equals(this.blockName, mappedTree.blockName)) {
               return false;
            } else {
               return (Objects.equals(this.blocks, mappedTree.blocks)) && (Objects.equals(this.groundPositions, mappedTree.groundPositions));
            }
         }
      }
   }
}
