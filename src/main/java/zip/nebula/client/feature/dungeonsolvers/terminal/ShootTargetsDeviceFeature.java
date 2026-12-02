package zip.nebula.client.feature.dungeonsolvers.terminal;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.DungeonSectionCompletionEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonsolvers.puzzle.ShortbowEtherwarpSolver;
import zip.nebula.client.feature.dungeonsolvers.terminal.solver.ShootTargetsRowKey;
import zip.nebula.client.feature.dungeonsolvers.terminal.solver.ShootTargetsTrajectoryHelper;
import zip.nebula.client.feature.dungeonsolvers.terminal.solver.ShootTargetsWallDirection;
import zip.nebula.client.feature.dungeonutils.qol.ItemTimersFeature;
import zip.nebula.client.mixins.world.MixinLocalPlayer;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.math.BowStats;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.world.WorldUtils;

public final class ShootTargetsDeviceFeature implements FeatureBase {
    public static final ShootTargetsDeviceFeature INSTANCE = new ShootTargetsDeviceFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(ShootTargetsDeviceFeature.class, "enabled", "getEnabled()Z", 0),
        new PropertyReference1Impl(ShootTargetsDeviceFeature.class, "auto", "getAuto()Z", 0),
        new PropertyReference1Impl(ShootTargetsDeviceFeature.class, "mode", "getMode()I", 0),
        new PropertyReference1Impl(ShootTargetsDeviceFeature.class, "delay", "getDelay()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(ShootTargetsDeviceFeature.class, "rotationSpeed", "getRotationSpeed()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(ShootTargetsDeviceFeature.class, "targetColor", "getTargetColor()Ljava/awt/Color;", 0),
        new PropertyReference1Impl(ShootTargetsDeviceFeature.class, "hitColor", "getHitColor()Ljava/awt/Color;", 0),
        new PropertyReference1Impl(ShootTargetsDeviceFeature.class, "throughWalls", "getThroughWalls()Z", 0)
    };
    public static final SettingCategory shootTargetsDeviceCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        DungeonSolversModule.INSTANCE.getConfigManager(), "Shoot Targets Device", null, 2, null
    );
    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Enable Shoot Targets Solver", null, null, resetOnChange(), 12, null
    );
    public static final ToggleSetting autoDelegate = INSTANCE.toggleSetting(
        false,
        "Auto Shoot Targets",
        "With a Terminator, spams the gaps between the targets so the side arrows hit them.",
        () -> !INSTANCE.getEnabled(),
        resetOnChange()
    );
    public static final DropdownSetting modeDelegate;
    public static final SliderSetting delaySetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 200, "Shot Delay", "Between shots at the lit target with bows other than the Terminator.",
        50, 1000, 0, null, () -> !INSTANCE.getEnabled() || !INSTANCE.getAuto(), null, 352, null
    );
    public static final SliderSetting rotationSpeedSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.1, 3.0, 1, null,
        () -> !INSTANCE.getEnabled() || !INSTANCE.getAuto() || INSTANCE.getMode() != 0, null, 324, null
    );
    public static final ColorSetting targetColorSetting = FeatureBase.colorSettingWithDefaults(
        INSTANCE, Color.GREEN, "Target Color", null, () -> !INSTANCE.getEnabled(), null, 20, null
    );
    public static final ColorSetting hitColorSetting = FeatureBase.colorSettingWithDefaults(
        INSTANCE, Color.RED, "Hit Target Color", null, () -> !INSTANCE.getEnabled(), null, 20, null
    );
    public static final ToggleSetting throughWallsSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Render Through Walls", null, () -> !INSTANCE.getEnabled(), null, 20, null
    );
    public static final List<Integer> ITEMS;
    public static final List<BlockPos> ACTIVE_ITEMS;
    public static final BlockPos ANCHOR_POS;
    public static final Map<BlockPos, Block> ENTRIES_BY_KEY;
    public static Boolean flag;
    public static final Set<BlockPos> TRACKED_SET;
    public static final CooldownTimer cooldownTimer;
    public static final CooldownTimer activeCooldownTimer;
    public static BlockPos targetPos;
    public static boolean active;
    public static ShootTargetsWallDirection wallDirection;
    public static Integer count;
    public static boolean currentActive;
    public static int counter;
    public static int activeCounter;
    public static final HashMap<ShootTargetsRowKey, Rotation> cacheMap;
    public static BlockPos activeTargetPos;
    public static Rotation rotation;
    public static boolean primaryActive;
    public static boolean secondaryActive;
    public static int currentCounter;

    static {
        modeDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE, 0, "Auto Mode", null, new String[]{"Legit", "Silent"},
            () -> !INSTANCE.getEnabled() || !INSTANCE.getAuto(), resetOnChange(), 4, null
        );
        ITEMS = ShootTargetsTrajectoryHelper.ROW_YS;
        ACTIVE_ITEMS = ShootTargetsTrajectoryHelper.TARGET_POSITIONS;
        ANCHOR_POS = new BlockPos(63, 127, 35);
        ENTRIES_BY_KEY = new LinkedHashMap<>();
        TRACKED_SET = new LinkedHashSet<>();
        cooldownTimer = new CooldownTimer(DurationKt.toDuration(200, DurationUnit.MILLISECONDS));
        activeCooldownTimer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
        currentActive = true;
        activeCounter = -2;
        cacheMap = new HashMap<>();
    }

    private static Function1 resetOnChange() {
        return ignored -> {
            INSTANCE.resetTargetsDevice();
            return Unit.INSTANCE;
        };
    }

    @Subscribe
    public final void onPost(PacketProcessEvent.Post post) {
        if (!this.shouldTargetsDeviceFast()) {
            return;
        }
        Packet<?> packet = post.getPacket();
        if (packet instanceof ClientboundBlockUpdatePacket blockUpdate) {
            this.matchesBlockPos(blockUpdate.getPos(), blockUpdate.getBlockState());
        } else if (packet instanceof ClientboundSectionBlocksUpdatePacket sectionUpdate) {
            sectionUpdate.runUpdates((BiConsumer<BlockPos, BlockState>) this::matchesBlockPos);
        }
    }

    @Subscribe
    public final void onPre(HandleKeybindsEvent.Pre pre) {
        if (!this.shouldTargetsDeviceFast()
            || !this.getAuto()
            || active
            || !this.hasTargetsDevice()
            || !DungeonDeviceDetector.INSTANCE.shouldDeviceDetectorNow()
            || !ShortbowEtherwarpSolver.COMPANION.isShortbow(MinecraftAccessor.getPlayer().getMainHandItem())
            || ItemTimersFeature.INSTANCE.isSecondaryActive()) {
            return;
        }
        if (!this.isHoldingTerminatorWithSideArrows() || !Objects.equals(flag, true) || !this.tryShootTerminatorGap()) {
            this.tryShootSingleLitTarget();
        }
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.resetTargetsDevice();
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (!this.shouldTargetsDeviceFast()) {
            this.resetTargetsDevice();
            return;
        }
        counter++;
        this.syncInitialBlockStates();

        if (!active && DungeonDeviceDetector.INSTANCE.canPosition(WorldUtils.centerOf(ANCHOR_POS), "Active")) {
            this.markDeviceCompleted();
        }

        boolean onPlatform = this.hasTargetsDevice();
        if (!onPlatform) {
            targetPos = null;
            this.resetWallSelection();
            this.resetAimState();
        }
        if (!this.getAuto()
            || !onPlatform
            || !DungeonDeviceDetector.INSTANCE.shouldDeviceDetectorNow()
            || !ShortbowEtherwarpSolver.COMPANION.isShortbow(MinecraftAccessor.getPlayer().getMainHandItem())) {
            this.resetAimState();
        }
        if (targetPos != null) {
            boolean stillLit = Objects.equals(MinecraftAccessor.getLevel().getBlockState(targetPos).getBlock(), Blocks.EMERALD_BLOCK);
            if (!stillLit || CooldownTimer.hasElapsedWithDefaults(activeCooldownTimer, false, 1, null)) {
                targetPos = null;
            }
        }
    }

    private void syncInitialBlockStates() {
        for (BlockPos pos : CollectionsKt.plus(ACTIVE_ITEMS, ANCHOR_POS)) {
            if (!MinecraftAccessor.getLevel().getChunkSource().hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) {
                continue;
            }
            boolean needsSync = Objects.equals(pos, ANCHOR_POS) ? flag == null : !ENTRIES_BY_KEY.containsKey(pos);
            if (needsSync) {
                this.matchesBlockPos(pos, MinecraftAccessor.getLevel().getBlockState(pos));
            }
        }
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        if (!this.shouldTargetsDeviceFast() || active) {
            return;
        }
        boolean depthTest = !INSTANCE.getThroughWalls();
        for (BlockPos pos : ACTIVE_ITEMS) {
            if (Objects.equals(MinecraftAccessor.getLevel().getBlockState(pos).getBlock(), Blocks.EMERALD_BLOCK)) {
                DungeonDeviceDetector.INSTANCE.handleRenderDEvent(render3DEvent, pos, INSTANCE.getTargetColor(), depthTest);
            } else if (TRACKED_SET.contains(pos)) {
                DungeonDeviceDetector.INSTANCE.handleRenderDEvent(render3DEvent, pos, INSTANCE.getHitColor(), depthTest);
            }
        }
    }

    @Subscribe
    public final void onDungeonSectionCompletionEvent(DungeonSectionCompletionEvent event) {
        if (!this.shouldTargetsDeviceFast() || !Objects.equals(event.getType(), "device")) {
            return;
        }
        if (isCompletedByPlayerOnPlatform(event.getName())
            || DungeonDeviceDetector.INSTANCE.canPosition(WorldUtils.centerOf(ANCHOR_POS), "Active")) {
            this.markDeviceCompleted();
        }
    }

    private static boolean isCompletedByPlayerOnPlatform(String playerName) {
        for (AbstractClientPlayer player : MinecraftAccessor.getLevel().players()) {
            if (Objects.equals(player.getName().getString(), playerName)
                && ShootTargetsTrajectoryHelper.isOnPlatform(player.position())) {
                return true;
            }
        }
        return false;
    }

    @Subscribe(priority = Integer.MIN_VALUE)
    public final void onSend(PacketEvent.Send send) {
        if (send.isCancelled()
            || !MinecraftAccessor.getInstance().isSameThread()
            || !this.shouldTargetsDeviceFast()
            || active
            || !this.hasTargetsDevice()
            || !ShortbowEtherwarpSolver.COMPANION.isShortbow(MinecraftAccessor.getPlayer().getMainHandItem())
            || this.isHoldingTerminatorWithSideArrows()) {
            return;
        }
        Rotation shotRotation = extractPacketShotRotation(send.getPacket());
        if (shotRotation == null) {
            return;
        }
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        BlockPos hitLitPos = ShootTargetsTrajectoryHelper.findHitLitTarget(eyePos, shotRotation, this.resolveShortbowSpec(), ACTIVE_ITEMS);
        if (hitLitPos != null) {
            targetPos = hitLitPos;
            activeCooldownTimer.reset();
            cooldownTimer.reset();
            this.resetAimState();
        }
    }

    private static Rotation extractPacketShotRotation(Packet<?> packet) {
        if (packet instanceof ServerboundUseItemPacket usePacket) {
            return usePacket.getHand() == InteractionHand.MAIN_HAND ? new Rotation(usePacket.getYRot(), usePacket.getXRot()) : null;
        }
        if (packet instanceof ServerboundSwingPacket swingPacket && swingPacket.getHand() == InteractionHand.MAIN_HAND) {
            MixinLocalPlayer player = (MixinLocalPlayer) MinecraftAccessor.getPlayer();
            return new Rotation(player.getYRotLast(), player.getXRotLast());
        }
        return null;
    }

    private void matchesBlockPos(BlockPos pos, BlockState blockState) {
        if (Objects.equals(pos, ANCHOR_POS)) {
            boolean powered = blockState.hasProperty(BlockStateProperties.POWER) && blockState.getValue(BlockStateProperties.POWER) > 0;
            if (flag != null && !Objects.equals(flag, powered)) {
                TRACKED_SET.clear();
                targetPos = null;
                this.resetWallSelection();
                this.resetAimState();
            }
            flag = powered;
            return;
        }
        if (!ACTIVE_ITEMS.contains(pos)) {
            return;
        }
        Block previousBlock = ENTRIES_BY_KEY.put(pos.immutable(), blockState.getBlock());
        if (Objects.equals(blockState.getBlock(), Blocks.EMERALD_BLOCK)) {
            TRACKED_SET.remove(pos);
            return;
        }
        if (Objects.equals(previousBlock, Blocks.EMERALD_BLOCK) && Objects.equals(blockState.getBlock(), Blocks.DYED_TERRACOTTA.blue())) {
            TRACKED_SET.add(pos.immutable());
        }
        if (Objects.equals(targetPos, pos)) {
            targetPos = null;
        }
        if (Objects.equals(activeTargetPos, pos)) {
            this.resetAimState();
        }
    }

    private boolean tryShootTerminatorGap() {
        ShootTargetsWallDirection chosenWall = this.resolveWallDirection();
        List<Integer> openRows = this.collectOpenRows(chosenWall);
        if (openRows.isEmpty()) {
            return false;
        }
        int targetRow = (count != null && openRows.contains(count))
            ? count
            : ShootTargetsTrajectoryHelper.findNearestRow(chosenWall, openRows);
        if (count == null || targetRow != count) {
            count = targetRow;
            currentActive = targetRow != openRows.get(openRows.size() - 1);
        }

        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        BowStats bowStats = this.resolveShortbowSpec();
        List<BlockPos> rowTargets = this.collectOpenRowTargets(chosenWall, targetRow);
        Rotation aimRot = ShootTargetsTrajectoryHelper.resolveCachedTerminatorRotation(
            cacheMap, eyePos, chosenWall, targetRow, rowTargets, bowStats
        );
        if (aimRot == null) {
            return false;
        }
        if (this.isLegitMode()) {
            this.beginContinuousRotation(aimRot);
        }
        if (counter - activeCounter < 2) {
            return true;
        }
        return this.fireTerminatorShot(eyePos, aimRot, rowTargets, bowStats, openRows);
    }

    private boolean fireTerminatorShot(
        Vec3 eyePos,
        Rotation aimRot,
        List<BlockPos> rowTargets,
        BowStats bowStats,
        List<Integer> openRows
    ) {
        if (this.isLegitMode()) {
            if (!ShootTargetsTrajectoryHelper.canHitAllTargets(eyePos, Rotation.COMPANION.getRotationSecondary(), rowTargets, bowStats)) {
                return true;
            }
            PlayerInteractionUtil.useItemDefault(null, 1, null);
        } else {
            ShortbowEtherwarpSolver.COMPANION.sendUseItemPacket(aimRot);
        }
        activeCounter = counter;
        this.advanceOscillatingRow(openRows);
        return true;
    }

    private void tryShootSingleLitTarget() {
        if (targetPos != null) {
            return;
        }
        cooldownTimer.setBaseDuration(DurationKt.toDuration(this.getDelay().longValue(), DurationUnit.MILLISECONDS));
        if (!CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)) {
            return;
        }
        BlockPos nearestLit = ShootTargetsTrajectoryHelper.findNearestLitTarget(ACTIVE_ITEMS);
        if (nearestLit == null) {
            this.resetAimState();
            return;
        }

        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        BowStats bowStats = this.resolveShortbowSpec();
        Rotation aimRot = ShootTargetsTrajectoryHelper.resolveSingleTargetRotation(eyePos, nearestLit, bowStats);
        if (aimRot == null) {
            return;
        }
        if (!this.isLegitMode()) {
            ShortbowEtherwarpSolver.COMPANION.sendUseItemPacket(aimRot);
            return;
        }
        if (!this.ensureSingleTargetAimReady(nearestLit, aimRot)) {
            return;
        }
        MixinLocalPlayer player = (MixinLocalPlayer) MinecraftAccessor.getPlayer();
        Rotation lastSentRot = new Rotation(player.getYRotLast(), player.getXRotLast());
        if (ShootTargetsTrajectoryHelper.canHitSingleTarget(eyePos, Rotation.COMPANION.getRotationSecondary(), nearestLit, bowStats)
            && ShootTargetsTrajectoryHelper.canHitSingleTarget(eyePos, lastSentRot, nearestLit, bowStats)) {
            PlayerInteractionUtil.useItemDefault(null, 1, null);
        } else {
            this.resetAimState();
        }
    }

    private ShootTargetsWallDirection resolveWallDirection() {
        ShootTargetsWallDirection baseWall = wallDirection != null ? wallDirection : this.selectInitialWall();
        BlockPos litEmerald = findFirstLitTarget();
        ShootTargetsWallDirection resolved;
        if (litEmerald != null && litEmerald.getX() == baseWall.opposite().getTargetX()) {
            resolved = baseWall.opposite();
        } else if (this.countRemainingInColumn(baseWall.getTargetX()) == 0
            && this.countRemainingInColumn(baseWall.opposite().getTargetX()) > 0) {
            resolved = baseWall.opposite();
        } else {
            resolved = baseWall;
        }
        if (resolved != wallDirection) {
            wallDirection = resolved;
            count = null;
        }
        return resolved;
    }

    private ShootTargetsWallDirection selectInitialWall() {
        int eastRemaining = this.countRemainingInColumn(ShootTargetsWallDirection.EAST.getTargetX());
        int westRemaining = this.countRemainingInColumn(ShootTargetsWallDirection.WEST.getTargetX());
        if (eastRemaining != westRemaining) {
            return eastRemaining > westRemaining ? ShootTargetsWallDirection.EAST : ShootTargetsWallDirection.WEST;
        }
        float eastDist = ShootTargetsTrajectoryHelper.computeWallViewDistance(ShootTargetsWallDirection.EAST);
        float westDist = ShootTargetsTrajectoryHelper.computeWallViewDistance(ShootTargetsWallDirection.WEST);
        return Float.compare(eastDist, westDist) <= 0 ? ShootTargetsWallDirection.EAST : ShootTargetsWallDirection.WEST;
    }

    private static BlockPos findFirstLitTarget() {
        for (BlockPos pos : ACTIVE_ITEMS) {
            if (Objects.equals(MinecraftAccessor.getLevel().getBlockState(pos).getBlock(), Blocks.EMERALD_BLOCK)) {
                return pos;
            }
        }
        return null;
    }

    private int countRemainingInColumn(int x) {
        int remaining = 0;
        for (int rowY : ITEMS) {
            if (!TRACKED_SET.contains(new BlockPos(x, rowY, 50))) {
                remaining++;
            }
        }
        return remaining;
    }

    private List<Integer> collectOpenRows(ShootTargetsWallDirection wallDir) {
        List<Integer> openRows = new ArrayList<>();
        for (int rowY : ITEMS) {
            if (!this.collectOpenRowTargets(wallDir, rowY).isEmpty()) {
                openRows.add(rowY);
            }
        }
        return openRows;
    }

    private List<BlockPos> collectOpenRowTargets(ShootTargetsWallDirection wallDir, int rowY) {
        List<BlockPos> result = new ArrayList<>(2);
        BlockPos outer = new BlockPos(wallDir.getTargetX(), rowY, 50);
        BlockPos center = new BlockPos(66, rowY, 50);
        if (!TRACKED_SET.contains(outer)) {
            result.add(outer);
        }
        if (!TRACKED_SET.contains(center)) {
            result.add(center);
        }
        return result;
    }

    private void advanceOscillatingRow(List<Integer> openRows) {
        if (openRows.size() < 2) {
            return;
        }
        int lastIndex = openRows.size() - 1;
        int currentIndex = openRows.indexOf(count);
        if (currentActive && currentIndex == lastIndex) {
            currentActive = false;
        } else if (!currentActive && currentIndex <= 0) {
            currentActive = true;
        }
        count = openRows.get(RangesKt.coerceIn(currentIndex + (currentActive ? 1 : -1), 0, lastIndex));
    }

    private boolean ensureSingleTargetAimReady(BlockPos pos, Rotation targetRotation) {
        if (!Objects.equals(activeTargetPos, pos)) {
            this.resetAimState();
            activeTargetPos = pos;
        }
        if (primaryActive) {
            return true;
        }
        if (RotationController.INSTANCE.isRunning()) {
            return false;
        }
        int generation = currentCounter;
        secondaryActive = true;
        RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new ExactAim(targetRotation),
            new AimSettings(this.getRotationSpeed().doubleValue() * 0.3, false,
                () -> onSingleAimCancelled(generation), () -> onSingleAimFinished(generation)),
            false, 4, null
        );
        return false;
    }

    private void beginContinuousRotation(Rotation targetRotation) {
        if (Objects.equals(rotation, targetRotation) || (RotationController.INSTANCE.isRunning() && !secondaryActive)) {
            return;
        }
        boolean replaceRunning = rotation != null;
        activeTargetPos = null;
        rotation = targetRotation;
        primaryActive = false;
        int generation = ++currentCounter;
        secondaryActive = true;
        RotationController.INSTANCE.computeRotationHandle(
            new ExactAim(targetRotation),
            new AimSettings(this.getRotationSpeed().doubleValue() * 0.3, false,
                () -> onContinuousAimCancelled(generation), () -> onContinuousAimFinished(generation)),
            replaceRunning
        );
    }

    private static void onSingleAimFinished(int generation) {
        if (generation == currentCounter) {
            primaryActive = true;
            secondaryActive = false;
        }
    }

    private static void onSingleAimCancelled(int generation) {
        if (generation == currentCounter) {
            secondaryActive = false;
            INSTANCE.resetAimState();
        }
    }

    private static void onContinuousAimCancelled(int generation) {
        if (generation == currentCounter) {
            secondaryActive = false;
            rotation = null;
        }
    }

    private static void onContinuousAimFinished(int generation) {
        if (generation == currentCounter) {
            secondaryActive = false;
        }
    }

    private void markDeviceCompleted() {
        active = true;
        targetPos = null;
        this.resetWallSelection();
        this.resetAimState();
    }

    private void resetWallSelection() {
        wallDirection = null;
        count = null;
    }

    private void resetAimState() {
        if (secondaryActive) {
            RotationController.INSTANCE.stopTask();
        }
        secondaryActive = false;
        primaryActive = false;
        activeTargetPos = null;
        rotation = null;
        currentCounter++;
    }

    public final void resetTargetsDevice() {
        this.resetAimState();
        TRACKED_SET.clear();
        ENTRIES_BY_KEY.clear();
        cacheMap.clear();
        flag = null;
        targetPos = null;
        active = false;
        this.resetWallSelection();
        activeCounter = -2;
        cooldownTimer.reset();
        activeCooldownTimer.reset();
    }

    private boolean shouldTargetsDeviceFast() {
        return this.getEnabled() && DungeonDeviceDetector.INSTANCE.hasDeviceDetector();
    }

    private boolean hasTargetsDevice() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return player != null && ShootTargetsTrajectoryHelper.isOnPlatform(player.position()) && player.onGround();
    }

    private boolean isLegitMode() {
        return this.getMode() == 0;
    }

    private boolean isHoldingTerminatorWithSideArrows() {
        return Objects.equals(SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getMainHandItem()), "TERMINATOR")
            && this.resolveShortbowSpec().getSideArrows() != null;
    }

    private BowStats resolveShortbowSpec() {
        return BowStats.COMPANION.resolveBowStatsForLabel(SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getMainHandItem()));
    }

    @Override
    public SettingCategory getSettingCategory() {
        return shootTargetsDeviceCategory;
    }

    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private boolean getAuto() {
        return (Boolean) autoDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private int getMode() {
        return ((Number) modeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
    }

    private Number getDelay() {
        return (Number) delaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    private Number getRotationSpeed() {
        return (Number) rotationSpeedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    private Color getTargetColor() {
        return (Color) targetColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    private Color getHitColor() {
        return (Color) hitColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    private boolean getThroughWalls() {
        return (Boolean) throughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }
}
