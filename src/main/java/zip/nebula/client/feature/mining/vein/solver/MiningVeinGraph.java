package zip.nebula.client.feature.mining.vein.solver;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;

import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.mining.core.OreKind;
import zip.nebula.client.feature.mining.core.OreNode;
import zip.nebula.client.feature.mining.core.PackedMiningPos;
public final class MiningVeinGraph {
   public final HashMap blocksByPos = new HashMap();
   public final HashMap blocksByChunk = new HashMap();
   public final LinkedHashSet veins = new LinkedHashSet();
   public final HashSet flaggedBlocks = new HashSet();
   public int nextVeinId;
   public final Collection veinCollection = this.veins;
   public int discoveredCount;
   public static final int COMPOSE_STABILITY = 8;

   public final OreNode getBlock(BlockPos pos) {
      return (OreNode)this.blocksByPos.get(PackedMiningPos.INSTANCE.packBlockPos(pos));
   }

   public final List getBlocksInChunk(int idx, int index) {
      List list = (List)this.blocksByChunk.get(PackedMiningPos.INSTANCE.packChunkCoords(idx, index));
      if (list == null) {
         list = CollectionsKt.emptyList();
      }

      return list;
   }

   public final void flushFlaggedBlocks() {

      for (OreNode oreNode : ((Iterable<OreNode>)(this.flaggedBlocks))) {
         oreNode.getCluster().clearNodeCooldown(oreNode);
      }

      this.flaggedBlocks.clear();
   }

   private void removeBlockAndSplitVein(OreNode oreNode) {
      VeinCluster cluster = oreNode.getCluster();
      this.veins.remove(cluster);
      this.blocksByPos.remove(oreNode.getPackedPos());
      List list = (List)this.blocksByChunk.get(PackedMiningPos.INSTANCE.toChunkKey(oreNode.getPackedPos()));
      if (list != null) {
         list.remove(oreNode);
      }

      this.flaggedBlocks.remove(oreNode);
      Iterable nodes = cluster.getNodes();
      Collection list2 = new ArrayList();

      for (Object item : nodes) {
         OreNode oreNode2 = (OreNode)item;
         if (oreNode2 != oreNode) {
            list2.add(item);
         }
      }

      List list3 = (List)list2;

      for (OreNode oreNode3 : ((Iterable<OreNode>)(list3))) {
         this.blocksByPos.remove(oreNode3.getPackedPos());
      }

      for (OreNode oreNode4 : ((Iterable<OreNode>)(list3))) {
         this.attachAndMergeVein(oreNode4);
      }
   }

   private OreNode insertBlockNode(long longVal, OreKind oreKind) {
      OreNode oreNode = new OreNode(longVal, oreKind);
      this.attachAndMergeVein(oreNode);
      Map blocksByChunk2 = this.blocksByChunk;
      Long val = PackedMiningPos.INSTANCE.toChunkKey(longVal);
      Object obj = blocksByChunk2.get(val);
      Object item;
      if (obj == null) {
         List list = new ArrayList();
         blocksByChunk2.put(val, list);
         item = list;
      } else {
         item = obj;
      }

      ((Collection)item).add(oreNode);
      return oreNode;
   }

   public final void markChunkUnknown(int idx, int index) {

      for (OreNode oreNode : ((Iterable<OreNode>)(this.getBlocksInChunk(idx, index)))) {
         oreNode.getCluster().updateNodeState(oreNode, VeinBlockState.UNKNOWN);
      }
   }

   private void attachAndMergeVein(OreNode oreNode) {
      int family = oreNode.getOreKind().getFamily();
      LinkedHashSet set = new LinkedHashSet();

      for (int i = -2; i < 3; i++) {
         for (int j = -2; j < 3; j++) {
            for (int k = -2; k < 3; k++) {
               if (i != 0 || j != 0 || k != 0) {
                  OreNode oreNode2 = (OreNode)this.blocksByPos.get(PackedMiningPos.INSTANCE.offset(oreNode.getPackedPos(), i, j, k));
                  if (oreNode2 != null) {
                     OreNode oreNode3 = oreNode2;
                     if (oreNode3.getOreKind().getFamily() == family) {
                        set.add(oreNode3.getCluster());
                     }
                  }
               }
            }
         }
      }

      Iterable iterable = set;
      Iterator it = iterable.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            VeinCluster veinCluster = (VeinCluster)item;
            int count = veinCluster.getNodes().size();

            do {
               Object item2 = it.next();
               VeinCluster veinCluster2 = (VeinCluster)item2;
               int count2 = veinCluster2.getNodes().size();
               if (count < count2) {
                  item = item2;
                  count = count2;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      obj = (VeinCluster)obj;
      if ((VeinCluster)obj == null) {
         int idx = this.nextVeinId++;
         VeinCluster veinCluster3 = new VeinCluster(idx, family);
         this.veins.add(veinCluster3);
         obj = veinCluster3;
      }

      VeinCluster veinCluster4 = (VeinCluster)obj;

      for (VeinCluster veinCluster5 : ((Iterable<VeinCluster>)(set))) {
         if (veinCluster5 != veinCluster4) {
            veinCluster4.absorbCluster(veinCluster5);
            this.veins.remove(veinCluster5);
         }
      }

      oreNode.setCluster(veinCluster4);
      veinCluster4.addNode(oreNode);
      this.blocksByPos.put(oreNode.getPackedPos(), oreNode);
   }

   public final int getDiscoveredCount() {
      return this.discoveredCount;
   }

   public final byte[] serialize() {
      ByteBuffer byteBuffer = ByteBuffer.allocate(8 + this.blocksByPos.size() * 21);
      byteBuffer.putInt(2);
      byteBuffer.putInt(this.blocksByPos.size());

      for (OreNode oreNode : ((Iterable<OreNode>)(this.blocksByPos.values()))) {
         byteBuffer.putLong(oreNode.getPackedPos());
         byteBuffer.putInt(oreNode.getOreKind().getFamily());
         byteBuffer.putDouble(oreNode.getOreKind().getWorth());
         byteBuffer.put((byte)(oreNode.getOreKind().isLeavesBedrock() ? 1 : 0));
      }

      return byteBuffer.array();
   }

   public final void upsertLiveBlock(long longVal, OreKind oreKind) {
      OreNode oreNode = (OreNode)this.blocksByPos.get(longVal);
      OreNode oreNode2;
      if (oreNode == null) {
         oreNode2 = this.discoverBlockNode(longVal, oreKind);
      } else if (oreNode.getOreKind().getFamily() != oreKind.getFamily()) {
         this.removeBlockAndSplitVein(oreNode);
         oreNode2 = this.discoverBlockNode(longVal, oreKind);
      } else {
         oreNode.setOreKind(oreKind);
         oreNode2 = oreNode;
      }

      OreNode oreNode3 = oreNode2;
      oreNode3.getCluster().updateNodeState(oreNode3, VeinBlockState.LIVE);
   }

   public final void clear() {
      this.blocksByPos.clear();
      this.blocksByChunk.clear();
      this.veins.clear();
      this.flaggedBlocks.clear();
      this.discoveredCount = 0;
   }

   public final void deserialize(byte[] byteVals) {
      ByteBuffer byteBuffer = ByteBuffer.wrap(byteVals);
      if (byteBuffer.remaining() >= 8 && byteBuffer.getInt() == 2) {
         int intVal = byteBuffer.getInt();
         if (intVal >= 0 && (long)byteBuffer.remaining() >= (long)intVal * (long)21) {
            for (int i = 0; i < intVal; i++) {
               long val = byteBuffer.getLong();
               OreKind oreKind = new OreKind(byteBuffer.getInt(), byteBuffer.getDouble(), byteBuffer.get() == 1);
               if (!this.blocksByPos.containsKey(val)) {
                  this.insertBlockNode(val, oreKind);
               }
            }
         }
      }
   }

   public final void markBlocksFlagged(Iterable iterable, long longVal) {
      for (BlockPos pos : ((Iterable<BlockPos>)(iterable))) {
         OreNode block = this.getBlock(pos);
         if (block != null) {
            OreNode oreNode = block;
            oreNode.getCluster().markNodeCooldownUntil(oreNode, longVal);
            this.flaggedBlocks.add(oreNode);
         }
      }
   }

   public final OreNode getBlockByPackedPos(long longVal) {
      return (OreNode)this.blocksByPos.get(longVal);
   }

   private OreNode discoverBlockNode(long longVal, OreKind oreKind) {
      int idx = this.discoveredCount++;
      return this.insertBlockNode(longVal, oreKind);
   }

   public final void markBlockGone(long longVal) {
      OreNode oreNode = (OreNode)this.blocksByPos.get(longVal);
      if (oreNode != null) {
         OreNode oreNode2 = oreNode;
         oreNode2.getCluster().updateNodeState(oreNode2, VeinBlockState.GONE);
      }
   }

   public final boolean isBlockActiveAt(BlockPos pos, long longVal) {
      OreNode block = this.getBlock(pos);
      return (block != null) && (block.isReadyAt(longVal));
   }

   public final Collection getVeinCollection() {
      return this.veinCollection;
   }

}
