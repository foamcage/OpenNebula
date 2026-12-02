package zip.nebula.client.feature.combat;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.text.MatchResult;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.combat.core.LushlilacItemType;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class LushlilacEffectsParser {
    private LushlilacEffectsParser() {
    }

    public static List<String> readTabSaltLines() {
        List<String> strippedLines = TabListManager.INSTANCE.getStrippedLines();
        int saltsHeaderIdx = -1;
        for (int i = 0; i < strippedLines.size(); i++) {
            if (Objects.equals(StringsKt.trim(strippedLines.get(i)).toString(), "Salts:")) {
                saltsHeaderIdx = i;
                break;
            }
        }
        if (saltsHeaderIdx == -1) {
            return null;
        }
        List<String> result = new ArrayList<>();
        for (String line : CollectionsKt.drop(strippedLines, saltsHeaderIdx + 1)) {
            if (StringsKt.isBlank(line) || !line.startsWith(" ")) {
                break;
            }
            result.add(line);
        }
        return result;
    }

    public static boolean refreshFromTabList() {
        List<String> lines = readTabSaltLines();
        if (lines == null) {
            return false;
        }
        long maxDuration = Long.MIN_VALUE;
        boolean found = false;
        for (String rawLine : lines) {
            MatchResult match = LushlilacBuffTask.YDHMS_PATTERN.matchEntire(StringsKt.trim(rawLine).toString());
            if (match == null) {
                continue;
            }
            String saltName = (String) match.getGroupValues().get(1);
            if (!matchesAnySaltName(saltName)) {
                continue;
            }
            long duration = parseYdhmsDuration((String) match.getGroupValues().get(2));
            if (!found || KotlinStdlib.durationCompare(duration, maxDuration) > 0) {
                maxDuration = duration;
                found = true;
            }
        }
        LushlilacBuffTask.instant = found
            ? KotlinStdlib.instantPlus(System.INSTANCE.now(), maxDuration)
            : Instant.Companion.getDISTANT_PAST();
        return true;
    }

    private static boolean matchesAnySaltName(String name) {
        for (LushlilacItemType itemType : LushlilacItemType.values()) {
            if (Objects.equals(itemType.getText(), name)) {
                return true;
            }
        }
        return false;
    }

    public static long parseYdhmsDuration(String input) {
        Sequence<?> matches = KotlinReflectBridge.Regex_findAll$default(LushlilacBuffTask.ALT_YDHMS_PATTERN, input, 0, 2, null);
        long total = KotlinStdlib.durationZero();
        for (Object obj : KotlinResultUtils.iterable(matches)) {
            MatchResult match = (MatchResult) obj;
            long amount = Long.parseLong((String) match.getGroupValues().get(1));
            String unit = (String) match.getGroupValues().get(2);
            long part = switch (unit) {
                case "y" -> DurationKt.toDuration(amount * 365L, DurationUnit.DAYS);
                case "d" -> DurationKt.toDuration(amount, DurationUnit.DAYS);
                case "h" -> DurationKt.toDuration(amount, DurationUnit.HOURS);
                case "m" -> DurationKt.toDuration(amount, DurationUnit.MINUTES);
                default -> DurationKt.toDuration(amount, DurationUnit.SECONDS);
            };
            total = KotlinStdlib.durationPlus(total, part);
        }
        return total;
    }

    public static long parseColonDuration(String input) {
        long totalSeconds = 0L;
        for (String token : KotlinStdlib.splitStrings(input, new String[] { ":" }, false, 0, 6)) {
            totalSeconds = totalSeconds * 60L + Long.parseLong(token);
        }
        return DurationKt.toDuration(totalSeconds, DurationUnit.SECONDS);
    }

    public static void readOpenEffectsMenu(LushlilacBuffTask task) {
        String title = NebulaRuntime.parseTextSecondary(SkyBlockMenuHelper.INSTANCE.getText());
        List<ItemStack> nonEmpty = new ArrayList<>();
        for (Object obj : SkyBlockMenuHelper.INSTANCE.getItems()) {
            ItemStack stack = (ItemStack) obj;
            if (!stack.isEmpty()) {
                nonEmpty.add(stack);
            }
        }
        String summary = CollectionsKt.joinToString(
            nonEmpty,
            ", ",
            "",
            "",
            -1,
            "...",
            (Function1) stack -> NebulaRuntime.parseTextSecondary(((ItemStack) stack).getHoverName().getString())
        );
        NebulaChatLogger.logText("Auto Salt", title + ": " + summary);
        ItemStack saltItem = findLushlilacEffectStack(nonEmpty);
        if (saltItem != null) {
            applyEffectsMenuSaltItem(task, saltItem);
            return;
        }
        Integer nextPageSlot = SkyBlockMenuHelper.INSTANCE.resolveCountAuxiliary(new String[] { "Next Page" });
        if (nextPageSlot != null) {
            SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, nextPageSlot, ClickAction.PRIMARY, null, 4, null);
            task.transitionDirection(LushlilacBuffTask.Direction.OPEN_EFFECTS);
            return;
        }
        NebulaChatLogger.logText("Auto Salt", "No salt active");
        LushlilacBuffTask.instant = Instant.Companion.getDISTANT_PAST();
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        task.transitionDirection(LushlilacBuffTask.Direction.SUPPLY);
    }

    private static ItemStack findLushlilacEffectStack(List<ItemStack> stacks) {
        for (ItemStack stack : stacks) {
            String hover = NebulaRuntime.parseTextSecondary(stack.getHoverName().getString());
            if (hover.contains("Lushlilac")) {
                return stack;
            }
        }
        return null;
    }

    private static void applyEffectsMenuSaltItem(LushlilacBuffTask task, ItemStack saltItem) {
        String hover = NebulaRuntime.parseTextSecondary(saltItem.getHoverName().getString());
        Long parsedDuration = null;
        for (Object loreObj : SkyBlockItemUtils.resolveItems(saltItem)) {
            String loreLine = NebulaRuntime.parseTextSecondary((String) loreObj);
            MatchResult match = KotlinStringUtils.regexFind(LushlilacBuffTask.REMAINING_PATTERN, loreLine);
            if (match != null) {
                parsedDuration = parseColonDuration((String) match.getGroupValues().get(1));
                break;
            }
        }
        LushlilacBuffTask.instant = parsedDuration != null
            ? KotlinStdlib.instantPlus(System.INSTANCE.now(), parsedDuration)
            : Instant.Companion.getDISTANT_PAST();
        long remainingMinutes = KotlinReflectBridge.Duration_getInWholeMinutes_impl(task.remainingSaltDuration());
        NebulaChatLogger.logText("Auto Salt", hover + " for " + remainingMinutes + " more minutes");
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        task.transitionDirection(LushlilacBuffTask.Direction.SUPPLY);
    }
}
