package zip.nebula.client.feature.combat.crimson.rescue;


import zip.nebula.client.feature.combat.crimson.CrimsonFactionQuest;
import zip.nebula.client.feature.combat.crimson.CrimsonIsleLandmarks;
import zip.nebula.client.feature.combat.crimson.CrimsonNpcClickTask;
import zip.nebula.client.feature.combat.crimson.CrimsonQuestTask;
import zip.nebula.client.feature.combat.crimson.CrimsonReputationMacroFeature;
import zip.nebula.client.feature.combat.crimson.FactionQuestStatus;
import zip.nebula.client.feature.combat.crimson.FactionQuestTracker;
import zip.nebula.client.feature.combat.crimson.FactionTravelHelper;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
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
public final class FactionRescueTask implements CrimsonQuestTask {
   public final CrimsonFactionQuest questEntry;
   public final FactionTravelHelper factionTravelHelper;
   public final BlockPos targetPos;
   public final String label;
   public FactionRescueTask.RescuePhase rescuePhase;
   public BlockPos activeTargetPos;
   public final List items;
   public final List activeItems;
   public final Set trackedSet;
   public final CrimsonNpcClickTask rescueRecruiter;
   public final CrimsonNpcClickTask undercoverAgent;
   public CrimsonNpcClickTask hostage;
   public final CooldownTimer cooldownTimer;
   public final CooldownTimer activeCooldownTimer;
   public final StateLogger factionRescue;
   public final KeyMovementController strafeTimer;
   public int counter;
   public boolean active;
   public int activeCounter;
   public boolean currentActive;
   public boolean primaryActive;
   public boolean secondaryActive;
   public boolean cachedActive;
   public String activeLabel;
   public String currentLabel;
   public String primaryLabel;
   public int currentCounter;
   public int primaryCounter;
   public int secondaryCounter;
   public int cachedCounter;
   public int nextCounter;
   public int pendingCounter;
   public boolean nextActive;
   public Vec3 targetPosition;
   public Vec3 activeTargetPosition;
   public RotationHandle rotationHandle;
   public Vec3 currentTargetPosition;
   public int targetCounter;
   public boolean pendingActive;
   public List currentItems;
   public List primaryItems;
   public int latestCounter;
   public FactionRescueTask.GuardPatrolWindow guardPatrolWindow;
   public List secondaryItems;
   public boolean targetActive;
   public boolean latestActive;
   public int previousCounter;
   public int initialCounter;
   public int defaultCounter;
   public int fallbackCounter;
   public final HashSet visitedSet;
   public final HashSet activeVisitedSet;
   public static final List ITEMS;
   public static final List ACTIVE_ITEMS;
   public static final List CURRENT_ITEMS;
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(1500, DurationUnit.MILLISECONDS);
   public static final long ACTIVE_TIMEOUT_DURATION = DurationKt.toDuration(6, DurationUnit.SECONDS);
   public static final long CURRENT_TIMEOUT_DURATION = DurationKt.toDuration(15, DurationUnit.SECONDS);
   public static final long PRIMARY_TIMEOUT_DURATION = DurationKt.toDuration(8, DurationUnit.SECONDS);
   public static final long SECONDARY_TIMEOUT_DURATION = DurationKt.toDuration(25, DurationUnit.SECONDS);
   public static final long CACHED_TIMEOUT_DURATION = DurationKt.toDuration(6, DurationUnit.SECONDS);
   public static final long NEXT_TIMEOUT_DURATION = DurationKt.toDuration(1, DurationUnit.SECONDS);
   public static final long PENDING_TIMEOUT_DURATION = DurationKt.toDuration(3, DurationUnit.SECONDS);
   public static final long TARGET_TIMEOUT_DURATION = DurationKt.toDuration(8, DurationUnit.SECONDS);
   public static final long LATEST_TIMEOUT_DURATION = DurationKt.toDuration(45, DurationUnit.SECONDS);
   public static final long SESSION_DURATION = DurationKt.toDuration(3, DurationUnit.MINUTES);
   public static final long PREVIOUS_TIMEOUT_DURATION = DurationKt.toDuration(15, DurationUnit.SECONDS);

   public FactionRescueTask(CrimsonFactionQuest questEntry2, char ch, FactionTravelHelper factionTravelHelper2) {
      super();
      this.questEntry = questEntry2;
      this.factionTravelHelper = factionTravelHelper2;
      this.targetPos = CrimsonIsleLandmarks.INSTANCE.getACTIVE_ANCHOR_POS();
      this.label = this.questEntry.getText();
      this.rescuePhase = FactionRescueTask.RescuePhase.RECRUIT;
      this.activeTargetPos = (BlockPos)MapsKt.getValue(CrimsonIsleLandmarks.INSTANCE.getENTRIES_BY_KEY(), Character.valueOf(ch));
      List list = (List)CrimsonIsleLandmarks.INSTANCE.getACTIVE_ENTRIES_BY_KEY().get(ch);
      if (list == null) {
         list = CollectionsKt.emptyList();
      }

      this.items = list;
      Iterable items2 = this.items;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(items2, 10));

      for (Object item : items2) {
         BlockPos pos = (BlockPos)item;
         list2.add(WorldUtils.topCenterOf(pos));
      }

      this.activeItems = (List)list2;
      HashSet set = new HashSet();
      HashSet set2 = set;
      Iterable activeItems2 = this.activeItems;
      Iterator it = activeItems2.iterator();
      if (!it.hasNext()) {
         CollectionsKt.emptyList();
      } else {
         List list3 = new ArrayList();
         Object obj = it.next();

         while (it.hasNext()) {
            Object item2 = it.next();
            Vec3 vec = (Vec3)item2;
            Vec3 vec2 = (Vec3)obj;
            int idx = Math.max(1, (int)Math.ceil(vec2.distanceTo(vec) * (double)2));
            int index = 0;
            for (; index <= idx; index++) {
                  BlockPos pos2 = BlockPos.containing(vec2.lerp(vec, (double)index / (double)idx));
                  set2.add(pos2);
                  set2.add(pos2.above());
                  set2.add(pos2.below());
                              }

            list3.add(Unit.INSTANCE);
            obj = item2;
         }
      }

      this.trackedSet = set;
      this.rescueRecruiter = new CrimsonNpcClickTask("Rescue Recruiter", CrimsonIsleLandmarks.INSTANCE.getANCHOR_POS());
      this.undercoverAgent = new CrimsonNpcClickTask("Undercover Agent", CrimsonIsleLandmarks.INSTANCE.getCURRENT_ANCHOR_POS());
      this.hostage = new CrimsonNpcClickTask("Hostage", this.activeTargetPos);
      this.cooldownTimer = new CooldownTimer(PRIMARY_TIMEOUT_DURATION);
      this.activeCooldownTimer = new CooldownTimer(SESSION_DURATION);
      this.factionRescue = new StateLogger("Faction Rescue");
      this.strafeTimer = new KeyMovementController();
      this.currentCounter = 1;
      this.targetPosition = Vec3.ZERO;
      this.activeTargetPosition = Vec3.ZERO;
      this.currentTargetPosition = Vec3.ZERO;
      this.pendingActive = true;
      this.currentItems = CollectionsKt.emptyList();
      this.primaryItems = CollectionsKt.emptyList();
      this.secondaryItems = CollectionsKt.emptyList();
      this.initialCounter = -1;
      this.defaultCounter = -1;
      this.visitedSet = new HashSet();
      this.activeVisitedSet = new HashSet();
   }

   @Override
   public String getStatusText() {
      return switch (this.rescuePhase) {
         case RECRUIT, RETURN -> "Starting the Rescue Mission";
         case TO_AGENT, BRIEFING -> "Meeting the Undercover Agent";
         case GATE -> "Waiting for a guard to walk away";
         case THROWN -> this.pendingActive ? "Thrown out by the guards, " + this.primaryCounter + " of 6" : "Looking for another way";
         case HOSTAGE, PAYOUT -> "Freeing the hostage";
         case SNEAK, HOP -> "Sneaking to the hostage";
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   @Override
   public BlockPos getTargetPos() {
      return this.targetPos;
   }

   @Override
   public String getSubStatus() {
      return this.label;
   }

   void handleFactionRescue(FactionRescueTask.RescuePhase rescuePhase2) {
      if (this.rescuePhase != rescuePhase2) {
         NebulaChatLogger.logText("Faction Rescue", this.rescuePhase + " -> " + rescuePhase2 + " at " + PlayerLocationFormatter.INSTANCE.getNoPlayer());
      }

      this.rescuePhase = rescuePhase2;
   }

   @Override
   public void startQuest() {
      CrimsonFactionQuest questEntry2 = this.questEntry;
      String str = this.activeTargetPos.toShortString();
      int count = this.items.size();
      int currentCounter2 = this.currentCounter;
      int idx = count;
      String text = str;
      CrimsonFactionQuest crimsonFactionQuest = questEntry2;
      NebulaChatLogger.logText(
         "Faction Rescue", "Rescue for " + crimsonFactionQuest + ", the hostage is taken to be at " + text + ", a route of " + idx + " blocks, start " + currentCounter2 + " of 3"
      );
      CrimsonNpcClickTask.invokeWithDefaults(this.rescueRecruiter, false, 1, null);
   }

   @Override
   public TaskStepResult tickQuest() {
      int idx = this.counter++;
      String currentLabel2 = this.currentLabel;
      if (currentLabel2 != null) {
         return new TaskStepResult.Failed(currentLabel2);
      } else {
         boolean flag = this.rescuePhase != FactionRescueTask.RescuePhase.RECRUIT
            && this.rescuePhase != FactionRescueTask.RescuePhase.TO_AGENT
            && this.rescuePhase != FactionRescueTask.RescuePhase.RETURN;
         if (this.primaryLabel != null) {
            String primaryLabel2 = this.primaryLabel;
            this.primaryLabel = null;
            if (flag) {
               return this.resolveStepResultNow(primaryLabel2);
            }
         }

         if (flag) {
            RescueGuardStealthSolver.INSTANCE.updateGuardStealthNow();
         }
         return switch (this.rescuePhase) {
            case RECRUIT -> this.resolveStepResult();
            case RETURN -> this.resolveTheRescue();
            case TO_AGENT -> this.resolveTheUndercover();
            case BRIEFING -> this.resolveStepResultNow();
            case GATE -> this.resolveStepResultCached();
            case THROWN -> this.resolveStepResultActive();
            case HOSTAGE -> this.resolveStepResultNext();
            case PAYOUT -> this.resolveStepResultFallback();
            case SNEAK -> this.resolveStepResultDirect();
            case HOP -> this.resolveStepResultFast();
            default -> throw new NoWhenBranchMatchedException();
         };
      }
   }

   TaskStepResult resolveStepResult() {
      if (!this.active) {
         TaskStepResult state = this.rescueRecruiter.getState();
         if (!Objects.equals(state, TaskStepResult.Done.INSTANCE)) {
            return state;
         } else {
            this.active = true;
            int idx = this.activeCounter++;
            this.cooldownTimer.setBaseDuration(PRIMARY_TIMEOUT_DURATION);
            this.cooldownTimer.reset();
            return TaskStepResult.Running.INSTANCE;
         }
      } else if (this.currentActive) {
         this.handleBlockPos(CrimsonIsleLandmarks.INSTANCE.getPRIMARY_ANCHOR_POS());
         this.handleFactionRescue(FactionRescueTask.RescuePhase.TO_AGENT);
         return TaskStepResult.Running.INSTANCE;
      } else if (!CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
         return TaskStepResult.Running.INSTANCE;
      } else if (this.activeCounter >= 3) {
         return new TaskStepResult.Failed("The Rescue Recruiter said nothing of the Undercover Agent");
      } else {
         this.active = false;
         CrimsonNpcClickTask.invokeWithDefaults(this.rescueRecruiter, false, 1, null);
         return TaskStepResult.Running.INSTANCE;
      }
   }

   void handleBlockPos(BlockPos pos) {
      this.cachedActive = false;
      this.activeLabel = null;
      this.activeCooldownTimer.reset();
      this.factionTravelHelper
         .handleBlockPos(
            pos,
            new PathfindingEngine.Settings(((Runnable) () -> FactionRescueTask.handleFactionRescueTask(this)), ((kotlin.jvm.functions.Function1) str -> FactionRescueTask.handleFactionRescueTask(this, (java.lang.String) str)), PREVIOUS_TIMEOUT_DURATION)
         );
   }

   TaskStepResult resolveStepResult(String str) {
      this.factionTravelHelper.updateFactionTravelNow();
      String label2 = this.factionTravelHelper.getLabel();
      if (label2 != null) {
         return new TaskStepResult.Failed("Couldn't get out of the Blazing Volcano's crater: " + label2);
      } else {
         label2 = this.activeLabel;
         if (label2 != null) {
            return new TaskStepResult.Failed("Couldn't get to " + str + ": " + label2);
         } else if (CooldownTimer.hasElapsedWithDefaults(this.activeCooldownTimer, false, 1, null)) {
            return new TaskStepResult.Failed("The way to " + str + " took too long");
         } else {
            return this.cachedActive && MinecraftAccessor.getPlayer().onGround() ? null : TaskStepResult.Running.INSTANCE;
         }
      }
   }

   TaskStepResult resolveTheUndercover() {
      TaskStepResult taskStepResult = this.resolveStepResult("the Undercover Agent");
      if (taskStepResult != null) {
         return taskStepResult;
      } else {
         RescueGuardStealthSolver.INSTANCE.resetGuardStealth();
         RescueGuardStealthSolver.INSTANCE.updateGuardStealthNow();
         CrimsonReputationMacroFeature.INSTANCE.pause(MacroInterruptType.ARENA);
         this.secondaryCounter = 0;
         if (!RescueGuardStealthSolver.INSTANCE.getOrderedMap().isEmpty()) {
            NebulaChatLogger.logText(
               "Faction Rescue", RescueGuardStealthSolver.INSTANCE.getOrderedMap().size() + " guards are out already, going on without the Undercover Agent"
            );
            return this.resolveStepResultSafe();
         } else {
            this.active = false;
            this.activeCounter = 0;
            this.primaryActive = false;
            this.secondaryActive = false;
            CrimsonNpcClickTask.invokeWithDefaults(this.undercoverAgent, false, 1, null);
            this.handleFactionRescue(FactionRescueTask.RescuePhase.BRIEFING);
            return TaskStepResult.Running.INSTANCE;
         }
      }
   }

   TaskStepResult resolveStepResultNow() {
      if (!this.active) {
         TaskStepResult state = this.undercoverAgent.getState();
         if (!Objects.equals(state, TaskStepResult.Done.INSTANCE)) {
            return state;
         } else {
            this.active = true;
            int idx = this.activeCounter++;
            this.cooldownTimer.setBaseDuration(SECONDARY_TIMEOUT_DURATION);
            this.cooldownTimer.reset();
            return TaskStepResult.Running.INSTANCE;
         }
      } else if (this.secondaryActive) {
         return this.resolveStepResultNow("the Undercover Agent took the click for giving up");
      } else if (!RescueGuardStealthSolver.INSTANCE.getOrderedMap().isEmpty()) {
         NebulaChatLogger.logText(
            "Faction Rescue",
            RescueGuardStealthSolver.INSTANCE.getOrderedMap().size()
               + " guards are out "
               + KotlinStdlib.durationToString(this.cooldownTimer.getElapsedDuration())
               + " after the click, briefed "
               + this.primaryActive
         );
         return this.resolveStepResultSafe();
      } else if (!this.primaryActive && !CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
         return TaskStepResult.Running.INSTANCE;
      } else if (this.activeCounter >= 3) {
         return new TaskStepResult.Failed("The Undercover Agent didn't start the mission");
      } else {
         this.active = false;
         CrimsonNpcClickTask.invokeWithDefaults(this.undercoverAgent, false, 1, null);
         return TaskStepResult.Running.INSTANCE;
      }
   }

   TaskStepResult resolveStepResultNow(String str) {
      FactionRescueTask.RescuePhase rescuePhase2 = this.rescuePhase;
      String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
      int primaryCounter2 = this.primaryCounter;
      int currentCounter2 = this.currentCounter;
      String text = noPlayer;
      FactionRescueTask.RescuePhase rescuePhase3 = rescuePhase2;
      NebulaChatLogger.logText(
         "Faction Rescue", "The mission is over (" + str + ") in " + rescuePhase3 + " at " + text + ", start " + currentCounter2 + " of 3, " + primaryCounter2 + " catches"
      );
      this.updateFactionRescueSafe();
      this.updateFactionRescueNow();
      CrimsonReputationMacroFeature.INSTANCE.unpause(MacroInterruptType.ARENA);
      RescueGuardStealthSolver.INSTANCE.resetGuardStealth();
      if (this.currentCounter >= 3) {
         return new TaskStepResult.Failed("The mission failed " + this.currentCounter + " times, last because " + str);
      } else {
         int idx = this.currentCounter++;
         this.primaryCounter = 0;
         this.secondaryCounter = 0;
         this.activeVisitedSet.clear();
         this.visitedSet.clear();
         this.handleBlockPos(CrimsonIsleLandmarks.INSTANCE.getACTIVE_ANCHOR_POS());
         this.handleFactionRescue(FactionRescueTask.RescuePhase.RETURN);
         return TaskStepResult.Running.INSTANCE;
      }
   }

   TaskStepResult resolveTheRescue() {
      TaskStepResult taskStepResult = this.resolveStepResult("the Rescue Recruiter");
      if (taskStepResult != null) {
         TaskStepResult taskStepResult2 = taskStepResult;
         return taskStepResult2;
      } else {
         this.active = false;
         this.activeCounter = 0;
         this.currentActive = false;
         CrimsonNpcClickTask.invokeWithDefaults(this.rescueRecruiter, false, 1, null);
         this.handleFactionRescue(FactionRescueTask.RescuePhase.RECRUIT);
         return TaskStepResult.Running.INSTANCE;
      }
   }

   TaskStepResult resolveStepResultSafe() {
      this.activeVisitedSet.clear();
      this.guardPatrolWindow = null;
      Vec3 vec = MinecraftAccessor.getPlayer().position();
      Iterable indices = CollectionsKt.getIndices(this.items);
      Object obj = null;

      for (Object item : indices) {
         int idx = ((Number)item).intValue();
         if (WorldUtils.topCenterOf((BlockPos)this.items.get(idx)).distanceTo(vec) <= 4.0) {
            obj = item;
         }
      }

      this.nextCounter = (Integer)obj != null ? (Integer)obj + 1 : 0;
      this.handleFactionRescue(FactionRescueTask.RescuePhase.SNEAK);
      this.updateFactionRescue();
      return TaskStepResult.Running.INSTANCE;
   }

   void updateFactionRescue() {
        FactionRescueTaskTasks.updateFactionRescue(this);
    }

   List collectItems() {
      Collection items2 = CrimsonIsleLandmarks.INSTANCE.getITEMS();
      Iterable values = RescueGuardStealthSolver.INSTANCE.getOrderedMap().values();
      Collection collection = items2;
      Collection list = new ArrayList();

      for (Object item : values) {
         RescueGuardTracker rescueGuardTracker = (RescueGuardTracker)item;
         if (!rescueGuardTracker.shouldRescueGuard() || this.visitedSet.contains(rescueGuardTracker.getX())) {
            list.add(item);
         }
      }

      values = (List)list;
      list = new ArrayList();

      for (Object item2 : values) {
         RescueGuardTracker rescueGuardTracker2 = (RescueGuardTracker)item2;
         Iterator it = this.activeItems.iterator();
         Double value;
         if (!it.hasNext()) {
            value = null;
         } else {
            Vec3 vec = (Vec3)it.next();
            double distance = vec.distanceTo(rescueGuardTracker2.getGuardState().getPosition());

            while (it.hasNext()) {
               Vec3 vec2 = (Vec3)it.next();
               double distance2 = vec2.distanceTo(rescueGuardTracker2.getGuardState().getPosition());
               distance = Math.min(distance, distance2);
            }

            value = distance;
         }

         double value2 = value != null ? value : 0.0;
         Iterable iterable = RescueGuardStealthSolver.INSTANCE.collectItems(rescueGuardTracker2, RangesKt.coerceIn(value2 - 0.3, 3.75, 5.75), this.trackedSet);
         CollectionsKt.addAll(list, iterable);
      }

      return CollectionsKt.plus(collection, (List)list);
   }

   int resolveFactionRescue() {
      Iterable iterable = RangesKt.until(this.nextCounter, this.items.size());
      Iterator it = iterable.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            int idx = ((Number)item).intValue();
            if (!this.canFactionRescue(idx)) {
               continue;
            }

            obj = item;
            break;
         }

      int index = (Integer)obj != null ? (Integer)obj : this.items.size();
      this.nextActive = index < this.items.size() && this.resolvePosition(index) != null;
      return index;
   }

   boolean canFactionRescue(int idx) {
      Vec3 vec = WorldUtils.topCenterOf((BlockPos)this.items.get(idx));
      if (this.isBlockPos((BlockPos)this.items.get(idx))) {
         Iterable secondaryItems2 = this.secondaryItems;
         boolean flag;
         if (secondaryItems2 instanceof Collection && ((Collection)secondaryItems2).isEmpty()) {
            flag = true;
         } else {
            Iterator it = secondaryItems2.iterator();

            flag = true;
            while (it.hasNext()) {

               Object obj = it.next();
               SpatialRegion spatialRegion = (SpatialRegion)obj;
               if (spatialRegion.containsPoint(vec)) {
                  flag = false;
                  break;
               }
            }
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   boolean isBlockPos(BlockPos pos) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         return false;
      } else {
         ClientLevel level2 = level;
         return !level2.getBlockState(pos).getCollisionShape(level2, pos).isEmpty()
            && level2.getBlockState(pos.above()).getCollisionShape(level2, pos.above()).isEmpty();
      }
   }

   Vec3 resolvePosition(int idx) {
      Object obj = null;
      Vec3 vec = null;
      Vec3 vec2 = WorldUtils.topCenterOf((BlockPos)this.items.get(idx));
      Iterable values = RescueGuardStealthSolver.INSTANCE.getOrderedMap().values();
      boolean flag;
      if (((Collection)values).isEmpty()) {
         flag = true;
      } else {
         Iterator it = values.iterator();

         flag = true;
         while (it.hasNext()) {

            Object item = it.next();
            RescueGuardTracker rescueGuardTracker = (RescueGuardTracker)item;
            if (!rescueGuardTracker.shouldRescueGuard() && rescueGuardTracker.getGuardState().getPosition().distanceTo(vec2) <= 5.75) {
               flag = false;
               break;
            }
         }
      }

      if (flag) {
         return null;
      } else {
         Iterable iterable = CollectionsKt.drop(this.items, idx + 1);
         Iterator it2 = iterable.iterator();

         obj = null;
         while (it2.hasNext()) {
               Object item2 = it2.next();
               BlockPos pos = (BlockPos)item2;
               if (!this.isBlockPos(pos)) {
                  continue;
               }

               obj = item2;
               break;
            }

         label49: {
            BlockPos pos2 = (BlockPos)obj;
            if ((BlockPos)obj != null) {
               vec = WorldUtils.topCenterOf(pos2);
               if (vec != null) {
                  break label49;
               }
            }

            vec = Vec3.atBottomCenterOf(this.activeTargetPos);
         }

         Vec3 vec3 = vec;
         return vec2.y - vec3.y > 1.5 ? vec3 : null;
      }
   }

   BlockPathTarget resolveWaypointArea() {
      BlockPathTarget blockPathTarget = null;
      BlockPos orNull = (BlockPos)CollectionsKt.getOrNull(this.items, this.pendingCounter);
      if (orNull == null) {
         orNull = this.activeTargetPos.below();
      }

      blockPathTarget = new BlockPathTarget(orNull);
      return blockPathTarget;
   }

   PathfindingEngine.Settings resolveArmorStandFilter() {
      return new PathfindingEngine.Settings(((Runnable) () -> FactionRescueTask.handleFactionRescueTaskNow(this)), ((kotlin.jvm.functions.Function1) str -> FactionRescueTask.handleFactionRescueTaskNow(this, (java.lang.String) str)), ((kotlin.jvm.functions.Function1) (_a0) -> { FactionRescueTask.handleFactionRescueTaskAlt((FactionRescueTask)(this), ((zip.nebula.client.util.pathfinding.search.PathPlan) _a0)); return kotlin.Unit.INSTANCE; }), this.pendingCounter >= this.items.size() ? 2.5 : (this.nextActive ? 0.6 : 0.8), PREVIOUS_TIMEOUT_DURATION, new WalkSettings(
            null,
            false,
            this.targetActive ? PathfindingEngine.SneakPolicy.ALWAYS : PathfindingEngine.SneakPolicy.DYNAMIC,
            false,
            false,
            false,
            null,
            null,
            this.targetActive,
            0.0,
            !this.targetActive,
            763,
            null
         ), this.secondaryItems, false);
   }

   void updateFactionRescueNow() {
      this.strafeTimer.releaseMovementKeys(true);
      MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, null, null, 95, null);
   }

   void updateFactionRescueSafe() {
      if (this.rescuePhase == FactionRescueTask.RescuePhase.HOP) {
         this.updateFactionRescueCached();
      }

      this.factionTravelHelper.updateFactionTravel();
      if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      this.currentItems = CollectionsKt.emptyList();
      this.primaryItems = CollectionsKt.emptyList();
      this.latestCounter = 0;
   }

   List collectItemsNow() {
      if (this.items.isEmpty()) {
         return CollectionsKt.emptyList();
      } else {
         Collection collection = CollectionsKt.listOf(MinecraftAccessor.getPlayer().position());
         Iterable iterable = CollectionsKt.drop(this.items, this.nextCounter);
         Collection collection2 = collection;
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            BlockPos pos = (BlockPos)item;
            list.add(WorldUtils.topCenterOf(pos));
         }

         List list2 = CollectionsKt.plus(CollectionsKt.plus(collection2, (List)list), Vec3.atBottomCenterOf(this.activeTargetPos));
         ArrayList list3 = new ArrayList();
         Iterable iterable2 = list2;
         Iterator it = iterable2.iterator();
         if (!it.hasNext()) {
            CollectionsKt.emptyList();
         } else {
            List list4 = new ArrayList();
            Object obj = it.next();

            while (it.hasNext()) {
               Object item2 = it.next();
               Vec3 vec = (Vec3)item2;
               Vec3 vec2 = (Vec3)obj;
               int idx = Math.max(1, (int)Math.ceil(vec2.distanceTo(vec)));

               for (int i = 0; i < idx; i++) {
                  list3.add(vec2.lerp(vec, (double)i / (double)idx));
               }

               list4.add(Unit.INSTANCE);
               obj = item2;
            }
         }

         list3.add(CollectionsKt.last(list2));
         return list3;
      }
   }

   void handlePlan(PathPlan pathPlan) {
        FactionRescueTaskTasks.handlePlan(this, pathPlan);
    }

   void updateFactionRescueDirect() {
        FactionRescueTaskTasks.updateFactionRescueDirect(this);
    }

   int resolveFactionRescueNow() {
      Iterable values = RescueGuardStealthSolver.INSTANCE.getOrderedMap().values();
      int idx = 0;

      for (Object item : values) {
         RescueGuardTracker rescueGuardTracker = (RescueGuardTracker)item;
         int index = rescueGuardTracker.shouldRescueGuard() && !this.visitedSet.contains(rescueGuardTracker.getX()) ? 0 : 10000 + rescueGuardTracker.getCollection().size();
         idx += index;
      }

      return idx;
   }

   int resolveFactionRescueSafe() {
      Iterable values = RescueGuardStealthSolver.INSTANCE.getOrderedMap().values();
      int idx = 0;

      for (Object item : values) {
         RescueGuardTracker rescueGuardTracker = (RescueGuardTracker)item;
         int index = rescueGuardTracker.shouldRescueGuard() && !this.visitedSet.contains(rescueGuardTracker.getX()) ? 10000 + rescueGuardTracker.getCollection().size() : 0;
         idx += index;
      }

      return idx;
   }

   TaskStepResult resolveStepResultDirect() {
        return FactionRescueTaskTasks.resolveStepResultDirect(this);
    }

   boolean shouldFactionRescue() {
      if (this.resolveFactionRescueNow() != this.initialCounter && this.counter - this.fallbackCounter >= 40 && !PathfindingEngine.INSTANCE.shouldPathfindingEngineSafe()) {
         this.initialCounter = this.resolveFactionRescueNow();
         HashSet set = CollectionsKt.toHashSet(this.secondaryItems);
         List list = this.collectItems();
         Iterable iterable = list;
         Collection list2 = new ArrayList();

         for (Object item : iterable) {
            SpatialRegion spatialRegion = (SpatialRegion)item;
            if (!set.contains(spatialRegion)) {
               list2.add(item);
            }
         }

         List list3 = (List)list2;
         Iterable iterable2 = CollectionsKt.drop(this.currentItems, this.latestCounter);
         Iterator it = iterable2.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {

            Object item2 = it.next();
            Vec3 vec = (Vec3)item2;
            Iterable iterable3 = list3;
            boolean flag;
            if (iterable3 instanceof Collection && ((Collection)iterable3).isEmpty()) {
               flag = false;
            } else {
               Iterator it2 = iterable3.iterator();

               flag = false;
               while (it2.hasNext()) {

                  Object item3 = it2.next();
                  SpatialRegion spatialRegion2 = (SpatialRegion)item3;
                  if (spatialRegion2.containsPoint(vec)) {
                     flag = true;
                     break;
                  }
               }
            }

            if (flag) {
               obj = item2;
               break;
            }
         }

         Vec3 vec2 = (Vec3)obj;
         this.secondaryItems = list;
         if (vec2 == null) {
            return false;
         } else {
            NebulaChatLogger.logText("Faction Rescue", "A new area of the guards lies on the way at " + vec2 + ", walking anew");
            this.updateFactionRescue();
            return true;
         }
      } else {
         return false;
      }
   }

   void updateFactionRescueFast() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      Vec3 vec = player.position();
      int latestCounter2 = this.latestCounter;
      int latestCounter3 = this.latestCounter;
      int idx = Math.min(this.latestCounter + 20, CollectionsKt.getLastIndex(this.currentItems));
      for (; latestCounter3 <= idx; latestCounter3++) {
            if (((Vec3)this.currentItems.get(latestCounter3)).distanceToSqr(vec) < ((Vec3)this.currentItems.get(latestCounter2)).distanceToSqr(vec)) {
               latestCounter2 = latestCounter3;
            }

      }

      this.latestCounter = latestCounter2;
      Iterable primaryItems2 = this.primaryItems;
      Collection list = new ArrayList();

      for (Object item : primaryItems2) {
         FactionRescueTask.GuardPatrolWindow guardPatrolWindow2 = (FactionRescueTask.GuardPatrolWindow)item;
         if (guardPatrolWindow2.isActive() && this.latestCounter > guardPatrolWindow2.getActiveCounter() + 2) {
            list.add(item);
         }
      }

      Iterable iterable = (List)list;

      for (Object item2 : iterable) {
         FactionRescueTask.GuardPatrolWindow guardPatrolWindow3 = (FactionRescueTask.GuardPatrolWindow)item2;
         Collection activeVisitedSet2 = this.activeVisitedSet;
         Iterable trackedSet2 = guardPatrolWindow3.getTrackedSet();
         Collection set = new HashSet();

         for (Object item3 : trackedSet2) {
            RescueGuardTracker rescueGuardTracker = (RescueGuardTracker)item3;
            set.add(rescueGuardTracker.getX());
         }

         trackedSet2 = set;
         CollectionsKt.removeAll(activeVisitedSet2, trackedSet2);
      }

      if (!this.nextActive && this.pendingCounter < this.items.size() && player.onGround()) {
         Vec3 vec2 = ((Vec3)this.activeItems.get(this.pendingCounter)).subtract(vec);
         if (!(vec2.horizontalDistance() > 1.5) && !(Math.abs(vec2.y) > 0.6)) {
            this.nextCounter = this.pendingCounter + 1;
            this.pendingCounter = this.resolveFactionRescue();
            PathfindingEngine.handlePathfindingEngine(PathfindingEngine.INSTANCE, this.resolveWaypointArea(), null, this.resolveArmorStandFilter(), 2, null);
         }
      }
   }

   boolean shouldFactionRescueNow() {
      Vec3 vec = MinecraftAccessor.getPlayer().position();
      double value = 5.75 + (this.targetActive ? 1.0 : 0.0);
      Iterable values = RescueGuardStealthSolver.INSTANCE.getOrderedMap().values();
      boolean flag;
      if (((Collection)values).isEmpty()) {
         flag = false;
      } else {
         for (Object item : values) {
            RescueGuardTracker rescueGuardTracker = (RescueGuardTracker)item;
            if (rescueGuardTracker.getGuardState().getPosition().distanceTo(vec) <= value) {
               return true || this.latestCounter < this.currentItems.size() && this.canFactionRescueNow(this.latestCounter);
            }
         }

         flag = false;
      }

      return flag || this.latestCounter < this.currentItems.size() && this.canFactionRescueNow(this.latestCounter);
   }

   boolean canFactionRescueNow(int idx) {
      List list = this.currentItems.subList(idx, Math.min(idx + 1 + 1, this.currentItems.size()));
      Iterable values = RescueGuardStealthSolver.INSTANCE.getOrderedMap().values();
      boolean flag;
      if (((Collection)values).isEmpty()) {
         flag = false;
      } else {
         Iterator it = values.iterator();

         while (true) {
            if (!it.hasNext()) {
               flag = false;
               break;
            }

            label51: {
               Object obj = it.next();
               RescueGuardTracker rescueGuardTracker = (RescueGuardTracker)obj;
               if (!rescueGuardTracker.shouldRescueGuard()) {
                  Iterable iterable = list;
                  if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                     flag = false;
                  } else {
                     label62: {
                        for (Object item : iterable) {
                           Vec3 vec = (Vec3)item;
                           if (rescueGuardTracker.getGuardState().getPosition().distanceTo(vec) <= 5.75) {
                              flag = true;
                              break label62;
                           }
                        }

                        flag = false;
                     }
                  }

                  if (flag) {
                     flag = true;
                     break label51;
                  }
               }

               flag = false;
            }

            if (flag) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   TaskStepResult resolveStepResultFast() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      Vec3 vec = player.position();
      if ((!player.onGround() || !(this.targetPosition.y - vec.y > 1.5)) && !CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
         Vec3 vec2 = this.activeTargetPosition.subtract(this.targetPosition).multiply(1.0, 0.0, 1.0).normalize();
         float amount = (float)Math.toDegrees(Math.atan2(-vec2.x, vec2.z));
         if (Math.abs(Rotation.COMPANION.resolveFactorAlt(player.getYRot() - amount)) > 8.0F
            && KotlinStdlib.durationCompare(this.cooldownTimer.getElapsedDuration(), TIMEOUT_DURATION) < 0) {
            KeyMovementController.applyKeyStatesDefault(this.strafeTimer, null, null, null, null, null, true, null, 95, null);
            return TaskStepResult.Running.INSTANCE;
         } else {
            boolean flag = player.onGround();
            Vec3 vec3 = (flag ? vec : vec.add(player.getDeltaMovement().multiply(8.0, 0.0, 8.0))).subtract(this.targetPosition);
            double value = vec3.x * vec2.x + vec3.z * vec2.z;
            double value2 = vec3.x * vec2.z - vec3.z * vec2.x;
            boolean matched = Math.abs(value2) <= 0.12;
            this.targetCounter = flag && matched && vec.distanceTo(this.currentTargetPosition) < 0.005 ? this.targetCounter + 1 : 0;
            this.currentTargetPosition = vec;
            double horizDist = this.activeTargetPosition.subtract(this.targetPosition).horizontalDistance();
            if (this.counter % 10 == 0) {
               String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
               String str = "%.2f";
               Object[] objs = new Object[]{value};
               String formatted = String.format(str, objs);
               str = "%.2f";
               objs = new Object[]{value2};
               String formatted2 = String.format(str, objs);
               int targetCounter2 = this.targetCounter;
               String text = formatted2;
               String text2 = formatted;
               String text3 = noPlayer;
               NebulaChatLogger.logText(
                  "Faction Rescue",
                  "Hop: at " + text3 + ", " + text2 + " along and " + text + " beside its line, on the ground " + flag + ", stalled " + targetCounter2
               );
            }

            KeyMovementController.applyKeyStatesDefault(
               this.strafeTimer,
               (matched || !flag) && (vec.y > this.targetPosition.y - 0.15 || value < horizDist - 0.15),
               null,
               value2 < -0.08,
               value2 > 0.08,
               this.targetCounter >= 4,
               true,
               null,
               66,
               null
            );
            return TaskStepResult.Running.INSTANCE;
         }
      } else {
         String text4 = KotlinStdlib.durationToString(this.cooldownTimer.getElapsedDuration());
         String text5 = "%.1f";
         Object[] objs2 = new Object[]{this.targetPosition.y - vec.y};
         String formatted3 = String.format(text5, objs2);
         String noPlayer2 = PlayerLocationFormatter.INSTANCE.getNoPlayer();
         String text6 = formatted3;
         String text7 = text4;
         NebulaChatLogger.logText("Faction Rescue", "Off the rim after " + text7 + ", " + text6 + " blocks down, now at " + noPlayer2);
         this.updateFactionRescueCached();
         this.nextCounter = this.pendingCounter + 1;
         this.handleFactionRescue(FactionRescueTask.RescuePhase.SNEAK);
         this.updateFactionRescue();
         return TaskStepResult.Running.INSTANCE;
      }
   }

   void updateFactionRescueCached() {
      this.strafeTimer.releaseMovementKeys(true);
      if (this.rotationHandle != null) {
         this.rotationHandle.processTarget();
      }

      this.rotationHandle = null;
   }

   void updateFactionRescueActive() {
      Iterable primaryItems2 = this.primaryItems;
      Iterator it = primaryItems2.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {

         Object item3 = it.next();
         FactionRescueTask.GuardPatrolWindow guardPatrolWindow2 = (FactionRescueTask.GuardPatrolWindow)item3;
         if (!guardPatrolWindow2.isActive() && guardPatrolWindow2.getActiveCounter() >= this.latestCounter) {
            obj = item3;
            break;
         }
      }

      obj = (FactionRescueTask.GuardPatrolWindow)obj;
      if ((FactionRescueTask.GuardPatrolWindow)obj != null) {
         FactionRescueTask.GuardPatrolWindow guardPatrolWindow3 = (FactionRescueTask.GuardPatrolWindow)obj;
         if (this.latestCounter >= guardPatrolWindow3.getCounter() - 4) {
            primaryItems2 = guardPatrolWindow3.getTrackedSet();
            Collection set = new HashSet();

            for (Object item : primaryItems2) {
               RescueGuardTracker rescueGuardTracker = (RescueGuardTracker)item;
               set.add(rescueGuardTracker.getX());
            }

            HashSet set2 = (HashSet)set;
            if (this.activeVisitedSet.containsAll(set2)) {
               guardPatrolWindow3.setActive(true);
            } else if (this.latestCounter >= guardPatrolWindow3.getCounter()) {
               int counter2 = guardPatrolWindow3.getCounter();
               int activeCounter2 = guardPatrolWindow3.getActiveCounter();
               int latestCounter2 = this.latestCounter;
               int idx = activeCounter2;
               int index = counter2;
               NebulaChatLogger.logText(
                  "Faction Rescue", "Inside the stretch " + index + ".." + idx + " for " + set2 + " already at point " + latestCounter2 + ", going on"
               );
               guardPatrolWindow3.setActive(true);
               CollectionsKt.addAll(this.activeVisitedSet, set2);
            } else {
               String str = this.formatText(guardPatrolWindow3, 4, 8);
               if (str == null) {
                  int counter3 = guardPatrolWindow3.getCounter();
                  int activeCounter3 = guardPatrolWindow3.getActiveCounter();
                  int latestCounter3 = this.latestCounter;
                  int index2 = activeCounter3;
                  int index3 = counter3;
                  NebulaChatLogger.logText(
                     "Faction Rescue", "The stretch " + index3 + ".." + index2 + " for " + set2 + " is open, crossing from point " + latestCounter3
                  );
                  guardPatrolWindow3.setActive(true);
                  CollectionsKt.addAll(this.activeVisitedSet, set2);
               } else {
                  int latestCounter4 = this.latestCounter;
                  int counter4 = guardPatrolWindow3.getCounter();
                  Iterable trackedSet2 = guardPatrolWindow3.getTrackedSet();
                  int activeCounter4 = guardPatrolWindow3.getActiveCounter();
                  int index4 = counter4;
                  int index5 = latestCounter4;
                  String text = "Faction Rescue";
                  Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(trackedSet2, 10));

                  for (Object item2 : trackedSet2) {
                     RescueGuardTracker rescueGuardTracker2 = (RescueGuardTracker)item2;
                     list.add(rescueGuardTracker2.getX() + " with a round of " + rescueGuardTracker2.getCount() + " ticks");
                  }

                  List list2 = (List)list;
                  String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
                  NebulaChatLogger.logText(
                     text, "Stopping at point " + index5 + " before the stretch " + index4 + ".." + activeCounter4 + " for " + list2 + " at " + noPlayer + ": " + str
                  );
                  this.guardPatrolWindow = guardPatrolWindow3;
                  if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                     PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                  }

                  this.cooldownTimer.setBaseDuration(LATEST_TIMEOUT_DURATION);
                  this.cooldownTimer.reset();
                  this.handleFactionRescue(FactionRescueTask.RescuePhase.GATE);
               }
            }
         }
      }
   }

   TaskStepResult resolveStepResultCached() {
      if (this.guardPatrolWindow == null) {
         return this.resolveStepResultSafe();
      } else {
         FactionRescueTask.GuardPatrolWindow guardPatrolWindow2 = this.guardPatrolWindow;
         Iterable trackedSet2 = guardPatrolWindow2.getTrackedSet();
         Collection set = new HashSet();

         for (Object item : trackedSet2) {
            RescueGuardTracker rescueGuardTracker = (RescueGuardTracker)item;
            set.add(rescueGuardTracker.getX());
         }

         HashSet set2 = (HashSet)set;
         int idx = Math.max(0, 8 - 4 * (int)KotlinReflectBridge.Duration_div_LRDsOJo(this.cooldownTimer.getElapsedDuration(), CURRENT_TIMEOUT_DURATION));
         String str = this.formatText(guardPatrolWindow2, 8, idx);
         if (str == null) {
            String text = KotlinStdlib.durationToString(this.cooldownTimer.getElapsedDuration());
            NebulaChatLogger.logText(
               "Faction Rescue", "The stretch for " + set2 + " opened after " + text + " with " + idx + " ticks to spare either way, crossing"
            );
            CollectionsKt.addAll(this.activeVisitedSet, set2);
            this.guardPatrolWindow = null;
            this.handleFactionRescue(FactionRescueTask.RescuePhase.SNEAK);
            this.updateFactionRescue();
            return TaskStepResult.Running.INSTANCE;
         } else {
            if (this.counter % 40 == 0) {
               String text2 = KotlinStdlib.durationToString(this.cooldownTimer.getElapsedDuration());
               NebulaChatLogger.logText("Faction Rescue", "Waiting before the stretch for " + set2 + " for " + text2 + ": " + str);
            }

            if (!CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
               return TaskStepResult.Running.INSTANCE;
            } else {
               String text3 = KotlinStdlib.durationToString(LATEST_TIMEOUT_DURATION);
               NebulaChatLogger.logText(
                  "Faction Rescue", "The stretch for " + set2 + " never opened in " + text3 + " (" + str + "), keeping out of them from now on"
               );
               CollectionsKt.addAll(this.visitedSet, set2);
               this.guardPatrolWindow = null;
               this.handleFactionRescue(FactionRescueTask.RescuePhase.SNEAK);
               this.updateFactionRescue();
               return TaskStepResult.Running.INSTANCE;
            }
         }
      }
   }

   String formatText(FactionRescueTask.GuardPatrolWindow guardPatrolWindow2, int idx, int offset) {
      double value = 0.0;
      value = (double)idx;
      int latestCounter2 = this.latestCounter;
      int index = Math.min(guardPatrolWindow2.getActiveCounter() + 2, CollectionsKt.getLastIndex(this.currentItems));
      for (; latestCounter2 <= index; latestCounter2++) {
            Vec3 vec = (Vec3)this.currentItems.get(latestCounter2);
            boolean flag = this.canFactionRescueNow(latestCounter2);
            if (latestCounter2 > this.latestCounter) {
               value += ((Vec3)this.currentItems.get(latestCounter2 - 1)).distanceTo(vec) / (flag ? 0.065 : 0.28);
            }

            for (RescueGuardTracker rescueGuardTracker : ((Iterable<RescueGuardTracker>)(guardPatrolWindow2.getTrackedSet()))) {
               for (int i = -offset; i <= offset; i += 4) {
                  GuardState guardState = rescueGuardTracker.resolveGuardState(Math.max(0, MathKt.roundToInt(value) + i));
                  if (guardState == null) {
                     return "guard " + rescueGuardTracker.getX() + "'s round isn't known yet";
                  }

                  GuardState guardState2 = guardState;
                  String str = RescueGuardStealthSolver.INSTANCE.formatHeard(guardState2, vec, flag);
                  if (str != null) {
                     int x = rescueGuardTracker.getX();
                     int index2 = MathKt.roundToInt(value);
                     int index3 = x;
                     return str + " by guard " + index3 + " at point " + latestCounter2 + " in " + index2 + " ticks";
                  }
               }
            }

      }

      return null;
   }

   TaskStepResult resolveStepResultSafe(String str) {
      String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
      String text = this.resolveWaypointArea().getBlockPos().toShortString();
      int pendingCounter2 = this.pendingCounter;
      int count = this.items.size();
      int idx = this.secondaryCounter + 1;
      boolean targetActive2 = this.targetActive;
      int count2 = this.secondaryItems.size();
      HashSet visitedSet2 = this.visitedSet;
      int index = count2;
      boolean flag = targetActive2;
      int index2 = idx;
      int index3 = count;
      int index4 = pendingCounter2;
      String text2 = text;
      String text3 = noPlayer;
      NebulaChatLogger.logText(
         "Faction Rescue",
         "No walk from "
            + text3
            + " to "
            + text2
            + " (block "
            + index4
            + " of "
            + index3
            + "): "
            + str
            + ", try "
            + index2
            + " of 6, sneaking "
            + flag
            + ", "
            + index
            + " areas, kept out of on rounds "
            + visitedSet2
      );
      this.activeLabel = null;
      this.secondaryCounter++;
      if (this.secondaryCounter >= 6) {
         return new TaskStepResult.Failed("No way to the hostage past the guards (" + str + ")");
      } else if (this.targetActive) {
         this.latestActive = true;
         this.updateFactionRescue();
         return TaskStepResult.Running.INSTANCE;
      } else if (this.pendingCounter < this.items.size()) {
         this.nextCounter = this.pendingCounter + 1;
         this.updateFactionRescue();
         return TaskStepResult.Running.INSTANCE;
      } else {
         this.pendingActive = false;
         this.cooldownTimer.setBaseDuration(PENDING_TIMEOUT_DURATION);
         this.cooldownTimer.reset();
         this.handleFactionRescue(FactionRescueTask.RescuePhase.THROWN);
         return TaskStepResult.Running.INSTANCE;
      }
   }

   TaskStepResult resolveStepResultActive() {
      if (!CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
         return TaskStepResult.Running.INSTANCE;
      } else if (this.primaryCounter > 6) {
         return new TaskStepResult.Failed("The guards caught you " + this.primaryCounter + " times");
      } else if (this.pendingActive) {
         return this.resolveStepResultSafe();
      } else {
         this.pendingActive = true;
         this.handleFactionRescue(FactionRescueTask.RescuePhase.SNEAK);
         this.updateFactionRescue();
         return TaskStepResult.Running.INSTANCE;
      }
   }

   void updateFactionRescueNext() {
      if (this.counter % 10 == 0) {
         Sequence sequence = MobHeadTextureUtil.getSequence();
         sequence = SequencesKt.filter(sequence, FactionRescueTask.ArmorStandFilter.INSTANCE);
         Iterator it = sequence.iterator();

         Object component;
         while (true) {
            if (!it.hasNext()) {
               component = null;
               break;
            }

            Object obj;
            label42: {
               obj = it.next();
               ArmorStand armorStand = (ArmorStand)obj;
               component = armorStand.getCustomName();
               if (component != null) {
                  String text = ((Component) component).getString();
                  if (text != null) {
                     String str = NebulaRuntime.parseTextSecondary(text);
                     if (str != null) {
                        component = ((StringsKt.trim(str).toString()));
                        break label42;
                     }
                  }
               }

               component = null;
            }

            if (Objects.equals(component, "Hostage")) {
               component = obj;
               break;
            }
         }

         ArmorStand armorStand2 = (ArmorStand)component;
         if ((ArmorStand)component != null) {
            ArmorStand armorStand3 = armorStand2;
            BlockPos pos = armorStand3.blockPosition();
            if (!Objects.equals(pos, this.activeTargetPos)) {
               NebulaChatLogger.logText("Faction Rescue", "The hostage is at " + pos.toShortString() + ", not " + this.activeTargetPos.toShortString());
               this.activeTargetPos = pos;
               this.updateFactionRescue();
            }
         }
      }
   }

   TaskStepResult resolveFactionRescueDirect() {
      NebulaChatLogger.logText("Faction Rescue", "At the hostage after " + this.primaryCounter + " catches: " + PlayerLocationFormatter.INSTANCE.getNoPlayer());
      this.updateFactionRescueSafe();
      this.updateFactionRescueNow();
      this.active = false;
      this.activeCounter = 0;
      this.hostage = new CrimsonNpcClickTask("Hostage", this.activeTargetPos);
      CrimsonNpcClickTask.invokeWithDefaults(this.hostage, false, 1, null);
      this.handleFactionRescue(FactionRescueTask.RescuePhase.HOSTAGE);
      return TaskStepResult.Running.INSTANCE;
   }

   TaskStepResult resolveStepResultNext() {
      TaskStepResult state = this.hostage.getState();
      if (state instanceof TaskStepResult.Failed) {
         this.activeCounter++;
         if (this.activeCounter >= 3) {
            return state;
         } else {
            CrimsonNpcClickTask.invokeWithDefaults(this.hostage, false, 1, null);
            return TaskStepResult.Running.INSTANCE;
         }
      } else if (!Objects.equals(state, TaskStepResult.Done.INSTANCE)) {
         return state;
      } else {
         int idx = this.activeCounter++;
         this.cooldownTimer.setBaseDuration(TARGET_TIMEOUT_DURATION);
         this.cooldownTimer.reset();
         this.handleFactionRescue(FactionRescueTask.RescuePhase.PAYOUT);
         return TaskStepResult.Running.INSTANCE;
      }
   }

   TaskStepResult resolveStepResultFallback() {
      CrimsonFactionQuest crimsonFactionQuest = (CrimsonFactionQuest)FactionQuestTracker.INSTANCE.getCacheMap().get(this.questEntry.getCategory());
      FactionQuestStatus factionQuestStatus = crimsonFactionQuest != null ? crimsonFactionQuest.getStage() : null;
      if (factionQuestStatus == FactionQuestStatus.CLAIMABLE || factionQuestStatus == FactionQuestStatus.COLLECTED) {
         NebulaChatLogger.logText(
            "Faction Rescue",
            "The quest is " + factionQuestStatus + ", " + KotlinStdlib.durationToString(this.cooldownTimer.getElapsedDuration()) + " after the click on the hostage"
         );
         this.cleanup();
         return TaskStepResult.Done.INSTANCE;
      } else if (!CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
         return TaskStepResult.Running.INSTANCE;
      } else if (this.activeCounter >= 3) {
         return new TaskStepResult.Failed("The hostage didn't answer");
      } else {
         CrimsonNpcClickTask.invokeWithDefaults(this.hostage, false, 1, null);
         this.handleFactionRescue(FactionRescueTask.RescuePhase.HOSTAGE);
         return TaskStepResult.Running.INSTANCE;
      }
   }

   @Override
   public void onChatReceived(String str, Component component) {
        FactionRescueTaskTasks.onChatReceived(this, str, component);
    }

   void handleText(String str) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         Vec3 vec = player2.position();
         Iterable values = RescueGuardStealthSolver.INSTANCE.getOrderedMap().values();
         String formatted = KotlinStringUtils.joinToString(CollectionsKt.take(CollectionsKt.sortedWith(values, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         RescueGuardTracker cmpRescueGuardTracker = (RescueGuardTracker)_cmpA1;
         Comparable cmpComparable = cmpRescueGuardTracker.getGuardState().getPosition().distanceTo((vec));
         cmpRescueGuardTracker = (RescueGuardTracker)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, cmpRescueGuardTracker.getGuardState().getPosition().distanceTo((vec)));
      })), 3), " | ", ((kotlin.jvm.functions.Function1) rescueGuardTracker -> FactionRescueTask.formatCharSequence(vec, (RescueGuardTracker) rescueGuardTracker)));
         FactionRescueTask.RescuePhase rescuePhase2 = this.rescuePhase;
         String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
         int latestCounter2 = this.latestCounter;
         int count = this.currentItems.size();
         int nextCounter2 = this.nextCounter;
         int count2 = this.items.size();
         boolean targetActive2 = this.targetActive;
         boolean isShiftKeyDown = player2.isShiftKeyDown();
         boolean isSprinting = player2.isSprinting();
         boolean flag = player2.onGround();
         HashSet activeVisitedSet2 = this.activeVisitedSet;
         boolean matched = flag;
         boolean matched2 = isSprinting;
         boolean matched3 = isShiftKeyDown;
         boolean matched4 = targetActive2;
         int idx = count2;
         int index = nextCounter2;
         int index2 = count;
         int index3 = latestCounter2;
         String text = noPlayer;
         FactionRescueTask.RescuePhase rescuePhase3 = rescuePhase2;
         NebulaChatLogger.logText(
            "Faction Rescue",
            "Noticed in "
               + rescuePhase3
               + " ('"
               + str
               + "') at "
               + text
               + ", point "
               + index3
               + " of "
               + index2
               + ", block "
               + index
               + " of "
               + idx
               + ", sneaking "
               + matched4
               + " ("
               + matched3
               + "), sprinting "
               + matched2
               + ", on the ground "
               + matched
               + ", crossing "
               + activeVisitedSet2
               + ": "
               + formatted
         );
         this.updateFactionRescueSafe();
         this.guardPatrolWindow = null;
         this.pendingActive = true;
         this.cooldownTimer.setBaseDuration(CACHED_TIMEOUT_DURATION);
         this.cooldownTimer.reset();
         this.handleFactionRescue(FactionRescueTask.RescuePhase.THROWN);
      }
   }

   @Override
   public void cleanup() {
      this.rescueRecruiter.resetState();
      this.undercoverAgent.resetState();
      this.hostage.resetState();
      this.updateFactionRescueSafe();
      this.updateFactionRescueNow();
      CrimsonReputationMacroFeature.INSTANCE.unpause(MacroInterruptType.ARENA);
      RescueGuardStealthSolver.INSTANCE.resetGuardStealth();
   }




   public static final void handleFactionRescueTask(FactionRescueTask factionRescueTask) {
      factionRescueTask.cachedActive = true;
   }

   public static final Unit handleFactionRescueTask(FactionRescueTask factionRescueTask, String str) {
      factionRescueTask.activeLabel = str;
      return Unit.INSTANCE;
   }

   public static final void handleFactionRescueTaskNow(FactionRescueTask factionRescueTask) {
      factionRescueTask.cachedActive = true;
   }

   public static final Unit handleFactionRescueTaskNow(FactionRescueTask factionRescueTask, String str) {
      factionRescueTask.activeLabel = str;
      return Unit.INSTANCE;
   }

   public static final CharSequence formatCharSequence(Vec3 vec, RescueGuardTracker rescueGuardTracker) {
      GuardState guardState = rescueGuardTracker.getGuardState();
      int x = rescueGuardTracker.getX();
      String str = "%.2f";
      Object[] objs = new Object[]{guardState.getPosition().distanceTo(vec)};
      String formatted = String.format(str, objs);
      str = "%.1f, %.1f, %.1f";
      objs = new Object[]{guardState.getX(), guardState.getY(), guardState.getZ()};
      String formatted2 = String.format(str, objs);
      str = "%.0f";
      objs = new Object[]{guardState.getYaw()};
      String formatted3 = String.format(str, objs);
      boolean flag = rescueGuardTracker.shouldRescueGuard();
      Integer count = rescueGuardTracker.getCount();
      boolean matched = RescueGuardStealthSolver.INSTANCE.computeGuardState(guardState, vec, 3.0);
      boolean matched2 = RescueGuardStealthSolver.INSTANCE.computeGuardState(guardState, vec, 5.0);
      boolean matched3 = RescueGuardStealthSolver.INSTANCE.canGuardState(guardState, vec, 10.0, 0.9);
      boolean matched4 = matched2;
      boolean matched5 = matched;
      Integer intVal = count;
      boolean matched6 = flag;
      String text = formatted3;
      String text2 = formatted2;
      String text3 = formatted;
      int idx = x;
      return "guard "
         + idx
         + " "
         + text3
         + " away at "
         + text2
         + " looking "
         + text
         + ", walks "
         + matched6
         + ", round "
         + intVal
         + ", hears a sneak "
         + matched5
         + ", a sprint "
         + matched4
         + ", sees "
         + matched3;
   }

   public static final void handleFactionRescueTaskAlt(FactionRescueTask factionRescueTask, PathPlan pathPlan) {
      factionRescueTask.handlePlan(pathPlan);
   }

   static {
      String[] strs = new String[]{"I can hear the footsteps of a traitor", "I can see you over there"};
      ITEMS = CollectionsKt.listOf(strs);
      strs = new String[]{
         "You left the area and failed your rescue mission.", "The guards took the hostage away.", "You took too long and the agents found someone else."
      };
      ACTIVE_ITEMS = CollectionsKt.listOf(strs);
      strs = new String[]{"suspicious", "working with the enemy"};
      CURRENT_ITEMS = CollectionsKt.listOf(strs);
   }



   public static final class ArmorStandFilter implements Function1 {
      public static final FactionRescueTask.ArmorStandFilter INSTANCE = new FactionRescueTask.ArmorStandFilter();

      public final Boolean canStandFilter(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canStandFilter(obj);
      }
   }


   public static final class GuardPatrolWindow {
      public final int counter;
      public final int activeCounter;
      public final Set trackedSet;
      public boolean active;

      public GuardPatrolWindow(int counter2, int activeCounter2, Set trackedSet2) {
         this.counter = counter2;
         this.activeCounter = activeCounter2;
         this.trackedSet = trackedSet2;
      }

      public final int getCounter() {
         return this.counter;
      }

      public final int getActiveCounter() {
         return this.activeCounter;
      }

      public final Set getTrackedSet() {
         return this.trackedSet;
      }

      public final boolean isActive() {
         return this.active;
      }

      public final void setActive(boolean active2) {
         this.active = active2;
      }
   }

   public static enum RescuePhase {
      RECRUIT,
      TO_AGENT,
      BRIEFING,
      SNEAK,
      HOP,
      GATE,
      THROWN,
      RETURN,
      HOSTAGE,
      PAYOUT;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   
}
