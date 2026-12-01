package zip.nebula.client.feature.combat.crimson;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Iterator;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundCustomClickActionPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.TaskStepResult;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
public final class FactionDuelTask implements FactionNpcQuestTask {
   public final CrimsonFetchNpc crimsonNpc;
   public final CombatStrategy combatNavigator;
   public final int counter;
   public final String training;
   public final BlockPos targetPos;
   public final String label;
   public final boolean active;
   public long lastTimestamp;
   public FactionDuelTask.DuelPhase duelPhase;
   public boolean currentActive;
   public ClickEvent.Custom abstractPresetOverlayFeature;
   public boolean primaryActive;
   public boolean secondaryActive;
   public boolean cachedActive;
   public String theFightWith;
   public final CrimsonNpcClickTask npcInteractionHelper;
   public final CooldownTimer cooldownTimer;
   public static final Regex REPUTATION_REGEX = new Regex("You earned \\d+ (?:Barbarian|Mage) Reputation\\.");
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(10, DurationUnit.SECONDS);
   public static final long ACTIVE_TIMEOUT_DURATION = DurationKt.toDuration(800, DurationUnit.MILLISECONDS);
   public static final long CURRENT_TIMEOUT_DURATION = DurationKt.toDuration(20, DurationUnit.SECONDS);
   public static final long SESSION_DURATION = DurationKt.toDuration(2, DurationUnit.MINUTES);
   public static final long PRIMARY_TIMEOUT_DURATION = DurationKt.toDuration(15, DurationUnit.SECONDS);
   public static final long DURATION = DurationKt.toDuration(30, DurationUnit.DAYS);

   public FactionDuelTask(CrimsonFetchNpc crimsonNpc2, CombatStrategy combatNavigator2, int counter2) {
      this.crimsonNpc = crimsonNpc2;
      this.combatNavigator = combatNavigator2;
      this.counter = counter2;
      this.training = "Training " + this.getQuestNpc().getLabel();
      this.targetPos = this.getQuestNpc().getBlockPosPrimary();
      this.label = this.getQuestNpc().getLabel();
      this.active = true;
      this.lastTimestamp = this.getQuestNpc().getTimestamp();
      this.duelPhase = FactionDuelTask.DuelPhase.ASK;
      this.npcInteractionHelper = new CrimsonNpcClickTask(this.getQuestNpc());
      this.cooldownTimer = new CooldownTimer(TIMEOUT_DURATION);
   }

   @Override
   public CrimsonFetchNpc getQuestNpc() {
      return this.crimsonNpc;
   }

   @Override
   public String getStatusText() {
      return this.training;
   }

   @Override
   public BlockPos getTargetPos() {
      return this.targetPos;
   }

   @Override
   public String getSubStatus() {
      return this.label;
   }

   @Override
   public boolean requiresWeaponSwap() {
      return this.active;
   }

   @Override
   public long getCooldownDuration() {
      return this.lastTimestamp;
   }

   private void handleFactionDuel(FactionDuelTask.DuelPhase duelPhase2) {
      if (this.duelPhase != duelPhase2) {
         NebulaChatLogger.logText("Faction Duel", this.getQuestNpc().getLabel() + ": " + this.duelPhase + " -> " + duelPhase2);
      }

      this.duelPhase = duelPhase2;
   }

   @Override
   public void startQuest() {
      NebulaChatLogger.logText("Faction Duel", "Asking " + this.getQuestNpc().getLabel() + " for a fight, weapon in hotbar slot " + (this.counter + 1));
      CrimsonNpcClickTask.invokeWithDefaults(this.npcInteractionHelper, false, 1, null);
   }

   @Override
   public TaskStepResult tickQuest() {
      String theFightWith2 = this.theFightWith;
      if (theFightWith2 != null) {
         return new TaskStepResult.Failed(theFightWith2);
      } else if (this.cachedActive) {
         return this.resolveStepResultFast();
      } else {
         return switch (this.duelPhase) {
            case ASK -> this.resolveStepResult();
            case ACCEPT -> this.resolveStepResultNow();
            case COUNTDOWN -> this.resolveStepResultSafe();
            case FIGHT -> this.resolveStepResultDirect();
            case PAYOUT -> CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)
            ? this.resolveStepResultFast()
            : (TaskStepResult)TaskStepResult.Running.INSTANCE;
            default -> throw new NoWhenBranchMatchedException();
         };
      }
   }

   private TaskStepResult resolveStepResult() {
      if (!this.currentActive) {
         TaskStepResult state = this.npcInteractionHelper.getState();
         if (!Objects.equals(state, TaskStepResult.Done.INSTANCE)) {
            return state;
         } else {
            this.currentActive = true;
            NebulaChatLogger.logText(
               "Faction Duel",
               "Clicked "
                  + this.getQuestNpc().getLabel()
                  + ", waiting up to "
                  + KotlinStdlib.durationToString(TIMEOUT_DURATION)
                  + " for the offer"
            );
            this.cooldownTimer.reset();
            return TaskStepResult.Running.INSTANCE;
         }
      } else if (this.primaryActive) {
         NebulaChatLogger.logText("Faction Duel", this.getQuestNpc().getLabel() + " is done training");
         this.lastTimestamp = DURATION;
         return this.resolveStepResultFast();
      } else if (this.abstractPresetOverlayFeature != null) {
         return this.resolveStepResult(FactionDuelTask.DuelPhase.ACCEPT, ACTIVE_TIMEOUT_DURATION);
      } else if (!CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
         return TaskStepResult.Running.INSTANCE;
      } else {
         NebulaChatLogger.logText("Faction Duel", this.getQuestNpc().getLabel() + " didn't offer a fight");
         this.lastTimestamp = FactionNpcQuestTask.defaults.getDURATION();
         return this.resolveStepResultFast();
      }
   }

   private TaskStepResult resolveStepResultNow() {
      if (!CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
         return TaskStepResult.Running.INSTANCE;
      } else if (this.abstractPresetOverlayFeature == null) {
         return new TaskStepResult.Failed(this.getQuestNpc().getLabel() + "'s offer is gone");
      } else {
         ClickEvent.Custom abstractPresetOverlayFeature2 = this.abstractPresetOverlayFeature;
         NebulaChatLogger.logText("Faction Duel", "Accepting " + this.getQuestNpc().getLabel() + "'s offer: " + abstractPresetOverlayFeature2.id());
         MinecraftAccessor.getPlayer().connection.send(new ServerboundCustomClickActionPacket(abstractPresetOverlayFeature2.id(), abstractPresetOverlayFeature2.payload()));
         HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, this.counter, "faction-duel", null, 4, null);
         return this.resolveStepResult(FactionDuelTask.DuelPhase.COUNTDOWN, CURRENT_TIMEOUT_DURATION);
      }
   }

   private TaskStepResult resolveStepResultSafe() {
      if (CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
         AABB bounds = new AABB(this.getQuestNpc().getBlockPos()).inflate(24.0);
         Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
         Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, FactionDuelTask.PlayerFilter.INSTANCE), ((kotlin.jvm.functions.Function1) player -> FactionDuelTask.canPlayer((Player) player)));
         NebulaChatLogger.logText(
            "Faction Duel",
            "No fighter in "
               + KotlinStdlib.durationToString(CURRENT_TIMEOUT_DURATION)
               + ". Players around: "
               + SequencesKt.map(sequence2, ((kotlin.jvm.functions.Function1) player -> FactionDuelTask.formatText((Player) player)))
         );
         return new TaskStepResult.Failed(this.getQuestNpc().getLabel() + " never came out to fight");
      } else {
         Player player2 = this.resolvePlayer();
         if (player2 == null) {
            return TaskStepResult.Running.INSTANCE;
         } else {
            Player player3 = player2;
            String text = player3.getName().getString();
            Vec3 vec = player3.position();
            String str = KotlinStdlib.durationToString(this.cooldownTimer.getElapsedDuration());
            String text2 = NebulaRuntime.parseTextSecondary(MinecraftAccessor.getPlayer().getMainHandItem().getHoverName().getString());
            String text3 = str;
            Vec3 vec2 = vec;
            String text4 = text;
            NebulaChatLogger.logText("Faction Duel", "Fighting " + text4 + " at " + vec2 + ", " + text3 + " after accepting, holding " + text2);
            FireVeilController.INSTANCE
               .executeFireVeilCycle(
                  CombatTargetExtensions.asCombatTarget(player3),
                  new FireVeilController.CombatSettings(this.combatNavigator, ((Runnable) () -> FactionDuelTask.handleFactionDuelAlt(this)), ((Runnable) () -> FactionDuelTask.handlePlayer(player3, this)), ((Runnable) () -> FactionDuelTask.handlePlayerNow(player3, this)))
               );
            return this.resolveStepResult(FactionDuelTask.DuelPhase.FIGHT, SESSION_DURATION);
         }
      }
   }

   private Player resolvePlayer() {
      AABB bounds = new AABB(this.getQuestNpc().getBlockPos()).inflate(24.0);
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
      Sequence sequence2 = SequencesKt.filter(sequence, FactionDuelTask.ActivePlayerFilter.INSTANCE);
      Iterator it = sequence2.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {

         Object item = it.next();
         Player player = (Player)item;
         if (!Objects.equals(player, MinecraftAccessor.getPlayer())
            && !MobHeadTextureUtil.matchesPlayerPrimary(player)
            && Objects.equals(StringsKt.trim(NebulaRuntime.parseTextSecondary(player.getName().getString())).toString(), this.getQuestNpc().getLabel())) {
            obj = item;
            break;
         }
      }

      return (Player)obj;
   }

   private TaskStepResult resolveStepResultDirect() {
      if (this.secondaryActive) {
         return this.resolveStepResult(FactionDuelTask.DuelPhase.PAYOUT, PRIMARY_TIMEOUT_DURATION);
      } else {
         return CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)
            ? new TaskStepResult.Failed("The fight with " + this.getQuestNpc().getLabel() + " took too long")
            : TaskStepResult.Running.INSTANCE;
      }
   }

   private TaskStepResult resolveStepResult(FactionDuelTask.DuelPhase duelPhase2, long longVal) {
      this.handleFactionDuel(duelPhase2);
      this.cooldownTimer.setBaseDuration(longVal);
      this.cooldownTimer.reset();
      return TaskStepResult.Running.INSTANCE;
   }

   private TaskStepResult resolveStepResultFast() {
      String label2 = this.getQuestNpc().getLabel();
      FactionDuelTask.DuelPhase duelPhase2 = this.duelPhase;
      boolean cachedActive2 = this.cachedActive;
      boolean secondaryActive2 = this.secondaryActive;
      String str = KotlinStdlib.durationToString(this.getCooldownDuration());
      boolean flag = secondaryActive2;
      boolean matched = cachedActive2;
      FactionDuelTask.DuelPhase duelPhase3 = duelPhase2;
      String text = label2;
      NebulaChatLogger.logText("Faction Duel", "Done with " + text + " in " + duelPhase3 + ": paid " + matched + ", killed " + flag + ", next visit in " + str);
      this.cleanup();
      return TaskStepResult.Done.INSTANCE;
   }

   @Override
   public void onChatReceived(String str, Component component) {
      if (REPUTATION_REGEX.matches(str)) {
         NebulaChatLogger.logText("Faction Duel", "Paid in " + this.duelPhase);
         this.cachedActive = true;
      } else if (this.duelPhase == FactionDuelTask.DuelPhase.ASK) {
         if (str.contains("agreed not to fight")) {
            NebulaChatLogger.logText("Faction Duel", this.getQuestNpc().getLabel() + "'s training is over");
            this.primaryActive = true;
         } else if (this.abstractPresetOverlayFeature == null) {
            Iterable iterable = component.toFlatList();
            Iterator it = iterable.iterator();

            Object obj;
            obj = null;
            while (it.hasNext()) {

               Object item = it.next();
               Component component2 = (Component)item;
               if (component2.getString().contains("[YES]")) {
                  obj = item;
                  break;
               }
            }

            obj = (Component)obj;
            if ((Component)obj == null) {
               return;
            }

            Component component3 = (Component)obj;
            NebulaChatLogger.logText("Faction Duel", "The offer's [YES] button has " + component3.getStyle().getClickEvent());
            ClickEvent clickEvent = component3.getStyle().getClickEvent();
            this.abstractPresetOverlayFeature = clickEvent instanceof ClickEvent.Custom ? (ClickEvent.Custom)clickEvent : null;
         }
      }
   }

   @Override
   public void cleanup() {
      this.npcInteractionHelper.resetState();
      FireVeilController.INSTANCE.stopIfRunning();
      HotbarSlotStack.INSTANCE.applyText("faction-duel");
   }



   public static final boolean canPlayer(Player player) {
      return !Objects.equals(player, MinecraftAccessor.getPlayer());
   }

   public static final String formatText(Player player) {
      String text = player.getName().getString();
      Vec3 vec = player.position();
      boolean flag = MobHeadTextureUtil.matchesPlayerPrimary(player);
      String str = text;
      return "'" + str + "' real " + flag + " at " + vec;
   }

   public static final void handleFactionDuelAlt(FactionDuelTask factionDuelTask) {
      NebulaChatLogger.logText("Faction Duel", factionDuelTask.getQuestNpc().getLabel() + " went down");
      factionDuelTask.secondaryActive = true;
   }

   public static final void handlePlayer(Player player, FactionDuelTask factionDuelTask) {
      LocalPlayer player2 = MinecraftAccessor.getPlayer();
      Vec3 vec = player2 != null ? player2.position() : null;
      Vec3 vec2 = player.position();
      boolean isAlive = player.isAlive();
      Vec3 vec3 = vec;
      NebulaChatLogger.logText("Faction Duel", "The fight failed at " + vec3 + ", the fighter alive " + isAlive + " at " + vec2);
      factionDuelTask.theFightWith = "The fight with " + factionDuelTask.getQuestNpc().getLabel() + " went wrong";
   }

   public static final void handlePlayerNow(Player player, FactionDuelTask factionDuelTask) {
      Vec3 vec = player.position();
      LocalPlayer player2 = MinecraftAccessor.getPlayer();
      NebulaChatLogger.logText("Faction Duel", "No path to the fighter at " + vec + " from " + (player2 != null ? player2.position() : null));
      factionDuelTask.theFightWith = "Couldn't get to " + factionDuelTask.getQuestNpc().getLabel();
   }

   public static final class PlayerFilter implements Function1 {
      public static final FactionDuelTask.PlayerFilter INSTANCE = new FactionDuelTask.PlayerFilter();

      public final Boolean canPlayerFilter(Object obj) {
         return obj instanceof Player;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canPlayerFilter(obj);
      }
   }

   public static final class ActivePlayerFilter implements Function1 {
      public static final FactionDuelTask.ActivePlayerFilter INSTANCE = new FactionDuelTask.ActivePlayerFilter();

      public final Boolean canPlayerFilter(Object obj) {
         return obj instanceof Player;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canPlayerFilter(obj);
      }
   }

   


   public static enum DuelPhase {
      ASK,
      ACCEPT,
      COUNTDOWN,
      FIGHT,
      PAYOUT;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }
}
