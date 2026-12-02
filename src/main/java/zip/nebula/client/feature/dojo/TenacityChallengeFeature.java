package zip.nebula.client.feature.dojo;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.math.MathKt;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KProperty;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dojo.tenacity.TenacityArenaTracker;
import zip.nebula.client.feature.dojo.tenacity.TenacityDodgePlanner;
import zip.nebula.client.module.general.DojoModule;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class TenacityChallengeFeature implements FeatureBase {
    public static final TenacityChallengeFeature INSTANCE = new TenacityChallengeFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(TenacityChallengeFeature.class, "enabled", "getEnabled()Z", 0),
        new PropertyReference1Impl(TenacityChallengeFeature.class, "showPlan", "getShowPlan()Z", 0)
    };
    public static final SettingCategory tenacityChallengeCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        DojoModule.INSTANCE.getConfigManager(), "Tenacity Challenge", null, 2, null
    );
    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Fireball Dodge",
        "Keeps out of the ghasts' fireballs and off the holes they leave in the Tenacity challenge's platform.",
        null, null, 24, null
    );
    public static final ToggleSetting showPlanSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, true, "Show Plan",
        "Marks each fireball's path and where it may come down, and the block the player heads for, with or without Fireball Dodge.",
        null, null, 24, null
    );
    public static final List items;
    public static final List itemsPrimary;
    public static final int[] countArray;
    public static final Set itemSet;
    public static final Regex PATTERN;
    public static final Color TINT_COLOR;
    public static final Color TINT_COLOR_PRIMARY;
    public static final Color TINT_COLOR_SECONDARY;
    public static final Color TINT_COLOR_FALLBACK;
    public static boolean enabled;
    public static boolean enabledPrimary;
    public static long timestamp;
    public static BlockPos blockPos;
    public static int count;
    public static final HashSet seenSet;
    public static final HashSet seenSetPrimary;
    public static final HashMap cacheMap;
    public static final HashSet seenSetSecondary;
    public static int countPrimary;
    public static List itemsSecondary;
    public static final HashMap cacheMapPrimary;
    public static int countSecondary;
    public static Long elapsedMs;
    public static List itemsFallback;
    public static boolean enabledSecondary;
    public static boolean enabledFallback;
    public static Float factor;
    public static Long elapsedMsPrimary;
    public static int countFallback;
    public static Double score;
    public static final ArrayDeque queue;
    public static long timestampPrimary;
    public static double distance;
    public static float ratio;
    public static boolean enabledExtra;
    public static int tickCounter;
    public static int tickCounterPrimary;
    public static int tickCounterSecondary;
    public static final ArrayDeque queuePrimary;
    public static final MutableBlockPos mutableBlockPos;
    public static final List itemsExtra;
    public static final List itemsAux;

    static {
        List<Double> primarySamples = new ArrayList<>();
        IntIterator it1 = new IntRange(-9, 4).iterator();
        while (it1.hasNext()) {
            primarySamples.add((double) it1.nextInt());
        }
        items = INSTANCE.transformItems(primarySamples, -2.3, 3.6);
        List<Double> secondarySamples = new ArrayList<>();
        IntIterator it2 = new IntRange(-4, 4).iterator();
        while (it2.hasNext()) {
            secondarySamples.add((double) it2.nextInt() / 2.0);
        }
        itemsPrimary = INSTANCE.transformItems(secondarySamples, 0.0, 1.0);
        countArray = new int[]{82, 77, 71, 66};
        itemSet = SetsKt.setOf(new String[]{"CHALLENGE COMPLETED", "CHALLENGE FAILED"});
        PATTERN = new Regex("Points: (\\d+)");
        TINT_COLOR = new Color(255, 70, 40);
        TINT_COLOR_PRIMARY = new Color(255, 70, 40, 70);
        TINT_COLOR_SECONDARY = new Color(0, 200, 255, 90);
        TINT_COLOR_FALLBACK = new Color(0, 200, 255);
        seenSet = new HashSet();
        seenSetPrimary = new HashSet();
        cacheMap = new HashMap();
        seenSetSecondary = new HashSet();
        itemsSecondary = CollectionsKt.emptyList();
        cacheMapPrimary = new HashMap();
        itemsFallback = CollectionsKt.emptyList();
        countFallback = 1;
        queue = new ArrayDeque();
        timestampPrimary = Long.MIN_VALUE;
        ratio = -1.0F;
        queuePrimary = new ArrayDeque();
        mutableBlockPos = new MutableBlockPos();
        Pair[] cardinals = new Pair[]{TuplesKt.to(1, 0), TuplesKt.to(-1, 0), TuplesKt.to(0, 1), TuplesKt.to(0, -1)};
        itemsExtra = CollectionsKt.listOf(cardinals);
        Pair[] diagonals = new Pair[]{TuplesKt.to(1, 1), TuplesKt.to(1, -1), TuplesKt.to(-1, 1), TuplesKt.to(-1, -1)};
        itemsAux = CollectionsKt.plus(itemsExtra, CollectionsKt.listOf(diagonals));
    }

    @Override
    public SettingCategory getSettingCategory() {
        return tenacityChallengeCategory;
    }

    public boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public boolean getShowPlan() {
        return (Boolean) showPlanSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public static final List getItems() {
        return items;
    }

    public static final List getItemsPrimary() {
        return itemsPrimary;
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null
            || !DojoArenaState.INSTANCE.isEnabled()
            || DojoArenaState.INSTANCE.getDojoChallengeType() != DojoChallengeType.Tenacity) {
            if (enabled) {
                this.applyLabel("the scoreboard dropped the test");
            }
            enabledPrimary = false;
            return;
        }
        if (enabledPrimary) {
            return;
        }
        if (!enabled) {
            this.updateStateSecondary();
        }
        timestamp++;
        if (blockPos == null && !this.checkNativePlayer(player)) {
            return;
        }
        BlockPos pos = blockPos;
        if (Math.hypot(player.getX() - (double) pos.getX() - 0.5, player.getZ() - (double) pos.getZ() - 0.5) > 26.0) {
            this.applyLabelPrimary("left the arena");
            return;
        }
        if (player.getY() < (double) count - 1.0) {
            this.applyLabelPrimary(
                "fell off the platform at " + this.resolveLabelForDistance(player.getX())
                    + "," + this.resolveLabelForDistance(player.getZ())
            );
            return;
        }
        this.tickTenacityArena(player);
    }

    private void tickTenacityArena(LocalPlayer player) {
        String airTag = player.onGround() ? "" : " air";
        String fireTag = player.isOnFire() ? " fire" : "";
        queuePrimary.addLast(
            timestamp + " " + this.resolveLabelForDistance(player.getX())
                + "," + this.resolveLabelForDistance(player.getY() - (double) count - 1.0)
                + "," + this.resolveLabelForDistance(player.getZ())
                + airTag + fireTag + " hp " + this.resolveLabelForDistancePrimary((double) player.getHealth())
        );
        this.applyPlayerPrimary(player);
        if (queuePrimary.size() > 20) {
            queuePrimary.removeFirst();
        }
        this.updateStateExtra();
        this.updateState();
        this.updateStateFallback();
        this.applyPlayerAux(player);
        this.applyPlayer(player);
        if (!this.getEnabled() && !this.getShowPlan()) {
            this.updateStatePrimary();
            return;
        }
        if (player.onGround()) {
            this.applyPlayerExtra(player);
            elapsedMs = this.resolveElapsedMsForPlayer(player);
        }
        if (!this.getEnabled() || MinecraftAccessor.getInstance().gui.screen() != null) {
            this.updateStatePrimary();
        } else if (player.onGround()) {
            this.applyPlayerSecondary(player);
        } else if (elapsedMsPrimary != null) {
            this.applyPlayerFallback(player);
        } else {
            this.updateStatePrimary();
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (Objects.equals(str, "Test of Tenacity OBJECTIVES")) {
            enabledPrimary = false;
        }
        if (!enabled) {
            return;
        }
        if (itemSet.contains(str)) {
            this.applyLabelPrimary(str.toLowerCase(Locale.ROOT));
        } else if (str.toLowerCase(Locale.ROOT).contains("ghast") || str.startsWith("Your Rank")) {
            NebulaChatLogger.logText("Dojo Tenacity", "Chat on tick " + timestamp + ": " + str);
        }
    }

    @Subscribe
    public final void onReceiveAlt(PacketEvent.Receive receive) {
        if (!enabled) {
            return;
        }
        Packet packet = receive.getPacket();
        if (packet instanceof ClientboundLevelParticlesPacket particlePacket
            && Objects.equals(particlePacket.getParticle().getType(), ParticleTypes.FLAME)) {
            Vec3 vec = new Vec3(particlePacket.getX(), particlePacket.getY(), particlePacket.getZ());
            NebulaRuntime.processCompletionCallbackSecondary(() -> processVec(vec));
        }
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        if (enabled) {
            this.applyLabelPrimary("the world changed");
        }
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        TenacityChallengeTasks.onRender3DEvent(this, render3DEvent);
    }

    public boolean canHandleCount(int x, int y, int z) {
        BlockState blockState = MinecraftAccessor.getLevel().getBlockState(mutableBlockPos.set(x, y, z));
        return !blockState.isAir() && blockState.getFluidState().isEmpty();
    }

    public long resolveTimestampForCount(int x, int z) {
        return (long) x << 32 | (long) z & 0xFFFFFFFFL;
    }

    public int resolveCountForTimestampPrimary(long packed) {
        return (int) (packed >> 32);
    }

    public int resolveCountForTimestamp(long packed) {
        return (int) packed;
    }

    public boolean canHandleTimestamp(long fromKey, long toKey) {
        return Math.abs(this.resolveCountForTimestampPrimary(toKey) - this.resolveCountForTimestampPrimary(fromKey)) > 1
            || Math.abs(this.resolveCountForTimestamp(toKey) - this.resolveCountForTimestamp(fromKey)) > 1;
    }

    public String resolveLabelForDistance(double doubleVal) {
        return String.format(Locale.ROOT, "%.2f", doubleVal);
    }

    public String resolveLabelForDistancePrimary(double doubleVal) {
        return String.format(Locale.ROOT, "%.1f", doubleVal);
    }

    public String resolveLabelForVec(Vec3 vec) {
        return this.resolveLabelForDistancePrimary(vec.x)
            + "," + this.resolveLabelForDistancePrimary(vec.y - (double) count - 1.0)
            + "," + this.resolveLabelForDistancePrimary(vec.z);
    }

    public Vec3 getVec() {
        return blockPos != null ? Vec3.atCenterOf(blockPos) : MinecraftAccessor.getPlayer().position();
    }

    public double transformDistance(double dist) {
        return RangesKt.coerceIn((3.3 - dist) / 1.2999999999999998, 0.0, 1.0);
    }

    public double resolveDistanceForPlayer(LocalPlayer player) {
        return Math.floor(((double) player.getHealth() - 0.01) / 1.9);
    }

    public int resolveCountForDistance(double target, double current, double velocity, double tolerance) {
        double diff = target - current;
        if (Math.abs(diff) <= tolerance) {
            return 0;
        }
        double stoppingDist = velocity * diff > 0.0 ? Math.abs(velocity) / 0.45399999999999996 : 0.0;
        return stoppingDist >= Math.abs(diff) - tolerance / 2.0 ? 0 : (int) Math.signum(diff);
    }

    public void updateStatePrimary() {
        if (enabledFallback) {
            MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
            enabledFallback = false;
        }
    }

    public void updateStateSecondary() {
        enabled = true;
        timestamp = 0L;
        int pingMs = MathKt.roundToInt(ServerPingTracker.INSTANCE.getDistancePrimary());
        int jitterMs = MathKt.roundToInt(ServerPingTracker.INSTANCE.getDistance());
        Object targetEnd = DojoArenaState.INSTANCE.getIndex();
        Object displayEnd = targetEnd != null ? targetEnd : "never";
        NebulaChatLogger.logText("Dojo Tenacity", "Tenacity started, ping " + pingMs + " ms \u00b1 " + jitterMs + ", end at " + displayEnd);
    }

    public void applyEnabled(boolean jump) {
        enabledFallback = true;
        MovementController.OverrideClientInput.INSTANCE.setOverrides(true, false, false, false, jump, false, true);
    }

    public void applyPlayer(LocalPlayer player, int stepX, int stepZ, boolean sprintForward) {
        TenacityDodgePlanner.movePlayerByStep(player, stepX, stepZ, sprintForward);
    }

    public void applyPlayer(LocalPlayer player, double targetX, double targetZ, double tolerance, boolean sprint) {
        enabledFallback = true;
        this.applyPlayer(
            player,
            this.resolveCountForDistance(targetX, player.getX(), player.getDeltaMovement().x, tolerance),
            this.resolveCountForDistance(targetZ, player.getZ(), player.getDeltaMovement().z, tolerance),
            sprint
        );
    }

    public static void processTenacityChallengeFeature(
        TenacityChallengeFeature self,
        LocalPlayer player,
        double targetX,
        double targetZ,
        double tolerance,
        boolean sprint,
        int mask,
        Object marker
    ) {
        if ((mask & 16) != 0) {
            sprint = false;
        }
        self.applyPlayer(player, targetX, targetZ, tolerance, sprint);
    }

    public void applyPlayer(LocalPlayer player, double targetX, double targetZ) {
        TenacityDodgePlanner.aimTowardsPoint(player, targetX, targetZ);
    }

    public void applyPlayerExtra(LocalPlayer player) {
        TenacityDodgePlanner.logJumpLanding(this, player);
    }

    public List transformItems(List list, double mean, double sigma) {
        return TenacityArenaTracker.buildGaussianWeights(list, mean, sigma);
    }

    public final boolean checkNativePlayer(LocalPlayer player) {
        return TenacityArenaTracker.detectArenaPlatform(this, player);
    }

    public void updateState() {
        TenacityArenaTracker.updateGhastTracking(this);
    }

    public void applyVecHolder(VecHolder ghastHolder) {
        TenacityArenaTracker.recordGhastShot(this, ghastHolder);
    }

    public Long resolveElapsedMsForVecHolder(VecHolder ghastHolder) {
        return TenacityArenaTracker.predictNextGhastShotTick(ghastHolder);
    }

    public void applyVec(Vec3 vec) {
        TenacityArenaTracker.associateFlameParticle(vec);
    }

    public static final void processVec(Vec3 vec) {
        INSTANCE.applyVec(vec);
    }

    public void updateStateExtra() {
        TenacityArenaTracker.updateScoreFromTabList();
    }

    public void applyPlayer(LocalPlayer player, String damageDesc) {
        TenacityArenaTracker.logPlayerHit(this, player, damageDesc);
    }

    public void applyPlayerAux(LocalPlayer player) {
        TenacityArenaTracker.trackPlayerKnockback(this, player);
    }

    public Pair resolvePairForTimestamp(long startKey) {
        return TenacityDodgePlanner.computePlatformPaths(this, startKey);
    }

    public List resolveItemsForTimestamp(long destKey, Map prevMap) {
        return TenacityDodgePlanner.reconstructPath(destKey, prevMap);
    }

    public Vec3 resolveVecForPlayer(LocalPlayer player) {
        return TenacityDodgePlanner.computeLapTarget(this, player);
    }

    public Function1 resolveFunctionForItems(List list) {
        return TenacityDodgePlanner.buildPathInterpolator(list);
    }

    public Vec3[] resolveVecArrayForItems(List list) {
        Function1 callback = this.resolveFunctionForItems(list);
        Vec3[] vecs = new Vec3[81];
        for (int idx = 0; idx < 81; idx++) {
            vecs[idx] = (Vec3) callback.invoke(idx);
        }
        return vecs;
    }

    public static final Vec3 resolveVecForItems(List list, double[] cumulativeDist, int halfTickIndex) {
        return TenacityDodgePlanner.interpolateTrajectoryPoint(list, cumulativeDist, halfTickIndex);
    }

    public static final Pair resolvePairForQueue(ArrayDeque history, double varianceT, double meanT, Function1 extractor) {
        return TenacityDodgePlanner.fitLinearTrend(history, varianceT, meanT, extractor);
    }

    public int resolveCountForVec(Vec3 vec) {
        return TenacityDodgePlanner.countMissingBlocksNear(this, vec);
    }

    public double resolveDistanceForTimestamp(long blockKey) {
        return TenacityDodgePlanner.scoreHoleProximity(this, blockKey);
    }

    public double resolveDistanceForVecArray(Vec3[] vecs) {
        return TenacityDodgePlanner.scoreGhastProximity(this, vecs);
    }

    public void applyPlayerSecondary(LocalPlayer player) {
        TenacityDodgePlanner.executeGroundDodge(this, player);
    }

    public void applyPlayerAlt(LocalPlayer player, long fromKey, long toKey) {
        TenacityDodgePlanner.executeGapJump(this, player, fromKey, toKey);
    }

    public void applyPlayerAlt(LocalPlayer player, long edgeKey) {
        TenacityDodgePlanner.stepOffIntoLava(this, player, edgeKey);
    }

    public void applyPlayerFallback(LocalPlayer player) {
        TenacityDodgePlanner.steerAirborneLanding(this, player);
    }

    public void applyPlayer(LocalPlayer player) {
        TenacityChallengeTasks.applyPlayer(this, player);
    }

    public void applyPlayerPrimary(LocalPlayer player) {
        TenacityChallengeTasks.applyPlayerPrimary(this, player);
    }

    public void updateStateFallback() {
        TenacityChallengeTasks.updateStateFallback(this);
    }

    public Long resolveElapsedMsForPlayer(LocalPlayer player) {
        return TenacityChallengeTasks.resolveElapsedMsForPlayer(this, player);
    }

    public Long resolveElapsedMsForPlayerPrimary(LocalPlayer player) {
        return TenacityChallengeTasks.resolveElapsedMsForPlayerPrimary(this, player);
    }

    public Long resolveElapsedMsForLookupMap(Map map, Map map2) {
        return TenacityChallengeTasks.resolveElapsedMsForLookupMap(this, map, map2);
    }

    public VecHolderPrimary computeVecHolderPrimary(TimestampHolder timestampHolder) {
        return TenacityChallengeTasks.computeVecHolderPrimary(this, timestampHolder);
    }

    public DistanceHolder computeDistanceHolder(Vec3[] vecs, List list) {
        return TenacityChallengeTasks.computeDistanceHolder(this, vecs, list);
    }

    public TimestampHolder computeTimestampHolder(LocalPlayer player, ArmorStand armorStand) {
        return TenacityChallengeTasks.computeTimestampHolder(this, player, armorStand);
    }

    public void applyLabel(String str) {
        TenacityChallengeTasks.applyLabel(this, str);
    }

    public void applyLabelPrimary(String str) {
        this.applyLabel(str);
        enabledPrimary = true;
    }

    public static final String resolveLabelForVec(Vec3 vec, Vec3 vec2) {
        return vec2 != null ? INSTANCE.resolveLabelForDistance(Math.hypot(vec2.x - vec.x, vec2.z - vec.z)) : "-";
    }

    public static final CharSequence resolveTextForPlayer(LocalPlayer player, TimestampHolder holder) {
        return "fireball " + holder.getCount() + " at " + INSTANCE.resolveLabelForVec(holder.getVec())
            + " (" + INSTANCE.resolveLabelForDistance(holder.getVec().distanceTo(player.position())) + ")";
    }

    public static final CharSequence resolveTextForGhast(Ghast ghast) {
        return INSTANCE.resolveLabelForDistance(ghast.getX()) + "," + INSTANCE.resolveLabelForDistance(ghast.getZ());
    }

    public static final double resolveDistanceForVec(Vec3 vec) {
        return vec.x;
    }

    public static final double resolveDistanceForVecPrimary(Vec3 vec) {
        return vec.z;
    }

    public static final double resolveDistanceForVecSecondary(Vec3 vec) {
        return vec.y;
    }

    public static final class TimestampHolder {
        public final int count;
        public final long timestamp;
        public final Vec3 vec;
        public final Vec3 vecPrimary;
        public final ArrayDeque queue = new ArrayDeque();
        public Vec3 vecSecondary = Vec3.ZERO;
        public final ArrayDeque queuePrimary = new ArrayDeque();
        public VecHolderPrimary vecHolderPrimary;
        public boolean enabled;
        public Vec3 vecFallback;
        public final ArrayList entries = new ArrayList();

        public TimestampHolder(int count2, long timestamp2, Vec3 vec2, Vec3 vecPrimary2) {
            this.count = count2;
            this.timestamp = timestamp2;
            this.vec = vec2;
            this.vecPrimary = vecPrimary2;
        }

        public final int getCount() {
            return this.count;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }

        public final Vec3 getVecAlt() {
            return this.vec;
        }

        public final Vec3 getVecPrimary() {
            return this.vecPrimary;
        }

        public final ArrayDeque getQueue() {
            return this.queue;
        }

        public final void setVecSecondary(Vec3 vecSecondary2) {
            this.vecSecondary = vecSecondary2;
        }

        public final Vec3 getVec() {
            return ((Vec3) this.queue.last()).add(this.vecSecondary);
        }

        public final ArrayDeque getQueuePrimary() {
            return this.queuePrimary;
        }

        public final boolean hasVecHolderPrimary() {
            return this.vecHolderPrimary != null;
        }

        public final VecHolderPrimary getVecHolderPrimary() {
            return this.vecHolderPrimary;
        }

        public final void setVecHolderPrimary(VecHolderPrimary vecHolderPrimary2) {
            this.vecHolderPrimary = vecHolderPrimary2;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }

        public final void setEnabled(boolean enabled2) {
            this.enabled = enabled2;
        }

        public final Vec3 getVecFallback() {
            return this.vecFallback;
        }

        public final void setVecFallback(Vec3 vecFallback2) {
            this.vecFallback = vecFallback2;
        }

        public final ArrayList getEntries() {
            return this.entries;
        }
    }

    public record DistanceHolder(double distance, double distancePrimary, int count, int countPrimary) {
        public double getDistance() {
            return this.distance;
        }

        public double getDistancePrimary() {
            return this.distancePrimary;
        }

        public int getCount() {
            return this.count;
        }

        public int getCountPrimary() {
            return this.countPrimary;
        }
    }

    public record DistanceHolderPrimary(double distance, double distancePrimary, double distanceSecondary, double distanceFallback) {
        public double getDistance() {
            return this.distance;
        }

        public double getDistancePrimary() {
            return this.distancePrimary;
        }

        public double getDistanceSecondary() {
            return this.distanceSecondary;
        }

        public double getDistanceFallback() {
            return this.distanceFallback;
        }
    }

    public static final class VecHolder {
        public final int count;
        public Vec3 vec;
        public Long elapsedMs;
        public Long elapsedMsPrimary;

        public VecHolder(int count2, Vec3 vec2) {
            this.count = count2;
            this.vec = vec2;
        }

        public final int getCount() {
            return this.count;
        }

        public final Vec3 getVec() {
            return this.vec;
        }

        public final void setVec(Vec3 vec2) {
            this.vec = vec2;
        }

        public final Long getElapsedMs() {
            return this.elapsedMs;
        }

        public final void setElapsedMs(Long elapsedMs2) {
            this.elapsedMs = elapsedMs2;
        }

        public final Long getElapsedMsPrimary() {
            return this.elapsedMsPrimary;
        }

        public final void setElapsedMsPrimary(Long elapsedMsPrimary2) {
            this.elapsedMsPrimary = elapsedMsPrimary2;
        }
    }

    public static final class ConsumerCallbackSecondary implements Function1 {
        public final Vec3 vec;
        public final double distance;

        public ConsumerCallbackSecondary(Vec3 vec2, double distance2) {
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

    public static final class ConsumerCallbackFallback implements Function1 {
        public static final ConsumerCallbackFallback INSTANCE = new ConsumerCallbackFallback();

        public final Boolean resolveFlagForPayload(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlagForPayload(obj);
        }
    }
}
