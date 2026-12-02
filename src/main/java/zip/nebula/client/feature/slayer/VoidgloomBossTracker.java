package zip.nebula.client.feature.slayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.feature.slayer.core.SlayerQuestStage;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomBossTelemetryHelper;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomLaserTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.ServerTickClock;
import zip.nebula.client.util.world.WorldUtils;

public final class VoidgloomBossTracker {
    public static final VoidgloomBossTracker INSTANCE = new VoidgloomBossTracker();
    public static final Regex HITS_PATTERN = new Regex("(\\d+) Hits?");
    public static EnderMan enderMan;
    public static Integer index;
    public static UnknownOption currentUnknownOption = UnknownOption.UNKNOWN;
    public static long timestamp;
    public static TimestampHolderPrimary timestampHolderPrimary;
    public static boolean enabled;
    public static Vec3 vec;
    public static List items = CollectionsKt.emptyList();
    public static final List itemsPrimary = new ArrayList();
    public static final List itemsSecondary = itemsPrimary;
    public static Vec3 vecPrimary = Vec3.ZERO;
    public static int tickCounter;
    public static int tickCounterPrimary;
    public static Long elapsedMs;
    public static Long elapsedMsPrimary;
    public static Long elapsedMsSecondary;
    public static boolean enabledPrimary;
    public static Long elapsedMsFallback;
    public static boolean enabledSecondary;
    public static Long elapsedMsExtra;
    public static final ArrayDeque<TimestampHolder> queue = new ArrayDeque<>();
    public static int tickCounterSecondary;
    public static final ArrayDeque<TimestampHolderSecondary> queuePrimary = new ArrayDeque<>();
    public static Vec3 vecSecondary;
    public static long timestampPrimary;

    public EnderMan getEnderMan() { return enderMan; }
    public Integer getIndex() { return index; }
    public UnknownOption getCurrentUnknownOption() { return currentUnknownOption; }
    public long getTimestamp() { return timestamp; }
    public TimestampHolderPrimary getTimestampHolderPrimary() { return timestampHolderPrimary; }
    public boolean isEnabled() { return enabled; }
    public Vec3 getVec() { return vec; }
    public List getItems() { return items; }
    public List getItemsSecondary() { return itemsSecondary; }
    public Vec3 getVecPrimary() { return vecPrimary; }
    public int getTickCounter() { return tickCounter; }
    public int getTickCounterPrimary() { return tickCounterPrimary; }
    public boolean isReadySecondary() { return tickCounterSecondary < 2; }

    public boolean isReady() {
        if (enabledSecondary) {
            return true;
        }
        Long lastThrowTick = elapsedMsExtra;
        return lastThrowTick != null && ServerTickClock.INSTANCE.getTimestampAlt() - lastThrowTick <= 40L;
    }

    public boolean isReadyPrimary() {
        if (enderMan != null || SlayerBossEntityTracker.INSTANCE.getPosition() == null) {
            return false;
        }
        SlayerQuestStage stage = SlayerQuestTracker.INSTANCE.getUiState();
        return stage == SlayerQuestStage.BossSpawning || stage == SlayerQuestStage.BossSpawned;
    }

    public Double getScore() {
        if (index == null) {
            return null;
        }
        TimestampHolderSecondary oldest = queuePrimary.firstOrNull();
        if (oldest == null) {
            return null;
        }
        int hitsDelta = oldest.getCount() - index;
        if (hitsDelta <= 0) {
            return null;
        }
        return (double) index * (double) (ServerTickClock.INSTANCE.getTimestampAlt() - oldest.getTimestamp()) / (double) hitsDelta;
    }

    public Vec3 getVecAlt() {
        EnderMan boss = enderMan;
        if (vecSecondary != null && boss.getVehicle() == null && ServerTickClock.INSTANCE.getTimestampAlt() - timestampPrimary <= 5L) {
            return vecSecondary;
        }
        return boss.position();
    }

    public double resolveDistanceForVec(Vec3 candidatePos) {
        if (enderMan == null || this.isReadySecondary()) {
            return Double.MAX_VALUE;
        }
        Vec3 offset = new Vec3(candidatePos.x - enderMan.getX(), 0.0, candidatePos.z - enderMan.getZ());
        if (offset.lengthSqr() == 0.0) {
            return Double.MAX_VALUE;
        }
        return Math.max(0.0, vecPrimary.dot(offset.normalize()));
    }

    public void updateState() {
        if (MinecraftAccessor.getLevel() == null) {
            return;
        }
        long nowTick = ServerTickClock.INSTANCE.getTimestampAlt();
        this.pruneBrokenGlyphs(nowTick);
        this.updateSummonCentroid(nowTick);

        LivingEntity trackedEntity = SlayerBossEntityTracker.INSTANCE.getLivingEntity();
        EnderMan activeBoss = trackedEntity instanceof EnderMan em && !MobHeadTextureUtil.matchesEntityPrimaryAlt(em) ? em : null;
        enderMan = activeBoss;
        items = CollectionsKt.emptyList();
        if (activeBoss == null) {
            index = null;
            this.transitionPhase(this.isReadyPrimary() ? UnknownOption.SHIELD : UnknownOption.UNKNOWN);
            return;
        }

        this.updateCarriedBeaconState(activeBoss, nowTick);
        TimestampHolder lastSample = queue.lastOrNull();
        if (lastSample == null || nowTick - lastSample.getTimestamp() > 3L) {
            vecPrimary = vecPrimary.scale(0.5);
        }
        index = VoidgloomBossTelemetryHelper.parseHitShieldCount(HITS_PATTERN);
        this.recordShieldHitSample(nowTick);
        this.updateMountedBeamState(activeBoss, nowTick);
        this.transitionPhase(this.resolveCurrentBossPhase(nowTick));
    }

    private void updateMountedBeamState(EnderMan activeBoss, long nowTick) {
        if (activeBoss.getVehicle() == null) {
            return;
        }
        if (elapsedMs == null || nowTick - elapsedMs > 20L) {
            timestampHolderPrimary = new TimestampHolderPrimary(
                nowTick,
                ServerTickClock.INSTANCE.getTimestamp(),
                SlayerBossEntityTracker.INSTANCE.getLivingEntityAlt()
            );
        }
        elapsedMs = nowTick;
        items = VoidgloomBossTelemetryHelper.scanActiveBeamGuardians(activeBoss);
        if (!items.isEmpty()) {
            elapsedMsPrimary = nowTick;
        }
    }

    private UnknownOption resolveCurrentBossPhase(long nowTick) {
        if (this.isBeamPhaseActive(nowTick)) {
            return UnknownOption.BEAMS;
        }
        if (index != null) {
            return UnknownOption.SHIELD;
        }
        if (this.isPhaseSkipWindowActive(nowTick)) {
            return UnknownOption.WINDOW;
        }
        return UnknownOption.DAMAGE;
    }

    private void recordShieldHitSample(long nowTick) {
        Integer currentHits = index;
        if (currentHits == null) {
            queuePrimary.clear();
            return;
        }
        TimestampHolderSecondary prevSample = queuePrimary.lastOrNull();
        if (prevSample != null && currentHits > prevSample.getCount()) {
            queuePrimary.clear();
        }
        queuePrimary.addLast(new TimestampHolderSecondary(nowTick, currentHits));
        while (nowTick - queuePrimary.first().getTimestamp() > 10L) {
            queuePrimary.removeFirst();
        }
    }

    public void applyLabel(String chatMessage) {
        if (chatMessage.startsWith("You have spawned your")) {
            if (!enabledPrimary) {
                NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Summons spawned");
            }
            enabledPrimary = true;
            elapsedMsFallback = null;
        } else if (chatMessage.startsWith("The Seraph recalled your") || chatMessage.startsWith("You have despawned your")) {
            enabledPrimary = false;
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Summons gone: " + chatMessage);
        }
    }

    @SuppressWarnings("unchecked")
    public void executeNativeBlockPos(BlockPos pos, BlockState blockState) {
        if (!Objects.equals(blockState.getBlock(), Blocks.BEACON)) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        EnderMan boss = enderMan;
        if (player == null || boss == null) {
            return;
        }
        Vec3 glyphCenter = WorldUtils.centerOf(pos);
        double distToBoss = glyphCenter.distanceTo(boss.position());
        double distToPlayer = glyphCenter.distanceTo(player.position());
        boolean thrown = this.isReady();
        if (!thrown || distToBoss > 15.0) {
            if (distToPlayer <= 24.0) {
                NebulaChatLogger.logText(
                    VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(),
                    "Foreign glyph ignored (" + NebulaRuntime.computeDistance(distToBoss, 1) + " from the boss, thrown=" + thrown + ")"
                );
            }
            return;
        }
        for (Object item : itemsPrimary) {
            if (Objects.equals(((BlockPosHolder) item).getBlockPos(), pos)) {
                return;
            }
        }
        long tick = ServerTickClock.INSTANCE.getTimestampAlt();
        itemsPrimary.add(new BlockPosHolder(pos.immutable(), tick, ServerTickTracker.INSTANCE.getTotalServerTicks()));
        NebulaChatLogger.logText(
            VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(),
            "Glyph landed " + NebulaRuntime.computeDistance(distToBoss, 1) + " from the boss, " + NebulaRuntime.computeDistance(distToPlayer, 1) + " from me"
        );
    }

    public void updateStatePrimary() {
        if (!itemsPrimary.isEmpty()) {
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Fight reset with " + itemsPrimary.size() + " glyph(s) down");
        }
        enderMan = null;
        index = null;
        queuePrimary.clear();
        currentUnknownOption = UnknownOption.UNKNOWN;
        timestamp = 0L;
        timestampHolderPrimary = null;
        enabled = false;
        vec = null;
        items = CollectionsKt.emptyList();
        itemsPrimary.clear();
        elapsedMs = null;
        elapsedMsPrimary = null;
        elapsedMsSecondary = null;
        enabledPrimary = false;
        elapsedMsFallback = null;
        enabledSecondary = false;
        elapsedMsExtra = null;
        vecSecondary = null;
        this.resetVelocityHistory();
    }

    public void applyEntity(Entity entity) {
        if (entity != SlayerBossEntityTracker.INSTANCE.getLivingEntity()) {
            return;
        }
        Vec3 newPos = VoidgloomBossTelemetryHelper.resolveInterpolatedPosition((LivingEntity) entity);
        long nowTick = ServerTickClock.INSTANCE.getTimestampAlt();
        vecSecondary = newPos;
        timestampPrimary = nowTick;

        TimestampHolder latest = queue.lastOrNull();
        if (latest != null && latest.getTimestamp() == nowTick) {
            queue.removeLast();
        }
        TimestampHolder prev = queue.lastOrNull();
        if (prev != null && this.handleBossJumpOrTeleport(prev, newPos, nowTick)) {
            return;
        }
        queue.addLast(new TimestampHolder(nowTick, newPos));
        while (queue.size() > 4) {
            queue.removeFirst();
        }
        tickCounterSecondary++;
        vecPrimary = VoidgloomBossTelemetryHelper.computeSmoothedVelocity(queue, vecPrimary);
    }

    private boolean handleBossJumpOrTeleport(TimestampHolder prev, Vec3 newPos, long nowTick) {
        double dt = (double) RangesKt.coerceAtLeast(nowTick - prev.getTimestamp(), 1L);
        Vec3 predicted = prev.getVec().add(vecPrimary.scale(dt));
        double predictionErr = newPos.subtract(predicted).horizontalDistance();
        double rawSpeed = newPos.subtract(prev.getVec()).horizontalDistance() / dt;
        if (predictionErr <= 1.25 + 0.65 * dt && rawSpeed <= 0.8) {
            return false;
        }
        double jumpDist = newPos.subtract(prev.getVec()).horizontalDistance();
        this.resetVelocityHistory();
        queue.addLast(new TimestampHolder(nowTick, newPos));
        if (jumpDist < 3.0) {
            tickCounterPrimary++;
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Boss knocked " + NebulaRuntime.computeDistance(jumpDist, 1) + " blocks");
        } else {
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Boss teleported " + NebulaRuntime.computeDistance(jumpDist, 1) + " blocks");
            tickCounter++;
        }
        return true;
    }

    private void resetVelocityHistory() {
        queue.clear();
        vecPrimary = Vec3.ZERO;
        tickCounterSecondary = 0;
    }

    @SuppressWarnings("unchecked")
    private void pruneBrokenGlyphs(long nowTick) {
        CollectionsKt.removeAll(itemsPrimary, holder -> matchesTimestamp(nowTick, (BlockPosHolder) holder));
    }

    private void updateCarriedBeaconState(EnderMan boss, long nowTick) {
        BlockState carried = boss.getCarriedBlock();
        boolean carryingBeacon = Objects.equals(carried != null ? carried.getBlock() : null, Blocks.BEACON);
        if (carryingBeacon != enabledSecondary) {
            enabledSecondary = carryingBeacon;
            if (!carryingBeacon) {
                elapsedMsExtra = nowTick;
            }
            NebulaChatLogger.logText(
                VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(),
                carryingBeacon ? "Boss picked up a glyph" : "Boss threw its glyph"
            );
        }
    }

    private boolean isBeamPhaseActive(long nowTick) {
        if (elapsedMsPrimary == null) {
            return false;
        }
        long lastBeamTick = elapsedMsPrimary;
        if (lastBeamTick == nowTick) {
            return true;
        }
        if (elapsedMsSecondary != null && lastBeamTick == elapsedMsSecondary) {
            return false;
        }
        if (VoidgloomLaserTracker.INSTANCE.isState()) {
            elapsedMsSecondary = lastBeamTick;
            return false;
        }
        return nowTick - lastBeamTick <= 10L;
    }

    private boolean isPhaseSkipWindowActive(long nowTick) {
        if (elapsedMs == null || timestampHolderPrimary == null) {
            return false;
        }
        if (nowTick - elapsedMs > 20L) {
            return false;
        }
        return elapsedMsPrimary == null || elapsedMsPrimary < timestampHolderPrimary.getTimestamp();
    }

    private void transitionPhase(UnknownOption nextPhase) {
        if (nextPhase == currentUnknownOption) {
            return;
        }
        Object hitsLabel = index != null ? index : "-";
        double hpPct = NebulaRuntime.computeDistance(SlayerBossEntityTracker.INSTANCE.getLivingEntityAlt(), 1);
        NebulaChatLogger.logText(
            VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(),
            "Phase " + currentUnknownOption + " -> " + nextPhase + " (hits=" + hitsLabel + ", hp=" + hpPct + "%)"
        );
        currentUnknownOption = nextPhase;
        timestamp = ServerTickClock.INSTANCE.getTimestamp();
    }

    private void updateSummonCentroid(long nowTick) {
        Vec3 centroid = VoidgloomBossTelemetryHelper.scanPlayerSummonCentroid();
        boolean foundSummons = centroid != null;
        vec = centroid;
        if (foundSummons) {
            elapsedMsFallback = nowTick;
        }
        if (enabledPrimary && !foundSummons && elapsedMsFallback != null && nowTick - elapsedMsFallback > 10L) {
            enabledPrimary = false;
            elapsedMsFallback = null;
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Summons died");
        }
        enabled = foundSummons || enabledPrimary;
    }

    public static boolean matchesGuardian(Guardian guardian) {
        return guardian.getActiveAttackTarget() != null;
    }

    public static boolean matchesTimestamp(long nowTick, BlockPosHolder blockPosHolder) {
        return VoidgloomBossTelemetryHelper.isGlyphGone(nowTick, blockPosHolder);
    }

    @SuppressWarnings("unchecked")
    public static boolean matchesItems(List prefixes, ArmorStand armorStand) {
        return VoidgloomBossTelemetryHelper.matchesSummonArmorStand(prefixes, armorStand);
    }

    public enum UnknownOption {
        UNKNOWN, SHIELD, DAMAGE, WINDOW, BEAMS;
        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public static final class ConsumerCallback implements Function1 {
        public static final ConsumerCallback INSTANCE = new ConsumerCallback();
        public Boolean resolveFlagForPayload(Object obj) { return obj instanceof Guardian; }
        @Override
        public Object invoke(Object obj) { return this.resolveFlagForPayload(obj); }
    }

    public record TimestampHolder(long timestamp, Vec3 vec) {
        public long getTimestamp() { return this.timestamp; }
        public Vec3 getVec() { return this.vec; }
    }

    public static final class TimestampHolderPrimary {
        public final long timestamp;
        public final long timestampPrimary;
        public final double distance;
        public final boolean enabled;

        public TimestampHolderPrimary(long timestamp, long timestampPrimary, double distance) {
            this.timestamp = timestamp;
            this.timestampPrimary = timestampPrimary;
            this.distance = distance;
            this.enabled = this.distance < 33.333333333333336;
        }

        public long getTimestamp() { return this.timestamp; }
        public long getTimestampPrimary() { return this.timestampPrimary; }
        public double getDistance() { return this.distance; }
        public boolean isEnabled() { return this.enabled; }
    }

    public record BlockPosHolder(BlockPos blockPos, long timestamp, long timestampPrimary) {
        public BlockPos getBlockPos() { return this.blockPos; }
        public long getTimestamp() { return this.timestamp; }
        public long getTimestampPrimary() { return this.timestampPrimary; }
    }

    public static final class ConsumerCallbackPrimary implements Function1 {
        public static final ConsumerCallbackPrimary INSTANCE = new ConsumerCallbackPrimary();
        public Boolean resolveFlagForPayload(Object obj) { return obj instanceof ArmorStand; }
        @Override
        public Object invoke(Object obj) { return this.resolveFlagForPayload(obj); }
    }

    public static final class ConsumerCallbackSecondary implements Function1 {
        public final Vec3 vec;
        public final double distance;

        public ConsumerCallbackSecondary(Vec3 vec, double distance) {
            this.vec = vec;
            this.distance = distance;
        }

        public Boolean resolveFlagForEntity(Entity entity) { return entity.position().distanceTo(this.vec) < this.distance; }
        @Override
        public Object invoke(Object obj) { return this.resolveFlagForEntity((Entity) obj); }
    }

    public record TimestampHolderSecondary(long timestamp, int count) {
        public long getTimestamp() { return this.timestamp; }
        public int getCount() { return this.count; }
    }
}
