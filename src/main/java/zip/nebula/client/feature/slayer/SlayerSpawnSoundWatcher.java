package zip.nebula.client.feature.slayer;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.Unit;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.sequences.Sequence;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.core.TickSchedulerUtils;
import zip.nebula.client.event.InputEvents.PlayerInteractionEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.feature.slayer.core.SlayerFireVeilHelper;
import zip.nebula.client.feature.slayer.core.SlayerQuestStage;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class SlayerSpawnSoundWatcher {
    public static final SlayerSpawnSoundWatcher INSTANCE = new SlayerSpawnSoundWatcher();
    public static final Cache entryCache = Caffeine.newBuilder().expireAfterWrite(2L, TimeUnit.SECONDS).build();
    public static final Cache secondaryEntryCache = Caffeine.newBuilder().expireAfterWrite(2L, TimeUnit.SECONDS).build();

    public final void updateEntryCache() {
        entryCache.invalidateAll();
        secondaryEntryCache.invalidateAll();
    }

    @Subscribe
    public final void onPre(PacketProcessEvent.Pre pre) {
        Packet packet = pre.getPacket();
        if (!(packet instanceof ClientboundSoundPacket soundPacket)) {
            return;
        }

        String registeredName = soundPacket.getSound().getRegisteredName();
        float volume = soundPacket.getVolume();
        float pitch = soundPacket.getPitch();
        Vec3 position = new Vec3(soundPacket.getX(), soundPacket.getY(), soundPacket.getZ());
        this.handleBossSpawnSound(registeredName, volume, pitch, position);
        this.handleMinibossExplosionSound(registeredName, volume, pitch, position);
    }

    private void handleMinibossExplosionSound(String soundName, float volume, float pitch, Vec3 pos) {
        if (volume != 0.6F || pitch != 1.2857143F || !Objects.equals(soundName, "minecraft:entity.generic.explode")) {
            return;
        }

        Vec3 horizontalKey = new Vec3(pos.x, 0.0, pos.z);
        Integer prev = (Integer) secondaryEntryCache.getIfPresent(horizontalKey);
        int nextCount = (prev != null ? prev : 0) + 1;
        secondaryEntryCache.put(horizontalKey, nextCount);

        if (nextCount == 1) {
            NebulaChatLogger.logText("Mini boss spawn sounds reached threshold at " + pos);
            new PlayerInteractionEvent.Variant(pos).postEvent();
        } else {
            NebulaChatLogger.logText("Mini boss spawn sound detected, but it's most likely duplicated.");
        }
    }

    private void handleBossSpawnSound(String soundName, float volume, float pitch, Vec3 pos) {
        if (volume != 0.5F || isBossAlreadyActive()) {
            return;
        }

        boolean isWither = Objects.equals(soundName, "minecraft:entity.wither.shoot") && Entry.INSTANCE.getEntries().contains(pitch);
        boolean isArrow = Objects.equals(soundName, "minecraft:entity.arrow.shoot") && Entry.INSTANCE.getSecondaryEntries().contains(pitch);
        if (!isWither && !isArrow) {
            return;
        }

        SpawnCounts counts = (SpawnCounts) entryCache.get(pos, key -> new SpawnCounts(0, 0));
        if (isWither) {
            counts.setWither(counts.getWither() + 1);
        }
        if (isArrow) {
            counts.setArrow(counts.getArrow() + 1);
        }
        if (counts.getWither() < 3 || counts.getArrow() < 2 || isBossEntityPresent()) {
            return;
        }
        if (!verifySpawnOwnership(pos)) {
            return;
        }
        if (!SlayerQuestTracker.INSTANCE.matchesSlayerQuestLine(SlayerQuestStage.BossSpawning, "spawn-sound")) {
            return;
        }

        beginBossSpawningWait(pos, counts);
    }

    private boolean isBossAlreadyActive() {
        return SlayerBossEntityTracker.INSTANCE.getLivingEntity() != null
            || SlayerBossEntityTracker.INSTANCE.getPosition() != null
            || SlayerQuestTracker.INSTANCE.getUiState() == SlayerQuestStage.BossSpawned;
    }

    private boolean isBossEntityPresent() {
        return SlayerBossEntityTracker.INSTANCE.getArmorStand() != null
            || SlayerBossEntityTracker.INSTANCE.getLivingEntity() != null
            || SlayerBossEntityTracker.INSTANCE.getPosition() != null;
    }

    private boolean verifySpawnOwnership(Vec3 pos) {
        Map hitMobs = SlayerFireVeilHelper.INSTANCE.getEntryCache();
        for (Object key : hitMobs.keySet()) {
            LivingEntity mob = (LivingEntity) key;
            if (mob.position().distanceTo(pos) < 3.0) {
                return true;
            }
        }

        logHitMobDistances(hitMobs, pos);
        if (hasVisibleRemotePlayerNearby(pos)) {
            NebulaChatLogger.logText("Boss spawn sounds detected but no nearby hit mobs, most likely not our boss spawning, ignoring.");
            return false;
        }

        NebulaChatLogger.logText("Boss spawn sounds detected, no nearby hit mobs but also no other players nearby \u2014 treating as ours.");
        return true;
    }

    private void logHitMobDistances(Map hitMobs, Vec3 pos) {
        for (Object key : hitMobs.keySet()) {
            LivingEntity mob = (LivingEntity) key;
            double dist = mob.position().distanceTo(pos);
            double horiz = WorldUtils.horizontalDistance(mob.position(), pos);
            double yDiff = Math.abs(mob.position().y - pos.y);
            NebulaChatLogger.logText("Distance: " + dist + ", horizontal: " + horiz + ", y-diff: " + yDiff);
        }
    }

    private boolean hasVisibleRemotePlayerNearby(Vec3 pos) {
        Iterator iterator = MobHeadTextureUtil.resolveSequenceForBounds(WorldUtils.cubeAround(pos, 7.0)).iterator();
        while (iterator.hasNext()) {
            Entity entity = (Entity) iterator.next();
            if (entity instanceof RemotePlayer && !Objects.equals(entity, MinecraftAccessor.getPlayer())) {
                PlayerTeam team = entity.getTeam();
                Team.Visibility visibility = team != null ? team.getNameTagVisibility() : null;
                if (visibility != Team.Visibility.NEVER) {
                    return true;
                }
            }
        }
        return false;
    }

    private void beginBossSpawningWait(Vec3 pos, SpawnCounts counts) {
        SlayerBossEntityTracker.INSTANCE.setPosition(pos);
        NebulaChatLogger.logText("Boss spawning at " + pos + " (wither: " + counts.getWither() + ", arrow: " + counts.getArrow() + ")");
        new PlayerInteractionEvent.DirectVariant(false, false, 3, null).postEvent();
        SlayerQuestTracker.INSTANCE.setTimestamp(SlayerQuestTracker.INSTANCE.getSecondaryUi());

        IntRef ticks = new IntRef();
        TickSchedulerUtils.waitUntil(
            TickScheduler.COMPANION.getPreTickScheduler(),
            () -> checkBossSpawnProgress(ticks, pos),
            DurationKt.toDuration(4, DurationUnit.SECONDS),
            () -> onBossSpawnTimeout(pos),
            SlayerSpawnSoundWatcher::onBossSpawnResolved
        );
    }

    private boolean hasOtherPlayersBossAt(Vec3 pos, int maxTicksAlive) {
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(WorldUtils.cubeAround(pos, 5.0));
        Iterator iterator = sequence.iterator();
        while (iterator.hasNext()) {
            Entity entity = (Entity) iterator.next();
            if (entity.tickCount <= maxTicksAlive && SlayerBossEntityTracker.INSTANCE.canHandleEntityAlt(entity)) {
                return true;
            }
        }
        return false;
    }

    private static Unit onBossSpawnResolved() {
        return Unit.INSTANCE;
    }

    private static Unit onBossSpawnTimeout(Vec3 pos) {
        SlayerBossEntityTracker.INSTANCE.setPosition(null);
        NebulaChatLogger.logText("Failed to find boss after spawn sound at " + pos);
        resetQuestAfterFalseSpawn("spawn-sound-timeout");
        return Unit.INSTANCE;
    }

    private static boolean checkBossSpawnProgress(IntRef ticks, Vec3 pos) {
        if (SlayerQuestTracker.INSTANCE.getUiState() != SlayerQuestStage.BossSpawning) {
            return true;
        }
        if (SlayerQuestTracker.INSTANCE.getTimestamp() != SlayerQuestTracker.INSTANCE.getSecondaryUi()) {
            NebulaChatLogger.logText("currentKills have changed, most likely not our boss spawning, resetting");
            resetQuestAfterFalseSpawn("spawn-sound-kills-changed");
            return true;
        }

        ticks.element++;
        if (!INSTANCE.hasOtherPlayersBossAt(pos, ticks.element)) {
            return false;
        }

        resetQuestAfterFalseSpawn("spawn-sound-other-player");
        NebulaChatLogger.logText("Another player's boss spawned, resetting state");
        return true;
    }

    private static void resetQuestAfterFalseSpawn(String reason) {
        SlayerQuestTracker.INSTANCE.updateExtraActive();
        SlayerQuestTracker.INSTANCE.matchesSlayerQuestLine(SlayerQuestStage.Started, reason);
        SlayerQuestTracker.INSTANCE.setActive(false);
        new PlayerInteractionEvent.PrimaryVariant().postEvent();
    }

    public static final class Entry {
        public static final Entry INSTANCE = new Entry();
        public static final Set entries = SetsKt.setOf(
            new Float[]{
                0.6984127F,
                0.73015875F,
                0.7619048F,
                0.7936508F,
                0.84126985F,
                0.8730159F,
                0.9047619F,
                0.93650794F
            }
        );
        public static final Set secondaryEntries = SetsKt.setOf(
            new Float[]{
                0.6984127F,
                0.71428573F,
                0.74603176F,
                0.7777778F,
                0.7936508F,
                0.8095238F,
                0.82539684F,
                0.84126985F,
                0.85714287F,
                0.8888889F,
                0.9206349F,
                0.93650794F,
                0.95238096F,
                0.96825397F
            }
        );

        public final Set getEntries() {
            return entries;
        }

        public final Set getSecondaryEntries() {
            return secondaryEntries;
        }
    }

    public static final class SpawnCounts {
        private int wither;
        private int arrow;

        public SpawnCounts() {
            this(0, 0);
        }

        public SpawnCounts(int wither, int arrow) {
            this.wither = wither;
            this.arrow = arrow;
        }

        public SpawnCounts(int wither, int arrow, int mask, DefaultConstructorMarker marker) {
            this(0, 0);
            if ((mask & 1) == 0) {
                this.wither = wither;
            }
            if ((mask & 2) == 0) {
                this.arrow = arrow;
            }
        }

        public final int getWither() {
            return this.wither;
        }

        public final void setWither(int wither) {
            this.wither = wither;
        }

        public final int getArrow() {
            return this.arrow;
        }

        public final void setArrow(int arrow) {
            this.arrow = arrow;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof SpawnCounts that)) {
                return false;
            }
            return this.wither == that.wither && this.arrow == that.arrow;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(this.wither) * 31 + Integer.hashCode(this.arrow);
        }

        @Override
        public String toString() {
            return "SpawnCounts(wither=" + this.wither + ", arrow=" + this.arrow + ")";
        }
    }
}
