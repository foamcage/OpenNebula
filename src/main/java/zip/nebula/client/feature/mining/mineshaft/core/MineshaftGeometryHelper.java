package zip.nebula.client.feature.mining.mineshaft.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.RangesKt;

import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftPathScore;
public final class MineshaftGeometryHelper {
   public static final MineshaftGeometryHelper INSTANCE = new MineshaftGeometryHelper();

   public final double computeDistance(double doubleVal) {
      return Math.max(0.78, 2.0 * Math.sin(Math.toRadians(-doubleVal)));
   }

   public final double computeDistancePrimary(double doubleVal) {
      return doubleVal <= 0.780000001 ? 0.0 : -Math.toDegrees(Math.asin(RangesKt.coerceAtMost(doubleVal / 2.0, 1.0)));
   }

   public final ShaftPoint createWaypointSpot(double doubleVal, double doubleVal2) {
      double value = Math.toRadians(doubleVal);
      return new ShaftPoint(-Math.sin(value) * 2.4, doubleVal2, Math.cos(value) * 2.4);
   }

   public final boolean isDistance(double doubleVal, double doubleVal2) {
      double value = Math.hypot(doubleVal, doubleVal2);
      return (2.35 <= value) && (value <= 2.45);
   }

   public final int resolveCount(MineshaftPathScore mineshaftPathScore, boolean flag, boolean flag2, boolean flag3) {
      return (flag2 ? 12 : 12) + (flag ? 2 : 0) + 3 + (flag3 ? mineshaftPathScore.getEffectiveTicks() + 2 : mineshaftPathScore.getFallbackTicks());
   }

   public final List resolveItems(boolean flag, int idx) {
      List list;
      if (flag) {
         int index = 3 + idx;
         ArrayList list2 = new ArrayList(index);

         for (int i = 0; i < index; i++) {
            list2.add(i == 1);
         }

         list = list2;
      } else {
         list = CollectionsKt.listOf(Boolean.valueOf(false));
      }

      return list;
   }

   public final int resolveCount(int idx, boolean flag) {
      return 3 + idx + 12 + (flag ? 2 : 0);
   }

   public final double computeDistance(ShaftPoint shaftPoint, ShaftPoint shaftPoint2) {
      return Math.toDegrees(Math.atan2(-(shaftPoint2.getX() - shaftPoint.getX()), shaftPoint2.getZ() - shaftPoint.getZ()));
   }
}
