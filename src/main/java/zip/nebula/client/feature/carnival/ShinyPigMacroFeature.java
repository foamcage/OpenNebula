package zip.nebula.client.feature.carnival;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.misc.general.ShinyOrbBuyer;
import zip.nebula.client.feature.misc.general.ShinyPigCardWidget;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.CarnivalModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class ShinyPigMacroFeature extends SkyblockMacroBase implements FeatureBase {
    public static final ShinyPigMacroFeature INSTANCE = new ShinyPigMacroFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(ShinyPigMacroFeature.class, "showHud", "getShowHud()Z", 0),
        new PropertyReference1Impl(ShinyPigMacroFeature.class, "buyOrbs", "getBuyOrbs()Z", 0),
        new PropertyReference1Impl(ShinyPigMacroFeature.class, "orbAmount", "getOrbAmount()I", 0)
    };
    public static final Role REQUIRED_ROLE = Role.Beta;
    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null
    );
    public static final NamedSettingOption DEFAULT_HUB_ROUTE = new IslandRoute(
        "Default", SkyBlockProfileTracker.Stage.HUB, CollectionsKt.emptyList()
    );
    public static final AreaRequirement OVERLAY_HUD = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.HUB);
    public static final List EVENT_LISTENERS = CollectionsKt.plus(INSTANCE.getBaseEventSubscribers(), ShinyOrbBuyer.INSTANCE);
    public static final MacroStatsTracker.NamedEntry PIGS_CAUGHT_COUNTER = INSTANCE.getSessionStats().getText("Pigs Caught");
    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Show Stats HUD", null, null, null, 28, null
    );
    public static final List HUD_ELEMENTS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE, "Shiny Pig Stats", null, (Function0) ShinyPigMacroFeature::isOrbClaimingDisabled, null,
            ComposeBetaBadgeSlot.INSTANCE.getBetaBadgeContent(), 10, null
        )
    );
    public static final KeybindSetting toggleShinyPigMacroSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Shiny Pig Macro", null,
        (Function1) boolVal -> ShinyPigMacroFeature.onToggleKeyPressed((Boolean) boolVal), null, null, 52, null
    );
    public static final ToggleSetting buyOrbsSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Buy Shiny Orbs", "Buys Shiny Orbs from the Year of the Pig shop when you run out.", null, null, 24, null
    );
    public static final DropdownSetting orbAmountDelegate;
    public static PigMacroPhase currentPhase = PigMacroPhase.SEARCHING;
    public static Pig targetPig;
    public static ArmorStand targetOrbStand;
    public static Vec3 lastPigPos;
    public static Vec3 anchorPos;
    public static Vec3 failedPigPos;
    public static Vec3 cachedApproachPos;
    public static final Set<Integer> IGNORED_PIG_IDS = new LinkedHashSet<>();
    public static final CooldownTimer APPROACH_RECALC_COOLDOWN = new CooldownTimer(DurationKt.toDuration(300, DurationUnit.MILLISECONDS));
    public static final CooldownTimer CLAIM_TIMEOUT_COOLDOWN = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));
    public static Pair lastStuckCheck;
    public static int consecutivePathFailures;
    public static final MeleeCombatStrategy COMBAT_RUNNER = new MeleeCombatStrategy(new MeleeCombatStrategy.MeleeWeaponSettings(true, false));
    public static final AABB FOUNTAIN_EXCLUSION_BOX = AABB.encapsulatingFullBlocks(new BlockPos(-4, 68, -32), new BlockPos(4, 72, -24));
    public static final SpatialRegion.Box FOUNTAIN_EXCLUSION_REGION = new SpatialRegion.Box(FOUNTAIN_EXCLUSION_BOX);

    static {
        orbAmountDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE, 0, "Orb Amount", null, new String[]{"8", "16", "32", "64"},
            (Function0) ShinyPigMacroFeature::isHudHidden, null, 36, null
        );
    }

    public ShinyPigMacroFeature() {
        super("Shiny Pig Macro", CarnivalModule.INSTANCE, null, 0L, 12, null);
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public final boolean getBuyOrbs() {
        return (Boolean) buyOrbsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public final int getOrbAmount() {
        return ((Number) orbAmountDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
    }

    public final MacroStatsTracker.NamedEntry getPIGS_CAUGHT_COUNTER() {
        return PIGS_CAUGHT_COUNTER;
    }

    @Override
    public List getEventSubscribers() {
        return EVENT_LISTENERS;
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return OVERLAY_HUD;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleShinyPigMacroSetting;
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        return DEFAULT_HUB_ROUTE;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public Role getRequiredRole() {
        return REQUIRED_ROLE;
    }

    @Override
    public List getFeatureSettings() {
        return HUD_ELEMENTS;
    }

    @Override
    public void onFullPause() {
        ShinyOrbBuyer.INSTANCE.stop();
        this.resetTransientState();
    }

    @Override
    public void onDisable() {
        ShinyOrbBuyer.INSTANCE.stop();
        MovementController.OverrideClientInput.setOverridesDefault(
            MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 95, null
        );
        this.resetTransientState();
    }

    @Override
    public void onReturned() {
        IGNORED_PIG_IDS.clear();
        this.resetTransientState();
        APPROACH_RECALC_COOLDOWN.reset();
    }

    @Override
    public void onSchedulerBreakStart() {
        this.resetTransientState();
    }

    @Override
    public void clearRuntimeState() {
        this.selectShinyOrbSlot();
        this.resetTransientState();
    }

    @Override
    public void resetTransientState() {
        targetPig = null;
        targetOrbStand = null;
        lastPigPos = null;
        anchorPos = null;
        failedPigPos = null;
        cachedApproachPos = null;
        lastStuckCheck = null;
        CLAIM_TIMEOUT_COOLDOWN.reset();
        consecutivePathFailures = 0;
        this.transitionPhase(PigMacroPhase.SEARCHING);
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        FireVeilController.INSTANCE.stopIfRunning();
        RotationController.INSTANCE.stopTask();
    }

    @Override
    public boolean onEnable() {
        IGNORED_PIG_IDS.clear();
        this.resetTransientState();
        if (this.acquireNextPigTarget()) {
            return true;
        }
        Integer orbSlot = ShinyPigSteeringController.findShinyOrbHotbarSlot();
        if (orbSlot != null) {
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, orbSlot, false, null, 6, null);
            return true;
        }
        if (ShinyOrbBuyer.INSTANCE.startRestock()) {
            return true;
        }
        NebulaChatLogger.processTextSecondary(this.getMacroName(), "You need a Shiny Orb in your hotbar.");
        return false;
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        IGNORED_PIG_IDS.clear();
        this.resetTransientState();
    }

    @Subscribe(priority = -25)
    public final void onStart(ClientTickEvent.Start start) {
        this.enableMovementKeys();
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.HUB) {
            if (!RouteExecutor.INSTANCE.isRunning()) {
                MacroBase.returnBackAndContinueWithDefaults(this, null, null, null, 7, null);
            }
            return;
        }
        if (ShinyOrbBuyer.INSTANCE.isRunning()) {
            if (this.acquireNextPigTarget()) {
                ShinyOrbBuyer.INSTANCE.stop();
            }
            return;
        }
        if (this.checkStuckOrClaimTimeout()) {
            return;
        }
        if (!SkyBlockProfileTracker.INSTANCE.isSecondaryActive()
                || !CooldownTimer.hasElapsedWithDefaults(APPROACH_RECALC_COOLDOWN, false, 1, null)) {
            return;
        }

        switch (currentPhase) {
            case SEARCHING -> this.tickSearchingPhase();
            case CLICKING_SHINY_PIG -> this.tickClickingPigPhase();
            case CATCHING_SHINY_PIG -> this.tickCatchingPigPhase();
            case CLAIMING_SHINY_ORB -> this.tickClaimingOrbPhase();
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    private void tickSearchingPhase() {
        if (this.acquireNextPigTarget()) {
            return;
        }
        targetPig = ShinyPigSteeringController.findNearestUnclaimedPig();
        if (targetPig == null) {
            this.triggerAntistuckSwap("no available pigs nearby");
            return;
        }
        this.transitionPhase(PigMacroPhase.CLICKING_SHINY_PIG);
    }

    private void tickClickingPigPhase() {
        Pig pig = targetPig != null && targetPig.isAlive() && MobHeadTextureUtil.matchesEntityAlt(targetPig) ? targetPig : null;
        if (pig == null) {
            this.clearRuntimeState();
            return;
        }
        if (!this.verifyPigAvailableToClick(pig) || !this.selectShinyOrbSlot()) {
            return;
        }
        FireVeilController.INSTANCE.updateFB(
            CombatTargetExtensions.asCombatTarget(pig),
            new FireVeilController.CombatSettings(
                COMBAT_RUNNER,
                new RotationSettings(0.7, false, false, null, null, null, null, 126, null),
                CollectionsKt.listOf(FOUNTAIN_EXCLUSION_REGION),
                () -> ShinyPigMacroFeature.recordAnchorPos(pig),
                () -> ShinyPigMacroFeature.markPigIgnored(pig)
            )
        );
    }

    private void tickCatchingPigPhase() {
        Vec3 orbPos = this.getTargetOrbPosition();
        if (orbPos == null) {
            return;
        }
        Pig pig = targetPig != null && targetPig.isAlive() && MobHeadTextureUtil.matchesEntityAlt(targetPig)
            ? targetPig
            : ShinyPigSteeringController.findNearestClaimedPig(orbPos);
        if (pig == null) {
            return;
        }
        targetPig = pig;
        if (WorldUtils.horizontalDistance(pig.position(), orbPos) <= 0.75) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            return;
        }
        ShinyPigSteeringController.steerPigTowardOrb(pig, this.computePushDirection(pig, orbPos), FOUNTAIN_EXCLUSION_BOX);
    }

    private void tickClaimingOrbPhase() {
        ArmorStand orbStand = targetOrbStand != null && ShinyPigSteeringController.matchesOrbTexture(targetOrbStand)
            ? targetOrbStand
            : null;
        if (orbStand == null) {
            Vec3 searchOrigin = lastPigPos != null ? lastPigPos : MinecraftAccessor.getPlayer().position();
            orbStand = ShinyPigSteeringController.findNearestOrbStand(searchOrigin, false);
            if (orbStand == null) {
                return;
            }
            targetOrbStand = orbStand;
        }
        if (!Objects.equals(ShinyPigSteeringController.extractOrbPromptLabel(orbStand), "CLICK")) {
            return;
        }
        lastPigPos = orbStand.position();
        FireVeilController.INSTANCE.updateFB(
            CombatTargetExtensions.asCombatTarget(orbStand),
            new FireVeilController.CombatSettings(
                COMBAT_RUNNER,
                new RotationSettings(0.7, false, false, null, null, null, null, 126, null),
                CollectionsKt.listOf(FOUNTAIN_EXCLUSION_REGION),
                ShinyPigMacroFeature::recordPathFailure
            )
        );
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        ShinyPigSteeringController.renderHighlights(this, render3DEvent, this.getTargetOrbPosition());
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String text = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (Objects.equals(text, "Oink! Bring the pig back to the Shiny Orb!")) {
            this.handlePigCapturedChat();
        } else if (Objects.equals(text, "Oink! This pig has already been clicked by someone else!")) {
            if (targetPig != null) {
                IGNORED_PIG_IDS.add(targetPig.getId());
            }
            this.clearRuntimeState();
        } else if (Objects.equals(text, "You may only \"own\" up to 2 shiny pigs at once.")) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), text);
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
        } else if (Objects.equals(text, "Oink! Use a Shiny Orb from the Pig Shop to capture the shiny from this piggy!")) {
            this.handleMissingOrbChat();
        } else if (Objects.equals(text, "SHINY! The orb is charged! Click on it for loot!")) {
            targetPig = null;
            failedPigPos = null;
            cachedApproachPos = null;
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            APPROACH_RECALC_COOLDOWN.reset();
            CLAIM_TIMEOUT_COOLDOWN.reset();
            this.transitionPhase(PigMacroPhase.CLAIMING_SHINY_ORB);
        } else if (text.startsWith("SHINY! You received a Shiny Token") || text.startsWith("SHINY! You extracted Shiny Token")) {
            PIGS_CAUGHT_COUNTER.applyDistance(1.0);
            this.clearRuntimeState();
        } else if (text.startsWith("Your Shiny Orb and associated pig expired and disappeared.")) {
            this.clearRuntimeState();
        }
    }

    private void handlePigCapturedChat() {
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        FireVeilController.INSTANCE.stopIfRunning();
        if (anchorPos == null) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "Unable to get pending orb position!");
            return;
        }
        lastPigPos = anchorPos;
        anchorPos = null;
        failedPigPos = null;
        cachedApproachPos = null;
        APPROACH_RECALC_COOLDOWN.reset();
        this.transitionPhase(PigMacroPhase.CATCHING_SHINY_PIG);
    }

    private void handleMissingOrbChat() {
        Integer orbSlot = ShinyPigSteeringController.findShinyOrbHotbarSlot();
        if (orbSlot != null) {
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, orbSlot, false, null, 6, null);
            return;
        }
        FireVeilController.INSTANCE.stopIfRunning();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        targetPig = null;
        this.transitionPhase(PigMacroPhase.SEARCHING);
        if (!this.acquireNextPigTarget() && !ShinyOrbBuyer.INSTANCE.startRestock()) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
        }
    }

    private boolean acquireNextPigTarget() {
        Pig pig = findNearestPigWithDefaults(this, null, 1, null);
        if (pig == null) {
            return false;
        }
        ArmorStand orbStand = findNearestOrbWithDefaults(this, pig.position(), false, 2, null);
        if (orbStand == null) {
            return false;
        }
        targetPig = pig;
        targetOrbStand = orbStand;
        lastPigPos = orbStand.position();
        failedPigPos = null;
        this.transitionPhase(
            pig.position().distanceTo(orbStand.position()) <= 1.8
                ? PigMacroPhase.CLAIMING_SHINY_ORB
                : PigMacroPhase.CATCHING_SHINY_PIG
        );
        return true;
    }

    private boolean verifyPigAvailableToClick(Pig pig) {
        if (ShinyPigSteeringController.isOwnedOrUnclaimedPig(pig)) {
            return true;
        }
        IGNORED_PIG_IDS.add(pig.getId());
        this.clearRuntimeState();
        return false;
    }

    private boolean selectShinyOrbSlot() {
        if (Objects.equals(SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getSelectedItem()), "SHINY_ORB")) {
            return true;
        }
        Integer orbSlot = ShinyPigSteeringController.findShinyOrbHotbarSlot();
        if (orbSlot != null) {
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, orbSlot, false, null, 6, null);
            return false;
        }
        if (ShinyOrbBuyer.INSTANCE.startRestock()) {
            return false;
        }
        NebulaChatLogger.processTextSecondary(this.getMacroName(), "You ran out of Shiny Orbs in your hotbar.");
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
        return false;
    }

    private Vec3 computePushDirection(Pig pig, Vec3 orbPos) {
        if (cachedApproachPos == null || APPROACH_RECALC_COOLDOWN.hasElapsed(true)) {
            Vec3 computed = ShinyPigSteeringController.computeRoutePushVector(pig, orbPos);
            if (computed == null) {
                return null;
            }
            cachedApproachPos = computed;
        }
        return cachedApproachPos != null && cachedApproachPos.lengthSqr() > 0.01 ? cachedApproachPos : null;
    }

    private Vec3 getTargetOrbPosition() {
        if (targetOrbStand != null && ShinyPigSteeringController.matchesOrbTexture(targetOrbStand)) {
            lastPigPos = targetOrbStand.position();
            return lastPigPos;
        }
        Vec3 searchOrigin = lastPigPos;
        if (searchOrigin == null) {
            searchOrigin = anchorPos != null ? anchorPos : MinecraftAccessor.getPlayer().position();
        }
        ArmorStand foundStand = findNearestOrbWithDefaults(this, searchOrigin, false, 2, null);
        targetOrbStand = foundStand;
        if (foundStand != null) {
            lastPigPos = foundStand.position();
        }
        return lastPigPos;
    }

    private boolean checkStuckOrClaimTimeout() {
        if (currentPhase == PigMacroPhase.CLAIMING_SHINY_ORB) {
            if (!CooldownTimer.hasElapsedWithDefaults(CLAIM_TIMEOUT_COOLDOWN, false, 1, null)) {
                return false;
            }
            this.triggerAntistuckSwap("orb claim timed out");
            return true;
        }
        Pig catchingPig = currentPhase == PigMacroPhase.CATCHING_SHINY_PIG
                && targetPig != null
                && targetPig.isAlive()
                && MobHeadTextureUtil.matchesEntityAlt(targetPig)
            ? targetPig
            : null;
        if (ShinyPigSteeringController.checkCatchingStall(catchingPig, CLAIM_TIMEOUT_COOLDOWN)) {
            this.triggerAntistuckSwap("player and pig stayed still for 5 seconds");
            return true;
        }
        return false;
    }

    private void enableMovementKeys() {
        Boolean jumpOverride = FOUNTAIN_EXCLUSION_BOX.contains(MinecraftAccessor.getPlayer().position()) ? Boolean.TRUE : null;
        MovementController.OverrideClientInput.setOverridesDefault(
            MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, jumpOverride, null, 95, null
        );
    }

    private void transitionPhase(PigMacroPhase nextPhase) {
        if (currentPhase != nextPhase) {
            NebulaChatLogger.logText(this.getMacroName(), currentPhase + " -> " + nextPhase);
        }
        currentPhase = nextPhase;
    }

    private void triggerAntistuckSwap(String reason) {
        NebulaChatLogger.processTextPrimary(this.getMacroName(), "Antistuck triggered: " + reason + ", swapping lobby");
        consecutivePathFailures = 0;
        lastStuckCheck = null;
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        FireVeilController.INSTANCE.stopIfRunning();
        SkyblockMacroBase.swapLobbyWithDefaults(this, null, null, null, 7, null);
    }

    private void incrementPathFailureCount() {
        if (++consecutivePathFailures >= 20) {
            this.triggerAntistuckSwap("20 path failures");
        }
    }

    public final String getPhaseDisplayText() {
        return switch (currentPhase) {
            case SEARCHING -> "Searching for a Shiny Pig";
            case CLICKING_SHINY_PIG -> "Clicking Shiny Pig";
            case CATCHING_SHINY_PIG -> "Guiding pig to orb";
            case CLAIMING_SHINY_ORB -> "Claiming Shiny Orb";
            default -> throw new NoWhenBranchMatchedException();
        };
    }

    public static ArmorStand findNearestOrbWithDefaults(
        ShinyPigMacroFeature feature, Vec3 origin, boolean requireOwner, int mask, Object marker
    ) {
        if ((mask & 1) != 0) {
            origin = MinecraftAccessor.getPlayer().position();
        }
        if ((mask & 2) != 0) {
            requireOwner = true;
        }
        return ShinyPigSteeringController.findNearestOrbStand(origin, requireOwner);
    }

    public static Pig findNearestPigWithDefaults(ShinyPigMacroFeature feature, Vec3 origin, int mask, Object marker) {
        if ((mask & 1) != 0) {
            origin = MinecraftAccessor.getPlayer().position();
        }
        return ShinyPigSteeringController.findNearestClaimedPig(origin);
    }

    public static final boolean isHudHidden() {
        return !INSTANCE.getBuyOrbs();
    }

    public static final boolean isOrbClaimingDisabled() {
        return INSTANCE.getShowHud();
    }

    public static final Unit onToggleKeyPressed(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final void recordPathFailure() {
        INSTANCE.incrementPathFailureCount();
    }

    public static final void recordAnchorPos(Pig pig) {
        anchorPos = pig.position();
    }

    public static final void markPigIgnored(Pig pig) {
        IGNORED_PIG_IDS.add(pig.getId());
        FireVeilController.INSTANCE.stopIfRunning();
        targetPig = null;
        INSTANCE.transitionPhase(PigMacroPhase.SEARCHING);
        APPROACH_RECALC_COOLDOWN.reset();
        INSTANCE.incrementPathFailureCount();
    }

    public static final String extractStandDisplayName(ArmorStand armorStand) {
        return ShinyPigSteeringController.extractStandDisplayName(armorStand);
    }

    public static final boolean isCandidatePig(Pig pig) {
        return ShinyPigSteeringController.isCandidatePig(pig, IGNORED_PIG_IDS);
    }

    public static final boolean isShinyPigEntity(Pig pig) {
        return ShinyPigSteeringController.isShinyPigEntity(pig, IGNORED_PIG_IDS, FOUNTAIN_EXCLUSION_BOX);
    }

    public static final boolean matchesShinyOrbStand(boolean requireOwner, ArmorStand armorStand) {
        return ShinyPigSteeringController.matchesShinyOrbStand(requireOwner, armorStand);
    }

    public static final Unit onApproachFailed(Pig pig, String str) {
        INSTANCE.incrementPathFailureCount();
        targetPig = null;
        failedPigPos = pig.position();
        cachedApproachPos = null;
        return Unit.INSTANCE;
    }

    public static final boolean isValidApproachPoint(boolean closeToPig, Vec3 pushDir, Pig pig, Vec3 point) {
        return !FOUNTAIN_EXCLUSION_BOX.contains(point)
            && (closeToPig || (pushDir != null && ShinyPigSteeringController.isBehindPigTowardOrb(point, pig, pushDir)));
    }

    public static final boolean isRealPlayer(RemotePlayer remotePlayer) {
        return MobHeadTextureUtil.matchesPlayerPrimary(remotePlayer);
    }

    public enum PigMacroPhase {
        SEARCHING,
        CLICKING_SHINY_PIG,
        CATCHING_SHINY_PIG,
        CLAIMING_SHINY_ORB;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public static final class ComposeBetaBadgeSlot {
        public static final ComposeBetaBadgeSlot INSTANCE = new ComposeBetaBadgeSlot();
        public static Function2 betaBadgeContent = ComposableLambdaKt.composableLambdaInstance(
            -881015229,
            false,
            (Function2) (composer, number) -> ComposeBetaBadgeSlot.renderBetaBadge((Composer) composer, ((Number) number).intValue())
        );

        public static final Unit renderBetaBadge(Composer composer, int changed) {
            if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
                ShinyPigCardWidget.render(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        public final Function2 getBetaBadgeContent() {
            return betaBadgeContent;
        }
    }
}
