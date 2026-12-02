package zip.nebula.client.feature.rift.mining;

import java.awt.Color;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map.Entry;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.phys.AABB;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.inventoryqol.custom.AutoCrafter;
import zip.nebula.client.skyblock.item.CraftingIngredient;
import zip.nebula.client.skyblock.item.CraftingRecipe;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.world.WorldUtils;

public final class TimiteCraftingHelper {
    public static final Color CYAN_COLOR = new Color(85, 199, 255);
    public static final Color HIGHLIGHT_COLOR = new Color(85, 255, 170);
    public static final Color AMBER_COLOR = new Color(255, 215, 85);
    public static final Color ACTIVE_HIGHLIGHT_COLOR = new Color(255, 110, 85);

    public static final CraftingRecipe HIGHLITE_RECIPE = new CraftingRecipe(
        "Highlite",
        Arrays.asList(
            null,
            new CraftingIngredient("Youngite", 16),
            null,
            new CraftingIngredient("Timite", 16),
            new CraftingIngredient("Obsolite", 16),
            new CraftingIngredient("Timite", 16),
            null,
            new CraftingIngredient("Youngite", 16),
            null
        )
    );

    public static final CraftingRecipe DISCRITE_RECIPE = new CraftingRecipe(
        "Discrite",
        List.of(
            new CraftingIngredient("Obsolite", 64),
            new CraftingIngredient("Timite", 64),
            new CraftingIngredient("Obsolite", 64),
            new CraftingIngredient("Timite", 64),
            new CraftingIngredient("Youngite", 64),
            new CraftingIngredient("Timite", 64),
            new CraftingIngredient("Obsolite", 64),
            new CraftingIngredient("Timite", 64),
            new CraftingIngredient("Obsolite", 64)
        )
    );

    public static final List<String> DEPOSIT_ITEM_NAMES = List.of(
        "Youngite",
        "Timite",
        "Obsolite",
        "Highlite",
        "Discrite"
    );

    private static final List<DyeColor> MODE_DYE_COLORS = List.of(
        DyeColor.LIGHT_BLUE,
        DyeColor.BLUE,
        DyeColor.PURPLE
    );

    private TimiteCraftingHelper() {
    }

    public static DyeColor resolvePaneColor(Block block) {
        if (block instanceof StainedGlassPaneBlock paneBlock) {
            return paneBlock.getColor();
        }
        return null;
    }

    public static boolean canAgeFromTo(DyeColor current, DyeColor target) {
        int currentRank = dyeRankOrDefault(current, Integer.MAX_VALUE);
        int targetRank = dyeRankOrDefault(target, -1);
        return currentRank <= targetRank;
    }

    private static int dyeRankOrDefault(DyeColor color, int fallback) {
        if (color == DyeColor.LIGHT_BLUE) {
            return 0;
        }
        if (color == DyeColor.BLUE) {
            return 1;
        }
        if (color == DyeColor.PURPLE) {
            return 2;
        }
        return fallback;
    }

    public static CraftingRecipe resolveCraftingRecipe(int mode) {
        return switch (mode) {
            case 3 -> HIGHLITE_RECIPE;
            case 4 -> DISCRITE_RECIPE;
            default -> null;
        };
    }

    public static boolean needsInventoryMaintenance(int mode) {
        CraftingRecipe recipe = resolveCraftingRecipe(mode);
        boolean canCraft = recipe != null && AutoCrafter.INSTANCE.getMaxCraftableCount(recipe) > 0;
        boolean lowFreeSlots = SkyBlockMenuHelper.INSTANCE.getCountSecondary() <= 2;
        return canCraft || lowFreeSlots;
    }

    public static DyeColor resolveTargetDyeColor(int mode) {
        if (mode < 3) {
            return MODE_DYE_COLORS.get(mode);
        }
        Map<String, Integer> requiredCounts = selectRecipeLookupMap(mode);
        Map<String, Integer> carriedCounts = queryCarriedOreCounts();
        int targetSets = computeMinCompletedSets(requiredCounts, carriedCounts) + 1;
        if (carriedCounts.get("Obsolite") < requiredCounts.get("Obsolite") * targetSets) {
            return DyeColor.PURPLE;
        }
        if (carriedCounts.get("Timite") < requiredCounts.get("Timite") * targetSets) {
            return DyeColor.BLUE;
        }
        return DyeColor.LIGHT_BLUE;
    }

    public static int computeCraftingChainLimit(int mode, int maxChainSize, DyeColor targetColor) {
        if (mode < 3) {
            return maxChainSize;
        }
        Map<String, Integer> requiredCounts = selectRecipeLookupMap(mode);
        Map<String, Integer> carriedCounts = queryCarriedOreCounts();
        int targetSets = computeMinCompletedSets(requiredCounts, carriedCounts) + 1;
        String itemName = switch (targetColor) {
            case PURPLE -> "Obsolite";
            case BLUE -> "Timite";
            default -> "Youngite";
        };
        int needed = requiredCounts.get(itemName) * targetSets - carriedCounts.get(itemName);
        return Math.max(Math.min(maxChainSize, needed), 1);
    }

    public static float computeCraftingProgress(int mode) {
        if (mode < 3) {
            return 1.0F;
        }
        Map<String, Integer> requiredCounts = selectRecipeLookupMap(mode);
        int collected = 0;
        int totalRequired = 0;
        for (Entry<String, Integer> entry : requiredCounts.entrySet()) {
            int required = entry.getValue();
            int inMenu = SkyBlockMenuHelper.invokeWithDefaults(
                SkyBlockMenuHelper.INSTANCE,
                entry.getKey().toUpperCase(Locale.ROOT),
                false,
                2,
                null
            );
            collected += Math.min(inMenu, required);
            totalRequired += required;
        }
        return ((float) collected / (float) totalRequired) % 1.0F;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Integer> selectRecipeLookupMap(int mode) {
        CraftingRecipe recipe = mode == 3 ? HIGHLITE_RECIPE : DISCRITE_RECIPE;
        return (Map<String, Integer>) (Map<?, ?>) recipe.getLookupMap();
    }

    private static Map<String, Integer> queryCarriedOreCounts() {
        return Map.of(
            "Youngite", SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "YOUNGITE", false, 2, null),
            "Timite", SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "TIMITE", false, 2, null),
            "Obsolite", SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "OBSOLITE", false, 2, null)
        );
    }

    private static int computeMinCompletedSets(Map<String, Integer> requiredCounts, Map<String, Integer> carriedCounts) {
        if (requiredCounts.isEmpty()) {
            throw new NoSuchElementException("Recipe lookup map is empty");
        }
        int minSets = Integer.MAX_VALUE;
        for (Entry<String, Integer> entry : requiredCounts.entrySet()) {
            int setsForIngredient = carriedCounts.get(entry.getKey()) / entry.getValue();
            if (setsForIngredient < minSets) {
                minSets = setsForIngredient;
            }
        }
        return minSets;
    }

    public static void renderAgingChain(
        Render3DEvent event,
        List<BlockPos> chainBlocks,
        int completedCount,
        BlockPos activeTargetPos,
        boolean miningActiveTarget
    ) {
        if (chainBlocks.isEmpty()) {
            return;
        }
        renderChainLinks(event, chainBlocks, completedCount);
        renderChainBoxes(event, chainBlocks, completedCount, activeTargetPos, miningActiveTarget);
    }

    private static void renderChainLinks(Render3DEvent event, List<BlockPos> chainBlocks, int completedCount) {
        for (int i = 0; i < chainBlocks.size() - 1; i++) {
            BlockPos from = chainBlocks.get(i);
            BlockPos to = chainBlocks.get(i + 1);
            Color base = i < completedCount - 1 ? HIGHLIGHT_COLOR : CYAN_COLOR;
            Color lineColor = new Color(base.getRed(), base.getGreen(), base.getBlue(), 220);
            WorldRender3D.INSTANCE.handleRenderDEventExtra(
                event,
                WorldUtils.centerOf(from),
                WorldUtils.centerOf(to),
                lineColor,
                3.0,
                false
            );
        }
    }

    private static void renderChainBoxes(
        Render3DEvent event,
        List<BlockPos> chainBlocks,
        int completedCount,
        BlockPos activeTargetPos,
        boolean miningActiveTarget
    ) {
        for (int i = 0; i < chainBlocks.size(); i++) {
            BlockPos pos = chainBlocks.get(i);
            Color base = resolveChainBoxColor(pos, i, completedCount, activeTargetPos, miningActiveTarget);
            WorldRender3D.INSTANCE.handleRenderDEvent(
                event,
                new AABB(pos),
                new Color(base.getRed(), base.getGreen(), base.getBlue(), 28),
                new Color(base.getRed(), base.getGreen(), base.getBlue(), 145),
                1.25,
                false,
                false
            );
        }
    }

    private static Color resolveChainBoxColor(
        BlockPos pos,
        int index,
        int completedCount,
        BlockPos activeTargetPos,
        boolean miningActiveTarget
    ) {
        if (Objects.equals(pos, activeTargetPos)) {
            return miningActiveTarget ? ACTIVE_HIGHLIGHT_COLOR : AMBER_COLOR;
        }
        return index < completedCount ? HIGHLIGHT_COLOR : CYAN_COLOR;
    }

    public static List<String> unmodifiableDepositNames() {
        return Collections.unmodifiableList(DEPOSIT_ITEM_NAMES);
    }
}
