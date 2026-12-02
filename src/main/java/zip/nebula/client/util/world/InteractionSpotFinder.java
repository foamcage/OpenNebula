package zip.nebula.client.util.world;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.player.MinecraftAccessor;

import net.minecraft.world.phys.HitResult;
public final class InteractionSpotFinder {
   public static final InteractionSpotFinder INSTANCE = new InteractionSpotFinder();
   public static final List SEARCH_RADII;
   public static final List SEARCH_YAW_OFFSETS;

   public final Vec3 findFirstSpot(Vec3 vec, Vec3 vec2, float floatVal) {
      return (Vec3)SequencesKt.firstOrNull(this.findCandidateSpots(vec, vec2, floatVal));
   }

   public static Vec3 findFirstSpotDefault(InteractionSpotFinder interactionSpotFinder, Vec3 vec, Vec3 vec2, float floatVal, int idx, Object obj) {
      if ((idx & 4) != 0) {
         floatVal = 0.0F;
      }

      return interactionSpotFinder.findFirstSpot(vec, vec2, floatVal);
   }

   public final Sequence findCandidateSpots(Vec3 vec2, Vec3 vec3, float floatVal) {
      return SequencesKt.filter(
         SequencesKt.mapNotNull(
            SequencesKt.flatMap(CollectionsKt.asSequence(SEARCH_RADII), ((kotlin.jvm.functions.Function1) number -> InteractionSpotFinder.generateRingCandidates(vec2, floatVal, KotlinReflectBridge.unboxDouble(number)))), ((kotlin.jvm.functions.Function1) vec -> InteractionSpotFinder.snapToStandableFloor((Vec3) vec))
         ),
         ((kotlin.jvm.functions.Function1) vec -> InteractionSpotFinder.hasEyeLineOfSight(vec3, (Vec3) vec))
      );
   }

   public static Sequence findCandidateSpotsDefault(InteractionSpotFinder interactionSpotFinder, Vec3 vec, Vec3 vec2, float floatVal, int idx, Object obj) {
      if ((idx & 4) != 0) {
         floatVal = 0.0F;
      }

      return interactionSpotFinder.findCandidateSpots(vec, vec2, floatVal);
   }

   public static final Vec3 offsetPointByAngle(Vec3 vec, float floatVal, double doubleVal, float floatVal2) {
      return vec.add(Vec3.directionFromRotation(0.0F, floatVal + floatVal2).scale(doubleVal));
   }

   public static final Sequence generateRingCandidates(Vec3 vec, float floatVal, double doubleVal) {
      return SequencesKt.map(CollectionsKt.asSequence(SEARCH_YAW_OFFSETS), ((kotlin.jvm.functions.Function1) number -> InteractionSpotFinder.offsetPointByAngle(vec, floatVal, doubleVal, KotlinReflectBridge.unboxFloat(number))));
   }

   public static final Vec3 snapToStandableFloor(Vec3 vec) {
      return PathGeometryHelper.findGroundBelowDefault(PathGeometryHelper.INSTANCE, vec.add(0.0, 1.0, 0.0), 0, 2, null);
   }

   public static final boolean hasEyeLineOfSight(Vec3 vec, Vec3 vec2) {
      return RaycastUtil.raycastBlockDefault(
               RaycastUtil.INSTANCE,
               vec2.add(0.0, (double)MinecraftAccessor.getPlayer().getEyeHeight(), 0.0),
               vec,
               false,
               false,
               false,
               false,
               null,
               124,
               null
            )
            .getType()
         == HitResult.Type.MISS;
   }

   static {
      Double[] doubleVals = new Double[]{2.0, 1.5, 2.5, 3.0};
      SEARCH_RADII = CollectionsKt.listOf(doubleVals);
      Float[] floatVals = new Float[]{0.0F, 30.0F, -30.0F, 60.0F, -60.0F, 90.0F, -90.0F, 135.0F, -135.0F, 180.0F};
      SEARCH_YAW_OFFSETS = CollectionsKt.listOf(floatVals);
   }
}
