package zip.nebula.client.feature.farming.pest;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.sequences.Sequence;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class GardenPestTracker {
   public static final GardenPestTabSnapshot resolveEntry(List list) {
      boolean flag = false;
      Integer intVal = null;
      Set set = new LinkedHashSet();
      Boolean boolVal = null;
      String str = null;
      Boolean boolVal2 = null;
      Iterable iterable = list;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         String text = (String)item;
         list2.add(StringsKt.trim(NebulaRuntime.parseTextSecondary(text)).toString());
      }

      for (String text2 : ((Iterable<java.lang.String>)((List)list2))) {
         if (text2.startsWith("Pests:")) {
            flag = true;
         } else if (flag) {
            if (text2.startsWith("Alive:")) {
               Integer parsedInt = StringsKt.toIntOrNull(
                  StringsKt.trim(KotlinStringUtils.substringAfter(text2, ':')).toString()
               );
               if (parsedInt == null) {
                  parsedInt = 0;
               }

               intVal = parsedInt;
            }

            if (text2.startsWith("Plots:")) {
               Sequence sequence = KotlinReflectBridge.Regex_findAll$default(new Regex("\\d+"), text2, 0, 2, null);
               Collection collection = set;

               for (Object item2 : KotlinResultUtils.iterable(sequence)) {
                  MatchResult match = (MatchResult)item2;
                  collection.add(Integer.parseInt(match.getValue()));
               }
            }

            if (text2.startsWith("Bonus:")) {
               boolVal = !Objects.equals(text2, "Bonus: INACTIVE");
            }

            if (text2.startsWith("Spray:")) {
               str = StringsKt.trim(KotlinStringUtils.substringAfter(text2, ':')).toString();
            }

            if (text2.startsWith("Repellent:")) {
               boolVal2 = KotlinStdlib.containsChar(text2, '(', false, 2);
            }
         }
      }

      return new GardenPestTabSnapshot(intVal, set, boolVal, str, boolVal2);
   }
}
