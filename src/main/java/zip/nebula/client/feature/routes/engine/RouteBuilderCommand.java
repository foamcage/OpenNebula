package zip.nebula.client.feature.routes.engine;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.execute.Execute;
import dev.rollczi.litecommands.annotations.join.Join;
import dev.rollczi.litecommands.annotations.quoted.Quoted;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.feature.routes.RouteRegistry;
import zip.nebula.client.feature.routes.editor.RouteDraft;
import zip.nebula.client.feature.routes.editor.RouteEditorFeature;
import zip.nebula.client.feature.routes.waypoint.AotvWaypoint;
import zip.nebula.client.feature.routes.waypoint.EtherwarpWaypoint;
import zip.nebula.client.feature.routes.waypoint.ItemPlaceWaypoint;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.feature.routes.waypoint.RouteWaypointTemplates;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.feature.routes.waypoint.WaitTimeWaypoint;
import zip.nebula.client.feature.routes.waypoint.WalkWaypoint;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

@Command(name = "nebula routes builder")
public final class RouteBuilderCommand {
    public static final RouteBuilderCommand INSTANCE = new RouteBuilderCommand();

    @Execute(name = "anchor")
    public final void executeAnchor(@Arg("waypoint") int idx) {
        RouteDraft session = this.resolveBuilderSession();
        if (session == null) {
            return;
        }
        if (session.getType() != PrimaryMode.Mining) {
            NebulaChatLogger.processTextPrimary("Only available in Mining route type");
            return;
        }
        int waypointCount = session.getWaypoints().size();
        if (idx < 1 || idx > waypointCount) {
            NebulaChatLogger.processTextPrimary("Waypoint index must be between 1 and " + waypointCount);
            return;
        }
        BlockPos targetPos = RouteEditorFeature.INSTANCE.getBlockPos();
        if (targetPos == null) {
            NebulaChatLogger.processTextPrimary("You must be looking at target block");
            return;
        }
        int zeroBasedIndex = idx - 1;
        List anchors = (List) session.getAnchors().get(zeroBasedIndex);
        if (anchors != null && anchors.contains(targetPos)) {
            RouteEditorFeature.INSTANCE.processCountAlt(zeroBasedIndex, targetPos);
            NebulaChatLogger.processTextInternal(
                "Removed anchor block at " + formatBlockPos(targetPos) + " from waypoint #" + idx
            );
        } else {
            RouteEditorFeature.INSTANCE.processCountPrimary(zeroBasedIndex, targetPos);
            NebulaChatLogger.processTextInternal(
                "Added anchor block at " + formatBlockPos(targetPos) + " to waypoint #" + idx
            );
        }
    }

    @Execute(name = "warpCommand")
    public final void executeWarpcommand(@Arg("command") @Quoted String command) {
        RouteDraft session = this.resolveBuilderSession();
        if (session == null) {
            return;
        }
        PrimaryMode type = session.getType();
        if (type == null) {
            return;
        }
        if (type != PrimaryMode.Warp && type != PrimaryMode.Mining && type != PrimaryMode.Foraging) {
            NebulaChatLogger.processTextPrimary("Only available in Warp, Mining, or Foraging route type");
            return;
        }
        RouteEditorFeature.INSTANCE.applyText(command);
        NebulaChatLogger.processTextInternal("Set warp command to \"/warp " + command + "\"");
    }

    @Execute(name = "insert")
    public final void executeInsert(@Arg("index") int idx, @Arg("type") Mode mode, @Join("args") Optional optional) {
        RouteDraft session = this.resolveBuilderSession();
        if (session == null) {
            return;
        }
        int maxIndex = session.getWaypoints().size() + 1;
        if (idx < 1 || idx > maxIndex) {
            NebulaChatLogger.processTextPrimary("Index must be between 1 and " + maxIndex);
            return;
        }
        BlockPos playerPos = MobHeadTextureUtil.resolveBlockPosForEntityPrimary(MinecraftAccessor.getPlayer());
        RouteWaypoint waypoint = this.resolveWaypointNode(mode, playerPos, optional);
        if (waypoint != null) {
            RouteEditorFeature.INSTANCE.processCount(idx - 1, waypoint);
            NebulaChatLogger.processTextInternal(
                "Inserted " + mode.name().toLowerCase(Locale.ROOT) + " waypoint at index #" + idx
            );
        }
    }

    @Execute(name = "reset")
    public final void executeReset() {
        RouteEditorFeature.INSTANCE.openTarget();
        NebulaChatLogger.processTextInternal("Reset builder's state");
    }

    @Execute(name = "edit")
    public final void executeEdit(@Arg("index") int idx) {
        RouteDraft session = this.resolveBuilderSession();
        List waypoints = session != null ? session.getWaypoints() : null;
        RouteWaypoint existing = waypoints != null
            ? (RouteWaypoint) CollectionsKt.getOrNull(waypoints, idx - 1)
            : null;
        if (existing == null) {
            NebulaChatLogger.processTextPrimary("Waypoint #" + idx + " does not exist");
            return;
        }
        BlockPos playerPos = MobHeadTextureUtil.resolveBlockPosForEntityPrimary(MinecraftAccessor.getPlayer());
        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(
            idx - 1,
            RouteWaypointTemplates.resolveWaypointNode(existing, playerPos)
        );
        NebulaChatLogger.processTextInternal("Edited waypoint at index #" + idx);
    }

    @Execute(name = "save")
    public final void executeSave() {
        if (this.resolveBuilderSession() != null) {
            RouteEditorFeature.INSTANCE.processTargetAlternate();
        }
    }

    @Execute(name = "editRoute")
    public final void executeEditroute(@Arg("name") @Quoted String name) {
        NamedSettingOption existing = RouteRegistry.INSTANCE.getText(name);
        if (existing == null) {
            NebulaChatLogger.processTextPrimary(
                "Route \"" + name + "\" doesn't exists. If you want to create new route use \"/nebula routes builder create [type] [name]\""
            );
            return;
        }
        RouteEditorFeature.INSTANCE.logRouteEditor(existing);
    }

    @Execute(name = "remove")
    public final void executeRemove() {
        RouteDraft session = this.resolveBuilderSession();
        if (session == null) {
            return;
        }
        BlockPos playerPos = MobHeadTextureUtil.resolveBlockPosForEntityPrimary(MinecraftAccessor.getPlayer());
        int matchedIndex = findWaypointIndexAtPos(session.getWaypoints(), playerPos);
        if (matchedIndex == -1) {
            NebulaChatLogger.processTextPrimary("No waypoints found at " + formatBlockPos(playerPos));
            return;
        }
        RouteEditorFeature.INSTANCE.applyCountExtended(matchedIndex);
        NebulaChatLogger.processTextInternal("Removed waypoint at " + formatBlockPos(playerPos));
    }

    @Execute(name = "warpIsland")
    public final void executeWarpisland() {
        RouteDraft session = this.resolveBuilderSession();
        if (session == null) {
            return;
        }
        PrimaryMode type = session.getType();
        if (type == null) {
            return;
        }
        if (type != PrimaryMode.Warp && type != PrimaryMode.Island) {
            NebulaChatLogger.processTextPrimary("Only available in Warp or Island route type");
            return;
        }
        SkyBlockProfileTracker.Stage currentIsland = SkyBlockProfileTracker.INSTANCE.getEntry();
        RouteEditorFeature.INSTANCE.applyTargetAlt(currentIsland);
        NebulaChatLogger.processTextInternal("Set warp island to \"" + currentIsland.name() + "\"");
    }

    @Execute(name = "treeCenter")
    public final void executeTreecenter(@Arg("waypoint") int idx) {
        RouteDraft session = this.resolveBuilderSession();
        if (session == null) {
            return;
        }
        if (session.getType() != PrimaryMode.Foraging) {
            NebulaChatLogger.processTextPrimary("Only available in Foraging route type");
            return;
        }
        int waypointCount = session.getWaypoints().size();
        if (idx < 1 || idx > waypointCount) {
            NebulaChatLogger.processTextPrimary("Waypoint index must be between 1 and " + waypointCount);
            return;
        }
        BlockPos playerPos = MobHeadTextureUtil.resolveBlockPosForEntityPrimary(MinecraftAccessor.getPlayer());
        int zeroBasedIndex = idx - 1;
        if (Objects.equals(session.getTreeCenters().get(zeroBasedIndex), playerPos)) {
            RouteEditorFeature.INSTANCE.processCountSecondary(zeroBasedIndex, null);
            NebulaChatLogger.processTextInternal(
                "Removed tree center at " + formatBlockPos(playerPos) + " from waypoint #" + idx
            );
        } else {
            RouteEditorFeature.INSTANCE.processCountSecondary(zeroBasedIndex, playerPos);
            NebulaChatLogger.processTextInternal(
                "Set tree center at " + formatBlockPos(playerPos) + " for waypoint #" + idx
            );
        }
    }

    @Execute(name = "add")
    public final void executeAdd(@Arg("type") Mode mode, @Join("args") Optional optional) {
        if (this.resolveBuilderSession() == null) {
            return;
        }
        BlockPos playerPos = MobHeadTextureUtil.resolveBlockPosForEntityPrimary(MinecraftAccessor.getPlayer());
        RouteWaypoint waypoint = this.resolveWaypointNode(mode, playerPos, optional);
        if (waypoint != null) {
            RouteEditorFeature.INSTANCE.applyWaypointNode(waypoint);
            String modeName = mode.name().toLowerCase(Locale.ROOT);
            NebulaChatLogger.processTextInternal("Added " + modeName + " waypoint at " + formatBlockPos(playerPos));
        }
    }

    @Execute(name = "create")
    public final void executeCreate(@Arg("type") PrimaryMode primaryMode, @Arg("name") @Quoted String name) {
        RouteEditorFeature.INSTANCE.logRouteEditor(primaryMode, name);
    }

    @Execute(name = "config")
    public final void executeConfig(@Arg("index") int idx, @Arg("key") String rawKey, @Arg("value") String rawValue) {
        RouteDraft session = this.resolveBuilderSession();
        List waypoints = session != null ? session.getWaypoints() : null;
        RouteWaypoint existing = waypoints != null
            ? (RouteWaypoint) CollectionsKt.getOrNull(waypoints, idx - 1)
            : null;
        if (existing == null) {
            NebulaChatLogger.processTextPrimary("Waypoint #" + idx + " does not exist");
            return;
        }
        String normalizedKey = rawKey.toLowerCase(Locale.ROOT);
        RouteWaypoint updated = this.applyWaypointConfig(existing, rawKey, normalizedKey, rawValue);
        if (updated != null) {
            RouteEditorFeature.INSTANCE.processCountPrimaryAlt(idx - 1, updated);
            NebulaChatLogger.processTextInternal("Set " + rawKey + "=" + rawValue + " on waypoint #" + idx);
        }
    }

    @Execute(name = "name")
    public final void executeName(@Arg("name") @Quoted String name) {
        if (this.resolveBuilderSession() != null && RouteEditorFeature.INSTANCE.isText(name)) {
            NebulaChatLogger.processTextInternal("Set route name to \"" + name + "\"");
        }
    }

    @Execute(name = "clear")
    public final void executeClear() {
        if (this.resolveBuilderSession() != null) {
            RouteEditorFeature.INSTANCE.processTargetSecondary();
            NebulaChatLogger.processText("Cleared all waypoints");
        }
    }

    private RouteDraft resolveBuilderSession() {
        RouteDraft builderSession = RouteEditorFeature.INSTANCE.getBuilderSession();
        if (builderSession == null) {
            NebulaChatLogger.processTextPrimary("You're not editing any route right now");
        }
        return builderSession;
    }

    private static int findWaypointIndexAtPos(List waypoints, BlockPos targetPos) {
        for (int index = 0; index < waypoints.size(); index++) {
            RouteWaypoint waypoint = (RouteWaypoint) waypoints.get(index);
            if (Objects.equals(waypoint.getPos(), targetPos)) {
                return index;
            }
        }
        return -1;
    }

    private static String formatBlockPos(BlockPos pos) {
        return pos.getX() + ":" + pos.getY() + ":" + pos.getZ();
    }

    private RouteWaypoint resolveWaypointNode(Mode mode, BlockPos pos, Optional optional) {
        return switch (mode) {
            case Walk -> new WalkWaypoint(pos);
            case Aotv -> new AotvWaypoint(pos);
            case Etherwarp -> new EtherwarpWaypoint(pos);
            case WaitTime -> createWaitTimeWaypoint(pos, optional);
            case WaitForPosition -> createWaitForPositionWaypoint(pos, optional);
            case ItemPlace -> createItemPlaceWaypoint(optional);
        };
    }

    private static WaitTimeWaypoint createWaitTimeWaypoint(BlockPos pos, Optional optional) {
        long millis = KotlinReflectBridge.unboxLong(
            optional.map(arg -> StringsKt.toLongOrNull((String) arg)).orElse(0L)
        );
        return new WaitTimeWaypoint(pos, DurationKt.toDuration(millis, DurationUnit.MILLISECONDS), null);
    }

    private static WaitForPositionWaypoint createWaitForPositionWaypoint(BlockPos pos, Optional optional) {
        double distance = KotlinReflectBridge.unboxDouble(
            optional.map(arg -> StringsKt.toDoubleOrNull((String) arg)).orElse(5.0)
        );
        long timeoutMillis = KotlinReflectBridge.unboxLong(
            optional.map(arg -> StringsKt.toLongOrNull((String) arg)).orElse(10000L)
        );
        return new WaitForPositionWaypoint(
            pos,
            distance,
            DurationKt.toDuration(timeoutMillis, DurationUnit.MILLISECONDS)
        );
    }

    private static RouteWaypoint createItemPlaceWaypoint(Optional optional) {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        if (!(hitResult instanceof BlockHitResult blockHitResult) || blockHitResult.getBlockPos() == null) {
            NebulaChatLogger.processTextPrimary("You must be looking at target block");
            return null;
        }
        String rawArgs = (String) optional.orElse(null);
        List parts = rawArgs != null
            ? KotlinStdlib.splitStrings(rawArgs, new String[]{" "}, false, 2, 2)
            : null;
        if (parts == null) {
            NebulaChatLogger.processTextPrimary("ItemPlace requires an item ID argument");
            return null;
        }
        String cooldownArg = (String) CollectionsKt.getOrNull(parts, 1);
        Long parsedCooldown = cooldownArg != null ? StringsKt.toLongOrNull(cooldownArg) : null;
        long cooldownDuration = parsedCooldown != null
            ? DurationKt.toDuration(parsedCooldown, DurationUnit.MILLISECONDS)
            : KotlinStdlib.durationZero();
        return new ItemPlaceWaypoint(blockHitResult.getBlockPos(), (String) parts.get(0), cooldownDuration);
    }

    private RouteWaypoint applyWaypointConfig(
        RouteWaypoint waypoint,
        String rawKey,
        String normalizedKey,
        String rawValue
    ) {
        Boolean boolVal = StringsKt.toBooleanStrictOrNull(rawValue);
        return switch (waypoint) {
            case WalkWaypoint walk -> this.configureWalkWaypoint(walk, rawKey, normalizedKey, rawValue, boolVal);
            case AotvWaypoint aotv -> this.configureAotvWaypoint(aotv, rawKey, normalizedKey, rawValue, boolVal);
            case EtherwarpWaypoint etherwarp -> configureEtherwarpWaypoint(etherwarp, rawKey, normalizedKey, boolVal);
            case WaitTimeWaypoint waitTime -> this.configureWaitTimeWaypoint(waitTime, rawKey, normalizedKey, rawValue);
            case WaitForPositionWaypoint waitPos -> this.configureWaitForPositionWaypoint(
                waitPos,
                rawKey,
                normalizedKey,
                rawValue
            );
            case ItemPlaceWaypoint itemPlace -> this.configureItemPlaceWaypoint(
                itemPlace,
                rawKey,
                normalizedKey,
                rawValue
            );
            case null, default -> throw new NoWhenBranchMatchedException();
        };
    }

    private RouteWaypoint configureWalkWaypoint(
        WalkWaypoint walk,
        String rawKey,
        String normalizedKey,
        String rawValue,
        Boolean boolVal
    ) {
        return switch (normalizedKey) {
            case "shift", "sneak" -> WalkWaypoint.copyWithDefaults(walk, null, boolVal, null, null, 0.0, 29, null);
            case "movement", "allowmovement" -> WalkWaypoint.copyWithDefaults(walk, null, null, boolVal, null, 0.0, 27, null);
            case "jump", "jumpatend" -> WalkWaypoint.copyWithDefaults(walk, null, null, null, boolVal, 0.0, 23, null);
            case "reach", "reachdistance" -> {
                Double reach = this.parseReachDistance(rawValue);
                yield reach != null ? WalkWaypoint.copyWithDefaults(walk, null, null, null, null, reach, 15, null) : null;
            }
            default -> {
                NebulaChatLogger.processTextPrimary(
                    "Unknown config key: " + rawKey + ". Available: sneak, movement, jumpatend, reachdistance"
                );
                yield null;
            }
        };
    }

    private RouteWaypoint configureAotvWaypoint(
        AotvWaypoint aotv,
        String rawKey,
        String normalizedKey,
        String rawValue,
        Boolean boolVal
    ) {
        return switch (normalizedKey) {
            case "shift", "sneak" -> AotvWaypoint.copyWithDefaults(aotv, null, boolVal, null, null, 0.0, 29, null);
            case "movement", "allowmovement" -> AotvWaypoint.copyWithDefaults(aotv, null, null, boolVal, null, 0.0, 27, null);
            case "jump", "jumpatend" -> AotvWaypoint.copyWithDefaults(aotv, null, null, null, boolVal, 0.0, 23, null);
            case "reach", "reachdistance" -> {
                Double reach = this.parseReachDistance(rawValue);
                yield reach != null ? AotvWaypoint.copyWithDefaults(aotv, null, null, null, null, reach, 15, null) : null;
            }
            default -> {
                NebulaChatLogger.processTextPrimary(
                    "Unknown config key: " + rawKey + ". Available: sneak, movement, jumpatend, reachdistance"
                );
                yield null;
            }
        };
    }

    private static RouteWaypoint configureEtherwarpWaypoint(
        EtherwarpWaypoint etherwarp,
        String rawKey,
        String normalizedKey,
        Boolean boolVal
    ) {
        return switch (normalizedKey) {
            case "shift", "sneak" -> EtherwarpWaypoint.copyWithDefaults(etherwarp, null, boolVal, null, null, 13, null);
            case "movement", "allowmovement" -> EtherwarpWaypoint.copyWithDefaults(etherwarp, null, null, boolVal, null, 11, null);
            case "jump", "jumpatend" -> EtherwarpWaypoint.copyWithDefaults(etherwarp, null, null, null, boolVal, 7, null);
            default -> {
                NebulaChatLogger.processTextPrimary(
                    "Unknown config key: " + rawKey + ". Available: sneak, movement, jumpatend"
                );
                yield null;
            }
        };
    }

    private RouteWaypoint configureWaitTimeWaypoint(
        WaitTimeWaypoint waitTime,
        String rawKey,
        String normalizedKey,
        String rawValue
    ) {
        if (!Objects.equals(normalizedKey, "delay")) {
            NebulaChatLogger.processTextPrimary("Unknown config key: " + rawKey + ". Available: delay");
            return null;
        }
        Duration duration = this.resolveCooldownDuration(rawValue);
        if (duration == null) {
            return null;
        }
        return WaitTimeWaypoint.copyWithDefaults(waitTime, null, KotlinStdlib.durationUnbox(duration), 1, null);
    }

    private RouteWaypoint configureWaitForPositionWaypoint(
        WaitForPositionWaypoint waitPos,
        String rawKey,
        String normalizedKey,
        String rawValue
    ) {
        if (Objects.equals(normalizedKey, "distance")) {
            Double parsed = StringsKt.toDoubleOrNull(rawValue);
            if (parsed == null || parsed <= 0.0 || Math.abs(parsed) > Double.MAX_VALUE) {
                NebulaChatLogger.processTextPrimary("Distance must be a positive number");
                return null;
            }
            return WaitForPositionWaypoint.copyWithDefaults(waitPos, null, parsed, 0L, null, false, 29, null);
        }
        if (!Objects.equals(normalizedKey, "timeout")) {
            NebulaChatLogger.processTextPrimary("Unknown config key: " + rawKey + ". Available: distance, timeout");
            return null;
        }
        Duration duration = this.resolveCooldownDuration(rawValue);
        if (duration == null) {
            return null;
        }
        return WaitForPositionWaypoint.copyWithDefaults(
            waitPos,
            null,
            0.0,
            KotlinStdlib.durationUnbox(duration),
            null,
            false,
            27,
            null
        );
    }

    private RouteWaypoint configureItemPlaceWaypoint(
        ItemPlaceWaypoint itemPlace,
        String rawKey,
        String normalizedKey,
        String rawValue
    ) {
        return switch (normalizedKey) {
            case "item", "itemid" -> ItemPlaceWaypoint.copyWithDefaults(itemPlace, null, rawValue, 0L, false, 13, null);
            case "cooldown" -> {
                Duration duration = this.resolveCooldownDuration(rawValue);
                yield duration != null
                    ? ItemPlaceWaypoint.copyWithDefaults(
                        itemPlace,
                        null,
                        null,
                        KotlinStdlib.durationUnbox(duration),
                        false,
                        11,
                        null
                    )
                    : null;
            }
            default -> {
                NebulaChatLogger.processTextPrimary("Unknown config key: " + rawKey + ". Available: item, cooldown");
                yield null;
            }
        };
    }

    private Duration resolveCooldownDuration(String rawValue) {
        Long parsedLong = StringsKt.toLongOrNull(rawValue);
        if (parsedLong == null || parsedLong < 0L) {
            NebulaChatLogger.processTextPrimary("Must be a whole number of milliseconds");
            return null;
        }
        return KotlinStdlib.durationBox(DurationKt.toDuration(parsedLong, DurationUnit.MILLISECONDS));
    }

    private Double parseReachDistance(String rawValue) {
        Double parsed;
        if (StringsKt.equals(rawValue, "default", true)) {
            parsed = 0.5;
        } else {
            Double candidate = StringsKt.toDoubleOrNull(rawValue);
            parsed = candidate != null && Math.abs(candidate) <= Double.MAX_VALUE ? candidate : null;
        }
        if (parsed == null) {
            NebulaChatLogger.processTextPrimary("Reach distance must be a number or default");
            return null;
        }
        if (parsed <= 0.0) {
            NebulaChatLogger.processTextPrimary("Reach distance must be positive");
            return null;
        }
        return parsed;
    }

    public enum Mode {
        Walk,
        Aotv,
        Etherwarp,
        WaitTime,
        WaitForPosition,
        ItemPlace;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries getEntries() {
            return ENTRIES;
        }
    }

    public enum PrimaryMode {
        Simple,
        Warp,
        Island,
        Mining,
        Foraging;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries getEntries() {
            return ENTRIES;
        }
    }
}
