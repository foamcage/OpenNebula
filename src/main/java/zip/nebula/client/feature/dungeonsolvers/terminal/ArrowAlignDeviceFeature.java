package zip.nebula.client.feature.dungeonsolvers.terminal;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.world.InteractionResult.Success;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.render.WorldRender3D;

public final class ArrowAlignDeviceFeature implements FeatureBase {
    public static final ArrowAlignDeviceFeature INSTANCE = new ArrowAlignDeviceFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(ArrowAlignDeviceFeature.class, "enabled", "getEnabled()Z", 0),
        new PropertyReference1Impl(ArrowAlignDeviceFeature.class, "blockWrongClicks", "getBlockWrongClicks()Z", 0),
        new PropertyReference1Impl(ArrowAlignDeviceFeature.class, "auto", "getAuto()Z", 0),
        new PropertyReference1Impl(ArrowAlignDeviceFeature.class, "mode", "getMode()I", 0),
        new PropertyReference1Impl(ArrowAlignDeviceFeature.class, "reach", "getReach()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(ArrowAlignDeviceFeature.class, "delay", "getDelay()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(ArrowAlignDeviceFeature.class, "depth", "getDepth()Z", 0)
    };
    public static final SettingCategory arrowAlignDeviceCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        DungeonSolversModule.INSTANCE.getConfigManager(),
        "Arrow Align Device",
        null,
        2,
        null
    );
    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        false,
        "Enable Arrow Align Solver",
        null,
        null,
        (Function1) boolVal -> ArrowAlignDeviceFeature.handleAlignDeviceNow((Boolean) boolVal),
        12,
        null
    );
    public static final ToggleSetting blockWrongClicksSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        false,
        "Block Wrong Clicks",
        "Sneak to bypass.",
        (Function0) ArrowAlignDeviceFeature::shouldAlignDeviceSafe,
        null,
        16,
        null
    );
    public static final ToggleSetting autoSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        false,
        "Auto Arrow Align",
        null,
        (Function0) ArrowAlignDeviceFeature::shouldAlignDeviceFast,
        (Function1) boolVal -> ArrowAlignDeviceFeature.handleAlignDeviceAlt((Boolean) boolVal),
        4,
        null
    );
    public static final DropdownSetting modeDelegate;
    public static final SliderSetting reachSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        4.5,
        "Reach",
        null,
        2.0,
        6.0,
        1,
        null,
        (Function0) ArrowAlignDeviceFeature::shouldAlignDeviceCached,
        null,
        324,
        null
    );
    public static final SliderSetting delaySetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        150,
        "Click Delay",
        null,
        50,
        1000,
        0,
        null,
        (Function0) ArrowAlignDeviceFeature::shouldAlignDevice,
        null,
        356,
        null
    );
    public static final ToggleSetting depthSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        false,
        "Depth Check",
        null,
        (Function0) ArrowAlignDeviceFeature::shouldAlignDeviceDirect,
        null,
        20,
        null
    );
    public static final TrackedFrame[] trackedFrameArray = new TrackedFrame[25];
    public static final AABB REGION_BOUNDS = new AABB(-2.1, 120.0, 75.0, -0.9, 125.0, 80.0);
    public static final Vec3 TARGET_POSITION = new Vec3(0.5, 122.0, 77.5);
    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(150, DurationUnit.MILLISECONDS));
    public static List<Integer> items;
    public static boolean active;

    static {
        modeDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE,
            0,
            "Auto Mode",
            null,
            new String[]{"Aura", "Triggerbot"},
            (Function0) ArrowAlignDeviceFeature::shouldAlignDeviceNext,
            (Function1) number -> ArrowAlignDeviceFeature.handleAlignDevice(KotlinReflectBridge.unboxInt(number)),
            4,
            null
        );
    }

    public static final Unit handleAlignDevice(int idx) {
        INSTANCE.updateAlignDeviceNow();
        return Unit.INSTANCE;
    }

    public static final Unit handleAlignDeviceAlt(boolean flag) {
        INSTANCE.updateAlignDeviceNow();
        return Unit.INSTANCE;
    }

    public static final Unit handleAlignDeviceNow(boolean flag) {
        INSTANCE.updateAlignDeviceNow();
        return Unit.INSTANCE;
    }

    public static final boolean shouldAlignDevice() {
        return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
    }

    public static final boolean shouldAlignDeviceSafe() {
        return !INSTANCE.getEnabled();
    }

    public static final boolean shouldAlignDeviceDirect() {
        return !INSTANCE.getEnabled();
    }

    public static final boolean shouldAlignDeviceFast() {
        return !INSTANCE.getEnabled();
    }

    public static final boolean shouldAlignDeviceCached() {
        return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
    }

    public static final boolean shouldAlignDeviceNext() {
        return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
    }

    @Subscribe
    public final void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
        if (startUseItem.isCancelled() || !this.shouldAlignDeviceNow() || !this.shouldAlignDeviceActive() || items == null) {
            return;
        }
        if (!(startUseItem.getHitResult() instanceof EntityHitResult entityHit)) {
            return;
        }
        TrackedFrame tracked = this.findMatchedTrackedFrame(entityHit.getEntity());
        if (tracked == null) {
            return;
        }

        Integer gridIndex = this.resolveBlockPos(tracked.getItemFrame().blockPosition());
        if (gridIndex == null) {
            return;
        }
        int targetRotation = items.get(gridIndex);
        if (targetRotation < 0) {
            return;
        }

        tracked.updateTrackedFrame();
        if (ArrowAlignSolver.INSTANCE.resolveArrowAlign(tracked.getTrackedFrame(), targetRotation) == 0) {
            startUseItem.cancel();
        }
    }

    @Subscribe(priority = Integer.MIN_VALUE)
    public final void onSend(PacketEvent.Send send) {
        if (send.isCancelled() || !MinecraftAccessor.getInstance().isSameThread() || !this.shouldAlignDeviceNow() || items == null) {
            return;
        }
        if (!(send.getPacket() instanceof ServerboundInteractPacket interactPacket)) {
            return;
        }

        Entity entity = MinecraftAccessor.getLevel().getEntity(interactPacket.entityId());
        TrackedFrame tracked = this.findMatchedTrackedFrame(entity);
        if (tracked == null) {
            return;
        }

        Integer gridIndex = this.resolveBlockPos(tracked.getItemFrame().blockPosition());
        if (gridIndex == null || items.get(gridIndex) < 0) {
            return;
        }

        tracked.updateTrackedFrame();
        tracked.getArrowAlignCellState().updateCellState();
        tracked.setCooldownTimer(new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS)));
    }

    private TrackedFrame findMatchedTrackedFrame(Entity entity) {
        if (!(entity instanceof ItemFrame frame) || !isValidArrowFrame(frame)) {
            return null;
        }
        Integer idx = this.resolveBlockPos(frame.blockPosition());
        if (idx == null) {
            return null;
        }
        TrackedFrame tracked = trackedFrameArray[idx];
        return tracked != null && tracked.getItemFrame() == frame ? tracked : null;
    }

    private static boolean isValidArrowFrame(ItemFrame frame) {
        return frame.isAlive() && !frame.isRemoved() && Objects.equals(frame.getItem().getItem(), Items.ARROW);
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        if (!this.shouldAlignDeviceNow() || active || items == null) {
            return;
        }
        List<Integer> pattern = items;
        for (int i = 0; i < trackedFrameArray.length; i++) {
            TrackedFrame tracked = trackedFrameArray[i];
            if (tracked == null) {
                continue;
            }
            int remainingClicks = ArrowAlignSolver.INSTANCE.resolveArrowAlign(tracked.getTrackedFrame(), pattern.get(i));
            if (remainingClicks == 0) {
                continue;
            }
            Color color = switch (remainingClicks) {
                case 1, 2 -> Color.GREEN;
                case 3, 4 -> Color.YELLOW;
                default -> Color.RED;
            };
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE,
                render3DEvent,
                tracked.getItemFrame().position().add(0.15, 0.0, 0.0),
                Component.literal(String.valueOf(remainingClicks)),
                color,
                INSTANCE.getDepth(),
                0.0,
                false,
                0.0F,
                null,
                240,
                null
            );
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (!this.shouldAlignDeviceNow()) {
            this.updateAlignDeviceNow();
            return;
        }
        if (MinecraftAccessor.getPlayer().position().distanceToSqr(TARGET_POSITION) > 1600.0) {
            this.updateAlignDevice();
            return;
        }

        if (DungeonDeviceDetector.canDungeonDeviceDetector(DungeonDeviceDetector.INSTANCE, TARGET_POSITION, null, 2, null)) {
            active = true;
        }

        ItemFrame[] scannedFrames = this.scanFramesInWorld();
        List<Integer> currentStates = new ArrayList<>(trackedFrameArray.length);
        for (int i = 0; i < trackedFrameArray.length; i++) {
            ItemFrame frame = scannedFrames[i];
            if (frame == null) {
                trackedFrameArray[i] = null;
            } else if (trackedFrameArray[i] == null || trackedFrameArray[i].getItemFrame() != frame) {
                trackedFrameArray[i] = new TrackedFrame(frame);
            } else {
                trackedFrameArray[i].updateTrackedFrame();
            }
            currentStates.add(trackedFrameArray[i] != null ? trackedFrameArray[i].getTrackedFrame() : -1);
        }
        items = ArrowAlignSolver.INSTANCE.collectItems(currentStates);
    }

    private ItemFrame[] scanFramesInWorld() {
        ItemFrame[] result = new ItemFrame[25];
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(REGION_BOUNDS);
        for (Object obj : KotlinResultUtils.iterable(sequence)) {
            if (obj instanceof ItemFrame frame && isValidArrowFrame(frame)) {
                Integer idx = this.resolveBlockPos(frame.blockPosition());
                if (idx != null) {
                    result[idx] = frame;
                }
            }
        }
        return result;
    }

    @Subscribe
    public final void onPre(HandleKeybindsEvent.Pre pre) {
        if (!this.shouldAlignDeviceNow()
            || !this.getAuto()
            || active
            || !DungeonDeviceDetector.INSTANCE.shouldDeviceDetectorNow()
            || items == null) {
            return;
        }

        List<Integer> pattern = items;
        for (TrackedFrame tracked : trackedFrameArray) {
            if (tracked != null) {
                tracked.updateTrackedFrame();
            }
        }

        timeoutTimer.setBaseDuration(DurationKt.toDuration(this.getDelay().longValue(), DurationUnit.MILLISECONDS));
        if (!CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
            return;
        }

        int totalRemaining = computeTotalRemainingClicks(pattern);
        int allowedClicks = totalRemaining - (DungeonDeviceDetector.INSTANCE.shouldDeviceDetector() ? 0 : 1);
        if (allowedClicks > 0) {
            this.tryAutoClickNextFrame(pattern, allowedClicks);
        }
    }

    private static int computeTotalRemainingClicks(List<Integer> pattern) {
        int total = 0;
        for (int i = 0; i < trackedFrameArray.length; i++) {
            int state = trackedFrameArray[i] != null ? trackedFrameArray[i].getTrackedFrame() : -1;
            total += ArrowAlignSolver.INSTANCE.resolveArrowAlign(state, pattern.get(i));
        }
        return total;
    }

    private void tryAutoClickNextFrame(List<Integer> pattern, int allowedClicks) {
        for (int i = 0; i < trackedFrameArray.length; i++) {
            TrackedFrame tracked = trackedFrameArray[i];
            if (tracked == null || !MobHeadTextureUtil.matchesEntityAlt(tracked.getItemFrame())) {
                continue;
            }
            int clicksForCell = RangesKt.coerceAtMost(
                ArrowAlignSolver.INSTANCE.resolveArrowAlign(tracked.getTrackedFrame(), pattern.get(i)),
                allowedClicks
            );
            if (clicksForCell == 0) {
                continue;
            }
            EntityHitResult hitResult = DungeonDeviceDetector.INSTANCE.computeEntityHitResult(
                tracked.getItemFrame(),
                this.getMode(),
                this.getReach().doubleValue()
            );
            if (hitResult != null) {
                int clicksToPerform = this.getMode() == 0 ? clicksForCell : 1;
                for (int k = 0; k < clicksToPerform; k++) {
                    if (!(PlayerInteractionUtil.interactEntityDefault(hitResult, null, 2, null) instanceof Success)) {
                        return;
                    }
                    timeoutTimer.reset();
                }
                return;
            }
        }
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.updateAlignDeviceNow();
    }

    private Integer resolveBlockPos(BlockPos pos) {
        if (pos.getX() != -2) {
            return null;
        }
        int y = pos.getY();
        int z = pos.getZ();
        if (y < 120 || y >= 125 || z < 75 || z >= 80) {
            return null;
        }
        return (y - 120) + (z - 75) * 5;
    }

    private boolean shouldAlignDeviceNow() {
        return this.getEnabled() && DungeonDeviceDetector.INSTANCE.hasDeviceDetector();
    }

    private boolean shouldAlignDeviceActive() {
        if (!this.getBlockWrongClicks() || MinecraftAccessor.getInstance().options.keyShift.isDown()) {
            return false;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return player == null || !player.isShiftKeyDown();
    }

    private void updateAlignDevice() {
        Arrays.fill(trackedFrameArray, null);
        items = null;
    }

    public final void updateAlignDeviceNow() {
        this.updateAlignDevice();
        timeoutTimer.reset();
        active = false;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return arrowAlignDeviceCategory;
    }

    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private boolean getBlockWrongClicks() {
        return (Boolean) blockWrongClicksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private boolean getAuto() {
        return (Boolean) autoSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    private int getMode() {
        return ((Number) modeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3])).intValue();
    }

    private Number getReach() {
        return (Number) reachSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    private Number getDelay() {
        return (Number) delaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    private boolean getDepth() {
        return (Boolean) depthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    public static final class TrackedFrame {
        public final ItemFrame itemFrame;
        public final ArrowAlignCellState arrowAlignCellState;
        public CooldownTimer cooldownTimer;

        public TrackedFrame(ItemFrame itemFrame) {
            this.itemFrame = itemFrame;
            this.arrowAlignCellState = new ArrowAlignCellState(this.itemFrame.getRotation());
        }

        public final ItemFrame getItemFrame() {
            return this.itemFrame;
        }

        public final int getTrackedFrame() {
            return this.arrowAlignCellState.getCellState();
        }

        public final ArrowAlignCellState getArrowAlignCellState() {
            return this.arrowAlignCellState;
        }

        public final void setCooldownTimer(CooldownTimer cooldownTimer) {
            this.cooldownTimer = cooldownTimer;
        }

        public final void updateTrackedFrame() {
            this.arrowAlignCellState.setCellState(this.itemFrame.getRotation());
            if (this.cooldownTimer != null && CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
                this.arrowAlignCellState.setCellStateNow(this.itemFrame.getRotation());
            }
            if (this.arrowAlignCellState.getActiveCounter() == 0) {
                this.cooldownTimer = null;
            }
        }
    }

    public static final class ArrowAlignCellState {
        public int counter;
        public int activeCounter;

        public ArrowAlignCellState(int rotation) {
            this.counter = rotation & 7;
        }

        public final int getActiveCounter() {
            return this.activeCounter;
        }

        public final int getCellState() {
            return (this.counter + this.activeCounter) & 7;
        }

        public final void updateCellState() {
            this.activeCounter++;
        }

        public final void setCellState(int rotation) {
            int normalized = rotation & 7;
            int delta = (normalized - this.counter) & 7;
            this.counter = normalized;
            this.activeCounter = RangesKt.coerceAtLeast(this.activeCounter - delta, 0);
        }

        public final void setCellStateNow(int rotation) {
            this.counter = rotation & 7;
            this.activeCounter = 0;
        }
    }

    public static final class ArrowAlignSolver {
        public static final ArrowAlignSolver INSTANCE = new ArrowAlignSolver();
        public static final List<List<Integer>> ITEMS = CollectionsKt.listOf(
            new List[]{
                CollectionsKt.listOf(new Integer[]{7, 7, -1, -1, -1, 1, -1, -1, -1, -1, 1, 3, 3, 3, 3, -1, -1, -1, -1, 1, -1, -1, -1, 7, 1}),
                CollectionsKt.listOf(new Integer[]{-1, -1, 7, 7, 5, -1, 7, 1, -1, 5, -1, -1, -1, -1, -1, -1, 7, 5, -1, 1, -1, -1, 7, 7, 1}),
                CollectionsKt.listOf(new Integer[]{7, 7, -1, -1, -1, 1, -1, -1, -1, -1, 1, 3, -1, 7, 5, -1, -1, -1, -1, 5, -1, -1, -1, 3, 3}),
                CollectionsKt.listOf(new Integer[]{5, 3, 3, 3, -1, 5, -1, -1, -1, -1, 7, 7, -1, -1, -1, 1, -1, -1, -1, -1, 1, 3, 3, 3, -1}),
                CollectionsKt.listOf(new Integer[]{5, 3, 3, 3, 3, 5, -1, -1, -1, 1, 7, 7, -1, -1, 1, -1, -1, -1, -1, 1, -1, 7, 7, 7, 1}),
                CollectionsKt.listOf(new Integer[]{7, 7, 7, 7, -1, 1, -1, -1, -1, -1, 1, 3, 3, 3, 3, -1, -1, -1, -1, 1, -1, 7, 7, 7, 1}),
                CollectionsKt.listOf(new Integer[]{-1, -1, -1, -1, -1, 1, -1, 1, -1, 1, 1, -1, 1, -1, 1, 1, -1, 1, -1, 1, -1, -1, -1, -1, -1}),
                CollectionsKt.listOf(new Integer[]{-1, -1, -1, -1, -1, 1, 3, 3, 3, 3, -1, -1, -1, -1, 1, 7, 7, 7, 7, 1, -1, -1, -1, -1, -1}),
                CollectionsKt.listOf(new Integer[]{-1, -1, -1, -1, -1, -1, 1, -1, 1, -1, 7, 1, 7, 1, 3, 1, -1, 1, -1, 1, -1, -1, -1, -1, -1})
            }
        );

        public final List<Integer> collectItems(List<Integer> observed) {
            if (observed.size() != 25) {
                return null;
            }
            List<Integer> uniqueMatch = null;
            for (List<Integer> pattern : ITEMS) {
                if (matchesFramePresence(pattern, observed)) {
                    if (uniqueMatch != null) {
                        return null;
                    }
                    uniqueMatch = pattern;
                }
            }
            return uniqueMatch;
        }

        private static boolean matchesFramePresence(List<Integer> pattern, List<Integer> observed) {
            for (int i = 0; i < pattern.size(); i++) {
                boolean patternEmpty = pattern.get(i) == -1;
                boolean observedEmpty = observed.get(i) == -1;
                if (patternEmpty != observedEmpty) {
                    return false;
                }
            }
            return true;
        }

        public final int resolveArrowAlign(int currentRotation, int targetRotation) {
            return currentRotation >= 0 && targetRotation >= 0 ? (targetRotation - currentRotation) & 7 : 0;
        }
    }
}
