package zip.nebula.client.skyblock.menu;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.IntIterator;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class SkyBlockMenuHelper {
   public static final SkyBlockMenuHelper INSTANCE = new SkyBlockMenuHelper();
   public static String text;

   public final ItemStack resolveItemStack(int idx) {
      AbstractContainerMenu containerMenu = MinecraftAccessor.getPlayer().containerMenu;
      if (containerMenu instanceof ChestMenu) {
         Container container = (containerMenu instanceof ChestMenu ? (ChestMenu)containerMenu : null).getContainer();
         if (container != null) {
            Container container2 = container;
            return container2.getItem(idx);
         }
      }

      return null;
   }

   public final List getItems() {
      AbstractContainerMenu containerMenu = MinecraftAccessor.getPlayer().containerMenu;
      if (containerMenu instanceof ChestMenu) {
         Container container = (containerMenu instanceof ChestMenu ? (ChestMenu)containerMenu : null).getContainer();
         if (container != null) {
            Container container2 = container;
            return CollectionsKt.toList(container2);
         }
      }

      return null;
   }

   public final void updateCount(int idx, int index, ContainerInput containerInput) {
      MinecraftAccessor.getInstance()
         .gameMode
         .handleContainerInput(MinecraftAccessor.getPlayer().containerMenu.containerId, idx, index, containerInput, MinecraftAccessor.getPlayer());
   }

   public final Integer resolveCount(String... strs) {
      return this.findCount(ArraysKt.toList(strs));
   }

   public static int invokeWithDefaults(SkyBlockMenuHelper skyBlockMenuHelper, String str, boolean flag, int idx, Object obj) {
      if ((idx & 2) != 0) {
         flag = false;
      }

      return skyBlockMenuHelper.resolveCount(str, flag);
   }

   public static String getText() {
      return text;
   }

   public final Integer findCount(List list) {

      for (int i = 0; i < 9; i++) {
         if (NebulaRuntime.isCharSequenceAlt(SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(i)), list, true)) {
            return i;
         }
      }

      return null;
   }

   public final int findCountAlt(String str) {
      Iterable itemsFallback = this.getItemsFallback();
      int idx = 0;

      for (Object item : itemsFallback) {
         ItemStack stack = (ItemStack)item;
         int index = !stack.isEmpty() && StringsKt.equals(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()), str, true) ? stack.getCount() : 0;
         idx += index;
      }

      return idx;
   }

   public final List getItemsSecondary() {
      Iterable intRange = new IntRange(0, 7);
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange, 10));
      Iterator it = intRange.iterator();

      while (it.hasNext()) {
         int idx = ((IntIterator)it).nextInt();
         list.add(MinecraftAccessor.getPlayer().getInventory().getItem(idx));
      }

      return (List)list;
   }

   public final boolean canHandleCount(int idx) {
      return Objects.equals(SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(idx)), "SKYBLOCK_MENU");
   }

   public static void invokeWithDefaults(SkyBlockMenuHelper skyBlockMenuHelper, int idx, int index, ContainerInput containerInput, int offset, Object obj) {
      if ((offset & 2) != 0) {
         index = 0;
      }

      if ((offset & 4) != 0) {
         containerInput = ContainerInput.PICKUP;
      }

      skyBlockMenuHelper.updateCount(idx, index, containerInput);
   }

   public final int findCount(String str, String str2, int idx) {
      Iterable itemsFallback = this.getItemsFallback();
      int index = 0;

      for (Object item : itemsFallback) {
         ItemStack stack = (ItemStack)item;
         int index2 = stack.isEmpty()
            ? idx
            : (
               str != null && Objects.equals(SkyBlockItemUtils.resolveText(stack), str)
                  ? RangesKt.coerceAtLeast(idx - stack.getCount(), 0)
                  : (
                     str == null && StringsKt.equals(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()), str2, true)
                        ? RangesKt.coerceAtLeast(idx - stack.getCount(), 0)
                        : 0
                  )
            );
         index += index2;
      }

      return index;
   }

   public final void updateBlockMenu() {
      NebulaRuntime.processCompletionCallbackSecondary(((Runnable) SkyBlockMenuHelper::updateBlockMenuSecondary));
   }

   public static void setText(String str) {
      text = str;
   }

   public final Integer resolveCountAlt(List list) {
      AbstractContainerMenu containerMenu = MinecraftAccessor.getPlayer().containerMenu;
      if (containerMenu instanceof ChestMenu) {
         Container container = (containerMenu instanceof ChestMenu ? (ChestMenu)containerMenu : null).getContainer();
         if (container != null) {
            Container container2 = container;
            int idx = 0;

            for (int i = container2.getContainerSize(); idx < i; idx++) {
               if (NebulaRuntime.valueWithDefaultsAlt(SkyBlockItemUtils.resolveText(container2.getItem(idx)), list, false, 2, null)) {
                  return idx;
               }
            }

            return null;
         }
      }

      return null;
   }

   public final Integer resolveCountSecondary(String... strs) {
      return this.resolveCountAlt(ArraysKt.toList(strs));
   }

   public final Iterable getItemsAlt() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null && player.containerMenu != null && player.containerMenu.slots != null) {
         Iterable iterable = CollectionsKt.withIndex(player.containerMenu.slots);
         if (iterable != null) {
            Iterable iterable2 = iterable;
            Collection list = new ArrayList();

            for (Object item : iterable2) {
               IndexedValue indexed = (IndexedValue)item;
               if (((Slot)indexed.getValue()).container instanceof Inventory) {
                  list.add(item);
               }
            }

            Iterable iterable3 = (List)list;
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable3, 10));

            for (Object item2 : iterable3) {
               IndexedValue indexed2 = (IndexedValue)item2;
               list2.add(new IndexedValue(indexed2.getIndex(), ((Slot)indexed2.getValue()).getItem()));
            }

            return (List)list2;
         }
      }

      return CollectionsKt.emptyList();
   }

   public final int resolveCountAltAlt(String... strs) {
      return this.resolveCountSecondaryAlt(ArraysKt.toList(strs));
   }

   public final void updateChestMenu(ChestMenu chestMenu, int idx, int index, ContainerInput containerInput) {
      MinecraftAccessor.getInstance().gameMode.handleContainerInput(chestMenu.containerId, idx, index, containerInput, MinecraftAccessor.getPlayer());
   }

   public final int getCount() {
      AbstractContainerMenu containerMenu = MinecraftAccessor.getPlayer().containerMenu;
      if (containerMenu instanceof ChestMenu) {
         Container container = (containerMenu instanceof ChestMenu ? (ChestMenu)containerMenu : null).getContainer();
         if (container != null) {
            Container container2 = container;
            return container2.getContainerSize();
         }
      }

      return -1;
   }

   public static int invokeWithDefaultsAlt(SkyBlockMenuHelper skyBlockMenuHelper, String str, String str2, int idx, int index, Object obj) {
      if ((index & 4) != 0) {
         idx = 64;
      }

      return skyBlockMenuHelper.findCount(str, str2, idx);
   }

   public final Integer resolveCountFallback(String... strs) {
      return this.resolveCountFallbackAlt(ArraysKt.toList(strs));
   }

   public final void updateCountAlt(int idx, ClickAction clickAction, ContainerInput containerInput) {
      this.updateCount(idx, clickAction.ordinal(), containerInput);
   }

   public static void invokeWithDefaults(SkyBlockMenuHelper skyBlockMenuHelper, ChestMenu chestMenu, int idx, int index, ContainerInput containerInput, int offset, Object obj) {
      if ((offset & 2) != 0) {
         index = 0;
      }

      if ((offset & 4) != 0) {
         containerInput = ContainerInput.PICKUP;
      }

      skyBlockMenuHelper.updateChestMenu(chestMenu, idx, index, containerInput);
   }

   public final boolean isMenuReady() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return false;
      } else {
         LocalPlayer player2 = player;
         AbstractContainerMenu containerMenu = player2.containerMenu;
         ItemStack carried = containerMenu.getCarried();
         if (carried.isEmpty()) {
            return true;
         } else {
            int idx = 0;

            for (int i = containerMenu.slots.size(); idx < i; idx++) {
               Slot slot = (Slot)containerMenu.slots.get(idx);
               if (slot.container == player2.getInventory()) {
                  ItemStack itemStack = slot.getItem();
                  if (itemStack.isEmpty() || ItemStack.isSameItemSameComponents(itemStack, carried) && itemStack.getCount() < itemStack.getMaxStackSize()) {
                     this.updateCountAlt(idx, ClickAction.PRIMARY, ContainerInput.PICKUP);
                     return true;
                  }
               }
            }

            return false;
         }
      }
   }

   public final int resolveCountSecondaryAlt(List list) {
      int idx = 0;
      ItemStack itemBySlot = MinecraftAccessor.getPlayer().getItemBySlot(EquipmentSlot.HEAD);
      ItemStack itemBySlot2 = MinecraftAccessor.getPlayer().getItemBySlot(EquipmentSlot.CHEST);
      ItemStack itemBySlot3 = MinecraftAccessor.getPlayer().getItemBySlot(EquipmentSlot.LEGS);
      ItemStack itemBySlot4 = MinecraftAccessor.getPlayer().getItemBySlot(EquipmentSlot.FEET);

      for (String str : ((Iterable<java.lang.String>)(list))) {
         if (SkyBlockItemUtils.resolveText(itemBySlot).contains(str)) {
            idx++;
         }

         if (SkyBlockItemUtils.resolveText(itemBySlot2).contains(str)) {
            idx++;
         }

         if (SkyBlockItemUtils.resolveText(itemBySlot3).contains(str)) {
            idx++;
         }

         if (SkyBlockItemUtils.resolveText(itemBySlot4).contains(str)) {
            idx++;
         }
      }

      return idx;
   }

   public final Integer resolveCountExtra(String... strs) {
      return this.findCountSecondary(ArraysKt.toList(strs));
   }

   public static void applyWithDefaults(SkyBlockMenuHelper skyBlockMenuHelper, int idx, ClickAction clickAction, ContainerInput containerInput, int index, Object obj) {
      if ((index & 2) != 0) {
         clickAction = ClickAction.PRIMARY;
      }

      if ((index & 4) != 0) {
         containerInput = ContainerInput.PICKUP;
      }

      skyBlockMenuHelper.updateCountAlt(idx, clickAction, containerInput);
   }

   public final boolean isMenuReadySecondary() {
      List itemsFallback = this.getItemsFallback();
      if (!itemsFallback.isEmpty()) {
         Iterable iterable = itemsFallback;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = true;
         } else {
            Iterator it = iterable.iterator();

            flag = true;
            while (it.hasNext()) {

               Object obj = it.next();
               ItemStack stack = (ItemStack)obj;
               if (stack.isEmpty()) {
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

   public final Integer resolveCountAltExtra(List list) {
      AbstractContainerMenu containerMenu = MinecraftAccessor.getPlayer().containerMenu;
      if (containerMenu instanceof ChestMenu) {
         Container container = (containerMenu instanceof ChestMenu ? (ChestMenu)containerMenu : null).getContainer();
         if (container != null) {
            Container container2 = container;
            int idx = 0;

            for (int i = container2.getContainerSize(); idx < i; idx++) {
               Iterable iterable = list;
               boolean flag;
               if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                  flag = false;
               } else {
                  Iterator it = iterable.iterator();

                  flag = false;
                  while (it.hasNext()) {

                     Object obj = it.next();
                     String str = (String)obj;
                     if (StringsKt.equals(NebulaRuntime.parseTextSecondary(container2.getItem(idx).getHoverName().getString()), str, true)) {
                        flag = true;
                        break;
                     }
                  }
               }

               if (flag) {
                  return idx;
               }
            }

            return null;
         }
      }

      return null;
   }

   public final String getTextAlt() {
      Screen screen = MinecraftAccessor.getInstance().gui.screen();
      if (screen != null) {
         Component title = screen.getTitle();
         if (title != null) {
            return title.getString();
         }
      }

      return null;
   }

   static {
      setText(null);
   }

   public final Integer resolveCountFallbackAlt(List list) {
      AbstractContainerMenu containerMenu = MinecraftAccessor.getPlayer().containerMenu;
      if (containerMenu instanceof ChestMenu) {
         Container container = (containerMenu instanceof ChestMenu ? (ChestMenu)containerMenu : null).getContainer();
         if (container != null) {
            Container container2 = container;
            int idx = 0;

            for (int i = container2.getContainerSize(); idx < i; idx++) {
               if (NebulaRuntime.isCharSequenceAlt(container2.getItem(idx).getHoverName().getString(), list, true)) {
                  return idx;
               }
            }

            return null;
         }
      }

      return null;
   }

   public static final void updateBlockMenuSecondary() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         if (MinecraftAccessor.getInstance().gui.screen() instanceof AbstractContainerScreen || player2.containerMenu != player2.inventoryMenu) {
            player2.closeContainer();
         }
      }
   }

   public final List getItemsFallback() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         Inventory inventory = player.getInventory();
         if (inventory != null) {
            NonNullList nonEquipmentItems = inventory.getNonEquipmentItems();
            if (nonEquipmentItems != null) {
               return nonEquipmentItems;
            }
         }
      }

      return CollectionsKt.emptyList();
   }

   public final int resolveCount(String str, boolean flag) {
      Iterable intRange = new IntRange(0, 35);
      int idx = 0;
      Iterator it = intRange.iterator();

      while (it.hasNext()) {
         int index = ((IntIterator)it).nextInt();
         ItemStack itemStack = MinecraftAccessor.getPlayer().getInventory().getItem(index);
         boolean matched = flag
            ? SkyBlockItemUtils.resolveText(itemStack).contains(str)
            : Objects.equals(SkyBlockItemUtils.resolveText(itemStack), str);
         int index2 = matched ? itemStack.getCount() : 0;
         idx += index2;
      }

      return idx;
   }

   public final Pair resolvePair(ScreenSyncTracker.NamedEntry namedEntry, String... strs) {
      return this.findPair(namedEntry, ArraysKt.toList(strs));
   }

   public final Integer findCountSecondary(List list) {

      for (int i = 0; i < 9; i++) {
         if (NebulaRuntime.isCharSequenceAlt(MinecraftAccessor.getPlayer().getInventory().getItem(i).getHoverName().getString(), list, true)) {
            return i;
         }
      }

      return null;
   }

   public final int getCountSecondary() {
      Iterable itemsFallback = this.getItemsFallback();
      int idx;
      if (itemsFallback instanceof Collection && ((Collection)itemsFallback).isEmpty()) {
         idx = 0;
      } else {
         int index = 0;

         for (Object item : itemsFallback) {
            ItemStack stack = (ItemStack)item;
            if (stack.isEmpty()) {
               if (++index < 0) {
                  CollectionsKt.throwCountOverflow();
               }
            }
         }

         idx = index;
      }

      return idx;
   }

   public final Integer resolveCountAuxiliary(String... strs) {
      return this.resolveCountAltExtra(ArraysKt.toList(strs));
   }

   public final Pair findPair(ScreenSyncTracker.NamedEntry namedEntry, List list) {
      int idx = 0;

      for (int i = namedEntry.getPrimaryCount(); idx < i; idx++) {
         boolean flag;
         label31: {
            ItemStack stack = (ItemStack)namedEntry.getLookupMap().get(idx);
            if (stack != null) {
               Component hoverName = stack.getHoverName();
               if (hoverName != null) {
                  String text2 = hoverName.getString();
                  if (text2 != null) {
                     flag = NebulaRuntime.valueWithDefaultsAlt(text2, list, false, 2, null);
                     break label31;
                  }
               }
            }

            flag = false;
         }

         if (flag) {
            return TuplesKt.to(idx, namedEntry.getLookupMap().get(idx));
         }
      }

      return null;
   }
}
