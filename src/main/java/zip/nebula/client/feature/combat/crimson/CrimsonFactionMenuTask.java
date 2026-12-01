package zip.nebula.client.feature.combat.crimson;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.api.TaskStepResult;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.text.StateLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public abstract class CrimsonFactionMenuTask {
   public String text;
   public final CooldownTimer cooldownTimer;
   public final CooldownTimer primaryCooldownTimer;
   public final CooldownTimer secondaryCooldownTimer;
   public final CooldownTimer alternateCooldownTimer;
   public final CooldownTimer fallbackCooldownTimer;
   public boolean enabled;
   public int count;
   public int primaryCount;
   public int secondaryCount;
   public final HashSet seenSet;
   public int alternateCount;
   public final StateLogger actionLog;
   public boolean primaryEnabled;
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(4, DurationUnit.SECONDS);
   public static final long PRIMARY_TIMEOUT_DURATION = DurationKt.toDuration(3, DurationUnit.SECONDS);
   public static final long SECONDARY_TIMEOUT_DURATION = DurationKt.toDuration(4, DurationUnit.SECONDS);

   public CrimsonFactionMenuTask(String text2) {
      this.text = text2;
      this.cooldownTimer = new CooldownTimer(TIMEOUT_DURATION);
      this.primaryCooldownTimer = new CooldownTimer(
         DurationKt.toDuration(250, DurationUnit.MILLISECONDS),
         DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
         DurationKt.toDuration(150, DurationUnit.MILLISECONDS),
         null
      );
      this.secondaryCooldownTimer = new CooldownTimer(
         DurationKt.toDuration(300, DurationUnit.MILLISECONDS),
         DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
         DurationKt.toDuration(150, DurationUnit.MILLISECONDS),
         null
      );
      this.alternateCooldownTimer = new CooldownTimer(
         DurationKt.toDuration(200, DurationUnit.MILLISECONDS),
         DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
         DurationKt.toDuration(150, DurationUnit.MILLISECONDS),
         null
      );
      this.fallbackCooldownTimer = new CooldownTimer(PRIMARY_TIMEOUT_DURATION);
      this.count = -1;
      this.primaryCount = -1;
      this.seenSet = new HashSet();
      this.actionLog = new StateLogger("Faction Dojo Kit");
   }

   public final StateLogger getActionLogger() {
      return this.actionLog;
   }

   public final void reopenCurrentMenu() {
      this.openMenuByName(this.text);
   }

   public final void openMenuByName(String text2) {
      if (!Objects.equals(text2, this.text)) {
         this.secondaryCount = 0;
      }

      this.text = text2;
      int idx = this.secondaryCount++;
      int secondaryCount2 = this.secondaryCount;
      String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
      int index = secondaryCount2;
      NebulaChatLogger.logText("Faction Dojo Kit", "Opening " + text2 + ", try " + index + " of 2, the menu up is " + textAlt);
      this.count = -1;
      this.primaryCount = -1;
      SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      this.enabled = true;
      this.primaryCooldownTimer.reset();
   }

   public final TaskStepResult tickMenuTask() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return TaskStepResult.Running.INSTANCE;
      } else {
         LocalPlayer player2 = player;
         if (this.enabled) {
            if (MinecraftAccessor.getInstance().gui.screen() == null && CooldownTimer.hasElapsedWithDefaults(this.primaryCooldownTimer, false, 1, null)) {
               this.enabled = false;
               this.cooldownTimer.reset();
               NebulaChatLogger.logText("Faction Dojo Kit", "Sending " + this.text);
               NebulaChatLogger.valueWithDefaults(this.text, false, 2, null);
               return TaskStepResult.Running.INSTANCE;
            } else {
               return TaskStepResult.Running.INSTANCE;
            }
         } else if (MinecraftAccessor.getInstance().gui.screen() == null) {
            if (this.count != -1) {
               NebulaChatLogger.logText("Faction Dojo Kit", "The menu of " + this.text + " closed");
               this.count = -1;
               this.primaryCount = -1;
               TaskStepResult taskStepResult = this.consumePendingFollowUp();
               if (taskStepResult != null) {
                  return taskStepResult;
               }

               this.cooldownTimer.reset();
            }

            if (!CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
               return TaskStepResult.Running.INSTANCE;
            } else {
               String text2 = this.text;
               String str = KotlinStdlib.durationToString(TIMEOUT_DURATION);
               int secondaryCount2 = this.secondaryCount;
               String text4 = str;
               String text5 = text2;
               NebulaChatLogger.logText("Faction Dojo Kit", "No menu for " + text5 + " after " + text4 + ", try " + secondaryCount2 + " of 2");
               if (this.secondaryCount >= 2) {
                  return this.onMenuOpenFailed();
               } else {
                  this.openMenuByName(this.text);
                  return TaskStepResult.Running.INSTANCE;
               }
            }
         } else if (player2.containerMenu.containerId != this.count) {
            this.count = player2.containerMenu.containerId;
            int count2 = this.count;
            String text3 = this.text;
            String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
            String text6 = text3;
            int idx = count2;
            NebulaChatLogger.logText("Faction Dojo Kit", "Menu " + idx + " is up for " + text6 + ": '" + textAlt + "'");
            this.primaryCount = -1;
            this.secondaryCooldownTimer.reset();
            return TaskStepResult.Running.INSTANCE;
         } else if (this.primaryCount == this.count && !CooldownTimer.hasElapsedWithDefaults(this.fallbackCooldownTimer, false, 1, null)) {
            return TaskStepResult.Running.INSTANCE;
         } else if (!CooldownTimer.hasElapsedWithDefaults(this.secondaryCooldownTimer, false, 1, null) || !CooldownTimer.hasElapsedWithDefaults(this.alternateCooldownTimer, false, 1, null)) {
            return TaskStepResult.Running.INSTANCE;
         } else if (!player2.containerMenu.getCarried().isEmpty() && !this.hasPendingFollowUp()) {
            return TaskStepResult.Running.INSTANCE;
         } else {
            String textAlt2 = SkyBlockMenuHelper.INSTANCE.getTextAlt();
            if (textAlt2 != null) {
               String text7 = NebulaRuntime.parseTextSecondary(textAlt2);
               if (text7 != null) {
                  String text8 = StringsKt.trim(text7).toString();
                  if (text8 != null) {
                     String text9 = text8;
                     List items = SkyBlockMenuHelper.INSTANCE.getItems();
                     if (items == null) {
                        return TaskStepResult.Running.INSTANCE;
                     }

                     List list = items;
                     return this.processMenuContents(text9, list);
                  }
               }
            }

            return TaskStepResult.Running.INSTANCE;
         }
      }
   }

   public boolean hasPendingFollowUp() {
      return this.primaryEnabled;
   }

   public TaskStepResult consumePendingFollowUp() {
      return null;
   }

   public TaskStepResult onMenuOpenFailed() {
      return new TaskStepResult.Failed(this.text + " didn't open");
   }

   public abstract TaskStepResult processMenuContents(String str, List list);

   public final void clickContainerSlot(int idx, boolean flag) {
      LocalPlayer player;
      String str;
      int index;
      label29: {
         player = MinecraftAccessor.getPlayer();
         index = this.count;
         Slot orNull = (Slot)CollectionsKt.getOrNull(player.containerMenu.slots, idx);
         if (orNull != null) {
            ItemStack itemStack = orNull.getItem();
            if (itemStack != null) {
               Component hoverName = itemStack.getHoverName();
               if (hoverName != null) {
                  str = hoverName.getString();
                  if (str != null) {
                     str = NebulaRuntime.parseTextSecondary(str);
                     break label29;
                  }
               }
            }
         }

         str = null;
      }

      String text2 = NebulaRuntime.parseTextSecondary(player.containerMenu.getCarried().getHoverName().getString());
      String text3 = str;
      int index2 = index;
      NebulaChatLogger.logText(
         "Faction Dojo Kit", "Clicking slot " + idx + " of menu " + index2 + " (" + text3 + "), the cursor holds " + text2 + ", it opens a menu " + flag
      );
      SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, idx, ClickAction.PRIMARY, null, 4, null);
      this.alternateCooldownTimer.reset();
      if (flag) {
         this.primaryCount = this.count;
         this.fallbackCooldownTimer.reset();
      }
   }

   public static void processCrimsonFactionMenuTask(CrimsonFactionMenuTask crimsonFactionMenuTask, int idx, boolean flag, int index, Object obj) {
      if (obj != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: click");
      } else {
         if ((index & 2) != 0) {
            flag = false;
         }

         crimsonFactionMenuTask.clickContainerSlot(idx, flag);
      }
   }

   public final TaskStepResult finishMenuTask() {
      NebulaChatLogger.logText("Faction Dojo Kit", "Done with " + this.text + ", still saved as away: " + CrimsonFactionProgressStore.INSTANCE.getStatePrimary());
      SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      return TaskStepResult.Done.INSTANCE;
   }

   public final TaskStepResult advanceOrRetryPage(int idx, int offset, int step, List list, String str) {
      int index = this.alternateCount + 1;
      HashSet seenSet2 = this.seenSet;
      int index2 = index;
      NebulaChatLogger.logText(
         "Faction Dojo Kit", "On page " + offset + " of " + step + " of " + str + ", turning to page " + idx + ", turn " + index2 + ", seen " + seenSet2
      );
      this.alternateCount++;
      if (this.alternateCount > step * 3) {
         return new TaskStepResult.Failed("Couldn't get to page " + idx + " of " + str);
      } else {
         String text2 = idx > offset ? "Next Page" : "Previous Page";
         int index3 = 0;
         Iterator it = list.iterator();

         int index4;
         index4 = -1;
         while (it.hasNext()) {

            Object obj = it.next();
            ItemStack stack = (ItemStack)obj;
            if (Objects.equals(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()), text2)) {
               index4 = index3;
               break;
            }

            index3++;
         }

         int index5 = index4;
         if (index5 < 0) {
            return new TaskStepResult.Failed("No " + text2 + " button in " + str);
         } else {
            this.clickContainerSlot(index5, true);
            return TaskStepResult.Running.INSTANCE;
         }
      }
   }

   public final TaskStepResult selectNextUnvisitedPage(int idx, int offset, List list, String str) {
      this.seenSet.add(idx);
      Iterable intRange = new IntRange(1, offset);
      Collection list2 = new ArrayList();
      int index = 0;

      for (Object item : intRange) {
         int index2 = ((Number)item).intValue();
         if (!this.seenSet.contains(index2)) {
            list2.add(item);
         }
      }

      intRange = (List)list2;
      Iterator it = intRange.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item2 = it.next();
         if (!it.hasNext()) {
            obj = (Integer)item2;
         } else {
            index = ((Number)item2).intValue();
            index = Math.abs(index - idx);

            do {
               Object item3 = it.next();
               int index3 = ((Number)item3).intValue();
               index3 = Math.abs(index3 - idx);
               if (index > index3) {
                  item2 = item3;
                  index = index3;
               }
            } while (it.hasNext());

            obj = (Integer)item2;
         }
      }

      if (obj != null) {
         int index4 = ((Number)(obj)).intValue();
         return this.advanceOrRetryPage(index4, idx, offset, list, str);
      } else {
         return null;
      }
   }

   public final TaskStepResult waitForMenuTransition(String str) {
      this.actionLog
         .log(this.text + " shows '" + str + "', waiting up to " + KotlinStdlib.durationToString(SECONDARY_TIMEOUT_DURATION) + " for its own menu");
      return KotlinStdlib.durationCompare(this.secondaryCooldownTimer.getElapsedDuration(), SECONDARY_TIMEOUT_DURATION) < 0
         ? TaskStepResult.Running.INSTANCE
         : new TaskStepResult.Failed(this.text + " opened " + str);
   }

}
