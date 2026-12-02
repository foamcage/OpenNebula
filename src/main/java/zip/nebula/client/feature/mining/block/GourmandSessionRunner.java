package zip.nebula.client.feature.mining.block;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.economy.bazaar.BazaarInstantSellSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarInstantSeller;
import zip.nebula.client.feature.mining.AutoDrillRefuelTask;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.MithrilGourmandHandler;
import zip.nebula.client.feature.mining.VeinTargetSelector;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.mining.core.MiningTargetController;
import zip.nebula.client.feature.mining.core.MiningTargetProfiles;
import zip.nebula.client.feature.mining.core.PickaxeAbilityManager;
import zip.nebula.client.feature.mining.vein.solver.VeinBlockCandidateStrategy;
import zip.nebula.client.feature.mining.vein.solver.VeinClaimCache;
import zip.nebula.client.feature.mining.vein.solver.VeinContestTracker;
import zip.nebula.client.feature.misc.general.AutoSellSource;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockTargetFilter;

public final class GourmandSessionRunner {

    private GourmandSessionRunner() {
    }

    public static boolean canStartGourmand(
        MithrilGourmandHandler owner,
        MithrilGourmandHandler.MithrilGourmandEntry entry
    ) {
        if (owner.isRunning() || !isInDwarvenMinesNonGlacite() || !MinecraftAccessor.getPlayer().onGround()) {
            return false;
        }
        if (MithrilGourmandHandler.VEC != null || MithrilGourmandHandler.itemStack != null) {
            return true;
        }
        if (!entry.isReady() || MithrilGourmandHandler.label == null) {
            return false;
        }
        long minRemaining = KotlinStdlib.durationPlus(entry.getTimestamp(), MithrilGourmandHandler.TIMESTAMP_PRIMARY);
        if (KotlinStdlib.durationCompare(MithrilGourmandHandler.context.getRemainingDuration(), minRemaining) > 0) {
            return true;
        }
        return isWithinTurnInWindow(entry) && countTastyMithrilInInventory() > 0;
    }

    public static boolean isInDwarvenMinesNonGlacite() {
        return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.DWARVEN_MINES
            && !MithrilGourmandHandler.itemSet.contains(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT());
    }

    public static boolean isWithinTurnInWindow(MithrilGourmandHandler.MithrilGourmandEntry entry) {
        return MithrilGourmandHandler.label != null
            && KotlinStdlib.durationCompare(MithrilGourmandHandler.context.getRemainingDuration(), entry.getTimestamp()) <= 0;
    }

    public static int countTastyMithrilInInventory() {
        return SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "MITHRIL_GOURMAND", false, 2, null);
    }

    public static void startSession(MithrilGourmandHandler owner, MithrilGourmandHandler.Settings newSettings) {
        owner.stopIfRunning();
        MithrilGourmandHandler.settings = newSettings;
        owner.setRunningPublic(true);
        if (newSettings.isReturnBack()) {
            if (MithrilGourmandHandler.VEC == null && MinecraftAccessor.getPlayer() != null) {
                MithrilGourmandHandler.VEC = MinecraftAccessor.getPlayer().position();
            }
        } else {
            MithrilGourmandHandler.VEC = null;
        }
        VeinTargetSelector veinSelector = new VeinTargetSelector(
            () -> true,
            MiningStatsFetcher.INSTANCE::getCountSecondary
        );
        BlockTargetFilter selector = MiningTargetProfiles.createMithrilFastestProfileDefault(
            MiningTargetProfiles.INSTANCE,
            newSettings.getMining().getReach(),
            null,
            (pos, blockState) -> isBlockValidForGourmand((BlockPos) pos),
            false,
            new VeinBlockCandidateStrategy(veinSelector),
            null,
            40,
            null
        );
        MithrilGourmandHandler.contextPrimary = new MiningTargetController(selector, veinSelector);
        if (MithrilGourmandHandler.label != null) {
            NebulaChatLogger.processText("Auto Gourmand", "Mithril Gourmand active in " + MithrilGourmandHandler.label);
        }
        advancePhase(owner);
    }

    public static boolean isBlockValidForGourmand(BlockPos pos) {
        if (MithrilGourmandHandler.cache.getIfPresent(pos) != null) {
            return false;
        }
        double verticalDelta = (double) pos.getY() - MinecraftAccessor.getPlayer().getEyeY();
        if (verticalDelta < -4.0 || verticalDelta > 3.0) {
            return false;
        }
        BlockMiningController.MiningSettings mining = MithrilGourmandHandler.settings.getMining();
        if (Rotation.Companion.applyWithDefaults(
                Rotation.COMPANION, pos, mining.getReach(), null,
                false, false, false, false, false, false, false, null, 2044, null) == null) {
            return false;
        }
        return !mining.isMovement()
            || MiningBlockScorer.isBlockReachableCached(pos, mining.getReach(), MithrilGourmandHandler.cachePrimary);
    }

    public static void advancePhase(MithrilGourmandHandler owner) {
        boolean shouldTurnIn = isWithinTurnInWindow(MithrilGourmandHandler.settings.getConfig());
        if (shouldTurnIn && countTastyMithrilInInventory() == 0) {
            GourmandEventParser.markEventEnded();
        }
        MithrilGourmandHandler.TravelOption next = resolveNextPhase(shouldTurnIn);
        NebulaChatLogger.logText("Auto Gourmand", MithrilGourmandHandler.travelOption + " -> " + next);
        MithrilGourmandHandler.travelOption = next;
        if (next == null) {
            owner.stopTask();
            return;
        }
        switch (next) {
            case Travel -> startTravelToSpot(owner);
            case Sell -> startSellInventory(owner);
            case Mine -> HotbarSlotStack.invokeWithDefaults(
                HotbarSlotStack.INSTANCE, MithrilGourmandHandler.settings.getPickaxeSlot(), "autogourmand", null, 4, null
            );
            case TurnIn -> MithrilGourmandHandler.enabledSecondary = false;
            case Restore -> startRestoreTool(owner);
            case Return -> startReturnBack(owner);
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    private static MithrilGourmandHandler.TravelOption resolveNextPhase(boolean shouldTurnIn) {
        if (MithrilGourmandHandler.label != null && shouldTurnIn) {
            return MithrilGourmandHandler.TravelOption.TurnIn;
        }
        if (MithrilGourmandHandler.itemStack != null) {
            return MithrilGourmandHandler.TravelOption.Restore;
        }
        if (MithrilGourmandHandler.label != null && !MithrilGourmandHandler.ENABLED) {
            return MithrilGourmandHandler.TravelOption.Travel;
        }
        if (MithrilGourmandHandler.label != null
                && MithrilGourmandHandler.settings.getConfig().getSellInventory()
                && !MithrilGourmandHandler.ENABLED_PRIMARY) {
            return MithrilGourmandHandler.TravelOption.Sell;
        }
        if (MithrilGourmandHandler.label != null) {
            return MithrilGourmandHandler.TravelOption.Mine;
        }
        if (MithrilGourmandHandler.VEC != null) {
            return MithrilGourmandHandler.TravelOption.Return;
        }
        return null;
    }

    public static void stopMovementAndMining() {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        resetMiningController();
        if (MithrilGourmandHandler.contextFallback != null) {
            MithrilGourmandHandler.contextFallback.processTarget();
        }
        MithrilGourmandHandler.contextFallback = null;
        HotbarSlotStack.INSTANCE.applyText("autogourmand");
    }

    public static void resetMiningController() {
        BlockMiningController.INSTANCE.updateState();
        BlockMiningController.processBlockMiningController(BlockMiningController.INSTANCE, false, 1, null);
        BlockMiningController.INSTANCE.stopTask();
    }

    public static void finishCurrentEventAndAdvance(MithrilGourmandHandler owner) {
        GourmandEventParser.markEventEnded();
        stopMovementAndMining();
        advancePhase(owner);
    }

    public static void onClientTick(MithrilGourmandHandler owner) {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.DWARVEN_MINES) {
            GourmandEventParser.pollEventStatus();
        }
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro != null && activeMacro.isPaused()) {
            return;
        }
        switch (MithrilGourmandHandler.travelOption) {
            case Travel -> {
                if (shouldInterruptActivePhase()) {
                    stopMovementAndMining();
                    advancePhase(owner);
                }
            }
            case Mine -> tickMiningPhase(owner);
            case TurnIn -> tickTurnInPhase(owner);
            case Sell, Restore, Return -> {
            }
            case null -> {
            }
        }
    }

    private static boolean shouldInterruptActivePhase() {
        return MithrilGourmandHandler.label == null || isWithinTurnInWindow(MithrilGourmandHandler.settings.getConfig());
    }

    public static void startTravelToSpot(MithrilGourmandHandler owner) {
        String zone = MithrilGourmandHandler.label;
        if (zone == null) {
            advancePhase(owner);
            return;
        }
        List<?> rawSpots = (List<?>) MithrilGourmandHandler.settings.getSpots().invoke(zone);
        List<?> spots = rawSpots != null ? rawSpots : CollectionsKt.emptyList();
        BlockPos spot = (BlockPos) CollectionsKt.getOrNull(spots, MithrilGourmandHandler.tickCounter);
        if (spot == null) {
            skipEventWithReason(owner, "No spot to mine " + zone + " from");
            return;
        }
        PathfindingEngine.handlePathfindingEngineExtra(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromBlockPos(spot),
            MithrilGourmandHandler.settings.getTravelModes(),
            new PathfindingEngine.Settings(
                () -> {
                    MithrilGourmandHandler.ENABLED = true;
                    advancePhase(owner);
                },
                err -> onTravelSpotFailed(owner, spots, zone, (String) err)
            ),
            null,
            8,
            null
        );
    }

    private static Unit onTravelSpotFailed(MithrilGourmandHandler owner, List<?> spots, String zone, String error) {
        MithrilGourmandHandler.tickCounter++;
        if (MithrilGourmandHandler.tickCounter < spots.size()) {
            startTravelToSpot(owner);
        } else {
            skipEventWithReason(owner, "Failed to reach " + zone + ": " + error);
        }
        return Unit.INSTANCE;
    }

    private static void skipEventWithReason(MithrilGourmandHandler owner, String reason) {
        NebulaChatLogger.processTextPrimary("Auto Gourmand", reason + ", skipping this Mithril Gourmand");
        GourmandEventParser.markEventEnded();
        advancePhase(owner);
    }

    private static void startSellInventory(MithrilGourmandHandler owner) {
        Runnable markSoldAndContinue = () -> {
            MithrilGourmandHandler.ENABLED_PRIMARY = true;
            advancePhase(owner);
        };
        if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
            NebulaChatLogger.processTextPrimary("Auto Gourmand", "Sell Inventory requires the Cookie Buff, skipping it");
            markSoldAndContinue.run();
            return;
        }
        BazaarInstantSeller.INSTANCE.startInstantSell(
            SetsKt.setOf(AutoSellSource.INVENTORY),
            new BazaarInstantSellSettings(
                markSoldAndContinue,
                reason -> {
                    markSoldAndContinue.run();
                    return Unit.INSTANCE;
                }
            )
        );
    }

    private static void startRestoreTool(MithrilGourmandHandler owner) {
        ItemStack savedTool = MithrilGourmandHandler.itemStack;
        InventoryTaskManager.invokeWithDefaults(
            InventoryTaskManager.INSTANCE,
            new InventoryTaskManager.Contract.ActionEntry(stack -> ItemStack.isSameItemSameComponents((ItemStack) stack, savedTool)),
            MithrilGourmandHandler.settings.getPickaxeSlot(),
            0,
            false,
            boolVal -> onRestoreToolFinished(owner, ((Boolean) boolVal).booleanValue()),
            12,
            null
        );
    }

    private static Unit onRestoreToolFinished(MithrilGourmandHandler owner, boolean restored) {
        if (MithrilGourmandHandler.travelOption != MithrilGourmandHandler.TravelOption.Restore) {
            return Unit.INSTANCE;
        }
        if (!restored) {
            failSessionFatal(owner, "Failed to restore the mining tool to the hotbar");
            return Unit.INSTANCE;
        }
        MithrilGourmandHandler.itemStack = null;
        advancePhase(owner);
        return Unit.INSTANCE;
    }

    private static void failSessionFatal(MithrilGourmandHandler owner, String reason) {
        NebulaChatLogger.processTextSecondary("Auto Gourmand", reason);
        owner.stopTask();
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro != null) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(activeMacro, MacroLifecycleManager.Mode.ERROR);
        }
    }

    private static void startReturnBack(MithrilGourmandHandler owner) {
        PathfindingEngine.handlePathfindingEngineExtra(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromVec3(MithrilGourmandHandler.VEC),
            MithrilGourmandHandler.settings.getTravelModes(),
            new PathfindingEngine.Settings(
                () -> {
                    MithrilGourmandHandler.VEC = null;
                    advancePhase(owner);
                },
                err -> onReturnBackFailed(owner, (String) err)
            ),
            null,
            8,
            null
        );
    }

    private static Unit onReturnBackFailed(MithrilGourmandHandler owner, String error) {
        NebulaChatLogger.processTextPrimary("Auto Gourmand", "Failed to return: " + error);
        MithrilGourmandHandler.VEC = null;
        owner.stopTask();
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro != null) {
            activeMacro.returnOrStop("Can't return from the Mithril Gourmand.");
        }
        return Unit.INSTANCE;
    }

    private static void tickTurnInPhase(MithrilGourmandHandler owner) {
        if (InventoryTaskManager.INSTANCE.isRunning()) {
            return;
        }
        if (!MithrilGourmandHandler.enabledSecondary) {
            MithrilGourmandHandler.enabledSecondary = true;
            MithrilGourmandHandler.contextExtra.reset();
            NebulaChatLogger.valueWithDefaults("/tptodonexpresso", false, 2, null);
            return;
        }
        if (countTastyMithrilInInventory() == 0) {
            NebulaChatLogger.processTextAlternate("Auto Gourmand", "Turned in Tasty Mithril!");
            finishCurrentEventAndAdvance(owner);
            return;
        }
        if (MithrilGourmandHandler.label == null) {
            finishCurrentEventAndAdvance(owner);
            return;
        }
        if (CooldownTimer.hasElapsedWithDefaults(MithrilGourmandHandler.contextExtra, false, 1, null)) {
            abortTurnIn(owner, "Failed to turn in Tasty Mithril to Don Expresso");
            return;
        }
        AbstractClientPlayer donExpresso = findDonExpressoNpc();
        if (donExpresso != null && MinecraftAccessor.getInstance().gui.screen() == null && !HotbarSwapManager.INSTANCE.isState()) {
            equipAndFeedDonExpresso(owner, donExpresso);
        }
    }

    private static AbstractClientPlayer findDonExpressoNpc() {
        for (AbstractClientPlayer candidate : MinecraftAccessor.getLevel().players()) {
            if (MobHeadTextureUtil.matchesPlayerPrimary(candidate)) {
                continue;
            }
            if (!candidate.isAlive() || candidate.distanceTo(MinecraftAccessor.getPlayer()) >= 6.0F) {
                continue;
            }
            if (hasDonExpressoArmorStand(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private static boolean hasDonExpressoArmorStand(AbstractClientPlayer candidate) {
        ArmorStand stand = MobHeadTextureUtil.resolveArmorStandForEntity(candidate);
        if (stand == null || stand.getCustomName() == null) {
            return false;
        }
        String parsed = NebulaRuntime.parseTextSecondary(stand.getCustomName().getString());
        return parsed != null && parsed.contains("Don Expresso");
    }

    private static void equipAndFeedDonExpresso(MithrilGourmandHandler owner, AbstractClientPlayer donExpresso) {
        Integer hotbarSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[] { "MITHRIL_GOURMAND" });
        if (hotbarSlot == null) {
            moveTastyMithrilToHotbar(owner);
            return;
        }
        HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, hotbarSlot.intValue(), "autogourmand", null, 4, null);
        String selectedId = SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getSelectedItem());
        if (!Objects.equals(selectedId, "MITHRIL_GOURMAND") || HotbarSwapManager.INSTANCE.isState()) {
            return;
        }
        ((zip.nebula.client.mixins.accessor.MinecraftAccessor) MinecraftAccessor.getInstance()).invokePick(1.0F);
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        EntityHitResult entityHit = hitResult instanceof EntityHitResult hit ? hit : null;
        if (entityHit == null || !Objects.equals(entityHit.getEntity(), donExpresso)) {
            MithrilGourmandHandler.contextFallback = RotationController.invokeWithDefaults(
                RotationController.INSTANCE,
                new EntityAim(donExpresso, 0.85, MinecraftAccessor.getPlayer().entityInteractionRange()),
                new AimSettings(
                    MithrilGourmandHandler.settings.getMining().getRotationDurationModifier(),
                    () -> onTurnInAimFailed(owner)
                ),
                false,
                4,
                null
            );
        } else if (MithrilGourmandHandler.contextAux.hasElapsed(true)) {
            PlayerInteractionUtil.interactEntityDefault(entityHit, null, 2, null);
        }
    }

    private static void onTurnInAimFailed(MithrilGourmandHandler owner) {
        if (MithrilGourmandHandler.travelOption == MithrilGourmandHandler.TravelOption.TurnIn) {
            abortTurnIn(owner, "Failed to turn in Tasty Mithril to Don Expresso");
        }
    }

    private static void moveTastyMithrilToHotbar(MithrilGourmandHandler owner) {
        int pickaxeSlot = MithrilGourmandHandler.settings.getPickaxeSlot();
        if (MithrilGourmandHandler.itemStack == null) {
            ItemStack current = MinecraftAccessor.getPlayer().getInventory().getItem(pickaxeSlot);
            MithrilGourmandHandler.itemStack = current.isEmpty() ? null : current.copy();
        }
        InventoryTaskManager.invokeWithDefaults(
            InventoryTaskManager.INSTANCE,
            new InventoryTaskManager.Contract.ById(new String[] { "MITHRIL_GOURMAND" }),
            pickaxeSlot,
            0,
            false,
            boolVal -> onTastyMithrilMoved(owner, ((Boolean) boolVal).booleanValue()),
            12,
            null
        );
    }

    private static Unit onTastyMithrilMoved(MithrilGourmandHandler owner, boolean moved) {
        if (MithrilGourmandHandler.travelOption != MithrilGourmandHandler.TravelOption.TurnIn) {
            return Unit.INSTANCE;
        }
        if (moved) {
            MithrilGourmandHandler.contextExtra.reset();
        } else {
            abortTurnIn(owner, "Failed to move Tasty Mithril into the hotbar");
        }
        return Unit.INSTANCE;
    }

    private static void abortTurnIn(MithrilGourmandHandler owner, String message) {
        NebulaChatLogger.processTextSecondary("Auto Gourmand", message);
        finishCurrentEventAndAdvance(owner);
    }

    private static void tickMiningPhase(MithrilGourmandHandler owner) {
        if (PickaxeAbilityManager.INSTANCE.isStateSecondary() || AutoDrillRefuelTask.INSTANCE.isRunning()) {
            return;
        }
        if (shouldInterruptActivePhase()) {
            stopMovementAndMining();
            advancePhase(owner);
            return;
        }
        MithrilGourmandHandler.Settings activeSettings = MithrilGourmandHandler.settings;
        MithrilGourmandHandler.Refuel refuel = activeSettings.getRefuel();
        if (refuel != null && AutoDrillRefuelTask.INSTANCE.canHandleCount(refuel.getThreshold())) {
            resetMiningController();
            AutoDrillRefuelTask.INSTANCE.executeNativeUnit(Unit.INSTANCE, refuel.getSettings());
            return;
        }
        if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != activeSettings.getPickaxeSlot()) {
            return;
        }
        if (trySwitchContestedSpot(owner)) {
            return;
        }
        mineOrUseAbility(activeSettings, MithrilGourmandHandler.contextPrimary);
    }

    private static void mineOrUseAbility(
        MithrilGourmandHandler.Settings activeSettings,
        MiningTargetController targetController
    ) {
        MithrilGourmandHandler.Ability ability = activeSettings.getAbility();
        if (ability != null && PickaxeAbilityManager.INSTANCE.isCount(
                ability.getMinPickobulusBlocks(),
                ability.getMinManaPercent(),
                activeSettings.getMining().getReach(),
                state -> targetController.getBlockSelector().matchesBlockState((BlockState) state))) {
            resetMiningController();
            PickaxeAbilityManager.invokeWithDefaults(
                PickaxeAbilityManager.INSTANCE, ability.isBlueCheese(), null, targetController::clearTargets, 2, null
            );
            return;
        }
        MiningTargetController.Target target = MiningTargetController.acquireTargetDefault(targetController, false, null, 2, null);
        if (target == null) {
            if (BlockMiningController.INSTANCE.isEnabledFallback()) {
                resetMiningController();
            }
            return;
        }
        BlockMiningController.INSTANCE.applyBlockPos(
            target.getPos(),
            targetController.attachTargetCallbacks(
                activeSettings.getMining(),
                target,
                pos -> {
                    MithrilGourmandHandler.cache.put((BlockPos) pos, Unit.INSTANCE);
                    return Unit.INSTANCE;
                }
            )
        );
    }

    private static boolean trySwitchContestedSpot(MithrilGourmandHandler owner) {
        if (MithrilGourmandHandler.label == null) {
            return false;
        }
        List<?> rawSpots = (List<?>) MithrilGourmandHandler.settings.getSpots().invoke(MithrilGourmandHandler.label);
        List<?> spots = rawSpots != null ? rawSpots : CollectionsKt.emptyList();
        BlockPos currentSpot = (BlockPos) CollectionsKt.getOrNull(spots, MithrilGourmandHandler.tickCounter);
        if (currentSpot == null) {
            return false;
        }
        int confirmedPlayers = countConfirmedPlayersAtSpot(currentSpot);
        if (confirmedPlayers <= 2) {
            return false;
        }
        MithrilGourmandHandler.contextPrimary.clearTargets();
        Integer nextFreeIndex = findNextFreeSpotIndex(spots, MithrilGourmandHandler.tickCounter + 1);
        if (nextFreeIndex == null) {
            stopMovementAndMining();
            skipEventWithReason(owner, confirmedPlayers + " players are mining at this spot and no other spot is free");
            return true;
        }
        NebulaChatLogger.processTextPrimary(
            "Auto Gourmand",
            confirmedPlayers + " players are mining at this spot, going to a different one..."
        );
        MithrilGourmandHandler.tickCounter = nextFreeIndex.intValue();
        MithrilGourmandHandler.ENABLED = false;
        stopMovementAndMining();
        advancePhase(owner);
        return true;
    }

    private static int countConfirmedPlayersAtSpot(BlockPos spot) {
        Iterable<?> claims = VeinClaimCache.getClaimsNearBlockDefault(MithrilGourmandHandler.contextSecondary, spot, 0.0, 2, null);
        HashSet<String> players = new HashSet<>();
        for (Object item : claims) {
            VeinContestTracker.VeinClaim claim = (VeinContestTracker.VeinClaim) item;
            if (claim.isConfirmed()) {
                players.add(claim.getPlayerName());
            }
        }
        return players.size();
    }

    private static Integer findNextFreeSpotIndex(List<?> spots, int startIndex) {
        for (Object idxObj : RangesKt.until(startIndex, spots.size())) {
            int idx = ((Number) idxObj).intValue();
            if (countDistinctPlayersAtSpot((BlockPos) spots.get(idx)) <= 2) {
                return idx;
            }
        }
        return null;
    }

    private static int countDistinctPlayersAtSpot(BlockPos spot) {
        Iterable<?> claims = VeinClaimCache.getClaimsNearBlockDefault(MithrilGourmandHandler.contextSecondary, spot, 0.0, 2, null);
        HashSet<String> seenPlayers = new HashSet<>();
        for (Object item : claims) {
            seenPlayers.add(((VeinContestTracker.VeinClaim) item).getPlayerName());
        }
        return seenPlayers.size();
    }
}
