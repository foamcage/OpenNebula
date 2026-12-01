package zip.nebula.client.feature.rift.snake;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class SnakeCalmController {
   public RotationHandle rotationHandle;
   public int counter;
   public boolean active;
   public TimeMark lastMarkedAt;

   public final boolean isActive() {
      return this.active;
   }

   public final TimeMark getLastMarkedAt() {
      return this.lastMarkedAt;
   }

   public final boolean canBlockPos(BlockPos pos, Function1 callback) {
      this.handleBlockPos(pos);
      if (MinecraftAccessor.getInstance().hitResult instanceof EntityHitResult) {
         this.updateSnakeCalm();
         return false;
      } else {
         BlockPos pos2 = this.resolveBlockPos();
         boolean flag = pos2 != null ? (Boolean)callback.invoke(pos2) : false;
         if (flag || this.canBlockPos(pos)) {
            this.counter = 4;
            if (!this.active) {
               InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyUse);
               this.active = true;
            }
         } else if (this.counter > 0) {
            int counter2 = this.counter;
            this.counter = counter2 + -1;
         } else {
            this.updateSnakeCalm();
         }

         return this.active;
      }
   }

   public final void setBlockPos(BlockPos pos) {
      this.updateSnakeCalm();
      this.handleBlockPos(pos);
   }

   private boolean canBlockPos(BlockPos pos) {
      Vec3 vec = WorldUtils.centerOf(pos);
      double distance = MinecraftAccessor.getPlayer().getEyePosition().distanceTo(vec);
      if (distance > 6.0) {
         return false;
      } else {
         float amount = (float)Math.toDegrees(Math.atan(0.7 / distance));
         return Rotation.COMPANION
               .getRotationAlt()
               .computeDistance(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec, null, 2, null))
            <= amount + 4.0F;
      }
   }

   private BlockPos resolveBlockPos() {
      BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(
         RaycastUtil.INSTANCE,
         MinecraftAccessor.getPlayer().getEyePosition(),
         Rotation.COMPANION.getRotationAlt(),
         6.0,
         false,
         false,
         false,
         false,
         null,
         248,
         null
      );
      return blockHitResult.getType() == HitResult.Type.BLOCK ? blockHitResult.getBlockPos() : null;
   }

   private void handleBlockPos(BlockPos pos) {
      this.rotationHandle = RotationController.invokeWithDefaults(
         RotationController.INSTANCE,
         new BlockAim(pos, 6.0),
         new AimSettings(0.35),
         false,
         4,
         null
      );
   }

   public final void updateSnakeCalm() {
      this.counter = 0;
      if (this.active) {
         InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
         this.active = false;
         this.lastMarkedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
      }
   }

   public final void updateSnakeCalmNow() {
      this.updateSnakeCalm();
      if (this.rotationHandle != null) {
         this.rotationHandle.processTarget();
      }

      this.rotationHandle = null;
   }

}
