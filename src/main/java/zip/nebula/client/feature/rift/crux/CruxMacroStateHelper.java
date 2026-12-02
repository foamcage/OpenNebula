package zip.nebula.client.feature.rift.crux;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.text.StringsKt;
import kotlin.time.TimeMark;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.inventoryqol.custom.AutoCrafter;
import zip.nebula.client.feature.inventoryqol.custom.AutoCrafterSettings;
import zip.nebula.client.feature.rift.CruxMacroFeature;
import zip.nebula.client.feature.rift.CruxTalismanParser;
import zip.nebula.client.feature.rift.navigation.RiftWeaponSelector;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class CruxMacroStateHelper {

    private CruxMacroStateHelper() {
    }

    public static int[] defaultMobSelectionOrdinals() {
        List<Integer> ordinals = new ArrayList<>();
        for (Object item : RiftCruxMobType.getEntries()) {
            RiftCruxMobType mobType = (RiftCruxMobType) item;
            if (mobType != RiftCruxMobType.FROZILLE) {
                ordinals.add(mobType.ordinal());
            }
        }
        return CollectionsKt.toIntArray(ordinals);
    }

    public static List<SpatialRegion> createDefaultAvoidanceRegions() {
        SpatialRegion[] regions = new SpatialRegion[] {
            SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(3, 67, -147), new BlockPos(21, 74, -93)),
            SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-56, 76, -106), new BlockPos(-75, 71, -123)),
            SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-92, 64, -126), new BlockPos(-82, 76, -114)),
            SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-96, 70, -80), new BlockPos(-88, 74, -92)),
            SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-31, 69, -87), new BlockPos(-45, 80, -95)),
            SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-103, 72, -97), new BlockPos(-111, 80, -109)),
            SpatialRegion.FACTORY.sphereAroundBlock(new BlockPos(-58, 69, 135), 2.0),
            SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-137, 65, -155), new BlockPos(-138, 67, -156))
        };
        return CollectionsKt.listOf(regions);
    }

    public static boolean handleEnable(CruxMacroFeature feature) {
        CruxTalismanState parsedState = CruxTalismanParser.INSTANCE.getCruxTalismanState();
        if (parsedState == null && feature.getTargetMode() == 0) {
            NebulaChatLogger.processTextSecondary(
                feature.getMacroName(),
                "Put your Crux Talisman in your Rift inventory, or set Target Mode to Checked Mobs."
            );
            return false;
        }
        Integer blowgunSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[] { "BERBERIS_BLOWGUN" });
        boolean huntsPuff = feature.getTrackedSet().contains(RiftCruxMobType.PUFF);
        if (huntsPuff && blowgunSlot == null && feature.getTrackedSet().size() == 1) {
            NebulaChatLogger.processTextSecondary(
                feature.getMacroName(),
                "Put a Berberis Blowgun in your hotbar to hunt Puffs."
            );
            return false;
        }
        Integer weaponSlot = RiftWeaponSelector.resolveWeaponSelector();
        int selectedSlot = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
        if (weaponSlot == null && blowgunSlot != null && selectedSlot == blowgunSlot.intValue() && hasNonPuffMob(feature)) {
            NebulaChatLogger.processTextSecondary(
                feature.getMacroName(),
                "No Rift weapon in the inventory. Hold the item to fight with when starting, the Berberis Blowgun is only for Puffs."
            );
            return false;
        }
        feature.resetTransientState();
        CruxMacroFeature.cruxTalismanState = parsedState;
        CruxMacroFeature.count = blowgunSlot;
        CruxMacroFeature.counter = RiftWeaponSelector.resolveText(
            feature.getMacroName(), weaponSlot, selectedSlot, CollectionsKt.listOfNotNull(blowgunSlot)
        );
        CruxMacroFeature.pendingCounter = sumInventoryCruxes();
        if (huntsPuff && blowgunSlot == null) {
            NebulaChatLogger.processTextPrimary(feature.getMacroName(), "No Berberis Blowgun in the hotbar, Puffs are skipped.");
            CruxMacroFeature.ACTIVE_TRACKED_SET.add(RiftCruxMobType.PUFF);
        }
        return true;
    }

    private static boolean hasNonPuffMob(CruxMacroFeature feature) {
        for (Object item : feature.getTrackedSet()) {
            if ((RiftCruxMobType) item != RiftCruxMobType.PUFF) {
                return true;
            }
        }
        return false;
    }

    public static void resetTransientState(CruxMacroFeature feature) {
        feature.clearRuntimeState();
        CruxMacroFeature.cruxMob = null;
        CruxMacroFeature.cruxTalismanState = null;
        CruxMacroFeature.pairValue = null;
        CruxMacroFeature.ACTIVE_TRACKED_SET.clear();
        CruxMacroFeature.CURRENT_TRACKED_SET.clear();
        CruxMacroFeature.activeLookupCache.invalidateAll();
        CruxMacroFeature.cruxTalismanTier = null;
        CruxMacroFeature.currentActive = false;
        CruxMacroFeature.secondaryCounter = 0;
        CruxMacroFeature.primaryActive = false;
        CruxMacroFeature.cachedCounter = 0;
        CruxMacroFeature.nextCounter = 0;
        CruxMacroFeature.pendingCounter = 0;
        CruxMacroFeature.cacheMap.clear();
        CruxMacroFeature.lookupCache.invalidateAll();
        CruxMacroFeature.currentLookupCache.invalidateAll();
        CruxMacroFeature.primaryLookupCache.invalidateAll();
        CruxMacroFeature.activeLastMarkedAt = null;
        CruxMacroFeature.targetPos = null;
        feature.handleMacroState(CruxMacroFeature.MacroState.SELECT);
    }

    public static void clearRuntimeState(CruxMacroFeature feature) {
        CruxMacroFeature.component = null;
        CruxMacroFeature.livingEntity = null;
        CruxMacroFeature.lastMarkedAt = null;
        CruxMacroFeature.activeComponent = null;
        CruxMacroFeature.currentComponent = null;
        CruxMacroFeature.currentCounter = 0;
        CruxMacroFeature.active = false;
        CruxMacroFeature.cruxStrafeController.updateCruxStrafe();
        CruxMacroFeature.secondaryActive = false;
        CruxMacroFeature.currentLastMarkedAt = null;
        CruxMacroFeature.activeCruxMob = null;
        for (Object item : CruxMobBehavior.REGISTRY.getALL_BEHAVIORS()) {
            ((CruxMobBehavior) item).resetBehavior();
        }
        FireVeilController.INSTANCE.stopIfRunning();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopIfRunning();
        InputController.INSTANCE.releaseAllInputs();
        HotbarSlotStack.INSTANCE.applyText("crux-macro");
        if (CruxMacroFeature.macroState != CruxMacroFeature.MacroState.CRAFT) {
            feature.handleMacroState(CruxMacroFeature.MacroState.SELECT);
        }
    }

    public static boolean shouldReturnBack() {
        for (Object item : CruxMobBehavior.REGISTRY.getALL_BEHAVIORS()) {
            if (((CruxMobBehavior) item).getStatusLabel() != null) {
                return false;
            }
        }
        return true;
    }

    public static CruxPlanInput buildPlanInput(CruxMacroFeature feature) {
        CruxTalismanState state = CruxMacroFeature.cruxTalismanState != null
            ? CruxMacroFeature.cruxTalismanState
            : CruxTalismanParser.INSTANCE.getCruxTalismanState();
        return new CruxPlanInput(
            feature.getTargetMode() == 0,
            feature.getTrackedSet(),
            CollectionsKt.toSet(CruxMacroFeature.ACTIVE_TRACKED_SET),
            state,
            feature.getCruxMacro(),
            !CruxMacroFeature.primaryActive,
            CruxMacroFeature.cruxMob,
            CruxMacroFeature.pairValue,
            feature.getAutoUpgrade() && !CruxMacroFeature.currentActive,
            (Function1) mobType -> ((RiftCruxMobType) mobType).isReadyPrimary(),
            (Function1) mobType -> CruxTalismanParser.INSTANCE.resolveRiftCruxMobType((RiftCruxMobType) mobType),
            CollectionsKt.toSet(CruxMacroFeature.CURRENT_TRACKED_SET)
        );
    }

    public static void selectNextGoal(CruxMacroFeature feature) {
        feature.updateCruxMacroLocal();
        CruxMilestoneGoal goal = CruxTalismanPlanner.INSTANCE.resolveCruxMilestoneGoal(buildPlanInput(feature));
        NebulaChatLogger.logText(feature.getMacroName(), "Plan: " + goal);
        if (goal instanceof CruxMilestoneGoal.Hunt) {
            handleHuntGoal(feature, (CruxMilestoneGoal.Hunt) goal);
            return;
        }
        if (goal instanceof CruxMilestoneGoal.Upgrade) {
            startUpgradeCraft(feature, ((CruxMilestoneGoal.Upgrade) goal).getTo());
            return;
        }
        if (Objects.equals(goal, CruxMilestoneGoal.Refill.INSTANCE)) {
            requestLowTimeRefill(feature);
            return;
        }
        if (!(goal instanceof CruxMilestoneGoal.Stop)) {
            throw new NoWhenBranchMatchedException();
        }
        feature.handleTextSafe(((CruxMilestoneGoal.Stop) goal).getReason());
    }

    public static void requestLowTimeRefill(CruxMacroFeature feature) {
        if (CruxMacroFeature.primaryActive) {
            feature.handleTextSafe("Rift Time is still 30s or less after coming back to the Rift.");
            return;
        }
        CruxMacroFeature.primaryActive = true;
        feature.handleTextNow("Rift Time is low, leaving the Rift to refill it.");
    }

    public static void sendWizardWarp() {
        CruxMacroFeature.cachedCounter++;
        CruxMacroFeature.cooldownTimer.reset();
        NebulaChatLogger.valueWithDefaults("/warp wizard", false, 2, null);
    }

    public static void handleHuntGoal(CruxMacroFeature feature, CruxMilestoneGoal.Hunt hunt) {
        RiftCruxMobType mob = hunt.getMob();
        Integer goal = hunt.getGoal();
        Pair sticky = goal != null ? TuplesKt.to(mob, goal.intValue()) : null;
        CruxMacroFeature.pairValue = sticky;
        if (mob != CruxMacroFeature.cruxMob) {
            NebulaChatLogger.processText(
                feature.getMacroName(),
                "Hunting cruxes in " + mob.getRiftZone().getLabel() + " (" + hunt.getReason() + ")"
            );
            CruxMacroFeature.cruxMob = mob;
            CruxMacroFeature.activeLastMarkedAt = null;
            CruxMacroFeature.targetPos = null;
        }
        feature.handleMacroState(CruxMacroFeature.MacroState.HUNT);
        if (needsAreaReturn(mob)) {
            travelToMobZone(feature, mob);
        }
    }

    public static boolean needsAreaReturn(RiftCruxMobType mobType) {
        if (mobType.isReadyPrimary()) {
            return false;
        }
        TimeMark mark = CruxMacroFeature.activeLastMarkedAt;
        if (mark == null) {
            return true;
        }
        return KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(mark), CruxMacroFeature.NEXT_LAST_TIMESTAMP) >= 0;
    }

    public static void travelToMobZone(CruxMacroFeature feature, RiftCruxMobType mobType) {
        String areaText = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
        Object steppedOut = CruxMacroFeature.targetPos != null ? CruxMacroFeature.targetPos : "-";
        NebulaChatLogger.logText(
            feature.getMacroName(),
            "Out of " + mobType.getRiftZone().getLabel() + " (scoreboard area \"" + areaText + "\", stepped out at " + steppedOut + "), going there"
        );
        feature.returnBackAndContinue(
            new CruxAreaTravelHandler(mobType),
            (Function0) () -> {
                feature.handleMacroState(CruxMacroFeature.MacroState.HUNT);
                return Unit.INSTANCE;
            },
            (Function1) reason -> onAreaTravelFailed(feature, mobType, (String) reason)
        );
    }

    private static Unit onAreaTravelFailed(CruxMacroFeature feature, RiftCruxMobType mobType, String reason) {
        feature.unpause(MacroInterruptType.TRAVEL);
        NebulaChatLogger.processTextPrimary(
            feature.getMacroName(),
            "Couldn't get to " + mobType.getRiftZone().getLabel() + ", skipping " + mobType.getLabel() + ": " + reason
        );
        CruxMacroFeature.ACTIVE_TRACKED_SET.add(mobType);
        feature.handleMacroState(CruxMacroFeature.MacroState.SELECT);
        return Unit.INSTANCE;
    }

    public static void startUpgradeCraft(CruxMacroFeature feature, CruxAccessoryTier tier) {
        if (SkyBlockMenuHelper.INSTANCE.isMenuReadySecondary()) {
            NebulaChatLogger.processTextPrimary(
                feature.getMacroName(),
                "No free inventory slot to craft the " + tier.getLabel() + ", auto upgrade is off until the macro restarts."
            );
            CruxMacroFeature.currentActive = true;
            return;
        }
        NebulaChatLogger.processText(feature.getMacroName(), "Crafting the " + tier.getLabel());
        feature.clearRuntimeState();
        CruxMacroFeature.cruxTalismanTier = tier;
        feature.handleMacroState(CruxMacroFeature.MacroState.CRAFT);
        AutoCrafter.INSTANCE.startSupercraft(
            tier.getLabel(),
            new AutoCrafterSettings(
                1,
                (Function0) () -> {
                    onCraftSuccess(feature, tier);
                    return Unit.INSTANCE;
                },
                (Function1) err -> {
                    onCraftFailure(feature, tier, (String) err);
                    return Unit.INSTANCE;
                }
            )
        );
    }

    public static void onCraftSuccess(CruxMacroFeature feature, CruxAccessoryTier tier) {
        CruxMacroFeature.upgrades.applyDistance(1.0);
        NebulaChatLogger.processTextAlternate(feature.getMacroName(), "Crafted the " + tier.getLabel());
        CruxMacroFeature.pairValue = null;
        CruxMacroFeature.cruxTalismanTier = null;
        CruxMacroFeature.pendingCounter = sumInventoryCruxes();
        feature.updateCruxMacroLocal();
        feature.handleMacroState(CruxMacroFeature.MacroState.SELECT);
    }

    public static void onCraftFailure(CruxMacroFeature feature, CruxAccessoryTier tier, String reason) {
        CruxMacroFeature.secondaryCounter++;
        NebulaChatLogger.processTextPrimary(feature.getMacroName(), "Couldn't craft the " + tier.getLabel() + ": " + reason);
        if (CruxMacroFeature.secondaryCounter >= 2) {
            NebulaChatLogger.processTextPrimary(feature.getMacroName(), "Auto upgrade is off until the macro restarts.");
            CruxMacroFeature.currentActive = true;
        }
        CruxMacroFeature.cruxTalismanTier = null;
        feature.handleMacroState(CruxMacroFeature.MacroState.SELECT);
    }

    public static boolean wouldDropTriggerUpgrade(CruxMacroFeature feature, RiftCruxMobType mobType) {
        if (feature.getTargetMode() != 0) {
            return false;
        }
        CruxPlanInput baseInput = buildPlanInput(feature);
        if (CruxTalismanPlanner.INSTANCE.resolveCruxMilestoneGoal(baseInput) instanceof CruxMilestoneGoal.Upgrade) {
            return false;
        }
        CruxPlanInput simulated = CruxPlanInput.copyWithDefaults(
            baseInput,
            false,
            null,
            null,
            null,
            0,
            false,
            null,
            null,
            false,
            null,
            (Function1) candidateMob -> simulateCruxCount(mobType, baseInput, (RiftCruxMobType) candidateMob),
            null,
            3071,
            null
        );
        return CruxTalismanPlanner.INSTANCE.resolveCruxMilestoneGoal(simulated) instanceof CruxMilestoneGoal.Upgrade;
    }

    private static int simulateCruxCount(RiftCruxMobType dropMob, CruxPlanInput input, RiftCruxMobType queriedMob) {
        int baseCount = ((Number) input.getCruxCount().invoke(queriedMob)).intValue();
        return queriedMob == dropMob ? baseCount + 3 : baseCount;
    }

    public static int sumInventoryCruxes() {
        int total = 0;
        for (Object item : RiftCruxMobType.getEntries()) {
            total += CruxTalismanParser.INSTANCE.resolveRiftCruxMobType((RiftCruxMobType) item);
        }
        return total;
    }

    public static void updateCruxDropCount() {
        int current = sumInventoryCruxes();
        if (current > CruxMacroFeature.pendingCounter) {
            CruxMacroFeature.cruxes.applyDistance((double) (current - CruxMacroFeature.pendingCounter));
        }
        CruxMacroFeature.pendingCounter = current;
    }

    public static void tickLootWait(CruxMacroFeature feature) {
        RiftCruxMobType mob = CruxMacroFeature.activeCruxMob;
        if (mob == null) {
            feature.handleMacroState(CruxMacroFeature.MacroState.SELECT);
            return;
        }
        boolean countIncreased = CruxTalismanParser.INSTANCE.resolveRiftCruxMobType(mob) > CruxMacroFeature.targetCounter;
        TimeMark mark = CruxMacroFeature.currentLastMarkedAt;
        boolean stillWaiting = mark != null
            && KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(mark), CruxMacroFeature.ACTIVE_LAST_TIMESTAMP) <= 0;
        if (!countIncreased && stillWaiting) {
            return;
        }
        CruxMacroFeature.activeCruxMob = null;
        feature.handleMacroState(CruxMacroFeature.MacroState.SELECT);
    }

    public static void resetAfterRiftRefill(CruxMacroFeature feature) {
        CruxMacroFeature.CURRENT_TRACKED_SET.clear();
        int riftTime = feature.getCruxMacro();
        for (Object item : feature.getTrackedSet()) {
            RiftCruxMobType mobType = (RiftCruxMobType) item;
            if (CruxMacroFeature.ACTIVE_TRACKED_SET.contains(mobType) || mobType.getCountPrimary() == 0) {
                continue;
            }
            if (riftTime < mobType.getCountPrimary() + 30) {
                NebulaChatLogger.processTextPrimary(
                    feature.getMacroName(),
                    "A full timer of " + riftTime + "s isn't enough to get into " + mobType.getRiftZone().getLabel() + ", skipping " + mobType.getLabel() + "."
                );
                CruxMacroFeature.ACTIVE_TRACKED_SET.add(mobType);
            }
        }
        CruxMacroFeature.primaryActive = riftTime <= 30;
    }

    public static void tickAreaPresence() {
        RiftCruxMobType mob = CruxMacroFeature.cruxMob;
        if (mob == null) {
            return;
        }
        if (mob.isReadyPrimary()) {
            CruxMacroFeature.activeLastMarkedAt = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
            CruxMacroFeature.targetPos = null;
            return;
        }
        if (CruxMacroFeature.targetPos == null) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            CruxMacroFeature.targetPos = player != null ? player.blockPosition() : null;
        }
    }

    public static void tickWizardWarpRetry(CruxMacroFeature feature) {
        if (!CooldownTimer.hasElapsedWithDefaults(CruxMacroFeature.cooldownTimer, false, 1, null)) {
            return;
        }
        if (CruxMacroFeature.cachedCounter >= 4) {
            feature.handleTextSafe("Couldn't leave the Rift with /warp wizard.");
        } else {
            sendWizardWarp();
        }
    }

    public static void handleBlockedWayText(CruxMacroFeature feature, String message) {
        if (MacroLifecycleManager.INSTANCE.getActiveMacro() != feature) {
            return;
        }
        if (feature.isTravelling()) {
            RiftCruxMobType mob = CruxMacroFeature.cruxMob;
            if (mob == null) {
                return;
            }
            handleBlockedTravel(feature, mob, message.startsWith("You do not have enough time"));
            feature.clearRuntimeState();
            return;
        }
        CruxBehaviorContext ctx = CruxMacroFeature.component;
        if (ctx != null) {
            NebulaChatLogger.logText(
                feature.getMacroName(),
                "The " + ctx.getCruxType().getLabel() + " at " + ctx.getTargetEntity().blockPosition() + " is behind a locked way, leaving it"
            );
            CruxMacroFeature.activeLookupCache.put(ctx.getTargetEntity(), Unit.INSTANCE);
            feature.clearRuntimeState();
            return;
        }
        BlockPos pos = CruxMacroFeature.activeTargetPos;
        if (pos == null || !PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            return;
        }
        NebulaChatLogger.logText(feature.getMacroName(), "The way to " + pos + " is locked, looking elsewhere");
        long until = KotlinReflectBridge.TimeSource$Monotonic$ValueTimeMark_plus_LRDsOJo(
            KotlinStdlib.monotonicMarkNow(), CruxMacroFeature.CACHED_LAST_TIMESTAMP
        );
        CruxMacroFeature.cacheMap.put(pos, KotlinStdlib.valueTimeMarkBox(until));
        feature.clearRuntimeState();
    }

    private static void handleBlockedTravel(CruxMacroFeature feature, RiftCruxMobType mob, boolean lowTime) {
        if (lowTime) {
            NebulaChatLogger.processTextPrimary(
                feature.getMacroName(),
                "Too little Rift Time to get into " + mob.getRiftZone().getLabel() + ", back for " + mob.getLabel() + " with a full timer."
            );
            CruxMacroFeature.CURRENT_TRACKED_SET.add(mob);
        } else {
            NebulaChatLogger.processTextPrimary(
                feature.getMacroName(),
                "Can't get into " + mob.getRiftZone().getLabel() + ", skipping " + mob.getLabel() + "."
            );
            CruxMacroFeature.ACTIVE_TRACKED_SET.add(mob);
        }
        feature.cancelTravel();
        feature.unpause(MacroInterruptType.TRAVEL);
    }

    public static void handleChatReceive(CruxMacroFeature feature, ChatEvent.Receive receive) {
        String text = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (text.startsWith("[Important] This server will restart soon")) {
            feature.handleTextNow("The server is restarting, moving to another one.");
        } else if (text.startsWith("You haven't unlocked this fast travel destination!") && CruxMacroFeature.cachedCounter > 0) {
            feature.handleTextSafe("Can't leave the Rift, /warp wizard isn't unlocked.");
        }
    }

    public static void handleLootGuardChat(ChatEvent.Receive receive) {
        String text = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        for (Object item : CruxMacroFeature.ACTIVE_ITEMS) {
            if (text.startsWith((String) item)) {
                handleBlockedWayText(CruxMacroFeature.INSTANCE, text);
                return;
            }
        }
    }
}
