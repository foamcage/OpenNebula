package zip.nebula.client.feature.fishing;

import androidx.compose.runtime.internal.StabilityInferred;
import dev.obliqa.ObliqaBootstrapGuard;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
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

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfd93c0} ({@code Java_zip_nebula_client_llllIIIlIlIllllIlIIIIlIllllIlIIlIllIlIIIIllIIIIllllIlIIllIIlIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/llllIIIlIlIllllIlIIIIlIllllIlIIlIllIlIIIIllIIIIllllIlIIllIIlIlIl}
    * @jniSymbol {@code llIIIlIIIlIIlIIIIlIlIIllIlIlIIlIlIIIllIllIlllIIIlIlllllIlIIIIlII}
    */
   private final native void executeHotspotPredictorNative(
      PredictedHotspotOverlay.RadarSignalPacket radarSignalPacket, boolean flag, byte byteVal, byte[] byteVals
   );

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfd93c0} ({@code Java_zip_nebula_client_llllIIIlIlIllllIlIIIIlIllllIlIIlIllIlIIIIllIIIIllllIlIIllIIlIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/llllIIIlIlIllllIlIIIIlIllllIlIIlIllIlIIIIllIIIIllllIlIIllIIlIlIl}
    * @jniSymbol {@code IlIlIlIllIIIlIlIlIlllIlIIlIlIIIIIIIIIlIllIIlIIlllllIlIIllIlIIIll}
    */
   public final native FishingHotspotPredictor.PredictionResult computePredictionResultNative(PredictedHotspotOverlay.RadarSignalPacket radarSignalPacket);

   private static final Unit handleRadarSignalPacket(PredictedHotspotOverlay.RadarSignalPacket radarSignalPacket, boolean flag, byte byteVal, byte[] byteVals) {
      INSTANCE.executeHotspotPredictorNative(radarSignalPacket, flag, byteVal, byteVals);
      return Unit.INSTANCE;
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      setCurrentActive(false);
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfd93c0}
    * JNI Export: {@code Java_zip_nebula_client_llllIIIlIlIllllIlIIIIlIllllIlIIlIllIlIIIIllIIIIllllIlIIllIIlIlIl__00024obliqa}
    * Original Class: {@code zip/nebula/client/llllIIIlIlIllllIlIIIIlIllllIlIIlIllIlIIIIllIIIIllllIlIIllIIlIlIl}
    */
   private static native void $obliqa();

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfd93c0} ({@code Java_zip_nebula_client_llllIIIlIlIllllIlIIIIlIllllIlIIlIllIlIIIIllIIIIllllIlIIllIIlIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/llllIIIlIlIllllIlIIIIlIllllIlIIlIllIlIIIIllIIIIllllIlIIllIIlIlIl}
    * @jniSymbol {@code lIIllIlIIIlIIIlllIIlIIlIIllIllIllIlIlIlIIlIlllIIIlIIIIlllIIllIIl}
    */
   private final native BlockPos computeBlockPosNative(FishingHotspotSample fishingHotspotSample, Vec3 vec);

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
