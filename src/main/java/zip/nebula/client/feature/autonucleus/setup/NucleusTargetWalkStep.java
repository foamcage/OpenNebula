package zip.nebula.client.feature.autonucleus.setup;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;

public class NucleusTargetWalkStep extends NucleusTaskStep {
   public final Function0 callback;
   public final NucleusTaskQueue idle;

   public NucleusTargetWalkStep(String str, Function0 callback2) {
      super(str);
      this.callback = callback2;
      this.idle = new NucleusTaskQueue(str);
   }

   public final Function0 getTargetsProvider() {
      return this.callback;
   }

   public final NucleusTaskQueue getTargetNavigator() {
      return this.idle;
   }

   @Override
   public String getStatusLabel() {
      String text = this.idle.getText();
      if (text == null) {
         text = this.getStepName();
      }

      return text;
   }

   @Override
   public void onStepStart() {
      this.idle.processItems((List)this.callback.invoke(), ((kotlin.jvm.functions.Function0) () -> NucleusTargetWalkStep.resolveNucleusTarget(this)), ((kotlin.jvm.functions.Function1) str -> NucleusTargetWalkStep.resolveNucleusTarget(this, (java.lang.String) str)));
   }

   @Override
   public String describeProgress() {
      return this.idle.getIdle();
   }

   @Override
   public void tickStep() {
      this.idle.processTargetSecondary();
   }

   @Override
   public void onChatMessage(String str) {
      this.idle.applyText(str);
   }

   @Override
   public void onStepStop() {
      this.idle.processTargetPrimary();
   }

   public static final Unit resolveNucleusTarget(NucleusTargetWalkStep nucleusTargetWalkStep) {
      nucleusTargetWalkStep.completeStep();
      return Unit.INSTANCE;
   }

   public static final Unit resolveNucleusTarget(NucleusTargetWalkStep nucleusTargetWalkStep, String str) {
      nucleusTargetWalkStep.failStep(str);
      return Unit.INSTANCE;
   }
}
