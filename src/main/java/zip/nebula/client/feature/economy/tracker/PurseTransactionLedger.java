package zip.nebula.client.feature.economy.tracker;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class PurseTransactionLedger {
   public final List items = new ArrayList();
   public final List primaryItems = new ArrayList();
   public final List secondaryItems = new ArrayList();
   public long timestamp;
   public static final List alternateItems;
   public static final Regex MATCH_PATTERN = new Regex("^Trade completed with .+!$");

   private void processTimestamp(long longVal) {
      Iterable items2 = this.items;
      Collection list = new ArrayList();

      for (Object item : items2) {
         PurseTransactionLedger.StateData stateData = (PurseTransactionLedger.StateData)item;
         if (longVal - stateData.getTimestamp() > 5000L) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      Iterable primaryItems2 = this.primaryItems;
      Collection list3 = new ArrayList();

      for (Object item2 : primaryItems2) {
         PurseTransactionLedger.StateData stateData2 = (PurseTransactionLedger.StateData)item2;
         if (longVal - stateData2.getTimestamp() > 30000L) {
            list3.add(item2);
         }
      }

      List list4 = (List)list3;
      if (!list2.isEmpty()) {
         Iterable iterable = list2;
         double value = 0.0;

         for (Object item3 : iterable) {
            PurseTransactionLedger.StateData stateData3 = (PurseTransactionLedger.StateData)item3;
            double distance = stateData3.getDistance();
            value += distance;
         }

         ProfitTrackerLogger.INSTANCE.logProfitPrimary("Expired " + ProfitTrackerLogger.INSTANCE.formatText(value) + " unused sale coins");
      }

      if (!list4.isEmpty()) {
         Iterable iterable2 = list4;
         double value2 = 0.0;

         for (Object item4 : iterable2) {
            PurseTransactionLedger.StateData stateData4 = (PurseTransactionLedger.StateData)item4;
            double distance2 = stateData4.getDistance();
            value2 += distance2;
         }

         ProfitTrackerLogger.INSTANCE.logProfitPrimary("Expired " + ProfitTrackerLogger.INSTANCE.formatText(value2) + " of drops that never came back");
      }

      CollectionsKt.removeAll(this.items, CollectionsKt.toSet(list2));
      CollectionsKt.removeAll(this.primaryItems, CollectionsKt.toSet(list4));
   }

   public final void processTarget() {
      if (!this.primaryItems.isEmpty() || !this.secondaryItems.isEmpty()) {
         Iterable secondaryItems2 = this.secondaryItems;
         double value = 0.0;

         for (Object item : secondaryItems2) {
            PurseTransactionLedger.StateData stateData = (PurseTransactionLedger.StateData)item;
            double distance = stateData.getDistance();
            value += distance;
         }

         String str = ProfitTrackerLogger.INSTANCE.formatText(value);
         secondaryItems2 = this.primaryItems;
         String text = str;
         value = 0.0;

         for (Object item2 : secondaryItems2) {
            PurseTransactionLedger.StateData stateData2 = (PurseTransactionLedger.StateData)item2;
            double distance2 = stateData2.getDistance();
            value += distance2;
         }

         ProfitTrackerLogger.INSTANCE.logProfitPrimary("Purse state cleared, dropped " + text + " unsettled and " + ProfitTrackerLogger.INSTANCE.formatText(value) + " of drops");
      }

      this.primaryItems.clear();
      this.secondaryItems.clear();
   }

   public static final CharSequence resolveVarVar(long longVal, PurseTransactionLedger.StateData stateData) {
      return ProfitTrackerLogger.INSTANCE.formatText(stateData.getDistance()) + " " + (longVal - stateData.getTimestamp()) + "ms ago";
   }

   public final double resolveDistance(long longVal) {
      Iterable secondaryItems2 = this.secondaryItems;
      ArrayList list = new ArrayList();
      ArrayList list2 = new ArrayList();

      for (Object item : secondaryItems2) {
         PurseTransactionLedger.StateData stateData = (PurseTransactionLedger.StateData)item;
         if (longVal - stateData.getTimestamp() >= 2000L) {
            list.add(item);
         } else {
            list2.add(item);
         }
      }

      Pair pair = new Pair(list, list2);
      List list3 = (List)pair.component1();
      List list4 = (List)pair.component2();
      if (list3.isEmpty()) {
         return 0.0;
      } else {
         this.secondaryItems.clear();
         CollectionsKt.addAll(this.secondaryItems, list4);
         Iterable iterable = list3;
         double value = 0.0;

         for (Object item2 : iterable) {
            PurseTransactionLedger.StateData stateData2 = (PurseTransactionLedger.StateData)item2;
            double distance = stateData2.getDistance();
            value += distance;
         }

         String str = ProfitTrackerLogger.INSTANCE.formatText(value);
         int count = list3.size();
         String text = this.formatText(longVal);
         int idx = count;
         String text2 = str;
         ProfitTrackerLogger.INSTANCE.logProfitPrimary("Settled " + text2 + " purse coins from " + idx + " increase(s) (" + text + ")");
         return value;
      }
   }

   public final void processText(String str, long longVal) {
      if (MATCH_PATTERN.matches(str)) {
         this.applyTimestamp(longVal + 3000L);
         ProfitTrackerLogger.INSTANCE.logProfitPrimary("Trade completed, purse increases blocked for 3000ms: \"" + str + "\"");
      } else {
         Iterator it = alternateItems.iterator();

         MatchResult match;
         match = null;
         while (it.hasNext()) {
               Regex regex = (Regex)it.next();
               MatchResult match2 = regex.matchEntire(str);
               if (match2 == null) {
                  continue;
               }

               match = match2;
               break;
            }

         if (match != null) {
            List groups = match.getGroupValues();
            if (groups != null) {
               String text = (String)groups.get(1);
               if (text != null) {
                  String text2 = text;

                  double value = switch (Character.toLowerCase(StringsKt.last(text2))) {
                     case 'b' -> 1.0E9;
                     case 'k' -> 1000.0;
                     case 'm' -> 1000000.0;
                     default -> 1.0;
                  };
                  String text3 = value == 1.0 ? text2 : StringsKt.dropLast(text2, 1);
                  Double parsedDouble = StringsKt.toDoubleOrNull(text3.replace(",", ""));
                  if (parsedDouble == null) {
                     ProfitTrackerLogger.INSTANCE.logProfit("Sale message matched but its amount \"" + text2 + "\" didn't parse: \"" + str + "\"");
                     return;
                  }

                  this.items.add(new PurseTransactionLedger.StateData(parsedDouble * value, longVal));
                  ProfitTrackerLogger.INSTANCE.logProfitPrimary("Queued " + ProfitTrackerLogger.INSTANCE.formatText(parsedDouble * value) + " sale coins to exclude for 5000ms: \"" + str + "\"");
                  return;
               }
            }
         }
      }
   }

   public static final boolean isState(PurseTransactionLedger.StateData stateData) {
      return stateData.getDistance() <= 0.0;
   }

   public static final boolean isStatePrimary(PurseTransactionLedger.StateData stateData) {
      return stateData.getDistance() <= 0.0;
   }

   public final void applyTimestamp(long longVal) {
      this.timestamp = Math.max(this.timestamp, longVal);
   }

   private String formatText(long longVal) {
      StringBuilder sb = new StringBuilder();
      sb.append(
         "sales "
            + KotlinStdlib.joinToString(this.items, null, "[", "]", 0, null, ((kotlin.jvm.functions.Function1) stateData -> PurseTransactionLedger.resolveVarVarSecondary(longVal, (PurseTransactionLedger.StateData) stateData)), 25)
      );
      sb.append(
         ", drops "
            + KotlinStdlib.joinToString(this.primaryItems, null, "[", "]", 0, null, ((kotlin.jvm.functions.Function1) stateData -> PurseTransactionLedger.resolveVarVar(longVal, (PurseTransactionLedger.StateData) stateData)), 25)
      );
      sb.append(
         ", unsettled "
            + KotlinStdlib.joinToString(this.secondaryItems, null, "[", "]", 0, null, ((kotlin.jvm.functions.Function1) stateData -> PurseTransactionLedger.resolveVarVarPrimary(longVal, (PurseTransactionLedger.StateData) stateData)), 25)
      );
      sb.append(longVal < this.timestamp ? ", blocked " + (this.timestamp - longVal) + "ms more" : ", not blocked");
      return sb.toString();
   }

   static {
      Regex[] regexs = new Regex[]{
         new Regex("^You have withdrawn ([\\d,.]+[kKmMbB]?) coins!.*$"),
         new Regex("^\\[Bazaar] Sold .+ for ([\\d,.]+) coins!$"),
         new Regex("^\\[Bazaar] Claimed ([\\d,.]+) coins from selling .+$"),
         new Regex("^You collected ([\\d,.]+) coins from selling .+ in an auction!$"),
         new Regex("^You sold .+ for ([\\d,.]+) Coins!$")
      };
      alternateItems = CollectionsKt.listOf(regexs);
   }

   public static final CharSequence resolveVarVarPrimary(long longVal, PurseTransactionLedger.StateData stateData) {
      return ProfitTrackerLogger.INSTANCE.formatText(stateData.getDistance()) + " " + (longVal - stateData.getTimestamp()) + "ms ago";
   }

   public static final boolean isStateSecondary(PurseTransactionLedger.StateData stateData) {
      return stateData.getDistance() <= 0.0;
   }

   public final double resolveDistance(double doubleVal, boolean flag, long longVal) {
      this.processTimestamp(longVal);
      if (doubleVal < 0.0) {
         double value = this.resolveDistance(CollectionsKt.asReversedMutable(this.secondaryItems), -doubleVal);
         CollectionsKt.removeAll(this.secondaryItems, ((kotlin.jvm.functions.Function1) stateData -> PurseTransactionLedger.isStateSecondary((PurseTransactionLedger.StateData) stateData)));
         double value2 = -doubleVal - value;
         if (value > 0.0) {
            this.primaryItems.add(new PurseTransactionLedger.StateData(value, longVal));
         }

         String str = ProfitTrackerLogger.INSTANCE.formatText(-doubleVal);
         String text = ProfitTrackerLogger.INSTANCE.formatText(value2);
         String text2 = ProfitTrackerLogger.INSTANCE.formatText(value);
         String text3 = this.formatText(longVal);
         String text4 = text2;
         String text5 = text;
         String text6 = str;
         ProfitTrackerLogger.INSTANCE.logProfitPrimary("Purse drop " + text6 + ": took back " + text5 + " unsettled, queued " + text4 + " as a drop for 30000ms (" + text3 + ")");
         return 0.0;
      } else {
         double value3 = this.resolveDistance(this.primaryItems, doubleVal);
         CollectionsKt.removeAll(this.primaryItems, ((kotlin.jvm.functions.Function1) stateData -> PurseTransactionLedger.isStatePrimary((PurseTransactionLedger.StateData) stateData)));
         double value4 = doubleVal - value3;
         if (longVal < this.timestamp) {
            String text7 = ProfitTrackerLogger.INSTANCE.formatText(doubleVal);
            String text8 = ProfitTrackerLogger.INSTANCE.formatText(value4);
            String text9 = ProfitTrackerLogger.INSTANCE.formatText(value3);
            long val = this.timestamp - longVal;
            String text10 = this.formatText(longVal);
            long val2 = val;
            String text11 = text9;
            String text12 = text8;
            String text13 = text7;
            ProfitTrackerLogger.INSTANCE.logProfitPrimary(
               "Purse gain " + text13 + ": " + text12 + " came back from drops, rest " + text11 + " blocked for " + val2 + "ms more (" + text10 + ")"
            );
            return 0.0;
         } else {
            double value5 = this.resolveDistance(this.items, value3);
            CollectionsKt.removeAll(this.items, ((kotlin.jvm.functions.Function1) stateData -> PurseTransactionLedger.isState((PurseTransactionLedger.StateData) stateData)));
            double value6 = value3 - value5;
            double value7 = flag ? value5 : 0.0;
            if (value7 > 0.0) {
               this.secondaryItems.add(new PurseTransactionLedger.StateData(value7, longVal));
            }

            String text14 = ProfitTrackerLogger.INSTANCE.formatText(doubleVal);
            String text15 = ProfitTrackerLogger.INSTANCE.formatText(value4);
            String text16 = ProfitTrackerLogger.INSTANCE.formatText(value6);
            String text17 = ProfitTrackerLogger.INSTANCE.formatText(value7);
            String text18 = !flag && value5 > 0.0 ? ", " + ProfitTrackerLogger.INSTANCE.formatText(value5) + " ignored (macro not active)" : "";
            String text19 = this.formatText(longVal);
            String text20 = text18;
            String text21 = text17;
            String text22 = text16;
            String text23 = text15;
            String text24 = text14;
            ProfitTrackerLogger.INSTANCE.logProfitPrimary(
               "Purse gain "
                  + text24
                  + ": "
                  + text23
                  + " came back from drops, "
                  + text22
                  + " were sales, "
                  + text21
                  + " pending settle"
                  + text20
                  + " ("
                  + text19
                  + ")"
            );
            return value7;
         }
      }
   }

   private double resolveDistance(List list, double doubleVal) {
      double value = doubleVal;

      for (PurseTransactionLedger.StateData stateData : ((Iterable<PurseTransactionLedger.StateData>)(list))) {
         if (value <= 0.0) {
            break;
         }

         double value2 = Math.min(stateData.getDistance(), value);
         stateData.setDistance(stateData.getDistance() - value2);
         value -= value2;
      }

      return value;
   }

   public final String resolvePurse(long longVal) {
      return "Purse: " + this.formatText(longVal);
   }

   public static final CharSequence resolveVarVarSecondary(long longVal, PurseTransactionLedger.StateData stateData) {
      return ProfitTrackerLogger.INSTANCE.formatText(stateData.getDistance()) + " " + (longVal - stateData.getTimestamp()) + "ms ago";
   }


   public static final class StateData {
      public double distance;
      public final long timestamp;

      public StateData(double distance2, long timestamp2) {
         this.distance = distance2;
         this.timestamp = timestamp2;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final void setDistance(double distance2) {
         this.distance = distance2;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }
   }
}
