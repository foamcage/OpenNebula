package zip.nebula.client.feature.qol.fairysoul;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.qol.fairysoul.FairySoulFoundStore.ApproachKind;
import zip.nebula.client.feature.qol.fairysoul.FairySoulFoundStore.SoulKey;
import zip.nebula.client.network.http.NativeHttpCacheClient;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.ScreenSyncTracker;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class FairySoulRouteHelper {
    private static final String[] TELEPORT_SWORD_IDS = new String[] {"ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END"};
    private static final Regex FAIRY_SOULS_LORE_PATTERN = new Regex("Fairy Souls: (\\d+)/(\\d+)");
    private static final int HOTBAR_SLOT_COUNT = 9;
    private static final int REQUIRED_BREAKING_POWER = 9;
    private static final double APPROACH_ARRIVAL_RADIUS = 0.5;
    private static final double DIRECT_SOUL_ARRIVAL_RADIUS = 2.5;
    private static final double SOUL_AIM_Y_OFFSET = 0.99;

    private FairySoulRouteHelper() {
    }

    public static NativeHttpCacheClient.FairySoulRouteRequest buildRouteRequest(
        boolean aotvAvailable,
        boolean etherwarpAvailable,
        boolean superboomAvailable,
        Set<String> completedGuideIslands
    ) {
        String currentIsland = SkyBlockProfileTracker.INSTANCE.getEntry().getText();
        int speed = ActionBarStatsParser.INSTANCE.getCount();
        int maxMana = ActionBarStatsParser.INSTANCE.getExtendedCount();
        int aotvCost = computeTeleportManaCost(aotvAvailable, true);
        int etherwarpCost = computeTeleportManaCost(etherwarpAvailable, false);
        int maxBreakingPower = computeMaxHotbarBreakingPower();
        List<String> completedList = CollectionsKt.toList(completedGuideIslands);
        Map<String, Set<Integer>> foundEntries = FairySoulFoundStore.INSTANCE.getEntries();
        Map<String, List<Integer>> collectedMap = new LinkedHashMap<>(MapsKt.mapCapacity(foundEntries.size()));
        for (Entry<String, Set<Integer>> entry : foundEntries.entrySet()) {
            collectedMap.put(entry.getKey(), CollectionsKt.toList(entry.getValue()));
        }
        return new NativeHttpCacheClient.FairySoulRouteRequest(
            currentIsland,
            speed,
            maxMana,
            aotvCost,
            etherwarpCost,
            superboomAvailable,
            maxBreakingPower,
            completedList,
            collectedMap
        );
    }

    public static int computeMaxHotbarBreakingPower() {
        int maxPower = 0;
        for (int slot = 0; slot < HOTBAR_SLOT_COUNT; slot++) {
            ItemStack item = MinecraftAccessor.getPlayer().getInventory().getItem(slot);
            int power = SkyBlockItemUtils.resolveCount(item);
            if (power > maxPower) {
                maxPower = power;
            }
        }
        return maxPower;
    }

    public static int computeTeleportManaCost(boolean travelModeEnabled, boolean aotvRightClick) {
        if (!travelModeEnabled) {
            return 0;
        }
        Integer slot = SkyBlockMenuHelper.INSTANCE.resolveCount(TELEPORT_SWORD_IDS);
        if (slot == null) {
            return 1;
        }
        ItemStack swordStack = MinecraftAccessor.getPlayer().getInventory().getItem(slot);
        Integer manaCost = SkyBlockItemUtils.resolveCount(swordStack, aotvRightClick);
        return RangesKt.coerceAtLeast(manaCost != null ? manaCost : 0, 1);
    }

    public static void warnMissingEquipment(
        String macroName,
        boolean hasAotv,
        boolean hasEtherwarp,
        boolean hasSuperboom
    ) {
        List<String> missing = CollectionsKt.listOfNotNull(
            new String[] {
                hasAotv ? null : "an AOTV",
                hasEtherwarp ? null : "an etherwarp item",
                hasSuperboom ? null : "Superboom TNT",
                computeMaxHotbarBreakingPower() >= REQUIRED_BREAKING_POWER ? null : "a Breaking Power 9 tool"
            }
        );
        if (!missing.isEmpty()) {
            String joined = CollectionsKt.joinToString(missing, ", ", "", "", -1, "...", null);
            NebulaChatLogger.processTextPrimary(
                macroName,
                "Some fairy souls need " + joined + ", and are skipped without them."
            );
        }
    }

    public static GuideParseOutcome parseFairySoulsGuide(
        ScreenSyncTracker.NamedEntry syncedScreen,
        Set<String> completedGuideIslands
    ) {
        List<String> newlyCompletedDisplayNames = new ArrayList<>();
        boolean anyIslandRecognized = false;
        for (Object itemObj : syncedScreen.getLookupMap().values()) {
            ItemStack stack = (ItemStack) itemObj;
            MatchResult match = findFairySoulsProgressLine(SkyBlockItemUtils.resolveItems(stack));
            if (match == null) {
                continue;
            }
            String displayName = StringsKt.trim(
                NebulaRuntime.parseTextSecondary(stack.getHoverName().getString())
            ).toString();
            String islandId = FairySoulFoundStore.GUIDE_ISLAND_IDS.get(displayName);
            if (islandId == null) {
                continue;
            }
            anyIslandRecognized = true;
            if (Objects.equals(match.getGroupValues().get(1), match.getGroupValues().get(2))) {
                completedGuideIslands.add(islandId);
                newlyCompletedDisplayNames.add(displayName);
            }
        }
        return new GuideParseOutcome(anyIslandRecognized, newlyCompletedDisplayNames);
    }

    private static MatchResult findFairySoulsProgressLine(List<String> loreLines) {
        for (String rawLine : loreLines) {
            String trimmed = StringsKt.trim(NebulaRuntime.parseTextSecondary(rawLine)).toString();
            MatchResult match = FAIRY_SOULS_LORE_PATTERN.matchEntire(trimmed);
            if (match != null) {
                return match;
            }
        }
        return null;
    }

    public static Integer findMenuSlotByHoverName(ScreenSyncTracker.NamedEntry syncedScreen, String targetName) {
        for (Object entryObj : syncedScreen.getLookupMap().entrySet()) {
            Entry<Integer, ItemStack> slotEntry = (Entry<Integer, ItemStack>) entryObj;
            String cleanName = StringsKt.trim(
                NebulaRuntime.parseTextSecondary(slotEntry.getValue().getHoverName().getString())
            ).toString();
            if (Objects.equals(cleanName, targetName)) {
                return slotEntry.getKey();
            }
        }
        return null;
    }

    public static List<FairySoulWaypoint> filterAndSortRemainingSouls(
        FairySoulDataset dataset,
        Map<SoulKey, FairySoulSkipReason> runtimeSkipped,
        Integer deferredNoPlanSoulId,
        Map<Integer, Integer> manaRetryCounts
    ) {
        Set<Integer> foundIds = FairySoulFoundStore.INSTANCE.getEntries().get(dataset.getIsland());
        if (foundIds == null) {
            foundIds = SetsKt.emptySet();
        }
        List<FairySoulWaypoint> remaining = new ArrayList<>();
        for (Object soulObj : dataset.getSouls()) {
            FairySoulWaypoint waypoint = (FairySoulWaypoint) soulObj;
            SoulKey soulKey = new SoulKey(dataset.getIsland(), waypoint.getId());
            if (!foundIds.contains(waypoint.getId()) && !runtimeSkipped.containsKey(soulKey)) {
                remaining.add(waypoint);
            }
        }
        return CollectionsKt.sortedWith(
            remaining,
            ComparisonsKt.compareBy(
                new Function1[] {
                    wp -> deferredNoPlanSoulId == null || ((FairySoulWaypoint) wp).getId() != deferredNoPlanSoulId,
                    wp -> manaRetryCounts.containsKey(((FairySoulWaypoint) wp).getId())
                }
            )
        );
    }

    public static SkyBlockProfileTracker.Stage findNextUnvisitedIsland(
        FairySoulDataset dataset,
        Set<String> visitedIslands
    ) {
        for (Object islandObj : dataset.getIslands()) {
            SkyBlockProfileTracker.Stage stage = SkyBlockProfileTracker.Stage.Companion.findEntry((String) islandObj);
            if (stage != null && !visitedIslands.contains(stage.getText()) && !stage.getAltText().isEmpty()) {
                return stage;
            }
        }
        return null;
    }

    public static PathTravelModes resolveTravelModes(
        MacroTravelSettings travelSettings,
        FairySoulDataset dataset,
        FairySoulWaypoint waypoint,
        boolean walkFallbackActive
    ) {
        PathTravelModes baseModes = PathTravelModes.copyWithDefaults(
            PathfindingEngine.INSTANCE.resolveTravelModes(travelSettings.createTarget()),
            true,
            false,
            false,
            false,
            false,
            false,
            62,
            null
        );
        if (walkFallbackActive) {
            return PathTravelModes.copyWithDefaults(baseModes, false, false, false, false, false, false, 19, null);
        }
        PathTravelModes modes = waypoint != null && waypoint.isNoAotv()
            ? PathTravelModes.copyWithDefaults(baseModes, false, false, false, false, false, false, 55, null)
            : baseModes;
        if (waypoint != null) {
            List noEtherwarpIds = dataset != null && dataset.getNoEtherwarp() != null
                ? dataset.getNoEtherwarp()
                : CollectionsKt.emptyList();
            if (noEtherwarpIds.contains(waypoint.getId())) {
                return PathTravelModes.copyWithDefaults(modes, false, false, false, false, false, false, 27, null);
            }
        }
        return modes;
    }

    public static WaypointTargetSpec computeWaypointTarget(FairySoulWaypoint waypoint, ApproachKind approachKind) {
        List approachCoords = approachKind == ApproachKind.APPROACH ? waypoint.getApproach() : null;
        if (approachCoords != null) {
            BlockPos approachBlock = new BlockPos(
                ((Number) approachCoords.get(0)).intValue(),
                ((Number) approachCoords.get(1)).intValue(),
                ((Number) approachCoords.get(2)).intValue()
            );
            Vec3 snapped = (Vec3) PathGeometryHelper.INSTANCE
                .snapToWalkableSurface(Vec3.atBottomCenterOf(approachBlock))
                .getFirst();
            return new WaypointTargetSpec(snapped, APPROACH_ARRIVAL_RADIUS);
        }
        return new WaypointTargetSpec(waypoint.getPosition().add(0.0, SOUL_AIM_Y_OFFSET, 0.0), DIRECT_SOUL_ARRIVAL_RADIUS);
    }

    public static WalkSettings createWalkSettings(boolean allowParkour) {
        return new WalkSettings(
            null,
            false,
            null,
            false,
            false,
            false,
            null,
            null,
            false,
            0.0,
            allowParkour,
            1023,
            null
        );
    }

    public record GuideParseOutcome(boolean anyIslandRecognized, List<String> skippedIslandNames) {
    }

    public record WaypointTargetSpec(Vec3 targetPosition, double arrivalRadius) {
    }
}
