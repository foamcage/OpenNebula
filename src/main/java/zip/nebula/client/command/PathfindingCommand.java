package zip.nebula.client.command;

import zip.nebula.client.util.pathfinding.settings.EtherwarpSettings;
import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.permission.Permission;
import java.awt.Color;
import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.routes.engine.TravelWeightsFeature;
import zip.nebula.client.module.misc.PathfindingModule;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.aotv.AotvCastTracker;
import zip.nebula.client.util.pathfinding.flight.FlightObstructionChecker;
import zip.nebula.client.util.pathfinding.flight.FlightRouteController;
import zip.nebula.client.util.pathfinding.engine.ModeWeights;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.engine.PathExecutorProfiler;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.engine.PathOverlayRenderer;
import zip.nebula.client.util.pathfinding.engine.PathPoint;
import zip.nebula.client.util.pathfinding.search.PathSearchStatus;
import zip.nebula.client.util.pathfinding.engine.PathSegment;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfinderTuningLoader;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.physics.PlayerSimulatorParityChecker;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.engine.SurfaceInfo;
import zip.nebula.client.util.pathfinding.engine.VecPathTarget;
import zip.nebula.client.util.pathfinding.walk.WalkPath;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
@Command(name = "nebula pathfinding", aliases = { "nebula path" })
public final class PathfindingCommand {

    public static final PathfindingCommand INSTANCE = new PathfindingCommand();

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "void")
    @Permission({ "nebula.dev" })
    public final void executeVoid(@Arg("x") int idx, @Arg("y") int index, @Arg("z") int offset) {
        Vec3 vec = new Vec3((double) idx, (double) index, (double) offset);
        List list = PathGeometryHelper.INSTANCE.findAdjacentDropOffs(WorldUtils.toBlockPos(vec));
        NebulaChatLogger.processTextInternal("Found " + list.size() + " voids around " + vec);
        for (BlockPos pos : ((Iterable<BlockPos>)(list))) {
            NebulaChatLogger.processTextSecondary(" - " + pos);
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "blocks")
    @Permission({ "nebula.alpha" })
    public final void executeBlocks() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            Vec3 vec = player.position();
            if (vec != null) {
                Vec3 vec2 = vec;
                NebulaChatLogger.processTextSecondary("Mapping walk surfaces around you (up to 1,000)...");
                CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new PathfindingCommand.AsyncFetchCoroutine(vec2, null));
                return;
            }
        }
        NebulaChatLogger.processTextPrimary("Player is unavailable");
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "tune")
    @Permission({ "nebula.dev" })
    public final void executeTune(@Arg("name") String str, @Arg("value") String str2) {
        if (!NebulaClient.INSTANCE.isDevUser()) {
            NebulaChatLogger.processTextPrimary("Pathfinder tuning only works in dev builds.");
        } else {
            Float amount;
            if (StringsKt.equals(str2, "default", true)) {
                amount = null;
            } else {
                amount = StringsKt.toFloatOrNull(str2);
                if (amount == null) {
                    NebulaChatLogger.processTextPrimary("\"" + str2 + "\" isn't a number or \"default\"");
                    return;
                }
            }
            Float amount2 = amount;
            if (!PathfinderTuningLoader.INSTANCE.canText(str, amount2)) {
                NebulaChatLogger.processTextPrimary("Unknown tuning value " + str);
            } else {
                Object obj = amount2;
                if (amount2 == null) {
                    obj = "default";
                }
                NebulaChatLogger.processTextInternal(str + " = " + obj);
            }
        }
    }

    private void handlePathOptions(SpatialTarget spatialTarget, Optional optional) {
        PathfindingCommand.ParsedTravelFlags parsedTravelFlags = this.resolveParsedTravelFlags(optional);
        if (parsedTravelFlags != null) {
            PathfindingCommand.ParsedTravelFlags parsedTravelFlags2 = parsedTravelFlags;
            long nowNanos = System.nanoTime();
            PathfindingEngine.Settings settings = PathfindingEngine.Settings.copyWithDefaults(parsedTravelFlags2.getParsedTravelFlags(), ((Runnable) () -> PathfindingCommand.formatPathOptions(spatialTarget, nowNanos)), ((kotlin.jvm.functions.Function1) str -> PathfindingCommand.handleText((java.lang.String) str)), null, 0.0, null, null, 0.0, false, 0L, null, null, null, null, null, null, null, false, 131068, null);
            PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spatialTarget, parsedTravelFlags2.getTravelModes(), settings, null, 8, null);
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "aotvcal start")
    @Permission({ "nebula.dev" })
    public final void executeAotvcalStart() {
        AotvCastTracker.INSTANCE.resetAotvCast();
        NebulaChatLogger.processTextSecondary("Recording Instant Transmission teleports: every teleport is compared with its predicted landing.");
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "calc block")
    @Permission({ "nebula.alpha" })
    public final void executeCalcBlock(@Arg("x") int idx, @Arg("y") int index, @Arg("z") int offset, @Arg("modes") Optional optional) {
        this.handlePathOptionsNow(SpatialTargetFactory.fromBlockPos(new BlockPos(idx, index, offset)), optional);
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "resetcache")
    public final void executeResetcache() {
        NebulaChatLogger.processTextInternal("Resetting cache may take a second.");
        PathfindingMapCache.INSTANCE.updateMapCacheNow();
        NebulaChatLogger.processTextInternal("Reset cache :)");
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "takeoff")
    @Permission({ "nebula.dev" })
    public final void executeTakeoff() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            NebulaChatLogger.processTextPrimary("Player is unavailable");
        } else {
            LocalPlayer player2 = player;
            Vec3 vec = player2.position();
            double value2 = FlightRouteController.COMPANION.resolveDistanceAlt(player2);
            FlightObstructionChecker flightObstructionChecker = new FlightObstructionChecker(player2.level(), player2);
            double value3 = flightObstructionChecker.resolvePosition(vec, value2);
            String str = "%.2f";
            Object[] objs = new Object[] { value2 };
            String formatted = String.format(str, objs);
            str = "%.2f";
            objs = new Object[] { value3 };
            String formatted2 = String.format(str, objs);
            boolean flag = player2.onGround();
            boolean flying = player2.getAbilities().flying;
            boolean hasPathfindingEngineSafe = PathfindingEngine.INSTANCE.hasPathfindingEngineSafe();
            boolean matched = flying;
            boolean matched2 = flag;
            String text2 = formatted2;
            String text3 = formatted;
            NebulaChatLogger.processTextSecondary("Takeoff at " + vec + ": rise " + text3 + ", up to a ceiling " + text2 + ", grounded=" + matched2 + ", flying=" + matched + ", canFly=" + hasPathfindingEngineSafe);
            if (FlightObstructionChecker.canFlightObstructionCheckerAlt(flightObstructionChecker, vec, vec.add(0.0, value3, 0.0), false, false, 12, null)) {
                NebulaChatLogger.processTextInternal("Takeoff clearance is clear.");
            } else {
                NebulaChatLogger.processTextPrimary("Takeoff clearance is blocked.");
                BlockPos targetPos = flightObstructionChecker.getTargetPos();
                if (targetPos != null) {
                    BlockPos pos = targetPos;
                    String text = player2.level().getBlockState(pos).getBlock().getName().getString();
                    int x = pos.getX();
                    int z = pos.getZ();
                    int y = pos.getY();
                    int idx = x;
                    String text4 = text;
                    NebulaChatLogger.processTextSecondary("Block: " + text4 + " at " + idx + ", " + y + ", " + z);
                } else {
                    NebulaChatLogger.processTextSecondary("The area is not fully loaded. Wait and check again.");
                }
            }
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "simparity start")
    @Permission({ "nebula.dev" })
    public final void executeSimparityStart(@Arg("ticks") int idx) {
        PlayerSimulatorParityChecker.INSTANCE.setParityChecker(idx);
        NebulaChatLogger.processTextSecondary("PlayerSimulator parity recording started; cyan = simulated, magenta = actual, orange = error.");
    }

    public static final Unit handleText(String str) {
        NebulaChatLogger.processTextPrimary("Travel stopped: " + str);
        return Unit.INSTANCE;
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "simparity stop")
    @Permission({ "nebula.dev" })
    public final void executeSimparityStop() {
        Iterable items = PlayerSimulatorParityChecker.INSTANCE.getItems();
        for (Object item : items) {
            String str = (String) item;
            NebulaChatLogger.processTextSecondary(str);
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "aotvcal stop")
    @Permission({ "nebula.dev" })
    public final void executeAotvcalStop() {
        Iterable items = AotvCastTracker.INSTANCE.getItems();
        for (Object item : items) {
            String str = (String) item;
            NebulaChatLogger.processTextSecondary(str);
        }
    }

    public static final void formatPathOptions(SpatialTarget spatialTarget, long longVal) {
        Vec3 targetPosition = spatialTarget.getTargetPosition();
        String str = "%.1f";
        Object[] objs = new Object[] { (double) (System.nanoTime() - longVal) / 1.0E9 };
        NebulaChatLogger.processTextInternal("Arrived at " + targetPosition + " in " + String.format(str, objs) + " s");
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "existsexact")
    @Permission({ "nebula.dev" })
    public final void executeExistsexact(@Arg("x1") int idx, @Arg("y1") int index, @Arg("z1") int offset, @Arg("x2") int step, @Arg("y2s") int cursor, @Arg("z2") int count) {
        Integer[] intVals = new Integer[] { idx, index, offset };
        List list = CollectionsKt.listOf(intVals);
        intVals = new Integer[] { step, cursor, count };
        NativePathfinderBridge.LineCheck lineCheck = PathGeometryHelper.INSTANCE.checkSegmentClearance(list, CollectionsKt.listOf(intVals));
        boolean isExists = lineCheck.isExists();
        boolean hasLiquid = lineCheck.hasLiquid();
        boolean hasBigYChange = lineCheck.hasBigYChange();
        boolean flag = isExists;
        NebulaChatLogger.processTextInternal("Straight walk clear: " + flag + " (big height change: " + hasBigYChange + ", water: " + hasLiquid + ")");
    }

    public static final Unit handlePreview(PathfindingEngine.Preview preview) {
        PathOverlayRenderer.INSTANCE.setComponent(preview);
        CharSequence str = KotlinStringUtils.joinToString(preview.getSegments(), ", ", ((kotlin.jvm.functions.Function1) pathSegment -> PathfindingCommand.formatCharSequence((PathSegment) pathSegment)));
        Object obj;
        if (str.length() == 0) {
            obj = "none";
        } else {
            obj = str;
        }
        String text;
        label31: {
            text = (String) obj;
            obj = preview.getTicks();
            if (obj != null) {
                float amount = ((Number) obj).floatValue();
                String text2 = "%.0f";
                Object[] objs = new Object[] { amount };
                obj = String.format(text2, objs) + " ticks";
                if (obj != null) {
                    break label31;
                }
            }
            obj = "no estimate";
        }
        String text3 = (String) obj;
        obj = preview.getStop();
        int count = preview.getSegments().size();
        String text4 = "%.1f";
        Object[] objs2 = new Object[] { preview.getMillis() };
        String formatted = String.format(text4, objs2);
        int expanded = preview.getExpanded();
        String text5 = formatted;
        int idx = count;
        String text6 = obj + ": " + idx + " segments (" + text + "), " + text3 + ", " + text5 + " ms, " + expanded + " expanded";
        if (preview.getSegments().isEmpty()) {
            NebulaChatLogger.processTextPrimary(text6);
        } else {
            NebulaChatLogger.processTextInternal(text6);
        }
        return Unit.INSTANCE;
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "perf")
    @Permission({ "nebula.alpha" })
    public final void executePerf() {
        NebulaChatLogger.processTextSecondary("Path executor timings: " + PathExecutorProfiler.INSTANCE.getNoPathExecutor());
        String activeLabel = PathExecutorProfiler.INSTANCE.getActiveLabel();
        if (activeLabel != null) {
            String str = activeLabel;
            NebulaChatLogger.processTextSecondary("Last slow event: " + str);
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "dumpmap")
    @Permission({ "nebula.alpha" })
    public final void executeDumpmap() {
        String str = null;
        File file;
        File file2;
        int idx;
        Vec3 vec;
        BlockPos pos;
        label39: {
            file = PathfindingMapCache.INSTANCE.getFile();
            Pair pair = PathfindingMapCache.resolvePairValue(PathfindingMapCache.INSTANCE, 0, 1, null);
            file2 = (File) pair.component1();
            idx = ((Number) pair.component2()).intValue();
            vec = MinecraftAccessor.getPlayer().position();
            HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
            if (hitResult instanceof BlockHitResult) {
                BlockHitResult blockHitResult = (hitResult instanceof BlockHitResult ? (BlockHitResult) hitResult : null);
                BlockHitResult blockHitResult2 = blockHitResult.getType() == HitResult.Type.BLOCK ? blockHitResult : null;
                if (blockHitResult2 != null) {
                    pos = blockHitResult2.getBlockPos();
                    break label39;
                }
            }
            pos = null;
        }
        double value2;
        double value3;
        double value4;
        String text;
        label33: {
            BlockPos pos2 = pos;
            str = file2.getName();
            value2 = vec.x;
            value3 = vec.y;
            value4 = vec.z;
            if (pos2 != null) {
                double z = vec.z;
                double y = vec.y;
                double x = vec.x;
                String text2 = str;
                String text3 = pos2.getX() + " " + pos2.getY() + " " + pos2.getZ() + " " + MinecraftAccessor.getLevel().getBlockState(pos2);
                str = text2;
                value2 = x;
                value3 = y;
                value4 = z;
                text = text3;
                if (text3 != null) {
                    break label33;
                }
            }
            text = "nothing";
        }
        String text4 = text;
        double value5 = value4;
        double value6 = value3;
        double value7 = value2;
        String text5 = str + ": from " + value7 + " " + value6 + " " + value5 + " looking at " + text4;
        KotlinReflectBridge.FilesKt_appendText$default(new File(file2.getParentFile(), "spots.txt"), text5 + "\n", null, 2, null);
        String absolutePath = file2.getAbsolutePath();
        String name = file.getName();
        String text6 = absolutePath;
        NebulaChatLogger.processTextInternal("Wrote " + idx + " chunks to " + text6 + " and the block table to " + name + ". Noted: " + text5);
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "obstacles")
    @Permission({ "nebula.dev" })
    public final void executeObstacles(@Arg("x1") int idx, @Arg("y1") int index, @Arg("z1") int offset, @Arg("x2") int step, @Arg("y2") int cursor, @Arg("z2") int limit) {
        Vec3 vec = new Vec3((double) idx, (double) index, (double) offset);
        Vec3 vec2 = new Vec3((double) step, (double) cursor, (double) limit);
        List list = PathGeometryHelper.INSTANCE.findStepBlockingNeighbors(WorldUtils.toBlockPos(vec), WorldUtils.toBlockPos(vec2));
        int count = list.size();
        NebulaChatLogger.processTextInternal("Found " + count + " obstacles between " + vec + " and " + vec2);
        for (BlockPos pos : ((Iterable<BlockPos>)(list))) {
            NebulaChatLogger.processTextSecondary(" - " + pos);
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "tune reset")
    @Permission({ "nebula.dev" })
    public final void executeTuneReset() {
        if (!NebulaClient.INSTANCE.isDevUser()) {
            NebulaChatLogger.processTextPrimary("Pathfinder tuning only works in dev builds.");
        } else {
            PathfinderTuningLoader.INSTANCE.updateTuningLoader();
            NebulaChatLogger.processTextInternal("Every tuning value is back to its default.");
        }
    }

    private void handlePathOptionsNow(SpatialTarget spatialTarget, Optional optional) {
        PathfindingCommand.ParsedTravelFlags parsedTravelFlags = this.resolveParsedTravelFlags(optional);
        if (parsedTravelFlags != null) {
            PathfindingCommand.ParsedTravelFlags parsedTravelFlags2 = parsedTravelFlags;
            NebulaChatLogger.processTextSecondary("Calculating " + parsedTravelFlags2.getTravelModes() + " to " + spatialTarget.getTargetPosition() + "...");
            PathfindingEngine.INSTANCE.dispatchNoPlayer(spatialTarget, parsedTravelFlags2.getTravelModes(), parsedTravelFlags2.getParsedTravelFlags(), ((kotlin.jvm.functions.Function1) str -> PathfindingCommand.handleTextNow((java.lang.String) str)), ((kotlin.jvm.functions.Function1) preview -> PathfindingCommand.handlePreview((PathfindingEngine.Preview) preview)));
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "simparity report")
    @Permission({ "nebula.dev" })
    public final void executeSimparityReport() {
        Iterable itemsNow = PlayerSimulatorParityChecker.INSTANCE.getItemsNow();
        for (Object item : itemsNow) {
            String str = (String) item;
            NebulaChatLogger.processTextSecondary(str);
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "dist")
    @Permission({ "nebula.alpha" })
    public final void executeDist(@Arg("x") int idx, @Arg("y") int index, @Arg("z") int offset) {
        SurfaceInfo surfaceInfo = NativePathfinderBridge.INSTANCE.querySurfaceAtPoint(new Vec3((double) idx + 0.5, (double) index + 1.0, (double) offset + 0.5));
        if (surfaceInfo == null) {
            NebulaChatLogger.processTextSecondary("No walk surface there");
        } else {
            SurfaceInfo surfaceInfo2 = surfaceInfo;
            Vec3 vec = new Vec3((double) surfaceInfo2.getBlock().getX() + 0.5, surfaceInfo2.getTop(), (double) surfaceInfo2.getBlock().getZ() + 0.5);
            NebulaChatLogger.processTextSecondary("Horizontal dist " + WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), vec));
            NebulaChatLogger.processTextSecondary("3d dist " + MinecraftAccessor.getPlayer().position().distanceTo(vec));
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "exists")
    @Permission({ "nebula.alpha" })
    public final void executeExists(@Arg("x") int idx, @Arg("y") int index, @Arg("z") int offset) {
        Vec3 vec = WorldUtils.topCenterOf(new BlockPos(idx, index, offset));
        CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new PathfindingCommand.ActiveAsyncFetchCoroutine(vec, null));
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "state")
    @Permission({ "nebula.dev" })
    public final void executeState(@Arg("x") int idx, @Arg("y") int index, @Arg("z") int offset) {
        BlockPos pos = new BlockPos(idx, index, offset);
        BlockState loadedBlockState = WorldUtils.getLoadedBlockState(pos);
        BlockState cachedBlockState = WorldUtils.getCachedBlockState(pos);
        NebulaChatLogger.processTextSecondary("State: " + loadedBlockState.getBlock().getName().getString() + "; Cached State: " + cachedBlockState.getBlock().getName().getString());
    }

    private PathfindingCommand.ParsedTravelFlags resolveParsedTravelFlags(Optional optional) {
      try {
        String str = ((String) optional.orElse("")).toLowerCase(Locale.ROOT);
        CharSequence text = str;
        Appendable sb = new StringBuilder();
        char ch = '\u0000';
        int idx = 0;
        for (int i = text.length(); idx < i; idx++) {
            char ch2 = text.charAt(idx);
            if (!KotlinStdlib.containsChar("wfealtzv", ch2, false, 2)) {
                sb.append(ch2);
            }
        }
        String text2 = ((StringBuilder) sb).toString();
        if (text2.length() > 0) {
            NebulaChatLogger.processTextPrimary("Unknown letters \"" + text2 + "\": use wfealtzv");
            return null;
        } else {
            boolean flag;
            label57: {
                if (!KotlinStdlib.containsChar(str, 'w', false, 2)) {
                    CharSequence text3 = str;
                    int index = 0;
                    flag = true;
                    for (; index < text3.length(); index++) {
                        ch = text3.charAt(index);
                        if (KotlinStdlib.containsChar("fea", ch, false, 2)) {
                            flag = false;
                            break;
                        }
                        }
                    if (!flag) {
                        flag = false;
                        break label57;
                    }
                }
                flag = true;
            }
            boolean matched = KotlinStdlib.containsChar(str, 'f', false, 2);
            boolean matched2 = KotlinStdlib.containsChar(str, 'e', false, 2);
            boolean matched3 = KotlinStdlib.containsChar(str, 'a', false, 2);
            boolean matched4 = KotlinStdlib.containsChar(str, 'l', false, 2);
            boolean matched5 = KotlinStdlib.containsChar(str, 't', false, 2);
            boolean matched6 = matched4;
            boolean matched7 = matched3;
            boolean matched8 = matched2;
            boolean matched9 = matched;
            boolean matched10 = flag;
            PathTravelModes pathTravelModes = new PathTravelModes(matched10, matched9, matched8, matched7, matched6, matched5);
            PathfindingEngine.Settings settings = new PathfindingEngine.Settings(new EtherwarpSettings(KotlinStdlib.containsChar(str, 'z', false, 2), 0.0, 0L, false, false, false, 62, null), KotlinStdlib.containsChar(str, 'v', false, 2) ? TravelWeightsFeature.INSTANCE.getModeWeights() : ModeWeights.COMPANION.getDefault());
            return new PathfindingCommand.ParsedTravelFlags(pathTravelModes, settings);
        }
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "exec block")
    @Permission({ "nebula.alpha" })
    public final void executeExecBlock(@Arg("x") int idx, @Arg("y") int index, @Arg("z") int offset, @Arg("modes") Optional optional) {
        this.handlePathOptions(SpatialTargetFactory.fromBlockPos(new BlockPos(idx, index, offset)), optional);
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "exec")
    @Permission({ "nebula.alpha" })
    public final void executeExec(@Arg("x") double doubleVal, @Arg("y") double doubleVal2, @Arg("z") double doubleVal3, @Arg("modes") Optional optional) {
        this.handlePathOptions(new VecPathTarget(new Vec3(doubleVal, doubleVal2, doubleVal3)), optional);
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "tune")
    @Permission({ "nebula.dev" })
    public final void executeTune() {
        if (!NebulaClient.INSTANCE.isDevUser()) {
            NebulaChatLogger.processTextPrimary("Pathfinder tuning only works in dev builds.");
        } else {
            Iterable iterable = NativePathfinderBridge.INSTANCE.listTuningParams();
            List list = CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         NativePathfinderBridge.TuningParam cmpTuningParam = (NativePathfinderBridge.TuningParam)_cmpA1;
         Comparable cmpComparable = cmpTuningParam.getValue() == cmpTuningParam.getDefaultValue();
         cmpTuningParam = (NativePathfinderBridge.TuningParam)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, cmpTuningParam.getValue() == cmpTuningParam.getDefaultValue());
      }));
            if (list.isEmpty()) {
                NebulaChatLogger.processTextSecondary("The pathfinder has no tuning values.");
            } else {
                for (NativePathfinderBridge.TuningParam tuningParam : ((Iterable<NativePathfinderBridge.TuningParam>)(list))) {
                    String str = tuningParam.getValue() != tuningParam.getDefaultValue() ? " (default " + tuningParam.getDefaultValue() + ")" : "";
                    String text = tuningParam.isBaked() ? " [rebuilds caches]" : "";
                    String name = tuningParam.getName();
                    String doc = tuningParam.getDoc();
                    float value = tuningParam.getValue();
                    NebulaChatLogger.processTextSecondary(name + " = " + value + str + text + ": " + doc);
                }
            }
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "sweepboxes reset")
    @Permission({ "nebula.dev" })
    public final void executeSweepboxesReset() {
        PathfindingModule.INSTANCE.setPrimaryItems(CollectionsKt.emptyList());
        NebulaChatLogger.processTextInternal("Stopped rendering swept player boxes.");
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "groundpos")
    @Permission({ "nebula.alpha" })
    public final void executeGroundpos() {
        NebulaChatLogger.processTextInternal("Ground pos " + MobHeadTextureUtil.resolveVecForEntity(MinecraftAccessor.getPlayer()));
        NebulaChatLogger.processTextInternal("Old ground pos " + MobHeadTextureUtil.resolveVecForEntityPrimary(MinecraftAccessor.getPlayer()));
        NebulaChatLogger.processTextInternal("Standing " + MobHeadTextureUtil.resolveBlockPosForEntity(MinecraftAccessor.getPlayer()));
        PathfindingModule.INSTANCE.getItems().add(MobHeadTextureUtil.resolveVecForEntity(MinecraftAccessor.getPlayer()));
        PathfindingModule.INSTANCE.getItems().add(WorldUtils.centerOf(MobHeadTextureUtil.resolveBlockPosForEntity(MinecraftAccessor.getPlayer())));
        if (MobHeadTextureUtil.resolveVecForEntityPrimary(MinecraftAccessor.getPlayer()) != null) {
            PathfindingModule.INSTANCE.getItems().add(MobHeadTextureUtil.resolveVecForEntityPrimary(MinecraftAccessor.getPlayer()));
        }
    }

    public static final Unit handleTextNow(String str) {
        NebulaChatLogger.processTextPrimary("Calc failed: " + str);
        return Unit.INSTANCE;
    }

    public static final CharSequence formatCharSequence(PathSegment pathSegment) {
        return INSTANCE.formatWalk(pathSegment);
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "calc")
    @Permission({ "nebula.alpha" })
    public final void executeCalc(@Arg("x") double doubleVal, @Arg("y") double doubleVal2, @Arg("z") double doubleVal3, @Arg("modes") Optional optional) {
        this.handlePathOptionsNow(new VecPathTarget(new Vec3(doubleVal, doubleVal2, doubleVal3)), optional);
    }

    private String formatWalk(PathSegment pathSegment) {
        return switch ((Object) (pathSegment)) {
         case zip.nebula.client.util.pathfinding.engine.PathSegment.Walk _ -> "walk " + ((PathSegment.Walk) pathSegment).getPoints().size();
         case zip.nebula.client.util.pathfinding.engine.PathSegment.Fly _ -> "fly " + ((PathSegment.Fly) pathSegment).getPoints().size();
         case zip.nebula.client.util.pathfinding.engine.PathSegment.Etherwarp _ -> "etherwarp " + ((PathSegment.Etherwarp) pathSegment).getTeleports().size();
         case zip.nebula.client.util.pathfinding.engine.PathSegment.Aotv _ -> "aotv " + ((PathSegment.Aotv) pathSegment).getTeleports().size();
         case null, default -> throw new NoWhenBranchMatchedException();
      };
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "block")
    @Permission({ "nebula.alpha" })
    public final void executeBlock(@Arg("x") double doubleVal, @Arg("y") double doubleVal2, @Arg("z") double doubleVal3) {
        SurfaceInfo surfaceInfo = NativePathfinderBridge.INSTANCE.querySurfaceAtPoint(new Vec3(doubleVal, doubleVal2, doubleVal3));
        if (surfaceInfo == null) {
            NebulaChatLogger.logText("No walk surface there");
        } else {
            SurfaceInfo surfaceInfo2 = surfaceInfo;
            BlockPos block = surfaceInfo2.getBlock();
            String str = Integer.toBinaryString(surfaceInfo2.getFlags());
            double top = surfaceInfo2.getTop();
            NebulaChatLogger.logText("Surface at " + block + ", top " + top + ", flags " + str);
            PathfindingModule.INSTANCE.getCurrentItems().add(new Vec3((double) block.getX(), (double) block.getY(), (double) block.getZ()));
            List walkGraphEdges = NativePathfinderBridge.INSTANCE.getWalkGraphEdges(block);
            for (NativePathfinderBridge.EdgeInfo edgeInfo : ((Iterable<NativePathfinderBridge.EdgeInfo>)(walkGraphEdges))) {
                PathfindingModule.INSTANCE.getCurrentItems().add(new Vec3((double) edgeInfo.getTo().getX(), (double) edgeInfo.getTo().getY(), (double) edgeInfo.getTo().getZ()));
                BlockPos to = edgeInfo.getTo();
                int kind = edgeInfo.getKind();
                float rise = edgeInfo.getRise();
                BlockPos pos = to;
                NebulaChatLogger.logText("Edge to " + pos + ": rise " + rise + ", kind " + kind);
            }
            NebulaChatLogger.logText(walkGraphEdges.size() + " edges");
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "reset")
    @Permission({ "nebula.alpha" })
    public final void executeReset() {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        PathOverlayRenderer.INSTANCE.setComponent(null);
        PathfindingModule.INSTANCE.setActiveItems(null);
        PathfindingModule.INSTANCE.setCurrentItems(new ArrayList());
        PathfindingModule.INSTANCE.setEntriesByKey(new LinkedHashMap());
        PathfindingModule.INSTANCE.setItems(new ArrayList());
        MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "jump")
    @Permission({ "nebula.alpha" })
    public final void executeJump() {
        NebulaChatLogger.processTextInternal("Jump Height " + MobHeadTextureUtil.resolveDistanceForPlayer(MinecraftAccessor.getPlayer()));
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "dumptable")
    @Permission({ "nebula.alpha" })
    public final void executeDumptable() {
        PathfindingMapCache.INSTANCE.updateMapCache();
        File file = PathfindingMapCache.INSTANCE.getFile();
        NebulaChatLogger.processTextInternal("Saved the current map and wrote the block table to " + file.getAbsolutePath());
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "point")
    @Permission({ "nebula.alpha" })
    public final void executePoint(@Arg("x") double doubleVal, @Arg("y") double doubleVal2, @Arg("z") double doubleVal3) {
        PathfindingModule.INSTANCE.getItems().add(new Vec3(doubleVal, doubleVal2, doubleVal3));
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "sweepboxes")
    @Permission({ "nebula.dev" })
    public final void executeSweepboxes(@Arg("startX") double doubleVal, @Arg("startY") double doubleVal2, @Arg("startZ") double doubleVal3, @Arg("endX") double doubleVal4, @Arg("endY") double doubleVal5, @Arg("endZ") double doubleVal6) {
        PathfindingModule.INSTANCE.setPrimaryItems(SequencesKt.toList(PathGeometryHelper.INSTANCE.sweepAabbSteps(new AABB(doubleVal - 0.4, doubleVal2 + 0.01, doubleVal3 - 0.4, doubleVal + 0.4, doubleVal2 + 1.79, doubleVal3 + 0.4), new AABB(doubleVal4 - 0.4, doubleVal5 + 0.01, doubleVal6 - 0.4, doubleVal4 + 0.4, doubleVal5 + 1.79, doubleVal6 + 0.4))));
        NebulaChatLogger.processTextInternal("Rendering " + PathfindingModule.INSTANCE.getPrimaryItems().size() + " swept player boxes.");
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "aotvcal report")
    @Permission({ "nebula.dev" })
    public final void executeAotvcalReport() {
        Iterable itemsNow = AotvCastTracker.INSTANCE.getItemsNow();
        for (Object item : itemsNow) {
            String str = (String) item;
            NebulaChatLogger.processTextSecondary(str);
        }
    }

    public static final class AsyncFetchCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final Vec3 targetPosition;

        public AsyncFetchCoroutine(Vec3 targetPosition2, Continuation continuation) {
            super(2, continuation);
            this.targetPosition = targetPosition2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    SurfaceInfo surfaceInfo = NativePathfinderBridge.INSTANCE.querySurfaceAtPoint(this.targetPosition);
                    if (surfaceInfo != null) {
                        BlockPos block = surfaceInfo.getBlock();
                        if (block != null) {
                            BlockPos pos = block;
                            ArrayDeque arrayDeque = new ArrayDeque();
                            HashSet set = new HashSet();
                            ArrayList list = new ArrayList(1000);
                            HashMap map = new HashMap(1000);
                            arrayDeque.add(pos);
                            set.add(pos);
                            while (!arrayDeque.isEmpty() && list.size() < 1000) {
                                BlockPos pos2 = (BlockPos) arrayDeque.removeFirst();
                                List walkGraphEdges = NativePathfinderBridge.INSTANCE.getWalkGraphEdges(pos2);
                                Vec3 vec = new Vec3((double) pos2.getX(), (double) pos2.getY(), (double) pos2.getZ());
                                list.add(vec);
                                double value = RangesKt.coerceIn((double) walkGraphEdges.size() / 8.0, 0.0, 1.0);
                                map.put(vec, new Color(MathKt.roundToInt((double) 255 * (1.0 - value)), MathKt.roundToInt((double) 255 * value), 0, 230));
                                for (NativePathfinderBridge.EdgeInfo edgeInfo : ((Iterable<NativePathfinderBridge.EdgeInfo>)(walkGraphEdges))) {
                                    if (set.add(edgeInfo.getTo())) {
                                        arrayDeque.add(edgeInfo.getTo());
                                    }
                                }
                            }
                            PathfindingModule.INSTANCE.setCurrentItems(list);
                            PathfindingModule.INSTANCE.setEntriesByKey(map);
                            NebulaChatLogger.processTextInternal("Mapped " + list.size() + " surfaces");
                            return Unit.INSTANCE;
                        }
                    }
                    NebulaChatLogger.processTextPrimary("Could not find a walk surface here");
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new PathfindingCommand.AsyncFetchCoroutine(this.targetPosition, continuation);
        }

        public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
            return ((PathfindingCommand.AsyncFetchCoroutine) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.resolveCoroutineScope((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class ParsedTravelFlags {

        public final PathTravelModes travelModes;

        public final PathfindingEngine.Settings parsedTravelFlags;

        public final PathTravelModes getTravelModes() {
            return this.travelModes;
        }

        public final PathfindingEngine.Settings getParsedTravelFlags() {
            return this.parsedTravelFlags;
        }

        public ParsedTravelFlags(PathTravelModes travelModes2, PathfindingEngine.Settings parsedTravelFlags2) {
            this.travelModes = travelModes2;
            this.parsedTravelFlags = parsedTravelFlags2;
        }
    }

    public static final class ActiveAsyncFetchCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final Vec3 targetPosition;

        public ActiveAsyncFetchCoroutine(Vec3 targetPosition2, Continuation continuation) {
            super(2, continuation);
            this.targetPosition = targetPosition2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    Vec3 targetPosition2 = this.targetPosition;
                    boolean flag = false;
                    long nowMs = System.currentTimeMillis();
                    boolean matched = false;
                    Vec3 vec = PathGeometryHelper.resolveStartPosDefault(PathGeometryHelper.INSTANCE, null, 1, null);
                    WalkPath walkPath = PathfindingEngine.resolveWalkPath(PathfindingEngine.INSTANCE, vec, CollectionsKt.listOf(targetPosition2), 0.0F, 0, false, false, 60, null);
                    PathfindingModule pathfindingModule = PathfindingModule.INSTANCE;
                    Iterable raw = walkPath.getRaw();
                    PathfindingModule pathfindingModule2 = pathfindingModule;
                    boolean matched2 = false;
                    Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(raw, 10));
                    boolean matched3 = false;
                    for (Object item : raw) {
                        PathPoint pathPoint = (PathPoint) item;
                        list.add(pathPoint.getFeet());
                    }
                    pathfindingModule2.setActiveItems((List) list);
                    PathSearchStatus stop = walkPath.getStop();
                    String str = "%.1f";
                    Object[] objs = new Object[] { Float.valueOf(walkPath.getCost()) };
                    String formatted = String.format(str, objs);
                    int count = walkPath.getRaw().size();
                    int expanded = walkPath.getExpanded();
                    int idx = count;
                    String text = formatted;
                    PathSearchStatus pathSearchStatus = stop;
                    NebulaChatLogger.processTextInternal("Walk " + pathSearchStatus + ": cost " + text + ", " + idx + " surfaces, " + expanded + " expanded");
                    NativePathfinderBridge.LineCheck lineCheck = NativePathfinderBridge.INSTANCE.checkDirectLine(vec, targetPosition2);
                    boolean isExists = lineCheck.isExists();
                    boolean hasLiquid = lineCheck.hasLiquid();
                    boolean hasBigYChange = lineCheck.hasBigYChange();
                    boolean matched4 = isExists;
                    NebulaChatLogger.processTextInternal("Straight walk clear: " + matched4 + " (big height change: " + hasBigYChange + ", water: " + hasLiquid + ")");
                    long val = System.currentTimeMillis() - nowMs;
                    NebulaChatLogger.processTextInternal("Took " + val + " ms");
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new PathfindingCommand.ActiveAsyncFetchCoroutine(this.targetPosition, continuation);
        }

        public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
            return ((PathfindingCommand.ActiveAsyncFetchCoroutine) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.resolveCoroutineScope((CoroutineScope) obj, (Continuation) obj2);
        }
    }

}
