package zip.nebula.client.feature.mining.hotm.upgrader;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.ranges.IntRange;
import kotlin.text.StringsKt;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.mining.AutoHotmUpgrader;
import zip.nebula.client.feature.mining.HotmMenuParser;
import zip.nebula.client.feature.mining.hotm.HotmMenuNode;
import zip.nebula.client.feature.mining.hotm.HotmPerkId;
import zip.nebula.client.feature.mining.hotm.HotmPlan;
import zip.nebula.client.feature.mining.hotm.HotmPowderBalances;
import zip.nebula.client.feature.mining.hotm.HotmPowderType;
import zip.nebula.client.feature.mining.hotm.HotmSnapshot;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.ScreenSyncTracker;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;

public final class HotmPageScanner {
    public static final String HOTM_MENU_TITLE = "Heart of the Mountain";

    private HotmPageScanner() {
    }

    public static boolean isHotmTitle(String rawTitle) {
        if (rawTitle == null) {
            return false;
        }
        return Objects.equals(NebulaRuntime.parseTextSecondary(rawTitle), HOTM_MENU_TITLE);
    }

    public static AutoHotmUpgrader.PageView resolveCurrentMenuPage() {
        if (!isHotmTitle(SkyBlockMenuHelper.INSTANCE.getTextAlt())) {
            return null;
        }
        List<ItemStack> items = SkyBlockMenuHelper.INSTANCE.getItems();
        if (items == null) {
            return null;
        }
        return parseContainerSlots(CollectionsKt.withIndex(items));
    }

    public static AutoHotmUpgrader.PageView parseNamedInventory(ScreenSyncTracker.NamedEntry namedEntry) {
        if (!isHotmTitle(namedEntry.getText())) {
            return null;
        }
        Map lookupMap = namedEntry.getLookupMap();
        List<IndexedValue<ItemStack>> slots = new ArrayList<>(lookupMap.size());
        for (Object rawEntry : lookupMap.entrySet()) {
            Map.Entry entry = (Map.Entry) rawEntry;
            int slotIndex = ((Number) entry.getKey()).intValue();
            slots.add(new IndexedValue<>(slotIndex, (ItemStack) entry.getValue()));
        }
        return parseContainerSlots(slots);
    }

    public static HotmSnapshot mergePageIntoSnapshot(HotmSnapshot current, AutoHotmUpgrader.PageView pageView) {
        Map rawNodes = pageView.getNodes();
        List<HotmMenuNode> parsedNodes = new ArrayList<>(rawNodes.size());
        for (Object value : rawNodes.values()) {
            IndexedValue<?> indexed = (IndexedValue<?>) value;
            parsedNodes.add((HotmMenuNode) indexed.getValue());
        }
        return current.mergeScannedTiers(
            pageView.getTiers(),
            parsedNodes,
            pageView.getTier(),
            pageView.getTokens()
        );
    }

    public static AutoHotmUpgrader.PageView parseContainerSlots(Iterable<?> iterable) {
        List<?> slotList = CollectionsKt.toList(iterable);
        Map<HotmPerkId, IndexedValue<HotmMenuNode>> nodes = collectPerkNodes(slotList);
        IntRange tiers = computeTierBounds(nodes);
        if (tiers == null) {
            return null;
        }
        SlotTextSummary summary = collectSlotTextSummary(slotList);
        Integer tier = HotmMenuParser.INSTANCE.computeNativeIterable(summary.nameLorePairs(), !summary.canScrollUp());
        if (tier == null) {
            tier = HotmMenuParser.INSTANCE.resolveIndexForIterable(summary.allLines());
        }
        Integer tokens = HotmMenuParser.INSTANCE.resolveIndexForIterablePrimary(summary.allLines());
        return new AutoHotmUpgrader.PageView(
            tiers,
            nodes,
            tier,
            tokens,
            summary.canScrollUp(),
            summary.canScrollDown()
        );
    }

    public static HotmPowderBalances resolvePowderBalances(Map powderMap, HotmPlan hotmPlan) {
        for (HotmPowderType powderType : HotmPowderType.values()) {
            if (!hotmPlan.resolveItems(powderType).isEmpty() && !powderMap.containsKey(powderType)) {
                return null;
            }
        }
        long mithril = readPowderAmount(powderMap, HotmPowderType.MITHRIL);
        long gemstone = readPowderAmount(powderMap, HotmPowderType.GEMSTONE);
        long glacite = readPowderAmount(powderMap, HotmPowderType.GLACITE);
        return new HotmPowderBalances(mithril, gemstone, glacite);
    }

    private static long readPowderAmount(Map powderMap, HotmPowderType powderType) {
        Long value = (Long) powderMap.get(powderType);
        return value != null ? value : 0L;
    }

    private static Map<HotmPerkId, IndexedValue<HotmMenuNode>> collectPerkNodes(List<?> slotList) {
        Map<HotmPerkId, IndexedValue<HotmMenuNode>> nodes = new LinkedHashMap<>();
        for (Object item : slotList) {
            IndexedValue<?> indexed = (IndexedValue<?>) item;
            ItemStack stack = (ItemStack) indexed.getValue();
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            String hoverName = stack.getHoverName().getString();
            List<String> lore = SkyBlockItemUtils.resolveItems(stack);
            HotmMenuNode parsedNode = HotmMenuParser.INSTANCE.computeNativeLabel(hoverName, lore);
            if (parsedNode != null) {
                nodes.put(parsedNode.getPerk(), new IndexedValue<>(indexed.getIndex(), parsedNode));
            }
        }
        return nodes;
    }

    private static IntRange computeTierBounds(Map<HotmPerkId, IndexedValue<HotmMenuNode>> nodes) {
        if (nodes.isEmpty()) {
            return null;
        }
        List<Integer> tierNumbers = new ArrayList<>(nodes.size());
        for (HotmPerkId perkId : nodes.keySet()) {
            tierNumbers.add(perkId.getCount());
        }
        Integer minTier = CollectionsKt.minOrNull(tierNumbers);
        Integer maxTier = CollectionsKt.maxOrNull(tierNumbers);
        if (minTier == null || maxTier == null || minTier > maxTier) {
            return null;
        }
        return new IntRange(minTier, maxTier);
    }

    private static SlotTextSummary collectSlotTextSummary(List<?> slotList) {
        List<String> allLines = new ArrayList<>();
        List<Pair<String, List<String>>> nameLorePairs = new ArrayList<>(slotList.size());
        boolean canScrollUp = false;
        boolean canScrollDown = false;

        for (Object item : slotList) {
            IndexedValue<?> indexed = (IndexedValue<?>) item;
            ItemStack stack = (ItemStack) indexed.getValue();
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            String rawHover = stack.getHoverName().getString();
            String cleanedHover = StringsKt.trim(NebulaRuntime.parseTextSecondary(rawHover)).toString();
            if (StringsKt.equals(cleanedHover, "Scroll Up", true)) {
                canScrollUp = true;
            } else if (StringsKt.equals(cleanedHover, "Scroll Down", true)) {
                canScrollDown = true;
            }
            List<String> lore = SkyBlockItemUtils.resolveItems(stack);
            allLines.add(rawHover);
            allLines.addAll(lore);
            nameLorePairs.add(TuplesKt.to(rawHover, lore));
        }

        return new SlotTextSummary(allLines, nameLorePairs, canScrollUp, canScrollDown);
    }

    private record SlotTextSummary(
        List<String> allLines,
        List<Pair<String, List<String>>> nameLorePairs,
        boolean canScrollUp,
        boolean canScrollDown
    ) {
    }
}
