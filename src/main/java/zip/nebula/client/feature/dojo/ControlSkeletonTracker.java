package zip.nebula.client.feature.dojo;

import com.mojang.datafixers.util.Pair;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.world.item.Items;
public final class ControlSkeletonTracker {
   public static final ControlSkeletonTracker INSTANCE = new ControlSkeletonTracker();
   public static boolean enabled;
   public static WitherSkeleton witherSkeleton;
   public static Long elapsedMs;
   public static final ArrayDeque queue = new ArrayDeque();
   public static double distance;
   public static long lastTimestampMs;
   public static double distancePrimary;
   public static long timestamp;

   public final Long getElapsedMs() {
      return elapsedMs;
   }

   private void updateState() {
      Vec3 vec = ControlAimPredictor.INSTANCE.getVec();
      double value = 24.0;
      AABB bounds = new AABB(
         vec.x - value - (double)1,
         vec.y - value - (double)1,
         vec.z - value - (double)1,
         vec.x + value + (double)1,
         vec.y + value + (double)1,
         vec.z + value + (double)1
      );
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
      Sequence sequence2 = SequencesKt.filter(
         SequencesKt.filter(SequencesKt.filter(sequence, ControlSkeletonTracker.ConsumerCallback.INSTANCE), new ControlSkeletonTracker.ConsumerCallbackPrimary(vec, value)), ((kotlin.jvm.functions.Function1) witherSkeleton -> ControlSkeletonTracker.matchesWitherSkeleton((WitherSkeleton) witherSkeleton))
      );
      Iterator it = sequence2.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            WitherSkeleton witherSkeleton2 = (WitherSkeleton)item;
            int tickCount = witherSkeleton2.tickCount;

            do {
               Object item2 = it.next();
               WitherSkeleton witherSkeleton3 = (WitherSkeleton)item2;
               int tickCount2 = witherSkeleton3.tickCount;
               if (tickCount < tickCount2) {
                  item = item2;
                  tickCount = tickCount2;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      obj = (WitherSkeleton)obj;
      if ((WitherSkeleton)obj != null) {
         WitherSkeleton witherSkeleton4 = (WitherSkeleton)obj;
         witherSkeleton = witherSkeleton4;
         queue.clear();
         distance = 0.0;
         this.updateStatePrimary();
         NebulaChatLogger.logText("Control", "Tracking skeleton #" + witherSkeleton4.getId() + " at " + witherSkeleton4.getPositionCodec().getBase());
      }
   }

   private void updateStatePrimary() {
      ControlAimPredictor.TimestampHolder timestampHolder = new ControlAimPredictor.TimestampHolder(ServerTickTracker.INSTANCE.getTotalServerTicks(), witherSkeleton.getPositionCodec().getBase());
      ControlAimPredictor.TimestampHolder timestampHolder2 = (ControlAimPredictor.TimestampHolder)queue.lastOrNull();
      if ((timestampHolder2 != null) && (timestampHolder2.getTimestamp() == timestampHolder.getTimestamp())) {
         queue.removeLast();
      }

      queue.addLast(timestampHolder);
      if (queue.size() > 400) {
         queue.removeFirst();
      }

      if (timestampHolder2 != null && timestampHolder2.getTimestamp() != timestampHolder.getTimestamp()) {
         double value = ControlAimPredictor.INSTANCE
            .transformDistance(ControlAimPredictor.INSTANCE.resolveDistanceForVec(timestampHolder2.getVec()), ControlAimPredictor.INSTANCE.resolveDistanceForVec(timestampHolder.getVec()));
         if (!(Math.abs(value) < 0.05)) {
            double value2 = Math.signum(value);
            if (distance != 0.0 && value2 != distance) {
               elapsedMs = timestampHolder.getTimestamp();
            }

            distance = value2;
         }
      }
   }

   @Subscribe
   public final void onPost(PacketProcessEvent.Post post) {
      Packet packet = post.getPacket();
      if (packet instanceof ClientboundPingPacket && ((ClientboundPingPacket)packet).getId() != 0) {
         lastTimestampMs = System.nanoTime();
      }

      if (witherSkeleton != null) {
         WitherSkeleton witherSkeleton2 = witherSkeleton;
         switch ((Object) (packet)) {
            case ClientboundMoveEntityPacket _ -> {
      if (((ClientboundMoveEntityPacket)packet).hasPosition() && ((ClientboundMoveEntityPacket)packet).getEntity(witherSkeleton2.level()) == witherSkeleton2) {
                  this.updateStatePrimary();
               }
            }
            case ClientboundEntityPositionSyncPacket _ -> {
      if (((ClientboundEntityPositionSyncPacket)packet).id() == witherSkeleton2.getId()) {
                  this.updateStatePrimary();
               }
            }
            case ClientboundTeleportEntityPacket _ -> {
      if (((ClientboundTeleportEntityPacket)packet).id() == witherSkeleton2.getId()) {
                  this.updateStatePrimary();
               }
            }
            case ClientboundSetEquipmentPacket _ -> {
      if (((ClientboundSetEquipmentPacket)packet).getEntity() == witherSkeleton2.getId()) {
                  Iterable slots = ((ClientboundSetEquipmentPacket)packet).getSlots();

                  Object obj;
                  label55: {
                     for (Object item : slots) {
                        Pair pair = (Pair)item;
                        if (pair.getFirst() == EquipmentSlot.HEAD) {
                           obj = item;
                           break label55;
                        }
                     }

                     obj = null;
                  }

                  obj = (Pair)obj;
                  if ((Pair)obj != null) {
                     Pair pair2 = (Pair)obj;
                     ControlScoreTickTracker.INSTANCE.applyTimestamp(ServerTickTracker.INSTANCE.getTotalServerTicks(), INSTANCE.resolveCountForItemStack((ItemStack)pair2.getSecond()));
                  }
               }
            }
            case null, default -> {}
         }
      }
   }

   @Subscribe(
      priority = 100
   )
   public final void onStart(ClientTickEvent.Start start) {
      if (DojoArenaState.INSTANCE.getDojoChallengeType() != DojoChallengeType.Control) {
         if (enabled) {
            this.resetState();
         }
      } else {
         if (!enabled) {
            ControlAimPredictor.INSTANCE.applyBlockPos(MinecraftAccessor.getPlayer().blockPosition());
            ControlScoreTickTracker.INSTANCE.resetState();
            enabled = true;
         }

         WitherSkeleton witherSkeleton2 = witherSkeleton;
         if (witherSkeleton2 == null || witherSkeleton2.isRemoved()) {
            this.updateState();
         }
      }
   }

   public static final boolean matchesWitherSkeleton(WitherSkeleton witherSkeleton2) {
      return witherSkeleton2.isAlive() && !Objects.equals(witherSkeleton2.getItemBySlot(EquipmentSlot.HEAD).getItem(), Items.REDSTONE_BLOCK);
   }

   public final double getDistance() {
      long nowNanos = System.nanoTime();
      double value = 1.0E9 / (double)RangesKt.coerceAtLeast(ServerTickTracker.INSTANCE.getAverageTps(), 1.0F);
      double value2 = (double)ServerTickTracker.INSTANCE.getTotalServerTicks() + RangesKt.coerceIn((double)(nowNanos - lastTimestampMs) / value, 0.0, 1.0);
      long val = timestamp;
      timestamp = nowNanos;
      if (val != 0L && !(Math.abs(distancePrimary - value2) > 2.0)) {
         distancePrimary += (double)(nowNanos - val) / value;
         distancePrimary = distancePrimary + (value2 - distancePrimary) * ((double)1 - Math.exp((double)(-(nowNanos - val)) / 1.0E9 / 0.15));
         return distancePrimary;
      } else {
         distancePrimary = value2;
         return distancePrimary;
      }
   }

   public final WitherSkeleton getWitherSkeleton() {
      return witherSkeleton;
   }

   public final List getQueue() {
      return queue;
   }

   public final boolean isEnabled() {
      return enabled;
   }

   private void resetState() {
      ControlScoreTickTracker.INSTANCE.resetState();
      enabled = false;
      witherSkeleton = null;
      queue.clear();
      elapsedMs = null;
      distance = 0.0;
      timestamp = 0L;
   }

   private int resolveCountForItemStack(ItemStack stack) {
      Item itemStack = stack.getItem();
      return Objects.equals(itemStack, Items.DIAMOND_BLOCK)
         ? 4
         : (
            Objects.equals(itemStack, Items.GOLD_BLOCK)
               ? 3
               : (
                  Objects.equals(itemStack, Items.IRON_BLOCK)
                     ? 2
                     : (Objects.equals(itemStack, Items.COAL_BLOCK) ? 1 : 0)
               )
         );
   }

   public final Vec3 resolveVecForDistance(double doubleVal) {
      if (queue.isEmpty()) {
         return null;
      } else {
         List list = queue;
         Comparable comparable = doubleVal;
         byte sizeDp = 0;
         int count = list.size();
         int idx = CollectionsKt.binarySearch(list, sizeDp, count, new ControlSkeletonTracker.ConsumerCallbackSecondary(comparable));
         int index = idx >= 0 ? idx : -idx - 2;
         Vec3 vec;
         if (index < 0) {
            vec = ((ControlAimPredictor.TimestampHolder)queue.first()).getVec();
         } else if (index == queue.size() - 1) {
            vec = ((ControlAimPredictor.TimestampHolder)queue.last()).getVec();
         } else {
            ControlAimPredictor.TimestampHolder timestampHolder = (ControlAimPredictor.TimestampHolder)queue.get(index);
            ControlAimPredictor.TimestampHolder timestampHolder2 = (ControlAimPredictor.TimestampHolder)queue.get(index + 1);
            vec = timestampHolder2.getTimestamp() - timestampHolder.getTimestamp() > 6L
               ? timestampHolder.getVec()
               : timestampHolder.getVec().lerp(timestampHolder2.getVec(), (doubleVal - (double)timestampHolder.getTimestamp()) / (double)(timestampHolder2.getTimestamp() - timestampHolder.getTimestamp()));
         }

         Vec3 vec2 = vec;
         return vec2.add(0.0, 2.1, 0.0);
      }
   }

   public final Vec3 resolveVecForDistancePrimary(double doubleVal) {
      return ControlAimPredictor.INSTANCE.resolveVecForItems(queue, doubleVal);
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      if (enabled) {
         this.resetState();
      }
   }

   public static final class ConsumerCallback implements Function1 {
      public static final ControlSkeletonTracker.ConsumerCallback INSTANCE = new ControlSkeletonTracker.ConsumerCallback();

      public final Boolean resolveFlagForPayload(Object obj) {
         return obj instanceof WitherSkeleton;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForPayload(obj);
      }
   }

   public static final class ConsumerCallbackPrimary implements Function1 {
      public final Vec3 vec;
      public final double distance;

      public ConsumerCallbackPrimary(Vec3 vec2, double distance2) {
         this.vec = vec2;
         this.distance = distance2;
      }

      public final Boolean resolveFlagForEntity(Entity entity) {
         return entity.position().distanceTo(this.vec) < this.distance;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForEntity((Entity)obj);
      }
   }

   public static final class ConsumerCallbackSecondary implements Function1 {
      public final Comparable comparable;

      public ConsumerCallbackSecondary(Comparable comparable2) {
         this.comparable = comparable2;
      }

      public final Integer resolveIndexForPayload(Object obj) {
         ControlAimPredictor.TimestampHolder timestampHolder = (ControlAimPredictor.TimestampHolder)obj;
         return ComparisonsKt.compareValues((double)timestampHolder.getTimestamp(), this.comparable);
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveIndexForPayload(obj);
      }
   }
}
