package zip.nebula.client.feature.mining.core;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;

import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.mining.vein.solver.VeinBlockState;
import zip.nebula.client.feature.mining.vein.solver.VeinCluster;
public final class OreNode {
   public final long packedPos;
   public OreKind oreKind;
   public final BlockPos blockPos;
   public VeinCluster cluster;
   public VeinBlockState state;
   public long readyAtMs;
   @JvmField
   public static final int STABLE_MASK = 8;

   public OreNode(long packedPos2, OreKind oreKind2) {
      this.packedPos = packedPos2;
      this.oreKind = oreKind2;
      this.blockPos = PackedMiningPos.INSTANCE.toBlockPos(this.packedPos);
      this.state = VeinBlockState.UNKNOWN;
      this.readyAtMs = Long.MIN_VALUE;
   }

   public final long getPackedPos() {
      return this.packedPos;
   }

   public final OreKind getOreKind() {
      return this.oreKind;
   }

   public final void setOreKind(OreKind oreKind2) {
      this.oreKind = oreKind2;
   }

   public final BlockPos getBlockPos() {
      return this.blockPos;
   }

   public final VeinCluster getCluster() {
      return this.cluster != null ? this.cluster : null;
   }

   public final void setCluster(VeinCluster cluster2) {
      this.cluster = cluster2;
   }

   public final VeinBlockState getState() {
      return this.state;
   }

   public final void setState(VeinBlockState state2) {
      this.state = state2;
   }

   public final long getReadyAtMs() {
      return this.readyAtMs;
   }

   public final void setReadyAtMs(long readyAtMs2) {
      this.readyAtMs = readyAtMs2;
   }

   public final boolean isReadyAt(long longVal) {
      return this.state == VeinBlockState.LIVE && this.readyAtMs <= longVal;
   }
}
