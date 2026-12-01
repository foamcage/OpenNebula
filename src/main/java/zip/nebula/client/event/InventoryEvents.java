package zip.nebula.client.event;

import java.util.List;
import java.util.Objects;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.skyblock.menu.ScreenSyncTracker;

/** Consolidated InventoryEvents family. */
public final class InventoryEvents {
    private InventoryEvents() {}

    public static abstract class InventoryEvent extends ClientEvent implements DispatchableEvent {
       public static final int COMPOSE_STABILITY;
       public static String[] guardTags;

       public static String[] getGuardTags() {
          return guardTags;
       }

       public static void setGuardTags(String[] strs) {
          guardTags = strs;
       }

       static {
          if (getGuardTags() == null) {
             setGuardTags(new String[3]);
          }

          COMPOSE_STABILITY = ClientEvent.COUNT;
       }

       public static final class InventoryUpdated extends InventoryEvent {
          public final ScreenSyncTracker.NamedEntry inventory;

          public InventoryUpdated(ScreenSyncTracker.NamedEntry inventory2) {
             this.inventory = inventory2;
          }

          @Override
          public boolean equals(Object other) {
             if (this == other) {
                return true;
             } else if (!(other instanceof InventoryEvent.InventoryUpdated)) {
                return false;
             } else {
                InventoryEvent.InventoryUpdated inventoryUpdated = (InventoryEvent.InventoryUpdated)other;
                return Objects.equals(this.inventory, inventoryUpdated.inventory);
             }
          }

          @Override
          public String toString() {
             return "InventoryUpdated(inventory=" + this.inventory + ")";
          }

          @Override
          public int hashCode() {
             return this.inventory.hashCode();
          }

          public final ScreenSyncTracker.NamedEntry getInventory() {
             return this.inventory;
          }
       }

       public static final class InventoryOpened extends InventoryEvent {
          public final ScreenSyncTracker.NamedEntry inventory;

          public final ScreenSyncTracker.NamedEntry getInventory() {
             return this.inventory;
          }

          public InventoryOpened(ScreenSyncTracker.NamedEntry inventory2) {
             this.inventory = inventory2;
          }

          @Override
          public boolean equals(Object other) {
             if (this == other) {
                return true;
             } else if (!(other instanceof InventoryEvent.InventoryOpened)) {
                return false;
             } else {
                InventoryEvent.InventoryOpened inventoryOpened = (InventoryEvent.InventoryOpened)other;
                return Objects.equals(this.inventory, inventoryOpened.inventory);
             }
          }

          @Override
          public String toString() {
             return "InventoryOpened(inventory=" + this.inventory + ")";
          }

          @Override
          public int hashCode() {
             return this.inventory.hashCode();
          }
       }

       public static final class InventoryClosed extends InventoryEvent {
          public final ScreenSyncTracker.NamedEntry oldInventory;
          public final boolean reopenSameInv;

          public final boolean isReopenSameInv() {
             return this.reopenSameInv;
          }

          public final ScreenSyncTracker.NamedEntry getOldInventory() {
             return this.oldInventory;
          }

          public InventoryClosed(ScreenSyncTracker.NamedEntry oldInventory2, boolean reopenSameInv2) {
             this.oldInventory = oldInventory2;
             this.reopenSameInv = reopenSameInv2;
          }

          @Override
          public boolean equals(Object other) {
             if (this == other) {
                return true;
             } else if (!(other instanceof InventoryEvent.InventoryClosed)) {
                return false;
             } else {
                InventoryEvent.InventoryClosed inventoryClosed = (InventoryEvent.InventoryClosed)other;
                return (Objects.equals(this.oldInventory, inventoryClosed.oldInventory)) && (this.reopenSameInv == inventoryClosed.reopenSameInv);
             }
          }

          @Override
          public String toString() {
             return "InventoryClosed(oldInventory=" + this.oldInventory + ", reopenSameInv=" + this.reopenSameInv + ")";
          }

          @Override
          public int hashCode() {
             int idx = this.oldInventory.hashCode();
             return idx * 31 + Boolean.hashCode(this.reopenSameInv);
          }
       }
    }

    public static final class ContainerClickEvent extends ClientEvent implements DispatchableEvent, CancellableEvent {
       public final CancellableDelegate cancellable = new CancellableDelegate();
       public final int containerId;
       public final int slot;
       public final int button;
       public final ContainerInput input;
       public static final int STABILITY = ClientEvent.COUNT | CancellableDelegate.COUNT;

       public final int getSlot() {
          return this.slot;
       }

       @Override
       public boolean isCancelled() {
          return this.cancellable.isCancelled();
       }

       public final int getButton() {
          return this.button;
       }

       public final ContainerInput getInput() {
          return this.input;
       }

       public ContainerClickEvent(int containerId2, int slot2, int button2, ContainerInput input2) {
          this.containerId = containerId2;
          this.slot = slot2;
          this.button = button2;
          this.input = input2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof ContainerClickEvent)) {
             return false;
          } else {
             ContainerClickEvent containerClickEvent = (ContainerClickEvent)other;
             if (this.containerId != containerClickEvent.containerId) {
                return false;
             } else if (this.slot != containerClickEvent.slot) {
                return false;
             } else {
                return !(this.button != containerClickEvent.button) && (this.input == containerClickEvent.input);
             }
          }
       }

       @Override
       public String toString() {
          ContainerInput input2 = this.input;
          int button2 = this.button;
          int slot2 = this.slot;
          int containerId2 = this.containerId;
          return "ContainerClickEvent(containerId=" + containerId2 + ", slot=" + slot2 + ", button=" + button2 + ", input=" + input2 + ")";
       }

       @Override
       public int hashCode() {
          int idx = Integer.hashCode(this.containerId);
          idx = idx * 31 + Integer.hashCode(this.slot);
          idx = idx * 31 + Integer.hashCode(this.button);
          return idx * 31 + this.input.hashCode();
       }

       @Override
       public void setCancelled(boolean flag) {
          this.cancellable.setCancelled(flag);
       }

       @Override
       public void cancel() {
          this.cancellable.cancel();
       }

       public final int getContainerId() {
          return this.containerId;
       }
    }

    public static final class ContainerKeyEvent extends ClientEvent implements DispatchableEvent, CancellableEvent {
       public final CancellableDelegate cancellable = new CancellableDelegate();
       public final AbstractContainerScreen screen;
       public final KeyEvent input;
       public static final int STABILITY = 8;

       public final AbstractContainerScreen getScreen() {
          return this.screen;
       }

       public final KeyEvent getInput() {
          return this.input;
       }

       @Override
       public boolean isCancelled() {
          return this.cancellable.isCancelled();
       }

       public ContainerKeyEvent(AbstractContainerScreen screen2, KeyEvent input2) {
          this.screen = screen2;
          this.input = input2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof ContainerKeyEvent)) {
             return false;
          } else {
             ContainerKeyEvent containerKeyEvent = (ContainerKeyEvent)other;
             return (Objects.equals(this.screen, containerKeyEvent.screen)) && (Objects.equals(this.input, containerKeyEvent.input));
          }
       }

       @Override
       public String toString() {
          return "ContainerKeyEvent(screen=" + this.screen + ", input=" + this.input + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.screen.hashCode();
          return idx * 31 + this.input.hashCode();
       }

       @Override
       public void setCancelled(boolean flag) {
          this.cancellable.setCancelled(flag);
       }

       @Override
       public void cancel() {
          this.cancellable.cancel();
       }
    }

    public static final class ContainerSlotRenderEvent extends ClientEvent implements DispatchableEvent, CancellableEvent {
       public final CancellableDelegate containerInfo = new CancellableDelegate();
       public final AbstractContainerScreen screen;
       public final Slot slot;

       @Override
       public boolean isCancelled() {
          return this.containerInfo.isCancelled();
       }

       public ContainerSlotRenderEvent(AbstractContainerScreen screen2, Slot slot2) {
          this.screen = screen2;
          this.slot = slot2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof ContainerSlotRenderEvent)) {
             return false;
          } else {
             ContainerSlotRenderEvent containerSlotRenderEvent = (ContainerSlotRenderEvent)other;
             return (Objects.equals(this.screen, containerSlotRenderEvent.screen)) && (Objects.equals(this.slot, containerSlotRenderEvent.slot));
          }
       }

       @Override
       public String toString() {
          return "ContainerSlotRenderEvent(screen=" + this.screen + ", slot=" + this.slot + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.screen.hashCode();
          return idx * 31 + this.slot.hashCode();
       }

       @Override
       public void setCancelled(boolean flag) {
          this.containerInfo.setCancelled(flag);
       }

       @Override
       public void cancel() {
          this.containerInfo.cancel();
       }

       public final Slot getSlot() {
          return this.slot;
       }
    }

    public static final class ContainerTooltipEvent extends ClientEvent implements DispatchableEvent, CancellableEvent {
       public final CancellableDelegate cancellable = new CancellableDelegate();
       public final AbstractContainerScreen screen;
       public static final int STABILITY = 8;

       @Override
       public boolean isCancelled() {
          return this.cancellable.isCancelled();
       }

       public ContainerTooltipEvent(AbstractContainerScreen screen2) {
          this.screen = screen2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof ContainerTooltipEvent)) {
             return false;
          } else {
             ContainerTooltipEvent containerTooltipEvent = (ContainerTooltipEvent)other;
             return Objects.equals(this.screen, containerTooltipEvent.screen);
          }
       }

       @Override
       public String toString() {
          return "ContainerTooltipEvent(screen=" + this.screen + ")";
       }

       @Override
       public int hashCode() {
          return this.screen.hashCode();
       }

       @Override
       public void setCancelled(boolean flag) {
          this.cancellable.setCancelled(flag);
       }

       @Override
       public void cancel() {
          this.cancellable.cancel();
       }
    }

    public static final class ItemTooltipEvent extends ClientEvent implements DispatchableEvent {
       public final ItemStack stack;
       public final List lines;
       public static final int COUNT = 8;

       public final ItemStack getStack() {
          return this.stack;
       }

       public final List getLines() {
          return this.lines;
       }

       public ItemTooltipEvent(ItemStack stack2, List lines2) {
          this.stack = stack2;
          this.lines = lines2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof ItemTooltipEvent)) {
             return false;
          } else {
             ItemTooltipEvent itemTooltipEvent = (ItemTooltipEvent)other;
             return (Objects.equals(this.stack, itemTooltipEvent.stack)) && (Objects.equals(this.lines, itemTooltipEvent.lines));
          }
       }

       @Override
       public String toString() {
          return "ItemTooltipEvent(stack=" + this.stack + ", lines=" + this.lines + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.stack.hashCode();
          return idx * 31 + this.lines.hashCode();
       }
    }

    public static final class AutoItemUseEvent extends ClientEvent implements CancellableEvent, DispatchableEvent {
       public static final AutoItemUseEvent.Companion COMPANION = new AutoItemUseEvent.Companion(null);
       public final CancellableDelegate cancellableDelegate = new CancellableDelegate();
       public final ItemStack itemStack;
       public final AutoItemUseEvent.Source source;
       public static final long DEFAULT_RETRY_DELAY = DurationKt.toDuration(1, DurationUnit.SECONDS);

       public static final long getDEFAULT_RETRY_DELAY() {
          return DEFAULT_RETRY_DELAY;
       }

       @Override
       public boolean isCancelled() {
          return this.cancellableDelegate.isCancelled();
       }

       public AutoItemUseEvent(ItemStack itemStack2, AutoItemUseEvent.Source source2) {
          this.itemStack = itemStack2;
          this.source = source2;
       }

       @Override
       public void setCancelled(boolean flag) {
          this.cancellableDelegate.setCancelled(flag);
       }

       @Override
       public void cancel() {
          this.cancellableDelegate.cancel();
       }

       public final AutoItemUseEvent.Source getSource() {
          return this.source;
       }

       public static enum Source {
          AUTO_TUBA("Auto Tuba");

          public final String displayName;
          public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

          private Source(String displayName2) {
             this.displayName = displayName2;
          }

          public final String getDisplayName() {
             return this.displayName;
          }

       }

       public static final class Companion {
          public Companion() {
          }

          public final long getDefaultRetryDelay() {
             return AutoItemUseEvent.getDEFAULT_RETRY_DELAY();
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }
}
