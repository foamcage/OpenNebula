package zip.nebula.client.util.pathfinding.search;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.map.DungeonGridCell;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.room.RestrictedDungeonRooms;
import zip.nebula.client.feature.routes.engine.PathfindingSettingsFeature;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.MouseGcdGrid;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationTimingCalculator;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.aotv.NoTeleportZoneRegistry;
import zip.nebula.client.util.pathfinding.engine.ModeWeights;
import zip.nebula.client.util.pathfinding.engine.PathTimingProfile;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PlayerPostureState;
import zip.nebula.client.util.pathfinding.engine.SmoothRules;
import zip.nebula.client.util.pathfinding.flight.FlightRouteController;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.walk.WalkCosts;
public final class PathPlanner {
   public static final PathPlanner INSTANCE = new PathPlanner();
   public static final PathPlan NOT_READY_PLAN = new PathPlan(PathSearchStatus.NOT_READY, -1.0F, 0, CollectionsKt.emptyList());

   public final boolean usesGridAlignment(PathPlanner.Target target) {
      return target.getModes().isWalkOnly() && target.getStages().isEmpty();
   }

   public final PlanRequest buildRequest(PathPlanner.Target target, PathfindingEngine.Settings settings, PathSearchDiagnostics.PrimaryPositionEntry primaryPositionEntry, Vec3 vec) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      Pair pair;
      if (this.usesGridAlignment(target)) {
         PathSearchDiagnostics.PrimaryPositionEntry primaryPositionEntry2 = primaryPositionEntry;
         if (primaryPositionEntry == null) {
            primaryPositionEntry2 = vec != null
               ? PathSearchDiagnostics.INSTANCE.resolvePosition(vec, target.getGoal())
               : PathSearchDiagnostics.INSTANCE.resolvePosition(target.getGoal());
         }

         PathSearchDiagnostics.PrimaryPositionEntry primaryPositionEntry3 = primaryPositionEntry2;
         pair = TuplesKt.to(primaryPositionEntry3.getPosition(), primaryPositionEntry3.getSecondaryPosition());
      } else {
         Vec3 vec2 = vec;
         if (vec == null) {
            vec2 = player.position();
         }

         pair = TuplesKt.to(vec2, target.getGoal());
      }

      Pair pair2 = pair;
      Vec3 vec3 = (Vec3)pair2.component1();
      Vec3 vec4 = (Vec3)pair2.component2();
      WalkCosts walkCosts = PathfindingSettingsFeature.INSTANCE.resolvePhysicsProfile(settings.hasSettings());
      PathTravelModes modes = target.getModes();
      boolean flag = vec == null && this.shouldStartFlying(player, target.getModes());
      float radius = target.getRadius();
      List stages = target.getStages();
      PathTimingProfile pathTimingProfile = this.buildMotionProfile(player, settings, walkCosts.getSprintSpeed());
      ModeWeights weights = settings.getWeights();
      Double etherwarpRange = RaycastUtil.INSTANCE.getEtherwarpRange();
      double value = etherwarpRange != null ? etherwarpRange : 61.0;
      boolean isActive = settings.getEtherwarp().isActive();
      List list = CollectionsKt.plus(target.getNoTeleport(), NoTeleportZoneRegistry.INSTANCE.getItems());
      List list2 = CollectionsKt.plus(
         CollectionsKt.plus(settings.getBlacklistedAreas(), SpatialRegion.FACTORY.getIslandExclusionRegions()), SpatialRegion.FACTORY.getActiveExclusionRegions()
      );
      float amount = target.getModes().isFly() ? (float)FlightRouteController.COMPANION.resolveDistanceAlt(player) : 1.75F;
      int teleportDistance = this.getTeleportDistance();
      MouseGcdGrid mouseGcdGrid = MouseGcdGrid.Companion.forRotationDefault(MouseGcdGrid.COMPANION, null, 1, null);
      boolean pathSmoothing = PathfindingSettingsFeature.INSTANCE.getPathSmoothing();
      SmoothRules smoothRules = PathSearchDiagnostics.INSTANCE.findTarget();
      SearchBudget searchBudget = this.buildSearchBudget(settings);
      PlanRequest planRequest = new PlanRequest(vec3, vec4, modes, flag, radius, stages, pathTimingProfile, weights, walkCosts, value, 1.27, isActive, teleportDistance, mouseGcdGrid, pathSmoothing, smoothRules, amount, list, list2, searchBudget);
      return target.getStages().isEmpty()
         ? planRequest
         : PlanRequest.copyWithDefaults(
            planRequest,
            null,
            null,
            null,
            false,
            0.0F,
            null,
            null,
            null,
            null,
            0.0,
            0.0,
            false,
            12,
            0,
            0.0,
            null,
            false,
            null,
            0.0,
            0,
            null,
            0.0F,
            null,
            null,
            null,
            33550335,
            null
         );
   }

   public static PlanRequest buildRequestDefault(
      PathPlanner pathPlanner, PathPlanner.Target target, PathfindingEngine.Settings settings, PathSearchDiagnostics.PrimaryPositionEntry primaryPositionEntry, Vec3 vec, int idx, Object obj
   ) {
      if ((idx & 4) != 0) {
         primaryPositionEntry = null;
      }

      if ((idx & 8) != 0) {
         vec = null;
      }

      return pathPlanner.buildRequest(target, settings, primaryPositionEntry, vec);
   }

   public final SearchBudget buildSearchBudget(PathfindingEngine.Settings settings) {
      return new SearchBudget((int)RangesKt.coerceIn(KotlinStdlib.durationInWholeMillis(settings.getLastTimestamp()), 1L, 2147483647L));
   }

   public final Vec3 resolveEffectiveGoal(PathPlanner.Target target) {
      return this.usesGridAlignment(target) ? (Vec3)PathGeometryHelper.INSTANCE.snapToWalkableSurface(target.getGoal()).getFirst() : target.getGoal();
   }

   private PathTimingProfile buildMotionProfile(LocalPlayer player, PathfindingEngine.Settings settings, float floatVal) {
      RotationTimingCalculator.StateData stateData = RotationTimingCalculator.INSTANCE.resolveDistance(settings.getAotv().getRotationDurationModifier());
      RotationTimingCalculator.StateData stateData2 = RotationTimingCalculator.INSTANCE.resolveDistance(settings.getEtherwarp().getThreshold());
      return new PathTimingProfile(RangesKt.coerceIn(floatVal, 0.05F, 5.0F), RangesKt.coerceIn((float)(21.78 * (double)player.getAbilities().getFlyingSpeed()), 0.05F, 5.0F), RotationTimingCalculator.INSTANCE.getFactor(), RotationTimingCalculator.INSTANCE.computeFactor(settings.getAotv().getDelayMillis()), stateData.getPrimaryFactor(), stateData.getFactor(), stateData2.getFactor(), stateData2.getPrimaryFactor());
   }

   public final int getTeleportDistance() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return 8;
      } else {
         LocalPlayer player2 = player;
         String[] strs = new String[]{"ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END"};
         Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
         if (intVal != null) {
            int idx = intVal;
            return SkyBlockItemUtils.findCount(player2.getInventory().getItem(idx));
         } else {
            return 8;
         }
      }
   }

   public final boolean isPlayerSupported(LocalPlayer player) {
      return player.onGround() || player.isInWater() || player.getAbilities().flying;
   }

   private boolean shouldStartFlying(LocalPlayer player, PathTravelModes pathTravelModes) {
      return player.getAbilities().flying || pathTravelModes.isFly() && player.getAbilities().mayfly && !this.isPlayerSupported(player);
   }

   public final PlayerPostureState resolveStartStance(LocalPlayer player, PathTravelModes pathTravelModes) {
      return this.shouldStartFlying(player, pathTravelModes) ? PlayerPostureState.FLYING : PlayerPostureState.STANDING;
   }

   public final List getDungeonNoTeleportZones() {
      if (!DungeonBossPhaseTracker.INSTANCE.isActive()) {
         return CollectionsKt.emptyList();
      } else {
         DungeonGridCell[] clientInterfaceArray = DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray();
         DungeonGridCell[] dungeonGridCells = clientInterfaceArray;
         Collection list = new ArrayList();
         int idx = 0;

         for (int i = clientInterfaceArray.length; idx < i; idx++) {
            DungeonGridCell dungeonGridCell = dungeonGridCells[idx];
            if (dungeonGridCell instanceof DungeonRoom) {
               list.add(dungeonGridCell);
            }
         }

         Iterable iterable = (List)list;
         list = new ArrayList();

         for (Object item : iterable) {
            DungeonRoom dungeonRoom = (DungeonRoom)item;
            if (RestrictedDungeonRooms.INSTANCE.isRestrictedRoom(dungeonRoom.getData())) {
               list.add(item);
            }
         }

         Iterable iterable2 = (List)list;
         list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

         for (Object item2 : iterable2) {
            DungeonRoom dungeonRoom2 = (DungeonRoom)item2;
            list.add(
               new AABB(
                  (double)dungeonRoom2.getGridX() - 15.0,
                  -64.0,
                  (double)dungeonRoom2.getGridZ() - 15.0,
                  (double)dungeonRoom2.getGridX() + 16.0,
                  320.0,
                  (double)dungeonRoom2.getGridZ() + 16.0
               )
            );
         }

         return (List)list;
      }
   }

   public final String describeRequest(PlanRequest planRequest) {
      String str;
      label13: {
         MouseGcdGrid grid = planRequest.getGrid();
         if (grid != null) {
            MouseGcdGrid mouseGcdGrid = grid;
            double sensitivityFactor = mouseGcdGrid.getSensitivityFactor();
            Rotation originRotation = mouseGcdGrid.getOriginRotation();
            str = "anchor " + originRotation + ", sensitivity " + sensitivityFactor;
            if ("anchor " + originRotation + ", sensitivity " + sensitivityFactor != null) {
               break label13;
            }
         }

         str = "free";
      }

      String text = str;
      return PlanRequest.copyWithDefaults(
            planRequest,
            null,
            null,
            null,
            false,
            0.0F,
            null,
            null,
            null,
            null,
            0.0,
            0.0,
            false,
            0,
            0,
            0.0,
            null,
            false,
            null,
            0.0,
            0,
            null,
            0.0F,
            null,
            null,
            null,
            33521663,
            null
         )
         + " with grid "
         + text;
   }

   public final PathPlan computePlan(PlanRequest planRequest) {
      Pair pair = NativePathfinderBridge.INSTANCE.computeHybridPlan(planRequest);
      int idx = ((Number)pair.component1()).intValue();
      PathPlan pathPlan = (PathPlan)pair.component2();
      NativePathfinderBridge.INSTANCE.releasePlan(idx);
      return pathPlan;
   }

   public final PathPlan getNOT_READY_PLAN() {
      return NOT_READY_PLAN;
   }

   public static final class Target {
      public final Vec3 goal;
      public final PathTravelModes modes;
      public final float radius;
      public final List stages;
      public final List noTeleport;
      public static final int COMPOSE_STABILITY = 8;

      public static PathPlanner.Target copyWithDefaults(
         PathPlanner.Target target, Vec3 vec, PathTravelModes pathTravelModes, float floatVal, List list, List list2, int idx, Object obj
      ) {
         if ((idx & 1) != 0) {
            vec = target.goal;
         }

         if ((idx & 2) != 0) {
            pathTravelModes = target.modes;
         }

         if ((idx & 4) != 0) {
            floatVal = target.radius;
         }

         if ((idx & 8) != 0) {
            list = target.stages;
         }

         if ((idx & 16) != 0) {
            list2 = target.noTeleport;
         }

         return target.copy(vec, pathTravelModes, floatVal, list, list2);
      }

      public final List getStages() {
         return this.stages;
      }

      public final PathPlanner.Target copy(Vec3 vec, PathTravelModes pathTravelModes, float floatVal, List list, List list2) {
         return new PathPlanner.Target(vec, pathTravelModes, floatVal, list, list2);
      }

      public final List getNoTeleport() {
         return this.noTeleport;
      }

      public Target(Vec3 goal2, PathTravelModes modes2, float radius2, List stages2, List noTeleport2) {
         this.goal = goal2;
         this.modes = modes2;
         this.radius = radius2;
         this.stages = stages2;
         this.noTeleport = noTeleport2;
      }

      public Target(Vec3 vec, PathTravelModes pathTravelModes, float floatVal, List list, List list2, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 4) != 0) {
            floatVal = 0.0F;
         }

         if ((idx & 8) != 0) {
            list = CollectionsKt.emptyList();
         }

         if ((idx & 16) != 0) {
            list2 = CollectionsKt.emptyList();
         }

         this(vec, pathTravelModes, floatVal, list, list2);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PathPlanner.Target)) {
            return false;
         } else {
            PathPlanner.Target target = (PathPlanner.Target)other;
            if (!Objects.equals(this.goal, target.goal)) {
               return false;
            } else if (!Objects.equals(this.modes, target.modes)) {
               return false;
            } else if (Float.compare(this.radius, target.radius) != 0) {
               return false;
            } else {
               return (Objects.equals(this.stages, target.stages)) && (Objects.equals(this.noTeleport, target.noTeleport));
            }
         }
      }

      @Override
      public String toString() {
         List noTeleport2 = this.noTeleport;
         List stages2 = this.stages;
         float radius2 = this.radius;
         PathTravelModes modes2 = this.modes;
         Vec3 goal2 = this.goal;
         return "Target(goal=" + goal2 + ", modes=" + modes2 + ", radius=" + radius2 + ", stages=" + stages2 + ", noTeleport=" + noTeleport2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.goal.hashCode();
         idx = idx * 31 + this.modes.hashCode();
         idx = idx * 31 + Float.hashCode(this.radius);
         idx = idx * 31 + this.stages.hashCode();
         return idx * 31 + this.noTeleport.hashCode();
      }

      public final Vec3 getGoal() {
         return this.goal;
      }

      public final PathTravelModes getModes() {
         return this.modes;
      }

      public final float getRadius() {
         return this.radius;
      }
   
      public Target(Vec3 vec, PathTravelModes pathTravelModes, float floatVal) {
         this(vec, pathTravelModes, floatVal, (java.util.List) null, (java.util.List) null, 24, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
