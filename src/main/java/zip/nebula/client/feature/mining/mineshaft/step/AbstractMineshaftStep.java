package zip.nebula.client.feature.mining.mineshaft.step;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.random.Random;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
public abstract class AbstractMineshaftStep {
   public final MineshaftRunState runState;
   public boolean combatPriority;
   public String statusNote;
   public AbstractMineshaftStep.PendingClickAction pendingClick;
   @JvmField
   public static final int COMPOSE_STABILITY;

   public AbstractMineshaftStep(MineshaftRunState runState2) {
      this.runState = runState2;
      this.statusNote = "";
   }

   public final MineshaftRunState getMineshaftContext() {
      return this.runState;
   }

   public boolean isInteractionActive() {
      return this.combatPriority;
   }

   public final String getStatusReason() {
      return this.statusNote;
   }

   public final void setStatusReason(String statusNote2) {
      this.statusNote = statusNote2;
   }

   public abstract void resetTask();

   public abstract MineshaftStepOutcome tickTask();

   public abstract void stopTask();

   public Boolean canClickHitResult(HitResult hitResult) {
      return null;
   }

   public void onChatMessage(String str) {
   }

   public void clearPendingWait() {
      if (this.pendingClick != null) {
         AbstractMineshaftStep.PendingClickAction pendingClick2 = this.pendingClick;
         this.pendingClick = null;
         if (pendingClick2.getScheduledTick() == MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getTick()
            && (Boolean)pendingClick2.getHitPredicate().invoke(MinecraftAccessor.getInstance().hitResult)) {
            if (pendingClick2.isLeftClick()) {
               InputController.INSTANCE.leftClick();
            } else {
               InputController.INSTANCE.rightClick();
            }

            pendingClick2.getOnClicked().invoke();
         }
      }
   }

   public final void scheduleWaitCondition(boolean flag, Function1 callback, Function0 action) {
      this.pendingClick = new AbstractMineshaftStep.PendingClickAction(MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getTick(), flag, callback, action);
   }

   public final void cancelWaitCondition() {
      this.pendingClick = null;
   }

   public final long jitterDelay(long longVal) {
      return longVal + Random.Default.nextLong(0L, longVal / (long)4 + 1L);
   }

   public final MineshaftStepOutcome skipWithReason(String statusNote2) {
      this.statusNote = statusNote2;
      return MineshaftStepOutcome.SKIPPED;
   }

   public final MineshaftStepOutcome failWithReason(String statusNote2) {
      this.statusNote = statusNote2;
      return MineshaftStepOutcome.FAILED;
   }

   public final MineshaftStepOutcome completeWithReason(String statusNote2) {
      this.statusNote = statusNote2;
      return MineshaftStepOutcome.DONE;
   }

   static {
      COMPOSE_STABILITY = 8;
   }

   public static final class PendingClickAction {
      public final long scheduledTick;
      public final boolean leftClick;
      public final Function1 hitPredicate;
      public final Function0 onClicked;

      public PendingClickAction(long scheduledTick2, boolean leftClick2, Function1 hitPredicate2, Function0 onClicked2) {
         this.scheduledTick = scheduledTick2;
         this.leftClick = leftClick2;
         this.hitPredicate = hitPredicate2;
         this.onClicked = onClicked2;
      }

      public final long getScheduledTick() {
         return this.scheduledTick;
      }

      public final boolean isLeftClick() {
         return this.leftClick;
      }

      public final Function1 getHitPredicate() {
         return this.hitPredicate;
      }

      public final Function0 getOnClicked() {
         return this.onClicked;
      }
   }
}
