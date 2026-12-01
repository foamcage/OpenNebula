package zip.nebula.client.feature.mining.mineshaft.step;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftExitReason;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftPlanDecision;
public interface MineshaftStepContext {
   public static final class WarpSpec implements MineshaftStepContext {
      public static final MineshaftStepContext.WarpSpec INSTANCE = new MineshaftStepContext.WarpSpec();

      @Override
      public String toString() {
         return "Warp";
      }

      @Override
      public int hashCode() {
         return -98694853;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof MineshaftStepContext.WarpSpec);
      }
   }

   public static final class End implements MineshaftStepContext {
      public final MineshaftExitReason outcome;

      public End(MineshaftExitReason outcome2) {
         this.outcome = outcome2;
      }

      public final MineshaftExitReason getOutcome() {
         return this.outcome;
      }

      @Override
      public String toString() {
         return "End(outcome=" + this.outcome + ")";
      }

      @Override
      public int hashCode() {
         return this.outcome.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MineshaftStepContext.End)) {
            return false;
         } else {
            MineshaftStepContext.End end = (MineshaftStepContext.End)other;
            return this.outcome == end.outcome;
         }
      }
   }

   public static final class IdleSpec implements MineshaftStepContext {
      public static final MineshaftStepContext.IdleSpec INSTANCE = new MineshaftStepContext.IdleSpec();

      @Override
      public String toString() {
         return "Idle";
      }

      @Override
      public int hashCode() {
         return -99109241;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof MineshaftStepContext.IdleSpec);
      }
   }

   public static final class Stop implements MineshaftStepContext {
      public final MineshaftPlanDecision activity;

      public Stop(MineshaftPlanDecision activity2) {
         this.activity = activity2;
      }

      public final MineshaftPlanDecision getActivity() {
         return this.activity;
      }

      @Override
      public String toString() {
         return "Stop(activity=" + this.activity + ")";
      }

      @Override
      public int hashCode() {
         return this.activity.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MineshaftStepContext.Stop)) {
            return false;
         } else {
            MineshaftStepContext.Stop stop = (MineshaftStepContext.Stop)other;
            return Objects.equals(this.activity, stop.activity);
         }
      }
   }

   public static final class AlertSpec implements MineshaftStepContext {
      public static final MineshaftStepContext.AlertSpec INSTANCE = new MineshaftStepContext.AlertSpec();

      @Override
      public String toString() {
         return "Alert";
      }

      @Override
      public int hashCode() {
         return 1215424777;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof MineshaftStepContext.AlertSpec);
      }
   }

   public static final class ContinueSpec implements MineshaftStepContext {
      public static final MineshaftStepContext.ContinueSpec INSTANCE = new MineshaftStepContext.ContinueSpec();

      @Override
      public String toString() {
         return "Continue";
      }

      @Override
      public int hashCode() {
         return -37285414;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof MineshaftStepContext.ContinueSpec);
      }
   }

   public static final class StopThenStart implements MineshaftStepContext {
      public final MineshaftPlanDecision stop;
      public final MineshaftPlanDecision start;

      public StopThenStart(MineshaftPlanDecision stop2, MineshaftPlanDecision start2) {
         this.stop = stop2;
         this.start = start2;
      }

      public final MineshaftPlanDecision getStop() {
         return this.stop;
      }

      public final MineshaftPlanDecision getStart() {
         return this.start;
      }

      @Override
      public String toString() {
         return "StopThenStart(stop=" + this.stop + ", start=" + this.start + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.stop.hashCode();
         return idx * 31 + this.start.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MineshaftStepContext.StopThenStart)) {
            return false;
         } else {
            MineshaftStepContext.StopThenStart stopThenStart = (MineshaftStepContext.StopThenStart)other;
            return (Objects.equals(this.stop, stopThenStart.stop)) && (Objects.equals(this.start, stopThenStart.start));
         }
      }
   }

   public static final class Start implements MineshaftStepContext {
      public final MineshaftPlanDecision activity;

      public Start(MineshaftPlanDecision activity2) {
         this.activity = activity2;
      }

      public final MineshaftPlanDecision getActivity() {
         return this.activity;
      }

      @Override
      public String toString() {
         return "Start(activity=" + this.activity + ")";
      }

      @Override
      public int hashCode() {
         return this.activity.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MineshaftStepContext.Start)) {
            return false;
         } else {
            MineshaftStepContext.Start start = (MineshaftStepContext.Start)other;
            return Objects.equals(this.activity, start.activity);
         }
      }
   }
}
