package zip.nebula.client.feature.combat.crimson;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Arrays;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.TaskStepResult;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.feature.fishing.mechanics.TrophyFishType;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerLocationFormatter;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.text.StateLogger;
import zip.nebula.client.util.world.WorldUtils;

import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.combat.core.TrophyFishingSpot;
public final class FactionTrophyFishTask implements CrimsonQuestTask {
   public final CrimsonFactionQuest questEntry;
   public final TrophyFishType trophyFishType;
   public final long lastTimestamp;
   public final String fishingFor;
   public final String label;
   public final boolean active;
   public final boolean currentActive;
   public boolean primaryActive;
   public String activeLabel;
   public final CooldownTimer cooldownTimer;
   public final CooldownTimer activeCooldownTimer;
   public boolean secondaryActive;
   public int counter;
   public String currentLabel;
   public final CooldownTimer currentCooldownTimer;
   public final CooldownTimer primaryCooldownTimer;
   public final StateLogger trophyObjective;
   public static final List ITEMS;
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(3, DurationUnit.SECONDS);
   public static final long ACTIVE_TIMEOUT_DURATION = DurationKt.toDuration(30, DurationUnit.SECONDS);
   public static final long CURRENT_TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);

   public FactionTrophyFishTask(CrimsonFactionQuest questEntry2, TrophyFishType trophyFishType2, long lastTimestamp2) {
      this.questEntry = questEntry2;
      this.trophyFishType = trophyFishType2;
      this.lastTimestamp = lastTimestamp2;
      this.fishingFor = "Fishing for " + this.questEntry.getAmount() + "x " + this.questEntry.getName();
      this.label = this.questEntry.getText();
      this.active = true;
      this.currentActive = this.trophyFishType != TrophyFishType.STEAMING_HOT_FLOUNDER;
      this.cooldownTimer = new CooldownTimer(TIMEOUT_DURATION);
      this.activeCooldownTimer = new CooldownTimer(this.lastTimestamp);
      this.currentCooldownTimer = new CooldownTimer(ACTIVE_TIMEOUT_DURATION);
      this.primaryCooldownTimer = new CooldownTimer(CURRENT_TIMEOUT_DURATION);
      this.trophyObjective = new StateLogger("Trophy Objective");
   }

   public final TrophyFishType getTrophyFishType() {
      return this.trophyFishType;
   }

   @Override
   public String getStatusText() {
      return this.fishingFor;
   }

   @Override
   public BlockPos getTargetPos() {
      TrophyFishingSpot context = this.trophyFishType.getContext();
      BlockPos pos;
      if (context != null) {
         TrophyFishingSpot trophyFishingSpot = context;
         pos = this.shouldTrophyFish() ? null : trophyFishingSpot.getPrimaryTargetPos();
      } else {
         pos = null;
      }

      return pos;
   }

   @Override
   public String getSubStatus() {
      return this.label;
   }

   @Override
   public boolean isCombatActive() {
      return this.active;
   }

   @Override
   public void startQuest() {
      String str;
      CrimsonFactionQuest crimsonFactionQuest;
      String text;
      String text2;
      label22: {
         crimsonFactionQuest = this.questEntry;
         text = this.trophyFishType.getLabel();
         text2 = PlayerLocationFormatter.INSTANCE.getNoPlayer();
         TrophyFishingSpot context = this.trophyFishType.getContext();
         if (context != null) {
            BlockPos targetPos = context.getTargetPos();
            if (targetPos != null) {
               str = targetPos.toShortString();
               break label22;
            }
         }

         str = null;
      }

      boolean isEnabled = this.trophyFishType.isEnabled();
      String labelPrimary = this.trophyFishType.getLabelPrimary();
      Integer trophyFisher = TrophyFisherTask.INSTANCE.getTrophyFisher();
      trophyFisher = trophyFisher != null ? trophyFisher + 1 : null;
      int idx = SkyBlockMenuHelper.INSTANCE.resolveCountSecondaryAlt(ITEMS);
      String text3 = KotlinStdlib.durationToString(this.lastTimestamp);
      int index = idx;
      Integer intVal = trophyFisher;
      String text4 = labelPrimary;
      boolean flag = isEnabled;
      String text5 = str;
      String text6 = text2;
      String text7 = text;
      CrimsonFactionQuest crimsonFactionQuest2 = crimsonFactionQuest;
      NebulaChatLogger.logText(
         "Trophy Objective",
         "Fishing for "
            + crimsonFactionQuest2
            + " as "
            + text7
            + " from "
            + text6
            + ": the stand is "
            + text5
            + ", in the volcano "
            + flag
            + ", its area "
            + text4
            + ", the rod is in hotbar slot "
            + intVal
            + ", "
            + index
            + " trophy armor pieces on, timeout "
            + text3
      );
      this.cooldownTimer.reset();
      this.counter = 0;
   }

   @Override
   public TaskStepResult tickQuest() {
      if (this.secondaryActive) {
         if (!CooldownTimer.hasElapsedWithDefaults(this.currentCooldownTimer, false, 1, null)) {
            return TaskStepResult.Running.INSTANCE;
         }

         this.handleTrophyObjective("The move took too long");
         if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         }
      }

      String activeLabel2 = this.activeLabel;
      if (activeLabel2 != null) {
         return new TaskStepResult.Failed(activeLabel2);
      } else {
         TrophyFishingSpot context = this.trophyFishType.getContext();
         BlockPos pos = context != null ? context.getTargetPos() : null;
         if (pos != null && this.trophyFishType.isEnabled() && (!this.primaryActive || this.currentActive) && this.resolveBlockPos(pos) > 1.0) {
            return this.resolveTrophyObjective(pos);
         } else if (!this.primaryActive) {
            return this.resolveStepResult();
         } else if (CooldownTimer.hasElapsedWithDefaults(this.activeCooldownTimer, false, 1, null)) {
            String name = this.questEntry.getName();
            long val = KotlinReflectBridge.Duration_getInWholeMinutes_impl(this.lastTimestamp);
            String str = name;
            return new TaskStepResult.Failed("No " + str + " in " + val + " minutes");
         } else {
            this.trophyObjective
               .log(
                  "Fishing, the quest is "
                     + FactionQuestTracker.INSTANCE.getCacheMap().get(this.questEntry.getCategory())
                     + ", the fisher running "
                     + TrophyFisherTask.INSTANCE.isRunning()
               );
            CrimsonFactionQuest crimsonFactionQuest = (CrimsonFactionQuest)FactionQuestTracker.INSTANCE.getCacheMap().get(this.questEntry.getCategory());
            if ((crimsonFactionQuest != null ? crimsonFactionQuest.getStage() : null) != FactionQuestStatus.CLAIMABLE) {
               return TaskStepResult.Running.INSTANCE;
            } else {
               NebulaChatLogger.logText(
                  "Trophy Objective", "The quest is done after " + KotlinStdlib.durationToString(this.activeCooldownTimer.getElapsedDuration()) + " of fishing"
               );
               this.cleanup();
               return TaskStepResult.Done.INSTANCE;
            }
         }
      }
   }

   private TaskStepResult resolveStepResult() {
      if (SkyBlockMenuHelper.INSTANCE.resolveCountSecondaryAlt(ITEMS) < 2) {
         this.trophyObjective.log("Waiting for trophy armor: " + SkyBlockMenuHelper.INSTANCE.resolveCountSecondaryAlt(ITEMS) + " of 2 pieces on");
         return CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)
            ? new TaskStepResult.Failed("Needs 2 trophy armor pieces on, check the Fishing Loadout")
            : TaskStepResult.Running.INSTANCE;
      } else {
         String labelPrimary = this.trophyFishType.getLabelPrimary();
         if (labelPrimary != null && !SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT().contains(labelPrimary)) {
            this.trophyObjective.log("Waiting to be in the " + labelPrimary + ", the area is '" + SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT() + "'");
            if (CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
               String label2 = this.trophyFishType.getLabel();
               CharSequence deferred_text = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
               Object obj;
               if (deferred_text.length() == 0) {
                  String text = label2;
                  obj = "no known area";
                  label2 = text;
               } else {
                  obj = deferred_text;
               }

               Object item = obj;
               String text2 = label2;
               String text3 = "The " + text2 + " spot is in " + item + ", not the " + labelPrimary;
               return new TaskStepResult.Failed(text3);
            } else {
               return TaskStepResult.Running.INSTANCE;
            }
         } else {
            NebulaChatLogger.logText(
               "Trophy Objective",
               "Starting to fish at " + PlayerLocationFormatter.INSTANCE.getNoPlayer() + ", " + SkyBlockMenuHelper.INSTANCE.resolveCountSecondaryAlt(ITEMS) + " trophy armor pieces on"
            );
            this.primaryActive = true;
            this.activeCooldownTimer.reset();
            TrophyFisherTask.INSTANCE.handleTrophyFishType(this.trophyFishType, new TrophyFisherTask.CatchCallbackHolder(((kotlin.jvm.functions.Function1) str -> FactionTrophyFishTask.handleTrophyObjective(this, (java.lang.String) str))));
            return TaskStepResult.Running.INSTANCE;
         }
      }
   }

   private boolean shouldTrophyFish() {
      if (this.trophyFishType.isEnabled()) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         boolean flag;
         if (player != null) {
            LocalPlayer player2 = player;
            flag = VolcanoStateTracker.INSTANCE.getREGION_BOUNDS().contains(player2.position());
         } else {
            flag = false;
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   private double resolveBlockPos(BlockPos pos) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         Vec3 vec = player.position();
         if (vec != null) {
            return vec.distanceTo(WorldUtils.topCenterOf(pos));
         }
      }

      return Double.MAX_VALUE;
   }

   private TaskStepResult resolveTrophyObjective(BlockPos pos) {
      if (this.primaryActive) {
         NebulaChatLogger.logText("Trophy Objective", "Off the stand while fishing, going back to it");
         TrophyFisherTask.INSTANCE.stopIfRunning();
         this.primaryActive = false;
      }

      if (this.counter >= 3) {
         return new TaskStepResult.Failed("Couldn't get to the stand at " + pos + ": " + this.currentLabel);
      } else {
         if (CooldownTimer.hasElapsedWithDefaults(this.primaryCooldownTimer, false, 1, null)) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if ((player != null) && (player.onGround())) {
               int idx = this.counter++;
               this.secondaryActive = true;
               this.currentCooldownTimer.reset();
               int counter2 = this.counter;
               String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
               int index = counter2;
               NebulaChatLogger.logText("Trophy Objective", "Going to the stand at " + pos + ", try " + index + ", from " + noPlayer);
               PathfindingEngine.handlePathfindingEngineAlt(
                  PathfindingEngine.INSTANCE,
                  SpatialTargetFactory.fromBlockPos(pos),
                  VolcanoStateTracker.INSTANCE.getTravelModes(),
                  new PathfindingEngine.Settings(((Runnable) () -> FactionTrophyFishTask.formatFactionTrophyFishTask(this, pos)), ((kotlin.jvm.functions.Function1) str -> FactionTrophyFishTask.handleFactionTrophyFishTask(this, (java.lang.String) str)), PathfindingEngine.FallbackAction.FAIL),
                  null,
                  8,
                  null
               );
               return TaskStepResult.Running.INSTANCE;
            }
         }

         return TaskStepResult.Running.INSTANCE;
      }
   }

   private void handleTrophyObjective(String currentLabel2) {
      NebulaChatLogger.logText("Trophy Objective", "The move failed: " + currentLabel2);
      this.secondaryActive = false;
      this.currentLabel = currentLabel2;
      this.primaryCooldownTimer.reset();
   }

   @Override
   public void cleanup() {
      TrophyFisherTask.INSTANCE.stopIfRunning();
      if (this.secondaryActive && PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      this.secondaryActive = false;
   }




   public static final Unit handleTrophyObjective(FactionTrophyFishTask factionTrophyFishTask, String str) {
      NebulaChatLogger.logText(
         "Trophy Objective", "The fisher failed after " + KotlinStdlib.durationToString(factionTrophyFishTask.activeCooldownTimer.getElapsedDuration()) + ": " + str
      );
      factionTrophyFishTask.activeLabel = str;
      return Unit.INSTANCE;
   }

   public static final void formatFactionTrophyFishTask(FactionTrophyFishTask factionTrophyFishTask, BlockPos pos) {
      String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
      String str = "%.1f";
      Object[] objs = new Object[]{factionTrophyFishTask.resolveBlockPos(pos)};
      NebulaChatLogger.logText(
         "Trophy Objective", "The move to the stand ended at " + noPlayer + ", " + String.format(str, objs) + " from it"
      );
      factionTrophyFishTask.secondaryActive = false;
   }

   public static final Unit handleFactionTrophyFishTask(FactionTrophyFishTask factionTrophyFishTask, String str) {
      factionTrophyFishTask.handleTrophyObjective(str);
      return Unit.INSTANCE;
   }

   public FactionTrophyFishTask(CrimsonFactionQuest crimsonFactionQuest, TrophyFishType trophyFishType2, long longVal, DefaultConstructorMarker defaultMarker) {
      this(crimsonFactionQuest, trophyFishType2, longVal);
   }

   static {
      String[] strs = new String[]{"BRONZE_HUNTER", "DIAMOND_HUNTER", "GOLD_HUNTER", "SILVER_HUNTER"};
      ITEMS = CollectionsKt.listOf(strs);
   }

}
