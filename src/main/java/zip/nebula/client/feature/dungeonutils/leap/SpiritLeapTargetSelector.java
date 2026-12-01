package zip.nebula.client.feature.dungeonutils.leap;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;

import zip.nebula.client.feature.dungeonutils.room.DungeonPlayerDisplayMode;
public final class SpiritLeapTargetSelector {
   public static final SpiritLeapTargetSelector INSTANCE = new SpiritLeapTargetSelector();
   public static final Regex ZA_PATTERN = new Regex("^(?:\\[[^]]+] )?([A-Za-z0-9_]{1,16})$");

   public final boolean canHandleEntry(LeapPlayer leapPlayer, String str) {
      String text = StringsKt.trim(str).toString();
      return text.length() > 0 && (StringsKt.equals(leapPlayer.getName(), text, true) || StringsKt.equals(leapPlayer.getClassName(), text, true));
   }

   public static List invokeWithDefaults(SpiritLeapTargetSelector spiritLeapTargetSelector, List list, String str, boolean flag, int idx, Object obj) {
      if ((idx & 4) != 0) {
         flag = false;
      }

      return spiritLeapTargetSelector.resolveItems(list, str, flag);
   }


   public final List resolveItems(List list, String str, boolean flag) {
      Iterable iterable = list;
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         LeapPlayer leapPlayer = (LeapPlayer)item;
         if (!leapPlayer.isSelf()
            && !leapPlayer.isDead()
            && (flag ? StringsKt.equals(leapPlayer.getName(), StringsKt.trim(str).toString(), true) : INSTANCE.canHandleEntry(leapPlayer, str))) {
            list2.add(item);
         }
      }

      return (List)list2;
   }

   static {
   }

   public final String resolveZaPattern(String str) {
      MatchResult match = ZA_PATTERN.matchEntire(StringsKt.trim(str).toString());
      if (match != null) {
         List groups = match.getGroupValues();
         if (groups != null) {
            return (String)groups.get(1);
         }
      }

      return null;
   }

   public final List collectItems(List list, DungeonPlayerDisplayMode dungeonPlayerDisplayMode, List list2, boolean flag) {
      Iterable iterable = list;
      Collection list3 = new ArrayList();
      int idx = 0;

      for (Object item : iterable) {
         LeapPlayer leapPlayer = (LeapPlayer)item;
         if (!leapPlayer.isSelf()) {
            list3.add(item);
         }
      }

      List list4 = (List)list3;
      Comparator teammateNameComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         LeapPlayer cmpLeapPlayer = (LeapPlayer)_cmpA1;
         Comparable cmpComparable = cmpLeapPlayer.getName().toLowerCase(Locale.ROOT);
         cmpLeapPlayer = (LeapPlayer)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, cmpLeapPlayer.getName().toLowerCase(Locale.ROOT));
      });

      List list5 = switch (dungeonPlayerDisplayMode) {
         case CLASS -> CollectionsKt.take(CollectionsKt.sortedWith(list4, ComparisonsKt.then(((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         LeapPlayer cmpLeapPlayer2 = (LeapPlayer)_cmpA2;
         Comparable cmpComparable3 = cmpLeapPlayer2.getClassName().toLowerCase(Locale.ROOT);
         cmpLeapPlayer2 = (LeapPlayer)_cmpB2;
         Comparable cmpComparable22 = cmpComparable3;
         return ComparisonsKt.compareValues(cmpComparable22, cmpLeapPlayer2.getClassName().toLowerCase(Locale.ROOT));
      }), teammateNameComparator)), 4);
         case NAME -> CollectionsKt.take(CollectionsKt.sortedWith(list4, teammateNameComparator), 4);
         case NONE -> CollectionsKt.take(list4, 4);
         case ODIN -> {
            idx = (byte)4;
            ArrayList list6 = new ArrayList(idx);

            for (int i = 0; i < idx; i++) {
               list6.add(null);
            }

            List list7 = list6;
            List list8 = new ArrayList();
            Iterable iterable2 = CollectionsKt.sortedWith(list4, ComparisonsKt.then(((java.util.Comparator) (_cmpA3, _cmpB3) -> {
         LeapPlayer cmpLeapPlayer3 = (LeapPlayer)_cmpA3;
         Comparable cmpPriority = cmpLeapPlayer3.getPriority();
         cmpLeapPlayer3 = (LeapPlayer)_cmpB3;
         Comparable cmpComparable4 = cmpPriority;
         return ComparisonsKt.compareValues(cmpComparable4, cmpLeapPlayer3.getPriority());
      }), teammateNameComparator));

            for (Object item2 : iterable2) {
               LeapPlayer leapPlayer2 = (LeapPlayer)item2;
               int count = list7.size();
               int quadrant = leapPlayer2.getQuadrant();
               if (((0 <= quadrant) && (quadrant < count)) && list7.get(leapPlayer2.getQuadrant()) == null) {
                  list7.set(leapPlayer2.getQuadrant(), leapPlayer2);
               } else {
                  list8.add(leapPlayer2);
               }
            }

            Iterable indices = CollectionsKt.getIndices(list7);
            Collection list9 = new ArrayList();

            for (Object item3 : indices) {
               int index = ((Number)item3).intValue();
               if (list7.get(index) == null) {
                  list9.add(item3);
               }
            }

            Iterable iterable3 = CollectionsKt.zip((List)list9, list8);

            for (Object item4 : iterable3) {
               Pair pair = (Pair)item4;
               int index2 = ((Number)pair.component1()).intValue();
               LeapPlayer leapPlayer3 = (LeapPlayer)pair.component2();
               list7.set(index2, leapPlayer3);
            }

            yield list7;
         }
         case CUSTOM -> {
            List list10 = CollectionsKt.toMutableList(CollectionsKt.sortedWith(list4, teammateNameComparator));
            byte sizeDp = 4;
            ArrayList list11 = new ArrayList(sizeDp);

            for (int j = 0; j < sizeDp; j++) {
               Object orNull = CollectionsKt.getOrNull(list2, j);
               if (orNull == null) {
                  orNull = "";
               }

               String str = ((String) orNull);
               Iterable iterable4 = list10;
               Iterator it = iterable4.iterator();

               orNull = null;
               while (it.hasNext()) {

                  Object obj = it.next();
                  LeapPlayer leapPlayer4 = (LeapPlayer)obj;
                  if (INSTANCE.canHandleEntry(leapPlayer4, str)) {
                     orNull = obj;
                     break;
                  }
               }

               Object leapPlayer5 = (orNull);
               LeapPlayer leapPlayer6;
               if ((LeapPlayer)(orNull) != null) {
                  LeapPlayer leapPlayer7 = ((LeapPlayer) leapPlayer5);
                  list10.remove(leapPlayer7);
                  leapPlayer6 = leapPlayer7;
               } else {
                  leapPlayer6 = null;
               }

               list11.add(leapPlayer6);
            }

            List list12 = list11;
            if (flag) {
               Iterable indices2 = CollectionsKt.getIndices(list12);
               Collection list13 = new ArrayList();

               for (Object item5 : indices2) {
                  int index3 = ((Number)item5).intValue();
                  if (list12.get(index3) == null) {
                     list13.add(item5);
                  }
               }

               Iterable iterable5 = CollectionsKt.zip((List)list13, list10);

               for (Object item6 : iterable5) {
                  Pair pair2 = (Pair)item6;
                  int index4 = ((Number)pair2.component1()).intValue();
                  LeapPlayer leapPlayer8 = (LeapPlayer)pair2.component2();
                  list12.set(index4, leapPlayer8);
               }
            }

            yield list12;
         }
         default -> throw new NoWhenBranchMatchedException();
      };
      Collection collection = list5;
      idx = RangesKt.coerceAtLeast(4 - list5.size(), 0);
      Collection collection2 = collection;
      ArrayList list14 = new ArrayList(idx);

      for (int k = 0; k < idx; k++) {
         list14.add(null);
      }

      return CollectionsKt.plus(collection2, list14);
   }


   



}
