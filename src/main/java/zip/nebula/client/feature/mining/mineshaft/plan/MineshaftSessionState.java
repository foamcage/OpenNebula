package zip.nebula.client.feature.mining.mineshaft.plan;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Iterator;
import kotlin.NoWhenBranchMatchedException;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.util.pathfinding.grid.BlockShapeCache;
import zip.nebula.client.util.pathfinding.grid.PathBlockInfo;
import zip.nebula.client.util.world.BlockArea;
import zip.nebula.client.util.world.BlockPosCodec;

import zip.nebula.client.feature.mining.mineshaft.core.MineshaftGridWorldView;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftBounds;
import zip.nebula.client.feature.mining.vein.route.MiningWalkabilityGraph;
public final class MineshaftSessionState {
   public final BlockShapeCache fossilScanner = new BlockShapeCache();
   public final MineshaftGridWorldView mineshaftMap = MineshaftGridWorldView.COMPANION.resolveMineshaftGrid(MineshaftBounds.INSTANCE.getPADDED_AREA());
   public final MiningWalkabilityGraph mineshaftNavigator = new MiningWalkabilityGraph(this.mineshaftMap);
   public MineshaftSessionState.Mode nestedState = MineshaftSessionState.Mode.READ;
   public int count = MineshaftBounds.INSTANCE.getPADDED_AREA().getMinX();
   public final ArrayList entries = new ArrayList();
   @JvmField
   public static final int COUNT = 8;

   public final BlockShapeCache getFossilScanner() {
      return this.fossilScanner;
   }

   public final MineshaftGridWorldView getMineshaftMap() {
      return this.mineshaftMap;
   }

   public final MiningWalkabilityGraph getMineshaftNavigator() {
      return this.mineshaftNavigator;
   }

   public final boolean isState() {
      return this.nestedState == MineshaftSessionState.Mode.READY;
   }

   public final void processCount(int idx, int index, int offset, Object obj) {
      if (MineshaftBounds.INSTANCE.getPADDED_AREA().contains(idx, index, offset)) {
         this.mineshaftMap.updateEntry(idx, index, offset, this.fossilScanner.getOrParseShape(obj));
         if (this.isState()) {
            this.mineshaftNavigator.invalidateColumn(idx, index, offset);
         } else if (this.nestedState != MineshaftSessionState.Mode.READ) {
            this.entries.add(BlockPosCodec.INSTANCE.resolveTimestamp(idx, index, offset));
         }
      }
   }

   public final boolean isTimestamp(long longVal, Function3 content) {
      long nowNanos = System.nanoTime();

      while (!this.isState() && System.nanoTime() - nowNanos < longVal) {
         this.processScopedContent(content);
      }

      return this.isState();
   }

   private void processScopedContent(Function3 content) {
      switch (this.nestedState) {
         case READ:
            BlockArea padded_area = MineshaftBounds.INSTANCE.getPADDED_AREA();
            int idx = this.count++;
            int index = idx;
            idx = padded_area.getMinY();
            int maxY = padded_area.getMaxY();
            for (; idx <= maxY; idx++) {
                  int minZ = padded_area.getMinZ();
                  int maxZ = padded_area.getMaxZ();
                  for (; minZ <= maxZ; minZ++) {
                        this.mineshaftMap.updateEntry(index, idx, minZ, (PathBlockInfo)content.invoke(index, idx, minZ));
                  }

                              }

            if (this.count > padded_area.getMaxX()) {
               this.processTarget(MineshaftSessionState.Mode.CELLS, this.mineshaftNavigator.getSearchBounds().getMinX());
            }
            break;
         case CELLS:
            MiningWalkabilityGraph mineshaftNavigator2 = this.mineshaftNavigator;
            int index2 = this.count++;
            mineshaftNavigator2.scanSliceX(index2);
            if (this.count > this.mineshaftNavigator.getSearchBounds().getMaxX()) {
               this.nestedState = MineshaftSessionState.Mode.READY;
               Iterator it = this.entries.iterator();

               while (it.hasNext()) {
                  long val = ((Number)it.next()).longValue();
                  this.mineshaftNavigator
                     .invalidateColumn(
                        BlockPosCodec.INSTANCE.resolveCount(val), BlockPosCodec.INSTANCE.resolveCountPrimary(val), BlockPosCodec.INSTANCE.resolveCountSecondary(val)
                     );
               }

               this.entries.clear();
            }
         case READY:
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }
   }

   private void processTarget(MineshaftSessionState.Mode nestedState2, int count2) {
      this.nestedState = nestedState2;
      this.count = count2;
   }

   

   public static enum Mode {
      READ,
      CELLS,
      READY;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }
}
