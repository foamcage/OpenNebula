package zip.nebula.client.feature.mining.mineshaft.corpse;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import zip.nebula.client.feature.miningqol.core.FrozenCorpseTier;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobFact;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobThreatEvaluator;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
public final class MineshaftCorpseKeySelector {
   public static final MineshaftCorpseKeySelector INSTANCE = new MineshaftCorpseKeySelector();
   public static final Map lookupMap;
   public static final Map lookupMapPrimary;
   public static final Set itemSet;

   public final Map getLookupMap() {
      return lookupMap;
   }

   public final boolean canHandleShaftFacts(ShaftFacts shaftFacts, FrozenCorpseTier frozenCorpseTier) {
      return !lookupMap.containsKey(frozenCorpseTier) || this.resolveCountForShaftFacts(shaftFacts, frozenCorpseTier) > 0;
   }

   public final String resolveLabelForShaftFacts(ShaftFacts shaftFacts, MineshaftRunState mineshaftRunState) {
      Iterable mobs = shaftFacts.getMobs();
      Collection list = new ArrayList();

      for (Object item : mobs) {
         MineshaftMobFact mineshaftMobFact = (MineshaftMobFact)item;
         if (MineshaftMobThreatEvaluator.INSTANCE.shouldDefendAgainstMob(mineshaftMobFact, mineshaftRunState, shaftFacts.getTick())) {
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
            double reach = mineshaftMobFact2.getReach();

            do {
               Object item3 = it.next();
               MineshaftMobFact mineshaftMobFact3 = (MineshaftMobFact)item3;
               double reach2 = mineshaftMobFact3.getReach();
               if (Double.compare(reach, reach2) > 0) {
                  item2 = item3;
                  reach = reach2;
               }
            } while (it.hasNext());

            obj = item2;
         }
      }

      MineshaftMobFact mineshaftMobFact4 = (MineshaftMobFact)obj;
      if (mineshaftMobFact4 != null) {
         return "Defend would take " + mineshaftMobFact4.getText();
      } else {
         Long lastHitTick = shaftFacts.getLastHitTick();
         return lastHitTick != null && shaftFacts.getTick() - lastHitTick < 40L ? "a hit landed lately" : null;
      }
   }

   public final FrozenCorpseTier computeFrozenCorpseTier(String str) {
      Iterable entries = lookupMap.entrySet();
      Iterator it = entries.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            Entry entry = (Entry)item;
            if (!Objects.equals(entry.getValue(), str)) {
               continue;
            }

            obj = item;
            break;
         }

      return (Entry)obj != null ? (FrozenCorpseTier)((Entry)obj).getKey() : null;
   }

   public final boolean canHandleShaftFactsPrimary(ShaftFacts shaftFacts, FrozenCorpseTier frozenCorpseTier) {
      if (lookupMap.containsKey(frozenCorpseTier) && this.canHandleShaftFactsFallback(shaftFacts, frozenCorpseTier)) {
         Integer intVal = (Integer)shaftFacts.getStoredKeys().get(frozenCorpseTier);
         if ((intVal != null ? intVal : 0) > 0) {
            return true;
         }
      }

      return false;
   }

   public final Set getItemSet() {
      return itemSet;
   }

   public final int resolveCountForShaftFacts(ShaftFacts shaftFacts, FrozenCorpseTier frozenCorpseTier) {
      Integer intVal = (Integer)shaftFacts.getKeys().get(frozenCorpseTier);
      return intVal != null ? intVal : 0;
   }

   public final boolean canHandleShaftFactsSecondary(ShaftFacts shaftFacts, FrozenCorpseTier frozenCorpseTier) {
      Integer intVal = (Integer)shaftFacts.getKeys().get(frozenCorpseTier);
      int idx = intVal != null ? intVal : 0;
      Integer intVal2 = (Integer)shaftFacts.getStoredKeys().get(frozenCorpseTier);
      return idx + (intVal2 != null ? intVal2 : 0) > 0;
   }

   static {
      Pair[] pairs = new Pair[]{
         TuplesKt.to(FrozenCorpseTier.UMBER, "UMBER_KEY"), TuplesKt.to(FrozenCorpseTier.TUNGSTEN, "TUNGSTEN_KEY"), TuplesKt.to(FrozenCorpseTier.VANGUARD, "SKELETON_KEY")
      };
      lookupMap = MapsKt.mapOf(pairs);
      pairs = new Pair[]{
         TuplesKt.to(FrozenCorpseTier.UMBER, "Umber Key"), TuplesKt.to(FrozenCorpseTier.TUNGSTEN, "Tungsten Key"), TuplesKt.to(FrozenCorpseTier.VANGUARD, "Skeleton Key")
      };
      lookupMapPrimary = MapsKt.mapOf(pairs);
      FrozenCorpseTier[] frozenCorpseTiers = new FrozenCorpseTier[]{FrozenCorpseTier.UMBER, FrozenCorpseTier.TUNGSTEN};
      itemSet = SetsKt.setOf(frozenCorpseTiers);
   }

   public final Map getLookupMapPrimary() {
      return lookupMapPrimary;
   }

   public final boolean canHandleShaftFactsFallback(ShaftFacts shaftFacts, FrozenCorpseTier frozenCorpseTier) {
      return shaftFacts.countCorpsesOfType(frozenCorpseTier) > this.resolveCountForShaftFacts(shaftFacts, frozenCorpseTier);
   }
}
