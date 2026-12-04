package zip.nebula.client.feature.mining.commissions;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.Reflection;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.core.TickSchedulerUtils;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.feature.mining.AutoHotmUpgrader;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.GlaciteCommissionsMacroAsyncTask;
import zip.nebula.client.feature.mining.GlaciteCommissionsMacroFeature;
import zip.nebula.client.feature.mining.MiningVeinRouteSolver;
import zip.nebula.client.feature.mining.VeinTargetSelector;
import zip.nebula.client.feature.mining.block.BrokenBlockTracker;
import zip.nebula.client.feature.mining.block.ConfigurableBlockSelector;
import zip.nebula.client.feature.mining.block.MiningBlock;
import zip.nebula.client.feature.mining.block.MiningBlockPresets;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.mining.core.MiningTargetController;
import zip.nebula.client.feature.mining.core.MiningTargetProfiles;
import zip.nebula.client.feature.mining.core.PickaxeAbilityManager;
import zip.nebula.client.feature.mining.hotm.HotmPlannerConfig;
import zip.nebula.client.feature.mining.vein.solver.VeinBlockCandidateStrategy;
import zip.nebula.client.feature.mining.vein.solver.VeinClaimCache;
import zip.nebula.client.feature.mining.vein.solver.VeinContestTracker;
import zip.nebula.client.feature.routes.engine.MiningRoute;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.waypoint.ItemPlaceWaypoint;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.grid.BlockPathTarget;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.physics.MovementPathExecutor;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockCandidateStrategy;
import zip.nebula.client.util.world.WorldUtils;

public final class GlaciteCommissionsController {

    private static final BlockPos CAMPFIRE_BLOCK_POS = new BlockPos(0, 127, 200);
    private static final List<String> GLACITE_AREAS = CollectionsKt.listOf(
        new String[] { "Dwarven Base Camp", "Glacite Tunnels", "Fossil Research Center", "Great Glacite Lake" }
    );

    private GlaciteCommissionsController() {
    }

    public static List<Regex> createCommissionRegexes() {
        Regex[] regexes = new Regex[] {
            new Regex("([\\w\\s']+) Gemstone Collector"),
            new Regex("(Glacite|Tungsten|Umber) Collector")
        };
        return CollectionsKt.listOf(regexes);
    }

    public static Map<String, List<BlockPos>> createGemstoneWaypoints() {
        Pair[] pairs = new Pair[] {
            TuplesKt.to("Onyx", CollectionsKt.listOf(new BlockPos[] {
                new BlockPos(-2, 138, 437), new BlockPos(-68, 129, 407), new BlockPos(76, 121, 411)
            })),
            TuplesKt.to("Aquamarine", CollectionsKt.listOf(new BlockPos[] {
                new BlockPos(51, 116, 302), new BlockPos(-17, 133, 394), new BlockPos(11, 136, 366),
                new BlockPos(23, 127, 386), new BlockPos(9, 133, 412)
            })),
            TuplesKt.to("Peridot", CollectionsKt.listOf(new BlockPos[] {
                new BlockPos(-76, 119, 282), new BlockPos(91, 121, 397), new BlockPos(-62, 146, 300),
                new BlockPos(-74, 121, 458), new BlockPos(68, 143, 285), new BlockPos(95, 153, 287)
            })),
            TuplesKt.to("Citrine", CollectionsKt.listOf(new BlockPos[] {
                new BlockPos(-95, 144, 259), new BlockPos(-58, 143, 421), new BlockPos(37, 118, 386),
                new BlockPos(-47, 126, 411), new BlockPos(74, 150, 388), new BlockPos(94, 150, 327)
            }))
        };
        return MapsKt.mapOf(pairs);
    }

    public static Map<String, RouteOptionSetting> createGemstoneRouteMap(
        SettingCategory category, Iterable<String> gemstoneTypes, String suffix, Function0 hiddenCondition
    ) {
        int capacity = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(gemstoneTypes, 10)), 16);
        Map<String, RouteOptionSetting> result = new LinkedHashMap<>(capacity);
        for (String gemstoneName : gemstoneTypes) {
            RouteOptionSetting routeOption = SettingCategory.invokeWithDefaultsSecondary(
                category, null, gemstoneName + suffix, null,
                Reflection.getOrCreateKotlinClass(NamedSettingOption.class), hiddenCondition, null, 36, null
            );
            result.put(gemstoneName, routeOption);
        }
        return result;
    }

    public static void processTarget() {
        boolean skipEmptyAnchors = GlaciteCommissionsMacroFeature.primaryCount == 0
            ? GlaciteCommissionsMacroFeature.Companion.INSTANCE.getSkipWaypointsWithoutAnchors()
            : GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getSkipWaypointsWithoutAnchors();
        boolean skipItemPlace = GlaciteCommissionsMacroFeature.primaryCount == 0
            ? GlaciteCommissionsMacroFeature.Companion.INSTANCE.getDontMineOnItemPlaceWaypoint()
            : GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getDontMineOnItemPlaceWaypoint();
        int anchorMode = GlaciteCommissionsMacroFeature.INSTANCE.resolveCount();
        RouteBase route = GlaciteCommissionsMacroFeature.routeData;
        boolean anchorsPass = (anchorMode >= 0 && anchorMode < 2)
            || !skipEmptyAnchors
            || !(route instanceof MiningRoute miningRoute)
            || !miningRoute.resolveItems(RouteExecutor.INSTANCE.getPrimaryCount()).isEmpty();
        boolean itemPlacePass = !skipItemPlace
            || !(route instanceof MiningRoute placeRoute)
            || !(CollectionsKt.getOrNull(placeRoute.getWaypoints(), RouteExecutor.INSTANCE.getCount()) instanceof ItemPlaceWaypoint);
        if (anchorsPass && itemPlacePass) {
            GlaciteCommissionsMacroFeature.secondaryEnabled = false;
        }
        GlaciteCommissionsMacroFeature.alternateEnabled = false;
        GlaciteCommissionsMacroFeature.entryCache.invalidateAll();
        GlaciteCommissionsMacroFeature.goblinTarget.clearTargets();
    }

    public static Object solveVeinRouteToBlock(GlaciteCommissionsMacroFeature self, BlockPos targetPos, Continuation continuation) {
        Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
        double maxDistance = WorldUtils.distanceFromBlockCenter(targetPos, eyePosition) - 6.0;
        return MiningVeinRouteSolver.solveVeinRouteAsync(
            eyePosition,
            CollectionsKt.listOf(Double.valueOf(12.0)),
            GlaciteCommissionsMacroFeature.secondaryClientClass,
            (Function2) (pos, state) -> isCandidateNearer(targetPos, eyePosition, maxDistance, (BlockPos) pos),
            (Function2) (pos, state) -> WorldUtils.distanceFromBlockCenter((BlockPos) pos, eyePosition),
            (Function3) (pos, vec, tracker) -> self.resolveBlockPos((BlockPos) pos, (Vec3) vec, (BrokenBlockTracker) tracker),
            continuation
        );
    }

    public static Object solveGeneralVeinRoute(GlaciteCommissionsMacroFeature self, Continuation continuation) {
        Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
        return MiningVeinRouteSolver.solveVeinRouteAsync(
            eyePosition,
            MiningVeinRouteSolver.getItems(),
            GlaciteCommissionsMacroFeature.secondaryClientClass,
            (Function2) (pos, state) -> GlaciteCommissionsMacroFeature.INSTANCE.isGlacite((BlockPos) pos),
            (Function2) (pos, state) -> WorldUtils.distanceFromBlockCenter((BlockPos) pos, eyePosition)
                + Math.abs((double) ((BlockPos) pos).getY() - eyePosition.y) * 2.0,
            (Function3) (pos, vec, tracker) -> self.resolveBlockPos((BlockPos) pos, (Vec3) vec, (BrokenBlockTracker) tracker),
            continuation
        );
    }

    public static boolean isCandidateNearer(BlockPos excludedPos, Vec3 eyePos, double maxDistance, BlockPos candidatePos) {
        return !Objects.equals(candidatePos, excludedPos)
            && WorldUtils.distanceFromBlockCenter(candidatePos, eyePos) < maxDistance
            && GlaciteCommissionsMacroFeature.INSTANCE.isGlacite(candidatePos)
            && isBlockReachable(candidatePos, eyePos);
    }

    public static boolean isWalkableTarget(BlockPos pos) {
        BlockPathTarget blockPathTarget = SpatialTargetFactory.fromBlockPos(pos);
        Pair snapped = PathGeometryHelper.INSTANCE.snapToWalkableSurface(blockPathTarget.getTargetPosition());
        Vec3 snappedPos = (Vec3) snapped.component1();
        Vec3 supportNormal = (Vec3) snapped.component2();
        PathResult pathResult = PathfindingEngine.resolveWalkRoute(
            PathfindingEngine.INSTANCE, PathGeometryHelper.INSTANCE.getSnappedStartPos(), snappedPos,
            DurationKt.toDuration(50, DurationUnit.MILLISECONDS), null, supportNormal, false, false, 72, null
        );
        return pathResult != null;
    }

    public static void startDynamicStandWalk(GlaciteCommissionsMacroFeature self) {
        BlockPos standPos = GlaciteCommissionsMacroFeature.blockPos;
        BlockPos targetBlockPos = GlaciteCommissionsMacroFeature.primaryBlockPos;
        if (standPos == null || targetBlockPos == null) {
            return;
        }
        Vec3 targetCenter = WorldUtils.centerOf(targetBlockPos);
        Runnable onComplete = () -> onDynamicStandReached(standPos, targetBlockPos);
        Function1 onFailure = reason -> onDynamicStandFailed(standPos, targetBlockPos);
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(onComplete, onFailure, 1.0, targetCenter);
        PathfindingEngine.INSTANCE.handlePathOptions(SpatialTargetFactory.fromBlockPos(standPos), self.getTravelConfig(), settings);
    }

    public static void onDynamicStandReached(BlockPos standPos, BlockPos targetBlockPos) {
        if (!Objects.equals(GlaciteCommissionsMacroFeature.blockPos, standPos)
            || !Objects.equals(GlaciteCommissionsMacroFeature.primaryBlockPos, targetBlockPos)) {
            return;
        }
        if (GlaciteCommissionsMacroFeature.goblinTarget.getBlockSelector().selectBestTarget() == null) {
            NebulaChatLogger.logText(
                GlaciteCommissionsMacroFeature.INSTANCE.getMacroName(),
                "Nothing to mine from dynamic spot " + standPos + ", ignoring it"
            );
            GlaciteCommissionsMacroFeature.seenSet.add(standPos);
        }
        GlaciteCommissionsMacroFeature.extendedEnabled = false;
        GlaciteCommissionsMacroFeature.blockPos = null;
        GlaciteCommissionsMacroFeature.primaryBlockPos = null;
    }

    public static Unit onDynamicStandFailed(BlockPos standPos, BlockPos targetBlockPos) {
        if (Objects.equals(GlaciteCommissionsMacroFeature.blockPos, standPos)
            && Objects.equals(GlaciteCommissionsMacroFeature.primaryBlockPos, targetBlockPos)) {
            GlaciteCommissionsMacroFeature.seenSet.add(standPos);
            GlaciteCommissionsMacroFeature.blockPos = null;
            GlaciteCommissionsMacroFeature.primaryBlockPos = null;
        }
        return Unit.INSTANCE;
    }

    public static boolean isBlockReachable(BlockPos pos, Vec3 eyePos) {
        return WorldUtils.distanceFromBlockCenter(pos, eyePos) <= 12.0
            && Rotation.Companion.applyWithDefaults(
                Rotation.COMPANION, pos, 12.0, eyePos, false, false, false, false, false, false, false, null, 2040, null
            ) != null;
    }

    public static boolean tryInterruptForHotmUpgrade(GlaciteCommissionsMacroFeature self) {
        MiningTargetController targetController = GlaciteCommissionsMacroFeature.goblinTarget;
        if (!self.getAutoHotmUpgrader()
            || (targetController != null && targetController.getCurrentTarget() != null)
            || BlockMiningController.INSTANCE.isRunning()
            || BlockMiningController.INSTANCE.isReadyPrimary()
            || GlaciteCommissionsMacroFeature.secondaryEnabled
            || GlaciteCommissionsMacroFeature.extendedEnabled
            || RouteExecutor.INSTANCE.isRunning()
            || PathfindingEngine.INSTANCE.hasPathfindingEngine()
            || EtherwarpExecutorTask.INSTANCE.isRunning()
            || PickaxeAbilityManager.INSTANCE.isStateSecondary()
            || MinecraftAccessor.getInstance().gui.screen() != null) {
            return false;
        }
        HotmPlannerConfig plannerConfig = (HotmPlannerConfig) GlaciteCommissionsMacroFeature.hotmPlannerSetting.getValue();
        if (!AutoHotmUpgrader.INSTANCE.isUnknown(plannerConfig.getHotmPlan(), self.getHotmMinUpgrades().intValue())) {
            return false;
        }
        self.updateState(GlaciteCommissionsMacroFeature.Mode.UpgradeHotm);
        BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
        InputController.INSTANCE.releaseAllInputs();
        AutoHotmUpgrader.INSTANCE.beginHotmUpgradeSession(plannerConfig.getHotmPlan(), GlaciteCommissionsController::onHotmUpgradeResumeDoCommission);
        return true;
    }

    public static Unit onHotmUpgradeResumeDoCommission() {
        if (GlaciteCommissionsMacroFeature.INSTANCE.resolveTargetDetailed() == GlaciteCommissionsMacroFeature.Mode.UpgradeHotm) {
            GlaciteCommissionsMacroFeature.INSTANCE.updateState(GlaciteCommissionsMacroFeature.Mode.DoCommission);
        }
        return Unit.INSTANCE;
    }

    public static boolean isGlaciteCandidate(BlockPos pos) {
        boolean inValidRegion = pos.getZ() > 250 || pos.getX() < -32;
        if (!inValidRegion) {
            return false;
        }
        if (Objects.equals(GlaciteCommissionsMacroFeature.currentGemstoneType, "Glacite")
            && MiningTargetProfiles.INSTANCE.isInDwarvenBaseCampExclusion(pos)) {
            return false;
        }
        return GlaciteCommissionsMacroFeature.entryCache.getIfPresent(pos) == null
            && !GlaciteCommissionsMacroFeature.primaryItemSet.contains(pos);
    }

    public static boolean isPlayerIntersectingBlocks() {
        BlockPos playerBlock = MinecraftAccessor.getPlayer().blockPosition();
        for (int dx = -1; dx < 2; dx++) {
            for (int dy = 0; dy < 3; dy++) {
                for (int dz = -1; dz < 2; dz++) {
                    BlockPos pos = playerBlock.offset(dx, dy, dz);
                    VoxelShape shape = WorldUtils.getBlockStateOrCached(pos).getCollisionShape(MinecraftAccessor.getLevel(), pos);
                    if (!shape.isEmpty() && MinecraftAccessor.getPlayer().getBoundingBox().intersects(shape.bounds().move(pos))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static boolean isStandableSnowBlock(BlockPos pos, BlockState blockState) {
        Block[] snowBlocks = new Block[] { Blocks.SNOW, Blocks.SNOW_BLOCK };
        if (!NebulaRuntime.isPayloadAlt(blockState.getBlock(), (Object[]) snowBlocks)) {
            return false;
        }
        if (blockState.getCollisionShape(MinecraftAccessor.getLevel(), pos).isEmpty()) {
            return false;
        }
        for (int aboveOffset = 1; aboveOffset <= 3; aboveOffset++) {
            BlockPos abovePos = pos.above(aboveOffset);
            if (!WorldUtils.getBlockStateOrCached(abovePos).getCollisionShape(MinecraftAccessor.getLevel(), abovePos).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public static void checkVeinContested(GlaciteCommissionsMacroFeature self, BlockPos pos) {
        VeinContestTracker.VeinClaim claim = VeinClaimCache.getEarliestClaimNearBlockDefault(
            GlaciteCommissionsMacroFeature.fallbackClientClass, pos, 0.0, 2, null
        );
        if (claim != null) {
            NebulaChatLogger.processTextPrimary(
                self.getMacroName(),
                claim.getPlayerName() + " is mining at this spot, going to a different one..."
            );
            GlaciteCommissionsMacroFeature.alternateCount++;
        }
    }

    public static void dispatchClientTick(GlaciteCommissionsMacroFeature self) {
        self.processTargetSecondary();
        switch (self.resolveTargetDetailed()) {
            case Start -> startGlaciteCommissions(self);
            case OpenCommissions -> openCommissionsMenu(self);
            case CheckOutCommissions -> checkOutCommissionsMenu(self);
            case UpgradeHotm, Idle -> { }
            case GoToCommission -> goToCommission(self);
            case DoCommission -> self.resetStatePrimary();
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    public static void startGlaciteCommissions(GlaciteCommissionsMacroFeature self) {
        if (GlaciteCommissionsMacroFeature.internalEnabled) {
            if (!SkyBlockProfileTracker.INSTANCE.isSecondaryActive()
                || !SkyBlockProfileTracker.INSTANCE.isAltActive()
                || !PathfindingMapCache.INSTANCE.isActive()) {
                return;
            }
            if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.DWARVEN_MINES) {
                NebulaChatLogger.processTextSecondary(self.getMacroName(), "You must be in the Dwarven Mines to start this macro!");
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
                return;
            }
            self.updateState(GlaciteCommissionsMacroFeature.Mode.Idle);
            HotbarSlotStack.INSTANCE.processCount(
                GlaciteCommissionsMacroFeature.count,
                "glacitecommissions-pickaxe",
                GlaciteCommissionsMacroFeature::resolveTarget
            );
            return;
        }
        if (MiningStatsFetcher.INSTANCE.getCountPrimary() >= self.getColdThreshold().intValue()) {
            self.updateState(GlaciteCommissionsMacroFeature.Mode.Idle);
            self.processActionCallbackPrimary(GlaciteCommissionsMacroFeature::resolveTargetPrimary);
        } else {
            self.updateState(GlaciteCommissionsMacroFeature.Mode.OpenCommissions);
        }
    }

    public static void checkOutCommissionsMenu(GlaciteCommissionsMacroFeature self) {
        Screen screen = MinecraftAccessor.getInstance().gui.screen();
        if (!(screen instanceof ContainerScreen containerScreen)) {
            NebulaChatLogger.processTextPrimary(self.getMacroName(), "Unexpectedly closed commissions menu!");
            self.updateState(GlaciteCommissionsMacroFeature.Mode.OpenCommissions);
            return;
        }
        int waitTicks = GlaciteCommissionsMacroFeature.fallbackCount;
        GlaciteCommissionsMacroFeature.fallbackCount = waitTicks - 1;
        if (waitTicks > 0) {
            return;
        }
        ChestMenu menu = (ChestMenu) containerScreen.getMenu();
        List<Slot> slots = menu.slots.subList(11, 16);
        Map<Integer, Pair<String, Integer>> parsed = new LinkedHashMap<>();
        for (Slot slot : slots) {
            if (!slot.hasItem()) {
                return;
            }
            ItemStack itemStack = slot.getItem();
            if (!itemStack.is(Items.WRITABLE_BOOK)) {
                continue;
            }
            List<?> rawLore = SkyBlockItemUtils.resolveItems(itemStack);
            List<String> cleanedLore = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(rawLore, 10));
            for (Object lineObj : rawLore) {
                cleanedLore.add(StringsKt.trim(NebulaRuntime.parseTextSecondary((String) lineObj)).toString());
            }
            List<String> reversedLore = CollectionsKt.reversed(cleanedLore);
            boolean completed = false;
            int hotmXp = 0;
            for (String line : reversedLore) {
                if (Objects.equals(line, "COMPLETED")) {
                    completed = true;
                }
                if (line.contains("HOTM Exp")) {
                    String numStr = StringsKt.removePrefix(
                        StringsKt.removePrefix(KotlinStringUtils.substringBefore(line, " HOTM Exp"), "- "),
                        "+"
                    );
                    try {
                        hotmXp += Integer.parseInt(numStr);
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
            if (completed) {
                SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, menu, slot.index, 0, null, 6, null);
                GlaciteCommissionsMacroFeature.fallbackCount = 10;
                GlaciteCommissionsMacroFeature.nestedState.applyDistance(1.0);
                GlaciteCommissionsMacroFeature.primaryNestedState.applyDistance((double) hotmXp);
                return;
            }
            List regexes = GlaciteCommissionsMacroFeature.rotationDistanceThresholdSetting;
            for (String line : reversedLore) {
                int matchedIdx = -1;
                for (int i = 0; i < regexes.size(); i++) {
                    Regex regex = (Regex) regexes.get(i);
                    if (regex.matches(line)) {
                        matchedIdx = i;
                        break;
                    }
                }
                if (matchedIdx != -1) {
                    MatchResult match = ((Regex) regexes.get(matchedIdx)).matchEntire(line);
                    if (match != null && match.getGroupValues().size() > 1) {
                        String targetName = match.getGroupValues().get(1);
                        parsed.putIfAbsent(matchedIdx, TuplesKt.to(targetName, hotmXp));
                    }
                    break;
                }
            }
        }
        Integer bestKey = (Integer) CollectionsKt.minOrNull(parsed.keySet());
        if (bestKey == null) {
            NebulaChatLogger.processTextSecondary(self.getMacroName(), "Failed to parse commissions!");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
            return;
        }
        Pair<String, Integer> chosen = parsed.get(bestKey);
        GlaciteCommissionsMacroFeature.primaryCount = bestKey;
        GlaciteCommissionsMacroFeature.currentGemstoneType = chosen.component1();
        GlaciteCommissionsMacroFeature.secondaryCount = chosen.component2();
        self.updateText(self.resolveGemstoneCollector());
        MinecraftAccessor.getPlayer().closeContainer();
        if (GlaciteCommissionsMacroFeature.primaryIndex != null) {
            HotbarSlotStack.INSTANCE.processCount(GlaciteCommissionsMacroFeature.primaryIndex, "glacitecommissions-drill");
        }
        GlaciteCommissionsMacroFeature.cooldownTimer.reset();
        GlaciteCommissionsMacroFeature.items = null;
        GlaciteCommissionsMacroFeature.alternateCount = -1;
        refreshGlaciteCommissionTarget(self);
        self.processTargetCompact();
    }

    public static void refreshGlaciteCommissionTarget(GlaciteCommissionsMacroFeature self) {
        self.clearRuntimeState();
        int commissionType = GlaciteCommissionsMacroFeature.primaryCount;
        String targetName = GlaciteCommissionsMacroFeature.currentGemstoneType;
        int anchorMode = self.resolveCount();
        boolean routesMode = self.getRoutesMode();
        Function0<List> anchorSupplier = (routesMode && anchorMode >= 2) ? GlaciteCommissionsMacroFeature::resolveItems : null;
        boolean anchorWhitelist = anchorMode == 2;
        Function2<BlockPos, BlockState, Boolean> targetPredicate = (pos, state) ->
            GlaciteCommissionsMacroFeature.isGlaciteCommissionsMacroFeature(self, pos, state);

        GlaciteCommissionsMacroFeature.routeData = null;
        if (commissionType == 0) {
            MiningBlock gemBlock = null;
            for (Object item : MiningBlockPresets.Ruby.INSTANCE.getItemSet()) {
                MiningBlock candidate = (MiningBlock) item;
                if (Objects.equals(candidate.getName(), targetName)) {
                    gemBlock = candidate;
                    break;
                }
            }
            if (gemBlock == null) {
                NebulaChatLogger.processTextSecondary(self.getMacroName(), "Unknown gemstone commission target: " + targetName);
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
                return;
            }
            if (routesMode && self.getUseGemstoneRoutes()) {
                RouteOptionSetting routeSetting = (RouteOptionSetting) GlaciteCommissionsMacroFeature.lookupMap.get(targetName);
                Object opt = routeSetting != null ? routeSetting.getValue() : null;
                if (opt instanceof RouteBase rb) {
                    GlaciteCommissionsMacroFeature.routeData = rb;
                }
            }
            double reach = GlaciteCommissionsMacroFeature.Companion.INSTANCE.getReach().doubleValue();
            ConfigurableBlockSelector selector = MiningTargetProfiles.INSTANCE.createGemstoneRouteProfile(
                SetsKt.setOf(gemBlock), false, reach, anchorSupplier, targetPredicate, anchorWhitelist
            );
            GlaciteCommissionsMacroFeature.secondaryClientClass = selector;
            GlaciteCommissionsMacroFeature.secondaryNestedState = GlaciteCommissionsMacroFeature.buildActiveMiningSettings();
            GlaciteCommissionsMacroFeature.itemSet = (routesMode && GlaciteCommissionsMacroFeature.routeData instanceof MiningRoute mr)
                ? mr.getEntries()
                : SetsKt.emptySet();
            GlaciteCommissionsMacroFeature.goblinTarget = new MiningTargetController(selector, null);
        } else if (commissionType == 1) {
            VeinTargetSelector veinSelector = new VeinTargetSelector(
                () -> GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getOptimizeMiningSpread(),
                GlaciteCommissionsMacroFeature::resolveCountPrimary
            );
            BlockCandidateStrategy candidateStrategy = GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getOptimizeMiningSpread()
                ? new VeinBlockCandidateStrategy(veinSelector)
                : BlockCandidateStrategy.Neutral.INSTANCE;
            double reach = GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getReach().doubleValue();
            ConfigurableBlockSelector selector;
            switch (targetName) {
                case "Glacite" -> {
                    if (routesMode && self.getUseGlaciteRoute() && self.getGlaciteRoute() instanceof RouteBase rb) {
                        GlaciteCommissionsMacroFeature.routeData = rb;
                    }
                    selector = MiningTargetProfiles.INSTANCE.createGlaciteProfile(reach, anchorSupplier, targetPredicate, anchorWhitelist, candidateStrategy);
                }
                case "Tungsten" -> {
                    if (routesMode && self.getUseTungstenRoute() && self.getTungstenRoute() instanceof RouteBase rb) {
                        GlaciteCommissionsMacroFeature.routeData = rb;
                    }
                    selector = MiningTargetProfiles.INSTANCE.createAllTungstenProfile(reach, anchorSupplier, targetPredicate, anchorWhitelist, candidateStrategy);
                }
                case "Umber" -> {
                    if (routesMode && self.getUseUmberRoute() && self.getUmberRoute() instanceof RouteBase rb) {
                        GlaciteCommissionsMacroFeature.routeData = rb;
                    }
                    selector = MiningTargetProfiles.INSTANCE.createAllUmberProfile(reach, anchorSupplier, targetPredicate, anchorWhitelist, candidateStrategy);
                }
                default -> {
                    NebulaChatLogger.processTextSecondary(self.getMacroName(), "Unknown glacite commission target: " + targetName);
                    MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
                    return;
                }
            }
            GlaciteCommissionsMacroFeature.secondaryClientClass = selector;
            GlaciteCommissionsMacroFeature.secondaryNestedState = GlaciteCommissionsMacroFeature.buildActiveMiningSettings();
            GlaciteCommissionsMacroFeature.itemSet = (routesMode && GlaciteCommissionsMacroFeature.routeData instanceof MiningRoute mr)
                ? mr.getEntries()
                : SetsKt.emptySet();
            GlaciteCommissionsMacroFeature.goblinTarget = new MiningTargetController(selector, veinSelector);
        }
    }

    public static void openCommissionsMenu(GlaciteCommissionsMacroFeature self) {
        self.updateState(GlaciteCommissionsMacroFeature.Mode.Idle);
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        if (hitResult != null && hitResult.getType() == Type.ENTITY) {
            ViewAim viewAim = new ViewAim(new Rotation(Rotation.COMPANION.getRotationSecondary().getYaw(), 88.0F), 2.0F);
            AimSettings aimSettings = new AimSettings(
                false,
                GlaciteCommissionsMacroFeature::openTarget,
                GlaciteCommissionsController::interactWithCommissionEmissary
            );
            RotationController.invokeWithDefaults(RotationController.INSTANCE, viewAim, aimSettings, false, 4, null);
            return;
        }
        Function0 waitScreenAction = GlaciteCommissionsController::waitCommissionsMenuOpen;
        performRodSwapThen(action -> swapToPigeonAndInteract(waitScreenAction));
    }

    private static void performRodSwapThen(Function1<Function0, Unit> nextStep) {
        if (GlaciteCommissionsMacroFeature.index != null) {
            int rodSlot = GlaciteCommissionsMacroFeature.index;
            Function0 afterSwap = () -> {
                InputController.INSTANCE.rightClick();
                int delayTicks = GlaciteCommissionsMacroFeature.INSTANCE.getRodSwapDelay().intValue();
                TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(delayTicks, () -> nextStep.invoke(null));
                return Unit.INSTANCE;
            };
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, rodSlot, false, afterSwap, 2, null);
        } else {
            nextStep.invoke(null);
        }
    }

    private static Unit swapToPigeonAndInteract(Function0 onDone) {
        HotbarSlotStack.INSTANCE.processCount(
            GlaciteCommissionsMacroFeature.secondaryIndex,
            "glacitecommissions-pigeon",
            (Function0) () -> onEmissaryInteractComplete(onDone)
        );
        return Unit.INSTANCE;
    }

    public static Unit onEmissaryInteractComplete(Function0 action) {
        InputController.INSTANCE.rightClick();
        if (GlaciteCommissionsMacroFeature.primaryIndex != null) {
            TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(1, GlaciteCommissionsController::restoreDrillAfterPigeon);
        }
        action.invoke();
        return Unit.INSTANCE;
    }

    public static Unit restoreDrillAfterPigeon() {
        HotbarSlotStack.INSTANCE.processCount(GlaciteCommissionsMacroFeature.secondaryIndex, "glacitecommissions-pigeon");
        HotbarSwapManager.INSTANCE.processCount(
            GlaciteCommissionsMacroFeature.primaryIndex,
            true,
            (Function0) () -> {
                HotbarSlotStack.invokeWithDefaults(
                    HotbarSlotStack.INSTANCE, GlaciteCommissionsMacroFeature.primaryIndex, "glacitecommissions-drill", null, 4, null
                );
                return Unit.INSTANCE;
            }
        );
        return Unit.INSTANCE;
    }

    public static Unit waitCommissionsMenuOpen() {
        TickSchedulerUtils.waitUntil(
            TickScheduler.COMPANION.getPreTickScheduler(),
            () -> MinecraftAccessor.getInstance().gui.screen() != null,
            DurationKt.toDuration(1, DurationUnit.SECONDS),
            GlaciteCommissionsMacroFeature::resolveTargetPrimary,
            GlaciteCommissionsMacroFeature::resolveTargetFallback
        );
        return Unit.INSTANCE;
    }

    public static void interactWithCommissionEmissary() {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        if ((hitResult != null ? hitResult.getType() : null) != Type.ENTITY) {
            GlaciteCommissionsMacroFeature.INSTANCE.updateState(GlaciteCommissionsMacroFeature.Mode.OpenCommissions);
            return;
        }
        MovementController.OverrideClientInput.setOverridesDefault(
            MovementController.OverrideClientInput.INSTANCE, true, null, null, null, null, null, null, 126, null
        );
        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(5, GlaciteCommissionsController::releaseEmissaryMovementOverride);
    }

    private static Unit releaseEmissaryMovementOverride() {
        MovementController.OverrideClientInput.setOverridesDefault(
            MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 126, null
        );
        GlaciteCommissionsMacroFeature.INSTANCE.updateState(GlaciteCommissionsMacroFeature.Mode.OpenCommissions);
        return Unit.INSTANCE;
    }

    public static void goToCommission(GlaciteCommissionsMacroFeature self) {
        if (GlaciteCommissionsMacroFeature.primaryCount != 1 && self.getRoutesMode() && self.getUseGemstoneReturnRoutes()) {
            self.processTargetChecked();
        } else {
            self.updateState(GlaciteCommissionsMacroFeature.Mode.DoCommission);
        }
    }

    public static void stopMiningAndClearTargets() {
        BlockMiningController.INSTANCE.updateState();
        boolean sneak = GlaciteCommissionsMacroFeature.primaryCount == 0
            ? GlaciteCommissionsMacroFeature.Companion.INSTANCE.getSneak()
            : GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getSneak();
        BlockMiningController.INSTANCE.applyEnabled(!sneak);
        BlockMiningController.INSTANCE.stopTask();
        RouteExecutor.INSTANCE.stopTask();
        GlaciteCommissionsMacroFeature.goblinTarget.clearTargets();
    }

    public static void onChatReceiveCommissionComplete(GlaciteCommissionsMacroFeature self, ChatEvent.Receive receive) {
        if (self.resolveTargetDetailed() != GlaciteCommissionsMacroFeature.Mode.DoCommission) {
            return;
        }
        String text = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (text.endsWith("Commission Complete! Visit the King to claim your rewards!") && !text.contains(":")) {
            TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(5, GlaciteCommissionsMacroFeature::resolveTargetExtended);
        }
    }

    public static void onChatReceiveCampfireReset(ChatEvent.Receive receive) {
        if (GlaciteCommissionsMacroFeature.enabled && !GlaciteCommissionsMacroFeature.primaryEnabled) {
            String text = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
            if (Objects.equals(text, "The warmth of the campfire reduced your \u2744 Cold to 0!")) {
                GlaciteCommissionsMacroFeature.primaryEnabled = true;
            }
        }
    }

    public static void scheduleWarpToCamp(GlaciteCommissionsMacroFeature self, Function0 action) {
        GlaciteCommissionsMacroFeature.enabled = true;
        GlaciteCommissionsMacroFeature.primaryEnabled = false;
        TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(5, () -> executeWarpCamp(self, action));
    }

    private static Unit executeWarpCamp(GlaciteCommissionsMacroFeature self, Function0 action) {
        NebulaChatLogger.valueWithDefaults("/warp camp", false, 2, null);
        TickSchedulerUtils.waitUntil(
            TickScheduler.COMPANION.getPreTickScheduler(),
            GlaciteCommissionsController::isNearGlaciteCampfire,
            DurationKt.toDuration(3, DurationUnit.SECONDS),
            () -> {
                NebulaChatLogger.processTextPrimary(self.getMacroName(), "Failed to warp to camp, retrying...");
                scheduleWarpToCamp(self, action);
                return Unit.INSTANCE;
            },
            () -> waitForCampfireWarmth(self, action)
        );
        return Unit.INSTANCE;
    }

    private static Unit waitForCampfireWarmth(GlaciteCommissionsMacroFeature self, Function0 action) {
        TickSchedulerUtils.waitUntil(
            TickScheduler.COMPANION.getPreTickScheduler(),
            () -> GlaciteCommissionsMacroFeature.primaryEnabled,
            DurationKt.toDuration(5, DurationUnit.SECONDS),
            () -> onColdResetTimeout(self, action),
            () -> {
                GlaciteCommissionsMacroFeature.enabled = false;
                GlaciteCommissionsMacroFeature.primaryEnabled = false;
                action.invoke();
                return Unit.INSTANCE;
            }
        );
        return Unit.INSTANCE;
    }

    private static Unit onColdResetTimeout(GlaciteCommissionsMacroFeature self, Function0 action) {
        if (MiningStatsFetcher.INSTANCE.getCountPrimary() == 0) {
            NebulaChatLogger.processTextPrimary(self.getMacroName(), "Could not detect cold reset text message!");
            GlaciteCommissionsMacroFeature.enabled = false;
            GlaciteCommissionsMacroFeature.primaryEnabled = false;
            action.invoke();
        } else {
            NebulaChatLogger.processTextSecondary(self.getMacroName(), "Something went wrong while trying to reset cold!");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(self, MacroLifecycleManager.Mode.ERROR);
        }
        return Unit.INSTANCE;
    }

    public static boolean isNearGlaciteCampfire() {
        return Objects.equals(MobHeadTextureUtil.resolveBlockPosForEntityPrimary(MinecraftAccessor.getPlayer()), CAMPFIRE_BLOCK_POS)
            && PathfindingMapCache.INSTANCE.isActive();
    }

    public static boolean isInGlaciteTunnelsProfile() {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.DWARVEN_MINES
            && GLACITE_AREAS.contains(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT());
    }

    public static void stopDynamicWalk(GlaciteCommissionsMacroFeature self) {
        NebulaChatLogger.logText(self.getMacroName(), "Mining target found, stopping dynamic walk");
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        if (GlaciteCommissionsMacroFeature.activeJob != null) {
            KotlinStdlib.cancelJob(GlaciteCommissionsMacroFeature.activeJob, null, 1);
        }
        GlaciteCommissionsMacroFeature.activeJob = null;
        GlaciteCommissionsMacroFeature.blockPos = null;
        GlaciteCommissionsMacroFeature.primaryBlockPos = null;
        GlaciteCommissionsMacroFeature.extendedEnabled = false;
    }

    public static void clearCombatTargetState() {
        GlaciteCommissionsMacroFeature.targetEntity = null;
        GlaciteCommissionsMacroFeature.fallbackEnabled = false;
        if (GlaciteCommissionsMacroFeature.rotationHandle != null) {
            GlaciteCommissionsMacroFeature.rotationHandle.processTarget();
        }
        GlaciteCommissionsMacroFeature.rotationHandle = null;
        GlaciteCommissionsMacroFeature.value = null;
    }

    public static Vec3 resolveWaypointAnchorCenter(GlaciteCommissionsMacroFeature self) {
        if (self.getRoutesMode() && self.resolveCount() == 2 && GlaciteCommissionsMacroFeature.routeData instanceof MiningRoute miningRoute) {
            BlockPos pos = (BlockPos) CollectionsKt.firstOrNull(miningRoute.resolveItems(RouteExecutor.INSTANCE.getCount()));
            return pos != null ? WorldUtils.centerOf(pos) : null;
        }
        return null;
    }

    public static PathfindingEngine.SneakPolicy resolveSneakPolicy() {
        boolean sneak = GlaciteCommissionsMacroFeature.primaryCount == 0
            ? GlaciteCommissionsMacroFeature.Companion.INSTANCE.getSneak()
            : GlaciteCommissionsMacroFeature.GlaciteUmber.INSTANCE.getSneak();
        if (!sneak) {
            return PathfindingEngine.SneakPolicy.NEVER;
        }
        RouteWaypoint waypoint = RouteExecutor.INSTANCE.getWaypointNodePrimary();
        if (waypoint != null && waypoint.getPos().getY() < MinecraftAccessor.getPlayer().getBlockY() - 1) {
            return PathfindingEngine.SneakPolicy.NEVER;
        }
        return PathfindingEngine.SneakPolicy.ALWAYS;
    }

    public static void launchCloserVeinSearchIfNeeded() {
        if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()
            || !MovementPathExecutor.INSTANCE.isRunning()
            || GlaciteCommissionsMacroFeature.activeJob != null) {
            return;
        }
        BlockPos standPos = GlaciteCommissionsMacroFeature.blockPos;
        BlockPos targetBlockPos = GlaciteCommissionsMacroFeature.primaryBlockPos;
        if (standPos == null || targetBlockPos == null) {
            return;
        }
        if (WorldUtils.distanceToBlockCenter(MinecraftAccessor.getPlayer().getEyePosition(), targetBlockPos) >= 7.0) {
            GlaciteCommissionsMacroFeature.activeJob = CoroutineUtils.launch(
                NebulaRuntime.getCLIENT_SCOPE(),
                new GlaciteCommissionsMacroAsyncTask(targetBlockPos, standPos, null)
            );
        }
    }

    public static void checkHotmUpgradeBeforeCommission(GlaciteCommissionsMacroFeature self) {
        HotmPlannerConfig config = (HotmPlannerConfig) GlaciteCommissionsMacroFeature.hotmPlannerSetting.getValue();
        if (self.getAutoHotmUpgrader() && AutoHotmUpgrader.INSTANCE.isUnknown(config.getHotmPlan(), self.getHotmMinUpgrades().intValue())) {
            self.updateState(GlaciteCommissionsMacroFeature.Mode.UpgradeHotm);
            TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(10, () -> startDelayedHotmUpgrade(self, config));
        } else {
            self.updateState(GlaciteCommissionsMacroFeature.Mode.GoToCommission);
        }
    }

    private static Unit startDelayedHotmUpgrade(GlaciteCommissionsMacroFeature self, HotmPlannerConfig config) {
        if (self.resolveTargetDetailed() == GlaciteCommissionsMacroFeature.Mode.UpgradeHotm) {
            AutoHotmUpgrader.INSTANCE.beginHotmUpgradeSession(config.getHotmPlan(), () -> finishHotmUpgradeToGoTo(self));
        }
        return Unit.INSTANCE;
    }

    private static Unit finishHotmUpgradeToGoTo(GlaciteCommissionsMacroFeature self) {
        if (self.resolveTargetDetailed() == GlaciteCommissionsMacroFeature.Mode.UpgradeHotm) {
            self.updateState(GlaciteCommissionsMacroFeature.Mode.GoToCommission);
        }
        return Unit.INSTANCE;
    }

    public static void tryStartInitialHotmUpgrade(GlaciteCommissionsMacroFeature self) {
        HotmPlannerConfig config = (HotmPlannerConfig) GlaciteCommissionsMacroFeature.hotmPlannerSetting.getValue();
        if (self.getAutoHotmUpgrader() && AutoHotmUpgrader.INSTANCE.isUnknown(config.getHotmPlan(), self.getHotmMinUpgrades().intValue())) {
            self.updateState(GlaciteCommissionsMacroFeature.Mode.UpgradeHotm);
            AutoHotmUpgrader.INSTANCE.beginHotmUpgradeSession(config.getHotmPlan(), () -> {
                if (self.resolveTargetDetailed() == GlaciteCommissionsMacroFeature.Mode.UpgradeHotm) {
                    GlaciteCommissionsMacroFeature.internalEnabled = false;
                    self.updateState(GlaciteCommissionsMacroFeature.Mode.Start);
                }
                return Unit.INSTANCE;
            });
        } else {
            GlaciteCommissionsMacroFeature.internalEnabled = false;
            self.updateState(GlaciteCommissionsMacroFeature.Mode.Start);
        }
    }

    public static boolean canReachTargetFromStand(BlockPos targetPos, BlockPos standPos, BlockState blockState) {
        double standTopY = blockState.getCollisionShape(MinecraftAccessor.getLevel(), standPos).max(Axis.Y);
        double eyeHeightOffset = MobHeadTextureUtil.resolveVecForPlayerAlt(MinecraftAccessor.getPlayer()).y - MinecraftAccessor.getPlayer().getY();
        Vec3 eyeFromStand = WorldUtils.offsetFromCorner(standPos, 0.5, standTopY + eyeHeightOffset, 0.5);
        BlockMiningController.MiningSettings settings = GlaciteCommissionsMacroFeature.secondaryNestedState;
        if (settings == null) {
            settings = GlaciteCommissionsMacroFeature.buildActiveMiningSettings();
            GlaciteCommissionsMacroFeature.secondaryNestedState = settings;
        }
        double effectiveReach = settings.isMovement() ? Math.min(settings.getReach(), 4.5) : settings.getReach();
        double verticalDelta = (double) targetPos.getY() - eyeFromStand.y;
        return verticalDelta >= -4.0
            && verticalDelta <= 3.0
            && Rotation.Companion.applyWithDefaults(
                Rotation.COMPANION, targetPos, effectiveReach, eyeFromStand, false, false, false, false, true, false, false, null, 1912, null
            ) != null;
    }

    public static String resolveCollectorName() {
        return switch (GlaciteCommissionsMacroFeature.primaryCount) {
            case 0 -> GlaciteCommissionsMacroFeature.currentGemstoneType + " Gemstone Collector";
            case 1 -> GlaciteCommissionsMacroFeature.currentGemstoneType + " Collector";
            default -> "Unknown";
        };
    }

    public static boolean isValidGoblinEntity(LivingEntity entity, Vec3 origin, double maxDist) {
        return entity.isAlive()
            && MobHeadTextureUtil.matchesEntityAlt(entity)
            && Objects.equals(entity.getName().getString(), "Goblin ")
            && entity.getBoundingBox().distanceToSqr(origin) <= maxDist * maxDist;
    }

    public static List resolveActiveWaypointItems() {
        if (GlaciteCommissionsMacroFeature.routeData instanceof MiningRoute miningRoute) {
            return miningRoute.resolveItems(RouteExecutor.INSTANCE.getPrimaryCount());
        }
        return null;
    }
}
