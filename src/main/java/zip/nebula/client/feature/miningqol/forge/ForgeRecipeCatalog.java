package zip.nebula.client.feature.miningqol.forge;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.ranges.RangesKt;

public final class ForgeRecipeCatalog {
   public static final ForgeRecipeCatalog INSTANCE = new ForgeRecipeCatalog();
   public static final List ITEMS;
   public static final Map ENTRIES_BY_KEY;

   static {
      ForgeRecipe[] forgeRecipes = new ForgeRecipe[111];
      forgeRecipes[0] = new ForgeRecipe("REFINED_DIAMOND", "Refined Diamond", ForgeCategory.REFINING, 28800L, CollectionsKt.listOf(new ForgeIngredient("Enchanted Diamond Block", 2)));
      forgeRecipes[1] = new ForgeRecipe("REFINED_MITHRIL", "Refined Mithril", ForgeCategory.REFINING, 21600L, CollectionsKt.listOf(new ForgeIngredient("Enchanted Mithril", 160)));
      forgeRecipes[2] = new ForgeRecipe("REFINED_TITANIUM", "Refined Titanium", ForgeCategory.REFINING, 43200L, CollectionsKt.listOf(new ForgeIngredient("Enchanted Titanium", 16)));
      forgeRecipes[3] = new ForgeRecipe("REFINED_TUNGSTEN", "Refined Tungsten", ForgeCategory.REFINING, 3600L, CollectionsKt.listOf(new ForgeIngredient("Enchanted Tungsten", 160)));
      forgeRecipes[4] = new ForgeRecipe("REFINED_UMBER", "Refined Umber", ForgeCategory.REFINING, 3600L, CollectionsKt.listOf(new ForgeIngredient("Enchanted Umber", 160)));
      forgeRecipes[5] = new ForgeRecipe("BEJEWELED_HANDLE", "Bejeweled Handle", ForgeCategory.FORGING, 30L, CollectionsKt.listOf(new ForgeIngredient("Glacite Jewel", 3)));
      ForgeCategory FORGING = ForgeCategory.FORGING;
      ForgeIngredient[] forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Treasurite", 10),
         new ForgeIngredient("Enchanted Iron Block", 1),
         new ForgeIngredient("Enchanted Redstone Block", 3),
         new ForgeIngredient("Golden Plate", 1)
      };
      forgeRecipes[6] = new ForgeRecipe("DRILL_ENGINE", "Drill Motor", FORGING, 108000L, CollectionsKt.listOf(forgeIngredients));
      forgeRecipes[7] = new ForgeRecipe("FUEL_TANK", "Fuel Canister", ForgeCategory.FORGING, 36000L, CollectionsKt.listOf(new ForgeIngredient("Enchanted Coal Block", 2)));
      FORGING = ForgeCategory.FORGING;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Fine Jade Gemstone", 4),
         new ForgeIngredient("Fine Amber Gemstone", 4),
         new ForgeIngredient("Fine Amethyst Gemstone", 4),
         new ForgeIngredient("Fine Sapphire Gemstone", 4),
         new ForgeIngredient("Sludge Juice", 320)
      };
      forgeRecipes[8] = new ForgeRecipe("GEMSTONE_MIXTURE", "Gemstone Mixture", FORGING, 14400L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.FORGING;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Fine Onyx Gemstone", 4),
         new ForgeIngredient("Fine Citrine Gemstone", 4),
         new ForgeIngredient("Fine Peridot Gemstone", 4),
         new ForgeIngredient("Fine Aquamarine Gemstone", 4),
         new ForgeIngredient("Enchanted Glacite", 256)
      };
      forgeRecipes[9] = new ForgeRecipe("GLACITE_AMALGAMATION", "Glacite Amalgamation", FORGING, 14400L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.FORGING;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Refined Diamond", 1), new ForgeIngredient("Enchanted Gold Block", 2), new ForgeIngredient("Glacite Jewel", 5)
      };
      forgeRecipes[10] = new ForgeRecipe("GOLDEN_PLATE", "Golden Plate", FORGING, 21600L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.FORGING;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Refined Titanium", 1),
         new ForgeIngredient("Refined Mithril", 5),
         new ForgeIngredient("Golden Plate", 1),
         new ForgeIngredient("Enchanted Iron Block", 1)
      };
      forgeRecipes[11] = new ForgeRecipe("MITHRIL_PLATE", "Mithril Plate", FORGING, 64800L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.FORGING;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Refined Tungsten", 4), new ForgeIngredient("Glacite Amalgamation", 1)};
      forgeRecipes[12] = new ForgeRecipe("TUNGSTEN_PLATE", "Tungsten Plate", FORGING, 10800L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.FORGING;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Refined Umber", 4), new ForgeIngredient("Glacite Amalgamation", 1)};
      forgeRecipes[13] = new ForgeRecipe("UMBER_PLATE", "Umber Plate", FORGING, 10800L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.TOOLS;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Refined Mithril", 3), new ForgeIngredient("Fuel Canister", 1), new ForgeIngredient("Drill Motor", 1)
      };
      forgeRecipes[14] = new ForgeRecipe("MITHRIL_DRILL_1", "Mithril Drill SX-R226", FORGING, 14400L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.TOOLS;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Mithril Drill SX-R226", 1), new ForgeIngredient("Golden Plate", 1), new ForgeIngredient("Mithril Plate", 1)
      };
      forgeRecipes[15] = new ForgeRecipe("MITHRIL_DRILL_2", "Mithril Drill SX-R326", FORGING, 30L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.TOOLS;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Fine Ruby Gemstone", 6), new ForgeIngredient("Fuel Canister", 1), new ForgeIngredient("Drill Motor", 1)
      };
      forgeRecipes[16] = new ForgeRecipe("GEMSTONE_DRILL_1", "Ruby Drill TX-15", FORGING, 14400L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.TOOLS;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Ruby Drill TX-15", 1), new ForgeIngredient("Gemstone Mixture", 3)};
      forgeRecipes[17] = new ForgeRecipe("GEMSTONE_DRILL_2", "Gemstone Drill LT-522", FORGING, 30L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.TOOLS;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Gemstone Drill LT-522", 1),
         new ForgeIngredient("Flawless Topaz Gemstone", 1),
         new ForgeIngredient("Gemstone Mixture", 3),
         new ForgeIngredient("Magma Core", 8)
      };
      forgeRecipes[18] = new ForgeRecipe("GEMSTONE_DRILL_3", "Topaz Drill KGR-12", FORGING, 30L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.TOOLS;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Topaz Drill KGR-12", 1),
         new ForgeIngredient("Flawless Jasper Gemstone", 1),
         new ForgeIngredient("Treasurite", 100),
         new ForgeIngredient("Magma Core", 16)
      };
      forgeRecipes[19] = new ForgeRecipe("GEMSTONE_DRILL_4", "Jasper Drill X", FORGING, 30L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.TOOLS;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Flawless Topaz Gemstone", 2), new ForgeIngredient("Bejeweled Handle", 3)};
      forgeRecipes[20] = new ForgeRecipe("POLISHED_TOPAZ_ROD", "Topaz Rod", FORGING, 43200L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.TOOLS;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Refined Titanium", 8),
         new ForgeIngredient("Refined Mithril", 8),
         new ForgeIngredient("Drill Motor", 1),
         new ForgeIngredient("Fuel Canister", 1),
         new ForgeIngredient("Golden Plate", 6)
      };
      forgeRecipes[21] = new ForgeRecipe("TITANIUM_DRILL_1", "Titanium Drill DR-X355", FORGING, 14400L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.TOOLS;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Titanium Drill DR-X355", 1),
         new ForgeIngredient("Refined Diamond", 10),
         new ForgeIngredient("Refined Titanium", 12),
         new ForgeIngredient("Mithril Plate", 5)
      };
      forgeRecipes[22] = new ForgeRecipe("TITANIUM_DRILL_2", "Titanium Drill DR-X455", FORGING, 30L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.TOOLS;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Titanium Drill DR-X455", 1),
         new ForgeIngredient("Refined Diamond", 20),
         new ForgeIngredient("Refined Titanium", 16),
         new ForgeIngredient("Enchanted Iron Block", 2),
         new ForgeIngredient("Mithril Plate", 10),
         new ForgeIngredient("Plasma", 20)
      };
      forgeRecipes[23] = new ForgeRecipe("TITANIUM_DRILL_3", "Titanium Drill DR-X555", FORGING, 30L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.TOOLS;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Titanium Drill DR-X555", 1),
         new ForgeIngredient("Flawless Ruby Gemstone", 1),
         new ForgeIngredient("Corleonite", 30),
         new ForgeIngredient("Refined Diamond", 5),
         new ForgeIngredient("Refined Titanium", 32),
         new ForgeIngredient("Gemstone Mixture", 16),
         new ForgeIngredient("Mithril Plate", 10)
      };
      forgeRecipes[24] = new ForgeRecipe("TITANIUM_DRILL_4", "Titanium Drill DR-X655", FORGING, 30L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.TOOLS;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Titanium Drill DR-X655", 1), new ForgeIngredient("Divan's Alloy", 1)};
      forgeRecipes[25] = new ForgeRecipe("DIVAN_DRILL", "Divan's Drill", FORGING, 30L, CollectionsKt.listOf(forgeIngredients), 50000000L);
      FORGING = ForgeCategory.TOOLS;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Chisel", 1),
         new ForgeIngredient("Refined Tungsten", 2),
         new ForgeIngredient("Refined Umber", 2),
         new ForgeIngredient("Bejeweled Handle", 1)
      };
      forgeRecipes[26] = new ForgeRecipe("REINFORCED_CHISEL", "Reinforced Chisel", FORGING, 30L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.TOOLS;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Reinforced Chisel", 1),
         new ForgeIngredient("Glacite Amalgamation", 8),
         new ForgeIngredient("Mithril Plate", 1),
         new ForgeIngredient("Bejeweled Handle", 1)
      };
      forgeRecipes[27] = new ForgeRecipe("GLACITE_CHISEL", "Glacite-Plated Chisel", FORGING, 30L, CollectionsKt.listOf(forgeIngredients));
      forgeRecipes[28] = new ForgeRecipe("MITHRIL_NECKLACE", "Mithril Necklace", ForgeCategory.GEAR, 3600L, CollectionsKt.listOf(new ForgeIngredient("Enchanted Mithril", 3)));
      forgeRecipes[29] = new ForgeRecipe("MITHRIL_CLOAK", "Mithril Cloak", ForgeCategory.GEAR, 3600L, CollectionsKt.listOf(new ForgeIngredient("Enchanted Mithril", 3)));
      forgeRecipes[30] = new ForgeRecipe("MITHRIL_BELT", "Mithril Belt", ForgeCategory.GEAR, 3600L, CollectionsKt.listOf(new ForgeIngredient("Enchanted Mithril", 3)));
      forgeRecipes[31] = new ForgeRecipe("MITHRIL_GAUNTLET", "Mithril Gauntlet", ForgeCategory.GEAR, 3600L, CollectionsKt.listOf(new ForgeIngredient("Enchanted Mithril", 3)));
      FORGING = ForgeCategory.GEAR;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Refined Mineral", 16), new ForgeIngredient("Refined Titanium", 1), new ForgeIngredient("Mithril Necklace", 1)
      };
      forgeRecipes[32] = new ForgeRecipe("TITANIUM_NECKLACE", "Titanium Necklace", FORGING, 16200L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.GEAR;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Refined Mineral", 16), new ForgeIngredient("Refined Titanium", 1), new ForgeIngredient("Mithril Cloak", 1)
      };
      forgeRecipes[33] = new ForgeRecipe("TITANIUM_CLOAK", "Titanium Cloak", FORGING, 16200L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.GEAR;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Refined Mineral", 16), new ForgeIngredient("Refined Titanium", 1), new ForgeIngredient("Mithril Belt", 1)
      };
      forgeRecipes[34] = new ForgeRecipe("TITANIUM_BELT", "Titanium Belt", FORGING, 16200L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.GEAR;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Refined Mineral", 16), new ForgeIngredient("Refined Titanium", 1), new ForgeIngredient("Mithril Gauntlet", 1)
      };
      forgeRecipes[35] = new ForgeRecipe("TITANIUM_GAUNTLET", "Titanium Gauntlet", FORGING, 16200L, CollectionsKt.listOf(forgeIngredients));
      forgeRecipes[36] = new ForgeRecipe("TITANIUM_TALISMAN", "Titanium Talisman", ForgeCategory.GEAR, 50400L, CollectionsKt.listOf(new ForgeIngredient("Refined Titanium", 2)));
      FORGING = ForgeCategory.GEAR;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Refined Titanium", 6), new ForgeIngredient("Titanium Talisman", 1)};
      forgeRecipes[37] = new ForgeRecipe("TITANIUM_RING", "Titanium Ring", FORGING, 72000L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.GEAR;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Refined Titanium", 12), new ForgeIngredient("Titanium Ring", 1)};
      forgeRecipes[38] = new ForgeRecipe("TITANIUM_ARTIFACT", "Titanium Artifact", FORGING, 129600L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.GEAR;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Refined Titanium", 20), new ForgeIngredient("Titanium Artifact", 1)};
      forgeRecipes[39] = new ForgeRecipe("TITANIUM_RELIC", "Titanium Relic", FORGING, 259200L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.GEAR;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Glossy Gemstone", 32),
         new ForgeIngredient("Refined Mineral", 32),
         new ForgeIngredient("Divan Fragment", 5),
         new ForgeIngredient("Enchanted Gold Block", 16)
      };
      forgeRecipes[40] = new ForgeRecipe("DIVAN_POWDER_COATING", "Divan's Powder Coating", FORGING, 129600L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.GEAR;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Flawless Ruby Gemstone", 1), new ForgeIngredient("Divan Fragment", 5), new ForgeIngredient("Gemstone Mixture", 10)
      };
      forgeRecipes[41] = new ForgeRecipe("DIVAN_HELMET", "Helmet of Divan", FORGING, 86400L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.GEAR;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Flawless Ruby Gemstone", 1), new ForgeIngredient("Divan Fragment", 8), new ForgeIngredient("Gemstone Mixture", 10)
      };
      forgeRecipes[42] = new ForgeRecipe("DIVAN_CHESTPLATE", "Chestplate of Divan", FORGING, 86400L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.GEAR;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Flawless Ruby Gemstone", 1), new ForgeIngredient("Divan Fragment", 7), new ForgeIngredient("Gemstone Mixture", 10)
      };
      forgeRecipes[43] = new ForgeRecipe("DIVAN_LEGGINGS", "Leggings of Divan", FORGING, 86400L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.GEAR;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Flawless Ruby Gemstone", 1), new ForgeIngredient("Divan Fragment", 4), new ForgeIngredient("Gemstone Mixture", 10)
      };
      forgeRecipes[44] = new ForgeRecipe("DIVAN_BOOTS", "Boots of Divan", FORGING, 86400L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.GEAR;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Glossy Gemstone", 32), new ForgeIngredient("Flawless Amber Gemstone", 2)};
      forgeRecipes[45] = new ForgeRecipe("AMBER_NECKLACE", "Amber Necklace", FORGING, 86400L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.GEAR;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Glossy Gemstone", 32), new ForgeIngredient("Flawless Sapphire Gemstone", 2)};
      forgeRecipes[46] = new ForgeRecipe("SAPPHIRE_CLOAK", "Sapphire Cloak", FORGING, 86400L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.GEAR;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Glossy Gemstone", 32), new ForgeIngredient("Flawless Jade Gemstone", 2)};
      forgeRecipes[47] = new ForgeRecipe("JADE_BELT", "Jade Belt", FORGING, 86400L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.GEAR;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Glossy Gemstone", 32), new ForgeIngredient("Flawless Amethyst Gemstone", 2)};
      forgeRecipes[48] = new ForgeRecipe("AMETHYST_GAUNTLET", "Amethyst Gauntlet", FORGING, 86400L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.GEAR;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Worm Membrane", 100), new ForgeIngredient("Gemstone Mixture", 1)};
      forgeRecipes[49] = new ForgeRecipe("GEMSTONE_CHAMBER", "Gemstone Chamber", FORGING, 14400L, CollectionsKt.listOf(forgeIngredients), 25000L);
      FORGING = ForgeCategory.GEAR;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Flawless Jade Gemstone", 1),
         new ForgeIngredient("Flawless Amber Gemstone", 1),
         new ForgeIngredient("Tungsten Plate", 1),
         new ForgeIngredient("Umber Plate", 1)
      };
      forgeRecipes[50] = new ForgeRecipe("DWARVEN_HANDWARMERS", "Dwarven Handwarmers", FORGING, 14400L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.GEAR;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Refined Umber", 4), new ForgeIngredient("Refined Tungsten", 4), new ForgeIngredient("Glacite Amalgamation", 4)
      };
      forgeRecipes[51] = new ForgeRecipe("DWARVEN_METAL", "Dwarven Metal Talisman", FORGING, 86400L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.GEAR;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Glossy Gemstone", 32), new ForgeIngredient("Glacite Amalgamation", 4), new ForgeIngredient("Powder of the Few", 1)
      };
      forgeRecipes[52] = new ForgeRecipe("POWDER_OF_THE_MANY", "Powder of the Many", FORGING, 21600L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.GEAR;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Refined Mineral", 32), new ForgeIngredient("Gemstone Mixture", 4), new ForgeIngredient("Powder of One", 1)
      };
      forgeRecipes[53] = new ForgeRecipe("POWDER_OF_THE_FEW", "Powder of the Few", FORGING, 3600L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.GEAR;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Refined Titanium", 1), new ForgeIngredient("Refined Mithril", 1)};
      forgeRecipes[54] = new ForgeRecipe("POWDER_OF_ONE", "Powder of One", FORGING, 3600L, CollectionsKt.listOf(forgeIngredients));
      forgeRecipes[55] = new ForgeRecipe("DIAMONITE", "Diamonite", ForgeCategory.REFORGE_STONES, 21600L, CollectionsKt.listOf(new ForgeIngredient("Refined Diamond", 3)));
      forgeRecipes[56] = new ForgeRecipe("POCKET_ICEBERG", "Pocket Iceberg", ForgeCategory.REFORGE_STONES, 21600L, CollectionsKt.listOf(new ForgeIngredient("Glacite Jewel", 5)));
      forgeRecipes[57] = new ForgeRecipe("PETRIFIED_STARFALL", "Petrified Starfall", ForgeCategory.REFORGE_STONES, 21600L, CollectionsKt.listOf(new ForgeIngredient("Starfall", 512)));
      forgeRecipes[58] = new ForgeRecipe("PURE_MITHRIL", "Pure Mithril", ForgeCategory.REFORGE_STONES, 21600L, CollectionsKt.listOf(new ForgeIngredient("Refined Mithril", 2)));
      FORGING = ForgeCategory.REFORGE_STONES;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Enchanted Cobblestone", 128), new ForgeIngredient("Treasurite", 64)};
      forgeRecipes[59] = new ForgeRecipe("ROCK_GEMSTONE", "Dwarven Geode", FORGING, 21600L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.REFORGE_STONES;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Refined Titanium", 1), new ForgeIngredient("Enchanted Lapis Lazuli", 16)};
      forgeRecipes[60] = new ForgeRecipe("TITANIUM_TESSERACT", "Titanium Tesseract", FORGING, 21600L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.REFORGE_STONES;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Glossy Gemstone", 32), new ForgeIngredient("Refined Mithril", 1), new ForgeIngredient("Refined Diamond", 2)
      };
      forgeRecipes[61] = new ForgeRecipe("GLEAMING_CRYSTAL", "Gleaming Crystal", FORGING, 21600L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.REFORGE_STONES;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Enchanted Hard Stone", 128), new ForgeIngredient("Flawless Topaz Gemstone", 1)};
      forgeRecipes[62] = new ForgeRecipe("HOT_STUFF", "Scorched Topaz", FORGING, 21600L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.REFORGE_STONES;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Fine Amber Gemstone", 12), new ForgeIngredient("Golden Plate", 1)};
      forgeRecipes[63] = new ForgeRecipe("AMBER_MATERIAL", "Amber Material", FORGING, 21600L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.REFORGE_STONES;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Glacite Amalgamation", 4), new ForgeIngredient("Flawless Onyx Gemstone", 1)};
      forgeRecipes[64] = new ForgeRecipe("FRIGID_HUSK", "Frigid Husk", FORGING, 21600L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.DRILL_PARTS;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Treasurite", 16), new ForgeIngredient("Starfall", 64)};
      forgeRecipes[65] = new ForgeRecipe("STARFALL_SEASONING", "Starfall Seasoning", FORGING, 64800L, CollectionsKt.listOf(forgeIngredients));
      forgeRecipes[66] = new ForgeRecipe("GOBLIN_OMELETTE", "Goblin Omelette", ForgeCategory.DRILL_PARTS, 64800L, CollectionsKt.listOf(new ForgeIngredient("Goblin Egg", 96)));
      FORGING = ForgeCategory.DRILL_PARTS;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Blue Goblin Egg", 96), new ForgeIngredient("Flawless Sapphire Gemstone", 1), new ForgeIngredient("Goblin Omelette", 1)
      };
      forgeRecipes[67] = new ForgeRecipe("GOBLIN_OMELETTE_BLUE_CHEESE", "Blue Cheese Goblin Omelette", FORGING, 64800L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.DRILL_PARTS;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Green Goblin Egg", 96), new ForgeIngredient("Flawless Jade Gemstone", 1), new ForgeIngredient("Goblin Omelette", 1)
      };
      forgeRecipes[68] = new ForgeRecipe("GOBLIN_OMELETTE_PESTO", "Pesto Goblin Omelette", FORGING, 64800L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.DRILL_PARTS;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Red Goblin Egg", 96), new ForgeIngredient("Flawless Ruby Gemstone", 1), new ForgeIngredient("Goblin Omelette", 1)
      };
      forgeRecipes[69] = new ForgeRecipe("GOBLIN_OMELETTE_SPICY", "Spicy Goblin Omelette", FORGING, 64800L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.DRILL_PARTS;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Yellow Goblin Egg", 96), new ForgeIngredient("Flawless Topaz Gemstone", 1), new ForgeIngredient("Goblin Omelette", 1)
      };
      forgeRecipes[70] = new ForgeRecipe("GOBLIN_OMELETTE_SUNNY_SIDE", "Sunny Side Goblin Omelette", FORGING, 64800L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.DRILL_PARTS;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Perfect Opal Gemstone", 1), new ForgeIngredient("Fuel Canister", 5), new ForgeIngredient("Tungsten Plate", 5)
      };
      forgeRecipes[71] = new ForgeRecipe("TUNGSTEN_KEYCHAIN", "Tungsten Regulator", FORGING, 64800L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.DRILL_PARTS;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Drill Motor", 2), new ForgeIngredient("Mithril Plate", 1)};
      forgeRecipes[72] = new ForgeRecipe("MITHRIL_DRILL_ENGINE", "Mithril-Plated Drill Engine", FORGING, 86400L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.DRILL_PARTS;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Mithril-Plated Drill Engine", 1), new ForgeIngredient("Refined Titanium", 8), new ForgeIngredient("Drill Motor", 2)
      };
      forgeRecipes[73] = new ForgeRecipe("TITANIUM_DRILL_ENGINE", "Titanium-Plated Drill Engine", FORGING, 30L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.DRILL_PARTS;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Titanium-Plated Drill Engine", 1),
         new ForgeIngredient("Perfect Ruby Gemstone", 1),
         new ForgeIngredient("Precursor Apparatus", 4),
         new ForgeIngredient("Drill Motor", 5)
      };
      forgeRecipes[74] = new ForgeRecipe("RUBY_POLISHED_DRILL_ENGINE", "Ruby-Polished Drill Engine", FORGING, 30L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.DRILL_PARTS;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Ruby-Polished Drill Engine", 1),
         new ForgeIngredient("Perfect Sapphire Gemstone", 3),
         new ForgeIngredient("Precursor Apparatus", 8),
         new ForgeIngredient("Drill Motor", 5),
         new ForgeIngredient("Plasma", 16)
      };
      forgeRecipes[75] = new ForgeRecipe("SAPPHIRE_POLISHED_DRILL_ENGINE", "Sapphire-Polished Drill Engine", FORGING, 30L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.DRILL_PARTS;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Sapphire-Polished Drill Engine", 1),
         new ForgeIngredient("Perfect Amber Gemstone", 5),
         new ForgeIngredient("Precursor Apparatus", 16),
         new ForgeIngredient("Drill Motor", 5),
         new ForgeIngredient("Plasma", 32)
      };
      forgeRecipes[76] = new ForgeRecipe("AMBER_POLISHED_DRILL_ENGINE", "Amber-Polished Drill Engine", FORGING, 30L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.DRILL_PARTS;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Refined Diamond", 5), new ForgeIngredient("Refined Mithril", 10), new ForgeIngredient("Fuel Canister", 5)
      };
      forgeRecipes[77] = new ForgeRecipe("MITHRIL_FUEL_TANK", "Mithril-Infused Fuel Tank", FORGING, 86400L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.DRILL_PARTS;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Mithril-Infused Fuel Tank", 1),
         new ForgeIngredient("Refined Titanium", 10),
         new ForgeIngredient("Refined Diamond", 5),
         new ForgeIngredient("Fuel Canister", 5)
      };
      forgeRecipes[78] = new ForgeRecipe("TITANIUM_FUEL_TANK", "Titanium-Infused Fuel Tank", FORGING, 30L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.DRILL_PARTS;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Titanium-Infused Fuel Tank", 1), new ForgeIngredient("Precursor Apparatus", 4), new ForgeIngredient("Gemstone Mixture", 10)
      };
      forgeRecipes[79] = new ForgeRecipe("GEMSTONE_FUEL_TANK", "Gemstone Fuel Tank", FORGING, 30L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.DRILL_PARTS;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Gemstone Fuel Tank", 1),
         new ForgeIngredient("Precursor Apparatus", 16),
         new ForgeIngredient("Gemstone Mixture", 25),
         new ForgeIngredient("Plasma", 32)
      };
      forgeRecipes[80] = new ForgeRecipe("PERFECTLY_CUT_FUEL_TANK", "Perfectly-Cut Fuel Tank", FORGING, 30L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.PERFECT_GEMSTONES;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Flawless Amber Gemstone", 5), new ForgeIngredient("Amber Crystal", 1)};
      forgeRecipes[81] = new ForgeRecipe("PERFECT_AMBER_GEM", "Perfect Amber Gemstone", FORGING, 72000L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.PERFECT_GEMSTONES;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Flawless Amethyst Gemstone", 5), new ForgeIngredient("Amethyst Crystal", 1)};
      forgeRecipes[82] = new ForgeRecipe("PERFECT_AMETHYST_GEM", "Perfect Amethyst Gemstone", FORGING, 72000L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.PERFECT_GEMSTONES;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Flawless Jade Gemstone", 5), new ForgeIngredient("Jade Crystal", 1)};
      forgeRecipes[83] = new ForgeRecipe("PERFECT_JADE_GEM", "Perfect Jade Gemstone", FORGING, 72000L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.PERFECT_GEMSTONES;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Flawless Jasper Gemstone", 5), new ForgeIngredient("Jasper Crystal", 1)};
      forgeRecipes[84] = new ForgeRecipe("PERFECT_JASPER_GEM", "Perfect Jasper Gemstone", FORGING, 72000L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.PERFECT_GEMSTONES;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Flawless Opal Gemstone", 5), new ForgeIngredient("Opal Crystal", 1)};
      forgeRecipes[85] = new ForgeRecipe("PERFECT_OPAL_GEM", "Perfect Opal Gemstone", FORGING, 72000L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.PERFECT_GEMSTONES;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Flawless Ruby Gemstone", 5), new ForgeIngredient("Ruby Crystal", 1)};
      forgeRecipes[86] = new ForgeRecipe("PERFECT_RUBY_GEM", "Perfect Ruby Gemstone", FORGING, 72000L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.PERFECT_GEMSTONES;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Flawless Sapphire Gemstone", 5), new ForgeIngredient("Sapphire Crystal", 1)};
      forgeRecipes[87] = new ForgeRecipe("PERFECT_SAPPHIRE_GEM", "Perfect Sapphire Gemstone", FORGING, 72000L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.PERFECT_GEMSTONES;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Flawless Topaz Gemstone", 5), new ForgeIngredient("Topaz Crystal", 1)};
      forgeRecipes[88] = new ForgeRecipe("PERFECT_TOPAZ_GEM", "Perfect Topaz Gemstone", FORGING, 72000L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.PERFECT_GEMSTONES;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Flawless Aquamarine Gemstone", 5), new ForgeIngredient("Aquamarine Crystal", 1)};
      forgeRecipes[89] = new ForgeRecipe("PERFECT_AQUAMARINE_GEM", "Perfect Aquamarine Gemstone", FORGING, 72000L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.PERFECT_GEMSTONES;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Flawless Citrine Gemstone", 5), new ForgeIngredient("Citrine Crystal", 1)};
      forgeRecipes[90] = new ForgeRecipe("PERFECT_CITRINE_GEM", "Perfect Citrine Gemstone", FORGING, 72000L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.PERFECT_GEMSTONES;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Flawless Onyx Gemstone", 5), new ForgeIngredient("Onyx Crystal", 1)};
      forgeRecipes[91] = new ForgeRecipe("PERFECT_ONYX_GEM", "Perfect Onyx Gemstone", FORGING, 72000L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.PERFECT_GEMSTONES;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Flawless Peridot Gemstone", 5), new ForgeIngredient("Peridot Crystal", 1)};
      forgeRecipes[92] = new ForgeRecipe("PERFECT_PERIDOT_GEM", "Perfect Peridot Gemstone", FORGING, 72000L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.PETS;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Refined Mithril", 4), new ForgeIngredient("Bejeweled Handle", 1)};
      forgeRecipes[93] = new ForgeRecipe("BEJEWELED_COLLAR", "Bejeweled Collar", FORGING, 7200L, CollectionsKt.listOf(forgeIngredients));
      forgeRecipes[94] = new ForgeRecipe(
         "PRECURSOR_DRONE;4",
         "Precursor Drone",
         ForgeCategory.PETS,
         259200L,
         CollectionsKt.listOf(new ForgeIngredient("Precursor Apparatus", 1)),
         300000L,
         "ewogICJ0aW1lc3RhbXAiIDogMTc2NDY1OTI2MzU2NSwKICAicHJvZmlsZUlkIiA6ICI1MTAwZGZmZDI0NDI0M2I0OGQxMmVkZTVkMjgxMzk2ZSIsCiAgInByb2ZpbGVOYW1lIiA6ICJFbGVjdHJvbmljU2V4IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzUxYWFlMjg4YWI5ZDUzNTRmZGE0ZTM5NWEzNjQyMWJkMjYxYTliNjIxM2RiYjc4NmQ3YWIzOTQ2NWU0NzljZTkiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ=="
      );
      forgeRecipes[95] = new ForgeRecipe(
         "MOLE;4",
         "Mole",
         ForgeCategory.PETS,
         259200L,
         CollectionsKt.listOf(new ForgeIngredient("Claw Fossil", 1)),
         300000L,
         "ewogICJ0aW1lc3RhbXAiIDogMTcwNzg1NDE4MzUyNiwKICAicHJvZmlsZUlkIiA6ICIxMTM1Njg1ZTk3ZGE0ZjYyYTliNDQ3MzA0NGFiZjQ0MSIsCiAgInByb2ZpbGVOYW1lIiA6ICJNYXJpb1dsZXMiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzI3YmFhYWZjMDk5NzhkNGJkYTczZTE2YWZkZGU4NWVjMTNiMGY5NWFkOTg5NTI0YzVmY2FhNzE3Y2YwNmI0YSIKICAgIH0KICB9Cn0="
      );
      forgeRecipes[96] = new ForgeRecipe(
         "AMMONITE;4",
         "Ammonite",
         ForgeCategory.PETS,
         259200L,
         CollectionsKt.listOf(new ForgeIngredient("Helix Fossil", 1)),
         300000L,
         "ewogICJ0aW1lc3RhbXAiIDogMTYyMDExNTI5NDE1NiwKICAicHJvZmlsZUlkIiA6ICI0NWY3YTJlNjE3ODE0YjJjODAwODM5MmRmN2IzNWY0ZiIsCiAgInByb2ZpbGVOYW1lIiA6ICJfSnVzdERvSXQiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTA3NGE3YmQ5NzZmZTZhYmExNjI0MTYxNzkzYmU1NDdkNTRjODM1Y2Y0MjIyNDNhODUxYmEwOWQxZTY1MDU1MyIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9"
      );
      FORGING = ForgeCategory.OTHER;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Beacon I", 1), new ForgeIngredient("Refined Mithril", 5)};
      forgeRecipes[97] = new ForgeRecipe("BEACON_2", "Beacon II", FORGING, 72000L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.OTHER;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Beacon II", 1), new ForgeIngredient("Refined Mithril", 10)};
      forgeRecipes[98] = new ForgeRecipe("BEACON_3", "Beacon III", FORGING, 108000L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.OTHER;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Beacon III", 1), new ForgeIngredient("Refined Mithril", 20), new ForgeIngredient("Plasma", 1)};
      forgeRecipes[99] = new ForgeRecipe("BEACON_4", "Beacon IV", FORGING, 144000L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.OTHER;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Beacon IV", 1), new ForgeIngredient("Refined Mithril", 40), new ForgeIngredient("Plasma", 5)};
      forgeRecipes[100] = new ForgeRecipe("BEACON_5", "Beacon V", FORGING, 180000L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.OTHER;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Titanium", 80), new ForgeIngredient("Enchanted Ender Pearl", 16), new ForgeIngredient("Mithril", 48)
      };
      forgeRecipes[101] = new ForgeRecipe("FORGE_TRAVEL_SCROLL", "Travel Scroll to the Dwarven Forge", FORGING, 18000L, CollectionsKt.listOf(forgeIngredients), 25000L);
      FORGING = ForgeCategory.OTHER;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Flawless Onyx Gemstone", 1), new ForgeIngredient("Enchanted Ender Pearl", 16)};
      forgeRecipes[102] = new ForgeRecipe("BASE_CAMP_TRAVEL_SCROLL", "Travel Scroll to the Dwarven Base Camp", FORGING, 36000L, CollectionsKt.listOf(forgeIngredients), 500000L);
      FORGING = ForgeCategory.OTHER;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Flawless Ruby Gemstone", 1), new ForgeIngredient("Refined Mithril", 2), new ForgeIngredient("Corleonite", 8)
      };
      forgeRecipes[103] = new ForgeRecipe("SECRET_RAILROAD_PASS", "Secret Railroad Pass", FORGING, 30L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.OTHER;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Dwarven Lantern", 1), new ForgeIngredient("Refined Mithril", 1), new ForgeIngredient("Enchanted Emerald", 16)
      };
      forgeRecipes[104] = new ForgeRecipe("MITHRIL_LANTERN", "Mithril Lantern", FORGING, 1800L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.OTHER;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Mithril Lantern", 1), new ForgeIngredient("Refined Titanium", 2), new ForgeIngredient("Enchanted Emerald Block", 1)
      };
      forgeRecipes[105] = new ForgeRecipe("TITANIUM_LANTERN", "Titanium Lantern", FORGING, 14400L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.OTHER;
      forgeIngredients = new ForgeIngredient[]{
         new ForgeIngredient("Titanium Lantern", 1), new ForgeIngredient("Glacite Amalgamation", 4), new ForgeIngredient("Enchanted Emerald Block", 2)
      };
      forgeRecipes[106] = new ForgeRecipe("GLACITE_LANTERN", "Glacite Lantern", FORGING, 43200L, CollectionsKt.listOf(forgeIngredients));
      forgeRecipes[107] = new ForgeRecipe("POWER_CRYSTAL", "Power Crystal", ForgeCategory.OTHER, 7200L, CollectionsKt.listOf(new ForgeIngredient("Starfall", 256)));
      FORGING = ForgeCategory.OTHER;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Enchanted Tungsten", 192), new ForgeIngredient("Bejeweled Handle", 1)};
      forgeRecipes[108] = new ForgeRecipe("TUNGSTEN_KEY", "Tungsten Key", FORGING, 30L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.OTHER;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Enchanted Umber", 192), new ForgeIngredient("Bejeweled Handle", 1)};
      forgeRecipes[109] = new ForgeRecipe("UMBER_KEY", "Umber Key", FORGING, 30L, CollectionsKt.listOf(forgeIngredients));
      FORGING = ForgeCategory.OTHER;
      forgeIngredients = new ForgeIngredient[]{new ForgeIngredient("Refined Umber", 1), new ForgeIngredient("Match-Sticks", 16)};
      forgeRecipes[110] = new ForgeRecipe("PORTABLE_CAMPFIRE", "Portable Campfire", FORGING, 1800L, CollectionsKt.listOf(forgeIngredients));
      ITEMS = CollectionsKt.listOf(forgeRecipes);
      Iterable iterable = ITEMS;
      int idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16);
      Map map = new LinkedHashMap(idx);

      for (Object item : iterable) {
         ForgeRecipe forgeRecipe = (ForgeRecipe)item;
         map.put(forgeRecipe.getLabel(), item);
      }

      ENTRIES_BY_KEY = map;
   }

   public final List getITEMS() {
      return ITEMS;
   }

   public final ForgeRecipe resolveForgeRecipe(String str) {
      return (ForgeRecipe)ENTRIES_BY_KEY.get(str);
   }
}
