package zip.nebula.client.util.pathfinding.engine;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.pathfinding.settings.WarpSettings;
import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.EtherwarpSettings;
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
public final class PathfindingEngine {
   public static final PathfindingEngine INSTANCE;
   public static boolean ACTIVE;
   public static final PathTravelModes travelModes;
   public static SpatialTarget pathOptions;
   public static PathTravelModes activeTravelModes;
   public static PathfindingEngine.Settings settings;
   public static Vec3 targetPosition;
   public static int counter;
   public static WarpSettings warpSettings;
   public static volatile long lastTimestamp;
   public static volatile long activeLastTimestamp;
   public static EtherwarpPlanResult component;
   public static boolean active;


   String formatNoPlayer(PathTravelModes pathTravelModes) {
        return PathfindingEngineTasks.formatNoPlayer(this, pathTravelModes);
    }

   public static final void handleWarpSettings(int idx, WarpSettings warpSettings2) {
        PathfindingEngineHelpers.handleWarpSettings(idx, warpSettings2);
    }

   public final WarpSettings getWarpSettings() {
      return warpSettings;
   }

   float resolveSettings(PathfindingEngine.Settings settings2) {
      return (float)(settings2.getFly().isHover() ? Math.max(settings2.getThreshold(), 1.0) : settings2.getThreshold());
   }

   public final void setPathfindingEngine(long longVal) {
        PathfindingEngineHelpers.setPathfindingEngine(this, longVal);
    }

   PathTravelModes resolveTravelModes(PathTravelModes pathTravelModes, Vec3 vec, Vec3 vec2) {
        return PathfindingEngineTasks.resolveTravelModes(this, pathTravelModes, vec, vec2);
    }

   PathfindingEngine.Settings resolveSettings() {
        return PathfindingEngineTasks.resolveSettings(this);
    }

   public final boolean hasPathfindingEngine() {
      return (pathOptions != null || warpSettings != null) && PathPlanExecutor.INSTANCE.isRunning();
   }

   public final void handlePathOptions(SpatialTarget spatialTarget, MacroTravelSettings macroTravelSettings, PathfindingEngine.Settings settings2) {
      this.handlePathOptionsAlt(spatialTarget, macroTravelSettings.createTarget(), macroTravelSettings.resolveTarget(settings2));
   }

   public final PathTravelModes resolveTravelModes(PathTravelModes pathTravelModes) {
        return PathfindingEngineHelpers.resolveTravelModes(this, pathTravelModes);
    }

   void handlePathfindingEngine(int idx) {
        PathfindingEngineHelpers.handlePathfindingEngine(this, idx);
    }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
        PathfindingEngineHelpers.onReceive(this, receive);
    }

   public final boolean shouldPathfindingEngineNow() {
      String[] strs = new String[]{"ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END"};
      return SkyBlockMenuHelper.INSTANCE.resolveCount(strs) != null;
   }

   public final Vec3 getPosition() {
        return PathfindingEngineHelpers.getPosition(this);
    }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
        PathfindingEngineHelpers.onStart(this, start);
    }

   public static final Unit dispatchHandlerCallback(Function1 callback, Function1 callback2, Vec3 vec, DoubleRef doubleRef, PathPlan pathPlan) {
        return PathfindingEngineTasks.dispatchHandlerCallback(callback, callback2, vec, doubleRef, pathPlan);
    }

   public final boolean shouldPathfindingEngineSafe() {
      return MovementPathExecutor.INSTANCE.hasPathExecutorNow();
   }

   boolean hasPathfindingEngineNow() {
      return MinecraftAccessor.getPlayer() != null && this.shouldPathfindingEngineNow();
   }

   public static final String formatText(PlanRequest planRequest) {
      return PathPlanner.INSTANCE.describeRequest(planRequest);
   }

   public final WalkPath resolveWalkPath(Vec3 vec, List list, float floatVal, int idx, boolean flag, boolean flag2) {
      return PathSearchDiagnostics.INSTANCE.resolvePosition(vec, list, floatVal, idx, flag, flag2);
   }

   public static final void handlePathfindingEngineNow(int idx) {
      INSTANCE.handlePathfindingEngine(idx);
   }

   public final void handlePathOptionsAlt(SpatialTarget spatialTarget, PathTravelModes pathTravelModes, PathfindingEngine.Settings settings2) {
        PathfindingEngineTasks.handlePathOptionsAlt(this, spatialTarget, pathTravelModes, settings2);
    }

   public static PathfindingEngine.PrefetchedTrip resolvePrefetchedTrip(
      PathfindingEngine pathfindingEngine, Vec3 vec, SpatialTarget spatialTarget, PathTravelModes pathTravelModes, PathfindingEngine.Settings settings2, int idx, Object obj
   ) {
        return PathfindingEngineHelpers.resolvePrefetchedTrip(pathfindingEngine, vec, spatialTarget, pathTravelModes, settings2, idx, obj);
    }

   public final boolean shouldPathfindingEngineDirect() {
      return MovementPathExecutor.INSTANCE.hasPathExecutor();
   }

   public static void handlePathfindingEngine(
      PathfindingEngine pathfindingEngine, DungeonRouteSegmentProvider dungeonRouteSegmentProvider, EtherwarpPathConfig etherwarpPathConfig, WarpSettings warpSettings2, DungeonRouteSegmentProvider dungeonRouteSegmentProvider2, int idx, Object obj
   ) {
        PathfindingEngineHelpers.handlePathfindingEngine(pathfindingEngine, dungeonRouteSegmentProvider, etherwarpPathConfig, warpSettings2, dungeonRouteSegmentProvider2, idx, obj);
    }

   public final PathfindingEngine.PrefetchedTrip resolvePrefetchedTrip(Vec3 vec, SpatialTarget spatialTarget, PathTravelModes pathTravelModes, PathfindingEngine.Settings settings2) {
        return PathfindingEngineHelpers.resolvePrefetchedTrip(this, vec, spatialTarget, pathTravelModes, settings2);
    }

   public final void setPathfindingEngineNow(long longVal) {
      activeLastTimestamp = System.currentTimeMillis() + KotlinStdlib.durationInWholeMillis(longVal);
      PathfinderSessionLogger.INSTANCE.applyText("Movement locked for " + KotlinStdlib.durationInWholeMillis(longVal) + "ms");
   }

   public final int getPathfindingEngine() {
      return MovementPathExecutor.INSTANCE.getPathExecutor();
   }

   public final PathResult getWalkRoute() {
      return MovementPathExecutor.INSTANCE.getWalkRoute();
   }

   public static void handlePathfindingEngineAlt(
      PathfindingEngine pathfindingEngine, SpatialTarget spatialTarget, PathTravelModes pathTravelModes, PathfindingEngine.Settings settings2, PathfindingEngine.PrefetchedTrip prefetchedTrip, int idx, Object obj
   ) {
        PathfindingEngineTasks.handlePathfindingEngineAlt(pathfindingEngine, spatialTarget, pathTravelModes, settings2, prefetchedTrip, idx, obj);
    }

   public final PathResult resolveWalkRoute(Vec3 vec, Vec3 vec2, long longVal, Vec3 vec3, Vec3 vec4, boolean flag, boolean flag2) {
      return PathSearchDiagnostics.INSTANCE.findPosition(vec, vec2, longVal, vec3, vec4, flag, flag2);
   }

   public final boolean hasPathfindingEngineSafe() {
        return PathfindingEngineHelpers.hasPathfindingEngineSafe(this);
    }

   public final boolean canPosition(Vec3 vec, Vec3 vec2, int idx, float floatVal, boolean flag) {
      return PathSearchDiagnostics.INSTANCE.isPosition(vec, vec2, idx, floatVal, flag);
   }

   public final boolean shouldPathfindingEngineFast() {
      return EtherwarpExecutorTask.INSTANCE.isRunning() || ZeroPingEtherwarpExecutor.INSTANCE.isRunning() || AotvChainExecutor.INSTANCE.isRunning();
   }

   public final void updatePathfindingEngine() {
        PathfindingEngineHelpers.updatePathfindingEngine(this);
    }

   public final boolean shouldPathfindingEngineCached() {
      return System.currentTimeMillis() < lastTimestamp;
   }

   public final boolean hasPathfindingEngineDirect() {
      return MinecraftAccessor.getPlayer() != null && RaycastUtil.INSTANCE.getEtherwarpRange() != null;
   }

   public static final Unit handleText(int idx, String str) {
      INSTANCE.handleTextNow(idx, str);
      return Unit.INSTANCE;
   }

   public static final PathPlan resolvePlan(PlanRequest planRequest, DoubleRef doubleRef, int idx) {
        return PathfindingEngineTasks.resolvePlan(planRequest, doubleRef, idx);
    }

   public static boolean canPathfindingEngine(PathfindingEngine pathfindingEngine, Vec3 vec, Vec3 vec2, int idx, float floatVal, boolean flag, int index, Object obj) {
        return PathfindingEngineTasks.canPathfindingEngine(pathfindingEngine, vec, vec2, idx, floatVal, flag, index, obj);
    }

   void handleWarpSettings(WarpSettings warpSettings2, EtherwarpPlanResult etherwarpPlanResult, EtherwarpPlanResult etherwarpPlanResult2, String str) {
        PathfindingEngineTasks.handleWarpSettings(this, warpSettings2, etherwarpPlanResult, etherwarpPlanResult2, str);
    }

   public final void handlePathOptions(SpatialTarget spatialTarget, PathTravelModes pathTravelModes, PathfindingEngine.Settings settings2, PathfindingEngine.PrefetchedTrip prefetchedTrip) {
        PathfindingEngineTasks.handlePathOptions(this, spatialTarget, pathTravelModes, settings2, prefetchedTrip);
    }

   public final void updatePathfindingEngineNow() {
        PathfindingEngineHelpers.updatePathfindingEngineNow(this);
    }

   public final void setPathfindingEngineSafe(long longVal) {
      MovementPathExecutor.INSTANCE.setPathExecutor(longVal);
   }

   static {
      if (isActive()) {
         setActive(true);
      }

      INSTANCE = new PathfindingEngine();
      travelModes = new PathTravelModes(false, true);
      activeTravelModes = new PathTravelModes(false, false, false, false, false, false, 63, null);
      settings = new PathfindingEngine.Settings(null, null, null, 0.0, null, null, 0.0, false, 0L, null, null, null, null, null, null, null, false, 131071, null);
      targetPosition = Vec3.ZERO;
   }

   public static final Unit handleBooleanRef(BooleanRef booleanRef, DungeonRouteSegmentProvider dungeonRouteSegmentProvider, EtherwarpPlanResult etherwarpPlanResult, WarpSettings warpSettings2, PathPlan pathPlan) {
        return PathfindingEngineTasks.handleBooleanRef(booleanRef, dungeonRouteSegmentProvider, etherwarpPlanResult, warpSettings2, pathPlan);
    }

   public final void dispatchNoPlayer(SpatialTarget spatialTarget, PathTravelModes pathTravelModes, PathfindingEngine.Settings settings2, Function1 callback, Function1 callback2) {
        PathfindingEngineTasks.dispatchNoPlayer(this, spatialTarget, pathTravelModes, settings2, callback, callback2);
    }

   Vec3 resolvePosition(List list) {
        return PathfindingEngineTasks.resolvePosition(this, list);
    }

   public static PathTravelModes resolveTravelModes(PathfindingEngine pathfindingEngine, PathTravelModes pathTravelModes, Vec3 vec, Vec3 vec2, int idx, Object obj) {
        return PathfindingEngineHelpers.resolveTravelModes(pathfindingEngine, pathTravelModes, vec, vec2, idx, obj);
    }

   public final int getPathfindingEngineNow() {
      return MovementPathExecutor.INSTANCE.getPathExecutorNow();
   }

   public final PathfindingEngine.PrefetchedTrip resolvePrefetchedTripAlt(Vec3 vec, SpatialTarget spatialTarget, MacroTravelSettings macroTravelSettings, PathfindingEngine.Settings settings2) {
      return this.resolvePrefetchedTrip(vec, spatialTarget, macroTravelSettings.createTarget(), macroTravelSettings.resolveTarget(settings2));
   }

   public static void setActive(boolean flag) {
      active = flag;
   }

   EtherwarpPlanResult resolveComponent(PathPlan pathPlan) {
        return PathfindingEngineTasks.resolveComponent(this, pathPlan);
    }

   public final boolean hasPathfindingEngineFast() {
      return warpSettings != null && PathPlanExecutor.INSTANCE.isRunning();
   }

   public static void handlePathfindingEngineExtra(
      PathfindingEngine pathfindingEngine, SpatialTarget spatialTarget, MacroTravelSettings macroTravelSettings, PathfindingEngine.Settings settings2, PathfindingEngine.PrefetchedTrip prefetchedTrip, int idx, Object obj
   ) {
        PathfindingEngineHelpers.handlePathfindingEngineExtra(pathfindingEngine, spatialTarget, macroTravelSettings, settings2, prefetchedTrip, idx, obj);
    }

   public static void handlePathfindingEngine(PathfindingEngine pathfindingEngine, SpatialTarget spatialTarget, PathTravelModes pathTravelModes, PathfindingEngine.Settings settings2, int idx, Object obj) {
        PathfindingEngineHelpers.handlePathfindingEngine(pathfindingEngine, spatialTarget, pathTravelModes, settings2, idx, obj);
    }

   public final void updatePathfindingEngineSafe() {
      if (warpSettings != null) {
         this.updatePathfindingEngineNow();
      }
   }

   void handleTextNow(int idx, String str) {
        PathfindingEngineHelpers.handleTextNow(this, idx, str);
    }

   public final boolean shouldPathfindingEngineActive() {
      return System.currentTimeMillis() < activeLastTimestamp;
   }

   public static boolean isActive() {
      return active;
   }

   public static final Unit handleBooleanRef(int idx, BooleanRef booleanRef, DungeonRouteSegmentProvider dungeonRouteSegmentProvider, EtherwarpPathConfig etherwarpPathConfig, WarpSettings warpSettings2, String str) {
        return PathfindingEngineTasks.handleBooleanRef(idx, booleanRef, dungeonRouteSegmentProvider, etherwarpPathConfig, warpSettings2, str);
    }

   public final void handlePathOptionsAlt(SpatialTarget spatialTarget, MacroTravelSettings macroTravelSettings, PathfindingEngine.Settings settings2, PathfindingEngine.PrefetchedTrip prefetchedTrip) {
      this.handlePathOptions(spatialTarget, macroTravelSettings.createTarget(), macroTravelSettings.resolveTarget(settings2), prefetchedTrip);
   }

   PathTravelModes resolveTravelModesNow(PathTravelModes pathTravelModes) {
        return PathfindingEngineHelpers.resolveTravelModesNow(this, pathTravelModes);
    }

   public final void handleComponent(DungeonRouteSegmentProvider dungeonRouteSegmentProvider, EtherwarpPathConfig etherwarpPathConfig, WarpSettings warpSettings2, DungeonRouteSegmentProvider dungeonRouteSegmentProvider2) {
      if (MinecraftAccessor.getPlayer() != null) {
         this.handleComponent(dungeonRouteSegmentProvider, etherwarpPathConfig, warpSettings2, dungeonRouteSegmentProvider2, null);
      }
   }

   public static WalkPath resolveWalkPath(
      PathfindingEngine pathfindingEngine, Vec3 vec, List list, float floatVal, int idx, boolean flag, boolean flag2, int index, Object obj
   ) {
        return PathfindingEngineTasks.resolveWalkPath(pathfindingEngine, vec, list, floatVal, idx, flag, flag2, index, obj);
    }

   void handleComponent(DungeonRouteSegmentProvider dungeonRouteSegmentProvider, EtherwarpPathConfig etherwarpPathConfig, WarpSettings warpSettings2, DungeonRouteSegmentProvider dungeonRouteSegmentProvider2, EtherwarpPlanResult etherwarpPlanResult) {
        PathfindingEngineTasks.handleComponent(this, dungeonRouteSegmentProvider, etherwarpPathConfig, warpSettings2, dungeonRouteSegmentProvider2, etherwarpPlanResult);
    }

   public static PathResult resolveWalkRoute(
      PathfindingEngine pathfindingEngine, Vec3 vec, Vec3 vec2, long longVal, Vec3 vec3, Vec3 vec4, boolean flag, boolean flag2, int idx, Object obj
   ) {
        return PathfindingEngineTasks.resolveWalkRoute(pathfindingEngine, vec, vec2, longVal, vec3, vec4, flag, flag2, idx, obj);
    }

   @Subscribe
   public final void onStarting(MacroLifecycleEvent.Starting starting) {
      ACTIVE = false;
   }

   public static enum SneakPolicy {
      NEVER,
      ALWAYS,
      NEAR_END,
      NEAR_KEY_NODES,
      DYNAMIC;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }


   public static final class PrefetchedTrip {
      public final Vec3 targetPosition;
      public final Vec3 activeTargetPosition;
      public final PathTravelModes travelModes;
      public final float threshold;
      public final PathReplanCoordinator pathReplanCoordinator;
      public boolean active;
      public boolean currentActive;
      public boolean primaryActive;
      public static final int COUNTER;
      public static String[] textArray;

      public final boolean isCurrentActive() {
         return this.currentActive;
      }

      public static final Unit handlePrefetchedTrip(PathfindingEngine.PrefetchedTrip prefetchedTrip, PathPlan pathPlan) {
         prefetchedTrip.active = true;
         prefetchedTrip.currentActive = ((pathPlan != null) && (pathPlan.isFound()));
         return Unit.INSTANCE;
      }

      public final boolean isActive() {
         return this.active;
      }

      public final Vec3 getActiveTargetPosition() {
         return this.activeTargetPosition;
      }

      public PrefetchedTrip(Vec3 targetPosition2, Vec3 activeTargetPosition2, PathTravelModes travelModes2, float threshold2, PathfindingEngine.Settings settings2) {
         this.targetPosition = targetPosition2;
         this.activeTargetPosition = activeTargetPosition2;
         this.travelModes = travelModes2;
         this.threshold = threshold2;
         this.pathReplanCoordinator = new PathReplanCoordinator(null, 1, null);
         this.pathReplanCoordinator
            .handleTarget(
               new PathPlanner.Target(this.activeTargetPosition, this.travelModes, this.threshold),
               settings2,
               this.targetPosition,
               ((kotlin.jvm.functions.Function1) pathPlan -> PathfindingEngine.PrefetchedTrip.handlePrefetchedTrip(this, (PathPlan) pathPlan))
            );
      }

      static {
         if (getTextArray() == null) {
            setTextArray(new String[5]);
         }

         COUNTER = 8;
      }

      public final void updatePrefetchedTrip() {
         if (!this.primaryActive) {
            this.primaryActive = true;
            this.pathReplanCoordinator.updateReplanCoordinatorSafe();
         }
      }

      public static String[] getTextArray() {
         return textArray;
      }

      public final PathReplanCoordinator computePathReplanCoordinator(Vec3 vec, PathTravelModes pathTravelModes, float floatVal) {
         if (this.primaryActive) {
            return null;
         } else if (!(vec.distanceTo(this.activeTargetPosition) > 1.5) && Objects.equals(pathTravelModes, this.travelModes) && floatVal == this.threshold) {
            this.primaryActive = true;
            return this.pathReplanCoordinator;
         } else {
            Vec3 activeTargetPosition2 = this.activeTargetPosition;
            PathfinderSessionLogger.INSTANCE
               .applyText("The trip planned ahead to " + activeTargetPosition2 + " doesn't fit the one to " + vec + " (" + pathTravelModes + ", reach " + floatVal + "), planning anew");
            this.updatePrefetchedTrip();
            return null;
         }
      }

      public static void setTextArray(String[] strs) {
         textArray = strs;
      }
   }


   public static final class Settings {
      public final Runnable callback;
      public final Function1 handlerCallback;
      public final Function1 activeHandlerCallback;
      public final double threshold;
      public Vec3 targetPosition;
      public final Vec3 activeTargetPosition;
      public final double activeThreshold;
      public final boolean active;
      public final long lastTimestamp;
      public final WalkSettings walk;
      public final PathfindingEngine.FlySettings fly;
      public final EtherwarpSettings etherwarp;
      public final PathfindingEngine.AotvSettings aotv;
      public final ModeWeights weights;
      public final PathfindingEngine.FallbackAction noMana;
      public final List blacklistedAreas;
      public final boolean showNoPathError;
      public static final int COUNTER;
      public static String[] textArray;

      public final void setTargetPosition(Vec3 targetPosition2) {
         this.targetPosition = targetPosition2;
      }

      public final PathfindingEngine.FallbackAction getNoMana() {
         return this.noMana;
      }

      public static PathfindingEngine.Settings copyWithDefaults(
         PathfindingEngine.Settings settings2,
         Runnable task,
         Function1 callback2,
         Function1 callback3,
         double doubleVal,
         Vec3 vec,
         Vec3 vec2,
         double doubleVal2,
         boolean flag,
         long longVal,
         WalkSettings walkSettings,
         PathfindingEngine.FlySettings flySettings,
         EtherwarpSettings etherwarpSettings,
         PathfindingEngine.AotvSettings aotvSettings,
         ModeWeights modeWeights,
         PathfindingEngine.FallbackAction fallbackAction,
         List list,
         boolean flag2,
         int idx,
         Object obj
      ) {
         if ((idx & 1) != 0) {
            task = settings2.callback;
         }

         if ((idx & 2) != 0) {
            callback2 = settings2.handlerCallback;
         }

         if ((idx & 4) != 0) {
            callback3 = settings2.activeHandlerCallback;
         }

         if ((idx & 8) != 0) {
            doubleVal = settings2.threshold;
         }

         if ((idx & 16) != 0) {
            vec = settings2.targetPosition;
         }

         if ((idx & 32) != 0) {
            vec2 = settings2.activeTargetPosition;
         }

         if ((idx & 64) != 0) {
            doubleVal2 = settings2.activeThreshold;
         }

         if ((idx & 128) != 0) {
            flag = settings2.active;
         }

         if ((idx & 256) != 0) {
            longVal = settings2.lastTimestamp;
         }

         if ((idx & 512) != 0) {
            walkSettings = settings2.walk;
         }

         if ((idx & 1024) != 0) {
            flySettings = settings2.fly;
         }

         if ((idx & 2048) != 0) {
            etherwarpSettings = settings2.etherwarp;
         }

         if ((idx & 4096) != 0) {
            aotvSettings = settings2.aotv;
         }

         if ((idx & 8192) != 0) {
            modeWeights = settings2.weights;
         }

         if ((idx & 16384) != 0) {
            fallbackAction = settings2.noMana;
         }

         if ((idx & 32768) != 0) {
            list = settings2.blacklistedAreas;
         }

         if ((idx & 65536) != 0) {
            flag2 = settings2.showNoPathError;
         }

         return settings2.resolveSettings(task, callback2, callback3, doubleVal, vec, vec2, doubleVal2, flag, longVal, walkSettings, flySettings, etherwarpSettings, aotvSettings, modeWeights, fallbackAction, list, flag2);
      }

      public final PathfindingEngine.Settings resolveSettings(
         Runnable task,
         Function1 callback2,
         Function1 callback3,
         double doubleVal,
         Vec3 vec,
         Vec3 vec2,
         double doubleVal2,
         boolean flag,
         long longVal,
         WalkSettings walkSettings,
         PathfindingEngine.FlySettings flySettings,
         EtherwarpSettings etherwarpSettings,
         PathfindingEngine.AotvSettings aotvSettings,
         ModeWeights modeWeights,
         PathfindingEngine.FallbackAction fallbackAction,
         List list,
         boolean flag2
      ) {
         return new PathfindingEngine.Settings(task, callback2, callback3, doubleVal, vec, vec2, doubleVal2, flag, longVal, walkSettings, flySettings, etherwarpSettings, aotvSettings, modeWeights, fallbackAction, list, flag2, null);
      }

      public final List getBlacklistedAreas() {
         return this.blacklistedAreas;
      }

      public static String[] getTextArray() {
         return textArray;
      }

      public final PathfindingEngine.FlySettings getFly() {
         return this.fly;
      }

      public final EtherwarpSettings getEtherwarp() {
         return this.etherwarp;
      }

      public final Function1 getHandlerCallback() {
         return this.handlerCallback;
      }

      public final long getLastTimestamp() {
         return this.lastTimestamp;
      }

      public final boolean isActive() {
         return this.active;
      }

      public final ModeWeights getWeights() {
         return this.weights;
      }

      public final boolean dispatchPosition(Vec3 vec, Vec3 vec2) {
         Function1 positionFilter = this.walk.getPositionFilter();
         return (positionFilter != null ? (Boolean)positionFilter.invoke(vec) : true)
            && !this.canItems(this.blacklistedAreas, vec, vec2)
            && !this.canItems(SpatialRegion.FACTORY.getIslandExclusionRegions(), vec, vec2);
      }

      public final boolean hasSettings() {
         Boolean isParkour = this.walk.isParkour();
         return isParkour != null ? isParkour : PathfindingSettingsFeature.INSTANCE.getParkour();
      }

      public final WalkSettings getWalk() {
         return this.walk;
      }

      public final boolean hasSettingsNow() {
         return this.walk.getPositionFilter() != null || !this.blacklistedAreas.isEmpty() || !SpatialRegion.FACTORY.getIslandExclusionRegions().isEmpty();
      }

      public final Vec3 getTargetPosition() {
         return this.targetPosition;
      }

      private boolean canItems(List list, Vec3 vec, Vec3 vec2) {
         Iterable iterable = list;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               SpatialRegion spatialRegion = (SpatialRegion)obj;
               if (spatialRegion.containsPoint(vec) && (vec2 == null || !spatialRegion.containsPoint(vec2))) {
                  flag = true;
                  break;
               }
            }
         }

         return flag;
      }

      public final Function1 getActiveHandlerCallback() {
         return this.activeHandlerCallback;
      }

      public final PathfindingEngine.AotvSettings getAotv() {
         return this.aotv;
      }

      public final Runnable getCallback() {
         return this.callback;
      }

      public static boolean canSettings(PathfindingEngine.Settings settings2, Vec3 vec, Vec3 vec2, int idx, Object obj) {
         if ((idx & 2) != 0) {
            vec2 = null;
         }

         return settings2.dispatchPosition(vec, vec2);
      }

      public static void setTextArray(String[] strs) {
         textArray = strs;
      }

      public Settings() {
         this(null, null, null, 0.0, null, null, 0.0, false, 0L, null, null, null, null, null, null, null, false, 131071, null);
      }

      public Settings(
         Runnable task,
         Function1 callback2,
         Function1 callback3,
         double doubleVal,
         Vec3 vec,
         Vec3 vec2,
         double doubleVal2,
         boolean flag,
         long longVal,
         WalkSettings walkSettings,
         PathfindingEngine.FlySettings flySettings,
         EtherwarpSettings etherwarpSettings,
         PathfindingEngine.AotvSettings aotvSettings,
         ModeWeights modeWeights,
         PathfindingEngine.FallbackAction fallbackAction,
         List list,
         boolean flag2,
         DefaultConstructorMarker defaultMarker
      ) {
         this(task, callback2, callback3, doubleVal, vec, vec2, doubleVal2, flag, longVal, walkSettings, flySettings, etherwarpSettings, aotvSettings, modeWeights, fallbackAction, list, flag2);
      }

      public Settings(
         Runnable callback2,
         Function1 handlerCallback2,
         Function1 activeHandlerCallback2,
         double threshold2,
         Vec3 targetPosition2,
         Vec3 activeTargetPosition2,
         double activeThreshold2,
         boolean active2,
         long lastTimestamp2,
         WalkSettings walk2,
         PathfindingEngine.FlySettings fly2,
         EtherwarpSettings etherwarp2,
         PathfindingEngine.AotvSettings aotv2,
         ModeWeights weights2,
         PathfindingEngine.FallbackAction noMana2,
         List blacklistedAreas2,
         boolean showNoPathError2
      ) {
         this.callback = callback2;
         this.handlerCallback = handlerCallback2;
         this.activeHandlerCallback = activeHandlerCallback2;
         this.threshold = threshold2;
         this.targetPosition = targetPosition2;
         this.activeTargetPosition = activeTargetPosition2;
         this.activeThreshold = activeThreshold2;
         this.active = active2;
         this.lastTimestamp = lastTimestamp2;
         this.walk = walk2;
         this.fly = fly2;
         this.etherwarp = etherwarp2;
         this.aotv = aotv2;
         this.weights = weights2;
         this.noMana = noMana2;
         this.blacklistedAreas = blacklistedAreas2;
         this.showNoPathError = showNoPathError2;
      }

      public Settings(
         Runnable task,
         Function1 callback2,
         Function1 callback3,
         double doubleVal,
         Vec3 vec,
         Vec3 vec2,
         double doubleVal2,
         boolean flag,
         long longVal,
         WalkSettings walkSettings,
         PathfindingEngine.FlySettings flySettings,
         EtherwarpSettings etherwarpSettings,
         PathfindingEngine.AotvSettings aotvSettings,
         ModeWeights modeWeights,
         PathfindingEngine.FallbackAction fallbackAction,
         List list,
         boolean flag2,
         int idx,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((idx & 1) != 0) {
            task = null;
         }

         if ((idx & 2) != 0) {
            callback2 = null;
         }

         if ((idx & 4) != 0) {
            callback3 = null;
         }

         if ((idx & 8) != 0) {
            doubleVal = 0.5;
         }

         if ((idx & 16) != 0) {
            vec = null;
         }

         if ((idx & 32) != 0) {
            vec2 = null;
         }

         if ((idx & 64) != 0) {
            doubleVal2 = 3.0;
         }

         if ((idx & 128) != 0) {
            flag = true;
         }

         if ((idx & 256) != 0) {
            longVal = DurationKt.toDuration(3, DurationUnit.SECONDS);
         }

         if ((idx & 512) != 0) {
            walkSettings = new WalkSettings(null, false, null, false, false, false, null, null, false, 0.0, null, 2047, null);
         }

         if ((idx & 1024) != 0) {
            flySettings = new PathfindingEngine.FlySettings(false, 1, null);
         }

         if ((idx & 2048) != 0) {
            etherwarpSettings = new EtherwarpSettings(false, 0.0, 0L, false, false, false, 63, null);
         }

         if ((idx & 4096) != 0) {
            aotvSettings = new PathfindingEngine.AotvSettings(0.0, 0, 3, null);
         }

         if ((idx & 8192) != 0) {
            modeWeights = ModeWeights.COMPANION.getDefault();
         }

         if ((idx & 16384) != 0) {
            fallbackAction = PathfindingEngine.FallbackAction.WALK;
         }

         if ((idx & 32768) != 0) {
            list = CollectionsKt.emptyList();
         }

         if ((idx & 65536) != 0) {
            flag2 = true;
         }

         this(task, callback2, callback3, doubleVal, vec, vec2, doubleVal2, flag, longVal, walkSettings, flySettings, etherwarpSettings, aotvSettings, modeWeights, fallbackAction, list, flag2, null);
      }

      static {
         if (getTextArray() != null) {
            setTextArray(new String[2]);
         }

         COUNTER = 8;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PathfindingEngine.Settings)) {
            return false;
         } else {
            PathfindingEngine.Settings settings2 = (PathfindingEngine.Settings)other;
            if (!Objects.equals(this.callback, settings2.callback)) {
               return false;
            } else if (!Objects.equals(this.handlerCallback, settings2.handlerCallback)) {
               return false;
            } else if (!Objects.equals(this.activeHandlerCallback, settings2.activeHandlerCallback)) {
               return false;
            } else if (Double.compare(this.threshold, settings2.threshold) != 0) {
               return false;
            } else if (!Objects.equals(this.targetPosition, settings2.targetPosition)) {
               return false;
            } else if (!Objects.equals(this.activeTargetPosition, settings2.activeTargetPosition)) {
               return false;
            } else if (Double.compare(this.activeThreshold, settings2.activeThreshold) != 0) {
               return false;
            } else if (this.active != settings2.active) {
               return false;
            } else if (!KotlinStdlib.durationEquals(this.lastTimestamp, settings2.lastTimestamp)) {
               return false;
            } else if (!Objects.equals(this.walk, settings2.walk)) {
               return false;
            } else if (!Objects.equals(this.fly, settings2.fly)) {
               return false;
            } else if (!Objects.equals(this.etherwarp, settings2.etherwarp)) {
               return false;
            } else if (!Objects.equals(this.aotv, settings2.aotv)) {
               return false;
            } else if (!Objects.equals(this.weights, settings2.weights)) {
               return false;
            } else if (this.noMana != settings2.noMana) {
               return false;
            } else {
               return (Objects.equals(this.blacklistedAreas, settings2.blacklistedAreas)) && (this.showNoPathError == settings2.showNoPathError);
            }
         }
      }

      @Override
      public String toString() {
         Runnable callback2 = this.callback;
         Function1 handlerCallback2 = this.handlerCallback;
         Function1 activeHandlerCallback2 = this.activeHandlerCallback;
         double threshold2 = this.threshold;
         Vec3 targetPosition2 = this.targetPosition;
         Vec3 activeTargetPosition2 = this.activeTargetPosition;
         double activeThreshold2 = this.activeThreshold;
         boolean active2 = this.active;
         String str = KotlinStdlib.durationToString(this.lastTimestamp);
         boolean showNoPathError2 = this.showNoPathError;
         List blacklistedAreas2 = this.blacklistedAreas;
         PathfindingEngine.FallbackAction noMana2 = this.noMana;
         ModeWeights weights2 = this.weights;
         PathfindingEngine.AotvSettings aotv2 = this.aotv;
         EtherwarpSettings etherwarp2 = this.etherwarp;
         PathfindingEngine.FlySettings fly2 = this.fly;
         WalkSettings walk2 = this.walk;
         String text = str;
         boolean flag = active2;
         double value = activeThreshold2;
         Vec3 vec = activeTargetPosition2;
         Vec3 vec2 = targetPosition2;
         double value2 = threshold2;
         Function1 callback3 = activeHandlerCallback2;
         Function1 callback4 = handlerCallback2;
         Runnable task = callback2;
         return "Settings(callback="
            + task
            + ", failCallback="
            + callback4
            + ", onPlan="
            + callback3
            + ", reachDistance="
            + value2
            + ", lookingTarget="
            + vec2
            + ", nextView="
            + vec
            + ", nextViewDistance="
            + value
            + ", waitForLookingTarget="
            + flag
            + ", timeout="
            + text
            + ", walk="
            + walk2
            + ", fly="
            + fly2
            + ", etherwarp="
            + etherwarp2
            + ", aotv="
            + aotv2
            + ", weights="
            + weights2
            + ", noMana="
            + noMana2
            + ", blacklistedAreas="
            + blacklistedAreas2
            + ", showNoPathError="
            + showNoPathError2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.callback == null ? 0 : this.callback.hashCode();
         idx = idx * 31 + (this.handlerCallback == null ? 0 : this.handlerCallback.hashCode());
         idx = idx * 31 + (this.activeHandlerCallback == null ? 0 : this.activeHandlerCallback.hashCode());
         idx = idx * 31 + Double.hashCode(this.threshold);
         idx = idx * 31 + (this.targetPosition == null ? 0 : this.targetPosition.hashCode());
         idx = idx * 31 + (this.activeTargetPosition == null ? 0 : this.activeTargetPosition.hashCode());
         idx = idx * 31 + Double.hashCode(this.activeThreshold);
         idx = idx * 31 + Boolean.hashCode(this.active);
         idx = idx * 31 + KotlinReflectBridge.Duration_hashCode_impl(this.lastTimestamp);
         idx = idx * 31 + this.walk.hashCode();
         idx = idx * 31 + this.fly.hashCode();
         idx = idx * 31 + this.etherwarp.hashCode();
         idx = idx * 31 + this.aotv.hashCode();
         idx = idx * 31 + this.weights.hashCode();
         idx = idx * 31 + this.noMana.hashCode();
         idx = idx * 31 + this.blacklistedAreas.hashCode();
         return idx * 31 + Boolean.hashCode(this.showNoPathError);
      }

      public final boolean isShowNoPathError() {
         return this.showNoPathError;
      }

      public final double getActiveThreshold() {
         return this.activeThreshold;
      }

      public final double getThreshold() {
         return this.threshold;
      }

      public final Vec3 getActiveTargetPosition() {
         return this.activeTargetPosition;
      }
   
      public Settings(EtherwarpSettings etherwarpSettings, ModeWeights modeWeights) {
         this((Runnable) null, (kotlin.jvm.functions.Function1) null, (kotlin.jvm.functions.Function1) null, 0.0, (Vec3) null, (Vec3) null, 0.0, false, 0L, (WalkSettings) null, (PathfindingEngine.FlySettings) null, etherwarpSettings, (PathfindingEngine.AotvSettings) null, modeWeights, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 120831, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, Vec3 vec) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, 0.0, vec, (Vec3) null, 0.0, false, 0L, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 131052, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, double doubleVal, WalkSettings walkSettings) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, doubleVal, (Vec3) null, (Vec3) null, 0.0, false, 0L, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 130548, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(kotlin.jvm.functions.Function1 callback2, double doubleVal, WalkSettings walkSettings) {
         this((Runnable) null, callback2, (kotlin.jvm.functions.Function1) null, doubleVal, (Vec3) null, (Vec3) null, 0.0, false, 0L, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 130549, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, double doubleVal) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, doubleVal, (Vec3) null, (Vec3) null, 0.0, false, 0L, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 131060, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, double doubleVal, Vec3 vec, boolean flag, long longVal, WalkSettings walkSettings) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, doubleVal, vec, (Vec3) null, 0.0, flag, longVal, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 130148, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(kotlin.jvm.functions.Function1 callback2) {
         this((Runnable) null, callback2, (kotlin.jvm.functions.Function1) null, 0.0, (Vec3) null, (Vec3) null, 0.0, false, 0L, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 131069, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, double doubleVal, Vec3 vec, WalkSettings walkSettings) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, doubleVal, vec, (Vec3) null, 0.0, false, 0L, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 130532, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(kotlin.jvm.functions.Function1 callback2, double doubleVal) {
         this((Runnable) null, callback2, (kotlin.jvm.functions.Function1) null, doubleVal, (Vec3) null, (Vec3) null, 0.0, false, 0L, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 131061, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, long longVal) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, 0.0, (Vec3) null, (Vec3) null, 0.0, false, longVal, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 130812, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(WalkSettings walkSettings) {
         this((Runnable) null, (kotlin.jvm.functions.Function1) null, (kotlin.jvm.functions.Function1) null, 0.0, (Vec3) null, (Vec3) null, 0.0, false, 0L, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 130559, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(WalkSettings walkSettings, java.util.List list, boolean flag) {
         this((Runnable) null, (kotlin.jvm.functions.Function1) null, (kotlin.jvm.functions.Function1) null, 0.0, (Vec3) null, (Vec3) null, 0.0, false, 0L, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, list, flag, 32255, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(kotlin.jvm.functions.Function1 callback2, WalkSettings walkSettings, java.util.List list, boolean flag) {
         this((Runnable) null, callback2, (kotlin.jvm.functions.Function1) null, 0.0, (Vec3) null, (Vec3) null, 0.0, false, 0L, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, list, flag, 32253, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, Vec3 vec, WalkSettings walkSettings) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, 0.0, vec, (Vec3) null, 0.0, false, 0L, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 130540, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(kotlin.jvm.functions.Function1 callback2, double doubleVal, Vec3 vec, WalkSettings walkSettings) {
         this((Runnable) null, callback2, (kotlin.jvm.functions.Function1) null, doubleVal, vec, (Vec3) null, 0.0, false, 0L, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 130533, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(double doubleVal) {
         this((Runnable) null, (kotlin.jvm.functions.Function1) null, (kotlin.jvm.functions.Function1) null, doubleVal, (Vec3) null, (Vec3) null, 0.0, false, 0L, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 131063, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, double doubleVal, Vec3 vec) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, doubleVal, vec, (Vec3) null, 0.0, false, 0L, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 131044, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, 0.0, (Vec3) null, (Vec3) null, 0.0, false, 0L, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 131068, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(kotlin.jvm.functions.Function1 callback2, java.util.List list) {
         this((Runnable) null, callback2, (kotlin.jvm.functions.Function1) null, 0.0, (Vec3) null, (Vec3) null, 0.0, false, 0L, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, list, false, 98301, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, double doubleVal, Vec3 vec, WalkSettings walkSettings, EtherwarpSettings etherwarpSettings) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, doubleVal, vec, (Vec3) null, 0.0, false, 0L, walkSettings, (PathfindingEngine.FlySettings) null, etherwarpSettings, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 128484, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(long longVal) {
         this((Runnable) null, (kotlin.jvm.functions.Function1) null, (kotlin.jvm.functions.Function1) null, 0.0, (Vec3) null, (Vec3) null, 0.0, false, longVal, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 130815, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, PathfindingEngine.FallbackAction fallbackAction) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, 0.0, (Vec3) null, (Vec3) null, 0.0, false, 0L, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, fallbackAction, (java.util.List) null, false, 114684, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Vec3 vec) {
         this((Runnable) null, (kotlin.jvm.functions.Function1) null, (kotlin.jvm.functions.Function1) null, 0.0, vec, (Vec3) null, 0.0, false, 0L, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 131055, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Vec3 vec, boolean flag, WalkSettings walkSettings) {
         this((Runnable) null, (kotlin.jvm.functions.Function1) null, (kotlin.jvm.functions.Function1) null, 0.0, vec, (Vec3) null, 0.0, flag, 0L, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 130415, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, WalkSettings walkSettings) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, 0.0, (Vec3) null, (Vec3) null, 0.0, false, 0L, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 130556, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, Vec3 vec, PathfindingEngine.FallbackAction fallbackAction) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, 0.0, vec, (Vec3) null, 0.0, false, 0L, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, fallbackAction, (java.util.List) null, false, 114668, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(double doubleVal, Vec3 vec) {
         this((Runnable) null, (kotlin.jvm.functions.Function1) null, (kotlin.jvm.functions.Function1) null, doubleVal, vec, (Vec3) null, 0.0, false, 0L, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 131047, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(double doubleVal, Vec3 vec, boolean flag) {
         this((Runnable) null, (kotlin.jvm.functions.Function1) null, (kotlin.jvm.functions.Function1) null, doubleVal, vec, (Vec3) null, 0.0, flag, 0L, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 130919, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, double doubleVal, Vec3 vec, boolean flag) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, doubleVal, vec, (Vec3) null, 0.0, flag, 0L, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 130916, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, Vec3 vec, boolean flag) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, 0.0, vec, (Vec3) null, 0.0, flag, 0L, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 130924, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(double doubleVal, long longVal) {
         this((Runnable) null, (kotlin.jvm.functions.Function1) null, (kotlin.jvm.functions.Function1) null, doubleVal, (Vec3) null, (Vec3) null, 0.0, false, longVal, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 130807, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(kotlin.jvm.functions.Function1 callback2, double doubleVal, Vec3 vec, boolean flag, WalkSettings walkSettings) {
         this((Runnable) null, callback2, (kotlin.jvm.functions.Function1) null, doubleVal, vec, (Vec3) null, 0.0, flag, 0L, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 130405, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, double doubleVal, long longVal, WalkSettings walkSettings) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, doubleVal, (Vec3) null, (Vec3) null, 0.0, false, longVal, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 130292, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(double doubleVal, java.util.List list) {
         this((Runnable) null, (kotlin.jvm.functions.Function1) null, (kotlin.jvm.functions.Function1) null, doubleVal, (Vec3) null, (Vec3) null, 0.0, false, 0L, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, list, false, 98295, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, double doubleVal, WalkSettings walkSettings, java.util.List list, boolean flag) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, doubleVal, (Vec3) null, (Vec3) null, 0.0, false, 0L, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, list, flag, 32244, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, kotlin.jvm.functions.Function1 callback3, double doubleVal, long longVal, WalkSettings walkSettings, java.util.List list, boolean flag) {
         this(task, callback2, callback3, doubleVal, (Vec3) null, (Vec3) null, 0.0, false, longVal, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, list, flag, 31984, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(double doubleVal, Vec3 vec, WalkSettings walkSettings) {
         this((Runnable) null, (kotlin.jvm.functions.Function1) null, (kotlin.jvm.functions.Function1) null, doubleVal, vec, (Vec3) null, 0.0, false, 0L, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 130535, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, kotlin.jvm.functions.Function1 callback3, PathfindingEngine.FlySettings flySettings) {
         this(task, callback2, callback3, 0.0, (Vec3) null, (Vec3) null, 0.0, false, 0L, (WalkSettings) null, flySettings, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 130040, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Vec3 vec, boolean flag) {
         this((Runnable) null, (kotlin.jvm.functions.Function1) null, (kotlin.jvm.functions.Function1) null, 0.0, vec, (Vec3) null, 0.0, false, 0L, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, flag, 65519, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, double doubleVal, Vec3 vec, boolean flag, long longVal) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, doubleVal, vec, (Vec3) null, 0.0, flag, longVal, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 130660, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, EtherwarpSettings etherwarpSettings) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, 0.0, (Vec3) null, (Vec3) null, 0.0, false, 0L, (WalkSettings) null, (PathfindingEngine.FlySettings) null, etherwarpSettings, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 129020, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, Vec3 vec, boolean flag, WalkSettings walkSettings) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, 0.0, vec, (Vec3) null, 0.0, flag, 0L, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 130412, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, double doubleVal, long longVal) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, doubleVal, (Vec3) null, (Vec3) null, 0.0, false, longVal, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 130804, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, kotlin.jvm.functions.Function1 callback3, double doubleVal, Vec3 vec) {
         this(task, callback2, callback3, doubleVal, vec, (Vec3) null, 0.0, false, 0L, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 131040, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, double doubleVal, Vec3 vec, boolean flag, WalkSettings walkSettings) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, doubleVal, vec, (Vec3) null, 0.0, flag, 0L, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 130404, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(kotlin.jvm.functions.Function1 callback2, Vec3 vec, WalkSettings walkSettings) {
         this((Runnable) null, callback2, (kotlin.jvm.functions.Function1) null, 0.0, vec, (Vec3) null, 0.0, false, 0L, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 130541, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, double doubleVal, long longVal, boolean flag) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, doubleVal, (Vec3) null, (Vec3) null, 0.0, false, longVal, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, flag, 65268, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, double doubleVal, Vec3 vec, long longVal, boolean flag) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, doubleVal, vec, (Vec3) null, 0.0, false, longVal, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, flag, 65252, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(kotlin.jvm.functions.Function1 callback2, double doubleVal, boolean flag) {
         this((Runnable) null, callback2, (kotlin.jvm.functions.Function1) null, doubleVal, (Vec3) null, (Vec3) null, 0.0, false, 0L, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, flag, 65525, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(kotlin.jvm.functions.Function1 callback2, WalkSettings walkSettings) {
         this((Runnable) null, callback2, (kotlin.jvm.functions.Function1) null, 0.0, (Vec3) null, (Vec3) null, 0.0, false, 0L, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 130557, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, WalkSettings walkSettings, java.util.List list) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, 0.0, (Vec3) null, (Vec3) null, 0.0, false, 0L, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, list, false, 97788, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, WalkSettings walkSettings, boolean flag) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, 0.0, (Vec3) null, (Vec3) null, 0.0, false, 0L, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, flag, 65020, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(kotlin.jvm.functions.Function1 callback2, WalkSettings walkSettings, boolean flag) {
         this((Runnable) null, callback2, (kotlin.jvm.functions.Function1) null, 0.0, (Vec3) null, (Vec3) null, 0.0, false, 0L, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, flag, 65021, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(kotlin.jvm.functions.Function1 callback2, double doubleVal, WalkSettings walkSettings, boolean flag) {
         this((Runnable) null, callback2, (kotlin.jvm.functions.Function1) null, doubleVal, (Vec3) null, (Vec3) null, 0.0, false, 0L, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, flag, 65013, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(double doubleVal, WalkSettings walkSettings, java.util.List list, boolean flag) {
         this((Runnable) null, (kotlin.jvm.functions.Function1) null, (kotlin.jvm.functions.Function1) null, doubleVal, (Vec3) null, (Vec3) null, 0.0, false, 0L, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, list, flag, 32247, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(java.util.List list) {
         this((Runnable) null, (kotlin.jvm.functions.Function1) null, (kotlin.jvm.functions.Function1) null, 0.0, (Vec3) null, (Vec3) null, 0.0, false, 0L, (WalkSettings) null, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, list, false, 98303, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, double doubleVal, Vec3 vec, boolean flag, WalkSettings walkSettings, PathfindingEngine.FallbackAction fallbackAction) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, doubleVal, vec, (Vec3) null, 0.0, flag, 0L, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, fallbackAction, (java.util.List) null, false, 114020, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, long longVal, EtherwarpSettings etherwarpSettings) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, 0.0, (Vec3) null, (Vec3) null, 0.0, false, longVal, (WalkSettings) null, (PathfindingEngine.FlySettings) null, etherwarpSettings, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, (java.util.List) null, false, 128764, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Settings(Runnable task, kotlin.jvm.functions.Function1 callback2, double doubleVal, Vec3 vec, boolean flag, WalkSettings walkSettings, java.util.List list, boolean flag2) {
         this(task, callback2, (kotlin.jvm.functions.Function1) null, doubleVal, vec, (Vec3) null, 0.0, flag, 0L, walkSettings, (PathfindingEngine.FlySettings) null, (EtherwarpSettings) null, (PathfindingEngine.AotvSettings) null, (ModeWeights) null, (PathfindingEngine.FallbackAction) null, list, flag2, 32100, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static final class Preview {
      public final Vec3 start;
      public final List segments;
      public final PathSearchStatus stop;
      public final Float ticks;
      public final int expanded;
      public final double millis;

      public final Float getTicks() {
         return this.ticks;
      }

      public final int getExpanded() {
         return this.expanded;
      }

      public final List getSegments() {
         return this.segments;
      }

      public final Vec3 getStart() {
         return this.start;
      }

      public final PathSearchStatus getStop() {
         return this.stop;
      }

      public Preview(Vec3 start2, List segments2, PathSearchStatus stop2, Float ticks2, int expanded2, double millis2) {
         this.start = start2;
         this.segments = segments2;
         this.stop = stop2;
         this.ticks = ticks2;
         this.expanded = expanded2;
         this.millis = millis2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PathfindingEngine.Preview)) {
            return false;
         } else {
            PathfindingEngine.Preview preview = (PathfindingEngine.Preview)other;
            if (!Objects.equals(this.start, preview.start)) {
               return false;
            } else if (!Objects.equals(this.segments, preview.segments)) {
               return false;
            } else if (this.stop != preview.stop) {
               return false;
            } else if (!Intrinsics.areEqual(this.ticks, preview.ticks)) {
               return false;
            } else {
               return !(this.expanded != preview.expanded) && (Double.compare(this.millis, preview.millis) == 0);
            }
         }
      }

      @Override
      public String toString() {
         double millis2 = this.millis;
         int expanded2 = this.expanded;
         Float ticks2 = this.ticks;
         PathSearchStatus stop2 = this.stop;
         List segments2 = this.segments;
         Vec3 start2 = this.start;
         return "Preview(start=" + start2 + ", segments=" + segments2 + ", stop=" + stop2 + ", ticks=" + ticks2 + ", expanded=" + expanded2 + ", millis=" + millis2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.start.hashCode();
         idx = idx * 31 + this.segments.hashCode();
         idx = idx * 31 + this.stop.hashCode();
         idx = idx * 31 + (this.ticks == null ? 0 : this.ticks.hashCode());
         idx = idx * 31 + Integer.hashCode(this.expanded);
         return idx * 31 + Double.hashCode(this.millis);
      }

      public final double getMillis() {
         return this.millis;
      }
   }


   public static final class AotvSettings {
      public final double rotationDurationModifier;
      public final int delayMillis;
      public static int counter;

      public final double getRotationDurationModifier() {
         return this.rotationDurationModifier;
      }

      public final int getDelayMillis() {
         return this.delayMillis;
      }

      public static void setCounter(int idx) {
         counter = idx;
      }

      public AotvSettings() {
         this(0.0, 0, 3, null);
      }

      public AotvSettings(double rotationDurationModifier2, int delayMillis2) {
         this.rotationDurationModifier = rotationDurationModifier2;
         this.delayMillis = delayMillis2;
      }

      public AotvSettings(double doubleVal, int idx, int index, DefaultConstructorMarker defaultMarker) {
         if ((index & 1) != 0) {
            doubleVal = 0.3;
         }

         if ((index & 2) != 0) {
            idx = 250;
         }

         this(doubleVal, idx);
      }

      static {
         setCounter(0);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PathfindingEngine.AotvSettings)) {
            return false;
         } else {
            PathfindingEngine.AotvSettings aotvSettings = (PathfindingEngine.AotvSettings)other;
            return !(Double.compare(this.rotationDurationModifier, aotvSettings.rotationDurationModifier) != 0) && (this.delayMillis == aotvSettings.delayMillis);
         }
      }

      @Override
      public String toString() {
         int delayMillis2 = this.delayMillis;
         double rotationDurationModifier2 = this.rotationDurationModifier;
         return "AotvSettings(rotationDurationModifier=" + rotationDurationModifier2 + ", delayMillis=" + delayMillis2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Double.hashCode(this.rotationDurationModifier);
         return idx * 31 + Integer.hashCode(this.delayMillis);
      }

      public static int resolveAotvSettings() {
         return 105;
      }

      public static int getCounter() {
         return counter;
      }
   }

   public static enum FallbackAction {
      WALK,
      FAIL;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
      public static ClientEvent[] baseEventArray;


      public static void setBaseEventArray(ClientEvent[] clientEvents) {
         baseEventArray = clientEvents;
      }

      public static ClientEvent[] getBaseEventArray() {
         return baseEventArray;
      }
   }

   public static final class FlySettings {
      public final boolean hover;
      public static String label;

      public static String getLabel() {
         return label;
      }

      public FlySettings() {
         this(false, 1, null);
      }

      public FlySettings(boolean hover2) {
         this.hover = hover2;
      }

      public FlySettings(boolean flag, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            flag = false;
         }

         this(flag);
      }

      static {
         setLabel(null);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PathfindingEngine.FlySettings)) {
            return false;
         } else {
            PathfindingEngine.FlySettings flySettings = (PathfindingEngine.FlySettings)other;
            return this.hover == flySettings.hover;
         }
      }

      @Override
      public String toString() {
         return "FlySettings(hover=" + this.hover + ")";
      }

      @Override
      public int hashCode() {
         return Boolean.hashCode(this.hover);
      }

      public final boolean isHover() {
         return this.hover;
      }

      public static void setLabel(String str) {
         label = str;
      }
   }

}
