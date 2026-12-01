package zip.nebula.client.feature.rift.bacte;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

import zip.nebula.client.feature.rift.BacteMacroFeature;
public final class BacteArenaOrbitController {
   public static final BacteArenaOrbitController INSTANCE = new BacteArenaOrbitController();
   public static final ClosedFloatingPointRange DOUBLE_RANGE = RangesKt.rangeTo(1.5, 2.6);
   public static Vec3 targetPosition;
   public static Vec3 activeTargetPosition;
   public static boolean active;
   public static double threshold = 1.0;
   public static long lastTimestamp;
   public static Long timestamp;

   public final void setTargetPosition(Vec3 vec) {
      targetPosition = vec;
   }

   public final boolean isActive() {
      return active;
   }

   public final void setActive(boolean flag) {
      active = flag;
   }

   public final boolean hasArenaOrbit(long longVal) {
      Long growthEndTick = BacteFightTracker.INSTANCE.getGrowthEndTick();
      boolean flag;
      if (growthEndTick != null) {
         long val = growthEndTick.longValue();
         flag = longVal >= val - (long)80 && longVal <= val + (long)10;
      } else {
         flag = false;
      }

      return flag;
   }

   public final BacteMoveCandidate resolveBacteMoveCandidate(long longVal) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      double value = this.hasArenaOrbit(longVal) ? BacteTuningConfig.INSTANCE.getExtendedNestedState().getAlternateDistance() - 1.0 : (BacteSlimecopterTracker.INSTANCE.hasDistanceHolder() ? 19.0 : 9.0);
      Vec3 vec = this.resolvePositionAlt(this.computePosition(player.getX(), player.getZ(), value));
      List list = CollectionsKt.plus(CollectionsKt.listOf(this.resolveBacteSafetyScorer(vec, 1.2)), this.collectItems());
      Vec3 vec2 = this.resolvePositionNow(vec);
      int idx = (int)value;
      String str = this.formatText();
      int index = idx;
      return new BacteMoveCandidate(list, vec2, "park " + index + str);
   }

   public final Vec3 resolvePosition(long longVal) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      double value = BacteSlimecopterTracker.INSTANCE.hasDistanceHolder() ? 19.0 : 15.0;
      double value2 = Math.atan2(player.getZ() - BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().z, player.getX() - BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().x);
      double value3 = this.resolveArenaOrbit(value2, value, threshold);
      double value4 = this.resolveArenaOrbit(value2, value, -threshold);
      boolean flag;
      if (timestamp != null) {
         long val = timestamp.longValue();
         flag = longVal - val > 1L;
      } else {
         flag = true;
      }

      boolean matched = flag;
      boolean matched2 = matched ? value4 < value3 : (value3 >= 1000.0 ? value4 < 1000.0 : value4 + 3.0 < value3 && longVal - lastTimestamp >= 20L);
      timestamp = longVal;
      if (matched2) {
         threshold = -threshold;
         lastTimestamp = longVal;
      }

      if (matched || matched2) {
         String str = threshold > 0.0 ? "clockwise" : "counterclockwise";
         Pair pair = matched2 ? TuplesKt.to(value4, value3) : TuplesKt.to(value3, value4);
         double value5 = ((Number)pair.component1()).doubleValue();
         double value6 = ((Number)pair.component2()).doubleValue();
         String macroName = BacteMacroFeature.INSTANCE.getMacroName();
         String text = "%.1f";
         Object[] objs = new Object[]{value5};
         String formatted = String.format(text, objs);
         text = "%.1f";
         objs = new Object[]{value6};
         String formatted2 = String.format(text, objs);
         String text2 = formatted;
         NebulaChatLogger.logText(macroName, "Running around the arena " + str + ", its way costs " + text2 + ", the other " + formatted2);
      }

      return this.resolvePositionAlt(this.resolvePositionAlt(value2 + threshold * 6.0 / value, value));
   }

   public final BacteMoveCandidate resolveBacteMoveCandidate(Vec3 vec, Vec3 vec2) {
      double value = vec2 == vec ? 1.2 : 0.5;
      BacteSafetyScorer bacteSafetyScorer = new BacteSafetyScorer(vec2, 0.2, 3.0, 0.0, value, 1.0);
      List list = CollectionsKt.plus(CollectionsKt.listOf(bacteSafetyScorer), this.collectItems());
      Vec3 vec3 = this.resolvePositionNow(vec2);
      int idx = (int)threshold;
      String str = this.formatText();
      int index = idx;
      return new BacteMoveCandidate(list, vec3, "roam " + index + str);
   }

   public final BacteMoveCandidate resolveBacteMoveCandidate(Vec3 vec, Vec3 vec2, LivingEntity livingEntity, Vec3 vec3) {
      BacteSafetyScorer bacteSafetyScorer = vec2 == vec ? this.resolveBacteSafetyScorer(vec, 0.5) : this.resolveBacteSafetyScorer(vec2, 0.5);
      BacteMoveCandidate bacteMoveCandidate = null;
      List list = CollectionsKt.listOf(bacteSafetyScorer);
      Vec3 vec4 = vec3;
      if (vec3 == null) {
         vec4 = livingEntity.getBoundingBox().getCenter();
      }

      int id = livingEntity.getId();
      String str = this.formatText();
      int idx = id;
      bacteMoveCandidate = new BacteMoveCandidate(list, vec4, "strike #" + idx + str);
      return bacteMoveCandidate;
   }

   public final BacteMoveCandidate resolveBacteMoveCandidateAlt(LivingEntity livingEntity, Vec3 vec) {
      List list = CollectionsKt.listOf(this.resolveBacteSafetyScorer(vec, 0.5));
      Vec3 center = livingEntity.getBoundingBox().getCenter();
      int id = livingEntity.getId();
      String str = this.formatText();
      int idx = id;
      return new BacteMoveCandidate(list, center, "approach #" + idx + str);
   }

   public final BacteMoveCandidate resolveBacteMoveCandidateAlt(LivingEntity livingEntity) {
      BacteMoveCandidate bacteMoveCandidate = this.resolveBacteMoveCandidateNow(livingEntity);
      double value = livingEntity.getX() - BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().x;
      double value2 = livingEntity.getZ() - BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().z;
      double value3 = Math.hypot(value, value2);
      if (value3 < 8.0) {
         return bacteMoveCandidate;
      } else {
         Vec3 vec = new Vec3(livingEntity.getX() + value / value3 * 2.0, 68.0, livingEntity.getZ() + value2 / value3 * 2.0);
         if (!this.canPosition(vec)) {
            return bacteMoveCandidate;
         } else {
            BacteSafetyScorer bacteSafetyScorer = new BacteSafetyScorer(vec, 0.2, 3.0, 0.0, 1.0, 0.3, 0.0, 64, null);
            return new BacteMoveCandidate(CollectionsKt.plus(bacteMoveCandidate.getItems(), bacteSafetyScorer), bacteMoveCandidate.getTargetPosition(), bacteMoveCandidate.getLabel() + " outside");
         }
      }
   }

   public final BacteMoveCandidate resolveBacteMoveCandidateNow(LivingEntity livingEntity) {
      BacteSafetyScorer bacteSafetyScorer = new BacteSafetyScorer(livingEntity.position(), (double)livingEntity.getBbWidth(), (double)livingEntity.getBbHeight(), ((Number)DOUBLE_RANGE.getStart()).doubleValue(), ((Number)DOUBLE_RANGE.getEndInclusive()).doubleValue(), 4.0);
      List list = CollectionsKt.listOf(bacteSafetyScorer);
      Vec3 center = livingEntity.getBoundingBox().getCenter();
      int id = livingEntity.getId();
      String str = this.formatText();
      int idx = id;
      return new BacteMoveCandidate(list, center, "melee #" + idx + str);
   }

   public final Vec3 resolvePositionAlt(Vec3 vec) {
      double value = 0.0;
      value = vec.x;
      double value2 = 0.0;
      value2 = vec.z;
      BacteTelegraphTracker.SafeSliceSector safeSliceSector = BacteTelegraphTracker.INSTANCE.getSafeSliceSector();
      if (safeSliceSector != null) {
         BacteTelegraphTracker.SafeSliceSector safeSliceSector2 = safeSliceSector;
         safeSliceSector = !active ? safeSliceSector2 : null;
      } else {
         safeSliceSector = null;
      }

      BacteTelegraphTracker.SafeSliceSector safeSliceSector3 = safeSliceSector;
      byte sizeDp = 12;

      for (int i = 0; i < sizeDp; i++) {
         if (safeSliceSector3 != null) {
            value = RangesKt.coerceIn(value, safeSliceSector3.getThreshold() + 2.0, safeSliceSector3.getCurrentThreshold() - 2.0);
            value2 = RangesKt.coerceIn(value2, safeSliceSector3.getActiveThreshold() + 2.0, safeSliceSector3.getPrimaryThreshold() - 2.0);
            Vec3 vec2 = INSTANCE.resolvePosition(value, value2, safeSliceSector3);
            value = vec2.x;
            value2 = vec2.z;
         }

         BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid = INSTANCE.resolveComponent(value, value2, 1.8);
         if (spikeSquareGrid != null) {
            BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid2 = spikeSquareGrid;
            Vec3 vec3 = INSTANCE.resolvePositionExtra(spikeSquareGrid2, value, value2);
            value = vec3.x;
            value2 = vec3.z;
         }

         double value3 = BacteHazardEvaluator.INSTANCE.getArenaEdgeClearance(value, value2) - 1.0;
         if (value3 >= 0.0 && INSTANCE.resolveComponent(value, value2, 1.8) == null) {
            return new Vec3(value, 68.0, value2);
         }

         if (value3 < 0.0) {
            double value4 = BacteArenaOverlayFeature.INSTANCE.computeShowOverlay(value, value2);
            double value5 = (value4 + value3) / value4;
            value = BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().x + (value - BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().x) * value5;
            value2 = BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().z + (value2 - BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().z) * value5;
         }
      }

      return new Vec3(value, 68.0, value2);
   }

   public final boolean canPosition(Vec3 vec) {
      if (BacteHazardEvaluator.INSTANCE.getArenaEdgeClearance(vec.x, vec.z) < 1.0) {
         return false;
      } else if (this.resolveComponent(vec.x, vec.z, 1.8) != null) {
         return false;
      } else if (active) {
         return true;
      } else {
         BacteTelegraphTracker.SafeSliceSector safeSliceSector = BacteTelegraphTracker.INSTANCE.getSafeSliceSector();
         return !(safeSliceSector != null) || (safeSliceSector.canSliceSector(vec.x, vec.z, 2.0));
      }
   }

   public final BacteTelegraphTracker.SpikeSquareGrid resolveComponent(boolean flag) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      long lastTimestamp2 = BacteArenaOverlayFeature.INSTANCE.getLastTimestamp();
      double value = (double)41 - BacteTuningConfig.INSTANCE.getSecondaryNestedState().getAlternateDistance() - (double)18;
      double value2 = 1.3;
      Iterable items = BacteTelegraphTracker.INSTANCE.getItems();
      Iterator it = items.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {

         Object item = it.next();
         BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid = (BacteTelegraphTracker.SpikeSquareGrid)item;
         if (player.getX() >= (double)spikeSquareGrid.getCounter() - value2
            && player.getX() <= (double)spikeSquareGrid.getCurrentCounter() + 1.0 + value2
            && player.getZ() >= (double)spikeSquareGrid.getActiveCounter() - value2
            && player.getZ() <= (double)spikeSquareGrid.getPrimaryCounter() + 1.0 + value2
            && (!flag || (double)(lastTimestamp2 - spikeSquareGrid.getLastTimestamp()) >= value)) {
            obj = item;
            break;
         }
      }

      return (BacteTelegraphTracker.SpikeSquareGrid)obj;
   }

   public final Vec3 resolvePosition(BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid, Vec3 vec) {
      Vec3 vec2 = MinecraftAccessor.getPlayer().position();
      if (vec != null) {
         Vec3 vec3 = INSTANCE.resolvePositionAlt(spikeSquareGrid, vec2, vec);
         if (vec3 != null) {
            return vec3;
         }
      }

      return this.resolvePositionAlt(vec2);
   }

   public final BacteMoveCandidate resolveBacteMoveCandidateAlt(BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid, Vec3 vec, Vec3 vec2, boolean flag) {
      BacteSafetyScorer bacteSafetyScorer = vec2 == vec ? this.resolveBacteSafetyScorer(vec, 0.4) : this.resolveBacteSafetyScorer(vec2, 0.5);
      return new BacteMoveCandidate(
         CollectionsKt.plus(CollectionsKt.listOf(bacteSafetyScorer), flag ? CollectionsKt.emptyList() : this.collectItems()),
         this.resolvePositionNow(vec2),
         "spike exit " + spikeSquareGrid.getLastTimestamp()
      );
   }

   public final Vec3 getPosition() {
      BacteTelegraphTracker.SafeSliceSector safeSliceSector = BacteTelegraphTracker.INSTANCE.getSafeSliceSector();
      if (safeSliceSector == null) {
         return null;
      } else {
         BacteTelegraphTracker.SafeSliceSector safeSliceSector2 = safeSliceSector;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         return safeSliceSector2.canSliceSector(player.getX(), player.getZ(), 0.6) ? null : this.resolvePositionAlt(player.position());
      }
   }

   public final BacteMoveCandidate resolveBacteMoveCandidateNow(Vec3 vec, Vec3 vec2) {
      BacteSafetyScorer bacteSafetyScorer = vec2 == vec ? this.resolveBacteSafetyScorer(vec, 0.4) : this.resolveBacteSafetyScorer(vec2, 0.5);
      List list = CollectionsKt.listOf(bacteSafetyScorer);
      Vec3 vec3 = this.resolvePositionNow(vec2);
      BacteTelegraphTracker.SafeSliceSector safeSliceSector = BacteTelegraphTracker.INSTANCE.getSafeSliceSector();
      return new BacteMoveCandidate(list, vec3, "slice entry " + (safeSliceSector != null ? safeSliceSector.getLastTimestamp() : null));
   }

   public final boolean isPosition(Vec3 vec) {
      return this.resolveComponent(vec.x, vec.z, 1.8) == null;
   }

   public final boolean canPositionNow(Vec3 vec) {
      Iterable minionSlimes = BacteFightTracker.INSTANCE.getMinionSlimes();
      boolean flag;
      if (minionSlimes instanceof Collection && ((Collection)minionSlimes).isEmpty()) {
         flag = false;
      } else {
         Iterator it = minionSlimes.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            BacteFightTracker.MinionSlime minionSlime = (BacteFightTracker.MinionSlime)obj;
            if (!minionSlime.isLaunched()
               && Math.hypot(minionSlime.getEntity().getX() - vec.x, minionSlime.getEntity().getZ() - vec.z)
                  < BacteHazardEvaluator.INSTANCE.getMinionAvoidanceRadius(minionSlime.getEntity())) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   public final boolean shouldArenaOrbit() {
      return !BacteTelegraphTracker.INSTANCE.getItems().isEmpty() || BacteSlimecopterTracker.INSTANCE.hasDistanceHolder();
   }

   private List collectItems() {
      if (!this.shouldArenaOrbit()) {
         return CollectionsKt.emptyList();
      } else {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            return CollectionsKt.emptyList();
         } else {
            LocalPlayer player2 = player;
            return SequencesKt.toList(
               SequencesKt.map(
                  SequencesKt.filter(CollectionsKt.asSequence(BacteFightTracker.INSTANCE.getMinionSlimes()), ((kotlin.jvm.functions.Function1) minionSlime -> BacteArenaOrbitController.computeLocalPlayer(player2, (BacteFightTracker.MinionSlime) minionSlime))),
                  ((kotlin.jvm.functions.Function1) minionSlime -> BacteArenaOrbitController.resolveBacteSafetyScorer((BacteFightTracker.MinionSlime) minionSlime))
               )
            );
         }
      }
   }

   private Vec3 resolvePosition(double doubleVal, double doubleVal2, BacteTelegraphTracker.SafeSliceSector safeSliceSector) {
      Slime bossEntity = BacteFightTracker.INSTANCE.getBossEntity();
      if (bossEntity == null) {
         return new Vec3(doubleVal, 68.0, doubleVal2);
      } else {
         Slime slime = bossEntity;
         double value = (double)slime.getBbWidth() / 2.0 + 2.0;
         double value2 = doubleVal - slime.getX();
         double value3 = doubleVal2 - slime.getZ();
         if (Math.hypot(value2, value3) >= value) {
            return new Vec3(doubleVal, 68.0, doubleVal2);
         } else {
            Vec3 target_position = BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION();
            double value4 = safeSliceSector.getThreshold() > target_position.x - 23.3 ? 1.0 : (safeSliceSector.getCurrentThreshold() < target_position.x + 23.3 ? -1.0 : 0.0);
            double value5 = safeSliceSector.getActiveThreshold() > target_position.z - 23.3 ? 1.0 : (safeSliceSector.getPrimaryThreshold() < target_position.z + 23.3 ? -1.0 : 0.0);
            double value6 = Math.hypot(value4, value5);
            if (value6 == 0.0) {
               return new Vec3(doubleVal, 68.0, doubleVal2);
            } else {
               double value7 = value4 / value6;
               double value8 = value5 / value6;
               double value9 = value2 * value7 + value3 * value8;
               double value10 = -value9 + Math.sqrt(value9 * value9 - (value2 * value2 + value3 * value3 - value * value));
               return new Vec3(doubleVal + value7 * value10, 68.0, doubleVal2 + value8 * value10);
            }
         }
      }
   }

   private BacteTelegraphTracker.SpikeSquareGrid resolveComponent(double doubleVal, double doubleVal2, double doubleVal3) {
      Iterable items = BacteTelegraphTracker.INSTANCE.getItems();
      Iterator it = items.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {

         Object item = it.next();
         BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid = (BacteTelegraphTracker.SpikeSquareGrid)item;
         if (doubleVal >= (double)spikeSquareGrid.getCounter() - doubleVal3
            && doubleVal <= (double)spikeSquareGrid.getCurrentCounter() + 1.0 + doubleVal3
            && doubleVal2 >= (double)spikeSquareGrid.getActiveCounter() - doubleVal3
            && doubleVal2 <= (double)spikeSquareGrid.getPrimaryCounter() + 1.0 + doubleVal3) {
            obj = item;
            break;
         }
      }

      return (BacteTelegraphTracker.SpikeSquareGrid)obj;
   }

   private Vec3 resolvePositionAlt(BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid, Vec3 vec, Vec3 vec2) {
      double value = (double)spikeSquareGrid.getCounter() - 1.8 - 0.05;
      double value2 = (double)spikeSquareGrid.getCurrentCounter() + 1.0 + 1.8 + 0.05;
      double value3 = (double)spikeSquareGrid.getActiveCounter() - 1.8 - 0.05;
      double value4 = (double)spikeSquareGrid.getPrimaryCounter() + 1.0 + 1.8 + 0.05;
      double value5 = vec2.x - vec.x;
      double value6 = vec2.z - vec.z;
      double value7 = value5 > 1.0E-6 ? (value2 - vec.x) / value5 : (value5 < -1.0E-6 ? (value - vec.x) / value5 : Double.MAX_VALUE);
      double value8 = value6 > 1.0E-6 ? (value4 - vec.z) / value6 : (value6 < -1.0E-6 ? (value3 - vec.z) / value6 : Double.MAX_VALUE);
      double value9 = Math.min(value7, value8);
      if ((0.0 <= value9) && (value9 <= 1.0)) {
         Vec3 vec3 = new Vec3(vec.x + value5 * value9, 68.0, vec.z + value6 * value9);
         if (this.canPosition(vec3)) {
            return vec3;
         }
      }

      Vec3[] vecs = new Vec3[]{new Vec3(value, 0.0, vec.z), new Vec3(value2, 0.0, vec.z), new Vec3(vec.x, 0.0, value3), new Vec3(vec.x, 0.0, value4)};
      List list = CollectionsKt.listOf(vecs);
      Iterable iterable = list;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         Vec3 vec4 = (Vec3)item;
         list2.add(INSTANCE.resolvePositionAlt(vec4));
      }

      iterable = (List)list2;
      list2 = new ArrayList();

      for (Object item2 : iterable) {
         Vec3 vec5 = (Vec3)item2;
         if (INSTANCE.canPosition(vec5)) {
            list2.add(item2);
         }
      }

      iterable = (List)list2;
      Iterator it = iterable.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item3 = it.next();
         if (!it.hasNext()) {
            obj = (Vec3)item3;
         } else {
            Vec3 vec6 = (Vec3)item3;
            double value10 = Math.hypot(vec6.x - vec.x, vec6.z - vec.z)
               + Math.hypot(vec2.x - vec6.x, vec2.z - vec6.z)
               + INSTANCE.resolveArenaOrbit(vec6.x, vec6.z);

            do {
               Object item4 = it.next();
               Vec3 vec7 = (Vec3)item4;
               double value11 = Math.hypot(vec7.x - vec.x, vec7.z - vec.z)
                  + Math.hypot(vec2.x - vec7.x, vec2.z - vec7.z)
                  + INSTANCE.resolveArenaOrbit(vec7.x, vec7.z);
               if (Double.compare(value10, value11) > 0) {
                  item3 = item4;
                  value10 = value11;
               }
            } while (it.hasNext());

            obj = (Vec3)item3;
         }
      }

      if (obj == null) {
         obj = this.resolvePositionAlt(vec);
      }

      return ((Vec3)(obj));
   }

   private Vec3 resolvePositionExtra(BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid, double doubleVal, double doubleVal2) {
      double value = (double)spikeSquareGrid.getCounter() - 1.8 - 0.05;
      double value2 = (double)spikeSquareGrid.getCurrentCounter() + 1.0 + 1.8 + 0.05;
      double value3 = (double)spikeSquareGrid.getActiveCounter() - 1.8 - 0.05;
      double value4 = (double)spikeSquareGrid.getPrimaryCounter() + 1.0 + 1.8 + 0.05;
      Vec3[] vecs = new Vec3[]{new Vec3(value, 0.0, doubleVal2), new Vec3(value2, 0.0, doubleVal2), new Vec3(doubleVal, 0.0, value3), new Vec3(doubleVal, 0.0, value4)};
      List list = CollectionsKt.listOf(vecs);
      Iterable iterable = list;
      Iterator it = iterable.iterator();
      if (!it.hasNext()) {
         throw new NoSuchElementException();
      } else {
         Object obj = it.next();
         Object item;
         if (!it.hasNext()) {
            item = obj;
         } else {
            Vec3 vec = (Vec3)obj;
            double value5 = Math.abs(vec.x - doubleVal) + Math.abs(vec.z - doubleVal2) + INSTANCE.resolveArenaOrbit(vec.x, vec.z);

            do {
               Object item2 = it.next();
               vec = (Vec3)item2;
               double value6 = Math.abs(vec.x - doubleVal) + Math.abs(vec.z - doubleVal2) + INSTANCE.resolveArenaOrbit(vec.x, vec.z);
               if (Double.compare(value5, value6) > 0) {
                  obj = item2;
                  value5 = value6;
               }
            } while (it.hasNext());

            item = obj;
         }

         return (Vec3)item;
      }
   }

   private double resolveArenaOrbit(double doubleVal, double doubleVal2) {
      Iterable minionSlimes = BacteFightTracker.INSTANCE.getMinionSlimes();
      int idx;
      if (minionSlimes instanceof Collection && ((Collection)minionSlimes).isEmpty()) {
         idx = 0;
      } else {
         int index = 0;

         for (Object item : minionSlimes) {
            BacteFightTracker.MinionSlime minionSlime = (BacteFightTracker.MinionSlime)item;
            if (!minionSlime.isLaunched()
               && Math.hypot(minionSlime.getEntity().getX() - doubleVal, minionSlime.getEntity().getZ() - doubleVal2)
                  < BacteHazardEvaluator.INSTANCE.getMinionAvoidanceRadius(minionSlime.getEntity()) + 1.0) {
               if (++index < 0) {
                  CollectionsKt.throwCountOverflow();
               }
            }
         }

         idx = index;
      }

      return (double)idx * 4.0;
   }

   private double resolveArenaOrbit(double doubleVal, double doubleVal2, double doubleVal3) {
      Vec3 vec = this.resolvePositionAlt(doubleVal + doubleVal3 * 2.0 / doubleVal2, doubleVal2);
      BacteTelegraphTracker.SafeSliceSector safeSliceSector = BacteTelegraphTracker.INSTANCE.getSafeSliceSector();
      if ((safeSliceSector != null) && (!safeSliceSector.canSliceSector(vec.x, vec.z, 2.0))) {
         return 1000.0;
      } else {
         double value = 0.0;

         for (int i = 1; i < 9; i++) {
            Vec3 vec2 = this.resolvePositionAlt(doubleVal + doubleVal3 * (double)i * 1.5 / doubleVal2, doubleVal2);
            double value2 = 1.0 / (double)i;

            for (BacteFightTracker.MinionSlime minionSlime : ((Iterable<BacteFightTracker.MinionSlime>)(BacteFightTracker.INSTANCE.getMinionSlimes()))) {
               if (!minionSlime.isLaunched()) {
                  double value3 = Math.hypot(minionSlime.getEntity().getX() - vec2.x, minionSlime.getEntity().getZ() - vec2.z);
                  if (value3 < 6.0) {
                     value += value2 * (6.0 - value3);
                  }
               }
            }

            if (this.resolveComponent(vec2.x, vec2.z, 1.8) != null) {
               value += value2 * 2.0;
            }
         }

         Double score = BacteSlimecopterTracker.INSTANCE.getScore();
         if (BacteSlimecopterTracker.INSTANCE.hasDistanceHolder() && score != null && Math.signum(score) == doubleVal3) {
            value++;
         }

         return value;
      }
   }

   public final Vec3 computePosition(double doubleVal, double doubleVal2, double doubleVal3) {
      return this.resolvePositionAlt(Math.atan2(doubleVal2 - BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().z, doubleVal - BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().x), doubleVal3);
   }

   private Vec3 resolvePositionAlt(double doubleVal, double doubleVal2) {
      return new Vec3(
         BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().x + Math.cos(doubleVal) * doubleVal2, 68.0, BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().z + Math.sin(doubleVal) * doubleVal2
      );
   }

   private BacteSafetyScorer resolveBacteSafetyScorer(Vec3 vec, double doubleVal) {
      return new BacteSafetyScorer(vec, 0.2, 3.0, 0.0, doubleVal, 4.0);
   }

   private Vec3 resolvePositionNow(Vec3 vec) {
      Vec3 vec2 = targetPosition;
      if (vec2 != null) {
         return vec2;
      } else {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            return BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().add(0.0, 1.5, 0.0);
         } else {
            LocalPlayer player2 = player;
            double value = vec.x - player2.getX();
            double value2 = vec.z - player2.getZ();
            double value3 = Math.hypot(value, value2);
            if (value3 >= 1.5) {
               activeTargetPosition = new Vec3(value / value3, 0.0, value2 / value3);
            }

            if (activeTargetPosition == null) {
               return BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().add(0.0, 1.5, 0.0);
            } else {
               Vec3 vec3 = activeTargetPosition;
               return new Vec3(player2.getX() + vec3.x * 4.0, player2.getEyeY(), player2.getZ() + vec3.z * 4.0);
            }
         }
      }
   }

   private String formatText() {
      BacteTelegraphTracker.SafeSliceSector safeSliceSector = BacteTelegraphTracker.INSTANCE.getSafeSliceSector();
      if (safeSliceSector != null) {
         BacteTelegraphTracker.SafeSliceSector safeSliceSector2 = safeSliceSector;
         String str = " slice " + safeSliceSector2.getLastTimestamp();
         if (str != null) {
            return str;
         }
      }

      return "";
   }

   public static final boolean computeLocalPlayer(LocalPlayer player, BacteFightTracker.MinionSlime minionSlime) {
      return !minionSlime.isLaunched() && (double)minionSlime.getEntity().distanceTo(player) < 10.0;
   }

   public static final BacteSafetyScorer resolveBacteSafetyScorer(BacteFightTracker.MinionSlime minionSlime) {
      return new BacteSafetyScorer(minionSlime.getEntity().position(), 0.0, 3.0, 6.0, Double.MAX_VALUE, 3.0, 0.0, 64, null);
   }
}
