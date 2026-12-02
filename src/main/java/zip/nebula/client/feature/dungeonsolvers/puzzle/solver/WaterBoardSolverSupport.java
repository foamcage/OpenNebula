package zip.nebula.client.feature.dungeonsolvers.puzzle.solver;

import java.awt.Color;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.Pair;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.io.TextStreamsKt;
import kotlin.math.MathKt;
import kotlin.text.Charsets;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import net.minecraft.core.BlockPos;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.dungeonsolvers.puzzle.solver.WaterBoardModels.Action;
import zip.nebula.client.feature.dungeonsolvers.puzzle.solver.WaterBoardModels.LeverColor;
import zip.nebula.client.feature.dungeonsolvers.puzzle.solver.WaterBoardModels.WaterBoardPlan;
import zip.nebula.client.feature.dungeonsolvers.puzzle.solver.WaterBoardModels.WaterFlowGate;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class WaterBoardSolverSupport {
    private static final double LEVER_REACH_DISTANCE = 4.5;
    private static final double STANDING_EYE_OFFSET_Y = 2.67;

    private WaterBoardSolverSupport() {
    }

    public record ScannedBoard(
        WaterBoardPlan plan,
        Map<BlockPos, LeverColor> worldPosToLever,
        Map<LeverColor, Boolean> poweredStates
    ) {
    }

    public record WarpCandidate(BlockPos blockPos, Rotation rotation) {
    }

    public static Map<String, Map<String, List<Action>>> loadSolutions(String fileName) {
        try {
            Resource resource = MinecraftAccessor.getInstance()
                .getResourceManager()
                .getResource(NebulaRuntime.resolveNebula("dungeons/" + fileName))
                .get();
            Map<?, ?> rawData = decodeSolutionJson(resource);
            return convertRawSolutionMap(rawData);
        } catch (Exception ex) {
            NebulaClient.INSTANCE.getLOGGER().error("Error loading Water Board solutions from " + fileName + ".", ex);
            return MapsKt.emptyMap();
        }
    }

    private static Map<?, ?> decodeSolutionJson(Resource resource) throws Exception {
        try (InputStream stream = resource.open();
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream, Charsets.UTF_8), 8192)) {
            Json json = NebulaRuntime.getJSON();
            String text = TextStreamsKt.readText(reader);
            json.getSerializersModule();
            return (Map<?, ?>) json.decodeFromString(
                new LinkedHashMapSerializer<>(
                    StringSerializer.INSTANCE,
                    new LinkedHashMapSerializer<>(
                        StringSerializer.INSTANCE,
                        new LinkedHashMapSerializer<>(
                            StringSerializer.INSTANCE,
                            new ArrayListSerializer<>(DoubleSerializer.INSTANCE)
                        )
                    )
                ),
                text
            );
        }
    }

    private static Map<String, Map<String, List<Action>>> convertRawSolutionMap(Map<?, ?> rawData) {
        Map<String, Map<String, List<Action>>> variants = new LinkedHashMap<>(MapsKt.mapCapacity(rawData.size()));
        for (Entry<?, ?> variantEntry : rawData.entrySet()) {
            String variantKey = (String) variantEntry.getKey();
            Map<?, ?> woolMap = (Map<?, ?>) variantEntry.getValue();
            Map<String, List<Action>> convertedWoolMap = new LinkedHashMap<>(MapsKt.mapCapacity(woolMap.size()));
            for (Entry<?, ?> woolEntry : woolMap.entrySet()) {
                String woolKey = (String) woolEntry.getKey();
                Map<?, ?> leverTimings = (Map<?, ?>) woolEntry.getValue();
                convertedWoolMap.put(woolKey, buildSortedActions(leverTimings));
            }
            variants.put(variantKey, convertedWoolMap);
        }
        return variants;
    }

    private static List<Action> buildSortedActions(Map<?, ?> leverTimings) {
        List<Action> actions = new ArrayList<>();
        for (Entry<?, ?> entry : leverTimings.entrySet()) {
            LeverColor color = findLeverByLabel((String) entry.getKey());
            List<?> secondsList = (List<?>) entry.getValue();
            for (Object secObj : secondsList) {
                double seconds = ((Number) secObj).doubleValue();
                actions.add(new Action(color, MathKt.roundToInt(seconds * 20.0)));
            }
        }
        actions.sort(Comparator.comparingInt(Action::getTick).thenComparingInt(a -> a.getLever().ordinal()));
        return actions;
    }

    private static LeverColor findLeverByLabel(String label) {
        for (LeverColor color : LeverColor.getEntries()) {
            if (Objects.equals(color.getLabel(), label)) {
                return color;
            }
        }
        throw new NoSuchElementException("Collection contains no element matching the predicate.");
    }

    public static BlockHitResult raycastLeverFrom(BlockPos leverPos, Vec3 origin) {
        if (!Objects.equals(WorldUtils.getLoadedBlockState(leverPos).getBlock(), Blocks.LEVER)) {
            return null;
        }
        Rotation rotation = Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION, leverPos, LEVER_REACH_DISTANCE, origin, true, false, false, false, false, false, false, null, 2032, null
        );
        if (rotation == null) {
            return null;
        }
        BlockHitResult hit = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE, origin, rotation, LEVER_REACH_DISTANCE, false, false, false, false, null, 248, null
        );
        if (hit.getType() == Type.BLOCK
            && Objects.equals(hit.getBlockPos(), leverPos)
            && origin.distanceTo(hit.getLocation()) <= LEVER_REACH_DISTANCE) {
            return hit;
        }
        return null;
    }

    public static ScannedBoard scanRoomBoard(
        RoomTransform transform,
        Map<String, Map<String, List<Action>>> dataset,
        long serverTicks
    ) {
        Map<BlockPos, LeverColor> worldPosToLever = new LinkedHashMap<>();
        Map<BlockPos, BlockState> leverStates = new LinkedHashMap<>();
        for (LeverColor color : LeverColor.getEntries()) {
            BlockPos worldPos = transform.localToWorldPos(color.getTargetPos());
            BlockState state = WorldUtils.getLoadedBlockState(worldPos);
            if (!Objects.equals(state.getBlock(), Blocks.LEVER)) {
                return null;
            }
            worldPosToLever.put(worldPos, color);
            leverStates.put(worldPos, state);
        }
        BlockPos waterLeverPos = transform.localToWorldPos(LeverColor.WATER.getTargetPos());
        if (leverStates.get(waterLeverPos).getValue(LeverBlock.POWERED)) {
            WaterBoardPlan outOfSync = new WaterBoardPlan(CollectionsKt.emptyList());
            outOfSync.markOutOfSync();
            return new ScannedBoard(outOfSync, MapsKt.emptyMap(), MapsKt.emptyMap());
        }
        String variantId = detectBoardVariant(transform);
        String woolMask = detectClosedWoolGates(transform);
        if (variantId == null || woolMask.length() != 3) {
            return null;
        }
        Map<String, List<Action>> variantSolutions = dataset.get(variantId);
        List<Action> solutionActions = variantSolutions != null ? variantSolutions.get(woolMask) : null;
        if (solutionActions == null) {
            return null;
        }
        WaterBoardPlan plan = new WaterBoardPlan(solutionActions);
        Map<LeverColor, Boolean> poweredStates = new LinkedHashMap<>();
        for (Entry<BlockPos, LeverColor> entry : worldPosToLever.entrySet()) {
            boolean powered = leverStates.get(entry.getKey()).getValue(LeverBlock.POWERED);
            poweredStates.put(entry.getValue(), powered);
            if (powered) {
                plan.handleLeverColor(entry.getValue(), serverTicks);
            }
        }
        return new ScannedBoard(plan, worldPosToLever, poweredStates);
    }

    private static String detectBoardVariant(RoomTransform transform) {
        if (Objects.equals(localBlockState(transform, 14, 77, 27).getBlock(), Blocks.TERRACOTTA)) {
            return "0";
        }
        if (Objects.equals(localBlockState(transform, 16, 78, 27).getBlock(), Blocks.EMERALD_BLOCK)) {
            return "1";
        }
        BlockState topLeftBlock = localBlockState(transform, 14, 78, 27);
        if (Objects.equals(topLeftBlock.getBlock(), Blocks.DIAMOND_BLOCK)) {
            return "2";
        }
        if (Objects.equals(topLeftBlock.getBlock(), Blocks.QUARTZ_BLOCK)) {
            return "3";
        }
        return null;
    }

    private static String detectClosedWoolGates(RoomTransform transform) {
        List<Integer> closedIndices = new ArrayList<>();
        for (int index = 0; index <= 4; index++) {
            if (localBlockState(transform, 15, 56, 19 - index).is(BlockTags.WOOL)) {
                closedIndices.add(index);
            }
        }
        return KotlinStringUtils.joinToString(closedIndices, "");
    }

    private static BlockState localBlockState(RoomTransform transform, int x, int y, int z) {
        return WorldUtils.getLoadedBlockState(transform.localToWorldPos(new BlockPos(x, y, z)));
    }

    public static WarpCandidate findBestEtherwarpSpot(
        Action currentAction,
        Action nextAction,
        RoomTransform transform,
        Vec3 playerEyePos,
        Vec3 playerFeetPos
    ) {
        BlockPos currentLeverPos = transform.localToWorldPos(currentAction.getLever().getTargetPos());
        List<Pair<WaterFlowGate, BlockPos>> reachableGates = new ArrayList<>();
        for (WaterFlowGate gate : WaterFlowGate.getEntries()) {
            if (!ArraysKt.contains(gate.getLeverColorArray(), currentAction.getLever())) {
                continue;
            }
            BlockPos worldGatePos = transform.localToWorldPos(gate.getTargetPos());
            if (raycastLeverFrom(currentLeverPos, WorldUtils.offsetFromCorner(worldGatePos, 0.5, STANDING_EYE_OFFSET_Y, 0.5)) != null) {
                reachableGates.add(new Pair<>(gate, worldGatePos));
            }
        }
        reachableGates.sort((a, b) -> {
            boolean aReachesNext = canGateReachNext(a.component1(), a.component2(), nextAction, transform);
            boolean bReachesNext = canGateReachNext(b.component1(), b.component2(), nextAction, transform);
            int nextCmp = Boolean.compare(bReachesNext, aReachesNext);
            if (nextCmp != 0) {
                return nextCmp;
            }
            double distA = playerFeetPos.distanceToSqr(WorldUtils.centerOf(a.component2()));
            double distB = playerFeetPos.distanceToSqr(WorldUtils.centerOf(b.component2()));
            return Double.compare(distA, distB);
        });
        for (Pair<WaterFlowGate, BlockPos> entry : reachableGates) {
            BlockPos gatePos = entry.component2();
            Rotation rotation = Rotation.COMPANION.resolveRotationSecondary(WorldUtils.topCenterOf(gatePos), playerEyePos);
            if (rotation != null) {
                return new WarpCandidate(gatePos, rotation);
            }
        }
        return null;
    }

    private static boolean canGateReachNext(WaterFlowGate gate, BlockPos worldGatePos, Action nextAction, RoomTransform transform) {
        if (nextAction == null || !ArraysKt.contains(gate.getLeverColorArray(), nextAction.getLever())) {
            return false;
        }
        BlockPos nextLeverPos = transform.localToWorldPos(nextAction.getLever().getTargetPos());
        return raycastLeverFrom(nextLeverPos, WorldUtils.offsetFromCorner(worldGatePos, 0.5, STANDING_EYE_OFFSET_Y, 0.5)) != null;
    }

    public static void renderOverlay(
        Render3DEvent event,
        RoomTransform transform,
        WaterBoardPlan plan,
        boolean autoEnabled,
        String errorLabel,
        boolean throughWalls,
        Color nextColor,
        Color remainingColor,
        double lineWidth,
        boolean showLines
    ) {
        boolean depthTest = !throughWalls;
        BlockPos waterLeverPos = transform.localToWorldPos(LeverColor.WATER.getTargetPos());
        if (autoEnabled && errorLabel != null) {
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE,
                event,
                WorldUtils.centerOf(waterLeverPos).add(0.0, 2.0, 0.0),
                NebulaChatLogger.resolveLabelComponent("\u00a7cAuto Water: " + errorLabel),
                null,
                depthTest,
                1.0,
                false,
                0.0F,
                null,
                228,
                null
            );
        }
        if (plan.isActive()) {
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE,
                event,
                WorldUtils.centerOf(waterLeverPos).add(0.0, 1.5, 0.0),
                NebulaChatLogger.resolveLabelComponent("\u00a7cWater Board out of sync"),
                null,
                depthTest,
                1.0,
                false,
                0.0F,
                null,
                228,
                null
            );
            return;
        }
        renderPlanLevers(event, transform, plan, depthTest, nextColor, remainingColor, lineWidth);
        if (showLines) {
            renderConnectingLines(event, transform, plan, depthTest, nextColor, remainingColor, lineWidth);
        }
    }

    private static void renderPlanLevers(
        Render3DEvent event,
        RoomTransform transform,
        WaterBoardPlan plan,
        boolean depthTest,
        Color nextColor,
        Color remainingColor,
        double lineWidth
    ) {
        Map<LeverColor, Integer> stackCounts = new LinkedHashMap<>();
        long serverTicks = ServerTickTracker.INSTANCE.getTotalServerTicks();
        List<Action> actions = plan.getItems();
        for (int index = 0; index < actions.size(); index++) {
            Action action = actions.get(index);
            BlockPos worldPos = transform.localToWorldPos(action.getLever().getTargetPos());
            BlockState state = WorldUtils.getLoadedBlockState(worldPos);
            if (!Objects.equals(state.getBlock(), Blocks.LEVER)) {
                continue;
            }
            int occurrence = stackCounts.getOrDefault(action.getLever(), 0);
            stackCounts.put(action.getLever(), occurrence + 1);
            Color color = index == 0 ? nextColor : remainingColor;
            if (occurrence == 0) {
                VoxelShape shape = state.getShape(MinecraftAccessor.getLevel(), worldPos, CollisionContext.of(MinecraftAccessor.getPlayer()));
                AABB box = shape.isEmpty() ? new AABB(worldPos) : shape.bounds().move(worldPos);
                WorldRender3D.INSTANCE.handleRenderDEvent(
                    event, box, ColorUtil.withAlpha(color, color.getAlpha() / 4), color, lineWidth, depthTest, depthTest
                );
            }
            long remainingTicks = plan.resolveRemainingTicks(action, serverTicks);
            String labelText = formatActionTimerLabel(remainingTicks, index);
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE,
                event,
                WorldUtils.centerOf(worldPos).add(0.0, 0.8 + (double) occurrence * 0.5, 0.0),
                NebulaChatLogger.resolveLabelComponent(labelText),
                null,
                depthTest,
                1.0,
                false,
                0.0F,
                null,
                228,
                null
            );
        }
    }

    private static String formatActionTimerLabel(long remainingTicks, int index) {
        if (remainingTicks > 0L) {
            return "\u00a7e" + NebulaRuntime.formatText((double) remainingTicks / 20.0) + "s";
        }
        return index == 0 ? "\u00a7aCLICK" : "\u00a7eNEXT";
    }

    private static void renderConnectingLines(
        Render3DEvent event,
        RoomTransform transform,
        WaterBoardPlan plan,
        boolean depthTest,
        Color nextColor,
        Color remainingColor,
        double lineWidth
    ) {
        List<Pair<Action, Action>> pairs = CollectionsKt.zipWithNext(CollectionsKt.take(plan.getItems(), 3));
        for (int idx = 0; idx < pairs.size(); idx++) {
            Pair<Action, Action> pair = pairs.get(idx);
            Action first = pair.component1();
            Action second = pair.component2();
            if (first.getLever() == second.getLever()) {
                continue;
            }
            Vec3 from = WorldUtils.centerOf(transform.localToWorldPos(first.getLever().getTargetPos()));
            Vec3 to = WorldUtils.centerOf(transform.localToWorldPos(second.getLever().getTargetPos()));
            Color lineColor = idx == 0 ? nextColor : remainingColor;
            WorldRender3D.INSTANCE.handleRenderDEventExtra(event, from, to, lineColor, lineWidth, depthTest);
        }
    }
}
