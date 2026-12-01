package zip.nebula.client.feature.mining.block;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.SetsKt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.BlockState;
public final class MiningBlockPresets {
   public static final MiningBlockPresets INSTANCE = new MiningBlockPresets();

   public static final class Glacite {
      public static final MiningBlockPresets.Glacite INSTANCE = new MiningBlockPresets.Glacite();
      public static final MiningBlock LOW_MITHRIL_PRESET_SETTING = new MiningBlock(
         "Glacite", 6000, SetsKt.setOf(Blocks.PACKED_ICE), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.Glacite.isBlockState((BlockState) blockState))
      );
      public static final MiningBlock MEDIUM_MITHRIL_PRESET_SETTING = new MiningBlock(
         "Low Tungsten", 5600, SetsKt.setOf(Blocks.INFESTED_COBBLESTONE), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.Glacite.isBlockStatePrimary((BlockState) blockState))
      );
      public static final MiningBlock highMithrilPresetSetting = new MiningBlock(
         "High Tungsten", 5600, SetsKt.setOf(Blocks.CLAY), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.Glacite.isBlockStateSecondary((BlockState) blockState))
      );
      public static final MiningBlock titaniumPresetSetting;
      public static final MiningBlock PURE_REDSTONE_PRESET_SETTING;
      public static final MiningBlock pureEmeraldPresetSetting;
      public static final Set pureDiamondPresetSetting;

      public final MiningBlock getLOW_MITHRIL_PRESET_SETTING() {
         return LOW_MITHRIL_PRESET_SETTING;
      }

      public final MiningBlock getMEDIUM_MITHRIL_PRESET_SETTING() {
         return MEDIUM_MITHRIL_PRESET_SETTING;
      }

      public final MiningBlock getHighMithrilPreset() {
         return highMithrilPresetSetting;
      }

      public final MiningBlock getTitaniumPreset() {
         return titaniumPresetSetting;
      }

      public final MiningBlock getPURE_REDSTONE_PRESET_SETTING() {
         return PURE_REDSTONE_PRESET_SETTING;
      }

      public final MiningBlock getPureEmeraldPreset() {
         return pureEmeraldPresetSetting;
      }

      public final Set getPureDiamondPreset() {
         return pureDiamondPresetSetting;
      }

      public static final boolean isBlockState(BlockState blockState) {
         return true;
      }

      public static final boolean isBlockStatePrimary(BlockState blockState) {
         return true;
      }

      public static final boolean isBlockStateSecondary(BlockState blockState) {
         return true;
      }

      public static final boolean isBlockStateAlternate(BlockState blockState) {
         return true;
      }

      public static final boolean isBlockStateFallback(BlockState blockState) {
         return !Objects.equals(blockState.getBlock(), Blocks.RED_SANDSTONE_SLAB) || blockState.getValue(SlabBlock.TYPE) == SlabType.DOUBLE;
      }

      public static final boolean isBlockStateExtended(BlockState blockState) {
         return true;
      }

      static {
         Block[] blocks = new Block[]{(Block)Blocks.DYED_TERRACOTTA.brown(), Blocks.TERRACOTTA};
         titaniumPresetSetting = new MiningBlock("Low Umber", 5600, SetsKt.setOf(blocks), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.Glacite.isBlockStateAlternate((BlockState) blockState)));
         blocks = new Block[]{Blocks.SMOOTH_RED_SANDSTONE, Blocks.RED_SANDSTONE_SLAB};
         PURE_REDSTONE_PRESET_SETTING = new MiningBlock("High Umber", 5600, SetsKt.setOf(blocks), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.Glacite.isBlockStateFallback((BlockState) blockState)));
         blocks = new Block[]{Blocks.QUARTZ_BLOCK, Blocks.QUARTZ_STAIRS, Blocks.QUARTZ_SLAB};
         pureEmeraldPresetSetting = new MiningBlock("Fossil", 0, SetsKt.setOf(blocks), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.Glacite.isBlockStateExtended((BlockState) blockState)));
         MiningBlock[] miningBlocks = new MiningBlock[]{LOW_MITHRIL_PRESET_SETTING, MEDIUM_MITHRIL_PRESET_SETTING, highMithrilPresetSetting, titaniumPresetSetting, PURE_REDSTONE_PRESET_SETTING};
         pureDiamondPresetSetting = SetsKt.setOf(miningBlocks);
      }
   }

   public static final class Ruby {
      public static final MiningBlockPresets.Ruby INSTANCE = new MiningBlockPresets.Ruby();
      public static final MiningBlock LOW_MITHRIL_PRESET_SETTING;
      public static final MiningBlock MEDIUM_MITHRIL_PRESET_SETTING;
      public static final MiningBlock highMithrilPresetSetting;
      public static final MiningBlock titaniumPresetSetting;
      public static final MiningBlock PURE_REDSTONE_PRESET_SETTING;
      public static final MiningBlock pureEmeraldPresetSetting;
      public static final MiningBlock pureDiamondPresetSetting;
      public static final MiningBlock pureQuartzPresetSetting;
      public static final MiningBlock AQUAMARINE_PRESET_SETTING;
      public static final MiningBlock CITRINE_PRESET_SETTING;
      public static final MiningBlock ONYX_PRESET_SETTING;
      public static final MiningBlock PERIDOT_PRESET_SETTING;
      public static final Set itemSet;

      public final Set getItemSet() {
         return itemSet;
      }

      public static final boolean isBlockState(BlockState blockState) {
         return true;
      }

      public static final boolean isBlockStatePrimary(BlockState blockState) {
         return true;
      }

      public static final boolean isBlockStateSecondary(BlockState blockState) {
         return true;
      }

      public static final boolean isBlockStateAlternate(BlockState blockState) {
         return true;
      }

      public static final boolean isBlockStateFallback(BlockState blockState) {
         return true;
      }

      public static final boolean isBlockStateExtended(BlockState blockState) {
         return true;
      }

      public static final boolean isBlockStateInternal(BlockState blockState) {
         return true;
      }

      public final MiningBlock getPureDiamondPreset() {
         return pureDiamondPresetSetting;
      }

      public static final boolean isBlockStateDirect(BlockState blockState) {
         return true;
      }

      static {
         Block[] blocks = new Block[]{(Block)Blocks.STAINED_GLASS.red(), (Block)Blocks.STAINED_GLASS_PANE.red()};
         LOW_MITHRIL_PRESET_SETTING = new MiningBlock("Ruby", 2300, SetsKt.setOf(blocks), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.Ruby.isBlockStateFallback((BlockState) blockState)));
         blocks = new Block[]{(Block)Blocks.STAINED_GLASS.orange(), (Block)Blocks.STAINED_GLASS_PANE.orange()};
         MEDIUM_MITHRIL_PRESET_SETTING = new MiningBlock("Amber", 3000, SetsKt.setOf(blocks), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.Ruby.isBlockState((BlockState) blockState)));
         blocks = new Block[]{(Block)Blocks.STAINED_GLASS.purple(), (Block)Blocks.STAINED_GLASS_PANE.purple()};
         highMithrilPresetSetting = new MiningBlock("Amethyst", 3000, SetsKt.setOf(blocks), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.Ruby.isBlockStateFiltered((BlockState) blockState)));
         blocks = new Block[]{(Block)Blocks.STAINED_GLASS.lime(), (Block)Blocks.STAINED_GLASS_PANE.lime()};
         titaniumPresetSetting = new MiningBlock("Jade", 3000, SetsKt.setOf(blocks), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.Ruby.isBlockStateSecondary((BlockState) blockState)));
         blocks = new Block[]{(Block)Blocks.STAINED_GLASS.lightBlue(), (Block)Blocks.STAINED_GLASS_PANE.lightBlue()};
         PURE_REDSTONE_PRESET_SETTING = new MiningBlock("Sapphire", 3000, SetsKt.setOf(blocks), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.Ruby.isBlockStateDirect((BlockState) blockState)));
         blocks = new Block[]{(Block)Blocks.STAINED_GLASS.yellow(), (Block)Blocks.STAINED_GLASS_PANE.yellow()};
         pureEmeraldPresetSetting = new MiningBlock("Topaz", 3800, SetsKt.setOf(blocks), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.Ruby.isBlockStateExtended((BlockState) blockState)));
         blocks = new Block[]{(Block)Blocks.STAINED_GLASS.magenta(), (Block)Blocks.STAINED_GLASS_PANE.magenta()};
         pureDiamondPresetSetting = new MiningBlock("Jasper", 4800, SetsKt.setOf(blocks), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.Ruby.isBlockStateChecked((BlockState) blockState)));
         blocks = new Block[]{(Block)Blocks.STAINED_GLASS.white(), (Block)Blocks.STAINED_GLASS_PANE.white()};
         pureQuartzPresetSetting = new MiningBlock("Opal", 3800, SetsKt.setOf(blocks), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.Ruby.isBlockStateInternal((BlockState) blockState)));
         blocks = new Block[]{(Block)Blocks.STAINED_GLASS.blue(), (Block)Blocks.STAINED_GLASS_PANE.blue()};
         AQUAMARINE_PRESET_SETTING = new MiningBlock("Aquamarine", 5200, SetsKt.setOf(blocks), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.Ruby.isBlockStatePrimary((BlockState) blockState)));
         blocks = new Block[]{(Block)Blocks.STAINED_GLASS.brown(), (Block)Blocks.STAINED_GLASS_PANE.brown()};
         CITRINE_PRESET_SETTING = new MiningBlock("Citrine", 5200, SetsKt.setOf(blocks), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.Ruby.isBlockStateAlternate((BlockState) blockState)));
         blocks = new Block[]{(Block)Blocks.STAINED_GLASS.black(), (Block)Blocks.STAINED_GLASS_PANE.black()};
         ONYX_PRESET_SETTING = new MiningBlock("Onyx", 5200, SetsKt.setOf(blocks), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.Ruby.isBlockStateResolved((BlockState) blockState)));
         blocks = new Block[]{(Block)Blocks.STAINED_GLASS.green(), (Block)Blocks.STAINED_GLASS_PANE.green()};
         PERIDOT_PRESET_SETTING = new MiningBlock("Peridot", 5200, SetsKt.setOf(blocks), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.Ruby.isBlockStateCached((BlockState) blockState)));
         MiningBlock[] miningBlocks = new MiningBlock[]{
            LOW_MITHRIL_PRESET_SETTING,
            MEDIUM_MITHRIL_PRESET_SETTING,
            highMithrilPresetSetting,
            titaniumPresetSetting,
            PURE_REDSTONE_PRESET_SETTING,
            pureEmeraldPresetSetting,
            pureDiamondPresetSetting,
            pureQuartzPresetSetting,
            AQUAMARINE_PRESET_SETTING,
            CITRINE_PRESET_SETTING,
            ONYX_PRESET_SETTING,
            PERIDOT_PRESET_SETTING
         };
         itemSet = SetsKt.setOf(miningBlocks);
      }

      public static final boolean isBlockStateCached(BlockState blockState) {
         return true;
      }

      public final MiningBlock getPureEmeraldPreset() {
         return pureEmeraldPresetSetting;
      }

      public static final boolean isBlockStateResolved(BlockState blockState) {
         return true;
      }

      public static final boolean isBlockStateChecked(BlockState blockState) {
         return true;
      }

      public static final boolean isBlockStateFiltered(BlockState blockState) {
         return true;
      }
   }

   public static final class PureCoal {
      public static final MiningBlockPresets.PureCoal INSTANCE = new MiningBlockPresets.PureCoal();
      public static final MiningBlock LOW_MITHRIL_PRESET_SETTING = new MiningBlock(
         "Pure Coal", 600, SetsKt.setOf(Blocks.COAL_BLOCK), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.PureCoal.isBlockStateExtended((BlockState) blockState))
      );
      public static final MiningBlock MEDIUM_MITHRIL_PRESET_SETTING = new MiningBlock(
         "Pure Iron", 600, SetsKt.setOf(Blocks.IRON_BLOCK), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.PureCoal.isBlockStateFallback((BlockState) blockState))
      );
      public static final MiningBlock highMithrilPresetSetting = new MiningBlock(
         "Pure Gold", 600, SetsKt.setOf(Blocks.GOLD_BLOCK), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.PureCoal.isBlockStateSecondary((BlockState) blockState))
      );
      public static final MiningBlock titaniumPresetSetting = new MiningBlock(
         "Pure Lapis", 600, SetsKt.setOf(Blocks.LAPIS_BLOCK), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.PureCoal.isBlockState((BlockState) blockState))
      );
      public static final MiningBlock PURE_REDSTONE_PRESET_SETTING = new MiningBlock(
         "Pure Redstone", 600, SetsKt.setOf(Blocks.REDSTONE_BLOCK), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.PureCoal.isBlockStateInternal((BlockState) blockState))
      );
      public static final MiningBlock pureEmeraldPresetSetting = new MiningBlock(
         "Pure Emerald", 600, SetsKt.setOf(Blocks.EMERALD_BLOCK), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.PureCoal.isBlockStateAlternate((BlockState) blockState))
      );
      public static final MiningBlock pureDiamondPresetSetting = new MiningBlock(
         "Pure Diamond", 600, SetsKt.setOf(Blocks.DIAMOND_BLOCK), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.PureCoal.isBlockStatePrimary((BlockState) blockState))
      );
      public static final MiningBlock pureQuartzPresetSetting = new MiningBlock(
         "Pure Quartz", 600, SetsKt.setOf(Blocks.QUARTZ_BLOCK), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.PureCoal.isBlockStateDirect((BlockState) blockState))
      );
      public static final Set aquamarinePresetSetting;

      public static final boolean isBlockState(BlockState blockState) {
         return true;
      }

      public static final boolean isBlockStatePrimary(BlockState blockState) {
         return true;
      }

      public static final boolean isBlockStateSecondary(BlockState blockState) {
         return true;
      }

      public static final boolean isBlockStateAlternate(BlockState blockState) {
         return true;
      }

      public static final boolean isBlockStateFallback(BlockState blockState) {
         return true;
      }

      public static final boolean isBlockStateExtended(BlockState blockState) {
         return true;
      }

      public final Set getAquamarinePreset() {
         return aquamarinePresetSetting;
      }

      static {
         MiningBlock[] miningBlocks = new MiningBlock[]{
            LOW_MITHRIL_PRESET_SETTING, MEDIUM_MITHRIL_PRESET_SETTING, highMithrilPresetSetting, titaniumPresetSetting, PURE_REDSTONE_PRESET_SETTING, pureEmeraldPresetSetting, pureDiamondPresetSetting, pureQuartzPresetSetting
         };
         aquamarinePresetSetting = SetsKt.setOf(miningBlocks);
      }

      public static final boolean isBlockStateInternal(BlockState blockState) {
         return true;
      }

      public static final boolean isBlockStateDirect(BlockState blockState) {
         return true;
      }
   }

   public static final class HighMithril {
      public static final MiningBlockPresets.HighMithril INSTANCE = new MiningBlockPresets.HighMithril();
      public static final MiningBlock LOW_MITHRIL_PRESET_SETTING;
      public static final MiningBlock MEDIUM_MITHRIL_PRESET_SETTING;
      public static final MiningBlock highMithrilPresetSetting = new MiningBlock(
         "High Mithril", 1500, SetsKt.setOf(Blocks.WOOL.lightBlue()), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.HighMithril.isBlockStateSecondary((BlockState) blockState))
      );
      public static final MiningBlock titaniumPresetSetting = new MiningBlock(
         "Titanium", 2000, SetsKt.setOf(Blocks.POLISHED_DIORITE), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.HighMithril.isBlockStateAlternate((BlockState) blockState))
      );
      public static final Set pureRedstonePresetSetting;

      public final MiningBlock getLOW_MITHRIL_PRESET_SETTING() {
         return LOW_MITHRIL_PRESET_SETTING;
      }

      public final MiningBlock getMEDIUM_MITHRIL_PRESET_SETTING() {
         return MEDIUM_MITHRIL_PRESET_SETTING;
      }

      public final MiningBlock getHighMithrilPreset() {
         return highMithrilPresetSetting;
      }

      public final MiningBlock getTitaniumPreset() {
         return titaniumPresetSetting;
      }

      public final Set getPureRedstonePreset() {
         return pureRedstonePresetSetting;
      }

      public static final boolean isBlockState(BlockState blockState) {
         return true;
      }

      public static final boolean isBlockStatePrimary(BlockState blockState) {
         return true;
      }

      public static final boolean isBlockStateSecondary(BlockState blockState) {
         return true;
      }

      public static final boolean isBlockStateAlternate(BlockState blockState) {
         return true;
      }

      static {
         Block[] blocks = new Block[]{(Block)Blocks.DYED_TERRACOTTA.cyan(), (Block)Blocks.WOOL.gray()};
         LOW_MITHRIL_PRESET_SETTING = new MiningBlock("Low Mithril", 500, SetsKt.setOf(blocks), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.HighMithril.isBlockState((BlockState) blockState)));
         blocks = new Block[]{Blocks.DARK_PRISMARINE, Blocks.PRISMARINE_BRICKS, Blocks.PRISMARINE};
         MEDIUM_MITHRIL_PRESET_SETTING = new MiningBlock("Medium Mithril", 800, SetsKt.setOf(blocks), ((kotlin.jvm.functions.Function1) blockState -> MiningBlockPresets.HighMithril.isBlockStatePrimary((BlockState) blockState)));
         MiningBlock[] miningBlocks = new MiningBlock[]{LOW_MITHRIL_PRESET_SETTING, MEDIUM_MITHRIL_PRESET_SETTING, highMithrilPresetSetting, titaniumPresetSetting};
         pureRedstonePresetSetting = SetsKt.setOf(miningBlocks);
      }
   }
}
