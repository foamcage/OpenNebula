package zip.nebula.client.feature.combat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.math.MathKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.math.BowStats;
import zip.nebula.client.util.math.BowTrajectorySolver;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class BowVelocityLearner {
    public static final BowVelocityLearner INSTANCE = new BowVelocityLearner();
    public static final ArrayDeque recentShots = new ArrayDeque();
    public static final ArrayDeque activeVolleys = new ArrayDeque();
    public static final HashMap<String, Pair<Double, Long>> measuredSpeeds = new HashMap<>();
    public static final HashMap<String, LearnedWeaponProfile> learnedProfiles = new HashMap<>();
    public static long tickCounter;

    @Subscribe
    public final void onSend(PacketEvent.Send send) {
        if (!MinecraftAccessor.getInstance().isSameThread()) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        Rotation aimRotation = extractMainHandShotRotation(send.getPacket(), player);
        if (aimRotation == null) {
            return;
        }
        String weaponId = SkyBlockItemUtils.resolveText(player.getMainHandItem());
        if (weaponId.isEmpty()) {
            return;
        }
        Vec3 spawnOrigin = BowTrajectorySolver.INSTANCE.arrowSpawnOrigin(player.getEyePosition());
        recentShots.addLast(new ShotAttempt(weaponId, aimRotation, spawnOrigin, System.nanoTime()));
        while (recentShots.size() > 16) {
            recentShots.removeFirst();
        }
    }

    private static Rotation extractMainHandShotRotation(Packet<?> packet, LocalPlayer player) {
        if (packet instanceof ServerboundUseItemPacket usePacket) {
            return usePacket.getHand() == InteractionHand.MAIN_HAND
                ? new Rotation(usePacket.getYRot(), usePacket.getXRot())
                : null;
        }
        if (packet instanceof ServerboundSwingPacket swingPacket) {
            return swingPacket.getHand() == InteractionHand.MAIN_HAND
                ? Rotation.COMPANION.resolveRotation(player)
                : null;
        }
        return null;
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent event) {
        recentShots.clear();
        activeVolleys.clear();
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        tickCounter++;
        while (!activeVolleys.isEmpty() && tickCounter - ((ActiveVolley) activeVolleys.first()).getSpawnTick() > 5L) {
            this.finalizeVolleySample((ActiveVolley) activeVolleys.removeFirst());
        }
    }

    @Subscribe
    public final void onPost(PacketProcessEvent.Post post) {
        Packet<?> packet = post.getPacket();
        if (packet instanceof ClientboundAddEntityPacket addPacket) {
            this.handleArrowSpawn(addPacket);
        } else if (packet instanceof ClientboundSetEntityMotionPacket motionPacket) {
            this.handleArrowMotionUpdate(motionPacket);
        }
    }

    private void handleArrowMotionUpdate(ClientboundSetEntityMotionPacket packet) {
        if (packet.movement().lengthSqr() < 1.0E-6) {
            return;
        }
        for (Object volleyObj : activeVolleys) {
            ActiveVolley volley = (ActiveVolley) volleyObj;
            for (TrackedArrow arrow : volley.getArrows()) {
                if (arrow.getEntityId() == packet.id() && arrow.getMotion() == null) {
                    arrow.setMotion(packet.movement());
                    break;
                }
            }
        }
    }

    public final Double getRecentArrowSpeed(String weaponId) {
        Pair<Double, Long> entry = measuredSpeeds.get(weaponId);
        if (entry == null) {
            return null;
        }
        double speed = entry.component1();
        long recordedNanos = entry.component2();
        return System.nanoTime() - recordedNanos < 3_000_000_000L ? speed : null;
    }

    public final BowStats.SideArrows getLearnedProfile(String weaponId) {
        LearnedWeaponProfile profile = learnedProfiles.get(weaponId);
        return (profile != null && profile.getSampleCount() >= 2) ? profile.getBowProfile() : null;
    }

    private void handleArrowSpawn(ClientboundAddEntityPacket packet) {
        if (!Objects.equals(packet.getType(), EntityTypes.ARROW)
            && !Objects.equals(packet.getType(), EntityTypes.SPECTRAL_ARROW)) {
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        Vec3 spawnPos = new Vec3(packet.getX(), packet.getY(), packet.getZ());
        Vec3 rawMovement = packet.getMovement();
        Vec3 initialMotion = rawMovement.lengthSqr() > 1.0E-6 ? rawMovement : null;
        boolean ownedBySelf = packet.getData() == player.getId();

        ActiveVolley matchingVolley = findMatchingActiveVolley(spawnPos, ownedBySelf);
        if (matchingVolley != null) {
            matchingVolley.getArrows().add(new TrackedArrow(packet.getId(), spawnPos, tickCounter, initialMotion));
            return;
        }
        if (ownedBySelf && initialMotion != null) {
            this.startNewVolleyIfMatched(packet.getId(), spawnPos, initialMotion);
        }
    }

    private ActiveVolley findMatchingActiveVolley(Vec3 spawnPos, boolean ownedBySelf) {
        for (Object volleyObj : activeVolleys) {
            ActiveVolley volley = (ActiveVolley) volleyObj;
            boolean tickInvalid = ownedBySelf
                ? volley.getSpawnTick() != tickCounter
                : tickCounter - volley.getSpawnTick() > 4L;
            if (!tickInvalid && this.matchesVolleyTrajectory(volley, spawnPos)) {
                return volley;
            }
        }
        return null;
    }

    private void startNewVolleyIfMatched(int entityId, Vec3 spawnPos, Vec3 initialMotion) {
        long nowNanos = System.nanoTime();
        while (!recentShots.isEmpty() && nowNanos - ((ShotAttempt) recentShots.first()).getTimestampNanos() > 2_000_000_000L) {
            recentShots.removeFirst();
        }
        ShotAttempt bestAttempt = findClosestShotAttempt(spawnPos, nowNanos);
        if (bestAttempt == null) {
            return;
        }
        recentShots.remove(bestAttempt);
        Vec3 launchVel = this.estimateInitialArrowVelocity(bestAttempt.getEyePosition(), spawnPos, initialMotion);
        if (launchVel == null) {
            return;
        }
        double speed = launchVel.length();
        Pair<Double, Long> previous = measuredSpeeds.get(bestAttempt.getWeaponId());
        if (previous == null || Math.abs(speed - previous.getFirst()) > 0.1) {
            NebulaChatLogger.logText(
                "BowLearner",
                bestAttempt.getWeaponId() + " arrows leave at " + NebulaRuntime.formatText(speed) + " blocks a tick"
            );
        }
        measuredSpeeds.put(bestAttempt.getWeaponId(), TuplesKt.to(speed, nowNanos));
        ActiveVolley volley = new ActiveVolley(bestAttempt, launchVel, tickCounter);
        volley.getArrows().add(new TrackedArrow(entityId, spawnPos, tickCounter, launchVel));
        activeVolleys.addLast(volley);
    }

    private static ShotAttempt findClosestShotAttempt(Vec3 spawnPos, long nowNanos) {
        long pingNanos = (long) (ServerPingTracker.INSTANCE.getDistancePrimary() * 1_000_000.0);
        ShotAttempt best = null;
        long bestDelta = Long.MAX_VALUE;
        for (Object obj : recentShots) {
            ShotAttempt attempt = (ShotAttempt) obj;
            if (attempt.getEyePosition().distanceTo(spawnPos) > 4.5) {
                continue;
            }
            long delta = Math.abs(nowNanos - attempt.getTimestampNanos() - pingNanos);
            if (delta < bestDelta) {
                bestDelta = delta;
                best = attempt;
            }
        }
        return best;
    }

    private boolean matchesVolleyTrajectory(ActiveVolley volley, Vec3 arrowPos) {
        for (int tick = 0; tick <= 4; tick++) {
            Vec3 simPos = BowTrajectorySolver.INSTANCE.simulatePosition(
                volley.getShotAttempt().getEyePosition(), volley.getLaunchVelocity(), tick
            );
            if (horizontalDistance(simPos, arrowPos) <= 1.0 && Math.abs(simPos.y - arrowPos.y) <= 1.0) {
                return true;
            }
        }
        return false;
    }

    private double horizontalDistance(Vec3 a, Vec3 b) {
        return new Vec3(a.x - b.x, 0.0, a.z - b.z).length();
    }

    private Vec3 estimateInitialArrowVelocity(Vec3 eyePos, Vec3 spawnPos, Vec3 observedVel) {
        Vec3 prevTickVel = observedVel.add(0.0, 0.05, 0.0).scale(1.0 / 0.99);
        double distAtEye = spawnPos.distanceTo(eyePos);
        double distAfterStep = spawnPos.distanceTo(eyePos.add(prevTickVel));
        if (Math.min(distAtEye, distAfterStep) > 1.5) {
            return null;
        }
        return distAfterStep < distAtEye ? prevTickVel : observedVel;
    }

    private void finalizeVolleySample(ActiveVolley volley) {
        String weaponId = volley.getShotAttempt().getWeaponId();
        if (BowStats.COMPANION.canHandleLabel(weaponId)) {
            return;
        }
        List<Pair<TrackedArrow, Float>> arrowYaws = collectRelativeArrowYaws(volley);
        Pair<TrackedArrow, Float> centerPair = selectCenterArrow(arrowYaws);
        if (centerPair == null || centerPair.component1().getMotion() == null) {
            return;
        }
        List<Triple<Float, Integer, Double>> sortedSpread = computeDeduplicatedSpreadSamples(volley, arrowYaws, centerPair);
        recordLearnedSpreadProfile(weaponId, sortedSpread);
    }

    private static List<Pair<TrackedArrow, Float>> collectRelativeArrowYaws(ActiveVolley volley) {
        Rotation aimRotation = volley.getShotAttempt().getAimRotation();
        List<Pair<TrackedArrow, Float>> result = new ArrayList<>();
        for (TrackedArrow arrow : volley.getArrows()) {
            Vec3 motion = arrow.getMotion();
            if (motion == null) {
                continue;
            }
            float arrowYaw = (float) Math.toDegrees(Math.atan2(-motion.x, motion.z));
            float relYaw = Rotation.COMPANION.resolveFactorAlt(arrowYaw - aimRotation.getYaw());
            result.add(TuplesKt.to(arrow, relYaw));
        }
        return result;
    }

    private static Pair<TrackedArrow, Float> selectCenterArrow(List<Pair<TrackedArrow, Float>> arrowYaws) {
        Pair<TrackedArrow, Float> best = null;
        float bestAbsYaw = Float.MAX_VALUE;
        for (Pair<TrackedArrow, Float> pair : arrowYaws) {
            float absYaw = Math.abs(pair.getSecond());
            if (absYaw < bestAbsYaw) {
                bestAbsYaw = absYaw;
                best = pair;
            }
        }
        return best;
    }

    private List<Triple<Float, Integer, Double>> computeDeduplicatedSpreadSamples(
        ActiveVolley volley,
        List<Pair<TrackedArrow, Float>> arrowYaws,
        Pair<TrackedArrow, Float> centerPair
    ) {
        TrackedArrow centerArrow = centerPair.component1();
        float centerYaw = centerPair.component2();
        Vec3 centerMotion = centerArrow.getMotion();
        Vec3 eyePos = volley.getShotAttempt().getEyePosition();
        List<Triple<Float, Integer, Double>> rawSamples = new ArrayList<>();
        for (Pair<TrackedArrow, Float> pair : arrowYaws) {
            TrackedArrow arrow = pair.component1();
            float spreadYaw = pair.component2() - centerYaw;
            if (arrow == centerArrow || Math.abs(spreadYaw) < 1.0F) {
                continue;
            }
            rawSamples.add(measureSideArrowOffset(eyePos, centerMotion, arrow, spreadYaw));
        }
        HashSet<Integer> seenAngles = new HashSet<>();
        List<Triple<Float, Integer, Double>> unique = new ArrayList<>();
        for (Triple<Float, Integer, Double> sample : rawSamples) {
            if (seenAngles.add(MathKt.roundToInt(sample.getFirst()))) {
                unique.add(sample);
            }
        }
        return CollectionsKt.sortedWith(unique, Comparator.comparing(Triple::getFirst));
    }

    private Triple<Float, Integer, Double> measureSideArrowOffset(
        Vec3 eyePos,
        Vec3 centerMotion,
        TrackedArrow sideArrow,
        float spreadYaw
    ) {
        int bestTick = 0;
        double bestHoriz = Double.MAX_VALUE;
        double bestDy = 0.0;
        for (int t = 0; t <= 4; t++) {
            Vec3 simPos = BowTrajectorySolver.INSTANCE.simulatePosition(eyePos, centerMotion, t);
            double horiz = this.horizontalDistance(simPos, sideArrow.getSpawnPosition());
            if (horiz < bestHoriz) {
                bestHoriz = horiz;
                bestTick = t;
                bestDy = sideArrow.getSpawnPosition().y - simPos.y;
            }
        }
        return new Triple<>(spreadYaw, bestTick, bestDy);
    }

    private static void recordLearnedSpreadProfile(String weaponId, List<Triple<Float, Integer, Double>> sorted) {
        List<Integer> roundedAngles = new ArrayList<>(sorted.size());
        for (Triple<Float, Integer, Double> sample : sorted) {
            roundedAngles.add(MathKt.roundToInt(sample.getFirst()));
        }
        LearnedWeaponProfile existing = learnedProfiles.get(weaponId);
        if (existing != null && Objects.equals(existing.getObservedAngles(), roundedAngles)) {
            learnedProfiles.put(weaponId, existing.incrementSamples());
            return;
        }
        List<Float> yawOffsets = new ArrayList<>(sorted.size());
        List<Integer> tickOffsets = new ArrayList<>(sorted.size());
        List<Double> yOffsets = new ArrayList<>(sorted.size());
        for (Triple<Float, Integer, Double> sample : sorted) {
            yawOffsets.add(sample.getFirst());
            tickOffsets.add(sample.getSecond());
            yOffsets.add(sample.getThird());
        }
        double avgTicks = tickOffsets.isEmpty() ? 0.0 : CollectionsKt.averageOfInt(tickOffsets);
        int tickLead = Math.abs(avgTicks) < 0.25 ? 0 : MathKt.roundToInt(avgTicks);
        double avgDy = yOffsets.isEmpty() ? 0.0 : CollectionsKt.averageOfDouble(yOffsets);
        double yOffset = Math.abs(avgDy) < 0.05 ? 0.0 : avgDy;
        BowStats.SideArrows sideArrows = new BowStats.SideArrows(yawOffsets, tickLead, yOffset, 0.0, 8, null);
        learnedProfiles.put(weaponId, new LearnedWeaponProfile(roundedAngles, sideArrows, 1));
        if (!sorted.isEmpty()) {
            String desc = CollectionsKt.joinToString(sorted, ", ", "", "", -1, "...", BowVelocityLearner::formatSpreadAngle);
            NebulaChatLogger.logText("BowLearner", "Learned " + weaponId + " spread angles: " + desc);
        }
    }

    private static CharSequence formatSpreadAngle(Triple<Float, Integer, Double> triple) {
        return NebulaRuntime.formatTextAlt(triple.getFirst()) + "\u00b0";
    }

    public record ShotAttempt(String weaponId, Rotation aimRotation, Vec3 eyePosition, long timestampNanos) {
        public String getWeaponId() {
            return this.weaponId;
        }

        public Rotation getAimRotation() {
            return this.aimRotation;
        }

        public Vec3 getEyePosition() {
            return this.eyePosition;
        }

        public long getTimestampNanos() {
            return this.timestampNanos;
        }
    }

    public record LearnedWeaponProfile(List<Integer> observedAngles, BowStats.SideArrows bowProfile, int sampleCount) {
        public List<Integer> getObservedAngles() {
            return this.observedAngles;
        }

        public BowStats.SideArrows getBowProfile() {
            return this.bowProfile;
        }

        public int getSampleCount() {
            return this.sampleCount;
        }

        public LearnedWeaponProfile incrementSamples() {
            return new LearnedWeaponProfile(this.observedAngles, this.bowProfile, this.sampleCount + 1);
        }
    }

    public record ActiveVolley(ShotAttempt shotAttempt, Vec3 launchVelocity, long spawnTick, ArrayList<TrackedArrow> arrows) {
        public ActiveVolley(ShotAttempt shotAttempt, Vec3 launchVelocity, long spawnTick) {
            this(shotAttempt, launchVelocity, spawnTick, new ArrayList<>());
        }

        public ShotAttempt getShotAttempt() {
            return this.shotAttempt;
        }

        public Vec3 getLaunchVelocity() {
            return this.launchVelocity;
        }

        public long getSpawnTick() {
            return this.spawnTick;
        }

        public ArrayList<TrackedArrow> getArrows() {
            return this.arrows;
        }
    }

    public static final class TrackedArrow {
        public final int entityId;
        public final Vec3 spawnPosition;
        public final long spawnTick;
        public Vec3 motion;

        public TrackedArrow(int entityId, Vec3 spawnPosition, long spawnTick, Vec3 motion) {
            this.entityId = entityId;
            this.spawnPosition = spawnPosition;
            this.spawnTick = spawnTick;
            this.motion = motion;
        }

        public final int getEntityId() {
            return this.entityId;
        }

        public final Vec3 getSpawnPosition() {
            return this.spawnPosition;
        }

        public final Vec3 getMotion() {
            return this.motion;
        }

        public final void setMotion(Vec3 motion) {
            this.motion = motion;
        }
    }
}
