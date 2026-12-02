package zip.nebula.client.feature.slayer.roam;

import kotlin.NoWhenBranchMatchedException;
import kotlin.ranges.RangesKt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.InputEvents.PlayerInteractionEvent;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.core.CombatPreset;
import zip.nebula.client.feature.misc.general.AutoSellFeature;
import zip.nebula.client.feature.misc.general.PrimalFearHandlerFeature;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.slayer.AbstractSlayerMacro;
import zip.nebula.client.feature.slayer.SlayerCombatProfile;
import zip.nebula.client.feature.slayer.SlayerMaddoxNavigator;
import zip.nebula.client.feature.slayer.SlayerQuestTracker;
import zip.nebula.client.feature.slayer.core.MaddoxSettings;
import zip.nebula.client.feature.slayer.core.MaddoxTarget;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.core.SlayerQuestStage;
import zip.nebula.client.feature.slayer.core.SlayerShurikenHandler;
import zip.nebula.client.feature.slayer.core.SlayerShurikenSwapper;
import zip.nebula.client.feature.slayer.core.SlayerTapHandler;
import zip.nebula.client.feature.slayer.core.TwilightArrowPoisonManager;
import zip.nebula.client.feature.slayer.hud.PowerOrbAreaTracker;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
import zip.nebula.client.feature.slayer.inferno.InfernoVanquisherWatcher;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.module.combat.SlayerModule;
import zip.nebula.client.skyblock.area.SkyblockRealm;
import zip.nebula.client.skyblock.item.ArrowQuiverRefillTask;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.wardrobe.LoadoutSwapperTask;
import zip.nebula.client.skyblock.wardrobe.WardrobeSwapperTask;
import zip.nebula.client.ui.hud.overlay.ToastNotificationManager;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class SlayerPhaseTickController {
    private SlayerPhaseTickController() {
    }

    public static void resetTransientState(AbstractSlayerMacro macro) {
        macro.transitionSlayerPhase(AbstractSlayerMacro.Phase.None);
        macro.slayerBridgeApplyMode(AbstractSlayerMacro.Mode.None);
        macro.lookupMap.clear();
        macro.enabledPrimary = false;
        macro.lookupMapPrimary.clear();
        macro.tickCounter = 0;
        macro.slayerBridgeApplyNoneOption(AbstractSlayerMacro.NoneOption.None);
        macro.enabledFallback = false;
        macro.enabledAux = false;
        macro.enabledNext = false;
        macro.vecFallback = null;
        macro.vecSecondary = null;
        macro.entitySecondary = null;
        macro.countPrimary = -1;
        macro.count = 0;
        macro.lastTimestampMs = 0L;
        macro.timestamp = 0L;
        macro.cache.invalidateAll();
        macro.cachePrimary.invalidateAll();
        WardrobeSwapperTask.INSTANCE.stopTask();
        LoadoutSwapperTask.INSTANCE.stopTask();
        macro.clearRuntimeState();
    }

    public static boolean isBusy(AbstractSlayerMacro macro) {
        if (!macro.prefersMeleeCombat()) {
            NebulaChatLogger.processTextSecondary(
                SlayerModule.INSTANCE.getModuleName(),
                "This macro is not yet accessible. It's still in testing."
            );
            return false;
        }
        if (macro.slayerBridgeGetProfile().isAllowStrafe() && SlayerMainFeature.INSTANCE.getChangeSetup() != 0) {
            int spawnSlot = SlayerMainFeature.INSTANCE.getSetupSlotForSpawning().intValue();
            int bossSlot = SlayerMainFeature.INSTANCE.getSetupSlotForKillingBoss().intValue();
            int hpThreshold = SlayerMainFeature.INSTANCE.getSwapSetupIfHealthUnder().intValue();
            int hpSlot = SlayerMainFeature.INSTANCE.getSetupSlotIfHealthUnder().intValue();
            if (spawnSlot <= 0 || bossSlot <= 0 || (hpThreshold > 0 && hpSlot <= 0)) {
                NebulaChatLogger.processTextSecondary(
                    SlayerModule.INSTANCE.getModuleName(),
                    "Setup swapping is enabled, but one or more setup slots are invalid."
                );
                return false;
            }
        }
        return true;
    }

    public static void transitionSlayerPhase(AbstractSlayerMacro macro, AbstractSlayerMacro.Phase nextPhase) {
        AbstractSlayerMacro.Phase prev = macro.phase;
        if (prev != AbstractSlayerMacro.Phase.FightBoss && nextPhase == AbstractSlayerMacro.Phase.FightBoss) {
            HotbarSlotStack.INSTANCE.applyText("slayer-");
            int bossSlot = macro.getSoulflowSlotIndex();
            NebulaChatLogger.logText(macro.getMacroName(), "Equipping boss weapon in slot " + bossSlot);
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, bossSlot, "slayer-killingbossweapon", null, 4, null);
        }
        if (prev != AbstractSlayerMacro.Phase.SpawnBoss && nextPhase == AbstractSlayerMacro.Phase.SpawnBoss) {
            HotbarSlotStack.INSTANCE.applyText("slayer-");
            int mobSlot = SlayerMainFeature.INSTANCE.getKillingMobsWeaponSlot().intValue() - 1;
            NebulaChatLogger.logText(macro.getMacroName(), "Equipping mob weapon in slot " + mobSlot);
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, mobSlot, "slayer-killingmobsweapon", null, 4, null);
        }
        NebulaRuntime.processCompletionCallbackSecondary(() -> macro.slayerBridgeFinishPhaseTransition(prev, nextPhase));
    }

    public static void onEntityAttack(AbstractSlayerMacro macro) {
        macro.slayerBridgeRecordKillTime(System.nanoTime());
        macro.lastTimestampMs = 0L;
        macro.timestamp = 0L;
        macro.bosses.applyDistance(1.0);
        double xp = macro.slayerBridgeResolveSlayerXp(SlayerQuestTracker.INSTANCE.getCount());
        macro.slayerXP.applyDistance(xp);
        if (macro.xPLeft.getDistance() > 0.0) {
            macro.xPLeft.applyDistancePrimary(RangesKt.coerceAtLeast(macro.xPLeft.getDistance() - xp, 0.0));
        }
        macro.clearRuntimeState();
        macro.slayerBridgeStopCombatControllers();
        PowerOrbAreaTracker.INSTANCE.resetState();
        AbstractSlayerMacro.SlayerMacroHelpers.getMOVEMENT_CONTROLLER().releaseMovementKeys(true);
        macro.slayerBridgeApplyNoneOption(AbstractSlayerMacro.NoneOption.Maddox);
        macro.transitionSlayerPhase(AbstractSlayerMacro.Phase.PostKill);
    }

    public static void onMiniBossSpawning(AbstractSlayerMacro macro, PlayerInteractionEvent.Variant variant) {
        if (!SlayerMainFeature.INSTANCE.getTargetInstantlyMiniBosses() || macro.phase != AbstractSlayerMacro.Phase.SpawnBoss) {
            return;
        }
        NebulaChatLogger.logText(macro.getMacroName(), "Mini boss spawning detected, transitioning to WaitForMiniBossSpawn at " + variant.getPosition());
        macro.vecFallback = variant.getPosition();
        macro.slayerBridgeRollSneakReleaseDelay();
        FireVeilController.INSTANCE.stopTask();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        InputController.INSTANCE.releaseMovementKeys();
        AbstractSlayerMacro.SlayerMacroHelpers.getMOVEMENT_CONTROLLER().releaseMovementKeys(macro.count == 0);
        macro.transitionSlayerPhase(AbstractSlayerMacro.Phase.WaitForMiniBossSpawn);
    }

    public static void onBossEntitySpawned(AbstractSlayerMacro macro, PlayerInteractionEvent.AlternateEntityAttack event) {
        long now = System.nanoTime();
        if (macro.timestamp > 0L) {
            macro.slayerBridgeRecordSpawnDuration(now - macro.timestamp);
        }
        macro.timestamp = now;
        macro.clearRuntimeState();
        AbstractSlayerMacro.SlayerMacroHelpers.getMOVEMENT_CONTROLLER().releaseMovementKeys(true);
        InputController.INSTANCE.releaseMovementKeys();
        Entity spawned = event.getEntity();
        macro.entity = spawned instanceof LivingEntity living ? living : null;
        if (macro.phase == AbstractSlayerMacro.Phase.FightBoss
            || macro.phase == AbstractSlayerMacro.Phase.PreKill
            || (macro.enabledAux && macro.phase == AbstractSlayerMacro.Phase.PostKill)) {
            return;
        }
        macro.slayerBridgeApplyMode(AbstractSlayerMacro.Mode.UseItems);
        macro.transitionSlayerPhase(AbstractSlayerMacro.Phase.PreKill);
    }

    public static void onDirectBossSpawning(AbstractSlayerMacro macro, PlayerInteractionEvent.DirectVariant directVariant) {
        macro.slayerBridgeRollSneakReleaseDelay();
        macro.clearRuntimeState();
        NebulaChatLogger.logText("Boss spawning on event");
        if (macro.enabledAux) {
            return;
        }
        if (directVariant.isEnabled() || directVariant.isPrimaryEnabled()) {
            macro.slayerBridgeApplyMode(AbstractSlayerMacro.Mode.UseItems);
            macro.transitionSlayerPhase(AbstractSlayerMacro.Phase.PreKill);
        } else {
            macro.transitionSlayerPhase(AbstractSlayerMacro.Phase.WaitingForBossSpawn);
        }
    }

    public static void onMiniBossSpawned(AbstractSlayerMacro macro, PlayerInteractionEvent.PrimaryEntityAttack event) {
        if (!SlayerMainFeature.INSTANCE.getTargetInstantlyMiniBosses()) {
            return;
        }
        if (macro.phase != AbstractSlayerMacro.Phase.SpawnBoss && macro.phase != AbstractSlayerMacro.Phase.WaitForMiniBossSpawn) {
            return;
        }
        LivingEntity target = event.getTargetEntity();
        NebulaChatLogger.logText(macro.getMacroName(), "Mini boss spawned, switching target to " + target.getName().getString());
        macro.vecFallback = null;
        macro.clearRuntimeState();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        InputController.INSTANCE.releaseMovementKeys();
        AbstractSlayerMacro.SlayerMacroHelpers.getMOVEMENT_CONTROLLER().releaseMovementKeys(true);
        macro.entity = target;
    }

    public static boolean onEnable(AbstractSlayerMacro macro) {
        SkyblockRealm realm = macro.getSlayerDimension();
        SlayerQuestStage stage = SlayerQuestTracker.INSTANCE.resolveNone(realm);
        SlayerBossType bossType = SlayerQuestTracker.INSTANCE.resolveSnapshotStateSecondary(realm);
        int tier = SlayerQuestTracker.INSTANCE.resolveSnapshotState(realm);
        boolean needsQuest = stage == SlayerQuestStage.None || stage == SlayerQuestStage.BossSlain;
        if (needsQuest && (bossType == null || tier <= 0)) {
            NebulaChatLogger.processTextSecondary(
                SlayerModule.INSTANCE.getModuleName(),
                "You don't have an active Slayer quest. Please start a Slayer quest to use the macro."
            );
            return false;
        }
        macro.enabledExtra = false;
        macro.resetTransientState();
        macro.slayerBridgeInitWitherImpact();
        if (!macro.shouldTriggerSlayerFailsafe()) {
            return false;
        }
        configureSupportHandlers(macro, bossType);
        AbstractSlayerMacro.Phase initialPhase = SlayerBossEntityTracker.INSTANCE.getLivingEntity() != null
            ? AbstractSlayerMacro.Phase.FightBoss
            : AbstractSlayerMacro.Phase.LookingForMobs;
        macro.transitionSlayerPhase(initialPhase);
        if (needsQuest) {
            macro.transitionSlayerPhase(AbstractSlayerMacro.Phase.None);
            SlayerMaddoxNavigator.INSTANCE.updateMaddoxTarget(
                new MaddoxTarget(bossType, tier),
                new MaddoxSettings(
                    () -> AbstractSlayerMacro.slayerBridgeOnInitialMaddoxDone(macro),
                    str -> AbstractSlayerMacro.slayerBridgeOnInitialMaddoxFailed(macro, (String) str),
                    false,
                    4,
                    null
                )
            );
        }
        return true;
    }

    private static void configureSupportHandlers(AbstractSlayerMacro macro, SlayerBossType bossType) {
        String bossLabel = bossType != null ? bossType.getLabel() : null;
        SlayerCombatProfile profile = macro.slayerBridgeGetProfile();
        if (SlayerMainFeature.INSTANCE.getUseShuriken()) {
            SlayerShurikenHandler.INSTANCE.applyLabel(macro.getMacroName(), profile.isAllowWaterAvoidance(), bossLabel);
        }
        if (SlayerMainFeature.INSTANCE.getAutoTap()) {
            SlayerTapHandler.INSTANCE.applyLabel(macro.getMacroName(), profile.isAllowKiting(), bossLabel);
        }
    }

    public static void onReturned(AbstractSlayerMacro macro) {
        if (macro.enabledExtra) {
            macro.slayerBridgeSwapSetup();
            return;
        }
        if (SlayerQuestTracker.INSTANCE.getUiState() != SlayerQuestStage.None) {
            macro.transitionSlayerPhase(AbstractSlayerMacro.Phase.LookingForMobs);
            return;
        }
        SlayerBossType bossType = SlayerQuestTracker.INSTANCE.getRevenantHorror();
        int tier = SlayerQuestTracker.INSTANCE.getCount();
        if (bossType == null || tier <= 0) {
            String msg = "Couldn't fetch previous Slayer Boss information. Can't call Maddox.";
            NebulaChatLogger.processTextSecondary(macro.getMacroName(), msg);
            ToastNotificationManager.showToastWithDefaults(ToastNotificationManager.INSTANCE, macro.getMacroName(), msg, null, 0L, null, 28, null);
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macro, MacroLifecycleManager.Mode.ERROR);
            return;
        }
        SlayerMaddoxNavigator.INSTANCE.updateMaddoxTarget(
            new MaddoxTarget(bossType, tier),
            new MaddoxSettings(
                () -> AbstractSlayerMacro.slayerBridgeOnReturnMaddoxDone(macro),
                str -> AbstractSlayerMacro.slayerBridgeOnReturnMaddoxFailed(macro, (String) str),
                false,
                4,
                null
            )
        );
    }

    public static void onSecondaryVariant(AbstractSlayerMacro macro) {
        SlayerCombatProfile profile = macro.slayerBridgeGetProfile();
        if (macro.isTravelling() && !profile.isAllowHealing()) {
            return;
        }
        macro.enabledExtra = profile.isAllowStrafe() && SlayerMainFeature.INSTANCE.getChangeSetup() != 0;
        macro.resetTransientState();
        if (macro.isTravelling()) {
            if (SlayerMaddoxNavigator.applyWithDefaults(SlayerMaddoxNavigator.INSTANCE, null, 1, null)) {
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                macro.slayerBridgeCompleteTravel();
            }
            return;
        }
        if (RouteExecutor.INSTANCE.isRunning()) {
            if (SlayerMaddoxNavigator.applyWithDefaults(SlayerMaddoxNavigator.INSTANCE, null, 1, null)) {
                RouteExecutor.INSTANCE.stopTask();
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                macro.onReturned();
            }
            return;
        }
        macro.onReturned();
    }

    public static void onTickStart(AbstractSlayerMacro macro) {
        if (macro.count > 0) {
            macro.count--;
        }
        PowerOrbAreaTracker.INSTANCE.processTarget();
        if (macro.isPaused()) {
            handlePausedTick(macro);
            return;
        }
        if (macro.enabledExtra && (WardrobeSwapperTask.INSTANCE.isRunning() || LoadoutSwapperTask.INSTANCE.isRunning())) {
            return;
        }
        if (!PathfindingMapCache.INSTANCE.isActive()) {
            return;
        }
        if (handleActiveReturnRoute(macro) || tryStartReturnRoute(macro)) {
            return;
        }
        if (handleRestockAndHazardChecks(macro)) {
            return;
        }
        if ((macro.phase == AbstractSlayerMacro.Phase.LookingForMobs || macro.phase == AbstractSlayerMacro.Phase.SpawnBoss)
            && InfernoVanquisherWatcher.INSTANCE.isPosition()) {
            macro.slayerBridgeHandleVanquisher();
            return;
        }
        macro.slayerBridgeTickSupportHealth();
        dispatchPhaseTick(macro);
    }

    private static void handlePausedTick(AbstractSlayerMacro macro) {
        if (macro.isTravelling() && macro.getPauseReason() == MacroInterruptType.TRAVEL) {
            CombatPreset preset = macro.resolveActiveSlayerRoute();
            if (preset != null && SlayerRoamScanner.hasNearbyMobsInPreset(macro, preset)) {
                NebulaChatLogger.logText(
                    macro.getMacroName(),
                    "Mobs to kill in " + SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT() + ", ending the return early"
                );
                macro.slayerBridgeCompleteTravel();
                return;
            }
        }
        if (macro.itemSetPrimary.contains(macro.phase) && macro.getPauseReason() == MacroInterruptType.AUTO_SELL) {
            AutoSellFeature.INSTANCE.updateAutoSellNow();
            macro.unpause(MacroInterruptType.AUTO_SELL);
        }
        if (!macro.itemSet.contains(macro.phase) && macro.getPauseReason() == MacroInterruptType.PRIMAL_FEAR) {
            PrimalFearHandlerFeature.INSTANCE.updateFearHandlerNext();
        }
    }

    private static boolean handleActiveReturnRoute(AbstractSlayerMacro macro) {
        if (!RouteExecutor.INSTANCE.isRunning()) {
            return false;
        }
        if (!macro.slayerBridgeIsBossActive()) {
            CombatPreset preset = macro.resolveActiveSlayerRoute();
            if (preset != null && ((Boolean) preset.getIsAtLocation().invoke() || SlayerRoamScanner.hasNearbyMobsInPreset(macro, preset))) {
                RouteExecutor.INSTANCE.stopIfRunning();
                macro.onReturned();
            }
            return true;
        }
        NebulaChatLogger.logText(macro.getMacroName(), "Boss fight started, stopping the return route");
        RouteExecutor.INSTANCE.stopTask();
        return false;
    }

    private static boolean tryStartReturnRoute(AbstractSlayerMacro macro) {
        CombatPreset preset = macro.resolveActiveSlayerRoute();
        if (preset == null || macro.slayerBridgeIsBossActive()) {
            return false;
        }
        boolean shouldRoute = !(Boolean) preset.getIsAtLocation().invoke()
            && !RouteExecutor.INSTANCE.isRunning()
            && !SlayerMaddoxNavigator.INSTANCE.isRunning()
            && macro.entity == null
            && macro.itemSet.contains(macro.phase)
            && !SlayerRoamScanner.hasNearbyMobsInPreset(macro, preset);
        if (!shouldRoute) {
            return false;
        }
        macro.clearRuntimeState();
        NamedSettingOption targetLocation = macro.getTargetLocation();
        if (targetLocation == null) {
            return false;
        }
        Runnable onComplete = () -> AbstractSlayerMacro.processAbstractSlayerMacroExtra(macro);
        Runnable onFail = () -> AbstractSlayerMacro.processAbstractSlayerMacroNext(macro);
        RouteExecutor.INSTANCE.processTargetPrimary(
            targetLocation,
            new RouteExecutor.RouteExecutorSettings(false, false, true, true, true, true, null, null, null, null, null, 0.0, onComplete, onFail, 4034, null)
        );
        return true;
    }

    private static boolean handleRestockAndHazardChecks(AbstractSlayerMacro macro) {
        if (!macro.shouldReturnBack()) {
            return false;
        }
        SlayerCombatProfile profile = macro.slayerBridgeGetProfile();
        if (profile.isAllowMovement() && SlayerMainFeature.INSTANCE.getAutoRefillArrows()) {
            ArrowQuiverRefillTask.Settings refillSettings = new ArrowQuiverRefillTask.Settings(
                ArrowQuiverRefillTask.INSTANCE.resolveFlintOptionForCount(SlayerMainFeature.INSTANCE.getArrowType()),
                () -> AbstractSlayerMacro.processAbstractSlayerMacroAux(macro),
                str -> AbstractSlayerMacro.onAbstractSlayerMacroSecondary(macro, (String) str),
                macro.getActiveWeaponSlot(),
                SlayerMainFeature.INSTANCE.getArrowMaterialsFromSacks()
            );
            if (ArrowQuiverRefillTask.INSTANCE.canHandleSettings(refillSettings)) {
                macro.pause(MacroInterruptType.ARROW_REFILL);
                return true;
            }
        }
        if (profile.isAllowWaterAvoidance()
            && macro.entity == null
            && SlayerMainFeature.INSTANCE.getUseShuriken()
            && SlayerShurikenSwapper.INSTANCE.canHandleEnabled(SlayerMainFeature.INSTANCE.getAutoBuyShurikens())) {
            macro.slayerBridgeBeginRestock(SlayerShurikenSwapper.INSTANCE, SlayerMainFeature.INSTANCE.getShurikenMaxPrice().doubleValue());
            return true;
        }
        if (profile.isAllowKiting()
            && macro.entity == null
            && SlayerMainFeature.INSTANCE.getAutoTap()
            && SlayerMainFeature.INSTANCE.getAutoBuyTap()
            && TwilightArrowPoisonManager.INSTANCE.needsRestockPurchase()) {
            macro.slayerBridgeBeginRestock(TwilightArrowPoisonManager.INSTANCE, SlayerMainFeature.INSTANCE.getTapMaxPrice().doubleValue());
            return true;
        }
        if (macro.isBossHazardActive()) {
            return true;
        }
        if (macro.entity == null && PrimalFearHandlerFeature.INSTANCE.shouldFearHandlerNow()) {
            PrimalFearHandlerFeature.INSTANCE.updateFearHandlerDirect();
            return true;
        }
        return false;
    }

    private static void dispatchPhaseTick(AbstractSlayerMacro macro) {
        switch (macro.phase) {
            case None -> {
                if (macro.enabledExtra && !SlayerMaddoxNavigator.INSTANCE.isRunning()) {
                    macro.onReturned();
                }
            }
            case LookingForMobs -> macro.scanSlayerEntities();
            case SpawnBoss -> {
                if (!macro.shouldDeployPowerOrb()) {
                    macro.performSlayerAttack();
                }
            }
            case WaitForMiniBossSpawn -> macro.slayerBridgeTickMiniBossWait();
            case WaitingForBossSpawn -> {
                AbstractSlayerMacro.processAbstractSlayerMacro(macro, null, false, null, 7, null);
                macro.onSlayerPhaseCleanup();
            }
            case PreKill -> {
                macro.slayerBridgeTickPreKill();
                macro.onSlayerBossTickEnd();
                if (SlayerMainFeature.INSTANCE.getAutoTap() && macro.slayerBridgeGetProfile().isAllowKiting()) {
                    SlayerTapHandler.INSTANCE.updateState();
                }
            }
            case FightBoss -> tickFightBossPhase(macro);
            case PostKill -> macro.slayerBridgeTickPostKill();
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    private static void tickFightBossPhase(AbstractSlayerMacro macro) {
        LivingEntity bossEntity = SlayerBossEntityTracker.INSTANCE.getLivingEntity();
        macro.entity = bossEntity;
        if (bossEntity == null) {
            Vec3 spawnPos = SlayerBossEntityTracker.INSTANCE.getPosition();
            if (spawnPos == null) {
                spawnPos = SlayerBossEntityTracker.INSTANCE.getSecondaryPosition();
            }
            AbstractSlayerMacro.processAbstractSlayerMacro(macro, spawnPos, false, null, 6, null);
        } else {
            macro.slayerBridgeUpdateBossAux();
        }
        if (macro.canEngageSlayerCombat()) {
            FireVeilController.INSTANCE.stopTask();
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            RotationController.INSTANCE.stopTask();
            return;
        }
        if (macro.allowsEarlyAbilityUse()) {
            return;
        }
        if (applyBossShurikenAndTap(macro, macro.entity)) {
            return;
        }
        macro.tickSlayerBossCombat();
    }

    private static boolean applyBossShurikenAndTap(AbstractSlayerMacro macro, LivingEntity bossEntity) {
        SlayerCombatProfile profile = macro.slayerBridgeGetProfile();
        boolean useShuriken = SlayerMainFeature.INSTANCE.getUseShuriken() && profile.isAllowWaterAvoidance();
        boolean useTap = SlayerMainFeature.INSTANCE.getAutoTap() && profile.isAllowKiting();
        if (bossEntity == null) {
            if (useShuriken && macro.shouldHoldSlayerPosition()) {
                SlayerShurikenHandler.INSTANCE.updateState();
            }
            if (useTap) {
                SlayerTapHandler.INSTANCE.updateStatePrimary();
            } else {
                SlayerTapHandler.INSTANCE.updateStateSecondary();
            }
            return false;
        }
        boolean directlyAttackable = (useShuriken || useTap) && macro.isBossDirectlyAttackable();
        if (useShuriken && SlayerShurikenHandler.INSTANCE.canHandleEntity(bossEntity, directlyAttackable && macro.usesDynamicReturnRoute())) {
            FireVeilController.INSTANCE.stopIfRunning();
            return true;
        }
        if (!useTap) {
            SlayerTapHandler.INSTANCE.updateStateSecondary();
        } else {
            SlayerTapHandler.INSTANCE.applyEntity(bossEntity, directlyAttackable && macro.supportsBossRecall());
        }
        return false;
    }
}
