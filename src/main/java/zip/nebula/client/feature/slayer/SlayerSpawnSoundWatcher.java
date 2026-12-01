package zip.nebula.client.feature.slayer;

import com.github.benmanes.caffeine.cache.Caffeine;
import dev.obliqa.ObliqaBootstrapGuard;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.Unit;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.sequences.Sequence;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.InputEvents.PlayerInteractionEvent;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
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

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfbbda0} ({@code Java_zip_nebula_client_lIlIIlIIIlIlIllIIIIllIIIIlIIIIlIlIIlIIIlllIIIIIlIIIlIllIIIIIIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/lIlIIlIIIlIlIllIIIIllIIIIlIIIIlIlIIlIIIlllIIIIIlIIIlIllIIIIIIlIl}
    * @jniSymbol {@code lIIIllIIllIIIlIllllllIllIlIlIllIIlIIlIIlIIIlIllIIIlIllllIllllIlI}
    */
   private final native void handleBossSpawnSound(String str, float floatVal, float floatVal2, Vec3 vec);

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

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfbbda0}
    * JNI Export: {@code Java_zip_nebula_client_lIlIIlIIIlIlIllIIIIllIIIIlIIIIlIlIIlIIIlllIIIIIlIIIlIllIIIIIIlIl__00024obliqa}
    * Original Class: {@code zip/nebula/client/lIlIIlIIIlIlIllIIIIllIIIIlIIIIlIlIIlIIIlllIIIIIlIIIlIllIIIIIIlIl}
    */
   private static native void $obliqa();

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfbbda0} ({@code Java_zip_nebula_client_lIlIIlIIIlIlIllIIIIllIIIIlIIIIlIlIIlIIIlllIIIIIlIIIlIllIIIIIIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/lIlIIlIIIlIlIllIIIIllIIIIlIIIIlIlIIlIIIlllIIIIIlIIIlIllIIIIIIlIl}
    * @jniSymbol {@code IIlIIIlIlllIIllIlIIllllIIIIIlllIIIIllllllIIIIlIlllIIlIllIIIIIllI}
    */
   private final native void handleMinibossSpawnSound(String str, float floatVal, float floatVal2, Vec3 vec);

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
