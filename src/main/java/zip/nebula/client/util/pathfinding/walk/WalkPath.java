package zip.nebula.client.util.pathfinding.walk;

import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.pathfinding.search.PathSearchStatus;
public final class WalkPath {
   public final PathSearchStatus stop;
   public final float cost;
   public final int expanded;
   public final List nodes;
   public final List raw;
   public final List jumps;
   public final List times;
   public final boolean enabled;
   public static final int STABILITY_FLAGS = 0;

   public final List getTimes() {
      return this.times;
   }

   public final int getExpanded() {
      return this.expanded;
   }

   public final List getNodes() {
      return this.nodes;
   }

   public final float getCost() {
      return this.cost;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public WalkPath(PathSearchStatus stop2, float cost2, int expanded2, List nodes2, List raw2, List jumps2, List times2) {
      this.stop = stop2;
      this.cost = cost2;
      this.expanded = expanded2;
      this.nodes = nodes2;
      this.raw = raw2;
      this.jumps = jumps2;
      this.times = times2;
      this.enabled = this.stop == PathSearchStatus.FOUND;
   }

   public WalkPath(PathSearchStatus pathSearchStatus, float floatVal, int idx, List list, List list2, List list3, List list4, int defaultMask, DefaultConstructorMarker defaultMarker) {
      if ((defaultMask & 32) != 0) {
         list3 = CollectionsKt.emptyList();
      }

      if ((defaultMask & 64) != 0) {
         list4 = CollectionsKt.emptyList();
      }

      this(pathSearchStatus, floatVal, idx, list, list2, list3, list4);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof WalkPath)) {
         return false;
      } else {
         WalkPath walkPath = (WalkPath)other;
         if (this.stop != walkPath.stop) {
            return false;
         } else if (Float.compare(this.cost, walkPath.cost) != 0) {
            return false;
         } else if (this.expanded != walkPath.expanded) {
            return false;
         } else if (!Objects.equals(this.nodes, walkPath.nodes)) {
            return false;
         } else if (!Objects.equals(this.raw, walkPath.raw)) {
            return false;
         } else {
            return (Objects.equals(this.jumps, walkPath.jumps)) && (Objects.equals(this.times, walkPath.times));
         }
      }
   }

   @Override
   public String toString() {
      List times2 = this.times;
      List jumps2 = this.jumps;
      List raw2 = this.raw;
      List nodes2 = this.nodes;
      int expanded2 = this.expanded;
      float cost2 = this.cost;
      PathSearchStatus stop2 = this.stop;
      return "WalkPath(stop="
         + stop2
         + ", cost="
         + cost2
         + ", expanded="
         + expanded2
         + ", nodes="
         + nodes2
         + ", raw="
         + raw2
         + ", jumps="
         + jumps2
         + ", times="
         + times2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.stop.hashCode();
      idx = idx * 31 + Float.hashCode(this.cost);
      idx = idx * 31 + Integer.hashCode(this.expanded);
      idx = idx * 31 + this.nodes.hashCode();
      idx = idx * 31 + this.raw.hashCode();
      idx = idx * 31 + this.jumps.hashCode();
      return idx * 31 + this.times.hashCode();
   }

   public final PathSearchStatus getStop() {
      return this.stop;
   }

   public final List getJumps() {
      return this.jumps;
   }

   public final List getRaw() {
      return this.raw;
   }

   public WalkPath(PathSearchStatus pathSearchStatus, float floatVal, int idx, java.util.List list, java.util.List list2) {
      this(pathSearchStatus, floatVal, idx, list, list2, (java.util.List) null, (java.util.List) null, 96, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
