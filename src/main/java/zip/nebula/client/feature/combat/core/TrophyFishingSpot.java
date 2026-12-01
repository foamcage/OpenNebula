package zip.nebula.client.feature.combat.core;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;

import net.minecraft.core.BlockPos;
public final class TrophyFishingSpot {
   public final BlockPos targetPos;
   public final BlockPos activeTargetPos;
   public final BlockPos currentTargetPos;
   public final BlockPos primaryTargetPos;

   public TrophyFishingSpot(BlockPos targetPos2, BlockPos activeTargetPos2, BlockPos currentTargetPos2) {
      this.targetPos = targetPos2;
      this.activeTargetPos = activeTargetPos2;
      this.currentTargetPos = currentTargetPos2;
      BlockPos currentTargetPos3 = this.currentTargetPos;
      if (this.currentTargetPos == null) {
         currentTargetPos3 = this.targetPos;
      }

      this.primaryTargetPos = currentTargetPos3;
   }

   public TrophyFishingSpot(
      BlockPos pos, BlockPos pos2, BlockPos pos3, int idx, DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 4) != 0) {
         pos3 = null;
      }

      this(pos, pos2, pos3);
   }

   public final BlockPos getTargetPos() {
      return this.targetPos;
   }

   public final BlockPos getActiveTargetPos() {
      return this.activeTargetPos;
   }

   public final BlockPos getPrimaryTargetPos() {
      return this.primaryTargetPos;
   }

   public TrophyFishingSpot(BlockPos pos, BlockPos pos2) {
      this(pos, pos2, (BlockPos) null, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
