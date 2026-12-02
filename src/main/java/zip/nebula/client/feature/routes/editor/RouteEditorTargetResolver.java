package zip.nebula.client.feature.routes.editor;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.event.RenderEvents.Render2DEvent;
import zip.nebula.client.feature.routes.engine.RouteBuilderCommand;
import zip.nebula.client.feature.routes.engine.RouteRenderingFeature;
import zip.nebula.client.feature.routes.waypoint.AotvWaypoint;
import zip.nebula.client.feature.routes.waypoint.EtherwarpWaypoint;
import zip.nebula.client.feature.routes.waypoint.ItemPlaceWaypoint;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.feature.routes.waypoint.WaitTimeWaypoint;
import zip.nebula.client.feature.routes.waypoint.WalkWaypoint;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;

final class RouteEditorTargetResolver {

    private RouteEditorTargetResolver() {
    }

    static Boolean canReachEtherwarp(RouteEditorFeature feature, BlockPos fromPos, BlockPos targetPos) {
        if (!MinecraftAccessor.getLevel().isLoaded(fromPos) || !MinecraftAccessor.getLevel().isLoaded(targetPos)) {
            return null;
        }
        Pair key = TuplesKt.to(fromPos, targetPos);
        Object cached = RouteEditorFeature.entryMap.get(key);
        if (cached != null) {
            return (Boolean) cached;
        }
        Boolean reachable = Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION,
            targetPos,
            resolveStandEyePosition(fromPos),
            false,
            0.0,
            0.0F,
            12,
            null
        ) != null;
        RouteEditorFeature.entryMap.put(key, reachable);
        return reachable;
    }

    static Vec3 resolveStandEyePosition(BlockPos pos) {
        VoxelShape collisionShape = MinecraftAccessor.getLevel()
            .getBlockState(pos)
            .getCollisionShape(MinecraftAccessor.getLevel(), pos);
        double maxY = collisionShape.isEmpty() ? 1.0 : collisionShape.max(Axis.Y);
        return new Vec3(pos.getX() + 0.5, pos.getY() + maxY + 1.27, pos.getZ() + 0.5);
    }

    static void onTickStart(RouteEditorFeature feature) {
        RouteDraft session = feature.getBuilderSession();
        if (session == null) {
            return;
        }
        RouteEditorFeature.count++;
        if (RouteEditorFeature.count % 200 == 0) {
            RouteEditorFeature.entryMap.clear();
        }
        if (session != RouteEditorFeature.builderSession || RouteEditorFeature.count % 20 == 0) {
            RouteEditorFeature.builderSession = session;
            feature.updateLookupMap(feature.resolveLookupMap(session));
        }
    }

    static void onRender2D(RouteEditorFeature feature, Render2DEvent event) {
        if (feature.getBuilderSession() == null || feature.hasState()) {
            return;
        }
        Pair status = feature.resolvePair();
        if (status == null) {
            return;
        }
        String text = (String) status.component1();
        Color color = (Color) status.component2();
        event.getDrawContext().centeredText(
            MinecraftAccessor.getInstance().font,
            text,
            event.getScreenWidth() / 2,
            event.getScreenHeight() / 2 + 12,
            color.getRGB()
        );
    }

    static Color resolveModeAccentColor(RouteEditorFeature.Mode mode) {
        RouteBuilderCommand.Mode builderMode = mode.getNestedState();
        if (builderMode != null) {
            return RouteRenderingFeature.INSTANCE.resolveAccentColor(builderMode);
        }
        return mode == RouteEditorFeature.Mode.Anchor
            ? RouteRenderingFeature.INSTANCE.getAnchorColor()
            : RouteRenderingFeature.INSTANCE.getTreeCenterColor();
    }

    static List<RouteEditorFeature.Mode> resolveAvailableModes(RouteBuilderCommand.PrimaryMode primaryMode) {
        List<RouteEditorFeature.Mode> available = new ArrayList<>();
        for (Object item : RouteEditorFeature.Mode.getEntries()) {
            RouteEditorFeature.Mode mode = (RouteEditorFeature.Mode) item;
            boolean supported = switch (mode) {
                case Anchor -> primaryMode == RouteBuilderCommand.PrimaryMode.Mining;
                case TreeCenter -> primaryMode == RouteBuilderCommand.PrimaryMode.Foraging;
                default -> true;
            };
            if (supported) {
                available.add(mode);
            }
        }
        return available;
    }

    static RouteWaypoint createDefaultWaypoint(RouteBuilderCommand.Mode mode, BlockPos pos) {
        return switch (mode) {
            case Walk -> new WalkWaypoint(pos);
            case Aotv -> new AotvWaypoint(pos);
            case Etherwarp -> new EtherwarpWaypoint(pos);
            case WaitTime -> new WaitTimeWaypoint(pos, DurationKt.toDuration(1, DurationUnit.SECONDS), null);
            case WaitForPosition -> new WaitForPositionWaypoint(
                pos,
                5.0,
                DurationKt.toDuration(10, DurationUnit.SECONDS)
            );
            case ItemPlace -> new ItemPlaceWaypoint(
                pos,
                SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getMainHandItem())
            );
        };
    }

    static RouteEditorFeature.Aim resolveAimTarget(RouteEditorFeature feature) {
        BlockHitResult hitResult = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE,
            MinecraftAccessor.getPlayer().getEyePosition(),
            Rotation.COMPANION.getRotationSecondary(),
            100.0,
            true,
            false,
            false,
            false,
            null,
            240,
            null
        );
        if (hitResult.getType() == Type.MISS) {
            return null;
        }
        Boolean canLand = feature.getState() == RouteEditorFeature.Mode.Etherwarp
            ? RaycastUtil.INSTANCE.isValidEtherwarpTarget(hitResult.getBlockPos())
            : null;
        return new RouteEditorFeature.Aim(hitResult.getBlockPos(), canLand);
    }

    static Integer findTreeCenterIndex(RouteEditorFeature feature, BlockPos pos) {
        RouteDraft session = feature.getBuilderSession();
        if (session == null || session.getType() != RouteBuilderCommand.PrimaryMode.Foraging) {
            return null;
        }
        for (Object obj : session.getTreeCenters().entrySet()) {
            Entry entry = (Entry) obj;
            if (Objects.equals(entry.getValue(), pos)) {
                return (Integer) entry.getKey();
            }
        }
        return null;
    }

    static Integer findAnchorWaypointIndex(RouteEditorFeature feature, BlockPos pos) {
        RouteDraft session = feature.getBuilderSession();
        if (session == null || session.getType() != RouteBuilderCommand.PrimaryMode.Mining) {
            return null;
        }
        Iterable candidateIndices = CollectionsKt.plus(
            CollectionsKt.listOf(feature.getCount()),
            session.getAnchors().keySet()
        );
        for (Object obj : candidateIndices) {
            int idx = ((Number) obj).intValue();
            List anchors = (List) session.getAnchors().get(idx);
            if (anchors != null && anchors.contains(pos)) {
                return idx;
            }
        }
        return null;
    }

    static Integer findWaypointIndexAtPos(RouteEditorFeature feature, BlockPos pos) {
        RouteDraft session = feature.getBuilderSession();
        if (session == null) {
            return null;
        }
        RouteWaypoint selected = (RouteWaypoint) CollectionsKt.getOrNull(session.getWaypoints(), feature.getCount());
        if (selected != null && Objects.equals(selected.getPos(), pos)) {
            return feature.getCount() >= 0 ? feature.getCount() : null;
        }
        List waypoints = session.getWaypoints();
        ListIterator iterator = waypoints.listIterator(waypoints.size());
        while (iterator.hasPrevious()) {
            RouteWaypoint waypoint = (RouteWaypoint) iterator.previous();
            if (Objects.equals(waypoint.getPos(), pos)) {
                int foundIndex = iterator.nextIndex();
                return foundIndex >= 0 ? foundIndex : null;
            }
        }
        return null;
    }
}
