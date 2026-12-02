package zip.nebula.client.feature.slayer;

import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.core.CombatPreset;
import zip.nebula.client.feature.combat.healing.HealingPolicy;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.feature.slayer.core.SlayerAreaRegistry;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.voidgloom.SlayerVoidgloomLaserTracker;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomBoss;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomGlyphCloakPlanner;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomGlyphController;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomLaserTracker;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomNukekubiTracker;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomSightTracker;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomSoulcryPlanner;
import zip.nebula.client.module.combat.SlayerModule;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.wardrobe.LoadoutSwapperTask;
import zip.nebula.client.skyblock.wardrobe.WardrobeSwapperTask;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.ServerTickClock;
import zip.nebula.client.util.world.TerrainClearanceAnalyzer;
import zip.nebula.client.util.world.WorldUtils;

public final class VoidgloomSlayerMacroFeature extends AbstractSlayerMacro implements FeatureBase {
    private static final double VOIDGLOOM_MINIBOSS_MAX_HP = 8000000.0;
    private static final String[] HIT_PHASE_OPTIONS = {
        "Melee Katana", "Terminator", "Terminator (Explosives)", "Keep distance (Requires Summons)"
    };
    private static final String[] TERMINATOR_CLICK_OPTIONS = {"Left", "Right", "Both"};
    private static final String[] BEACON_MODE_OPTIONS = {"Pathfind/AOTV", "Wither Cloak Ability"};

    public static final VoidgloomSlayerMacroFeature INSTANCE = new VoidgloomSlayerMacroFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(VoidgloomSlayerMacroFeature.class, "returnRouteSelector", "getReturnRouteSelector()I", 0),
        new PropertyReference1Impl(VoidgloomSlayerMacroFeature.class, "voidSepultureWarpUnlocked", "getVoidSepultureWarpUnlocked()Z", 0),
        new PropertyReference1Impl(VoidgloomSlayerMacroFeature.class, "useSummons", "getUseSummons()Z", 0),
        new PropertyReference1Impl(VoidgloomSlayerMacroFeature.class, "hitPhaseMode", "getHitPhaseMode()I", 0),
        new PropertyReference1Impl(VoidgloomSlayerMacroFeature.class, "terminatorClicks", "getTerminatorClicks()I", 0),
        new PropertyReference1Impl(VoidgloomSlayerMacroFeature.class, "keepCloserDistance", "getKeepCloserDistance()Z", 0),
        new PropertyReference1Impl(VoidgloomSlayerMacroFeature.class, "beaconMode", "getBeaconMode()I", 0),
        new PropertyReference1Impl(VoidgloomSlayerMacroFeature.class, "lowHealthBeaconSkipPercent", "getLowHealthBeaconSkipPercent()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(VoidgloomSlayerMacroFeature.class, "prioritizeBeaconOverPhaseSkip", "getPrioritizeBeaconOverPhaseSkip()Z", 0),
        new PropertyReference1Impl(VoidgloomSlayerMacroFeature.class, "lookAtNukekubiHeads", "getLookAtNukekubiHeads()Z", 0),
        new PropertyReference1Impl(VoidgloomSlayerMacroFeature.class, "useRagnarock", "getUseRagnarock()Z", 0)
    };
    public static final SettingCategory voidgloomSlayerMacroCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        SlayerModule.INSTANCE.getConfigManager(), "Voidgloom Slayer Macro", null, 2, null
    );
    public static final boolean enabled = true;
    @SuppressWarnings("unchecked")
    public static final List items = CollectionsKt.plus(
        (Collection) INSTANCE.getBaseEventSubscribers(),
        CollectionsKt.listOf(new Object[]{ServerTickClock.INSTANCE, VoidgloomSightTracker.INSTANCE})
    );
    public static final List<SpatialRegion> secondaryItems = CollectionsKt.listOf(new SpatialRegion[]{
        SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-565, 6, -324), new BlockPos(-581, 18, -289)),
        SpatialRegion.FACTORY.boxBetweenBlocks(new BlockPos(-581, 6, -289), new BlockPos(-598, 18, -313))
    });
    public static final String[] stateTokens = {
        "Automatic", "Zealot (Main Area)", "Zealot (Dragon's Nest)", "Zealot (Hideout)", "Zealot (Void Sepulture)"
    };

    public static final DropdownSetting returnRouteSelectorDelegate = SettingCategory.invokeWithDefaultsExtra(
        INSTANCE.getSettingCategory(),
        0,
        "Return Route",
        "Select the return route for the macro",
        stateTokens,
        VoidgloomSlayerMacroFeature::shouldMacroReadyExtended,
        null,
        32,
        null
    );
    public static final ToggleSetting voidSepultureWarpUnlockedSetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        false,
        "Void Sepulture Warp Unlocked",
        null,
        VoidgloomSlayerMacroFeature::shouldStateTokens,
        null,
        20,
        null
    );
    public static final ToggleSetting useSummonsSetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        true,
        "Use Summons",
        "Whether to use summons in the boss fight.",
        VoidgloomSlayerMacroFeature::shouldMacroReadyAlt,
        null,
        16,
        null
    );
    public static final DropdownSetting hitPhaseModeDelegate = SettingCategory.invokeWithDefaultsExtra(
        INSTANCE.getSettingCategory(),
        0,
        "Hit Phase Mode",
        "Options for Hit Phase mode to choose from.",
        HIT_PHASE_OPTIONS,
        VoidgloomSlayerMacroFeature::shouldMacroReadyCached,
        null,
        32,
        null
    );
    public static final DropdownSetting terminatorClicksDelegate = SettingCategory.invokeWithDefaultsExtra(
        INSTANCE.getSettingCategory(),
        2,
        "Terminator Clicks",
        "Which mouse buttons shoot the Terminator during the shield.",
        TERMINATOR_CLICK_OPTIONS,
        VoidgloomSlayerMacroFeature::shouldMacroReadyLatest,
        null,
        32,
        null
    );
    public static final ToggleSetting keepCloserDistanceSetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        false,
        "Keep Closer Distance",
        "Stays near the boss: no walking back to 9 blocks in shields, and the lasers are dodged nearer the boss. For players who can take its damage.",
        VoidgloomSlayerMacroFeature::shouldMacroReadyExtra,
        null,
        16,
        null
    );
    public static final DropdownSetting beaconModeDelegate = SettingCategory.invokeWithDefaultsExtra(
        INSTANCE.getSettingCategory(),
        0,
        "Beacon Mode",
        "Options for Beacon mode to choose from.",
        BEACON_MODE_OPTIONS,
        VoidgloomSlayerMacroFeature::shouldMacroReadyAuxiliary,
        null,
        32,
        null
    );
    public static final SliderSetting lowHealthBeaconSkipPercentSetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        10.0,
        "Low Health Beacon Skip",
        "Below this boss HP%, keep attacking and only go for a beacon when its fuse is about to run out.",
        0.0,
        100.0,
        0,
        null,
        VoidgloomSlayerMacroFeature::shouldMacroReadySecondary,
        null,
        320,
        null
    );
    public static final ToggleSetting prioritizeBeaconOverPhaseSkipSetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        false,
        "Prioritize Beacon over Phase Skip",
        "Go for beacons during the phase skip window (boss mounted, before its lasers) instead of waiting for it to end.",
        VoidgloomSlayerMacroFeature::shouldMacroReadyFallback,
        null,
        16,
        null
    );
    public static final ToggleSetting lookAtNukekubiHeadsSetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        false,
        "Look at Nukekubi Heads",
        "Clears your boss's Nukekubi heads by looking at them: early in each laser phase, and in other phases once 2 are alive or one has lived for 5 seconds.",
        VoidgloomSlayerMacroFeature::shouldMacroReady,
        null,
        16,
        null
    );
    public static final ToggleSetting useRagnarockSetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        false,
        "Use Ragnarock",
        "Casts the Ragnarock Axe at the start of a laser phase, so its Strength buff lasts through the damage phase after it.",
        VoidgloomSlayerMacroFeature::shouldMacroReadyPending,
        null,
        16,
        null
    );

    public static String TEXT = "";
    public static boolean active;

    public VoidgloomSlayerMacroFeature() {
        super(EnderMan.class);
    }

    private int getReturnRouteSelector() {
        return ((Number) returnRouteSelectorDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
    }

    private boolean getVoidSepultureWarpUnlocked() {
        return (Boolean) voidSepultureWarpUnlockedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public boolean getUseSummons() {
        return (Boolean) useSummonsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    public int getHitPhaseMode() {
        return ((Number) hitPhaseModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3])).intValue();
    }

    public int getTerminatorClicks() {
        return ((Number) terminatorClicksDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4])).intValue();
    }

    public boolean getKeepCloserDistance() {
        return (Boolean) keepCloserDistanceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    public int getBeaconMode() {
        return ((Number) beaconModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6])).intValue();
    }

    public Number getLowHealthBeaconSkipPercent() {
        return (Number) lowHealthBeaconSkipPercentSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    public boolean getPrioritizeBeaconOverPhaseSkip() {
        return (Boolean) prioritizeBeaconOverPhaseSkipSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
    }

    public boolean getLookAtNukekubiHeads() {
        return (Boolean) lookAtNukekubiHeadsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
    }

    public boolean getUseRagnarock() {
        return (Boolean) useRagnarockSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
    }

    public boolean isMacroReady() {
        int mode = this.getHitPhaseMode();
        return mode >= 1 && mode < 3;
    }

    public boolean isFinalDestination() {
        return SkyBlockMenuHelper.INSTANCE.resolveCountAltAlt(new String[]{"FINAL_DESTINATION"}) == 4;
    }

    private Double resolveBowEngagementDistance() {
        return switch (this.getHitPhaseMode()) {
            case 1 -> 3.5;
            case 2 -> 4.5;
            default -> null;
        };
    }

    @Override
    public SettingCategory getSettingCategory() {
        return voidgloomSlayerMacroCategory;
    }

    @Override
    public List getEventSubscribers() {
        return items;
    }

    @Override
    public boolean prefersMeleeCombat() {
        return enabled;
    }

    @Override
    public double getBossEngagementDistance() {
        Double bowDist = this.resolveBowEngagementDistance();
        return bowDist != null ? bowDist : super.getBossEngagementDistance();
    }

    @Override
    public double getBossRetreatDistance() {
        Double bowDist = this.resolveBowEngagementDistance();
        return bowDist != null ? bowDist + 4.0 : super.getBossRetreatDistance();
    }

    @Override
    public boolean allowsEarlyAbilityUse() {
        return false;
    }

    @Override
    public boolean canEngageSlayerCombat() {
        boolean subTaskActive = WardrobeSwapperTask.INSTANCE.isRunning()
            || LoadoutSwapperTask.INSTANCE.isRunning()
            || VoidgloomGlyphController.INSTANCE.isGlyphReady();
        return subTaskActive && super.canEngageSlayerCombat();
    }

    @Override
    public boolean isBusy() {
        if (!super.isBusy()) {
            return false;
        }
        if (this.getHitPhaseMode() == 3 && !this.getUseSummons()) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "The Keep distance hit phase mode needs Use Summons.");
            return false;
        }
        return true;
    }

    @Override
    public boolean isBossInAttackRange() {
        EnderMan boss = (EnderMan) this.getCurrentBossEntity();
        if (boss == null) {
            return false;
        }
        float yaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, boss.position(), null, 2, null).getYaw();
        boolean isMiniOrHighHp = VoidgloomBoss.INSTANCE.isMinibossEntity(boss)
            || MobHeadTextureUtil.resolveDistanceForEntityPrimary(boss) == VOIDGLOOM_MINIBOSS_MAX_HP;
        return isMiniOrHighHp
            && WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), boss.position()) <= 4.0
            && JumpTrajectorySimulator.invokeWithDefaults(JumpTrajectorySimulator.INSTANCE, yaw, 0.3, false, 0, 0.0, 0, null, 124, null);
    }

    @Override
    public Integer getActiveWeaponSlot() {
        return VoidgloomSummonController.INSTANCE.getCount();
    }

    @Override
    public int getSoulflowSlotIndex() {
        return VoidgloomGlyphController.INSTANCE.getCount();
    }

    @Override
    public CombatPreset getConfiguredReturnRoute() {
        int idx = this.getReturnRouteSelector();
        return idx == 0 ? null : SlayerAreaRegistry.INSTANCE.resolveCombatPresetForLabel(stateTokens[idx]);
    }

    @Override
    public CombatPreset getDefaultSlayerRoute() {
        String presetLabel = switch (TEXT) {
            case "Hideout" -> "Zealot (Hideout)";
            case "Void Sepulture" -> "Zealot (Void Sepulture)";
            case "Dragon's Nest" -> "Zealot (Dragon's Nest)";
            default -> "Zealot (Main Area)";
        };
        return SlayerAreaRegistry.INSTANCE.resolveCombatPresetForLabel(presetLabel);
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        if (this.getVoidSepultureWarpUnlocked() && this.getReturnRouteSelector() == ArraysKt.getLastIndex(stateTokens)) {
            return new WarpRoute(
                "Zealot_VoidSepulture",
                "sepulture",
                SkyBlockProfileTracker.Stage.THE_END,
                CollectionsKt.listOf(new WaitForPositionWaypoint(new BlockPos(-570, 6, -318), 2.0, DurationKt.toDuration(10, DurationUnit.SECONDS)))
            );
        }
        return super.getTargetLocation();
    }

    @Override
    public HealingPolicy getActiveRoute() {
        HealingPolicy basePolicy = super.getActiveRoute();
        return basePolicy != null ? VoidgloomSoulcryPlanner.INSTANCE.transformHealingPolicy(basePolicy) : null;
    }

    @Override
    public boolean shouldHoldSlayerPosition() {
        return !this.isMacroReady();
    }

    @Override
    public boolean isReadyForBossSwap() {
        return this.isFinalDestination() && this.isBossInAttackRange();
    }

    @Override
    public boolean isBossDirectlyAttackable() {
        EnderMan boss = (EnderMan) this.getCurrentBossEntity();
        VoidgloomBossTracker.UnknownOption bossPhase = VoidgloomBossTracker.INSTANCE.getCurrentUnknownOption();
        return (boss != null ? boss.getVehicle() : null) == null
            && bossPhase != VoidgloomBossTracker.UnknownOption.WINDOW
            && bossPhase != VoidgloomBossTracker.UnknownOption.BEAMS
            && !VoidgloomSummonController.INSTANCE.isSummonReady()
            && VoidgloomBossTracker.INSTANCE.getItemsSecondary().isEmpty();
    }

    @Override
    public boolean shouldTriggerSlayerFailsafe() {
        VoidgloomGlyphController.INSTANCE.updateWitherImpact();
        TEXT = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
        NebulaChatLogger.logText(this.getMacroName(), "Starting in " + TEXT);
        active = SlayerMainFeature.INSTANCE.getChangeSetup() == 0;
        return !active || this.validateHotbarEquipment();
    }

    @Override
    public void tickSlayerBossCombat() {
        if (!active) {
            active = true;
            if (!this.validateHotbarEquipment()) {
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.AUTOMATION);
                return;
            }
        }
        VoidgloomGlyphController.INSTANCE.updateVoidgloomGlyphAlt();
    }

    @Override
    public void performSlayerAttack() {
        if (VoidgloomSoulcryPlanner.INSTANCE.isReadyFallback()) {
            VoidgloomSummonController.INSTANCE.isSummonReadyExtra();
        }
        super.performSlayerAttack();
    }

    @Override
    public void onSlayerPhaseCleanup() {
        VoidgloomGlyphController.INSTANCE.updateVoidgloomGlyphSecondary();
    }

    @Override
    public void onSlayerBossTickEnd() {
        VoidgloomSummonController.INSTANCE.updateSlayerKillingmobsweapon();
        if (!this.isPreKillItemStep() && !WardrobeSwapperTask.INSTANCE.isRunning() && !LoadoutSwapperTask.INSTANCE.isRunning()) {
            VoidgloomGlyphController.INSTANCE.updateVoidgloomGlyph();
        }
    }

    @Override
    public void onFullPause() {
        super.onFullPause();
        VoidgloomGlyphController.INSTANCE.updateVoidgloomGlyphFallback();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        VoidgloomGlyphController.INSTANCE.updateVoidgloomGlyphFallback();
    }

    @Override
    public void resetSlayerBossState() {
        VoidgloomGlyphController.INSTANCE.updateVoidgloomGlyphFallback();
    }

    @Override
    public boolean isValidSlayerMob(LivingEntity livingEntity) {
        return this.canHandleEnderMan((EnderMan) livingEntity);
    }

    @Override
    public double scoreSlayerCandidate(LivingEntity livingEntity, List list) {
        return this.resolveAmount((EnderMan) livingEntity, list);
    }

    @Override
    public boolean shouldUseSupportItem(LivingEntity livingEntity) {
        return this.canHandleEnderManSecondary((EnderMan) livingEntity);
    }

    @SuppressWarnings("unchecked")
    public boolean canHandleEnderMan(EnderMan enderMan) {
        CombatPreset preset = this.resolveActiveSlayerRoute();
        Predicate<Entity> filter = preset != null ? preset.getAdditionalFilter() : null;
        if (filter == null || !filter.test(enderMan)) {
            return false;
        }
        for (SpatialRegion exclusion : secondaryItems) {
            if (exclusion.containsPoint(enderMan.position())) {
                return false;
            }
        }
        return true;
    }

    public boolean canHandleEnderManSecondary(EnderMan enderMan) {
        return super.shouldUseSupportItem(enderMan) && MobHeadTextureUtil.resolveDistanceForEntity(enderMan) != VOIDGLOOM_MINIBOSS_MAX_HP;
    }

    @SuppressWarnings("unchecked")
    public double resolveAmount(EnderMan enderMan, List list) {
        CombatPreset preset = this.resolveActiveSlayerRoute();
        Function1 costFn = preset != null ? preset.getAdditionalCost() : null;
        return costFn != null ? ((Number) costFn.invoke(enderMan)).doubleValue() : 0.0;
    }

    private boolean validateHotbarEquipment() {
        if (this.isMacroReady() && VoidgloomSummonController.INSTANCE.getItems() == null) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "The Terminator hit phase mode needs a Terminator or Juju Shortbow in your hotbar.");
            return false;
        }
        if (this.getHitPhaseMode() == 3 && VoidgloomSummonController.INSTANCE.getSecondaryItems() == null) {
            NebulaChatLogger.processTextSecondary(
                this.getMacroName(),
                "The Keep distance hit phase mode needs a Summoning Ring, Necromancer Sword or Reaper Scythe in your hotbar."
            );
            return false;
        }
        this.logOptionalHotbarWarnings();
        return true;
    }

    private void logOptionalHotbarWarnings() {
        if (this.getUseSummons() && VoidgloomSummonController.INSTANCE.getSecondaryItems() == null) {
            NebulaChatLogger.processTextPrimary(
                this.getMacroName(),
                "Use Summons is on, but there's no Summoning Ring, Necromancer Sword or Reaper Scythe in your hotbar. Fighting without summons."
            );
        }
        if (this.getBeaconMode() == 1 && VoidgloomSummonController.INSTANCE.getWitherCloak() == null) {
            NebulaChatLogger.processTextPrimary(
                this.getMacroName(),
                "Beacon Mode is Wither Cloak Ability, but there's no Wither Cloak Sword in your hotbar. Glyphs will be broken like in Pathfind/AOTV mode."
            );
        }
        if (this.getUseRagnarock() && VoidgloomSummonController.INSTANCE.getRagnarockAxe() == null) {
            NebulaChatLogger.processTextPrimary(this.getMacroName(), "Use Ragnarock is on, but there's no Ragnarock Axe in your hotbar. Fighting without it.");
        }
        if (SlayerQuestTracker.INSTANCE.getCount() != 1
            && !PathfindingEngine.INSTANCE.hasPathfindingEngineDirect()
            && !PathfindingEngine.INSTANCE.shouldPathfindingEngineNow()) {
            NebulaChatLogger.processTextPrimary(
                this.getMacroName(),
                "There's no Aspect of the Void or Aspect of the End in your hotbar. Glyphs will only be walked to."
            );
        }
    }

    @Subscribe
    public final void onPost(PacketProcessEvent.Post post) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return;
        }
        Packet<?> packet = post.getPacket();
        Entity entity = switch (packet) {
            case ClientboundMoveEntityPacket movePacket -> movePacket.hasPosition() ? movePacket.getEntity(level) : null;
            case ClientboundTeleportEntityPacket teleportPacket -> level.getEntity(teleportPacket.id());
            case ClientboundEntityPositionSyncPacket syncPacket -> level.getEntity(syncPacket.id());
            case null, default -> null;
        };
        if (entity != null) {
            VoidgloomBossTracker.INSTANCE.applyEntity(entity);
        }
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        VoidgloomGlyphCloakPlanner.INSTANCE.processEntry(render3DEvent);
        VoidgloomNukekubiTracker.INSTANCE.processEntry(render3DEvent);
        VoidgloomLaserTracker.INSTANCE.applyWorldRenderer(render3DEvent);
        SlayerVoidgloomLaserTracker.INSTANCE.setExtraEntry(render3DEvent);
    }

    @Subscribe
    public final void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
        VoidgloomSummonController.INSTANCE.setEntry(startUseItem);
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String trimmed = StringsKt.trim(receive.getMessage().getString()).toString();
        VoidgloomBossTracker.INSTANCE.applyLabel(trimmed);
        VoidgloomSummonController.INSTANCE.extractAltMatch(trimmed);
    }

    @Subscribe
    public final void onActionBarTitle(OverlayTitleEvent.ActionBarTitle actionBarTitle) {
        String cleanBar = StringsKt.trim(NebulaRuntime.parseTextSecondary(actionBarTitle.getText().getString())).toString();
        VoidgloomSummonController.INSTANCE.setAltTimestamp(cleanBar);
    }

    @Subscribe
    public final void onChanged(BlockUpdateEvent.Changed changed) {
        VoidgloomBossTracker.INSTANCE.executeNativeBlockPos(changed.getPos(), changed.getNewState());
        TerrainClearanceAnalyzer.INSTANCE.invalidateNear(changed.getPos());
    }

    private boolean isNotVoidgloomQuest() {
        SlayerBossType activeType = SlayerQuestTracker.INSTANCE.getRevenantHorror();
        return activeType != null && activeType != SlayerBossType.VoidgloomSeraph;
    }

    public static boolean shouldMacroReady() { return INSTANCE.isNotVoidgloomQuest(); }
    public static boolean shouldMacroReadySecondary() { return INSTANCE.isNotVoidgloomQuest(); }
    public static boolean shouldMacroReadyAlt() { return INSTANCE.isNotVoidgloomQuest(); }
    public static boolean shouldMacroReadyFallback() { return INSTANCE.isNotVoidgloomQuest(); }
    public static boolean shouldMacroReadyExtra() { return INSTANCE.isNotVoidgloomQuest(); }
    public static boolean shouldMacroReadyAuxiliary() { return INSTANCE.isNotVoidgloomQuest(); }
    public static boolean shouldMacroReadyExtended() { return INSTANCE.isNotVoidgloomQuest(); }
    public static boolean shouldMacroReadyPending() { return INSTANCE.isNotVoidgloomQuest(); }
    public static boolean shouldMacroReadyCached() { return INSTANCE.isNotVoidgloomQuest(); }
    public static boolean shouldMacroReadyLatest() { return INSTANCE.isNotVoidgloomQuest() || !INSTANCE.isMacroReady(); }
    public static boolean shouldStateTokens() { return INSTANCE.isNotVoidgloomQuest() || INSTANCE.getReturnRouteSelector() != ArraysKt.getLastIndex(stateTokens); }
}
