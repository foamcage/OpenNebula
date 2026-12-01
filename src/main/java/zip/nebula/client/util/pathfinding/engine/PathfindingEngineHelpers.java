package zip.nebula.client.util.pathfinding.engine;

import zip.nebula.client.util.pathfinding.settings.WarpSettings;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.jvm.internal.Ref.DoubleRef;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteSegmentProvider;
import zip.nebula.client.feature.routes.waypoint.EtherwarpPlanResult;
import zip.nebula.client.feature.routes.waypoint.EtherwarpTarget;
import zip.nebula.client.feature.routes.engine.PathfindingSettingsFeature;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.pathfinding.aotv.AotvChainExecutor;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpPathConfig;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpTeleport;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpWaypoint;
import zip.nebula.client.util.pathfinding.etherwarp.ZeroPingEtherwarpExecutor;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.physics.MovementPathExecutor;
import zip.nebula.client.util.pathfinding.search.EntityFollowGoal;
import zip.nebula.client.util.pathfinding.search.PathPlan;
import zip.nebula.client.util.pathfinding.search.PathPlanExecutor;
import zip.nebula.client.util.pathfinding.search.PathPlanner;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.pathfinding.search.PathSearchDiagnostics;
import zip.nebula.client.util.pathfinding.search.PathSearchExecutor;
import zip.nebula.client.util.pathfinding.search.PathSearchStatus;
import zip.nebula.client.util.pathfinding.search.PlanRequest;
import zip.nebula.client.util.pathfinding.search.SearchBudget;
import zip.nebula.client.util.pathfinding.walk.WalkPath;

/** Extracted helper routines for {@link PathfindingEngine}. */
final class PathfindingEngineHelpers {
    private PathfindingEngineHelpers() {}

    static Vec3 getPosition(PathfindingEngine self) {
      PathResult walkRoute = self.getWalkRoute();
      if (walkRoute != null) {
         List keynodes = walkRoute.getKeynodes();
         if (keynodes != null) {
            KeyNode orNull = (KeyNode)CollectionsKt.getOrNull(keynodes, self.getPathfindingEngineNow());
            if (orNull != null) {
               return orNull.createPosition();
            }
         }
      }

      return null;
   }

    static void onStart(PathfindingEngine self, ClientTickEvent.Start start) {
      SpatialTarget spatialTarget = PathfindingEngine.pathOptions;
      if (spatialTarget instanceof EntityFollowGoal) {
         EntityFollowGoal entityFollowGoal = (spatialTarget instanceof EntityFollowGoal ? (EntityFollowGoal)spatialTarget : null);
         if (self.hasPathfindingEngine()) {
            Vec3 targetPosition2 = entityFollowGoal.getTargetPosition();
            if (!(targetPosition2.distanceTo(PathfindingEngine.targetPosition) <= 1.0)) {
               PathfindingEngine.targetPosition = targetPosition2;
               PathPlanExecutor.INSTANCE.setPosition(targetPosition2);
            }
         }
      }
   }

    static void handleWarpSettings(int idx, WarpSettings warpSettings2) {
      if (idx == PathfindingEngine.counter) {
         PathfindingEngine.warpSettings = null;
         if (warpSettings2.isCurrentActive()) {
            MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, true, null, 95, null);
         }

         Runnable callback = warpSettings2.getCallback();
         if (callback != null) {
            callback.run();
         }
      }
   }

    static PathfindingEngine.PrefetchedTrip resolvePrefetchedTrip(PathfindingEngine pathfindingEngine, Vec3 vec, SpatialTarget spatialTarget, PathTravelModes pathTravelModes, PathfindingEngine.Settings settings2, int idx, Object obj) {
      if ((idx & 4) != 0) {
         pathTravelModes = new PathTravelModes(false, false, false, false, false, false, 63, null);
      }

      if ((idx & 8) != 0) {
         settings2 = new PathfindingEngine.Settings(null, null, null, 0.0, null, null, 0.0, false, 0L, null, null, null, null, null, null, null, false, 131071, null);
      }

      return pathfindingEngine.resolvePrefetchedTrip(vec, spatialTarget, pathTravelModes, settings2);
   }

    static void handlePathfindingEngineExtra(PathfindingEngine pathfindingEngine, SpatialTarget spatialTarget, MacroTravelSettings macroTravelSettings, PathfindingEngine.Settings settings2, PathfindingEngine.PrefetchedTrip prefetchedTrip, int idx, Object obj) {
      if ((idx & 4) != 0) {
         settings2 = new PathfindingEngine.Settings(null, null, null, 0.0, null, null, 0.0, false, 0L, null, null, null, null, null, null, null, false, 131071, null);
      }

      if ((idx & 8) != 0) {
         prefetchedTrip = null;
      }

      pathfindingEngine.handlePathOptionsAlt(spatialTarget, macroTravelSettings, settings2, prefetchedTrip);
   }

    static void onReceive(PathfindingEngine self, ChatEvent.Receive receive) {
      String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
      if (!str.contains(":")
         && StringsKt.startsWith(str, "Not enough Soulflow", true)
         && !PathfindingEngine.ACTIVE) {
         PathfindingEngine.ACTIVE = true;
         NebulaChatLogger.processText("Not enough Soulflow, travelling without etherwarps until a macro restarts.");
         DesktopNotificationService.INSTANCE.processText("Pathfinding", "Not enough Soulflow, travelling without etherwarps until a macro restarts.");
         PathPlanExecutor.INSTANCE.updatePlanExecutorNext();
      }
   }

    static boolean hasPathfindingEngineSafe(PathfindingEngine self) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      boolean flag;
      if (player != null) {
         LocalPlayer player2 = player;
         flag = player2.getAbilities().mayfly && !player2.isSpectator() && !player2.noPhysics;
      } else {
         flag = false;
      }

      return flag;
   }

    static void handlePathfindingEngine(PathfindingEngine pathfindingEngine, SpatialTarget spatialTarget, PathTravelModes pathTravelModes, PathfindingEngine.Settings settings2, int idx, Object obj) {
      if ((idx & 2) != 0) {
         pathTravelModes = new PathTravelModes(false, false, false, false, false, false, 63, null);
      }

      if ((idx & 4) != 0) {
         settings2 = new PathfindingEngine.Settings(null, null, null, 0.0, null, null, 0.0, false, 0L, null, null, null, null, null, null, null, false, 131071, null);
      }

      pathfindingEngine.handlePathOptionsAlt(spatialTarget, pathTravelModes, settings2);
   }

    static PathTravelModes resolveTravelModesNow(PathfindingEngine self, PathTravelModes pathTravelModes) {
      PathTravelModes pathTravelModes2;
      if (PathfindingEngine.ACTIVE && (pathTravelModes.isEtherwarp() || pathTravelModes.isWarpAtEnd())) {
         boolean flag = pathTravelModes.isWalk() || !pathTravelModes.isFly() && !pathTravelModes.isAotv();
         pathTravelModes2 = PathTravelModes.copyWithDefaults(pathTravelModes, flag, false, false, false, false, false, 26, null);
      } else {
         pathTravelModes2 = pathTravelModes;
      }

      return pathTravelModes2;
   }

    static void handlePathfindingEngine(PathfindingEngine self, int idx) {
      if (idx == PathfindingEngine.counter) {
         PathfindingEngine.pathOptions = null;
         Runnable callback = PathfindingEngine.settings.getCallback();
         if (callback != null) {
            callback.run();
         }
      }
   }

    static void handlePathfindingEngine(PathfindingEngine pathfindingEngine, DungeonRouteSegmentProvider dungeonRouteSegmentProvider, EtherwarpPathConfig etherwarpPathConfig, WarpSettings warpSettings2, DungeonRouteSegmentProvider dungeonRouteSegmentProvider2, int idx, Object obj) {
      if ((idx & 8) != 0) {
         dungeonRouteSegmentProvider2 = null;
      }

      pathfindingEngine.handleComponent(dungeonRouteSegmentProvider, etherwarpPathConfig, warpSettings2, dungeonRouteSegmentProvider2);
   }

    static void handleTextNow(PathfindingEngine self, int idx, String str) {
      if (idx == PathfindingEngine.counter) {
         PathfindingEngine.pathOptions = null;
         Function1 handlerCallback = PathfindingEngine.settings.getHandlerCallback();
         if (handlerCallback != null) {
            handlerCallback.invoke(str);
         }
      }
   }

    static PathfindingEngine.PrefetchedTrip resolvePrefetchedTrip(PathfindingEngine self, Vec3 vec, SpatialTarget spatialTarget, PathTravelModes pathTravelModes, PathfindingEngine.Settings settings2) {
      if (self.formatNoPlayer(pathTravelModes) != null) {
         return null;
      } else {
         Vec3 targetPosition2 = spatialTarget.getTargetPosition();
         return new PathfindingEngine.PrefetchedTrip(vec, targetPosition2, self.resolveTravelModes(pathTravelModes, targetPosition2, vec), self.resolveSettings(settings2), settings2);
      }
   }

    static PathTravelModes resolveTravelModes(PathfindingEngine self, PathTravelModes pathTravelModes) {
      boolean flag = pathTravelModes.isFly() && self.hasPathfindingEngineSafe();
      boolean matched = pathTravelModes.isEtherwarp() && self.hasPathfindingEngineDirect();
      boolean matched2 = pathTravelModes.isWarpAtEnd() && self.hasPathfindingEngineDirect();
      boolean matched3 = pathTravelModes.isAotv() && self.hasPathfindingEngineNow();
      return self.resolveTravelModesNow(PathTravelModes.copyWithDefaults(pathTravelModes, false, flag, matched, matched3, false, matched2, 17, null));
   }

    static PathTravelModes resolveTravelModes(PathfindingEngine pathfindingEngine, PathTravelModes pathTravelModes, Vec3 vec, Vec3 vec2, int idx, Object obj) {
      if ((idx & 4) != 0) {
         vec2 = null;
      }

      return pathfindingEngine.resolveTravelModes(pathTravelModes, vec, vec2);
   }

    static void setPathfindingEngine(PathfindingEngine self, long longVal) {
      PathfindingEngine.lastTimestamp = KotlinReflectBridge.Duration_isPositive_impl(longVal)
         ? System.currentTimeMillis() + KotlinStdlib.durationInWholeMillis(longVal)
         : 0L;
      PathfinderSessionLogger.INSTANCE.applyText("Movement held for " + KotlinStdlib.durationInWholeMillis(longVal) + "ms");
   }

    static void updatePathfindingEngine(PathfindingEngine self) {
      PathfindingEngine.pathOptions = null;
      PathfindingEngine.warpSettings = null;
      int idx = PathfindingEngine.counter++;
      PathPlanExecutor.INSTANCE.updatePlanExecutorInternal();
   }

    static void updatePathfindingEngineNow(PathfindingEngine self) {
      PathfindingEngine.pathOptions = null;
      PathfindingEngine.warpSettings = null;
      int idx = PathfindingEngine.counter++;
      PathPlanExecutor.INSTANCE.stopIfRunning();
   }
}
