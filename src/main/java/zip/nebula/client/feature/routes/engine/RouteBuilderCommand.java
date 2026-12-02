package zip.nebula.client.feature.routes.engine;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.join.Join;
import dev.rollczi.litecommands.annotations.quoted.Quoted;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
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
@Command(name = "nebula routes builder")
public final class RouteBuilderCommand {

    public static final RouteBuilderCommand INSTANCE = new RouteBuilderCommand();


    @dev.rollczi.litecommands.annotations.execute.Execute(name = "anchor")
    public final void executeAnchor(@Arg("waypoint") int idx) {
        RouteDraft routeDraft = this.resolveBuilderSession();
        if (routeDraft != null) {
            RouteDraft routeDraft2 = routeDraft;
            if (routeDraft2.getType() != RouteBuilderCommand.PrimaryMode.Mining) {
                NebulaChatLogger.processTextPrimary("Only available in Mining route type");
            } else if (idx >= 1 && idx <= routeDraft2.getWaypoints().size()) {
                BlockPos blockPos = RouteEditorFeature.INSTANCE.getBlockPos();
                if (blockPos == null) {
                    NebulaChatLogger.processTextPrimary("You must be looking at target block");
                } else {
                    BlockPos pos = blockPos;
                    int index = idx - 1;
                    List list = (List) routeDraft2.getAnchors().get(index);
                    if ((list != null) && (list.contains(pos))) {
                        RouteEditorFeature.INSTANCE.processCountAlt(index, pos);
                        int x = pos.getX();
                        int z = pos.getZ();
                        int y = pos.getY();
                        int index2 = x;
                        NebulaChatLogger.processTextInternal("Removed anchor block at " + index2 + ":" + y + ":" + z + " from waypoint #" + idx);
                    } else {
                        RouteEditorFeature.INSTANCE.processCountPrimary(index, pos);
                        int x2 = pos.getX();
                        int z2 = pos.getZ();
                        int y2 = pos.getY();
                        int index3 = x2;
                        NebulaChatLogger.processTextInternal("Added anchor block at " + index3 + ":" + y2 + ":" + z2 + " to waypoint #" + idx);
                    }
                }
            } else {
                NebulaChatLogger.processTextPrimary("Waypoint index must be between 1 and " + routeDraft2.getWaypoints().size());
            }
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "warpCommand")
    public final void executeWarpcommand(@Arg("command") @Quoted String str) {
        RouteDraft routeDraft = this.resolveBuilderSession();
        if (routeDraft != null) {
            RouteBuilderCommand.PrimaryMode type = routeDraft.getType();
            if (type != null) {
                RouteBuilderCommand.PrimaryMode primaryMode = type;
                if (primaryMode != RouteBuilderCommand.PrimaryMode.Warp && primaryMode != RouteBuilderCommand.PrimaryMode.Mining && primaryMode != RouteBuilderCommand.PrimaryMode.Foraging) {
                    NebulaChatLogger.processTextPrimary("Only available in Warp, Mining, or Foraging route type");
                    return;
                }
                RouteEditorFeature.INSTANCE.applyText(str);
                NebulaChatLogger.processTextInternal("Set warp command to \"/warp " + str + "\"");
                return;
            }
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "insert")
    public final void executeInsert(@Arg("index") int idx, @Arg("type") RouteBuilderCommand.Mode mode, @Join("args") Optional optional) {
        RouteDraft routeDraft = this.resolveBuilderSession();
        if (routeDraft != null) {
            RouteDraft routeDraft2 = routeDraft;
            if (idx >= 1 && idx <= routeDraft2.getWaypoints().size() + 1) {
                int index = idx - 1;
                RouteWaypoint routeWaypoint = this.resolveWaypointNode(mode, MobHeadTextureUtil.resolveBlockPosForEntityPrimary(MinecraftAccessor.getPlayer()), optional);
                if (routeWaypoint != null) {
                    RouteEditorFeature.INSTANCE.processCount(index, routeWaypoint);
                    NebulaChatLogger.processTextInternal("Inserted " + mode.name().toLowerCase(Locale.ROOT) + " waypoint at index #" + idx);
                }
            } else {
                NebulaChatLogger.processTextPrimary("Index must be between 1 and " + (routeDraft2.getWaypoints().size() + 1));
            }
        }
    }

    public static final Long resolveTimestamp(Function1 callback, Object obj) {
        return (Long) callback.invoke(obj);
    }

    private Duration resolveCooldownDuration(String str) {
        Long parsedLong = StringsKt.toLongOrNull(str);
        if (parsedLong != null) {
            Long val = parsedLong;
            long val2 = val.longValue();
            parsedLong = val2 >= 0L ? val : null;
        } else {
            parsedLong = null;
        }
        Long val3 = parsedLong;
        if (val3 == null) {
            NebulaChatLogger.processTextPrimary("Must be a whole number of milliseconds");
        }
        return val3 != null ? KotlinStdlib.durationBox(DurationKt.toDuration(val3, DurationUnit.MILLISECONDS)) : null;
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "reset")
    public final void executeReset() {
        RouteEditorFeature.INSTANCE.openTarget();
        NebulaChatLogger.processTextInternal("Reset builder's state");
    }

    private RouteDraft resolveBuilderSession() {
        RouteDraft builderSession = RouteEditorFeature.INSTANCE.getBuilderSession();
        if (builderSession == null) {
            NebulaChatLogger.processTextPrimary("You're not editing any route right now");
            builderSession = null;
        }
        return builderSession;
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "edit")
    public final void executeEdit(@Arg("index") int idx) {
        RouteDraft routeDraft = this.resolveBuilderSession();
        if (routeDraft != null) {
            List waypoints = routeDraft.getWaypoints();
            if (waypoints != null) {
                RouteWaypoint orNull = (RouteWaypoint) CollectionsKt.getOrNull(waypoints, idx - 1);
                if (orNull != null) {
                    RouteWaypoint routeWaypoint = orNull;
                    RouteEditorFeature.INSTANCE.processCountPrimaryAlt(idx - 1, RouteWaypointTemplates.resolveWaypointNode(routeWaypoint, MobHeadTextureUtil.resolveBlockPosForEntityPrimary(MinecraftAccessor.getPlayer())));
                    NebulaChatLogger.processTextInternal("Edited waypoint at index #" + idx);
                    return;
                }
            }
        }
        NebulaChatLogger.processTextPrimary("Waypoint #" + idx + " does not exist");
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "save")
    public final void executeSave() {
        if (this.resolveBuilderSession() != null) {
            RouteEditorFeature.INSTANCE.processTargetAlternate();
        }
    }

    public static final Long resolveTimestamp(String str) {
        return StringsKt.toLongOrNull(str);
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "editRoute")
    public final void executeEditroute(@Arg("name") @Quoted String str) {
        NamedSettingOption text = RouteRegistry.INSTANCE.getText(str);
        if (text == null) {
            NebulaChatLogger.processTextPrimary("Route \"" + str + "\" doesn't exists. If you want to create new route use \"/nebula routes builder create [type] [name]\"");
        } else {
            NamedSettingOption namedSettingOption = text;
            RouteEditorFeature.INSTANCE.logRouteEditor(namedSettingOption);
        }
    }

    public static final Double resolveValue(String str) {
        return StringsKt.toDoubleOrNull(str);
    }

    public static final Double resolveValue(Function1 callback, Object obj) {
        return (Double) callback.invoke(obj);
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "remove")
    public final void executeRemove() {
        int idx = 0;
        RouteDraft routeDraft = this.resolveBuilderSession();
        if (routeDraft != null) {
            RouteDraft routeDraft2 = routeDraft;
            BlockPos pos = MobHeadTextureUtil.resolveBlockPosForEntityPrimary(MinecraftAccessor.getPlayer());
            List waypoints = routeDraft2.getWaypoints();
            int index = 0;
            Iterator it = waypoints.iterator();
            idx = -1;
            while (it.hasNext()) {
                Object obj = it.next();
                RouteWaypoint routeWaypoint = (RouteWaypoint) obj;
                if (Objects.equals(routeWaypoint.getPos(), pos)) {
                    idx = index;
                    break;
                }
                index++;
            }
            int index2 = idx;
            if (index2 == -1) {
                int x = pos.getX();
                int z = pos.getZ();
                int y = pos.getY();
                int index3 = x;
                NebulaChatLogger.processTextPrimary("No waypoints found at " + index3 + ":" + y + ":" + z);
            } else {
                RouteEditorFeature.INSTANCE.applyCountExtended(index2);
                int x2 = pos.getX();
                int z2 = pos.getZ();
                int y2 = pos.getY();
                int index4 = x2;
                NebulaChatLogger.processTextInternal("Removed waypoint at " + index4 + ":" + y2 + ":" + z2);
            }
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "warpIsland")
    public final void executeWarpisland() {
        RouteDraft routeDraft = this.resolveBuilderSession();
        if (routeDraft != null) {
            RouteBuilderCommand.PrimaryMode type = routeDraft.getType();
            if (type != null) {
                RouteBuilderCommand.PrimaryMode primaryMode = type;
                if (primaryMode != RouteBuilderCommand.PrimaryMode.Warp && primaryMode != RouteBuilderCommand.PrimaryMode.Island) {
                    NebulaChatLogger.processTextPrimary("Only available in Warp or Island route type");
                    return;
                }
                RouteEditorFeature.INSTANCE.applyTargetAlt(SkyBlockProfileTracker.INSTANCE.getEntry());
                NebulaChatLogger.processTextInternal("Set warp island to \"" + SkyBlockProfileTracker.INSTANCE.getEntry().name() + "\"");
                return;
            }
        }
    }

    public static final Long resolveTimestampPrimary(Function1 callback, Object obj) {
        return (Long) callback.invoke(obj);
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "treeCenter")
    public final void executeTreecenter(@Arg("waypoint") int idx) {
        RouteDraft routeDraft = this.resolveBuilderSession();
        if (routeDraft != null) {
            RouteDraft routeDraft2 = routeDraft;
            if (routeDraft2.getType() != RouteBuilderCommand.PrimaryMode.Foraging) {
                NebulaChatLogger.processTextPrimary("Only available in Foraging route type");
            } else if (idx >= 1 && idx <= routeDraft2.getWaypoints().size()) {
                BlockPos pos = MobHeadTextureUtil.resolveBlockPosForEntityPrimary(MinecraftAccessor.getPlayer());
                int index = idx - 1;
                if (Objects.equals(routeDraft2.getTreeCenters().get(index), pos)) {
                    RouteEditorFeature.INSTANCE.processCountSecondary(index, null);
                    int x = pos.getX();
                    int z = pos.getZ();
                    int y = pos.getY();
                    int index2 = x;
                    NebulaChatLogger.processTextInternal("Removed tree center at " + index2 + ":" + y + ":" + z + " from waypoint #" + idx);
                } else {
                    RouteEditorFeature.INSTANCE.processCountSecondary(index, pos);
                    int x2 = pos.getX();
                    int z2 = pos.getZ();
                    int y2 = pos.getY();
                    int index3 = x2;
                    NebulaChatLogger.processTextInternal("Set tree center at " + index3 + ":" + y2 + ":" + z2 + " for waypoint #" + idx);
                }
            } else {
                NebulaChatLogger.processTextPrimary("Waypoint index must be between 1 and " + routeDraft2.getWaypoints().size());
            }
        }
    }



    public static final Long resolveTimestampPrimary(String str) {
        return StringsKt.toLongOrNull(str);
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "add")
    public final void executeAdd(@Arg("type") RouteBuilderCommand.Mode mode, @Join("args") Optional optional) {
        if (this.resolveBuilderSession() != null) {
            BlockPos pos = MobHeadTextureUtil.resolveBlockPosForEntityPrimary(MinecraftAccessor.getPlayer());
            RouteWaypoint routeWaypoint = this.resolveWaypointNode(mode, pos, optional);
            if (routeWaypoint != null) {
                RouteEditorFeature.INSTANCE.applyWaypointNode(routeWaypoint);
                String str = mode.name().toLowerCase(Locale.ROOT);
                int x = pos.getX();
                int z = pos.getZ();
                int y = pos.getY();
                int idx = x;
                String text = str;
                NebulaChatLogger.processTextInternal("Added " + text + " waypoint at " + idx + ":" + y + ":" + z);
            }
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "create")
    public final void executeCreate(@Arg("type") RouteBuilderCommand.PrimaryMode primaryMode, @Arg("name") @Quoted String str) {
        RouteEditorFeature.INSTANCE.logRouteEditor(primaryMode, str);
    }


    private RouteWaypoint resolveWaypointNode(RouteBuilderCommand.Mode mode, BlockPos pos, Optional optional) {
        long val = 0L;
        label53: {
            label52: {
                RouteWaypoint routeWaypoint;
                switch(mode) {
                    case Walk:
                        routeWaypoint = new WalkWaypoint(pos);
                        break;
                    case Aotv:
                        routeWaypoint = new AotvWaypoint(pos);
                        break;
                    case Etherwarp:
                        routeWaypoint = new EtherwarpWaypoint(pos);
                        break;
                    case WaitTime:
                        final kotlin.jvm.functions.Function1 captured1 = str -> RouteBuilderCommand.resolveTimestamp((java.lang.String) str);
                        routeWaypoint = new WaitTimeWaypoint(pos, DurationKt.toDuration(KotlinReflectBridge.unboxLong(optional.map(((java.util.function.Function) arg -> RouteBuilderCommand.resolveTimestampPrimary(captured1, arg))).orElse(0L)), DurationUnit.MILLISECONDS), null);
                        break;
                    case WaitForPosition:
                        final kotlin.jvm.functions.Function1 captured2 = str -> RouteBuilderCommand.resolveValue((java.lang.String) str);
                        final kotlin.jvm.functions.Function1 captured3 = str -> RouteBuilderCommand.resolveTimestampPrimary((java.lang.String) str);
                        routeWaypoint = new WaitForPositionWaypoint(pos, KotlinReflectBridge.unboxDouble(optional.map(((java.util.function.Function) arg -> RouteBuilderCommand.resolveValue(captured2, arg))).orElse(5.0)), DurationKt.toDuration(KotlinReflectBridge.unboxLong(optional.map(((java.util.function.Function) arg -> RouteBuilderCommand.resolveTimestamp(captured3, arg))).orElse(10000L)), DurationUnit.MILLISECONDS));
                        break;
                    case ItemPlace:
                        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                        BlockHitResult blockHitResult = hitResult instanceof BlockHitResult ? (BlockHitResult) hitResult : null;
                        if (!(hitResult instanceof BlockHitResult)) {
                            break label53;
                        }
                        BlockPos blockPos = blockHitResult.getBlockPos();
                        if (blockPos == null) {
                            break label53;
                        }
                        BlockPos pos2 = blockPos;
                        String text = (String) optional.orElse(null);
                        if (text == null) {
                            break label52;
                        }
                        CharSequence text2 = text;
                        String[] strs = new String[] { " " };
                        List list = KotlinStdlib.splitStrings(text2, strs, false, 2, 2);
                        if (list == null) {
                            break label52;
                        }
                        List list2;
                        label38: {
                            list2 = list;
                            String orNull = (String) CollectionsKt.getOrNull(list2, 1);
                            if (orNull != null) {
                                Long parsedLong = StringsKt.toLongOrNull(orNull);
                                if (parsedLong != null) {
                                    val = DurationKt.toDuration(parsedLong, DurationUnit.MILLISECONDS);
                                    break label38;
                                }
                            }
                            val = KotlinStdlib.durationZero();
                        }
                        long val2 = val;
                        routeWaypoint = new ItemPlaceWaypoint(pos2, (String) list2.get(0), val2);
                        break;
                    default:
                        throw new NoWhenBranchMatchedException();
                }
                return routeWaypoint;
            }
            NebulaChatLogger.processTextPrimary("ItemPlace requires an item ID argument");
            return null;
        }
        NebulaChatLogger.processTextPrimary("You must be looking at target block");
        return null;
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "config")
    public final void executeConfig(@Arg("index") int idx, @Arg("key") String str, @Arg("value") String str2) {
        RouteWaypoint routeWaypoint = null;
        RouteWaypoint routeWaypoint2 = null;
        RouteWaypoint routeWaypoint3 = null;
        RouteWaypoint routeWaypoint4 = null;
        RouteDraft routeDraft = this.resolveBuilderSession();
        if (routeDraft != null) {
            List waypoints = routeDraft.getWaypoints();
            if (waypoints != null) {
                RouteWaypoint orNull = (RouteWaypoint) CollectionsKt.getOrNull(waypoints, idx - 1);
                if (orNull != null) {
                    label258: {
                        label257: {
                            label256: {
                                label277: {
                                    label278: {
                                        RouteWaypoint routeWaypoint5 = orNull;
                                        String text = str.toLowerCase(Locale.ROOT);
                                        Boolean boolVal = StringsKt.toBooleanStrictOrNull(str2);
                                        RouteWaypoint routeWaypoint6;
                                        switch ((Object) (routeWaypoint5)) {
                                           case zip.nebula.client.feature.routes.waypoint.WalkWaypoint _ -> {
      label250: {
                                                    label249: {
                                                        label248: {
                                                            label270: {
                                                                switch(text.hashCode()) {
                                                                    case -103677777:
                                                                        if (!text.equals("movement")) {
                                                                            break label258;
                                                                        }
                                                                        break label248;
                                                                    case 3273774:
                                                                        if (!text.equals("jump")) {
                                                                            break label258;
                                                                        }
                                                                        break label270;
                                                                    case 108386675:
                                                                        if (!text.equals("reach")) {
                                                                            break label258;
                                                                        }
                                                                        break;
                                                                    case 109407362:
                                                                        if (!text.equals("shift")) {
                                                                            break label258;
                                                                        }
                                                                        break label249;
                                                                    case 109582100:
                                                                        if (!text.equals("sneak")) {
                                                                            break label258;
                                                                        }
                                                                        break label249;
                                                                    case 686990426:
                                                                        if (!text.equals("jumpatend")) {
                                                                            break label258;
                                                                        }
                                                                        break label270;
                                                                    case 1082936056:
                                                                        if (!text.equals("allowmovement")) {
                                                                            break label258;
                                                                        }
                                                                        break label248;
                                                                    case 1870414440:
                                                                        if (!text.equals("reachdistance")) {
                                                                            break label258;
                                                                        }
                                                                        break;
                                                                    default:
                                                                        break label258;
                                                                }
                                                                WalkWaypoint walkWaypoint = (WalkWaypoint) routeWaypoint5;
                                                                Double value2 = this.resolveDefault(str2);
                                                                if (value2 == null) {
                                                                    return;
                                                                }
                                                                routeWaypoint = WalkWaypoint.copyWithDefaults(walkWaypoint, null, null, null, null, value2, 15, null);
                                                                break label250;
                                                            }
                                                            routeWaypoint = WalkWaypoint.copyWithDefaults((WalkWaypoint) routeWaypoint5, null, null, null, boolVal, 0.0, 23, null);
                                                            break label250;
                                                        }
                                                        routeWaypoint = WalkWaypoint.copyWithDefaults((WalkWaypoint) routeWaypoint5, null, null, boolVal, null, 0.0, 27, null);
                                                        break label250;
                                                    }
                                                    routeWaypoint = WalkWaypoint.copyWithDefaults((WalkWaypoint) routeWaypoint5, null, boolVal, null, null, 0.0, 29, null);
                                                }
      routeWaypoint6 = routeWaypoint;
                                           }
                                           case zip.nebula.client.feature.routes.waypoint.AotvWaypoint _ -> {
      label236: {
                                                    label235: {
                                                        label234: {
                                                            label269: {
                                                                switch(text.hashCode()) {
                                                                    case -103677777:
                                                                        if (!text.equals("movement")) {
                                                                            break label257;
                                                                        }
                                                                        break label234;
                                                                    case 3273774:
                                                                        if (!text.equals("jump")) {
                                                                            break label257;
                                                                        }
                                                                        break label269;
                                                                    case 108386675:
                                                                        if (!text.equals("reach")) {
                                                                            break label257;
                                                                        }
                                                                        break;
                                                                    case 109407362:
                                                                        if (!text.equals("shift")) {
                                                                            break label257;
                                                                        }
                                                                        break label235;
                                                                    case 109582100:
                                                                        if (!text.equals("sneak")) {
                                                                            break label257;
                                                                        }
                                                                        break label235;
                                                                    case 686990426:
                                                                        if (!text.equals("jumpatend")) {
                                                                            break label257;
                                                                        }
                                                                        break label269;
                                                                    case 1082936056:
                                                                        if (!text.equals("allowmovement")) {
                                                                            break label257;
                                                                        }
                                                                        break label234;
                                                                    case 1870414440:
                                                                        if (!text.equals("reachdistance")) {
                                                                            break label257;
                                                                        }
                                                                        break;
                                                                    default:
                                                                        break label257;
                                                                }
                                                                AotvWaypoint aotvWaypoint = (AotvWaypoint) routeWaypoint5;
                                                                Double value3 = this.resolveDefault(str2);
                                                                if (value3 == null) {
                                                                    return;
                                                                }
                                                                routeWaypoint2 = AotvWaypoint.copyWithDefaults(aotvWaypoint, null, null, null, null, value3, 15, null);
                                                                break label236;
                                                            }
                                                            routeWaypoint2 = AotvWaypoint.copyWithDefaults((AotvWaypoint) routeWaypoint5, null, null, null, boolVal, 0.0, 23, null);
                                                            break label236;
                                                        }
                                                        routeWaypoint2 = AotvWaypoint.copyWithDefaults((AotvWaypoint) routeWaypoint5, null, null, boolVal, null, 0.0, 27, null);
                                                        break label236;
                                                    }
                                                    routeWaypoint2 = AotvWaypoint.copyWithDefaults((AotvWaypoint) routeWaypoint5, null, boolVal, null, null, 0.0, 29, null);
                                                }
      routeWaypoint6 = routeWaypoint2;
                                           }
                                           case zip.nebula.client.feature.routes.waypoint.EtherwarpWaypoint _ -> {
      label225: {
                                                    label224: {
                                                        label223: {
                                                            switch(text.hashCode()) {
                                                                case -103677777:
                                                                    if (!text.equals("movement")) {
                                                                        break label256;
                                                                    }
                                                                    break label223;
                                                                case 3273774:
                                                                    if (!text.equals("jump")) {
                                                                        break label256;
                                                                    }
                                                                    break;
                                                                case 109407362:
                                                                    if (!text.equals("shift")) {
                                                                        break label256;
                                                                    }
                                                                    break label224;
                                                                case 109582100:
                                                                    if (!text.equals("sneak")) {
                                                                        break label256;
                                                                    }
                                                                    break label224;
                                                                case 686990426:
                                                                    if (!text.equals("jumpatend")) {
                                                                        break label256;
                                                                    }
                                                                    break;
                                                                case 1082936056:
                                                                    if (!text.equals("allowmovement")) {
                                                                        break label256;
                                                                    }
                                                                    break label223;
                                                                default:
                                                                    break label256;
                                                            }
                                                            routeWaypoint3 = EtherwarpWaypoint.copyWithDefaults((EtherwarpWaypoint) routeWaypoint5, null, null, null, boolVal, 7, null);
                                                            break label225;
                                                        }
                                                        routeWaypoint3 = EtherwarpWaypoint.copyWithDefaults((EtherwarpWaypoint) routeWaypoint5, null, null, boolVal, null, 11, null);
                                                        break label225;
                                                    }
                                                    routeWaypoint3 = EtherwarpWaypoint.copyWithDefaults((EtherwarpWaypoint) routeWaypoint5, null, boolVal, null, null, 13, null);
                                                }
      routeWaypoint6 = routeWaypoint3;
                                           }
                                           case zip.nebula.client.feature.routes.waypoint.WaitTimeWaypoint _ -> {
      if (!Objects.equals(text, "delay")) {
                                                    NebulaChatLogger.processTextPrimary("Unknown config key: " + str + ". Available: delay");
                                                    return;
                                                }
      WaitTimeWaypoint waitTimeWaypoint = (WaitTimeWaypoint) routeWaypoint5;
      Duration duration = this.resolveCooldownDuration(str2);
      if (duration == null) {
                                                    return;
                                                }
      routeWaypoint6 = WaitTimeWaypoint.copyWithDefaults(waitTimeWaypoint, null, KotlinStdlib.durationUnbox(duration), 1, null);
                                           }
                                           case zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint _ -> {
      WaitForPositionWaypoint waitForPositionWaypoint;
      if (Objects.equals(text, "distance")) {
                                                    WaitForPositionWaypoint waitForPositionWaypoint2 = (WaitForPositionWaypoint) routeWaypoint5;
                                                    Double parsedDouble = StringsKt.toDoubleOrNull(str2);
                                                    if (parsedDouble == null) {
                                                        break label277;
                                                    }
                                                    Double value4 = parsedDouble;
                                                    double value5 = value4.doubleValue();
                                                    Object obj = null;
                                                    WaitForPositionWaypoint waitForPositionWaypoint3 = waitForPositionWaypoint2;
                                                    boolean flag = value5 > 0.0 && Math.abs(value5) <= Double.MAX_VALUE;
                                                    parsedDouble = flag ? value4 : null;
                                                    if ((flag ? value4 : null) == null) {
                                                        break label277;
                                                    }
                                                    waitForPositionWaypoint = WaitForPositionWaypoint.copyWithDefaults(waitForPositionWaypoint3, (BlockPos) obj, parsedDouble, 0L, null, false, 29, null);
                                                } else {
                                                    if (!Objects.equals(text, "timeout")) {
                                                        NebulaChatLogger.processTextPrimary("Unknown config key: " + str + ". Available: distance, timeout");
                                                        return;
                                                    }
                                                    WaitForPositionWaypoint waitForPositionWaypoint4 = (WaitForPositionWaypoint) routeWaypoint5;
                                                    Duration duration2 = this.resolveCooldownDuration(str2);
                                                    if (duration2 == null) {
                                                        return;
                                                    }
                                                    waitForPositionWaypoint = WaitForPositionWaypoint.copyWithDefaults(waitForPositionWaypoint4, null, 0.0, KotlinStdlib.durationUnbox(duration2), null, false, 27, null);
                                                }
      routeWaypoint6 = waitForPositionWaypoint;
                                           }
                                           case zip.nebula.client.feature.routes.waypoint.ItemPlaceWaypoint _ -> {
      label207: {
                                                    switch(text.hashCode()) {
                                                        case -1178661010:
                                                            if (!text.equals("itemid")) {
                                                                break label278;
                                                            }
                                                            break;
                                                        case -546109589:
                                                            if (!text.equals("cooldown")) {
                                                                break label278;
                                                            }
                                                            ItemPlaceWaypoint itemPlaceWaypoint = (ItemPlaceWaypoint) routeWaypoint5;
                                                            Duration duration3 = this.resolveCooldownDuration(str2);
                                                            if (duration3 == null) {
                                                                return;
                                                            }
                                                            routeWaypoint4 = ItemPlaceWaypoint.copyWithDefaults(itemPlaceWaypoint, null, null, KotlinStdlib.durationUnbox(duration3), false, 11, null);
                                                            break label207;
                                                        case 3242771:
                                                            if (!text.equals("item")) {
                                                                break label278;
                                                            }
                                                            break;
                                                        default:
                                                            break label278;
                                                    }
                                                    routeWaypoint4 = ItemPlaceWaypoint.copyWithDefaults((ItemPlaceWaypoint) routeWaypoint5, null, str2, 0L, false, 13, null);
                                                }
      routeWaypoint6 = routeWaypoint4;
                                           }
                                           case null, default -> {
      throw new NoWhenBranchMatchedException();
                                           }
                                        }
                                        RouteWaypoint routeWaypoint7 = routeWaypoint6;
                                        RouteEditorFeature.INSTANCE.processCountPrimaryAlt(idx - 1, routeWaypoint7);
                                        NebulaChatLogger.processTextInternal("Set " + str + "=" + str2 + " on waypoint #" + idx);
                                        return;
                                    }
                                    NebulaChatLogger.processTextPrimary("Unknown config key: " + str + ". Available: item, cooldown");
                                    return;
                                }
                                NebulaChatLogger.processTextPrimary("Distance must be a positive number");
                                return;
                            }
                            NebulaChatLogger.processTextPrimary("Unknown config key: " + str + ". Available: sneak, movement, jumpatend");
                            return;
                        }
                        NebulaChatLogger.processTextPrimary("Unknown config key: " + str + ". Available: sneak, movement, jumpatend, reachdistance");
                        return;
                    }
                    NebulaChatLogger.processTextPrimary("Unknown config key: " + str + ". Available: sneak, movement, jumpatend, reachdistance");
                    return;
                }
            }
        }
        NebulaChatLogger.processTextPrimary("Waypoint #" + idx + " does not exist");
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "name")
    public final void executeName(@Arg("name") @Quoted String str) {
        if (this.resolveBuilderSession() != null && RouteEditorFeature.INSTANCE.isText(str)) {
            NebulaChatLogger.processTextInternal("Set route name to \"" + str + "\"");
        }
    }

    private Double resolveDefault(String str) {
        Double value;
        if (StringsKt.equals(str, "default", true)) {
            value = 0.5;
        } else {
            value = StringsKt.toDoubleOrNull(str);
            if (value != null) {
                Double value2 = value;
                double value3 = value2.doubleValue();
                value = Math.abs(value3) <= Double.MAX_VALUE ? value2 : null;
            } else {
                value = null;
            }
        }
        Double value4 = value;
        if (value4 == null) {
            NebulaChatLogger.processTextPrimary("Reach distance must be a number or default");
            return null;
        } else if (value4 <= 0.0) {
            NebulaChatLogger.processTextPrimary("Reach distance must be positive");
            return null;
        } else {
            return value4;
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "clear")
    public final void executeClear() {
        if (this.resolveBuilderSession() != null) {
            RouteEditorFeature.INSTANCE.processTargetSecondary();
            NebulaChatLogger.processText("Cleared all waypoints");
        }
    }

    

    public static enum Mode {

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

    public static enum PrimaryMode {

        Simple, Warp, Island, Mining, Foraging;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


        public static EnumEntries getEntries() {
            return ENTRIES;
        }
    }
}
