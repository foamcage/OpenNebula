package zip.nebula.client.feature.slayer.inferno;

import java.util.Iterator;
import java.util.Objects;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.util.entity.HypixelMobTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
public final class InfernoVanquisherWatcher {
   public static final InfernoVanquisherWatcher INSTANCE = new InfernoVanquisherWatcher();
   public static Vec3 position;
   public static LivingEntity livingEntity;
   public static long timestamp;
   public static long secondaryTimestamp;

   public final void setPosition(String str) {
      if (position != null) {
         position = null;
         livingEntity = null;
         NebulaChatLogger.logText("Vanquisher", "Stopped looking for the Vanquisher: " + str);
      }
   }

   public final Vec3 getPosition() {
      return position;
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (Objects.equals(StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString(), "A Vanquisher is spawning nearby!")) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            Vec3 vec = player.position();
            if (vec != null) {
               Vec3 vec2 = vec;
               position = vec2;
               livingEntity = null;
               timestamp = System.currentTimeMillis();
               secondaryTimestamp = timestamp;
               double value = NebulaRuntime.computeDistance(vec2.x, 1);
               double value2 = NebulaRuntime.computeDistance(vec2.z, 1);
               double value3 = value;
               NebulaChatLogger.logText("Vanquisher", "Spawn announced, expecting it near " + value3 + ", " + value2);
               return;
            }
         }
      }
   }

   public final boolean canHandleLivingEntity(LivingEntity livingEntity2) {
      return SlayerMainFeature.INSTANCE.getKillVanquishers() && this.shouldVanquisher(livingEntity2);
   }

   public final boolean shouldVanquisher(LivingEntity livingEntity2) {
      return livingEntity2 instanceof WitherBoss && Objects.equals(HypixelMobTracker.INSTANCE.getMobName(livingEntity2), "Vanquisher");
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      position = null;
      livingEntity = null;
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (position != null) {
         if (livingEntity != null) {
            LivingEntity livingEntity2 = livingEntity;
            if (livingEntity2.isDeadOrDying()) {
               INSTANCE.setPosition("it died");
               return;
            }

            if (livingEntity2.isRemoved()) {
               livingEntity = null;
               double value = NebulaRuntime.computeDistance(position.x, 1);
               double value2 = NebulaRuntime.computeDistance(position.z, 1);
               double value3 = value;
               NebulaChatLogger.logText("Vanquisher", "Out of sight, last seen at " + value3 + ", " + value2);
            }
         }

         LivingEntity livingEntity3 = livingEntity;
         if (livingEntity == null) {
            Sequence sequence = MobHeadTextureUtil.getSequence();
            sequence = SequencesKt.filter(sequence, InfernoVanquisherWatcher.ActionCallback.INSTANCE);
            Iterator it = sequence.iterator();

            livingEntity3 = null;
            while (it.hasNext()) {

               Object obj = it.next();
               LivingEntity livingEntity4 = (LivingEntity)obj;
               if (!MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity4) && INSTANCE.shouldVanquisher(livingEntity4)) {
                  livingEntity3 = (LivingEntity)obj;
                  break;
               }
            }

         }

         LivingEntity livingEntity5 = livingEntity3;
         if (livingEntity5 != null) {
            if (livingEntity == null) {
               NebulaChatLogger.logText(
                  "Vanquisher", "In sight, " + NebulaRuntime.computeFactor(livingEntity5.distanceTo(MinecraftAccessor.getPlayer()), 1) + " away"
               );
            }

            livingEntity = livingEntity5;
            position = livingEntity5.position();
            secondaryTimestamp = System.currentTimeMillis();
         } else {
            if (System.currentTimeMillis() - secondaryTimestamp > 60000L) {
               this.setPosition("not seen for 60 s");
            }
         }
      }
   }

   public final boolean checkTimestamp() {
      return System.currentTimeMillis() - timestamp >= 10000L;
   }

   public final boolean isPosition() {
      return SlayerMainFeature.INSTANCE.getKillVanquishers() && position != null && livingEntity == null;
   }

   public static final class ActionCallback implements Function1 {
      public static final InfernoVanquisherWatcher.ActionCallback INSTANCE = new InfernoVanquisherWatcher.ActionCallback();

      public final Boolean resolveFlag(Object obj) {
         return obj instanceof LivingEntity;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlag(obj);
      }
   }
}
