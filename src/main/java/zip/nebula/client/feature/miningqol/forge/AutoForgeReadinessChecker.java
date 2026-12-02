package zip.nebula.client.feature.miningqol.forge;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.MapsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarInstantSeller;
import zip.nebula.client.feature.misc.general.AutoSellFeature;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.menu.TradesMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.wardrobe.LoadoutSwapperTask;
import zip.nebula.client.skyblock.wardrobe.WardrobeSwapperTask;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

final class AutoForgeReadinessChecker {

    private static final long MACRO_WARMUP_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);

    private AutoForgeReadinessChecker() {
    }

    static long computeNextCheckMs(AutoForgeFeature self) {
        long nowMs = System.currentTimeMillis();
        Pair<?, ?> schedulePair = AutoForgeTasks.resolvePairValue(self, nowMs);
        long rawTargetMs = ((Number) schedulePair.component1()).longValue();
        String reason = (String) schedulePair.component2();
        long minCallSpacingMs = AutoForgeFeature.activeLastTimestamp
            + KotlinStdlib.durationInWholeMillis(AutoForgeFeature.SESSION_DURATION);
        long plannedMs = Math.max(rawTargetMs, Math.max(minCallSpacingMs, AutoForgeFeature.currentLastTimestamp));
        Pair<Long, String> currentSchedule = TuplesKt.to(plannedMs, reason);
        if (!Objects.equals(AutoForgeFeature.pairValue, currentSchedule)) {
            AutoForgeFeature.pairValue = currentSchedule;
            String prefix = formatCheckSchedulePrefix(self, plannedMs, nowMs);
            String backoffSuffix = formatBackoffSuffix(plannedMs, rawTargetMs, nowMs);
            NebulaChatLogger.logText("Auto Forge", prefix + ": " + reason + backoffSuffix);
        }
        return plannedMs;
    }

    private static String formatCheckSchedulePrefix(AutoForgeFeature self, long plannedMs, long nowMs) {
        if (plannedMs == Long.MAX_VALUE) {
            return "No check planned";
        }
        if (plannedMs <= nowMs) {
            return "Due now";
        }
        long waitDuration = DurationKt.toDuration(plannedMs - nowMs, DurationUnit.MILLISECONDS);
        return "Next check in " + self.formatTextAlt(waitDuration);
    }

    private static String formatBackoffSuffix(long plannedMs, long rawTargetMs, long nowMs) {
        if (plannedMs <= nowMs || plannedMs == rawTargetMs) {
            return "";
        }
        if (plannedMs == AutoForgeFeature.currentLastTimestamp) {
            return ", held by the give-up backoff";
        }
        return ", held by the 2 minute call spacing";
    }

    static String evaluateWaitReason() {
        if (!AutoForgeFeature.cachedActive && AutoForgeFeature.activeLabel != null) {
            return AutoForgeFeature.activeLabel;
        }
        SkyBlockProfileTracker profileTracker = SkyBlockProfileTracker.INSTANCE;
        if (!profileTracker.isSecondaryActive() || !profileTracker.isAltActive() || !profileTracker.isFallbackActive()) {
            return "SkyBlock not loaded";
        }
        if (profileTracker.getEXTENDED_TEXT().isEmpty()) {
            return "Profile ID not known yet";
        }
        if (!CooldownTimer.hasElapsedWithDefaults(AutoForgeFeature.activeTimeoutTimer, false, 1, null)) {
            return "world changed less than 20s ago";
        }
        if (AutoForgeFeature.TRACKED_SET.contains(profileTracker.getEntry())) {
            return "in " + profileTracker.getEntry().getSecondaryText();
        }
        if (!profileTracker.isExtendedActive()) {
            return "no Cookie Buff";
        }
        if (SkyBlockMenuHelper.INSTANCE.resolveCount("ABIPHONE", true) == 0) {
            return "no Abiphone in the inventory";
        }
        if (MinecraftAccessor.getPlayer().containerMenu != MinecraftAccessor.getPlayer().inventoryMenu) {
            return "a menu is open";
        }
        if (isConflictingServiceRunning()) {
            return "another service is running";
        }
        return evaluateMacroState();
    }

    private static boolean isConflictingServiceRunning() {
        return AutoSellFeature.INSTANCE.isActive()
            || BazaarAutomationManager.INSTANCE.isRunning()
            || BazaarInstantSeller.INSTANCE.isRunning()
            || TradesMenuHelper.INSTANCE.isRunning()
            || WardrobeSwapperTask.INSTANCE.isRunning()
            || LoadoutSwapperTask.INSTANCE.isRunning();
    }

    private static String evaluateMacroState() {
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro == null) {
            return AutoForgeFeature.cachedActive ? null : "no macro running";
        }
        if (!activeMacro.shouldReturnBack() || activeMacro.isPaused() || activeMacro.isTravelling()) {
            return activeMacro.getMacroName() + " can't be paused now";
        }
        if (!AutoForgeFeature.cachedActive
            && KotlinStdlib.durationCompare(MacroLifecycleManager.INSTANCE.getTimestamp(), MACRO_WARMUP_DURATION) < 0) {
            return activeMacro.getMacroName() + " started less than 5s ago";
        }
        return null;
    }

    static String formatSlotState(AutoForgeFeature self, ForgeSlot forgeSlot, long nowMs) {
        return switch (forgeSlot.getState()) {
            case IDLE -> "idle";
            case UNAVAILABLE -> "unavailable";
            case FINISHED -> formatRecipeName(forgeSlot.getItem()) + " finished";
            case RUNNING -> {
                long remainingDuration = DurationKt.toDuration(forgeSlot.getEndsAt() - nowMs, DurationUnit.MILLISECONDS);
                yield formatRecipeName(forgeSlot.getItem()) + " ends in " + self.formatTextAlt(remainingDuration);
            }
            default -> throw new NoWhenBranchMatchedException();
        };
    }

    static String formatRecipeName(String recipeId) {
        ForgeRecipe resolved = ForgeRecipeCatalog.INSTANCE.resolveForgeRecipe(recipeId);
        if (resolved != null && resolved.getActiveLabel() != null) {
            return resolved.getActiveLabel();
        }
        return recipeId != null ? recipeId : "";
    }

    static String formatSlotList(List<?> slots) {
        String prefix = slots.size() == 1 ? "slot " : "slots ";
        String joined = KotlinStdlib.joinToString(
            slots,
            null,
            null,
            null,
            0,
            null,
            number -> String.valueOf(KotlinReflectBridge.unboxInt(number) + 1),
            31
        );
        return prefix + joined;
    }

    static CharSequence formatIndexedSlot(AutoForgeFeature self, long nowMs, IndexedValue<?> indexed) {
        return (indexed.getIndex() + 1) + " " + formatSlotState(self, (ForgeSlot) indexed.getValue(), nowMs);
    }

    static CharSequence formatSkippedSlot(int slotIndex) {
        AutoForgeFeature.RecipeProfitEntry entry = (AutoForgeFeature.RecipeProfitEntry)
            MapsKt.getValue(AutoForgeFeature.ACTIVE_ENTRIES_BY_KEY, slotIndex);
        return "slot " + (slotIndex + 1) + " skipped for " + entry.getLabel();
    }

    static CharSequence formatRunningSlot(List<?> slots, int slotIndex) {
        ForgeSlot slot = (ForgeSlot) slots.get(slotIndex);
        return "slot " + (slotIndex + 1) + " " + formatRecipeName(slot.getItem());
    }

    static CharSequence formatStartedEntry(Map.Entry<?, ?> entry) {
        ForgeRecipe recipe = (ForgeRecipe) entry.getKey();
        List<?> slotIndices = (List<?>) entry.getValue();
        return recipe.getActiveLabel() + " in " + formatSlotList(slotIndices);
    }

    static String formatWorthSuffix(ForgeRecipe recipe, int count) {
        if (count == 1) {
            return recipe.getActiveLabel() + " is worth";
        }
        return count + " " + recipe.getActiveLabel() + " are worth";
    }

    static String capitalizeFirst(String text) {
        if (text.isEmpty()) {
            return text;
        }
        return String.valueOf(text.charAt(0)).toUpperCase(Locale.ROOT) + text.substring(1);
    }

    static String formatSessionSummary() {
        return "claimed " + AutoForgeFeature.activeCounter
            + ", started " + AutoForgeFeature.ITEMS.size()
            + ", skipped " + AutoForgeFeature.ACTIVE_ITEMS.size();
    }

    static String formatBoughtListSummary(List<?> items) {
        String head = KotlinStdlib.joinToString(CollectionsKt.dropLast(items, 1), null, null, null, 0, null, null, 63);
        Object tail = CollectionsKt.last(items);
        if (head.isEmpty()) {
            return (String) tail;
        }
        return head + " and " + tail;
    }
}
