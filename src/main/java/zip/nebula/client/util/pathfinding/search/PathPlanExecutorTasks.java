package zip.nebula.client.util.pathfinding.search;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.Grouping;
import kotlin.collections.GroupingKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.qol.action.ZeroPingEtherwarpController;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.rotation.core.RotationTimingCalculator;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.aotv.AotvChainExecutor;
import zip.nebula.client.util.pathfinding.aotv.AotvTeleport;
import zip.nebula.client.util.pathfinding.engine.ModeWeights;
import zip.nebula.client.util.pathfinding.engine.PathPoint;
import zip.nebula.client.util.pathfinding.engine.PathReplanCoordinator;
import zip.nebula.client.util.pathfinding.engine.PathSegment;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfinderSessionLogger;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PlayerPostureState;
import zip.nebula.client.util.pathfinding.engine.ReplanContext;
import zip.nebula.client.util.pathfinding.engine.StaticSpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SurfaceInfo;
import zip.nebula.client.util.pathfinding.engine.VecPathTarget;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpTeleport;
import zip.nebula.client.util.pathfinding.etherwarp.ZeroPingEtherwarpExecutor;
import zip.nebula.client.util.pathfinding.flight.FlightSegmentExecutor;
import zip.nebula.client.util.pathfinding.grid.PathNode;
import zip.nebula.client.util.pathfinding.physics.MovementInputDriver;
import zip.nebula.client.util.pathfinding.physics.MovementPathExecutor;
import zip.nebula.client.util.pathfinding.walk.PathWalkerBridge;

/** Extracted helper routines for {@link PathPlanExecutor}. */
final class PathPlanExecutorTasks {
    private PathPlanExecutorTasks() {}

    static void updatePlanExecutorDirect(PathPlanExecutor self) {
      boolean flag = false;
      boolean matched = false;
      if (PathPlanExecutor.nextActive) {
         PathPlanExecutor.handlePathPlanExecutor(self, "the goal moved", false, null, false, null, 30, null);
      } else {
         if (PathPlanExecutor.plan != null) {
            List segments = PathPlanExecutor.plan.getSegments();
            if (segments != null) {
               PathSegment orNull = (PathSegment)CollectionsKt.getOrNull(segments, PathPlanExecutor.counter);
               if (orNull != null) {
                  PathSegment pathSegment = orNull;
                  if (PathPlanExecutor.activePlanSession == null) {
                     return;
                  }

                  PathfindingEngine.Settings settings;
                  label134: {
                     settings = PathPlanExecutor.activePlanSession;
                     if (PathPlanExecutor.plan != null) {
                        segments = PathPlanExecutor.plan.getSegments();
                        if (segments != null) {
                           flag = PathPlanExecutor.counter == CollectionsKt.getLastIndex(segments);
                           break label134;
                        }
                     }

                     flag = false;
                  }

                  boolean matched2 = flag;
                  if ((pathSegment instanceof PathSegment.Aotv || pathSegment instanceof PathSegment.Fly) && ZeroPingEtherwarpController.INSTANCE.isPendingQueue()) {
                     PathPlanExecutor.pendingActive = true;
                     return;
                  }

                  PathPlanExecutor.latestCounter++;
                  int idx = PathPlanExecutor.latestCounter;
                  PathPlanExecutor.vecPathTarget = null;
                  if (!(pathSegment instanceof PathSegment.Walk)) {
                     MovementPathExecutor.INSTANCE.stopIfRunning();
                  }

                  if (!(pathSegment instanceof PathSegment.Fly)) {
                     FlightSegmentExecutor.INSTANCE.stopIfRunning();
                  }

                  if (!(pathSegment instanceof PathSegment.Etherwarp)) {
                     EtherwarpExecutorTask.INSTANCE.stopIfRunning();
                     ZeroPingEtherwarpExecutor.INSTANCE.stopIfRunning();
                  }

                  if (!(pathSegment instanceof PathSegment.Aotv)) {
                     AotvChainExecutor.INSTANCE.stopIfRunning();
                  }

                  VecPathTarget vecPathTarget2;
                  label117: {
                     switch ((Object) (pathSegment)) {
                        case zip.nebula.client.util.pathfinding.engine.PathSegment.Walk _ -> {
      if (((PathSegment.Walk)pathSegment).getPoints().isEmpty()) {
                              self.updatePlanExecutorCached();
                              return;
                           }
      label112: {
                              LocalPlayer player = MinecraftAccessor.getPlayer();
                              if (player != null) {
                                 Abilities abilities = player.getAbilities();
                                 if (abilities != null) {
                                    matched = abilities.flying;
                                    break label112;
                                 }
                              }

                              matched = false;
                           }
      if (matched) {
                              PathfinderSessionLogger.INSTANCE.applyText("Still flying at walk segment " + (PathPlanExecutor.counter + 1) + ": sinking out of flight first");
                              PathPlanExecutor.selectedIndex = idx;
                              PathPlanExecutor.targetCounter = 0;
                              MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, false, true, null, 79, null);
                              return;
                           }
      vecPathTarget2 = self.resolveVecPathTarget((PathSegment.Walk)pathSegment, matched2);
      PathPlanExecutor.vecPathTarget = vecPathTarget2;
      PathPlanExecutor.pendingCounter = idx;
      PathPlanExecutor.walkerBridgeImpl.setPathGoal(vecPathTarget2);
      if (PathPlanExecutor.pathReplanCoordinator == null) {
                              break label117;
                           }
      MovementPathExecutor.WalkPlanContext walkPlanContext = PathPlanExecutor.pathReplanCoordinator.resolveComponent(
                              vecPathTarget2, (PathSegment.Walk)pathSegment, PathPlanExecutor.walkerBridgeImpl, FlightSegmentExecutor.INSTANCE.getWalkConfig()
                           );
      if (walkPlanContext == null) {
                              break label117;
                           }
      MovementPathExecutor.WalkPlanContext walkPlanContext2 = walkPlanContext;
      MovementPathExecutor.INSTANCE.handleWalkPlanContext(walkPlanContext2, self.resolveActivePlanSession(settings, matched2, self.hasPlanExecutorSafe(), idx));
                        }
                        case zip.nebula.client.util.pathfinding.engine.PathSegment.Fly _ -> {
      if (((PathSegment.Fly)pathSegment).getPoints().size() < 2) {
                              self.updatePlanExecutorCached();
                              return;
                           }
      FlightSegmentExecutor.INSTANCE
                              .handleFly((PathSegment.Fly)pathSegment, self.resolveTravelMode(idx, matched2, MovementPathExecutor.INSTANCE.getWalkConfig(), false));
                        }
                        case zip.nebula.client.util.pathfinding.engine.PathSegment.Etherwarp _ -> {
      if (settings.getEtherwarp().isActive()) {
                              self.handleEtherwarpNow((PathSegment.Etherwarp)pathSegment, settings, matched2, idx);
                           } else {
                              self.handleEtherwarp((PathSegment.Etherwarp)pathSegment, settings, matched2, idx);
                           }
                        }
                        case zip.nebula.client.util.pathfinding.engine.PathSegment.Aotv _ -> {
      if (((PathSegment.Aotv)pathSegment).getTeleports().isEmpty()) {
                              self.updatePlanExecutorCached();
                              return;
                           }
      AotvChainExecutor.INSTANCE
                              .handleItems(
                                 ((PathSegment.Aotv)pathSegment).getTeleports(), self.resolveTravelModeGrouping((PathSegment.Aotv)pathSegment, settings, PathPlanExecutor.counter, idx)
                              );
                        }
                        case null, default -> {
      throw new NoWhenBranchMatchedException();
                        }
                     }

                     return;
                  }

                  self.handleThe(PathPlanExecutor.TravelMode.WALK, "No walk to " + vecPathTarget2.getTargetPosition());
                  return;
               }
            }
         }

         self.updatePlanExecutor();
      }
   }

    static void handlePlan(PathPlanExecutor self, PathPlan pathPlan, Function1 callback) {
      PathPlanExecutor.active = false;
      boolean flag = PathPlanExecutor.secondaryActive;
      PathPlanExecutor.secondaryActive = false;
      if (!flag || pathPlan.isFound() || !self.canPlan(pathPlan)) {
         if (!self.isPlan(pathPlan, callback)) {
            if (PathPlanExecutor.handlerCallback != null) {
               Function1 callback2 = PathPlanExecutor.handlerCallback;
               PathPlanExecutor.handlerCallback = null;
               callback2.invoke(pathPlan);
               if (!PathPlanExecutor.INSTANCE.isRunning()) {
                  return;
               }
            }

            if (PathPlanExecutor.activePlanSession != null) {
               Function1 activeHandlerCallback2 = PathPlanExecutor.activePlanSession.getActiveHandlerCallback();
               if (activeHandlerCallback2 != null) {
                  Function1 callback3 = activeHandlerCallback2;
                  callback3.invoke(pathPlan);
                  if (!PathPlanExecutor.INSTANCE.isRunning()) {
                     return;
                  }
               }
            }

            PathSearchStatus stop = pathPlan.getStop();
            String label2 = pathPlan.getStop().getLabel();
            int count = pathPlan.getSegments().size();
            String str = "%.0f";
            Object[] objs = new Object[]{pathPlan.getTicks()};
            String formatted = String.format(str, objs);
            int expanded = pathPlan.getExpanded();
            String text = formatted;
            int idx = count;
            String text2 = label2;
            PathSearchStatus pathSearchStatus = stop;
            PathfinderSessionLogger.INSTANCE.applyText("Plan " + pathSearchStatus + " (" + text2 + "): " + idx + " segments, " + text + " ticks, " + expanded + " expanded");
            PathfinderSessionLogger.INSTANCE.applyText("  mode mix: " + self.formatText(pathPlan));
            Iterable segments = pathPlan.getSegments();
            int index = 0;

            for (Object item : segments) {
               int index2 = index++;
               if (index2 < 0) {
                  CollectionsKt.throwIndexOverflow();
               }

               PathSegment pathSegment = (PathSegment)item;
               PathfinderSessionLogger.INSTANCE.applyText("  segment " + (index2 + 1) + ": " + PathPlanExecutor.INSTANCE.formatTextSecondary(pathSegment));
            }

            if (pathPlan.isFound()) {
               LocalPlayer player = MinecraftAccessor.getPlayer();
               boolean matched;
               if (player != null) {
                  LocalPlayer player2 = player;
                  matched = self.canLocalPlayer(player2);
               } else {
                  matched = false;
               }

               if (matched) {
                  PathPlanExecutor.currentActive = false;
               }

               int index3 = PathPlanExecutor.latestCounter++;
               if (pathPlan.getSegments().isEmpty()) {
                  self.updatePlanExecutorFallback();
               } else {
                  PathPlanExecutor.plan = pathPlan;
                  PathPlanExecutor.counter = 0;
                  PathPlanExecutor.activeCounter = 0;
                  PathSegment pathSegment2 = (PathSegment)CollectionsKt.first(pathPlan.getSegments());
                  if (PathPlanExecutor.activePlanSession != null) {
                     PathfindingEngine.Settings settings = PathPlanExecutor.activePlanSession;
                     if (callback != null && pathSegment2 instanceof PathSegment.Walk && MovementPathExecutor.INSTANCE.isRunning()) {
                        boolean matched2 = pathPlan.getSegments().size() == 1;
                        VecPathTarget vecPathTarget2 = self.resolveVecPathTarget((PathSegment.Walk)pathSegment2, matched2);
                        if (PathPlanExecutor.pathReplanCoordinator != null) {
                           MovementPathExecutor.WalkPlanContext walkPlanContext = PathReplanCoordinator.resolveComponent(
                              PathPlanExecutor.pathReplanCoordinator, vecPathTarget2, (PathSegment.Walk)pathSegment2, PathPlanExecutor.walkerBridgeImpl, null, 8, null
                           );
                           if (walkPlanContext != null) {
                              MovementPathExecutor.WalkPlanContext walkPlanContext2 = walkPlanContext;
                              PathPlanExecutor.walkerBridgeImpl.setPathGoal(vecPathTarget2);
                              PathPlanExecutor.vecPathTarget = vecPathTarget2;
                              PathPlanExecutor.pendingCounter = PathPlanExecutor.latestCounter;
                              callback.invoke(walkPlanContext2.getWalkRoute());
                              if (MovementPathExecutor.INSTANCE.isRunning()) {
                                 MovementPathExecutor.INSTANCE.settingsNow(self.resolveActivePlanSession(settings, matched2, self.hasPlanExecutorSafe(), PathPlanExecutor.latestCounter));
                              }

                              if (PathPlanExecutor.nextActive) {
                                 PathPlanExecutor.handlePathPlanExecutor(self, "the goal moved", false, null, false, null, 30, null);
                              }

                              return;
                           }
                        }

                        self.handleThe(PathPlanExecutor.TravelMode.WALK, "No walk to " + vecPathTarget2.getTargetPosition());
                     } else {
                        self.updatePlanExecutorDirect();
                     }
                  }
               }
            } else if (PathPlanExecutor.nextActive) {
               PathPlanExecutor.handlePathPlanExecutor(self, "the goal moved", false, null, false, null, 30, null);
            } else if (pathPlan.getStop() == PathSearchStatus.BUDGET && pathPlan.getSegments().isEmpty() && PathPlanExecutor.cachedCounter < 2) {
               int index4 = PathPlanExecutor.cachedCounter++;
               PathPlanExecutor.handlePathPlanExecutor(self, "out of budget, its jumps worked out are kept", false, null, false, null, 30, null);
            } else {
               LocalPlayer player3 = MinecraftAccessor.getPlayer();
               if (PathPlanExecutor.currentActive && player3 != null && !self.canLocalPlayer(player3)) {
                  PathfinderSessionLogger.INSTANCE.applyText("No plan from the air: trying again once down");
                  PathPlanExecutor.primaryActive = true;
               } else {
                  PathPlanner.Target target = PathPlanExecutor.travelModeGrouping;
                  if (target != null && target.getModes().isWalkOnly() && player3 != null && (!(PathPlanExecutor.activePlanSession != null) || (PathPlanExecutor.activePlanSession.isShowNoPathError()))) {
                     NebulaChatLogger.processTextPrimary(
                        "Path is empty! Attempted to pathfind from " + self.formatTextAlt(player3.position()) + " to " + self.formatTextAlt(target.getGoal())
                     );
                  }

                  self.handleTextNow("No plan: " + pathPlan.getStop().getLabel());
               }
            }
         }
      }
   }

    static boolean isPlan(PathPlanExecutor self, PathPlan pathPlan, Function1 callback) {
      if (PathPlanExecutor.travelModeGrouping == null) {
         return false;
      } else {
         PathPlanner.Target target = PathPlanExecutor.travelModeGrouping;
         PathTravelModes modes = target.getModes();
         if ((PathPlanExecutor.activePlanSession != null ? PathPlanExecutor.activePlanSession.getNoMana() : null) == PathfindingEngine.FallbackAction.WALK
            && target.getStages().isEmpty()
            && (modes.isWalk() || modes.isWalkAtEnd() || modes.isFly())) {
            Iterable segments = pathPlan.getSegments();
            int idx = 0;

            for (Object item : segments) {
               int index;
               label119: {
                  PathSegment pathSegment = (PathSegment)item;
                  if (pathSegment instanceof PathSegment.Aotv) {
                     List teleports = (pathSegment instanceof PathSegment.Aotv ? (PathSegment.Aotv)pathSegment : null).getTeleports();
                     if (teleports != null) {
                        index = teleports.size();
                        break label119;
                     }
                  }

                  index = 0;
               }

               int index2 = index;
               idx += index2;
            }

            Iterable segments2 = pathPlan.getSegments();
            int index3 = 0;

            for (Object item2 : segments2) {
               int index4;
               label108: {
                  PathSegment pathSegment2 = (PathSegment)item2;
                  PathSegment.Etherwarp etherwarp = pathSegment2 instanceof PathSegment.Etherwarp ? (PathSegment.Etherwarp)pathSegment2 : null;
                  if (pathSegment2 instanceof PathSegment.Etherwarp) {
                     List teleports2 = etherwarp.getTeleports();
                     if (teleports2 != null) {
                        index4 = teleports2.size();
                        break label108;
                     }
                  }

                  index4 = 0;
               }

               int index5 = index4;
               index3 += index5;
            }

            if (idx == 0 && index3 == 0) {
               return false;
            } else {
               LocalPlayer player = MinecraftAccessor.getPlayer();
               if (player == null) {
                  return false;
               } else {
                  LocalPlayer player2 = player;
                  String[] strs = new String[]{"ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END"};
                  Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
                  if (intVal != null) {
                     index3 = intVal;
                     ItemStack itemStack = player2.getInventory().getItem(index3);
                     int index6;
                     if (idx > 0) {
                        Integer intVal2 = SkyBlockItemUtils.resolveCount(itemStack, true);
                        if (intVal2 == null) {
                           return false;
                        }

                        index6 = intVal2;
                     } else {
                        index6 = 0;
                     }

                     int index7 = index6;
                     int index8;
                     if (index3 > 0) {
                        Integer intVal3 = SkyBlockItemUtils.applyWithDefaults(itemStack, false, 1, null);
                        if (intVal3 == null) {
                           return false;
                        }

                        index8 = intVal3;
                     } else {
                        index8 = 0;
                     }

                     int index9 = index8;
                     int index10 = idx * index7 + index3 * index9;
                     if (!ActionBarStatsParser.INSTANCE.isCount(index10)) {
                        return false;
                     } else {
                        int countPrimary = ActionBarStatsParser.INSTANCE.getCountPrimary();
                        PathfinderSessionLogger.INSTANCE.applyText(
                           "Plan needs " + index10 + " mana for " + idx + " Instant Transmissions and " + index3 + " etherwarps, " + countPrimary + " left"
                        );
                        PathPlanExecutor.TravelMode[] travelModes2 = new PathPlanExecutor.TravelMode[]{PathPlanExecutor.TravelMode.ETHERWARP, PathPlanExecutor.TravelMode.AOTV};
                        self.handleItems(CollectionsKt.listOf(travelModes2), "Not enough mana for the plan's teleports", callback);
                        return true;
                     }
                  } else {
                     return false;
                  }
               }
            }
         } else {
            return false;
         }
      }
   }

    static AotvChainExecutor.Settings resolveTravelModeGrouping(PathPlanExecutor self, PathSegment.Aotv aotv, PathfindingEngine.Settings settings, int idx, int offset) {
      boolean flag = false;
      Vec3 vec2 = null;
      BlockPos pos = null;
      List list = PathPlanExecutor.plan != null ? PathPlanExecutor.plan.getSegments() : null;
      if (list == null) {
         list = CollectionsKt.emptyList();
      }

      List list2;
      boolean matched;
      int index;
      label77: {
         list2 = list;
         matched = idx == CollectionsKt.getLastIndex(list2);
         index = PathPlanner.INSTANCE.getTeleportDistance();
         if (PathPlanExecutor.travelModeGrouping != null) {
            PathTravelModes modes = PathPlanExecutor.travelModeGrouping.getModes();
            if (modes != null) {
               flag = modes.isFly();
               break label77;
            }
         }

         flag = false;
      }

      boolean matched2;
      label72: {
         matched2 = flag;
         if (PathPlanExecutor.travelModeGrouping != null) {
            vec2 = PathPlanExecutor.travelModeGrouping.getGoal();
            if (vec2 != null) {
               break label72;
            }
         }

         vec2 = ((AotvTeleport)CollectionsKt.last(aotv.getTeleports())).getFeet();
      }

      Vec3 vec3;
      boolean matched3;
      label61: {
         vec3 = vec2;
         matched3 = matched || CollectionsKt.getOrNull(list2, idx + 1) instanceof PathSegment.Walk;
         Object orNull = CollectionsKt.getOrNull(list2, idx + 1);
         PathSegment.Etherwarp etherwarp = orNull instanceof PathSegment.Etherwarp ? (PathSegment.Etherwarp)orNull : null;
         if (orNull instanceof PathSegment.Etherwarp) {
            list = etherwarp.getTeleports();
            if (list != null) {
               EtherwarpTeleport etherwarpTeleport = (EtherwarpTeleport)CollectionsKt.firstOrNull(list);
               if (etherwarpTeleport != null) {
                  pos = etherwarpTeleport.getTarget();
                  break label61;
               }
            }
         }

         pos = null;
      }

      BlockPos pos2 = pos;
      double rotationDurationModifier = settings.getAotv().getRotationDurationModifier();
      int delayMillis = settings.getAotv().getDelayMillis();
      List list3 = CollectionsKt.plus(settings.getBlacklistedAreas(), SpatialRegion.FACTORY.getIslandExclusionRegions());
      return new AotvChainExecutor.Settings(
         index,
         matched,
         vec3,
         matched3,
         pos2,
         rotationDurationModifier,
         delayMillis,
         list3,
         matched2,
         ((kotlin.jvm.functions.Function2) (number, boolVal) -> PathPlanExecutor.handlePlanExecutor(offset, KotlinReflectBridge.unboxInt(number), ((java.lang.Boolean) boolVal).booleanValue())),
         ((kotlin.jvm.functions.Function1) str -> PathPlanExecutor.handleText(offset, (java.lang.String) str)),
         ((kotlin.jvm.functions.Function1) vec -> PathPlanExecutor.handlePosition(offset, (Vec3) vec)),
         ((kotlin.jvm.functions.Function3) (vec, str, boolVal) -> PathPlanExecutor.collectItems(offset, (Vec3) vec, (java.lang.String) str, ((java.lang.Boolean) boolVal).booleanValue()))
      );
   }

    static boolean hasPlanExecutorNow(PathPlanExecutor self) {
      Vec3 vec = null;
      if (PathPlanExecutor.plan != null) {
         Object segments = PathPlanExecutor.plan.getSegments();
         if (segments != null) {
            List list = ((List) segments);
            Object orNull = CollectionsKt.getOrNull(list, PathPlanExecutor.counter);
            Object walk = ((PathSegment.Walk)(orNull)) instanceof PathSegment.Walk ? (orNull) : null;
            if ((((PathSegment.Walk)(orNull)) instanceof PathSegment.Walk ? (PathSegment.Walk)(orNull) : null) == null) {
               return false;
            }

            PathSegment.Walk walk2 = ((PathSegment.Walk) walk);
            Object orNull2 = CollectionsKt.getOrNull(list, PathPlanExecutor.counter + 1);
            Object aotv = ((PathSegment.Aotv)(orNull2)) instanceof PathSegment.Aotv ? (orNull2) : null;
            if ((((PathSegment.Aotv)(orNull2)) instanceof PathSegment.Aotv ? (PathSegment.Aotv)(orNull2) : null) != null) {
               segments = ((PathSegment.Aotv) aotv).getTeleports();
               if (segments != null) {
                  AotvTeleport aotvTeleport = (AotvTeleport)CollectionsKt.firstOrNull(((List) segments));
                  if (aotvTeleport != null) {
                     AotvTeleport aotvTeleport2 = aotvTeleport;
                     PathPoint pathPoint = (PathPoint)CollectionsKt.lastOrNull(walk2.getPoints());
                     if (pathPoint != null) {
                        Vec3 feet = pathPoint.getFeet();
                        if (feet != null) {
                           orNull = feet;
                           List points = walk2.getPoints();
                           ListIterator listIterator = points.listIterator(points.size());

                           while (true) {
                              if (listIterator.hasPrevious()) {
                                 Object obj = listIterator.previous();
                                 PathPoint pathPoint2 = (PathPoint)obj;
                                 if (!(Math.hypot(pathPoint2.getFeet().x - ((Vec3) orNull).x, pathPoint2.getFeet().z - ((Vec3) orNull).z) >= 3.0)) {
                                    continue;
                                 }

                                 segments = obj;
                                 break;
                              }

                              segments = null;
                              break;
                           }

                           label74: {
                              Object pathPoint3 = (segments);
                              if ((PathPoint)(segments) != null) {
                                 vec = ((PathPoint) pathPoint3).getFeet();
                                 if (vec != null) {
                                    break label74;
                                 }
                              }

                              vec = ((PathPoint)CollectionsKt.first(walk2.getPoints())).getFeet();
                           }

                           orNull2 = vec;
                           Vec3 vec2 = new Vec3(((Vec3) orNull).x - ((Vec3) orNull2).x, 0.0, ((Vec3) orNull).z - ((Vec3) orNull2).z);
                           Vec3 position = aotvTeleport2.getRotation().getPosition();
                           Vec3 vec3 = new Vec3(position.x, 0.0, position.z);
                           if (vec3.length() < 0.3) {
                              return true;
                           }

                           return vec2.length() > 0.001 && vec2.dot(vec3) >= vec2.length() * vec3.length() * PathPlanExecutor.THRESHOLD;
                        }
                     }

                     return false;
                  }
               }
            }

            return false;
         }
      }

      return false;
   }

    static String formatTextSecondary(PathPlanExecutor self, PathSegment pathSegment) {
      return switch ((Object) (pathSegment)) {
         case zip.nebula.client.util.pathfinding.engine.PathSegment.Walk _ -> {
            int count = ((PathSegment.Walk)pathSegment).getRaw().size();
            String str = "%.1f";
            Object[] objs = new Object[1];
            Iterable raw = ((PathSegment.Walk)pathSegment).getRaw();
            byte sizeDp = 0;
            int idx = count;
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(raw, 10));

            for (Object item : raw) {
               PathPoint pathPoint = (PathPoint)item;
               list.add(pathPoint.getFeet());
            }

            String text;
            String text2;
            label51: {
               List list2 = (List)list;
               objs[sizeDp] = self.resolveItems(list2);
               text = String.format(str, objs);
               PathPoint pathPoint2 = (PathPoint)CollectionsKt.firstOrNull(((PathSegment.Walk)pathSegment).getPoints());
               if (pathPoint2 != null) {
                  Vec3 feet = pathPoint2.getFeet();
                  if (feet != null) {
                     text2 = self.formatTextAlt(feet);
                     break label51;
                  }
               }

               text2 = null;
            }

            String text3;
            label46: {
               PathPoint pathPoint3 = (PathPoint)CollectionsKt.lastOrNull(((PathSegment.Walk)pathSegment).getPoints());
               if (pathPoint3 != null) {
                  Vec3 feet2 = pathPoint3.getFeet();
                  if (feet2 != null) {
                     text3 = self.formatTextAlt(feet2);
                     break label46;
                  }
               }

               text3 = null;
            }

            String text4 = text3;
            String text5 = text2;
            String text6 = text;
            yield "walk " + idx + " surfaces, " + text6 + " blocks, " + text5 + " to " + text4;
         }
         case zip.nebula.client.util.pathfinding.engine.PathSegment.Fly _ -> {
            int count2 = ((PathSegment.Fly)pathSegment).getPoints().size();
            String text7 = "%.1f";
            Object[] objs2 = new Object[]{self.resolveItems(((PathSegment.Fly)pathSegment).getPoints())};
            String formatted = String.format(text7, objs2);
            Vec3 vec = (Vec3)CollectionsKt.lastOrNull(((PathSegment.Fly)pathSegment).getPoints());
            String text8 = vec != null ? self.formatTextAlt(vec) : null;
            String text9 = ((PathSegment.Fly)pathSegment).isTakeoff() ? ", takes off" : "";
            String text10 = ((PathSegment.Fly)pathSegment).isLand() ? ", lands" : "";
            String text11 = text9;
            String text12 = text8;
            String text13 = formatted;
            int index = count2;
            yield "fly " + index + " points, " + text13 + " blocks to " + text12 + text11 + text10;
         }
         case zip.nebula.client.util.pathfinding.engine.PathSegment.Etherwarp _ -> "etherwarp "
         + ((PathSegment.Etherwarp)pathSegment).getTeleports().size()
         + " teleports: "
         + KotlinStringUtils.joinToString(((PathSegment.Etherwarp)pathSegment).getTeleports(), ", ", ((kotlin.jvm.functions.Function1) etherwarpTeleport -> PathPlanExecutor.formatCharSequence((EtherwarpTeleport) etherwarpTeleport)));
         case zip.nebula.client.util.pathfinding.engine.PathSegment.Aotv _ -> "aotv "
         + ((PathSegment.Aotv)pathSegment).getTeleports().size()
         + ": "
         + KotlinStringUtils.joinToString(((PathSegment.Aotv)pathSegment).getTeleports(), ", ", ((kotlin.jvm.functions.Function1) aotvTeleport -> PathPlanExecutor.formatCharSequenceAlt((AotvTeleport) aotvTeleport)));
         case null, default -> throw new NoWhenBranchMatchedException();
      };
   }

    static List collectItems(PathPlanExecutor self, Vec3 vec, String str, boolean flag) {
      if (PathPlanExecutor.travelModeGrouping == null) {
         return null;
      } else {
         PathPlanner.Target target = PathPlanExecutor.travelModeGrouping;
         if (PathPlanExecutor.activePlanSession == null) {
            return null;
         } else {
            PathfindingEngine.Settings settings = PathPlanExecutor.activePlanSession;
            if (self.hasPlanExecutor()) {
               PathfinderSessionLogger pathfinderSessionLogger;
               String text;
               label72: {
                  pathfinderSessionLogger = PathfinderSessionLogger.INSTANCE;
                  LocalPlayer player = MinecraftAccessor.getPlayer();
                  if (player != null) {
                     Vec3 vec2 = player.position();
                     if (vec2 != null) {
                        text = self.formatTextAlt(vec2);
                        break label72;
                     }
                  }

                  text = null;
               }

               pathfinderSessionLogger.applyText("On the goal at " + text + " as the teleports went off their spots: done");
               self.updatePlanExecutorFallback();
               return null;
            } else {
               boolean matched;
               label79: {
                  LocalPlayer player2 = MinecraftAccessor.getPlayer();
                  if (player2 != null) {
                     Abilities abilities = player2.getAbilities();
                     if (abilities != null) {
                        matched = abilities.flying;
                        break label79;
                     }
                  }

                  matched = false;
               }

               PlayerPostureState playerPostureState = matched ? PlayerPostureState.FLYING : (flag ? PlayerPostureState.STANDING : PlayerPostureState.FALLING);
               if (PathPlanExecutor.pathReplanCoordinator != null) {
                  PathPlan pathPlan = PathPlanExecutor.pathReplanCoordinator.resolvePlan(
                     target,
                     settings,
                     "teleports " + str,
                     new ReplanContext(vec, playerPostureState, PathPlanExecutor.counter, Rotation.COMPANION.getRotationSecondary())
                  );
                  if (pathPlan != null) {
                     PathPlan pathPlan2 = pathPlan;
                     Object obj = CollectionsKt.firstOrNull(pathPlan2.getSegments());
                     PathSegment.Aotv aotv = obj instanceof PathSegment.Aotv ? (PathSegment.Aotv)obj : null;
                     if (!(obj instanceof PathSegment.Aotv)) {
                        return null;
                     }

                     PathSegment.Aotv aotv2 = aotv;
                     if (!pathPlan2.isFound()) {
                        return null;
                     }

                     PathPlanExecutor.plan = pathPlan2;
                     PathPlanExecutor.counter = 0;
                     PathPlanExecutor.activeCounter = 0;
                     return aotv2.getTeleports();
                  }
               }

               return null;
            }
         }
      }
   }

    static void onStart(PathPlanExecutor self, ClientTickEvent.Start start) {
      if (self.isRunning()) {
         if (PathPlanExecutor.activeTargetPos != null) {
            BlockPos pos = PathPlanExecutor.activeTargetPos;
            PathPlanExecutor.activeTargetPos = null;
            PathPlanExecutor.INSTANCE.handleItLanded(pos);
         }

         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            if ((AotvChainExecutor.INSTANCE.isRunning() || PathPlanExecutor.active) && self.hasPlanExecutor()) {
               PathfinderSessionLogger.INSTANCE.applyText("On the goal at " + self.formatTextAlt(player2.position()) + " while the plan went on: done");
               self.updatePlanExecutorFallback();
            } else {
               ZeroPingEtherwarpController.Outcome outcome = PathPlanExecutor.currentActivePlanSession;
               if (outcome != null) {
                  if (!ZeroPingEtherwarpController.INSTANCE.checkTimestamp()) {
                     PathPlanExecutor.currentActivePlanSession = null;
                     PathfinderSessionLogger.INSTANCE.applyText("Going on from " + PathPlanExecutor.INSTANCE.formatTextAlt(player2.position()) + " after the failed prediction");
                     if (outcome == ZeroPingEtherwarpController.Outcome.NO_MANA) {
                        PathPlanExecutor.INSTANCE.updatePlanExecutorSafe();
                     } else {
                        PathPlanExecutor.INSTANCE.handleThe(PathPlanExecutor.TravelMode.ETHERWARP, "a predicted warp failed: " + outcome.getText());
                     }
                  }
               } else {
                  if (PathPlanExecutor.pendingActive && !ZeroPingEtherwarpController.INSTANCE.isPendingQueue()) {
                     PathPlanExecutor.pendingActive = false;
                     self.updatePlanExecutorDirect();
                  }

                  if (PathPlanExecutor.targetActive && !ZeroPingEtherwarpController.INSTANCE.isPendingQueue()) {
                     PathPlanExecutor.targetActive = false;
                     self.updatePlanExecutor();
                  }

                  if (self.isRunning()) {
                     if (PathPlanExecutor.selectedIndex >= 0) {
                        self.handleLocalPlayer(player2);
                     }

                     if (PathPlanExecutor.lastTimestamp != 0L) {
                        self.updatePlanExecutorNow();
                     }

                     if (self.isRunning() && PathPlanExecutor.primaryActive && self.canLocalPlayer(player2)) {
                        PathPlanExecutor.primaryActive = false;
                        PathPlanExecutor.handlePathPlanExecutor(self, "down after running out of mana", false, null, false, null, 30, null);
                     }

                     if (self.isRunning() && MovementPathExecutor.INSTANCE.isRunning() && PathPlanExecutor.vecPathTarget != null && !PathPlanExecutor.active) {
                        self.handleLocalPlayerNow(player2);
                     }
                  }
               }
            }
         }
      }
   }

    static Vec3 resolvePosition(PathPlanExecutor self) {
      if (PathPlanExecutor.plan != null) {
         List segments = PathPlanExecutor.plan.getSegments();
         if (segments != null) {
            List list = segments;
            Object orNull = CollectionsKt.getOrNull(list, PathPlanExecutor.counter);
            PathSegment.Walk walk = orNull instanceof PathSegment.Walk ? (PathSegment.Walk)orNull : null;
            if (!(orNull instanceof PathSegment.Walk)) {
               return null;
            }

            PathSegment.Walk walk2 = walk;
            PathSegment orNull2 = (PathSegment)CollectionsKt.getOrNull(list, PathPlanExecutor.counter + 1);
            Vec3 vec;
            switch ((Object) (orNull2)) {
               case zip.nebula.client.util.pathfinding.engine.PathSegment.Etherwarp _ -> {
      EtherwarpTeleport etherwarpTeleport = (EtherwarpTeleport)CollectionsKt.firstOrNull(((PathSegment.Etherwarp)orNull2).getTeleports());
      if (etherwarpTeleport != null) {
                     EtherwarpTeleport etherwarpTeleport2 = etherwarpTeleport;
                     vec = etherwarpTeleport2.getEye()
                        .add(etherwarpTeleport2.getRotation().getPosition().scale(etherwarpTeleport2.getEye().distanceTo(WorldUtils.centerOf(etherwarpTeleport2.getTarget()))));
                  } else {
                     vec = null;
                  }
               }
               case zip.nebula.client.util.pathfinding.engine.PathSegment.Aotv _ -> {
      AotvTeleport aotvTeleport = (AotvTeleport)CollectionsKt.firstOrNull(((PathSegment.Aotv)orNull2).getTeleports());
      if (aotvTeleport == null) {
                     return null;
                  }
      AotvTeleport aotvTeleport2 = aotvTeleport;
      PathPoint pathPoint = (PathPoint)CollectionsKt.lastOrNull(walk2.getPoints());
      if (pathPoint == null) {
                     return null;
                  }
      Vec3 feet = pathPoint.getFeet();
      if (feet == null) {
                     return null;
                  }
      Vec3 vec2 = feet.add(0.0, 1.62, 0.0);
      if (vec2 == null) {
                     return null;
                  }
      Vec3 vec3 = vec2;
      vec = vec3.add(aotvTeleport2.getRotation().getPosition().scale((double)PathPlanner.INSTANCE.getTeleportDistance()));
               }
               case null, default -> {
      vec = null;
               }
            }

            return vec;
         }
      }

      return null;
   }

    static String formatText(PathPlanExecutor self, PathPlan pathPlan) {
      CharSequence str = null;
      Iterable segments = pathPlan.getSegments();
      Map map = GroupingKt.eachCount(new PathPlanExecutor.TravelModeGrouping(segments));
      PlanMix mix = pathPlan.getMix();
      Pair[] pairs = new Pair[]{
         TuplesKt.to("walk", mix.getWalk()),
         TuplesKt.to("fly", mix.getFly()),
         TuplesKt.to("etherwarp", mix.getEtherwarp()),
         TuplesKt.to("aotv", mix.getAotv())
      };
      Iterable iterable = CollectionsKt.listOf(pairs);
      Collection list = new ArrayList();

      for (Object item : iterable) {
         Pair pair2 = (Pair)item;
         String text = (String)pair2.component1();
         float amount = ((Number)pair2.component2()).floatValue();
         if (amount > 0.0F || map.containsKey(text)) {
            list.add(item);
         }
      }

      Object modeWeights;
      label37: {
         str = KotlinStringUtils.joinToString((List)list, ", ", ((kotlin.jvm.functions.Function1) pair -> PathPlanExecutor.formatCharSequence(map, (kotlin.Pair) pair)));
         if (PathPlanExecutor.activePlanSession != null) {
            modeWeights = PathPlanExecutor.activePlanSession.getWeights();
            if (modeWeights != null) {
               break label37;
            }
         }

         modeWeights = ModeWeights.COMPANION.getDefault();
      }

      ModeWeights modeWeights2 = ((ModeWeights) modeWeights);
      Object text2 = str;
      if (((CharSequence) text2).length() == 0) {
         modeWeights = (("nothing"));
      } else {
         modeWeights = ((text2));
      }

      float walk = modeWeights2.getWalk();
      float aotv = modeWeights2.getAotv();
      float etherwarp = modeWeights2.getEtherwarp();
      float fly = modeWeights2.getFly();
      float warpAtEnd = modeWeights2.getWarpAtEnd();
      float amount2 = etherwarp;
      float amount3 = aotv;
      float amount4 = walk;
      return modeWeights + ", weights walk " + amount4 + ", aotv " + amount3 + ", etherwarp " + amount2 + ", shortcut " + warpAtEnd + ", fly " + fly;
   }
}
