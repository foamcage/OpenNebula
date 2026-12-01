package zip.nebula.client.feature.rift.snake;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class SnakeBlockBreaker {
   public final String label;
   public BlockPos targetPos;
   public TimeMark lastMarkedAt;
   public BlockPos activeTargetPos;
   public int counter;
   public BlockPos currentTargetPos;
   public boolean active;
   public RotationHandle rotationHandle;

   public SnakeBlockBreaker(String label2) {
      this.label = label2;
   }

   public final boolean hasBlockBreaker() {
      return this.activeTargetPos != null;
   }

   public final BlockPos getTargetPos() {
      return this.targetPos;
   }

   public final BlockPos getBlockPos() {
      BlockPos targetPos2 = this.targetPos;
      if (this.targetPos == null) {
         targetPos2 = this.activeTargetPos;
         if (this.activeTargetPos == null) {
            targetPos2 = this.currentTargetPos;
         }
      }

      return targetPos2;
   }

   public final void setBlockPos(BlockPos pos) {
      if (this.activeTargetPos == null) {
         BlockAim blockAim = null;
         BlockPos currentTargetPos2 = this.currentTargetPos;
         if (this.currentTargetPos == null) {
            currentTargetPos2 = pos;
         }

         blockAim = new BlockAim(currentTargetPos2, MinecraftAccessor.getPlayer().blockInteractionRange());
         this.rotationHandle = RotationController.invokeWithDefaults(RotationController.INSTANCE, blockAim, new AimSettings(0.35), false, 4, null);
      }
   }

   public final SnakeBlockBreaker.BreakStatus resolveBreakStatus(BlockPos pos) {
      if (this.activeTargetPos != null) {
         BlockPos activeTargetPos2 = this.activeTargetPos;
         this.counter++;
         if (this.counter < 5) {
            return SnakeBlockBreaker.BreakStatus.WORKING;
         }

         this.activeTargetPos = null;
         if (!SnakePositioningSolver.INSTANCE.isSnakeBlock(activeTargetPos2)) {
            return SnakeBlockBreaker.BreakStatus.BROKEN;
         }

         NebulaChatLogger.logText(this.label, activeTargetPos2.toShortString() + " came back after the break, mining it again");
         this.currentTargetPos = activeTargetPos2;
      }

      if (this.active) {
         this.active = false;
         this.currentTargetPos = null;
         return SnakeBlockBreaker.BreakStatus.FAILED;
      } else {
         BlockPos currentTargetPos2 = this.currentTargetPos;
         if (this.currentTargetPos == null) {
            currentTargetPos2 = pos;
         }

         BlockPos pos2 = currentTargetPos2;
         if (!Objects.equals(this.targetPos, pos2)) {
            this.targetPos = pos2;
            this.lastMarkedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
         }

         BlockMiningController.INSTANCE
            .applyBlockPos(
               pos2,
               new BlockMiningController.MiningSettings(MinecraftAccessor.getPlayer().blockInteractionRange(), true, 0.35, ((Runnable) () -> SnakeBlockBreaker.handleSnakeBlockBreaker(this, pos2)), ((Runnable) () -> SnakeBlockBreaker.handleSnakeBlockBreakerNow(this, pos2)))
            );
         return SnakeBlockBreaker.BreakStatus.WORKING;
      }
   }

   private void handleBroke(BlockPos activeTargetPos2) {
      NebulaChatLogger.logText(
         this.label,
         "Broke "
            + activeTargetPos2.toShortString()
            + " in "
            + (
               this.lastMarkedAt != null
                  ? KotlinStdlib.durationInWholeMillis(KotlinStdlib.timeMarkElapsedNow(this.lastMarkedAt))
                  : null
            )
            + " ms"
      );
      BlockMiningController.INSTANCE.updateState();
      this.activeTargetPos = activeTargetPos2;
      this.counter = 0;
      this.targetPos = null;
      this.currentTargetPos = null;
   }

   private void handleMining(BlockPos pos) {
      NebulaChatLogger.logText(this.label, "Mining " + pos.toShortString() + " failed");
      BlockMiningController.INSTANCE.updateState();
      this.targetPos = null;
      this.active = true;
   }

   public final void updateBlockBreaker() {
      BlockMiningController.INSTANCE.updateState();
      BlockMiningController.INSTANCE.stopTask();
      if (this.rotationHandle != null) {
         this.rotationHandle.processTarget();
      }

      this.rotationHandle = null;
      this.targetPos = null;
      this.activeTargetPos = null;
      this.currentTargetPos = null;
      this.active = false;
   }

   public static final void handleSnakeBlockBreaker(SnakeBlockBreaker snakeBlockBreaker, BlockPos pos) {
      snakeBlockBreaker.handleBroke(pos);
   }

   public static final void handleSnakeBlockBreakerNow(SnakeBlockBreaker snakeBlockBreaker, BlockPos pos) {
      snakeBlockBreaker.handleMining(pos);
   }

   public static enum BreakStatus {
      WORKING,
      BROKEN,
      FAILED;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

}
