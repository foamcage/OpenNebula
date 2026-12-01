package zip.nebula.client.feature.mining.vein.solver;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.List;
import kotlin.jvm.JvmField;

import zip.nebula.client.feature.mining.core.OreNode;
import zip.nebula.client.feature.mining.core.PackedMiningPos;
public final class VeinCluster {
   public final int id;
   public final int oreTypeId;
   public final ArrayList mutableNodes;
   public final List nodes;
   public int revision;
   public int nodeCount;
   public int unknownNodeCount;
   public long sumX;
   public long sumY;
   public long sumZ;

   public VeinCluster(int id2, int oreTypeId2) {
      this.id = id2;
      this.oreTypeId = oreTypeId2;
      this.mutableNodes = new ArrayList();
      this.nodes = this.mutableNodes;
   }

   public final int getId() {
      return this.id;
   }

   public final List getNodes() {
      return this.nodes;
   }

   public final int getNodeCount() {
      return this.nodeCount;
   }

   public final boolean hasNoUnknownNodes() {
      return this.unknownNodeCount == 0;
   }

   public final double getCenterX() {
      return (double)this.sumX / (double)this.nodes.size() + 0.5;
   }

   public final double getCenterY() {
      return (double)this.sumY / (double)this.nodes.size() + 0.5;
   }

   public final double getCenterZ() {
      return (double)this.sumZ / (double)this.nodes.size() + 0.5;
   }

   public final void addNode(OreNode oreNode) {
      this.mutableNodes.add(oreNode);
      this.sumX = this.sumX + (long)PackedMiningPos.INSTANCE.unpackX(oreNode.getPackedPos());
      this.sumY = this.sumY + (long)PackedMiningPos.INSTANCE.unpackY(oreNode.getPackedPos());
      this.sumZ = this.sumZ + (long)PackedMiningPos.INSTANCE.unpackZ(oreNode.getPackedPos());
      if (oreNode.getState() == VeinBlockState.UNKNOWN) {
         int idx = this.unknownNodeCount++;
      }

      int index = this.revision++;
      index = this.nodeCount++;
   }

   public final void absorbCluster(VeinCluster veinCluster) {
      for (OreNode oreNode : ((Iterable<OreNode>)(veinCluster.nodes))) {
         oreNode.setCluster(this);
         this.addNode(oreNode);
      }
   }

   public final void updateNodeState(OreNode oreNode, VeinBlockState veinBlockState) {
      if (oreNode.getState() != veinBlockState) {
         if (oreNode.getState() == VeinBlockState.UNKNOWN) {
            int unknownNodeCount2 = this.unknownNodeCount;
            this.unknownNodeCount = unknownNodeCount2 + -1;
         }

         if (veinBlockState == VeinBlockState.UNKNOWN) {
            int idx = this.unknownNodeCount++;
         }

         oreNode.setState(veinBlockState);
         int index = this.revision++;
      }
   }

   public final void markNodeCooldownUntil(OreNode oreNode, long longVal) {
      if (longVal > oreNode.getReadyAtMs()) {
         oreNode.setReadyAtMs(longVal);
         int idx = this.revision++;
      }
   }

   public final void clearNodeCooldown(OreNode oreNode) {
      if (oreNode.getReadyAtMs() != Long.MIN_VALUE) {
         oreNode.setReadyAtMs(Long.MIN_VALUE);
         int idx = this.revision++;
      }
   }
}
