package zip.nebula.client.feature.dojo;

import java.util.Objects;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.util.Mth;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.ViewAim;
public final class SwiftnessPathExecutor {
   public SwiftnessPhysicsPlanner.DataHolder context;
   public SwiftnessArenaGraph.Step contextPrimary;
   public SwiftnessArenaGraph.Step contextSecondary;
   public Rotation rotation;
   public boolean enabled;
   public static final int COUNT = 8;

   public final boolean isReady() {
      return (this.context != null) && (this.context.isReadyPrimary());
   }

   private boolean canHandleContext(SwiftnessArenaGraph.Step step) {
      if (Objects.equals(this.contextPrimary, step)) {
         return false;
      } else if (!step.isRotateBeforeStep() && step.getRotationDurationModifier() <= 0.0) {
         this.contextPrimary = step;
         return false;
      } else if (!MinecraftAccessor.getPlayer().onGround()) {
         if (this.contextSecondary != null) {
            RotationController.INSTANCE.stopIfRunning();
         }

         this.contextSecondary = null;
         this.rotation = null;
         this.contextPrimary = step;
         return false;
      } else if (step.getRotationDurationModifier() <= 0.0) {
         if (this.contextSecondary != null) {
            RotationController.INSTANCE.stopIfRunning();
         }

         this.context = null;
         this.contextSecondary = null;
         this.rotation = null;
         processSwiftnessPathExecutorAlt(this, this.resolveRotationForContext(step), 0.0, null, 4, null);
         this.contextPrimary = step;
         return false;
      } else {
         if (!Objects.equals(this.contextSecondary, step)) {
            this.context = null;
            this.contextSecondary = step;
            Rotation rotation2 = this.resolveRotationForContext(step);
            this.rotation = rotation2;
            this.enabled = Math.abs(Mth.wrapDegrees(rotation2.getYaw() - MinecraftAccessor.getPlayer().getYRot())) <= 0.5F;
            if (!this.enabled) {
               this.applyRotation(rotation2, step.getRotationDurationModifier(), ((Runnable) () -> SwiftnessPathExecutor.processSwiftnessPathExecutorPrimary(this, step)));
            }
         }

         Rotation rotation3 = this.rotation;
         if (this.enabled) {
            RotationController.INSTANCE.stopIfRunning();
            this.contextSecondary = null;
            this.rotation = null;
            this.enabled = false;
            this.contextPrimary = step;
            this.context = null;
            return false;
         } else {
            if (!RotationController.INSTANCE.isRunning() && rotation3 != null) {
               this.applyRotation(rotation3, step.getRotationDurationModifier(), ((Runnable) () -> SwiftnessPathExecutor.processSwiftnessPathExecutor(this, step)));
            }

            this.updateState();
            return true;
         }
      }
   }

   private void updateState() {
      MinecraftAccessor.getPlayer().setSprinting(false);
      MinecraftAccessor.getInstance().options.keyUp.setDown(false);
      MinecraftAccessor.getInstance().options.keyDown.setDown(false);
      MinecraftAccessor.getInstance().options.keyLeft.setDown(false);
      MinecraftAccessor.getInstance().options.keyRight.setDown(false);
      MinecraftAccessor.getInstance().options.keySprint.setDown(false);
      MinecraftAccessor.getInstance().options.keyJump.setDown(false);
      MinecraftAccessor.getInstance().options.keyShift.setDown(false);
      MovementController.OverrideClientInput.setExclusiveInputsDefault(MovementController.OverrideClientInput.INSTANCE, false, false, false, false, false, false, false, 32, null);
      MinecraftAccessor.getPlayer().input.tick();
   }

   public final void setContext(SwiftnessPhysicsPlanner.DataHolder context2) {
      this.context = context2;
   }

   public static final void processSwiftnessPathExecutor(SwiftnessPathExecutor swiftnessPathExecutor, SwiftnessArenaGraph.Step step) {
      if (Objects.equals(swiftnessPathExecutor.contextSecondary, step)) {
         swiftnessPathExecutor.enabled = true;
      }
   }

   private void applyRotation(Rotation rotation2, double doubleVal, Runnable task) {
      RotationController.INSTANCE.processTargetExtended();
      RotationController.INSTANCE
         .computeRotationHandle(new ViewAim(rotation2, 0.5F), new AimSettings(doubleVal, false, false, null, null, task, 26, null), true);
   }

   public final SwiftnessArenaGraph.Step getContext() {
      return this.context != null ? this.context.getEntryComparatorPrimary() : null;
   }

   public static void processSwiftnessPathExecutor(SwiftnessPathExecutor swiftnessPathExecutor, SwiftnessPhysicsPlanner.Command command, boolean flag, boolean flag2, int idx, Object obj) {
      if ((idx & 2) != 0) {
         flag = command.isSprint() && command.isForward();
      }

      swiftnessPathExecutor.applyContext(command, flag, flag2);
   }

   public final void resetState() {
      this.context = null;
      this.contextPrimary = null;
      if (this.contextSecondary != null) {
         RotationController.INSTANCE.stopIfRunning();
      }

      this.contextSecondary = null;
      this.rotation = null;
      this.enabled = false;
   }

   public final boolean isReadyPrimary() {
      return (this.context != null) && (!this.context.isReady());
   }

   public static final void processSwiftnessPathExecutorPrimary(SwiftnessPathExecutor swiftnessPathExecutor, SwiftnessArenaGraph.Step step) {
      if (Objects.equals(swiftnessPathExecutor.contextSecondary, step)) {
         swiftnessPathExecutor.enabled = true;
      }
   }

   public static void processSwiftnessPathExecutorAlt(SwiftnessPathExecutor swiftnessPathExecutor, Rotation rotation2, double doubleVal, Runnable task, int idx, Object obj) {
      if ((idx & 4) != 0) {
         task = null;
      }

      swiftnessPathExecutor.applyRotation(rotation2, doubleVal, task);
   }

   public final SwiftnessPathExecutor.Phase resolvePhaseForContext(SwiftnessArenaGraph.Step step) {
      if (this.canHandleContext(step)) {
         return SwiftnessPathExecutor.Phase.RUNNING;
      } else {
         SwiftnessPhysicsPlanner.DataHolder context2 = this.context;
         boolean flag = !(context2 != null) || (context2.isReadySecondary());
         if (context2 == null || !Objects.equals(context2.getEntryComparatorPrimary(), step) || !flag) {
            SwiftnessPhysicsPlanner.DataHolder dataHolder = SwiftnessPhysicsPlanner.INSTANCE.computeDataHolder(step);
            if (dataHolder != null) {
               this.context = dataHolder;
            } else {
               if (context2 == null || MinecraftAccessor.getPlayer().onGround()) {
                  return SwiftnessPathExecutor.Phase.GROUNDED_FAILURE;
               }

               if (step.getMoveType() == SwiftnessArenaGraph.WalkOption.JUMP) {
                  processSwiftnessPathExecutor(
                     this,
                     SwiftnessPhysicsPlanner.INSTANCE.computeCommand(step.getTargetSupport(), step.isRotateBeforeStep()),
                     false,
                     !step.isRotateBeforeStep() || step.getGapBlocks() > 0,
                     2,
                     null
                  );
                  return SwiftnessPathExecutor.Phase.RUNNING;
               }
            }
         }

         if (this.context == null) {
            return SwiftnessPathExecutor.Phase.GROUNDED_FAILURE;
         } else {
            SwiftnessPhysicsPlanner.DataHolder context3 = this.context;
            if (context3.isReady()) {
               this.context = null;
               return SwiftnessPathExecutor.Phase.COMPLETE;
            } else {
               SwiftnessPhysicsPlanner.Frame frame = context3.getFrame();
               if (frame == null) {
                  return SwiftnessPathExecutor.Phase.COMPLETE;
               } else {
                  SwiftnessPhysicsPlanner.Frame frame2 = frame;
                  this.applyContext(frame2.getCommand(), frame2.getExpected().isSprinting(), !step.isRotateBeforeStep() || step.getGapBlocks() > 0);
                  return SwiftnessPathExecutor.Phase.RUNNING;
               }
            }
         }
      }
   }

   private void applyContext(SwiftnessPhysicsPlanner.Command command, boolean flag, boolean flag2) {
      if (flag2) {
         float yaw = new Rotation(command.getYaw(), MinecraftAccessor.getPlayer().getXRot()).getRotationAlt().getYaw();
         MinecraftAccessor.getPlayer().setYRot(yaw);
         MinecraftAccessor.getPlayer().yHeadRot = yaw;
         MinecraftAccessor.getPlayer().yBodyRot = yaw;
      }

      MinecraftAccessor.getPlayer().setSprinting(flag);
      MinecraftAccessor.getInstance().options.keyUp.setDown(command.isForward());
      MinecraftAccessor.getInstance().options.keyDown.setDown(command.isBack());
      MinecraftAccessor.getInstance().options.keyLeft.setDown(command.isLeft());
      MinecraftAccessor.getInstance().options.keyRight.setDown(command.isRight());
      MinecraftAccessor.getInstance().options.keySprint.setDown(command.isSprint());
      MinecraftAccessor.getInstance().options.keyJump.setDown(command.isJump());
      MinecraftAccessor.getInstance().options.keyShift.setDown(false);
      MovementController.OverrideClientInput.setExclusiveInputsDefault(
         MovementController.OverrideClientInput.INSTANCE,
         command.isForward(),
         command.isBack(),
         command.isLeft(),
         command.isRight(),
         command.isJump(),
         false,
         command.isSprint(),
         32,
         null
      );
      MinecraftAccessor.getPlayer().input.tick();
   }

   private Rotation resolveRotationForContext(SwiftnessArenaGraph.Step step) {
      SwiftnessArenaGraph.SupportArea targetSupport = step.getTargetSupport();
      float amount = (float)(
         Math.atan2(-(targetSupport.getDistance() - MinecraftAccessor.getPlayer().getX()), targetSupport.getDistancePrimary() - MinecraftAccessor.getPlayer().getZ())
            * 180.0
            / Math.PI
      );
      return new Rotation(amount, MinecraftAccessor.getPlayer().getXRot());
   }


   public static enum Phase {
      RUNNING,
      COMPLETE,
      GROUNDED_FAILURE;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }
}
