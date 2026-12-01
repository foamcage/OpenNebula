package zip.nebula.client.feature.dungeonutils.m7;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Iterator;
import kotlin.text.Regex;
import kotlin.text.StringsKt;

public final class CorruptedRelicTracker {
   public static final CorruptedRelicTracker INSTANCE = new CorruptedRelicTracker();
   public static final Regex MATCH_PATTERN = new Regex("^(\\w{1,16}) picked the Corrupted (Red|Orange|Green|Blue|Purple) Relic!$");

   public final Regex getMATCH_PATTERN() {
      return MATCH_PATTERN;
   }

   public final M7DragonType resolveRed(String str) {
      Iterable entries = M7DragonType.getEntries();
      Iterator it = entries.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            M7DragonType m7DragonType = (M7DragonType)item;
            if (!StringsKt.equals(str, "Corrupted " + m7DragonType.getLabel() + " Relic", true)) {
               continue;
            }

            obj = item;
            break;
         }

      return (M7DragonType)obj;
   }

   public final boolean canHandleAmount(double doubleVal) {
      return doubleVal > 45.0 && doubleVal <= 100.0;
   }

   public final boolean canHandleAmountSecondary(double doubleVal) {
      return Math.abs(doubleVal) <= Double.MAX_VALUE && doubleVal <= 45.0;
   }
}
