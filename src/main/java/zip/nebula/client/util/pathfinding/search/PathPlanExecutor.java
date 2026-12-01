package zip.nebula.client.util.pathfinding.search;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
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
public final class PathPlanExecutor extends SubTaskBase {
   public static final PathPlanExecutor INSTANCE = new PathPlanExecutor();
   public static final double THRESHOLD = Math.cos(Math.toRadians(30.0));
   public static PathPlanner.Target travelModeGrouping;
   public static PathfindingEngine.Settings activePlanSession;
   public static PathReplanCoordinator pathReplanCoordinator;
   public static PathPlan plan;
   public static Function1 handlerCallback;
   public static int counter;
   public static int activeCounter;
   public static int currentCounter;
   public static Pair pairValue;
   public static int primaryCounter;
   public static BlockPos targetPos;
   public static int secondaryCounter;
   public static boolean active;
   public static boolean currentActive;
   public static boolean primaryActive;
   public static int cachedCounter;
   public static boolean secondaryActive;
   public static boolean cachedActive;
   public static long lastTimestamp;
   public static String label = "";
   public static int nextCounter;
   public static VecPathTarget vecPathTarget;
   public static int pendingCounter;
   public static boolean nextActive;
   public static BlockPos activeTargetPos;
   public static boolean pendingActive;
   public static boolean targetActive;
   public static final Function1 activeHandlerCallback = outcome -> PathPlanExecutor.handleOutcomeNow((ZeroPingEtherwarpController.Outcome) outcome);
   public static ZeroPingEtherwarpController.Outcome currentActivePlanSession;
   public static int selectedIndex = -1;
   public static int targetCounter;
   public static int latestCounter;
   public static PathTravelModes travelModes;
   public static final PathPlanExecutor.WalkerBridgeImpl walkerBridgeImpl = new PathPlanExecutor.WalkerBridgeImpl();

   public final PathTravelModes getTravelModes() {
      return travelModes;
   }

   void handleText(String str, boolean flag, ReplanContext replanContext, boolean flag2, Function1 callback) {
      if (travelModeGrouping != null) {
         PathPlanner.Target target = travelModeGrouping;
         if (activePlanSession != null) {
            PathfindingEngine.Settings settings = activePlanSession;
            if (pathReplanCoordinator != null) {
               PathReplanCoordinator pathReplanCoordinator2 = pathReplanCoordinator;
               LocalPlayer player = MinecraftAccessor.getPlayer();
               if (player == null) {
                  this.handleTextNow("No player");
               } else {
                  LocalPlayer player2 = player;
                  boolean matched = flag || nextActive;
                  nextActive = false;
                  pendingActive = false;
                  targetActive = false;
                  int idx = latestCounter++;
                  secondaryCounter++;
                  idx = secondaryCounter;
                  active = true;
                  Function0 action = () -> PathPlanExecutor.resolveReplanContext(replanContext, target, player2, flag2);
                  final int captured1 = idx;
                  pathReplanCoordinator2.handleTarget(target, settings, str, matched, action, ((kotlin.jvm.functions.Function1) pathPlan -> PathPlanExecutor.handlerCallback(captured1, callback, (PathPlan) pathPlan)));
               }
            }
         }
      }
   }

   public static final ReplanContext resolveReplanContext(ReplanContext replanContext, PathPlanner.Target target, LocalPlayer player, boolean flag) {
      ReplanContext replanContext2 = replanContext;
      if (replanContext == null) {
         replanContext2 = new ReplanContext(PathPlanner.INSTANCE.usesGridAlignment(target) ? PathSearchDiagnostics.INSTANCE.resolvePosition(target.getGoal()).getPosition() : player.position(), PathPlanner.INSTANCE.resolveStartStance(player, target.getModes()), flag);
      }

      return replanContext2;
   }

   public static final void handlePlanExecutor(int idx) {
      if (INSTANCE.isPlanExecutor(idx)) {
         int index = activeCounter++;
         INSTANCE.updatePlanExecutorDirect();
      }
   }

   public final int getCounter() {
      return counter;
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
        PathPlanExecutorTasks.onStart(this, start);
    }

   void handleLocalPlayer(LocalPlayer player) {
      if (selectedIndex != latestCounter) {
         this.updatePlanExecutorFast();
      } else if (!player.getAbilities().flying) {
         this.updatePlanExecutorFast();
         this.updatePlanExecutorDirect();
      } else {
         targetCounter++;
         if (targetCounter > 40) {
            this.updatePlanExecutorFast();
            this.handleThe(PathPlanExecutor.TravelMode.WALK, "still flying after sinking for 40 ticks");
         } else {
            MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, false, true, null, 79, null);
         }
      }
   }

   @Override
   public void stopTask() {
      this.handlePlanExecutor(false, false);
      super.stopTask();
   }

   public static final CharSequence formatCharSequence(EtherwarpTeleport etherwarpTeleport) {
      String str = etherwarpTeleport.getTarget().toShortString();
      String text = "%.1f";
      Object[] objs = new Object[]{etherwarpTeleport.getEye().distanceTo(etherwarpTeleport.getFeet())};
      return str + " (" + String.format(text, objs) + " blocks)";
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.handleActivePlanSession((PathPlanExecutor.ActivePlanSession)obj, (PathfindingEngine.Settings)obj2);
   }

   public static final CharSequence formatCharSequenceAlt(AotvTeleport aotvTeleport) {
      return INSTANCE.formatTextAlt(aotvTeleport.getFeet());
   }

   public static final Unit handlePlanExecutor(int idx, int index, boolean flag) {
      if (!INSTANCE.isPlanExecutor(idx)) {
         return Unit.INSTANCE;
      } else {
         if (!flag) {
            INSTANCE.updatePlanExecutorActive();
         } else if (INSTANCE.hasPlanExecutorDirect()) {
            handlePathPlanExecutor(INSTANCE, "aotv came down off the walk's start", false, null, false, null, 30, null);
         } else {
            INSTANCE.updatePlanExecutorCached();
         }

         return Unit.INSTANCE;
      }
   }

   void handleItLanded(BlockPos pos) {
      if (this.hasPlanExecutorFast()) {
         this.handleText("it landed on " + pos);
      } else {
         primaryCounter++;
         if (primaryCounter > 16) {
            handlePathPlanExecutor(this, CollectionsKt.listOf(PathPlanExecutor.TravelMode.ETHERWARP), "Warps keep landing off target", null, 4, null);
         } else {
            handlePathPlanExecutor(this, "etherwarp landed off target on " + pos, false, null, false, null, 30, null);
         }
      }
   }

   void handleItems(List list, String str, Function1 callback) {
      if (travelModeGrouping != null) {
         PathPlanner.Target target = travelModeGrouping;
         Iterable iterable = list;
         PathTravelModes modes = target.getModes();
         int idx = 0;
         PathTravelModes pathTravelModes = modes;

         for (Object item : iterable) {
            PathPlanExecutor.TravelMode travelMode2 = (PathPlanExecutor.TravelMode)item;
            pathTravelModes = (PathTravelModes)travelMode2.getHandlerCallback().invoke(pathTravelModes);
         }

         if (!target.getStages().isEmpty()) {
            this.handleTextNow(str);
         } else {
            PathTravelModes pathTravelModes2;
            if (!pathTravelModes.isFly() && !pathTravelModes.isEtherwarp() && !pathTravelModes.isAotv()) {
               if (!pathTravelModes.isWalk() && !pathTravelModes.isWalkAtEnd()) {
                  this.handleTextNow(str);
                  return;
               }

               pathTravelModes2 = new PathTravelModes(false, false, false, false, false, pathTravelModes.isWarpAtEnd(), 31, null);
            } else {
               pathTravelModes2 = pathTravelModes;
            }

            PathTravelModes pathTravelModes3 = pathTravelModes2;
            String formatted = KotlinStringUtils.joinToString(list, " or ", ((kotlin.jvm.functions.Function1) travelMode -> PathPlanExecutor.formatCharSequenceExtra((PathPlanExecutor.TravelMode) travelMode)));
            PathfinderSessionLogger.INSTANCE.applyText(str + ": going on without " + formatted);
            travelModeGrouping = PathPlanner.Target.copyWithDefaults(target, null, pathTravelModes3, 0.0F, null, null, 29, null);
            idx = secondaryCounter++;
            if (pathReplanCoordinator != null) {
               pathReplanCoordinator.updateReplanCoordinatorNow();
            }

            plan = null;
            currentCounter = 0;
            pairValue = null;
            primaryCounter = 0;
            targetPos = null;
            currentActive = true;
            handlePathPlanExecutor(this, "going on without " + formatted, false, null, false, callback, 14, null);
         }
      }
   }

   public static final Unit handleText(int idx, String str) {
      if (!INSTANCE.isPlanExecutor(idx)) {
         return Unit.INSTANCE;
      } else {
         if (Objects.equals(str, "The teleport's aim was never reached")) {
            INSTANCE.handleThe(PathPlanExecutor.TravelMode.AOTV, str);
         } else if (Objects.equals(str, "Not enough mana")) {
            INSTANCE.updatePlanExecutorSafe();
         } else {
            handlePathPlanExecutor(INSTANCE, CollectionsKt.listOf(PathPlanExecutor.TravelMode.AOTV), str, null, 4, null);
         }

         return Unit.INSTANCE;
      }
   }

   void updatePlanExecutor() {
      if (ZeroPingEtherwarpController.INSTANCE.isPendingQueue()) {
         targetActive = true;
      } else {
         PathSegment pathSegment;
         label28: {
            if (plan != null) {
               List segments = plan.getSegments();
               if (segments != null) {
                  pathSegment = (PathSegment)CollectionsKt.lastOrNull(segments);
                  break label28;
               }
            }

            pathSegment = null;
         }

         if (pathSegment instanceof PathSegment.Aotv && !this.isPlanExecutor()) {
            this.handleThe(PathPlanExecutor.TravelMode.AOTV, "the teleports came down off the goal");
         } else {
            this.updatePlanExecutorFallback();
         }
      }
   }

   public static final void handlePathPlanExecutor(PathPlanExecutor pathPlanExecutor, List list, Function1 callback) {
      pathPlanExecutor.dispatchItems(list, callback);
   }

   boolean hasPlanExecutor() {
      if (travelModeGrouping != null) {
         List stages = travelModeGrouping.getStages();
         if (stages != null) {
            return stages.isEmpty() && this.isPlanExecutor();
         }
      }

      return false && this.isPlanExecutor();
   }

   public static final Unit handlePosition(int idx, Vec3 vec) {
      if (INSTANCE.isPlanExecutor(idx)) {
         INSTANCE.handlePosition(vec);
      }

      return Unit.INSTANCE;
   }

   boolean hasPlanExecutorNow() {
        return PathPlanExecutorTasks.hasPlanExecutorNow(this);
    }

   void handlePlan(PathPlan pathPlan, Function1 callback) {
        PathPlanExecutorTasks.handlePlan(this, pathPlan, callback);
    }

   void handleFly(PathSegment.Fly fly) {
      int idx;
      Vec3 vec;
      Integer intVal;
      PathfinderSessionLogger pathfinderSessionLogger;
      int index;
      label35: {
         idx = counter++;
         activeCounter = 0;
         latestCounter++;
         idx = latestCounter;
         vecPathTarget = null;
         MovementPathExecutor.INSTANCE.stopIfRunning();
         pathfinderSessionLogger = PathfinderSessionLogger.INSTANCE;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         vec = player != null ? player.position() : null;
         index = counter + 1;
         if (plan != null) {
            List segments = plan.getSegments();
            if (segments != null) {
               intVal = segments.size();
               break label35;
            }
         }

         intVal = null;
      }

      boolean flag;
      label30: {
         Integer intVal2 = intVal;
         int index2 = index;
         Vec3 vec2 = vec;
         pathfinderSessionLogger.applyText("Rolling takeoff at " + vec2 + " into segment " + index2 + " of " + intVal2);
         if (plan != null) {
            List segments2 = plan.getSegments();
            if (segments2 != null) {
               flag = counter == CollectionsKt.getLastIndex(segments2);
               break label30;
            }
         }

         flag = false;
      }

      FlightSegmentExecutor.INSTANCE.handleFly(fly, this.resolveTravelMode(idx, flag, MovementPathExecutor.INSTANCE.getWalkConfig(), true));
   }

   void updatePlanExecutorNow() {
      nextCounter++;
      if (nextCounter % 10 == 0) {

         Object obj;
         try {
            obj = this;
            obj = KotlinResultUtils.of(NativePathfinderBridge.INSTANCE.getWalkIndexStatus());
         } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         String str = this.formatTextExtra((NativePathfinderBridge.WalkIndexStatus)(KotlinResultUtils.isFailure(obj) ? null : obj));
         boolean flag = System.currentTimeMillis() >= lastTimestamp;
         if (str == null || flag) {
            double value = (double)(System.currentTimeMillis() - lastTimestamp + 20000L) / 1000.0;
            lastTimestamp = 0L;
            String text;
            if (str == null) {
               String text2 = "%.1f";
               Object[] objs = new Object[]{value};
               text = "Hyperlane ready after " + String.format(text2, objs) + " s: planning once more";
            } else {
               String text3 = "%.1f";
               Object[] objs2 = new Object[]{value};
               text = "Still waiting after " + String.format(text3, objs2) + " s (" + str + "): planning once more anyway";
            }

            PathfinderSessionLogger.INSTANCE.applyText(text);
            if (pathReplanCoordinator != null) {
               pathReplanCoordinator.updateReplanCoordinatorNow();
            }

            handlePathPlanExecutor(this, "once Hyperlane was ready for the first plan", false, null, false, null, 30, null);
         }
      }
   }

   boolean hasPlanExecutorSafe() {
      PathSegment pathSegment;
      label34: {
         if (plan != null) {
            List segments = plan.getSegments();
            if (segments != null) {
               pathSegment = (PathSegment)CollectionsKt.getOrNull(segments, counter + 1);
               break label34;
            }
         }

         pathSegment = null;
      }

      PathSegment pathSegment2 = pathSegment;
      return (pathSegment2 instanceof PathSegment.Fly) && ((pathSegment2 instanceof PathSegment.Fly ? (PathSegment.Fly)pathSegment2 : null).isTakeoff());
   }

   void updatePlanExecutorSafe() {
      if (travelModeGrouping != null) {
         PathPlanner.Target target = travelModeGrouping;
         if ((activePlanSession != null ? activePlanSession.getNoMana() : null) != PathfindingEngine.FallbackAction.FAIL && target.getStages().isEmpty()) {
            NebulaChatLogger.processText("Out of mana, going on without teleports");
            PathPlanExecutor.TravelMode[] travelModes2 = new PathPlanExecutor.TravelMode[]{PathPlanExecutor.TravelMode.ETHERWARP, PathPlanExecutor.TravelMode.AOTV};
            handlePathPlanExecutor(this, CollectionsKt.listOf(travelModes2), "Not enough mana", null, 4, null);
         } else {
            this.handleTextNow("Not enough mana");
         }
      }
   }

   String formatText(PathPlan pathPlan) {
        return PathPlanExecutorTasks.formatText(this, pathPlan);
    }

   public static final void handlePlanExecutorNow(int idx) {
      if (INSTANCE.isPlanExecutor(idx)) {
         INSTANCE.updatePlanExecutorCached();
      }
   }

   public static final CharSequence formatCharSequenceExtra(PathPlanExecutor.TravelMode travelMode) {
      return travelMode.getLabel();
   }

   boolean hasPlanExecutorDirect() {
      PathSegment pathSegment;
      label58: {
         if (plan != null) {
            List segments = plan.getSegments();
            if (segments != null) {
               pathSegment = (PathSegment)CollectionsKt.getOrNull(segments, counter + 1);
               break label58;
            }
         }

         pathSegment = null;
      }

      PathSegment pathSegment2 = pathSegment;
      PathSegment.Walk walk = pathSegment2 instanceof PathSegment.Walk ? (PathSegment.Walk)pathSegment2 : null;
      if (!(pathSegment2 instanceof PathSegment.Walk)) {
         return false;
      } else {
         PathSegment.Walk walk2 = walk;
         PathPoint pathPoint = (PathPoint)CollectionsKt.firstOrNull(walk2.getPoints());
         if (pathPoint != null) {
            Vec3 feet = pathPoint.getFeet();
            if (feet != null) {
               Vec3 vec = feet;
               LocalPlayer player = MinecraftAccessor.getPlayer();
               if (player != null) {
                  Vec3 vec2 = player.position();
                  if (vec2 != null) {
                     Vec3 vec3 = vec2;
                     return Math.hypot(vec3.x - vec.x, vec3.z - vec.z) > 1.0 || Math.abs(vec3.y - vec.y) > 0.6;
                  }
               }

               return false;
            }
         }

         return false;
      }
   }

   public static final Unit handleText(int idx, String str, List list) {
      if (INSTANCE.isPlanExecutor(idx)) {
         INSTANCE.handleTextAlt(str, list);
      }

      return Unit.INSTANCE;
   }

   void handleOutcome(ZeroPingEtherwarpController.Outcome outcome) {
      String str;
      PathfinderSessionLogger pathfinderSessionLogger;
      String text;
      label15: {
         pathfinderSessionLogger = PathfinderSessionLogger.INSTANCE;
         text = outcome.getText();
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            Vec3 vec = player.position();
            if (vec != null) {
               str = this.formatTextAlt(vec);
               break label15;
            }
         }

         str = null;
      }

      pathfinderSessionLogger.applyText("A predicted warp failed (" + text + "): back at " + str);
      int idx = latestCounter++;
      idx = secondaryCounter++;
      active = false;
      pendingActive = false;
      targetActive = false;
      vecPathTarget = null;
      MovementPathExecutor.INSTANCE.stopIfRunning();
      EtherwarpExecutorTask.INSTANCE.stopIfRunning();
      ZeroPingEtherwarpExecutor.INSTANCE.stopIfRunning();
      currentActivePlanSession = outcome;
   }

   public static final void handlePlanExecutorSafe(int idx) {
      if (INSTANCE.isPlanExecutor(idx)) {
         INSTANCE.updatePlanExecutorCached();
      }
   }

   void handleEtherwarp(PathSegment.Etherwarp etherwarp, PathfindingEngine.Settings settings, boolean flag, int idx) {
      EtherwarpTeleport orNull = (EtherwarpTeleport)CollectionsKt.getOrNull(etherwarp.getTeleports(), activeCounter);
      if (orNull == null) {
         this.updatePlanExecutorCached();
      } else {
         EtherwarpTeleport etherwarpTeleport = orNull;
         boolean matched = activeCounter == CollectionsKt.getLastIndex(etherwarp.getTeleports());
         BlockPos target = etherwarpTeleport.getTarget();
         RotationSettings rotationSettings = new RotationSettings(settings.getEtherwarp().getThreshold());
         boolean matched2 = !matched || flag && settings.getEtherwarp().isHoldSneak();
         boolean matched3 = matched && (!flag || settings.getEtherwarp().isSwapBack());
         Rotation rotation = etherwarpTeleport.getRotation();
         Runnable task = () -> PathPlanExecutor.handlePlanExecutor(idx);
         Runnable task2 = () -> PathPlanExecutor.handleTheWarp(idx, etherwarpTeleport);
         Runnable task3 = () -> PathPlanExecutor.handlePlanExecutorFast(idx);
         Runnable task4 = () -> PathPlanExecutor.handleEtherwarpTeleportNow(idx, etherwarpTeleport);
         Runnable task5 = () -> PathPlanExecutor.handleEtherwarpTeleport(idx, etherwarpTeleport);
         Function1 callback = activeHandlerCallback;
         BlockPos pos2 = target;
         boolean isPredict = settings.getEtherwarp().isPredict();
         EtherwarpExecutorTask etherwarpExecutorTask = EtherwarpExecutorTask.INSTANCE;
         target = pos2;
         Function1 callback2 = isPredict ? callback : null;
         EtherwarpTeleport orNull2 = (EtherwarpTeleport)CollectionsKt.getOrNull(etherwarp.getTeleports(), activeCounter + 1);
         EtherwarpExecutorTask.EtherwarpAttempt etherwarpAttempt;
         if (orNull2 != null) {
            EtherwarpTeleport etherwarpTeleport2 = orNull2;
            EtherwarpExecutorTask.EtherwarpAttempt etherwarpAttempt2 = new EtherwarpExecutorTask.EtherwarpAttempt(etherwarpTeleport2.getTarget(), etherwarpTeleport.getEye(), etherwarpTeleport2.getRotation());
            etherwarpExecutorTask = EtherwarpExecutorTask.INSTANCE;
            target = pos2;
            etherwarpAttempt = etherwarpAttempt2;
         } else {
            etherwarpAttempt = null;
         }

         EtherwarpExecutorTask.EtherwarpAttempt etherwarpAttempt3 = etherwarpAttempt;
         etherwarpExecutorTask.handleBlockPos(
            target,
            new EtherwarpExecutorTask.EtherwarpSettings(rotationSettings, matched2, matched3, false, rotation, true, task, task2, ((kotlin.jvm.functions.Function1) pos -> PathPlanExecutor.handleBlockPosNow(idx, (BlockPos) pos)), task4, task5, task3, etherwarpAttempt3, callback2)
         );
      }
   }

   public static final Unit handleTextNow(int idx, String str) {
      if (INSTANCE.isPlanExecutor(idx)) {
         INSTANCE.handleThe(PathPlanExecutor.TravelMode.WALK, str);
      }

      return Unit.INSTANCE;
   }

   void handlePosition(Vec3 vec) {
      if (travelModeGrouping != null) {
         PathPlanner.Target target = travelModeGrouping;
         if (this.isRunning()) {
            currentCounter++;
            if (currentCounter > 8) {
               handlePathPlanExecutor(this, CollectionsKt.listOf(PathPlanExecutor.TravelMode.AOTV), "Instant Transmission refused too often", null, 4, null);
            } else {
               PathfinderSessionLogger.INSTANCE.applyText("Instant Transmission refused from " + this.formatTextAlt(vec) + ": no teleports from that block from now on");
               travelModeGrouping = PathPlanner.Target.copyWithDefaults(
                  target, null, null, 0.0F, null, CollectionsKt.plus(target.getNoTeleport(), new AABB(BlockPos.containing(vec))), 15, null
               );
               int idx = secondaryCounter++;
               if (pathReplanCoordinator != null) {
                  pathReplanCoordinator.updateReplanCoordinatorNow();
               }

               plan = null;
               handlePathPlanExecutor(this, "teleport refused", false, null, false, null, 30, null);
            }
         }
      }
   }

   public static final Unit handlePlan(int idx, int offset, PathPlan pathPlan, LocalPlayer player) {
      counter = idx;
      activeCounter = 0;
      latestCounter = offset;
      vecPathTarget = null;
      MovementPathExecutor.INSTANCE.stopIfRunning();
      int index = idx + 1;
      int count = pathPlan.getSegments().size();
      String str = INSTANCE.formatTextAlt(player.position());
      int index2 = count;
      int index3 = index;
      PathfinderSessionLogger.INSTANCE.applyText("PathSegment " + index3 + " of " + index2 + " launched mid-stride at " + str);
      return Unit.INSTANCE;
   }

   void updatePlanExecutorDirect() {
        PathPlanExecutorTasks.updatePlanExecutorDirect(this);
    }

   void handleEtherwarpNow(PathSegment.Etherwarp etherwarp, PathfindingEngine.Settings settings, boolean flag, int idx) {
      Iterable teleports = etherwarp.getTeleports();
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(teleports, 10));

      for (Object item : teleports) {
         EtherwarpTeleport etherwarpTeleport = (EtherwarpTeleport)item;
         list.add(new ZeroPingEtherwarpExecutor.Warp(etherwarpTeleport.getTarget(), etherwarpTeleport.getRotation()));
      }

      List list2 = (List)list;
      boolean matched = !flag || settings.getEtherwarp().isSwapBack();
      boolean matched2 = flag && settings.getEtherwarp().isHoldSneak();
      long lastTimestamp2 = settings.getEtherwarp().getLastTimestamp();
      Runnable task = () -> PathPlanExecutor.handlePlanExecutorNow(idx);
      Function1 callback = str -> PathPlanExecutor.handleTextDirect(idx, (java.lang.String) str);
      Function1 callback2 = pos -> PathPlanExecutor.handleBlockPos(idx, (BlockPos) pos);
      Function1 callback3 = activeHandlerCallback;
      Function1 callback4 = callback2;
      Function1 callback5 = callback;
      Runnable task2 = task;
      long val = lastTimestamp2;
      boolean matched3 = matched2;
      boolean matched4 = matched;
      List list3 = list2;
      boolean isPredict = settings.getEtherwarp().isPredict();
      Function1 callback6 = isPredict ? callback3 : null;
      Object obj = null;
      Function1 callback7 = callback6;
      ZeroPingEtherwarpExecutor.INSTANCE.handleItems(list3, new ZeroPingEtherwarpExecutor.Settings(matched4, matched3, val, task2, callback5, callback4, callback7, (DefaultConstructorMarker)obj));
   }

   PathfindingEngine.Settings resolveActivePlanSession(PathfindingEngine.Settings settings, boolean flag, boolean flag2, int idx) {
      return PathfindingEngine.Settings.copyWithDefaults(
         settings,
         ((Runnable) () -> PathPlanExecutor.handlePlanExecutorDirect(idx)),
         ((kotlin.jvm.functions.Function1) str -> PathPlanExecutor.handleTextNow(idx, (java.lang.String) str)),
         null,
         flag ? settings.getThreshold() : (flag2 ? 0.3 : 0.5),
         flag ? settings.getTargetPosition() : null,
         flag ? settings.getActiveTargetPosition() : this.resolvePosition(),
         !flag && this.hasPlanExecutorNow() ? 6.0 : settings.getActiveThreshold(),
         false,
         0L,
         flag2 && !flag
            ? WalkSettings.copyWithDefaults(
               settings.getWalk(), null, false, PathfindingEngine.SneakPolicy.NEVER, false, false, false, null, null, false, 0.0, null, 2043, null
            )
            : settings.getWalk(),
         null,
         null,
         null,
         null,
         null,
         null,
         false,
         130436,
         null
      );
   }

   void updatePlanExecutorFast() {
      if (selectedIndex >= 0) {
         selectedIndex = -1;
         targetCounter = 0;
         MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 79, null);
      }
   }

   void handleLocalPlayer(LocalPlayer player, PathPlan pathPlan) {
      Object orNull = CollectionsKt.getOrNull(pathPlan.getSegments(), counter);
      if (orNull instanceof PathSegment.Walk) {
         PathSegment.Walk walk = (orNull instanceof PathSegment.Walk ? (PathSegment.Walk)orNull : null);
         orNull = CollectionsKt.getOrNull(pathPlan.getSegments(), counter + 1);
         PathSegment.Aotv aotv = orNull instanceof PathSegment.Aotv ? (PathSegment.Aotv)orNull : null;
         if (aotv != null && !aotv.getTeleports().isEmpty()) {
            PathPoint pathPoint = (PathPoint)CollectionsKt.lastOrNull(walk.getPoints());
            if (pathPoint != null) {
               Vec3 feet = pathPoint.getFeet();
               if (feet != null) {
                  orNull = feet;
                  double value = Math.hypot(((Vec3)orNull).x - player.getX(), ((Vec3)orNull).z - player.getZ());
                  if (value > 6.0) {
                     return;
                  }

                  AotvChainExecutor.INSTANCE.updateChainExecutor();
                  if (!(value > 3.0) && !(player.getY() < ((Vec3)orNull).y - 1.0)) {
                     if (activePlanSession == null) {
                        return;
                     }

                     PathfindingEngine.Settings settings = activePlanSession;
                     int idx = counter + 1;
                     int index = latestCounter + 1;
                     AotvChainExecutor.INSTANCE
                        .canItems(
                           aotv.getTeleports(), this.resolveTravelModeGrouping(aotv, settings, idx, index), ((kotlin.jvm.functions.Function0) () -> PathPlanExecutor.handlePlan(idx, index, pathPlan, player))
                        );
                     return;
                  }

                  return;
               }
            }
         } else {
            if (!AotvChainExecutor.INSTANCE.isRunning()) {
               AotvChainExecutor.INSTANCE.stopIfRunning();
            }
         }
      }
   }

   void handleThe(PathPlanExecutor.TravelMode travelMode, String str) {
      if (this.isRunning()) {
         PathfinderSessionLogger.INSTANCE.applyText("The " + travelMode.getLabel() + " segment failed: " + str);
         if (travelMode == PathPlanExecutor.TravelMode.ETHERWARP && this.hasPlanExecutorFast()) {
            this.handleText(str);
         } else {
            currentCounter++;
            if (currentCounter > 8) {
               handlePathPlanExecutor(this, CollectionsKt.listOf(travelMode), "The " + travelMode.getLabel() + " segment failed too often: " + str, null, 4, null);
            } else {
               LocalPlayer player = MinecraftAccessor.getPlayer();
               BlockPos pos = player != null ? player.blockPosition() : null;
               if (pos != null && Objects.equals(pairValue, TuplesKt.to(travelMode, pos))) {
                  handlePathPlanExecutor(
                     this, CollectionsKt.listOf(travelMode), "The " + travelMode.getLabel() + " segment failed again from the same spot: " + str, null, 4, null
                  );
               } else {
                  Pair pair;
                  if (pos != null) {
                     pair = TuplesKt.to(travelMode, pos);
                  } else {
                     pair = null;
                  }

                  pairValue = pair;
                  handlePathPlanExecutor(this, travelMode.getLabel() + " segment failed", false, null, true, null, 22, null);
               }
            }
         }
      }
   }

   Vec3 resolvePosition() {
        return PathPlanExecutorTasks.resolvePosition(this);
    }

   public static final Unit handleTextSafe(int idx, String str) {
      if (INSTANCE.isPlanExecutor(idx)) {
         INSTANCE.handleThe(PathPlanExecutor.TravelMode.FLY, str);
      }

      return Unit.INSTANCE;
   }

   String formatTextAlt(Vec3 vec) {
      String str = "%.1f, %.1f, %.1f";
      Object[] objs = new Object[]{vec.x, vec.y, vec.z};
      return String.format(str, objs);
   }

   public static final Unit handleBlockPos(int idx, BlockPos pos) {
      if (INSTANCE.isPlanExecutor(idx)) {
         activeTargetPos = pos;
      }

      return Unit.INSTANCE;
   }

   public static final void handleEtherwarpTeleport(int idx, EtherwarpTeleport etherwarpTeleport) {
      if (INSTANCE.isPlanExecutor(idx)) {
         INSTANCE.handleBlockPos(etherwarpTeleport.getTarget());
      }
   }

   public static final List collectItems(int idx, Vec3 vec, String str, boolean flag) {
      return INSTANCE.isPlanExecutor(idx) ? INSTANCE.collectItems(vec, str, flag) : null;
   }

   public final void setPosition(Vec3 vec) {
      if (travelModeGrouping != null) {
         PathPlanner.Target target = travelModeGrouping;
         if (this.isRunning()) {
            travelModeGrouping = PathPlanner.Target.copyWithDefaults(target, vec, null, 0.0F, null, null, 30, null);
            if (!active && !PathfindingEngine.INSTANCE.shouldPathfindingEngineFast()) {
               handlePathPlanExecutor(this, "retarget", true, null, false, null, 28, null);
            } else {
               nextActive = true;
            }
         }
      }
   }

   public static final void handlePlanExecutorDirect(int idx) {
      if (INSTANCE.isPlanExecutor(idx)) {
         INSTANCE.updatePlanExecutorCached();
      }
   }

   public static void handlePathPlanExecutor(PathPlanExecutor pathPlanExecutor, List list, String str, Function1 callback, int idx, Object obj) {
      if ((idx & 4) != 0) {
         callback = null;
      }

      pathPlanExecutor.handleItems(list, str, callback);
   }

   boolean isPlanExecutor(int idx) {
      return this.isRunning() && idx == latestCounter;
   }

   boolean canLocalPlayer(LocalPlayer player) {
      return PathPlanner.INSTANCE.isPlayerSupported(player);
   }

   void dispatchItems(List list, Function1 callback) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         callback.invoke(null);
      } else {
         LocalPlayer player2 = player;
         if (travelModeGrouping == null) {
            callback.invoke(null);
         } else {
            PathPlanner.Target target = travelModeGrouping;
            List list2 = target.getModes().isFly() ? this.collectItems(player2) : CollectionsKt.emptyList();
            Vec3 position = PathSearchDiagnostics.INSTANCE.resolvePosition(target.getGoal()).getPosition();
            ReplanContext replanContext = new ReplanContext(position, PlayerPostureState.STANDING, counter, Rotation.COMPANION.getRotationSecondary(), list2, list);
            handlePathPlanExecutor(this, list.isEmpty() ? "walk off its segment" : "walk refused a jump", false, replanContext, false, callback, 10, null);
         }
      }
   }

   public static void handlePathPlanExecutor(PathPlanExecutor pathPlanExecutor, String str, boolean flag, ReplanContext replanContext, boolean flag2, Function1 callback, int idx, Object obj) {
      if ((idx & 2) != 0) {
         flag = false;
      }

      if ((idx & 4) != 0) {
         replanContext = null;
      }

      if ((idx & 8) != 0) {
         flag2 = false;
      }

      if ((idx & 16) != 0) {
         callback = null;
      }

      pathPlanExecutor.handleText(str, flag, replanContext, flag2, callback);
   }

   public final void settings(PathfindingEngine.Settings settings) {
      if (this.isRunning()) {
         activePlanSession = settings;
         if (vecPathTarget != null) {
            if (MovementPathExecutor.INSTANCE.isRunning()) {
               boolean flag;
               label28: {
                  if (plan != null) {
                     List segments = plan.getSegments();
                     if (segments != null) {
                        flag = counter == CollectionsKt.getLastIndex(segments);
                        break label28;
                     }
                  }

                  flag = false;
               }

               MovementPathExecutor.INSTANCE.settingsNow(this.resolveActivePlanSession(settings, flag, this.hasPlanExecutorSafe(), pendingCounter));
            }
         }
      }
   }

   void handlePlanExecutor(boolean flag, boolean flag2) {
      int idx = secondaryCounter++;
      if (pathReplanCoordinator != null) {
         pathReplanCoordinator.updateReplanCoordinatorSafe();
      }

      pathReplanCoordinator = null;
      active = false;
      currentActive = false;
      primaryActive = false;
      cachedCounter = 0;
      secondaryActive = false;
      cachedActive = false;
      lastTimestamp = 0L;
      nextActive = false;
      activeTargetPos = null;
      pendingActive = false;
      targetActive = false;
      currentActivePlanSession = null;
      this.updatePlanExecutorFast();
      vecPathTarget = null;
      plan = null;
      handlerCallback = null;
      counter = 0;
      activeCounter = 0;
      idx = latestCounter++;
      if (this.isRunning()) {
         this.setRunning(false);
         travelModeGrouping = null;
         travelModes = null;
         activePlanSession = null;
         if (!flag2) {
            MovementPathExecutor.INSTANCE.stopIfRunning();
         }

         if (!flag) {
            FlightSegmentExecutor.INSTANCE.stopIfRunning();
         }

         EtherwarpExecutorTask.INSTANCE.stopIfRunning();
         ZeroPingEtherwarpExecutor.INSTANCE.stopIfRunning();
         AotvChainExecutor.INSTANCE.stopIfRunning();
      }
   }

   public static final Unit handleBlockPosNow(int idx, BlockPos pos) {
      if (INSTANCE.isPlanExecutor(idx)) {
         INSTANCE.handleItLanded(pos);
      }

      return Unit.INSTANCE;
   }

   void updatePlanExecutorCached() {
      if (this.isRunning()) {
         int idx;
         label34: {
            if (plan != null) {
               List segments = plan.getSegments();
               if (segments != null) {
                  idx = CollectionsKt.getLastIndex(segments);
                  break label34;
               }
            }

            idx = 0;
         }

         if (counter >= idx) {
            this.updatePlanExecutor();
         } else {
            Integer intVal;
            label28: {
               int index = counter++;
               activeCounter = 0;
               idx = counter + 1;
               if (plan != null) {
                  List segments2 = plan.getSegments();
                  if (segments2 != null) {
                     intVal = segments2.size();
                     break label28;
                  }
               }

               intVal = null;
            }

            PathfinderSessionLogger.INSTANCE.applyText("PathSegment " + idx + " of " + intVal);
            this.updatePlanExecutorDirect();
         }
      }
   }

   public static final Unit handleOutcomeNow(ZeroPingEtherwarpController.Outcome outcome) {
      if (INSTANCE.isRunning()) {
         INSTANCE.handleOutcome(outcome);
      }

      return Unit.INSTANCE;
   }

   String formatTextExtra(NativePathfinderBridge.WalkIndexStatus walkIndexStatus) {
      if (walkIndexStatus == null) {
         return null;
      } else if (!walkIndexStatus.isWalkIndexMatchesPlayer()) {
         return "the walk index doesn't serve the player yet";
      } else {
         boolean flag;
         if (travelModeGrouping != null) {
            PathPlanner.Target target = travelModeGrouping;
            flag = target.getModes().isEtherwarp() || !target.getStages().isEmpty();
         } else {
            flag = false;
         }

         boolean matched = flag;
         return matched && walkIndexStatus.isRoadmapRequested() && !walkIndexStatus.isRoadmapBuilt()
            ? "the etherwarp roadmap is being built (" + walkIndexStatus.getRoadmapRowsBuilt() + " of " + walkIndexStatus.getRoadmapTotalRows() + " rows)"
            : null;
      }
   }

   boolean isPlanExecutor() {
      if (travelModeGrouping == null) {
         return true;
      } else {
         PathPlanner.Target target = travelModeGrouping;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            return true;
         } else {
            LocalPlayer player2 = player;
            if (!target.getStages().isEmpty()) {
               return true;
            } else if (target.getRadius() >= 1.0F) {
               return player2.position().distanceTo(target.getGoal()) <= (double)target.getRadius() + 0.5;
            } else {
               SurfaceInfo surfaceInfo = NativePathfinderBridge.INSTANCE.querySurfaceAtPoint(target.getGoal());
               BlockPos pos = surfaceInfo != null ? surfaceInfo.getBlock() : null;
               SurfaceInfo surfaceInfo2 = NativePathfinderBridge.INSTANCE.querySurfaceAtPoint(player2.position());
               BlockPos pos2 = surfaceInfo2 != null ? surfaceInfo2.getBlock() : null;
               return pos != null && pos2 != null ? Objects.equals(pos, pos2) : player2.position().distanceTo(target.getGoal()) <= 1.5;
            }
         }
      }
   }

   public static final Unit handlerCallback(int idx, Function1 callback, PathPlan pathPlan) {
      if (INSTANCE.isRunning() && idx == secondaryCounter) {
         INSTANCE.handlePlan(pathPlan, callback);
      }

      return Unit.INSTANCE;
   }

   void updatePlanExecutorActive() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      BlockPos pos = player != null ? player.blockPosition() : null;
      if (pos != null && Objects.equals(pos, targetPos)) {
         this.handleThe(PathPlanExecutor.TravelMode.AOTV, "the teleports came down off the plan on " + pos.toShortString() + " again");
      } else {
         targetPos = pos;
         handlePathPlanExecutor(this, "aotv came down off the plan", false, null, true, null, 22, null);
      }
   }

   public static final void handleEtherwarpTeleportNow(int idx, EtherwarpTeleport etherwarpTeleport) {
      if (INSTANCE.isPlanExecutor(idx)) {
         String str;
         PathPlanExecutor pathPlanExecutor;
         PathPlanExecutor.TravelMode travelMode;
         BlockPos pos;
         label19: {
            pathPlanExecutor = INSTANCE;
            travelMode = PathPlanExecutor.TravelMode.ETHERWARP;
            pos = etherwarpTeleport.getTarget();
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               Vec3 vec = player.position();
               if (vec != null) {
                  str = INSTANCE.formatTextAlt(vec);
                  break label19;
               }
            }

            str = null;
         }

         pathPlanExecutor.handleThe(travelMode, pos + " is out of sight from " + str);
      }
   }

   public final void updatePlanExecutorNext() {
      if (travelModeGrouping != null) {
         PathPlanner.Target target = travelModeGrouping;
         if (this.isRunning() && (target.getModes().isEtherwarp() || target.getModes().isWarpAtEnd())) {
            EtherwarpExecutorTask.INSTANCE.stopIfRunning();
            ZeroPingEtherwarpExecutor.INSTANCE.stopIfRunning();
            travelModeGrouping = PathPlanner.Target.copyWithDefaults(
               target,
               null,
               PathTravelModes.copyWithDefaults(
                  target.getModes(),
                  target.getModes().isWalk() || !target.getModes().isFly() && !target.getModes().isAotv(),
                  false,
                  false,
                  false,
                  false,
                  false,
                  62,
                  null
               ),
               0.0F,
               null,
               null,
               29,
               null
            );
            handlePathPlanExecutor(this, CollectionsKt.listOf(PathPlanExecutor.TravelMode.ETHERWARP), "Not enough Soulflow", null, 4, null);
         }
      }
   }

   void handleLocalPlayerNow(LocalPlayer player) {
      if (plan != null) {
         PathPlan pathPlan = plan;
         if (!ZeroPingEtherwarpController.INSTANCE.isPendingQueue()) {
            Object orNull = CollectionsKt.getOrNull(pathPlan.getSegments(), counter + 1);
            PathSegment.Fly fly = orNull instanceof PathSegment.Fly ? (PathSegment.Fly)orNull : null;
            if (fly != null) {
               orNull = FlightSegmentExecutor.INSTANCE.resolveIsJoinClearRef(player, fly);
               if (orNull != null) {
                  INSTANCE.handleFly((PathSegment.Fly)orNull);
                  return;
               }
            }

            if (player.getAbilities().flying) {
               boolean flag;
               label46: {
                  if (travelModeGrouping != null) {
                     PathTravelModes modes = travelModeGrouping.getModes();
                     if (modes != null) {
                        flag = modes.isFly();
                        break label46;
                     }
                  }

                  flag = false;
               }

               if (flag) {
                  PathfinderSessionLogger.INSTANCE.applyText("Flight on during a walk segment at " + player.position() + ": planning on from the air");
                  handlePathPlanExecutor(this, "flight on during a walk segment", false, null, false, null, 30, null);
                  return;
               }
            }

            this.handleLocalPlayer(player, pathPlan);
         }
      }
   }

   void handleText(String str) {
      handlePathPlanExecutor(this, CollectionsKt.listOf(PathPlanExecutor.TravelMode.ETHERWARP), "The Etherwarp Shortcut failed: " + str, null, 4, null);
   }

   boolean hasPlanExecutorFast() {
      if (travelModeGrouping != null) {
         PathTravelModes modes = travelModeGrouping.getModes();
         if (modes != null) {
            PathTravelModes pathTravelModes = modes;
            return pathTravelModes.isWarpAtEnd() && !pathTravelModes.isEtherwarp();
         }
      }

      return false;
   }

   AotvChainExecutor.Settings resolveTravelModeGrouping(PathSegment.Aotv aotv, PathfindingEngine.Settings settings, int idx, int index) {
        return PathPlanExecutorTasks.resolveTravelModeGrouping(this, aotv, settings, idx, index);
    }

   double resolveItems(List list) {
      Iterable iterable = list;
      Iterator it = iterable.iterator();
      List list2;
      if (!it.hasNext()) {
         list2 = CollectionsKt.emptyList();
      } else {
         List list3 = new ArrayList();
         Object obj = it.next();

         while (it.hasNext()) {
            Object item = it.next();
            Vec3 vec = (Vec3)item;
            Vec3 vec2 = (Vec3)obj;
            list3.add(vec2.distanceTo(vec));
            obj = item;
         }

         list2 = list3;
      }

      return CollectionsKt.sumOfDouble(list2);
   }

   public static final void handleTheWarp(int idx, EtherwarpTeleport etherwarpTeleport) {
      if (INSTANCE.isPlanExecutor(idx)) {
         INSTANCE.handleThe(PathPlanExecutor.TravelMode.ETHERWARP, "the warp to " + etherwarpTeleport.getTarget() + " failed");
      }
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.stopIfRunning();
   }

   public static final Unit handleTextDirect(int idx, String str) {
      if (!INSTANCE.isPlanExecutor(idx)) {
         return Unit.INSTANCE;
      } else {
         if (Objects.equals(str, "No AOTV/AOTE in hotbar")) {
            PathPlanExecutor.TravelMode[] travelModes2 = new PathPlanExecutor.TravelMode[]{PathPlanExecutor.TravelMode.ETHERWARP, PathPlanExecutor.TravelMode.AOTV};
            handlePathPlanExecutor(INSTANCE, CollectionsKt.listOf(travelModes2), str, null, 4, null);
         } else if (Objects.equals(str, "Not enough mana")) {
            INSTANCE.updatePlanExecutorSafe();
         } else {
            INSTANCE.handleThe(PathPlanExecutor.TravelMode.ETHERWARP, str);
         }

         return Unit.INSTANCE;
      }
   }

   FlightSegmentExecutor.Settings resolveTravelMode(int idx, boolean flag, MovementInputDriver movementInputDriver, boolean flag2) {
      return new FlightSegmentExecutor.Settings(
         ((Runnable) () -> PathPlanExecutor.handlePlanExecutorSafe(idx)), ((kotlin.jvm.functions.Function1) str -> PathPlanExecutor.handleTextSafe(idx, (java.lang.String) str)), ((kotlin.jvm.functions.Function2) (str, list) -> PathPlanExecutor.handleText(idx, (java.lang.String) str, (java.util.List) list)), flag, movementInputDriver, flag2
      );
   }

   void handleTextAlt(String str, List list) {
      PlayerPostureState playerPostureState = null;
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2;
         label19: {
            player2 = player;
            if (travelModeGrouping != null) {
               PathPlanner.Target target = travelModeGrouping;
               playerPostureState = PathPlanner.INSTANCE.resolveStartStance(player2, target.getModes());
               if (playerPostureState != null) {
                  break label19;
               }
            }

            playerPostureState = PlayerPostureState.STANDING;
         }

         PlayerPostureState playerPostureState2 = playerPostureState;
         handlePathPlanExecutor(
            this,
            "flight: " + str,
            false,
            new ReplanContext(player2.position(), playerPostureState2, counter, Rotation.COMPANION.getRotationSecondary(), list),
            false,
            null,
            26,
            null
         );
      }
   }

   void handleBlockPos(BlockPos pos) {
      if (travelModeGrouping != null) {
         PathPlanner.Target target = travelModeGrouping;
         if (this.isRunning()) {
            if (this.hasPlanExecutorFast()) {
               this.handleText("the server refused the warp onto " + pos);
            } else {
               currentCounter++;
               if (currentCounter > 8) {
                  handlePathPlanExecutor(this, CollectionsKt.listOf(PathPlanExecutor.TravelMode.ETHERWARP), "Etherwarps refused too often", null, 4, null);
               } else {
                  String str;
                  PathfinderSessionLogger pathfinderSessionLogger;
                  label38: {
                     pathfinderSessionLogger = PathfinderSessionLogger.INSTANCE;
                     LocalPlayer player = MinecraftAccessor.getPlayer();
                     if (player != null) {
                        Vec3 vec = player.position();
                        if (vec != null) {
                           str = this.formatTextAlt(vec);
                           break label38;
                        }
                     }

                     str = null;
                  }

                  pathfinderSessionLogger.applyText("Etherwarp onto " + pos + " refused from " + str + ": no teleports land there from now on");
                  travelModeGrouping = PathPlanner.Target.copyWithDefaults(
                     target, null, null, 0.0F, null, CollectionsKt.plus(target.getNoTeleport(), new AABB(pos).expandTowards(0.0, 1.0, 0.0)), 15, null
                  );
                  int idx = secondaryCounter++;
                  if (pathReplanCoordinator != null) {
                     pathReplanCoordinator.updateReplanCoordinatorNow();
                  }

                  plan = null;
                  handlePathPlanExecutor(this, "etherwarp refused", false, null, false, null, 30, null);
               }
            }
         }
      }
   }

   public static final void handlePlanExecutorFast(int idx) {
      if (INSTANCE.isPlanExecutor(idx)) {
         INSTANCE.updatePlanExecutorSafe();
      }
   }

   public final PathPlanner.Target getTravelModeGrouping() {
      return travelModeGrouping;
   }

   boolean canPlan(PathPlan pathPlan) {
      if (cachedActive) {
         return false;
      } else {

         Object obj;
         try {
            obj = this;
            obj = KotlinResultUtils.of(NativePathfinderBridge.INSTANCE.getWalkIndexStatus());
         } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         String str = this.formatTextExtra((NativePathfinderBridge.WalkIndexStatus)(KotlinResultUtils.isFailure(obj) ? null : obj));
         if (str == null) {
            return false;
         } else {
            String text = str;
            cachedActive = true;
            lastTimestamp = System.currentTimeMillis() + 20000L;
            label = text;
            nextCounter = 0;
            active = true;
            String label2 = pathPlan.getStop().getLabel();
            PathSearchStatus stop = pathPlan.getStop();
            PathfinderSessionLogger.INSTANCE.applyText("First plan " + stop + " (" + label2 + ") searched while " + text + ": waiting for it, up to 20 s, then planning once more");
            return true;
         }
      }
   }

   String formatTextSecondary(PathSegment pathSegment) {
        return PathPlanExecutorTasks.formatTextSecondary(this, pathSegment);
    }

   public static final CharSequence formatCharSequence(Map map, Pair pair) {
      String str = (String)pair.component1();
      float amount = ((Number)pair.component2()).floatValue();
      String text = "%.0f";
      Object[] objs = new Object[]{amount};
      String formatted = String.format(text, objs);
      Integer intVal = (Integer)map.get(str);
      return str + " " + formatted + " ticks in " + (intVal != null ? intVal : 0) + " segments";
   }

   void updatePlanExecutorFallback() {
      Runnable task = activePlanSession != null ? activePlanSession.getCallback() : null;
      this.stopTask();
      if (task != null) {
         task.run();
      }
   }

   public void handleActivePlanSession(PathPlanExecutor.ActivePlanSession activePlanSession2, PathfindingEngine.Settings settings) {
      boolean isRunning = MovementPathExecutor.INSTANCE.isRunning();
      this.handlePlanExecutor(FlightSegmentExecutor.INSTANCE.isRunning(), isRunning);
      travelModeGrouping = activePlanSession2.getTravelModeGrouping();
      travelModes = activePlanSession2.getTravelModeGrouping().getModes();
      pathReplanCoordinator = activePlanSession2.getPathReplanCoordinator();
      activePlanSession = settings;
      handlerCallback = activePlanSession2.getHandlerCallback();
      currentCounter = 0;
      pairValue = null;
      primaryCounter = 0;
      targetPos = null;
      this.setRunning(true);
      secondaryActive = true;
      if (isRunning) {
         MovementPathExecutor.INSTANCE.handlePathGoal(new VecPathTarget(activePlanSession2.getTravelModeGrouping().getGoal()), this.resolveActivePlanSession(settings, true, false, latestCounter));
      }

      handlePathPlanExecutor(this, "start", false, null, false, null, 30, null);
   }

   VecPathTarget resolveVecPathTarget(PathSegment.Walk walk, boolean flag) {
      Vec3 vec;
      label35: {
         PathPoint pathPoint = (PathPoint)CollectionsKt.lastOrNull(walk.getPoints());
         if (pathPoint != null) {
            vec = pathPoint.getFeet();
            if (vec != null) {
               break label35;
            }
         }

         vec = Vec3.ZERO;
      }

      Vec3 vec2 = vec;
      PathPlanner.Target target = travelModeGrouping;
      return flag && target != null && target.getStages().isEmpty()
         ? new VecPathTarget(target.getRadius() < 1.0F ? new Vec3(target.getGoal().x, vec2.y, target.getGoal().z) : target.getGoal())
         : new VecPathTarget(vec2);
   }

   List collectItems(Vec3 vec, String str, boolean flag) {
        return PathPlanExecutorTasks.collectItems(this, vec, str, flag);
    }

   List collectItems(LocalPlayer player) {
      PathResult walkRoute = MovementPathExecutor.INSTANCE.getWalkRoute();
      if (walkRoute != null) {
         List path = walkRoute.getPath();
         if (path != null) {
            List list = path;
            PathNode pathNode = (PathNode)CollectionsKt.lastOrNull(list);
            List list2 = pathNode != null ? pathNode.getKey() : null;
            Iterable iterable = list;
            Collection list3 = new ArrayList();

            for (Object item : iterable) {
               PathNode pathNode2 = (PathNode)item;
               if (pathNode2.getKey().size() == 3
                  && !Objects.equals(pathNode2.getKey(), list2)
                  && Math.hypot(pathNode2.getX() + 0.5 - player.getX(), pathNode2.getZ() + 0.5 - player.getZ()) <= 2.0
                  && Math.abs(pathNode2.getTopBound() - player.getY()) <= 1.5) {
                  list3.add(item);
               }
            }

            iterable = (List)list3;
            list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

            for (Object item2 : iterable) {
               PathNode pathNode3 = (PathNode)item2;
               list3.add(
                  new BlockPos(
                     ((Number)pathNode3.getKey().get(0)).intValue(),
                     ((Number)pathNode3.getKey().get(1)).intValue(),
                     ((Number)pathNode3.getKey().get(2)).intValue()
                  )
               );
            }

            return (List)list3;
         }
      }

      return CollectionsKt.emptyList();
   }

   boolean isPlan(PathPlan pathPlan, Function1 callback) {
        return PathPlanExecutorTasks.isPlan(this, pathPlan, callback);
    }

   public final PathPlan getPlan() {
      return plan;
   }

   public final void updatePlanExecutorInternal() {
      boolean isRunning = FlightSegmentExecutor.INSTANCE.isRunning();
      if (isRunning) {
         FlightSegmentExecutor.INSTANCE.updateSegmentExecutorSafe();
      }

      this.handlePlanExecutor(isRunning, false);
   }

   void handleTextNow(String str) {
      Function1 callback = activePlanSession != null ? activePlanSession.getHandlerCallback() : null;
      PathfinderSessionLogger.INSTANCE.applyText("Plan failed: " + str);
      boolean isRunning = FlightSegmentExecutor.INSTANCE.isRunning();
      if (isRunning) {
         FlightSegmentExecutor.INSTANCE.updateSegmentExecutorSafe();
      }

      this.handlePlanExecutor(isRunning, false);
      if (callback != null) {
         callback.invoke(str);
      }
   }

   public static final class TravelModeGrouping implements Grouping {
      public final Iterable iterable;

      public TravelModeGrouping(Iterable iterable2) {
         this.iterable = iterable2;
      }

      @Override
      public Iterator sourceIterator() {
         return this.iterable.iterator();
      }

      @Override
      public Object keyOf(Object obj) {
         PathSegment pathSegment = (PathSegment)obj;

         return switch ((Object) (pathSegment)) {
         case zip.nebula.client.util.pathfinding.engine.PathSegment.Walk _ -> "walk";
         case zip.nebula.client.util.pathfinding.engine.PathSegment.Fly _ -> "fly";
         case zip.nebula.client.util.pathfinding.engine.PathSegment.Etherwarp _ -> "etherwarp";
         case zip.nebula.client.util.pathfinding.engine.PathSegment.Aotv _ -> "aotv";
         case null, default -> throw new NoWhenBranchMatchedException();
      };
      }
   }

   public static enum TravelMode {
      WALK("walk", ((kotlin.jvm.functions.Function1) pathTravelModes -> PathPlanExecutor.TravelMode.resolveTravelModesSafe((PathTravelModes) pathTravelModes))),
      FLY("flight", ((kotlin.jvm.functions.Function1) pathTravelModes -> PathPlanExecutor.TravelMode.resolveTravelModesDirect((PathTravelModes) pathTravelModes))),
      ETHERWARP("etherwarp", ((kotlin.jvm.functions.Function1) pathTravelModes -> PathPlanExecutor.TravelMode.resolveTravelModesNow((PathTravelModes) pathTravelModes))),
      AOTV("Instant Transmission", ((kotlin.jvm.functions.Function1) pathTravelModes -> PathPlanExecutor.TravelMode.resolveTravelModes((PathTravelModes) pathTravelModes)));

      public final String label;
      public final Function1 handlerCallback;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      public static final PathTravelModes resolveTravelModes(PathTravelModes pathTravelModes) {
         return PathTravelModes.copyWithDefaults(pathTravelModes, false, false, false, false, false, false, 55, null);
      }

      public final Function1 getHandlerCallback() {
         return this.handlerCallback;
      }

      public static final PathTravelModes resolveTravelModesNow(PathTravelModes pathTravelModes) {
         return PathTravelModes.copyWithDefaults(pathTravelModes, false, false, false, false, false, false, 27, null);
      }

      public static final PathTravelModes resolveTravelModesSafe(PathTravelModes pathTravelModes) {
         return PathTravelModes.copyWithDefaults(pathTravelModes, false, false, false, false, false, false, 46, null);
      }

      public static final PathTravelModes resolveTravelModesDirect(PathTravelModes pathTravelModes) {
         return PathTravelModes.copyWithDefaults(pathTravelModes, false, false, false, false, false, false, 61, null);
      }

      public final String getLabel() {
         return this.label;
      }

      private TravelMode(String label2, Function1 handlerCallback2) {
         this.label = label2;
         this.handlerCallback = handlerCallback2;
      }

   }

   public static final class ActivePlanSession {
      public final PathPlanner.Target travelModeGrouping;
      public final PathReplanCoordinator pathReplanCoordinator;
      public final Function1 handlerCallback;
      public static final int COUNTER = PathReplanCoordinator.COMPOSE_STABILITY | PathPlanner.Target.COMPOSE_STABILITY;

      public final PathReplanCoordinator getPathReplanCoordinator() {
         return this.pathReplanCoordinator;
      }

      public final Function1 getHandlerCallback() {
         return this.handlerCallback;
      }

      public ActivePlanSession(PathPlanner.Target travelModeGrouping2, PathReplanCoordinator pathReplanCoordinator2, Function1 handlerCallback2) {
         this.travelModeGrouping = travelModeGrouping2;
         this.pathReplanCoordinator = pathReplanCoordinator2;
         this.handlerCallback = handlerCallback2;
      }

      public ActivePlanSession(PathPlanner.Target target, PathReplanCoordinator pathReplanCoordinator2, Function1 callback, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 4) != 0) {
            callback = null;
         }

         this(target, pathReplanCoordinator2, callback);
      }

      public final PathPlanner.Target getTravelModeGrouping() {
         return this.travelModeGrouping;
      }
   
      public ActivePlanSession(PathPlanner.Target target, PathReplanCoordinator pathReplanCoordinator2) {
         this(target, pathReplanCoordinator2, (kotlin.jvm.functions.Function1) null, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static final class WalkerBridgeImpl implements PathWalkerBridge {
      public StaticSpatialTarget pathGoal = new VecPathTarget(Vec3.ZERO);

      public void setPathGoal(StaticSpatialTarget pathGoal2) {
         this.pathGoal = pathGoal2;
      }

      @Override
      public void followPath(List list, Function1 callback) {
         PathPlanExecutor.handlePathPlanExecutor(PathPlanExecutor.INSTANCE, list, callback);
      }

      @Override
      public void cancelPath() {
      }

      @Override
      public StaticSpatialTarget getGoal() {
         return this.pathGoal;
      }
   }
}
