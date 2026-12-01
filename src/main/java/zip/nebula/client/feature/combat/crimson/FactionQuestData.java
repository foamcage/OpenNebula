package zip.nebula.client.feature.combat.crimson;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import zip.nebula.client.feature.dojo.DojoChallengeType;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import net.minecraft.core.BlockPos;
public final class FactionQuestData {
   public static final FactionQuestData INSTANCE = new FactionQuestData();
   public static final BlockPos MASTER_TAO_POS = new BlockPos(-234, 108, -602);
   public static final BlockPos DOJO_ENTRANCE_POS = new BlockPos(-235, 107, -601);
   public static final BlockPos DOJO_EXIT_POS = new BlockPos(-274, 103, -601);
   public static final Set DOJO_CHALLENGES;
   public static final Set CRIMSON_ISLE_BOSSES;
   public static final Map SECONDARY_QUEST_ITEM_IDS;
   public static final Map PRIMARY_QUEST_ITEM_IDS;

   public final BlockPos getMASTER_TAO_POS() {
      return MASTER_TAO_POS;
   }

   public final BlockPos getDOJO_ENTRANCE_POS() {
      return DOJO_ENTRANCE_POS;
   }

   public final BlockPos getDOJO_EXIT_POS() {
      return DOJO_EXIT_POS;
   }

   public final DojoChallengeType parseDojoChallenge(String str) {
      Iterable iterable = DOJO_CHALLENGES;
      Iterator it = iterable.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            DojoChallengeType dojoChallengeType = (DojoChallengeType)item;
            if (!Objects.equals(dojoChallengeType.name(), KotlinStringUtils.substringBefore(str, " Rank"))) {
               continue;
            }

            obj = item;
            break;
         }

      return (DojoChallengeType)obj;
   }

   public final Set getCRIMSON_ISLE_BOSSES() {
      return CRIMSON_ISLE_BOSSES;
   }

   public final Map getPRIMARY_QUEST_ITEM_IDS() {
      return PRIMARY_QUEST_ITEM_IDS;
   }

   public final String resolveQuestItemId(String str) {
      String text = (String)PRIMARY_QUEST_ITEM_IDS.get(str);
      if (text == null) {
         text = (String)SECONDARY_QUEST_ITEM_IDS.get(str);
      }

      return text;
   }

   static {
      DojoChallengeType[] dojoChallengeTypes = new DojoChallengeType[]{
         DojoChallengeType.Control, DojoChallengeType.Discipline, DojoChallengeType.Force, DojoChallengeType.Mastery, DojoChallengeType.Stamina, DojoChallengeType.Swiftness, DojoChallengeType.Tenacity
      };
      DOJO_CHALLENGES = SetsKt.setOf(dojoChallengeTypes);
      String[] strs = new String[]{"Ashfang", "Barbarian Duke X", "Bladesoul", "Mage Outlaw", "Magma Boss"};
      CRIMSON_ISLE_BOSSES = SetsKt.setOf(strs);
      Pair[] pairs = new Pair[]{
         TuplesKt.to("Cup of Blood", "CUP_OF_BLOOD"),
         TuplesKt.to("Enchanted Bone Meal", "ENCHANTED_BONE_MEAL"),
         TuplesKt.to("Enchanted Dandelion", "ENCHANTED_DANDELION"),
         TuplesKt.to("Enchanted Poppy", "ENCHANTED_POPPY")
      };
      SECONDARY_QUEST_ITEM_IDS = MapsKt.mapOf(pairs);
      Pair[] pairs2 = new Pair[]{
         TuplesKt.to("Burning Eye", "BURNING_EYE"),
         TuplesKt.to("Corrupted Fragment", "CORRUPTED_FRAGMENT"),
         TuplesKt.to("Digested Mushrooms", "DIGESTED_MUSHROOMS"),
         TuplesKt.to("Gazing Pearl", "GAZING_PEARL"),
         TuplesKt.to("Gunpowder", "SULPHUR"),
         TuplesKt.to("Kada Lead", "KADA_LEAD"),
         TuplesKt.to("Magmag", "MAGMAG"),
         TuplesKt.to("Mutated Blaze Ashes", "MUTATED_BLAZE_ASHES"),
         TuplesKt.to("Mycelium", "MYCEL"),
         TuplesKt.to("Red Sand", "SAND:1"),
         TuplesKt.to("Spectre Dust", "SPECTRE_DUST"),
         TuplesKt.to("Sulphur", "SULPHUR_ORE"),
         TuplesKt.to("Tentacle Meat", "TENTACLE_MEAT"),
         TuplesKt.to("Wither Soul", "WITHER_SOUL")
      };
      PRIMARY_QUEST_ITEM_IDS = MapsKt.mapOf(pairs2);
   }
}
