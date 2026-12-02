package zip.nebula.client.util.pathfinding.walk;

import java.util.Collection;
import java.util.LinkedHashSet;
import kotlin.collections.CollectionsKt;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.search.PredictiveRoute;

/** Extracted evaluation stage for {@link WalkPathExecutor}. */
final class WalkPathModeEvaluator {
    private WalkPathModeEvaluator() {}

    static void addSpecialModeCandidates(WalkPathExecutor self, boolean enabled, zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator simPlayerState, java.util.LinkedHashSet set, net.minecraft.world.phys.Vec3 vec2, int nextIndex, zip.nebula.client.util.pathfinding.walk.WalkPathParkour parkour2, zip.nebula.client.util.pathfinding.walk.AlternatePositionEntry alternatePositionEntry, java.lang.Integer count, zip.nebula.client.util.pathfinding.walk.WalkPathCandidate candidate2, boolean nextEnabled) {
if (enabled) {
               boolean matched = simPlayerState.isPendingEnabled() || simPlayerState.isInternalEnabled() && simPlayerState.isStateInternal() || simPlayerState.getSecondaryPosition().horizontalDistanceSqr() > 4.0E-4;
               if (self.secondaryNestedState.getStateValue() == WalkPathModels.PrimaryMode.SWIM && (matched || self.secondaryNestedState.getPrimaryStateValue() == WalkPathModels.Mode.TRACK)) {
                  set.add(
                     WalkPathParkour.copyWithDefaults(
                        self.secondaryNestedState,
                        null,
                        0.0F,
                        0,
                        0,
                        null,
                        false,
                        self.secondaryNestedState.isPrimaryEnabled() && simPlayerState.isPrimaryEnabled(),
                        false,
                        0,
                        null,
                        false,
                        0,
                        false,
                        false,
                        false,
                        false,
                        false,
                        false,
                        0,
                        false,
                        0,
                        0,
                        0.0F,
                        0,
                        false,
                        0.0F,
                        67108799,
                        null
                     )
                  );
               }

               if (simPlayerState.isPrimaryEnabled() || simPlayerState.isEnabled()) {
                  set.add(
                     new WalkPathParkour(
                        WalkPathModels.PrimaryMode.SWIM,
                        0.0F,
                        0,
                        0,
                        null,
                        false,
                        true,
                        false,
                        0,
                        null,
                        false,
                        0,
                        false,
                        false,
                        false,
                        false,
                        false,
                        false,
                        0,
                        false,
                        0,
                        0,
                        0.0F,
                        0,
                        false,
                        0.0F,
                        67108798,
                        null
                     )
                  );
               }

               set.add(
                  new WalkPathParkour(
                     WalkPathModels.PrimaryMode.SWIM,
                     0.0F,
                     0,
                     0,
                     null,
                     true,
                     false,
                     false,
                     0,
                     null,
                     false,
                     0,
                     false,
                     false,
                     false,
                     false,
                     false,
                     false,
                     0,
                     false,
                     0,
                     0,
                     0.0F,
                     0,
                     false,
                     0.0F,
                     67108830,
                     null
                  )
               );
               set.add(
                  new WalkPathParkour(
                     WalkPathModels.PrimaryMode.SWIM,
                     0.0F,
                     0,
                     0,
                     null,
                     false,
                     false,
                     false,
                     0,
                     null,
                     false,
                     0,
                     false,
                     false,
                     false,
                     false,
                     false,
                     false,
                     0,
                     false,
                     0,
                     0,
                     0.0F,
                     0,
                     false,
                     0.0F,
                     67108858,
                     null
                  )
               );
               if (matched) {
                  set.add(
                     new WalkPathParkour(WalkPathModels.PrimaryMode.SWIM, WalkPathModels.Mode.COAST)
                  );
                  set.add(
                     new WalkPathParkour(WalkPathModels.PrimaryMode.SWIM, WalkPathModels.Mode.BRAKE)
                  );
               }

               set.add(
                  new WalkPathParkour(WalkPathModels.PrimaryMode.SWIM)
               );
               set.add(
                  new WalkPathParkour(
                     WalkPathModels.PrimaryMode.SWIM,
                     0.0F,
                     vec2.y > simPlayerState.getDistanceAlternate() ? 1 : -1,
                     0,
                     null,
                     false,
                     false,
                     false,
                     0,
                     null,
                     false,
                     0,
                     false,
                     false,
                     false,
                     false,
                     false,
                     false,
                     0,
                     false,
                     0,
                     0,
                     0.0F,
                     0,
                     false,
                     0.0F,
                     67108858,
                     null
                  )
               );
               if (self.secondaryClientClass.isStepUpTransition(nextIndex)) {
                  set.add(
                     new WalkPathParkour(WalkPathModels.PrimaryMode.WALK)
                  );
               }
            } else {
               Collection collection = set;
               WalkPathParkour parkour3;
               if (self.secondaryNestedState.getStateValue() == WalkPathModels.PrimaryMode.SWIM) {
                  parkour3 = new WalkPathParkour(WalkPathModels.PrimaryMode.WALK);
               } else if (simPlayerState.isStatePrimary()) {
                  parkour3 = self.secondaryNestedState;
               } else {
                  parkour3 = parkour2;
                  if (parkour2 == null) {
                     parkour3 = new WalkPathParkour(
                        null,
                        0.0F,
                        0,
                        0,
                        null,
                        false,
                        false,
                        false,
                        0,
                        null,
                        false,
                        0,
                        false,
                        false,
                        false,
                        false,
                        false,
                        false,
                        0,
                        false,
                        0,
                        0,
                        0.0F,
                        0,
                        false,
                        0.0F,
                        67108863,
                        null
                     );
                  }
               }

               collection.add(parkour3);
               set.add(
                  self.directEnabled
                     ? new WalkPathParkour(WalkPathModels.PrimaryMode.WALK)
                     : new WalkPathParkour(
                        null,
                        0.0F,
                        0,
                        0,
                        null,
                        false,
                        false,
                        false,
                        0,
                        null,
                        false,
                        0,
                        false,
                        false,
                        false,
                        false,
                        false,
                        false,
                        0,
                        false,
                        0,
                        0,
                        0.0F,
                        0,
                        false,
                        0.0F,
                        67108863,
                        null
                     )
               );
            }

            if (simPlayerState.isStatePrimary() && !enabled) {
               int index = vec2.y > simPlayerState.getDistanceAlternate() ? 1 : -1;
               if (simPlayerState.isPrimaryEnabled()) {
                  set.add(
                     new WalkPathParkour(
                        WalkPathModels.PrimaryMode.WALK,
                        0.0F,
                        0,
                        0,
                        null,
                        false,
                        true,
                        false,
                        0,
                        null,
                        false,
                        0,
                        false,
                        false,
                        false,
                        false,
                        false,
                        false,
                        0,
                        false,
                        0,
                        0,
                        0.0F,
                        0,
                        false,
                        0.0F,
                        67108798,
                        null
                     )
                  );
               }

               set.add(
                  new WalkPathParkour(
                     WalkPathModels.PrimaryMode.WALK,
                     0.0F,
                     0,
                     0,
                     null,
                     false,
                     false,
                     false,
                     0,
                     null,
                     false,
                     0,
                     false,
                     false,
                     false,
                     false,
                     false,
                     false,
                     0,
                     false,
                     0,
                     0,
                     0.0F,
                     0,
                     false,
                     0.0F,
                     67108858,
                     null
                  )
               );
               set.add(
                  new WalkPathParkour(
                     WalkPathModels.PrimaryMode.WALK,
                     0.0F,
                     index,
                     0,
                     null,
                     false,
                     false,
                     false,
                     0,
                     null,
                     false,
                     0,
                     false,
                     false,
                     false,
                     false,
                     false,
                     false,
                     0,
                     false,
                     0,
                     0,
                     0.0F,
                     0,
                     false,
                     0.0F,
                     67108858,
                     null
                  )
               );
               set.add(
                  new WalkPathParkour(
                     WalkPathModels.PrimaryMode.WALK,
                     0.0F,
                     -index,
                     0,
                     null,
                     false,
                     false,
                     false,
                     0,
                     null,
                     false,
                     0,
                     false,
                     false,
                     false,
                     false,
                     false,
                     false,
                     0,
                     false,
                     0,
                     0,
                     0.0F,
                     0,
                     false,
                     0.0F,
                     67108858,
                     null
                  )
               );
               set.add(
                  new WalkPathParkour(
                     WalkPathModels.PrimaryMode.COAST,
                     0.0F,
                     index,
                     0,
                     null,
                     false,
                     false,
                     false,
                     0,
                     null,
                     false,
                     0,
                     false,
                     false,
                     false,
                     false,
                     false,
                     false,
                     0,
                     false,
                     0,
                     0,
                     0.0F,
                     0,
                     false,
                     0.0F,
                     67108858,
                     null
                  )
               );
               if (!((KeyNode)self.walkConfig.getItems().get(nextIndex)).isLiquid()
                  && vec2.y > simPlayerState.getDistanceAlternate()
                  && nextIndex < CollectionsKt.getLastIndex(self.walkConfig.getItems())
                  && self.secondaryClientClass.waypointAt(nextIndex + 1).y > vec2.y + 0.5) {
                  set.add(
                     new WalkPathParkour(WalkPathModels.PrimaryMode.WALK, index, true)
                  );
                  set.add(
                     new WalkPathParkour(
                        null,
                        0.0F,
                        index,
                        0,
                        null,
                        false,
                        false,
                        false,
                        0,
                        null,
                        false,
                        0,
                        true,
                        false,
                        false,
                        false,
                        false,
                        false,
                        0,
                        false,
                        0,
                        0,
                        0.0F,
                        0,
                        false,
                        0.0F,
                        67104763,
                        null
                     )
                  );
               }
            }

            if (!enabled) {
               if ((simPlayerState.isEnabled() || simPlayerState.isStatePrimary()) && simPlayerState.getSecondaryPosition().horizontalDistanceSqr() >= 4.0E-4) {
                  set.add(
                     new WalkPathParkour(WalkPathModels.PrimaryMode.BRAKE)
                  );
               }

               set.add(
                  new WalkPathParkour(WalkPathModels.PrimaryMode.WALK)
               );
               if (!self.directEnabled && !simPlayerState.isStatePrimary()) {
                  Integer nextCount;
                  if (alternatePositionEntry != null && !alternatePositionEntry.isCachedEnabled()) {
                     nextCount = count;
                     if (count == null) {
                        if (candidate2 == null) {
                           nextCount = alternatePositionEntry.getExtendedCount();
                        } else {
                           nextCount = alternatePositionEntry.getFallbackIndex();
                        }
                     }
                  } else {
                     nextCount = null;
                  }

                  Integer altCount = nextCount;
                  if (altCount != null && altCount <= 6) {
                     set.add(
                        new WalkPathParkour(-22.5F, 3)
                     );
                     set.add(
                        new WalkPathParkour(22.5F, 3)
                     );
                  }
               }

               set.add(
                  new WalkPathParkour(WalkPathModels.PrimaryMode.COAST)
               );
               if (self.isPlayerPhysicsSimulatorInternal(simPlayerState, nextIndex)) {
                  set.add(
                     new WalkPathParkour(
                        null,
                        0.0F,
                        0,
                        0,
                        null,
                        false,
                        false,
                        false,
                        0,
                        null,
                        false,
                        0,
                        false,
                        false,
                        false,
                        false,
                        true,
                        false,
                        0,
                        false,
                        0,
                        0,
                        0.0F,
                        0,
                        false,
                        0.0F,
                        67043327,
                        null
                     )
                  );
                  set.add(
                     new WalkPathParkour(
                        WalkPathModels.PrimaryMode.WALK,
                        0.0F,
                        0,
                        0,
                        null,
                        false,
                        false,
                        false,
                        0,
                        null,
                        false,
                        0,
                        false,
                        false,
                        false,
                        false,
                        true,
                        false,
                        0,
                        false,
                        0,
                        0,
                        0.0F,
                        0,
                        false,
                        0.0F,
                        67043326,
                        null
                     )
                  );
               }

               if (!simPlayerState.isStatePrimary()
                  && !self.directEnabled
                  && self.secondaryClientClass.findUpcomingStepTarget(simPlayerState.getPosition(), nextIndex, PredictiveRoute.COMPANION.estimateMoveSpeed(simPlayerState)) != null) {
                  set.add(
                     new WalkPathParkour(
                        null,
                        0.0F,
                        0,
                        0,
                        null,
                        false,
                        false,
                        false,
                        0,
                        null,
                        false,
                        0,
                        false,
                        true,
                        false,
                        false,
                        false,
                        false,
                        0,
                        false,
                        0,
                        0,
                        0.0F,
                        0,
                        false,
                        0.0F,
                        67100671,
                        null
                     )
                  );
                  set.add(
                     new WalkPathParkour(
                        WalkPathModels.PrimaryMode.WALK,
                        0.0F,
                        0,
                        0,
                        null,
                        false,
                        false,
                        false,
                        0,
                        null,
                        false,
                        0,
                        false,
                        true,
                        false,
                        false,
                        false,
                        false,
                        0,
                        false,
                        0,
                        0,
                        0.0F,
                        0,
                        false,
                        0.0F,
                        67100670,
                        null
                     )
                  );
               }

               if (nextEnabled && simPlayerState.isEnabled() && simPlayerState.isInternalEnabled()) {
                  set.add(
                     new WalkPathParkour(
                        null,
                        0.0F,
                        0,
                        0,
                        null,
                        false,
                        false,
                        false,
                        0,
                        null,
                        false,
                        0,
                        false,
                        false,
                        false,
                        true,
                        false,
                        false,
                        0,
                        false,
                        0,
                        0,
                        0.0F,
                        0,
                        false,
                        0.0F,
                        67076095,
                        null
                     )
                  );
               }
            }
    }
}
