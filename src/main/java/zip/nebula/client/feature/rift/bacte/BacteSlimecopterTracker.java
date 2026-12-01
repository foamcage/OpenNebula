package zip.nebula.client.feature.rift.bacte;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class BacteSlimecopterTracker {
   public static final BacteSlimecopterTracker INSTANCE = new BacteSlimecopterTracker();
   public static final List items;
   public static final List itemsPrimary;
   public static final double DISTANCE;
   public static final Map lookupMap;
   public static final Regex PATTERN;
   public static final Regex PATTERN_PRIMARY;
   public static final List itemsSecondary;
   public static final List itemsFallback;
   public static int tickCounter;
   public static Integer index;
   public static Double score;
   public static boolean enabled;
   public static Long elapsedMs;
   public static int count;
   public static int tickCounterPrimary;
   public static int countPrimary;
   public static double distance;
   public static boolean enabledPrimary;
   public static BacteSlimecopterTracker.DistanceHolder distanceHolder;
   public static final ArrayList entries;
   public static Double scorePrimary;
   public static final HashMap cacheMap;

   public final int getTickCounter() {
      return tickCounter;
   }

   public final Integer getIndex() {
      return index;
   }

   public final Double getScore() {
      return score;
   }

   public final boolean isEnabled() {
      return enabled;
   }

   public final boolean hasDistanceHolder() {
      return distanceHolder != null;
   }

   public final double getDistance() {
      return BacteTickClock.INSTANCE.getEstimatedPingTicks() + 0.5;
   }

   public final void applyTimestamp(long longVal) {
      List slimecopterEntities = BacteFightTracker.INSTANCE.getSlimecopterEntities();
      if (slimecopterEntities.size() == 16) {
         Double value = this.resolveScoreForItems(slimecopterEntities);
         if (value != null) {
            double value2 = value;
            this.handleSlimecopter(longVal, value2);
         }
      } else {
         if (distanceHolder != null || !cacheMap.isEmpty()) {
            this.handleSlimecopter();
         }
      }
   }

   public final void applyLabel(String str, long longVal) {
      if (PATTERN.matches(str)) {
         this.applyTimestampPrimary(longVal);
      } else if (!PATTERN_PRIMARY.matches(str)) {
         Integer intVal = (Integer)lookupMap.get(str);
         if (intVal != null) {
            int idx = intVal.intValue();
            INSTANCE.applyCount(idx, longVal);
         }
      }
   }

   public final Double resolveScoreForDistance(double doubleVal) {
      if (distanceHolder == null) {
         return null;
      } else {
         BacteSlimecopterTracker.DistanceHolder distanceHolder2 = distanceHolder;
         if (score != null) {
            double value = score;
            return this.computeDistance(distanceHolder2, value, doubleVal, 0.0, null);
         } else {
            return null;
         }
      }
   }

   public final Pair resolvePairForDistance(double doubleVal, double doubleVal2) {
      return this.resolvePairForDistance(doubleVal, doubleVal2, false);
   }

   public final Pair resolvePairForDistancePrimary(double doubleVal, double doubleVal2) {
      return this.resolvePairForDistance(doubleVal, doubleVal2, true);
   }

   private Pair resolvePairForDistance(double doubleVal, double doubleVal2, boolean flag) {
      if (distanceHolder == null) {
         return null;
      } else {
         BacteSlimecopterTracker.DistanceHolder distanceHolder2 = distanceHolder;
         if (score == null) {
            return flag ? null : this.resolvePairForDistanceHolder(distanceHolder2, doubleVal2);
         } else {
            double value = score;
            double POSITIVE_INFINITY = Double.POSITIVE_INFINITY;
            double NEGATIVE_INFINITY = Double.NEGATIVE_INFINITY;
            double value2 = Math.abs(value);

            for (Double value3 : ((Iterable<java.lang.Double>)(this.getItems()))) {
               Iterator it = (flag ? itemsFallback : itemsSecondary).iterator();

               while (it.hasNext()) {
                  Double value4;
                  double value5;
                  double value6;
                  double value7;
                  label75: {
                     double value8 = ((Number)it.next()).doubleValue();
                     value4 = this.resolveScoreForDistanceHolder(distanceHolder2, value8);
                     value5 = this.computeDistance(distanceHolder2, value, doubleVal, value8, value3);
                     value6 = this.computeDistance(distanceHolder2, value, doubleVal2, value8, value3);
                     if (value4 != null) {
                        double value9 = value4.doubleValue();
                        if ((value9 > doubleVal && value9 < doubleVal2 ? value4 : null) != null) {
                           double value10 = (value9 > doubleVal && value9 < doubleVal2 ? value4 : null).doubleValue();
                           value7 = INSTANCE.computeDistance(distanceHolder2, value, value10, value8, value3);
                           break label75;
                        }
                     }

                     value7 = value5;
                  }

                  double value11 = value7;
                  double[] doubleVals = new double[]{value5, value6, value11};
                  POSITIVE_INFINITY = ComparisonsKt.minOf(POSITIVE_INFINITY, doubleVals);
                  doubleVals = new double[]{value5, value6, value11};
                  NEGATIVE_INFINITY = ComparisonsKt.maxOf(NEGATIVE_INFINITY, doubleVals);
                  if (value3 != null && value4 != null && doubleVal2 > value4) {
                     value2 = Math.max(value2, Math.abs(value3));
                  }
               }
            }

            double value12 = flag ? 0.0 : value2 * this.getDistancePrimary() + 1.0;
            return TuplesKt.to(POSITIVE_INFINITY - value12, NEGATIVE_INFINITY + value12);
         }
      }
   }

   private Pair resolvePairForDistanceHolder(BacteSlimecopterTracker.DistanceHolder distanceHolder2, double doubleVal) {
      double value;
      if (index != null) {
         int idx = index.intValue();
         value = Math.abs(((Number)items.get(idx)).doubleValue());
      } else {
         value = DISTANCE;
      }

      double value2 = value;
      double value3 = value2 * (Math.max(0.0, doubleVal - distanceHolder2.getDistance()) + this.getDistancePrimary()) + 1.0;
      return TuplesKt.to(distanceHolder2.getDistancePrimary() - value3, distanceHolder2.getDistancePrimary() + value3);
   }

   public final void resetState() {
      this.handleSlimecopter();
      index = null;
      elapsedMs = null;
      count = 0;
   }

   private void handleSlimecopter() {
      if (distanceHolder != null) {
         NebulaChatLogger.logText("Slimecopter", "Gone");
      }

      distanceHolder = null;
      score = null;
      enabled = true;
      entries.clear();
      scorePrimary = null;
      cacheMap.clear();
      tickCounterPrimary = 0;
      countPrimary = 0;
      distance = 0.0;
      enabledPrimary = false;
      int idx = tickCounter++;
   }

   private void applyTimestampPrimary(long longVal) {
      this.handleSlimecopter();
      index = 0;
      elapsedMs = longVal;
      count = 0;
      NebulaChatLogger.logText("Slimecopter", "Summoned");
   }

   private void applyCount(int idx, long longVal) {
      BacteSlimecopterTracker.DistanceHolder distanceHolder2 = distanceHolder;
      Double value = score;
      Double value2 = distanceHolder2 != null && value != null ? distanceHolder2.getDistancePrimary() + value * ((double)longVal - distanceHolder2.getDistance()) : null;
      index = idx;
      elapsedMs = longVal;
      tickCounterPrimary = 0;
      countPrimary = 0;
      distance = 0.0;
      enabledPrimary = false;
      entries.clear();
      score = this.getScorePrimary();
      enabled = true;
      BacteSlimecopterTracker.DistanceHolder distanceHolder3;
      if (value2 != null) {
         double value3 = value2.doubleValue();
         distanceHolder3 = new BacteSlimecopterTracker.DistanceHolder((double)longVal, value3);
      } else {
         distanceHolder3 = distanceHolder;
      }

      distanceHolder = distanceHolder3;
      int index2 = tickCounter++;
      NebulaChatLogger.logText(
         "Slimecopter", "Stage " + idx + ", " + (score != null ? NebulaRuntime.computeDistance(score, 2) : "unknown") + " degrees a tick"
      );
   }

   private Double resolveScoreForItems(List list) {
      double value = 0.0;
      double value2 = 0.0;
      boolean flag = false;
      Iterable iterable = list;
      int idx = 0;

      for (Object item : iterable) {
         int index2 = idx++;
         if (index2 < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         Slime slime = (Slime)item;
         Vec3 vec = BacteEntityPositionUtil.resolvePosition(slime);
         if (!Objects.equals(cacheMap.put(slime.getId(), vec), vec)) {
            flag = true;
            double value3 = -24.5 + (double)index2 * 3.2;
            if (!(Math.abs(value3) < 5.0)) {
               double value4 = Math.atan2(vec.z - BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().z, vec.x - BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().x)
                  + (value3 < 0.0 ? Math.PI : 0.0);
               value += Math.abs(value3) * Math.cos(value4);
               value2 += Math.abs(value3) * Math.sin(value4);
            }
         }
      }

      if (flag && (value != 0.0 || value2 != 0.0)) {
         double value5 = Math.toDegrees(Math.atan2(value2, value));
         double value6 = scorePrimary != null ? scorePrimary : value5;
         Double value7 = value6 + Mth.wrapDegrees(value5 - value6);
         double value8 = value7.doubleValue();
         scorePrimary = value8;
         return value7;
      } else {
         return null;
      }
   }

   private void handleSlimecopter(long longVal, double doubleVal) {
      if (distanceHolder == null) {
         int idx = tickCounter++;
         NebulaChatLogger.logText("Slimecopter", "Seen at " + NebulaRuntime.computeDistance(Mth.wrapDegrees(doubleVal), 1) + " degrees");
      }

      Double value = this.resolveScoreForDistance((double)longVal);
      Double value2 = score;
      if (value != null && value2 != null) {
         double value3 = doubleVal - value;
         if (Math.abs(value3) > Math.max(3.0, Math.abs(value2) * 2.5)) {
            countPrimary = Math.signum(value3) == distance ? countPrimary + 1 : 1;
            distance = Math.signum(value3);
            if (countPrimary < 3) {
               return;
            }

            NebulaChatLogger.logText(
               "Slimecopter",
               countPrimary + " updates off the prediction the same way (the last " + NebulaRuntime.computeDistance(value3, 1) + " degrees), refitting"
            );
            countPrimary = 0;
            int index2 = tickCounterPrimary++;
            if (tickCounterPrimary >= 3 && index != null) {
               NebulaChatLogger.logText(
                  "Slimecopter", "Refitted " + tickCounterPrimary + " times in a row in stage " + index + ", dropping the schedule"
               );
               index = null;
            }

            entries.clear();
            score = this.getScorePrimary();
            enabledPrimary = false;
            index2 = tickCounter++;
         } else {
            countPrimary = 0;
            tickCounterPrimary = 0;
            enabledPrimary = true;
         }
      }

      BacteSlimecopterTracker.DistanceHolder distanceHolder2 = (BacteSlimecopterTracker.DistanceHolder)CollectionsKt.lastOrNull(entries);
      boolean flag;
      if (distanceHolder2 != null) {
         BacteSlimecopterTracker.DistanceHolder distanceHolder3 = distanceHolder2;
         flag = (double)longVal - distanceHolder3.getDistance() > 9.0;
      } else {
         flag = false;
      }

      if (flag) {
         entries.clear();
      }

      entries.add(new BacteSlimecopterTracker.DistanceHolder((double)longVal, doubleVal));
      if (entries.size() > 8) {
         entries.remove(0);
      }

      this.applyTimestampSecondary(longVal);
   }

   private void applyTimestampSecondary(long longVal) {
      BacteSlimecopterTracker.DistanceHolder distanceHolder2 = (BacteSlimecopterTracker.DistanceHolder)CollectionsKt.last(entries);
      double value = distanceHolder2.getDistance() - ((BacteSlimecopterTracker.DistanceHolder)CollectionsKt.first(entries)).getDistance();
      Double value2 = value >= 5.0 ? this.getScoreAlt() : null;
      Integer intVal = index;
      if (intVal != null && count == 0 && value2 != null) {
         count = (int)(Math.signum(value2) * Math.signum(((Number)items.get(intVal)).doubleValue()));
         NebulaChatLogger.logText("Slimecopter", "Turning " + (count > 0 ? "+" : "-"));
      }

      Double scorePrimary2 = this.getScorePrimary();
      if (scorePrimary2 != null && value2 != null && Math.abs(value2 - scorePrimary2) > 0.15 * Math.abs(scorePrimary2) && value >= 24.0) {
         double value3 = NebulaRuntime.computeDistance(value2, 2);
         double value4 = NebulaRuntime.computeDistance(scorePrimary2, 2);
         double value5 = value3;
         NebulaChatLogger.logText("Slimecopter", "Measured " + value5 + " degrees a tick, not the scheduled " + value4 + ", dropping the schedule");
         index = null;
         scorePrimary2 = null;
      }

      Double value6 = scorePrimary2;
      if (scorePrimary2 == null) {
         if (value2 != null) {
            double value7 = value2.doubleValue();
            value6 = this.transformDistance(value7);
         } else {
            value6 = null;
         }
      }

      Double value8 = value6;
      if (value8 == null) {
         distanceHolder = new BacteSlimecopterTracker.DistanceHolder((double)longVal, distanceHolder2.getDistancePrimary());
      } else {
         if (score == null) {
            int idx = tickCounter++;
         }

         score = value8;
         enabled = !enabledPrimary || scorePrimary2 == null && entries.size() < 4;
         Iterable iterable = entries;
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            BacteSlimecopterTracker.DistanceHolder distanceHolder3 = (BacteSlimecopterTracker.DistanceHolder)item;
            list.add(distanceHolder3.getDistance() + (distanceHolder2.getDistancePrimary() - distanceHolder3.getDistancePrimary()) / value8);
         }

         List list2 = CollectionsKt.sorted((List)list);
         distanceHolder = new BacteSlimecopterTracker.DistanceHolder(((Number)list2.get(list2.size() / 2)).doubleValue(), distanceHolder2.getDistancePrimary());
      }
   }

   private Double getScoreAlt() {
      ArrayList list = new ArrayList();
      int idx = 0;

      for (int i = entries.size(); idx < i; idx++) {
         int index2 = idx + 1;

         for (int j = entries.size(); index2 < j; index2++) {
            double value = ((BacteSlimecopterTracker.DistanceHolder)entries.get(index2)).getDistance() - ((BacteSlimecopterTracker.DistanceHolder)entries.get(idx)).getDistance();
            if (value >= 3.0) {
               list.add(
                  (((BacteSlimecopterTracker.DistanceHolder)entries.get(index2)).getDistancePrimary() - ((BacteSlimecopterTracker.DistanceHolder)entries.get(idx)).getDistancePrimary()) / value
               );
            }
         }
      }

      if (list.isEmpty()) {
         return null;
      } else {
         CollectionsKt.sort(list);
         return (Double)list.get(list.size() / 2);
      }
   }

   private double transformDistance(double doubleVal) {
      Iterable iterable = itemsPrimary;
      Iterator it = iterable.iterator();
      if (!it.hasNext()) {
         throw new NoSuchElementException();
      } else {
         Object obj = it.next();
         Object item;
         if (!it.hasNext()) {
            item = obj;
         } else {
            double value = ((Number)obj).doubleValue();
            double value2 = Math.abs(Math.abs(doubleVal) - value);

            do {
               Object item2 = it.next();
               double value3 = ((Number)item2).doubleValue();
               double value4 = Math.abs(Math.abs(doubleVal) - value3);
               if (Double.compare(value2, value4) > 0) {
                  obj = item2;
                  value2 = value4;
               }
            } while (it.hasNext());

            item = obj;
         }

         double value5 = ((Number)item).doubleValue();
         return Math.abs(Math.abs(doubleVal) - value5) <= 0.15 * value5 ? Math.signum(doubleVal) * value5 : doubleVal;
      }
   }

   private Double getScorePrimary() {
      if (index != null) {
         int idx = index;
         return count == 0 ? null : ((Number)items.get(idx)).doubleValue() * (double)count;
      } else {
         return null;
      }
   }

   private Double getScoreSecondary() {
      if (index != null) {
         int idx = index;
         if (elapsedMs != null) {
            long val = elapsedMs;
            return idx >= CollectionsKt.getLastIndex(items)
               ? null
               : (double)val + (idx + 1 == CollectionsKt.getLastIndex(items) ? 80.0 : 160.0);
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private List getItems() {
      if (index != null) {
         int idx = index;
         if (idx >= CollectionsKt.getLastIndex(items) || elapsedMs == null) {
            return CollectionsKt.listOf(null);
         } else if (count != 0) {
            return CollectionsKt.listOf(Double.valueOf(((Number)items.get(idx + 1)).doubleValue() * (double)count));
         } else {
            Double[] doubleVals = new Double[]{(Double)items.get(idx + 1), -((Number)items.get(idx + 1)).doubleValue()};
            return CollectionsKt.listOf(doubleVals);
         }
      } else {
         return CollectionsKt.listOf(null);
      }
   }

   private double computeDistance(BacteSlimecopterTracker.DistanceHolder distanceHolder2, double doubleVal, double doubleVal2, double doubleVal3, Double doubleVal4) {
      Double value = this.resolveScoreForDistanceHolder(distanceHolder2, doubleVal3);
      return doubleVal4 != null && value != null && !(doubleVal2 <= value)
         ? distanceHolder2.getDistancePrimary() + doubleVal * (value - distanceHolder2.getDistance()) + doubleVal4 * (doubleVal2 - value)
         : distanceHolder2.getDistancePrimary() + doubleVal * (doubleVal2 - distanceHolder2.getDistance());
   }

   private Double resolveScoreForDistanceHolder(BacteSlimecopterTracker.DistanceHolder distanceHolder2, double doubleVal) {
      Double scoreSecondary = this.getScoreSecondary();
      return scoreSecondary != null ? RangesKt.coerceAtLeast(scoreSecondary + doubleVal, distanceHolder2.getDistance()) : null;
   }

   private double getDistancePrimary() {
      return 0.5 + 2.0 * ServerPingTracker.INSTANCE.getDistance() / 50.0 + (enabled ? 1.5 : 0.0);
   }

   static {
      Double[] doubleVals = new Double[]{3.0, -3.0, 4.5, -6.0, 8.4, 2.142857142857143, 3.0};
      items = CollectionsKt.listOf(doubleVals);
      Iterable iterable = items;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         double doubleVal = ((Number)item).doubleValue();
         list.add(Math.abs(doubleVal));
      }

      itemsPrimary = CollectionsKt.distinct((List)list);
      DISTANCE = CollectionsKt.maxOrThrow((Iterable<Double>) itemsPrimary);
      Pair[] pairs = new Pair[]{
         TuplesKt.to("The Slimecopter reverses!", 1),
         TuplesKt.to("The Slimecopter flips and cranks it up!", 2),
         TuplesKt.to("The Slimecopter flips and cranks it up more!", 3),
         TuplesKt.to("The Slimecopter flips and reaches terminal velocity!", 4),
         TuplesKt.to("The Slimecopter is tired...", 5),
         TuplesKt.to("The Slimecopter was just kidding!", 6)
      };
      lookupMap = MapsKt.mapOf(pairs);
      PATTERN = new Regex("^(?:B|Ba|Bac|Bact|Bacte) has summoned a Slimecopter!$");
      PATTERN_PRIMARY = new Regex("^Slime removed \\d+s\\S* from you using Slimecopter!$");
      doubleVals = new Double[]{-2.0, 6.0};
      itemsSecondary = CollectionsKt.listOf(doubleVals);
      itemsFallback = CollectionsKt.listOf(Double.valueOf(0.0));
      enabled = true;
      entries = new ArrayList();
      cacheMap = new HashMap();
   }

   public static final class DistanceHolder {
      public final double distance;
      public final double distancePrimary;

      public DistanceHolder(double distance2, double distancePrimary2) {
         this.distance = distance2;
         this.distancePrimary = distancePrimary2;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final double getDistancePrimary() {
         return this.distancePrimary;
      }
   }
}
