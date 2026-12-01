package zip.nebula.client.feature.combat.crimson;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.TaskStepResult;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.combat.core.NpcDialogueWaiter;
public final class FactionNpcVisitTask implements FactionNpcQuestTask {
   public final CrimsonFetchNpc crimsonNpc;
   public final double threshold;
   public final String visiting;
   public final BlockPos targetPos;
   public final String label;
   public long lastTimestamp;
   public FactionNpcVisitTask.VisitPhase visitPhase;
   public String activeLabel;
   public FactionItemBuyer factionItemBuyer;
   public int counter;
   public int activeCounter;
   public boolean active;
   public ItemStack itemStack;
   public String couldnTMoveThe;
   public int currentCounter;
   public boolean currentActive;
   public boolean primaryActive;
   public int primaryCounter;
   public Integer count;
   public final CrimsonNpcClickTask npcInteractionHelper;
   public final CooldownTimer cooldownTimer;
   public final CooldownTimer activeCooldownTimer;
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(3, DurationUnit.SECONDS);
   public static final long ACTIVE_TIMEOUT_DURATION = DurationKt.toDuration(14, DurationUnit.SECONDS);
   public static final long CURRENT_TIMEOUT_DURATION = DurationKt.toDuration(4, DurationUnit.SECONDS);
   public static final long PRIMARY_TIMEOUT_DURATION = DurationKt.toDuration(10, DurationUnit.SECONDS);
   public static final long SECONDARY_TIMEOUT_DURATION = DurationKt.toDuration(1, DurationUnit.SECONDS);
   public static final Map ENTRIES_BY_KEY;
   public static final Regex NPC_DIALOGUE_REGEX = new Regex(
      "\\[NPC] Pablo: (?:\u2706 )?(?:Are you available\\? I desperately need an?|Bring me that|Could you bring me an?|I really need an?|I need an?) ([\\w ]+?)(?: today| as soon|\\?|\\.)"
   );

   public FactionNpcVisitTask(CrimsonFetchNpc crimsonNpc2, double threshold2) {
      this.crimsonNpc = crimsonNpc2;
      this.threshold = threshold2;
      this.visiting = "Visiting " + this.getQuestNpc().getLabel();
      this.targetPos = this.getQuestNpc().getBlockPosPrimary();
      this.label = this.getQuestNpc().getLabel();
      this.lastTimestamp = this.getQuestNpc().getTimestamp();
      this.visitPhase = FactionNpcVisitTask.VisitPhase.ASK;
      this.activeLabel = this.getQuestNpc().getLabelPrimary();
      this.counter = -1;
      this.npcInteractionHelper = new CrimsonNpcClickTask(this.getQuestNpc());
      this.cooldownTimer = new CooldownTimer(TIMEOUT_DURATION);
      this.activeCooldownTimer = new CooldownTimer(SECONDARY_TIMEOUT_DURATION);
   }

   @Override
   public CrimsonFetchNpc getQuestNpc() {
      return this.crimsonNpc;
   }

   @Override
   public String getStatusText() {
      return this.visiting;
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
   public long getCooldownDuration() {
      return this.lastTimestamp;
   }

   private void handleFactionNpc(FactionNpcVisitTask.VisitPhase visitPhase2) {
      if (this.visitPhase != visitPhase2) {
         NebulaChatLogger.logText("Faction NPC", this.getQuestNpc().getLabel() + ": " + this.visitPhase + " -> " + visitPhase2);
      }

      this.visitPhase = visitPhase2;
   }

   private boolean hasNpcVisit() {
      String activeLabel2 = this.activeLabel;
      if (activeLabel2 != null && SkyBlockMenuHelper.INSTANCE.findCountAlt(activeLabel2) < this.primaryCounter) {
         return true;
      } else if (this.count != null) {
         int count2 = this.count;
         Integer count3 = FactionQuestTracker.INSTANCE.getCount();
         if (count3 != null) {
            int idx = count3;
            return idx > count2;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public void startQuest() {
      String str = "Faction NPC";
      String label2 = this.getQuestNpc().getLabel();
      String activeLabel2 = this.activeLabel;
      if (this.activeLabel == null) {
         activeLabel2 = "asked for first";
      }

      Integer intVal;
      if (this.activeLabel != null) {
         String activeLabel3 = this.activeLabel;
         String text = activeLabel2;
         String text2 = label2;
         String text3 = "Faction NPC";
         Integer intVal2 = SkyBlockMenuHelper.INSTANCE.findCountAlt(activeLabel3);
         str = text3;
         label2 = text2;
         activeLabel2 = text;
         intVal = intVal2;
      } else {
         intVal = null;
      }

      Integer count2 = FactionQuestTracker.INSTANCE.getCount();
      Integer intVal3 = intVal;
      String text4 = activeLabel2;
      NebulaChatLogger.logText(str, label2 + ": the gift is " + text4 + ", " + intVal3 + " in the inventory, reputation " + count2);
      if (this.getQuestNpc().getEntityType() == null && this.getQuestNpc().getItem() == null) {
         this.updateNpcVisit();
      } else {
         this.handleFactionNpc(FactionNpcVisitTask.VisitPhase.LOOK);
         this.cooldownTimer.setBaseDuration(CURRENT_TIMEOUT_DURATION);
         this.cooldownTimer.reset();
      }
   }

   private void updateNpcVisit() {
      if (this.activeLabel == null) {
         this.updateNpcVisitNow();
      } else {
         String activeLabel2 = this.activeLabel;
         this.handleText(activeLabel2);
      }
   }

   private void updateNpcVisitNow() {
      this.handleFactionNpc(FactionNpcVisitTask.VisitPhase.ASK);
      CrimsonNpcClickTask.invokeWithDefaults(this.npcInteractionHelper, false, 1, null);
   }

   private void handleText(String str) {
      this.factionItemBuyer = new FactionItemBuyer(str, 1, this.threshold);
      this.handleFactionNpc(FactionNpcVisitTask.VisitPhase.GET);
   }

   @Override
   public TaskStepResult tickQuest() {
      if (this.couldnTMoveThe != null) {
         String couldnTMoveThe2 = this.couldnTMoveThe;
         return new TaskStepResult.Failed(couldnTMoveThe2);
      } else {
         return switch (this.visitPhase) {
            case LOOK -> this.resolveStepResult();
            case ASK -> this.resolveStepResultNow();
            case GET -> this.resolveStepResultSafe();
            case HOLD -> this.resolveStepResultDirect();
            case GIVE -> this.resolveStepResultFast();
            case RESTORE -> this.itemStack == null
            ? (TaskStepResult)TaskStepResult.Done.INSTANCE
            : (TaskStepResult)TaskStepResult.Running.INSTANCE;
            default -> throw new NoWhenBranchMatchedException();
         };
      }
   }

   private TaskStepResult resolveStepResult() {
      LivingEntity targetEntity = this.npcInteractionHelper.getTargetEntity();
      if (targetEntity == null) {
         return CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)
            ? new TaskStepResult.Failed("Couldn't find " + this.getQuestNpc().getLabel())
            : TaskStepResult.Running.INSTANCE;
      } else {
         ItemStack mainHandItem = targetEntity.getMainHandItem();
         String label2 = this.getQuestNpc().getLabel();
         String str = targetEntity.getType().getDescription().getString().toLowerCase(Locale.ROOT);
         Vec3 vec = targetEntity.position();
         String text = NebulaRuntime.parseTextSecondary(mainHandItem.getHoverName().getString());
         Vec3 vec2 = vec;
         String text2 = str;
         NebulaChatLogger.logText("Faction NPC", label2 + " is a " + text2 + " at " + vec2 + ", holding " + text);
         if (this.getQuestNpc().getItem() != null && Objects.equals(mainHandItem.getItem(), this.getQuestNpc().getItem())) {
            NebulaChatLogger.logText(
               "Faction NPC",
               this.getQuestNpc().getLabel()
                  + " holds "
                  + NebulaRuntime.parseTextSecondary(mainHandItem.getHoverName().getString())
                  + ", asking again in "
                  + KotlinStdlib.durationToString(FactionNpcQuestTask.defaults.getDURATION())
            );
            this.lastTimestamp = FactionNpcQuestTask.defaults.getDURATION();
            return TaskStepResult.Done.INSTANCE;
         } else {
            EntityType entityType = this.getQuestNpc().getEntityType();
            if (entityType != null && !Objects.equals(targetEntity.getType(), entityType)) {
               NebulaChatLogger.logText(
                  "Faction NPC",
                  this.getQuestNpc().getLabel()
                     + " isn't a "
                     + entityType.getDescription().getString().toLowerCase(Locale.ROOT)
                     + " yet, asking again in "
                     + KotlinStdlib.durationToString(FactionNpcQuestTask.defaults.getDURATION())
               );
               this.lastTimestamp = FactionNpcQuestTask.defaults.getDURATION();
               return TaskStepResult.Done.INSTANCE;
            } else {
               this.updateNpcVisit();
               return TaskStepResult.Running.INSTANCE;
            }
         }
      }
   }

   private TaskStepResult resolveStepResultNow() {
      if (!this.currentActive) {
         TaskStepResult state = this.npcInteractionHelper.getState();
         if (!Objects.equals(state, TaskStepResult.Done.INSTANCE)) {
            return state;
         } else {
            this.currentActive = true;
            NebulaChatLogger.logText(
               "Faction NPC",
               "Clicked "
                  + this.getQuestNpc().getLabel()
                  + ", waiting up to "
                  + KotlinStdlib.durationToString(ACTIVE_TIMEOUT_DURATION)
                  + " for what it wants"
            );
            this.cooldownTimer.setBaseDuration(ACTIVE_TIMEOUT_DURATION);
            this.cooldownTimer.reset();
            return TaskStepResult.Running.INSTANCE;
         }
      } else if (this.primaryActive) {
         NebulaChatLogger.logText(
            "Faction NPC",
            this.getQuestNpc().getLabel()
               + " wants no flower yet, asking again in "
               + KotlinStdlib.durationToString(KotlinReflectBridge.Duration_div_UwyO8pc(this.getQuestNpc().getTimestamp(), 2))
         );
         this.lastTimestamp = KotlinReflectBridge.Duration_div_UwyO8pc(this.getQuestNpc().getTimestamp(), 2);
         return TaskStepResult.Done.INSTANCE;
      } else {
         String activeLabel2 = this.activeLabel;
         if (activeLabel2 != null) {
            NebulaChatLogger.logText(
               "Faction NPC",
               this.getQuestNpc().getLabel()
                  + " wants a "
                  + activeLabel2
                  + ", heard "
                  + KotlinStdlib.durationToString(this.cooldownTimer.getElapsedDuration())
                  + " after the click"
            );
            this.handleText(activeLabel2);
            return TaskStepResult.Running.INSTANCE;
         } else if (!CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
            return TaskStepResult.Running.INSTANCE;
         } else {
            NebulaChatLogger.logText("Faction NPC", this.getQuestNpc().getLabel() + " wants nothing right now");
            this.lastTimestamp = FactionNpcQuestTask.defaults.getDURATION();
            return TaskStepResult.Done.INSTANCE;
         }
      }
   }

   private TaskStepResult resolveStepResultSafe() {
      TaskStepResult taskStepResult;
      label26: {
         if (this.factionItemBuyer != null) {
            taskStepResult = this.factionItemBuyer.getStepResult();
            if (taskStepResult != null) {
               break label26;
            }
         }

         taskStepResult = TaskStepResult.Done.INSTANCE;
      }

      TaskStepResult taskStepResult2 = taskStepResult;
      if (!Objects.equals(taskStepResult2, TaskStepResult.Done.INSTANCE)) {
         return taskStepResult2;
      } else {
         String str = "Faction NPC";
         String activeLabel2 = this.activeLabel;
         Integer intVal;
         if (this.activeLabel != null) {
            String activeLabel3 = this.activeLabel;
            String activeLabel4 = this.activeLabel;
            String text = "Faction NPC";
            Integer intVal2 = SkyBlockMenuHelper.INSTANCE.findCountAlt(activeLabel3);
            str = text;
            activeLabel2 = activeLabel4;
            intVal = intVal2;
         } else {
            intVal = null;
         }

         NebulaChatLogger.logText(str, "The " + activeLabel2 + " is in the inventory, " + intVal + " of it");
         this.updateNpcVisitSafe();
         return TaskStepResult.Running.INSTANCE;
      }
   }

   private TaskStepResult resolveStepResultDirect() {
      if (CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
         String activeLabel2 = this.activeLabel;
         int idx = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() + 1;
         String str = NebulaRuntime.parseTextSecondary(MinecraftAccessor.getPlayer().getMainHandItem().getHoverName().getString());
         String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
         int activeCounter2 = this.activeCounter;
         boolean active2 = this.active;
         String text = textAlt;
         String text2 = str;
         int index = idx;
         String text3 = activeLabel2;
         NebulaChatLogger.logText(
            "Faction NPC", "Still not holding the " + text3 + ": slot " + index + " " + text2 + ", menu " + text + ", move retry " + active2 + ", try " + activeCounter2
         );
         return new TaskStepResult.Failed("Couldn't hold the " + this.activeLabel);
      } else {
         if (this.active && CooldownTimer.hasElapsedWithDefaults(this.activeCooldownTimer, false, 1, null) && MinecraftAccessor.getInstance().gui.screen() == null) {
            this.active = false;
            this.updateNpcVisitSafe();
         }

         return TaskStepResult.Running.INSTANCE;
      }
   }

   private void updateNpcVisitSafe() {
      this.handleFactionNpc(FactionNpcVisitTask.VisitPhase.HOLD);
      int activeCounter2 = this.activeCounter;
      this.activeCounter = activeCounter2 + 1;
      this.cooldownTimer.setBaseDuration(PRIMARY_TIMEOUT_DURATION);
      this.cooldownTimer.reset();
      Inventory inventory = MinecraftAccessor.getPlayer().getInventory();
      Iterable intRange = new IntRange(0, 7);
      int idx = 0;
      Iterator it = intRange.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            int index = ((Number)item).intValue();
            if (!this.isItemStack(inventory.getItem(index))) {
               continue;
            }

            obj = item;
            break;
         }

      Integer intVal = (Integer)obj;
      if (intVal != null) {
         idx = intVal.intValue();
         int index2 = idx + 1;
         int activeCounter3 = this.activeCounter;
         int index3 = index2;
         String activeLabel2 = this.activeLabel;
         NebulaChatLogger.logText("Faction NPC", "The " + activeLabel2 + " is in hotbar slot " + index3 + " already, try " + activeCounter3);
         this.handleNpcVisit(idx);
      } else {
         intRange = new IntRange(0, 7);
         it = intRange.iterator();

         obj = null;
         while (it.hasNext()) {
               Object item2 = it.next();
               int index4 = ((Number)item2).intValue();
               if (!inventory.getItem(index4).isEmpty()) {
                  continue;
               }

               obj = item2;
               break;
            }

         String str;
         int index5;
         label50: {
            this.counter = (Integer)obj != null ? (Integer)obj : RangesKt.coerceAtMost(inventory.getSelectedSlot(), 7);
            ItemStack itemStack2 = inventory.getItem(this.counter);
            boolean isEmpty = itemStack2.isEmpty();
            this.itemStack = (!isEmpty ? itemStack2 : null) != null ? (!isEmpty ? itemStack2 : null).copy() : null;
            index5 = this.counter + 1;
            if (this.itemStack != null) {
               Component hoverName = this.itemStack.getHoverName();
               if (hoverName != null) {
                  str = hoverName.getString();
                  if (str != null) {
                     str = NebulaRuntime.parseTextSecondary(str);
                     if (str != null) {
                        break label50;
                     }
                  }
               }
            }

            str = "nothing";
         }

         String text = str;
         int activeCounter4 = this.activeCounter;
         int index6 = index5;
         String activeLabel3 = this.activeLabel;
         NebulaChatLogger.logText("Faction NPC", "Moving the " + activeLabel3 + " to hotbar slot " + index6 + ", try " + activeCounter4 + ", in place of " + text);
         InventoryTaskManager.invokeWithDefaults(
            InventoryTaskManager.INSTANCE,
            new InventoryTaskManager.Contract.ActionEntry(((kotlin.jvm.functions.Function1) (_a0) -> FactionNpcVisitTask.canFactionNpcVisitTask((FactionNpcVisitTask)(this), ((ItemStack) _a0)))),
            this.counter,
            0,
            false,
            ((kotlin.jvm.functions.Function1) boolVal -> FactionNpcVisitTask.handleWorked(this, ((java.lang.Boolean) boolVal).booleanValue())),
            12,
            null
         );
      }
   }

   private void handleNpcVisit(int idx) {
      HotbarSlotStack.INSTANCE.processCount(idx, "faction-gift", ((kotlin.jvm.functions.Function0) () -> FactionNpcVisitTask.handleFactionNpc(idx, this)));
   }

   private void updateNpcVisitDirect() {
      this.handleFactionNpc(FactionNpcVisitTask.VisitPhase.GIVE);
      int currentCounter2 = this.currentCounter;
      this.currentCounter = currentCounter2 + 1;
      if (this.currentCounter > 1) {
         NebulaChatLogger.logText(
            "Faction NPC", this.getQuestNpc().getLabel() + " hasn't taken the " + this.activeLabel + " yet, click " + this.currentCounter + " of 3"
         );
      }

      this.currentActive = false;
      FactionNpcVisitTask factionNpcVisitTask = this;
      int idx;
      if (this.activeLabel != null) {
         String activeLabel2 = this.activeLabel;
         int index = SkyBlockMenuHelper.INSTANCE.findCountAlt(activeLabel2);
         factionNpcVisitTask = this;
         idx = index;
      } else {
         idx = 0;
      }

      factionNpcVisitTask.primaryCounter = idx;
      this.count = FactionQuestTracker.INSTANCE.getCount();
      idx = this.currentCounter;
      int primaryCounter2 = this.primaryCounter;
      String activeLabel3 = this.activeLabel;
      Integer count2 = this.count;
      String str = NebulaRuntime.parseTextSecondary(MinecraftAccessor.getPlayer().getMainHandItem().getHoverName().getString());
      Integer intVal = count2;
      String text = activeLabel3;
      int index2 = primaryCounter2;
      int index3 = idx;
      NebulaChatLogger.logText(
         "Faction NPC", "Giving click " + index3 + " of 3: " + index2 + " of the " + text + ", reputation " + intVal + ", holding " + str
      );
      this.npcInteractionHelper.applyEnabled(true);
   }

   private TaskStepResult resolveStepResultFast() {
      if (!this.currentActive) {
         if (!this.isItemStack(MinecraftAccessor.getPlayer().getMainHandItem())) {
            int idx = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() + 1;
            String str = NebulaRuntime.parseTextSecondary(MinecraftAccessor.getPlayer().getMainHandItem().getHoverName().getString());
            String activeLabel2 = this.activeLabel;
            String text = str;
            int index = idx;
            NebulaChatLogger.logText("Faction NPC", "Slot " + index + " holds " + text + ", not the " + activeLabel2);
            return new TaskStepResult.Failed("The " + this.activeLabel + " isn't in hand");
         } else {
            TaskStepResult state = this.npcInteractionHelper.getState();
            if (!Objects.equals(state, TaskStepResult.Done.INSTANCE)) {
               return state;
            } else {
               this.currentActive = true;
               this.cooldownTimer.setBaseDuration(TIMEOUT_DURATION);
               this.cooldownTimer.reset();
               return TaskStepResult.Running.INSTANCE;
            }
         }
      } else if (this.primaryActive) {
         String label2 = this.getQuestNpc().getLabel();
         String activeLabel3 = this.activeLabel;
         String text2 = KotlinStdlib.durationToString(KotlinReflectBridge.Duration_div_UwyO8pc(this.getQuestNpc().getTimestamp(), 2));
         String activeLabel4 = this.activeLabel;
         String text3 = text2;
         String text4 = activeLabel3;
         NebulaChatLogger.logText("Faction NPC", label2 + " wants no " + text4 + " yet, asking again in " + text3 + ". The " + activeLabel4 + " stays for then");
         this.lastTimestamp = KotlinReflectBridge.Duration_div_UwyO8pc(this.getQuestNpc().getTimestamp(), 2);
         return this.resolveStepResultCached();
      } else if (this.hasNpcVisit()) {
         String text5 = "Faction NPC";
         String label3 = this.getQuestNpc().getLabel();
         String activeLabel5 = this.activeLabel;
         String text6 = KotlinStdlib.durationToString(this.cooldownTimer.getElapsedDuration());
         int currentCounter2 = this.currentCounter;
         Integer intVal;
         if (this.activeLabel != null) {
            String activeLabel6 = this.activeLabel;
            int currentCounter3 = this.currentCounter;
            String text7 = text6;
            String text8 = activeLabel5;
            String text9 = label3;
            String text10 = "Faction NPC";
            Integer intVal2 = SkyBlockMenuHelper.INSTANCE.findCountAlt(activeLabel6);
            text5 = text10;
            label3 = text9;
            activeLabel5 = text8;
            text6 = text7;
            currentCounter2 = currentCounter3;
            intVal = intVal2;
         } else {
            intVal = null;
         }

         int primaryCounter2 = this.primaryCounter;
         Integer count2 = this.count;
         Integer count3 = FactionQuestTracker.INSTANCE.getCount();
         Integer intVal3 = count2;
         int index2 = primaryCounter2;
         Integer intVal4 = intVal;
         int index3 = currentCounter2;
         String text11 = text6;
         String text12 = activeLabel5;
         NebulaChatLogger.logText(
            text5,
            label3
               + " took the "
               + text12
               + " "
               + text11
               + " after click "
               + index3
               + ": "
               + intVal4
               + " of it left of "
               + index2
               + ", reputation "
               + intVal3
               + " -> "
               + count3
         );
         if (!this.getQuestNpc().isEnabled()) {
            CrimsonFactionProgressStore.INSTANCE.logText(null);
         }

         return this.resolveStepResultCached();
      } else if (!CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
         return TaskStepResult.Running.INSTANCE;
      } else {
         String text13 = "Faction NPC";
         String text14 = KotlinStdlib.durationToString(this.cooldownTimer.getBaseDuration());
         int currentCounter4 = this.currentCounter;
         Integer intVal5;
         if (this.activeLabel != null) {
            String activeLabel7 = this.activeLabel;
            int currentCounter5 = this.currentCounter;
            String text15 = text14;
            String text16 = "Faction NPC";
            Integer intVal6 = SkyBlockMenuHelper.INSTANCE.findCountAlt(activeLabel7);
            text13 = text16;
            text14 = text15;
            currentCounter4 = currentCounter5;
            intVal5 = intVal6;
         } else {
            intVal5 = null;
         }

         String activeLabel8 = this.activeLabel;
         Integer count4 = FactionQuestTracker.INSTANCE.getCount();
         String text17 = activeLabel8;
         Integer intVal7 = intVal5;
         int index4 = currentCounter4;
         String text18 = text14;
         NebulaChatLogger.logText(text13, "Nothing " + text18 + " after click " + index4 + ": " + intVal7 + " of the " + text17 + ", reputation " + count4);
         if (this.currentCounter < 3) {
            this.updateNpcVisitDirect();
            return TaskStepResult.Running.INSTANCE;
         } else {
            NebulaChatLogger.logText("Faction NPC", this.getQuestNpc().getLabel() + " wouldn't take the " + this.activeLabel);
            NebulaChatLogger.processTextPrimary(
               "Faction NPC",
               this.getQuestNpc().getLabel()
                  + " wouldn't take the "
                  + this.activeLabel
                  + ", asking again in "
                  + KotlinStdlib.durationToString(FactionNpcQuestTask.defaults.getDURATION())
            );
            this.lastTimestamp = FactionNpcQuestTask.defaults.getDURATION();
            return this.resolveStepResultCached();
         }
      }
   }

   private TaskStepResult resolveStepResultCached() {
      HotbarSlotStack.INSTANCE.applyText("faction-gift");
      if (this.itemStack == null) {
         return TaskStepResult.Done.INSTANCE;
      } else {
         String str;
         label24: {
            this.handleFactionNpc(FactionNpcVisitTask.VisitPhase.RESTORE);
            if (this.itemStack != null) {
               Component hoverName = this.itemStack.getHoverName();
               if (hoverName != null) {
                  str = hoverName.getString();
                  if (str != null) {
                     str = NebulaRuntime.parseTextSecondary(str);
                     break label24;
                  }
               }
            }

            str = null;
         }

         NebulaChatLogger.logText("Faction NPC", "Putting " + str + " back in hotbar slot " + (this.counter + 1));
         InventoryTaskManager.invokeWithDefaults(
            InventoryTaskManager.INSTANCE,
            new InventoryTaskManager.Contract.ActionEntry(((kotlin.jvm.functions.Function1) (_a0) -> FactionNpcVisitTask.canFactionNpcVisitTaskNow((FactionNpcVisitTask)(this), ((ItemStack) _a0)))),
            this.counter,
            0,
            false,
            ((kotlin.jvm.functions.Function1) boolVal -> FactionNpcVisitTask.handleFactionNpcAlt(this, ((java.lang.Boolean) boolVal).booleanValue())),
            12,
            null
         );
         return TaskStepResult.Running.INSTANCE;
      }
   }

   private boolean isItemStack(ItemStack stack) {
      return !stack.isEmpty() && StringsKt.equals(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()), this.activeLabel, true);
   }

   private boolean isItemStackNow(ItemStack stack) {
      if (this.itemStack == null) {
         return false;
      } else {
         ItemStack itemStack2 = this.itemStack;
         String str = SkyBlockItemUtils.resolveTextSecondary(itemStack2);
         return str.length() > 0 ? Objects.equals(SkyBlockItemUtils.resolveTextSecondary(stack), str) : ItemStack.isSameItemSameComponents(stack, itemStack2);
      }
   }

   private void updateNpcVisitFast() {
      if (this.itemStack != null) {
         ItemStack itemStack2 = this.itemStack;
         this.itemStack = null;
         String str = NebulaRuntime.parseTextSecondary(itemStack2.getHoverName().getString());
         int idx = this.counter + 1;
         String activeLabel2 = this.activeLabel;
         String text = str;
         NebulaChatLogger.processTextPrimary("Faction NPC", "Your " + text + " made room for the " + activeLabel2 + ", it's in your inventory, not in hotbar slot " + idx);
      }
   }

   @Override
   public void onChatReceived(String str, Component component) {
      if (this.activeLabel == null) {
         String text;
         FactionNpcVisitTask factionNpcVisitTask;
         label57: {
            factionNpcVisitTask = this;
            MatchResult match = KotlinStringUtils.regexFind(NPC_DIALOGUE_REGEX, str);
            if (match != null) {
               List groups = match.getGroupValues();
               if (groups != null) {
                  text = (String)groups.get(1);
                  if (text != null) {
                     String text2 = text;
                     NebulaChatLogger.logText("Faction NPC", "Pablo's line names a " + text2);
                     factionNpcVisitTask = this;
                     text = text2;
                     break label57;
                  }
               }
            }

            text = null;
         }

         factionNpcVisitTask.activeLabel = text;
      }

      String text3 = (String)ENTRIES_BY_KEY.get(this.getQuestNpc());
      if (text3 != null
         && (this.visitPhase == FactionNpcVisitTask.VisitPhase.ASK || this.visitPhase == FactionNpcVisitTask.VisitPhase.GIVE)
         && str.startsWith("[NPC] " + this.getQuestNpc().getLabel() + ":")
         && str.contains(text3)) {
         this.primaryActive = true;
      }

      if (this.visitPhase == FactionNpcVisitTask.VisitPhase.GIVE
         && this.currentActive
         && str.startsWith("[NPC] " + this.getQuestNpc().getLabel() + ":")) {
         NebulaChatLogger.logText(
            "Faction NPC",
            this.getQuestNpc().getLabel()
               + " is talking, waiting "
               + KotlinStdlib.durationToString(NpcDialogueWaiter.INSTANCE.getTIMEOUT_DURATION())
               + " more for the hand-in to show"
         );
         this.cooldownTimer.setBaseDuration(NpcDialogueWaiter.INSTANCE.getTIMEOUT_DURATION());
         this.cooldownTimer.reset();
      }
   }

   @Override
   public void cleanup() {
      this.npcInteractionHelper.resetState();
      if (this.factionItemBuyer != null) {
         this.factionItemBuyer.updateItemBuyer();
      }

      HotbarSlotStack.INSTANCE.applyText("faction-gift");
      this.updateNpcVisitFast();
   }




   public static final Unit handleWorked(FactionNpcVisitTask factionNpcVisitTask, boolean flag) {
      int idx = factionNpcVisitTask.counter + 1;
      String str = flag ? "worked" : "failed";
      int activeCounter2 = factionNpcVisitTask.activeCounter;
      String text = str;
      int index = idx;
      String activeLabel2 = factionNpcVisitTask.activeLabel;
      NebulaChatLogger.logText("Faction NPC", "The move of the " + activeLabel2 + " to hotbar slot " + index + " " + text + ", try " + activeCounter2 + " of 3");
      if (flag) {
         factionNpcVisitTask.handleNpcVisit(factionNpcVisitTask.counter);
      } else if (factionNpcVisitTask.activeCounter < 3) {
         factionNpcVisitTask.itemStack = null;
         factionNpcVisitTask.active = true;
         factionNpcVisitTask.activeCooldownTimer.reset();
      } else {
         factionNpcVisitTask.itemStack = null;
         factionNpcVisitTask.couldnTMoveThe = "Couldn't move the " + factionNpcVisitTask.activeLabel + " to the hotbar";
      }

      return Unit.INSTANCE;
   }

   public static final Unit handleFactionNpc(int idx, FactionNpcVisitTask factionNpcVisitTask) {
      NebulaChatLogger.logText("Faction NPC", "Holding hotbar slot " + (idx + 1));
      factionNpcVisitTask.updateNpcVisitDirect();
      return Unit.INSTANCE;
   }

   public static final Unit handleFactionNpcAlt(FactionNpcVisitTask factionNpcVisitTask, boolean flag) {
      NebulaChatLogger.logText("Faction NPC", "Putting it back " + (flag ? "worked" : "failed"));
      if (flag) {
         factionNpcVisitTask.itemStack = null;
      } else {
         factionNpcVisitTask.updateNpcVisitFast();
      }

      return Unit.INSTANCE;
   }

   public static final boolean canFactionNpcVisitTask(FactionNpcVisitTask factionNpcVisitTask, ItemStack stack) {
      return factionNpcVisitTask.isItemStack(stack);
   }

   public static final boolean canFactionNpcVisitTaskNow(FactionNpcVisitTask factionNpcVisitTask, ItemStack stack) {
      return factionNpcVisitTask.isItemStackNow(stack);
   }

   static {
      Pair[] pairs = new Pair[]{
         TuplesKt.to(CrimsonFetchNpc.PABLO, "I can sense a great deal of virtue in you."), TuplesKt.to(CrimsonFetchNpc.AVORIUS, "My thirst is quenched!")
      };
      ENTRIES_BY_KEY = MapsKt.mapOf(pairs);
   }


   public static enum VisitPhase {
      LOOK,
      ASK,
      GET,
      HOLD,
      GIVE,
      RESTORE;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   


}
