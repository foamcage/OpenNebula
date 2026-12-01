package zip.nebula.client.feature.mining.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftVectorUtil;
public abstract class AbstractHeldItemAction {
   public final String ownerTag;
   public final int targetSlot;
   public final int maxTicks;
   public int elapsedTicks;
   public Integer previousSlot;
   public RotationHandle activeRotationHandle;

   public AbstractHeldItemAction(String ownerTag2, int targetSlot2, int maxTicks2) {
      this.ownerTag = ownerTag2;
      this.targetSlot = targetSlot2;
      this.maxTicks = maxTicks2;
   }

   public final int getElapsedTicks() {
      return this.elapsedTicks;
   }

   private boolean isTargetSlotHeld() {
      return HotbarSlotStack.INSTANCE.isCount(this.targetSlot, this.ownerTag) && HotbarSlotStack.INSTANCE.isState();
   }

   public final AbstractHeldItemAction.ActionResult stepAction() {
      int idx = this.elapsedTicks++;
      if (idx == 0) {
         this.acquireTargetSlot();
      }

      AbstractHeldItemAction.ActionResult actionResult = this.elapsedTicks <= this.maxTicks
         ? this.tickExecution()
         : (this.isTargetSlotHeld() ? new AbstractHeldItemAction.ActionResult.Failed(this.getFailureReason()) : new AbstractHeldItemAction.ActionResult.Failed("the item didn't come to hand"));
      if (!Objects.equals(actionResult, AbstractHeldItemAction.ActionResult.Working.INSTANCE)) {
         this.cancelAction();
      }

      return actionResult;
   }

   public final void cancelAction() {
      if (this.activeRotationHandle != null) {
         this.activeRotationHandle.processTarget();
      }

      this.activeRotationHandle = null;
      if (HotbarSlotStack.INSTANCE.isText(this.ownerTag)) {
         HotbarSlotStack.INSTANCE.applyText(this.ownerTag);
         if (this.previousSlot != null) {
            int idx = this.previousSlot.intValue();
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, idx, false, null, 6, null);
         }
      }
   }

   public abstract AbstractHeldItemAction.ActionResult tickExecution();

   public abstract String getFailureReason();

   public final boolean rotateTowardTarget(RotationTarget rotationTarget, boolean flag, Function1 callback) {
      RotationHandle rotationHandle = RotationController.invokeWithDefaults(
         RotationController.INSTANCE, rotationTarget, new AimSettings(MineshaftVectorUtil.getRotationSpeedModifier(), true, false, null, null, null, 60, null), false, 4, null
      );
      this.activeRotationHandle = rotationHandle;
      if (this.isTargetSlotHeld()
         && rotationHandle.isState()
         && MinecraftAccessor.getInstance().gui.screen() == null
         && (Boolean)callback.invoke(MinecraftAccessor.getInstance().hitResult)) {
         if (flag) {
            InputController.INSTANCE.leftClick();
         } else {
            InputController.INSTANCE.rightClick();
         }

         return true;
      } else {
         return false;
      }
   }

   private void acquireTargetSlot() {
      Integer selectedSlot = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
      int idx = selectedSlot.intValue();
      boolean flag = HotbarSlotStack.INSTANCE.getTaskQueue().isEmpty() && HotbarSlotStack.INSTANCE.getPrimaryTaskQueue().isEmpty();
      this.previousSlot = flag ? selectedSlot : null;
      HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, this.targetSlot, this.ownerTag, null, 4, null);
   }

   public interface ActionResult {
      public static final class Failed implements AbstractHeldItemAction.ActionResult {
         public final String why;

         public Failed(String why2) {
            this.why = why2;
         }

         public final String getWhy() {
            return this.why;
         }

         @Override
         public String toString() {
            return "Failed(why=" + this.why + ")";
         }

         @Override
         public int hashCode() {
            return this.why.hashCode();
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof AbstractHeldItemAction.ActionResult.Failed)) {
               return false;
            } else {
               AbstractHeldItemAction.ActionResult.Failed failed = (AbstractHeldItemAction.ActionResult.Failed)other;
               return Objects.equals(this.why, failed.why);
            }
         }
      }

      public static final class Done implements AbstractHeldItemAction.ActionResult {
         public static final AbstractHeldItemAction.ActionResult.Done INSTANCE = new AbstractHeldItemAction.ActionResult.Done();

         @Override
         public String toString() {
            return "Done";
         }

         @Override
         public int hashCode() {
            return 589955477;
         }

         @Override
         public boolean equals(Object other) {
            return (this == other) || (other instanceof AbstractHeldItemAction.ActionResult.Done);
         }
      }

      public static final class Working implements AbstractHeldItemAction.ActionResult {
         public static final AbstractHeldItemAction.ActionResult.Working INSTANCE = new AbstractHeldItemAction.ActionResult.Working();

         @Override
         public String toString() {
            return "Working";
         }

         @Override
         public int hashCode() {
            return 44118078;
         }

         @Override
         public boolean equals(Object other) {
            return (this == other) || (other instanceof AbstractHeldItemAction.ActionResult.Working);
         }
      }
   }
}
