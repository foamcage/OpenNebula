package zip.nebula.client.util.pathfinding.engine;

import zip.nebula.client.util.pathfinding.settings.EtherwarpSettings;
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
final class PathfindingEngineTasks {
    private PathfindingEngineTasks() {}

    static void handlePathOptions(PathfindingEngine self, SpatialTarget spatialTarget, PathTravelModes pathTravelModes, PathfindingEngine.Settings settings2, PathfindingEngine.PrefetchedTrip prefetchedTrip) {
      if (self.hasPathfindingEngine() && Objects.equals(spatialTarget, PathfindingEngine.pathOptions) && Objects.equals(pathTravelModes, PathfindingEngine.activeTravelModes)) {
         if (prefetchedTrip != null) {
            prefetchedTrip.updatePrefetchedTrip();
         }

         PathfindingEngine.pathOptions = spatialTarget;
         PathfindingEngine.settings = settings2;
         PathPlanExecutor.INSTANCE.settings(self.resolveSettings());
      } else {
         String str = self.formatNoPlayer(pathTravelModes);
         if (str != null) {
            if (prefetchedTrip != null) {
               prefetchedTrip.updatePrefetchedTrip();
            }

            self.updatePathfindingEngineNow();
            Function1 handlerCallback = settings2.getHandlerCallback();
            if (handlerCallback != null) {
               handlerCallback.invoke(str);
            }
         } else {
            Vec3 targetPosition2 = spatialTarget.getTargetPosition();
            PathTravelModes pathTravelModes2 = PathfindingEngine.resolveTravelModes(self, pathTravelModes, targetPosition2, null, 4, null);
            PathReplanCoordinator pathReplanCoordinator = prefetchedTrip != null ? prefetchedTrip.computePathReplanCoordinator(targetPosition2, pathTravelModes2, self.resolveSettings(settings2)) : null;
            PathfindingEngine.pathOptions = spatialTarget;
            PathfindingEngine.activeTravelModes = pathTravelModes;
            PathfindingEngine.settings = settings2;
            PathfindingEngine.targetPosition = targetPosition2;
            PathfindingEngine.warpSettings = null;
            int idx = PathfindingEngine.counter++;
            PathSearchDiagnostics.PrimaryPositionEntry primaryPositionEntry = null;
            if (pathTravelModes2.isWalkOnly()) {
               PathfindingEngine.Settings settings3 = self.resolveSettings();
               PathSearchDiagnostics.PrimaryPositionEntry primaryPositionEntry2 = PathSearchDiagnostics.INSTANCE.resolvePosition(targetPosition2);
               Integer maxY = settings2.getWalk().getMaxY();
               if (maxY != null) {
                  int index = maxY.intValue();
                  if (!(primaryPositionEntry2.getSecondaryPosition().y <= (double)index)) {
                     PathfinderSessionLogger.INSTANCE.applyText("Destination " + primaryPositionEntry2.getSecondaryPosition() + " is above maxY " + index + ", failing");
                     if (pathReplanCoordinator != null) {
                        pathReplanCoordinator.updateReplanCoordinatorSafe();
                     }

                     PathPlanExecutor.INSTANCE.stopIfRunning();
                     PathfindingEngine.INSTANCE.handleTextNow(PathfindingEngine.counter, "The destination is above y " + index);
                     return;
                  }
               }

               VecPathTarget vecPathTarget = new VecPathTarget(targetPosition2);
               if (MovementPathExecutor.INSTANCE.isPathGoal(vecPathTarget, settings3)) {
                  if (pathReplanCoordinator != null) {
                     pathReplanCoordinator.updateReplanCoordinatorSafe();
                  }

                  PathPlanExecutor.INSTANCE.stopIfRunning();
                  MovementPathExecutor.INSTANCE.settings(settings3);
                  return;
               }

               primaryPositionEntry = primaryPositionEntry2;
            }

            PathPlanExecutor.ActivePlanSession activePlanSession = null;
            PathPlanner.Target target = new PathPlanner.Target(targetPosition2, pathTravelModes2, self.resolveSettings(settings2));
            PathReplanCoordinator pathReplanCoordinator2 = pathReplanCoordinator;
            if (pathReplanCoordinator == null) {
               pathReplanCoordinator2 = new PathReplanCoordinator(primaryPositionEntry);
            }

            activePlanSession = new PathPlanExecutor.ActivePlanSession(target, pathReplanCoordinator2);
            PathPlanExecutor.INSTANCE.handleActivePlanSession(activePlanSession, self.resolveSettings());
         }
      }
   }

    static EtherwarpPlanResult resolveComponent(PathfindingEngine self, PathPlan pathPlan) {
      Iterable segments = pathPlan.getSegments();
      Collection list = new ArrayList();

      for (Object item : segments) {
         if (item instanceof PathSegment.Etherwarp) {
            list.add(item);
         }
      }

      segments = (List)list;
      list = new ArrayList();

      for (Object item2 : segments) {
         PathSegment.Etherwarp etherwarp = (PathSegment.Etherwarp)item2;
         Iterable teleports = etherwarp.getTeleports();
         CollectionsKt.addAll(list, teleports);
      }

      List list2 = (List)list;
      Iterable iterable = list2;
      Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
      int idx = 0;

      for (Object item3 : iterable) {
         int index = idx++;
         if (index < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         EtherwarpTeleport etherwarpTeleport = (EtherwarpTeleport)item3;
         list3.add(new EtherwarpWaypoint(etherwarpTeleport.getTarget(), etherwarpTeleport.getRotation().getYaw(), etherwarpTeleport.getRotation().getPitch(), index));
      }

      List list4 = (List)list3;
      return pathPlan.isFound()
         ? new EtherwarpPlanResult.Success(list4)
         : (
            pathPlan.getStop() == PathSearchStatus.NOT_READY
               ? new EtherwarpPlanResult.Failed("The pathfinder has no world yet")
               : (
                  !list4.isEmpty()
                     ? new EtherwarpPlanResult.Partial(list4, pathPlan.getStop().getLabel())
                     : new EtherwarpPlanResult.Failed("No warps: " + pathPlan.getStop().getLabel())
               )
         );
   }

    static void handleComponent(PathfindingEngine self, DungeonRouteSegmentProvider dungeonRouteSegmentProvider, EtherwarpPathConfig etherwarpPathConfig, WarpSettings warpSettings2, DungeonRouteSegmentProvider dungeonRouteSegmentProvider2, EtherwarpPlanResult etherwarpPlanResult) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         if (!dungeonRouteSegmentProvider.isPathAvailable()) {
            if (dungeonRouteSegmentProvider2 != null) {
               self.handleComponent(dungeonRouteSegmentProvider2, etherwarpPathConfig, warpSettings2, null, EtherwarpPlanResult.Impossible.INSTANCE);
            } else {
               self.handleWarpSettings(warpSettings2, EtherwarpPlanResult.Impossible.INSTANCE, etherwarpPlanResult, "Goal is impossible");
            }
         } else if (PathfindingEngine.ACTIVE) {
            self.handleWarpSettings(warpSettings2, new EtherwarpPlanResult.Failed("Not enough Soulflow"), etherwarpPlanResult, "Not enough Soulflow");
         } else {
            String text = self.formatNoPlayer(PathfindingEngine.travelModes);
            if (text != null) {
               PathfindingEngine.INSTANCE.handleWarpSettings(warpSettings2, new EtherwarpPlanResult.Failed(text), etherwarpPlanResult, text);
            } else {
               List list = dungeonRouteSegmentProvider.buildPathSegments();
               PathPlanner.Target target = null;
               Vec3 vec = self.resolvePosition(list);
               if (vec == null) {
                  vec = player2.position();
               }

               target = new PathPlanner.Target(vec, PathfindingEngine.travelModes, 0.0F, list, PathPlanner.INSTANCE.getDungeonNoTeleportZones());
               PathPlanner.Target target2 = target;
               PathfindingEngine.pathOptions = null;
               PathfindingEngine.warpSettings = warpSettings2;
               PathfindingEngine.counter++;
               int idx = PathfindingEngine.counter;
               BooleanRef booleanRef = new BooleanRef();
               long val = DurationKt.toDuration(etherwarpPathConfig.getTimeout(), DurationUnit.SECONDS);
               EtherwarpSettings etherwarpSettings = new EtherwarpSettings(
                  warpSettings2.isPrimaryActive(), warpSettings2.getRotationSettings().getDurationModifier(), warpSettings2.getLastTimestamp(), warpSettings2.isPredict(), warpSettings2.isActive(), warpSettings2.isCurrentActive(), null
               );
               Runnable task = () -> PathfindingEngine.handleWarpSettings(idx, warpSettings2);
               PathfindingEngine.Settings settings2 = new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> PathfindingEngine.handleBooleanRef(idx, booleanRef, dungeonRouteSegmentProvider2, etherwarpPathConfig, warpSettings2, (java.lang.String) str)), val, etherwarpSettings);
               PathfindingEngine.component = null;
               PathPlanExecutor.INSTANCE
                  .handleActivePlanSession(new PathPlanExecutor.ActivePlanSession(target2, new PathReplanCoordinator(null, 1, null), ((kotlin.jvm.functions.Function1) pathPlan -> PathfindingEngine.handleBooleanRef(booleanRef, dungeonRouteSegmentProvider2, etherwarpPlanResult, warpSettings2, (PathPlan) pathPlan))), settings2);
            }
         }
      }
   }

    static PathTravelModes resolveTravelModes(PathfindingEngine self, PathTravelModes pathTravelModes, Vec3 vec, Vec3 vec2) {
      boolean flag = false;
      PathTravelModes pathTravelModes2 = self.resolveTravelModesNow(pathTravelModes);
      Vec3 vec3 = vec2;
      if (vec2 == null) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         vec3 = player != null ? player.position() : null;
      }

      boolean matched = (vec3 != null ? vec3.distanceTo(vec) : 0.0) < 16.0;
      if (pathTravelModes2.isWalk() && pathTravelModes2.isAotv() && !pathTravelModes2.isFly() && !pathTravelModes2.isEtherwarp() && matched) {
         return PathTravelModes.copyWithDefaults(pathTravelModes2, false, false, false, false, false, false, 55, null);
      } else {
         label91: {
            if (vec2 == null) {
               LocalPlayer player2 = MinecraftAccessor.getPlayer();
               boolean matched2;
               if (player2 == null) {
                  matched2 = false;
               } else {
                  LocalPlayer player3 = player2;
                  matched2 = player3.getAbilities().flying && player3.getDeltaMovement().horizontalDistance() > 0.3;
               }

               if (matched2) {
                  flag = true;
                  break label91;
               }
            }

            flag = false;
         }

         boolean matched3 = flag;
         return pathTravelModes2.isFly() && pathTravelModes2.isAotv() && matched && matched3
            ? PathTravelModes.copyWithDefaults(pathTravelModes2, false, false, false, false, false, false, 55, null)
            : pathTravelModes2;
      }
   }

    static PathPlan resolvePlan(PlanRequest planRequest, DoubleRef doubleRef, int idx) {
      long nowNanos = System.nanoTime();
      PathPlan pathPlan = PathPlanner.INSTANCE
         .computePlan(
            PlanRequest.copyWithDefaults(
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
               SearchBudget.copyWithDefaults(planRequest.getBudget(), idx, 0, 0, 6, null),
               16777215,
               null
            )
         );
      doubleRef.element = (double)(System.nanoTime() - nowNanos) / 1000000.0;
      return pathPlan;
   }

    static void dispatchNoPlayer(PathfindingEngine self, SpatialTarget spatialTarget, PathTravelModes pathTravelModes, PathfindingEngine.Settings settings2, Function1 callback, Function1 callback2) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         callback.invoke("No player");
      } else {
         LocalPlayer player2 = player;
         String str = self.formatNoPlayer(pathTravelModes);
         if (str != null) {
            String text = str;
            callback.invoke(text);
         } else {
            Vec3 targetPosition2 = spatialTarget.getTargetPosition();
            Vec3 vec = player2.position();
            PlanRequest planRequest = PathPlanner.buildRequestDefault(
               PathPlanner.INSTANCE,
               new PathPlanner.Target(targetPosition2, PathfindingEngine.resolveTravelModes(self, pathTravelModes, targetPosition2, null, 4, null), self.resolveSettings(settings2)),
               settings2,
               null,
               null,
               12,
               null
            );
            DoubleRef doubleRef = new DoubleRef();
            PathSearchExecutor.resolveSearchHandle(
               PathSearchExecutor.INSTANCE,
               "plan preview",
               ((kotlin.jvm.functions.Function1) number -> PathfindingEngine.resolvePlan(planRequest, doubleRef, ((java.lang.Number) number).intValue())),
               null,
               planRequest.getBudget().getTimeoutMs(),
               ((kotlin.jvm.functions.Function0) () -> PathfindingEngine.formatText(planRequest)),
               false,
               ((kotlin.jvm.functions.Function1) pathPlan -> PathfindingEngine.dispatchHandlerCallback(callback, callback2, vec, doubleRef, (PathPlan) pathPlan)),
               36,
               null
            );
         }
      }
   }

    static PathfindingEngine.Settings resolveSettings(PathfindingEngine self) {
      int idx = PathfindingEngine.counter;
      return PathfindingEngine.Settings.copyWithDefaults(
         PathfindingEngine.settings,
         ((Runnable) () -> PathfindingEngine.handlePathfindingEngineNow(idx)),
         ((kotlin.jvm.functions.Function1) str -> PathfindingEngine.handleText(idx, (java.lang.String) str)),
         null,
         0.0,
         null,
         null,
         0.0,
         false,
         0L,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         false,
         131068,
         null
      );
   }

    static PathResult resolveWalkRoute(PathfindingEngine pathfindingEngine, Vec3 vec, Vec3 vec2, long longVal, Vec3 vec3, Vec3 vec4, boolean flag, boolean flag2, int idx, Object obj) {
      if ((idx & 4) != 0) {
         longVal = DurationKt.toDuration(3, DurationUnit.SECONDS);
      }

      if ((idx & 8) != 0) {
         vec3 = null;
      }

      if ((idx & 16) != 0) {
         vec4 = null;
      }

      if ((idx & 32) != 0) {
         flag = PathfindingSettingsFeature.INSTANCE.getPathSmoothing();
      }

      if ((idx & 64) != 0) {
         flag2 = false;
      }

      return pathfindingEngine.resolveWalkRoute(vec, vec2, longVal, vec3, vec4, flag, flag2);
   }

    static void handlePathOptionsAlt(PathfindingEngine self, SpatialTarget spatialTarget, PathTravelModes pathTravelModes, PathfindingEngine.Settings settings2) {
      PathPlanner.Target travelModeGrouping = PathPlanExecutor.INSTANCE.getTravelModeGrouping();
      Vec3 targetPosition2 = spatialTarget.getTargetPosition();
      PathTravelModes pathTravelModes2 = PathfindingEngine.resolveTravelModes(self, pathTravelModes, targetPosition2, null, 4, null);
      boolean flag = pathTravelModes2.isWalkOnly()
         && (settings2.getWalk().getMaxY() != null || MovementPathExecutor.INSTANCE.isPathGoal(new VecPathTarget(targetPosition2), settings2));
      if (self.hasPathfindingEngine()
         && PathfindingEngine.warpSettings == null
         && !Objects.equals(spatialTarget, PathfindingEngine.pathOptions)
         && Objects.equals(pathTravelModes, PathfindingEngine.activeTravelModes)
         && travelModeGrouping != null
         && travelModeGrouping.getStages().isEmpty()
         && Objects.equals(PathPlanExecutor.INSTANCE.getTravelModes(), pathTravelModes2)
         && travelModeGrouping.getRadius() == self.resolveSettings(settings2)
         && !flag) {
         PathfindingEngine.pathOptions = spatialTarget;
         PathfindingEngine.settings = settings2;
         PathfindingEngine.targetPosition = targetPosition2;
         PathPlanExecutor.INSTANCE.settings(self.resolveSettings());
         PathPlanExecutor.INSTANCE.setPosition(targetPosition2);
      } else {
         PathfindingEngine.handlePathfindingEngineAlt(self, spatialTarget, pathTravelModes, settings2, null, 8, null);
      }
   }

    static Unit handleBooleanRef(BooleanRef booleanRef, DungeonRouteSegmentProvider dungeonRouteSegmentProvider, EtherwarpPlanResult etherwarpPlanResult, WarpSettings warpSettings2, PathPlan pathPlan) {
      EtherwarpPlanResult etherwarpPlanResult2 = PathfindingEngine.INSTANCE.resolveComponent(pathPlan);
      PathfindingEngine.component = etherwarpPlanResult2;
      booleanRef.element = pathPlan.isFound();
      if (!pathPlan.isFound() && dungeonRouteSegmentProvider != null) {
         return Unit.INSTANCE;
      } else {
         if (etherwarpPlanResult != null) {
            Function1 onFallback = warpSettings2.getOnFallback();
            if (onFallback != null) {
               onFallback.invoke(etherwarpPlanResult);
            }
         }

         Function1 activeHandlerCallback = warpSettings2.getActiveHandlerCallback();
         if (activeHandlerCallback != null) {
            activeHandlerCallback.invoke(etherwarpPlanResult2);
         }

         return Unit.INSTANCE;
      }
   }

    static Unit dispatchHandlerCallback(Function1 callback, Function1 callback2, Vec3 vec, DoubleRef doubleRef, PathPlan pathPlan) {
      if (pathPlan == null) {
         callback.invoke("The plan search failed: it threw");
         return Unit.INSTANCE;
      } else {
         List segments = pathPlan.getSegments();
         PathSearchStatus stop = pathPlan.getStop();
         Float ticks = pathPlan.getTicks();
         float amount = ticks.floatValue();
         PathSearchStatus pathSearchStatus = stop;
         List list = segments;
         boolean flag = amount >= 0.0F;
         Float amount2 = flag ? ticks : null;
         int expanded = pathPlan.getExpanded();
         double element = doubleRef.element;
         int idx = expanded;
         Float amount3 = amount2;
         callback2.invoke(new PathfindingEngine.Preview(vec, list, pathSearchStatus, amount3, idx, element));
         return Unit.INSTANCE;
      }
   }

    static WalkPath resolveWalkPath(PathfindingEngine pathfindingEngine, Vec3 vec, List list, float floatVal, int idx, boolean flag, boolean flag2, int index, Object obj) {
      if ((index & 4) != 0) {
         floatVal = 0.0F;
      }

      if ((index & 8) != 0) {
         idx = 0;
      }

      if ((index & 16) != 0) {
         flag = PathfindingSettingsFeature.INSTANCE.getParkour();
      }

      if ((index & 32) != 0) {
         flag2 = false;
      }

      return pathfindingEngine.resolveWalkPath(vec, list, floatVal, idx, flag, flag2);
   }

    static void handleWarpSettings(PathfindingEngine self, WarpSettings warpSettings2, EtherwarpPlanResult etherwarpPlanResult, EtherwarpPlanResult etherwarpPlanResult2, String str) {
      if (etherwarpPlanResult2 != null) {
         Function1 onFallback = warpSettings2.getOnFallback();
         if (onFallback != null) {
            onFallback.invoke(etherwarpPlanResult2);
         }
      }

      Function1 activeHandlerCallback = warpSettings2.getActiveHandlerCallback();
      if (activeHandlerCallback != null) {
         activeHandlerCallback.invoke(etherwarpPlanResult);
      }

      NebulaChatLogger.processTextPrimary("Etherwarp path failed: " + str);
      activeHandlerCallback = warpSettings2.getHandlerCallback();
      if (activeHandlerCallback != null) {
         activeHandlerCallback.invoke(str);
      }
   }

    static String formatNoPlayer(PathfindingEngine self, PathTravelModes pathTravelModes) {
      return MinecraftAccessor.getPlayer() == null
         ? "No player"
         : (
            !pathTravelModes.isWalk() && !pathTravelModes.isFly() && !pathTravelModes.isEtherwarp() && !pathTravelModes.isAotv()
               ? "No way to travel: walking, flying and teleports are all off"
               : (
                  pathTravelModes.isFly() && !self.hasPathfindingEngineSafe()
                     ? "Can't fly here"
                     : (
                        (pathTravelModes.isEtherwarp() || pathTravelModes.isWarpAtEnd()) && !self.hasPathfindingEngineDirect()
                           ? "No Aspect of the Void with Etherwarp Conduit in the hotbar"
                           : (pathTravelModes.isAotv() && !self.shouldPathfindingEngineNow() ? "No Aspect of the Void or End in the hotbar" : null)
                     )
               )
         );
   }

    static void handlePathfindingEngineAlt(PathfindingEngine pathfindingEngine, SpatialTarget spatialTarget, PathTravelModes pathTravelModes, PathfindingEngine.Settings settings2, PathfindingEngine.PrefetchedTrip prefetchedTrip, int idx, Object obj) {
      if ((idx & 2) != 0) {
         pathTravelModes = new PathTravelModes(false, false, false, false, false, false, 63, null);
      }

      if ((idx & 4) != 0) {
         settings2 = new PathfindingEngine.Settings(null, null, null, 0.0, null, null, 0.0, false, 0L, null, null, null, null, null, null, null, false, 131071, null);
      }

      if ((idx & 8) != 0) {
         prefetchedTrip = null;
      }

      pathfindingEngine.handlePathOptions(spatialTarget, pathTravelModes, settings2, prefetchedTrip);
   }

    static Vec3 resolvePosition(PathfindingEngine self, List list) {
      EtherwarpTarget etherwarpTarget = (EtherwarpTarget)CollectionsKt.lastOrNull(list);
      if (etherwarpTarget == null) {
         return null;
      } else {
         EtherwarpTarget etherwarpTarget2 = etherwarpTarget;
         BlockPos pos = (BlockPos)CollectionsKt.firstOrNull(etherwarpTarget2.getBlocks());
         if (pos != null) {
            BlockPos pos2 = pos;
            return WorldUtils.topCenterOf(pos2);
         } else {
            AABB bounds = (AABB)CollectionsKt.firstOrNull(etherwarpTarget2.getRegions());
            return bounds != null ? bounds.getCenter() : null;
         }
      }
   }

    static Unit handleBooleanRef(int idx, BooleanRef booleanRef, DungeonRouteSegmentProvider dungeonRouteSegmentProvider, EtherwarpPathConfig etherwarpPathConfig, WarpSettings warpSettings2, String str) {
      if (idx == PathfindingEngine.counter) {
         PathfindingEngine.warpSettings = null;
         if (!booleanRef.element && dungeonRouteSegmentProvider != null) {
            PathfindingEngine.INSTANCE.handleComponent(dungeonRouteSegmentProvider, etherwarpPathConfig, warpSettings2, null, PathfindingEngine.component);
         } else {
            NebulaChatLogger.processTextPrimary("Etherwarp path failed: " + str);
            Function1 handlerCallback = warpSettings2.getHandlerCallback();
            if (handlerCallback != null) {
               handlerCallback.invoke(str);
            }
         }
      }

      return Unit.INSTANCE;
   }

    static boolean canPathfindingEngine(PathfindingEngine pathfindingEngine, Vec3 vec, Vec3 vec2, int idx, float floatVal, boolean flag, int index, Object obj) {
      if ((index & 4) != 0) {
         idx = 32000;
      }

      if ((index & 8) != 0) {
         floatVal = 0.0F;
      }

      if ((index & 16) != 0) {
         flag = false;
      }

      return pathfindingEngine.canPosition(vec, vec2, idx, floatVal, flag);
   }
}
