package zip.nebula.client.feature.mining;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.feature.mining.hotm.HotmMenuNode;
public final class HotmMenuParser {
   public static final HotmMenuParser INSTANCE = new HotmMenuParser();
   public static final Regex MATCH_PATTERN = new Regex("(?:Current )?Level:?\\s*(\\d+)(?:/(\\d+))?", RegexOption.IGNORE_CASE);
   public static final Regex MATCH_PATTERN_PRIMARY = new Regex("^(?:Available )?Tokens?(?: of the Mountain)?\\s*:\\s*([0-9,]+)$", RegexOption.IGNORE_CASE);
   public static final Regex MATCH_PATTERN_SECONDARY = new Regex("Heart of the Mountain Tier:?\\s*([0-9]+|[IVX]+)", RegexOption.IGNORE_CASE);
   public static final Regex TIER_IVX_PATTERN = new Regex("^Tier:?\\s*([0-9]+|[IVX]+)$", RegexOption.IGNORE_CASE);
   public static final Regex MATCH_PATTERN_FALLBACK = new Regex("^Heart of the Mountain\\s+Tier:?\\s*([0-9]+|[IVX]+)$", RegexOption.IGNORE_CASE);
   public static final Regex MATCH_PATTERN_EXTRA = new Regex("^([0-9,]+) (Mithril|Gemstone|Glacite) Powder$", RegexOption.IGNORE_CASE);
   public static final Regex BLOCKED_PATTERN = new Regex("\\bLOCKED\\b", RegexOption.IGNORE_CASE);

   public final boolean canHandleLabel(String str) {
      return StringsKt.startsWith(this.transformLabel(str), "This menu has been throttled!", true);
   }

   private String transformLabel(String str) {
      return StringsKt.trim(NebulaRuntime.parseTextSecondary(str)).toString();
   }

   public final HotmMenuNode computeNativeLabel(String str, List list) {
      return null;
   }

   public final Integer resolveIndexForIterable(Iterable iterable) {
      Collection list = new ArrayList();

      for (Object item : iterable) {
         Integer intVal;
         label29: {
            String str = (String)item;
            MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN_SECONDARY, INSTANCE.transformLabel(str));
            if (match != null) {
               List groups = match.getGroupValues();
               if (groups != null) {
                  String text = (String)groups.get(1);
                  if (text != null) {
                     String text2 = text;
                     intVal = INSTANCE.resolveIndexForLabel(text2);
                     break label29;
                  }
               }
            }

            intVal = null;
         }

         if (intVal != null) {
            Integer intVal2 = intVal;
            list.add(intVal2);
         }
      }

      return (Integer)CollectionsKt.singleOrNull(CollectionsKt.distinct((List)list));
   }

   private int resolveCountForLabel(String str) {
      Pair[] pairs = new Pair[]{TuplesKt.to('I', 1), TuplesKt.to('V', 5), TuplesKt.to('X', 10)};
      Map map = MapsKt.mapOf(pairs);
      int idx = 0;
      int index = 0;
      CharSequence text = StringsKt.reversed(str.toUpperCase(Locale.ROOT)).toString();

      for (int i = 0; i < text.length(); i++) {
         char ch = text.charAt(i);
         Integer intVal = (Integer)map.get(ch);
         if (intVal == null) {
            return 0;
         }

         int index2 = intVal;
         if (index2 < index) {
            idx -= index2;
         } else {
            idx += index2;
         }

         index = index2;
      }

      return idx;
   }

   public final Integer parseText(String str) {
      MatchResult match = MATCH_PATTERN_FALLBACK.matchEntire(this.transformLabel(str));
      if (match != null) {
         List groups = match.getGroupValues();
         if (groups != null) {
            String text = (String)groups.get(1);
            if (text != null) {
               return this.resolveIndexForLabel(text);
            }
         }
      }

      return null;
   }

   public final Integer resolveIndexForIterablePrimary(Iterable iterable) {
      Collection list = new ArrayList();

      for (Object item : iterable) {
         Integer intVal;
         label33: {
            String str = (String)item;
            MatchResult match = MATCH_PATTERN_PRIMARY.matchEntire(INSTANCE.transformLabel(str));
            if (match != null) {
               List groups = match.getGroupValues();
               if (groups != null) {
                  String text = (String)groups.get(1);
                  if (text != null) {
                     String text2 = text.replace(",", "");
                     if (text2 != null) {
                        intVal = StringsKt.toIntOrNull(text2);
                        break label33;
                     }
                  }
               }
            }

            intVal = null;
         }

         if (intVal != null) {
            Integer intVal2 = intVal;
            list.add(intVal2);
         }
      }

      return (Integer)CollectionsKt.singleOrNull(CollectionsKt.distinct((List)list));
   }

private Integer resolveIndexForLabel(String str) {
      Integer parsedInt = StringsKt.toIntOrNull(str);
      Integer intVal = parsedInt != null ? parsedInt : this.resolveCountForLabel(str);
      int idx = intVal.intValue();
      return ((1 <= idx) && (idx < 11)) ? intVal : null;
   }

   public final Integer computeNativeIterable(Iterable iterable, boolean flag) {
      return null;
   }
}
