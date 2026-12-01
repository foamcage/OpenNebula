package zip.nebula.client.feature.foraging;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.core.BlockPos;
public final class ForagingTreeCluster {
   public BlockPos blockPos;
   public final Set itemSet;
   public final Set primaryItemSet;
   public BlockPos primaryBlockPos;
   public final Map lookupMap;

   public ForagingTreeCluster(BlockPos blockPos2, Set itemSet2, Set primaryItemSet2, BlockPos primaryBlockPos2, Map lookupMap2) {
      this.blockPos = blockPos2;
      this.itemSet = itemSet2;
      this.primaryItemSet = primaryItemSet2;
      this.primaryBlockPos = primaryBlockPos2;
      this.lookupMap = lookupMap2;
   }

   public ForagingTreeCluster(
      BlockPos pos, Set set, Set set2, BlockPos pos2, Map map, int idx, DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 4) != 0) {
         set2 = new LinkedHashSet();
      }

      if ((idx & 8) != 0) {
         pos2 = null;
      }

      if ((idx & 16) != 0) {
         map = new LinkedHashMap();
      }

      this(pos, set, set2, pos2, map);
   }

   public final BlockPos getBlockPos() {
      return this.blockPos;
   }

   public final void setBlockPos(BlockPos blockPos2) {
      this.blockPos = blockPos2;
   }

   public final Set getItemSet() {
      return this.itemSet;
   }

   public final Set getPrimaryItemSet() {
      return this.primaryItemSet;
   }

   public final BlockPos getPrimaryBlockPos() {
      return this.primaryBlockPos;
   }

   public final void setPrimaryBlockPos(BlockPos primaryBlockPos2) {
      this.primaryBlockPos = primaryBlockPos2;
   }

   public final Map getLookupMap() {
      return this.lookupMap;
   }

   public final void processBlockPos(BlockPos pos, ForagingBlock foragingBlock) {
      if (!Objects.equals(pos, this.blockPos) && !this.lookupMap.containsKey(pos)) {
         if (this.lookupMap.size() >= 32) {
            this.lookupMap.clear();
         }

         this.lookupMap.put(pos, TreeLogClusterScanner.computeItems(TreeLogClusterScanner.INSTANCE, pos, foragingBlock, false, false, null, 24, null));
      }
   }


   public ForagingTreeCluster(BlockPos pos, java.util.Set set) {
      this(pos, set, (java.util.Set) null, (BlockPos) null, (java.util.Map) null, 28, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
