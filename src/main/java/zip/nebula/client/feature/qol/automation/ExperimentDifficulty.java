package zip.nebula.client.feature.qol.automation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
public enum ExperimentDifficulty {
   Beginner(21, new IntRange[]{new IntRange(19, 25), new IntRange(28, 34)}),
   High(22, new IntRange[]{new IntRange(11, 15), new IntRange(20, 24), new IntRange(29, 33), new IntRange(38, 42)}),
   Grand(23, new IntRange[]{new IntRange(11, 15), new IntRange(20, 24), new IntRange(29, 33), new IntRange(38, 42)}),
   Supreme(30, new IntRange[]{new IntRange(10, 16), new IntRange(19, 25), new IntRange(28, 34), new IntRange(37, 43)}),
   Transcendent(31, new IntRange[]{new IntRange(10, 16), new IntRange(19, 25), new IntRange(28, 34), new IntRange(37, 43)}),
   Metaphysical(32, new IntRange[]{new IntRange(10, 16), new IntRange(19, 25), new IntRange(28, 34), new IntRange(37, 43)});

   public static final ExperimentDifficulty.CompanionHandler Companion = new ExperimentDifficulty.CompanionHandler(null);
   public final int count;
   public final List items;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

   private ExperimentDifficulty(int count2, IntRange... intRanges) {
      this.count = count2;
      IntRange[] intRanges2 = intRanges;
      Collection list = new ArrayList();
      int idx = 0;

      for (int i = intRanges.length; idx < i; idx++) {
         IntRange intRange = intRanges2[idx];
         Iterable iterable = intRange;
         CollectionsKt.addAll(list, iterable);
      }

      this.items = (List)list;
   }


   public final List getItems() {
      return this.items;
   }

   public final int getCount() {
      return this.count;
   }


   public static final class CompanionHandler {
      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public CompanionHandler() {
      }

      public final ExperimentDifficulty resolveExperimentDifficulty(String str) {
         Iterable entries = ExperimentDifficulty.getEntries();
         Iterator it = entries.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               ExperimentDifficulty experimentDifficulty = (ExperimentDifficulty)item;
               if (!Objects.equals(str, "Superpairs (" + experimentDifficulty.name() + ")")) {
                  continue;
               }

               obj = item;
               break;
            }

         return (ExperimentDifficulty)obj;
      }
   }
}
