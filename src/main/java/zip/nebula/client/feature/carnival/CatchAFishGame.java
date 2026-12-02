package zip.nebula.client.feature.carnival;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequenceScope;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.world.WorldUtils;

public final class CatchAFishGame implements CarnivalMinigame {
    public static final CatchAFishGame INSTANCE = new CatchAFishGame();
    public static final String GAME_NAME = "Catch a Fish";
    public static final String NPC_NAME = "Carnival Fisherman";
    public static final Vec3 NPC_POSITION = new Vec3(-81.5, 72.0, 29.5);
    public static final String DIALOGUE_ACCEPT = "[You guessed it!]";
    public static final String ROD_ITEM_ID = "CARNIVAL_FISHING_ROD";
    public static final Map fishByStand = new LinkedHashMap();
    public static final HashMap motionTrackers = new HashMap();
    public static ArmorStand lockedTargetStand;
    public static Vec3 predictedAimPoint;
    public static final Cache recentlyHookedStands = Caffeine.newBuilder().expireAfterWrite(1500L, TimeUnit.MILLISECONDS).build();
    public static RotationHandle activeRotation;
    public static ArmorStand lastTargetedStand;
    public static TimeMark castCooldownStart;
    public static double expectedFlightTicks = 20.0;
    public static FishingHook ignoredHook;
    public static TimeMark retractCooldownStart;

    @Override
    public String getGameName() {
        return GAME_NAME;
    }

    @Override
    public Vec3 getStartPosition() {
        return NPC_POSITION;
    }

    @Override
    public String getNpcName() {
        return NPC_NAME;
    }

    @Override
    public String getStartChatTrigger() {
        return ROD_ITEM_ID;
    }

    @Override
    public String getEndChatTrigger() {
        return DIALOGUE_ACCEPT;
    }

    @Override
    public void onGameStart() {
        fishByStand.clear();
        fishByStand.putAll(CatchAFishTrajectoryHelper.scanFishEntities());
        Function1 missingEntityFilter = intVal -> CatchAFishGame.isEntityMissing((Integer) intVal);
        motionTrackers.keySet().removeIf(arg -> CatchAFishGame.invokeRemovalPredicate(missingEntityFilter, arg));

        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player.fishing != ignoredHook) {
            ignoredHook = null;
        }
        FishingHook activeHook = player.fishing != null && player.fishing != ignoredHook ? player.fishing : null;
        if (activeHook == null) {
            this.tryCastAtBestFish();
            return;
        }

        castCooldownStart = null;
        ArmorStand hookedStand = CatchAFishTrajectoryHelper.findHookedFishStand(activeHook);
        if (hookedStand != null) {
            recentlyHookedStands.put(hookedStand, Unit.INSTANCE);
            InputController.INSTANCE.leftClick();
            if (CarnivalMacroFeature.INSTANCE.getPreAim()) {
                this.aimAtBestFish();
            }
            return;
        }

        if (CarnivalMacroFeature.INSTANCE.getPreAim()) {
            this.aimAtBestFish();
        }
        if (activeHook.tickCount > expectedFlightTicks + 4.0) {
            InputController.INSTANCE.rightClick();
            ignoredHook = activeHook;
            retractCooldownStart = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
        }
    }

    private void tryCastAtBestFish() {
        FishAimSolution solution = this.aimAtBestFish();
        TimeMark cooldown = castCooldownStart;
        if (cooldown != null) {
            double waitMs = ServerPingTracker.INSTANCE.getDistancePrimary() * 2.0 + 500.0;
            if (KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(cooldown), DurationKt.toDuration(waitMs, DurationUnit.MILLISECONDS)) < 0) {
                return;
            }
            castCooldownStart = null;
        }
        if (solution == null) {
            return;
        }

        TimeMark retractMark = retractCooldownStart;
        if (retractMark != null
                && KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(retractMark), DurationKt.toDuration(100, DurationUnit.MILLISECONDS)) < 0) {
            return;
        }

        Rotation currentRot = Rotation.COMPANION.getRotationSecondary();
        double yawTolerance = RangesKt.coerceIn(Math.toDegrees(Math.atan(0.15 / solution.getHorizontalDistance())), 0.4, 1.5);
        float yawDelta = Math.abs(Rotation.COMPANION.resolveFactorAlt(currentRot.getYaw() - solution.getAimRotation().getYaw()));
        float pitchDelta = Math.abs(currentRot.getPitch() - solution.getAimRotation().getPitch());
        if (yawDelta <= yawTolerance && pitchDelta <= 1.0) {
            InputController.INSTANCE.rightClick();
            castCooldownStart = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
            expectedFlightTicks = solution.getFlightTicks();
        }
    }

    private FishAimSolution aimAtBestFish() {
        FishAimSolution solution = this.selectBestFishTarget();
        if (solution == null) {
            this.clearRotationState();
            return null;
        }
        activeRotation = RotationController.INSTANCE.computeRotationHandle(
            new ExactAim(solution.getAimRotation()),
            new AimSettings(CarnivalMacroFeature.INSTANCE.getRotationSpeed().doubleValue()),
            solution.getArmorStand() != lastTargetedStand
        );
        lastTargetedStand = solution.getArmorStand();
        lockedTargetStand = solution.getArmorStand();
        predictedAimPoint = solution.getInterceptPos();
        return solution;
    }

    private FishAimSolution selectBestFishTarget() {
        List<FishAimSolution> solutions = new ArrayList<>();
        for (Object item : fishByStand.entrySet()) {
            Entry entry = (Entry) item;
            ArmorStand stand = (ArmorStand) entry.getKey();
            if (!stand.hasCustomName() && recentlyHookedStands.getIfPresent(stand) == null) {
                FishMotionTracker tracker = (FishMotionTracker) motionTrackers.get(stand.getId());
                FishAimSolution solution = CatchAFishTrajectoryHelper.evaluateFishTarget(stand, (FishTier) entry.getValue(), tracker);
                if (solution != null) {
                    solutions.add(solution);
                }
            }
        }
        if (solutions.isEmpty()) {
            return null;
        }

        FishAimSolution best = solutions.get(0);
        FishAimSolution sticky = best.getArmorStand() == lastTargetedStand ? best : null;
        for (int i = 1; i < solutions.size(); i++) {
            FishAimSolution candidate = solutions.get(i);
            if (Double.compare(best.getScore(), candidate.getScore()) < 0) {
                best = candidate;
            }
            if (candidate.getArmorStand() == lastTargetedStand) {
                sticky = candidate;
            }
        }
        return sticky != null && sticky.getScore() >= best.getScore() * 0.85 ? sticky : best;
    }

    private void clearRotationState() {
        if (activeRotation != null) {
            activeRotation.processTarget();
        }
        activeRotation = null;
        lastTargetedStand = null;
        lockedTargetStand = null;
        predictedAimPoint = null;
    }

    @Override
    public void onGameStop() {
        this.clearRotationState();
        fishByStand.clear();
        motionTrackers.clear();
        recentlyHookedStands.invalidateAll();
        castCooldownStart = null;
        ignoredHook = null;
        retractCooldownStart = null;
    }

    @Override
    public void onPacketReceive(PacketProcessEvent.Pre pre) {
        if (!(pre.getPacket() instanceof ClientboundEntityPositionSyncPacket syncPacket)) {
            return;
        }
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level == null || !(level.getEntity(syncPacket.id()) instanceof ArmorStand)) {
            return;
        }
        FishMotionTracker tracker = (FishMotionTracker) motionTrackers.computeIfAbsent(
            syncPacket.id(), ignored -> new FishMotionTracker()
        );
        tracker.recordSample(syncPacket.values().position(), syncPacket.values().yRot());
    }

    @Override
    public void onRenderWorld(Render3DEvent render3DEvent) {
        for (Object item : fishByStand.entrySet()) {
            Entry entry = (Entry) item;
            Color renderColor;
            if (Objects.equals(entry.getKey(), lockedTargetStand)) {
                renderColor = Color.WHITE;
            } else {
                Color baseColor = switch ((FishTier) entry.getValue()) {
                    case Red -> Color.RED;
                    case Blue -> Color.BLUE;
                    case Yellow -> Color.YELLOW;
                    default -> throw new NoWhenBranchMatchedException();
                };
                renderColor = ColorUtil.withAlpha(baseColor, 120);
            }
            Vec3 entityVec = MobHeadTextureUtil.resolveVecForEntity((Entity) entry.getKey(), render3DEvent.getTickDelta());
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE, render3DEvent, WorldUtils.cubeAround(entityVec, 0.2), renderColor, renderColor, 0.0, false, false, 56, null
            );
        }
        if (predictedAimPoint != null) {
            WorldRender3D.handleWorldRender(
                WorldRender3D.INSTANCE, render3DEvent, WorldUtils.cubeAround(predictedAimPoint, 0.1),
                ColorUtil.withAlpha(Color.WHITE, 120), Color.WHITE, 0.0, false, false, 56, null
            );
        }
    }

    public static final boolean hasReelBarName(ArmorStand armorStand) {
        return armorStand.hasCustomName()
            && NebulaRuntime.parseTextSecondary(armorStand.getCustomName().getString()).contains("|||||");
    }

    @SuppressWarnings("unchecked")
    public static ArcImpact simulateHookArcDefault(
        CatchAFishGame game, double pitchDeg, double horizDist, List list, int mask, Object marker
    ) {
        if ((mask & 4) != 0) {
            list = null;
        }
        return CatchAFishTrajectoryHelper.simulateHookArc(pitchDeg, horizDist, list);
    }

    public static final boolean invokeRemovalPredicate(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    public static final boolean isEntityMissing(Integer entityId) {
        return MinecraftAccessor.getLevel().getEntity(entityId) == null;
    }

    public static final boolean isValidFishStand(ArmorStand armorStand) {
        if (armorStand.tickCount > 280) {
            return false;
        }
        String label = MobHeadTextureUtil.resolveLabelForEntity(armorStand, null, 1, null);
        if (label == null) {
            return false;
        }

        Sequence waterBlocks = SequencesKt.sequence(new NearbyWaterBlockSequence(armorStand, null));
        boolean hasNearbyWater = false;
        Iterator waterIter = waterBlocks.iterator();
        while (waterIter.hasNext()) {
            BlockPos pos = (BlockPos) waterIter.next();
            if (!MinecraftAccessor.getLevel().getFluidState(pos).isEmpty()) {
                hasNearbyWater = true;
                break;
            }
        }
        if (!hasNearbyWater) {
            return false;
        }

        for (Object entry : FishTier.getEntries()) {
            FishTier tier = (FishTier) entry;
            if (label.startsWith(tier.getTexturePrefix())) {
                return true;
            }
        }
        return false;
    }

    public enum FishTier {
        Red(
            "ewogICJ0aW1lc3RhbXAiIDogMTcyMDA1MjU3MzY4NywKICAicHJvZmlsZUlkIiA6ICI5NTQ1NGYzOTkwNGE0MDg0OTcxMTQ0Y2Q5MmRhY2MyYSIsCiAgInByb2ZpbGVOYW1lIiA6ICJHcDA4MTAiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTJkNTk4MTdjOTI2NDE4NWU3NDM4NzQ2M2YyMjZiZWJmYmIxNTg0M2FhOTc2YWIxZmM5ODIxMTM2ZWVhMzliZiIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9",
            50, 1000
        ),
        Blue(
            "ewogICJ0aW1lc3RhbXAiIDogMTcyMDA1MjU3ODI5OSwKICAicHJvZmlsZUlkIiA6ICI3MmY5MTdjNWQyNDU0OTk0YjlmYzQ1YjVhM2YyMjIzMCIsCiAgInByb2ZpbGVOYW1lIiA6ICJUaGF0X0d1eV9Jc19NZSIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9hNjJlY2IxYzNmYWZiNzY2YjIzNDU5MWFkNTk1YmExOTZhNTc4Nzg3ODQ0ZDI3YWU2YTRjMTJiYzE5MDczMjk3IiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0=",
            100, 1300
        ),
        Yellow(
            "ewogICJ0aW1lc3RhbXAiIDogMTcyMDA1MjU4MjAwMSwKICAicHJvZmlsZUlkIiA6ICIzM2Y4ZGExMTU1MzQ0YWQ5OWQ0Y2Q2ZjNhYjFjMjNhYSIsCiAgInByb2ZpbGVOYW1lIiA6ICJCXzFfUl9CIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzM2MGY0Zjk5Yzc4YWRkZGVhYjI3NmViZGY2YWI5YTBmY2ZmYWJkNDlmMGI1NDNlMTk4MWFjN2JkM2Q1NWIxOGEiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==",
            200, 1600
        );

        public final String texturePrefix;
        public final int points;
        public final int reelDurationMs;
        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        FishTier(String texturePrefix, int points, int reelDurationMs) {
            this.texturePrefix = texturePrefix;
            this.points = points;
            this.reelDurationMs = reelDurationMs;
        }

        public final String getTexturePrefix() {
            return this.texturePrefix;
        }

        public final int getPoints() {
            return this.points;
        }

        public final int getReelDurationMs() {
            return this.reelDurationMs;
        }

        public static EnumEntries getEntries() {
            return ENTRIES;
        }
    }

    public static final class WithinRadiusPredicate implements Function1 {
        public final Vec3 center;
        public final double maxDistance;

        public WithinRadiusPredicate(Vec3 center, double maxDistance) {
            this.center = center;
            this.maxDistance = maxDistance;
        }

        public final Boolean testEntity(Entity entity) {
            return entity.position().distanceTo(this.center) < this.maxDistance;
        }

        @Override
        public Object invoke(Object obj) {
            return this.testEntity((Entity) obj);
        }
    }

    public record ArcImpact(double endHeight, double flightTicks) {
        public double getEndHeight() {
            return this.endHeight;
        }

        public double getFlightTicks() {
            return this.flightTicks;
        }
    }

    public record FishAimSolution(
        ArmorStand armorStand,
        Rotation aimRotation,
        double flightTicks,
        Vec3 interceptPos,
        double horizontalDistance,
        double score
    ) {
        public ArmorStand getArmorStand() {
            return this.armorStand;
        }

        public Rotation getAimRotation() {
            return this.aimRotation;
        }

        public double getFlightTicks() {
            return this.flightTicks;
        }

        public Vec3 getInterceptPos() {
            return this.interceptPos;
        }

        public double getHorizontalDistance() {
            return this.horizontalDistance;
        }

        public double getScore() {
            return this.score;
        }
    }

    public record CastTrajectory(
        Rotation aimRotation,
        double flightTicks,
        Vec3 launchOrigin,
        double horizontalDistance
    ) {
        public Rotation getAimRotation() {
            return this.aimRotation;
        }

        public double getFlightTicks() {
            return this.flightTicks;
        }

        public Vec3 getLaunchOrigin() {
            return this.launchOrigin;
        }

        public double getHorizontalDistance() {
            return this.horizontalDistance;
        }
    }

    public static final class ArmorStandFilter implements Function1 {
        public static final ArmorStandFilter INSTANCE = new ArmorStandFilter();

        public final Boolean isArmorStand(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isArmorStand(obj);
        }
    }

    public static final class HookedStandFilter implements Function1 {
        public static final HookedStandFilter INSTANCE = new HookedStandFilter();

        public final Boolean isArmorStand(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isArmorStand(obj);
        }
    }

    public static final class NearbyWaterBlockSequence extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {
        public int offsetX;
        public int offsetZ;
        public int label;
        public Object receiver;
        public final ArmorStand armorStand;

        public NearbyWaterBlockSequence(ArmorStand armorStand, Continuation continuation) {
            super(2, continuation);
            this.armorStand = armorStand;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            SequenceScope receiver2 = (SequenceScope) this.receiver;
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            int idx;
            int index;
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    idx = -2;
                    if (idx >= 3) {
                        return Unit.INSTANCE;
                    }
                    index = -2;
                    break;
                case 1:
                    index = this.offsetZ;
                    idx = this.offsetX;
                    ResultKt.throwOnFailure(obj);
                    index++;
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            while (true) {
                while (index >= 3) {
                    if (++idx >= 3) {
                        return Unit.INSTANCE;
                    }
                    index = -2;
                }
                BlockPos pos = this.armorStand.blockPosition().offset(idx, 0, index);
                Continuation continuation = this;
                this.receiver = receiver2;
                this.offsetX = idx;
                this.offsetZ = index;
                this.label = 1;
                if (receiver2.yield(pos, continuation) == coroutineSuspended) {
                    return coroutineSuspended;
                }
                index++;
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            NearbyWaterBlockSequence seq = new NearbyWaterBlockSequence(this.armorStand, continuation);
            seq.receiver = obj;
            return seq;
        }

        public final Object invokeSequence(SequenceScope sequenceScope, Continuation continuation) {
            return ((NearbyWaterBlockSequence) this.create(sequenceScope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSequence((SequenceScope) obj, (Continuation) obj2);
        }
    }

    public static final class FishMotionTracker {
        public final ArrayDeque samples = new ArrayDeque();
        public long lastSampleMark = KotlinStdlib.monotonicMarkNow();

        public final long getLastSampleMark() {
            return this.lastSampleMark;
        }

        public final boolean hasEnoughSamples() {
            return this.samples.size() >= 2;
        }

        public final void recordSample(Vec3 vec, float yaw) {
            PositionSample latest = (PositionSample) this.samples.lastOrNull();
            if (latest == null || latest.getX() != vec.x || latest.getZ() != vec.z) {
                this.samples.addLast(new PositionSample(vec.x, vec.y, vec.z, yaw));
                if (this.samples.size() > 10) {
                    this.samples.removeFirst();
                }
                this.lastSampleMark = KotlinStdlib.monotonicMarkNow();
            }
        }

        public final Vec3 predictPosition(double ticksAhead) {
            PositionSample latest = (PositionSample) this.samples.last();
            PositionSample previous = (PositionSample) this.samples.get(this.samples.size() - 2);
            double speedPerTick = Math.hypot(latest.getX() - previous.getX(), latest.getZ() - previous.getZ());

            Collection<Float> validTurnDeltas = new ArrayList<>();
            Iterator iter = this.samples.iterator();
            if (iter.hasNext()) {
                PositionSample prev = (PositionSample) iter.next();
                while (iter.hasNext()) {
                    PositionSample curr = (PositionSample) iter.next();
                    float deltaYaw = Rotation.COMPANION.resolveFactorAlt(curr.getYaw() - prev.getYaw());
                    if (Math.abs(deltaYaw) < 20.0F) {
                        validTurnDeltas.add(deltaYaw);
                    }
                    prev = curr;
                }
            }

            float totalTurn = CollectionsKt.sumOfFloat(validTurnDeltas);
            double turnRate = Math.signum(totalTurn) * 1.25 * 20.0 * speedPerTick;
            double x = latest.getX();
            double z = latest.getZ();
            double yaw = latest.getYaw();

            for (double rem = ticksAhead; rem > 0.0; rem--) {
                double step = Math.min(rem, 1.0);
                yaw += turnRate * step;
                x -= Math.sin(Math.toRadians(yaw)) * speedPerTick * step;
                z += Math.cos(Math.toRadians(yaw)) * speedPerTick * step;
            }
            return new Vec3(x, latest.getY(), z);
        }

        public record PositionSample(double x, double y, double z, float yaw) {
            public double getX() {
                return this.x;
            }

            public double getY() {
                return this.y;
            }

            public double getZ() {
                return this.z;
            }

            public float getYaw() {
                return this.yaw;
            }
        }
    }
}
