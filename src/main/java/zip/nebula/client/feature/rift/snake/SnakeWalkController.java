package zip.nebula.client.feature.rift.snake;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.pathfinding.walk.WalkTaskRunner;

import net.minecraft.core.BlockPos;
public final class SnakeWalkController {
   public final WalkTaskRunner walkGoalTracker;
   public int counter;

   public SnakeWalkController(String str) {
      this.walkGoalTracker = new WalkTaskRunner(str);
   }

   public final void handleLivingMetalSnakeTracker(LivingMetalSnakeTracker livingMetalSnakeTracker, BlockPos pos) {
      if (SnakePositioningSolver.canMineBlockFromDefault(SnakePositioningSolver.INSTANCE, livingMetalSnakeTracker.getBlockPos(), null, 0.0, 6, null)) {
         this.updateSnakeWalk();
      } else if (this.counter > 0) {
         int counter2 = this.counter;
         this.counter = counter2 + -1;
      } else {
         boolean flag = WalkTaskRunner.matchesWalkTaskRunner(this.walkGoalTracker, pos, null, false, ((kotlin.jvm.functions.Function1) callback -> SnakeWalkController.resolveBlockPos(pos, livingMetalSnakeTracker, (kotlin.jvm.functions.Function1) callback)), 2, null);
         if (!flag) {
            this.counter = 10;
         }
      }
   }

   public final void updateSnakeWalk() {
      this.walkGoalTracker.resetState();
      this.counter = 0;
   }

   public static final BlockPos resolveBlockPos(BlockPos pos, LivingMetalSnakeTracker livingMetalSnakeTracker, Function1 callback) {
      return SnakePositioningSolver.INSTANCE.findCloserSpotTowardHead(pos, livingMetalSnakeTracker.getBlockPos(), callback);
   }

}
