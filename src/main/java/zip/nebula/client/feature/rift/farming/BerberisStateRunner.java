package zip.nebula.client.feature.rift.farming;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.feature.rift.WiltedBerberisMacroFeature.BerberisField;
import zip.nebula.client.feature.rift.WiltedBerberisMacroFeature.MacroState;
import zip.nebula.client.feature.rift.WiltedBerberisMacroFeature;
import zip.nebula.client.feature.rift.navigation.RiftStorageDepositTask;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.inventory.DropsPickerTask;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class BerberisStateRunner {
    private BerberisStateRunner() {
    }

    public static void updateTurboEligibility(WiltedBerberisMacroFeature macro) {
        if (!macro.getTurboModeSettingInternal()) {
            WiltedBerberisMacroFeature.primaryActive = false;
            return;
        }
        double playerRange = macro.getDisableTurboPlayerRangeInternal();
        if (playerRange <= 0.0) {
            WiltedBerberisMacroFeature.primaryActive = true;
            return;
        }
        if (BerberisFieldScanner.isOtherPlayerWithinRange(playerRange)) {
            if (WiltedBerberisMacroFeature.primaryActive) {
                NebulaChatLogger.processTextPrimary(
                    macro.getMacroName(),
                    "Disabling turbo mode while another player is nearby."
                );
            }
            WiltedBerberisMacroFeature.primaryActive = false;
            WiltedBerberisMacroFeature.currentTimeoutTimer.reset();
            return;
        }
        if (!WiltedBerberisMacroFeature.primaryActive
            && CooldownTimer.hasElapsedWithDefaults(WiltedBerberisMacroFeature.currentTimeoutTimer, false, 1, null)) {
            NebulaChatLogger.processText(macro.getMacroName(), "Restoring turbo mode.");
            WiltedBerberisMacroFeature.primaryActive = true;
        }
    }

    public static void reconcileReplacedTarget(WiltedBerberisMacroFeature macro) {
        if (WiltedBerberisMacroFeature.macroState != MacroState.GoToTarget
            && WiltedBerberisMacroFeature.macroState != MacroState.BreakTarget) {
            return;
        }
        BlockPos replaced = WiltedBerberisMacroFeature.primaryTargetPos;
        if (replaced == null) {
            return;
        }
        if (!Objects.equals(WiltedBerberisMacroFeature.activeTargetPos, replaced)) {
            WiltedBerberisMacroFeature.primaryTargetPos = null;
        } else {
            onTargetBushBrokenOrGone(macro, replaced);
        }
    }

    @SuppressWarnings("unchecked")
    public static void tickSelectField(WiltedBerberisMacroFeature macro) {
        List<BerberisField> allFields = BerberisFieldScanner.discoverFields();
        if (allFields.isEmpty()) {
            return;
        }
        List<BerberisField> unoccupied = new ArrayList<>();
        for (BerberisField field : allFields) {
            if (!BerberisFieldScanner.isFieldOccupiedByOtherPlayer((Set<BlockPos>) field.getBlocks())) {
                unoccupied.add(field);
            }
        }
        BerberisField chosen = BerberisFieldScanner.selectFieldByPriority(
            unoccupied,
            macro.getFieldSelectionInternal(),
            WiltedBerberisMacroFeature.targetPos
        );
        if (chosen != null) {
            activateSelectedField(macro, chosen);
        } else {
            NebulaChatLogger.processTextPrimary(macro.getMacroName(), "All known Berberis fields are occupied.");
            BerberisEventHandlers.enterSwapLobbyState(macro);
        }
    }

    public static void activateSelectedField(WiltedBerberisMacroFeature macro, BerberisField field) {
        macro.clearRuntimeState();
        WiltedBerberisMacroFeature.ACTIVE_ITEMS.clear();
        WiltedBerberisMacroFeature.counter = 0;
        WiltedBerberisMacroFeature.active = false;
        WiltedBerberisMacroFeature.currentActive = false;
        BerberisEventHandlers.resetOccupiedFieldTimer();
        WiltedBerberisMacroFeature.targetPos = field.getSeed();
        WiltedBerberisMacroFeature.berberisField = field;
        macro.transitionToStateInternal(MacroState.FindTarget);
    }

    @SuppressWarnings("unchecked")
    public static void tickFindTarget(WiltedBerberisMacroFeature macro) {
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        if (!CooldownTimer.hasElapsedWithDefaults(WiltedBerberisMacroFeature.timeoutTimer, false, 1, null)) {
            return;
        }
        if (checkAndEnterInventoryMaintenance(macro)) {
            return;
        }
        BerberisField field = WiltedBerberisMacroFeature.berberisField;
        if (field == null) {
            macro.transitionToStateInternal(MacroState.SelectField);
            return;
        }
        if (BerberisEventHandlers.handleOccupiedFieldPolicy(macro, field)) {
            return;
        }
        List<BlockPos> activeBushes = BerberisFieldScanner.collectActiveBushPositions(
            (Set<BlockPos>) field.getBlocks(),
            WiltedBerberisMacroFeature.activeLookupCache
        );
        if (activeBushes.isEmpty()) {
            tickFindTargetWhenFieldEmpty(macro, field);
        } else {
            tickFindTargetWithActiveBushes(macro);
        }
    }

    private static void tickFindTargetWhenFieldEmpty(WiltedBerberisMacroFeature macro, BerberisField field) {
        WiltedBerberisMacroFeature.activeTargetPos = null;
        if (!WiltedBerberisMacroFeature.active) {
            WiltedBerberisMacroFeature.ACTIVE_ITEMS.clear();
            WiltedBerberisMacroFeature.counter = 0;
            WiltedBerberisMacroFeature.currentActive = false;
            WiltedBerberisMacroFeature.active = true;
        }
        if (hasUnexpiredParticleHint()) {
            macro.stopIdleFieldHoldInternal();
            macro.transitionToStateInternal(MacroState.MoveToParticle);
        } else if (!WiltedBerberisMacroFeature.ACTIVE_ITEMS.isEmpty()) {
            macro.stopIdleFieldHoldInternal();
            prePositionOnRecordedChainHead(macro);
        } else if (!WiltedBerberisMacroFeature.CURRENT_ITEMS.isEmpty()) {
            macro.stopIdleFieldHoldInternal();
            armTurboRecordingIfNeeded();
            macro.transitionToStateInternal(MacroState.CollectDrops);
        } else {
            holdIdleCenterOfField(macro, field);
        }
    }

    private static void tickFindTargetWithActiveBushes(WiltedBerberisMacroFeature macro) {
        macro.stopIdleFieldHoldInternal();
        boolean useDirectOrHint = !WiltedBerberisMacroFeature.active
            || WiltedBerberisMacroFeature.ACTIVE_ITEMS.isEmpty()
            || WiltedBerberisMacroFeature.activeTargetPos != null
            || hasUnexpiredParticleHint();
        if (!useDirectOrHint) {
            prePositionOnRecordedChainHead(macro);
            return;
        }
        if (isDeadBushAt(WiltedBerberisMacroFeature.activeTargetPos)) {
            macro.transitionToStateInternal(MacroState.GoToTarget);
            return;
        }
        BlockPos nextChainBush = pollNextTurboChainBush();
        if (nextChainBush != null) {
            WiltedBerberisMacroFeature.activeTargetPos = nextChainBush;
            macro.transitionToStateInternal(MacroState.GoToTarget);
        } else if (!WiltedBerberisMacroFeature.CURRENT_ITEMS.isEmpty()) {
            armTurboRecordingIfNeeded();
            macro.transitionToStateInternal(MacroState.CollectDrops);
        } else if (hasUnexpiredParticleHint()) {
            macro.transitionToStateInternal(MacroState.MoveToParticle);
        }
    }

    private static void holdIdleCenterOfField(WiltedBerberisMacroFeature macro, BerberisField field) {
        Vec3 lookCenter = WorldUtils.topCenterOf(field.getSeed()).add(0.0, 1.0, 0.0);
        if (BerberisFieldScanner.isPositionInsideField(field, MinecraftAccessor.getPlayer().blockPosition())) {
            macro.stopIdleFieldWalkInternal();
            WiltedBerberisMacroFeature.activeRotationHandle = RotationController.invokeWithDefaults(
                RotationController.INSTANCE,
                new PositionAim(lookCenter),
                null,
                false,
                6,
                null
            );
            return;
        }
        macro.finishIdleRotationInternal();
        WiltedBerberisMacroFeature.nextActive = true;
        PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromBlockPos(field.getSeed()),
            null,
            new PathfindingEngine.Settings(1.0, lookCenter, false),
            null,
            10,
            null
        );
    }

    private static void prePositionOnRecordedChainHead(WiltedBerberisMacroFeature macro) {
        WiltedBerberisMacroFeature.ACTIVE_ITEMS.removeIf(WiltedBerberisMacroFeature::canBlockPos);
        BlockPos head = CollectionsKt.firstOrNull(WiltedBerberisMacroFeature.ACTIVE_ITEMS);
        if (head == null) {
            return;
        }
        Vec3 aimPoint = WorldUtils.topCenterOf(head).add(0.0, -0.8, 0.0);
        boolean inHitRange = BerberisFieldScanner.canHitBushFromFeet(MinecraftAccessor.getPlayer().blockPosition(), head);
        if (!BerberisFieldScanner.isCrosshairOnBlock(head)) {
            RotationTarget aimTarget = inHitRange ? new BlockAim(head) : new PositionAim(aimPoint);
            RotationController.INSTANCE.computeRotationHandle(
                aimTarget,
                new AimSettings(macro.getRotationDurationMultiplierInternal()),
                !Objects.equals(head, WiltedBerberisMacroFeature.secondaryTargetPos)
            );
            WiltedBerberisMacroFeature.secondaryTargetPos = head;
        }
        if (inHitRange) {
            return;
        }
        BlockPos stand = WiltedBerberisMacroFeature.currentTargetPos;
        if (stand == null) {
            stand = BerberisFieldScanner.findFieldStandSpotForBush(WiltedBerberisMacroFeature.berberisField, head, false);
            if (stand == null) {
                return;
            }
            WiltedBerberisMacroFeature.currentTargetPos = stand;
        }
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
            WiltedBerberisMacroFeature::updateBerberisMacroFast,
            (Function1<Object, Object>) reason -> WiltedBerberisMacroFeature.handleTextNow((String) reason),
            aimPoint,
            false
        );
        PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromBlockPos(stand),
            null,
            settings,
            null,
            10,
            null
        );
    }

    public static void tickMoveToParticle(WiltedBerberisMacroFeature macro) {
        if (isDeadBushAt(WiltedBerberisMacroFeature.activeTargetPos)) {
            WiltedBerberisMacroFeature.targetPosition = null;
            WiltedBerberisMacroFeature.currentTargetPos = null;
            macro.transitionToStateInternal(MacroState.GoToTarget);
            return;
        }
        if (WiltedBerberisMacroFeature.targetPosition == null) {
            macro.transitionToStateInternal(MacroState.FindTarget);
            return;
        }
        Vec3 destination = WiltedBerberisMacroFeature.activeTargetPosition != null
            ? WiltedBerberisMacroFeature.activeTargetPosition
            : WiltedBerberisMacroFeature.targetPosition;
        boolean reachedOrExpired = MinecraftAccessor.getPlayer().position().distanceTo(destination) < 2.0
            || CooldownTimer.hasElapsedWithDefaults(WiltedBerberisMacroFeature.activeTimeoutTimer, false, 1, null);
        if (reachedOrExpired) {
            WiltedBerberisMacroFeature.targetPosition = null;
            WiltedBerberisMacroFeature.activeTargetPosition = null;
            macro.transitionToStateInternal(MacroState.FindTarget);
            return;
        }
        BlockPos standPos = resolveCachedHintStandPos(destination);
        if (standPos == null) {
            WiltedBerberisMacroFeature.targetPosition = null;
            WiltedBerberisMacroFeature.activeTargetPosition = null;
            macro.transitionToStateInternal(MacroState.FindTarget);
            return;
        }
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
            WiltedBerberisMacroFeature::updateBerberisMacroDirect,
            (Function1<Object, Object>) reason -> WiltedBerberisMacroFeature.handleTextDirect((String) reason),
            0.8,
            destination
        );
        PathfindingEngine.handlePathfindingEngine(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromVec3(WorldUtils.topCenterOf(standPos)),
            null,
            settings,
            2,
            null
        );
    }

    @SuppressWarnings("unchecked")
    private static BlockPos resolveCachedHintStandPos(Vec3 hintVec) {
        Pair<Vec3, BlockPos> cached = (Pair<Vec3, BlockPos>) WiltedBerberisMacroFeature.pairValue;
        if (cached != null && cached.getFirst().distanceTo(hintVec) <= 0.75 && cached.getSecond() != null) {
            return cached.getSecond();
        }
        BlockPos resolved = BerberisFieldScanner.findNearestStandableAroundHint(BlockPos.containing(hintVec));
        if (resolved != null) {
            WiltedBerberisMacroFeature.pairValue = TuplesKt.to(hintVec, resolved);
        }
        return resolved;
    }

    public static void tickGoToTarget(WiltedBerberisMacroFeature macro) {
        BlockPos bushPos = WiltedBerberisMacroFeature.activeTargetPos;
        if (bushPos == null) {
            macro.transitionToStateInternal(MacroState.FindTarget);
            return;
        }
        if (!Objects.equals(WorldUtils.getBlockStateOrCached(bushPos).getBlock(), Blocks.DEAD_BUSH)) {
            onTargetBushBrokenOrGone(macro, bushPos);
            return;
        }
        BlockPos standPos = WiltedBerberisMacroFeature.currentTargetPos;
        if (standPos == null) {
            standPos = BerberisFieldScanner.findFieldStandSpotForBush(WiltedBerberisMacroFeature.berberisField, bushPos, false);
        }
        if (standPos == null) {
            WiltedBerberisMacroFeature.activeLookupCache.put(bushPos, Unit.INSTANCE);
            WiltedBerberisMacroFeature.activeTargetPos = null;
            macro.transitionToStateInternal(MacroState.FindTarget);
            return;
        }
        WiltedBerberisMacroFeature.currentTargetPos = standPos;
        if (BerberisFieldScanner.canHitBushFromFeet(MinecraftAccessor.getPlayer().blockPosition(), bushPos)) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            WiltedBerberisMacroFeature.currentTargetPos = null;
            if (!isTurboReplayActive()) {
                stepCloserWhileBreaking(bushPos);
            }
            macro.transitionToStateInternal(MacroState.BreakTarget);
            return;
        }
        Vec3 lookVec = WorldUtils.topCenterOf(bushPos).add(0.0, -0.8, 0.0);
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
            WiltedBerberisMacroFeature::updateBerberisMacroActive,
            (Function1<Object, Object>) reason -> WiltedBerberisMacroFeature.collectBlockPosAlt(bushPos, (String) reason),
            lookVec
        );
        PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromBlockPos(standPos),
            null,
            settings,
            null,
            10,
            null
        );
    }

    public static void tickBreakTarget(WiltedBerberisMacroFeature macro) {
        BlockPos bushPos = WiltedBerberisMacroFeature.activeTargetPos;
        if (bushPos == null) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            macro.finishBreakRotationInternal();
            macro.transitionToStateInternal(MacroState.FindTarget);
            return;
        }
        if (!Objects.equals(WorldUtils.getBlockStateOrCached(bushPos).getBlock(), Blocks.DEAD_BUSH)) {
            onTargetBushBrokenOrGone(macro, bushPos);
            return;
        }
        if (checkAndEnterInventoryMaintenance(macro)) {
            return;
        }
        stepCloserWhileBreaking(bushPos);
        ((zip.nebula.client.mixins.accessor.MinecraftAccessor) MinecraftAccessor.getInstance()).invokePick(1.0F);
        if (BerberisFieldScanner.isCrosshairOnArmorStand()) {
            WiltedBerberisMacroFeature.isInFarmAreaRef.tickLeftClick();
            return;
        }
        if (BerberisFieldScanner.isCrosshairOnBlock(bushPos)) {
            WiltedBerberisMacroFeature.lookupCache.put(bushPos, Unit.INSTANCE);
            InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyAttack);
            return;
        }
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        AimSettings aimSettings = new AimSettings(
            macro.getRotationDurationMultiplierInternal(),
            () -> WiltedBerberisMacroFeature.handleBlockPos(bushPos)
        );
        WiltedBerberisMacroFeature.rotationHandle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new BlockAim(bushPos),
            aimSettings,
            false,
            4,
            null
        );
    }

    private static void stepCloserWhileBreaking(BlockPos bushPos) {
        Vec3 aimPoint = WorldUtils.topCenterOf(bushPos).add(0.0, -0.8, 0.0);
        if (MinecraftAccessor.getPlayer().position().distanceTo(aimPoint) <= 2.0) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            WiltedBerberisMacroFeature.currentTargetPos = null;
            return;
        }
        BlockPos closeStand = WiltedBerberisMacroFeature.currentTargetPos;
        if (closeStand == null) {
            closeStand = BerberisFieldScanner.findFieldStandSpotForBush(WiltedBerberisMacroFeature.berberisField, bushPos, true);
            if (closeStand == null) {
                return;
            }
            WiltedBerberisMacroFeature.currentTargetPos = closeStand;
        }
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
            WiltedBerberisMacroFeature::updateBerberisMacroCustom,
            (Function1<Object, Object>) reason -> WiltedBerberisMacroFeature.handleTextSafe((String) reason),
            1.5,
            aimPoint,
            false
        );
        PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromBlockPos(closeStand),
            null,
            settings,
            null,
            10,
            null
        );
    }

    public static void tickCollectDrops(WiltedBerberisMacroFeature macro) {
        armTurboRecordingIfNeeded();
        WiltedBerberisMacroFeature.CURRENT_ITEMS.removeIf(item -> !item.isAlive());
        List<ItemEntity> snapshot = new ArrayList<>(WiltedBerberisMacroFeature.CURRENT_ITEMS);
        if (snapshot.isEmpty()) {
            WiltedBerberisMacroFeature.CURRENT_ITEMS.clear();
            DropsPickerTask.INSTANCE.stopTask();
            macro.transitionToStateInternal(MacroState.FindTarget);
            return;
        }
        if (!DropsPickerTask.INSTANCE.isRunning()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            DropsPickerTask.INSTANCE.processTarget(
                new DropsPickerTask.DropsPickerTarget(snapshot),
                new DropsPickerTask.DropsPickerSettings(false, () -> WiltedBerberisMacroFeature.handleItems(snapshot))
            );
        }
    }

    public static void tickInventoryMaintenance(WiltedBerberisMacroFeature macro) {
        if (!WiltedBerberisMacroFeature.secondaryActive) {
            WiltedBerberisMacroFeature.secondaryActive = true;
            RiftStorageDepositTask.Target target = new RiftStorageDepositTask.Target(
                CollectionsKt.listOf("Berberis Fuel Injector"),
                "Berberis Fuel Injector",
                BerberisFieldScanner.FUEL_INJECTOR_RECIPE
            );
            RiftStorageDepositTask.Settings settings = new RiftStorageDepositTask.Settings(
                (Function0<Object>) WiltedBerberisMacroFeature::updateBerberisMacroCached,
                (Function1<Object, Object>) err -> WiltedBerberisMacroFeature.handleText((String) err),
                (Function0<Object>) WiltedBerberisMacroFeature::updateBerberisMacroStrict
            );
            RiftStorageDepositTask.INSTANCE.handleTarget(target, settings);
            return;
        }
        if (!RiftStorageDepositTask.INSTANCE.isRunning()) {
            WiltedBerberisMacroFeature.secondaryActive = false;
            macro.transitionToStateInternal(MacroState.FindTarget);
        }
    }

    public static void tickSwapLobby(WiltedBerberisMacroFeature macro) {
        InputController.INSTANCE.releaseAllInputs();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopIfRunning();
        if (!CooldownTimer.hasElapsedWithDefaults(WiltedBerberisMacroFeature.secondaryTimeoutTimer, false, 1, null)) {
            return;
        }
        String noReturnReason = macro.getNoReturnReasonInternal();
        if (noReturnReason != null) {
            NebulaChatLogger.processTextSecondary(macro.getMacroName(), "Can't swap lobby. " + noReturnReason);
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macro, MacroLifecycleManager.Mode.AUTOMATION);
            return;
        }
        macro.transitionToStateInternal(MacroState.Idle);
        SkyblockMacroBase.swapLobbyWithDefaults(macro, null, null, null, 7, null);
    }

    public static void onTargetBushBrokenOrGone(WiltedBerberisMacroFeature macro, BlockPos pos) {
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
        WiltedBerberisMacroFeature.lookupCache.put(pos, Unit.INSTANCE);
        WiltedBerberisMacroFeature.primaryTargetPos = null;
        macro.finishBreakRotationInternal();
        int chainIdx = WiltedBerberisMacroFeature.ACTIVE_ITEMS.indexOf(pos);
        if (chainIdx != -1 && !WiltedBerberisMacroFeature.ACTIVE_ITEMS.isEmpty()) {
            WiltedBerberisMacroFeature.counter = (chainIdx + 1) % WiltedBerberisMacroFeature.ACTIVE_ITEMS.size();
            if (WiltedBerberisMacroFeature.primaryActive) {
                WiltedBerberisMacroFeature.currentActive = true;
                WiltedBerberisMacroFeature.active = false;
            }
        }
        BlockPos nextBush = pollNextTurboChainBush();
        WiltedBerberisMacroFeature.currentTargetPos = null;
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        if (nextBush != null) {
            WiltedBerberisMacroFeature.activeTargetPos = nextBush;
            macro.transitionToStateInternal(MacroState.GoToTarget);
            return;
        }
        WiltedBerberisMacroFeature.activeTargetPos = null;
        if (!WiltedBerberisMacroFeature.CURRENT_ITEMS.isEmpty()) {
            armTurboRecordingIfNeeded();
            macro.transitionToStateInternal(MacroState.CollectDrops);
            return;
        }
        WiltedBerberisMacroFeature.timeoutTimer.setBaseDuration(
            DurationKt.toDuration(macro.getDelayAfterBreakMsInternal(), DurationUnit.MILLISECONDS)
        );
        WiltedBerberisMacroFeature.timeoutTimer.reset();
        macro.transitionToStateInternal(MacroState.FindTarget);
    }

    private static boolean checkAndEnterInventoryMaintenance(WiltedBerberisMacroFeature macro) {
        if (SkyBlockMenuHelper.INSTANCE.getCountSecondary() > 2) {
            return false;
        }
        macro.clearRuntimeState();
        WiltedBerberisMacroFeature.secondaryActive = false;
        macro.transitionToStateInternal(MacroState.InventoryMaintenance);
        return true;
    }

    private static BlockPos pollNextTurboChainBush() {
        if (!isTurboReplayActive() || WiltedBerberisMacroFeature.ACTIVE_ITEMS.isEmpty()) {
            return null;
        }
        int total = WiltedBerberisMacroFeature.ACTIVE_ITEMS.size();
        for (int i = 0; i < total; i++) {
            BlockPos candidate = WiltedBerberisMacroFeature.ACTIVE_ITEMS.get(WiltedBerberisMacroFeature.counter % total);
            WiltedBerberisMacroFeature.counter = (WiltedBerberisMacroFeature.counter + 1) % total;
            if (Objects.equals(WorldUtils.getBlockStateOrCached(candidate).getBlock(), Blocks.DEAD_BUSH)
                && WiltedBerberisMacroFeature.activeLookupCache.getIfPresent(candidate) == null) {
                return candidate;
            }
        }
        return null;
    }

    public static void armTurboRecordingIfNeeded() {
        if (WiltedBerberisMacroFeature.primaryActive && !WiltedBerberisMacroFeature.active) {
            WiltedBerberisMacroFeature.ACTIVE_ITEMS.clear();
            WiltedBerberisMacroFeature.counter = 0;
            WiltedBerberisMacroFeature.currentActive = false;
            WiltedBerberisMacroFeature.active = true;
        }
    }

    public static boolean isTurboReplayActive() {
        return WiltedBerberisMacroFeature.primaryActive && WiltedBerberisMacroFeature.currentActive;
    }

    private static boolean hasUnexpiredParticleHint() {
        return WiltedBerberisMacroFeature.targetPosition != null
            && !CooldownTimer.hasElapsedWithDefaults(WiltedBerberisMacroFeature.activeTimeoutTimer, false, 1, null);
    }

    private static boolean isDeadBushAt(BlockPos pos) {
        if (pos == null) {
            return false;
        }
        BlockState state = WorldUtils.getBlockStateOrCached(pos);
        return state != null && Objects.equals(state.getBlock(), Blocks.DEAD_BUSH);
    }
}
