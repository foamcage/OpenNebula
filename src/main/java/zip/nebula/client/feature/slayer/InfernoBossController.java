package zip.nebula.client.feature.slayer;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map.Entry;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.RangesKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.slayer.core.HellionShieldManager;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
import zip.nebula.client.feature.slayer.inferno.BlazeDemonTracker;
import zip.nebula.client.feature.slayer.inferno.InfernoDodgeController;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class InfernoBossController {

    public static final InfernoBossController INSTANCE = new InfernoBossController();
    public static final List<Double> ITEMS = CollectionsKt.listOf(0.5);
    public static final List<Double> items = CollectionsKt.listOf(2.0 / 3.0, 1.0 / 3.0);
    public static final ClosedFloatingPointRange<Double> closedFloatingPoint = RangesKt.rangeTo(-0.5, 4.5);

    public static final EnumMap<QuaziiKind, LivingEntity> enumMap = new EnumMap<>(QuaziiKind.class);
    public static final EnumSet<QuaziiKind> enumSet = EnumSet.noneOf(QuaziiKind.class);
    public static final ArrayDeque<Pair<Long, Vec3>> pendingQueue = new ArrayDeque<>();

    public static NoneKind entry = NoneKind.NONE;
    public static HellionShieldManager.Tag secondaryEntry;
    public static LivingEntity livingEntity;
    public static LivingEntity secondaryLivingEntity;
    public static final Map<QuaziiKind, LivingEntity> entries = enumMap;
    public static Map<QuaziiKind, Vec3> secondaryEntries = MapsKt.emptyMap();
    public static Vec3 position;
    public static Set<QuaziiKind> altEntries = SetsKt.emptySet();
    public static long timestamp;
    public static HellionShieldManager.Tag altEntry;
    public static long TIMESTAMP = -1L;
    public static long ALT_TIMESTAMP = -1L;
    public static float factor;
    public static int count = -1;
    public static int secondaryCount = -1;
    public static long SECONDARY_TIMESTAMP = -1L;
    public static float secondaryFactor;
    public static boolean active;
    public static double amount;
    public static double AMOUNT = Double.NaN;
    public static double ALT_AMOUNT = Double.NaN;
    public static Vec3 secondaryPosition;
    public static long FALLBACK_TIMESTAMP = -1L;
    public static double SECONDARY_AMOUNT = -1.0;
    public static long secondaryTimestamp;

    public final boolean canHandleLivingEntity(LivingEntity entity) {
        return !MinecraftAccessor.getLevel().noCollision(entity, entity.getBoundingBox().deflate(0.05));
    }

    public final QuaziiKind getSecondaryCount() {
        return secondaryCount <= 1 ? QuaziiKind.QUAZII : QuaziiKind.TYPHOEUS;
    }

    public final Vec3 getPosition() {
        return position;
    }

    public final Set<QuaziiKind> getAltEntries() {
        return altEntries;
    }

    public final LivingEntity getSecondaryLivingEntity() {
        return secondaryLivingEntity;
    }

    public final LivingEntity getLivingEntity() {
        return livingEntity;
    }

    public final NoneKind getEntryAlt() {
        return entry;
    }

    public final boolean isEntry() {
        return entry == NoneKind.SPLIT || entry == NoneKind.DEMONS;
    }

    public final HellionShieldManager.Tag getSecondaryEntry() {
        return secondaryEntry;
    }

    public final long getTimestamp() {
        return timestamp;
    }

    public final Vec3 getSecondaryPosition() {
        return secondaryPosition;
    }

    public final long getTimestampAlt() {
        return timestamp - SECONDARY_TIMESTAMP;
    }

    public final Map<QuaziiKind, LivingEntity> getEntries() {
        return entries;
    }

    public final Map<QuaziiKind, Vec3> getSecondaryEntries() {
        return secondaryEntries;
    }

    public final long getSECONDARY_TIMESTAMP() {
        return SECONDARY_TIMESTAMP;
    }

    public final HellionShieldManager.PrimaryMode getEntry() {
        if (entry == NoneKind.BOSS || position == null || altEntry == null) {
            return null;
        }
        HellionShieldManager.PrimaryMode attunement = altEntry.getAttunement();
        if (attunement == null) {
            return null;
        }
        Integer hits = altEntry.getHits();
        return (hits != null && hits == 1 && ALT_TIMESTAMP > TIMESTAMP) ? attunement.getStatePrimary() : attunement;
    }

    public final boolean shouldSecondaryLiving(LivingEntity candidate) {
        if (candidate != secondaryLivingEntity || candidate.getVehicle() == null) {
            return false;
        }
        if (FALLBACK_TIMESTAMP < 0L || timestamp < FALLBACK_TIMESTAMP + 37L) {
            return false;
        }
        for (Entry<QuaziiKind, LivingEntity> demonEntry : enumMap.entrySet()) {
            if (demonEntry.getValue() == candidate && altEntries.contains(demonEntry.getKey())) {
                return false;
            }
        }
        return true;
    }

    public final void updateCount() {
        count = -1;
        entry = NoneKind.NONE;
        secondaryEntry = null;
        altEntry = null;
        TIMESTAMP = -1L;
        ALT_TIMESTAMP = -1L;
        factor = 0.0F;
        livingEntity = null;
        secondaryLivingEntity = null;
        enumMap.clear();
        enumSet.clear();
        pendingQueue.clear();
        secondaryEntries = MapsKt.emptyMap();
        altEntries = SetsKt.emptySet();
        position = null;
        secondaryCount = -1;
        SECONDARY_TIMESTAMP = -1L;
        secondaryFactor = 0.0F;
        active = false;
        AMOUNT = Double.NaN;
        ALT_AMOUNT = Double.NaN;
        secondaryPosition = null;
        FALLBACK_TIMESTAMP = -1L;
        SECONDARY_AMOUNT = -1.0;
    }

    @Subscribe(priority = 1)
    public final void onStart(ClientTickEvent.Start start) {
        timestamp++;
        LivingEntity trackedBoss = SlayerBossEntityTracker.INSTANCE.getLivingEntity();
        if (SlayerQuestTracker.INSTANCE.getRevenantHorror() != SlayerBossType.InfernoDemonlord
            || trackedBoss == null
            || MinecraftAccessor.getPlayer() == null) {
            if (entry != NoneKind.NONE) {
                this.updateCount();
            }
            return;
        }
        this.tickActiveBoss(trackedBoss);
    }

    private void tickActiveBoss(LivingEntity boss) {
        if (boss.getId() != count) {
            this.updateCount();
            count = boss.getId();
        }
        recordPlayerPositionSample();
        updateBossShieldTag(boss);
        pruneDeadDemonsAndSyncTimers();
        if (entry == NoneKind.SPLIT || entry == NoneKind.DEMONS) {
            this.scanSplitDemons(boss);
        }
        if (hasAnyUnmountedDemon()) {
            secondaryEntries = MapsKt.emptyMap();
        }
        Map<QuaziiKind, HellionShieldManager.Tag> demonTags = resolveDemonShieldTags();
        this.updateBossPhase(boss);
        this.updateCombatTargets(boss, demonTags);
        InfernoDodgeController.INSTANCE.updateInfernoDodgeSecondary();
    }

    private static void recordPlayerPositionSample() {
        pendingQueue.addLast(TuplesKt.to(timestamp, MinecraftAccessor.getPlayer().position()));
        if (pendingQueue.size() > 6) {
            pendingQueue.removeFirst();
        }
    }

    private void updateBossShieldTag(LivingEntity boss) {
        HellionShieldManager.Tag resolved = HellionShieldManager.INSTANCE.resolveEntity(boss);
        HellionShieldManager.Tag validTag = (resolved != null && this.acceptQuestSecondsLeft(resolved.getSecondsLeft()))
            ? resolved
            : null;
        secondaryEntry = validTag;
        if (boss.getHealth() < factor - 1000000.0F) {
            ALT_TIMESTAMP = timestamp;
        }
        factor = boss.getHealth();
        if (validTag != null) {
            HellionShieldManager.PrimaryMode prevAttune = altEntry != null ? altEntry.getAttunement() : null;
            Integer prevHits = altEntry != null ? altEntry.getHits() : null;
            if (validTag.getAttunement() != prevAttune || !Objects.equals(validTag.getHits(), prevHits)) {
                TIMESTAMP = timestamp;
            }
            altEntry = validTag;
        }
    }

    private void pruneDeadDemonsAndSyncTimers() {
        Map<QuaziiKind, LivingEntity> deadDemons = new LinkedHashMap<>();
        for (Entry<QuaziiKind, LivingEntity> demonEntry : enumMap.entrySet()) {
            if (MobHeadTextureUtil.matchesEntityPrimaryAlt(demonEntry.getValue())) {
                deadDemons.put(demonEntry.getKey(), demonEntry.getValue());
            }
        }
        for (Entry<QuaziiKind, LivingEntity> deadEntry : deadDemons.entrySet()) {
            enumMap.remove(deadEntry.getKey());
            NebulaChatLogger.logText("Inferno Boss", "Lost our " + deadEntry.getKey() + " #" + deadEntry.getValue().getId());
            if (enumMap.isEmpty()) {
                position = deadEntry.getValue().position();
            }
        }
        for (LivingEntity demon : enumMap.values()) {
            HellionShieldManager.Tag tag = HellionShieldManager.INSTANCE.resolveEntity(demon);
            if (tag != null) {
                this.acceptQuestSecondsLeft(tag.getSecondsLeft());
            }
        }
    }

    private static boolean hasAnyUnmountedDemon() {
        for (LivingEntity demon : enumMap.values()) {
            if (demon.getVehicle() == null) {
                return true;
            }
        }
        return false;
    }

    private static Map<QuaziiKind, HellionShieldManager.Tag> resolveDemonShieldTags() {
        Map<QuaziiKind, HellionShieldManager.Tag> tags = new LinkedHashMap<>(MapsKt.mapCapacity(enumMap.size()));
        for (Entry<QuaziiKind, LivingEntity> demonEntry : enumMap.entrySet()) {
            tags.put(demonEntry.getKey(), HellionShieldManager.INSTANCE.resolveEntityPrimary(demonEntry.getValue()));
        }
        return tags;
    }

    private void updateBossPhase(LivingEntity boss) {
        NoneKind nextPhase = this.computeNextPhase(boss);
        AMOUNT = boss.getY();
        if (nextPhase != entry) {
            double roundedY = NebulaRuntime.computeDistance(boss.getY(), 1);
            NebulaChatLogger.logText(
                "Inferno Boss",
                "Phase " + entry + " -> " + nextPhase + " (boss #" + boss.getId()
                    + " hp=" + boss.getHealth() + " y=" + roundedY + " tag=" + secondaryEntry + ")"
            );
            if (entry == NoneKind.BOSS && nextPhase == NoneKind.SPLIT) {
                this.predictDemonSpawnPositions(boss);
            }
            if (nextPhase == NoneKind.BOSS) {
                secondaryEntries = MapsKt.emptyMap();
                position = null;
            }
            entry = nextPhase;
        }
        if (entry == NoneKind.BOSS && !boss.isInvisible()) {
            ALT_AMOUNT = boss.getY();
        }
    }

    private void updateCombatTargets(LivingEntity boss, Map<QuaziiKind, HellionShieldManager.Tag> demonTags) {
        LivingEntity directTarget = switch (entry) {
            case BOSS -> boss;
            case DEMONS -> findAttackableUnmountedDemon(demonTags);
            default -> null;
        };
        if (!Objects.equals(directTarget, livingEntity)) {
            String targetDesc = formatTargetSummary(directTarget);
            NebulaChatLogger.logText("Inferno Boss", "Target " + targetDesc);
            livingEntity = directTarget;
        }
        LivingEntity focusTarget = directTarget != null ? directTarget : findAnyNonImmuneDemon(demonTags);
        if (!Objects.equals(focusTarget, secondaryLivingEntity) && !Objects.equals(focusTarget, directTarget)) {
            Object focusId = focusTarget != null ? focusTarget.getId() : "none";
            NebulaChatLogger.logText("Inferno Boss", "Focus #" + focusId + " until it can be hit");
        }
        secondaryLivingEntity = focusTarget;
    }

    private static LivingEntity findAttackableUnmountedDemon(Map<QuaziiKind, HellionShieldManager.Tag> demonTags) {
        for (Entry<QuaziiKind, LivingEntity> demonEntry : enumMap.entrySet()) {
            LivingEntity demon = demonEntry.getValue();
            HellionShieldManager.Tag tag = demonTags.get(demonEntry.getKey());
            if (demon.getVehicle() == null && tag != null && !tag.isImmune()) {
                return demon;
            }
        }
        return null;
    }

    private static LivingEntity findAnyNonImmuneDemon(Map<QuaziiKind, HellionShieldManager.Tag> demonTags) {
        for (Entry<QuaziiKind, LivingEntity> demonEntry : enumMap.entrySet()) {
            HellionShieldManager.Tag tag = demonTags.get(demonEntry.getKey());
            if (tag != null && !tag.isImmune()) {
                return demonEntry.getValue();
            }
        }
        return null;
    }

    private static String formatTargetSummary(LivingEntity target) {
        if (target == null) {
            return "none";
        }
        String typePath = EntityType.getKey(target.getType()).getPath();
        HellionShieldManager.Tag tag = HellionShieldManager.INSTANCE.resolveEntity(target);
        return "#" + target.getId() + " " + typePath + " tag=" + tag;
    }

    private void predictDemonSpawnPositions(LivingEntity boss) {
        SECONDARY_TIMESTAMP = timestamp;
        secondaryFactor = boss.getHealth();
        active = false;
        amount = boss.getY();
        double splitY = Double.isNaN(ALT_AMOUNT) ? boss.getY() : ALT_AMOUNT;
        secondaryPosition = new Vec3(boss.getX(), splitY, boss.getZ());
        FALLBACK_TIMESTAMP = -1L;
        enumSet.clear();
        altEntries = SetsKt.emptySet();

        Vec3 refPos = findHistoricalPlayerPosition();
        double dx = boss.getX() - refPos.x;
        double dz = boss.getZ() - refPos.z;
        double dist = Math.hypot(dx, dz);
        Vec3 perp = dist > 1.0E-6 ? new Vec3(-dz / dist * 3.1, 0.0, dx / dist * 3.1) : new Vec3(3.1, 0.0, 0.0);
        Vec3 base = new Vec3(boss.getX(), MinecraftAccessor.getPlayer().getY(), boss.getZ());
        secondaryEntries = MapsKt.mapOf(
            TuplesKt.to(QuaziiKind.QUAZII, base.add(perp)),
            TuplesKt.to(QuaziiKind.TYPHOEUS, base.subtract(perp))
        );
        QuaziiKind primaryKind = this.getSecondaryCount();
        Vec3 predicted = secondaryEntries.get(primaryKind);
        String coordStr = predicted != null
            ? NebulaRuntime.computeDistance(predicted.x, 1) + ", " + NebulaRuntime.computeDistance(predicted.z, 1)
            : "unknown";
        NebulaChatLogger.logText("Inferno Boss", "Split " + secondaryCount + ": " + primaryKind + " spawns near " + coordStr);
    }

    private static Vec3 findHistoricalPlayerPosition() {
        ListIterator<Pair<Long, Vec3>> it = pendingQueue.listIterator(pendingQueue.size());
        while (it.hasPrevious()) {
            Pair<Long, Vec3> sample = it.previous();
            if (sample.getFirst() <= SECONDARY_TIMESTAMP - 5L) {
                return sample.getSecond();
            }
        }
        if (!pendingQueue.isEmpty()) {
            return pendingQueue.first().getSecond();
        }
        return MinecraftAccessor.getPlayer().position();
    }

    private void scanSplitDemons(LivingEntity boss) {
        Vec3 splitPos = secondaryPosition;
        if (splitPos == null) {
            return;
        }
        long elapsed = timestamp - SECONDARY_TIMESTAMP;
        if (elapsed < 15L || elapsed >= 101L || enumSet.size() == QuaziiKind.getEntries().size()) {
            return;
        }
        Vec3 anchor = Math.abs(boss.getY() - splitPos.y) < 4.0 ? boss.position() : splitPos;
        Iterable<?> candidates = KotlinResultUtils.iterable(
            MobHeadTextureUtil.resolveSequenceForBounds(MinecraftAccessor.getPlayer().getBoundingBox().inflate(24.0))
        );
        for (Object obj : candidates) {
            if (obj instanceof LivingEntity entity && checkLivingEntity(entity)) {
                this.tryClaimSplitDemon(entity, splitPos, anchor);
            }
        }
        if (enumSet.size() == QuaziiKind.getEntries().size() && !secondaryEntries.isEmpty()) {
            this.finalizeDemonSplitPredictions(splitPos);
        }
    }

    private void tryClaimSplitDemon(LivingEntity candidate, Vec3 splitPos, Vec3 anchor) {
        String label = BlazeDemonTracker.INSTANCE.resolveTextAlt(candidate);
        if (label == null) {
            return;
        }
        QuaziiKind matchedKind = matchDemonKind(label);
        if (matchedKind == null || enumSet.contains(matchedKind)) {
            return;
        }
        HellionShieldManager.Tag tag = HellionShieldManager.INSTANCE.resolveEntity(candidate);
        if (tag == null) {
            return;
        }
        double radialDist = Math.hypot(candidate.getX() - anchor.x, candidate.getZ() - anchor.z);
        double timerDiff = Math.abs((double) tag.getSecondsLeft() - this.expectedQuestSecondsLeft());
        if (Math.abs(radialDist - 3.1) > 0.4
            || !closedFloatingPoint.contains(candidate.getY() - splitPos.y)
            || timerDiff > 1.5) {
            return;
        }
        enumMap.put(matchedKind, candidate);
        enumSet.add(matchedKind);
        if (FALLBACK_TIMESTAMP < 0L) {
            FALLBACK_TIMESTAMP = timestamp;
        }
        Vec3 predicted = secondaryEntries.get(matchedKind);
        String predOffset = predicted != null
            ? " " + NebulaRuntime.computeDistance(Math.hypot(candidate.getX() - predicted.x, candidate.getZ() - predicted.z), 2) + " from the prediction"
            : "";
        NebulaChatLogger.logText(
            "Inferno Boss",
            "Found our " + matchedKind + " #" + candidate.getId()
                + " riding=" + (candidate.getVehicle() != null)
                + ", " + (timestamp - SECONDARY_TIMESTAMP) + "t after the split," + predOffset
        );
    }

    private static QuaziiKind matchDemonKind(String label) {
        for (QuaziiKind kind : QuaziiKind.getEntries()) {
            if (label.contains(kind.getText())) {
                return kind;
            }
        }
        return null;
    }

    private void finalizeDemonSplitPredictions(Vec3 splitPos) {
        Map<QuaziiKind, LivingEntity> walled = new LinkedHashMap<>();
        for (Entry<QuaziiKind, LivingEntity> demonEntry : enumMap.entrySet()) {
            if (this.canHandleLivingEntity(demonEntry.getValue())) {
                walled.put(demonEntry.getKey(), demonEntry.getValue());
            }
        }
        altEntries = CollectionsKt.toSet(walled.keySet());
        double playerY = MinecraftAccessor.getPlayer().getY();
        Map<QuaziiKind, Vec3> updatedPreds = new LinkedHashMap<>(MapsKt.mapCapacity(enumMap.size()));
        for (Entry<QuaziiKind, LivingEntity> demonEntry : enumMap.entrySet()) {
            QuaziiKind kind = demonEntry.getKey();
            LivingEntity demon = demonEntry.getValue();
            Vec3 pos = altEntries.contains(kind)
                ? new Vec3(splitPos.x, playerY, splitPos.z)
                : new Vec3(demon.getX(), playerY, demon.getZ());
            updatedPreds.put(kind, pos);
        }
        secondaryEntries = updatedPreds;
        if (!altEntries.isEmpty()) {
            double rx = NebulaRuntime.computeDistance(splitPos.x, 1);
            double rz = NebulaRuntime.computeDistance(splitPos.z, 1);
            NebulaChatLogger.logText(
                "Inferno Boss",
                altEntries + " riding inside a wall, expecting them at the split spot " + rx + ", " + rz
            );
        }
    }

    private double expectedQuestSecondsLeft() {
        return SECONDARY_AMOUNT - (double) (timestamp - secondaryTimestamp) / 20.0;
    }

    private boolean acceptQuestSecondsLeft(int secondsLeft) {
        if (SECONDARY_AMOUNT >= 0.0 && Math.abs((double) secondsLeft - this.expectedQuestSecondsLeft()) > 2.0) {
            return false;
        }
        SECONDARY_AMOUNT = (double) secondsLeft;
        secondaryTimestamp = timestamp;
        return true;
    }

    private Integer computePassedSplitThresholds(LivingEntity boss) {
        double maxHp = MobHeadTextureUtil.resolveDistanceForEntityPrimary(boss);
        if (boss.getHealth() == 1024.0F || maxHp == 1024.0) {
            return null;
        }
        int tier = SlayerQuestTracker.INSTANCE.getCount();
        List<Double> thresholds = (tier >= 1 && tier < 3) ? ITEMS : items;
        int passed = 0;
        for (Double ratio : thresholds) {
            if ((double) boss.getHealth() < ratio * maxHp) {
                passed++;
            }
        }
        return passed;
    }

    private NoneKind computeNextPhase(LivingEntity boss) {
        Integer splitCount = this.computePassedSplitThresholds(boss);
        if (splitCount == null) {
            return entry == NoneKind.NONE ? NoneKind.BOSS : entry;
        }
        if (secondaryCount < 0) {
            secondaryCount = splitCount;
            if (!boss.isInvisible()) {
                return NoneKind.BOSS;
            }
            secondaryFactor = boss.getHealth();
            active = true;
            amount = boss.getY();
            return NoneKind.SPLIT;
        }
        if (splitCount > secondaryCount) {
            secondaryCount = splitCount;
            return NoneKind.SPLIT;
        }
        if (!this.isEntry()) {
            return NoneKind.BOSS;
        }
        if (boss.isInvisible()) {
            active = true;
        }
        amount = Math.max(amount, boss.getY());
        boolean descended = boss.getY() <= amount - 10.0 || amount < ALT_AMOUNT + 10.0;
        if (active && !boss.isInvisible() && descended && Math.abs(boss.getY() - AMOUNT) < 1.0) {
            return NoneKind.BOSS;
        }
        if (!active && boss.getHealth() < secondaryFactor) {
            return NoneKind.BOSS;
        }
        return !enumMap.isEmpty() ? NoneKind.DEMONS : NoneKind.SPLIT;
    }

    public static final boolean checkLivingEntity(LivingEntity entity) {
        return (entity instanceof WitherSkeleton || entity instanceof ZombifiedPiglin)
            && entity.tickCount <= 10
            && !MobHeadTextureUtil.matchesEntityPrimaryAlt(entity);
    }

    public enum QuaziiKind {
        QUAZII("\u24c6\u24ca\u24b6\u24cf\u24be\u24be"),
        TYPHOEUS("\u24c9\u24ce\u24c5\u24bd\u24c4\u24ba\u24ca\u24c8");

        public static final EnumEntries<QuaziiKind> ENTRIES = EnumEntriesKt.enumEntries(values());
        public final String text;

        QuaziiKind(String text) {
            this.text = text;
        }

        public String getText() {
            return this.text;
        }

        public static EnumEntries<QuaziiKind> getEntries() {
            return ENTRIES;
        }
    }

    public enum NoneKind {
        NONE,
        BOSS,
        SPLIT,
        DEMONS;

        public static final EnumEntries<NoneKind> ENTRIES = EnumEntriesKt.enumEntries(values());
    }
}
