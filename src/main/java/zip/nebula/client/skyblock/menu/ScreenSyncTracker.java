package zip.nebula.client.skyblock.menu;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.util.player.MinecraftAccessor;
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket;
public final class ScreenSyncTracker {
   public static final ScreenSyncTracker INSTANCE = new ScreenSyncTracker();
   public static ScreenSyncTracker.NamedEntry nestedState;
   public static boolean enabled;

   public static void invokeWithDefaults(ScreenSyncTracker screenSyncTracker, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = false;
      }

      screenSyncTracker.processEnabled(flag);
   }

   @Subscribe
   public final void onPre(PacketProcessEvent.Pre pre) {
      Packet packet = pre.getPacket();
      switch ((Object) (packet)) {
         case ClientboundContainerClosePacket _ -> {
      if (nestedState != null) {
               invokeWithDefaults(this, false, 1, null);
            }
         }
         case ClientboundOpenScreenPacket _ -> {
      int containerId = ((ClientboundOpenScreenPacket)packet).getContainerId();
      String str = NebulaRuntime.parseTextSecondary(((ClientboundOpenScreenPacket)packet).getTitle().getString());
      MenuType type = ((ClientboundOpenScreenPacket)packet).getType();
      byte sizeDp;
      if (Objects.equals(type, MenuType.GENERIC_9x1)) {
               sizeDp = 9;
            } else if (Objects.equals(type, MenuType.GENERIC_9x2)) {
               sizeDp = 18;
            } else if (Objects.equals(type, MenuType.GENERIC_9x3)) {
               sizeDp = 27;
            } else if (Objects.equals(type, MenuType.GENERIC_9x4)) {
               sizeDp = 36;
            } else if (Objects.equals(type, MenuType.GENERIC_9x5)) {
               sizeDp = 45;
            } else if (Objects.equals(type, MenuType.GENERIC_9x6)) {
               sizeDp = 54;
            } else {
               if (!Objects.equals(type, MenuType.GENERIC_3x3)) {
                  return;
               }

               sizeDp = 9;
            }
      byte sizeDp2 = sizeDp;
      if (nestedState != null) {
               this.processEnabled(Objects.equals(str, nestedState.getText()));
            }
      nestedState = new ScreenSyncTracker.NamedEntry(containerId, str, sizeDp2);
      enabled = true;
         }
         case ClientboundContainerSetContentPacket _ -> {
      if (nestedState == null) {
               return;
            }
      ScreenSyncTracker.NamedEntry namedEntry = nestedState;
      if (namedEntry.getCount() != ((ClientboundContainerSetContentPacket)packet).containerId()) {
               return;
            }
      namedEntry.getLookupMap().clear();
      Iterable iterable = CollectionsKt.take(((ClientboundContainerSetContentPacket)packet).items(), namedEntry.getPrimaryCount());
      boolean flag = false;
      int idx = 0;
      for (Object item : iterable) {
               int index = idx++;
               if (index < 0) {
                  CollectionsKt.throwIndexOverflow();
               }

               ItemStack stack = (ItemStack)item;
               namedEntry.getLookupMap().put(index, stack);
            }
      if (enabled) {
               this.processTarget(namedEntry);
            } else {
               new InventoryEvent.InventoryUpdated(namedEntry).postEvent();
            }
         }
         case ClientboundContainerSetSlotPacket _ -> {
      if (nestedState == null || nestedState.getCount() != ((ClientboundContainerSetSlotPacket)packet).getContainerId()) {
               return;
            }
      if (!enabled) {
               int slot = ((ClientboundContainerSetSlotPacket)packet).getSlot();
               if (slot < nestedState.getPrimaryCount()) {
                  nestedState.getLookupMap().put(slot, ((ClientboundContainerSetSlotPacket)packet).getItem());
                  new InventoryEvent.InventoryUpdated(nestedState).postEvent();
               }

               return;
            }
      int slot2 = ((ClientboundContainerSetSlotPacket)packet).getSlot();
      if (slot2 >= nestedState.getPrimaryCount()) {
               this.processTarget(nestedState);
               return;
            }
      nestedState.getLookupMap().put(slot2, ((ClientboundContainerSetSlotPacket)packet).getItem());
      if (nestedState.getLookupMap().size() == nestedState.getPrimaryCount()) {
               this.processTarget(nestedState);
            }
         }
         case null, default -> {}
      }
   }

   @Subscribe
   public final void onScreenOpenEvent(ScreenOpenEvent screenOpenEvent) {
      if (screenOpenEvent.getScreen() == null && nestedState != null) {
         invokeWithDefaults(this, false, 1, null);
      }
   }

   private void processTarget(ScreenSyncTracker.NamedEntry namedEntry) {
      new InventoryEvent.InventoryUpdated(namedEntry).postEvent();
      new InventoryEvent.InventoryOpened(namedEntry).postEvent();
      namedEntry.setEnabled(true);
      enabled = false;
   }

   private void processEnabled(boolean flag) {
      new InventoryEvent.InventoryClosed(nestedState, flag).postEvent();
      nestedState = null;
   }

   public static final class NamedEntry {
      public final int count;
      public final String text;
      public final int primaryCount;
      public final Map lookupMap;
      public boolean enabled;

      public final String getText() {
         return this.text;
      }

      public final int getPrimaryCount() {
         return this.primaryCount;
      }

      public final Map getLookupMap() {
         return this.lookupMap;
      }

      public NamedEntry(int count2, String text2, int primaryCount2, Map lookupMap2, boolean enabled2) {
         this.count = count2;
         this.text = text2;
         this.primaryCount = primaryCount2;
         this.lookupMap = lookupMap2;
         this.enabled = enabled2;
      }

      public NamedEntry(int idx, String str, int index, Map map, boolean flag, int offset, DefaultConstructorMarker defaultMarker) {
         if ((offset & 8) != 0) {
            map = new LinkedHashMap();
         }

         if ((offset & 16) != 0) {
            flag = false;
         }

         this(idx, str, index, map, flag);
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final void setEnabled(boolean enabled2) {
         this.enabled = enabled2;
      }

      public final int getCount() {
         return this.count;
      }
   
      public NamedEntry(int idx, String str, int index) {
         this(idx, str, index, (java.util.Map) null, false, 24, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
