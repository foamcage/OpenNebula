package zip.nebula.client.feature.dojo;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.api.TaskStepResult;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.feature.combat.crimson.FactionQuestData;
import zip.nebula.client.feature.combat.crimson.FactionQuestStatus;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.wardrobe.StashedKit;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerLocationFormatter;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.text.StateLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.core.CombatEntityPredicate;
import zip.nebula.client.feature.combat.crimson.CrimsonFactionProgressStore;
import zip.nebula.client.feature.combat.crimson.CrimsonFactionQuest;
import zip.nebula.client.feature.combat.crimson.CrimsonNpcClickTask;
import zip.nebula.client.feature.combat.crimson.CrimsonQuestTask;
import zip.nebula.client.feature.combat.crimson.CrimsonReputationMacroFeature;
import zip.nebula.client.feature.combat.crimson.FactionQuestTracker;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
public final class FactionDojoTask implements CrimsonQuestTask {
   public final CrimsonFactionQuest questEntry;
   public final DojoChallengeType dojoChallengeType;
   public final BlockPos targetPos;
   public final String label;
   public final boolean active;
   public final MeleeCombatStrategy combatHelper;
   public final HashSet visitedSet;
   public final CombatEntityPredicate combatEntityPredicate;
   public final CrimsonNpcClickTask masterTao;
   public final CooldownTimer cooldownTimer;
   public final CooldownTimer activeCooldownTimer;
   public final CooldownTimer currentCooldownTimer;
   public final CooldownTimer primaryCooldownTimer;
   public final CooldownTimer secondaryCooldownTimer;
   public final CooldownTimer cachedCooldownTimer;
   public boolean currentActive;
   public int counter;
   public FactionDojoTask.DojoPhase dojoPhase;
   public DojoKitManager dojoKitManager;
   public int activeCounter;
   public boolean primaryActive;
   public boolean secondaryActive;
   public boolean cachedActive;
   public String activeLabel;
   public Zombie zombie;
   public final StateLogger factionDojo;
   public static final Set TRACKED_SET;
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(4, DurationUnit.SECONDS);
   public static final Regex DOJO_RANK_REGEX = new Regex("^Your Rank: (\\w+) \\(\\d+\\)$");
   public static final long ACTIVE_TIMEOUT_DURATION = DurationKt.toDuration(6, DurationUnit.SECONDS);
   public static final long CURRENT_TIMEOUT_DURATION = DurationKt.toDuration(500, DurationUnit.MILLISECONDS);
   public static final long PRIMARY_TIMEOUT_DURATION = DurationKt.toDuration(12, DurationUnit.SECONDS);
   public static final long SESSION_DURATION = DurationKt.toDuration(6, DurationUnit.MINUTES);
   public static final Map ENTRIES_BY_KEY;
   public static final long SECONDARY_TIMEOUT_DURATION = DurationKt.toDuration(15, DurationUnit.SECONDS);
   public static final long CACHED_TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);
   public static final long NEXT_TIMEOUT_DURATION = DurationKt.toDuration(250, DurationUnit.MILLISECONDS);
   public static final long PENDING_TIMEOUT_DURATION = DurationKt.toDuration(20, DurationUnit.SECONDS);

   public FactionDojoTask(CrimsonFactionQuest questEntry2, DojoChallengeType dojoChallengeType2) {
      super();
      this.questEntry = questEntry2;
      this.dojoChallengeType = dojoChallengeType2;
      this.targetPos = FactionQuestData.INSTANCE.getDOJO_ENTRANCE_POS();
      this.label = this.questEntry.getText();
      this.active = this.dojoChallengeType == DojoChallengeType.Force;
      this.combatHelper = new MeleeCombatStrategy(
         new MeleeCombatStrategy.MeleeWeaponSettings(((kotlin.jvm.functions.Function0) FactionDojoTask::shouldFactionDojo), ((kotlin.jvm.functions.Function0) FactionDojoTask::shouldFactionDojoNow), false)
      );
      this.visitedSet = new HashSet();
      this.combatEntityPredicate = new CombatEntityPredicate(Zombie.class, 32.0, ((java.util.function.Predicate) zombie -> FactionDojoTask.matchesFactionDojoTask(this, (Zombie) zombie)), ((kotlin.jvm.functions.Function1) zombie -> FactionDojoTask.resolveZombie((Zombie) zombie)));
      this.masterTao = new CrimsonNpcClickTask("Master Tao", FactionQuestData.INSTANCE.getMASTER_TAO_POS());
      this.cooldownTimer = new CooldownTimer(ACTIVE_TIMEOUT_DURATION);
      this.activeCooldownTimer = new CooldownTimer(CURRENT_TIMEOUT_DURATION);
      this.currentCooldownTimer = new CooldownTimer(CACHED_TIMEOUT_DURATION);
      this.primaryCooldownTimer = new CooldownTimer(NEXT_TIMEOUT_DURATION);
      this.secondaryCooldownTimer = new CooldownTimer(PENDING_TIMEOUT_DURATION);
      this.cachedCooldownTimer = new CooldownTimer(TIMEOUT_DURATION);
      this.currentActive = TRACKED_SET.contains(this.dojoChallengeType);
      this.dojoPhase = FactionDojoTask.DojoPhase.STRIP;
      this.activeCounter = 1;
      this.factionDojo = new StateLogger("Faction Dojo");
   }

   @Override
   public String getStatusText() {
      return this.dojoPhase == FactionDojoTask.DojoPhase.STRIP
         ? "Putting the kit away for the Test of " + this.dojoChallengeType.name()
         : "Taking the Test of " + this.dojoChallengeType.name();
   }

   @Override
   public BlockPos getTargetPos() {
      return this.targetPos;
   }

   @Override
   public String getSubStatus() {
      return this.label;
   }

   private void handleFactionDojo(FactionDojoTask.DojoPhase dojoPhase2) {
      if (this.dojoPhase != dojoPhase2) {
         NebulaChatLogger.logText("Faction Dojo", this.dojoPhase + " -> " + dojoPhase2);
      }

      this.dojoPhase = dojoPhase2;
   }

   @Override
   public void startQuest() {
      String str = this.dojoChallengeType.name();
      CrimsonFactionQuest questEntry2 = this.questEntry;
      int activeCounter2 = this.activeCounter;
      StashedKit statePrimary = CrimsonFactionProgressStore.INSTANCE.getStatePrimary();
      int idx = activeCounter2;
      CrimsonFactionQuest crimsonFactionQuest = questEntry2;
      String text = str;
      NebulaChatLogger.logText("Faction Dojo", "The Test of " + text + " for " + crimsonFactionQuest + ", try " + idx + " of 2, the kit saved as away is " + statePrimary);
   }

   @Override
   public TaskStepResult tickQuest() {
      return switch (this.dojoPhase) {
         case STRIP -> this.resolveStepResult();
         case TALK -> this.resolveStepResultNow();
         case MENU -> this.resolveStepResultSafe();
         case ENTER -> this.resolveInThe();
         case TEST -> this.resolveStepResultDirect();
         case LEAVE -> this.resolveStepResultFast();
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   private TaskStepResult resolveStepResult() {
      DojoKitManager dojoKitManager2 = this.dojoKitManager;
      if (this.dojoKitManager == null) {
         DojoKitManager dojoKitManager3 = DojoKitManager.COMPANION.getDojoKitManager();
         this.dojoKitManager = dojoKitManager3;
         dojoKitManager2 = dojoKitManager3;
      }

      TaskStepResult stepResult = dojoKitManager2.getStepResult();
      if (!Objects.equals(stepResult, TaskStepResult.Done.INSTANCE)) {
         return stepResult;
      } else {
         NebulaChatLogger.logText("Faction Dojo", "The kit is off: " + CrimsonFactionProgressStore.INSTANCE.getStatePrimary());
         CrimsonNpcClickTask.invokeWithDefaults(this.masterTao, false, 1, null);
         this.handleFactionDojo(FactionDojoTask.DojoPhase.TALK);
         return TaskStepResult.Running.INSTANCE;
      }
   }

   private TaskStepResult resolveStepResultNow() {
      TaskStepResult state = this.masterTao.getState();
      if (!Objects.equals(state, TaskStepResult.Done.INSTANCE)) {
         return state;
      } else {
         NebulaChatLogger.logText("Faction Dojo", "Clicked Master Tao, try " + this.activeCounter);
         return this.resolveStepResult(FactionDojoTask.DojoPhase.MENU, ACTIVE_TIMEOUT_DURATION);
      }
   }

   private TaskStepResult resolveStepResultSafe() {
      String str;
      label47: {
         str = SkyBlockMenuHelper.INSTANCE.getTextAlt();
         if (str != null) {
            str = NebulaRuntime.parseTextSecondary(str);
            if (str != null) {
               str = StringsKt.trim(str).toString();
               break label47;
            }
         }

         str = null;
      }

      String text = str;
      if (CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
         String text2 = this.dojoChallengeType.name();
         String text3 = KotlinStdlib.durationToString(ACTIVE_TIMEOUT_DURATION);
         String text4 = text2;
         NebulaChatLogger.logText("Faction Dojo", "No Test of " + text4 + " to click in " + text3 + ", the menu up is '" + text + "'");
         return new TaskStepResult.Failed("Master Tao's menu never opened");
      } else {
         this.factionDojo.log("The menu up is '" + text + "'");
         if (!Objects.equals(text, "Challenges")) {
            return TaskStepResult.Running.INSTANCE;
         } else {
            String[] strs = new String[]{"Test of " + this.dojoChallengeType.name()};
            Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs);
            if (intVal != null) {
               int idx = intVal;
               if (!this.primaryActive) {
                  this.primaryActive = true;
                  this.activeCooldownTimer.reset();
               }

               if (!CooldownTimer.hasElapsedWithDefaults(this.activeCooldownTimer, false, 1, null)) {
                  return TaskStepResult.Running.INSTANCE;
               } else {
                  CrimsonReputationMacroFeature.INSTANCE.pause(MacroInterruptType.ARENA);
                  Integer intVal2 = (Integer)ENTRIES_BY_KEY.get(
                     StringsKt.trim(KotlinStdlib.substringAfter(this.questEntry.getName(), "Rank ", null, 2)).toString()
                  );
                  DojoArenaState.INSTANCE.setIndex(intVal2 != null ? intVal2 + 30 : null);
                  String text5 = this.dojoChallengeType.name();
                  Integer index = DojoArenaState.INSTANCE.getIndex();
                  String text6 = text5;
                  NebulaChatLogger.logText("Faction Dojo", "Clicking the Test of " + text6 + " in slot " + idx + ", it ends at " + index + " points");
                  SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, idx, ClickAction.PRIMARY, null, 4, null);
                  return this.resolveStepResult(FactionDojoTask.DojoPhase.ENTER, PRIMARY_TIMEOUT_DURATION);
               }
            } else {
               return TaskStepResult.Running.INSTANCE;
            }
         }
      }
   }

   private TaskStepResult resolveInThe() {
      this.factionDojo.log("In the arena " + DojoArenaState.INSTANCE.isEnabled() + ", its test " + DojoArenaState.INSTANCE.getDojoChallengeType());
      if (DojoArenaState.INSTANCE.isEnabled() && DojoArenaState.INSTANCE.getDojoChallengeType() == this.dojoChallengeType) {
         return this.resolveStepResult(FactionDojoTask.DojoPhase.TEST, SESSION_DURATION);
      } else {
         return CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)
            ? new TaskStepResult.Failed("Never got into the arena")
            : TaskStepResult.Running.INSTANCE;
      }
   }

   private TaskStepResult resolveStepResultDirect() {
      if (this.secondaryActive || !DojoArenaState.INSTANCE.isEnabled()) {
         String str = KotlinStdlib.durationToString(this.cooldownTimer.getElapsedDuration());
         boolean secondaryActive2 = this.secondaryActive;
         boolean isEnabled = DojoArenaState.INSTANCE.isEnabled();
         String activeLabel2 = this.activeLabel;
         boolean flag = isEnabled;
         boolean matched = secondaryActive2;
         String text = str;
         NebulaChatLogger.logText("Faction Dojo", "The test is over after " + text + ": finished " + matched + ", in the arena " + flag + ", rank " + activeLabel2);
         this.updateFactionDojoSafe();
         return this.resolveStepResult(FactionDojoTask.DojoPhase.LEAVE, SECONDARY_TIMEOUT_DURATION);
      } else if (CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
         return new TaskStepResult.Failed("The test never ended");
      } else {
         if (this.active) {
            this.updateFactionDojoNow();
         }

         if (this.currentActive && DojoArenaState.INSTANCE.isReady()) {
            this.updateFactionDojo();
         }

         return TaskStepResult.Running.INSTANCE;
      }
   }

   private void updateFactionDojo() {
      if (this.counter < 3 && (this.counter <= 0 || CooldownTimer.hasElapsedWithDefaults(this.cachedCooldownTimer, false, 1, null))) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            ItemStack itemStack = player2.getInventory().getItem(8);
            String str = NebulaRuntime.parseTextSecondary(itemStack.getHoverName().getString());
            if (itemStack.isEmpty() || Objects.equals(SkyBlockItemUtils.resolveText(itemStack), "SKYBLOCK_MENU")) {
               this.factionDojo.log("Nothing to cancel the test with in hotbar slot 9, it holds " + str);
            } else if (player2.getInventory().getSelectedSlot() != 8) {
               HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, 8, "faction-dojo", null, 4, null);
            } else {
               InputController.INSTANCE.rightClick();
               int idx = this.counter++;
               this.cachedCooldownTimer.reset();
               int count = DojoArenaState.INSTANCE.getCount();
               int counter2 = this.counter;
               String text = KotlinStdlib.durationToString(this.cooldownTimer.getElapsedDuration());
               int index = counter2;
               int index2 = count;
               NebulaChatLogger.logText(
                  "Faction Dojo", "Clicked " + str + " to end the test at " + index2 + " points, click " + index + " of 3, " + text + " into the test"
               );
            }
         }
      }
   }

   private void updateFactionDojoNow() {
      Zombie zombie2 = this.zombie;
      if (zombie2 == null) {
         if (CooldownTimer.hasElapsedWithDefaults(this.primaryCooldownTimer, false, 1, null)) {
            this.primaryCooldownTimer.reset();
            Zombie zombie3 = (Zombie)this.combatEntityPredicate.findBestEntity(this.combatHelper);
            if (zombie3 == null) {
               this.factionDojo.log("No zombie to go for, " + this.visitedSet.size() + " given up on");
            } else {
               zombie2 = zombie3;
               this.factionDojo.log("Going for the zombie at " + zombie2.position() + " from " + PlayerLocationFormatter.INSTANCE.getNoPlayer());
               this.zombie = zombie2;
               this.secondaryCooldownTimer.reset();
               final Zombie captured1 = zombie2;
               final Zombie captured2 = zombie2;
               FireVeilController.INSTANCE
                  .executeFireVeilCycle(
                     CombatTargetExtensions.asCombatTarget(zombie2),
                     new FireVeilController.CombatSettings(this.combatHelper, ((Runnable) () -> FactionDojoTask.handleFactionDojoAlt(this)), ((Runnable) () -> FactionDojoTask.handleTheFight(this, captured1)), ((Runnable) () -> FactionDojoTask.handleNoPath(this, captured2)))
                  );
            }
         }
      } else {
         if (this.visitedSet.contains(zombie2) || CooldownTimer.hasElapsedWithDefaults(this.secondaryCooldownTimer, false, 1, null)) {
            this.handleFactionDojo(zombie2, "it took over " + KotlinStdlib.durationToString(PENDING_TIMEOUT_DURATION));
         }
      }
   }

   private void handleFactionDojo(Zombie zombie2, String str) {
      NebulaChatLogger.logText("Faction Dojo", "Giving up on the zombie at " + zombie2.position() + ": " + str);
      this.visitedSet.add(zombie2);
      this.zombie = null;
      FireVeilController.INSTANCE.stopIfRunning();
   }

   private TaskStepResult resolveStepResultFast() {
      StateLogger factionDojo2 = this.factionDojo;
      boolean isEnabled = DojoArenaState.INSTANCE.isEnabled();
      Object obj = FactionQuestTracker.INSTANCE.getCacheMap().get(this.questEntry.getCategory());
      String activeLabel2 = this.activeLabel;
      Object item = obj;
      boolean flag = isEnabled;
      factionDojo2.log("Leaving: in the arena " + flag + ", the quest is " + item + ", rank " + activeLabel2);
      if (DojoArenaState.INSTANCE.isEnabled()) {
         return CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)
            ? new TaskStepResult.Failed("Never got out of the arena")
            : TaskStepResult.Running.INSTANCE;
      } else {
         if (!this.cachedActive) {
            this.cachedActive = true;
            this.currentCooldownTimer.reset();
         }

         CrimsonFactionQuest crimsonFactionQuest = (CrimsonFactionQuest)FactionQuestTracker.INSTANCE.getCacheMap().get(this.questEntry.getCategory());
         boolean matched = (crimsonFactionQuest != null ? crimsonFactionQuest.getStage() : null) == FactionQuestStatus.CLAIMABLE;
         if (!matched && !CooldownTimer.hasElapsedWithDefaults(this.currentCooldownTimer, false, 1, null)) {
            return TaskStepResult.Running.INSTANCE;
         } else {
            CrimsonReputationMacroFeature.INSTANCE.unpause(MacroInterruptType.ARENA);
            String str = matched ? "done" : "not done";
            int activeCounter2 = this.activeCounter;
            String activeLabel3 = this.activeLabel;
            String text = str;
            NebulaChatLogger.logText("Faction Dojo", "Out of the arena: the quest is " + text + " with rank " + activeLabel3 + ", try " + activeCounter2 + " of 2");
            if (matched) {
               return TaskStepResult.Done.INSTANCE;
            } else if (this.activeCounter >= 2) {
               TaskStepResult.Failed failed = null;
               String activeLabel4 = this.activeLabel;
               if (this.activeLabel == null) {
                  activeLabel4 = "unknown";
               }

               failed = new TaskStepResult.Failed("Rank " + activeLabel4 + " wasn't enough, check the Dojo Module's settings");
               return failed;
            } else {
               NebulaChatLogger.logText("Faction Dojo", "Rank " + this.activeLabel + " wasn't enough for " + this.questEntry.getName() + ", trying again");
               return this.cancelFactionDojo();
            }
         }
      }
   }

   private TaskStepResult cancelFactionDojo() {
      if (this.counter > 0) {
         NebulaChatLogger.logText("Faction Dojo", "The test ended on the Cancel item without finishing the quest, the next one is played out");
         this.currentActive = false;
      }

      this.counter = 0;
      int idx = this.activeCounter++;
      this.primaryActive = false;
      this.secondaryActive = false;
      this.cachedActive = false;
      this.activeLabel = null;
      this.visitedSet.clear();
      CrimsonNpcClickTask.invokeWithDefaults(this.masterTao, false, 1, null);
      this.handleFactionDojo(FactionDojoTask.DojoPhase.TALK);
      return TaskStepResult.Running.INSTANCE;
   }

   private TaskStepResult resolveStepResult(FactionDojoTask.DojoPhase dojoPhase2, long longVal) {
      this.handleFactionDojo(dojoPhase2);
      this.cooldownTimer.setBaseDuration(longVal);
      this.cooldownTimer.reset();
      return TaskStepResult.Running.INSTANCE;
   }

   private void updateFactionDojoSafe() {
      this.zombie = null;
      HotbarSlotStack.INSTANCE.applyText("faction-dojo");
      FireVeilController.INSTANCE.stopIfRunning();
      if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }
   }

   @Override
   public void onChatReceived(String str, Component component) {
      if (this.dojoPhase == FactionDojoTask.DojoPhase.TEST) {
         if (Objects.equals(str, "CHALLENGE COMPLETED")) {
            NebulaChatLogger.logText("Faction Dojo", "The test said it's completed");
            this.secondaryActive = true;
         }

         MatchResult match = KotlinStringUtils.regexFind(DOJO_RANK_REGEX, str);
         if (match != null) {
            MatchResult match2 = match;
            this.activeLabel = (String)match2.getGroupValues().get(1);
            NebulaChatLogger.logText("Faction Dojo", str);
         }
      }
   }

   @Override
   public void cleanup() {
      if (this.dojoKitManager != null) {
         this.dojoKitManager.updateDojoKit();
      }

      this.masterTao.resetState();
      this.updateFactionDojoSafe();
      DojoArenaState.INSTANCE.setIndex(null);
      CrimsonReputationMacroFeature.INSTANCE.unpause(MacroInterruptType.ARENA);
   }




   public static final boolean shouldFactionDojo() {
      return false;
   }

   public static final boolean shouldFactionDojoNow() {
      return false;
   }

   public static final boolean matchesFactionDojoTask(FactionDojoTask factionDojoTask, Zombie zombie2) {
      return !factionDojoTask.visitedSet.contains(zombie2);
   }

   public static final double resolveZombie(Zombie zombie2) {
      return 0.0;
   }

   public static final void handleFactionDojoAlt(FactionDojoTask factionDojoTask) {
      NebulaChatLogger.logText("Faction Dojo", "The zombie went down after " + KotlinStdlib.durationToString(factionDojoTask.secondaryCooldownTimer.getElapsedDuration()));
      factionDojoTask.zombie = null;
   }

   public static final void handleTheFight(FactionDojoTask factionDojoTask, Zombie zombie2) {
      factionDojoTask.handleFactionDojo(zombie2, "the fight failed");
   }

   public static final void handleNoPath(FactionDojoTask factionDojoTask, Zombie zombie2) {
      factionDojoTask.handleFactionDojo(zombie2, "no path to it");
   }

   static {
      DojoChallengeType[] dojoChallengeTypes = new DojoChallengeType[]{DojoChallengeType.Control, DojoChallengeType.Swiftness, DojoChallengeType.Stamina, DojoChallengeType.Tenacity};
      TRACKED_SET = SetsKt.setOf(dojoChallengeTypes);
      Pair[] pairs = new Pair[]{TuplesKt.to("S", 1000), TuplesKt.to("A", 800), TuplesKt.to("B", 600), TuplesKt.to("C", 400), TuplesKt.to("D", 200)};
      ENTRIES_BY_KEY = MapsKt.mapOf(pairs);
   }

   

   public static enum DojoPhase {
      STRIP,
      TALK,
      MENU,
      ENTER,
      TEST,
      LEAVE;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

}
