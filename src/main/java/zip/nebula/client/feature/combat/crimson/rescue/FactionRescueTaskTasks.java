package zip.nebula.client.feature.combat.crimson.rescue;


import zip.nebula.client.feature.combat.crimson.CrimsonIsleLandmarks;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.TaskStepResult;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.grid.BlockPathTarget;
import zip.nebula.client.util.pathfinding.search.PathPlan;
import zip.nebula.client.util.pathfinding.engine.PathPoint;
import zip.nebula.client.util.pathfinding.search.PathSearchStatus;
import zip.nebula.client.util.pathfinding.engine.PathSegment;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.KeyMovementController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.player.PlayerLocationFormatter;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.text.StateLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.combat.core.GuardState;

/** Extracted helper routines for {@link FactionRescueTask}. */
final class FactionRescueTaskTasks {
    private FactionRescueTaskTasks() {}

    static void updateFactionRescue(FactionRescueTask self) {
      self.updateFactionRescueSafe();
      self.secondaryItems = self.collectItems();
      self.initialCounter = self.resolveFactionRescueNow();
      self.fallbackCounter = self.counter;
      self.cachedActive = false;
      self.activeLabel = null;
      self.currentItems = self.collectItemsNow();
      self.targetActive = self.shouldFactionRescueNow() && !self.latestActive;
      self.updateFactionRescueDirect();
      self.pendingCounter = self.resolveFactionRescue();
      Collection values = RescueGuardStealthSolver.INSTANCE.getOrderedMap().values();
      String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
      String str = self.resolveWaypointArea().getBlockPos().toShortString();
      int pendingCounter2 = self.pendingCounter;
      int count = self.items.size();
      int nextCounter2 = self.nextCounter;
      int count2 = values.size();
      Iterable iterable = values;
      int idx = count2;
      int index = nextCounter2;
      int index2 = count;
      int index3 = pendingCounter2;
      String text = str;
      String text2 = noPlayer;
      String text3 = "Faction Rescue";
      int index4;
      if (((Collection)iterable).isEmpty()) {
         index4 = 0;
      } else {
         int index5 = 0;

         for (Object item : iterable) {
            RescueGuardTracker rescueGuardTracker = (RescueGuardTracker)item;
            if (rescueGuardTracker.shouldRescueGuard()) {
               if (++index5 < 0) {
                  CollectionsKt.throwCountOverflow();
               }
            }
         }

         index4 = index5;
      }

      int index6 = index4;
      int count3 = self.visitedSet.size();
      int count4 = self.secondaryItems.size();
      boolean targetActive2 = self.targetActive;
      iterable = RangesKt.until(self.nextCounter, Math.min(self.pendingCounter, self.items.size()));
      boolean matched = targetActive2;
      int index7 = count4;
      int index8 = count3;
      Collection list = new ArrayList();

      for (Object item2 : iterable) {
         int index9 = ((Number)item2).intValue();
         if (!self.canFactionRescue(index9)) {
            list.add(item2);
         }
      }

      List list2 = (List)list;
      iterable = list2;
      list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item3 : iterable) {
         int index10 = ((Number)item3).intValue();
         list.add(index10 + " " + (self.isBlockPos((BlockPos)self.items.get(index10)) ? "in an area" : "without footing"));
      }

      list2 = (List)list;
      iterable = self.primaryItems;
      list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item4 : iterable) {
         FactionRescueTask.GuardPatrolWindow guardPatrolWindow2 = (FactionRescueTask.GuardPatrolWindow)item4;
         index4 = guardPatrolWindow2.getCounter();
         Iterable trackedSet2 = guardPatrolWindow2.getTrackedSet();
         int activeCounter2 = guardPatrolWindow2.getActiveCounter();
         int index11 = index4;
         Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(trackedSet2, 10));

         for (Object item5 : trackedSet2) {
            RescueGuardTracker rescueGuardTracker2 = (RescueGuardTracker)item5;
            list3.add(rescueGuardTracker2.getX());
         }

         List list4 = (List)list3;
         list.add(index11 + ".." + activeCounter2 + " for " + list4);
      }

      List list5 = (List)list;
      int count5 = self.currentItems.size();
      NebulaChatLogger.logText(
         text3,
         "Walking from "
            + text2
            + " to "
            + text
            + " (block "
            + index3
            + " of "
            + index2
            + ", the next to pass is "
            + index
            + "): "
            + idx
            + " guards, "
            + index6
            + " on a round ("
            + index8
            + " of them kept out of), "
            + index7
            + " areas, sneaking "
            + matched
            + ", blocks left out "
            + list2
            + ", stretches "
            + list5
            + " of "
            + count5
            + " points"
      );
      PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, self.resolveWaypointArea(), null, self.resolveArmorStandFilter(), null, 10, null);
   }

    static void updateFactionRescueDirect(FactionRescueTask self) {
      Iterable values = RescueGuardStealthSolver.INSTANCE.getOrderedMap().values();
      Collection list = new ArrayList();

      for (Object item : values) {
         RescueGuardTracker rescueGuardTracker = (RescueGuardTracker)item;
         if (rescueGuardTracker.shouldRescueGuard() && !self.visitedSet.contains(rescueGuardTracker.getX())) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      self.defaultCounter = self.resolveFactionRescueSafe();
      Iterable currentItems2 = self.currentItems;
      int idx = 0;
      Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(currentItems2, 10));
      int index = 0;

      for (Object item2 : currentItems2) {
         int index2 = index++;
         if (index2 < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         Vec3 vec = (Vec3)item2;
         boolean matched = self.canFactionRescueNow(index2);
         Iterable iterable = list2;
         Collection list4 = new ArrayList();

         for (Object item3 : iterable) {
            RescueGuardTracker rescueGuardTracker2 = (RescueGuardTracker)item3;
            Iterable collection = rescueGuardTracker2.getCollection();
            boolean matched2;
            if (collection instanceof Collection && ((Collection)collection).isEmpty()) {
               matched2 = false;
            } else {
               label157: {
                  for (Object item4 : collection) {
                     GuardState guardState = (GuardState)item4;
                     if (RescueGuardStealthSolver.INSTANCE.formatHeard(guardState, vec, matched) != null) {
                        matched2 = true;
                        break label157;
                     }
                  }

                  matched2 = false;
               }
            }

            if (matched2) {
               list4.add(item3);
            }
         }

         list3.add((List)list4);
      }

      List list5 = (List)list3;
      ArrayList list6 = new ArrayList();
      idx = 0;

      while (idx < self.currentItems.size()) {
         if (((List)list5.get(idx)).isEmpty()) {
            idx++;
         } else {
            int index3 = idx;
            HashSet set = new HashSet((Collection)list5.get(idx));

            for (int i = idx + 1; i < self.currentItems.size() && i - index3 <= 4; i++) {
               if (!((Collection)list5.get(i)).isEmpty()) {
                  index3 = i;
                  CollectionsKt.addAll(set, (Iterable)list5.get(i));
               }
            }

            list6.add(new FactionRescueTask.GuardPatrolWindow(idx, index3, set));
            idx = index3 + 1;
         }
      }

      Iterable iterable2 = list6;

      for (Object item5 : iterable2) {
         FactionRescueTask.GuardPatrolWindow guardPatrolWindow2;
         boolean matched3;
         label94: {
            FactionRescueTask.GuardPatrolWindow guardPatrolWindow3 = (FactionRescueTask.GuardPatrolWindow)item5;
            guardPatrolWindow2 = guardPatrolWindow3;
            if (guardPatrolWindow3.getCounter() <= self.latestCounter + 4) {
               HashSet activeVisitedSet2 = self.activeVisitedSet;
               Iterable trackedSet2 = guardPatrolWindow3.getTrackedSet();
               HashSet set2 = activeVisitedSet2;
               Collection list7 = new ArrayList(CollectionsKt.collectionSizeOrDefault(trackedSet2, 10));

               for (Object item6 : trackedSet2) {
                  RescueGuardTracker rescueGuardTracker3 = (RescueGuardTracker)item6;
                  list7.add(rescueGuardTracker3.getX());
               }

               List list8 = (List)list7;
               guardPatrolWindow2 = guardPatrolWindow3;
               if (set2.containsAll(list8)) {
                  matched3 = true;
                  break label94;
               }
            }

            matched3 = false;
         }

         guardPatrolWindow2.setActive(matched3);
      }

      self.primaryItems = list6;
   }

    static TaskStepResult resolveStepResultDirect(FactionRescueTask self) {
      self.updateFactionRescueNext();
      String activeLabel2 = self.activeLabel;
      if (activeLabel2 != null) {
         return self.resolveStepResultSafe(activeLabel2);
      } else if (self.cachedActive) {
         if (self.pendingCounter >= self.items.size()) {
            return self.resolveFactionRescueDirect();
         } else if (!MinecraftAccessor.getPlayer().onGround()) {
            return TaskStepResult.Running.INSTANCE;
         } else {
            self.cachedActive = false;
            Vec3 vec = self.nextActive ? self.resolvePosition(self.pendingCounter) : null;
            if (vec == null) {
               self.nextCounter = self.pendingCounter + 1;
               self.pendingCounter = self.resolveFactionRescue();
               PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, self.resolveWaypointArea(), null, self.resolveArmorStandFilter(), null, 10, null);
               return TaskStepResult.Running.INSTANCE;
            } else {
               Pair pair;
               Vec3 vec2;
               label102: {
                  pair = (Pair)CrimsonIsleLandmarks.INSTANCE.getCURRENT_ENTRIES_BY_KEY().get(self.items.get(self.pendingCounter));
                  if (pair != null) {
                     vec2 = (Vec3)pair.getFirst();
                     if (vec2 != null) {
                        break label102;
                     }
                  }

                  vec2 = (Vec3)self.activeItems.get(self.pendingCounter);
               }

               label97: {
                  self.targetPosition = vec2;
                  if (pair != null) {
                     vec2 = (Vec3)pair.getSecond();
                     if (vec2 != null) {
                        break label97;
                     }
                  }

                  vec2 = vec;
               }

               self.activeTargetPosition = vec2;
               String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
               Vec3 activeTargetPosition2 = self.activeTargetPosition;
               Vec3 targetPosition2 = self.targetPosition;
               String str = noPlayer;
               NebulaChatLogger.logText("Faction Rescue", "On a rim with a guard near at " + str + ", hopping off it from " + targetPosition2 + " down to " + activeTargetPosition2);
               Vec3 vec3 = self.activeTargetPosition.subtract(self.targetPosition);
               self.rotationHandle = RotationController.invokeWithDefaults(
                  RotationController.INSTANCE,
                  new ViewAim(new Rotation((float)Math.toDegrees(Math.atan2(-vec3.x, vec3.z)), 25.0F)),
                  null,
                  false,
                  6,
                  null
               );
               self.currentTargetPosition = MinecraftAccessor.getPlayer().position();
               self.targetCounter = 0;
               self.cooldownTimer.setBaseDuration(FactionRescueTask.ACTIVE_TIMEOUT_DURATION);
               self.cooldownTimer.reset();
               self.handleFactionRescue(FactionRescueTask.RescuePhase.HOP);
               return TaskStepResult.Running.INSTANCE;
            }
         }
      } else if (self.shouldFactionRescue()) {
         return TaskStepResult.Running.INSTANCE;
      } else {
         self.updateFactionRescueFast();
         if (self.resolveFactionRescueSafe() != self.defaultCounter && self.counter % 40 == 0) {
            self.updateFactionRescueDirect();
         }

         boolean flag = self.shouldFactionRescueNow();
         if (!flag) {
            self.latestActive = false;
         }

         if ((flag && !self.latestActive) != self.targetActive && !PathfindingEngine.INSTANCE.shouldPathfindingEngineSafe()) {
            String text = self.targetActive ? "Sprinting" : "Sneaking";
            int latestCounter2 = self.latestCounter;
            int count = self.currentItems.size();
            String noPlayer2 = PlayerLocationFormatter.INSTANCE.getNoPlayer();
            int previousCounter2 = self.previousCounter;
            String text2 = noPlayer2;
            int idx = count;
            int index = latestCounter2;
            NebulaChatLogger.logText(
               "Faction Rescue", text + " from point " + index + " of " + idx + " at " + text2 + ", " + previousCounter2 + " jumps ahead"
            );
            if (!self.targetActive && self.previousCounter > 0) {
               self.updateFactionRescue();
            } else {
               self.targetActive = !self.targetActive;
               PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, self.resolveWaypointArea(), null, self.resolveArmorStandFilter(), null, 10, null);
            }

            return TaskStepResult.Running.INSTANCE;
         } else {
            self.updateFactionRescueActive();
            if (!SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT().contains("The Bastion")) {
               self.factionRescue.log("Out of The Bastion: " + PlayerLocationFormatter.INSTANCE.getNoPlayer());
            }

            return TaskStepResult.Running.INSTANCE;
         }
      }
   }

    static void onChatReceived(FactionRescueTask self, String str, Component component) {
      if (str.startsWith("[NPC] Rescue Recruiter:")) {
         if (str.contains("Undercover Agent")) {
            self.currentActive = true;
         }

         Iterable iterable = FactionRescueTask.CURRENT_ITEMS;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               String text = (String)obj;
               if (str.contains(text)) {
                  flag = true;
                  break;
               }
            }
         }

         if (flag) {
            self.currentLabel = "The Rescue Recruiter won't have you: " + str;
         }
      } else if (str.startsWith("[NPC] Undercover Agent:")) {
         if (str.contains("Good luck out there!")) {
            self.primaryActive = true;
         }

         if (str.contains("It's too dangerous for you?")) {
            self.secondaryActive = true;
         }
      } else if (str.startsWith("[NPC] Piglin Guard:")) {
         String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
         int pendingCounter2 = self.pendingCounter;
         int count = self.items.size();
         int nextCounter2 = self.nextCounter;
         int idx = count;
         int index = pendingCounter2;
         String text2 = noPlayer;
         NebulaChatLogger.logText(
            "Faction Rescue",
            "Thrown back by the Piglin Guard at " + text2 + ", heading for block " + index + " of " + idx + ", the next to pass is " + nextCounter2
         );
         self.cachedCounter++;
         if (self.cachedCounter >= 5) {
            self.currentLabel = "The Piglin Guard at the gate keeps throwing you back";
         }
      } else {
         Iterable iterable2 = FactionRescueTask.ITEMS;
         boolean matched;
         if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
            matched = false;
         } else {
            Iterator it2 = iterable2.iterator();

            matched = false;
            while (it2.hasNext()) {

               Object item = it2.next();
               String text3 = (String)item;
               if (str.contains(text3)) {
                  matched = true;
                  break;
               }
            }
         }

         if (matched) {
            self.handleText(str);
         } else if (Objects.equals(str, "The guards captured you and threw you out.")) {
            int index2 = self.primaryCounter++;
            NebulaChatLogger.logText("Faction Rescue", "Thrown out, catch " + self.primaryCounter + " of 6, now at " + PlayerLocationFormatter.INSTANCE.getNoPlayer());
            RescueGuardStealthSolver.INSTANCE.updateGuardStealth();
            self.activeVisitedSet.clear();
            self.guardPatrolWindow = null;
            self.pendingActive = true;
            self.updateFactionRescueSafe();
            self.cooldownTimer.setBaseDuration(FactionRescueTask.NEXT_TIMEOUT_DURATION);
            self.cooldownTimer.reset();
            self.handleFactionRescue(FactionRescueTask.RescuePhase.THROWN);
         } else if (FactionRescueTask.ACTIVE_ITEMS.contains(str)) {
            self.primaryLabel = str;
         }
      }
   }

    static void handlePlan(FactionRescueTask self, PathPlan pathPlan) {
      Iterable segments = pathPlan.getSegments();
      int idx = 0;
      Collection list = new ArrayList();

      for (Object item : segments) {
         if (item instanceof PathSegment.Walk) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      segments = list2;
      idx = 0;

      for (Object item2 : segments) {
         PathSegment.Walk walk = (PathSegment.Walk)item2;
         int count = walk.getJumps().size();
         idx += count;
      }

      self.previousCounter = idx;
      if (pathPlan.isFound()) {
         self.secondaryCounter = 0;
      }

      if (self.items.isEmpty()) {
         segments = list2;
         list = new ArrayList();

         for (Object item3 : segments) {
            PathSegment.Walk walk2 = (PathSegment.Walk)item3;
            Iterable raw = walk2.getRaw();
            Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(raw, 10));

            for (Object item4 : raw) {
               PathPoint pathPoint = (PathPoint)item4;
               list3.add(pathPoint.getFeet());
            }

            Iterable iterable = (List)list3;
            CollectionsKt.addAll(list, iterable);
         }

         self.currentItems = (List)list;
         self.latestCounter = 0;
         self.updateFactionRescueDirect();
      }

      StateLogger factionRescue2 = self.factionRescue;
      PathSearchStatus stop = pathPlan.getStop();
      segments = list2;
      int pendingCounter2 = self.pendingCounter;
      PathSearchStatus pathSearchStatus = stop;
      StateLogger stateLogger = factionRescue2;
      idx = 0;

      for (Object item5 : segments) {
         PathSegment.Walk walk3 = (PathSegment.Walk)item5;
         int count2 = walk3.getRaw().size();
         idx += count2;
      }

      segments = list2;
      idx = 0;

      for (Object item6 : segments) {
         PathSegment.Walk walk4 = (PathSegment.Walk)item6;
         int count3 = walk4.getJumps().size();
         idx += count3;
      }

      segments = self.primaryItems;
      list = new ArrayList(CollectionsKt.collectionSizeOrDefault(segments, 10));

      for (Object item7 : segments) {
         FactionRescueTask.GuardPatrolWindow guardPatrolWindow2 = (FactionRescueTask.GuardPatrolWindow)item7;
         int counter2 = guardPatrolWindow2.getCounter();
         Iterable trackedSet2 = guardPatrolWindow2.getTrackedSet();
         int activeCounter2 = guardPatrolWindow2.getActiveCounter();
         int index = counter2;
         Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(trackedSet2, 10));

         for (Object item8 : trackedSet2) {
            RescueGuardTracker rescueGuardTracker = (RescueGuardTracker)item8;
            list4.add(rescueGuardTracker.getX());
         }

         List list5 = (List)list4;
         list.add(index + ".." + activeCounter2 + " for " + list5);
      }

      List list6 = (List)list;
      stateLogger.log("Plan " + pathSearchStatus + " to block " + pendingCounter2 + ": " + idx + " points, " + idx + " jumps, stretches " + list6);
   }
}
