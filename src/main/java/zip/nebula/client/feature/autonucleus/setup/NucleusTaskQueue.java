package zip.nebula.client.feature.autonucleus.setup;

import java.util.Collection;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.feature.mining.powder.PowderMacroLogger;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class NucleusTaskQueue {
   public final String text;
   public NucleusTaskStep activeStep;
   public ArrayDeque pendingQueue;
   public Function0 actionCallback;
   public Function1 transformCallback;
   public boolean enabled;
   public String primaryText;

   public final void applyText(String str) {
      if (this.activeStep != null) {
         this.activeStep.onChatMessage(str);
      }
   }

   public static final CharSequence resolveCharSequence(NucleusTaskStep nucleusTaskStep) {
      return nucleusTaskStep.getStepName();
   }

   public final String getIdle() {
      if (this.activeStep == null) {
         return "idle";
      } else {
         NucleusTaskStep activeStep2 = this.activeStep;

         Object obj;
         try {
            obj = this;
            obj = KotlinResultUtils.of(activeStep2.describeProgress());
         } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         Object ex = KotlinResultUtils.exceptionOrNull(obj);
         if (ex == null) {
            ex = obj;
         } else {
            obj = ex;
            ex = (("describe failed: " + obj));
         }

         Object str = (ex);
         String text2 = this.pendingQueue.isEmpty()
            ? ""
            : ", then "
               + KotlinStdlib.joinToString(this.pendingQueue, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) nucleusTaskStep -> NucleusTaskQueue.resolveCharSequence((NucleusTaskStep) nucleusTaskStep)), 31);
         String stepName = activeStep2.getStepName();
         String text3 = ((String) str).length() == 0 ? "" : " [" + str + "]";
         String text4 = this.resolveText(activeStep2);
         String text5 = text3;
         return stepName + text5 + " for " + text4 + text2;
      }
   }

   public final String getText() {
      return this.activeStep != null ? this.activeStep.getStatusLabel() : null;
   }

   public static final Unit resolveNucleusTaskQueue(NucleusTaskQueue nucleusTaskQueue, NucleusTaskStep nucleusTaskStep, String str) {
      if (nucleusTaskQueue.activeStep == nucleusTaskStep) {
         nucleusTaskQueue.primaryText = str;
      }

      return Unit.INSTANCE;
   }

   public static final Unit resolveNucleusTaskQueue(NucleusTaskQueue nucleusTaskQueue, NucleusTaskStep nucleusTaskStep) {
      if (nucleusTaskQueue.activeStep == nucleusTaskStep) {
         nucleusTaskQueue.enabled = true;
      }

      return Unit.INSTANCE;
   }

   private void processTarget() {
      this.activeStep = null;
      Iterable pendingQueue2 = this.pendingQueue;

      for (Object item : pendingQueue2) {
         NucleusTaskStep nucleusTaskStep = (NucleusTaskStep)item;
         if (nucleusTaskStep instanceof NucleusWalkController) {
            (nucleusTaskStep instanceof NucleusWalkController ? (NucleusWalkController)nucleusTaskStep : null).stopWalking();
         }
      }

      this.pendingQueue.clear();
      this.actionCallback = null;
      this.transformCallback = null;
      this.enabled = false;
      this.primaryText = null;
   }

   public final void processItems(List list, Function0 actionCallback2, Function1 transformCallback2) {
      this.processTargetPrimary();
      this.pendingQueue = new ArrayDeque(list);
      this.actionCallback = actionCallback2;
      this.transformCallback = transformCallback2;
      this.enabled = true;
   }

   private String resolveText(NucleusTaskStep nucleusTaskStep) {
      return PowderMacroLogger.invokeWithDefaults(
            PowderMacroLogger.INSTANCE,
            (double)(nucleusTaskStep != null ? KotlinStdlib.durationInWholeMillis(nucleusTaskStep.getElapsedDuration()) : 0L) / 1000.0,
            0,
            1,
            null
         )
         + "s";
   }

   public final void processTargetPrimary() {
      NucleusTaskStep activeStep2 = this.activeStep;
      this.processTarget();
      if (activeStep2 != null) {
         activeStep2.onStepStop();
      }
   }

   public NucleusTaskQueue(String text2) {
      this.text = text2;
      this.pendingQueue = new ArrayDeque();
   }

   public final void processTargetSecondary() {
      String primaryText2 = this.primaryText;
      if (primaryText2 != null) {
         String text2 = this.text;
         String text3 = this.activeStep != null ? this.activeStep.getStepName() : null;
         String text4 = this.resolveText(this.activeStep);
         String text5 = text3;
         NebulaChatLogger.logText(text2, "Failed: " + text5 + " after " + text4 + ": " + primaryText2);
         Function1 transformCallback2 = this.transformCallback;
         this.processTarget();
         if (transformCallback2 != null) {
            transformCallback2.invoke(primaryText2);
         }
      } else if (this.enabled) {
         this.enabled = false;
         if (this.activeStep != null) {
            NucleusTaskStep activeStep2 = this.activeStep;
            NebulaChatLogger.logText(this.text, "Done: " + activeStep2.getStepName() + " in " + this.resolveText(activeStep2));
         }

         NucleusTaskStep nucleusTaskStep = (NucleusTaskStep)this.pendingQueue.removeFirstOrNull();
         if (nucleusTaskStep == null) {
            Function0 actionCallback2 = this.actionCallback;
            this.processTarget();
            if (actionCallback2 != null) {
               actionCallback2.invoke();
            }
         } else {
            this.activeStep = nucleusTaskStep;
            Iterable pendingQueue2 = this.pendingQueue;
            if (!(pendingQueue2 instanceof Collection) || !((Collection)pendingQueue2).isEmpty()) {
               for (Object item : pendingQueue2) {
                  NucleusTaskStep nucleusTaskStep2 = (NucleusTaskStep)item;
                  if ((nucleusTaskStep2 instanceof NucleusWalkController) && ((nucleusTaskStep2 instanceof NucleusWalkController ? (NucleusWalkController)nucleusTaskStep2 : null).canWalkToTarget())) {
                     break;
                  }
               }
            }

            nucleusTaskStep.startStep(((kotlin.jvm.functions.Function0) () -> NucleusTaskQueue.resolveNucleusTaskQueue(this, nucleusTaskStep)), ((kotlin.jvm.functions.Function1) str -> NucleusTaskQueue.resolveNucleusTaskQueue(this, nucleusTaskStep, (java.lang.String) str)));
            NebulaChatLogger.logText(this.text, "Step: " + this.getIdle());
         }
      } else {
         if (this.activeStep != null) {
            this.activeStep.tickStep();
         }
      }
   }
}
