package zip.nebula.client.feature.slayer;

import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.math.MathKt;
import kotlin.text.Charsets;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class InfernoPillarTracker {

    public static final InfernoPillarTracker INSTANCE = new InfernoPillarTracker();
    public static final Regex HITS_PATTERN = new Regex("^(\\d+)s (\\d+) hits$");
    public static final HashMap<Integer, EntitySnapshot> entriesMap = new HashMap<>();
    public static final ArrayList<ArmorStand> entriesList = new ArrayList<>();
    public static InfernoBossController.NoneKind entry = InfernoBossController.NoneKind.NONE;
    public static long timestamp;
    public static long TIMESTAMP = -1L;
    public static boolean active;
    public static Vec3 position;
    public static long ALT_TIMESTAMP = -1L;
    public static final Collection<EntitySnapshot> items = entriesMap.values();

    public final Collection<EntitySnapshot> getItems() {
        return items;
    }

    public final Vec3 getEntriesList() {
        return entriesList.isEmpty() ? null : this.computeAverageHeadPosition();
    }

    public final EntitySnapshot getEntriesMap() {
        for (EntitySnapshot snapshot : entriesMap.values()) {
            if (snapshot.isEnabled()) {
                return snapshot;
            }
        }
        return null;
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String clean = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (clean.contains("exploding fire pillar")) {
            NebulaChatLogger.logText("Inferno Pillar", "Exploded: " + clean);
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (MinecraftAccessor.getPlayer() == null
            || SlayerQuestTracker.INSTANCE.getRevenantHorror() != SlayerBossType.InfernoDemonlord) {
            this.clearState();
            return;
        }
        if (InfernoBossController.INSTANCE.getEntryAlt() != entry) {
            entry = InfernoBossController.INSTANCE.getEntryAlt();
            timestamp = InfernoBossController.INSTANCE.getTimestamp();
        }
        this.updateWindupHeads();
        this.updateActivePillars();
    }

    public final boolean canHandleEntry(EntitySnapshot snapshot, HitResult hitResult) {
        return switch (hitResult) {
            case EntityHitResult entityHit -> entityHit.getEntity() instanceof ArmorStand
                && snapshot.getBounds().inflate(0.2).contains(entityHit.getEntity().position());
            case BlockHitResult blockHit -> blockHit.getType() == HitResult.Type.BLOCK
                && snapshot.getBounds().contains(Vec3.atCenterOf(blockHit.getBlockPos()));
            case null, default -> false;
        };
    }

    public final Vec3 resolvePosition(EntitySnapshot snapshot) {
        Vec3 eyePos = MinecraftAccessor.getPlayer().getEyePosition();
        List<Vec3> reachable = new ArrayList<>();
        for (Vec3 corner : snapshot.getItems()) {
            Vec3 mid = corner.add(0.0, 0.49375, 0.0);
            if (mid.distanceTo(eyePos) <= 2.9) {
                reachable.add(mid);
            }
        }
        reachable.sort(Comparator.comparingDouble(pt -> pt.distanceToSqr(eyePos)));
        for (Vec3 candidate : reachable) {
            AABB targetBox = new AABB(
                candidate.x - 0.125, candidate.y - 0.49375, candidate.z - 0.125,
                candidate.x + 0.125, candidate.y + 0.49375, candidate.z + 0.125
            );
            Vec3 dir = candidate.subtract(eyePos).normalize();
            if (AimPointSampler.findBestVisiblePointDefault(targetBox, eyePos, 2.9, dir, null, null, 48, null) != null) {
                return candidate;
            }
        }
        return CollectionsKt.firstOrNull(reachable);
    }

    public final Vec3 resolvePositionSecondary(EntitySnapshot snapshot) {
        List<Vec3> corners = snapshot.getItems();
        if (corners.isEmpty()) {
            throw new NoSuchElementException();
        }
        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        Vec3 closest = corners.get(0);
        double bestDistSq = closest.distanceToSqr(playerPos);
        for (int i = 1; i < corners.size(); i++) {
            Vec3 candidate = corners.get(i);
            double distSq = candidate.distanceToSqr(playerPos);
            if (Double.compare(bestDistSq, distSq) > 0) {
                closest = candidate;
                bestDistSq = distSq;
            }
        }
        return closest;
    }

    private void updateWindupHeads() {
        if (active && !entriesList.isEmpty() && areAllHeadsRemoved()) {
            position = this.computeAverageHeadPosition();
            ALT_TIMESTAMP = InfernoBossController.INSTANCE.getTimestamp();
        }
        entriesList.removeIf(ArmorStand::isRemoved);
        LivingEntity boss = SlayerBossEntityTracker.INSTANCE.getLivingEntity();
        if (boss != null && InfernoBossController.INSTANCE.getEntryAlt() == InfernoBossController.NoneKind.BOSS) {
            this.scanNewWindupHeads(boss);
        }
        this.logWindupTransitions(boss);
    }

    private static boolean areAllHeadsRemoved() {
        for (ArmorStand stand : entriesList) {
            if (!stand.isRemoved()) {
                return false;
            }
        }
        return true;
    }

    private void scanNewWindupHeads(LivingEntity boss) {
        Iterable<?> entities = KotlinResultUtils.iterable(
            MobHeadTextureUtil.resolveSequenceForBounds(boss.getBoundingBox().inflate(5.0))
        );
        for (Object obj : entities) {
            if (obj instanceof ArmorStand stand && checkEntriesList(stand)) {
                entriesList.add(stand);
            }
        }
    }

    private void logWindupTransitions(LivingEntity boss) {
        long now = InfernoBossController.INSTANCE.getTimestamp();
        if (!entriesList.isEmpty() && TIMESTAMP < 0L) {
            TIMESTAMP = now;
            double bossPct = NebulaRuntime.computeDistance(SlayerBossEntityTracker.INSTANCE.getLivingEntityAlt(), 1);
            NebulaChatLogger.logText(
                "Inferno Pillar",
                "Wind-up: heads at our boss (" + InfernoBossController.INSTANCE.getEntryAlt()
                    + " for " + (now - timestamp) + "t, boss at " + bossPct + "%)"
            );
        }
        if (!entriesList.isEmpty() && !active && boss != null) {
            Vec3 avgPos = this.computeAverageHeadPosition();
            if (WorldUtils.horizontalDistance(avgPos, boss.position()) > 5.0) {
                active = true;
                String coords = NebulaRuntime.computeDistance(avgPos.x, 1)
                    + ", " + NebulaRuntime.computeDistance(avgPos.y, 1)
                    + ", " + NebulaRuntime.computeDistance(avgPos.z, 1);
                NebulaChatLogger.logText(
                    "Inferno Pillar",
                    "Heads left our boss " + (now - TIMESTAMP) + "t into the wind-up (" + entriesList.size()
                        + " heads at " + coords + ", " + InfernoBossController.INSTANCE.getEntryAlt()
                        + " for " + (now - timestamp) + "t)"
                );
            }
        }
        if (entriesList.isEmpty() && TIMESTAMP >= 0L) {
            Long latestPillarTick = findLatestPillarLandingTick();
            String landedNote = latestPillarTick != null
                ? ", the last pillar landed " + (now - latestPillarTick) + "t ago"
                : "";
            NebulaChatLogger.logText("Inferno Pillar", "Heads removed " + (now - TIMESTAMP) + "t into the wind-up" + landedNote);
            TIMESTAMP = -1L;
            active = false;
        }
    }

    private static Long findLatestPillarLandingTick() {
        Long latest = null;
        for (EntitySnapshot snapshot : entriesMap.values()) {
            if (latest == null || snapshot.getTimestamp() > latest) {
                latest = snapshot.getTimestamp();
            }
        }
        return latest;
    }

    private void updateActivePillars() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        Set<Integer> seenIds = new HashSet<>();
        Iterable<?> nearby = KotlinResultUtils.iterable(
            MobHeadTextureUtil.resolveSequenceForBounds(player.getBoundingBox().inflate(48.0))
        );
        for (Object obj : nearby) {
            if (obj instanceof ArmorStand stand) {
                this.processCandidatePillarStand(player, stand, seenIds);
            }
        }
        this.pruneRemovedPillars(seenIds);
    }

    private void processCandidatePillarStand(LocalPlayer player, ArmorStand stand, Set<Integer> seenIds) {
        Component customName = stand.getCustomName();
        if (customName == null) {
            return;
        }
        String cleanName = StringsKt.trim(NebulaRuntime.parseTextSecondary(customName.getString())).toString();
        MatchResult match = HITS_PATTERN.matchEntire(cleanName);
        if (match == null) {
            return;
        }
        seenIds.add(stand.getId());
        EntitySnapshot snapshot = entriesMap.computeIfAbsent(stand.getId(), ignored -> this.parsePillarArmorStand(stand));
        int seconds = Integer.parseInt(match.getGroupValues().get(1));
        int hits = Integer.parseInt(match.getGroupValues().get(2));
        if (seconds != snapshot.getCount() || hits != snapshot.getSecondaryCount()) {
            double eyeDist = NebulaRuntime.computeDistance(Math.sqrt(snapshot.getBounds().distanceToSqr(player.getEyePosition())), 1);
            long ageTicks = InfernoBossController.INSTANCE.getTimestamp() - snapshot.getTimestamp();
            NebulaChatLogger.logText(
                "Inferno Pillar",
                "#" + stand.getId() + ": " + seconds + "s " + hits + " hits, " + ageTicks + "t after landing, " + eyeDist + " from your eyes"
            );
            snapshot.setCount(seconds);
            snapshot.setSecondaryCount(hits);
        }
    }

    private void pruneRemovedPillars(Set<Integer> seenIds) {
        List<EntitySnapshot> expired = new ArrayList<>();
        for (EntitySnapshot snapshot : entriesMap.values()) {
            if (!seenIds.contains(snapshot.getArmorStand().getId())) {
                expired.add(snapshot);
            }
        }
        for (EntitySnapshot snapshot : expired) {
            int id = snapshot.getArmorStand().getId();
            entriesMap.remove(id);
            long elapsed = InfernoBossController.INSTANCE.getTimestamp() - snapshot.getTimestamp();
            NebulaChatLogger.logText(
                "Inferno Pillar",
                "#" + id + " gone at " + snapshot.getCount() + "s " + snapshot.getSecondaryCount() + " hits, " + elapsed + "t after landing"
            );
        }
    }

    private EntitySnapshot parsePillarArmorStand(ArmorStand armorStand) {
        BlockPos pos = new BlockPos(
            (int) Math.floor(armorStand.getX()),
            MathKt.roundToInt(armorStand.getY() - 2.13),
            (int) Math.floor(armorStand.getZ())
        );
        AABB bounds = new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 4, pos.getZ() + 1);
        long now = InfernoBossController.INSTANCE.getTimestamp();
        Vec3 headsPos = this.resolveRecentHeadsPosition(now);
        boolean isOurs = InfernoBossController.INSTANCE.getEntryAlt() == InfernoBossController.NoneKind.BOSS
            && armorStand.tickCount <= 2
            && headsPos != null
            && headsPos.distanceTo(bounds.getCenter()) <= 4.5;
        this.logPillarLanding(armorStand, pos, bounds, now, headsPos, isOurs);
        return new EntitySnapshot(armorStand, bounds, now - (long) armorStand.tickCount, isOurs);
    }

    private Vec3 resolveRecentHeadsPosition(long now) {
        if (!entriesList.isEmpty()) {
            return this.computeAverageHeadPosition();
        }
        if (position != null && now - ALT_TIMESTAMP <= 2L) {
            return position;
        }
        return null;
    }

    private void logPillarLanding(
        ArmorStand armorStand,
        BlockPos pos,
        AABB bounds,
        long now,
        Vec3 headsPos,
        boolean isOurs
    ) {
        String headDetail = formatHeadDetail(now, headsPos, bounds);
        LivingEntity boss = SlayerBossEntityTracker.INSTANCE.getLivingEntity();
        String bossDist = boss != null
            ? String.valueOf(NebulaRuntime.computeDistance(WorldUtils.horizontalDistance(boss.position(), bounds.getCenter()), 1))
            : "unknown";
        double playerDist = NebulaRuntime.computeDistance(
            WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), bounds.getCenter()), 1
        );
        double bossPct = NebulaRuntime.computeDistance(SlayerBossEntityTracker.INSTANCE.getLivingEntityAlt(), 1);
        String ownerTag = isOurs ? "ours" : "not ours";
        NebulaChatLogger.logText(
            "Inferno Pillar",
            "#" + armorStand.getId() + " landed at " + pos.toShortString() + ", age " + armorStand.tickCount
                + ": " + ownerTag + " (" + headDetail + "), " + bossDist + " from our boss, " + playerDist
                + " from you, " + InfernoBossController.INSTANCE.getEntryAlt() + " for " + (now - timestamp)
                + "t, boss at " + bossPct + "%"
        );
    }

    private static String formatHeadDetail(long now, Vec3 headsPos, AABB bounds) {
        if (headsPos == null) {
            return "no heads of our boss";
        }
        double dist = NebulaRuntime.computeDistance(headsPos.distanceTo(bounds.getCenter()), 1);
        if (!entriesList.isEmpty()) {
            return entriesList.size() + " heads, " + (now - TIMESTAMP) + "t into the wind-up, " + dist + " from it";
        }
        return "our heads came down " + (now - ALT_TIMESTAMP) + "t ago, " + dist + " from it";
    }

    private Vec3 computeAverageHeadPosition() {
        double sumX = 0.0;
        double sumY = 0.0;
        double sumZ = 0.0;
        for (ArmorStand stand : entriesList) {
            sumX += stand.getX();
            sumY += stand.getY();
            sumZ += stand.getZ();
        }
        double size = (double) entriesList.size();
        return new Vec3(sumX / size, sumY / size, sumZ / size);
    }

    private boolean hasPillarSkullTexture(ArmorStand armorStand) {
        String encoded = MobHeadTextureUtil.resolveLabelForEntity(armorStand, EquipmentSlot.MAINHAND);
        if (encoded == null) {
            return false;
        }
        Object result;
        try {
            byte[] decoded = Base64.getDecoder().decode(encoded);
            String json = new String(decoded, Charsets.UTF_8);
            result = KotlinResultUtils.of(KotlinStdlib.containsSeq(json, "texture/9c2e9d8395cacd99", false, 2));
        } catch (Throwable throwable) {
            result = KotlinResultUtils.of(ResultKt.createFailure(throwable));
        }
        return Boolean.TRUE.equals(KotlinResultUtils.isFailure(result) ? Boolean.FALSE : result);
    }

    private void clearState() {
        entriesMap.clear();
        entriesList.clear();
        entry = InfernoBossController.NoneKind.NONE;
        TIMESTAMP = -1L;
        active = false;
        position = null;
    }

    public static final boolean checkEntriesList(ArmorStand armorStand) {
        return armorStand.tickCount <= 2
            && INSTANCE.hasPillarSkullTexture(armorStand)
            && !entriesList.contains(armorStand);
    }

    public static final class EntitySnapshot {

        private final ArmorStand armorStand;
        private final AABB bounds;
        private final long timestamp;
        private final boolean enabled;
        private int count = -1;
        private int secondaryCount = -1;
        private final List<Vec3> items;

        public EntitySnapshot(ArmorStand armorStand, AABB bounds, long timestamp, boolean enabled) {
            this.armorStand = armorStand;
            this.bounds = bounds;
            this.timestamp = timestamp;
            this.enabled = enabled;
            this.items = CollectionsKt.listOf(
                new Vec3(bounds.minX, bounds.minY, bounds.minZ),
                new Vec3(bounds.minX, bounds.minY, bounds.maxZ),
                new Vec3(bounds.maxX, bounds.minY, bounds.minZ),
                new Vec3(bounds.maxX, bounds.minY, bounds.maxZ)
            );
        }

        public ArmorStand getArmorStand() {
            return this.armorStand;
        }

        public AABB getBounds() {
            return this.bounds;
        }

        public long getTimestamp() {
            return this.timestamp;
        }

        public boolean isEnabled() {
            return this.enabled;
        }

        public int getCount() {
            return this.count;
        }

        public void setCount(int count) {
            this.count = count;
        }

        public int getSecondaryCount() {
            return this.secondaryCount;
        }

        public void setSecondaryCount(int secondaryCount) {
            this.secondaryCount = secondaryCount;
        }

        public List<Vec3> getItems() {
            return this.items;
        }
    }
}
