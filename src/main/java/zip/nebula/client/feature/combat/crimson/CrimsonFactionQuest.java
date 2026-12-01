package zip.nebula.client.feature.combat.crimson;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
public final class CrimsonFactionQuest {
   public final CrimsonQuestCategory category;
   public final String name;
   public final int amount;
   public final Integer reputation;
   public final FactionQuestStatus stage;
   public final Character tier;
   @JvmField
   public static final int STABILITY_FLAGS = 0;

   public CrimsonFactionQuest(CrimsonQuestCategory category2, String name2, int amount2, Integer reputation2, FactionQuestStatus stage2, Character tier2) {
      this.category = category2;
      this.name = name2;
      this.amount = amount2;
      this.reputation = reputation2;
      this.stage = stage2;
      this.tier = tier2;
   }

   public CrimsonFactionQuest(CrimsonQuestCategory crimsonQuestCategory, String str, int idx, Integer intVal, FactionQuestStatus factionQuestStatus, Character character, int index, DefaultConstructorMarker defaultMarker) {
      if ((index & 32) != 0) {
         character = null;
      }

      this(crimsonQuestCategory, str, idx, intVal, factionQuestStatus, character);
   }

   public final CrimsonQuestCategory getCategory() {
      return this.category;
   }

   public final String getName() {
      return this.name;
   }

   public final int getAmount() {
      return this.amount;
   }

   public final Integer getReputation() {
      return this.reputation;
   }

   public final FactionQuestStatus getStage() {
      return this.stage;
   }

   public final Character getTier() {
      return this.tier;
   }

   public final String getText() {
      return this.category.getLabel();
   }

   public final CrimsonFactionQuest copy(CrimsonQuestCategory crimsonQuestCategory, String str, int idx, Integer intVal, FactionQuestStatus factionQuestStatus, Character character) {
      return new CrimsonFactionQuest(crimsonQuestCategory, str, idx, intVal, factionQuestStatus, character);
   }

   public static CrimsonFactionQuest copyWithDefaults(
      CrimsonFactionQuest crimsonFactionQuest, CrimsonQuestCategory crimsonQuestCategory, String str, int idx, Integer intVal, FactionQuestStatus factionQuestStatus, Character character, int index, Object obj
   ) {
      if ((index & 1) != 0) {
         crimsonQuestCategory = crimsonFactionQuest.category;
      }

      if ((index & 2) != 0) {
         str = crimsonFactionQuest.name;
      }

      if ((index & 4) != 0) {
         idx = crimsonFactionQuest.amount;
      }

      if ((index & 8) != 0) {
         intVal = crimsonFactionQuest.reputation;
      }

      if ((index & 16) != 0) {
         factionQuestStatus = crimsonFactionQuest.stage;
      }

      if ((index & 32) != 0) {
         character = crimsonFactionQuest.tier;
      }

      return crimsonFactionQuest.copy(crimsonQuestCategory, str, idx, intVal, factionQuestStatus, character);
   }

   @Override
   public String toString() {
      Character tier2 = this.tier;
      FactionQuestStatus stage2 = this.stage;
      Integer reputation2 = this.reputation;
      int amount2 = this.amount;
      String name2 = this.name;
      CrimsonQuestCategory category2 = this.category;
      return "Quest(category=" + category2 + ", name=" + name2 + ", amount=" + amount2 + ", reputation=" + reputation2 + ", stage=" + stage2 + ", tier=" + tier2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.category.hashCode();
      idx = idx * 31 + this.name.hashCode();
      idx = idx * 31 + Integer.hashCode(this.amount);
      idx = idx * 31 + (this.reputation == null ? 0 : this.reputation.hashCode());
      idx = idx * 31 + this.stage.hashCode();
      return idx * 31 + (this.tier == null ? 0 : this.tier.hashCode());
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof CrimsonFactionQuest)) {
         return false;
      } else {
         CrimsonFactionQuest crimsonFactionQuest = (CrimsonFactionQuest)other;
         if (this.category != crimsonFactionQuest.category) {
            return false;
         } else if (!Objects.equals(this.name, crimsonFactionQuest.name)) {
            return false;
         } else if (this.amount != crimsonFactionQuest.amount) {
            return false;
         } else if (!Objects.equals(this.reputation, crimsonFactionQuest.reputation)) {
            return false;
         } else {
            return !(this.stage != crimsonFactionQuest.stage) && (Objects.equals(this.tier, crimsonFactionQuest.tier));
         }
      }
   }

   public CrimsonFactionQuest(CrimsonQuestCategory crimsonQuestCategory, String str, int idx, Integer intVal, FactionQuestStatus factionQuestStatus) {
      this(crimsonQuestCategory, str, idx, intVal, factionQuestStatus, (Character) null, 32, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
