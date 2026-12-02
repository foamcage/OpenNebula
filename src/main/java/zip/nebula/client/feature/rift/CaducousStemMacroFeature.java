package zip.nebula.client.feature.rift;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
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
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.EntityTrackEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.rift.farming.CaducousStemHudOverlay;
import zip.nebula.client.feature.rift.farming.CaducousStemRunner;
import zip.nebula.client.feature.rift.farming.CaducousStemScanner;
import zip.nebula.client.feature.rift.navigation.RiftReturnAction;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.inventory.DropsPickerTask;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.KeyMovementController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class CaducousStemMacroFeature extends SkyblockMacroBase implements FeatureBase {
    public static final CaducousStemMacroFeature INSTANCE = new CaducousStemMacroFeature();

    public static final KProperty<?>[] DELEGATED_PROPERTIES = new KProperty<?>[]{
        new PropertyReference1Impl(CaducousStemMacroFeature.class, "mode", "getMode()I", 0),
        new PropertyReference1Impl(CaducousStemMacroFeature.class, "showHud", "getShowHud()Z", 0)
    };

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(),
        INSTANCE.getMacroName(),
        null,
        2,
        null
    );

    public static final KeybindSetting toggleCaducousStemSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Toggle Caducous Stem",
        null,
        (Function1<Object, Object>) boolVal -> CaducousStemMacroFeature.handleStemMacro((Boolean) boolVal),
        null,
        null,
        52,
        null
    );

    public static final DropdownSetting modeDelegate;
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

    public static final List<?> ITEMS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE,
            "Caducous Stem Stats",
            null,
            (Function0<Object>) CaducousStemMacroFeature::shouldStemMacro,
            null,
            CaducousHudSingletons.INSTANCE.getComposableContent(),
            10,
            null
        )
    );

    public static final AreaRequirement dreadfarm = new AreaRequirement(
        "Dreadfarm",
        (Function0<Object>) () -> CaducousStemMacroFeature.canCaducousStemMacroFeature(INSTANCE)
    );

    public static MacroState macroState = MacroState.Start;
    public static StemTarget stemTarget;
    public static BlockPos targetPos;
    public static int counter;
    public static boolean active;
    public static RotationHandle rotationHandle;
    public static final KeyMovementController strafeTimer = new KeyMovementController();
    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(1500, DurationUnit.MILLISECONDS));
    public static final List<ItemEntity> ACTIVE_ITEMS = new ArrayList<>();
    public static final Set<BlockPos> TRACKED_SET = new LinkedHashSet<>();
    public static final Cache<BlockPos, Unit> lookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();

    private static final String[] ALLOWED_AREA_NAMES = {"Dreadfarm", "West Village"};

    static {
        String[] modes = {"Side Walk", "Top Down"};
        modeDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE,
            0,
            "Mode",
            "Side Walk attacks from adjacent blocks. Top Down stands in the stem column and jump-attacks.",
            modes,
            null,
            null,
            48,
            null
        );
    }

    public CaducousStemMacroFeature() {
        super("Caducous Stem Macro", RiftModule.INSTANCE, null, 0L, 12, null);
    }

    public static final boolean shouldStemMacro() {
        return INSTANCE.getShowHud();
    }

    public static final boolean canCaducousStemMacroFeature(CaducousStemMacroFeature feature) {
        return feature.isInDreadfarmArea();
    }

    public static final boolean hasItemEntity(ItemEntity itemEntity) {
        return CaducousStemScanner.isValidStemDrop(itemEntity);
    }

    public static final Unit handleStemMacro(boolean enabled) {
        if (enabled) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final void resetStemMacro() {
        collectedStat.applyDistance(1.0);
        ACTIVE_ITEMS.clear();
        INSTANCE.clearTargetStateInternal();
        INSTANCE.transitionToStateInternal(MacroState.FindStem);
    }

    public static final void updateStemMacroStep() {
        INSTANCE.transitionToStateInternal(MacroState.AttackLevel);
    }

    public static final void updateStemMacroNow() {
        if (macroState == MacroState.AttackLevel) {
            INSTANCE.releaseAttackIfActiveInternal();
            INSTANCE.rejectCurrentStandAndRewalkInternal();
        }
    }

    public static final void handleBlockPosNow(BlockPos standPos) {
        BlockPos currentLevel = stemTarget.getLevelsTopDown().get(counter);
        if (CaducousStemScanner.computeStemAim(currentLevel, MinecraftAccessor.getPlayer().getEyePosition()) != null) {
            INSTANCE.transitionToStateInternal(MacroState.AttackLevel);
            return;
        }
        TRACKED_SET.add(standPos);
        targetPos = null;
        INSTANCE.transitionToStateInternal(MacroState.MoveToStem);
    }

    public static final Unit collectBlockPosAlt(BlockPos standPos, String reason) {
        TRACKED_SET.add(standPos);
        targetPos = null;
        INSTANCE.transitionToStateInternal(MacroState.MoveToStem);
        return Unit.INSTANCE;
    }

    public static final Unit collectStemTarget(StemTarget target, String reason) {
        lookupCache.put(target.getBase(), Unit.INSTANCE);
        INSTANCE.clearTargetStateInternal();
        INSTANCE.transitionToStateInternal(MacroState.FindStem);
        return Unit.INSTANCE;
    }

    public static final void handleClientboundBlockUpdatePacket(ClientboundBlockUpdatePacket packet) {
        StemTarget current = stemTarget;
        if (current != null) {
            CaducousStemRunner.onBlockUpdate(INSTANCE, current, packet);
        }
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleCaducousStemSetting;
    }

    @Override
    public List<?> getFeatureSettings() {
        return ITEMS;
    }

    @Override
    public MacroTravelTask createReturnRoute() {
        return this.getDreadfarm();
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return dreadfarm;
    }

    public RiftReturnAction getDreadfarm() {
        return new RiftReturnAction(
            RiftWarpDestination.THE_BABA_YAGA,
            "Dreadfarm",
            (Function0<Object>) () -> CaducousStemMacroFeature.canCaducousStemMacroFeature(this)
        );
    }

    public final MacroStatsTracker.NamedEntry getCollectedStat() {
        return collectedStat;
    }

    public final boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public final String getText() {
        return switch (macroState) {
            case Start -> "Starting";
            case FindStem -> "Finding stem";
            case MoveToStem -> "Moving to stem";
            case AttackLevel -> "Breaking stem";
            case WaitForDrops -> "Waiting for drops";
            case CollectDrops -> "Collecting stems";
        };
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
    public void onSchedulerBreakStart() {
        this.resetTransientState();
    }

    @Override
    public boolean onFailsafeResume() {
        this.resetTransientState();
        return true;
    }

    @Override
    public void resetTransientState() {
        this.clearRuntimeState();
        lookupCache.invalidateAll();
        this.transitionToStateInternal(MacroState.Start);
    }

    @Override
    public void clearRuntimeState() {
        this.releaseAttackIfActiveInternal();
        stemTarget = null;
        targetPos = null;
        TRACKED_SET.clear();
        counter = 0;
        ACTIVE_ITEMS.clear();
        DropsPickerTask.INSTANCE.stopIfRunning();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        this.finishActiveRotation();
        RotationController.INSTANCE.stopTask();
        strafeTimer.releaseMovementKeys(true);
        InputController.INSTANCE.releaseAllInputs();
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        switch (macroState) {
            case Start -> this.tickStartState();
            case FindStem -> this.tickFindStemState();
            case MoveToStem -> this.tickMoveToStemState();
            case AttackLevel -> this.tickAttackLevelState();
            case WaitForDrops -> CaducousStemRunner.tickWaitForDrops(this);
            case CollectDrops -> this.tickCollectDropsState();
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    private void tickStartState() {
        if (!this.isInDreadfarmArea()) {
            this.returnOrStop("Not in Dreadfarm.");
            return;
        }
        Integer wandSlot = SkyBlockMenuHelper.INSTANCE.resolveCountExtra(new String[]{"Wand of Farming"});
        if (wandSlot == null) {
            NebulaChatLogger.processTextSecondary(
                this.getMacroName(),
                "You must have a Wand of Farming in your hotbar to use this macro."
            );
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            return;
        }
        HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, wandSlot, false, null, 6, null);
        this.transitionToStateInternal(MacroState.FindStem);
    }

    private void tickFindStemState() {
        StemTarget nextStem = CaducousStemScanner.findNearestStemTarget(lookupCache);
        if (nextStem == null) {
            InputController.INSTANCE.releaseMovementKeys();
            return;
        }
        stemTarget = nextStem;
        targetPos = null;
        TRACKED_SET.clear();
        counter = 0;
        ACTIVE_ITEMS.clear();
        this.transitionToStateInternal(MacroState.MoveToStem);
    }

    private void tickMoveToStemState() {
        this.finishActiveRotation();
        StemTarget current = stemTarget;
        if (current == null) {
            this.transitionToStateInternal(MacroState.FindStem);
            return;
        }
        if (counter >= current.getLevelsTopDown().size()) {
            this.beginWaitingForDropsInternal();
            return;
        }
        if (this.getMode() == 1) {
            CaducousStemRunner.walkIntoTopDownColumn(this, current);
        } else {
            CaducousStemRunner.walkToSideStandSpot(this, current);
        }
    }

    private void tickAttackLevelState() {
        StemTarget current = stemTarget;
        if (current == null) {
            this.releaseAttackIfActiveInternal();
            this.transitionToStateInternal(MacroState.FindStem);
            return;
        }
        if (counter >= current.getLevelsTopDown().size()) {
            this.releaseAttackIfActiveInternal();
            this.beginWaitingForDropsInternal();
            return;
        }
        if (this.getMode() == 1) {
            CaducousStemRunner.tickTopDownAttack(this, current);
        } else {
            CaducousStemRunner.tickSideWalkAttack(this, current);
        }
    }

    private void tickCollectDropsState() {
        this.releaseAttackIfActiveInternal();
        strafeTimer.releaseMovementKeys(true);
        if (!DropsPickerTask.INSTANCE.isRunning()) {
            this.clearTargetStateInternal();
            this.transitionToStateInternal(MacroState.FindStem);
        }
    }

    public final void beginWaitingForDropsInternal() {
        this.releaseAttackIfActiveInternal();
        timeoutTimer.reset();
        this.transitionToStateInternal(MacroState.WaitForDrops);
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        this.finishActiveRotation();
        RotationController.INSTANCE.stopTask();
        strafeTimer.releaseMovementKeys(true);
    }

    public final void rejectCurrentStandAndRewalkInternal() {
        if (targetPos != null) {
            TRACKED_SET.add(targetPos);
        }
        targetPos = null;
        this.transitionToStateInternal(MacroState.MoveToStem);
    }

    public final void clearTargetStateInternal() {
        this.releaseAttackIfActiveInternal();
        stemTarget = null;
        targetPos = null;
        counter = 0;
        ACTIVE_ITEMS.clear();
        strafeTimer.releaseMovementKeys(true);
    }

    public final void releaseAttackIfActiveInternal() {
        if (active) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
            active = false;
        }
    }

    public final void transitionToStateInternal(MacroState nextState) {
        NebulaChatLogger.logText(this.getMacroName(), macroState + " -> " + nextState);
        macroState = nextState;
    }

    public final int getModeInternal() {
        return this.getMode();
    }

    private void finishActiveRotation() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
    }

    private boolean isInDreadfarmArea() {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_RIFT) {
            return false;
        }
        return NebulaRuntime.isPayloadAlt(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), (Object[]) ALLOWED_AREA_NAMES);
    }

    private int getMode() {
        return ((Number) modeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
    }

    @Subscribe
    public final void onReceive(PacketEvent.Receive receive) {
        Packet<?> packet = receive.getPacket();
        if (packet instanceof ClientboundBlockUpdatePacket blockUpdate) {
            NebulaRuntime.processCompletionCallbackSecondary(
                () -> CaducousStemMacroFeature.handleClientboundBlockUpdatePacket(blockUpdate)
            );
        }
    }

    @Subscribe
    public final void onEntityTrackEvent(EntityTrackEvent event) {
        if (!(event.getEntity() instanceof ItemEntity itemEntity) || stemTarget == null) {
            return;
        }
        if (itemEntity.position().distanceTo(stemTarget.getCenter()) <= 4.0) {
            CaducousStemScanner.addDropIfAbsent(ACTIVE_ITEMS, itemEntity);
        }
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent event) {
        CaducousStemScanner.renderStemLevels(event, stemTarget, counter);
    }

    public enum MacroState {
        Start,
        FindStem,
        MoveToStem,
        AttackLevel,
        WaitForDrops,
        CollectDrops;

        public static final EnumEntries<MacroState> ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    @SuppressWarnings("rawtypes")
    public static final class ConditionPredicate implements Function1 {
        public final Vec3 targetPosition;
        public final double threshold;

        public ConditionPredicate(Vec3 targetPosition, double threshold) {
            this.targetPosition = targetPosition;
            this.threshold = threshold;
        }

        public final Boolean computeEntity(Entity entity) {
            return entity.position().distanceTo(this.targetPosition) < this.threshold;
        }

        @Override
        public Object invoke(Object obj) {
            return this.computeEntity((Entity) obj);
        }
    }

    public record StemTarget(BlockPos base, List<BlockPos> levelsTopDown, Vec3 center) {
        public BlockPos getBase() {
            return this.base;
        }

        public List<BlockPos> getLevelsTopDown() {
            return this.levelsTopDown;
        }

        public Vec3 getCenter() {
            return this.center;
        }
    }

    @SuppressWarnings("rawtypes")
    public static final class ItemEntityFilter implements Function1 {
        public static final ItemEntityFilter INSTANCE = new ItemEntityFilter();

        public final Boolean canEntityFilter(Object obj) {
            return obj instanceof ItemEntity;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canEntityFilter(obj);
        }
    }

    public static final class CaducousHudSingletons {
        public static final CaducousHudSingletons INSTANCE = new CaducousHudSingletons();

        @SuppressWarnings("rawtypes")
        public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(
            -1031128869,
            false,
            (Function2<Composer, Integer, Unit>) (composer, changed) ->
                CaducousHudSingletons.renderCaducousHud(composer, changed.intValue())
        );

        @SuppressWarnings("rawtypes")
        public final Function2 getComposableContent() {
            return composableContent;
        }

        public static final Unit renderCaducousHud(Composer composer, int changed) {
            if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
                CaducousStemHudOverlay.renderCaducousStem(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
