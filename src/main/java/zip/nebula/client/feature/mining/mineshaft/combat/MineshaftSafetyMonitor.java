package zip.nebula.client.feature.mining.mineshaft.combat;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
public final class MineshaftSafetyMonitor {
   public static final MineshaftSafetyMonitor INSTANCE = new MineshaftSafetyMonitor();

   public final MineshaftMobFact resolveEntry(ShaftFacts shaftFacts) {
      Iterable mobs = shaftFacts.getMobs();
      Collection list = new ArrayList();

      for (Object item : mobs) {
         MineshaftMobFact mineshaftMobFact = (MineshaftMobFact)item;
         if (mineshaftMobFact.getKind() == MineshaftMobType.LITTLEFOOT && mineshaftMobFact.isConfirmed() && mineshaftMobFact.isEnabled()) {
            list.add(item);
         }
      }

      mobs = (List)list;
      Iterator it = mobs.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item2 = it.next();
         if (!it.hasNext()) {
            obj = item2;
         } else {
            MineshaftMobFact mineshaftMobFact2 = (MineshaftMobFact)item2;
            double distance = mineshaftMobFact2.getSpot().distanceTo(shaftFacts.getPlayer());

            do {
               Object item3 = it.next();
               MineshaftMobFact mineshaftMobFact3 = (MineshaftMobFact)item3;
               double distance2 = mineshaftMobFact3.getSpot().distanceTo(shaftFacts.getPlayer());
               if (Double.compare(distance, distance2) > 0) {
                  item2 = item3;
                  distance = distance2;
               }
            } while (it.hasNext());

            obj = item2;
         }
      }

      return (MineshaftMobFact)obj;
   }

   public final String resolveText(ShaftFacts shaftFacts, int idx) {
      double value = MineshaftColdEvaluator.INSTANCE.projectBaselineExitCold(shaftFacts);
      String str;
      if (value + (double)20 >= (double)idx) {
         String text = "Cold reserve, projected %.1f";
         Locale ROOT = Locale.ROOT;
         Object[] objs = new Object[]{value};
         str = String.format(ROOT, text, objs);
      } else {
         str = null;
      }

      return str;
   }

   public final String resolveText(ShaftFacts shaftFacts, int idx, long longVal, int index) {
      double value = MineshaftColdEvaluator.INSTANCE.projectBaselineExitCold(shaftFacts);
      String str;
      if (value + (double)5 >= (double)idx) {
         String text = "Cold reserve, projected %.1f";
         Locale ROOT = Locale.ROOT;
         Object[] objs = new Object[]{value};
         str = String.format(ROOT, text, objs);
      } else {
         str = index >= 40 ? "health under 50% for 2 s, at " + (int)(shaftFacts.getHealthFraction() * (double)100) + "%" : (longVal >= 900L ? "time cap of 45 s" : null);
      }

      return str;
   }
}
