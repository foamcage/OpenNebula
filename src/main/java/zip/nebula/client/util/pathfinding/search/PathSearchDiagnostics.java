package zip.nebula.client.util.pathfinding.search;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.routes.engine.PathfindingSettingsFeature;
import zip.nebula.client.feature.routes.waypoint.RouteJump;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.rotation.core.LookPoint;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.engine.PathPoint;
import zip.nebula.client.util.pathfinding.engine.PathfinderSessionLogger;
import zip.nebula.client.util.pathfinding.engine.SmoothRules;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.grid.PathNode;
import zip.nebula.client.util.pathfinding.walk.ParkourJump;
import zip.nebula.client.util.pathfinding.walk.WalkCosts;
import zip.nebula.client.util.pathfinding.walk.WalkPath;
public final class PathSearchDiagnostics {

    public static final PathSearchDiagnostics INSTANCE = new PathSearchDiagnostics();


    public static WalkPath invokeWithDefaults(PathSearchDiagnostics pathSearchDiagnostics, Vec3 vec, List list, float floatVal, int idx, boolean flag, boolean flag2, int index, Object obj) {
        if ((index & 32) != 0) {
            flag2 = false;
        }
        return pathSearchDiagnostics.resolvePosition(vec, list, floatVal, idx, flag, flag2);
    }


    public final PathResult findPosition(Vec3 vec, Vec3 vec2, long longVal, Vec3 vec3, Vec3 vec4, boolean flag, boolean flag2) {
        PathSearchDiagnostics.PositionEntry positionEntry = this.createFindingPath(vec, vec2, vec3, vec4, flag, longVal, flag2);
        return this.resolvePath(positionEntry, this.findTarget(positionEntry));
    }

    public final PathSearchDiagnostics.PrimaryPositionEntry resolvePosition(Vec3 vec, Vec3 vec2) {
        Pair pair = PathGeometryHelper.INSTANCE.snapToWalkableSurface(vec);
        Vec3 vec3 = (Vec3) pair.component1();
        Vec3 vec4 = (Vec3) pair.component2();
        Pair pair2 = PathGeometryHelper.INSTANCE.snapToWalkableSurface(vec2);
        Vec3 vec5 = (Vec3) pair2.component1();
        Vec3 vec6 = (Vec3) pair2.component2();
        return new PathSearchDiagnostics.PrimaryPositionEntry(vec3, vec4, vec5, vec6);
    }


    private List resolveItems(WalkPath walkPath) {
        if (walkPath.getTimes().size() != walkPath.getRaw().size()) {
            return CollectionsKt.emptyList();
        } else {
            ArrayList list = new ArrayList(walkPath.getNodes().size());
            int idx = 0;
            for (PathPoint pathPoint : ((Iterable<PathPoint>)(walkPath.getNodes()))) {
                while (idx < walkPath.getRaw().size() && !Objects.equals(((PathPoint) walkPath.getRaw().get(idx)).getBlock(), pathPoint.getBlock())) {
                    idx++;
                }
                if (idx >= walkPath.getRaw().size()) {
                    return CollectionsKt.emptyList();
                }
                list.add(walkPath.getTimes().get(idx));
                idx++;
            }
            return list;
        }
    }

    public static final String resolveText(WalkPath walkPath) {
        return "";
    }

    public final PathSearchDiagnostics.PositionEntry createFindingPath(Vec3 vec, Vec3 vec2, Vec3 vec3, Vec3 vec4, boolean flag, long longVal, boolean flag2) {
        PathfinderSessionLogger.INSTANCE.applyText("Finding path from " + vec + " to " + vec2);
        return new PathSearchDiagnostics.PositionEntry(vec, vec2, vec3, vec4, flag, PathfindingSettingsFeature.INSTANCE.resolvePhysicsProfile(flag2), this.findTarget(), new SearchBudget((int) RangesKt.coerceIn(KotlinStdlib.durationInWholeMillis(longVal), 1L, 2147483647L)));
    }

    private List resolveItemsAlt(List list) {
        ArrayList list2 = new ArrayList(list.size() * 8);
        KeyNode keyNode = (KeyNode) CollectionsKt.firstOrNull(list);
        if (keyNode == null) {
            return list2;
        } else {
            KeyNode keyNode2 = keyNode;
            list2.add(new LookPoint(keyNode2.getX(), keyNode2.getY() + 1.62, keyNode2.getZ(), 0));
            int idx = 1;
            for (int i = list.size(); idx < i; idx++) {
                Vec3 vec = ((KeyNode) list.get(idx - 1)).createPosition();
                Vec3 vec2 = ((KeyNode) list.get(idx)).createPosition();
                int index = RangesKt.coerceAtLeast((int) (vec.distanceTo(vec2) * 2.0), 1);
                int index2 = 1;
                for (; index2 <= index; index2++) {
                        Vec3 vec3 = vec.lerp(vec2, (double) index2 / (double) index);
                        list2.add(new LookPoint(vec3.x, vec3.y + 1.62, vec3.z, idx));
                                        }
            }
            return list2;
        }
    }

    public final WalkPath resolvePosition(Vec3 vec, List list, float floatVal, int idx, boolean flag, boolean flag2) {
        return NativePathfinderBridge.findWalkPathDefault(NativePathfinderBridge.INSTANCE, vec, list, PathfindingSettingsFeature.INSTANCE.resolvePhysicsProfile(flag), floatVal, flag2, null, new SearchBudget(0, idx, 0, 5, null), null, 160, null);
    }

    private PathNode createPathPoint(PathPoint pathPoint) {
        return new PathNode((double) pathPoint.getBlock().getX(), (double) pathPoint.getBlock().getY(), (double) pathPoint.getBlock().getZ(), this.resolveItemsExtra(pathPoint), pathPoint.getFeet().y, pathPoint.isStateFallback(), pathPoint.isState(), pathPoint.isStateSecondary());
    }

    public final SmoothRules findTarget() {
        return switch(SkyBlockProfileTracker.INSTANCE.getEntry()) {
            case THE_RIFT ->
                new SmoothRules(true);
            case DWARVEN_MINES ->
                new SmoothRules(CollectionsKt.listOf(new AABB(160.0, 149.0, 31.0, 161.0, 150.0, 39.0)));
            default ->
                new SmoothRules(false, null, 3, null);
        };
    }

    private PathResult resolveWalkPath(WalkPath walkPath, Vec3 vec, Vec3 vec2, String str, Function1 callback) {
        Object obj = null;
        Object item3 = null;
        if (walkPath != null && walkPath.isEnabled() && !walkPath.getNodes().isEmpty()) {
            List nodes = walkPath.getNodes();
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(nodes, 10));
            for (Object item : nodes) {
                PathPoint pathPoint = (PathPoint) item;
                list.add(INSTANCE.createPathPointPrimary(pathPoint));
            }
            List list2 = CollectionsKt.toMutableList((List) list);
            if (vec != null) {
                list2.set(0, ((KeyNode) list2.get(0)).resolvePosition(vec));
            }
            if (vec2 != null) {
                list2.set(CollectionsKt.getLastIndex(list2), ((KeyNode) CollectionsKt.last(list2)).resolvePosition(vec2));
            }
            Iterable raw = walkPath.getRaw();
            Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(raw, 10));
            for (Object item2 : raw) {
                PathPoint pathPoint2 = (PathPoint) item2;
                list3.add(INSTANCE.createPathPoint(pathPoint2));
            }
            String text;
            String text2;
            PathfinderSessionLogger pathfinderSessionLogger;
            int idx;
            int index;
            int index2;
            Object item4;
            label49: {
                nodes = (List) list3;
                obj = this.resolveItems(walkPath, list2);
                item3 = this.resolveItems(walkPath);
                pathfinderSessionLogger = PathfinderSessionLogger.INSTANCE;
                text = str;
                idx = list2.size();
                index = nodes.size();
                index2 = ((java.util.Collection)(obj)).size();
                item4 = callback.invoke(walkPath);
                Float amount = (Float) CollectionsKt.lastOrNull(((Iterable)(item3)));
                if (amount != null) {
                    float amount2 = amount.floatValue();
                    Object item5 = item4;
                    int index3 = index2;
                    int index4 = index;
                    int index5 = idx;
                    PathfinderSessionLogger pathfinderSessionLogger2 = pathfinderSessionLogger;
                    String text3 = "%.0f ticks";
                    Object[] objs = new Object[] { amount2 };
                    String formatted = String.format(text3, objs);
                    pathfinderSessionLogger = pathfinderSessionLogger2;
                    text = str;
                    idx = index5;
                    index = index4;
                    index2 = index3;
                    item4 = item5;
                    text2 = formatted;
                    if (formatted != null) {
                        break label49;
                    }
                }
                text2 = "none (" + walkPath.getTimes().size() + " times)";
            }
            String text4 = text2;
            Object item6 = item4;
            int index6 = index2;
            int index7 = index;
            int index8 = idx;
            pathfinderSessionLogger.applyText(text + ": " + index8 + " nodes over " + index7 + " surfaces, " + index6 + " jumps, " + item6 + "guide " + text4);
            return new PathResult(nodes, list2, this.resolveItemsAlt(list2), ((java.util.List)(obj)), ((java.util.List)(item3)));
        } else {
            String text5;
            label70: {
                if (walkPath != null) {
                    PathSearchStatus stop = walkPath.getStop();
                    if (stop != null) {
                        text5 = stop.getLabel();
                        if (text5 != null) {
                            break label70;
                        }
                    }
                }
                text5 = "the search threw";
            }
            PathfinderSessionLogger.INSTANCE.applyText("No path: " + text5);
            return null;
        }
    }

    public final boolean isPosition(Vec3 vec, Vec3 vec2, int idx, float floatVal, boolean flag) {
        return invokeWithDefaults(this, vec, CollectionsKt.listOf(vec2), floatVal, idx, flag, false, 32, null).isEnabled();
    }

    public static final String resolveExpanded(WalkPath walkPath) {
        return walkPath.getExpanded() + " expanded, ";
    }

    static {
    }

    private List resolveItems(WalkPath walkPath, List list) {
        ArrayList list2 = new ArrayList(walkPath.getJumps().size());
        int idx = 0;
        for (ParkourJump parkourJump : ((Iterable<ParkourJump>)(walkPath.getJumps()))) {
            Object orNull = CollectionsKt.getOrNull(walkPath.getRaw(), parkourJump.getLanding());
            if (orNull != null) {
                PathPoint pathPoint = ((PathPoint) orNull);
                orNull = CollectionsKt.getOrNull(walkPath.getRaw(), parkourJump.getLanding() - 1);
                if (orNull != null) {
                    PathPoint pathPoint2 = ((PathPoint) orNull);
                    Iterable iterable = RangesKt.until(idx + 1, list.size());
                    Iterator it = iterable.iterator();
                    while (true) {
                        if (it.hasNext()) {
                            Object obj = it.next();
                            int index = ((Number) obj).intValue();
                            if (!Objects.equals(((KeyNode) list.get(index)).getKey(), INSTANCE.resolveItemsExtra(pathPoint))) {
                                continue;
                            }
                            orNull = obj;
                        } else {
                            orNull = null;
                        }
                        Object intVal = (orNull);
                        if ((java.lang.Integer)(orNull) != null) {
                            int index2 = ((Integer) intVal);
                            if (!Objects.equals(((KeyNode) list.get(index2 - 1)).getKey(), this.resolveItemsExtra(pathPoint2))) {
                                PathfinderSessionLogger.INSTANCE.applyText("PARKOUR jump onto " + pathPoint.getBlock() + " lost its takeoff " + pathPoint2.getBlock() + " in smoothing");
                            } else {
                                list2.add(new RouteJump(parkourJump, index2 - 1, index2));
                                idx = index2;
                            }
                        }
                        break;
                    }
                }
            }
        }
        return list2;
    }

    public final PathResult resolvePath(PathSearchDiagnostics.PositionEntry positionEntry, WalkPath walkPath2) {
        return this.resolveWalkPath(walkPath2, positionEntry.getSecondaryPosition(), positionEntry.getAlternatePosition(), "Path", ((kotlin.jvm.functions.Function1) walkPath -> PathSearchDiagnostics.resolveExpanded((WalkPath) walkPath)));
    }

    private List resolveItemsExtra(PathPoint pathPoint) {
        Integer[] intVals = new Integer[] { pathPoint.getBlock().getX(), pathPoint.getBlock().getY(), pathPoint.getBlock().getZ() };
        return CollectionsKt.listOf(intVals);
    }

    public final WalkPath findTarget(PathSearchDiagnostics.PositionEntry positionEntry) {
        Object obj;
        try {
            obj = this;
            obj = KotlinResultUtils.of(NativePathfinderBridge.findWalkPathDefault(NativePathfinderBridge.INSTANCE, positionEntry.getPosition(), CollectionsKt.listOf(positionEntry.getPrimaryPosition()), positionEntry.getClientClass(), 0.0F, positionEntry.isEnabled(), positionEntry.getPrimaryClientClass(), positionEntry.getSecondaryClientClass(), null, 136, null));
        } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
        }
        Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
        if (ex != null) {
            obj = ex;
            PathfinderSessionLogger.INSTANCE.applyText("Walk search failed: " + obj);
        }
        return (WalkPath) (KotlinResultUtils.isFailure(obj) ? null : obj);
    }

    public final PathResult resolveWalkSegment(WalkPath walkPath2) {
        return this.resolveWalkPath(walkPath2, null, null, "Walk segment", ((kotlin.jvm.functions.Function1) walkPath -> PathSearchDiagnostics.resolveText((WalkPath) walkPath)));
    }

    public final PathSearchDiagnostics.PrimaryPositionEntry resolvePosition(Vec3 vec) {
        PathGeometryHelper.INSTANCE.refreshFootPos();
        Pair pair = PathGeometryHelper.INSTANCE.snapToWalkableSurface(PathGeometryHelper.INSTANCE.resolveStartPos(PathGeometryHelper.INSTANCE.getLastFootPos()));
        Vec3 vec2 = (Vec3) pair.component1();
        Vec3 vec3 = (Vec3) pair.component2();
        Pair pair2 = PathGeometryHelper.INSTANCE.snapToWalkableSurface(vec);
        Vec3 vec4 = (Vec3) pair2.component1();
        Vec3 vec5 = (Vec3) pair2.component2();
        return new PathSearchDiagnostics.PrimaryPositionEntry(vec2, vec3, vec4, vec5);
    }


    private KeyNode createPathPointPrimary(PathPoint pathPoint) {
        return new KeyNode(pathPoint.getFeet().x, pathPoint.getFeet().y, pathPoint.getFeet().z, this.resolveItemsExtra(pathPoint), CollectionsKt.emptyList(), pathPoint.getFeet().y, pathPoint.isStateSecondary(), pathPoint.isStatePrimary(), pathPoint.isState(), pathPoint.isStateFallback(), pathPoint.isStateAlternate());
    }

    public static final class PositionEntry {

        public final Vec3 position;

        public final Vec3 primaryPosition;

        public final Vec3 secondaryPosition;

        public final Vec3 alternatePosition;

        public final boolean enabled;

        public final WalkCosts clientClass;

        public final SmoothRules primaryClientClass;

        public final SearchBudget secondaryClientClass;

        @JvmField
        public static final int COUNT = 8;

        public PositionEntry(Vec3 position2, Vec3 primaryPosition2, Vec3 secondaryPosition2, Vec3 alternatePosition2, boolean enabled2, WalkCosts clientClass2, SmoothRules primaryClientClass2, SearchBudget secondaryClientClass2) {
            this.position = position2;
            this.primaryPosition = primaryPosition2;
            this.secondaryPosition = secondaryPosition2;
            this.alternatePosition = alternatePosition2;
            this.enabled = enabled2;
            this.clientClass = clientClass2;
            this.primaryClientClass = primaryClientClass2;
            this.secondaryClientClass = secondaryClientClass2;
        }

        public final Vec3 getPosition() {
            return this.position;
        }

        public final Vec3 getPrimaryPosition() {
            return this.primaryPosition;
        }

        public final Vec3 getSecondaryPosition() {
            return this.secondaryPosition;
        }

        public final Vec3 getAlternatePosition() {
            return this.alternatePosition;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }

        public final WalkCosts getClientClass() {
            return this.clientClass;
        }

        public final SmoothRules getPrimaryClientClass() {
            return this.primaryClientClass;
        }

        public final SearchBudget getSecondaryClientClass() {
            return this.secondaryClientClass;
        }
    }

    public static final class PrimaryPositionEntry {

        public final Vec3 position;

        public final Vec3 primaryPosition;

        public final Vec3 secondaryPosition;

        public final Vec3 alternatePosition;

        @JvmField
        public static final int COUNT = 8;

        public PrimaryPositionEntry(Vec3 position2, Vec3 primaryPosition2, Vec3 secondaryPosition2, Vec3 alternatePosition2) {
            this.position = position2;
            this.primaryPosition = primaryPosition2;
            this.secondaryPosition = secondaryPosition2;
            this.alternatePosition = alternatePosition2;
        }

        public final Vec3 getPosition() {
            return this.position;
        }

        public final Vec3 getSecondaryPosition() {
            return this.secondaryPosition;
        }
    }

    
}
