package zip.nebula.client.feature.rift.mining;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.vein.solver.VeinContestTracker;
import zip.nebula.client.feature.rift.TimiteMacroFeature.MacroState;
import zip.nebula.client.feature.rift.TimiteMacroFeature.Vein;
import zip.nebula.client.feature.rift.TimiteMacroFeature;
import zip.nebula.client.feature.rift.TimiteVeinPlanner;
import zip.nebula.client.feature.rift.navigation.RiftStorageDepositTask;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.item.CraftingRecipe;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class TimiteChainRunner {
    private static final int RECOLOR_TIMEOUT_TICKS = 80;
    private static final int MAX_MINING_RETRIES = 3;

    private TimiteChainRunner() {
    }

    public static void updateItemCollectionStats(
        List<Pair<String, MacroStatsTracker.NamedEntry>> statPairs,
        Map<String, Integer> baselineCounts
    ) {
        for (Pair<String, MacroStatsTracker.NamedEntry> entry : statPairs) {
            String itemId = entry.getFirst();
            MacroStatsTracker.NamedEntry stat = entry.getSecond();
            int currentCount = SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, itemId, false, 2, null);
            Integer previous = baselineCounts.get(itemId);
            int baseline = previous != null ? previous : currentCount;
            if (currentCount > baseline) {
                stat.applyDistance(currentCount - baseline);
            }
            baselineCounts.put(itemId, currentCount);
        }
    }

    public static boolean shouldAbandonWalkForContestedVein(TimiteMacroFeature macro) {
        Vein currentVein = TimiteMacroFeature.vein;
        if (currentVein == null || TimiteMacroFeature.macroState != MacroState.WalkToStand || TimiteMacroFeature.counter != 0) {
            return false;
        }
        VeinContestTracker.VeinClaim claim = VeinContestTracker.findEarliestClaimOnBlocksDefault(
            VeinContestTracker.INSTANCE,
            currentVein.getBlocks(),
            null,
            2,
            null
        );
        if (claim == null || !claim.isConfirmed()) {
            return false;
        }
        TimiteMacroFeature.primaryLookupCache.put(currentVein.getSeed(), Unit.INSTANCE);
        macro.clearRuntimeState();
        TimiteMacroFeature.vein = null;
        macro.transitionToStateInternal(MacroState.SelectVein);
        return true;
    }

    public static boolean verifyHotbarToolsAndBegin(TimiteMacroFeature macro) {
        if (!macro.isAtMountaintopInternal()) {
            return false;
        }
        Integer pickSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[]{"CHRONO_PICKAXE"});
        TimiteMacroFeature.selectedIndex = pickSlot != null ? pickSlot : -1;
        if (TimiteMacroFeature.selectedIndex == -1) {
            NebulaChatLogger.processTextSecondary(macro.getMacroName(), "You need a Rift pickaxe in your hotbar.");
            return false;
        }
        Integer gunSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[]{"TIME_GUN"});
        TimiteMacroFeature.activeSelectedIndex = gunSlot != null ? gunSlot : -1;
        if (TimiteMacroFeature.activeSelectedIndex == -1) {
            NebulaChatLogger.processTextSecondary(macro.getMacroName(), "You need a Time Gun in your hotbar.");
            return false;
        }
        macro.transitionToStateInternal(MacroState.SelectVein);
        return true;
    }

    public static void tickSelectVeinState(TimiteMacroFeature macro) {
        if (checkAndEnterInventoryMaintenance(macro)) {
            return;
        }
        TimiteMacroFeature.ACTIVE_ITEMS.clear();
        TimiteMacroFeature.counter = 0;
        DyeColor targetColor = TimiteCraftingHelper.resolveTargetDyeColor(macro.getModeInternal());
        TimiteMacroFeature.vein = TimiteVeinScanner.selectBestVein(
            TimiteMacroFeature.lazyValue.getValue(),
            targetColor,
            TimiteMacroFeature.lookupCache,
            TimiteMacroFeature.primaryLookupCache
        );
        if (TimiteMacroFeature.vein != null) {
            TimiteMacroFeature.targetPos = null;
            TimiteMacroFeature.activeTargetPos = null;
            selectStandSpotForCurrentVein(macro);
        }
    }

    public static void tickWalkToStandState(TimiteMacroFeature macro) {
        Vein currentVein = TimiteMacroFeature.vein;
        if (currentVein == null) {
            macro.transitionToStateInternal(MacroState.SelectVein);
            return;
        }
        if (TimiteMacroFeature.targetPos == null) {
            selectStandSpotForCurrentVein(macro);
            return;
        }
        BlockPos dest = TimiteMacroFeature.targetPos;
        SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(dest);
        Vec3 lookCenter = WorldUtils.centerOf(currentVein.getSeed());
        WalkSettings walkSettings = new WalkSettings(PathfindingEngine.SneakPolicy.NEVER);
        PathfindingEngine.Settings engineSettings = new PathfindingEngine.Settings(
            TimiteMacroFeature::updateTimiteMacroFast,
            (Function1<Object, Object>) reason -> TimiteMacroFeature.collectBlockPos(dest, (String) reason),
            0.5,
            lookCenter,
            walkSettings
        );
        PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spatialTarget, null, engineSettings, null, 10, null);
    }

    public static void selectStandSpotForCurrentVein(TimiteMacroFeature macro) {
        Vein currentVein = TimiteMacroFeature.vein;
        if (currentVein == null) {
            macro.transitionToStateInternal(MacroState.SelectVein);
            return;
        }
        if (handleVeinContest(macro, currentVein)) {
            return;
        }
        TimiteVeinScanner.expandVein(currentVein);
        DyeColor targetColor = TimiteCraftingHelper.resolveTargetDyeColor(macro.getModeInternal());
        List<BlockPos> targetBlocks = TimiteVeinScanner.collectTargetableBlocks(
            currentVein,
            targetColor,
            TimiteMacroFeature.lookupCache
        );
        if (targetBlocks.isEmpty()) {
            markVeinCooldownAndReselect(macro, currentVein);
            return;
        }
        TimiteMacroFeature.targetPos = TimiteVeinScanner.findBestStandSpot(targetBlocks, TimiteMacroFeature.currentLookupCache);
        if (TimiteMacroFeature.targetPos == null) {
            markVeinCooldownAndReselect(macro, currentVein);
            return;
        }
        macro.transitionToStateInternal(MacroState.WalkToStand);
    }

    private static void markVeinCooldownAndReselect(TimiteMacroFeature macro, Vein currentVein) {
        TimiteMacroFeature.primaryLookupCache.put(currentVein.getSeed(), Unit.INSTANCE);
        TimiteMacroFeature.vein = null;
        macro.transitionToStateInternal(MacroState.SelectVein);
    }

    public static void advanceTarget(TimiteMacroFeature macro) {
        if (checkAndEnterInventoryMaintenance(macro)) {
            return;
        }
        TimiteMacroFeature.active = false;
        Vein currentVein = TimiteMacroFeature.vein;
        if (currentVein == null) {
            macro.transitionToStateInternal(MacroState.SelectVein);
            return;
        }
        if (handleVeinContest(macro, currentVein)) {
            return;
        }
        TimiteVeinScanner.expandVein(currentVein);
        DyeColor targetColor = TimiteCraftingHelper.resolveTargetDyeColor(macro.getModeInternal());
        if (macro.getAgingTypeInternal() == 1) {
            advanceFullVeinChainTarget(macro, currentVein, targetColor);
            return;
        }
        List<BlockPos> candidates = TimiteVeinScanner.collectTargetableBlocks(
            currentVein,
            targetColor,
            TimiteMacroFeature.lookupCache
        );
        List<BlockPos> reachable = TimiteVeinScanner.filterReachableTargets(candidates);
        TimiteMacroFeature.activeTargetPos = TimiteVeinScanner.findClosestByRotation(reachable);
        finalizeChosenTarget(macro, targetColor);
    }

    @SuppressWarnings("unchecked")
    private static void advanceFullVeinChainTarget(TimiteMacroFeature macro, Vein currentVein, DyeColor targetColor) {
        if (TimiteMacroFeature.ACTIVE_ITEMS.isEmpty()) {
            int chainLimit = TimiteCraftingHelper.computeCraftingChainLimit(
                macro.getModeInternal(),
                macro.getMaxChainSizeInternal(),
                targetColor
            );
            TimiteMacroFeature.activeTargetPos = null;
            List<BlockPos> candidates = TimiteVeinScanner.collectTargetableBlocks(
                currentVein,
                targetColor,
                TimiteMacroFeature.lookupCache
            );
            List<BlockPos> reachable = TimiteVeinScanner.filterReachableTargets(candidates);
            TimiteMacroFeature.ACTIVE_ITEMS.addAll((List<BlockPos>) new TimiteVeinPlanner(reachable, chainLimit).getItems());
            TimiteMacroFeature.counter = 0;
        }
        if (stepThroughFullVeinChain(macro, targetColor)) {
            return;
        }
        TimiteMacroFeature.activeTargetPos = CollectionsKt.lastOrNull(TimiteMacroFeature.ACTIVE_ITEMS);
        if (TimiteMacroFeature.activeTargetPos != null) {
            macro.transitionToStateInternal(MacroState.MineTarget);
            return;
        }
        finalizeChosenTarget(macro, targetColor);
    }

    private static boolean stepThroughFullVeinChain(TimiteMacroFeature macro, DyeColor targetColor) {
        while (TimiteMacroFeature.counter < TimiteMacroFeature.ACTIVE_ITEMS.size()) {
            BlockPos chainPos = TimiteMacroFeature.ACTIVE_ITEMS.get(TimiteMacroFeature.counter);
            DyeColor paneColor = TimiteCraftingHelper.resolvePaneColor(WorldUtils.getBlockStateOrCached(chainPos).getBlock());
            boolean invalid = TimiteMacroFeature.lookupCache.getIfPresent(chainPos) != null
                || paneColor == null
                || !TimiteCraftingHelper.canAgeFromTo(paneColor, targetColor);
            if (invalid) {
                if (TimiteMacroFeature.counter <= 0) {
                    TimiteMacroFeature.ACTIVE_ITEMS.clear();
                    TimiteMacroFeature.activeTargetPos = null;
                    advanceTarget(macro);
                    return true;
                }
                TimiteMacroFeature.ACTIVE_ITEMS.subList(TimiteMacroFeature.counter, TimiteMacroFeature.ACTIVE_ITEMS.size()).clear();
                return false;
            }
            TimiteMacroFeature.activeTargetPos = chainPos;
            TimiteMacroFeature.activeCounter = 0;
            if (paneColor != targetColor) {
                macro.transitionToStateInternal(MacroState.RecolorTarget);
                return true;
            }
            TimiteMacroFeature.counter++;
            TimiteMacroFeature.activeTargetPos = null;
        }
        return false;
    }

    private static void finalizeChosenTarget(TimiteMacroFeature macro, DyeColor targetColor) {
        BlockPos chosen = TimiteMacroFeature.activeTargetPos;
        if (chosen == null) {
            if (TimiteMacroFeature.targetPos != null) {
                TimiteMacroFeature.currentLookupCache.put(TimiteMacroFeature.targetPos, Unit.INSTANCE);
            }
            TimiteMacroFeature.targetPos = null;
            selectStandSpotForCurrentVein(macro);
            return;
        }
        TimiteMacroFeature.activeCounter = 0;
        StainedGlassPaneBlock pane = (StainedGlassPaneBlock) WorldUtils.getBlockStateOrCached(chosen).getBlock();
        MacroState nextState = pane.getColor() == targetColor ? MacroState.MineTarget : MacroState.RecolorTarget;
        macro.transitionToStateInternal(nextState);
    }

    public static void tickRecolorTargetState(TimiteMacroFeature macro) {
        BlockPos pos = TimiteMacroFeature.activeTargetPos;
        if (pos == null) {
            advanceTarget(macro);
            return;
        }
        DyeColor currentColor = TimiteCraftingHelper.resolvePaneColor(WorldUtils.getBlockStateOrCached(pos).getBlock());
        DyeColor targetColor = TimiteCraftingHelper.resolveTargetDyeColor(macro.getModeInternal());
        if (currentColor == null || !TimiteCraftingHelper.canAgeFromTo(currentColor, targetColor)) {
            abortRecolorOnTarget(macro, pos);
            return;
        }
        if (currentColor == targetColor) {
            completeRecolorStep(macro);
            return;
        }
        if (isBlockedByAnotherPlayer(macro, pos) || !macro.equipToolSlotInternal(TimiteMacroFeature.activeSelectedIndex)) {
            return;
        }
        aimAndFireTimeGun(macro, pos);
    }

    private static void completeRecolorStep(TimiteMacroFeature macro) {
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
        macro.finishActiveRotationInternal();
        TimiteMacroFeature.active = false;
        if (macro.getAgingTypeInternal() == 1) {
            TimiteMacroFeature.counter++;
            TimiteMacroFeature.activeTargetPos = null;
            advanceTarget(macro);
        } else {
            macro.transitionToStateInternal(MacroState.MineTarget);
        }
    }

    private static void aimAndFireTimeGun(TimiteMacroFeature macro, BlockPos pos) {
        HitResult hit = MinecraftAccessor.getInstance().hitResult;
        if (hit instanceof BlockHitResult blockHit && Objects.equals(blockHit.getBlockPos(), pos)) {
            if (!TimiteMacroFeature.active) {
                if (ActionBarStatsParser.INSTANCE.getFallbackCount() < 2) {
                    InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
                    return;
                }
                TimiteMacroFeature.active = true;
            }
            InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyUse);
        } else {
            rotateTowardRecolorTarget(macro, pos);
        }
        if (TimiteMacroFeature.active && ++TimiteMacroFeature.activeCounter > RECOLOR_TIMEOUT_TICKS) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
            abortRecolorOnTarget(macro, pos);
        }
    }

    private static void rotateTowardRecolorTarget(TimiteMacroFeature macro, BlockPos pos) {
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
        if (RotationController.INSTANCE.isRunning()) {
            return;
        }
        Rotation preview = Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION,
            pos,
            4.5,
            null,
            false,
            false,
            false,
            false,
            false,
            false,
            false,
            null,
            2044,
            null
        );
        if (preview == null) {
            abortRecolorOnTarget(macro, pos);
            return;
        }
        AimSettings aimSettings = new AimSettings(
            macro.getRotationDurationMultiplierInternal(),
            () -> TimiteMacroFeature.handleBlockPos(pos)
        );
        TimiteMacroFeature.rotationHandle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new BlockAim(pos, true),
            aimSettings,
            false,
            4,
            null
        );
    }

    public static void tickMineTargetState(TimiteMacroFeature macro) {
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
        BlockPos pos = TimiteMacroFeature.activeTargetPos;
        if (pos == null) {
            advanceTarget(macro);
            return;
        }
        DyeColor paneColor = TimiteCraftingHelper.resolvePaneColor(WorldUtils.getBlockStateOrCached(pos).getBlock());
        if (paneColor != TimiteCraftingHelper.resolveTargetDyeColor(macro.getModeInternal())) {
            BlockMiningController.INSTANCE.updateState();
            BlockMiningController.INSTANCE.stopTask();
            TimiteMacroFeature.lookupCache.put(pos, Unit.INSTANCE);
            popLastChainBlockIfFullVein(macro, pos);
            TimiteMacroFeature.activeTargetPos = null;
            advanceTarget(macro);
            return;
        }
        if (isBlockedByAnotherPlayer(macro, pos) || !macro.equipToolSlotInternal(TimiteMacroFeature.selectedIndex)) {
            return;
        }
        BlockMiningController.MiningSettings settings = new BlockMiningController.MiningSettings(
            true,
            macro.getRotationDurationMultiplierInternal(),
            () -> TimiteMacroFeature.handleBlockPosNow(pos),
            () -> TimiteMacroFeature.recordBlockPos(pos)
        );
        BlockMiningController.INSTANCE.applyBlockPos(pos, settings);
    }

    public static void tickInventoryMaintenanceState(TimiteMacroFeature macro) {
        if (!TimiteMacroFeature.currentActive) {
            TimiteMacroFeature.currentActive = true;
            CraftingRecipe recipe = TimiteCraftingHelper.resolveCraftingRecipe(macro.getModeInternal());
            RiftStorageDepositTask.Target target = new RiftStorageDepositTask.Target(
                TimiteCraftingHelper.DEPOSIT_ITEM_NAMES,
                recipe != null ? recipe.getResultName() : null,
                recipe,
                0
            );
            RiftStorageDepositTask.Settings settings = new RiftStorageDepositTask.Settings(
                (Function0<Object>) TimiteMacroFeature::updateTimiteMacroCached,
                (Function1<Object, Object>) msg -> TimiteMacroFeature.handleText((String) msg),
                (Function0<Object>) TimiteMacroFeature::updateTimiteMacroActive
            );
            RiftStorageDepositTask.INSTANCE.handleTarget(target, settings);
            return;
        }
        if (!RiftStorageDepositTask.INSTANCE.isRunning()) {
            TimiteMacroFeature.currentActive = false;
            macro.transitionToStateInternal(MacroState.SelectVein);
        }
    }

    public static void onBlockChanged(TimiteMacroFeature macro, BlockUpdateEvent.Changed changed) {
        if (!Objects.equals(changed.getPos(), TimiteMacroFeature.activeTargetPos)
            || TimiteMacroFeature.macroState != MacroState.RecolorTarget) {
            return;
        }
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
        Block newBlock = changed.getNewState().getBlock();
        DyeColor newColor = TimiteCraftingHelper.resolvePaneColor(newBlock);
        if (newColor == null) {
            BlockMiningController.INSTANCE.updateState();
            abortRecolorOnTarget(macro, changed.getPos().immutable());
            return;
        }
        DyeColor targetColor = TimiteCraftingHelper.resolveTargetDyeColor(macro.getModeInternal());
        if (newColor == targetColor) {
            TimiteMacroFeature.activeCounter = 0;
            TimiteMacroFeature.active = false;
            if (macro.getAgingTypeInternal() == 1) {
                TimiteMacroFeature.counter++;
                TimiteMacroFeature.activeTargetPos = null;
                advanceTarget(macro);
            } else {
                macro.transitionToStateInternal(MacroState.MineTarget);
            }
            return;
        }
        if (!TimiteCraftingHelper.canAgeFromTo(newColor, targetColor)) {
            BlockMiningController.INSTANCE.updateState();
            abortRecolorOnTarget(macro, changed.getPos().immutable());
            return;
        }
        TimiteMacroFeature.activeCounter = 0;
        TimiteMacroFeature.active = false;
    }

    public static void onBlockMined(TimiteMacroFeature macro, BlockPos pos) {
        BlockMiningController.INSTANCE.updateState();
        popLastChainBlockIfFullVein(macro, pos);
        Integer attempts = TimiteMacroFeature.activeLookupCache.getIfPresent(pos);
        int nextAttempts = (attempts != null ? attempts : 0) + 1;
        if (nextAttempts < MAX_MINING_RETRIES) {
            TimiteMacroFeature.activeLookupCache.put(pos, nextAttempts);
        } else {
            TimiteMacroFeature.activeLookupCache.invalidate(pos);
            TimiteMacroFeature.lookupCache.put(pos, Unit.INSTANCE);
        }
        TimiteMacroFeature.activeTargetPos = null;
        advanceTarget(macro);
    }

    public static void onMiningFailed(TimiteMacroFeature macro, BlockPos pos) {
        BlockMiningController.INSTANCE.updateState();
        TimiteMacroFeature.lookupCache.put(pos, Unit.INSTANCE);
        popLastChainBlockIfFullVein(macro, pos);
        if (TimiteMacroFeature.targetPos != null) {
            TimiteMacroFeature.currentLookupCache.put(TimiteMacroFeature.targetPos, Unit.INSTANCE);
        }
        TimiteMacroFeature.targetPos = null;
        TimiteMacroFeature.activeTargetPos = null;
        selectStandSpotForCurrentVein(macro);
    }

    public static void popLastChainBlockIfFullVein(TimiteMacroFeature macro, BlockPos pos) {
        if (macro.getAgingTypeInternal() == 1 && Objects.equals(CollectionsKt.lastOrNull(TimiteMacroFeature.ACTIVE_ITEMS), pos)) {
            TimiteMacroFeature.ACTIVE_ITEMS.removeLast();
            TimiteMacroFeature.counter = RangesKt.coerceAtLeast(TimiteMacroFeature.counter - 1, 0);
        }
    }

    public static void abortRecolorOnTarget(TimiteMacroFeature macro, BlockPos pos) {
        macro.finishActiveRotationInternal();
        TimiteMacroFeature.lookupCache.put(pos, Unit.INSTANCE);
        TimiteMacroFeature.activeTargetPos = null;
        TimiteMacroFeature.activeCounter = 0;
        TimiteMacroFeature.active = false;
        if (macro.getAgingTypeInternal() == 1 && TimiteMacroFeature.counter > 0) {
            TimiteMacroFeature.ACTIVE_ITEMS.subList(TimiteMacroFeature.counter, TimiteMacroFeature.ACTIVE_ITEMS.size()).clear();
            TimiteMacroFeature.activeTargetPos = CollectionsKt.last(TimiteMacroFeature.ACTIVE_ITEMS);
            macro.transitionToStateInternal(MacroState.MineTarget);
        } else {
            TimiteMacroFeature.ACTIVE_ITEMS.clear();
            TimiteMacroFeature.counter = 0;
            advanceTarget(macro);
        }
    }

    private static boolean checkAndEnterInventoryMaintenance(TimiteMacroFeature macro) {
        if (!TimiteCraftingHelper.needsInventoryMaintenance(macro.getModeInternal())) {
            return false;
        }
        macro.clearRuntimeState();
        TimiteMacroFeature.currentActive = false;
        macro.transitionToStateInternal(MacroState.InventoryMaintenance);
        return true;
    }

    private static boolean handleVeinContest(TimiteMacroFeature macro, Vein currentVein) {
        VeinContestTracker.VeinClaim claim = VeinContestTracker.findEarliestClaimOnBlocksDefault(
            VeinContestTracker.INSTANCE,
            currentVein.getBlocks(),
            null,
            2,
            null
        );
        if (claim == null || !claim.isConfirmed()) {
            return false;
        }
        if (TimiteMacroFeature.counter > 0) {
            TimiteMacroFeature.ACTIVE_ITEMS.subList(TimiteMacroFeature.counter, TimiteMacroFeature.ACTIVE_ITEMS.size()).clear();
            return false;
        }
        NebulaChatLogger.processTextPrimary(macro.getMacroName(), claim.getPlayerName() + " is mining this vein, finding a new one");
        TimiteMacroFeature.primaryLookupCache.put(currentVein.getSeed(), Unit.INSTANCE);
        macro.clearRuntimeState();
        TimiteMacroFeature.vein = null;
        macro.transitionToStateInternal(MacroState.SelectVein);
        return true;
    }

    private static boolean isBlockedByAnotherPlayer(TimiteMacroFeature macro, BlockPos pos) {
        RemotePlayer blocker = TimiteVeinScanner.findBlockingRemotePlayer();
        if (blocker == null) {
            return false;
        }
        Rotation clearLine = Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION,
            pos,
            4.5,
            null,
            true,
            false,
            false,
            false,
            false,
            false,
            false,
            null,
            1972,
            null
        );
        if (clearLine != null) {
            return false;
        }
        NebulaChatLogger.processTextPrimary(
            macro.getMacroName(),
            "Player \"" + blocker.getPlainTextName() + "\" is blocking the view. Changing vein..."
        );
        TimiteMacroFeature.lookupCache.put(pos, Unit.INSTANCE);
        TimiteMacroFeature.primaryLookupCache.put(TimiteMacroFeature.vein.getSeed(), Unit.INSTANCE);
        macro.clearRuntimeState();
        TimiteMacroFeature.vein = null;
        macro.transitionToStateInternal(MacroState.SelectVein);
        return true;
    }

    public static void failMacroWithMessage(TimiteMacroFeature macro, String message) {
        NebulaChatLogger.processTextSecondary(macro.getMacroName(), message);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macro, MacroLifecycleManager.Mode.ERROR);
    }
}
