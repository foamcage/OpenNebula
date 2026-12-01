package zip.nebula.client.feature.rift.bacte;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.player.MinecraftAccessor;
import net.minecraft.core.BlockPos;
public final class BacteHazardEvaluator {
   public static final BacteHazardEvaluator INSTANCE = new BacteHazardEvaluator();
   public static int hazardVersion;
   public static Entity ignoredTargetEntity;
   public static boolean feedingMode;
   public static boolean ignoreSlimecopterAndMinions;
   public static long worldToLocalTickOffset;
   public static long snapshotLocalTick;
   public static double playerRadiusFromCenter;
   public static List entityHazards = CollectionsKt.emptyList();
   public static List lastHazardSignature = CollectionsKt.emptyList();
   public static final HashMap SLIMECOPTER_ARC_CACHE = new HashMap();
   public static final HashMap SLIMECOPTER_EXACT_ARC_CACHE = new HashMap();
   public static final MutableBlockPos SCRATCH_BLOCK_POS = new MutableBlockPos();

   public final int getHazardVersion() {
      return hazardVersion;
   }

   public final void setIgnoredTargetEntity(Entity entity) {
      ignoredTargetEntity = entity;
   }

   public final boolean isTargetingBoss() {
      boolean flag;
      if (ignoredTargetEntity != null) {
         Entity entity = ignoredTargetEntity;
         flag = entity == BacteFightTracker.INSTANCE.getBossEntity();
      } else {
         flag = false;
      }

      return flag;
   }

   public final boolean isFeedingMode() {
      return feedingMode;
   }

   public final void setFeedingMode(boolean flag) {
      feedingMode = flag;
   }

   public final boolean isIgnoreSlimecopterAndMinions() {
      return ignoreSlimecopterAndMinions;
   }

   public final void setIgnoreSlimecopterAndMinions(boolean flag) {
      ignoreSlimecopterAndMinions = flag;
   }

   public final void refreshSnapshot() {
      double value;
      label36: {
         worldToLocalTickOffset = BacteArenaOverlayFeature.INSTANCE.getLastTimestamp() - BacteTickClock.INSTANCE.getClientTickCount();
         snapshotLocalTick = BacteTickClock.INSTANCE.getClientTickCount();
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            AABB boundingBox = player.getBoundingBox();
            if (boundingBox != null) {
               AABB bounds = boundingBox;
               value = this.maxRadiusFromArenaCenter(bounds);
               break label36;
            }
         }

         value = 0.0;
      }

      playerRadiusFromCenter = value;
      entityHazards = this.collectEntityHazards();
      SLIMECOPTER_ARC_CACHE.clear();
      SLIMECOPTER_EXACT_ARC_CACHE.clear();
      Object[] objs = new Object[6];
      objs[0] = BacteSlimecopterTracker.INSTANCE.getTickCounter();
      Iterable items = BacteTelegraphTracker.INSTANCE.getItems();
      byte sizeDp = 1;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items, 10));

      for (Object item : items) {
         BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid = (BacteTelegraphTracker.SpikeSquareGrid)item;
         list.add(spikeSquareGrid.getLastTimestamp());
      }

      List list2 = (List)list;
      objs[sizeDp] = list2;
      BacteTelegraphTracker.SafeSliceSector safeSliceSector = BacteTelegraphTracker.INSTANCE.getSafeSliceSector();
      objs[2] = safeSliceSector != null ? safeSliceSector.getLastTimestamp() : null;
      objs[3] = this.isTargetingBoss();
      objs[4] = feedingMode;
      objs[5] = ignoreSlimecopterAndMinions;
      List list3 = CollectionsKt.listOf(objs);
      if (!Objects.equals(list3, lastHazardSignature)) {
         lastHazardSignature = list3;
         int idx = hazardVersion++;
      }
   }

   public final double toWorldTickWithLatency(long longVal) {
      return (double)(longVal + worldToLocalTickOffset - 1L) + BacteSlimecopterTracker.INSTANCE.getDistance();
   }

   public final BacteClearance evaluateSweptClearance(AABB bounds, AABB bounds2, long longVal) {
      AABB bounds3 = bounds.minmax(bounds2);
      double value = this.toWorldTickWithLatency(longVal);
      BacteClearance bacteClearance = !ignoreSlimecopterAndMinions && !feedingMode && longVal - snapshotLocalTick <= 12L
         ? this.evaluateSlimecopterClearance(bounds3, longVal, value)
         : BacteClearance.COMPANION.getBacteClearance();
      return bacteClearance.resolveBacteClearance(this.evaluateStaticHazards(bounds3, value)).resolveBacteClearance(this.evaluateEntityHazardClearance(bounds3, longVal));
   }

   public final boolean willStepOnSlimeBlock(Vec3 vec, Vec3 vec2) {
      if (BacteFightTracker.INSTANCE.getBossPhase() == BacteFightTracker.BossPhase.BACTE) {
         return false;
      } else {
         Iterable intRange = new IntRange(0, 2);
         boolean flag;
         if (intRange instanceof Collection && ((Collection)intRange).isEmpty()) {
            flag = false;
         } else {
            Iterator it = intRange.iterator();

            flag = false;
            while (it.hasNext()) {

               int idx = ((IntIterator)it).nextInt();
               if (INSTANCE.isSlimeBlockBelow(vec.x + vec2.x * (double)idx, vec.y, vec.z + vec2.z * (double)idx)) {
                  flag = true;
                  break;
               }
            }
         }

         return flag;
      }
   }

   public final boolean isInsideBossFootprint(double doubleVal, double doubleVal2, double doubleVal3) {
      Slime bossEntity = BacteFightTracker.INSTANCE.getBossEntity();
      if (bossEntity != null) {
         Slime slime = bossEntity;
         bossEntity = slime != ignoredTargetEntity ? slime : null;
         if ((slime != ignoredTargetEntity ? slime : null) != null) {
            AABB boundingBox = bossEntity.getBoundingBox();
            if (boundingBox != null) {
               AABB bounds = boundingBox;
               return doubleVal >= bounds.minX - doubleVal3 && doubleVal <= bounds.maxX + doubleVal3 && doubleVal2 >= bounds.minZ - doubleVal3 && doubleVal2 <= bounds.maxZ + doubleVal3;
            }
         }
      }

      return false;
   }

   public final boolean isSlimeBlockBelow(double doubleVal, double doubleVal2, double doubleVal3) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         return false;
      } else {
         ClientLevel level2 = level;
         SCRATCH_BLOCK_POS.set((int)Math.floor(doubleVal), (int)Math.floor(doubleVal2 - 0.2), (int)Math.floor(doubleVal3));
         return level2.getBlockState(SCRATCH_BLOCK_POS).is(Blocks.SLIME_BLOCK);
      }
   }

   public final double getHazardPenaltyWeight(BacteHazardEvaluator.HazardType hazardType) {
      return switch (hazardType) {
         case SLIMECOPTER -> 10.0;
         case SPIKE -> 20.0;
         case SLICE -> 30.0;
         case ARENA_EDGE -> 1000.0;
         case SLIME -> 5.0;
         case FLUID -> 50.0;
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   public final BacteClearance evaluateSlimecopterClearance(AABB bounds, long longVal, double doubleVal) {
      if (!BacteSlimecopterTracker.INSTANCE.hasDistanceHolder()) {
         return BacteClearance.COMPANION.getBacteClearance();
      } else if (bounds.minY > 68.83 + BacteTuningConfig.INSTANCE.getPrimaryNestedState().getAlternateDistance()) {
         return BacteClearance.COMPANION.getBacteClearance();
      } else {
         Map map = SLIMECOPTER_ARC_CACHE;
         Long val = longVal;
         Object obj = map.get(val);
         Object item;
         if (obj == null) {
            Pair pair = BacteSlimecopterTracker.INSTANCE.resolvePairForDistance(doubleVal - 0.5, doubleVal + 0.5);
            map.put(val, pair);
            item = pair;
         } else {
            item = obj;
         }

         item = (Pair)item;
         if ((Pair)item == null) {
            return BacteClearance.COMPANION.getBacteClearance();
         } else {
            Pair pair2 = (Pair)item;
            double value = ((Number)pair2.component1()).doubleValue();
            double value2 = ((Number)pair2.component2()).doubleValue();
            return new BacteClearance(
               BacteArenaGeometry.INSTANCE.resolveBounds(bounds, value, value2, BacteTuningConfig.INSTANCE.getNestedState().getAlternateDistance()),
               BacteHazardEvaluator.HazardType.SLIMECOPTER
            );
         }
      }
   }

   public static BacteClearance evaluateSlimecopterClearanceDefault(BacteHazardEvaluator bacteHazardEvaluator, AABB bounds, long longVal, double doubleVal, int idx, Object obj) {
      if ((idx & 4) != 0) {
         doubleVal = bacteHazardEvaluator.toWorldTickWithLatency(longVal);
      }

      return bacteHazardEvaluator.evaluateSlimecopterClearance(bounds, longVal, doubleVal);
   }

   public final BacteClearance evaluateExactSlimecopterClearance(AABB bounds, long longVal, double doubleVal) {
      if (!BacteSlimecopterTracker.INSTANCE.hasDistanceHolder()) {
         return BacteClearance.COMPANION.getBacteClearance();
      } else if (bounds.minY > 68.83 + BacteTuningConfig.INSTANCE.getPrimaryNestedState().getAlternateDistance()) {
         return BacteClearance.COMPANION.getBacteClearance();
      } else {
         Map map = SLIMECOPTER_EXACT_ARC_CACHE;
         Long val = longVal;
         Object obj = map.get(val);
         Object item;
         if (obj == null) {
            Pair pair = BacteSlimecopterTracker.INSTANCE.resolvePairForDistancePrimary(doubleVal - 0.5, doubleVal + 0.5);
            map.put(val, pair);
            item = pair;
         } else {
            item = obj;
         }

         item = (Pair)item;
         if ((Pair)item == null) {
            return this.evaluateSlimecopterClearance(bounds, longVal, doubleVal);
         } else {
            Pair pair2 = (Pair)item;
            double value = ((Number)pair2.component1()).doubleValue();
            double value2 = ((Number)pair2.component2()).doubleValue();
            return new BacteClearance(BacteArenaGeometry.INSTANCE.resolveBounds(bounds, value, value2, 0.0), BacteHazardEvaluator.HazardType.SLIMECOPTER);
         }
      }
   }

   public static BacteClearance evaluateExactSlimecopterClearanceDefault(BacteHazardEvaluator bacteHazardEvaluator, AABB bounds, long longVal, double doubleVal, int idx, Object obj) {
      if ((idx & 4) != 0) {
         doubleVal = bacteHazardEvaluator.toWorldTickWithLatency(longVal);
      }

      return bacteHazardEvaluator.evaluateExactSlimecopterClearance(bounds, longVal, doubleVal);
   }

   public final BacteClearance evaluateStaticHazards(AABB bounds, double doubleVal) {
      return this.evaluateSpikeClearance(bounds, doubleVal).resolveBacteClearance(this.evaluateSliceClearance(bounds, doubleVal)).resolveBacteClearance(this.evaluateArenaEdgeClearance(bounds));
   }

   public final double getArenaEdgeClearance(double doubleVal, double doubleVal2) {
      return 23.3 - this.getArenaEdgeMargin() - BacteArenaOverlayFeature.INSTANCE.computeShowOverlay(doubleVal, doubleVal2);
   }

   public final double getArenaEdgeMargin() {
      double value = this.isTargetingBoss()
         ? -1.5
         : (
            !BacteTelegraphTracker.INSTANCE.getItems().isEmpty()
               ? BacteTuningConfig.INSTANCE.getFallbackNestedState().getAlternateDistance() + 2.0
               : (feedingMode ? 0.3 : BacteTuningConfig.INSTANCE.getFallbackNestedState().getAlternateDistance())
         );
      return value + Math.min((double)BacteFightTracker.INSTANCE.getActiveKillZoneWarningLevel(BacteArenaOverlayFeature.INSTANCE.getLastTimestamp()) * 0.3, 2.0);
   }

   public final boolean isSpikeActiveAtTick(BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid, double doubleVal) {
      return doubleVal >= (double)(spikeSquareGrid.getLastTimestamp() + (long)41) - BacteTuningConfig.INSTANCE.getSecondaryNestedState().getAlternateDistance()
         && doubleVal <= (double)(spikeSquareGrid.getLastTimestamp() + (long)80 + (long)2);
   }

   public final double getMinionAvoidanceRadius(Slime slime) {
      return 0.6 * (double)slime.getSize() + 0.1;
   }

   public final boolean isPointHazardous(double doubleVal, double doubleVal2, double doubleVal3, boolean flag) {
      if (this.getArenaEdgeClearance(doubleVal, doubleVal2) < doubleVal3) {
         return true;
      } else {
         BacteTelegraphTracker.SafeSliceSector safeSliceSector = BacteTelegraphTracker.INSTANCE.getSafeSliceSector();
         if (flag && safeSliceSector != null && !safeSliceSector.canSliceSector(doubleVal, doubleVal2, 0.3 + doubleVal3)) {
            return true;
         } else {
            double value = 1.3 + doubleVal3;

            for (BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid : ((Iterable<BacteTelegraphTracker.SpikeSquareGrid>)(BacteTelegraphTracker.INSTANCE.getItems()))) {
               if (doubleVal >= (double)spikeSquareGrid.getCounter() - value
                  && doubleVal <= (double)spikeSquareGrid.getCurrentCounter() + 1.0 + value
                  && doubleVal2 >= (double)spikeSquareGrid.getActiveCounter() - value
                  && doubleVal2 <= (double)spikeSquareGrid.getPrimaryCounter() + 1.0 + value) {
                  return true;
               }
            }

            for (BacteHazardEvaluator.EntityHazard entityHazard : ((Iterable<BacteHazardEvaluator.EntityHazard>)(entityHazards))) {
               AABB boundingBox = entityHazard.getBoundingBox();
               if (entityHazard.getCircularRadius() > 0.0) {
                  if (Math.hypot(doubleVal - (boundingBox.minX + boundingBox.maxX) / 2.0, doubleVal2 - (boundingBox.minZ + boundingBox.maxZ) / 2.0) < entityHazard.getCircularRadius() + doubleVal3) {
                     return true;
                  }
               } else {
                  double value2 = entityHazard.getBoxPadding() + 0.3 + doubleVal3;
                  if (doubleVal >= boundingBox.minX - value2 && doubleVal <= boundingBox.maxX + value2 && doubleVal2 >= boundingBox.minZ - value2 && doubleVal2 <= boundingBox.maxZ + value2) {
                     return true;
                  }
               }
            }

            return false;
         }
      }
   }

   private BacteClearance evaluateSpikeClearance(AABB bounds, double doubleVal) {
      double POSITIVE_INFINITY = Double.POSITIVE_INFINITY;

      for (BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid : ((Iterable<BacteTelegraphTracker.SpikeSquareGrid>)(BacteTelegraphTracker.INSTANCE.getItems()))) {
         if (this.isSpikeActiveAtTick(spikeSquareGrid, doubleVal)) {
            double value = BacteArenaGeometry.INSTANCE
                  .resolveBounds(
                     bounds, (double)spikeSquareGrid.getCounter(), (double)spikeSquareGrid.getActiveCounter(), (double)spikeSquareGrid.getCurrentCounter() + 1.0, (double)spikeSquareGrid.getPrimaryCounter() + 1.0
                  )
               - 1.0;
            if (value < POSITIVE_INFINITY) {
               POSITIVE_INFINITY = value;
            }
         }
      }

      return POSITIVE_INFINITY < Double.POSITIVE_INFINITY ? new BacteClearance(POSITIVE_INFINITY, BacteHazardEvaluator.HazardType.SPIKE) : BacteClearance.COMPANION.getBacteClearance();
   }

   private BacteClearance evaluateSliceClearance(AABB bounds, double doubleVal) {
      BacteTelegraphTracker.SafeSliceSector safeSliceSector = BacteTelegraphTracker.INSTANCE.getSafeSliceSector();
      if (safeSliceSector == null) {
         return BacteClearance.COMPANION.getBacteClearance();
      } else {
         BacteTelegraphTracker.SafeSliceSector safeSliceSector2 = safeSliceSector;
         return !(doubleVal < (double)safeSliceSector2.getActiveLastTimestamp() - BacteTuningConfig.INSTANCE.getAlternateNestedState().getAlternateDistance())
               && !(doubleVal > (double)(safeSliceSector2.getActiveLastTimestamp() + (long)10))
            ? new BacteClearance(-safeSliceSector2.resolveBounds(bounds) - 0.4, BacteHazardEvaluator.HazardType.SLICE)
            : BacteClearance.COMPANION.getBacteClearance();
      }
   }

   private BacteClearance evaluateArenaEdgeClearance(AABB bounds) {
      double value = Math.max(23.3 - this.getArenaEdgeMargin(), Math.min(playerRadiusFromCenter + 0.3, 23.3));
      return new BacteClearance(value - this.maxRadiusFromArenaCenter(bounds), BacteHazardEvaluator.HazardType.ARENA_EDGE);
   }

   private double maxRadiusFromArenaCenter(AABB bounds) {
      double x = BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().x;
      double z = BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().z;
      return Math.hypot(Math.max(Math.abs(bounds.minX - x), Math.abs(bounds.maxX - x)), Math.max(Math.abs(bounds.minZ - z), Math.abs(bounds.maxZ - z)));
   }

   private BacteClearance evaluateEntityHazardClearance(AABB bounds, long longVal) {
      long val = RangesKt.coerceAtLeast(longVal - snapshotLocalTick, 0L);
      double POSITIVE_INFINITY = Double.POSITIVE_INFINITY;

      for (BacteHazardEvaluator.EntityHazard entityHazard : ((Iterable<BacteHazardEvaluator.EntityHazard>)(entityHazards))) {
         AABB boundingBox = entityHazard.getBoundingBox();
         if (!(bounds.minY > boundingBox.maxY) && !(bounds.maxY < boundingBox.minY)) {
            double value = Math.min(entityHazard.getExpansionPerTick() * (double)val, 0.45);
            double value2;
            if (entityHazard.getCircularRadius() > 0.0) {
               double value3 = (boundingBox.minX + boundingBox.maxX) / 2.0;
               double value4 = (boundingBox.minZ + boundingBox.maxZ) / 2.0;
               value2 = BacteArenaGeometry.INSTANCE.computeBounds(bounds, value3, value4) + 0.3 - entityHazard.getCircularRadius() - value;
            } else {
               double value5 = entityHazard.getBoxPadding() + value;
               value2 = BacteArenaGeometry.INSTANCE.resolveBounds(bounds, boundingBox.minX - value5, boundingBox.minZ - value5, boundingBox.maxX + value5, boundingBox.maxZ + value5);
            }

            double value6 = value2;
            if (value6 < POSITIVE_INFINITY) {
               POSITIVE_INFINITY = value6;
            }
         }
      }

      return POSITIVE_INFINITY < Double.POSITIVE_INFINITY ? new BacteClearance(POSITIVE_INFINITY, BacteHazardEvaluator.HazardType.SLIME) : BacteClearance.COMPANION.getBacteClearance();
   }

   private List collectEntityHazards() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return CollectionsKt.emptyList();
      } else {
         LocalPlayer player2 = player;
         Slime slime = BacteGlobowlStriker.INSTANCE.getSlime();
         Function1 callback = entity -> BacteHazardEvaluator.isWithinHazardRange(player2, (Entity) entity);
         List listBuilder = CollectionsKt.createListBuilder();
         List list = listBuilder;

         for (BacteFightTracker.MinionSlime minionSlime : ((Iterable<BacteFightTracker.MinionSlime>)(BacteFightTracker.INSTANCE.getMinionSlimes()))) {
            Slime entity2 = minionSlime.getEntity();
            if (!minionSlime.isLaunched() && (Boolean)callback.invoke(entity2) && !ignoreSlimecopterAndMinions) {
               if (feedingMode) {
                  list.add(new BacteHazardEvaluator.EntityHazard(entity2.getBoundingBox(), (double)entity2.getBbWidth() / 2.0 + 0.3, 0.0, 0.0));
               } else {
                  list.add(new BacteHazardEvaluator.EntityHazard(entity2.getBoundingBox(), INSTANCE.getMinionAvoidanceRadius(entity2), 0.0, entity2 == slime ? 0.0 : 0.03));
               }
            }
         }

         Slime bossEntity = BacteFightTracker.INSTANCE.getBossEntity();
         if (bossEntity != null) {
            Slime slime2 = bossEntity != ignoredTargetEntity && !player2.getBoundingBox().intersects(bossEntity.getBoundingBox().inflate(1.0, 0.0, 1.0)) ? bossEntity : null;
            if (slime2 != null) {
               list.add(new BacteHazardEvaluator.EntityHazard(slime2.getBoundingBox(), 0.0, 1.0, 0.0));
            }
         }

         for (BacteFightTracker.Tentacle tentacle : ((Iterable<BacteFightTracker.Tentacle>)(BacteFightTracker.INSTANCE.getTentacles()))) {
            for (Slime slime3 : ((Iterable<Slime>)(tentacle.getSegments()))) {
               if (slime3.getBoundingBox().minY < 70.5 && (Boolean)callback.invoke(slime3)) {
                  list.add(new BacteHazardEvaluator.EntityHazard(slime3.getBoundingBox(), 0.0, 0.5, 0.0));
               }
            }
         }

         for (RemotePlayer remotePlayer : ((Iterable<RemotePlayer>)(BacteFightTracker.INSTANCE.getBlobbercysts()))) {
            if (remotePlayer != ignoredTargetEntity && (Boolean)callback.invoke(remotePlayer)) {
               list.add(new BacteHazardEvaluator.EntityHazard(remotePlayer.getBoundingBox(), 0.0, 1.0, 0.03));
            }
         }

         return CollectionsKt.build(listBuilder);
      }
   }

   public static final boolean isWithinHazardRange(LocalPlayer player, Entity entity) {
      return Math.hypot(entity.getX() - player.getX(), entity.getZ() - player.getZ()) < 16.0;
   }

   public static final class EntityHazard {
      public final AABB boundingBox;
      public final double circularRadius;
      public final double boxPadding;
      public final double expansionPerTick;

      public EntityHazard(AABB boundingBox2, double circularRadius2, double boxPadding2, double expansionPerTick2) {
         this.boundingBox = boundingBox2;
         this.circularRadius = circularRadius2;
         this.boxPadding = boxPadding2;
         this.expansionPerTick = expansionPerTick2;
      }

      public final AABB getBoundingBox() {
         return this.boundingBox;
      }

      public final double getCircularRadius() {
         return this.circularRadius;
      }

      public final double getBoxPadding() {
         return this.boxPadding;
      }

      public final double getExpansionPerTick() {
         return this.expansionPerTick;
      }
   }

   public static enum HazardType {
      SLIMECOPTER,
      SPIKE,
      SLICE,
      ARENA_EDGE,
      SLIME,
      FLUID;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   
}
