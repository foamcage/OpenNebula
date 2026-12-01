package zip.nebula.client.util.pathfinding.search;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.ranges.RangesKt;
import zip.nebula.client.feature.routes.waypoint.RouteJump;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.walk.ParkourJump;
public final class PathResult {
   public final List path;
   public final List keynodes;
   public final List lookPoints;
   public final List jumps;
   public final List times;
   public static final int COMPOSE_STABILITY = 0;


   public final PathResult copy(List list, List list2, List list3, List list4, List list5) {
      return new PathResult(list, list2, list3, list4, list5);
   }

   public final List getPath() {
      return this.path;
   }


   public PathResult(List path2, List keynodes2, List lookPoints2, List jumps2, List times2) {
      this.path = path2;
      this.keynodes = keynodes2;
      this.lookPoints = lookPoints2;
      this.jumps = jumps2;
      this.times = times2;
   }

   static {
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof PathResult)) {
         return false;
      } else {
         PathResult pathResult = (PathResult)other;
         if (!Objects.equals(this.path, pathResult.path)) {
            return false;
         } else if (!Objects.equals(this.keynodes, pathResult.keynodes)) {
            return false;
         } else if (!Objects.equals(this.lookPoints, pathResult.lookPoints)) {
            return false;
         } else {
            return (Objects.equals(this.jumps, pathResult.jumps)) && (Objects.equals(this.times, pathResult.times));
         }
      }
   }

   @Override
   public String toString() {
      List times2 = this.times;
      List jumps2 = this.jumps;
      List lookPoints2 = this.lookPoints;
      List keynodes2 = this.keynodes;
      List path2 = this.path;
      return "PathResult(path=" + path2 + ", keynodes=" + keynodes2 + ", lookPoints=" + lookPoints2 + ", jumps=" + jumps2 + ", times=" + times2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.path.hashCode();
      idx = idx * 31 + this.keynodes.hashCode();
      idx = idx * 31 + this.lookPoints.hashCode();
      idx = idx * 31 + this.jumps.hashCode();
      return idx * 31 + this.times.hashCode();
   }

   public final List getLookPoints() {
      return this.lookPoints;
   }

   public final List getJumps() {
      return this.jumps;
   }

   public final List getKeynodes() {
      return this.keynodes;
   }

   public final boolean[] computeCornerCutMask() {
      boolean[] flags = new boolean[this.keynodes.size()];
      Iterable jumps2 = this.jumps;
      int idx = 0;
      List list = CollectionsKt.sortedWith(jumps2, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         RouteJump cmpRouteJump = (RouteJump)_cmpA1;
         Comparable cmpLaunch = cmpRouteJump.getLaunch();
         cmpRouteJump = (RouteJump)_cmpB1;
         Comparable cmpComparable = cmpLaunch;
         return ComparisonsKt.compareValues(cmpComparable, cmpRouteJump.getLaunch());
      }));
      int index = 0;
      idx = 1;

      for (int i = CollectionsKt.getLastIndex(this.keynodes); idx < i; idx++) {
         KeyNode keyNode = (KeyNode)this.keynodes.get(idx);
         if (!keyNode.isClimbable() && !keyNode.isLiquid() && !keyNode.isLiquidlike()) {
            boolean flag;
            label89: {
               RouteJump routeJump = this.findJumpEndingAt(idx);
               if (routeJump != null) {
                  ParkourJump jump = routeJump.getJump();
                  if (jump != null) {
                     flag = !jump.isStops();
                     break label89;
                  }
               }

               flag = false;
            }

            if (!flag) {
               while (index < list.size() && ((RouteJump)list.get(index)).getLaunch() < idx) {
                  index++;
               }

               RouteJump orNull = (RouteJump)CollectionsKt.getOrNull(list, index);
               if (orNull != null) {
                  boolean matched = orNull.getJump().getRunway() <= 0.0F && orNull.getJump().getSpeed() > 0.0F;
                  if (matched && orNull.getLaunch() == idx) {
                     continue;
                  }

                  double horizDist = WorldUtils.horizontalDistance(
                     ((KeyNode)this.keynodes.get(orNull.getLaunch())).createPosition(), orNull.getJump().getTakeoff()
                  );
                  int index2 = idx;

                  for (int j = orNull.getLaunch(); index2 < j; index2++) {
                     horizDist += ((KeyNode)this.keynodes.get(index2))
                        .createPosition()
                        .distanceTo(((KeyNode)this.keynodes.get(index2 + 1)).createPosition());
                  }

                  if (horizDist < (double)orNull.getJump().getRunway()) {
                     continue;
                  }
               }

               flags[idx] = true;
            }
         }
      }

      return flags;
   }

   public final List getTimes() {
      return this.times;
   }

   public final Double getSegmentDuration(int idx, int index) {
      return this.times.size() != this.keynodes.size()
         ? null
         : (double)(
            ((Number)this.times.get(RangesKt.coerceIn(index, 0, CollectionsKt.getLastIndex(this.times)))).floatValue()
               - ((Number)this.times.get(RangesKt.coerceIn(idx, 0, CollectionsKt.getLastIndex(this.times)))).floatValue()
         );
   }

   public static PathResult copyWithDefaults(PathResult pathResult, List list, List list2, List list3, List list4, List list5, int idx, Object obj) {
      if ((idx & 1) != 0) {
         list = pathResult.path;
      }

      if ((idx & 2) != 0) {
         list2 = pathResult.keynodes;
      }

      if ((idx & 4) != 0) {
         list3 = pathResult.lookPoints;
      }

      if ((idx & 8) != 0) {
         list4 = pathResult.jumps;
      }

      if ((idx & 16) != 0) {
         list5 = pathResult.times;
      }

      return pathResult.copy(list, list2, list3, list4, list5);
   }

   public final RouteJump findJumpEndingAt(int idx) {
      Iterable jumps2 = this.jumps;
      Iterator it = jumps2.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            RouteJump routeJump = (RouteJump)item;
            if (routeJump.getLanding() != idx) {
               continue;
            }

            obj = item;
            break;
         }

      return (RouteJump)obj;
   }

}
