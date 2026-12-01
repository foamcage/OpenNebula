package zip.nebula.client.feature.combat.crimson;

import java.util.Iterator;
import java.util.Objects;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import zip.nebula.client.feature.fishing.mechanics.TrophyFishType;
public enum CrimsonQuestCategory {
   DOJO("Dojo"),
   FETCH("Fetch"),
   FISHING("Fishing"),
   KUUDRA("Kuudra"),
   MINIBOSS("Miniboss"),
   RESCUE("Rescue");

   public static final CrimsonQuestCategory.CompanionHandler Companion = new CrimsonQuestCategory.CompanionHandler(null);
   public final String label;
   public static final Regex MATCH_PATTERN = new Regex("(?:Control|Discipline|Force|Mastery|Stamina|Swiftness|Tenacity) Rank \\w");
   public static final Regex KILL_KUUDRA_PATTERN = new Regex("Kill Kuudra \\w+ Tier");
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   private CrimsonQuestCategory(String label2) {
      this.label = label2;
   }

   public final String getLabel() {
      return this.label;
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }


   public static final Regex getMATCH_PATTERN() {
      return MATCH_PATTERN;
   }

   public static final Regex getKILL_KUUDRA_PATTERN() {
      return KILL_KUUDRA_PATTERN;
   }

   public static final class CompanionHandler {
      public CompanionHandler() {
      }

      public final CrimsonQuestCategory saveData(String str) {
         Iterable entries = CrimsonQuestCategory.getEntries();
         Iterator it = entries.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               CrimsonQuestCategory crimsonQuestCategory = (CrimsonQuestCategory)item;
               if (!StringsKt.equals(crimsonQuestCategory.getLabel(), str, true)) {
                  continue;
               }

               obj = item;
               break;
            }

         return (CrimsonQuestCategory)obj;
      }

      public final CrimsonQuestCategory computeCrimsonQuestCategory(String str) {
         return FactionQuestData.INSTANCE.getPRIMARY_QUEST_ITEM_IDS().containsKey(str)
            ? CrimsonQuestCategory.FETCH
            : (
               TrophyFishType.Companion.saveData(str) != null
                  ? CrimsonQuestCategory.FISHING
                  : (
                     FactionQuestData.INSTANCE.getCRIMSON_ISLE_BOSSES().contains(str)
                        ? CrimsonQuestCategory.MINIBOSS
                        : (
                           CrimsonQuestCategory.getMATCH_PATTERN().matches(str)
                              ? CrimsonQuestCategory.DOJO
                              : (
                                 CrimsonQuestCategory.getKILL_KUUDRA_PATTERN().matches(str)
                                    ? CrimsonQuestCategory.KUUDRA
                                    : (Objects.equals(str, "Rescue Mission") ? CrimsonQuestCategory.RESCUE : null)
                              )
                        )
                  )
            );
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
