package zip.nebula.client.feature.rift;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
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
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.EntityTrackEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.rift.farming.AgaricusCapHudOverlay;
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
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class AgaricusCapMacroFeature extends SkyblockMacroBase implements FeatureBase {
    public static final AgaricusCapMacroFeature INSTANCE = new AgaricusCapMacroFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(AgaricusCapMacroFeature.class, "showHud", "getShowHud()Z", 0)
    };
    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(),
        INSTANCE.getMacroName(),
        null,
        2,
        null
    );
    public static final KeybindSetting toggleAgaricusCapSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Toggle Agaricus Cap",
        null,
        (Function1) boolVal -> AgaricusCapMacroFeature.handleCapMacro(((Boolean) boolVal).booleanValue()),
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
            "Agaricus Cap Stats",
            null,
            (Function0) AgaricusCapMacroFeature::shouldCapMacro,
            null,
            AgaricusHudSingletons.INSTANCE.getComposableContent(),
            10,
            null
        )
    );
    public static final AreaRequirement dreadfarm = new AreaRequirement(
        "Dreadfarm",
        (Function0) () -> AgaricusCapMacroFeature.canAgaricusCapMacroFeature(INSTANCE)
    );
    public static BlockPos targetPos;
    public static BlockPos activeTargetPos;
    public static MacroState macroState = MacroState.Start;
    public static final InputController.CpsClicker isInFarmAreaRef = new InputController.CpsClicker(2, 3);
    public static final Cache lookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();
    public static final Cache activeLookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();
    public static final Cache currentLookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();
    public static final List ACTIVE_ITEMS;
    public static final BlockPos ANCHOR_POS = new BlockPos(-25, 66, -228);
    public static final BlockPos ACTIVE_ANCHOR_POS = new BlockPos(27, 81, -177);
    public static final Color AMBER_COLOR = new Color(255, 165, 0, 64);
    public static final Color ACTIVE_AMBER_COLOR = new Color(255, 165, 0);
    public static final Color MINT_COLOR = new Color(0, 255, 0, 64);
    public static final Color ACTIVE_MINT_COLOR = new Color(0, 255, 0);

    static {
        ACTIVE_ITEMS = CollectionsKt.listOf(new AABB[]{
            new AABB(-124.0, 68.0, -193.0, -10.0, 74.0, -121.0),
            new AABB(-94.0, 68.0, -121.0, -26.0, 74.0, -42.0),
            new AABB(-110.0, 68.0, -121.0, -95.0, 74.0, -95.0)
        });
    }

    public AgaricusCapMacroFeature() {
        super("Agaricus Cap Macro", RiftModule.INSTANCE, null, 0L, 12, null);
    }

    public final boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public final MacroStatsTracker.NamedEntry getCollectedStat() {
        return collectedStat;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleAgaricusCapSetting;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public List getFeatureSettings() {
        return ITEMS;
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return dreadfarm;
    }

    @Override
    public MacroTravelTask createReturnRoute() {
        return this.getDreadfarm();
    }

    public RiftReturnAction getDreadfarm() {
        return new RiftReturnAction(
            RiftWarpDestination.THE_BABA_YAGA,
            "Dreadfarm",
            (Function0) () -> AgaricusCapMacroFeature.canAgaricusCapMacroFeature(this)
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
        currentLookupCache.invalidateAll();
        activeLookupCache.invalidateAll();
        macroState = MacroState.Start;
    }

    @Override
    public void clearRuntimeState() {
        targetPos = null;
        activeTargetPos = null;
        DropsPickerTask.INSTANCE.stopIfRunning();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        RotationController.INSTANCE.stopTask();
        InputController.INSTANCE.releaseAllInputs();
    }

    public final String getText() {
        return switch (macroState) {
            case Start -> "Starting";
            case FindTarget -> "Finding target";
            case GoToTarget -> "Walking to target";
            case BreakTarget -> "Breaking mushroom";
            case WaitForDrop -> "Waiting for drop";
            case CollectDrop -> "Collecting drop";
            default -> throw new NoWhenBranchMatchedException();
        };
    }

    public static final Unit handleCapMacro(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final boolean shouldCapMacro() {
        return INSTANCE.getShowHud();
    }

    public static final boolean canAgaricusCapMacroFeature(AgaricusCapMacroFeature feature) {
        return feature.isCapMacro();
    }

    public static final Unit collectText(String str) {
        activeTargetPos = null;
        currentLookupCache.put(targetPos, Unit.INSTANCE);
        targetPos = null;
        macroState = MacroState.FindTarget;
        return Unit.INSTANCE;
    }

    public static final void updateCapMacroActive() {
        activeTargetPos = null;
        macroState = MacroState.BreakTarget;
    }

    public static final void updateCapMacroDirect() {
        collectedStat.applyDistance(1.0);
        macroState = MacroState.FindTarget;
    }

    public static final void handleBlockPos(BlockPos pos) {
        if (macroState == MacroState.BreakTarget && Objects.equals(targetPos, pos)) {
            currentLookupCache.put(pos, Unit.INSTANCE);
            INSTANCE.clearRuntimeState();
            macroState = MacroState.FindTarget;
        }
    }

    public static final void handleClientboundSetEntityMotionPacket(ClientboundSetEntityMotionPacket packet) {
        if (packet.movement().z != 0.0 && packet.movement().x != 0.0) {
            NebulaChatLogger.processText(INSTANCE.getMacroName(), "Failed to break the mushroom.");
            targetPos = null;
            activeTargetPos = null;
            DropsPickerTask.INSTANCE.stopIfRunning();
            macroState = MacroState.Start;
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        switch (macroState) {
            case Start -> this.updateCapMacro();
            case FindTarget -> this.updateCapMacroCached();
            case GoToTarget -> this.updateCapMacroSafe();
            case BreakTarget -> this.updateCapMacroNow();
            case WaitForDrop -> {
            }
            case CollectDrop -> this.updateCapMacroFast();
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    @Subscribe
    public final void onStartAttack(ClickInteractionEvent.StartAttack startAttack) {
        if (startAttack.getHitResult() instanceof BlockHitResult blockHitResult
            && Objects.equals(blockHitResult.getBlockPos(), targetPos)) {
            lookupCache.put(targetPos, Unit.INSTANCE);
        }
    }

    @Subscribe
    public final void onReceive(PacketEvent.Receive receive) {
        if (!(receive.getPacket() instanceof ClientboundSetEntityMotionPacket motionPacket)) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null && motionPacket.id() == player.getId()) {
            NebulaRuntime.processCompletionCallbackSecondary(
                () -> AgaricusCapMacroFeature.handleClientboundSetEntityMotionPacket(motionPacket)
            );
        }
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        ClientLevel level = MinecraftAccessor.getLevel();
        if (player == null || level == null) {
            return;
        }
        BlockPos origin = player.blockPosition();
        for (int dx = -25; dx < 26; dx++) {
            for (int dy = -6; dy < 7; dy++) {
                this.renderMushroomColumnSlice(render3DEvent, level, origin, dx, dy);
            }
        }
    }

    private void renderMushroomColumnSlice(
        Render3DEvent render3DEvent,
        ClientLevel level,
        BlockPos origin,
        int dx,
        int dy
    ) {
        for (int dz = -25; dz < 26; dz++) {
            BlockPos pos = origin.offset(dx, dy, dz);
            Block block = level.getBlockState(pos).getBlock();
            if (block instanceof MushroomBlock && Objects.equals(block, Blocks.BROWN_MUSHROOM)) {
                boolean isCurrentTarget = Objects.equals(pos, targetPos);
                Color fill = isCurrentTarget ? MINT_COLOR : AMBER_COLOR;
                Color outline = isCurrentTarget ? ACTIVE_MINT_COLOR : ACTIVE_AMBER_COLOR;
                WorldRender3D.handleWorldRender(
                    WorldRender3D.INSTANCE, render3DEvent, new AABB(pos), fill, outline, 0.0, false, false, 56, null
                );
            }
        }
    }

    @Subscribe
    public final void onEntityTrackEvent(EntityTrackEvent entityTrackEvent) {
        if (!(entityTrackEvent.getEntity() instanceof ItemEntity itemEntity)) {
            return;
        }
        for (BlockPos pos : (Iterable<BlockPos>) lookupCache.asMap().keySet()) {
            if (WorldUtils.distanceFromCorner(pos, itemEntity.position()) < 1.0) {
                lookupCache.invalidate(pos);
                macroState = MacroState.CollectDrop;
                NebulaChatLogger.processText(this.getMacroName(), "Collecting Agaricus Cap.");
                PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                DropsPickerTask.INSTANCE.processTargetPrimary(
                    new DropsPickerTask.DropsPickerTarget(CollectionsKt.mutableListOf(new ItemEntity[]{itemEntity})),
                    new DropsPickerTask.DropsPickerSettings(true, AgaricusCapMacroFeature::updateCapMacroDirect)
                );
                return;
            }
        }
    }

    private void updateCapMacro() {
        if (!this.isCapMacro()) {
            this.returnOrStop("Not in Dreadfarm.");
            return;
        }
        if (!this.shouldCapMacroNow()) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
        }
    }

    private void updateCapMacroCached() {
        List<BlockPos> candidates = this.collectReachableBrownMushrooms();
        if (candidates.isEmpty()) {
            return;
        }
        targetPos = findClosestCornerTarget(candidates, MinecraftAccessor.getPlayer().position());
        macroState = MacroState.GoToTarget;
    }

    private List<BlockPos> collectReachableBrownMushrooms() {
        List<BlockPos> found = new ArrayList<>();
        for (AABB bounds : (Iterable<AABB>) ACTIVE_ITEMS) {
            this.scanBoundsForBrownMushrooms(bounds, found);
        }
        return found;
    }

    private void scanBoundsForBrownMushrooms(AABB bounds, List<BlockPos> results) {
        ClientLevel level = MinecraftAccessor.getLevel();
        for (int x = (int) bounds.minX; x <= (int) bounds.maxX; x++) {
            for (int y = (int) bounds.minY; y <= (int) bounds.maxY; y++) {
                this.scanZLineForBrownMushrooms(level, x, y, (int) bounds.minZ, (int) bounds.maxZ, results);
            }
        }
    }

    private void scanZLineForBrownMushrooms(
        ClientLevel level,
        int x,
        int y,
        int minZ,
        int maxZ,
        List<BlockPos> results
    ) {
        for (int z = minZ; z <= maxZ; z++) {
            BlockPos pos = new BlockPos(x, y, z);
            if (currentLookupCache.getIfPresent(pos) != null || this.canBlockPos(pos)) {
                continue;
            }
            Block block = level.getBlockState(pos).getBlock();
            if (block instanceof MushroomBlock && Objects.equals(block, Blocks.BROWN_MUSHROOM)) {
                results.add(pos);
            }
        }
    }

    private static BlockPos findClosestCornerTarget(List<BlockPos> candidates, Vec3 playerPos) {
        BlockPos best = null;
        double bestDist = Double.POSITIVE_INFINITY;
        for (BlockPos candidate : candidates) {
            double dist = WorldUtils.distanceFromCorner(candidate, playerPos);
            if (best == null || Double.compare(bestDist, dist) > 0) {
                best = candidate;
                bestDist = dist;
            }
        }
        return best;
    }

    private void updateCapMacroSafe() {
        if (targetPos == null) {
            macroState = MacroState.FindTarget;
            return;
        }
        if (activeTargetPos == null) {
            activeTargetPos = this.resolveBlockPos();
            if (activeTargetPos == null) {
                currentLookupCache.put(targetPos, Unit.INSTANCE);
                this.clearRuntimeState();
                macroState = MacroState.FindTarget;
                return;
            }
        }
        if (this.isBlockPos(MinecraftAccessor.getPlayer().blockPosition())) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            RotationController.INSTANCE.stopTask();
            macroState = MacroState.BreakTarget;
            activeTargetPos = null;
            return;
        }
        SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(activeTargetPos);
        Vec3 lookPoint = WorldUtils.topCenterOf(targetPos).add(0.0, -1.2, 0.0);
        PathfindingEngine.Settings settings = new PathfindingEngine.Settings(
            AgaricusCapMacroFeature::updateCapMacroActive,
            (Function1) str -> AgaricusCapMacroFeature.collectText((String) str),
            lookPoint
        );
        PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE, spatialTarget, null, settings, null, 10, null
        );
    }

    private void updateCapMacroNow() {
        if (targetPos == null || !(WorldUtils.getBlockStateOrCached(targetPos).getBlock() instanceof MushroomBlock)) {
            macroState = targetPos != null && lookupCache.getIfPresent(targetPos) != null
                ? MacroState.WaitForDrop
                : MacroState.FindTarget;
            targetPos = null;
            return;
        }
        if (RotationController.INSTANCE.isRunning()) {
            return;
        }
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        if (hitResult instanceof BlockHitResult blockHitResult
            && hitResult.getType() == Type.BLOCK
            && Objects.equals(blockHitResult.getBlockPos(), targetPos)) {
            Block block = MinecraftAccessor.getLevel().getBlockState(blockHitResult.getBlockPos()).getBlock();
            if (block instanceof MushroomBlock && Objects.equals(block, Blocks.RED_MUSHROOM)) {
                isInFarmAreaRef.tickLeftClick();
            }
            return;
        }
        Rotation preview = Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION, targetPos, 4.5, null, false, false, false, false, false, false, false, null, 2028, null
        );
        if (preview == null) {
            currentLookupCache.put(targetPos, Unit.INSTANCE);
            this.clearRuntimeState();
            macroState = MacroState.FindTarget;
            return;
        }
        BlockPos pos = targetPos;
        RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new BlockAim(pos),
            new AimSettings(true, false, () -> AgaricusCapMacroFeature.handleBlockPos(pos)),
            false,
            4,
            null
        );
    }

    private void updateCapMacroFast() {
        if (!DropsPickerTask.INSTANCE.isRunning()) {
            macroState = MacroState.FindTarget;
        }
    }

    private BlockPos resolveBlockPos() {
        if (targetPos == null) {
            return null;
        }
        BlockPos playerBlockPos = MinecraftAccessor.getPlayer().blockPosition();
        List<BlockPos> validPositions = this.collectStandablePositionsAroundTarget();
        return findClosestBlockToPlayer(validPositions, playerBlockPos);
    }

    private List<BlockPos> collectStandablePositionsAroundTarget() {
        List<BlockPos> positions = new ArrayList<>();
        ClientLevel level = MinecraftAccessor.getLevel();
        for (int dx = -3; dx < 4; dx++) {
            for (int dy = -3; dy < 4; dy++) {
                this.collectStandableZLine(level, dx, dy, positions);
            }
        }
        return positions;
    }

    private void collectStandableZLine(ClientLevel level, int dx, int dy, List<BlockPos> positions) {
        for (int dz = -3; dz < 4; dz++) {
            BlockPos candidate = targetPos.offset(dx, dy, dz);
            if (!this.isStandableCandidate(level, candidate)) {
                continue;
            }
            if (!this.isBlockPos(candidate)) {
                activeLookupCache.put(candidate, Unit.INSTANCE);
            } else {
                positions.add(candidate);
            }
        }
    }

    private boolean isStandableCandidate(ClientLevel level, BlockPos candidate) {
        if (WorldUtils.blockDistance(candidate, targetPos) > 3.0 || activeLookupCache.getIfPresent(candidate) != null) {
            return false;
        }
        if (WorldUtils.getBlockStateOrCached(candidate).getCollisionShape(level, candidate).isEmpty()) {
            return false;
        }
        if (hasHorizontalAirNeighbor(candidate)) {
            return false;
        }
        BlockPos headLower = candidate.above();
        BlockPos headUpper = headLower.above();
        return WorldUtils.getBlockStateOrCached(headLower).getCollisionShape(level, headLower).isEmpty()
            && WorldUtils.getBlockStateOrCached(headUpper).getCollisionShape(level, headUpper).isEmpty();
    }

    private static boolean hasHorizontalAirNeighbor(BlockPos pos) {
        for (Direction direction : Plane.HORIZONTAL) {
            if (WorldUtils.getBlockStateOrCached(pos.relative(direction)).isAir()) {
                return true;
            }
        }
        return false;
    }

    private static BlockPos findClosestBlockToPlayer(List<BlockPos> candidates, BlockPos playerPos) {
        BlockPos best = null;
        double bestDist = Double.POSITIVE_INFINITY;
        for (BlockPos candidate : candidates) {
            double dist = WorldUtils.blockDistance(candidate, playerPos);
            if (best == null || Double.compare(bestDist, dist) > 0) {
                best = candidate;
                bestDist = dist;
            }
        }
        return best;
    }

    private boolean canBlockPos(BlockPos pos) {
        return pos.getX() >= ANCHOR_POS.getX() && pos.getX() <= ACTIVE_ANCHOR_POS.getX()
            && pos.getY() >= ANCHOR_POS.getY() && pos.getY() <= ACTIVE_ANCHOR_POS.getY()
            && pos.getZ() >= ANCHOR_POS.getZ() && pos.getZ() <= ACTIVE_ANCHOR_POS.getZ();
    }

    private boolean isBlockPos(BlockPos pos) {
        if (targetPos == null) {
            return false;
        }
        Vec3 eyeOrigin = WorldUtils.centerOf(pos).add(0.0, (double) MinecraftAccessor.getPlayer().getEyeHeight() - 1.0, 0.0);
        Vec3 aimPoint = WorldUtils.topCenterOf(targetPos).add(0.0, -1.2, 0.0);
        if (eyeOrigin.distanceTo(aimPoint) > 3.5) {
            return false;
        }
        BlockHitResult hit = RaycastUtil.raycastBlockDefault(
            RaycastUtil.INSTANCE, eyeOrigin, aimPoint, false, false, false, false, null, 124, null
        );
        return hit.getType() == Type.BLOCK && Objects.equals(hit.getBlockPos(), targetPos);
    }

    private boolean isCapMacro() {
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_RIFT) {
            return false;
        }
        String deferredText = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
        return NebulaRuntime.isPayloadAlt(deferredText, new String[]{"Dreadfarm", "West Village"});
    }

    private boolean shouldCapMacroNow() {
        Integer slot = SkyBlockMenuHelper.INSTANCE.resolveCountExtra(new String[]{"Wand of Farming"});
        if (slot == null) {
            NebulaChatLogger.processTextSecondary(
                this.getMacroName(),
                "You must have a Wand of Farming in your hotbar to use this macro."
            );
            return false;
        }
        HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, slot, false, null, 6, null);
        macroState = MacroState.FindTarget;
        return true;
    }

    public enum MacroState {
        Start,
        FindTarget,
        GoToTarget,
        BreakTarget,
        WaitForDrop,
        CollectDrop;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public static final class AgaricusHudSingletons {
        public static final AgaricusHudSingletons INSTANCE = new AgaricusHudSingletons();
        public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(
            -860595853,
            false,
            (Function2) (composer, number) -> AgaricusHudSingletons.renderAgaricusHud(
                (Composer) composer,
                ((Number) number).intValue()
            )
        );

        public static final Unit renderAgaricusHud(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                AgaricusCapHudOverlay.renderAgaricusCap(composer, 0);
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
