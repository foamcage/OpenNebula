package zip.nebula.client.feature.mining.mineshaft.corpse;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import zip.nebula.client.feature.miningqol.core.CorpseEntry;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;

import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunCounters;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
public final class MineshaftCorpseFilter {
   public static final List resolveItems(Set set, MineshaftRunState mineshaftRunState, ShaftFacts shaftFacts) {
      Iterable items = MineshaftCorpseDetector.INSTANCE.getItems();
      Collection list = new ArrayList();

      for (Object item : items) {
         boolean flag;
         label44: {
            CorpseEntry corpseEntry = (CorpseEntry)item;
            if (set.contains(corpseEntry.getCorpseType()) && !corpseEntry.isLooted() && !corpseEntry.isKeyRefused()) {
               MineshaftRunCounters mineshaftRunCounters = (MineshaftRunCounters)mineshaftRunState.getCorpseAttemptMap().get(corpseEntry.getGridCell());
               if ((!(mineshaftRunCounters != null) || (!mineshaftRunCounters.isEnabled())) && MineshaftCorpseKeySelector.INSTANCE.canHandleShaftFacts(shaftFacts, corpseEntry.getCorpseType())) {
                  flag = true;
                  break label44;
               }
            }

            flag = false;
         }

         if (flag) {
            list.add(item);
         }
      }

      return (List)list;
   }
}
