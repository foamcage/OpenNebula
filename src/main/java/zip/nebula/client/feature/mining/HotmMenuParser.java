package zip.nebula.client.feature.mining;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.feature.mining.hotm.HotmMenuNode;
import zip.nebula.client.feature.mining.hotm.HotmPerkId;
import zip.nebula.client.feature.mining.hotm.HotmPowderCost;
import zip.nebula.client.feature.mining.hotm.HotmPowderType;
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
      HotmPerkId perk = HotmPerkId.Companion.resolveHotmPerkIdForLabel(this.transformLabel(str));
      if (perk == null) {
         return null;
      }

      List<String> cleanedLines = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(list, 10));
      for (Object item : list) {
         cleanedLines.add(this.transformLabel((String)item));
      }

      boolean hasUpgradePrompt = false;
      for (String line : cleanedLines) {
         if (StringsKt.contains(line, "[ UPGRADE ]", true) || StringsKt.contains(line, "Click to upgrade", true)) {
            hasUpgradePrompt = true;
            break;
         }
      }

      boolean unlockAvailable = false;
      for (String line : cleanedLines) {
         if (StringsKt.equals(line, "Click to unlock!", true)) {
            unlockAvailable = true;
            break;
         }
      }

      boolean explicitlyLocked = false;
      for (String line : cleanedLines) {
         if (BLOCKED_PATTERN.containsMatchIn(line)
            || StringsKt.startsWith(line, "Requires ", true)
            || StringsKt.equals(line, "Perk Locked!", true)) {
            explicitlyLocked = true;
            break;
         }
      }

      boolean explicitlyUnlocked = false;
      for (String line : cleanedLines) {
         if (StringsKt.equals(line, "UNLOCKED", true)
            || StringsKt.equals(line, "ENABLED", true)
            || StringsKt.equals(line, "DISABLED", true)
            || StringsKt.equals(line, "SELECTED", true)
            || StringsKt.equals(line, "MAXED!", true)
            || StringsKt.contains(line, "Click to select!", true)) {
            explicitlyUnlocked = true;
            break;
         }
      }

      Integer parsedLevel = null;
      for (Object rawItem : list) {
         String cleaned = this.transformLabel((String)rawItem);
         if (MATCH_PATTERN.containsMatchIn(cleaned)) {
            MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN, cleaned);
            if (match != null) {
               parsedLevel = StringsKt.toIntOrNull((String)match.getGroupValues().get(1));
               break;
            }
         }
      }

      boolean unlocked = !unlockAvailable && !explicitlyLocked && (hasUpgradePrompt || explicitlyUnlocked || (parsedLevel != null && parsedLevel > 0));
      int level;
      if (!unlocked) {
         level = 0;
      } else {
         int rawLevel = parsedLevel != null ? parsedLevel : 1;
         Integer maxLevel = perk.getIndex();
         level = maxLevel != null ? RangesKt.coerceAtMost(rawLevel, maxLevel.intValue()) : rawLevel;
      }

      HotmPowderCost nextUpgrade = null;
      if (unlocked) {
         for (int i = 0; i < cleanedLines.size(); i++) {
            if (StringsKt.equals(cleanedLines.get(i), "Cost", true)) {
               String costLine = (String)CollectionsKt.getOrNull(cleanedLines, i + 1);
               if (costLine != null) {
                  MatchResult costMatch = MATCH_PATTERN_EXTRA.matchEntire(costLine);
                  if (costMatch != null) {
                     Long amount = StringsKt.toLongOrNull(((String)costMatch.getGroupValues().get(1)).replace(",", ""));
                     String powderLabel = (String)costMatch.getGroupValues().get(2);
                     if (amount != null) {
                        for (Object powderObj : HotmPowderType.getEntries()) {
                           HotmPowderType powderType = (HotmPowderType)powderObj;
                           if (StringsKt.equals(powderType.getLabel(), powderLabel, true)) {
                              nextUpgrade = new HotmPowderCost(powderType, amount);
                              break;
                           }
                        }
                     }
                  }
               }
               break;
            }
         }
      }

      return new HotmMenuNode(perk, unlocked, unlockAvailable, level, nextUpgrade);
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
      List<Pair> tierStates = new ArrayList<>();
      for (Object item : iterable) {
         Pair pair = (Pair)item;
         String hoverName = (String)pair.component1();
         List lore = (List)pair.component2();
         MatchResult match = TIER_IVX_PATTERN.matchEntire(this.transformLabel(hoverName));
         if (match != null) {
            Integer tier = this.resolveIndexForLabel((String)match.getGroupValues().get(1));
            if (tier != null) {
               boolean tierUnlocked = false;
               for (Object loreItem : lore) {
                  if (StringsKt.contains(this.transformLabel((String)loreItem), "UNLOCKED", true)) {
                     tierUnlocked = true;
                     break;
                  }
               }
               tierStates.add(TuplesKt.to(tier, tierUnlocked));
            }
         }
      }

      if (tierStates.isEmpty()) {
         return null;
      }

      List<Pair> sorted = CollectionsKt.sortedWith(
         tierStates,
         Comparator.comparingInt(p -> ((Number)((Pair)p).getFirst()).intValue())
      );

      Integer transitionTier = null;
      for (Object adjObj : CollectionsKt.zipWithNext(sorted)) {
         Pair adj = (Pair)adjObj;
         Pair lower = (Pair)adj.component1();
         Pair upper = (Pair)adj.component2();
         int lowerTier = ((Number)lower.getFirst()).intValue();
         boolean lowerUnlocked = (Boolean)lower.getSecond();
         int upperTier = ((Number)upper.getFirst()).intValue();
         boolean upperUnlocked = (Boolean)upper.getSecond();
         if (upperTier != lowerTier + 1) {
            return null;
         }
         if (!lowerUnlocked && upperUnlocked) {
            return null;
         }
         if (lowerUnlocked && !upperUnlocked) {
            if (transitionTier != null && transitionTier != lowerTier) {
               return null;
            }
            transitionTier = lowerTier;
         }
      }

      if (transitionTier != null) {
         return transitionTier;
      }

      boolean allUnlocked = true;
      for (Pair p : sorted) {
         if (!(Boolean)p.getSecond()) {
            allUnlocked = false;
            break;
         }
      }
      if (allUnlocked) {
         int highestTier = ((Number)((Pair)CollectionsKt.last(sorted)).getFirst()).intValue();
         if (highestTier == 10 || flag) {
            return highestTier;
         }
      }

      return null;
   }
}
