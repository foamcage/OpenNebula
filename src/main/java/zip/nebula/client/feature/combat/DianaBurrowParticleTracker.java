package zip.nebula.client.feature.combat;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import zip.nebula.client.util.text.NebulaChatLogger;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.ranges.IntRange;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class DianaBurrowParticleTracker {
   public static final DianaBurrowParticleTracker INSTANCE = new DianaBurrowParticleTracker();
   public static final Set TRACKED_SET = new LinkedHashSet();
   public static BlockPos targetPos;
   public static Instant lastTriggeredAt = Instant.Companion.getDISTANT_PAST();
   public static BlockPos activeTargetPos;
   public static boolean active;

   public final void resetBlockPos(BlockPos pos) {
      if (!Objects.equals(targetPos, pos)) {
         active = false;
      }

      TRACKED_SET.clear();
      targetPos = pos;
      activeTargetPos = null;
      lastTriggeredAt = System.INSTANCE.now();
   }

   public final void resetBurrowParticle() {
      TRACKED_SET.clear();
      targetPos = null;
      activeTargetPos = null;
      active = false;
      lastTriggeredAt = Instant.Companion.getDISTANT_PAST();
   }

   public final void updateBurrowParticle() {
      active = true;
   }

   public final BlockPos getBlockPos() {
      if (!active) {
         return null;
      } else {
         BlockPos pos;
         if (activeTargetPos != null) {
            BlockPos pos2 = activeTargetPos;
            activeTargetPos = null;
            active = false;
            pos = pos2;
         } else {
            pos = null;
         }

         return pos;
      }
   }

   public final boolean hasBurrowParticle() {
      return active && activeTargetPos != null;
   }

   public final void setClientboundLevelParticlesPacket(ClientboundLevelParticlesPacket clientboundLevelParticlesPacket) {
      if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), lastTriggeredAt), DurationKt.toDuration(2, DurationUnit.SECONDS))
            <= 0
         && Objects.equals(clientboundLevelParticlesPacket.getParticle().getType(), ParticleTypes.DUST)
         && clientboundLevelParticlesPacket.getCount() == 0
         && clientboundLevelParticlesPacket.getMaxSpeed() == 1.0F) {
         IntRange intRange;
         if (clientboundLevelParticlesPacket.getXDist() == 0.0F && clientboundLevelParticlesPacket.getYDist() == 128.0F && clientboundLevelParticlesPacket.getZDist() == 0.0F) {
            intRange = new IntRange(0, 117);
         } else if (clientboundLevelParticlesPacket.getXDist() == 255.0F && clientboundLevelParticlesPacket.getYDist() == 255.0F && clientboundLevelParticlesPacket.getZDist() == 0.0F) {
            intRange = new IntRange(112, 282);
         } else {
            if (clientboundLevelParticlesPacket.getXDist() != 255.0F || clientboundLevelParticlesPacket.getYDist() != 0.0F || clientboundLevelParticlesPacket.getZDist() != 0.0F) {
               return;
            }

            intRange = new IntRange(281, 600);
         }

         IntRange intRange2 = intRange;
         Vec3 vec = new Vec3(clientboundLevelParticlesPacket.getX(), clientboundLevelParticlesPacket.getY(), clientboundLevelParticlesPacket.getZ());
         if (!(vec.distanceTo(WorldUtils.centerOf(targetPos)) > 6.0)) {
            TRACKED_SET.add(vec);
            List list = this.collectItems();
            if (list != null) {
               List list2 = list;
               this.executeBurrowParticleNative(list2, intRange2);
            }
         }
      }
   }

   private final void executeBurrowParticleNative(List list, IntRange intRange) {
      Vec3 origin = ((Vec3) CollectionsKt.first(list)).add(0.0, -1.5, 0.0);
      Vec3 dir = ((Vec3) CollectionsKt.last(list)).subtract(origin.add(0.0, 1.5, 0.0)).normalize();
      if (!Objects.equals(BlockPos.containing(origin), targetPos)) {
         return;
      }
      int minStep = Math.max(4, intRange.getFirst() * 4);
      int maxStep = intRange.getLast() * 4;
      Sequence<BlockPos> candidates = SequencesKt.filter(
         SequencesKt.distinct(
            SequencesKt.map(
               CollectionsKt.asSequence(new IntRange(minStep, maxStep)),
               step -> collectBlockPos(origin, dir, ((Number) step).intValue())
            )
         ),
         DianaBurrowParticleTracker::canBlockPos
      );
      Sequence<Pair<BlockPos, Double>> scored = SequencesKt.map(
         candidates,
         pos -> resolvePairValue(origin, dir, pos)
      );
      Map<Long, List<Pair<BlockPos, Double>>> buckets = new LinkedHashMap<>();
      Iterator<Pair<BlockPos, Double>> it = scored.iterator();
      while (it.hasNext()) {
         Pair<BlockPos, Double> entry = it.next();
         long key = (long) Math.rint(entry.getSecond() * 100.0);
         buckets.computeIfAbsent(key, k -> new ArrayList<>()).add(entry);
      }
      Map.Entry<Long, List<Pair<BlockPos, Double>>> bestBucket = null;
      for (Map.Entry<Long, List<Pair<BlockPos, Double>>> e : buckets.entrySet()) {
         if (bestBucket == null || e.getKey() < bestBucket.getKey()) {
            bestBucket = e;
         }
      }
      if (bestBucket == null) {
         return;
      }
      Pair<BlockPos, Double> single = (Pair<BlockPos, Double>) CollectionsKt.singleOrNull(bestBucket.getValue());
      if (single == null) {
         return;
      }
      activeTargetPos = single.getFirst();
      NebulaChatLogger.logText(DianaMacroFeature.INSTANCE.getMacroName(), "Found arrow burrow guess at " + activeTargetPos);
      TRACKED_SET.clear();
      lastTriggeredAt = Instant.Companion.getDISTANT_PAST();
   }

   private List collectItems() {

      for (Vec3 vec2 : ((Iterable<Vec3>)(TRACKED_SET))) {
         Vec3[] vecs = new Vec3[]{vec2};
         List list = CollectionsKt.mutableListOf(vecs);
         Vec3[] vecs2 = new Vec3[]{vec2};
         Set set = SetsKt.mutableSetOf(vecs2);

         while (list.size() < 20) {
            Sequence sequence = SequencesKt.filter(
               SequencesKt.filter(CollectionsKt.asSequence(TRACKED_SET), ((kotlin.jvm.functions.Function1) vec -> DianaBurrowParticleTracker.computeTrackedSet(set, list, (Vec3) vec))),
               ((kotlin.jvm.functions.Function1) vec -> DianaBurrowParticleTracker.isItems(list, (Vec3) vec))
            );
            Iterator it = sequence.iterator();
            Object obj;
            if (!it.hasNext()) {
               obj = null;
            } else {
               Object item = it.next();
               if (!it.hasNext()) {
                  obj = item;
               } else {
                  Vec3 vec3 = (Vec3)item;
                  double distSq = vec3.distanceToSqr((Vec3)CollectionsKt.last(list));

                  do {
                     Object item2 = it.next();
                     Vec3 vec4 = (Vec3)item2;
                     double distSq2 = vec4.distanceToSqr((Vec3)CollectionsKt.last(list));
                     if (Double.compare(distSq, distSq2) > 0) {
                        item = item2;
                        distSq = distSq2;
                     }
                  } while (it.hasNext());

                  obj = item;
               }
            }

            obj = obj;
            if ((Vec3)obj == null) {
               break;
            }

            Vec3 vec5 = (Vec3)obj;
            list.add(vec5);
            set.add(vec5);
         }

         if (list.size() == 20) {
            return list;
         }
      }

      return null;
   }

   private static final BlockPos collectBlockPos(Vec3 vec, Vec3 vec2, int idx) {
      return BlockPos.containing(vec.add(vec2.scale((double)idx / 4.0)));
   }

   private static final boolean canBlockPos(BlockPos pos) {
      return !Objects.equals(pos, targetPos)
         && Objects.equals(WorldUtils.getBlockStateOrCached(pos).getBlock(), Blocks.GRASS_BLOCK)
         && WorldUtils.getBlockStateOrCached(pos.above()).isAir()
         && WorldUtils.getBlockStateOrCached(pos.above(2)).isAir();
   }

   private static final Pair resolvePairValue(Vec3 vec, Vec3 vec2, BlockPos pos) {
      Vec3 vec3 = WorldUtils.centerOf(pos).subtract(vec);
      return TuplesKt.to(pos, vec3.subtract(vec2.scale(vec3.dot(vec2))).length() * (double)500000 / vec3.length());
   }

   public static final boolean computeTrackedSet(Set set, List list, Vec3 vec) {
      return !set.contains(vec) && vec.distanceTo((Vec3)CollectionsKt.last(list)) <= 0.12;
   }

   public static final boolean isItems(List list, Vec3 vec) {
      return list.size() == 1
         || ((Vec3)list.get(1)).subtract((Vec3)CollectionsKt.first(list)).cross(vec.subtract((Vec3)CollectionsKt.first(list))).lengthSqr() < 1.0E-6;
   }

}
