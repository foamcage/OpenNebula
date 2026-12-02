package zip.nebula.client.feature.mining.block;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.text.MatchResult;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.network.chat.Component;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.feature.mining.MithrilGourmandHandler;
import zip.nebula.client.feature.mining.commissions.DwarvenMineLocations;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class GourmandEventParser {

    private static final String LEAVING_ONE_MIN =
        "Don Expresso is leaving in 1 minute! Make sure to feed him everything you have before he leaves!";
    private static final String LEAVING_TWENTY_SEC =
        "Don Expresso is leaving in 20 seconds! Make sure to feed him everything you have before he leaves!";

    private GourmandEventParser() {
    }

    public static void markEventEnded() {
        MithrilGourmandHandler.label = null;
        MithrilGourmandHandler.enabled = true;
    }

    public static void onReceiveChat(ChatEvent.Receive receive) {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.DWARVEN_MINES) {
            return;
        }
        String text = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (text.contains(":")) {
            return;
        }
        MatchResult startMatch = KotlinStringUtils.regexFind(MithrilGourmandHandler.MATCH_PATTERN_PRIMARY, text);
        if (startMatch != null) {
            String rawZone = (String) startMatch.getGroupValues().get(1);
            String resolvedZone = resolveKnownDwarvenArea(rawZone);
            if (resolvedZone != null) {
                activateZone(resolvedZone);
            } else {
                MithrilGourmandHandler.label = null;
                NebulaChatLogger.logText("Auto Gourmand", "Mithril Gourmand started in unknown zone \"" + rawZone + "\"");
            }
            return;
        }
        if (MithrilGourmandHandler.label == null) {
            return;
        }
        Integer remainingSeconds = parseLeavingCountdownSeconds(text);
        if (remainingSeconds != null) {
            updateRemainingSeconds(remainingSeconds.intValue());
        } else if (MithrilGourmandHandler.MATCH_PATTERN_SECONDARY.containsMatchIn(text)) {
            markEventEnded();
        }
    }

    public static void pollEventStatus() {
        MatchResult bossMatch = findActiveBossBarMatch();
        refreshTabListStatus();
        if (bossMatch == null && CooldownTimer.hasElapsedWithDefaults(MithrilGourmandHandler.context, false, 1, null)) {
            if (MithrilGourmandHandler.label != null) {
                markEventEnded();
            }
            if (!MithrilGourmandHandler.enabledPrimary) {
                MithrilGourmandHandler.enabled = false;
            }
        }
        if (MithrilGourmandHandler.enabled || (bossMatch == null && !MithrilGourmandHandler.enabledPrimary)) {
            return;
        }
        if (MithrilGourmandHandler.label == null) {
            String rawZone = extractBossOrTabZone(bossMatch);
            String resolvedZone = rawZone != null ? resolveKnownDwarvenArea(rawZone) : null;
            if (resolvedZone == null) {
                return;
            }
            activateZone(resolvedZone);
        }
        if (bossMatch != null) {
            int mins = Integer.parseInt((String) bossMatch.getGroupValues().get(2));
            int secs = Integer.parseInt((String) bossMatch.getGroupValues().get(3));
            updateRemainingSeconds(mins * 60 + secs);
        }
    }

    private static MatchResult findActiveBossBarMatch() {
        for (Object item : MithrilGourmandHandler.GourmandProgressTracker.INSTANCE.getItems()) {
            Component component = (Component) item;
            String clean = StringsKt.trim(NebulaRuntime.parseTextSecondary(component.getString())).toString();
            MatchResult match = MithrilGourmandHandler.MATCH_PATTERN.matchEntire(clean);
            if (match != null) {
                return match;
            }
        }
        return null;
    }

    private static void refreshTabListStatus() {
        List<?> secondaryItems = TabListStateTracker.INSTANCE.getSecondaryItems();
        if (MithrilGourmandHandler.itemsPrimary == secondaryItems) {
            return;
        }
        MithrilGourmandHandler.itemsPrimary = secondaryItems;
        Collection<String> cleanedLines = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(secondaryItems, 10));
        for (Object item : secondaryItems) {
            cleanedLines.add(StringsKt.trim(NebulaRuntime.parseTextPrimary((String) item)).toString());
        }
        boolean eventActive = false;
        String detectedZone = null;
        for (String line : cleanedLines) {
            if (!eventActive && StringsKt.equals(line, "Event: MITHRIL GOURMAND", true)) {
                eventActive = true;
            }
            if (detectedZone == null && line.startsWith("Zone: ")) {
                detectedZone = StringsKt.removePrefix(line, "Zone: ");
            }
        }
        MithrilGourmandHandler.enabledPrimary = eventActive;
        MithrilGourmandHandler.labelPrimary = detectedZone;
    }

    private static String extractBossOrTabZone(MatchResult bossMatch) {
        if (bossMatch != null) {
            List<String> groups = bossMatch.getGroupValues();
            if (groups != null && groups.get(1) != null) {
                return groups.get(1);
            }
        }
        return MithrilGourmandHandler.labelPrimary;
    }

    public static String resolveKnownDwarvenArea(String text) {
        for (Object key : DwarvenMineLocations.getAREA_WAYPOINTS().keySet()) {
            String areaName = (String) key;
            if (StringsKt.contains(text, areaName, true)) {
                return areaName;
            }
        }
        return null;
    }

    public static void activateZone(String zone) {
        MithrilGourmandHandler.label = zone;
        MithrilGourmandHandler.enabled = false;
        MithrilGourmandHandler.ENABLED = false;
        MithrilGourmandHandler.ENABLED_PRIMARY = false;
        MithrilGourmandHandler.tickCounter = 0;
        MithrilGourmandHandler.context.reset();
    }

    public static void updateRemainingSeconds(int remainingSeconds) {
        MithrilGourmandHandler.context.rewindByDuration(DurationKt.toDuration(remainingSeconds, DurationUnit.SECONDS));
        if (remainingSeconds == 0) {
            markEventEnded();
        }
    }

    public static Integer parseLeavingCountdownSeconds(String message) {
        var iterator = StringsKt.lineSequence(message).iterator();
        while (iterator.hasNext()) {
            String line = StringsKt.removeSuffix(
                StringsKt.trim((String) iterator.next()).toString(),
                " [Teleport to Don Expresso]"
            );
            if (Objects.equals(line, LEAVING_ONE_MIN)) {
                return 60;
            }
            if (Objects.equals(line, LEAVING_TWENTY_SEC)) {
                return 20;
            }
        }
        return null;
    }
}
