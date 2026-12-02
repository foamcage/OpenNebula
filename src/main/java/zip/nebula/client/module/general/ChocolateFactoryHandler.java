package zip.nebula.client.module.general;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.SetsKt;
import kotlin.math.MathKt;
import kotlin.text.StringsKt;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.module.general.ChocolateFactoryModule.SecondaryStateSnapshot;
import zip.nebula.client.module.general.ChocolateFactoryModule.StateSnapshot;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

final class ChocolateFactoryHandler {
    private static final String LOG_TAG = "Chocolate Factory";
    private static final long TIMEOUT_MS = 1500L;

    private ChocolateFactoryHandler() {
    }

    static void onChatReceive(ChatEvent.Receive receive) {
        if (ChocolateFactoryModule.pendingQueue.isEmpty()) {
            return;
        }
        String message = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (!Objects.equals(message, "You don't have enough Chocolate!")) {
            return;
        }

        SecondaryStateSnapshot refused = (SecondaryStateSnapshot) ChocolateFactoryModule.pendingQueue.removeFirst();
        long cost = (long) refused.getAmount();
        long reserved = (long) computeReservedChocolate();
        int pendingCount = ChocolateFactoryModule.pendingQueue.size();
        NebulaChatLogger.logText(
            LOG_TAG,
            "Slot " + refused.getCount() + " refused for " + cost + " (" + reserved + " still reserved), " + pendingCount + " pending"
        );
    }

    static void onClientTick(ChocolateFactoryModule module) {
        ChestMenu menu = getActiveChocolateFactoryMenu();
        if (menu == null) {
            return;
        }

        Slot counterSlot = menu.getSlot(13);
        if (!counterSlot.hasItem()) {
            return;
        }

        resetStateIfNewMenu(menu, counterSlot.getItem());
        long nowMs = System.currentTimeMillis();
        evictExpiredPending(nowMs);
        evictExpiredBought(nowMs);

        if (module.isAutoClickBunniesEnabled() && tryClickBonusBunny(menu)) {
            return;
        }
        if (module.isAutoTowerEnabled() && tryActivateTimeTower(menu)) {
            return;
        }
        if (module.isAutoUpgradeEnabled()) {
            tryUpgradeOptimalSlot(menu, counterSlot.getItem(), nowMs);
        }
    }

    private static ChestMenu getActiveChocolateFactoryMenu() {
        if (!SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) {
            return null;
        }
        Screen screen = MinecraftAccessor.getInstance().gui.screen();
        if (!(screen instanceof ContainerScreen)) {
            return null;
        }
        if (!Objects.equals(NebulaRuntime.parseTextSecondary(screen.getTitle().getString()), LOG_TAG)) {
            return null;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return player != null && player.containerMenu instanceof ChestMenu chest ? chest : null;
    }

    private static void resetStateIfNewMenu(ChestMenu menu, ItemStack counterStack) {
        if (menu.containerId == ChocolateFactoryModule.count) {
            return;
        }
        ChocolateFactoryModule.count = menu.containerId;
        ChocolateFactoryModule.pendingQueue.clear();
        ChocolateFactoryModule.secondaryPendingQueue.clear();
        ChocolateFactoryModule.amount = parseCurrentChocolate(counterStack);
        ChocolateFactoryModule.secondaryTimestamp = System.currentTimeMillis();
        ChocolateFactoryModule.secondaryCount = -1;
    }

    private static void evictExpiredPending(long nowMs) {
        while (true) {
            SecondaryStateSnapshot head = (SecondaryStateSnapshot) ChocolateFactoryModule.pendingQueue.firstOrNull();
            if (head == null || nowMs - head.getTimestamp() <= TIMEOUT_MS) {
                return;
            }
            SecondaryStateSnapshot dropped = (SecondaryStateSnapshot) ChocolateFactoryModule.pendingQueue.removeFirst();
            NebulaChatLogger.logText(LOG_TAG, "Slot " + dropped.getCount() + " click unanswered after 1500 ms, dropped");
        }
    }

    private static void evictExpiredBought(long nowMs) {
        while (true) {
            StateSnapshot head = (StateSnapshot) ChocolateFactoryModule.secondaryPendingQueue.firstOrNull();
            if (head == null || nowMs - head.getTimestamp() <= TIMEOUT_MS) {
                return;
            }
            StateSnapshot released = (StateSnapshot) ChocolateFactoryModule.secondaryPendingQueue.removeFirst();
            NebulaChatLogger.logText(
                LOG_TAG,
                "Chocolate not refreshed 1500 ms after buying for " + (long) released.getAmount() + ", released"
            );
        }
    }

    private static boolean tryClickBonusBunny(ChestMenu menu) {
        for (Slot slot : menu.slots.subList(0, 27)) {
            if (!slot.hasItem()) {
                continue;
            }
            String hover = NebulaRuntime.parseTextSecondary(slot.getItem().getHoverName().getString());
            if (hover.contains("CLICK ME")) {
                SkyBlockMenuHelper.INSTANCE.updateChestMenu(menu, slot.index, 3, ContainerInput.CLONE);
                return true;
            }
        }
        return false;
    }

    private static boolean tryActivateTimeTower(ChestMenu menu) {
        Slot towerSlot = menu.getSlot(38);
        if (!towerSlot.hasItem()) {
            return false;
        }
        List<String> paragraphs = parseLoreParagraphs(towerSlot.getItem());
        String statusLine = (String) CollectionsKt.getOrNull(paragraphs, 1);
        if (statusLine == null || !statusLine.endsWith("INACTIVE")) {
            return false;
        }
        String chargesLine = (String) CollectionsKt.getOrNull(paragraphs, 2);
        if (!hasAvailableCharges(chargesLine)) {
            return false;
        }
        SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, menu, towerSlot.index, 1, null, 4, null);
        return true;
    }

    private static boolean hasAvailableCharges(String chargesLine) {
        if (chargesLine == null) {
            return false;
        }
        String trimmed = StringsKt.removePrefix(chargesLine, "Charges: ");
        return trimmed != null && !trimmed.startsWith("0");
    }

    private static void tryUpgradeOptimalSlot(ChestMenu menu, ItemStack counterStack, long nowMs) {
        Double currentChocolate = parseCurrentChocolate(counterStack);
        if (currentChocolate == null) {
            NebulaChatLogger.processTextSecondary(LOG_TAG, "Failed to parse current chocolate amount!");
            return;
        }
        Double productionPerSec = parseProductionRate(counterStack);
        if (productionPerSec == null) {
            return;
        }

        double availableChocolate = currentChocolate - computeReservedChocolate();
        double multiplier = resolveProductionMultiplier(menu);
        double coachGainPerLevel = productionPerSec * 0.01 / multiplier;

        Slot coachSlot = menu.getSlot(41);
        double coachCost = resolveCoachCost(coachSlot);
        if (Double.isNaN(coachCost)) {
            return;
        }
        double coachPayback = coachCost == Double.MAX_VALUE ? Double.MAX_VALUE : coachCost / coachGainPerLevel;

        Map<Slot, Pair<Integer, Double>> rabbitCandidates = collectRabbitCandidates(menu, multiplier);
        if (rabbitCandidates == null || rabbitCandidates.isEmpty()) {
            return;
        }

        Map.Entry<Slot, Pair<Integer, Double>> bestEntry = findBestRabbitCandidate(rabbitCandidates);
        int bestPayback = bestEntry.getValue().getFirst();
        double bestCost = bestEntry.getValue().getSecond();

        if (availableChocolate > coachCost && coachPayback < (double) bestPayback && !hasPendingClickForSlot(coachSlot.index)) {
            clickUpgradeSlot(menu, coachSlot.index, coachCost, currentChocolate, nowMs);
        } else if (bestCost < availableChocolate) {
            clickUpgradeSlot(menu, bestEntry.getKey().index, bestCost, currentChocolate, nowMs);
        }
    }

    private static double resolveProductionMultiplier(ChestMenu menu) {
        Double totalMult = extractMultiplier(menu.getSlot(45).getItem(), "Total Multiplier: ");
        if (totalMult != null) {
            return totalMult;
        }
        Double prodMult = extractMultiplier(menu.getSlot(27).getItem(), "Chocolate Production Multiplier: ");
        return prodMult != null ? prodMult : 1.0;
    }

    private static Double extractMultiplier(ItemStack stack, String prefix) {
        for (String line : parseLoreParagraphs(stack)) {
            Double parsed = StringsKt.toDoubleOrNull(
                KotlinStringUtils.substringBefore(StringsKt.substringAfter(line, prefix, ""), "x")
            );
            if (parsed != null) {
                return parsed;
            }
        }
        return null;
    }

    private static double resolveCoachCost(Slot coachSlot) {
        if (!coachSlot.hasItem()) {
            return Double.MAX_VALUE;
        }
        String title = NebulaRuntime.parseTextSecondary(coachSlot.getItem().getHoverName().getString());
        if (Objects.equals(title, "Coach Jackrabbit") || title.endsWith("20") || title.endsWith("XX") || title.contains("???")) {
            return Double.MAX_VALUE;
        }

        Double cost = parseUpgradeCost(coachSlot.getItem());
        if (cost == null) {
            NebulaChatLogger.processTextSecondary(LOG_TAG, "Failed to parse coach cost!");
            return Double.NaN;
        }
        return cost;
    }

    private static Map<Slot, Pair<Integer, Double>> collectRabbitCandidates(ChestMenu menu, double multiplier) {
        Map<Slot, Pair<Integer, Double>> candidates = new LinkedHashMap<>();
        for (Slot slot : menu.slots.subList(28, 35)) {
            if (!slot.hasItem()) {
                return null;
            }
            Double baseCost = parseUpgradeCost(slot.getItem());
            if (baseCost != null) {
                double effectiveCost = resolveNextSlotCost(slot.index, baseCost);
                int payback = MathKt.roundToInt(effectiveCost / (((double) slot.index - 27.0) * multiplier));
                candidates.put(slot, new Pair<>(payback, effectiveCost));
            }
        }
        return candidates;
    }

    private static Map.Entry<Slot, Pair<Integer, Double>> findBestRabbitCandidate(Map<Slot, Pair<Integer, Double>> candidates) {
        Map.Entry<Slot, Pair<Integer, Double>> best = null;
        int bestPayback = Integer.MAX_VALUE;
        for (Map.Entry<Slot, Pair<Integer, Double>> entry : candidates.entrySet()) {
            int payback = entry.getValue().getFirst();
            if (best == null || payback < bestPayback) {
                best = entry;
                bestPayback = payback;
            }
        }
        return best;
    }

    static void onPacketPost(PacketProcessEvent.Post post) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null || !(player.containerMenu instanceof ChestMenu menu)) {
            return;
        }
        if (menu.containerId != ChocolateFactoryModule.count) {
            return;
        }

        Packet<?> packet = post.getPacket();
        if (packet instanceof ClientboundContainerSetSlotPacket slotPacket) {
            if (slotPacket.getContainerId() == ChocolateFactoryModule.count) {
                if (slotPacket.getSlot() == 13) {
                    onCounterSlotUpdated(menu);
                } else {
                    onMenuSlotsUpdated(menu, SetsKt.setOf(slotPacket.getSlot()));
                }
            }
        } else if (packet instanceof ClientboundContainerSetContentPacket contentPacket) {
            if (contentPacket.containerId() == ChocolateFactoryModule.count) {
                NebulaChatLogger.logText(LOG_TAG, "Whole menu re-sent");
                Set<Integer> pendingSlots = new LinkedHashSet<>();
                for (Object item : ChocolateFactoryModule.pendingQueue) {
                    pendingSlots.add(((SecondaryStateSnapshot) item).getCount());
                }
                onMenuSlotsUpdated(menu, pendingSlots);
                onCounterSlotUpdated(menu);
            }
        }
    }

    private static void onMenuSlotsUpdated(ChestMenu menu, Set<?> updatedSlots) {
        long nowMs = System.currentTimeMillis();
        int highestMatchedIndex = -1;

        for (Object slotObj : updatedSlots) {
            int slotIndex = ((Number) slotObj).intValue();
            IndexedValue matched = findLastMatchingPending(menu, slotIndex);
            if (matched == null) {
                continue;
            }
            SecondaryStateSnapshot snapshot = (SecondaryStateSnapshot) matched.getValue();
            Double shownCost = parseUpgradeCost(menu.getSlot(slotIndex).getItem());
            Long shownRounded = shownCost != null ? shownCost.longValue() : null;
            long latencyMs = nowMs - snapshot.getTimestamp();
            NebulaChatLogger.logText(
                LOG_TAG,
                "Slot " + slotIndex + " bought up to " + (long) snapshot.getAmount() + " (shows " + shownRounded + "), " + latencyMs + " ms after the click"
            );
            highestMatchedIndex = Math.max(highestMatchedIndex, matched.getIndex());
        }

        if (highestMatchedIndex >= 0) {
            int tickCount = MinecraftAccessor.getPlayer().tickCount;
            int answeredCount = highestMatchedIndex + 1;
            for (int i = 0; i < answeredCount; i++) {
                SecondaryStateSnapshot answered = (SecondaryStateSnapshot) ChocolateFactoryModule.pendingQueue.removeFirst();
                if (ChocolateFactoryModule.secondaryCount != tickCount && !answered.isSecondaryEnabled()) {
                    ChocolateFactoryModule.secondaryPendingQueue.addLast(
                        new StateSnapshot(answered.getAmount(), tickCount, nowMs)
                    );
                }
            }
            NebulaChatLogger.logText(
                LOG_TAG,
                answeredCount + " clicks answered, " + ChocolateFactoryModule.pendingQueue.size() + " pending, "
                    + ChocolateFactoryModule.secondaryPendingQueue.size() + " bought waiting for the chocolate refresh"
            );
        }
    }

    private static IndexedValue findLastMatchingPending(ChestMenu menu, int slotIndex) {
        IndexedValue lastMatch = null;
        for (Object item : CollectionsKt.withIndex(ChocolateFactoryModule.pendingQueue)) {
            IndexedValue indexed = (IndexedValue) item;
            SecondaryStateSnapshot snapshot = (SecondaryStateSnapshot) indexed.getValue();
            if (snapshot.getCount() == slotIndex && hasSlotCostAdvanced(snapshot, menu)) {
                lastMatch = indexed;
            }
        }
        return lastMatch;
    }

    private static void onCounterSlotUpdated(ChestMenu menu) {
        ItemStack counterStack = menu.getSlot(13).getItem();
        Double parsed = parseCurrentChocolate(counterStack);
        if (parsed == null) {
            return;
        }

        double currentVal = parsed;
        int tickCount = MinecraftAccessor.getPlayer().tickCount;
        long nowMs = System.currentTimeMillis();
        Double previousVal = ChocolateFactoryModule.amount;
        long previousTimestamp = ChocolateFactoryModule.secondaryTimestamp;
        ChocolateFactoryModule.amount = currentVal;
        ChocolateFactoryModule.secondaryTimestamp = nowMs;

        boolean dropped = previousVal != null && currentVal < previousVal;
        if (dropped) {
            ChocolateFactoryModule.secondaryCount = tickCount;
        }

        int releaseCount = countReleasableSnapshots(dropped, tickCount);
        double releasedAmount = 0.0;
        for (int i = 0; i < releaseCount; i++) {
            releasedAmount += ((StateSnapshot) ChocolateFactoryModule.secondaryPendingQueue.removeFirst()).getAmount();
        }

        int countedPending = dropped
            ? markCountedPendingOnDrop(counterStack, previousVal, currentVal, nowMs - previousTimestamp, releasedAmount)
            : 0;

        if (releaseCount != 0 || dropped || !ChocolateFactoryModule.pendingQueue.isEmpty()) {
            String dropSuffix = dropped ? " (dropped)" : "";
            NebulaChatLogger.logText(
                LOG_TAG,
                "Chocolate shown " + (long) currentVal + dropSuffix + ", " + releaseCount + " bought released, "
                    + countedPending + " pending counted, " + ChocolateFactoryModule.secondaryPendingQueue.size() + " still reserved"
            );
        }
    }

    private static int countReleasableSnapshots(boolean dropped, int tickCount) {
        int count = 0;
        for (Object item : ChocolateFactoryModule.secondaryPendingQueue) {
            StateSnapshot snapshot = (StateSnapshot) item;
            if (dropped || snapshot.getCount() < tickCount) {
                count++;
            }
        }
        return count;
    }

    private static int markCountedPendingOnDrop(
        ItemStack counterStack,
        double previousVal,
        double currentVal,
        long elapsedMs,
        double releasedAmount
    ) {
        Double prod = parseProductionRate(counterStack);
        double prodRate = prod != null ? prod : 0.0;
        double remainingDrop = (previousVal + prodRate * (double) elapsedMs / 1000.0 - currentVal) - releasedAmount;
        double tolerance = prodRate * 0.5;
        int counted = 0;

        for (Object item : ChocolateFactoryModule.pendingQueue) {
            SecondaryStateSnapshot snapshot = (SecondaryStateSnapshot) item;
            if (snapshot.isSecondaryEnabled()) {
                continue;
            }
            if (snapshot.getAmount() > remainingDrop + tolerance) {
                break;
            }
            snapshot.setSecondaryEnabled(true);
            remainingDrop -= snapshot.getAmount();
            counted++;
        }
        return counted;
    }

    private static void clickUpgradeSlot(ChestMenu menu, int slotIndex, double cost, double shownChocolate, long nowMs) {
        double reserved = computeReservedChocolate();
        SkyBlockMenuHelper.INSTANCE.updateChestMenu(menu, slotIndex, 3, ContainerInput.CLONE);
        ChocolateFactoryModule.pendingQueue.addLast(
            new SecondaryStateSnapshot(slotIndex, cost, hasPendingClickForSlot(slotIndex), nowMs)
        );
        NebulaChatLogger.logText(
            LOG_TAG,
            "Upgrading slot " + slotIndex + " for " + (long) cost + " (chocolate " + (long) shownChocolate + ", "
                + (long) reserved + " reserved), " + ChocolateFactoryModule.pendingQueue.size() + " pending, state " + menu.getStateId()
        );
    }

    private static double computeReservedChocolate() {
        double pendingSum = 0.0;
        for (Object item : ChocolateFactoryModule.pendingQueue) {
            SecondaryStateSnapshot snapshot = (SecondaryStateSnapshot) item;
            if (!snapshot.isSecondaryEnabled()) {
                pendingSum += snapshot.getAmount();
            }
        }
        double boughtSum = 0.0;
        for (Object item : ChocolateFactoryModule.secondaryPendingQueue) {
            boughtSum += ((StateSnapshot) item).getAmount();
        }
        return boughtSum + boughtSum;
    }

    private static boolean hasPendingClickForSlot(int slotIndex) {
        for (Object item : ChocolateFactoryModule.pendingQueue) {
            if (((SecondaryStateSnapshot) item).getCount() == slotIndex) {
                return true;
            }
        }
        return false;
    }

    private static double resolveNextSlotCost(int slotIndex, double currentDisplayedCost) {
        ListIterator iterator = ChocolateFactoryModule.pendingQueue.listIterator(ChocolateFactoryModule.pendingQueue.size());
        while (iterator.hasPrevious()) {
            SecondaryStateSnapshot snapshot = (SecondaryStateSnapshot) iterator.previous();
            if (snapshot.getCount() == slotIndex) {
                return snapshot.getAmount() * 1.05;
            }
        }
        return currentDisplayedCost;
    }

    private static boolean hasSlotCostAdvanced(SecondaryStateSnapshot snapshot, ChestMenu menu) {
        Double currentCost = parseUpgradeCost(menu.getSlot(snapshot.getCount()).getItem());
        if (currentCost == null) {
            return true;
        }
        double cost = currentCost;
        return !snapshot.isEnabled() ? cost != snapshot.getAmount() : cost >= snapshot.getAmount() * Math.sqrt(1.05);
    }

    private static List<String> parseLoreParagraphs(ItemStack stack) {
        Iterable rawLines = SkyBlockItemUtils.resolveItems(stack);
        List<String> stripped = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(rawLines, 10));
        for (Object item : rawLines) {
            stripped.add(NebulaRuntime.parseTextSecondary((String) item));
        }

        List<String> paragraphs = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String line : stripped) {
            if (line.isEmpty()) {
                paragraphs.add(StringsKt.trim(current.toString()).toString());
                current.setLength(0);
            } else {
                current.append(line).append(' ');
            }
        }
        if (current.length() > 0) {
            paragraphs.add(StringsKt.trim(current.toString()).toString());
        }
        return paragraphs;
    }

    private static Double parseCurrentChocolate(ItemStack stack) {
        String raw = StringsKt.removeSuffix(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()), " Chocolate");
        return StringsKt.toDoubleOrNull(raw.replace(",", ""));
    }

    private static Double parseProductionRate(ItemStack stack) {
        for (String paragraph : parseLoreParagraphs(stack)) {
            String withoutBounds = StringsKt.removeSuffix(StringsKt.removePrefix(paragraph, "Chocolate Production"), "per second");
            Double parsed = StringsKt.toDoubleOrNull(StringsKt.trim(withoutBounds).toString().replace(",", ""));
            if (parsed != null) {
                return parsed;
            }
        }
        return null;
    }

    private static Double parseUpgradeCost(ItemStack stack) {
        for (String paragraph : parseLoreParagraphs(stack)) {
            if (!paragraph.startsWith("Cost ")) {
                continue;
            }
            String cleaned = StringsKt.removeSuffix(StringsKt.removePrefix(paragraph, "Cost "), " Chocolate").replace(",", "");
            Double parsed = StringsKt.toDoubleOrNull(cleaned);
            if (parsed != null) {
                return parsed;
            }
        }
        return null;
    }
}
