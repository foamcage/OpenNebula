package zip.nebula.client.feature.autonucleus.setup;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.time.Duration;
import zip.nebula.client.util.math.CooldownTimer;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public abstract class NucleusTaskStep {
   public final String stepName;
   public Function0 onCompleteCallback;
   public Function1 onFailCallback;
   public final CooldownTimer stepTimer;
   public final String statusLabel;
   @JvmField
   public static final int COUNT;
   public static boolean enabled;

   public NucleusTaskStep(String stepName2) {
      this.stepName = stepName2;
      this.stepTimer = new CooldownTimer(KotlinStdlib.durationZero());
      this.statusLabel = this.stepName;
   }

   public final String getStepName() {
      return this.stepName;
   }

   public final long getElapsedDuration() {
      return this.stepTimer.getElapsedDuration();
   }

   public String getStatusLabel() {
      return this.statusLabel;
   }

   public String describeProgress() {
      return "";
   }

   public final void startStep(Function0 onCompleteCallback2, Function1 onFailCallback2) {
      this.onCompleteCallback = onCompleteCallback2;
      this.onFailCallback = onFailCallback2;
      this.stepTimer.reset();
      this.onStepStart();
   }

   public void onStepStart() {
   }

   public void tickStep() {
   }

   public void onChatMessage(String str) {
   }

   public void onStepStop() {
   }

   public final void completeStep() {
      if (this.onCompleteCallback != null) {
         Function0 onCompleteCallback2 = this.onCompleteCallback;
         this.resetState();
         onCompleteCallback2.invoke();
      }
   }

   public final void failStep(String str) {
      if (this.onFailCallback != null) {
         Function1 onFailCallback2 = this.onFailCallback;
         this.resetState();
         onFailCallback2.invoke(str);
      }
   }

   public final void abortStepWithReset(String str) {
      NucleusInteractionHelper.setIsInteractionActive(true);
      this.failStep(str);
   }

   private void resetState() {
      this.onCompleteCallback = null;
      this.onFailCallback = null;
      this.onStepStop();
   }

   static {
      if (!isEnabled()) {
         setEnabled(true);
      }

      COUNT = 8;
   }

   public static void setEnabled(boolean flag) {
      enabled = flag;
   }

   public static boolean isEnabled() {
      return enabled;
   }

}
