package zip.nebula.client.feature.combat;

import dev.obliqa.ObliqaBootstrapGuard;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.IntIterator;
import kotlin.ranges.IntRange;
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
   public static final HashMap measuredSpeeds = new HashMap();
   public static final HashMap learnedProfiles = new HashMap();
   public static long tickCounter;

   @Subscribe
   private void onSend(PacketEvent.Send send) {
      if (MinecraftAccessor.getInstance().isSameThread()) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            Packet packet = send.getPacket();

            Rotation rotation = switch ((Object) (packet)) {
         case ServerboundUseItemPacket _ -> {
                  Rotation rotation2 = new Rotation(((ServerboundUseItemPacket)packet).getYRot(), ((ServerboundUseItemPacket)packet).getXRot());
                  yield ((ServerboundUseItemPacket)packet).getHand() == InteractionHand.MAIN_HAND ? rotation2 : null;
               }
         case ServerboundSwingPacket _ -> {
                  Rotation rotation3 = Rotation.COMPANION.resolveRotation(player2);
                  yield ((ServerboundSwingPacket)packet).getHand() == InteractionHand.MAIN_HAND ? rotation3 : null;
               }
         case null, default -> null;
      };
            if (rotation != null) {
               Rotation rotation4 = rotation;
               CharSequence str = SkyBlockItemUtils.resolveText(player2.getMainHandItem());
               if (str.length() == 0) {
               } else {
                  String text = (String)str;
                  recentShots.addLast(new BowVelocityLearner.ShotAttempt(text, rotation4, BowTrajectorySolver.INSTANCE.arrowSpawnOrigin(player2.getEyePosition()), System.nanoTime()));

                  while (recentShots.size() > 16) {
                     recentShots.removeFirst();
                  }
               }
            }
         }
      }
   }

   private double horizontalDistance(Vec3 vec, Vec3 vec2) {
      return new Vec3(vec.x - vec2.x, 0.0, vec.z - vec2.z).length();
   }

   private boolean matchesVolleyTrajectory(BowVelocityLearner.ActiveVolley activeVolley, Vec3 vec) {
      Iterable intRange = new IntRange(0, 4);
      boolean flag;
      if (intRange instanceof Collection && ((Collection)intRange).isEmpty()) {
         flag = false;
      } else {
         Iterator it = intRange.iterator();

         flag = false;
         while (it.hasNext()) {

            int idx = ((IntIterator)it).nextInt();
            Vec3 vec2 = BowTrajectorySolver.INSTANCE.simulatePosition(activeVolley.getShotAttempt().getEyePosition(), activeVolley.getLaunchVelocity(), idx);
            if (new Vec3(vec2.x - vec.x, 0.0, vec2.z - vec.z).length() <= 1.0 && Math.abs(vec2.y - vec.y) <= 1.0) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      recentShots.clear();
      activeVolleys.clear();
   }

   public final Double getRecentArrowSpeed(String str) {
      Pair pair = (Pair)measuredSpeeds.get(str);
      if (pair == null) {
         return null;
      } else {
         Pair pair2 = pair;
         double value = ((Number)pair2.component1()).doubleValue();
         long val = ((Number)pair2.component2()).longValue();
         Double value2 = value;
         double value3 = value2.doubleValue();
         return System.nanoTime() - val < 3000000000L ? value2 : null;
      }
   }

   private static final CharSequence formatSpreadAngle(Triple triple) {
      return NebulaRuntime.formatTextAlt(((Number)triple.getFirst()).floatValue()) + "\u00b0";
   }

   public final BowStats.SideArrows getLearnedProfile(String str) {
      BowVelocityLearner.LearnedWeaponProfile learnedWeaponProfile = (BowVelocityLearner.LearnedWeaponProfile)learnedProfiles.get(str);
      if (learnedWeaponProfile != null) {
         BowVelocityLearner.LearnedWeaponProfile learnedWeaponProfile2 = learnedWeaponProfile;
         learnedWeaponProfile = learnedWeaponProfile2.getSampleCount() >= 2 ? learnedWeaponProfile2 : null;
         if (learnedWeaponProfile != null) {
            return learnedWeaponProfile.getBowProfile();
         }
      }

      return null;
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      long val = tickCounter;
      tickCounter = val + 1L;

      while (!activeVolleys.isEmpty() && tickCounter - ((BowVelocityLearner.ActiveVolley)activeVolleys.first()).getSpawnTick() > 5L) {
         this.finalizeVolleySample((BowVelocityLearner.ActiveVolley)activeVolleys.removeFirst());
      }
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfad2f0}
    * JNI Export: {@code Java_zip_nebula_client_IlllIIllIIlIllllIIIlIIIlIlIIIIIlllIIIlIllIIlIIlIlIlIIllIllllIlll__00024obliqa}
    * Original Class: {@code zip/nebula/client/IlllIIllIIlIllllIIIlIIIlIlIIIIIlllIIIlIllIIlIIlIlIlIIllIllllIlll}
    */
   private static native void $obliqa();

   private void handleArrowSpawn(ClientboundAddEntityPacket clientboundAddEntityPacket) {
      if (Objects.equals(clientboundAddEntityPacket.getType(), EntityTypes.ARROW) || Objects.equals(clientboundAddEntityPacket.getType(), EntityTypes.SPECTRAL_ARROW)) {
         Object player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = ((LocalPlayer) player);
            Vec3 vec = new Vec3(clientboundAddEntityPacket.getX(), clientboundAddEntityPacket.getY(), clientboundAddEntityPacket.getZ());
            Vec3 movement = clientboundAddEntityPacket.getMovement();
            Vec3 vec2 = movement.lengthSqr() > 1.0E-6 ? movement : null;
            boolean flag = clientboundAddEntityPacket.getData() == player2.getId();
            Iterable iterable = activeVolleys;
            Iterator it = iterable.iterator();

            player = null;
            while (it.hasNext()) {
                  Object obj = it.next();
                  BowVelocityLearner.ActiveVolley activeVolley = (BowVelocityLearner.ActiveVolley)obj;
                  if ((flag ? activeVolley.getSpawnTick() != tickCounter : tickCounter - activeVolley.getSpawnTick() > 4L) || !INSTANCE.matchesVolleyTrajectory(activeVolley, vec)) {
                     continue;
                  }

                  player = obj;
                  break;
               }

            Object activeVolley2 = (player);
            if (activeVolley2 != null) {
               ((BowVelocityLearner.ActiveVolley) activeVolley2).getArrows().add(new BowVelocityLearner.TrackedArrow(clientboundAddEntityPacket.getId(), vec, tickCounter, vec2));
            } else if (flag && vec2 != null) {
               long nowNanos = System.nanoTime();

               while (!recentShots.isEmpty() && nowNanos - ((BowVelocityLearner.ShotAttempt)recentShots.first()).getTimestampNanos() > 2000000000L) {
                  recentShots.removeFirst();
               }

               long val = (long)(ServerPingTracker.INSTANCE.getDistancePrimary() * (double)1000000);
               Iterable iterable2 = recentShots;
               Collection list = new ArrayList();

               for (Object item : iterable2) {
                  BowVelocityLearner.ShotAttempt shotAttempt = (BowVelocityLearner.ShotAttempt)item;
                  if (shotAttempt.getEyePosition().distanceTo(vec) <= 4.5) {
                     list.add(item);
                  }
               }

               iterable2 = (List)list;
               Iterator it2 = iterable2.iterator();
               if (!it2.hasNext()) {
                  player = null;
               } else {
                  Object item2 = it2.next();
                  if (!it2.hasNext()) {
                     player = item2;
                  } else {
                     BowVelocityLearner.ShotAttempt shotAttempt2 = (BowVelocityLearner.ShotAttempt)item2;
                     long val2 = Math.abs(nowNanos - shotAttempt2.getTimestampNanos() - val);

                     do {
                        Object item3 = it2.next();
                        BowVelocityLearner.ShotAttempt shotAttempt3 = (BowVelocityLearner.ShotAttempt)item3;
                        long val3 = Math.abs(nowNanos - shotAttempt3.getTimestampNanos() - val);
                        if (val2 > val3) {
                           item2 = item3;
                           val2 = val3;
                        }
                     } while (it2.hasNext());

                     player = item2;
                  }
               }

               Object shotAttempt4 = (player);
               if ((BowVelocityLearner.ShotAttempt)(player) != null) {
                  BowVelocityLearner.ShotAttempt shotAttempt5 = ((BowVelocityLearner.ShotAttempt) shotAttempt4);
                  recentShots.remove(shotAttempt5);
                  Vec3 vec3 = this.estimateInitialArrowVelocity(shotAttempt5.getEyePosition(), vec, vec2);
                  if (vec3 != null) {
                     Vec3 vec4 = vec3;
                     double count = vec4.length();
                     Pair pair = (Pair)measuredSpeeds.get(shotAttempt5.getWeaponId());
                     Double value = pair != null ? (Double)pair.getFirst() : null;
                     if (value == null || Math.abs(count - value) > 0.1) {
                        NebulaChatLogger.logText(
                           "BowLearner", shotAttempt5.getWeaponId() + " arrows leave at " + NebulaRuntime.formatText(count) + " blocks a tick"
                        );
                     }

                     measuredSpeeds.put(shotAttempt5.getWeaponId(), TuplesKt.to(count, nowNanos));
                     ArrayDeque arrayDeque = activeVolleys;
                     BowVelocityLearner.ActiveVolley activeVolley3 = new BowVelocityLearner.ActiveVolley(shotAttempt5, vec4, tickCounter);
                     ArrayDeque arrayDeque2 = arrayDeque;
                     activeVolley3.getArrows().add(new BowVelocityLearner.TrackedArrow(clientboundAddEntityPacket.getId(), vec, tickCounter, vec4));
                     arrayDeque2.addLast(activeVolley3);
                  }
               }
            }
         }
      }
   }

   @Subscribe
   private void onPost(PacketProcessEvent.Post post) {
      Packet packet = post.getPacket();
      switch ((Object) (packet)) {
         case ClientboundAddEntityPacket _ -> {
      this.handleArrowSpawn((ClientboundAddEntityPacket)packet);
         }
         case ClientboundSetEntityMotionPacket _ -> {
      if (((ClientboundSetEntityMotionPacket)packet).movement().lengthSqr() < 1.0E-6) {
               return;
            }
      for (BowVelocityLearner.ActiveVolley activeVolley : ((Iterable<BowVelocityLearner.ActiveVolley>)(activeVolleys))) {
               Iterable arrows = activeVolley.getArrows();
               Iterator it = arrows.iterator();

               Object obj;
               obj = null;
               while (it.hasNext()) {

                  Object item = it.next();
                  BowVelocityLearner.TrackedArrow trackedArrow = (BowVelocityLearner.TrackedArrow)item;
                  if (trackedArrow.getEntityId() == ((ClientboundSetEntityMotionPacket)packet).id() && trackedArrow.getMotion() == null) {
                     obj = (BowVelocityLearner.TrackedArrow)item;
                     break;
                  }
               }

               if (obj != null) {
                  ((BowVelocityLearner.TrackedArrow)(obj)).setMotion(((ClientboundSetEntityMotionPacket)packet).movement());
               }
            }
         }
         case null, default -> {}
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfad2f0} ({@code Java_zip_nebula_client_IlllIIllIIlIllllIIIlIIIlIlIIIIIlllIIIlIllIIlIIlIlIlIIllIllllIlll__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlllIIllIIlIllllIIIlIIIlIlIIIIIlllIIIlIllIIlIIlIlIlIIllIllllIlll}
    * @jniSymbol {@code IIIIllllIllIIlIIlIIlIllIIIlIIlIllIIIIIlIlIllIIIllIIlIlIIIIlllIIl}
    */
   private final native Vec3 estimateInitialArrowVelocity(Vec3 vec, Vec3 vec2, Vec3 vec3);

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfad2f0} ({@code Java_zip_nebula_client_IlllIIllIIlIllllIIIlIIIlIlIIIIIlllIIIlIllIIlIIlIlIlIIllIllllIlll__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlllIIllIIlIllllIIIlIIIlIlIIIIIlllIIIlIllIIlIIlIlIlIIllIllllIlll}
    * @jniSymbol {@code IIIIIlIlllIIIlIlllIIIIIIlIIlIIlllIlIIlIllIllllIllIlllIIlIlllIlIl}
    */
   private final native void finalizeVolleySample(BowVelocityLearner.ActiveVolley activeVolley);

   public static final class ShotAttempt {
      public final String weaponId;
      public final Rotation aimRotation;
      public final Vec3 eyePosition;
      public final long timestampNanos;

      public ShotAttempt(String weaponId2, Rotation aimRotation2, Vec3 eyePosition2, long timestampNanos2) {
         this.weaponId = weaponId2;
         this.aimRotation = aimRotation2;
         this.eyePosition = eyePosition2;
         this.timestampNanos = timestampNanos2;
      }

      public final String getWeaponId() {
         return this.weaponId;
      }

      public final Rotation getAimRotation() {
         return this.aimRotation;
      }

      public final Vec3 getEyePosition() {
         return this.eyePosition;
      }

      public final long getTimestampNanos() {
         return this.timestampNanos;
      }
   }

   public static final class LearnedWeaponProfile {
      public final List observedAngles;
      public final BowStats.SideArrows bowProfile;
      public int sampleCount;

      public LearnedWeaponProfile(List observedAngles2, BowStats.SideArrows bowProfile2, int sampleCount2) {
         this.observedAngles = observedAngles2;
         this.bowProfile = bowProfile2;
         this.sampleCount = sampleCount2;
      }

      public final List getObservedAngles() {
         return this.observedAngles;
      }

      public final BowStats.SideArrows getBowProfile() {
         return this.bowProfile;
      }

      public final int getSampleCount() {
         return this.sampleCount;
      }

      public final void setSampleCount(int sampleCount2) {
         this.sampleCount = sampleCount2;
      }
   }

   public static final class ActiveVolley {
      public final BowVelocityLearner.ShotAttempt shotAttempt;
      public final Vec3 launchVelocity;
      public final long spawnTick;
      public final ArrayList arrows;

      public final ArrayList getArrows() {
         return this.arrows;
      }

      public final Vec3 getLaunchVelocity() {
         return this.launchVelocity;
      }

      public ActiveVolley(BowVelocityLearner.ShotAttempt shotAttempt2, Vec3 launchVelocity2, long spawnTick2) {
         this.shotAttempt = shotAttempt2;
         this.launchVelocity = launchVelocity2;
         this.spawnTick = spawnTick2;
         this.arrows = new ArrayList();
      }

      public final long getSpawnTick() {
         return this.spawnTick;
      }

      public final BowVelocityLearner.ShotAttempt getShotAttempt() {
         return this.shotAttempt;
      }
   }

   public static final class TrackedArrow {
      public final int entityId;
      public final Vec3 spawnPosition;
      public final long spawnTick;
      public Vec3 motion;

      public TrackedArrow(int entityId2, Vec3 spawnPosition2, long spawnTick2, Vec3 motion2) {
         this.entityId = entityId2;
         this.spawnPosition = spawnPosition2;
         this.spawnTick = spawnTick2;
         this.motion = motion2;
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

      public final void setMotion(Vec3 motion2) {
         this.motion = motion2;
      }
   }
}
