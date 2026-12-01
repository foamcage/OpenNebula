package zip.nebula.client.feature.mining.hotm;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;

public final class HotmTreePresets {
   public static final HotmTreePresets INSTANCE = new HotmTreePresets();
   public static final HotmPlan DWARVEN_COMMISSIONS;
   public static final HotmPlan MITHRIL_POWDER;
   public static final HotmPlan GEMSTONE_POWDER;
   public static final HotmPlan BALANCED;

   private List perkKeys(HotmPerkId... hotmPerkIds) {
      HotmPerkId[] hotmPerkIds2 = hotmPerkIds;
      Collection list = new ArrayList(hotmPerkIds.length);
      int idx = 0;

      for (int i = hotmPerkIds.length; idx < i; idx++) {
         HotmPerkId hotmPerkId = hotmPerkIds2[idx];
         list.add(hotmPerkId.getLabel());
      }

      return (List)list;
   }

   public final HotmPlan getGEMSTONE_POWDER() {
      return GEMSTONE_POWDER;
   }

   public final HotmPlan getMITHRIL_POWDER() {
      return MITHRIL_POWDER;
   }

   public final HotmPlan getBALANCED() {
      return BALANCED;
   }

   static {
      HotmTreePresets hotmTreePresets = INSTANCE;
      HotmPerkId[] hotmPerkIds = new HotmPerkId[]{
         HotmPerkId.MINING_SPEED,
         HotmPerkId.MINING_FORTUNE,
         HotmPerkId.TITANIUM_INSANIUM,
         HotmPerkId.EFFICIENT_MINER,
         HotmPerkId.PRECISION_MINING,
         HotmPerkId.MINING_SPEED_BOOST
      };
      List list = hotmTreePresets.perkKeys(hotmPerkIds);
      HotmTreePresets hotmTreePresets2 = INSTANCE;
      Pair[] pairs = new Pair[]{
         TuplesKt.to(HotmPerkId.MINING_SPEED, 10),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 10),
         TuplesKt.to(HotmPerkId.TITANIUM_INSANIUM, 5),
         TuplesKt.to(HotmPerkId.MINING_FORTUNE, 10),
         TuplesKt.to(HotmPerkId.MINING_SPEED, 15),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 20),
         TuplesKt.to(HotmPerkId.TITANIUM_INSANIUM, 10),
         TuplesKt.to(HotmPerkId.MINING_FORTUNE, 15),
         TuplesKt.to(HotmPerkId.MINING_SPEED, 20),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 30),
         TuplesKt.to(HotmPerkId.TITANIUM_INSANIUM, 15),
         TuplesKt.to(HotmPerkId.MINING_FORTUNE, 20),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 40),
         TuplesKt.to(HotmPerkId.TITANIUM_INSANIUM, 20),
         TuplesKt.to(HotmPerkId.MINING_FORTUNE, 25),
         TuplesKt.to(HotmPerkId.MINING_SPEED, 25),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 60),
         TuplesKt.to(HotmPerkId.TITANIUM_INSANIUM, 30),
         TuplesKt.to(HotmPerkId.MINING_FORTUNE, 30),
         TuplesKt.to(HotmPerkId.MINING_SPEED, 30),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 80),
         TuplesKt.to(HotmPerkId.TITANIUM_INSANIUM, 40),
         TuplesKt.to(HotmPerkId.MINING_FORTUNE, 40),
         TuplesKt.to(HotmPerkId.MINING_SPEED, 40),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 100),
         TuplesKt.to(HotmPerkId.TITANIUM_INSANIUM, 50),
         TuplesKt.to(HotmPerkId.MINING_FORTUNE, 50),
         TuplesKt.to(HotmPerkId.MINING_SPEED, 50)
      };
      DWARVEN_COMMISSIONS = new HotmPlan(list, hotmTreePresets2.perkLevelTargets(pairs));
      hotmTreePresets = INSTANCE;
      hotmPerkIds = new HotmPerkId[]{
         HotmPerkId.MINING_SPEED,
         HotmPerkId.MINING_FORTUNE,
         HotmPerkId.TITANIUM_INSANIUM,
         HotmPerkId.EFFICIENT_MINER,
         HotmPerkId.PRECISION_MINING,
         HotmPerkId.MINING_SPEED_BOOST,
         HotmPerkId.LUCK_OF_THE_CAVE
      };
      List list2 = hotmTreePresets.perkKeys(hotmPerkIds);
      hotmTreePresets2 = INSTANCE;
      Pair[] pairs2 = new Pair[]{
         TuplesKt.to(HotmPerkId.MINING_SPEED, 10),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 10),
         TuplesKt.to(HotmPerkId.TITANIUM_INSANIUM, 5),
         TuplesKt.to(HotmPerkId.MINING_SPEED, 15),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 20),
         TuplesKt.to(HotmPerkId.LUCK_OF_THE_CAVE, 10),
         TuplesKt.to(HotmPerkId.TITANIUM_INSANIUM, 10),
         TuplesKt.to(HotmPerkId.MINING_SPEED, 20),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 30),
         TuplesKt.to(HotmPerkId.TITANIUM_INSANIUM, 15),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 35),
         TuplesKt.to(HotmPerkId.TITANIUM_INSANIUM, 20),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 40),
         TuplesKt.to(HotmPerkId.LUCK_OF_THE_CAVE, 20),
         TuplesKt.to(HotmPerkId.TITANIUM_INSANIUM, 22),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 45),
         TuplesKt.to(HotmPerkId.TITANIUM_INSANIUM, 25),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 50),
         TuplesKt.to(HotmPerkId.LUCK_OF_THE_CAVE, 25),
         TuplesKt.to(HotmPerkId.TITANIUM_INSANIUM, 30),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 55),
         TuplesKt.to(HotmPerkId.TITANIUM_INSANIUM, 32),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 60),
         TuplesKt.to(HotmPerkId.LUCK_OF_THE_CAVE, 30),
         TuplesKt.to(HotmPerkId.TITANIUM_INSANIUM, 35),
         TuplesKt.to(HotmPerkId.MINING_SPEED, 25),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 75),
         TuplesKt.to(HotmPerkId.LUCK_OF_THE_CAVE, 35),
         TuplesKt.to(HotmPerkId.TITANIUM_INSANIUM, 40),
         TuplesKt.to(HotmPerkId.MINING_SPEED, 30),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 85),
         TuplesKt.to(HotmPerkId.LUCK_OF_THE_CAVE, 40),
         TuplesKt.to(HotmPerkId.TITANIUM_INSANIUM, 42),
         TuplesKt.to(HotmPerkId.MINING_SPEED, 35),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 90),
         TuplesKt.to(HotmPerkId.TITANIUM_INSANIUM, 45),
         TuplesKt.to(HotmPerkId.MINING_SPEED, 40),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 95),
         TuplesKt.to(HotmPerkId.MINING_SPEED, 45),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 100),
         TuplesKt.to(HotmPerkId.TITANIUM_INSANIUM, 50),
         TuplesKt.to(HotmPerkId.MINING_SPEED, 50),
         TuplesKt.to(HotmPerkId.LUCK_OF_THE_CAVE, 45),
         TuplesKt.to(HotmPerkId.MINING_FORTUNE, 50)
      };
      MITHRIL_POWDER = new HotmPlan(list2, hotmTreePresets2.perkLevelTargets(pairs2));
      hotmTreePresets = INSTANCE;
      hotmPerkIds = new HotmPerkId[]{
         HotmPerkId.MINING_SPEED,
         HotmPerkId.MINING_FORTUNE,
         HotmPerkId.EFFICIENT_MINER,
         HotmPerkId.MOLE,
         HotmPerkId.CORE_OF_THE_MOUNTAIN,
         HotmPerkId.KEEP_IT_COOL,
         HotmPerkId.LONESOME_MINER,
         HotmPerkId.GREAT_EXPLORER,
         HotmPerkId.POWDER_BUFF
      };
      List list3 = hotmTreePresets.perkKeys(hotmPerkIds);
      HotmTreePresets hotmTreePresets3 = INSTANCE;
      Pair[] pairs3 = new Pair[]{
         TuplesKt.to(HotmPerkId.GREAT_EXPLORER, 20),
         TuplesKt.to(HotmPerkId.MOLE, 5),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 2),
         TuplesKt.to(HotmPerkId.MOLE, 8),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 3),
         TuplesKt.to(HotmPerkId.MOLE, 12),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 4),
         TuplesKt.to(HotmPerkId.MOLE, 16),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 5),
         TuplesKt.to(HotmPerkId.MOLE, 20),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 6),
         TuplesKt.to(HotmPerkId.MOLE, 25),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 7),
         TuplesKt.to(HotmPerkId.MOLE, 30),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 8),
         TuplesKt.to(HotmPerkId.MOLE, 35),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 9),
         TuplesKt.to(HotmPerkId.MOLE, 40),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 10),
         TuplesKt.to(HotmPerkId.MOLE, 46),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 11),
         TuplesKt.to(HotmPerkId.MOLE, 52),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 12),
         TuplesKt.to(HotmPerkId.MOLE, 58),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 13),
         TuplesKt.to(HotmPerkId.MOLE, 65),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 14),
         TuplesKt.to(HotmPerkId.MOLE, 71),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 15),
         TuplesKt.to(HotmPerkId.MOLE, 78),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 16),
         TuplesKt.to(HotmPerkId.MOLE, 85),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 17),
         TuplesKt.to(HotmPerkId.MOLE, 92),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 18),
         TuplesKt.to(HotmPerkId.MOLE, 100),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 19),
         TuplesKt.to(HotmPerkId.MOLE, 107),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 20),
         TuplesKt.to(HotmPerkId.MOLE, 115),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 21),
         TuplesKt.to(HotmPerkId.MOLE, 123),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 22),
         TuplesKt.to(HotmPerkId.MOLE, 131),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 23),
         TuplesKt.to(HotmPerkId.MOLE, 139),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 24),
         TuplesKt.to(HotmPerkId.MOLE, 147),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 25),
         TuplesKt.to(HotmPerkId.MOLE, 155),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 26),
         TuplesKt.to(HotmPerkId.MOLE, 164),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 27),
         TuplesKt.to(HotmPerkId.MOLE, 173),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 28),
         TuplesKt.to(HotmPerkId.MOLE, 182),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 29),
         TuplesKt.to(HotmPerkId.MOLE, 191),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 30),
         TuplesKt.to(HotmPerkId.MOLE, 200),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 50)
      };
      GEMSTONE_POWDER = new HotmPlan(0, list3, null, hotmTreePresets3.perkLevelTargets(pairs3), null, null, 53, null);
      hotmTreePresets = INSTANCE;
      hotmPerkIds = new HotmPerkId[]{
         HotmPerkId.MINING_SPEED,
         HotmPerkId.MINING_FORTUNE,
         HotmPerkId.TITANIUM_INSANIUM,
         HotmPerkId.EFFICIENT_MINER,
         HotmPerkId.MOLE,
         HotmPerkId.KEEP_IT_COOL,
         HotmPerkId.POWDER_BUFF,
         HotmPerkId.SUBTERRANEAN_FISHER,
         HotmPerkId.BLOCKHEAD,
         HotmPerkId.SPEEDY_MINEMAN,
         HotmPerkId.STEADY_HAND,
         HotmPerkId.STRONG_ARM,
         HotmPerkId.LONESOME_MINER,
         HotmPerkId.GREAT_EXPLORER,
         HotmPerkId.FORTUNATE_MINEMAN
      };
      List list4 = hotmTreePresets.perkKeys(hotmPerkIds);
      hotmTreePresets2 = INSTANCE;
      Pair[] pairs4 = new Pair[]{
         TuplesKt.to(HotmPerkId.MINING_SPEED, 10),
         TuplesKt.to(HotmPerkId.MINING_FORTUNE, 10),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 10),
         TuplesKt.to(HotmPerkId.TITANIUM_INSANIUM, 5),
         TuplesKt.to(HotmPerkId.MINING_SPEED, 20),
         TuplesKt.to(HotmPerkId.MINING_FORTUNE, 20),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 25),
         TuplesKt.to(HotmPerkId.TITANIUM_INSANIUM, 10),
         TuplesKt.to(HotmPerkId.MINING_SPEED, 30),
         TuplesKt.to(HotmPerkId.MINING_FORTUNE, 30),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 50),
         TuplesKt.to(HotmPerkId.TITANIUM_INSANIUM, 20),
         TuplesKt.to(HotmPerkId.MINING_SPEED, 40),
         TuplesKt.to(HotmPerkId.MINING_FORTUNE, 40),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 75),
         TuplesKt.to(HotmPerkId.TITANIUM_INSANIUM, 35),
         TuplesKt.to(HotmPerkId.MINING_SPEED, 50),
         TuplesKt.to(HotmPerkId.MINING_FORTUNE, 50),
         TuplesKt.to(HotmPerkId.EFFICIENT_MINER, 100),
         TuplesKt.to(HotmPerkId.TITANIUM_INSANIUM, 50)
      };
      List list5 = hotmTreePresets2.perkLevelTargets(pairs4);
      hotmTreePresets3 = INSTANCE;
      Pair[] pairs5 = new Pair[]{
         TuplesKt.to(HotmPerkId.SPEEDY_MINEMAN, 10),
         TuplesKt.to(HotmPerkId.FORTUNATE_MINEMAN, 10),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 10),
         TuplesKt.to(HotmPerkId.SPEEDY_MINEMAN, 20),
         TuplesKt.to(HotmPerkId.FORTUNATE_MINEMAN, 20),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 20),
         TuplesKt.to(HotmPerkId.SPEEDY_MINEMAN, 30),
         TuplesKt.to(HotmPerkId.FORTUNATE_MINEMAN, 30),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 30),
         TuplesKt.to(HotmPerkId.SPEEDY_MINEMAN, 40),
         TuplesKt.to(HotmPerkId.FORTUNATE_MINEMAN, 40),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 40),
         TuplesKt.to(HotmPerkId.SPEEDY_MINEMAN, 50),
         TuplesKt.to(HotmPerkId.FORTUNATE_MINEMAN, 50),
         TuplesKt.to(HotmPerkId.POWDER_BUFF, 50)
      };
      List list6 = hotmTreePresets3.perkLevelTargets(pairs5);
      Pair[] pairs6 = new Pair[]{
         TuplesKt.to(HotmPerkId.STRONG_ARM, 25),
         TuplesKt.to(HotmPerkId.STRONG_ARM, 50),
         TuplesKt.to(HotmPerkId.STRONG_ARM, 75),
         TuplesKt.to(HotmPerkId.STRONG_ARM, 100)
      };
      BALANCED = new HotmPlan(list4, list5, list6, INSTANCE.perkLevelTargets(pairs6));
   }

   public final HotmPlan getDWARVEN_COMMISSIONS() {
      return DWARVEN_COMMISSIONS;
   }

   private List perkLevelTargets(Pair... pairs) {
      Pair[] pairs2 = pairs;
      Collection list = new ArrayList(pairs.length);
      int idx = 0;

      for (int i = pairs.length; idx < i; idx++) {
         Pair pair = pairs2[idx];
         list.add(new HotmMilestone(((HotmPerkId)pair.getFirst()).getLabel(), ((Number)pair.getSecond()).intValue()));
      }

      return (List)list;
   }
}
