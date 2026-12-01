package zip.nebula.client.feature.foraging;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

public final class ForagingTreeRegistry {
   public static final ForagingTreeRegistry INSTANCE = new ForagingTreeRegistry();
   public static final Set ALL_TREES = SetsKt.plus(
      SetsKt.plus(ForagingTreeRegistry.HubTrees.INSTANCE.getALL(), ForagingTreeRegistry.ParkTrees.INSTANCE.getALL()),
      ForagingTreeRegistry.GalateaTrees.INSTANCE.getALL()
   );

   public final Set getALL_TREES() {
      return ALL_TREES;
   }

   public static final class ParkTrees {
      public static final ForagingTreeRegistry.ParkTrees INSTANCE = new ForagingTreeRegistry.ParkTrees();
      public static final ForagingBlock BIRCH;
      public static final ForagingBlock SPRUCE;
      public static final ForagingBlock DARK_OAK;
      public static final ForagingBlock ACACIA;
      public static final ForagingBlock JUNGLE;
      public static final Set ALL;

      public final ForagingBlock getBIRCH() {
         return BIRCH;
      }

      public final ForagingBlock getSPRUCE() {
         return SPRUCE;
      }

      public final ForagingBlock getDARK_OAK() {
         return DARK_OAK;
      }

      public final ForagingBlock getACACIA() {
         return ACACIA;
      }

      public final ForagingBlock getJUNGLE() {
         return JUNGLE;
      }

      public final Set getALL() {
         return ALL;
      }

      static {
         List list = CollectionsKt.emptyList();
         Block[] blocks = new Block[]{Blocks.BIRCH_LOG, Blocks.BIRCH_WOOD};
         BIRCH = new ForagingBlock("Birch", list, SetsKt.setOf(blocks), CollectionsKt.listOf(new AABB(-264.0, 79.0, -21.0, -260.0, 87.0, -14.0)));
         list = CollectionsKt.emptyList();
         blocks = new Block[]{Blocks.SPRUCE_LOG, Blocks.SPRUCE_WOOD};
         SPRUCE = new ForagingBlock("Spruce", list, SetsKt.setOf(blocks), CollectionsKt.listOf(new AABB(-340.0, 85.0, 55.0, -320.0, 106.0, 85.0)));
         list = CollectionsKt.emptyList();
         blocks = new Block[]{Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_WOOD};
         DARK_OAK = new ForagingBlock("Dark Oak", list, SetsKt.setOf(blocks));
         list = CollectionsKt.emptyList();
         blocks = new Block[]{Blocks.ACACIA_LOG, Blocks.ACACIA_WOOD};
         Set set = SetsKt.setOf(blocks);
         AABB[] boundsArr = new AABB[]{
            new AABB(-445.0, 114.0, 42.0, -426.0, 109.0, 51.0),
            new AABB(-448.0, 110.0, 34.0, -456.0, 117.0, 23.0),
            new AABB(-432.0, 111.0, 61.0, -406.0, 104.0, 93.0)
         };
         ACACIA = new ForagingBlock("Acacia", list, set, CollectionsKt.listOf(boundsArr));
         list = CollectionsKt.emptyList();
         blocks = new Block[]{Blocks.JUNGLE_LOG, Blocks.JUNGLE_WOOD};
         JUNGLE = new ForagingBlock("Jungle", list, SetsKt.setOf(blocks), CollectionsKt.listOf(new AABB(-445.0, 114.0, 42.0, -426.0, 109.0, 51.0)));
         ForagingBlock[] foragingBlocks = new ForagingBlock[]{BIRCH, SPRUCE, DARK_OAK, ACACIA, JUNGLE};
         ALL = SetsKt.setOf(foragingBlocks);
      }
   }

   public static final class HubTrees {
      public static final ForagingTreeRegistry.HubTrees INSTANCE;
      public static final ForagingBlock OAK;
      public static final Set ALL;

      public final ForagingBlock getOAK() {
         return OAK;
      }

      public final Set getALL() {
         return ALL;
      }

      static {
         INSTANCE = new ForagingTreeRegistry.HubTrees();
         List list = CollectionsKt.emptyList();
         Block[] blocks = new Block[]{Blocks.OAK_LOG, Blocks.OAK_WOOD};
         Set set = SetsKt.setOf(blocks);
         AABB[] boundsArr = new AABB[]{
            new AABB(-95.0, 68.0, -14.0, -129.0, 90.0, -52.0),
            new AABB(-131.0, 72.0, -47.0, -149.0, 84.0, -13.0),
            new AABB(-225.0, 73.0, -12.0, -222.0, 81.0, -19.0)
         };
         List list2 = CollectionsKt.listOf(boundsArr);
         AABB[] boundsArr2 = new AABB[]{new AABB(-217.0, 66.0, -77.0, -95.0, 86.0, 19.0), new AABB(-94.0, 67.0, -43.0, -57.0, 80.0, 4.0)};
         OAK = new ForagingBlock("Oak", list, set, list2, CollectionsKt.listOf(boundsArr2));
         ALL = SetsKt.setOf(OAK);
      }
   }

   public static final class GalateaTrees {
      public static final ForagingTreeRegistry.GalateaTrees INSTANCE = new ForagingTreeRegistry.GalateaTrees();
      public static final List FIG_TOUGHNESS_TIERS;
      public static final List MANGROVE_TOUGHNESS_TIERS;
      public static final List HELIX_TOUGHNESS_TIERS;
      public static final ForagingBlock FIG;
      public static final ForagingBlock MANGROVE;
      public static final ForagingBlock HELIX_BIRCH;
      public static final ForagingBlock HELIX_MANGROVE;
      public static final ForagingBlock HELIX;
      public static final Set ALL;

      public final ForagingBlock getFIG() {
         return FIG;
      }

      public final ForagingBlock getMANGROVE() {
         return MANGROVE;
      }

      public final ForagingBlock getHELIX_BIRCH() {
         return HELIX_BIRCH;
      }

      public final ForagingBlock getHELIX_MANGROVE() {
         return HELIX_MANGROVE;
      }

      public final ForagingBlock getHELIX() {
         return HELIX;
      }

      public final Set getALL() {
         return ALL;
      }

      static {
         Integer[] intVals = new Integer[]{7, 9, 11, 16, 21, 26, 34, 42, 50, 62, 74, 86, 102, 118, 134, 154, 174, 194, 214, 234};
         FIG_TOUGHNESS_TIERS = CollectionsKt.listOf(intVals);
         intVals = new Integer[]{50, 55, 60, 75, 90, 105, 130, 155, 180, 230, 280, 330, 405, 480, 555, 655, 755, 855, 955, 1055};
         MANGROVE_TOUGHNESS_TIERS = CollectionsKt.listOf(intVals);
         intVals = new Integer[]{150, 160, 170, 200, 230, 260, 320, 380, 440, 540, 640, 740, 890, 1040, 1190, 1390, 1590, 1790, 1990, 2190};
         HELIX_TOUGHNESS_TIERS = CollectionsKt.listOf(intVals);
         List list = FIG_TOUGHNESS_TIERS;
         Block[] blocks = new Block[]{Blocks.STRIPPED_SPRUCE_LOG, Blocks.STRIPPED_SPRUCE_WOOD};
         FIG = new ForagingBlock("Fig", list, SetsKt.setOf(blocks), CollectionsKt.listOf(new AABB(-556.0, 127.0, -42.0, -534.0, 140.0, -22.0)));
         list = MANGROVE_TOUGHNESS_TIERS;
         Block[] blocks2 = new Block[]{Blocks.MANGROVE_LOG, Blocks.MANGROVE_WOOD};
         MANGROVE = new ForagingBlock("Mangrove", list, SetsKt.setOf(blocks2), CollectionsKt.listOf(new AABB(-630.0, 123.0, 25.0, -660.0, 88.0, -10.0)));
         HELIX_BIRCH = new ForagingBlock("Helix Birch", HELIX_TOUGHNESS_TIERS, SetsKt.setOf(Blocks.STRIPPED_BIRCH_WOOD));
         HELIX_MANGROVE = new ForagingBlock("Helix Mangrove", HELIX_TOUGHNESS_TIERS, SetsKt.setOf(Blocks.STRIPPED_MANGROVE_WOOD));
         HELIX = new ForagingBlock("Helix", HELIX_TOUGHNESS_TIERS, SetsKt.plus(HELIX_BIRCH.getBlocks(), HELIX_MANGROVE.getBlocks()));
         ForagingBlock[] foragingBlocks = new ForagingBlock[]{FIG, MANGROVE, HELIX};
         ALL = SetsKt.setOf(foragingBlocks);
      }
   }
}
