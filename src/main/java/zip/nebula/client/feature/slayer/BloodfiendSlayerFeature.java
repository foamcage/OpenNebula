package zip.nebula.client.feature.slayer;

import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.InputEvents.PlayerInteractionEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.ClientWorldEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.core.CombatPreset;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.rift.navigation.RiftDropSellerTask;
import zip.nebula.client.feature.rift.vampire.VampireSlayerAutoImpelFeature;
import zip.nebula.client.feature.rift.vampire.VampireSlayerFeature;
import zip.nebula.client.feature.slayer.bloodfiend.BloodfiendArenaPositioner;
import zip.nebula.client.feature.slayer.bloodfiend.BloodfiendCombatController;
import zip.nebula.client.feature.slayer.bloodfiend.BloodfiendIchorTracker;
import zip.nebula.client.feature.slayer.bloodfiend.BloodfiendMinionTracker;
import zip.nebula.client.feature.slayer.bloodfiend.BloodfiendSealSpotSolver;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.core.SlayerHazardDistanceMap;
import zip.nebula.client.feature.slayer.core.SlayerQuestStage;
import zip.nebula.client.feature.slayer.hud.BloodEffigyTracker;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.combat.SlayerModule;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.area.SkyblockRealm;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class BloodfiendSlayerFeature extends AbstractSlayerMacro {
    public static final BloodfiendSlayerFeature INSTANCE = new BloodfiendSlayerFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(BloodfiendSlayerFeature.class, "tierFiveWarning", "getTierFiveWarning()Lkotlin/Unit;", 0)
    };
    public static final Color color = BloodfiendSealSpotSolver.SAFE_ZONE_COLOR;
    public static final Color secondaryColor = BloodfiendSealSpotSolver.STONEWRATH_COLOR;
    public static final SettingCategory settingGroup = SlayerModule.INSTANCE
        .getConfigManager()
        .getOrCreateCategory("Bloodfiend Slayer Settings", BloodfiendSlayerFeature::shouldSlayerReady);
    public static final BannerSetting tierUnreliableSetting = FeatureBase.decoratorSettingWithDefaults(
        INSTANCE,
        "Tier V is unreliable",
        "Because of a Hypixel issue, tier V bosses can spawn Ichors that can't be broken. The macro can't clear those, so tier V fights may fail or end in a death. Run tier IV or lower for reliable runs.",
        BannerSetting.BannerLevel.WARNING,
        null,
        BloodfiendSlayerFeature::shouldSlayerReadyAlt,
        null,
        40,
        null
    );
    public static final boolean enabled = true;
    public static final Role requiredRole = Role.Beta;
    public static final SkyblockRealm overworld = SkyblockRealm.RIFT;
    public static final Void empty = null;
    public static final Void secondaryEmpty = null;
    public static final boolean secondaryEnabled = false;
    public static final boolean altEnabled = false;
    public static final AreaRequirement entry = new AreaRequirement(
        "Stillgore Ch\u00e2teau mainland",
        () -> canHandleBloodfiendSlayer(INSTANCE)
    );
    public static final BloodfiendOublietteTravel bloodfiendOublietteTravel = new BloodfiendOublietteTravel(
        () -> canHandleBloodfiendSlayer(INSTANCE)
    );
    public static final RiftDropSellerTask.Settings secondaryEntry = new RiftDropSellerTask.Settings(
        str -> resolveText((String) str)
    );
    public static final BloodfiendIchorTracker bloodfiendIchorTracker = new BloodfiendIchorTracker();
    public static final Function1 handler = vec -> bloodfiendIchorTracker.resolveLivingEntity((Vec3) vec);
    public static final SlayerHazardDistanceMap slayerHazardDistance = new SlayerHazardDistanceMap(0, 1, null);

    private static final BloodfiendArenaPositioner arenaPositioner = new BloodfiendArenaPositioner();
    private static final BloodfiendSealSpotSolver sealSpotSolver = new BloodfiendSealSpotSolver();
    private static final BloodfiendMinionTracker minionTracker = new BloodfiendMinionTracker(INSTANCE.getMacroName());
    private static final BloodfiendCombatController combatController = new BloodfiendCombatController(
        BloodfiendSlayerFeature::onCombatAttackSwing,
        BloodfiendSlayerFeature::onCombatPathFailed,
        BloodfiendSlayerFeature::onCombatEngagementFailed
    );

    public BloodfiendSlayerFeature() {
        super(LivingEntity.class);
    }

    public static boolean shouldSlayerReady() {
        return INSTANCE.hasRequiredRole();
    }

    public static boolean shouldSlayerReadyAlt() {
        SlayerBossType activeBoss = SlayerQuestTracker.INSTANCE.getRevenantHorror();
        return activeBoss != null && activeBoss != SlayerBossType.RiftstalkerBloodfiend;
    }

    public static boolean canHandleBloodfiendSlayer(BloodfiendSlayerFeature feature) {
        return feature.isInStillgoreMainland();
    }

    public static Unit resolveText(String errorMessage) {
        NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), errorMessage);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
        return Unit.INSTANCE;
    }

    private static void onCombatAttackSwing() {
        CombatTarget currentTarget = FireVeilController.INSTANCE.getFB();
        LivingEntity targetEntity = currentTarget != null ? currentTarget.getTargetEntity() : null;
        if (targetEntity != null) {
            new PlayerInteractionEvent.FallbackEntityAttack(targetEntity).postEvent();
            minionTracker.recordHitOnEntity(
                targetEntity,
                INSTANCE.getCurrentSlayerPhase() == AbstractSlayerMacro.Phase.FightBoss,
                INSTANCE.getMacroName()
            );
        }
    }

    private static void onCombatPathFailed() {
        CombatTarget currentTarget = FireVeilController.INSTANCE.getFB();
        LivingEntity targetEntity = currentTarget != null ? currentTarget.getTargetEntity() : null;
        if (targetEntity != null) {
            VampireSlayerAutoImpelFeature.Snapshot snapshot = VampireSlayerAutoImpelFeature.INSTANCE.getSnapshot();
            minionTracker.triggerVoidRetreatIfBossNearVoid(
                targetEntity,
                BloodfiendCombatController.isBossInSpecialMechanic(snapshot, targetEntity),
                bloodfiendIchorTracker,
                arenaPositioner,
                combatController::stopCombatAndPathIfRunning
            );
        }
        minionTracker.markCurrentTargetUnreachableIfClotgoyle(INSTANCE.getMacroName());
        minionTracker.clearRetaliationTarget();
        FireVeilController.INSTANCE.stopIfRunning();
    }

    private static void onCombatEngagementFailed() {
        minionTracker.markCurrentTargetUnreachableIfClotgoyle(INSTANCE.getMacroName());
        CombatTarget currentTarget = FireVeilController.INSTANCE.getFB();
        LivingEntity targetEntity = currentTarget != null ? currentTarget.getTargetEntity() : null;
        if (targetEntity != null) {
            INSTANCE.getEntityScoreCache().put(targetEntity, Unit.INSTANCE);
        }
        minionTracker.clearRetaliationTarget();
        FireVeilController.INSTANCE.stopIfRunning();
    }

    public final boolean isSlayerReady() {
        return MacroLifecycleManager.INSTANCE.getActiveMacro() == this;
    }

    public final boolean isSlayerReadySecondary() {
        return this.isSlayerReady()
            && !this.isPaused()
            && !this.isTravelling()
            && !SlayerMaddoxNavigator.INSTANCE.isRunning()
            && MinecraftAccessor.getInstance().gui.screen() == null
            && MinecraftAccessor.getInstance().gui.overlay() == null;
    }

    public BloodfiendOublietteTravel getBloodfiendOublietteTravel() {
        return bloodfiendOublietteTravel;
    }

    public Void getEmpty() {
        return empty;
    }

    public Void getSecondaryEmpty() {
        return secondaryEmpty;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return settingGroup;
    }

    @Override
    public Role getRequiredRole() {
        return requiredRole;
    }

    @Override
    public SkyblockRealm getSlayerDimension() {
        return overworld;
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return entry;
    }

    @Override
    public MacroTravelTask createReturnRoute() {
        return this.getBloodfiendOublietteTravel();
    }

    @Override
    public boolean prefersMeleeCombat() {
        return enabled;
    }

    @Override
    public boolean isBossInAttackRange() {
        return secondaryEnabled;
    }

    @Override
    public boolean requiresSpecialBossPrep() {
        return altEnabled;
    }

    @Override
    public CombatPreset getConfiguredReturnRoute() {
        this.getSecondaryEmpty();
        return null;
    }

    @Override
    public CombatPreset getDefaultSlayerRoute() {
        this.getEmpty();
        return null;
    }

    @Override
    public int getSlayerHealSlot(LivingEntity entity) {
        Integer vampireSlot = VampireSlayerFeature.INSTANCE.resolveLivingEntity(entity);
        return vampireSlot != null ? vampireSlot : super.getSlayerHealSlot(entity);
    }

    @Override
    public double scoreSlayerCandidate(LivingEntity candidate, List list) {
        return SlayerQuestTracker.INSTANCE.getCountSecondary() < 80
            ? 0.0
            : slayerHazardDistance.resolveAmount(candidate.position());
    }

    @Override
    public boolean isValidSlayerMob(LivingEntity candidate) {
        return arenaPositioner.isValidBloodfiendMob(candidate);
    }

    @Override
    public boolean shouldTriggerSlayerFailsafe() {
        int tier = SlayerQuestTracker.INSTANCE.getCount();
        if (SlayerQuestTracker.INSTANCE.getRevenantHorror() != SlayerBossType.RiftstalkerBloodfiend || tier < 1 || tier > 5) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "Start a Riftstalker Bloodfiend quest of tier I-V first.");
            return false;
        }
        BloodEffigyTracker.INSTANCE.clearState();
        arenaPositioner.clearWorldCaches(slayerHazardDistance);
        return combatController.validateQuestHotbar(tier, this.getMacroName());
    }

    @Override
    public void onReturned() {
        if (!isInStillgoreMainland()) {
            MacroBase.returnBackAndContinueWithDefaults(this, null, null, null, 7, null);
        } else if (!combatController.validateQuestHotbar(SlayerQuestTracker.INSTANCE.getCount(), this.getMacroName())) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
        } else {
            super.onReturned();
        }
    }

    private boolean isInStillgoreMainland() {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_RIFT) {
            return false;
        }
        String area = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
        String[] mainlandNames = new String[]{"Stillgore Ch\u00e2teau", "Stillgore Chteau"};
        return NebulaRuntime.isPayloadAlt(area, (Object[]) mainlandNames)
            && MinecraftAccessor.getPlayer().position().distanceTo(new Vec3(166.0, 75.0, 84.0)) >= 5.0;
    }

    @Override
    public boolean onDeath() {
        this.getBloodfiendOublietteTravel().updateCooldownTimer();
        return super.onDeath();
    }

    @Override
    public void onFullPause() {
        VampireSlayerAutoImpelFeature.INSTANCE.updateAutoImpelLocal();
        VampireSlayerFeature.INSTANCE.updateVampireSlayerSafe();
        this.resetSlayerBossState();
        this.clearEncounterState();
        super.onFullPause();
    }

    @Override
    public void onDisable() {
        VampireSlayerAutoImpelFeature.INSTANCE.updateAutoImpelLocal();
        VampireSlayerFeature.INSTANCE.updateVampireSlayerSafe();
        this.resetSlayerBossState();
        this.clearEncounterState();
        super.onDisable();
    }

    @Override
    public void resetSlayerBossState() {
        RiftDropSellerTask.INSTANCE.stopIfRunning();
        BloodEffigyTracker.INSTANCE.updateEntry();
        combatController.resetBossCombatState();
        arenaPositioner.resetBossPositioning();
        sealSpotSolver.resetBossState();
        minionTracker.resetBossState();
        InputController.INSTANCE.releaseMovementKeys();
        InputController.INSTANCE.resetKey(MinecraftAccessor.getInstance().options.keyAttack);
    }

    private void clearEncounterState() {
        bloodfiendIchorTracker.clearState();
        sealSpotSolver.clearSeals();
        minionTracker.clearClotgoyleCooldowns();
    }

    @Override
    public void scanSlayerEntities() {
        if (prepareMobFarmingTick()) {
            super.scanSlayerEntities();
        }
    }

    @Override
    public void performSlayerAttack() {
        if (prepareMobFarmingTick()) {
            super.performSlayerAttack();
        }
    }

    private boolean prepareMobFarmingTick() {
        if (SlayerMaddoxNavigator.INSTANCE.isRunning()
            || RiftDropSellerTask.INSTANCE.isRunning()
            || MinecraftAccessor.getInstance().gui.screen() != null
            || MinecraftAccessor.getInstance().gui.overlay() != null) {
            BloodEffigyTracker.INSTANCE.updateEntry();
            combatController.stopCombatAndPathIfRunning();
            return false;
        }
        if (VampireSlayerFeature.INSTANCE.isCurrentActive() || VampireSlayerAutoImpelFeature.INSTANCE.isCachedActive()) {
            BloodEffigyTracker.INSTANCE.updateEntry();
            return false;
        }
        if (!combatController.ensureRiftWeaponsOrError(this, this.getMacroName())) {
            return false;
        }
        if (SlayerQuestTracker.INSTANCE.getUiState() != SlayerQuestStage.Started
            || SlayerBossEntityTracker.INSTANCE.getLivingEntity() != null) {
            BloodEffigyTracker.INSTANCE.updateEntry();
            return true;
        }
        if (SkyBlockMenuHelper.INSTANCE.isMenuReadySecondary()) {
            this.clearRuntimeState();
            RiftDropSellerTask.INSTANCE.handleResult(Unit.INSTANCE, secondaryEntry);
            return false;
        }

        LivingEntity retaliationTarget = minionTracker.resolveRetaliationTarget(this.getEntityScoreCache());
        if (retaliationTarget != null) {
            engageRetaliationDuringFarming(retaliationTarget);
            return false;
        }
        return !BloodEffigyTracker.INSTANCE.isEffigyReady();
    }

    private void engageRetaliationDuringFarming(LivingEntity retaliationTarget) {
        BloodEffigyTracker.INSTANCE.updateEntry();
        this.setCurrentBossEntity(retaliationTarget);
        int slot = this.getSlayerHealSlot(retaliationTarget);
        if (!HotbarSlotStack.INSTANCE.isCount(slot, "slayer-killingmobsweapon")) {
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, slot, "slayer-killingmobsweapon", null, 4, null);
        }
        combatController.syncRotationMultiplier();
        FireVeilController.INSTANCE.updateFB(
            CombatTargetExtensions.asCombatTarget(retaliationTarget),
            combatController.getWalkingCombatSettings()
        );
    }

    @Override
    public void tickSlayerBossCombat() {
        VampireSlayerAutoImpelFeature.Snapshot snapshot = VampireSlayerAutoImpelFeature.INSTANCE.getSnapshot();
        int questTier = SlayerQuestTracker.INSTANCE.getCount();
        if (questTier == 5 && snapshot.getBoss() != null) {
            bloodfiendIchorTracker.setLivingEntity(snapshot.getBoss());
        }

        if (isCombatBlockedByUiOrMaddox()) {
            pauseBossCombatWhileBusy();
            return;
        }

        boolean vampireAbilityActive = VampireSlayerFeature.INSTANCE.isCurrentActive();
        boolean autoImpelExclusive = VampireSlayerAutoImpelFeature.INSTANCE.isCachedActive() && !vampireAbilityActive;
        if (autoImpelExclusive && handleExclusiveAutoImpel(snapshot)) {
            return;
        }
        if (!autoImpelExclusive && !vampireAbilityActive && !combatController.ensureRiftWeaponsOrError(this, this.getMacroName())) {
            return;
        }
        if (!autoImpelExclusive && tickBossVoidRetreat(snapshot)) {
            return;
        }

        combatController.tickBossFight(
            snapshot, questTier, vampireAbilityActive, autoImpelExclusive,
            bloodfiendIchorTracker, handler, arenaPositioner, sealSpotSolver,
            minionTracker, this.getEntityScoreCache(), this.getMacroName()
        );
    }

    private boolean handleExclusiveAutoImpel(VampireSlayerAutoImpelFeature.Snapshot snapshot) {
        arenaPositioner.clearActiveWalkRefOnly();
        combatController.clearAimHandleRefOnly();
        return !snapshot.isInMania();
    }

    private boolean tickBossVoidRetreat(VampireSlayerAutoImpelFeature.Snapshot snapshot) {
        LivingEntity boss = snapshot.getBoss();
        boolean bossInSpecial = boss != null && BloodfiendCombatController.isBossInSpecialMechanic(snapshot, boss);
        return minionTracker.tickVoidRetreat(
            snapshot,
            bossInSpecial,
            combatController::stopCombatAndPathIfRunning,
            combatController::releaseAim
        );
    }

    private boolean isCombatBlockedByUiOrMaddox() {
        return SlayerMaddoxNavigator.INSTANCE.isRunning()
            || MinecraftAccessor.getInstance().gui.screen() != null
            || MinecraftAccessor.getInstance().gui.overlay() != null;
    }

    private void pauseBossCombatWhileBusy() {
        combatController.stopCombatAndPathIfRunning();
        bloodfiendIchorTracker.updateEnabled();
        minionTracker.stopVoidRetreatPathIfPresent();
        arenaPositioner.stopMechanicWalk();
        combatController.releaseAim();
    }

    @Subscribe
    public final void onLeave(ClientWorldEvent.Leave leave) {
        leave.cancel();
    }

    @Subscribe
    public final void onEntityAttack(PlayerInteractionEvent.EntityAttack entityAttack) {
        this.clearEncounterState();
    }

    @Subscribe
    public final void onSecondaryVariant(PlayerInteractionEvent.SecondaryVariant secondaryVariant) {
        this.clearEncounterState();
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        VampireSlayerAutoImpelFeature.INSTANCE.updateAutoImpelLocal();
        VampireSlayerFeature.INSTANCE.updateVampireSlayerSafe();
        this.clearEncounterState();
        arenaPositioner.clearWorldCaches(slayerHazardDistance);
        BloodEffigyTracker.INSTANCE.clearState();
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        bloodfiendIchorTracker.processEntry(render3DEvent);
        sealSpotSolver.renderActiveCircle(render3DEvent, arenaPositioner);
    }

    @Subscribe
    public final void onPost(PacketProcessEvent.Post post) {
        Packet packet = post.getPacket();
        if (!(packet instanceof ClientboundHurtAnimationPacket hurtPacket) || !canTrackAttackerRetaliation()) {
            return;
        }
        minionTracker.handleHurtPacket(hurtPacket, this.getEntityScoreCache());
    }

    private boolean canTrackAttackerRetaliation() {
        AbstractSlayerMacro.Phase phase = this.getCurrentSlayerPhase();
        return !this.isPaused()
            && !SlayerMaddoxNavigator.INSTANCE.isRunning()
            && !RiftDropSellerTask.INSTANCE.isRunning()
            && MinecraftAccessor.getInstance().gui.screen() == null
            && MinecraftAccessor.getInstance().gui.overlay() == null
            && (phase == AbstractSlayerMacro.Phase.LookingForMobs
                || phase == AbstractSlayerMacro.Phase.SpawnBoss
                || phase == AbstractSlayerMacro.Phase.FightBoss);
    }
}
