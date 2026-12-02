package zip.nebula.client.feature.rift;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.awt.Color;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.AutoItemUseEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.rift.mining.LivingMetalOreScanner;
import zip.nebula.client.feature.rift.navigation.RiftReturnAction;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
import zip.nebula.client.feature.rift.navigation.RiftWeaponSelector;
import zip.nebula.client.feature.rift.navigation.RiftZone;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class LivingMetalMacroFeature extends SkyblockMacroBase implements FeatureBase {
    public static final LivingMetalMacroFeature INSTANCE = new LivingMetalMacroFeature();

    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(),
        INSTANCE.getMacroName(),
        null,
        2,
        null
    );

    public static final KeybindSetting toggleLivingMetalMacroSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Toggle Living Metal Macro",
        null,
        (Function1<Object, Object>) boolVal -> LivingMetalMacroFeature.handleMetalMacroNow((Boolean) boolVal),
        null,
        null,
        52,
        null
    );

    public static final AreaRequirement livingCave = new AreaRequirement(
        "Living Cave",
        (Function0<Object>) () -> LivingMetalMacroFeature.canLivingMetalMacroFeature(INSTANCE)
    );

    public static MacroState macroState = MacroState.FindOre;
    public static BlockPos targetPos;
    public static BlockPos activeTargetPos;
    public static BlockPos currentTargetPos;
    public static BlockPos primaryTargetPos;
    public static final Cache<BlockPos, Unit> lookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();
    public static final Cache<BlockPos, Unit> activeLookupCache = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();
    public static final Cache<BlockPos, Unit> currentLookupCache = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();
    public static boolean active;
    public static Integer count;
    public static int counter;
    public static final AABB REGION_BOUNDS = LivingMetalOreScanner.CAVE_REGION_BOUNDS;
    public static final AABB ACTIVE_REGION_BOUNDS = LivingMetalOreScanner.STILLNESS_REGION_BOUNDS;
    public static final Regex NUMERIC_REGEX = new Regex("^\\+\\d+ Living Metal$");

    private static final RiftZone[] ALLOWED_ZONES = {RiftZone.LivingCave, RiftZone.LivingStillness};
    private static final String[] ALLOWED_ZONE_NAMES = {"Living Cave", "Living Stillness"};
    private static final int MAX_MOVE_WAIT_TICKS = 50;

    public LivingMetalMacroFeature() {
        super("Living Metal Macro", RiftModule.INSTANCE, null, 0L, 12, null);
    }

    public static final boolean canLivingMetalMacroFeature(LivingMetalMacroFeature feature) {
        return feature.isInLivingCaveArea();
    }

    public static final Unit handleMetalMacroNow(boolean enabled) {
        if (enabled) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final Unit handleMetalMacro(boolean success) {
        if (success) {
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, counter, false, null, 6, null);
            INSTANCE.resetTargetTracking();
            INSTANCE.transitionToState(MacroState.FindOre);
        } else {
            NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "No pickaxe found in inventory.");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
        }
        return Unit.INSTANCE;
    }

    public static final void updateMetalMacroNow() {
        INSTANCE.transitionToState(MacroState.MineOre);
    }

    public static final void handleBlockPos(BlockPos pos) {
        INSTANCE.onOreBlockMined(pos);
    }

    public static final void updateMetalMacroCached() {
        NebulaChatLogger.logText(INSTANCE.getMacroName(), "Mining Module failed");
        BlockMiningController.INSTANCE.updateState();
        if (activeTargetPos != null) {
            currentLookupCache.put(activeTargetPos.immutable(), Unit.INSTANCE);
        }
        activeTargetPos = null;
        INSTANCE.transitionToState(MacroState.WalkToOre);
    }

    public static final Unit collectBlockPos(BlockPos pos, String reason) {
        activeLookupCache.put(pos.immutable(), Unit.INSTANCE);
        INSTANCE.resetTargetTracking();
        INSTANCE.transitionToState(MacroState.FindOre);
        return Unit.INSTANCE;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleLivingMetalMacroSetting;
    }

    @Override
    public MacroTravelTask createReturnRoute() {
        return this.getLivingCave();
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return livingCave;
    }

    public RiftReturnAction getLivingCave() {
        return new RiftReturnAction(
            RiftWarpDestination.THE_BABA_YAGA,
            "Living Cave",
            true,
            (Function0<Object>) () -> LivingMetalMacroFeature.canLivingMetalMacroFeature(this)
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
        this.invalidatePositionCaches();
        this.transitionToState(MacroState.Start);
    }

    @Override
    public void clearRuntimeState() {
        BlockMiningController.INSTANCE.updateState();
        BlockMiningController.INSTANCE.stopTask();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopTask();
        InputController.INSTANCE.releaseAllInputs();
        this.resetTargetTracking();
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (!this.isInLivingCaveArea()) {
            this.returnOrStop("Not in Living Cave.");
            return;
        }
        switch (macroState) {
            case Start -> {
                if (!this.preparePickaxeAndStart()) {
                    MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
                }
            }
            case PreparePickaxe -> {
            }
            case FindOre -> this.tickFindOreState();
            case WalkToOre -> this.tickWalkToOreState();
            case MineOre -> this.tickMineOreState();
            case WaitForMove -> this.tickWaitForMoveState();
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    private boolean preparePickaxeAndStart() {
        BlockMiningController.INSTANCE.updateState();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopTask();
        this.invalidatePositionCaches();
        Integer hotbarSlot = LivingMetalOreScanner.findHotbarPickaxeSlot();
        if (hotbarSlot != null) {
            counter = hotbarSlot;
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, counter, false, null, 6, null);
            this.resetTargetTracking();
            this.transitionToState(MacroState.FindOre);
            return true;
        }
        if (!LivingMetalOreScanner.hasPickaxeInInventory()) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "No pickaxe found in inventory.");
            return false;
        }
        counter = LivingMetalOreScanner.selectSwapTargetHotbarSlot();
        this.transitionToState(MacroState.PreparePickaxe);
        InventoryTaskManager.invokeWithDefaults(
            InventoryTaskManager.INSTANCE,
            new InventoryTaskManager.Contract.ActionEntry(
                (Function1<Object, Object>) stack -> RiftWeaponSelector.matchesItemStack((ItemStack) stack)
            ),
            counter,
            0,
            false,
            (Function1<Object, Object>) ok -> LivingMetalMacroFeature.handleMetalMacro((Boolean) ok),
            12,
            null
        );
        return true;
    }

    private void tickFindOreState() {
        this.resetTargetTracking();
        BlockPos bestOre = LivingMetalOreScanner.findBestOreTarget(activeLookupCache);
        if (bestOre == null) {
            BlockMiningController.INSTANCE.updateState();
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            return;
        }
        this.assignOreTarget(bestOre);
        this.transitionToState(MacroState.WalkToOre);
    }

    private void tickWalkToOreState() {
        BlockPos orePos = targetPos;
        if (orePos == null) {
            this.transitionToState(MacroState.FindOre);
            return;
        }
        if (!Objects.equals(WorldUtils.getBlockStateOrCached(orePos).getBlock(), Blocks.LAPIS_ORE)) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            this.resetTargetTracking();
            this.transitionToState(MacroState.FindOre);
            return;
        }
        if (LivingMetalOreScanner.isCrosshairOnBlock(orePos)) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            this.transitionToState(MacroState.MineOre);
            return;
        }
        if (activeTargetPos == null) {
            activeTargetPos = LivingMetalOreScanner.findStandPosForOre(orePos, currentLookupCache);
        }
        if (activeTargetPos == null) {
            activeLookupCache.put(orePos.immutable(), Unit.INSTANCE);
            this.resetTargetTracking();
            this.transitionToState(MacroState.FindOre);
            return;
        }
        this.walkToStandSpot(orePos, activeTargetPos);
    }

    private void walkToStandSpot(BlockPos orePos, BlockPos standPos) {
        SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(standPos);
        Vec3 lookAt = LivingMetalOreScanner.resolveLookAtPoint(orePos);
        WalkSettings walkSettings = new WalkSettings(
            new PathRotationSettings(0.0, 0.0, 0.0, 0.0, 0.6, 0.0, false, 111, null),
            PathfindingEngine.SneakPolicy.NEVER
        );
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
            LivingMetalMacroFeature::updateMetalMacroNow,
            (Function1<Object, Object>) reason -> LivingMetalMacroFeature.collectBlockPos(orePos, (String) reason),
            0.5,
            lookAt,
            walkSettings
        );
        PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spatialTarget, null, settings, null, 10, null);
    }

    private void tickMineOreState() {
        BlockPos orePos = targetPos;
        if (orePos == null) {
            this.transitionToState(MacroState.FindOre);
            return;
        }
        if (!Objects.equals(WorldUtils.getBlockStateOrCached(orePos).getBlock(), Blocks.LAPIS_ORE)) {
            BlockMiningController.INSTANCE.updateState();
            this.resetTargetTracking();
            this.transitionToState(MacroState.FindOre);
            return;
        }
        if (this.isEntityObstructingMineAim(orePos)) {
            BlockMiningController.INSTANCE.updateState();
            BlockMiningController.INSTANCE.stopTask();
            if (activeTargetPos != null) {
                currentLookupCache.put(activeTargetPos.immutable(), Unit.INSTANCE);
            }
            activeTargetPos = null;
            this.transitionToState(MacroState.WalkToOre);
            return;
        }
        if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != counter) {
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, counter, false, null, 6, null);
            return;
        }
        BlockMiningController.MiningSettings settings = new BlockMiningController.MiningSettings(
            MinecraftAccessor.getPlayer().blockInteractionRange(),
            true,
            0.6,
            () -> LivingMetalMacroFeature.handleBlockPos(orePos),
            LivingMetalMacroFeature::updateMetalMacroCached
        );
        BlockMiningController.INSTANCE.applyBlockPos(orePos, settings);
    }

    private boolean isEntityObstructingMineAim(BlockPos orePos) {
        Rotation aim = Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION,
            orePos,
            MinecraftAccessor.getPlayer().blockInteractionRange(),
            null,
            true,
            false,
            false,
            false,
            false,
            false,
            false,
            null,
            2020,
            null
        );
        if (aim == null) {
            return false;
        }
        return Rotation.COMPANION.getRotationSecondary().computeDistance(aim) < 3.0F
            && MinecraftAccessor.getInstance().hitResult instanceof EntityHitResult;
    }

    private void tickWaitForMoveState() {
        BlockMiningController.INSTANCE.updateState();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        BlockPos previousPos = currentTargetPos;
        if (previousPos == null) {
            this.transitionToState(MacroState.FindOre);
            return;
        }
        BlockPos nextPos = this.resolveMovedOrePosition(previousPos);
        if (nextPos != null) {
            this.assignOreTarget(nextPos);
            primaryTargetPos = null;
            count = null;
            this.transitionToState(MacroState.WalkToOre);
            return;
        }
        if (count != null) {
            int waitedTicks = count + 1;
            count = waitedTicks;
            NebulaChatLogger.logText(this.getMacroName(), "Waited ticks: " + waitedTicks);
            if (waitedTicks >= MAX_MOVE_WAIT_TICKS) {
                this.returnToFindOre();
            }
        }
    }

    private BlockPos resolveMovedOrePosition(BlockPos previousPos) {
        BlockPos eventMovedPos = primaryTargetPos;
        boolean validEventPos = eventMovedPos != null
            && Objects.equals(WorldUtils.getBlockStateOrCached(eventMovedPos).getBlock(), Blocks.LAPIS_ORE)
            && LivingMetalOreScanner.isAdjacentWithinOneBlock(previousPos, eventMovedPos);
        if (validEventPos) {
            return eventMovedPos;
        }
        return LivingMetalOreScanner.findClosestMovedLapisOre(previousPos, lookupCache);
    }

    private void onOreBlockMined(BlockPos pos) {
        BlockMiningController.INSTANCE.updateState();
        currentTargetPos = pos;
        targetPos = null;
        activeTargetPos = null;
        lookupCache.invalidateAll();
        for (BlockPos neighbor : LivingMetalOreScanner.collectNeighboringLapisOres(pos)) {
            lookupCache.put(neighbor, Unit.INSTANCE);
        }
        count = !Objects.equals(WorldUtils.getBlockStateOrCached(pos).getBlock(), Blocks.LAPIS_ORE) ? 0 : null;
        this.transitionToState(MacroState.WaitForMove);
    }

    private void assignOreTarget(BlockPos pos) {
        if (!Objects.equals(targetPos, pos)) {
            currentLookupCache.invalidateAll();
        }
        targetPos = pos;
    }

    private void returnToFindOre() {
        this.resetTargetTracking();
        this.transitionToState(MacroState.FindOre);
    }

    private void resetTargetTracking() {
        targetPos = null;
        activeTargetPos = null;
        currentTargetPos = null;
        primaryTargetPos = null;
        lookupCache.invalidateAll();
        count = null;
        active = false;
    }

    private void invalidatePositionCaches() {
        activeLookupCache.invalidateAll();
        currentLookupCache.invalidateAll();
    }

    private void transitionToState(MacroState nextState) {
        NebulaChatLogger.logText(this.getMacroName(), macroState + " -> " + nextState);
        macroState = nextState;
    }

    private boolean isInLivingCaveArea() {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_RIFT) {
            return false;
        }
        if (NebulaRuntime.isPayloadAlt(RiftModule.INSTANCE.getRiftZone(), (Object[]) ALLOWED_ZONES)) {
            return true;
        }
        return NebulaRuntime.isPayloadAlt(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), (Object[]) ALLOWED_ZONE_NAMES);
    }

    private boolean isMiningProgressSubtitle(Component subtitle) {
        String plain = StringsKt.trim(NebulaRuntime.parseTextSecondary(subtitle.getString())).toString();
        return plain.startsWith("1/10 1x");
    }

    private boolean isLivingMetalRewardSubtitle(Component subtitle) {
        String plain = StringsKt.trim(NebulaRuntime.parseTextSecondary(subtitle.getString())).toString();
        return NUMERIC_REGEX.matches(plain);
    }

    @Subscribe
    public final void onSubTitle(OverlayTitleEvent.SubTitle subTitle) {
        if (this.isMiningProgressSubtitle(subTitle.getText())) {
            active = true;
            return;
        }
        if (active && this.isLivingMetalRewardSubtitle(subTitle.getText())) {
            BlockMiningController.INSTANCE.updateState();
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            this.returnToFindOre();
        }
    }

    @Subscribe
    public final void onChanged(BlockUpdateEvent.Changed changed) {
        BlockPos previousOre = currentTargetPos;
        if (previousOre == null) {
            return;
        }
        BlockPos updatedPos = changed.getPos();
        if (Objects.equals(changed.getNewState().getBlock(), Blocks.LAPIS_ORE)
            && LivingMetalOreScanner.isAdjacentWithinOneBlock(previousOre, updatedPos)) {
            lookupCache.invalidate(updatedPos);
            primaryTargetPos = updatedPos.immutable();
        } else if (Objects.equals(updatedPos, previousOre)
            && Objects.equals(changed.getNewState().getBlock(), Blocks.BEDROCK)) {
            count = 0;
        }
    }

    @Subscribe
    public final void onAutoItemUseEvent(AutoItemUseEvent event) {
        if (event.getSource() != AutoItemUseEvent.Source.AUTO_TUBA) {
            return;
        }
        if (macroState == MacroState.MineOre || macroState == MacroState.WaitForMove) {
            event.cancel();
        }
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent event) {
        if (targetPos != null) {
            WorldRender3D.INSTANCE.handleRenderDEvent(
                event,
                new AABB(targetPos),
                ColorUtil.withAlpha(Color.CYAN, 35),
                ColorUtil.withAlpha(Color.CYAN, 180),
                2.0,
                false,
                false
            );
        }
        if (activeTargetPos != null) {
            WorldRender3D.INSTANCE.handleRenderDEvent(
                event,
                new AABB(activeTargetPos),
                ColorUtil.withAlpha(Color.YELLOW, 35),
                ColorUtil.withAlpha(Color.YELLOW, 180),
                2.0,
                false,
                false
            );
        }
    }

    public enum MacroState {
        Start,
        PreparePickaxe,
        FindOre,
        WalkToOre,
        MineOre,
        WaitForMove;

        public static final EnumEntries<MacroState> ENTRIES = EnumEntriesKt.enumEntries(values());
    }
}
