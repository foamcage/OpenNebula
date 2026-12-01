package zip.nebula.client.feature.routes.engine;

import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeTriggerEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.RouteCompleteEvent;
import zip.nebula.client.event.FailsafeEvents.WarpOutFailsafeEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.failsafes.detector.FailsafeWarpDetector;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.walk.WalkTaskStatus;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.routes.RouteRegistry;
import zip.nebula.client.feature.routes.waypoint.AotvWaypoint;
import zip.nebula.client.feature.routes.waypoint.EtherwarpWaypoint;
import zip.nebula.client.feature.routes.waypoint.ItemPlaceWaypoint;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.feature.routes.waypoint.WaitTimeWaypoint;
import zip.nebula.client.feature.routes.waypoint.WalkWaypoint;
public final class RouteExecutor extends SubTaskBase {
   public static final RouteExecutor INSTANCE = new RouteExecutor();
   public static final List items;
   public static RouteBase routeData = RouteRegistry.INSTANCE.createDefault(BlockPos.ZERO);
   public static int count;
   public static int primaryCount;
   public static boolean enabled;
   public static boolean primaryEnabled;
   public static String activeWarpCommand;
   public static SkyBlockProfileTracker.Stage nestedState;
   public static PathfindingEngine.Settings primaryNestedState = new PathfindingEngine.Settings(
      null, null, null, 0.0, null, null, 0.0, false, 0L, null, null, null, null, null, null, null, false, 131071, null
   );
   public static PathTravelModes clientClass = new PathTravelModes(false, false, false, false, false, false, 63, null);
   public static EtherwarpExecutorTask.EtherwarpSettings secondaryNestedState = new EtherwarpExecutorTask.EtherwarpSettings(
      null, false, false, false, false, null, false, null, null, null, null, null, null, null, null, 32767, null
   );
   public static double distance = 0.5;
   public static Runnable completionCallback;
   public static Runnable primaryCompletionCallback;
   public static RouteExecutor.Mode alternateNestedState = RouteExecutor.Mode.Warp;
   public static final CooldownTimer timeoutDuration = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));
   public static boolean secondaryEnabled;
   public static Instant lastUpdateInstant;
   public static boolean alternateEnabled;
   public static boolean fallbackEnabled;
   public static Instant primaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
   public static Instant secondaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
   public static RouteExecutionFallback primaryClientClass;
   public static int secondaryCount;
   public static RouteExecutor.PrimaryMode fallbackNestedState = RouteExecutor.PrimaryMode.FindItem;
   public static int alternateCount = -1;
   public static Instant alternateLastUpdateInstant = Instant.Companion.getDISTANT_PAST();

   private void processWaypointNode(
      RouteWaypoint routeWaypoint, double doubleVal, RouteWaypoint routeWaypoint2, RouteWaypoint routeWaypoint3, boolean flag, Function0 action, Function1 callback
   ) {
      PathfindingEngine.SneakPolicy sneakPolicy = null;
      if (routeWaypoint3 instanceof WaitForPositionWaypoint
         && WorldUtils.blockDistance(((WaitForPositionWaypoint)routeWaypoint3).getPos(), MobHeadTextureUtil.resolveBlockPosForEntityPrimary(MinecraftAccessor.getPlayer()))
            <= ((WaitForPositionWaypoint)routeWaypoint3).getDistance()) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         if (flag) {
            Runnable callback2 = primaryNestedState.getCallback();
            if (callback2 != null) {
               callback2.run();
            }
         }

         action.invoke();
      } else {
         Vec3 vec;
         label128: {
            if (routeWaypoint3 instanceof EtherwarpWaypoint) {
               BlockPos pos = (routeWaypoint3 instanceof EtherwarpWaypoint ? (EtherwarpWaypoint)routeWaypoint3 : null).getPos();
               if (pos != null) {
                  vec = WorldUtils.centerOf(pos);
                  break label128;
               }
            }

            vec = null;
         }

         Vec3 vec2;
         label122: {
            vec2 = vec;
            ItemPlaceWaypoint itemPlaceWaypoint = routeWaypoint3 instanceof ItemPlaceWaypoint ? (ItemPlaceWaypoint)routeWaypoint3 : null;
            if (routeWaypoint3 instanceof ItemPlaceWaypoint) {
               ItemPlaceWaypoint itemPlaceWaypoint2 = itemPlaceWaypoint;
               ItemPlaceWaypoint itemPlaceWaypoint3 = itemPlaceWaypoint2.isAimAtCenter() ? itemPlaceWaypoint2 : null;
               if (itemPlaceWaypoint3 != null) {
                  BlockPos pos2 = itemPlaceWaypoint3.getPos();
                  if (pos2 != null) {
                     vec = WorldUtils.centerOf(pos2);
                     break label122;
                  }
               }
            }

            vec = null;
         }

         Vec3 vec3 = vec;
         if (flag) {
            vec = primaryNestedState.getTargetPosition();
            if (vec == null) {
               vec = vec2;
               if (vec2 == null) {
                  vec = vec3;
               }
            }
         } else {
            vec = null;
         }

         Vec3 vec4 = vec;
         RouteWaypoint routeWaypoint4 = routeWaypoint2;
         if (routeWaypoint2 == null) {
            routeWaypoint4 = flag ? null : routeWaypoint;
         }

         label114: {
            RouteWaypoint routeWaypoint5 = routeWaypoint4;
            if (routeWaypoint5 != null) {
               Boolean sneak = routeWaypoint5.getSneak();
               if (sneak != null) {
                  boolean matched = sneak;
                  sneakPolicy = matched ? PathfindingEngine.SneakPolicy.ALWAYS : PathfindingEngine.SneakPolicy.NEVER;
                  if ((matched ? PathfindingEngine.SneakPolicy.ALWAYS : PathfindingEngine.SneakPolicy.NEVER) != null) {
                     break label114;
                  }
               }
            }

            sneakPolicy = primaryNestedState.getWalk().getSneakPolicy();
         }

         PathfindingEngine.SneakPolicy sneakPolicy2 = sneakPolicy;
         PathfindingEngine.Settings settings = primaryNestedState;
         WalkSettings walk = primaryNestedState.getWalk();
         PathRotationSettings rotationSettings;
         if (vec2 != null && Objects.equals(vec4, vec2)) {
            rotationSettings = primaryNestedState.getWalk().getRotationSettings();
            rotationSettings = rotationSettings != null ? PathRotationSettings.copyWithDefaults(rotationSettings, 0.0, 0.0, 0.0, 0.0, 0.0, 64.0, false, 95, null) : null;
         } else {
            rotationSettings = primaryNestedState.getWalk().getRotationSettings();
         }

         PathRotationSettings rotationSettings2 = rotationSettings;
         boolean matched2 = vec2 != null;
         boolean matched3 = vec2 != null;
         WalkSettings walkSettings = WalkSettings.copyWithDefaults(
            walk, rotationSettings2, false, sneakPolicy2, matched2, false, false, null, null, matched3, 0.0, null, 1778, null
         );
         Runnable task = () -> RouteExecutor.processEnabledPrimary(flag, action);
         callback.invoke(
            PathfindingEngine.Settings.copyWithDefaults(
               settings,
               task,
               ((kotlin.jvm.functions.Function1) str -> RouteExecutor.resolveText((java.lang.String) str)),
               null,
               doubleVal,
               vec4,
               null,
               0.0,
               false,
               0L,
               walkSettings,
               null,
               null,
               null,
               null,
               null,
               null,
               false,
               130532,
               null
            )
         );
      }
   }

   public static final Unit resolveLastUpdateInstant(Instant instant) {
      primaryLastUpdateInstant = instant;
      return Unit.INSTANCE;
   }

   private RouteWaypoint getWaypointNode() {
      return count > 0
         ? (RouteWaypoint)routeData.getWaypoints().get(count - 1)
         : (
            enabled && CollectionsKt.getOrNull(routeData.getWaypoints(), count) instanceof EtherwarpWaypoint
               ? (RouteWaypoint)CollectionsKt.lastOrNull(routeData.getWaypoints())
               : null
         );
   }

   private void processTarget(RouteExecutor.RouteExecutorSettings routeExecutorSettings) {
      enabled = routeExecutorSettings.isLoop();
      primaryEnabled = routeExecutorSettings.isOneWaypoint();
      String overrideWarpCommand = routeExecutorSettings.getOverrideWarpCommand();
      if (overrideWarpCommand == null) {
         RouteBase routeBase = routeData;
         switch ((Object) (routeBase)) {
            case zip.nebula.client.feature.routes.engine.WarpRoute _ -> {
      overrideWarpCommand = ((WarpRoute)routeBase).getWarpCommand();
            }
            case zip.nebula.client.feature.routes.engine.MiningRoute _ -> {
      overrideWarpCommand = ((MiningRoute)routeBase).getWarpCommand();
            }
            case zip.nebula.client.feature.routes.engine.ForagingRoute _ -> {
      overrideWarpCommand = ((ForagingRoute)routeBase).getWarpCommand();
            }
            case null, default -> {
      overrideWarpCommand = null;
            }
         }
      }

      activeWarpCommand = overrideWarpCommand;
      SkyBlockProfileTracker.Stage overrideLocation = routeExecutorSettings.getOverrideLocation();
      if (overrideLocation == null) {
         RouteBase routeBase2 = routeData;
         switch ((Object) (routeBase2)) {
            case zip.nebula.client.feature.routes.engine.WarpRoute _ -> {
      overrideLocation = ((WarpRoute)routeBase2).getIsland();
            }
            case zip.nebula.client.feature.routes.engine.IslandRoute _ -> {
      overrideLocation = ((IslandRoute)routeBase2).getIsland();
            }
            case null, default -> {
      overrideLocation = null;
            }
         }
      }

      nestedState = overrideLocation;
      primaryNestedState = routeExecutorSettings.getWalkingConfig();
      clientClass = routeExecutorSettings.getWalkModes();
      secondaryNestedState = routeExecutorSettings.getEtherwarpConfig();
      distance = routeExecutorSettings.getItemPlaceRotationDurationModifier();
      completionCallback = routeExecutorSettings.getCallback();
      primaryCompletionCallback = routeExecutorSettings.getFailCallback();
   }

   public static final Unit resolveWaypointNode(RouteWaypoint routeWaypoint, PathfindingEngine.Settings settings) {
      ((AotvWaypoint)routeWaypoint).setEntry(settings);
      return Unit.INSTANCE;
   }

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         this.setRunning(false);
         completionCallback = null;
         primaryCompletionCallback = null;
         secondaryEnabled = false;
         lastUpdateInstant = null;
         alternateEnabled = false;
         fallbackEnabled = false;
         primaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
         secondaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
         if (alternateNestedState == RouteExecutor.Mode.Fallback) {
            MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
         }

         primaryClientClass = null;
         secondaryCount = 0;
         this.processRouteexecItemplace();
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         super.stopTask();
      }
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.processTarget((NamedSettingOption)obj, (RouteExecutor.RouteExecutorSettings)obj2);
   }

   private void processEtherwarp(EtherwarpWaypoint etherwarpWaypoint, RouteWaypoint routeWaypoint, RouteWaypoint routeWaypoint2, boolean flag, Function0 action) {
      boolean matched = flag
         && (
            routeWaypoint instanceof WalkWaypoint && Objects.equals(((WalkWaypoint)routeWaypoint).isJumpAtEnd(), true)
               || routeWaypoint instanceof AotvWaypoint && Objects.equals(((AotvWaypoint)routeWaypoint).isJumpAtEnd(), true)
               || routeWaypoint instanceof EtherwarpWaypoint && Objects.equals(((EtherwarpWaypoint)routeWaypoint).isJumpAtEnd(), true)
         );
      boolean matched2 = flag && routeWaypoint2 instanceof EtherwarpWaypoint;
      etherwarpWaypoint.setEntry(
         EtherwarpExecutorTask.EtherwarpSettings.copyWithDefaults(
            secondaryNestedState,
            null,
            secondaryNestedState.isAlwaysHoldSneak() || matched2,
            (!(flag) || (secondaryNestedState.isSwapBack() && primaryEnabled || !matched2)),
            matched,
            false,
            null,
            false,
            ((Runnable) () -> RouteExecutor.processEnabled(flag, action)),
            ((Runnable) RouteExecutor::processTargetInternal),
            null,
            null,
            null,
            null,
            null,
            null,
            32369,
            null
         )
      );
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      if (this.isRunning() && alternateNestedState == RouteExecutor.Mode.Warp) {
         timeoutDuration.reset();
      }
   }

   @Override
   public List getActiveListeners() {
      return items;
   }

   public final void processTarget() {
      routeData = RouteRegistry.INSTANCE.createDefault(BlockPos.ZERO);
      count = 0;
      primaryCount = 0;
      alternateLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
   }

   private void processWaitForPosition(WaitForPositionWaypoint waitForPositionWaypoint, Instant instant, Function1 callback, Function0 action, Function1 callback2) {
      Instant instant2;
      if (Objects.equals(instant, Instant.Companion.getDISTANT_PAST())) {
         Instant instant3 = System.INSTANCE.now();
         callback.invoke(instant3);
         instant2 = instant3;
      } else {
         instant2 = instant;
      }

      Instant instant4 = instant2;
      switch (RouteExecutor.StateData.PRIMARY_COUNT_ARRAY[waitForPositionWaypoint.resolveRunning(instant4, MobHeadTextureUtil.resolveBlockPosForEntityPrimary(MinecraftAccessor.getPlayer())).ordinal()]) {
         case 1:
            break;
         case 2:
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            action.invoke();
            break;
         case 3:
            if (waitForPositionWaypoint.isFailOnTimeout()) {
               this.processTargetPrimary();
            } else {
               callback2.invoke(waitForPositionWaypoint.getTimeoutFallback());
            }
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }
   }

   public final RouteWaypoint getWaypointNodePrimary() {
      return this.isRunning() ? (RouteWaypoint)CollectionsKt.getOrNull(routeData.getWaypoints(), count) : null;
   }

   private void processWaitTime(WaitTimeWaypoint waitTimeWaypoint, Instant instant, Function1 callback, Function0 action) {
      Instant instant2;
      if (Objects.equals(instant, Instant.Companion.getDISTANT_PAST())) {
         Instant instant3 = System.INSTANCE.now();
         callback.invoke(instant3);
         instant2 = instant3;
      } else {
         instant2 = instant;
      }

      Instant instant4 = instant2;
      if (waitTimeWaypoint.canHandleInstant(instant4)) {
         action.invoke();
      }
   }

   public static final void processRouteExecutor(RouteExecutor routeExecutor, RouteExecutionFallback routeExecutionFallback) {
      routeExecutor.resetRouteExecutionFallback(routeExecutionFallback);
   }

   public void processTarget(NamedSettingOption namedSettingOption, RouteExecutor.RouteExecutorSettings routeExecutorSettings) {
      this.stopIfRunning();
      boolean flag = false;
      if (!(namedSettingOption instanceof RouteBase) || !Objects.equals(routeData, namedSettingOption)) {
         routeData = switch ((Object) (namedSettingOption)) {
         case zip.nebula.client.feature.routes.engine.RouteBase _ -> (RouteBase)namedSettingOption;
         case zip.nebula.client.feature.routes.engine.MultiRoute _ -> (RouteBase)CollectionsKt.random(((MultiRoute)namedSettingOption).getRoutes(), Random.Default);
         case null, default -> throw new NoWhenBranchMatchedException();
      };
         if (routeData.getWaypoints().isEmpty()
            && (!routeExecutorSettings.shouldWarp() || !(routeData instanceof WarpRoute) && !(routeData instanceof IslandRoute))) {
            NebulaChatLogger.processTextPrimary("Route has no waypoints!");
            Runnable failCallback = routeExecutorSettings.getFailCallback();
            if (failCallback != null) {
               failCallback.run();
            }

            this.stopTask();
            return;
         }

         alternateLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
         primaryCount = 0;
         count = 0;
         flag = true;
      }

      this.processTarget(routeExecutorSettings);
      if (flag && routeExecutorSettings.isDetectIndex() && !routeData.getWaypoints().isEmpty() && (nestedState == null || SkyBlockProfileTracker.INSTANCE.getEntry() == nestedState)
         )
       {
         BlockPos pos = MobHeadTextureUtil.resolveBlockPosForEntityPrimary(MinecraftAccessor.getPlayer());
         Iterator it = CollectionsKt.reversed(CollectionsKt.withIndex(routeData.getWaypoints())).iterator();

         while (true) {
            if (!it.hasNext()) {
               RouteWaypoint routeWaypoint = (RouteWaypoint)CollectionsKt.last(routeData.getWaypoints());
               if (routeExecutorSettings.isTryToLastPoint() && routeWaypoint instanceof WalkWaypoint && WorldUtils.blockDistance(pos, ((WalkWaypoint)routeWaypoint).getPos()) < 32.0) {
                  PathResult pathResult = PathfindingEngine.resolveWalkRoute(
                     PathfindingEngine.INSTANCE,
                     PathGeometryHelper.INSTANCE.getSnappedStartPos(),
                     WorldUtils.offsetFromCorner(((WalkWaypoint)routeWaypoint).getPos(), 0.5, 1.0, 0.5),
                     DurationKt.toDuration(500, DurationUnit.MILLISECONDS),
                     null,
                     null,
                     false,
                     false,
                     120,
                     null
                  );
                  List list = pathResult != null ? pathResult.getKeynodes() : null;
                  Collection collection = list;
                  if (collection != null && !collection.isEmpty() && list.size() < 16) {
                     NebulaChatLogger.logText("Able to pathfind directly to last point");
                     count = routeData.getWaypoints().size() - 1;
                     primaryCount = count;
                     break;
                  }
               }

               NebulaChatLogger.logText("Failed to find any valid points! Going to first one.");
               primaryCount = 0;
               count = 0;
               break;
            }

            IndexedValue indexed = (IndexedValue)it.next();
            int idx = indexed.component1();
            RouteWaypoint routeWaypoint2 = (RouteWaypoint)indexed.component2();
            if (WorldUtils.blockDistance(routeWaypoint2.getPos(), pos) < 2.0) {
               NebulaChatLogger.logText("Found player standing on point #" + (idx + 1) + ", going to #" + (idx + 2));
               primaryCount = idx;
               count = idx + 1;
               break;
            }

            if (routeExecutorSettings.isTryAnyVisible()
               && routeWaypoint2 instanceof EtherwarpWaypoint
               && Rotation.Companion.applyWithDefaults(
                     Rotation.COMPANION, ((EtherwarpWaypoint)routeWaypoint2).getPos(), null, false, 0.0, 0.0F, 30, null
                  )
                  != null) {
               NebulaChatLogger.logText("Found visible etherwarp point #" + (idx + 1));
               count = idx;
               primaryCount = count;
               break;
            }
         }
      }

      if (enabled && count >= routeData.getWaypoints().size()) {
         count = 0;
      }

      if (lastUpdateInstant != null
         && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), lastUpdateInstant), DurationKt.toDuration(1, DurationUnit.SECONDS))
            < 0) {
         alternateEnabled = true;
      }

      alternateNestedState = routeExecutorSettings.shouldWarp() && count == 0 ? RouteExecutor.Mode.Warp : RouteExecutor.Mode.RunRoute;
      this.setRunning(true);
   }

   public static final Unit resolveLastUpdateInstantPrimary(Instant instant) {
      secondaryLastUpdateInstant = instant;
      return Unit.INSTANCE;
   }

   public static final Unit resolveText(String str) {
      Function1 handlerCallback = primaryNestedState.getHandlerCallback();
      if (handlerCallback != null) {
         handlerCallback.invoke(str);
      }

      INSTANCE.processTargetPrimary();
      return Unit.INSTANCE;
   }

   private void startText(String str) {
      NebulaChatLogger.valueWithDefaults(KotlinReflectBridge.StringsKt_startsWith$default_2(str, '/', false, 2, null) ? str : "/warp " + str, false, 2, null);
   }

   private void processRouteExecutionFallback(RouteExecutionFallback routeExecutionFallback) {
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      EtherwarpExecutorTask.INSTANCE.stopTask();
      secondaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
      this.processRouteexecItemplace();
      count = RangesKt.coerceIn(secondaryCount, 0, routeData.getWaypoints().size());
      primaryClientClass = null;
      alternateNestedState = primaryEnabled && !routeExecutionFallback.isRetryPrevious() ? RouteExecutor.Mode.End : RouteExecutor.Mode.RunRoute;
   }

   public static final void processItemPlace(ItemPlaceWaypoint itemPlaceWaypoint) {
      INSTANCE.processItemPlaceSecondary(itemPlaceWaypoint);
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (this.isRunning()) {
         switch (RouteExecutor.StateData.COUNT_ARRAY[alternateNestedState.ordinal()]) {
            case 1:
               this.processTargetExtended();
               break;
            case 2:
               this.processTargetFallback();
               break;
            case 3:
               this.processTargetAlternate();
               break;
            case 4:
               this.processTargetDirect();
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }
   }

   private void processRouteexecItemplace() {
      if (alternateCount != -1) {
         HotbarSlotStack.INSTANCE.processCount(alternateCount, "routeexec-itemplace");
      }

      alternateCount = -1;
      fallbackNestedState = RouteExecutor.PrimaryMode.FindItem;
   }

   public void processTargetPrimary(NamedSettingOption namedSettingOption, RouteExecutor.RouteExecutorSettings routeExecutorSettings) {
      if (this.isRunning() && (!(namedSettingOption instanceof RouteBase) || Objects.equals(routeData, namedSettingOption))) {
         this.processTarget(routeExecutorSettings);
      } else {
         this.processTarget(namedSettingOption, routeExecutorSettings);
      }
   }

   public final boolean isState() {
      BlockPos pos = MobHeadTextureUtil.resolveBlockPosForEntityPrimary(MinecraftAccessor.getPlayer());
      List waypoints = routeData.getWaypoints();
      ListIterator listIterator = waypoints.listIterator(waypoints.size());

      int idx;
      while (true) {
         if (listIterator.hasPrevious()) {
            RouteWaypoint routeWaypoint = (RouteWaypoint)listIterator.previous();
            if (!(WorldUtils.blockDistance(routeWaypoint.getPos(), pos) < 2.0)) {
               continue;
            }

            idx = listIterator.nextIndex();
            break;
         }

         idx = -1;
         break;
      }

      int index = idx;
      if (index == -1) {
         return false;
      } else {
         NebulaChatLogger.logText("Found player standing on point #" + (index + 1) + ", going to #" + (index + 2));
         primaryCount = index;
         count = index + 1;
         return true;
      }
   }

   @Subscribe
   public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
      this.processTarget();
   }

   public static final void processItemPlacePrimary(ItemPlaceWaypoint itemPlaceWaypoint) {
      if (fallbackNestedState == RouteExecutor.PrimaryMode.Rotate) {
         INSTANCE.processItemPlaceSecondary(itemPlaceWaypoint);
      }
   }

   private void processTargetPrimary() {
      if (lastUpdateInstant != null
         && KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), lastUpdateInstant), DurationKt.toDuration(3, DurationUnit.SECONDS))
            < 0) {
         alternateEnabled = true;
      } else {
         if (primaryCompletionCallback != null) {
            primaryCompletionCallback.run();
         }

         this.stopTask();
      }
   }

   private void processTargetSecondary() {
      primaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
      primaryCount = count;
      int idx = count++;
      if (primaryEnabled) {
         alternateNestedState = RouteExecutor.Mode.End;
      }
   }

   @Subscribe(
      priority = 100
   )
   public final void onWarpOutFailsafeEvent(WarpOutFailsafeEvent warpOutFailsafeEvent) {
      if (this.isRunning() && alternateNestedState == RouteExecutor.Mode.Warp) {
         warpOutFailsafeEvent.cancel();
      }
   }

   private void processTargetAlternate() {
      if (primaryClientClass == null) {
         alternateNestedState = RouteExecutor.Mode.RunRoute;
      } else {
         RouteExecutionFallback routeExecutionFallback2 = primaryClientClass;
         RouteWaypoint action = routeExecutionFallback2.getAction();
         if (action == null) {
            this.processRouteExecutionFallback(routeExecutionFallback2);
         } else {
            RouteWaypoint routeWaypoint = action;
            this.processWaypointNode(
               routeWaypoint,
               null,
               null,
               secondaryLastUpdateInstant,
               ((kotlin.jvm.functions.Function1) instant -> RouteExecutor.resolveLastUpdateInstantPrimary((kotlin.time.Instant) instant)),
               false,
               ((kotlin.jvm.functions.Function0) () -> RouteExecutor.resolveRouteExecutionFallback(routeExecutionFallback2)),
               ((kotlin.jvm.functions.Function1) routeExecutionFallback -> RouteExecutor.resolveRouteExecutionFallback(routeExecutionFallback2, (RouteExecutionFallback) routeExecutionFallback))
            );
         }
      }
   }

   public final int getCount() {
      return count;
   }

   private void processRouteExecutionFallbackPrimary(RouteExecutionFallback routeExecutionFallback) {
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      EtherwarpExecutorTask.INSTANCE.stopTask();
      primaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
      secondaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
      this.processRouteexecItemplace();
      secondaryCount = routeExecutionFallback.isRetryPrevious() ? this.resolveIndex() : count + 1;
      if (routeExecutionFallback.getAction() == null) {
         if (routeExecutionFallback.isRetryPrevious()) {
            count = secondaryCount;
            alternateNestedState = RouteExecutor.Mode.RunRoute;
         } else {
            this.stopTask();
         }
      } else {
         primaryClientClass = routeExecutionFallback;
         alternateNestedState = RouteExecutor.Mode.Fallback;
      }
   }

   @Subscribe
   public final void onFailsafeTriggerEvent(FailsafeTriggerEvent failsafeTriggerEvent) {
      lastUpdateInstant = System.INSTANCE.now();
   }

   private void processTargetFallback() {
      if (alternateEnabled) {
         if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), lastUpdateInstant), DurationKt.toDuration(2, DurationUnit.SECONDS))
            <= 0) {
            return;
         }

         alternateEnabled = false;
      } else if (fallbackEnabled) {
         alternateNestedState = RouteExecutor.Mode.End;
         fallbackEnabled = false;
         return;
      }

      if (routeData.getWaypoints().isEmpty()) {
         alternateNestedState = RouteExecutor.Mode.End;
      } else {
         if (count >= routeData.getWaypoints().size()) {
            if (!enabled) {
               alternateNestedState = RouteExecutor.Mode.End;
               return;
            }

            count = 0;
         }

         this.processWaypointNode(
            (RouteWaypoint)routeData.getWaypoints().get(count),
            this.getWaypointNode(),
            this.resolveWaypointNode(),
            primaryLastUpdateInstant,
            ((kotlin.jvm.functions.Function1) instant -> RouteExecutor.resolveLastUpdateInstant((kotlin.time.Instant) instant)),
            true,
            ((kotlin.jvm.functions.Function0) () -> { RouteExecutor.processRouteExecutor((RouteExecutor)(this)); return kotlin.Unit.INSTANCE; }),
            ((kotlin.jvm.functions.Function1) (_a0) -> { RouteExecutor.processRouteExecutor((RouteExecutor)(this), ((zip.nebula.client.feature.routes.engine.RouteExecutionFallback) _a0)); return kotlin.Unit.INSTANCE; })
         );
      }
   }

   public static final Unit resolveWaypointNodePrimary(RouteWaypoint routeWaypoint, PathfindingEngine.Settings settings) {
      ((WalkWaypoint)routeWaypoint).updateEntry(PathfindingEngine.INSTANCE.resolveTravelModes(clientClass), settings);
      return Unit.INSTANCE;
   }

   public static final void processEnabled(boolean flag, Function0 action) {
      if (flag) {
         Runnable callback = secondaryNestedState.getCallback();
         if (callback != null) {
            callback.run();
         }
      }

      action.invoke();
   }

   public final RouteBase getRouteData() {
      return routeData;
   }

   @Subscribe
   public final void onRouteCompleteEvent(RouteCompleteEvent routeCompleteEvent) {
      if (this.isRunning()) {
         if (fallbackNestedState == RouteExecutor.PrimaryMode.SwapBack) {
            RouteWaypoint waypointNodePrimary = this.getWaypointNodePrimary();
            if ((waypointNodePrimary instanceof ItemPlaceWaypoint) && ((waypointNodePrimary instanceof ItemPlaceWaypoint ? (ItemPlaceWaypoint)waypointNodePrimary : null).isAimAtCenter())) {
               return;
            }
         }

         if (this.getWaypointNodePrimary() instanceof WaitForPositionWaypoint) {
            Object orNull = CollectionsKt.getOrNull(routeData.getWaypoints(), count - 1);
            if ((orNull instanceof ItemPlaceWaypoint) && ((orNull instanceof ItemPlaceWaypoint ? (ItemPlaceWaypoint)orNull : null).isAimAtCenter())) {
               return;
            }
         }
      }

      lastUpdateInstant = System.INSTANCE.now();
      if (this.isRunning()) {
         fallbackEnabled = true;
      }
   }

   private void processWaypointNode(
      RouteWaypoint routeWaypoint, RouteWaypoint routeWaypoint2, RouteWaypoint routeWaypoint3, Instant instant, Function1 callback, boolean flag, Function0 action, Function1 callback2
   ) {
      switch ((Object) (routeWaypoint)) {
         case zip.nebula.client.feature.routes.waypoint.WalkWaypoint _ -> {
      this.processWaypointNode(routeWaypoint, ((WalkWaypoint)routeWaypoint).getReachDistance(), routeWaypoint2, routeWaypoint3, flag, action, ((kotlin.jvm.functions.Function1) settings -> RouteExecutor.resolveWaypointNodePrimary(routeWaypoint, (PathfindingEngine.Settings) settings)));
         }
         case zip.nebula.client.feature.routes.waypoint.AotvWaypoint _ -> {
      this.processWaypointNode(routeWaypoint, ((AotvWaypoint)routeWaypoint).getReachDistance(), routeWaypoint2, routeWaypoint3, flag, action, ((kotlin.jvm.functions.Function1) settings -> RouteExecutor.resolveWaypointNode(routeWaypoint, (PathfindingEngine.Settings) settings)));
         }
         case zip.nebula.client.feature.routes.waypoint.EtherwarpWaypoint _ -> {
      this.processEtherwarp((EtherwarpWaypoint)routeWaypoint, routeWaypoint2, routeWaypoint3, flag, action);
         }
         case zip.nebula.client.feature.routes.waypoint.WaitTimeWaypoint _ -> {
      this.processWaitTime((WaitTimeWaypoint)routeWaypoint, instant, callback, action);
         }
         case zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint _ -> {
      this.processWaitForPosition((WaitForPositionWaypoint)routeWaypoint, instant, callback, action, callback2);
         }
         case zip.nebula.client.feature.routes.waypoint.ItemPlaceWaypoint _ -> {
      this.processItemPlace((ItemPlaceWaypoint)routeWaypoint, action);
         }
         case null, default -> {
      throw new NoWhenBranchMatchedException();
         }
      }
   }

   public static final Unit resolveRouteExecutionFallback(RouteExecutionFallback routeExecutionFallback, RouteExecutionFallback routeExecutionFallback2) {
      INSTANCE.processRouteExecutionFallback(routeExecutionFallback);
      return Unit.INSTANCE;
   }

   static {
      SubTaskBase[] subTaskBases = new SubTaskBase[]{EtherwarpExecutorTask.INSTANCE, RotationController.INSTANCE};
      items = CollectionsKt.listOf(subTaskBases);
   }

   public final int getPrimaryCount() {
      return primaryCount;
   }

   public static final Unit resolveRouteExecutionFallback(RouteExecutionFallback routeExecutionFallback) {
      INSTANCE.processRouteExecutionFallback(routeExecutionFallback);
      return Unit.INSTANCE;
   }

   public static final Unit resolveLobby() {
      if (MinecraftAccessor.getPlayer() != null) {
         NebulaChatLogger.valueWithDefaults("/lobby", false, 2, null);
         timeoutDuration.reset();
      }

      return Unit.INSTANCE;
   }

   public static final void processRouteExecutor(RouteExecutor routeExecutor) {
      routeExecutor.processTargetSecondary();
   }

   private void processTargetExtended() {
      if (SkyBlockProfileTracker.INSTANCE.isAltActive() && CooldownTimer.hasElapsedWithDefaults(timeoutDuration, false, 1, null)) {
         if (!SkyBlockProfileTracker.INSTANCE.isActive()) {
            NebulaChatLogger.processTextPrimary("Route Executor is designed only for Hypixel!");
            this.processTargetPrimary();
         } else {
            if (!SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) {
               if (Objects.equals(SkyBlockProfileTracker.INSTANCE.getTEXT(), "limbo")) {
                  timeoutDuration.reset();
                  TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(80, ((kotlin.jvm.functions.Function0) RouteExecutor::resolveLobby));
               } else {
                  NebulaChatLogger.valueWithDefaults("/skyblock", false, 2, null);
                  timeoutDuration.reset();
               }
            } else if (nestedState != null && SkyBlockProfileTracker.INSTANCE.getEntry() != nestedState) {
               if (!SkyBlockProfileTracker.INSTANCE.isFallbackActive()) {
                  return;
               }

               String str = activeWarpCommand;
               if (activeWarpCommand == null) {
                  str = nestedState.getAltText();
               }

               this.startText(str);
               timeoutDuration.rewindByDuration(DurationKt.toDuration(2, DurationUnit.SECONDS));
               if (activeWarpCommand != null) {
                  secondaryEnabled = true;
               }
            } else if (activeWarpCommand != null && !secondaryEnabled) {
               if (!SkyBlockProfileTracker.INSTANCE.isFallbackActive()) {
                  return;
               }

               this.startText(activeWarpCommand);
               timeoutDuration.rewindByDuration(DurationKt.toDuration(2, DurationUnit.SECONDS));
               secondaryEnabled = true;
            } else {
               if (!PathfindingMapCache.INSTANCE.isActive()) {
                  return;
               }

               alternateNestedState = RouteExecutor.Mode.RunRoute;
            }
         }
      }
   }

   public static final void processEnabledPrimary(boolean flag, Function0 action) {
      if (flag) {
         Runnable callback = primaryNestedState.getCallback();
         if (callback != null) {
            callback.run();
         }
      }

      action.invoke();
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (this.isRunning() && alternateNestedState == RouteExecutor.Mode.Warp) {
         String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
         if (str.startsWith("Couldn't warp you! Try again later.")) {
            label87: {
               String text = StringsKt.removeSuffix(StringsKt.removePrefix(str, "Couldn't warp you! Try again later. ("), ")");
               switch (text.hashCode()) {
                  case -2057553883:
                     if (text.equals("DYNAMIC_POOL_ERROR")) {
                        NebulaChatLogger.valueWithDefaults("/lobby", false, 2, null);
                        timeoutDuration.reset();
                        secondaryEnabled = false;
                        return;
                     }
                     break;
                  case -803005599:
                     if (text.equals("PLAYER_TRANSFER_COOLDOWN")) {
                        break label87;
                     }
                     break;
                  case 1073503907:
                     if (text.equals("SERVERS_DID_NOT_ACCEPT")) {
                        break label87;
                     }
               }

               NebulaChatLogger.processTextPrimary("Unexpected warp error: " + text);
               NebulaChatLogger.valueWithDefaults("/lobby", false, 2, null);
               timeoutDuration.reset();
               secondaryEnabled = false;
               return;
            }

            timeoutDuration.reset();
            secondaryEnabled = false;
         } else if (str.startsWith("SkyBlock is currently undergoing maintenance")
            || str.startsWith("Take note! SkyBlock is currently updating!")) {
            timeoutDuration.reset();
            this.processTargetPrimary();
         } else if (str.startsWith("You haven't unlocked this fast travel destination")
            || str.startsWith("You need to have visited this island at least once")
            || str.startsWith("Unknown destination! Check the Fast Travel menu to view options!")
            || str.startsWith("Jerry's Workshop is only available during the season of")
            || str.startsWith("[NPC] Mayor Aura: Progress comes at a cost.")) {
            String text2 = activeWarpCommand;
            if (activeWarpCommand == null) {
               text2 = nestedState.getAltText();
            }

            NebulaChatLogger.processTextPrimary("Failed to warp to \"" + text2 + "\".");
            timeoutDuration.reset();
            this.processTargetPrimary();
         }
      }
   }

   public static final void processTargetInternal() {
      Runnable failCallback = secondaryNestedState.getFailCallback();
      if (failCallback != null) {
         failCallback.run();
      }

      INSTANCE.processTargetPrimary();
   }

   private RouteWaypoint resolveWaypointNode() {
      return !enabled && count >= routeData.getWaypoints().size() - 1
         ? null
         : (RouteWaypoint)routeData.getWaypoints().get((count + 1) % routeData.getWaypoints().size());
   }

   private void processItemPlaceSecondary(ItemPlaceWaypoint itemPlaceWaypoint) {
      if (itemPlaceWaypoint.isAimAtCenter()) {
         FailsafeWarpDetector.INSTANCE.setCooldownTimer(1500L);
      }

      InputController.INSTANCE.rightClick();
      fallbackNestedState = RouteExecutor.PrimaryMode.SwapBack;
   }

   private void processItemPlace(ItemPlaceWaypoint itemPlaceWaypoint, Function0 action) {
      switch (RouteExecutor.StateData.SECONDARY_COUNT_ARRAY[fallbackNestedState.ordinal()]) {
         case 1:
            SkyBlockMenuHelper skyBlockMenuHelper = SkyBlockMenuHelper.INSTANCE;
            String[] strs = new String[]{itemPlaceWaypoint.getItemId()};
            Integer intVal = skyBlockMenuHelper.resolveCount(strs);
            if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), alternateLastUpdateInstant), itemPlaceWaypoint.getCooldown())
                  >= 0
               && intVal != null) {
               alternateCount = intVal;
               HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, intVal, "routeexec-itemplace", null, 4, null);
               fallbackNestedState = RouteExecutor.PrimaryMode.Rotate;
            } else {
               this.processRouteexecItemplace();
               action.invoke();
            }
            break;
         case 2:
            if (itemPlaceWaypoint.isAimAtCenter() && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != alternateCount) {
               return;
            }

            if (RotationController.INSTANCE.isRunning()) {
               return;
            }

            RotationTarget rotationTarget;
            if (itemPlaceWaypoint.isAimAtCenter()) {
               rotationTarget = new ExactAim(Rotation.COMPANION
                     .resolveRotationSecondary(WorldUtils.centerOf(itemPlaceWaypoint.getPos()), MinecraftAccessor.getPlayer().getEyePosition()));
            } else {
               BlockAim blockAim = new BlockAim(itemPlaceWaypoint.getPos());
               rotationTarget = Rotation.Companion.applyWithDefaults(
                        Rotation.COMPANION, itemPlaceWaypoint.getPos(), 4.5, null, false, false, false, false, false, false, false, null, 2044, null
                     )
                     != null
                  ? blockAim
                  : null;
            }

            RotationTarget rotationTarget2 = rotationTarget;
            if (rotationTarget2 == null) {
               this.processItemPlaceSecondary(itemPlaceWaypoint);
            } else {
               RotationController.invokeWithDefaults(
                  RotationController.INSTANCE,
                  rotationTarget2,
                  new AimSettings(distance, false, ((Runnable) () -> RouteExecutor.processItemPlacePrimary(itemPlaceWaypoint)), ((Runnable) () -> RouteExecutor.processItemPlace(itemPlaceWaypoint))),
                  false,
                  4,
                  null
               );
            }
            break;
         case 3:
            this.processRouteexecItemplace();
            alternateLastUpdateInstant = System.INSTANCE.now();
            action.invoke();
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }
   }

   private Integer resolveIndex() {
      return count > 0
         ? count - 1
         : (enabled && !routeData.getWaypoints().isEmpty() ? CollectionsKt.getLastIndex(routeData.getWaypoints()) : null);
   }

   private void processTargetDirect() {
      if (completionCallback != null) {
         completionCallback.run();
      }

      if (!primaryEnabled) {
         routeData = RouteRegistry.INSTANCE.createDefault(BlockPos.ZERO);
         count = 0;
      }

      this.stopTask();
   }

   private void resetRouteExecutionFallback(RouteExecutionFallback routeExecutionFallback) {
      if (routeExecutionFallback != null && (!routeExecutionFallback.isRetryPrevious() || this.resolveIndex() != null)) {
         this.processRouteExecutionFallbackPrimary(routeExecutionFallback);
      } else {
         this.processTargetSecondary();
      }
   }

   public static final class RouteExecutorSettings {
      public final boolean loop;
      public final boolean oneWaypoint;
      public final boolean detectIndex;
      public final boolean tryAnyVisible;
      public final boolean tryToLastPoint;
      public final boolean shouldWarp;
      public final String overrideWarpCommand;
      public final SkyBlockProfileTracker.Stage overrideLocation;
      public final PathfindingEngine.Settings walkingConfig;
      public final PathTravelModes walkModes;
      public final EtherwarpExecutorTask.EtherwarpSettings etherwarpConfig;
      public final double itemPlaceRotationDurationModifier;
      public final Runnable callback;
      public final Runnable failCallback;
      public static final int COUNT = 8;

      public final SkyBlockProfileTracker.Stage getOverrideLocation() {
         return this.overrideLocation;
      }

      public final boolean isOneWaypoint() {
         return this.oneWaypoint;
      }

      public final Runnable getFailCallback() {
         return this.failCallback;
      }

      public final boolean isTryToLastPoint() {
         return this.tryToLastPoint;
      }

      public final double getItemPlaceRotationDurationModifier() {
         return this.itemPlaceRotationDurationModifier;
      }

      public final boolean shouldWarp() {
         return this.shouldWarp;
      }

      public RouteExecutorSettings() {
         this(false, false, false, false, false, false, null, null, null, null, null, 0.0, null, null, 16383, null);
      }

      public RouteExecutorSettings(
         boolean loop2,
         boolean oneWaypoint2,
         boolean detectIndex2,
         boolean tryAnyVisible2,
         boolean tryToLastPoint2,
         boolean shouldWarp2,
         String overrideWarpCommand2,
         SkyBlockProfileTracker.Stage overrideLocation2,
         PathfindingEngine.Settings walkingConfig2,
         PathTravelModes walkModes2,
         EtherwarpExecutorTask.EtherwarpSettings etherwarpConfig2,
         double itemPlaceRotationDurationModifier2,
         Runnable callback2,
         Runnable failCallback2
      ) {
         this.loop = loop2;
         this.oneWaypoint = oneWaypoint2;
         this.detectIndex = detectIndex2;
         this.tryAnyVisible = tryAnyVisible2;
         this.tryToLastPoint = tryToLastPoint2;
         this.shouldWarp = shouldWarp2;
         this.overrideWarpCommand = overrideWarpCommand2;
         this.overrideLocation = overrideLocation2;
         this.walkingConfig = walkingConfig2;
         this.walkModes = walkModes2;
         this.etherwarpConfig = etherwarpConfig2;
         this.itemPlaceRotationDurationModifier = itemPlaceRotationDurationModifier2;
         this.callback = callback2;
         this.failCallback = failCallback2;
      }

      public RouteExecutorSettings(
         boolean flag,
         boolean flag2,
         boolean flag3,
         boolean flag4,
         boolean flag5,
         boolean flag6,
         String str,
         SkyBlockProfileTracker.Stage stage,
         PathfindingEngine.Settings settings,
         PathTravelModes pathTravelModes,
         EtherwarpExecutorTask.EtherwarpSettings etherwarpSettings,
         double doubleVal,
         Runnable task,
         Runnable task2,
         int idx,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((idx & 1) != 0) {
            flag = false;
         }

         if ((idx & 2) != 0) {
            flag2 = false;
         }

         if ((idx & 4) != 0) {
            flag3 = true;
         }

         if ((idx & 8) != 0) {
            flag4 = false;
         }

         if ((idx & 16) != 0) {
            flag5 = false;
         }

         if ((idx & 32) != 0) {
            flag6 = false;
         }

         if ((idx & 64) != 0) {
            str = null;
         }

         if ((idx & 128) != 0) {
            stage = null;
         }

         if ((idx & 256) != 0) {
            settings = new PathfindingEngine.Settings(null, null, null, 0.0, null, null, 0.0, false, 0L, null, null, null, null, null, null, null, false, 131071, null);
         }

         if ((idx & 512) != 0) {
            pathTravelModes = new PathTravelModes(false, false, false, false, false, false, 63, null);
         }

         if ((idx & 1024) != 0) {
            etherwarpSettings = new EtherwarpExecutorTask.EtherwarpSettings(null, false, false, false, false, null, false, null, null, null, null, null, null, null, null, 32767, null);
         }

         if ((idx & 2048) != 0) {
            doubleVal = 0.5;
         }

         if ((idx & 4096) != 0) {
            task = null;
         }

         if ((idx & 8192) != 0) {
            task2 = null;
         }

         this(flag, flag2, flag3, flag4, flag5, flag6, str, stage, settings, pathTravelModes, etherwarpSettings, doubleVal, task, task2);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof RouteExecutor.RouteExecutorSettings)) {
            return false;
         } else {
            RouteExecutor.RouteExecutorSettings routeExecutorSettings = (RouteExecutor.RouteExecutorSettings)other;
            if (this.loop != routeExecutorSettings.loop) {
               return false;
            } else if (this.oneWaypoint != routeExecutorSettings.oneWaypoint) {
               return false;
            } else if (this.detectIndex != routeExecutorSettings.detectIndex) {
               return false;
            } else if (this.tryAnyVisible != routeExecutorSettings.tryAnyVisible) {
               return false;
            } else if (this.tryToLastPoint != routeExecutorSettings.tryToLastPoint) {
               return false;
            } else if (this.shouldWarp != routeExecutorSettings.shouldWarp) {
               return false;
            } else if (!Objects.equals(this.overrideWarpCommand, routeExecutorSettings.overrideWarpCommand)) {
               return false;
            } else if (this.overrideLocation != routeExecutorSettings.overrideLocation) {
               return false;
            } else if (!Objects.equals(this.walkingConfig, routeExecutorSettings.walkingConfig)) {
               return false;
            } else if (!Objects.equals(this.walkModes, routeExecutorSettings.walkModes)) {
               return false;
            } else if (!Objects.equals(this.etherwarpConfig, routeExecutorSettings.etherwarpConfig)) {
               return false;
            } else if (Double.compare(this.itemPlaceRotationDurationModifier, routeExecutorSettings.itemPlaceRotationDurationModifier) != 0) {
               return false;
            } else {
               return (Objects.equals(this.callback, routeExecutorSettings.callback)) && (Objects.equals(this.failCallback, routeExecutorSettings.failCallback));
            }
         }
      }

      @Override
      public String toString() {
         Runnable failCallback2 = this.failCallback;
         Runnable callback2 = this.callback;
         double itemPlaceRotationDurationModifier2 = this.itemPlaceRotationDurationModifier;
         EtherwarpExecutorTask.EtherwarpSettings etherwarpConfig2 = this.etherwarpConfig;
         PathTravelModes walkModes2 = this.walkModes;
         PathfindingEngine.Settings walkingConfig2 = this.walkingConfig;
         SkyBlockProfileTracker.Stage overrideLocation2 = this.overrideLocation;
         String overrideWarpCommand2 = this.overrideWarpCommand;
         boolean shouldWarp2 = this.shouldWarp;
         boolean tryToLastPoint2 = this.tryToLastPoint;
         boolean tryAnyVisible2 = this.tryAnyVisible;
         boolean detectIndex2 = this.detectIndex;
         boolean oneWaypoint2 = this.oneWaypoint;
         boolean loop2 = this.loop;
         return "RouteExecutorSettings(loop="
            + loop2
            + ", oneWaypoint="
            + oneWaypoint2
            + ", detectIndex="
            + detectIndex2
            + ", tryAnyVisible="
            + tryAnyVisible2
            + ", tryToLastPoint="
            + tryToLastPoint2
            + ", shouldWarp="
            + shouldWarp2
            + ", overrideWarpCommand="
            + overrideWarpCommand2
            + ", overrideLocation="
            + overrideLocation2
            + ", walkingConfig="
            + walkingConfig2
            + ", walkModes="
            + walkModes2
            + ", etherwarpConfig="
            + etherwarpConfig2
            + ", itemPlaceRotationDurationModifier="
            + itemPlaceRotationDurationModifier2
            + ", callback="
            + callback2
            + ", failCallback="
            + failCallback2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Boolean.hashCode(this.loop);
         idx = idx * 31 + Boolean.hashCode(this.oneWaypoint);
         idx = idx * 31 + Boolean.hashCode(this.detectIndex);
         idx = idx * 31 + Boolean.hashCode(this.tryAnyVisible);
         idx = idx * 31 + Boolean.hashCode(this.tryToLastPoint);
         idx = idx * 31 + Boolean.hashCode(this.shouldWarp);
         idx = idx * 31 + (this.overrideWarpCommand == null ? 0 : this.overrideWarpCommand.hashCode());
         idx = idx * 31 + (this.overrideLocation == null ? 0 : this.overrideLocation.hashCode());
         idx = idx * 31 + this.walkingConfig.hashCode();
         idx = idx * 31 + this.walkModes.hashCode();
         idx = idx * 31 + this.etherwarpConfig.hashCode();
         idx = idx * 31 + Double.hashCode(this.itemPlaceRotationDurationModifier);
         idx = idx * 31 + (this.callback == null ? 0 : this.callback.hashCode());
         return idx * 31 + (this.failCallback == null ? 0 : this.failCallback.hashCode());
      }

      public final PathTravelModes getWalkModes() {
         return this.walkModes;
      }

      public final boolean isDetectIndex() {
         return this.detectIndex;
      }

      public final Runnable getCallback() {
         return this.callback;
      }

      public final String getOverrideWarpCommand() {
         return this.overrideWarpCommand;
      }

      public final boolean isLoop() {
         return this.loop;
      }

      public final PathfindingEngine.Settings getWalkingConfig() {
         return this.walkingConfig;
      }

      public final EtherwarpExecutorTask.EtherwarpSettings getEtherwarpConfig() {
         return this.etherwarpConfig;
      }

      public final boolean isTryAnyVisible() {
         return this.tryAnyVisible;
      }
   
      public RouteExecutorSettings(boolean flag, boolean flag2, EtherwarpExecutorTask.EtherwarpSettings etherwarpSettings, Runnable task, Runnable task2) {
         this(false, false, false, false, flag, flag2, (String) null, (SkyBlockProfileTracker.Stage) null, (PathfindingEngine.Settings) null, (PathTravelModes) null, etherwarpSettings, 0.0, task, task2, 3023, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public RouteExecutorSettings(boolean flag, EtherwarpExecutorTask.EtherwarpSettings etherwarpSettings, Runnable task, Runnable task2) {
         this(false, false, false, false, false, flag, (String) null, (SkyBlockProfileTracker.Stage) null, (PathfindingEngine.Settings) null, (PathTravelModes) null, etherwarpSettings, 0.0, task, task2, 3039, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public RouteExecutorSettings(boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5, PathfindingEngine.Settings settings, EtherwarpExecutorTask.EtherwarpSettings etherwarpSettings, Runnable task, Runnable task2) {
         this(flag, flag2, flag3, flag4, false, flag5, (String) null, (SkyBlockProfileTracker.Stage) null, settings, (PathTravelModes) null, etherwarpSettings, 0.0, task, task2, 2768, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public RouteExecutorSettings(boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5, Runnable task, Runnable task2) {
         this(flag, flag2, flag3, false, flag4, flag5, (String) null, (SkyBlockProfileTracker.Stage) null, (PathfindingEngine.Settings) null, (PathTravelModes) null, (EtherwarpExecutorTask.EtherwarpSettings) null, 0.0, task, task2, 4040, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public RouteExecutorSettings(boolean flag, boolean flag2, boolean flag3, boolean flag4, PathfindingEngine.Settings settings, EtherwarpExecutorTask.EtherwarpSettings etherwarpSettings, Runnable task, Runnable task2) {
         this(flag, flag2, flag3, false, false, flag4, (String) null, (SkyBlockProfileTracker.Stage) null, settings, (PathTravelModes) null, etherwarpSettings, 0.0, task, task2, 2776, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public RouteExecutorSettings(boolean flag, boolean flag2, boolean flag3, boolean flag4, PathfindingEngine.Settings settings, EtherwarpExecutorTask.EtherwarpSettings etherwarpSettings, double doubleVal, Runnable task, Runnable task2) {
         this(flag, flag2, flag3, false, false, flag4, (String) null, (SkyBlockProfileTracker.Stage) null, settings, (PathTravelModes) null, etherwarpSettings, doubleVal, task, task2, 728, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public RouteExecutorSettings(boolean flag) {
         this(false, false, flag, false, false, false, (String) null, (SkyBlockProfileTracker.Stage) null, (PathfindingEngine.Settings) null, (PathTravelModes) null, (EtherwarpExecutorTask.EtherwarpSettings) null, 0.0, (Runnable) null, (Runnable) null, 16379, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public RouteExecutorSettings(boolean flag, boolean flag2, Runnable task, Runnable task2) {
         this(false, false, flag, false, false, flag2, (String) null, (SkyBlockProfileTracker.Stage) null, (PathfindingEngine.Settings) null, (PathTravelModes) null, (EtherwarpExecutorTask.EtherwarpSettings) null, 0.0, task, task2, 4059, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public RouteExecutorSettings(boolean flag, Runnable task, Runnable task2) {
         this(false, false, false, false, false, flag, (String) null, (SkyBlockProfileTracker.Stage) null, (PathfindingEngine.Settings) null, (PathTravelModes) null, (EtherwarpExecutorTask.EtherwarpSettings) null, 0.0, task, task2, 4063, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public RouteExecutorSettings(boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5, String str, Runnable task, Runnable task2) {
         this(flag, false, flag2, flag3, flag4, flag5, str, (SkyBlockProfileTracker.Stage) null, (PathfindingEngine.Settings) null, (PathTravelModes) null, (EtherwarpExecutorTask.EtherwarpSettings) null, 0.0, task, task2, 3970, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public RouteExecutorSettings(boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5, boolean flag6) {
         this(flag, flag2, flag3, flag4, flag5, flag6, (String) null, (SkyBlockProfileTracker.Stage) null, (PathfindingEngine.Settings) null, (PathTravelModes) null, (EtherwarpExecutorTask.EtherwarpSettings) null, 0.0, (Runnable) null, (Runnable) null, 16320, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}



   public static enum Mode {
      Warp,
      RunRoute,
      Fallback,
      End;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static enum PrimaryMode {
      FindItem,
      Rotate,
      SwapBack;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class StateData {
      public static final int[] COUNT_ARRAY;
      public static final int[] PRIMARY_COUNT_ARRAY;
      public static final int[] SECONDARY_COUNT_ARRAY;

      static {
         int[] idxs = new int[RouteExecutor.Mode.values().length];

         try {
            idxs[RouteExecutor.Mode.Warp.ordinal()] = 1;
         } catch (NoSuchFieldError ex) {
         }

         try {
            idxs[RouteExecutor.Mode.RunRoute.ordinal()] = 2;
         } catch (NoSuchFieldError ex2) {
         }

         try {
            idxs[RouteExecutor.Mode.Fallback.ordinal()] = 3;
         } catch (NoSuchFieldError ex3) {
         }

         try {
            idxs[RouteExecutor.Mode.End.ordinal()] = 4;
         } catch (NoSuchFieldError ex4) {
         }

         COUNT_ARRAY = idxs;
         idxs = new int[WalkTaskStatus.values().length];

         try {
            idxs[WalkTaskStatus.Running.ordinal()] = 1;
         } catch (NoSuchFieldError ex5) {
         }

         try {
            idxs[WalkTaskStatus.Reached.ordinal()] = 2;
         } catch (NoSuchFieldError ex6) {
         }

         try {
            idxs[WalkTaskStatus.TimedOut.ordinal()] = 3;
         } catch (NoSuchFieldError ex7) {
         }

         PRIMARY_COUNT_ARRAY = idxs;
         idxs = new int[RouteExecutor.PrimaryMode.values().length];

         try {
            idxs[RouteExecutor.PrimaryMode.FindItem.ordinal()] = 1;
         } catch (NoSuchFieldError ex8) {
         }

         try {
            idxs[RouteExecutor.PrimaryMode.Rotate.ordinal()] = 2;
         } catch (NoSuchFieldError ex9) {
         }

         try {
            idxs[RouteExecutor.PrimaryMode.SwapBack.ordinal()] = 3;
         } catch (NoSuchFieldError ex10) {
         }

         SECONDARY_COUNT_ARRAY = idxs;
      }
   }
}
