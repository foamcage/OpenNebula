package zip.nebula.client.feature.dojo;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Predicate;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.model.StatusColorTier;
import zip.nebula.client.module.general.DojoModule;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.world.WorldUtils;

public final class MasteryChallengeFeature implements FeatureBase {
    public static final MasteryChallengeFeature INSTANCE = new MasteryChallengeFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(MasteryChallengeFeature.class, "enabled", "getEnabled()Z", 0),
        new PropertyReference1Impl(MasteryChallengeFeature.class, "rotSpeed", "getRotSpeed()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(MasteryChallengeFeature.class, "targetSelection", "getTargetSelection()I", 0),
        new PropertyReference1Impl(MasteryChallengeFeature.class, "shootInAdvance", "getShootInAdvance()Ljava/lang/Number;", 0)
    };
    public static final SettingCategory masteryChallengeCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        DojoModule.INSTANCE.getConfigManager(), "Mastery Challenge", null, 2, null
    );
    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Aimbot", "Auto-aims and shoots wool targets.", null, null, 24, null
    );
    public static final SliderSetting rotSpeedSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 0.6, "Rotation Speed", "Lower = faster aim. 0.6 matches the original 1.8.9 default.", 0.1, 1.0, 1, null, null, null, 448, null
    );
    public static final DropdownSetting targetSelectionDelegate;
    public static final SliderSetting shootInAdvanceSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE,
        250.0,
        "Shoot In Advance",
        "Time in ms to start aiming before a wool turns into a shootable colour.",
        0.0,
        1000.0,
        0,
        null,
        null,
        null,
        480,
        null
    );
    public static final Regex MATCH_PATTERN = new Regex("(\\d):(\\d{3})");
    public static final CooldownTimer context = new CooldownTimer(DurationKt.toDuration(150, DurationUnit.MILLISECONDS));
    public static final Map lookupMap = new LinkedHashMap();
    public static boolean enabled;
    public static MasteryTarget masteryTarget;
    public static UUID uuidSerializer;
    public static RotationHandle contextPrimary;
    public static BlockPos blockPos;
    public static int count = -1;

    static {
        String[] options = new String[]{"Only Red", "Red + Yellow", "All"};
        targetSelectionDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE,
            0,
            "Target Selection",
            "Which wool stages to target. Lower = safer scoring, higher = more shots per round.",
            options,
            null,
            null,
            48,
            null
        );
    }

    @Override
    public SettingCategory getSettingCategory() {
        return masteryChallengeCategory;
    }

    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private Number getRotSpeed() {
        return (Number) rotSpeedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private int getTargetSelection() {
        return ((Number) targetSelectionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
    }

    private Number getShootInAdvance() {
        return (Number) shootInAdvanceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (!this.getEnabled()
            || !DojoArenaState.INSTANCE.isEnabled()
            || DojoArenaState.INSTANCE.getDojoChallengeType() != DojoChallengeType.Mastery) {
            if (enabled) {
                this.updateStatePrimary();
            }
            return;
        }
        enabled = true;
        int currentSelection = this.getTargetSelection();
        if (count != currentSelection) {
            if (count != -1) {
                this.updateState();
            }
            count = currentSelection;
        }
        int selectedSlot = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
        if (selectedSlot == 8) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
            return;
        }
        if (selectedSlot != 0) {
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, 0, false, null, 6, null);
            return;
        }
        MasteryTarget activeTarget = masteryTarget;
        if (activeTarget != null) {
            this.handleActiveMasteryTarget(activeTarget);
            return;
        }
        this.acquireNextMasteryTarget();
    }

    private void handleActiveMasteryTarget(MasteryTarget activeTarget) {
        if (activeTarget.getTimeEntity().isRemoved() || this.resolveGreenEnumForBlockPos(activeTarget.getPos()) == null) {
            masteryTarget = null;
            RotationController.INSTANCE.stopTask();
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
            return;
        }
        this.applyMasteryTarget(activeTarget);
        if (contextPrimary == null || !contextPrimary.isState()) {
            return;
        }
        ItemStack bowStack = MinecraftAccessor.getPlayer().getInventory().getItem(0);
        if (!(bowStack.getItem() instanceof BowItem)) {
            return;
        }
        float powerForTime = BowItem.getPowerForTime(MinecraftAccessor.getPlayer().getTicksUsingItem());
        if (!(powerForTime <= 0.9F)) {
            lookupMap.put(activeTarget.getTimeEntity().getUUID(), System.currentTimeMillis());
            masteryTarget = null;
            context.reset();
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
        }
    }

    private void acquireNextMasteryTarget() {
        if (!CooldownTimer.hasElapsedWithDefaults(context, false, 1, null)) {
            return;
        }
        if (!(MinecraftAccessor.getPlayer().getMainHandItem().getItem() instanceof BowItem)) {
            return;
        }
        InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyUse);
        Function1 expiredFilter = entry -> matchesEntry((Entry) entry);
        lookupMap.entrySet().removeIf(arg -> matchesFunction(expiredFilter, arg));
        List items = this.getItems();
        if (uuidSerializer != null && this.handleTrackedUuidTarget(items, uuidSerializer)) {
            return;
        }
        if (RotationController.INSTANCE.isRunning()) {
            return;
        }
        MasteryTarget shootable = this.resolveMasteryTargetForItems(items);
        if (shootable != null) {
            masteryTarget = shootable;
            this.applyMasteryTarget(shootable);
            return;
        }
        MasteryTarget preAim = this.resolveMasteryTargetForItemsPrimary(items);
        if (preAim != null) {
            uuidSerializer = preAim.getTimeEntity().getUUID();
            this.applyMasteryTarget(preAim);
        }
    }

    private boolean handleTrackedUuidTarget(List items, UUID trackedUuid) {
        MasteryTarget tracked = findTargetByUuid(items, trackedUuid);
        if (tracked == null) {
            uuidSerializer = null;
            RotationController.INSTANCE.stopTask();
            return false;
        }
        if (this.checkNativeMasteryTarget(tracked)) {
            uuidSerializer = null;
            masteryTarget = tracked;
        }
        this.applyMasteryTarget(tracked);
        return true;
    }

    private static MasteryTarget findTargetByUuid(List items, UUID trackedUuid) {
        for (Object item : items) {
            MasteryTarget candidate = (MasteryTarget) item;
            if (Objects.equals(candidate.getTimeEntity().getUUID(), trackedUuid)) {
                return candidate;
            }
        }
        return null;
    }

    private void applyMasteryTarget(MasteryTarget target) {
        if (RotationController.INSTANCE.isRunning()) {
            return;
        }
        AimSettings settings = new AimSettings(
            this.getRotSpeed().doubleValue(),
            true,
            false,
            null,
            () -> processMasteryTarget(target),
            null,
            44,
            null
        );
        contextPrimary = RotationController.INSTANCE.computeRotationHandle(
            new ViewAim(this.computeRotation(target), 0.5F, 2.0F),
            settings,
            !Objects.equals(target.getPos(), blockPos)
        );
        blockPos = target.getPos();
    }

    @Subscribe
    public final void onReceive(PacketEvent.Receive receive) {
        if (MinecraftAccessor.getPlayer() == null
            || !this.getEnabled()
            || !DojoArenaState.INSTANCE.isEnabled()
            || DojoArenaState.INSTANCE.getDojoChallengeType() != DojoChallengeType.Mastery
            || !MinecraftAccessor.getInstance().options.keyUse.isDown()) {
            return;
        }
        int selectedSlot = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
        Packet packet = receive.getPacket();
        if (packet instanceof ClientboundContainerSetSlotPacket slotPacket) {
            if (slotPacket.getContainerId() == 0
                && slotPacket.getSlot() - 36 == selectedSlot
                && slotPacket.getItem().getItem() instanceof BowItem) {
                receive.cancel();
            }
        } else if (packet instanceof ClientboundContainerSetContentPacket contentPacket) {
            int idx = 36 + selectedSlot;
            if (contentPacket.containerId() == 0
                && idx < contentPacket.items().size()
                && contentPacket.items().get(idx).getItem() instanceof BowItem) {
                contentPacket.items().set(idx, MinecraftAccessor.getPlayer().getInventory().getItem(selectedSlot));
            }
        }
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        if (enabled) {
            this.updateStatePrimary();
        }
        lookupMap.clear();
    }

    private void updateState() {
        if (masteryTarget != null || uuidSerializer != null) {
            RotationController.INSTANCE.stopTask();
        }
        if (contextPrimary != null) {
            contextPrimary.processTarget();
        }
        contextPrimary = null;
        blockPos = null;
        masteryTarget = null;
        uuidSerializer = null;
        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
    }

    private void updateStatePrimary() {
        this.updateState();
        count = -1;
        enabled = false;
    }

    private List getItems() {
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        double range = 30.0;
        AABB bounds = new AABB(
            playerPos.x - range - 1.0,
            playerPos.y - range - 1.0,
            playerPos.z - range - 1.0,
            playerPos.x + range + 1.0,
            playerPos.y + range + 1.0,
            playerPos.z + range + 1.0
        );
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        Sequence filtered = SequencesKt.filter(
            SequencesKt.filter(SequencesKt.filter(sequence, ConsumerCallbackPrimary.INSTANCE), new ConsumerCallback(playerPos, range)),
            (Function1) armorStand -> matchesArmorStand((ArmorStand) armorStand)
        );
        return SequencesKt.toList(SequencesKt.mapNotNull(filtered, (Function1) armorStand -> computeMasteryTarget((ArmorStand) armorStand)));
    }

    private MasteryTarget resolveMasteryTargetForItems(List list) {
        return findLowestCountTarget(list, this::checkNativeMasteryTarget);
    }

    private MasteryTarget resolveMasteryTargetForItemsPrimary(List list) {
        return switch (this.getTargetSelection()) {
            case 0 -> findLowestCountTarget(list, target -> target.getColor() != StatusColorTier.Red);
            case 1 -> findLowestCountTarget(list, target -> target.getColor() == StatusColorTier.Green);
            case 2 -> findLowestCountTarget(list, target -> true);
            default -> null;
        };
    }

    private static MasteryTarget findLowestCountTarget(List list, Predicate<MasteryTarget> filter) {
        MasteryTarget best = null;
        int bestCount = Integer.MAX_VALUE;
        for (Object item : list) {
            MasteryTarget candidate = (MasteryTarget) item;
            if (!filter.test(candidate)) {
                continue;
            }
            int candidateCount = candidate.getCount();
            if (best == null || candidateCount < bestCount) {
                best = candidate;
                bestCount = candidateCount;
            }
        }
        return best;
    }

    private long computeTimestamp(MasteryTarget target) {
        Rotation aimRot = Rotation.Companion.invokeWithDefaultsSecondary(
            Rotation.COMPANION, WorldUtils.centerOf(target.getPos()), null, 2, null
        );
        double angularDist = (double) Rotation.COMPANION.getRotationSecondary().computeDistance(aimRot);
        long estimated = MathKt.roundToLong((float) Math.pow(angularDist, (double) 0.9F) * 8.0F);
        return RangesKt.coerceIn(estimated, 2L, 500L);
    }

    private boolean checkNativeMasteryTarget(MasteryTarget target) {
        long aimTime = this.computeTimestamp(target);
        double advanceMs = this.getShootInAdvance().doubleValue();
        int selection = this.getTargetSelection();
        StatusColorTier color = target.getColor();
        if (color == StatusColorTier.Red) {
            return (double) target.getTimeLeft() <= advanceMs + (double) aimTime || selection >= 0;
        }
        if (color == StatusColorTier.Yellow) {
            return selection >= 1 || (double) target.getCount() <= advanceMs + (double) aimTime;
        }
        return selection >= 2 || (double) target.getCount() <= advanceMs + (double) aimTime;
    }

    private Rotation computeRotation(MasteryTarget target) {
        Vec3 center = WorldUtils.centerOf(target.getPos());
        double gravityDrop = MinecraftAccessor.getPlayer().getEyePosition().distanceTo(center) / 20.0;
        return Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, center.add(0.0, gravityDrop, 0.0), null, 2, null);
    }

    private StatusColorTier resolveGreenEnumForBlockPos(BlockPos pos) {
        Block block = MinecraftAccessor.getLevel().getBlockState(pos).getBlock();
        if (Objects.equals(block, Blocks.WOOL.lime())) {
            return StatusColorTier.Green;
        }
        if (Objects.equals(block, Blocks.WOOL.yellow())) {
            return StatusColorTier.Yellow;
        }
        if (Objects.equals(block, Blocks.WOOL.red())) {
            return StatusColorTier.Red;
        }
        return null;
    }

    public static final boolean matchesFunction(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static final void processMasteryTarget(MasteryTarget target) {
        if (Objects.equals(masteryTarget, target)) {
            masteryTarget = null;
        }
    }

    public static final boolean matchesArmorStand(ArmorStand armorStand) {
        return !lookupMap.containsKey(armorStand.getUUID());
    }

    public static final boolean matchesEntry(Entry entry) {
        return System.currentTimeMillis() - ((Number) entry.getValue()).longValue() > 3000L;
    }

    public static final MasteryTarget computeMasteryTarget(ArmorStand armorStand) {
        Component customName = armorStand.getCustomName();
        if (customName == null) {
            return null;
        }
        String text = customName.getString();
        if (text == null) {
            return null;
        }
        MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN, text);
        if (match == null) {
            return null;
        }
        Integer seconds = StringsKt.toIntOrNull((String) match.getGroupValues().get(1));
        Integer millis = StringsKt.toIntOrNull((String) match.getGroupValues().get(2));
        if (seconds == null || millis == null) {
            return null;
        }
        BlockPos woolPos = findNearestWoolPos(armorStand);
        if (woolPos == null) {
            return null;
        }
        StatusColorTier colorTier = INSTANCE.resolveGreenEnumForBlockPos(woolPos);
        if (colorTier == null) {
            return null;
        }
        return new MasteryTarget(colorTier, woolPos, seconds * 1000 + millis, armorStand);
    }

    private static BlockPos findNearestWoolPos(ArmorStand armorStand) {
        BlockPos origin = armorStand.blockPosition();
        Vec3 standPos = armorStand.position();
        BlockPos nearest = null;
        double bestDistSq = Double.MAX_VALUE;
        for (int idx = 0; idx < 27; idx++) {
            int dx = idx / 9 - 1;
            int dz = (idx / 3) % 3 - 1;
            int dy = idx % 3 + 1;
            BlockPos candidate = origin.offset(dx, dy, dz);
            if (!MinecraftAccessor.getLevel().getBlockState(candidate).is(BlockTags.WOOL)) {
                continue;
            }
            double distSq = standPos.distanceToSqr(WorldUtils.centerOf(candidate));
            if (distSq < bestDistSq) {
                nearest = candidate;
                bestDistSq = distSq;
            }
        }
        return nearest;
    }

    public static final class ConsumerCallback implements Function1 {
        public final Vec3 vec;
        public final double distance;

        public ConsumerCallback(Vec3 vec2, double distance2) {
            this.vec = vec2;
            this.distance = distance2;
        }

        public final Boolean resolveFlagForEntity(Entity entity) {
            return entity.position().distanceTo(this.vec) < this.distance;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlagForEntity((Entity) obj);
        }
    }

    public static final class ConsumerCallbackPrimary implements Function1 {
        public static final ConsumerCallbackPrimary INSTANCE = new ConsumerCallbackPrimary();

        public final Boolean resolveFlagForPayload(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlagForPayload(obj);
        }
    }

    public record MasteryTarget(StatusColorTier color, BlockPos pos, int timeLeft, ArmorStand timeEntity) {
        public ArmorStand getTimeEntity() {
            return this.timeEntity;
        }

        public StatusColorTier getColor() {
            return this.color;
        }

        public int getCount() {
            return this.timeLeft + this.color.getCount();
        }

        public BlockPos getPos() {
            return this.pos;
        }

        public int getTimeLeft() {
            return this.timeLeft;
        }
    }
}
