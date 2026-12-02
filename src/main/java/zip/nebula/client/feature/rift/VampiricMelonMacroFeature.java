package zip.nebula.client.feature.rift;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.ClientWorldEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.rift.navigation.RiftDropSellerTask;
import zip.nebula.client.feature.rift.navigation.RiftReturnAction;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
import zip.nebula.client.feature.rift.vampire.VampiricMelonHudOverlay;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class VampiricMelonMacroFeature extends SkyblockMacroBase implements FeatureBase {
    public static final VampiricMelonMacroFeature INSTANCE = new VampiricMelonMacroFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(VampiricMelonMacroFeature.class, "showHud", "getShowHud()Z", 0)
    };
    public static final Role role = Role.Alpha;
    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(),
        INSTANCE.getMacroName(),
        null,
        2,
        null
    );
    public static final KeybindSetting toggleVampiricMelonMacroSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Toggle Vampiric Melon Macro",
        null,
        (Function1) boolVal -> VampiricMelonMacroFeature.handleMelonMacro(((Boolean) boolVal).booleanValue()),
        null,
        null,
        52,
        null
    );
    public static final MacroStatsTracker.NamedEntry collectedStat = INSTANCE.getSessionStats().getText("Collected");
    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        true,
        "Show Stats HUD",
        null,
        null,
        null,
        28,
        null
    );
    public static final List ITEMS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE,
            "Vampiric Melon Stats",
            null,
            (Function0) VampiricMelonMacroFeature::shouldMelonMacroSafe,
            null,
            VampiricMelonHudSingletons.INSTANCE.getComposableContent(),
            10,
            null
        )
    );
    public static final RiftDropSellerTask.Settings livingEntityFilter = new RiftDropSellerTask.Settings(
        (Function1) str -> VampiricMelonMacroFeature.handleText((String) str)
    );
    public static final AreaRequirement component = new AreaRequirement(
        "Stillgore Ch\u00e2teau mainland",
        (Function0) () -> VampiricMelonMacroFeature.canVampiricMelonMacroFeature(INSTANCE)
    );
    public static final MeleeCombatStrategy combatHelper = new MeleeCombatStrategy(
        new MeleeCombatStrategy.MeleeWeaponSettings(2.0)
    );
    public static final List ACTIVE_ITEMS;
    public static final Cache lookupCache = Caffeine.newBuilder().expireAfterWrite(Duration.ofSeconds(10L)).build();
    private static final Direction[] HORIZONTAL_DIRECTIONS = new Direction[]{
        Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST
    };
    public static LivingEntity livingEntity;
    public static MacroState macroState = MacroState.Start;

    static {
        ACTIVE_ITEMS = CollectionsKt.listOf(new String[]{"Thrall", "Fledgling"});
    }

    public VampiricMelonMacroFeature() {
        super("Vampiric Melon Macro", RiftModule.INSTANCE, null, 0L, 12, null);
    }

    public final MacroStatsTracker.NamedEntry getCollectedStat() {
        return collectedStat;
    }

    public final boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleVampiricMelonMacroSetting;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public Role getRequiredRole() {
        return role;
    }

    @Override
    public List getFeatureSettings() {
        return ITEMS;
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return component;
    }

    @Override
    public boolean isBusy() {
        return NebulaClient.INSTANCE.hasRole(Role.Alpha);
    }

    @Override
    public MacroTravelTask createReturnRoute() {
        return this.getRiftTravelHelper();
    }

    public RiftReturnAction getRiftTravelHelper() {
        return new RiftReturnAction(
            RiftWarpDestination.THE_PRINCE,
            "Stillgore Ch\u00e2teau mainland",
            (Function0) () -> VampiricMelonMacroFeature.canVampiricMelonMacroFeature(this)
        );
    }

    @Override
    public boolean onEnable() {
        this.resetTransientState();
        return true;
    }

    @Override
    public void onDisable() {
        this.resetTransientState();
    }

    @Override
    public void onFullPause() {
        this.clearRuntimeState();
    }

    @Override
    public boolean onFailsafeResume() {
        this.resetTransientState();
        return true;
    }

    @Override
    public void onSchedulerBreakStart() {
        this.resetTransientState();
    }

    @Override
    public void resetTransientState() {
        this.clearRuntimeState();
        lookupCache.invalidateAll();
        this.handleMacroState(MacroState.Start);
    }

    @Override
    public void clearRuntimeState() {
        RiftDropSellerTask.INSTANCE.stopIfRunning();
        livingEntity = null;
        FireVeilController.INSTANCE.stopTask();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopTask();
        InputController.INSTANCE.releaseAllInputs();
    }

    public final String getText() {
        if (RiftDropSellerTask.INSTANCE.isRunning()) {
            return RiftDropSellerTask.INSTANCE.getText();
        }
        return switch (macroState) {
            case Start -> "Starting";
            case Farming -> "Killing Thralls";
            default -> throw new NoWhenBranchMatchedException();
        };
    }

    public static final Unit handleMelonMacro(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final Unit handleText(String str) {
        NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), str);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
        return Unit.INSTANCE;
    }

    public static final void updateMelonMacro() {
        livingEntity = null;
        FireVeilController.INSTANCE.stopTask();
    }

    public static final void updateMelonMacroNow() {
        if (livingEntity != null) {
            lookupCache.put(livingEntity, Unit.INSTANCE);
        }
        livingEntity = null;
        FireVeilController.INSTANCE.stopTask();
    }

    public static final void updateMelonMacroSafe() {
        collectedStat.applyDistance(1.0);
        updateMelonMacroNow();
    }

    public static final boolean shouldMelonMacroSafe() {
        return INSTANCE.getShowHud();
    }

    public static final boolean canVampiricMelonMacroFeature(VampiricMelonMacroFeature feature) {
        return feature.shouldMelonMacro();
    }

    public static boolean canVampiricMelonMacroFeature(
        VampiricMelonMacroFeature feature,
        LivingEntity candidate,
        int maxRange,
        int mask,
        Object marker
    ) {
        int resolvedRange = (mask & 2) != 0 ? 10 : maxRange;
        return feature.canLivingEntity(candidate, resolvedRange);
    }

    public static double resolveVampiricMelonMacroFeature(
        VampiricMelonMacroFeature feature,
        LivingEntity candidate,
        boolean includeYawCost,
        int mask,
        Object marker
    ) {
        boolean useYawCost = (mask & 2) != 0 || includeYawCost;
        return feature.resolveLivingEntity(candidate, useYawCost);
    }

    public static final boolean canLivingEntity(LivingEntity candidate) {
        return !(candidate instanceof ArmorStand)
            && !(candidate instanceof LocalPlayer)
            && !MobHeadTextureUtil.matchesEntityPrimaryAlt(candidate)
            && !candidate.isInvisible()
            && candidate.tickCount >= 10
            && lookupCache.getIfPresent(candidate) == null
            && candidate.distanceTo(MinecraftAccessor.getPlayer()) <= 64.0F;
    }

    public static final boolean canLivingEntityNow(LivingEntity candidate) {
        return !canVampiricMelonMacroFeature(INSTANCE, candidate, 0, 2, null);
    }

    public static final boolean hasLivingEntityNow(LivingEntity candidate) {
        String standName = resolveArmorStandCustomName(candidate);
        String entityName = NebulaRuntime.parseTextSecondary(candidate.getName().getString());
        for (Object item : ACTIVE_ITEMS) {
            String keyword = (String) item;
            if ((standName != null && standName.contains(keyword)) || entityName.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private static String resolveArmorStandCustomName(LivingEntity candidate) {
        ArmorStand armorStand = MobHeadTextureUtil.resolveArmorStandForEntity(candidate);
        if (armorStand == null) {
            return null;
        }
        Component customName = armorStand.getCustomName();
        if (customName == null) {
            return null;
        }
        String rawName = customName.getString();
        return rawName != null ? NebulaRuntime.parseTextSecondary(rawName) : null;
    }

    @Subscribe
    public final void onLeave(ClientWorldEvent.Leave leave) {
        if (MacroLifecycleManager.INSTANCE.getActiveMacro() == this) {
            leave.cancel();
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (RiftDropSellerTask.INSTANCE.isRunning()) {
            return;
        }
        if (SkyBlockMenuHelper.INSTANCE.isMenuReadySecondary() && macroState == MacroState.Farming) {
            if (MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity)) {
                this.clearRuntimeState();
                RiftDropSellerTask.INSTANCE.handleResult(Unit.INSTANCE, livingEntityFilter);
            }
            return;
        }
        switch (macroState) {
            case Start -> this.updateMelonMacroDirect();
            case Farming -> this.updateMelonMacroFast();
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    private void updateMelonMacroDirect() {
        if (!this.isMelonMacro()) {
            this.returnOrStop("Not in Stillgore Ch\u00e2teau.");
            return;
        }
        if (!this.shouldMelonMacroNow()) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
        }
    }

    private void updateMelonMacroFast() {
        if (!this.shouldMelonMacroDirect()) {
            return;
        }
        WalkSettings walkSettings = new WalkSettings(
            null, false, null, false, true, false, null, null, false, 0.0, null, 2031, null
        );
        PathfindingEngine.Settings pathSettings = new PathfindingEngine.Settings(
            null, null, null, 0.0, null, null, 0.0, false, 0L, walkSettings,
            null, null, null, null, null, null, false, 130559, null
        );
        RotationSettings rotationSettings = new RotationSettings(0.0, true, false, null, null, null, null, 125, null);
        FireVeilController.CombatSettings combatSettings = new FireVeilController.CombatSettings(
            combatHelper,
            rotationSettings,
            pathSettings,
            VampiricMelonMacroFeature::updateMelonMacroSafe,
            VampiricMelonMacroFeature::updateMelonMacro,
            VampiricMelonMacroFeature::updateMelonMacroNow
        );
        FireVeilController.INSTANCE.updateFB(CombatTargetExtensions.asCombatTarget(livingEntity), combatSettings);
    }

    private boolean shouldMelonMacroDirect() {
        LivingEntity bestOther = this.findBestOtherCandidate();
        if (this.shouldSwitchCurrentTarget(bestOther)) {
            livingEntity = bestOther;
            FireVeilController.INSTANCE.stopTask();
        }
        if (MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity)) {
            if (livingEntity != null) {
                lookupCache.put(livingEntity, Unit.INSTANCE);
            }
            if (bestOther == null) {
                FireVeilController.INSTANCE.stopIfRunning();
                return false;
            }
            livingEntity = bestOther;
        }
        return !MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity);
    }

    private LivingEntity findBestOtherCandidate() {
        List candidates = this.collectItems();
        LivingEntity best = null;
        double bestScore = Double.POSITIVE_INFINITY;
        for (Object item : candidates) {
            LivingEntity candidate = (LivingEntity) item;
            if (Objects.equals(candidate, livingEntity)) {
                continue;
            }
            double score = resolveVampiricMelonMacroFeature(INSTANCE, candidate, false, 2, null);
            if (best == null || Double.compare(bestScore, score) > 0) {
                best = candidate;
                bestScore = score;
            }
        }
        return best;
    }

    private boolean shouldSwitchCurrentTarget(LivingEntity alternative) {
        if (alternative == null || livingEntity == null || MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity)) {
            return false;
        }
        if ((double) MinecraftAccessor.getPlayer().distanceTo(livingEntity) <= 4.0) {
            return false;
        }
        return this.resolveLivingEntity(alternative, false) + 20.0 < this.resolveLivingEntity(livingEntity, false);
    }

    private List collectItems() {
        Sequence sequence = MobHeadTextureUtil.getSequence();
        Sequence filtered = SequencesKt.filter(sequence, LivingEntityFilter.INSTANCE);
        filtered = SequencesKt.filter(filtered, entity -> canLivingEntity((LivingEntity) entity));
        filtered = SequencesKt.filter(filtered, entity -> hasLivingEntityNow((LivingEntity) entity));
        filtered = SequencesKt.filter(filtered, entity -> canLivingEntityNow((LivingEntity) entity));
        return SequencesKt.toList(filtered);
    }

    private double resolveLivingEntity(LivingEntity candidate, boolean includeYawCost) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Vec3 playerPos = player.position();
        double horizDist = WorldUtils.horizontalDistance(candidate.position(), playerPos);
        double dy = Math.abs(candidate.getY() - playerPos.y);
        double cost = horizDist + dy * dy * 0.5;
        if (includeYawCost) {
            Rotation targetRotation = Rotation.Companion.invokeWithDefaultsSecondary(
                Rotation.COMPANION,
                candidate.getEyePosition(),
                null,
                2,
                null
            );
            float yawDelta = Math.abs(Rotation.COMPANION.getRotationSecondary().resolveRotationSecondary(targetRotation).getYaw());
            cost += (double) yawDelta / 6.0;
        }
        if (Objects.equals(candidate.getLastHurtByMob(), player)) {
            cost -= 15.0;
        }
        if (this.hasLivingEntity(candidate)) {
            cost += 40.0;
        }
        return cost;
    }

    private boolean hasLivingEntity(LivingEntity candidate) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null || level.players() == null) {
            return false;
        }
        LocalPlayer self = MinecraftAccessor.getPlayer();
        for (AbstractClientPlayer otherPlayer : level.players()) {
            if (!Objects.equals(otherPlayer, self)
                && WorldUtils.horizontalDistance(otherPlayer.position(), candidate.position()) < 3.0) {
                return true;
            }
        }
        return false;
    }

    private boolean canLivingEntity(LivingEntity candidate, int maxRange) {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null) {
            return false;
        }
        BlockPos origin = candidate.blockPosition();
        for (Direction direction : HORIZONTAL_DIRECTIONS) {
            for (int step = 1; step <= maxRange; step++) {
                if (isDropOffColumn(level, origin.relative(direction, step))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isDropOffColumn(ClientLevel level, BlockPos columnPos) {
        for (int dy = 0; dy > -6; dy--) {
            if (!level.getBlockState(columnPos.offset(0, dy, 0)).isAir()) {
                return false;
            }
        }
        return true;
    }

    private boolean shouldMelonMacro() {
        return this.isMelonMacro() && !this.computeMelonMacro();
    }

    private boolean shouldMelonMacroNow() {
        if (this.computeMelonMacro()) {
            NebulaChatLogger.processTextPrimary(
                "Please move away from the warping platform to use this macro. (Go to main island)"
            );
            return false;
        }
        this.handleMacroState(MacroState.Farming);
        return true;
    }

    private boolean computeMelonMacro() {
        return MinecraftAccessor.getPlayer().position().distanceTo(new Vec3(166.0, 75.0, 84.0)) < 5.0;
    }

    private boolean isMelonMacro() {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_RIFT) {
            return false;
        }
        String deferredText = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
        return NebulaRuntime.isPayloadAlt(deferredText, new String[]{"Stillgore Ch\u00e2teau", "Stillgore Chteau"});
    }

    private void handleMacroState(MacroState nextState) {
        NebulaChatLogger.logText(this.getMacroName(), macroState + " -> " + nextState);
        macroState = nextState;
    }

    public static final class LivingEntityFilter implements Function1 {
        public static final LivingEntityFilter INSTANCE = new LivingEntityFilter();

        public final Boolean canEntityFilter(Object obj) {
            return obj instanceof LivingEntity;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canEntityFilter(obj);
        }
    }

    public enum MacroState {
        Start,
        Farming;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public static final class VampiricMelonHudSingletons {
        public static final VampiricMelonHudSingletons INSTANCE = new VampiricMelonHudSingletons();
        public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(
            1273137265,
            false,
            (Function2) (composer, number) -> VampiricMelonHudSingletons.renderMelonHud(
                (Composer) composer,
                ((Number) number).intValue()
            )
        );

        public static final Unit renderMelonHud(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                VampiricMelonHudOverlay.renderVampiricMelon(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        public final Function2 getComposableContent() {
            return composableContent;
        }
    }
}
