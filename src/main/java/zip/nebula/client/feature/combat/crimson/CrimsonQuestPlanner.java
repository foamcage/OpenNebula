package zip.nebula.client.feature.combat.crimson;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.dojo.DojoChallengeType;
import zip.nebula.client.feature.fishing.mechanics.TrophyFishType;
public interface CrimsonQuestPlanner {
   public static final class Claim implements CrimsonQuestPlanner {
      public static final CrimsonQuestPlanner.Claim INSTANCE = new CrimsonQuestPlanner.Claim();

      @Override
      public String toString() {
         return "Claim";
      }

      @Override
      public int hashCode() {
         return -1827014754;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof CrimsonQuestPlanner.Claim);
      }
   }

   public static final class WearLoadout implements CrimsonQuestPlanner {
      public final int loadout;
      public final BlockPos spot;
      public final String blocks;

      public WearLoadout(int loadout2, BlockPos spot2, String blocks2) {
         this.loadout = loadout2;
         this.spot = spot2;
         this.blocks = blocks2;
      }

      public final int getLoadout() {
         return this.loadout;
      }

      public final BlockPos getSpot() {
         return this.spot;
      }

      public final String getBlocks() {
         return this.blocks;
      }

      @Override
      public String toString() {
         String blocks2 = this.blocks;
         BlockPos spot2 = this.spot;
         int loadout2 = this.loadout;
         return "WearLoadout(loadout=" + loadout2 + ", spot=" + spot2 + ", blocks=" + blocks2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.loadout);
         idx = idx * 31 + this.spot.hashCode();
         return idx * 31 + this.blocks.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof CrimsonQuestPlanner.WearLoadout)) {
            return false;
         } else {
            CrimsonQuestPlanner.WearLoadout wearLoadout = (CrimsonQuestPlanner.WearLoadout)other;
            if (this.loadout != wearLoadout.loadout) {
               return false;
            } else {
               return (Objects.equals(this.spot, wearLoadout.spot)) && (Objects.equals(this.blocks, wearLoadout.blocks));
            }
         }
      }
   }

   public static final class Hunt implements CrimsonQuestPlanner {
      public static final CrimsonQuestPlanner.Hunt INSTANCE = new CrimsonQuestPlanner.Hunt();

      @Override
      public String toString() {
         return "Hunt";
      }

      @Override
      public int hashCode() {
         return -1859893263;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof CrimsonQuestPlanner.Hunt);
      }
   }

   public static final class ReadBoard implements CrimsonQuestPlanner {
      public static final CrimsonQuestPlanner.ReadBoard INSTANCE = new CrimsonQuestPlanner.ReadBoard();

      @Override
      public String toString() {
         return "ReadBoard";
      }

      @Override
      public int hashCode() {
         return -836697774;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof CrimsonQuestPlanner.ReadBoard);
      }
   }

   public static final class SwapLobby implements CrimsonQuestPlanner {
      public static final CrimsonQuestPlanner.SwapLobby INSTANCE = new CrimsonQuestPlanner.SwapLobby();

      @Override
      public String toString() {
         return "SwapLobby";
      }

      @Override
      public int hashCode() {
         return -985551771;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof CrimsonQuestPlanner.SwapLobby);
      }
   }

   public static final class Boss implements CrimsonQuestPlanner {
      public final CrimsonMinibossType boss;

      public Boss(CrimsonMinibossType boss2) {
         this.boss = boss2;
      }

      public final CrimsonMinibossType getBoss() {
         return this.boss;
      }

      @Override
      public String toString() {
         return "Boss(boss=" + this.boss + ")";
      }

      @Override
      public int hashCode() {
         return this.boss.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof CrimsonQuestPlanner.Boss)) {
            return false;
         } else {
            CrimsonQuestPlanner.Boss boss2 = (CrimsonQuestPlanner.Boss)other;
            return this.boss == boss2.boss;
         }
      }
   }

   public static final class RestoreKit implements CrimsonQuestPlanner {
      public static final CrimsonQuestPlanner.RestoreKit INSTANCE = new CrimsonQuestPlanner.RestoreKit();

      @Override
      public String toString() {
         return "RestoreKit";
      }

      @Override
      public int hashCode() {
         return -550658234;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof CrimsonQuestPlanner.RestoreKit);
      }
   }

   public static final class Fish implements CrimsonQuestPlanner {
      public final CrimsonFactionQuest quest;
      public final TrophyFishType fish;
      @JvmField
      public static final int COUNTER = CrimsonFactionQuest.STABILITY_FLAGS;

      public Fish(CrimsonFactionQuest quest2, TrophyFishType fish2) {
         this.quest = quest2;
         this.fish = fish2;
      }

      public final CrimsonFactionQuest getQuest() {
         return this.quest;
      }

      public final TrophyFishType getFish() {
         return this.fish;
      }

      @Override
      public String toString() {
         return "Fish(quest=" + this.quest + ", fish=" + this.fish + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.quest.hashCode();
         return idx * 31 + this.fish.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof CrimsonQuestPlanner.Fish)) {
            return false;
         } else {
            CrimsonQuestPlanner.Fish fish2 = (CrimsonQuestPlanner.Fish)other;
            return (Objects.equals(this.quest, fish2.quest)) && (this.fish == fish2.fish);
         }
      }
   }

   public static final class Visit implements CrimsonQuestPlanner {
      public final CrimsonFetchNpc npc;

      public Visit(CrimsonFetchNpc npc2) {
         this.npc = npc2;
      }

      public final CrimsonFetchNpc getNpc() {
         return this.npc;
      }

      @Override
      public String toString() {
         return "Visit(npc=" + this.npc + ")";
      }

      @Override
      public int hashCode() {
         return this.npc.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof CrimsonQuestPlanner.Visit)) {
            return false;
         } else {
            CrimsonQuestPlanner.Visit visit = (CrimsonQuestPlanner.Visit)other;
            return this.npc == visit.npc;
         }
      }
   }

   public static final class Fetch implements CrimsonQuestPlanner {
      public final CrimsonFactionQuest quest;
      @JvmField
      public static final int COUNTER = CrimsonFactionQuest.STABILITY_FLAGS;

      public Fetch(CrimsonFactionQuest quest2) {
         this.quest = quest2;
      }

      public final CrimsonFactionQuest getQuest() {
         return this.quest;
      }

      @Override
      public String toString() {
         return "Fetch(quest=" + this.quest + ")";
      }

      @Override
      public int hashCode() {
         return this.quest.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof CrimsonQuestPlanner.Fetch)) {
            return false;
         } else {
            CrimsonQuestPlanner.Fetch fetch = (CrimsonQuestPlanner.Fetch)other;
            return Objects.equals(this.quest, fetch.quest);
         }
      }
   }

   public static final class Wait implements CrimsonQuestPlanner {
      public static final CrimsonQuestPlanner.Wait INSTANCE = new CrimsonQuestPlanner.Wait();

      @Override
      public String toString() {
         return "Wait";
      }

      @Override
      public int hashCode() {
         return -1859465773;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof CrimsonQuestPlanner.Wait);
      }
   }

   public static final class Dojo implements CrimsonQuestPlanner {
      public final CrimsonFactionQuest quest;
      public final DojoChallengeType test;
      @JvmField
      public static final int COUNTER = CrimsonFactionQuest.STABILITY_FLAGS;

      public Dojo(CrimsonFactionQuest quest2, DojoChallengeType test2) {
         this.quest = quest2;
         this.test = test2;
      }

      public final CrimsonFactionQuest getQuest() {
         return this.quest;
      }

      public final DojoChallengeType getTest() {
         return this.test;
      }

      @Override
      public String toString() {
         return "Dojo(quest=" + this.quest + ", test=" + this.test + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.quest.hashCode();
         return idx * 31 + this.test.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof CrimsonQuestPlanner.Dojo)) {
            return false;
         } else {
            CrimsonQuestPlanner.Dojo dojo = (CrimsonQuestPlanner.Dojo)other;
            return (Objects.equals(this.quest, dojo.quest)) && (this.test == dojo.test);
         }
      }
   }

   public static final class Rescue implements CrimsonQuestPlanner {
      public final CrimsonFactionQuest quest;
      public final char tier;
      @JvmField
      public static final int COUNTER = CrimsonFactionQuest.STABILITY_FLAGS;

      public Rescue(CrimsonFactionQuest quest2, char tier2) {
         this.quest = quest2;
         this.tier = tier2;
      }

      public final CrimsonFactionQuest getQuest() {
         return this.quest;
      }

      public final char getTier() {
         return this.tier;
      }

      @Override
      public String toString() {
         return "Rescue(quest=" + this.quest + ", tier=" + this.tier + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.quest.hashCode();
         return idx * 31 + Character.hashCode(this.tier);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof CrimsonQuestPlanner.Rescue)) {
            return false;
         } else {
            CrimsonQuestPlanner.Rescue rescue = (CrimsonQuestPlanner.Rescue)other;
            return (Objects.equals(this.quest, rescue.quest)) && (this.tier == rescue.tier);
         }
      }
   }

   public static final class Done implements CrimsonQuestPlanner {
      public static final CrimsonQuestPlanner.Done INSTANCE = new CrimsonQuestPlanner.Done();

      @Override
      public String toString() {
         return "Done";
      }

      @Override
      public int hashCode() {
         return -1860018208;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof CrimsonQuestPlanner.Done);
      }
   }
}
