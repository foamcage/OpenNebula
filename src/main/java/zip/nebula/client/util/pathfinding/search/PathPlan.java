package zip.nebula.client.util.pathfinding.search;

import java.util.List;
import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
public final class PathPlan {
   public final PathSearchStatus stop;
   public final float ticks;
   public final int expanded;
   public final List segments;
   public final PlanMix mix;
   public final boolean found;

   public final boolean isFound() {
      return this.found;
   }

   public final PlanMix getMix() {
      return this.mix;
   }

   public final PathSearchStatus getStop() {
      return this.stop;
   }

   public final float getTicks() {
      return this.ticks;
   }

   public PathPlan(PathSearchStatus pathSearchStatus, float floatVal, int idx, List list, PlanMix planMix, int index, DefaultConstructorMarker defaultMarker) {
      if ((index & 16) != 0) {
         planMix = PlanMix.COMPANION.getPlanMix();
      }

      this(pathSearchStatus, floatVal, idx, list, planMix);
   }

   public PathPlan(PathSearchStatus stop2, float ticks2, int expanded2, List segments2, PlanMix mix2) {
      super();
      this.stop = stop2;
      this.ticks = ticks2;
      this.expanded = expanded2;
      this.segments = segments2;
      this.mix = mix2;
      this.found = this.stop == PathSearchStatus.FOUND;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof PathPlan)) {
         return false;
      } else {
         PathPlan pathPlan = (PathPlan)other;
         if (this.stop != pathPlan.stop) {
            return false;
         } else if (Float.compare(this.ticks, pathPlan.ticks) != 0) {
            return false;
         } else if (this.expanded != pathPlan.expanded) {
            return false;
         } else {
            return (Objects.equals(this.segments, pathPlan.segments)) && (Objects.equals(this.mix, pathPlan.mix));
         }
      }
   }

   @Override
   public String toString() {
      PlanMix mix2 = this.mix;
      List segments2 = this.segments;
      int expanded2 = this.expanded;
      float ticks2 = this.ticks;
      PathSearchStatus stop2 = this.stop;
      return "Plan(stop=" + stop2 + ", ticks=" + ticks2 + ", expanded=" + expanded2 + ", segments=" + segments2 + ", mix=" + mix2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.stop.hashCode();
      idx = idx * 31 + Float.hashCode(this.ticks);
      idx = idx * 31 + Integer.hashCode(this.expanded);
      idx = idx * 31 + this.segments.hashCode();
      return idx * 31 + this.mix.hashCode();
   }

   public final int getExpanded() {
      return this.expanded;
   }

   public final List getSegments() {
      return this.segments;
   }

   public PathPlan(PathSearchStatus pathSearchStatus, float floatVal, int idx, java.util.List list) {
      this(pathSearchStatus, floatVal, idx, list, (PlanMix) null, 16, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
