package zip.nebula.client.util.kotlin;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.collections.Grouping;
import kotlin.collections.GroupingKt;
import kotlin.collections.MapsKt;
import zip.nebula.client.skyblock.tab.TabListLineChanges;
import zip.nebula.client.util.math.CooldownTimer;
public final class MultisetDiff {
   public static final TabListLineChanges diffLists(List list, List list2, boolean flag) {
      return flag
         ? new TabListLineChanges(list2, list, false)
         : new TabListLineChanges(
            subtractMultiset(list, list2), subtractMultiset(list2, list), !Objects.equals(intersectMultisetInOrder(list, list2), intersectMultisetInOrder(list2, list))
         );
   }

   public static final List subtractMultiset(List list, List list2) {
      Iterable iterable = list;
      Map map = MapsKt.toMutableMap(GroupingKt.eachCount(new MultisetDiff.SubtractIdentityGrouping(iterable)));
      iterable = list2;
      Collection list3 = new ArrayList();

      for (Object item : iterable) {
         Integer intVal = (Integer)map.get(item);
         int idx = intVal != null ? intVal : 0;
         boolean matched;
         if (idx == 0) {
            matched = true;
         } else {
            map.put(item, idx - 1);
            matched = false;
         }

         if (matched) {
            list3.add(item);
         }
      }

      return (List)list3;
   }

   private static final List intersectMultisetInOrder(List list, List list2) {
      Iterable iterable = list2;
      Map map = MapsKt.toMutableMap(GroupingKt.eachCount(new MultisetDiff.IdentityGrouping(iterable)));
      iterable = list;
      Collection list3 = new ArrayList();

      for (Object item : iterable) {
         Integer intVal = (Integer)map.get(item);
         int idx = intVal != null ? intVal : 0;
         boolean matched;
         if (idx == 0) {
            matched = false;
         } else {
            map.put(item, idx - 1);
            matched = true;
         }

         if (matched) {
            list3.add(item);
         }
      }

      return (List)list3;
   }

   public static final class IdentityGrouping implements Grouping {
      public final Iterable source;

      @Override
      public Iterator sourceIterator() {
         return this.source.iterator();
      }

      public IdentityGrouping(Iterable source2) {
         this.source = source2;
      }

      @Override
      public Object keyOf(Object obj) {
         return obj;
      }
   }

   public static final class SubtractIdentityGrouping implements Grouping {
      public final Iterable source;

      @Override
      public Iterator sourceIterator() {
         return this.source.iterator();
      }

      public SubtractIdentityGrouping(Iterable source2) {
         this.source = source2;
      }

      @Override
      public Object keyOf(Object obj) {
         return obj;
      }
   }
}
