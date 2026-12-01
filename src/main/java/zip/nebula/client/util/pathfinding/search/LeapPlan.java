package zip.nebula.client.util.pathfinding.search;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import kotlin.jvm.JvmField;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;

public final class LeapPlan {
   public final List hops;
   public final double totalSeconds;
   public final Double baselineWalkSeconds;
   public Double secondsSaved;

   public LeapPlan(List hops2, double totalSeconds2, Double baselineWalkSeconds2) {
      super();
      this.hops = hops2;
      this.totalSeconds = totalSeconds2;
      this.baselineWalkSeconds = baselineWalkSeconds2;
      LeapPlan leapPlan = this;
      Double value;
      if (this.baselineWalkSeconds != null) {
         double value2 = this.baselineWalkSeconds.doubleValue();
         value = value2 - this.totalSeconds;
         leapPlan = this;
      } else {
         value = null;
      }

      leapPlan.secondsSaved = value;
   }

   public final List getHops() {
      return this.hops;
   }

   public final double getTotalSeconds() {
      return this.totalSeconds;
   }

   public final Double getBaselineWalkSeconds() {
      return this.baselineWalkSeconds;
   }

   public final Double getSecondsSaved() {
      return this.secondsSaved;
   }
}
