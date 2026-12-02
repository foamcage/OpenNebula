package zip.nebula.client.feature.slayer.bloodfiend;

import com.github.benmanes.caffeine.cache.Cache;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.rift.vampire.VampireSlayerAutoImpelFeature;
import zip.nebula.client.feature.rift.vampire.VampireSlayerFeature;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class BloodfiendCombatController {
    private final MeleeCombatStrategy meleeStrategy = new MeleeCombatStrategy(
        new MeleeCombatStrategy.MeleeWeaponSettings(
            2.0,
            BloodfiendCombatController::alwaysFalse,
            BloodfiendCombatController::alwaysFalse
        )
    );
    private AimSettings normalAimSettings = new AimSettings(0.0, false, false, null, null, null, 63, null);
    private AimSettings fastAimSettings = new AimSettings(this.normalAimSettings.getDurationModifier() * 0.25);
    private FireVeilController.CombatSettings walkingCombatSettings;
    private FireVeilController.CombatSettings stationaryCombatSettings;
    private RotationHandle activeAimHandle;
    private boolean finishingLowHealthBoss;

    public BloodfiendCombatController(Runnable onAttackSwing, Runnable onPathFailed, Runnable onEngagementFailed) {
        this.walkingCombatSettings = new FireVeilController.CombatSettings(
            this.meleeStrategy,
            false,
            false,
            false,
            false,
            false,
            false,
            new RotationSettings(true),
            new PathfindingEngine.Settings(new WalkSettings(null, false, null, false, false, false, null, null, false, 0.0, null, 2031, null)),
            null,
            onAttackSwing,
            null,
            onPathFailed,
            onEngagementFailed,
            null,
            null,
            null,
            117374,
            null
        );
        this.stationaryCombatSettings = FireVeilController.CombatSettings.copyWithDefaults(
            this.walkingCombatSettings,
            null,
            false,
            false,
            false,
            false,
            true,
            false,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            131039,
            null
        );
    }

    private static boolean alwaysFalse() {
        return false;
    }

    public MeleeCombatStrategy getMeleeStrategy() {
        return this.meleeStrategy;
    }

    public FireVeilController.CombatSettings getWalkingCombatSettings() {
        return this.walkingCombatSettings;
    }

    public void resetBossCombatState() {
        this.releaseAim();
        this.stopCombatAndPathIfRunning();
        this.finishingLowHealthBoss = false;
    }

    public void stopCombatAndPathIfRunning() {
        if (FireVeilController.INSTANCE.isRunning()) {
            FireVeilController.INSTANCE.stopTask();
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
    }

    public void stopIfCurrentlyWalking() {
        FireVeilController.CombatSettings current = FireVeilController.INSTANCE.getEntry();
        if (current != null && !current.isNoWalking()) {
            stopCombatAndPathIfRunning();
        }
    }

    public void releaseAim() {
        if (this.activeAimHandle != null) {
            this.activeAimHandle.processTarget();
            this.activeAimHandle = null;
        }
    }

    public void clearAimHandleRefOnly() {
        this.activeAimHandle = null;
    }

    public void syncRotationMultiplier() {
        double multiplier = SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue();
        if (this.normalAimSettings.getDurationModifier() == multiplier) {
            return;
        }
        this.normalAimSettings = new AimSettings(multiplier);
        this.fastAimSettings = new AimSettings(multiplier * 0.25);
        this.walkingCombatSettings = FireVeilController.CombatSettings.copyWithDefaults(
            this.walkingCombatSettings,
            null,
            false,
            false,
            false,
            false,
            false,
            false,
            new RotationSettings(multiplier, true),
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            130943,
            null
        );
        this.stationaryCombatSettings = FireVeilController.CombatSettings.copyWithDefaults(
            this.walkingCombatSettings,
            null,
            false,
            false,
            false,
            false,
            true,
            false,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            131039,
            null
        );
    }

    public boolean hasRiftWeaponsConfigured() {
        return VampireSlayerFeature.INSTANCE.canVampireSlayer(SlayerMainFeature.INSTANCE.getKillingMobsWeaponSlot().intValue() - 1)
            && VampireSlayerFeature.INSTANCE.canVampireSlayer(SlayerMainFeature.INSTANCE.getKillingBossWeaponSlot().intValue() - 1);
    }

    public boolean ensureRiftWeaponsOrError(MacroBase macro, String macroName) {
        if (hasRiftWeaponsConfigured()) {
            return true;
        }
        NebulaChatLogger.processTextSecondary(macroName, "Select a Rift weapon in the Slayer mob and boss weapon slots.");
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macro, MacroLifecycleManager.Mode.ERROR);
        return false;
    }

    public boolean validateQuestHotbar(int questTier, String macroName) {
        if (!hasRiftWeaponsConfigured()) {
            NebulaChatLogger.processTextSecondary(macroName, "Select a Rift weapon in the Slayer mob and boss weapon slots.");
            return false;
        }
        if (SkyBlockMenuHelper.INSTANCE.resolveCountExtra(new String[]{"Healing Melon"}) == null) {
            NebulaChatLogger.processTextSecondary(macroName, "Missing Healing Melon in hotbar.");
            return false;
        }
        if (VampireSlayerFeature.INSTANCE.getVampireSlayer() == null) {
            NebulaChatLogger.processTextSecondary(macroName, "Missing Steak Stake in hotbar.");
            return false;
        }
        if (questTier >= 2 && SkyBlockMenuHelper.INSTANCE.resolveCount(new String[]{"HOLY_ICE"}) == null) {
            NebulaChatLogger.processTextSecondary(macroName, "Missing Holy Ice in hotbar.");
            return false;
        }
        return true;
    }

    public static boolean isBossInSpecialMechanic(VampireSlayerAutoImpelFeature.Snapshot snapshot, LivingEntity boss) {
        return snapshot.isInSpectral() || snapshot.isInStonewrath() || boss.getRootVehicle() instanceof Bat;
    }

    public void aimAtEntity(LivingEntity target, boolean clampPitch, boolean fastAim) {
        Entity rootVehicle = target.getRootVehicle();
        Vec3 aimPoint = rootVehicle instanceof Bat ? rootVehicle.position() : target.getEyePosition();
        Rotation rawRotation = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, aimPoint, null, 2, null);
        Rotation effectiveRotation = clampPitch
            ? new Rotation(rawRotation.getYaw(), RangesKt.coerceIn(rawRotation.getPitch(), -10.0F, 10.0F))
            : rawRotation;
        this.activeAimHandle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new ViewAim(effectiveRotation, 1.5F),
            fastAim ? this.fastAimSettings : this.normalAimSettings,
            false,
            4,
            null
        );
    }

    private void aimAtStonewrathBoss(LivingEntity boss, Vec3 stonewrathCenter) {
        if (stonewrathCenter == null) {
            aimAtEntity(boss, true, false);
            return;
        }
        double targetY = stonewrathCenter.y + (double) boss.getEyeHeight();
        if (isAlreadyAimingAtPosition(stonewrathCenter.x, targetY, stonewrathCenter.z)) {
            return;
        }
        this.activeAimHandle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new PositionAim(new Vec3(stonewrathCenter.x, targetY, stonewrathCenter.z)),
            this.fastAimSettings,
            false,
            4,
            null
        );
    }

    private boolean isAlreadyAimingAtPosition(double x, double y, double z) {
        if (this.activeAimHandle == null || !this.activeAimHandle.isStateSecondary()) {
            return false;
        }
        RotationTarget target = this.activeAimHandle.getClientInterface();
        if (!(target instanceof PositionAim positionAim) || positionAim.getPosition() == null) {
            return false;
        }
        Vec3 pos = positionAim.getPosition();
        return pos.x == x && pos.y == y && pos.z == z;
    }

    private void handleKillerSpring(
        ArmorStand killerSpring,
        boolean vampireAbilityActive,
        boolean allowMovement,
        BloodfiendArenaPositioner positioner,
        String macroName
    ) {
        this.activeAimHandle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new PositionAim(VampireSlayerAutoImpelFeature.INSTANCE.collectPosition(killerSpring)),
            this.normalAimSettings,
            false,
            4,
            null
        );

        boolean canHitFromHere = VampireSlayerAutoImpelFeature.canAutoImpelFeature(
            VampireSlayerAutoImpelFeature.INSTANCE,
            MinecraftAccessor.getPlayer().getEyePosition(),
            killerSpring,
            0.0,
            4,
            null
        );
        if (canHitFromHere) {
            if (allowMovement) {
                positioner.stopMechanicWalk();
            }
            if (!vampireAbilityActive) {
                VampireSlayerAutoImpelFeature.INSTANCE.updateAutoImpelDetail();
            }
            return;
        }

        if (allowMovement) {
            Vec3 standSpot = positioner.resolveKillerSpringStandPos(killerSpring, macroName);
            if (standSpot != null) {
                positioner.walkToSpot(standSpot, 0.2, macroName);
            }
        }
    }

    public void engageWithBossSlot(LivingEntity target, FireVeilController.CombatSettings settings) {
        Integer customSlot = VampireSlayerFeature.INSTANCE.resolveLivingEntity(target);
        int weaponSlot = customSlot != null ? customSlot : SlayerMainFeature.INSTANCE.getKillingBossWeaponSlot().intValue() - 1;
        if (!HotbarSlotStack.INSTANCE.isCount(weaponSlot, "slayer-killingbossweapon")) {
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, weaponSlot, "slayer-killingbossweapon", null, 4, null);
        }
        FireVeilController.INSTANCE.updateFB(CombatTargetExtensions.asCombatTarget(target), settings);
    }

    public void tickBossFight(
        VampireSlayerAutoImpelFeature.Snapshot snapshot,
        int questTier,
        boolean vampireAbilityActive,
        boolean autoImpelExclusive,
        BloodfiendIchorTracker ichorTracker,
        Function1 ichorHandler,
        BloodfiendArenaPositioner positioner,
        BloodfiendSealSpotSolver sealSolver,
        BloodfiendMinionTracker minionTracker,
        Cache entityScoreCache,
        String macroName
    ) {
        LivingEntity boss = snapshot.getBoss();
        if (boss == null) {
            stopCombatAndPathIfRunning();
            ichorTracker.updateEnabled();
            positioner.stopMechanicWalk();
            releaseAim();
            return;
        }

        syncRotationMultiplier();
        boolean inStonewrath = snapshot.isInStonewrath();
        boolean spectralOrBat = snapshot.isInSpectral() || boss.getRootVehicle() instanceof Bat;
        if (!inStonewrath) {
            sealSolver.clearStonewrathIfEnded(positioner);
        }

        LivingEntity clotgoyle = minionTracker.findReachableClotgoyle(snapshot, entityScoreCache, this.meleeStrategy, macroName);
        ArmorStand killerSpring = snapshot.getKillerSpring();
        if (shouldRushLowHealthBoss(boss, snapshot, clotgoyle, questTier, ichorTracker, spectralOrBat)) {
            finishLowHealthBoss(boss, vampireAbilityActive, ichorTracker, positioner, macroName);
            return;
        }

        this.finishingLowHealthBoss = false;
        if (!tickManiaOrStonewrathPositioning(snapshot, questTier, inStonewrath, autoImpelExclusive, clotgoyle, killerSpring, ichorTracker, ichorHandler, positioner, sealSolver, macroName)) {
            return;
        }

        dispatchActiveMechanicAction(
            boss,
            snapshot,
            questTier,
            vampireAbilityActive,
            inStonewrath,
            spectralOrBat,
            clotgoyle,
            killerSpring,
            ichorTracker,
            positioner,
            sealSolver,
            minionTracker,
            entityScoreCache,
            macroName
        );
    }

    private boolean shouldRushLowHealthBoss(
        LivingEntity boss,
        VampireSlayerAutoImpelFeature.Snapshot snapshot,
        LivingEntity clotgoyle,
        int questTier,
        BloodfiendIchorTracker ichorTracker,
        boolean spectralOrBat
    ) {
        if (snapshot.isInMania() || snapshot.isInStonewrath() || spectralOrBat) {
            return false;
        }
        boolean hasPendingMechanic = clotgoyle != null
            || snapshot.getKillerSpring() != null
            || (questTier == 5 && ichorTracker.isEntry());
        return hasPendingMechanic
            && (double) boss.getHealth() <= MobHeadTextureUtil.resolveDistanceForEntityPrimary(boss) * 0.25;
    }

    private void finishLowHealthBoss(
        LivingEntity boss,
        boolean vampireAbilityActive,
        BloodfiendIchorTracker ichorTracker,
        BloodfiendArenaPositioner positioner,
        String macroName
    ) {
        if (!this.finishingLowHealthBoss) {
            this.finishingLowHealthBoss = true;
            double maxHp = MobHeadTextureUtil.resolveDistanceForEntityPrimary(boss);
            NebulaChatLogger.logText(macroName, "Boss is at " + boss.getHealth() + "/" + maxHp + " health, finishing it before other mechanics");
        }
        ichorTracker.updateEnabled();
        positioner.stopMechanicWalk();
        releaseAim();
        if (!vampireAbilityActive) {
            engageWithBossSlot(boss, this.walkingCombatSettings);
        }
    }

    private boolean tickManiaOrStonewrathPositioning(
        VampireSlayerAutoImpelFeature.Snapshot snapshot,
        int questTier,
        boolean inStonewrath,
        boolean autoImpelExclusive,
        LivingEntity clotgoyle,
        ArmorStand killerSpring,
        BloodfiendIchorTracker ichorTracker,
        Function1 ichorHandler,
        BloodfiendArenaPositioner positioner,
        BloodfiendSealSpotSolver sealSolver,
        String macroName
    ) {
        boolean urgentIchor = questTier == 5 && ichorTracker.isEntrySecondary();
        if (snapshot.isInMania() || inStonewrath || (!urgentIchor && (clotgoyle != null || killerSpring != null))) {
            ichorTracker.updateEnabled();
        }

        if (snapshot.isInMania()) {
            stopIfCurrentlyWalking();
            positioner.stopMechanicWalk();
            boolean useIchorHandler = !inStonewrath && questTier == 5 && ichorTracker.isEntry();
            VampireSlayerAutoImpelFeature.INSTANCE.canHandlerCallback(useIchorHandler ? ichorHandler : null);
            return !autoImpelExclusive;
        }

        if (inStonewrath && snapshot.getStonewrathLandingArea() != null) {
            stopIfCurrentlyWalking();
            sealSolver.updateSafePosition(snapshot, positioner, ichorTracker.getEntry(), macroName);
        }
        return true;
    }

    private void dispatchActiveMechanicAction(
        LivingEntity boss,
        VampireSlayerAutoImpelFeature.Snapshot snapshot,
        int questTier,
        boolean vampireAbilityActive,
        boolean inStonewrath,
        boolean spectralOrBat,
        LivingEntity clotgoyle,
        ArmorStand killerSpring,
        BloodfiendIchorTracker ichorTracker,
        BloodfiendArenaPositioner positioner,
        BloodfiendSealSpotSolver sealSolver,
        BloodfiendMinionTracker minionTracker,
        Cache entityScoreCache,
        String macroName
    ) {
        if (snapshot.isInMania() && questTier == 5 && ichorTracker.isEntry()) {
            FireVeilController.INSTANCE.stopIfRunning();
            aimAtEntity(boss, spectralOrBat, true);
            return;
        }

        boolean hasStonewrathArea = inStonewrath && snapshot.getStonewrathLandingArea() != null;
        boolean restrictedMovement = snapshot.isInMania() || hasStonewrathArea;
        boolean urgentIchor = questTier == 5 && ichorTracker.isEntrySecondary();
        if (urgentIchor && !snapshot.isInMania() && !inStonewrath && !spectralOrBat) {
            stopIfCurrentlyWalking();
            positioner.stopMechanicWalk();
        }

        if (questTier == 5 && (urgentIchor || (clotgoyle == null && killerSpring == null)) && ichorTracker.shouldEntry(boss, snapshot)) {
            handleIchorBreak(boss, urgentIchor, vampireAbilityActive, positioner, minionTracker, entityScoreCache);
            return;
        }
        if (!urgentIchor && clotgoyle != null) {
            handleClotgoyleEngagement(clotgoyle, restrictedMovement, vampireAbilityActive, positioner, sealSolver);
            return;
        }
        if (!urgentIchor && killerSpring != null) {
            if (restrictedMovement) {
                FireVeilController.INSTANCE.stopIfRunning();
            } else {
                stopCombatAndPathIfRunning();
            }
            handleKillerSpring(killerSpring, vampireAbilityActive, !restrictedMovement, positioner, macroName);
            return;
        }
        if (snapshot.isInMania()) {
            FireVeilController.INSTANCE.stopIfRunning();
            aimAtEntity(boss, spectralOrBat, true);
            return;
        }
        if (inStonewrath) {
            if (hasStonewrathArea) {
                FireVeilController.INSTANCE.stopIfRunning();
            } else {
                stopCombatAndPathIfRunning();
                sealSolver.updateSafePosition(snapshot, positioner, ichorTracker.getEntry(), macroName);
            }
            aimAtStonewrathBoss(boss, sealSolver.getStonewrathCenter());
            return;
        }
        if (spectralOrBat) {
            stopCombatAndPathIfRunning();
            positioner.stopMechanicWalk();
            aimAtEntity(boss, true, false);
            return;
        }

        positioner.stopMechanicWalk();
        releaseAim();
        if (!vampireAbilityActive) {
            LivingEntity retaliation = minionTracker.resolveRetaliationTarget(entityScoreCache);
            engageWithBossSlot(retaliation != null ? retaliation : boss, this.walkingCombatSettings);
        }
    }

    private void handleIchorBreak(
        LivingEntity boss,
        boolean urgentIchor,
        boolean vampireAbilityActive,
        BloodfiendArenaPositioner positioner,
        BloodfiendMinionTracker minionTracker,
        Cache entityScoreCache
    ) {
        positioner.clearActiveWalkRefOnly();
        LivingEntity target = boss;
        if (!urgentIchor) {
            LivingEntity retaliation = minionTracker.resolveRetaliationTarget(entityScoreCache);
            if (retaliation != null) {
                target = retaliation;
            }
        }

        if (!vampireAbilityActive) {
            releaseAim();
            FireVeilController.CombatSettings current = FireVeilController.INSTANCE.getEntry();
            if (current != null && !current.isNoWalking()) {
                FireVeilController.INSTANCE.stopTask();
            }
            engageWithBossSlot(target, this.stationaryCombatSettings);
        } else {
            FireVeilController.INSTANCE.stopIfRunning();
            aimAtEntity(target, false, false);
        }
    }

    private void handleClotgoyleEngagement(
        LivingEntity clotgoyle,
        boolean restrictedMovement,
        boolean vampireAbilityActive,
        BloodfiendArenaPositioner positioner,
        BloodfiendSealSpotSolver sealSolver
    ) {
        if (!restrictedMovement) {
            positioner.stopMechanicWalk();
        }
        releaseAim();
        sealSolver.clearIdleSafeSpotIfNoStonewrath();
        if (vampireAbilityActive) {
            FireVeilController.INSTANCE.stopIfRunning();
        } else {
            engageWithBossSlot(clotgoyle, restrictedMovement ? this.stationaryCombatSettings : this.walkingCombatSettings);
        }
    }
}
