package zip.nebula.client.feature.mining.mineshaft.core;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;

import zip.nebula.client.feature.mining.core.PickInputs;
import zip.nebula.client.feature.mining.core.StepActivity;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftPlanConfig;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftPlanDecision;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunPhase;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunPlan;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
public final class MineshaftController {
   public MineshaftPlanConfig mineshaftRoom;
   public MineshaftRunPhase tRIAGE;
   public MineshaftRunPlan mineshaftPlan;
   public int count;
   public MineshaftPlanDecision clientInterface;
   public StepActivity clientClass;
   public PickInputs primaryClientClass;
   public int primaryCount;
   public final MineshaftRunState mineshaftTracker;

   public MineshaftController(MineshaftPlanConfig mineshaftRoom2) {
      this.mineshaftRoom = mineshaftRoom2;
      this.tRIAGE = MineshaftRunPhase.TRIAGE;
      this.mineshaftTracker = new MineshaftRunState();
   }

   public final MineshaftPlanConfig getMineshaftRoom() {
      return this.mineshaftRoom;
   }

   public final void setMineshaftRoom(MineshaftPlanConfig mineshaftRoom2) {
      this.mineshaftRoom = mineshaftRoom2;
   }

   public final MineshaftRunPhase getTRIAGE() {
      return this.tRIAGE;
   }

   public final void setTRIAGE(MineshaftRunPhase tRIAGE2) {
      this.tRIAGE = tRIAGE2;
   }

   public final MineshaftRunPlan getMineshaftPlan() {
      return this.mineshaftPlan;
   }

   public final void setMineshaftPlan(MineshaftRunPlan mineshaftPlan2) {
      this.mineshaftPlan = mineshaftPlan2;
   }

   public final int getCount() {
      return this.count;
   }

   public final void setCount(int count2) {
      this.count = count2;
   }

   public final MineshaftPlanDecision getClientInterface() {
      return this.clientInterface;
   }

   public final void setClientInterface(MineshaftPlanDecision clientInterface2) {
      this.clientInterface = clientInterface2;
   }

   public final StepActivity getClientClass() {
      return this.clientClass;
   }

   public final void setClientClass(StepActivity clientClass2) {
      this.clientClass = clientClass2;
   }

   public final PickInputs getPrimaryClientClass() {
      return this.primaryClientClass;
   }

   public final void setPrimaryClientClass(PickInputs primaryClientClass2) {
      this.primaryClientClass = primaryClientClass2;
   }

   public final int getPrimaryCount() {
      return this.primaryCount;
   }

   public final void setPrimaryCount(int primaryCount2) {
      this.primaryCount = primaryCount2;
   }

   public final MineshaftRunState getMineshaftTracker() {
      return this.mineshaftTracker;
   }
}
