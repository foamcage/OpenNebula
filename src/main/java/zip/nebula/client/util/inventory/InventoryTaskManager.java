package zip.nebula.client.util.inventory;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class InventoryTaskManager extends SubTaskBase {
   public static final InventoryTaskManager INSTANCE = new InventoryTaskManager();
   public static final ArrayDeque pendingQueue = new ArrayDeque();
   public static InventoryTaskManager.Settings nestedState;
   public static InventoryTaskManager.Mode primaryNestedState = InventoryTaskManager.Mode.Idle;
   public static final CooldownTimer timeoutDuration = new CooldownTimer(
      InventoryTaskManager.InventoryTimings.getTIMEOUT_DURATION(), DurationKt.toDuration(0, DurationUnit.MILLISECONDS), InventoryTaskManager.InventoryTimings.getTIMEOUT_DURATION(), null
   );
   public static final CooldownTimer primaryTimeoutDuration = new CooldownTimer(
      InventoryTaskManager.InventoryTimings.getPRIMARY_TIMEOUT_DURATION(), DurationKt.toDuration(0, DurationUnit.MILLISECONDS), InventoryTaskManager.InventoryTimings.getPRIMARY_TIMEOUT_DURATION(), null
   );
   public static final CooldownTimer secondaryTimeoutDuration = new CooldownTimer(DurationKt.toDuration(7, DurationUnit.SECONDS));
   public static final CooldownTimer cooldownTimer = new CooldownTimer(InventoryTaskManager.InventoryTimings.getSECONDARY_TIMEOUT_DURATION());
   public static boolean enabled;
   public static int count = -1;
   public static int primaryCount = -1;

   private CooldownTimer resolveCooldownTimer() {
      return ((nestedState != null) && (nestedState.isQuick())) ? primaryTimeoutDuration : timeoutDuration;
   }

   // $VF: Extended synchronized range to monitorexit
   @Override
   public void stopTask() {
      Function1 callback = nestedState != null ? nestedState.getCallback() : null;
      ArrayDeque arrayDeque = pendingQueue;
      List list;
      synchronized (arrayDeque) {
         List list2 = CollectionsKt.toList(pendingQueue);
         pendingQueue.clear();
         list = list2;
      }

      List list3 = list;
      nestedState = null;
      primaryNestedState = InventoryTaskManager.Mode.Idle;
      count = -1;
      primaryCount = -1;
      if (enabled) {
         if (MinecraftAccessor.getInstance().gui.screen() instanceof InventoryScreen) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               player.closeContainer();
            }
         }

         enabled = false;
      }

      this.setRunning(false);
      if (callback != null) {
         callback.invoke(false);
      }

      Iterable iterable = list3;

      for (Object item : iterable) {
         InventoryTaskManager.Settings settings = (InventoryTaskManager.Settings)item;
         Function1 callback2 = settings.getCallback();
         if (callback2 != null) {
            callback2.invoke(false);
         }
      }

      super.stopTask();
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.processUnit((Unit)obj, (InventoryTaskManager.Settings)obj2);
   }

   private void processTarget() {
      this.resolveCooldownTimer()
         .setBaseDuration(
            ((nestedState != null) && (nestedState.isQuick())) ? InventoryTaskManager.InventoryTimings.getPRIMARY_TIMEOUT_DURATION() : InventoryTaskManager.InventoryTimings.getTIMEOUT_DURATION()
         );
      this.resolveCooldownTimer().reset();
   }

   // $VF: Extended synchronized range to monitorexit
   private void resetEnabled(boolean flag) {
      Function1 callback = nestedState != null ? nestedState.getCallback() : null;
      nestedState = null;
      primaryNestedState = InventoryTaskManager.Mode.Idle;
      count = -1;
      primaryCount = -1;
      if (callback != null) {
         callback.invoke(flag);
      }

      ArrayDeque arrayDeque = pendingQueue;
      boolean matched;
      synchronized (arrayDeque) {
         boolean matched2 = false;
         matched2 = pendingQueue.isEmpty();
         matched = matched2;
      }

      if (matched) {
         if (enabled) {
            if (MinecraftAccessor.getInstance().gui.screen() instanceof InventoryScreen) {
               LocalPlayer player = MinecraftAccessor.getPlayer();
               if (player != null) {
                  player.closeContainer();
               }
            }

            enabled = false;
         }

         this.setRunning(false);
      } else {
         this.resolveCooldownTimer().setBaseDuration(DurationKt.toDuration(0, DurationUnit.MILLISECONDS));
         this.resolveCooldownTimer().reset();
      }
   }

   private int resolveCount(LocalPlayer player, InventoryTaskManager.Settings settings, int idx) {
      AbstractContainerMenu containerMenu = player.containerMenu;

      for (int i = 9; i < 45; i++) {
         if (i != idx) {
            Slot orNull = (Slot)CollectionsKt.getOrNull(containerMenu.slots, i);
            if (orNull != null) {
               ItemStack itemStack = orNull.getItem();
               if (itemStack != null) {
                  ItemStack stack = itemStack;
                  if (stack.getCount() >= settings.getMinStack() && settings.getMatcher().matchesStack(stack)) {
                     return i;
                  }
               }
            }
         }
      }

      return -1;
   }

   private void processPlayer(LocalPlayer player) {
      if (this.isInventoryClosed(player)) {
         SkyBlockMenuHelper.INSTANCE.updateCount(count, nestedState.getHotbarSlot(), ContainerInput.SWAP);
         primaryNestedState = InventoryTaskManager.Mode.CloseInventory;
         cooldownTimer.reset();
         this.processTarget();
      }
   }

   // $VF: Extended synchronized range to monitorexit
   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (this.isRunning()) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null && MinecraftAccessor.getInstance().gameMode != null) {
            if (nestedState == null) {
               ArrayDeque arrayDeque = pendingQueue;
               InventoryTaskManager.Settings settings;
               synchronized (arrayDeque) {
                  InventoryTaskManager.Settings settings2 = (InventoryTaskManager.Settings)pendingQueue.removeFirstOrNull();
                  settings = settings2;
               }

               if (settings == null) {
                  this.setRunning(false);
                  return;
               }

               nestedState = settings;
               primaryNestedState = InventoryTaskManager.Mode.OpenInventory;
               this.resolveCooldownTimer().setBaseDuration(DurationKt.toDuration(0, DurationUnit.MILLISECONDS));
               this.resolveCooldownTimer().reset();
               secondaryTimeoutDuration.reset();
            }

            if (CooldownTimer.hasElapsedWithDefaults(secondaryTimeoutDuration, false, 1, null)) {
               this.logInventoryManager("Operation timed out");
            } else if (CooldownTimer.hasElapsedWithDefaults(this.resolveCooldownTimer(), false, 1, null)) {
               switch (primaryNestedState) {
                  case Idle:
                     break;
                  case OpenInventory:
                     this.processPlayerSecondary(player);
                     break;
                  case SwapIntoHotbar:
                     this.processPlayer(player);
                     break;
                  case CloseInventory:
                     this.processPlayerPrimary(player);
                     break;
                  default:
                     throw new NoWhenBranchMatchedException();
               }
            }
         } else {
            this.stopTask();
         }
      }
   }

   public final void processTarget(InventoryTaskManager.Contract contract, int idx, int index, boolean flag, Function1 callback) {
      if (!(0 <= idx) || (idx >= 9)) {
         if (callback != null) {
            callback.invoke(false);
         }
      } else {
         this.processUnit(Unit.INSTANCE, new InventoryTaskManager.Settings(contract, idx, RangesKt.coerceAtLeast(index, 1), callback, flag));
      }
   }

   // $VF: Extended synchronized range to monitorexit
   private void processPlayerPrimary(LocalPlayer player) {
      InventoryTaskManager.Settings settings = nestedState;
      ArrayDeque arrayDeque = pendingQueue;
      boolean flag;
      synchronized (arrayDeque) {
         boolean matched = false;
         matched = !pendingQueue.isEmpty();
         flag = matched;
      }

      boolean matched2 = flag;
      if (enabled && !matched2) {
         LocalPlayer player2 = MinecraftAccessor.getPlayer();
         if (player2 != null) {
            player2.closeContainer();
         }

         enabled = false;
      }

      if (settings.getMatcher().matchesStack(player.getInventory().getItem(settings.getHotbarSlot()))) {
         this.resetEnabled(true);
      } else if (CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)) {
         this.logInventoryManager("The item didn't reach hotbar slot " + (settings.getHotbarSlot() + 1));
      }
   }

   public static void invokeWithDefaults(
      InventoryTaskManager inventoryTaskManager, InventoryTaskManager.Contract contract, int idx, int index, boolean flag, Function1 callback, int offset, Object obj
   ) {
      if ((offset & 4) != 0) {
         index = 1;
      }

      if ((offset & 8) != 0) {
         flag = false;
      }

      if ((offset & 16) != 0) {
         callback = null;
      }

      inventoryTaskManager.processTarget(contract, idx, index, flag, callback);
   }

   private void logInventoryManager(String str) {
      NebulaChatLogger.processTextSecondary("Inventory Manager", str);
      this.resetEnabled(false);
   }

   private void processPlayerSecondary(LocalPlayer player) {
      InventoryTaskManager.Settings settings = nestedState;
      primaryCount = 36 + settings.getHotbarSlot();
      ItemStack itemStack = player.getInventory().getItem(settings.getHotbarSlot());
      if (settings.getMatcher().matchesStack(itemStack) && itemStack.getCount() >= settings.getMinStack()) {
         this.resetEnabled(true);
      } else if (SkyBlockMenuHelper.INSTANCE.canHandleCount(settings.getHotbarSlot())) {
         this.logInventoryManager("Hotbar slot " + (settings.getHotbarSlot() + 1) + " holds the SkyBlock Menu, which can't be moved");
      } else if (MinecraftAccessor.getInstance().gui.screen() != null && !(MinecraftAccessor.getInstance().gui.screen() instanceof InventoryScreen)) {
         this.logInventoryManager("Another screen is open");
      } else if (!(MinecraftAccessor.getInstance().gui.screen() instanceof InventoryScreen)) {
         InputController.INSTANCE.clickKey(MinecraftAccessor.getInstance().options.keyInventory);
         this.resolveCooldownTimer().reset();
      } else if (!(player.containerMenu instanceof InventoryMenu)) {
         this.logInventoryManager("Unexpected screen handler");
      } else {
         enabled = true;
         count = this.resolveCount(player, settings, primaryCount);
         if (count == -1) {
            this.logInventoryManager("Item not found in inventory");
         } else {
            primaryNestedState = InventoryTaskManager.Mode.SwapIntoHotbar;
            this.processTarget();
         }
      }
   }

   private boolean isInventoryClosed(LocalPlayer player) {
      if (!(player.containerMenu instanceof InventoryMenu)) {
         this.logInventoryManager("Inventory closed mid-operation");
         return false;
      } else {
         return true;
      }
   }

   // $VF: Extended synchronized range to monitorexit
   public void processUnit(Unit unit, InventoryTaskManager.Settings settings) {
      ArrayDeque arrayDeque = pendingQueue;
      synchronized (arrayDeque) {
         pendingQueue.addLast(settings);
         INSTANCE.setRunning(true);
      }
   }

   

   public static enum Mode {
      Idle,
      OpenInventory,
      SwapIntoHotbar,
      CloseInventory;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public interface Contract {
      boolean matchesStack(ItemStack stack);

      public static final class ActionEntry implements InventoryTaskManager.Contract {
         public final Function1 transformCallback;

         public ActionEntry(Function1 transformCallback2) {
            this.transformCallback = transformCallback2;
         }

         @Override
         public boolean matchesStack(ItemStack stack) {
            return !stack.isEmpty() && (Boolean)this.transformCallback.invoke(stack);
         }
      }

      public static final class ById implements InventoryTaskManager.Contract {
         public final List ids;

         public ById(List ids2) {
            this.ids = ids2;
         }

         public ById(String... strs) {
            this(ArraysKt.toList(strs));
         }

         @Override
         public boolean matchesStack(ItemStack stack) {
            return !stack.isEmpty() && NebulaRuntime.isCharSequenceAlt(SkyBlockItemUtils.resolveText(stack), this.ids, true);
         }

         @Override
         public String toString() {
            return "ById(ids=" + this.ids + ")";
         }

         @Override
         public int hashCode() {
            return this.ids.hashCode();
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof InventoryTaskManager.Contract.ById)) {
               return false;
            } else {
               InventoryTaskManager.Contract.ById byId = (InventoryTaskManager.Contract.ById)other;
               return Objects.equals(this.ids, byId.ids);
            }
         }
      }

      public static final class ByName implements InventoryTaskManager.Contract {
         public final List names;

         public ByName(List names2) {
            this.names = names2;
         }

         public ByName(String... strs) {
            this(ArraysKt.toList(strs));
         }

         @Override
         public boolean matchesStack(ItemStack stack) {
            return !stack.isEmpty() && NebulaRuntime.isCharSequenceAlt(stack.getHoverName().getString(), this.names, true);
         }

         @Override
         public String toString() {
            return "ByName(names=" + this.names + ")";
         }

         @Override
         public int hashCode() {
            return this.names.hashCode();
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof InventoryTaskManager.Contract.ByName)) {
               return false;
            } else {
               InventoryTaskManager.Contract.ByName byName = (InventoryTaskManager.Contract.ByName)other;
               return Objects.equals(this.names, byName.names);
            }
         }
      }
   }

   public static final class Settings {
      public final InventoryTaskManager.Contract matcher;
      public final int hotbarSlot;
      public final int minStack;
      public final Function1 callback;
      public final boolean quick;

      public final int getHotbarSlot() {
         return this.hotbarSlot;
      }

      public final Function1 getCallback() {
         return this.callback;
      }

      public Settings(InventoryTaskManager.Contract matcher2, int hotbarSlot2, int minStack2, Function1 callback2, boolean quick2) {
         this.matcher = matcher2;
         this.hotbarSlot = hotbarSlot2;
         this.minStack = minStack2;
         this.callback = callback2;
         this.quick = quick2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof InventoryTaskManager.Settings)) {
            return false;
         } else {
            InventoryTaskManager.Settings settings = (InventoryTaskManager.Settings)other;
            if (!Objects.equals(this.matcher, settings.matcher)) {
               return false;
            } else if (this.hotbarSlot != settings.hotbarSlot) {
               return false;
            } else if (this.minStack != settings.minStack) {
               return false;
            } else {
               return (Objects.equals(this.callback, settings.callback)) && (this.quick == settings.quick);
            }
         }
      }

      @Override
      public String toString() {
         boolean quick2 = this.quick;
         Function1 callback2 = this.callback;
         int minStack2 = this.minStack;
         int hotbarSlot2 = this.hotbarSlot;
         InventoryTaskManager.Contract matcher2 = this.matcher;
         return "Settings(matcher=" + matcher2 + ", hotbarSlot=" + hotbarSlot2 + ", minStack=" + minStack2 + ", callback=" + callback2 + ", quick=" + quick2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.matcher.hashCode();
         idx = idx * 31 + Integer.hashCode(this.hotbarSlot);
         idx = idx * 31 + Integer.hashCode(this.minStack);
         idx = idx * 31 + (this.callback == null ? 0 : this.callback.hashCode());
         return idx * 31 + Boolean.hashCode(this.quick);
      }

      public final int getMinStack() {
         return this.minStack;
      }

      public final boolean isQuick() {
         return this.quick;
      }

      public final InventoryTaskManager.Contract getMatcher() {
         return this.matcher;
      }
   }

   public final static class InventoryTimings {
      public static final long TIMEOUT_DURATION = DurationKt.toDuration(150, DurationUnit.MILLISECONDS);
      public static final long PRIMARY_TIMEOUT_DURATION = DurationKt.toDuration(50, DurationUnit.MILLISECONDS);
      public static final long SECONDARY_TIMEOUT_DURATION = DurationKt.toDuration(500, DurationUnit.MILLISECONDS);

      public static final long getPRIMARY_TIMEOUT_DURATION() {
         return PRIMARY_TIMEOUT_DURATION;
      }

      public static final long getTIMEOUT_DURATION() {
         return TIMEOUT_DURATION;
      }

      public static final long getSECONDARY_TIMEOUT_DURATION() {
         return SECONDARY_TIMEOUT_DURATION;
      }
   }
}
