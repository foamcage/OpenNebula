package zip.nebula.client.feature.miningqol.core;

import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftCode;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.corpse.TabCorpse;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
public final class MineshaftStateTracker {
   public static final MineshaftStateTracker INSTANCE = new MineshaftStateTracker();
   public static final Regex MATCH_PATTERN = new Regex("^\\d+/\\d+/\\d+ \\S+ ([A-Z]{4})_([A-Z0-9])$");
   public static final Regex NOT_LOOTED_PATTERN = new Regex("^(\\w+): (NOT LOOTED|LOOTED)$");
   public static final Regex MATCH_PATTERN_PRIMARY = new Regex("^(\\w+): [\u2714\u2716] (Found|Not Found)$");
   public static final Regex COLD_PATTERN = new Regex("^Cold: -?(\\d+)\u2744?$");
   public static final Regex CORPSE_LOOT_PATTERN = new Regex("^(\\w+) CORPSE LOOT!$");
   public static final Regex MATCH_PATTERN_SECONDARY = new Regex("^BYE! You got a \\+([\\d,]+) Glacite Powder");
   public static final Regex CAUGHT_YOU_PATTERN = new Regex("^CAUGHT! You cocooned an? (.+)!$");
   public static final Regex MATCH_PATTERN_FALLBACK = new Regex("^CHARM! You charmed the (.+?) and received (\\d+) .+!$");
   public static final Regex MATCH_PATTERN_EXTRA = new Regex("^\\[Bazaar] Bought ([\\d,]+)x (.+) for ([\\d,.]+) coins!$");

   public final FrozenCorpseTier parseText(String str) {
      MatchResult match = KotlinStringUtils.regexFind(CORPSE_LOOT_PATTERN, StringsKt.trim(str).toString());
      if (match != null) {
         List groups = match.getGroupValues();
         if (groups != null) {
            String text = (String)groups.get(1);
            if (text != null) {
               String text2 = text;
               FrozenCorpseTier.CompanionHandler Companion = FrozenCorpseTier.Companion;
               return Companion.computeFrozenCorpseTier(text2);
            }
         }
      }

      return null;
   }

   public final boolean canHandleLabel(String str) {
      return Objects.equals(StringsKt.trim(str).toString(), "You've already looted this corpse!");
   }

   public final Integer resolveIndexForLabel(String str, String str2) {
      String text = StringsKt.trim(str).toString();
      return !text.startsWith(str2)
         ? null
         : StringsKt.toIntOrNull(
            StringsKt.trim((StringsKt.removePrefix(text, str2)).replace(",", "")).toString()
         );
   }

   public final boolean canHandleLabelPrimary(String str) {
      return StringsKt.trim(str).toString().startsWith("This ability is on cooldown for ");
   }

   public final String parseTextPrimary(String str) {
      MatchResult match = KotlinStringUtils.regexFind(CAUGHT_YOU_PATTERN, StringsKt.trim(str).toString());
      if (match != null) {
         List groups = match.getGroupValues();
         if (groups != null) {
            return (String)groups.get(1);
         }
      }

      return null;
   }

   public final boolean saveData(String str) {
      return Objects.equals(StringsKt.trim(str).toString(), "LUCKY! Your Resourceful perk saved your key from being consumed!");
   }

   public final boolean canHandleLabelSecondary(String str) {
      return StringsKt.trim(str).toString().startsWith("Glacial mobs can only be damaged with a pickaxe, drill or huntaxe!");
   }

   public final boolean canHandleLabelFallback(String str) {
      return Objects.equals(StringsKt.trim(str).toString(), "Looks like you've angered Littlefoot!");
   }

   public final Integer parseTextSecondary(String str) {
      MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN_SECONDARY, StringsKt.trim(str).toString());
      if (match != null) {
         List groups = match.getGroupValues();
         if (groups != null) {
            String text = (String)groups.get(1);
            if (text != null) {
               String text2 = text.replace(",", "");
               if (text2 != null) {
                  return StringsKt.toIntOrNull(text2);
               }
            }
         }
      }

      return null;
   }

   public final Pair parseTextFallback(String str) {
      MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN_PRIMARY, StringsKt.trim(str).toString());
      Pair pair;
      if (match != null) {
         MatchResult match2 = match;
         pair = TuplesKt.to(match2.getGroupValues().get(1), Objects.equals(match2.getGroupValues().get(2), "Found"));
      } else {
         pair = null;
      }

      return pair;
   }

   public final boolean canHandleLabelExtra(String str) {
      String text = StringsKt.trim(str).toString();
      return Objects.equals(text, "You froze to death.") || text.startsWith("\u2620 You ");
   }

   public final boolean canHandleLabelAux(String str) {
      return StringsKt.trim(str).toString().startsWith("[Bazaar] Executing instant buy");
   }

   public final boolean canHandleLabelNext(String str) {
      return Objects.equals(StringsKt.trim(str).toString(), "BRRR! It's getting colder in here...");
   }

   public final Triple parseTextExtra(String str) {
      MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN_EXTRA, StringsKt.trim(str).toString());
      if (match == null) {
         return null;
      } else {
         MatchResult match2 = match;
         Integer parsedInt = StringsKt.toIntOrNull(((String)match2.getGroupValues().get(1)).replace(",", ""));
         if (parsedInt != null) {
            int idx = parsedInt;
            Double parsedDouble = StringsKt.toDoubleOrNull(((String)match2.getGroupValues().get(3)).replace(",", ""));
            if (parsedDouble != null) {
               long val = (long)parsedDouble.doubleValue();
               return new Triple(idx, match2.getGroupValues().get(2), val);
            } else {
               return null;
            }
         } else {
            return null;
         }
      }
   }

   public final MineshaftCode parseTextAux(String str) {
      MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN, StringsKt.trim(str).toString());
      MineshaftCode mineshaftCode;
      if (match != null) {
         MatchResult match2 = match;
         mineshaftCode = new MineshaftCode((String)match2.getGroupValues().get(1), StringsKt.single((CharSequence)match2.getGroupValues().get(2)));
      } else {
         mineshaftCode = null;
      }

      return mineshaftCode;
   }

   public final boolean canHandleLabelAlt(String str) {
      return StringsKt.trim(str).toString().startsWith("WOW! You found a Glacite Mineshaft portal!");
   }

   public final Pair parseTextNext(String str) {
      Object match = KotlinStringUtils.regexFind(MATCH_PATTERN_FALLBACK, StringsKt.trim(str).toString());
      Pair pair;
      if (match != null) {
         MatchResult match2 = ((MatchResult) match);
         match = (match2.getGroupValues().get(1));
         Integer parsedInt = StringsKt.toIntOrNull((String)match2.getGroupValues().get(2));
         pair = TuplesKt.to(((MatchResult) match), parsedInt != null ? parsedInt : 0);
      } else {
         pair = null;
      }

      return pair;
   }

   public final boolean canHandleLabelActive(String str) {
      return StringsKt.trim(str).toString().endsWith(" to unlock this corpse!");
   }

   public final Integer parseTextAlt(String str) {
      MatchResult match = KotlinStringUtils.regexFind(COLD_PATTERN, StringsKt.trim(str).toString());
      if (match != null) {
         List groups = match.getGroupValues();
         if (groups != null) {
            String text = (String)groups.get(1);
            if (text != null) {
               return StringsKt.toIntOrNull(text);
            }
         }
      }

      return null;
   }

   public final boolean canHandleLabel(String str, String str2) {
      String text = StringsKt.trim(str).toString();
      String text2 = str2 + "'s Mineshaft Portal";
      return Objects.equals(text, text2) || text.endsWith(" " + text2);
   }

   public final CorpseShareState computeCorpseShareState(String str) {
      String text = StringsKt.trim(str).toString();
      return !Objects.equals(text, "Sending to Mineshaft...")
            && !text.startsWith("Sending to server ")
            && !text.startsWith("Queuing... (Attempt ")
         ? (
            !Objects.equals(text, "You were kicked while joining that server!")
                  && !Objects.equals(text, "Something went wrong! (Warp timeout)")
                  && !text.startsWith("A kick occurred in your connection")
               ? null
               : CorpseShareState.KICKED
         )
         : CorpseShareState.SENDING;
   }

   public final TabCorpse parseTextActive(String str) {
      MatchResult match = KotlinStringUtils.regexFind(NOT_LOOTED_PATTERN, StringsKt.trim(str).toString());
      if (match == null) {
         return null;
      } else {
         MatchResult match2 = match;
         FrozenCorpseTier frozenCorpseTier = FrozenCorpseTier.Companion.computeFrozenCorpseTier((String)match2.getGroupValues().get(1));
         if (frozenCorpseTier == null) {
            return null;
         } else {
            FrozenCorpseTier frozenCorpseTier2 = frozenCorpseTier;
            return new TabCorpse(frozenCorpseTier2, Objects.equals(match2.getGroupValues().get(2), "LOOTED"));
         }
      }
   }
}
