package zip.nebula.client.feature.combat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.ranges.IntRange;
import kotlin.sequences.Sequence;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeAlertEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.ChatEvents.TabListUpdateEvent;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarFailureReason;
import zip.nebula.client.feature.economy.bazaar.BazaarOrderSide;
import zip.nebula.client.feature.economy.bazaar.BazaarSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarTarget;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.network.http.BazaarPriceService;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.combat.core.LushlilacItemType;
public final class LushlilacBuffTask extends SubTaskBase {
   public static final LushlilacBuffTask INSTANCE = new LushlilacBuffTask();
   public static final List ITEMS = CollectionsKt.listOf(BazaarAutomationManager.INSTANCE);
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(10, DurationUnit.MINUTES);
   public static final long INTERVAL_DURATION = DurationKt.toDuration(1, DurationUnit.HOURS);
   public static final long ALT_TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);
   public static final Regex ACTIVE_EFFECTS_PATTERN = new Regex("(?:\\(\\d+/\\d+\\) )?Active Effects");
   public static final Regex REMAINING_PATTERN = new Regex("Remaining: ([\\d:]+)");
   public static final Regex YDHMS_PATTERN = new Regex("(.+?): *((?:\\d+[ydhms] *)+)");
   public static final Regex MATCH_PATTERN = new Regex("You can now charm monster Shards for ((?:\\d+[ydhms] *)+)");
   public static final Regex ALT_YDHMS_PATTERN = new Regex("(\\d+)([ydhms])");
   public static LushlilacItemType lushlilacItemType = LushlilacItemType.LUSHLILAC;
   public static LushlilacBuffTask.StateSnapshot entry;
   public static Instant instant;
   public static Instant secondaryInstant = Instant.Companion.getDISTANT_PAST();
   public static boolean active;
   public static int count;
   public static boolean secondaryActive;
   public static boolean altActive;
   public static int secondaryCount = -1;
   public static ItemStack itemStack;
   public static final CooldownTimer SECONDARY_TIMEOUT_DURATION = new CooldownTimer(
      DurationKt.toDuration(300, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(200, DurationUnit.MILLISECONDS),
      null
   );
   public static final CooldownTimer cooldownTimer = new CooldownTimer(KotlinStdlib.durationZero());
   public static LushlilacBuffTask.Direction secondaryEntry = LushlilacBuffTask.Direction.SUPPLY;

   private final boolean needsLushlilacRefresh() {
      List lines = this.resolveItems();
      if (lines == null) {
         return false;
      }
      long maxDuration = Long.MIN_VALUE;
      boolean found = false;
      for (Object item : lines) {
         String line = StringsKt.trim((String) item).toString();
         MatchResult match = YDHMS_PATTERN.matchEntire(line);
         if (match == null) {
            continue;
         }
         String name = (String) match.getGroupValues().get(1);
         boolean matchedSalt = false;
         for (Object entryObj : LushlilacItemType.getEntries()) {
            if (Objects.equals(((LushlilacItemType) entryObj).getText(), name)) {
               matchedSalt = true;
               break;
            }
         }
         if (!matchedSalt) {
            continue;
         }
         long dur = this.extractTimestamp((String) match.getGroupValues().get(2));
         if (!found || KotlinStdlib.durationCompare(dur, maxDuration) > 0) {
            maxDuration = dur;
            found = true;
         }
      }
      instant = found ? KotlinStdlib.instantPlus(System.INSTANCE.now(), maxDuration) : Instant.Companion.getDISTANT_PAST();
      return true;
   }

   private long resolveInstant() {
      Instant instant2 = instant;
      if (instant == null) {
         instant2 = Instant.Companion.getDISTANT_PAST();
      }

      return KotlinStdlib.instantMinus(instant2, System.INSTANCE.now());
   }

   private long resolveTimestamp(String str) {
      CharSequence text = str;
      String[] strs = new String[]{":"};
      Iterable iterable = KotlinStdlib.splitStrings(text, strs, false, 0, 6);
      long val = 0L;
      long val2 = val;

      for (Object item : iterable) {
         String text2 = (String)item;
         val2 = val2 * (long)60 + Long.parseLong(text2);
      }

      return DurationKt.toDuration(val2, DurationUnit.SECONDS);
   }

   public static final Unit resolveText(String str, BazaarFailureReason bazaarFailureReason) {
      if (INSTANCE.isRunning()) {
         INSTANCE.updateAutoSaltAlt(
            bazaarFailureReason == BazaarFailureReason.INSUFFICIENT_COINS ? "Not enough coins to buy a " + str : "Couldn't buy a " + str + " (" + bazaarFailureReason + ")"
         );
      }

      return Unit.INSTANCE;
   }

   private void updateBuffTask() {
      Inventory inventory = MinecraftAccessor.getPlayer().getInventory();
      Iterable intRange = new IntRange(0, 7);
      Iterator it = intRange.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            int idx = ((Number)item).intValue();
            if (!inventory.getItem(idx).isEmpty()) {
               continue;
            }

            obj = item;
            break;
         }

      int index;
      if (obj != null) {
         index = ((Number)(obj)).intValue();
      } else {
         Integer selectedSlot = inventory.getSelectedSlot();
         int index2 = selectedSlot.intValue();
         Integer intVal = !SkyBlockMenuHelper.INSTANCE.canHandleCount(index2) ? selectedSlot : null;
         index = intVal != null ? intVal : 7;
      }

      secondaryCount = index;
      ItemStack itemStack2 = inventory.getItem(secondaryCount);
      ItemStack stack2 = !itemStack2.isEmpty() ? itemStack2 : null;
      itemStack = stack2 != null ? stack2.copy() : null;
      this.updateAutoSalt(LushlilacBuffTask.Direction.MOVE);
      InventoryTaskManager.invokeWithDefaults(
         InventoryTaskManager.INSTANCE,
         new InventoryTaskManager.Contract.ActionEntry(((kotlin.jvm.functions.Function1) stack -> LushlilacBuffTask.shouldLushlilacItem((ItemStack) stack))),
         secondaryCount,
         0,
         false,
         ((kotlin.jvm.functions.Function1) boolVal -> LushlilacBuffTask.resolveEnabledSecondary(((java.lang.Boolean) boolVal).booleanValue())),
         12,
         null
      );
   }

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         this.setRunning(false);
         entry = null;
         HotbarSlotStack.INSTANCE.applyText("salt");
         SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
         super.stopTask();
      }
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.executeLushlilacPurchase((LushlilacItemType) obj, (LushlilacBuffTask.StateSnapshot) obj2);
   }

   @Override
   public List getActiveListeners() {
      return ITEMS;
   }

   private void updateEntry() {
      Runnable task = entry != null ? entry.getTask() : null;
      this.stopTask();
      if (task != null) {
         task.run();
      }
   }

   private static final CharSequence resolveText(String str) {
      return NebulaRuntime.parseTextSecondary(str);
   }

   private long extractTimestamp(String str) {
      Sequence sequence = KotlinReflectBridge.Regex_findAll$default(ALT_YDHMS_PATTERN, str, 0, 2, null);
      long val = KotlinStdlib.durationZero();
      long val2 = val;

      for (Object item : KotlinResultUtils.iterable(sequence)) {
         long val3;
         label33: {
            MatchResult match = (MatchResult)item;
            long val4 = Long.parseLong((String)match.getGroupValues().get(1));
            String text = (String)match.getGroupValues().get(2);
            switch (text.hashCode()) {
               case 100:
                  if (text.equals("d")) {
                     val3 = DurationKt.toDuration(val4, DurationUnit.DAYS);
                     break label33;
                  }
                  break;
               case 104:
                  if (text.equals("h")) {
                     val3 = DurationKt.toDuration(val4, DurationUnit.HOURS);
                     break label33;
                  }
                  break;
               case 109:
                  if (text.equals("m")) {
                     val3 = DurationKt.toDuration(val4, DurationUnit.MINUTES);
                     break label33;
                  }
                  break;
               case 121:
                  if (text.equals("y")) {
                     val3 = DurationKt.toDuration(val4 * (long)365, DurationUnit.DAYS);
                     break label33;
                  }
            }

            val3 = DurationKt.toDuration(val4, DurationUnit.SECONDS);
         }

         val2 = KotlinStdlib.durationPlus(val2, val3);
      }

      return val2;
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
      if (Objects.equals(str, "You cleared all of your active effects!")) {
         instant = null;
      } else {
         if (this.isRunning()
            && secondaryEntry == LushlilacBuffTask.Direction.CONSUME
            && str.startsWith("SALT")) {
            NebulaChatLogger.logText("Auto Salt", "Chat: " + str);
         }

         MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN, str);
         if (match != null) {
            List groups = match.getGroupValues();
            if (groups != null) {
               String text = (String)groups.get(1);
               if (text != null) {
                  String text2 = text;
                  instant = KotlinStdlib.instantPlus(System.INSTANCE.now(), this.extractTimestamp(text2));
                  NebulaChatLogger.logText(
                     "Auto Salt", "Charm Chance for " + KotlinReflectBridge.Duration_getInWholeMinutes_impl(this.resolveInstant()) + " more minutes"
                  );
                  return;
               }
            }
         }
      }
   }

   private void updateInstant() {
      if (!KotlinReflectBridge.Duration_isPositive_impl(this.resolveInstant())) {
         instant = KotlinStdlib.instantPlus(System.INSTANCE.now(), lushlilacItemType.getTimestamp());
      }

      NebulaChatLogger.logText("Auto Salt", "Consumed a " + lushlilacItemType.getText());
      this.updateSalt();
   }

   public static final boolean canHandleLushlilacBuff(LushlilacBuffTask lushlilacBuffTask, ItemStack stack) {
      return lushlilacBuffTask.shouldItemStack(stack);
   }

   private void updateAutoSalt(LushlilacBuffTask.Direction direction) {
      if (secondaryEntry != direction) {
         NebulaChatLogger.logText("Auto Salt", secondaryEntry + " -> " + direction);
      }

      secondaryEntry = direction;
      cooldownTimer.reset();
   }

   @Subscribe(
      priority = 100
   )
   public final void onFailsafeAlertEvent(FailsafeAlertEvent failsafeAlertEvent) {
      if (!failsafeAlertEvent.isCancelled() && failsafeAlertEvent.getSeverity() != FailsafeAlertEvent.Severity.Griefing) {
         this.stopIfRunning();
      }
   }

   public static final void updateBuffTaskSecondary() {
      if (INSTANCE.isRunning()) {
         INSTANCE.updateAutoSalt(LushlilacBuffTask.Direction.SUPPLY);
      }
   }

   @Subscribe
   public final void onTabListUpdateEvent(TabListUpdateEvent tabListUpdateEvent) {
      if (tabListUpdateEvent.isState()) {
         this.needsLushlilacRefresh();
      }
   }

   public void executeLushlilacPurchase(LushlilacItemType lushlilacItemType2, LushlilacBuffTask.StateSnapshot stateSnapshot) {
      lushlilacItemType = lushlilacItemType2;
      entry = stateSnapshot;
      this.setRunning(true);
      active = false;
      List lines = this.resolveItems();
      if (lines != null) {
         NebulaChatLogger.logText("Auto Salt", "Salts widget: " + KotlinStringUtils.joinToString(lines, " |"));
      } else {
         NebulaChatLogger.logText("Auto Salt", "No Salts widget in the tab list");
      }
      if (itemStack != null) {
         this.updateAutoSalt(LushlilacBuffTask.Direction.RESTORE);
      } else if (this.needsLushlilacRefresh()) {
         this.updateAutoSalt(LushlilacBuffTask.Direction.SUPPLY);
      } else {
         this.updateAutoSalt(LushlilacBuffTask.Direction.OPEN_EFFECTS);
      }
   }

   private void updateSecondaryCount() {
      if (this.shouldItemStack(MinecraftAccessor.getPlayer().getInventory().getItem(secondaryCount))) {
         itemStack = null;
         this.updateEntry();
      } else {
         if (KotlinStdlib.durationCompare(cooldownTimer.getElapsedDuration(), ALT_TIMEOUT_DURATION) > 0) {
            this.updateCouldnPut();
         }
      }
   }

   private void updateCount(int idx) {
      this.updateAutoSalt(LushlilacBuffTask.Direction.CONSUME);
      count = SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, lushlilacItemType.getSecondaryText(), false, 2, null);
      secondaryActive = false;
      altActive = false;
      HotbarSlotStack.INSTANCE.processCount(idx, "salt", ((kotlin.jvm.functions.Function0) LushlilacBuffTask::resolveSecondaryActive));
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (this.isRunning()) {
         switch (secondaryEntry) {
            case OPEN_EFFECTS:
               if (KotlinStdlib.durationCompare(cooldownTimer.getElapsedDuration(), ALT_TIMEOUT_DURATION) > 0) {
                  this.updateAutoSaltAlt("/effects didn't open");
               }
               break;
            case READ_EFFECTS:
               if (CooldownTimer.hasElapsedWithDefaults(SECONDARY_TIMEOUT_DURATION, false, 1, null)) {
                  this.consumeLushlilacBuff();
               }
               break;
            case SUPPLY:
               this.updateBuffTaskAlt();
               break;
            case CONFIRM_MOVE:
               this.updateBuffTaskFallback();
               break;
            case CONSUME:
               this.updateLushlilacItem();
               break;
            case RESTORE:
               if (!this.shouldTaskReady()) {
                  this.updateBuffTaskExtra();
               }
               break;
            case CONFIRM_RESTORE:
               this.updateSecondaryCount();
            case BUY:
            case MOVE:
            case RESTORING:
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }
   }

   private static final CharSequence resolveTextAlt(ItemStack stack) {
      return NebulaRuntime.parseTextSecondary(stack.getHoverName().getString());
   }

   private List resolveItems() {
      List strippedLines = TabListManager.INSTANCE.getStrippedLines();
      int idx = 0;
      Iterator it = strippedLines.iterator();

      int index;
      index = -1;
      while (it.hasNext()) {

         Object obj = it.next();
         String str = (String)obj;
         if (Objects.equals(StringsKt.trim(str).toString(), "Salts:")) {
            index = idx;
            break;
         }

         idx++;
      }

      int index2 = index;
      if (index2 == -1) {
         return null;
      } else {
         Iterable iterable = CollectionsKt.drop(strippedLines, index2 + 1);
         ArrayList list = new ArrayList();

         for (Object item : iterable) {
            String text = (String)item;
            if (StringsKt.isBlank(text) || !text.startsWith(" ")) {
               break;
            }

            list.add(item);
         }

         return list;
      }
   }

   public static final Unit resolveEnabled(boolean flag) {
      if (!INSTANCE.isRunning()) {
         return Unit.INSTANCE;
      } else {
         if (flag) {
            INSTANCE.updateAutoSalt(LushlilacBuffTask.Direction.CONFIRM_RESTORE);
         } else {
            INSTANCE.updateCouldnPut();
         }

         return Unit.INSTANCE;
      }
   }

   private void updateAutoSaltAlt(String str) {
      NebulaChatLogger.processTextPrimary(
         "Auto Salt", str + ", trying again in " + KotlinReflectBridge.Duration_getInWholeMinutes_impl(TIMEOUT_DURATION) + " minutes"
      );
      secondaryInstant = KotlinStdlib.instantPlus(System.INSTANCE.now(), TIMEOUT_DURATION);
      this.updateSalt();
   }

   private void updateEntry(String str) {
      Function1 callback = entry != null ? entry.getHandler() : null;
      this.stopTask();
      if (callback != null) {
         callback.invoke(str);
      }
   }

   public static final boolean shouldLushlilacItem(ItemStack stack) {
      return Objects.equals(SkyBlockItemUtils.resolveText(stack), lushlilacItemType.getSecondaryText());
   }

   public static final Unit resolveEnabledSecondary(boolean flag) {
      if (!INSTANCE.isRunning()) {
         return Unit.INSTANCE;
      } else {
         if (flag) {
            INSTANCE.updateAutoSalt(LushlilacBuffTask.Direction.CONFIRM_MOVE);
         } else {
            INSTANCE.updateAutoSaltAlt("Couldn't move the " + lushlilacItemType.getText() + " to the hotbar");
         }

         return Unit.INSTANCE;
      }
   }

   @Subscribe
   public final void onPauseChanged(MacroLifecycleEvent.PauseChanged pauseChanged) {
      if (pauseChanged.getPreviousReason() == MacroInterruptType.SALT) {
         this.stopIfRunning();
      }
   }

   @Subscribe
   public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
      if (this.isRunning() && secondaryEntry == LushlilacBuffTask.Direction.OPEN_EFFECTS && ACTIVE_EFFECTS_PATTERN.matches(inventoryOpened.getInventory().getText())) {
         this.updateAutoSalt(LushlilacBuffTask.Direction.READ_EFFECTS);
         SECONDARY_TIMEOUT_DURATION.reset();
      }
   }

private void updateLushlilacItem() {
      if (SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, lushlilacItemType.getSecondaryText(), false, 2, null) < count) {
         this.updateInstant();
      } else if (KotlinStdlib.durationCompare(cooldownTimer.getElapsedDuration(), ALT_TIMEOUT_DURATION) > 0) {
         this.updateAutoSaltAlt("The " + lushlilacItemType.getText() + " wasn't consumed");
      } else {
         if (secondaryActive && !altActive && !this.shouldTaskReady()) {
            HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
            if ((hitResult != null ? hitResult.getType() : null) != HitResult.Type.ENTITY) {
               altActive = true;
               InputController.INSTANCE.leftClick();
               return;
            }
         }
      }
   }

   public static final Unit resolveSecondaryActive() {
      if (INSTANCE.isRunning()) {
         secondaryActive = true;
      }

      return Unit.INSTANCE;
   }

   @Subscribe
   public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
      itemStack = null;
   }

   private void updateBuffTaskAlt() {
      if (!this.shouldTaskReady()) {
         if (KotlinReflectBridge.Duration_isPositive_impl(this.resolveInstant())) {
            this.updateEntry();
         } else if (SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, lushlilacItemType.getSecondaryText(), false, 2, null) == 0) {
            this.updateLushlilacItemSecondary();
         } else {
            Iterable intRange = new IntRange(0, 8);
            Iterator it = intRange.iterator();

            Object obj;
            obj = null;
            while (it.hasNext()) {
                  Object item = it.next();
                  int idx = ((Number)item).intValue();
                  if (!Objects.equals(
                     SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(idx)), lushlilacItemType.getSecondaryText()
                  )) {
                     continue;
                  }

                  obj = item;
                  break;
               }

            if (obj != null) {
               int index = ((Number)(obj)).intValue();
               this.updateCount(index);
            } else {
               this.updateBuffTask();
            }
         }
      }
   }

   private void updateLushlilacItemSecondary() {
      String text = lushlilacItemType.getText();
      if (active) {
         this.updateAutoSaltAlt("No " + text + " in the inventory after buying one");
      } else if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
         this.updateAutoSaltAlt("No salt active and no Booster Cookie to buy a " + text + " on the Bazaar");
      } else {
         BazaarPriceService.Helper helper = BazaarPriceService.INSTANCE.resolveEntry(lushlilacItemType.getSecondaryText());
         if (helper != null) {
            Double buyPrice = helper.getBuyPrice();
            double value = buyPrice.doubleValue();
            Double value2 = value > 0.0 ? buyPrice : null;
            if ((value > 0.0 ? buyPrice : null) != null) {
               double value3 = value2;
               double amount = entry.getAmount();
               if (value3 > amount) {
                  String str = NebulaRuntime.computeText(value3);
                  String text2 = NebulaRuntime.computeText(amount);
                  String text3 = str;
                  this.updateAutoSaltAlt("The " + text + " costs " + text3 + ", above the max price of " + text2);
                  return;
               }

               NebulaChatLogger.logText("Auto Salt", "Buying a " + text + " for about " + NebulaRuntime.computeText(value3));
               active = true;
               this.updateAutoSalt(LushlilacBuffTask.Direction.BUY);
               BazaarAutomationManager.INSTANCE
                  .start(
                     new BazaarTarget(text, BazaarOrderSide.BUY, 1),
                     new BazaarSettings(((Runnable) LushlilacBuffTask::updateBuffTaskSecondary), ((kotlin.jvm.functions.Function1) bazaarFailureReason -> LushlilacBuffTask.resolveText(text, (BazaarFailureReason) bazaarFailureReason)))
                  );
               return;
            }
         }

         this.updateAutoSaltAlt("No Bazaar price for the " + text + " yet");
      }
   }

   private boolean shouldTaskReady() {
      return MinecraftAccessor.getInstance().gui.screen() != null && !(MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen);
   }

   public final boolean isItemStack() {
      return !this.isRunning()
         && (
            itemStack != null
               || System.INSTANCE.now().compareTo(secondaryInstant) >= 0 && !KotlinReflectBridge.Duration_isPositive_impl(this.resolveInstant())
         );
   }

   private boolean shouldItemStack(ItemStack stack) {
      if (itemStack == null) {
         return false;
      } else {
         ItemStack stack2 = itemStack;
         String str = SkyBlockItemUtils.resolveTextSecondary(stack2);
         return str.length() > 0 ? Objects.equals(SkyBlockItemUtils.resolveTextSecondary(stack), str) : ItemStack.isSameItemSameComponents(stack, stack2);
      }
   }

   private void updateSalt() {
      if (itemStack == null) {
         this.updateEntry();
      } else {
         HotbarSlotStack.INSTANCE.applyText("salt");
         this.updateAutoSalt(LushlilacBuffTask.Direction.RESTORE);
      }
   }

   private void updateBuffTaskFallback() {
      if (!this.shouldTaskReady()) {
         if (Objects.equals(
            SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(secondaryCount)), lushlilacItemType.getSecondaryText()
         )) {
            this.updateCount(secondaryCount);
         } else {
            if (KotlinStdlib.durationCompare(cooldownTimer.getElapsedDuration(), ALT_TIMEOUT_DURATION) > 0) {
               this.updateAutoSaltAlt("The " + lushlilacItemType.getText() + " didn't show up in hotbar slot " + (secondaryCount + 1));
            }
         }
      }
   }

   private final void consumeLushlilacBuff() {
      String title = NebulaRuntime.parseTextSecondary(SkyBlockMenuHelper.INSTANCE.getText());
      List rawItems = SkyBlockMenuHelper.INSTANCE.getItems();
      List nonEmpty = new ArrayList();
      for (Object obj : rawItems) {
         ItemStack stack = (ItemStack) obj;
         if (!stack.isEmpty()) {
            nonEmpty.add(stack);
         }
      }
      NebulaChatLogger.logText(
         "Auto Salt",
         title + ": " + CollectionsKt.joinToString(nonEmpty, ", ", "", "", -1, "...", (Function1) stack -> LushlilacBuffTask.resolveTextAlt((ItemStack) stack))
      );
      ItemStack saltItem = null;
      for (Object obj : nonEmpty) {
         ItemStack stack = (ItemStack) obj;
         String hover = NebulaRuntime.parseTextSecondary(stack.getHoverName().getString());
         if (hover.contains("Lushlilac")) {
            saltItem = stack;
            break;
         }
      }
      if (saltItem != null) {
         String hover = NebulaRuntime.parseTextSecondary(saltItem.getHoverName().getString());
         Long parsedDuration = null;
         for (Object loreObj : SkyBlockItemUtils.resolveItems(saltItem)) {
            String loreLine = NebulaRuntime.parseTextSecondary((String) loreObj);
            MatchResult match = KotlinStringUtils.regexFind(REMAINING_PATTERN, loreLine);
            if (match != null) {
               parsedDuration = this.resolveTimestamp((String) match.getGroupValues().get(1));
               break;
            }
         }
         instant = parsedDuration != null
            ? KotlinStdlib.instantPlus(System.INSTANCE.now(), parsedDuration)
            : Instant.Companion.getDISTANT_PAST();
         NebulaChatLogger.logText(
            "Auto Salt",
            hover + " for " + KotlinReflectBridge.Duration_getInWholeMinutes_impl(this.resolveInstant()) + " more minutes"
         );
         SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
         this.updateAutoSalt(LushlilacBuffTask.Direction.SUPPLY);
      } else {
         Integer nextPage = SkyBlockMenuHelper.INSTANCE.resolveCountAuxiliary(new String[]{"Next Page"});
         if (nextPage != null) {
            SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, nextPage, ClickAction.PRIMARY, null, 4, null);
            this.updateAutoSalt(LushlilacBuffTask.Direction.OPEN_EFFECTS);
         } else {
            NebulaChatLogger.logText("Auto Salt", "No salt active");
            instant = Instant.Companion.getDISTANT_PAST();
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            this.updateAutoSalt(LushlilacBuffTask.Direction.SUPPLY);
         }
      }
   }

   private void updateBuffTaskExtra() {
      this.updateAutoSalt(LushlilacBuffTask.Direction.RESTORING);
      InventoryTaskManager.invokeWithDefaults(
         InventoryTaskManager.INSTANCE,
         new InventoryTaskManager.Contract.ActionEntry(((kotlin.jvm.functions.Function1) (_a0) -> LushlilacBuffTask.canHandleLushlilacBuff((LushlilacBuffTask)(this), ((ItemStack) _a0)))),
         secondaryCount,
         0,
         false,
         ((kotlin.jvm.functions.Function1) boolVal -> LushlilacBuffTask.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())),
         12,
         null
      );
   }

   private void updateCouldnPut() {
      this.updateEntry(
         "Couldn't put the " + NebulaRuntime.parseTextSecondary(itemStack.getHoverName().getString()) + " back in hotbar slot " + (secondaryCount + 1)
      );
   }


   

   public static final class StateSnapshot {
      public final double amount;
      public final Runnable task;
      public final Function1 handler;
      public static final int count;


      public final Function1 getHandler() {
         return this.handler;
      }

      public StateSnapshot(double amount2, Runnable task2, Function1 handler2) {
         this.amount = amount2;
         this.task = task2;
         this.handler = handler2;
      }

      static {

         count = 8;
      }

      public final double getAmount() {
         return this.amount;
      }


      public final Runnable getTask() {
         return this.task;
      }
   }

   public static enum Direction {
      OPEN_EFFECTS,
      READ_EFFECTS,
      SUPPLY,
      BUY,
      MOVE,
      CONFIRM_MOVE,
      CONSUME,
      RESTORE,
      RESTORING,
      CONFIRM_RESTORE;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }
}
