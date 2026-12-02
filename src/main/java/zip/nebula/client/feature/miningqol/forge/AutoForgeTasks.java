package zip.nebula.client.feature.miningqol.forge;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.sequences.Sequence;
import kotlin.text.MatchResult;
import kotlin.text.StringsKt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.mining.commissions.ForgeState;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.item.SkyblockItemIdResolver;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.text.NebulaChatLogger;

final class AutoForgeTasks {

    private static final long BATCH_WINDOW_MS = 30000L;

    private AutoForgeTasks() {
    }

    static Pair<Long, String> resolvePairValue(AutoForgeFeature self, long nowMs) {
        ForgeState forgeState = ForgeStateStorage.INSTANCE.getForgeState();
        if (forgeState == null || forgeState.getSlots() == null) {
            return TuplesKt.to(0L, "forge state unknown for this profile");
        }
        List<ForgeSlot> slots = forgeState.getSlots();
        List<Integer> runningSlots = collectSlotsByState(slots, ForgeSlotState.RUNNING);
        List<Integer> finishedSlots = collectSlotsByState(slots, ForgeSlotState.FINISHED);
        List<Integer> configuredIdleSlots = collectConfiguredIdleSlots(self, slots);
        List<Integer> backoffIdleSlots = new ArrayList<>();
        List<Integer> readyIdleSlots = new ArrayList<>();
        for (int slotIdx : configuredIdleSlots) {
            if (self.getSlotRetryTimestamp(slotIdx) > nowMs) {
                backoffIdleSlots.add(slotIdx);
            } else {
                readyIdleSlots.add(slotIdx);
            }
        }
        Pair<Long, String> immediateCheck = checkImmediateSlotTriggers(self, runningSlots, finishedSlots, readyIdleSlots);
        if (immediateCheck != null) {
            return immediateCheck;
        }
        return computeFutureCheckSchedule(self, slots, runningSlots, backoffIdleSlots);
    }

    private static List<Integer> collectSlotsByState(List<ForgeSlot> slots, ForgeSlotState state) {
        List<Integer> matching = new ArrayList<>();
        for (int idx = 0; idx < slots.size(); idx++) {
            if (slots.get(idx).getState() == state) {
                matching.add(idx);
            }
        }
        return matching;
    }

    private static List<Integer> collectConfiguredIdleSlots(AutoForgeFeature self, List<ForgeSlot> slots) {
        List<Integer> configured = new ArrayList<>();
        for (int idx : collectSlotsByState(slots, ForgeSlotState.IDLE)) {
            if (self.resolveForgeRecipe(idx) != null) {
                configured.add(idx);
            }
        }
        return configured;
    }

    private static Pair<Long, String> checkImmediateSlotTriggers(
        AutoForgeFeature self,
        List<Integer> runningSlots,
        List<Integer> finishedSlots,
        List<Integer> readyIdleSlots
    ) {
        Set<Integer> tabReadyNumbers = collectReadyTabSlotNumbers();
        List<Integer> earlyReadySlots = new ArrayList<>();
        for (int slotIdx : runningSlots) {
            if (tabReadyNumbers.contains(slotIdx + 1)) {
                earlyReadySlots.add(slotIdx);
            }
        }
        if (!earlyReadySlots.isEmpty()) {
            return TuplesKt.to(0L, "tab shows " + AutoForgeReadinessChecker.formatSlotList(earlyReadySlots) + " Ready! before the expected end");
        }
        if (!finishedSlots.isEmpty() && self.hasFreeInventorySlot()) {
            return TuplesKt.to(0L, "finished in " + AutoForgeReadinessChecker.formatSlotList(finishedSlots));
        }
        if (!readyIdleSlots.isEmpty()) {
            return TuplesKt.to(0L, AutoForgeReadinessChecker.formatSlotList(readyIdleSlots) + " idle with an item to start");
        }
        return null;
    }

    private static Pair<Long, String> computeFutureCheckSchedule(
        AutoForgeFeature self,
        List<ForgeSlot> slots,
        List<Integer> runningSlots,
        List<Integer> backoffIdleSlots
    ) {
        long earliestEndMs = findMinRunningEndMs(slots, runningSlots);
        List<Integer> batchedRunningSlots = new ArrayList<>();
        long batchedEndMs = Long.MAX_VALUE;
        for (int slotIdx : runningSlots) {
            long endsAt = slots.get(slotIdx).getEndsAt();
            if (endsAt <= earliestEndMs + BATCH_WINDOW_MS) {
                batchedRunningSlots.add(slotIdx);
                batchedEndMs = batchedEndMs == Long.MAX_VALUE ? endsAt : Math.max(batchedEndMs, endsAt);
            }
        }
        long earliestRetryMs = findMinRetryMs(self, backoffIdleSlots);
        if (earliestRetryMs < batchedEndMs) {
            String retrySummary = KotlinStdlib.joinToString(
                backoffIdleSlots,
                null,
                null,
                null,
                0,
                null,
                number -> AutoForgeReadinessChecker.formatSkippedSlot(KotlinReflectBridge.unboxInt(number)),
                31
            );
            return TuplesKt.to(earliestRetryMs, "retrying " + retrySummary);
        }
        if (batchedRunningSlots.isEmpty()) {
            return TuplesKt.to(batchedEndMs, "nothing running");
        }
        String endingSummary = KotlinStdlib.joinToString(
            batchedRunningSlots,
            null,
            null,
            null,
            0,
            null,
            number -> AutoForgeReadinessChecker.formatRunningSlot(slots, KotlinReflectBridge.unboxInt(number)),
            31
        );
        return TuplesKt.to(batchedEndMs, endingSummary + " ending");
    }

    private static long findMinRunningEndMs(List<ForgeSlot> slots, List<Integer> runningSlots) {
        long minMs = Long.MAX_VALUE;
        for (int slotIdx : runningSlots) {
            minMs = Math.min(minMs, slots.get(slotIdx).getEndsAt());
        }
        return minMs;
    }

    private static long findMinRetryMs(AutoForgeFeature self, List<Integer> backoffIdleSlots) {
        long minMs = Long.MAX_VALUE;
        for (int slotIdx : backoffIdleSlots) {
            minMs = Math.min(minMs, self.getSlotRetryTimestamp(slotIdx));
        }
        return minMs;
    }

    static Set<Integer> collectReadyTabSlotNumbers() {
        List<String> trimmedLines = new ArrayList<>();
        for (Object item : TabListManager.INSTANCE.getStrippedLines()) {
            trimmedLines.add(StringsKt.trim((String) item).toString());
        }
        int headerIndex = findForgesHeaderIndex(trimmedLines);
        if (headerIndex < 0) {
            return Set.of();
        }
        Set<Integer> readySlots = new LinkedHashSet<>();
        for (int idx = headerIndex + 1; idx < trimmedLines.size(); idx++) {
            String line = trimmedLines.get(idx);
            if (line.isEmpty()) {
                break;
            }
            MatchResult match = AutoForgeFeature.NUMERIC_REGEX.matchEntire(line);
            if (match != null && match.getGroupValues().size() > 1) {
                readySlots.add(Integer.parseInt(match.getGroupValues().get(1)));
            }
        }
        return readySlots;
    }

    private static int findForgesHeaderIndex(List<String> lines) {
        for (int idx = 0; idx < lines.size(); idx++) {
            if (lines.get(idx).contains("Forges:")) {
                return idx;
            }
        }
        return -1;
    }

    static ForgeSlot resolveForgeSlot(ItemStack stack, long nowMs) {
        if (stack == null || stack.isEmpty()) {
            return new ForgeSlot(ForgeSlotState.UNAVAILABLE);
        }
        List<String> loreLines = new ArrayList<>();
        for (Object rawLine : SkyBlockItemUtils.resolveItems(stack)) {
            loreLines.add(NebulaRuntime.parseTextSecondary((String) rawLine));
        }
        if (stack.is(Items.FURNACE) && loreLines.contains("Click to select a process!")) {
            return new ForgeSlot(ForgeSlotState.IDLE);
        }
        String remainingText = extractTimeRemainingText(loreLines);
        String itemId = SkyblockItemIdResolver.INSTANCE.resolveItemId(stack);
        if (remainingText == null || itemId == null) {
            return new ForgeSlot(ForgeSlotState.UNAVAILABLE);
        }
        if (Objects.equals(remainingText, "Completed!")) {
            return new ForgeSlot(ForgeSlotState.FINISHED, itemId);
        }
        long remainingSeconds = parseDurationSeconds(remainingText);
        return new ForgeSlot(ForgeSlotState.RUNNING, itemId, nowMs + remainingSeconds * 1000L);
    }

    private static String extractTimeRemainingText(List<String> loreLines) {
        for (String line : loreLines) {
            String stripped = StringsKt.removePrefix(line, "Time Remaining: ");
            if (!Objects.equals(stripped, line)) {
                return stripped;
            }
        }
        return null;
    }

    private static long parseDurationSeconds(String remainingText) {
        Sequence<?> matches = KotlinReflectBridge.Regex_findAll$default(
            AutoForgeFeature.ACTIVE_DURATION_SECONDS_REGEX,
            remainingText,
            0,
            2,
            null
        );
        long totalSeconds = 0L;
        for (Object rawMatch : KotlinResultUtils.iterable(matches)) {
            MatchResult match = (MatchResult) rawMatch;
            long amount = Long.parseLong(match.getGroupValues().get(1));
            String unit = match.getGroupValues().get(2);
            long unitSeconds = switch (unit) {
                case "d" -> 86400L;
                case "h" -> 3600L;
                case "m" -> 60L;
                default -> 1L;
            };
            totalSeconds += amount * unitSeconds;
        }
        return totalSeconds;
    }

    static void handleTextAlt(AutoForgeFeature self, String summaryReason, boolean closeMenu) {
        AutoForgeFeature.active = false;
        if (AutoForgeFeature.bazaarTarget != null) {
            self.stopActiveBazaarTask();
        }
        AutoForgeFeature.recipeCraftPlan = null;
        AutoForgeFeature.queue.clear();
        if (closeMenu) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        }
        String elapsed = self.formatSecondsTenths(KotlinStdlib.valueTimeMarkElapsedNow(AutoForgeFeature.lastTimestamp));
        NebulaChatLogger.logText("Auto Forge", "Finished after " + elapsed + ": " + summaryReason);
        announceStartedItems();
        announceSkippedItems(self);
        MacroBase pausedMacro = AutoForgeFeature.statusTracker;
        AutoForgeFeature.statusTracker = null;
        if (pausedMacro != null && MacroLifecycleManager.INSTANCE.getActiveMacro() == pausedMacro) {
            pausedMacro.unpause(MacroInterruptType.AUTO_FORGE);
        }
    }

    private static void announceStartedItems() {
        if (AutoForgeFeature.ITEMS.isEmpty()) {
            return;
        }
        Map<ForgeRecipe, List<Integer>> startedByRecipe = new LinkedHashMap<>();
        for (Object item : AutoForgeFeature.ITEMS) {
            Pair<?, ?> pair = (Pair<?, ?>) item;
            ForgeRecipe recipe = (ForgeRecipe) pair.getSecond();
            startedByRecipe.computeIfAbsent(recipe, ignored -> new ArrayList<>())
                .add(((Number) pair.getFirst()).intValue());
        }
        String joined = KotlinStringUtils.joinToString(
            startedByRecipe.entrySet(),
            " and ",
            entry -> AutoForgeReadinessChecker.formatStartedEntry((Map.Entry<?, ?>) entry)
        );
        NebulaChatLogger.processText("Auto Forge", "Started " + joined + ".");
    }

    private static void announceSkippedItems(AutoForgeFeature self) {
        Map<Pair<ForgeRecipe, String>, List<Integer>> skippedByRecipeAndReason = new LinkedHashMap<>();
        for (Object item : AutoForgeFeature.ACTIVE_ITEMS) {
            Pair<?, ?> pair = (Pair<?, ?>) item;
            AutoForgeFeature.RecipeProfitEntry profitEntry = (AutoForgeFeature.RecipeProfitEntry) pair.getSecond();
            Pair<ForgeRecipe, String> key = TuplesKt.to(profitEntry.getForgeRecipe(), profitEntry.getLabel());
            skippedByRecipeAndReason.computeIfAbsent(key, ignored -> new ArrayList<>())
                .add(((Number) pair.getFirst()).intValue());
        }
        for (Map.Entry<Pair<ForgeRecipe, String>, List<Integer>> entry : skippedByRecipeAndReason.entrySet()) {
            ForgeRecipe recipe = entry.getKey().component1();
            String reason = entry.getKey().component2();
            List<Integer> slots = entry.getValue();
            String emptyPhrase = AutoForgeReadinessChecker.formatSlotList(slots) + " " + (slots.size() == 1 ? "stays" : "stay") + " empty";
            String notification = Objects.equals(reason, "missing materials")
                ? "Not enough materials for " + recipe.getActiveLabel() + ", " + emptyPhrase + "."
                : recipe.getActiveLabel() + " isn't unlocked or wasn't found in the forge, " + emptyPhrase + ".";
            self.recordOnceNotification("recipe/" + recipe.getLabel(), notification);
        }
    }
}
