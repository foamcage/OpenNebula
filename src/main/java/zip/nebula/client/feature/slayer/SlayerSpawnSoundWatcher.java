package zip.nebula.client.feature.slayer;

import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.Unit;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function1;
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
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.InputEvents.PlayerInteractionEvent;
import zip.nebula.client.feature.slayer.core.SlayerFireVeilHelper;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

import zip.nebula.client.feature.slayer.core.SlayerQuestStage;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
public final class SlayerSpawnSoundWatcher {
   public static final SlayerSpawnSoundWatcher INSTANCE = new SlayerSpawnSoundWatcher();
   public static final com.github.benmanes.caffeine.cache.Cache entryCache = Caffeine.newBuilder().expireAfterWrite(2L, TimeUnit.SECONDS).build();
   public static final com.github.benmanes.caffeine.cache.Cache secondaryEntryCache = Caffeine.newBuilder().expireAfterWrite(2L, TimeUnit.SECONDS).build();

   private static final SlayerSpawnSoundWatcher.SpawnCounts resolveEntry(Function1 callback, Object obj) {
      return (SlayerSpawnSoundWatcher.SpawnCounts)callback.invoke(obj);
   }

   public final void updateEntryCache() {
      entryCache.invalidateAll();
      secondaryEntryCache.invalidateAll();
   }

   private final void handleBossSpawnSound(String str, float floatVal, float floatVal2, Vec3 vec) {
      if (floatVal != 0.6F || floatVal2 != 1.2857143F || !Objects.equals(str, "minecraft:entity.generic.explode")) {
         return;
      }
      Vec3 key = new Vec3(vec.x, 0.0, vec.z);
      Integer prev = (Integer)secondaryEntryCache.getIfPresent(key);
      int nextCount = (prev != null ? prev.intValue() : 0) + 1;
      secondaryEntryCache.put(key, nextCount);
      if (nextCount == 1) {
         NebulaChatLogger.logText("Mini boss spawn sounds reached threshold at " + vec);
         new PlayerInteractionEvent.Variant(vec).postEvent();
      } else {
         NebulaChatLogger.logText("Mini boss spawn sound detected, but it's most likely duplicated.");
      }
   }

   private boolean canHandlePosition(Vec3 vec, int idx) {
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(WorldUtils.cubeAround(vec, 5.0));
      Iterator it = sequence.iterator();

      boolean flag;
      flag = false;
      while (it.hasNext()) {

         Object obj = it.next();
         Entity entity = (Entity)obj;
         if (entity.tickCount <= idx && SlayerBossEntityTracker.INSTANCE.canHandleEntityAlt(entity)) {
            flag = true;
            break;
         }
      }

      return flag;
   }

private final void handleMinibossSpawnSound(String str, float floatVal, float floatVal2, Vec3 vec) {
      if (floatVal != 0.5F) {
         return;
      }
      if (SlayerBossEntityTracker.INSTANCE.getLivingEntity() != null
         || SlayerBossEntityTracker.INSTANCE.getPosition() != null
         || SlayerQuestTracker.INSTANCE.getUiState() == SlayerQuestStage.BossSpawned) {
         return;
      }
      boolean isWither = Objects.equals(str, "minecraft:entity.wither.shoot") && Entry.INSTANCE.getEntries().contains(floatVal2);
      boolean isArrow = Objects.equals(str, "minecraft:entity.arrow.shoot") && Entry.INSTANCE.getSecondaryEntries().contains(floatVal2);
      if (!isWither && !isArrow) {
         return;
      }
      SpawnCounts counts = (SpawnCounts)entryCache.get(vec, key -> resolveEntry((Vec3)key));
      if (isWither) {
         counts.setWither(counts.getWither() + 1);
      }
      if (isArrow) {
         counts.setArrow(counts.getArrow() + 1);
      }
      if (counts.getWither() < 3 || counts.getArrow() < 2) {
         return;
      }
      if (SlayerBossEntityTracker.INSTANCE.getArmorStand() != null
         || SlayerBossEntityTracker.INSTANCE.getLivingEntity() != null
         || SlayerBossEntityTracker.INSTANCE.getPosition() != null) {
         return;
      }
      Map hitMobs = SlayerFireVeilHelper.INSTANCE.getEntryCache();
      boolean hasNearbyHitMob = false;
      for (Object obj : hitMobs.keySet()) {
         LivingEntity mob = (LivingEntity)obj;
         if (mob.position().distanceTo(vec) < 3.0) {
            hasNearbyHitMob = true;
            break;
         }
      }
      if (!hasNearbyHitMob) {
         for (Object obj : hitMobs.keySet()) {
            LivingEntity mob = (LivingEntity)obj;
            double dist = mob.position().distanceTo(vec);
            double horiz = WorldUtils.horizontalDistance(mob.position(), vec);
            double yDiff = Math.abs(mob.position().y - vec.y);
            NebulaChatLogger.logText("Distance: " + dist + ", horizontal: " + horiz + ", y-diff: " + yDiff);
         }
         boolean otherPlayerNearby = false;
         Iterator it = MobHeadTextureUtil.resolveSequenceForBounds(WorldUtils.cubeAround(vec, 7.0)).iterator();
         while (it.hasNext()) {
            Entity entity = (Entity)it.next();
            if (entity instanceof RemotePlayer && !Objects.equals(entity, MinecraftAccessor.getPlayer())) {
               PlayerTeam team = entity.getTeam();
               if ((team != null ? team.getNameTagVisibility() : null) != Team.Visibility.NEVER) {
                  otherPlayerNearby = true;
                  break;
               }
            }
         }
         if (otherPlayerNearby) {
            NebulaChatLogger.logText("Boss spawn sounds detected but no nearby hit mobs, most likely not our boss spawning, ignoring.");
            return;
         }
         NebulaChatLogger.logText("Boss spawn sounds detected, no nearby hit mobs but also no other players nearby \u2014 treating as ours.");
      }
      if (!SlayerQuestTracker.INSTANCE.matchesSlayerQuestLine(SlayerQuestStage.BossSpawning, "spawn-sound")) {
         return;
      }
      SlayerBossEntityTracker.INSTANCE.setPosition(vec);
      NebulaChatLogger.logText("Boss spawning at " + vec + " (wither: " + counts.getWither() + ", arrow: " + counts.getArrow() + ")");
      new PlayerInteractionEvent.DirectVariant(false, false, 3, null).postEvent();
      SlayerQuestTracker.INSTANCE.setTimestamp(SlayerQuestTracker.INSTANCE.getSecondaryUi());
      IntRef ticks = new IntRef();
      TickSchedulerUtils.waitUntil(
         TickScheduler.COMPANION.getPreTickScheduler(),
         () -> canHandleIntRef(ticks, vec),
         DurationKt.toDuration(4, DurationUnit.SECONDS),
         () -> resolvePosition(vec),
         SlayerSpawnSoundWatcher::resolveSoundWatcher
      );
   }

   @Subscribe
   public final void onPre(PacketProcessEvent.Pre pre) {
      Packet packet = pre.getPacket();
      if (packet instanceof ClientboundSoundPacket) {
         ClientboundSoundPacket clientboundSoundPacket = (packet instanceof ClientboundSoundPacket ? (ClientboundSoundPacket)packet : null);
         String registeredName = clientboundSoundPacket.getSound().getRegisteredName();
         float volume = clientboundSoundPacket.getVolume();
         float pitch = clientboundSoundPacket.getPitch();
         Vec3 vec = new Vec3(clientboundSoundPacket.getX(), clientboundSoundPacket.getY(), clientboundSoundPacket.getZ());
         this.handleMinibossSpawnSound(registeredName, volume, pitch, vec);
         this.handleBossSpawnSound(registeredName, volume, pitch, vec);
      }
   }

   private static final Unit resolveSoundWatcher() {
      return Unit.INSTANCE;
   }

   private static final SlayerSpawnSoundWatcher.SpawnCounts resolveEntry(Vec3 vec) {
      return new SlayerSpawnSoundWatcher.SpawnCounts(0, 0, 3, null);
   }

   private static final Unit resolvePosition(Vec3 vec) {
      SlayerBossEntityTracker.INSTANCE.setPosition(null);
      NebulaChatLogger.logText("Failed to find boss after spawn sound at " + vec);
      SlayerQuestTracker.INSTANCE.updateExtraActive();
      SlayerQuestTracker.INSTANCE.matchesSlayerQuestLine(SlayerQuestStage.Started, "spawn-sound-timeout");
      SlayerQuestTracker.INSTANCE.setActive(false);
      new PlayerInteractionEvent.PrimaryVariant().postEvent();
      return Unit.INSTANCE;
   }

   private static final boolean canHandleIntRef(IntRef intRef, Vec3 vec) {
      if (SlayerQuestTracker.INSTANCE.getUiState() != SlayerQuestStage.BossSpawning) {
         return true;
      } else if (SlayerQuestTracker.INSTANCE.getTimestamp() != SlayerQuestTracker.INSTANCE.getSecondaryUi()) {
         NebulaChatLogger.logText("currentKills have changed, most likely not our boss spawning, resetting");
         SlayerQuestTracker.INSTANCE.updateExtraActive();
         SlayerQuestTracker.INSTANCE.matchesSlayerQuestLine(SlayerQuestStage.Started, "spawn-sound-kills-changed");
         SlayerQuestTracker.INSTANCE.setActive(false);
         new PlayerInteractionEvent.PrimaryVariant().postEvent();
         return true;
      } else {
         int idx = intRef.element++;
         if (!INSTANCE.canHandlePosition(vec, intRef.element)) {
            return false;
         } else {
            SlayerQuestTracker.INSTANCE.updateExtraActive();
            SlayerQuestTracker.INSTANCE.matchesSlayerQuestLine(SlayerQuestStage.Started, "spawn-sound-other-player");
            SlayerQuestTracker.INSTANCE.setActive(false);
            new PlayerInteractionEvent.PrimaryVariant().postEvent();
            NebulaChatLogger.logText("Another player's boss spawned, resetting state");
            return true;
         }
      }
   }

   public static final class Entry {
      public static final SlayerSpawnSoundWatcher.Entry INSTANCE = new SlayerSpawnSoundWatcher.Entry();
      public static final Set entries;
      public static final Set secondaryEntries;

      public final Set getEntries() {
         return entries;
      }

      public final Set getSecondaryEntries() {
         return secondaryEntries;
      }

      static {
         Float[] floatVals = new Float[]{0.6984127F, 0.73015875F, 0.7619048F, 0.7936508F, 0.84126985F, 0.8730159F, 0.9047619F, 0.93650794F};
         entries = SetsKt.setOf(floatVals);
         floatVals = new Float[]{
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
         };
         secondaryEntries = SetsKt.setOf(floatVals);
      }
   }

   public static final class SpawnCounts {
      public int wither;
      public int arrow;

      public final void setWither(int wither2) {
         this.wither = wither2;
      }

      public SpawnCounts() {
         this(0, 0, 3, null);
      }

      public SpawnCounts(int wither2, int arrow2) {
         this.wither = wither2;
         this.arrow = arrow2;
      }

      public SpawnCounts(int idx, int index, int offset, DefaultConstructorMarker defaultMarker) {
         if ((offset & 1) != 0) {
            idx = 0;
         }

         if ((offset & 2) != 0) {
            index = 0;
         }

         this(idx, index);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SlayerSpawnSoundWatcher.SpawnCounts)) {
            return false;
         } else {
            SlayerSpawnSoundWatcher.SpawnCounts spawnCounts = (SlayerSpawnSoundWatcher.SpawnCounts)other;
            return !(this.wither != spawnCounts.wither) && (this.arrow == spawnCounts.arrow);
         }
      }

      @Override
      public String toString() {
         return "SpawnCounts(wither=" + this.wither + ", arrow=" + this.arrow + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.wither);
         return idx * 31 + Integer.hashCode(this.arrow);
      }

      public final int getWither() {
         return this.wither;
      }

      public final int getArrow() {
         return this.arrow;
      }

      public final void setArrow(int arrow2) {
         this.arrow = arrow2;
      }
   }
}
