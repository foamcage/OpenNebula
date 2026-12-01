package zip.nebula.client.feature.mining.mineshaft.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import zip.nebula.client.util.world.PackedBlockPos;

import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobFact;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobThreatEvaluator;
public final class MineshaftLeapGeometry {
   public static final MineshaftLeapGeometry INSTANCE = new MineshaftLeapGeometry();

   public final double resolveAmount(double doubleVal) {
      return doubleVal * 32.0;
   }

   public final boolean canHandleAmount(double doubleVal, double doubleVal2, double doubleVal3, List list, long longVal) {
      Iterable iterable = list;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         Iterator it = iterable.iterator();

         while (true) {
            if (!it.hasNext()) {
               flag = false;
               break;
            }

            Object obj = it.next();
            MineshaftMobFact mineshaftMobFact = (MineshaftMobFact)obj;
            if (mineshaftMobFact.isEnabled() && !MineshaftMobThreatEvaluator.INSTANCE.isImmediateThreat(mineshaftMobFact, longVal)) {
               double value = mineshaftMobFact.getSpot().getX() - doubleVal;
               double value2 = mineshaftMobFact.getSpot().getY() - doubleVal2;
               double value3 = mineshaftMobFact.getSpot().getZ() - doubleVal3;
               flag = value * value + value2 * value2 + value3 * value3 <= 25.0;
            } else {
               flag = false;
            }

            if (flag) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }
}
