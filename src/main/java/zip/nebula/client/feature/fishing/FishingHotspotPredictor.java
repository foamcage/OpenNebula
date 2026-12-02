package zip.nebula.client.feature.fishing;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.network.packet.TelemetryPackets.PositionTelemetryPayload;
import zip.nebula.client.network.ws.BackendRpcClient;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.fishing.mechanics.FishingHotspotSample;
public final class FishingHotspotPredictor {
   public static final FishingHotspotPredictor INSTANCE = new FishingHotspotPredictor();
   public static final List ITEMS = new ArrayList();
   public static SkyBlockProfileTracker.Stage predictionResult;
   public static boolean active;
   public static FishingHotspotPredictor.PredictionResult activePredictionResult;
   public static boolean currentActive;

   private FishingHotspotPredictor.PredictionResult.Found resolveComponent(FishingHotspotSample fishingHotspotSample) {
      Vec3 vec = new Vec3(fishingHotspotSample.getThreshold(), fishingHotspotSample.getActiveThreshold(), fishingHotspotSample.getCurrentThreshold());
      return new FishingHotspotPredictor.PredictionResult.Found(
         vec, (float)fishingHotspotSample.getPrimaryThreshold(), fishingHotspotSample.isActive(), this.computeBlockPosNative(fishingHotspotSample, vec)
      );
   }

   private FishingHotspotPredictor.PredictionResult resolvePredictionResult() {
      FishingHotspotPredictor.PredictionResult predictionResult2;
      if (activePredictionResult != null) {
         FishingHotspotPredictor.PredictionResult predictionResult3 = activePredictionResult;
         activePredictionResult = null;
         predictionResult2 = predictionResult3;
      } else {
         predictionResult2 = null;
      }

      return predictionResult2;
   }


   public static void setCurrentActive(boolean flag) {
      currentActive = flag;
   }

   private final void executeHotspotPredictorNative(
      PredictedHotspotOverlay.RadarSignalPacket radarSignalPacket, boolean flag, byte byteVal, byte[] byteVals
   ) {
      active = false;
      if (byteVal == 0) {
         try {
            FishingHotspotSample sample = FishingHotspotSample.COMPANION.resolveFishingHotspotSample(byteVals);
            ITEMS.add(new FishingHotspotPredictor.HotspotQueryEntry(radarSignalPacket, flag, sample));
         } catch (Throwable t) {
            activePredictionResult = FishingHotspotPredictor.PredictionResult.Unavailable.INSTANCE;
         }
      } else if (byteVal == 1) {
         ITEMS.add(new FishingHotspotPredictor.HotspotQueryEntry(radarSignalPacket, flag, null));
      } else if (byteVal == 2) {
         activePredictionResult = FishingHotspotPredictor.PredictionResult.RateLimited.INSTANCE;
      } else {
         activePredictionResult = FishingHotspotPredictor.PredictionResult.Unavailable.INSTANCE;
      }
   }

   public final FishingHotspotPredictor.PredictionResult computePredictionResultNative(PredictedHotspotOverlay.RadarSignalPacket radarSignalPacket) {
      SkyBlockProfileTracker.Stage currentStage = SkyBlockProfileTracker.INSTANCE.getEntry();
      if (predictionResult != currentStage) {
         predictionResult = currentStage;
         ITEMS.clear();
      }
      boolean preferCenter = FishingMacroFeature.INSTANCE.getHotspotChangerPosition() == 1;
      List matches = new ArrayList();
      for (Object item : ITEMS) {
         FishingHotspotPredictor.HotspotQueryEntry entry = (FishingHotspotPredictor.HotspotQueryEntry) item;
         Double dist = entry.resolveRadarSignalPacket(radarSignalPacket, preferCenter);
         if (dist != null) {
            matches.add(TuplesKt.to(entry, dist.doubleValue()));
         }
      }
      Iterator it = matches.iterator();
      Object minPairObj = null;
      if (it.hasNext()) {
         minPairObj = it.next();
         if (it.hasNext()) {
            double minDist = ((Number) ((Pair) minPairObj).component2()).doubleValue();
            do {
               Object next = it.next();
               double nextDist = ((Number) ((Pair) next).component2()).doubleValue();
               if (Double.compare(minDist, nextDist) > 0) {
                  minPairObj = next;
                  minDist = nextDist;
               }
            } while (it.hasNext());
         }
      }
      if (minPairObj != null) {
         FishingHotspotPredictor.HotspotQueryEntry best = (FishingHotspotPredictor.HotspotQueryEntry) ((Pair) minPairObj).component1();
         FishingHotspotSample sample = best.getFishingHotspotSample();
         return sample != null ? this.resolveComponent(sample) : FishingHotspotPredictor.PredictionResult.NotFound.INSTANCE;
      }
      if (active) {
         return FishingHotspotPredictor.PredictionResult.Pending.INSTANCE;
      }
      FishingHotspotPredictor.PredictionResult prev = this.resolvePredictionResult();
      if (prev != null) {
         return prev;
      }
      active = true;
      Vec3 targetPos = radarSignalPacket.getTargetPosition();
      PositionTelemetryPayload payload = new PositionTelemetryPayload(
         radarSignalPacket.getByteVal(),
         SkyBlockProfileTracker.INSTANCE.getEntry().name(),
         targetPos.x,
         targetPos.y,
         targetPos.z,
         preferCenter
      );
      BackendRpcClient.INSTANCE.sendRpcRequest(
         (short) 1,
         payload.getFlagByte(),
         (Function2) (statusObj, bytesObj) -> handleRadarSignalPacket(
            radarSignalPacket, preferCenter, ((Number) statusObj).byteValue(), (byte[]) bytesObj
         )
      );
      FishingHotspotPredictor.PredictionResult immediate = this.resolvePredictionResult();
      return immediate != null ? immediate : FishingHotspotPredictor.PredictionResult.Pending.INSTANCE;
   }

   private static final Unit handleRadarSignalPacket(PredictedHotspotOverlay.RadarSignalPacket radarSignalPacket, boolean flag, byte byteVal, byte[] byteVals) {
      INSTANCE.executeHotspotPredictorNative(radarSignalPacket, flag, byteVal, byteVals);
      return Unit.INSTANCE;
   }

   static {
      setCurrentActive(false);
   }

   private final BlockPos computeBlockPosNative(FishingHotspotSample fishingHotspotSample, Vec3 vec) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return null;
      }
      double radius = 16.0;
      AABB bounds = new AABB(
         vec.x - radius - 1.0, vec.y - radius - 1.0, vec.z - radius - 1.0,
         vec.x + radius + 1.0, vec.y + radius + 1.0, vec.z + radius + 1.0
      );
      Sequence seq = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
      Set occupied = SequencesKt.toSet(
         SequencesKt.map(
            SequencesKt.filter(
               SequencesKt.filter(
                  SequencesKt.filter(seq, FishingHotspotPredictor.PlayerFilter.INSTANCE),
                  new FishingHotspotPredictor.ConditionPredicate(vec, radius)
               ),
               (Function1) p -> FishingHotspotPredictor.canLocalPlayer(player, (Player) p)
            ),
            (Function1) p -> FishingHotspotPredictor.resolveBlockPos((Player) p)
         )
      );
      Iterable rawItems = fishingHotspotSample.getItems();
      Collection candidates = new ArrayList(CollectionsKt.collectionSizeOrDefault(rawItems, 10));
      for (Object item : rawItems) {
         List coords = (List) item;
         candidates.add(new BlockPos(
            ((Number) coords.get(0)).intValue(),
            ((Number) coords.get(1)).intValue(),
            ((Number) coords.get(2)).intValue()
         ));
      }
      List available = new ArrayList();
      for (Object item : (List) candidates) {
         BlockPos bp = (BlockPos) item;
         if (!occupied.contains(bp)) {
            available.add(bp);
         }
      }
      BlockPos playerPos = MobHeadTextureUtil.resolveBlockPosForEntity(player);
      for (Object item : available) {
         if (Objects.equals(item, playerPos)) {
            return (BlockPos) item;
         }
      }
      Comparator comp = fishingHotspotSample.isActive()
         ? new FishingHotspotPredictor.HeightComparator(new FishingHotspotPredictor.DistanceComparator(vec))
         : new FishingHotspotPredictor.ActiveDistanceComparator(new FishingHotspotPredictor.HotspotScoreComparator(), playerPos);
      return (BlockPos) CollectionsKt.minWithOrNull(available, comp);
   }

   private static final boolean canLocalPlayer(LocalPlayer player, Player player2) {
      return !Objects.equals(player2, player);
   }


   private static final BlockPos resolveBlockPos(Player player) {
      return MobHeadTextureUtil.resolveBlockPosForEntity(player);
   }

   public interface PredictionResult {
      public static final class Pending implements FishingHotspotPredictor.PredictionResult {
         public static final FishingHotspotPredictor.PredictionResult.Pending INSTANCE = new FishingHotspotPredictor.PredictionResult.Pending();

         @Override
         public String toString() {
            return "Pending";
         }

         @Override
         public int hashCode() {
            return -2122095803;
         }

         @Override
         public boolean equals(Object other) {
            return (this == other) || (other instanceof FishingHotspotPredictor.PredictionResult.Pending);
         }
      }

      public static final class NotFound implements FishingHotspotPredictor.PredictionResult {
         public static final FishingHotspotPredictor.PredictionResult.NotFound INSTANCE = new FishingHotspotPredictor.PredictionResult.NotFound();

         @Override
         public String toString() {
            return "NotFound";
         }

         @Override
         public int hashCode() {
            return -121756543;
         }

         @Override
         public boolean equals(Object other) {
            return (this == other) || (other instanceof FishingHotspotPredictor.PredictionResult.NotFound);
         }
      }

      public static final class Found implements FishingHotspotPredictor.PredictionResult {
         public final Vec3 targetPosition;
         public final float threshold;
         public final boolean active;
         public final BlockPos targetPos;

         public Found(Vec3 targetPosition2, float threshold2, boolean active2, BlockPos targetPos2) {
            this.targetPosition = targetPosition2;
            this.threshold = threshold2;
            this.active = active2;
            this.targetPos = targetPos2;
         }

         public final Vec3 getTargetPosition() {
            return this.targetPosition;
         }

         public final float getThreshold() {
            return this.threshold;
         }

         public final boolean isActive() {
            return this.active;
         }

         public final BlockPos getTargetPos() {
            return this.targetPos;
         }
      }

      public static final class RateLimited implements FishingHotspotPredictor.PredictionResult {
         public static final FishingHotspotPredictor.PredictionResult.RateLimited INSTANCE = new FishingHotspotPredictor.PredictionResult.RateLimited();

         @Override
         public String toString() {
            return "RateLimited";
         }

         @Override
         public int hashCode() {
            return -1292978360;
         }

         @Override
         public boolean equals(Object other) {
            return (this == other) || (other instanceof FishingHotspotPredictor.PredictionResult.RateLimited);
         }
      }

      public static final class Unavailable implements FishingHotspotPredictor.PredictionResult {
         public static final FishingHotspotPredictor.PredictionResult.Unavailable INSTANCE = new FishingHotspotPredictor.PredictionResult.Unavailable();

         @Override
         public String toString() {
            return "Unavailable";
         }

         @Override
         public int hashCode() {
            return 352856830;
         }

         @Override
         public boolean equals(Object other) {
            return (this == other) || (other instanceof FishingHotspotPredictor.PredictionResult.Unavailable);
         }
      }
   }

   public static final class ConditionPredicate implements Function1 {
      public final Vec3 targetPosition;
      public final double threshold;

      public ConditionPredicate(Vec3 targetPosition2, double threshold2) {
         this.targetPosition = targetPosition2;
         this.threshold = threshold2;
      }

      public final Boolean computeEntity(Entity entity) {
         return entity.position().distanceTo(this.targetPosition) < this.threshold;
      }

      @Override
      public Object invoke(Object obj) {
         return this.computeEntity((Entity)obj);
      }
   }




   public static final class HeightComparator implements Comparator {
      public final Comparator comparator;

      public HeightComparator(Comparator comparator2) {
         this.comparator = comparator2;
      }

      @Override
      public final int compare(Object obj, Object obj2) {
         int idx = this.comparator.compare(obj, obj2);
         if (idx != 0) {
            return idx;
         }
         BlockPos pos = (BlockPos) obj2;
         BlockPos pos2 = (BlockPos) obj;
         return ComparisonsKt.compareValues(pos.getY(), pos2.getY());
      }
   }

   public static final class DistanceComparator implements Comparator {
      public final Vec3 targetPosition;

      public DistanceComparator(Vec3 targetPosition2) {
         this.targetPosition = targetPosition2;
      }

      @Override
      public final int compare(Object obj, Object obj2) {
         BlockPos pos = (BlockPos) obj;
         BlockPos pos2 = (BlockPos) obj2;
         double d1 = Math.hypot((double) pos.getX() + 0.5 - this.targetPosition.x, (double) pos.getZ() + 0.5 - this.targetPosition.z);
         double d2 = Math.hypot((double) pos2.getX() + 0.5 - this.targetPosition.x, (double) pos2.getZ() + 0.5 - this.targetPosition.z);
         return ComparisonsKt.compareValues(d1, d2);
      }
   }

   public static final class ActiveDistanceComparator implements Comparator {
      public final Comparator comparator;
      public final BlockPos targetPos;

      public ActiveDistanceComparator(Comparator comparator2, BlockPos targetPos2) {
         this.comparator = comparator2;
         this.targetPos = targetPos2;
      }

      @Override
      public final int compare(Object obj, Object obj2) {
         int idx = this.comparator.compare(obj, obj2);
         if (idx != 0) {
            return idx;
         }
         BlockPos pos = (BlockPos) obj;
         BlockPos pos2 = (BlockPos) obj2;
         return ComparisonsKt.compareValues(pos.distSqr(this.targetPos), pos2.distSqr(this.targetPos));
      }
   }

   public static final class HotspotScoreComparator implements Comparator {
      @Override
      public final int compare(Object obj, Object obj2) {
         BlockPos pos = (BlockPos) obj;
         BlockPos pos2 = (BlockPos) obj2;
         return ComparisonsKt.compareValues(pos.getY(), pos2.getY());
      }
   }

   public static final class PlayerFilter implements Function1 {
      public static final FishingHotspotPredictor.PlayerFilter INSTANCE = new FishingHotspotPredictor.PlayerFilter();

      public final Boolean canPlayerFilter(Object obj) {
         return obj instanceof Player;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canPlayerFilter(obj);
      }
   }

   public static final class HotspotQueryEntry {
      public final PredictedHotspotOverlay.RadarSignalPacket heightComparator;
      public final boolean active;
      public final FishingHotspotSample fishingHotspotSample;
      public final boolean currentActive;

      public HotspotQueryEntry(PredictedHotspotOverlay.RadarSignalPacket heightComparator2, boolean active2, FishingHotspotSample fishingHotspotSample2) {
         super();
         this.heightComparator = heightComparator2;
         this.active = active2;
         this.fishingHotspotSample = fishingHotspotSample2;
         this.currentActive = this.heightComparator.getByteVal() == 1;
      }

      public final FishingHotspotSample getFishingHotspotSample() {
         return this.fishingHotspotSample;
      }

      public final Double resolveRadarSignalPacket(PredictedHotspotOverlay.RadarSignalPacket radarSignalPacket, boolean flag) {
         if (flag == this.active && radarSignalPacket.getByteVal() == 1 == this.currentActive) {
            if (this.fishingHotspotSample != null) {
               double value = Math.hypot(this.fishingHotspotSample.getThreshold() - radarSignalPacket.getTargetPosition().x, this.fishingHotspotSample.getCurrentThreshold() - radarSignalPacket.getTargetPosition().z);
               if (value <= FishingHotspotPredictor.HotspotSourceResolver.INSTANCE.resolveByteVal(radarSignalPacket.getByteVal())) {
                  return value;
               }
            }

            double value2 = Math.hypot(this.heightComparator.getTargetPosition().x - radarSignalPacket.getTargetPosition().x, this.heightComparator.getTargetPosition().z - radarSignalPacket.getTargetPosition().z);
            Double value3 = value2;
            double value4 = value3.doubleValue();
            return radarSignalPacket.getByteVal() == this.heightComparator.getByteVal() && value4 <= 1.0 ? value3 : null;
         } else {
            return null;
         }
      }
   }


   public final static class HotspotSourceResolver {
      public static final FishingHotspotPredictor.HotspotSourceResolver INSTANCE = new FishingHotspotPredictor.HotspotSourceResolver();

      public final double resolveByteVal(byte byteVal) {
         double value;
         if (byteVal == 0) {
            value = 1.0;
         } else if (byteVal == 1) {
            value = 3.0;
         } else {
            if (byteVal != 2) {
               throw new IllegalArgumentException("Unknown source " + byteVal);
            }

            value = 5.0;
         }

         return value;
      }
   }
}
