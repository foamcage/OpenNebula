package zip.nebula.client.feature.inventoryqol.custom;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.ClosedRange;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.skyblock.item.CraftingIngredient;
import zip.nebula.client.skyblock.item.CraftingRecipe;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.world.item.Items;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class AutoCrafter extends SubTaskBase {
   public static final AutoCrafter INSTANCE = new AutoCrafter();
   public static final List CRAFT_GRID_SLOTS;
   public static boolean supercraftMode;
   public static String supercraftQuery = "";
   public static boolean firstSupercraftClick = true;
   public static boolean supercraftConfirmed;
   public static CraftingRecipe activeRecipe;
   public static AutoCrafterSettings settings;
   public static AutoCrafter.CraftState state = AutoCrafter.CraftState.OPENING_GUI;
   public static int craftedCount;
   public static int targetAmount;
   public static List ingredientNames = CollectionsKt.emptyList();
   public static int ingredientIndex;
   public static AutoCrafter.PlacementPhase placementPhase = AutoCrafter.PlacementPhase.PICKUP;
   public static List placementTargets = new ArrayList();
   public static int completedTargetCount;
   public static int pickedSourceSlot = -1;
   public static int cursorCount;
   public static AutoCrafter.PlacementTarget pendingSplitTarget;
   public static int missingItemRetries;
   public static String completionMessage = "";
   public static final Map slotCooldowns = new LinkedHashMap();
   public static final long SLOT_COOLDOWN_DURATION = DurationKt.toDuration(500, DurationUnit.MILLISECONDS);
   public static CooldownTimer clickCooldown = new CooldownTimer(DurationKt.toDuration(200, DurationUnit.MILLISECONDS));
   public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(3, DurationUnit.SECONDS));

   private boolean isSlotOnCooldown(int idx) {
      Instant instant = (Instant)slotCooldowns.get(idx);
      if (instant == null) {
         return false;
      } else {
         Instant instant2 = instant;
         if (System.INSTANCE.now().compareTo(instant2) >= 0) {
            slotCooldowns.remove(idx);
            return false;
         } else {
            return true;
         }
      }
   }

   private void tickWaitingCraftConfirm() {
      ItemStack stack;
      label33: {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null && player.containerMenu != null) {
            Slot slot = player.containerMenu.getSlot(23);
            if (slot != null) {
               stack = slot.getItem();
               break label33;
            }
         }

         stack = null;
      }

      ItemStack stack2 = stack;
      boolean flag = Objects.equals(stack2 != null ? stack2.getItem() : null, Items.BARRIER);
      if (flag) {
         this.transitionTo(AutoCrafter.CraftState.CHECKING_CONTINUE);
      } else {
         if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
            NebulaChatLogger.logText("Auto Crafter", "Craft confirm timeout, proceeding anyway");
            this.transitionTo(AutoCrafter.CraftState.CHECKING_CONTINUE);
         }
      }
   }

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         this.setRunning(false);
         supercraftMode = false;
         supercraftQuery = "";
         firstSupercraftClick = true;
         supercraftConfirmed = false;
         activeRecipe = null;
         settings = null;
         craftedCount = 0;
         targetAmount = 0;
         ingredientNames = CollectionsKt.emptyList();
         ingredientIndex = 0;
         placementPhase = AutoCrafter.PlacementPhase.PICKUP;
         placementTargets = new ArrayList();
         completedTargetCount = 0;
         pickedSourceSlot = -1;
         cursorCount = 0;
         pendingSplitTarget = null;
         missingItemRetries = 0;
         completionMessage = "";
         slotCooldowns.clear();
         super.stopTask();
      }
   }

   private int countInventoryItems(String str) {
      Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
      int idx = 0;

      for (Object item : itemsFallback) {
         ItemStack stack = (ItemStack)item;
         int index = !stack.isEmpty() && StringsKt.equals(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()), str, true) ? stack.getCount() : 0;
         idx += index;
      }

      return idx;
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.startCraft((CraftingRecipe)obj, (AutoCrafterSettings)obj2);
   }

   private boolean tryDragDistribute(List list) {
      if (list.size() < 2) {
         return false;
      } else {
         Iterable iterable = list;
         int idx = 0;
         Collection list2 = new ArrayList();

         for (Object item : iterable) {
            AutoCrafter.PlacementTarget placementTarget = (AutoCrafter.PlacementTarget)item;
            if (placementTarget.getRemainingNeeded() == 1) {
               list2.add(item);
            }
         }

         List list3 = (List)list2;
         if (list3.size() >= 2 && cursorCount >= list3.size()) {
            this.performRightClickDrag(list3);
            NebulaChatLogger.logText("Auto Crafter", "Right-click drag across " + list3.size() + " slots");
            return true;
         } else {
            Iterable iterable2 = list;
            int index = 0;
            Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

            for (Object item2 : iterable2) {
               AutoCrafter.PlacementTarget placementTarget2 = (AutoCrafter.PlacementTarget)item2;
               list4.add(placementTarget2.getRemainingNeeded());
            }

            List list5 = CollectionsKt.distinct((List)list4);
            if (list5.size() == 1) {
               idx = ((Number)list5.get(0)).intValue();
               index = cursorCount / list.size();
               if (index == idx && cursorCount >= idx * list.size()) {
                  this.performLeftClickDrag(list);
                  NebulaChatLogger.logText("Auto Crafter", "Left-click drag: " + idx + " each across " + list.size() + " slots");
                  return true;
               }
            }

            return false;
         }
      }
   }

   private void prepareIngredientTargets() {
      ItemStack stack = null;
      if (activeRecipe != null) {
         CraftingRecipe craftingRecipe = activeRecipe;
         if (ingredientIndex >= ingredientNames.size()) {
            placementTargets = new ArrayList();
         } else {
            String str = (String)ingredientNames.get(ingredientIndex);
            List list = (List)craftingRecipe.getLookupMapPrimary().get(str);
            if (list != null) {
               List list2 = list;
               Iterable iterable = list2;
               Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
               int idx = 0;

               for (Object item : iterable) {
                  AutoCrafter.PlacementTarget placementTarget;
                  label95: {
                     IndexedValue indexed = (IndexedValue)item;
                     int index = ((Number)CRAFT_GRID_SLOTS.get(indexed.getIndex())).intValue();
                     placementTarget = new AutoCrafter.PlacementTarget(index, ((CraftingIngredient)indexed.getValue()).component2());
                     LocalPlayer player = MinecraftAccessor.getPlayer();
                     if (player != null && player.containerMenu != null) {
                        Slot slot = player.containerMenu.getSlot(index);
                        if (slot != null) {
                           stack = slot.getItem();
                           break label95;
                        }
                     }

                     stack = null;
                  }

                  ItemStack stack2 = stack;
                  if (stack2 != null && !stack2.isEmpty() && StringsKt.equals(NebulaRuntime.parseTextSecondary(stack2.getHoverName().getString()), str, true)) {
                     placementTarget.setPlaced(stack2.getCount());
                  }

                  list3.add(placementTarget);
               }

               iterable = (List)list3;
               placementTargets = CollectionsKt.toMutableList(CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         AutoCrafter.PlacementTarget cmpPlacementTarget = (AutoCrafter.PlacementTarget)_cmpB1;
         Comparable cmpNeeded = cmpPlacementTarget.getNeeded();
         cmpPlacementTarget = (AutoCrafter.PlacementTarget)_cmpA1;
         Comparable cmpComparable = cmpNeeded;
         return ComparisonsKt.compareValues(cmpComparable, cmpPlacementTarget.getNeeded());
      })));
               Iterable iterable2 = placementTargets;
               int index2 = 0;

               for (Object item2 : iterable2) {
                  AutoCrafter.PlacementTarget placementTarget2 = (AutoCrafter.PlacementTarget)item2;
                  int needed = placementTarget2.getNeeded();
                  index2 += needed;
               }

               Iterable iterable3 = placementTargets;
               int index3 = 0;

               for (Object item3 : iterable3) {
                  AutoCrafter.PlacementTarget placementTarget3 = (AutoCrafter.PlacementTarget)item3;
                  int placed = placementTarget3.getPlaced();
                  index3 += placed;
               }

               int index4 = this.countContainerPlayerItems(str);
               int index5 = index4 + index3;
               idx = index2 > 0 ? index5 / index2 : 1;
               int index6 = Math.min(idx, targetAmount == Integer.MAX_VALUE ? idx : targetAmount - craftedCount);

               for (AutoCrafter.PlacementTarget placementTarget4 : ((Iterable<AutoCrafter.PlacementTarget>)(placementTargets))) {
                  placementTarget4.setDesired(Math.min(64, placementTarget4.getNeeded() * index6));
               }

               completedTargetCount = 0;
            }
         }
      }
   }

   private void tickCollectingResult() {
      if (CooldownTimer.hasElapsedWithDefaults(clickCooldown, false, 1, null)) {
         SkyBlockMenuHelper.INSTANCE.updateCountAlt(23, ClickAction.PRIMARY, ContainerInput.QUICK_MOVE);
         int idx = craftedCount++;
         NebulaChatLogger.logText("Auto Crafter", "Collected craft #" + craftedCount);
         this.transitionTo(AutoCrafter.CraftState.WAITING_CRAFT_CONFIRM);
         timeoutTimer.setBaseDuration(DurationKt.toDuration(3, DurationUnit.SECONDS));
         timeoutTimer.reset();
      }
   }

   private void advanceToNextIngredient() {
      int idx = ingredientIndex++;
      placementPhase = AutoCrafter.PlacementPhase.PICKUP;
      completedTargetCount = 0;
      this.prepareIngredientTargets();
      if (!placementTargets.isEmpty()) {
         Iterable iterable = placementTargets;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = true;
         } else {
            Iterator it = iterable.iterator();

            flag = true;
            while (it.hasNext()) {

               Object obj = it.next();
               AutoCrafter.PlacementTarget placementTarget = (AutoCrafter.PlacementTarget)obj;
               if (!placementTarget.isMinimumSatisfied()) {
                  flag = false;
                  break;
               }
            }
         }

         if (flag && !this.hasRemainingPlacementWork()) {
            this.advanceToNextIngredient();
         }
      }
   }

   private int countContainerPlayerItems(String str) {
      Iterable itemsAlt = SkyBlockMenuHelper.INSTANCE.getItemsAlt();
      int idx = 0;

      for (Object item : itemsAlt) {
         IndexedValue indexed = (IndexedValue)item;
         ItemStack stack = (ItemStack)indexed.component2();
         int index = !stack.isEmpty() && StringsKt.equals(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()), str, true) ? stack.getCount() : 0;
         idx += index;
      }

      return idx;
   }

   public final void startSupercraft(String str, AutoCrafterSettings autoCrafterSettings) {
      this.stopIfRunning();
      supercraftMode = true;
      supercraftQuery = str;
      firstSupercraftClick = true;
      settings = autoCrafterSettings;
      targetAmount = autoCrafterSettings.getAmount();
      craftedCount = 0;
      byte sizeDp = 9;
      ArrayList list = new ArrayList(sizeDp);

      for (int i = 0; i < sizeDp; i++) {
         list.add(null);
      }

      List list2 = list;
      activeRecipe = new CraftingRecipe(str, list2);
      this.configureClickDelay(autoCrafterSettings.getClickDelay());
      this.setRunning(true);
      NebulaChatLogger.valueWithDefaults("/recipe " + str, false, 2, null);
      this.transitionTo(AutoCrafter.CraftState.SC_WAITING_RECIPE_MENU);
      timeoutTimer.reset();
   }

   private void finishSuccess(String str) {
      Function0 action = settings != null ? settings.getCallback() : null;
      int idx = craftedCount;
      this.stopTask();
      NebulaChatLogger.processTextAlternate("Auto Crafter", str + " (crafted " + idx + ")");
      if (action != null) {
         action.invoke();
      }
   }

   private void tickWaitingResult() {
      if (MinecraftAccessor.getInstance().gui.screen() != null) {
         if (activeRecipe != null) {
            CraftingRecipe craftingRecipe;
            ItemStack stack;
            label39: {
               craftingRecipe = activeRecipe;
               LocalPlayer player = MinecraftAccessor.getPlayer();
               if (player != null && player.containerMenu != null) {
                  Slot slot = player.containerMenu.getSlot(23);
                  if (slot != null) {
                     stack = slot.getItem();
                     break label39;
                  }
               }

               stack = null;
            }

            ItemStack stack2 = stack;
            if (stack2 != null && !stack2.isEmpty() && StringsKt.contains(NebulaRuntime.parseTextSecondary(stack2.getHoverName().getString()), craftingRecipe.getResultName(), true)) {
               this.transitionTo(AutoCrafter.CraftState.COLLECTING_RESULT);
               clickCooldown.reset();
            } else {
               if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
                  this.finishFailure("Result did not appear in time. Check your recipe.");
               }
            }
         }
      }
   }

   private void finishFailure(String str) {
      Function1 callback = settings != null ? settings.getFailCallback() : null;
      this.stopTask();
      NebulaChatLogger.processTextSecondary("Auto Crafter", str);
      if (callback != null) {
         callback.invoke(str);
      }
   }

   private void beginPlacementCycle() {
      if (activeRecipe != null) {
         CraftingRecipe craftingRecipe = activeRecipe;
         ingredientNames = CollectionsKt.toList(craftingRecipe.getLookupMapPrimary().keySet());
         ingredientIndex = 0;
         placementPhase = AutoCrafter.PlacementPhase.PICKUP;
         completedTargetCount = 0;
         pickedSourceSlot = -1;
         cursorCount = 0;
         missingItemRetries = 0;
         slotCooldowns.clear();
         this.prepareIngredientTargets();
      }
   }

   private List getUnfilledTargets() {
      Iterable iterable = placementTargets;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         AutoCrafter.PlacementTarget placementTarget = (AutoCrafter.PlacementTarget)item;
         if (placementTarget.getRemainingNeeded() > 0) {
            list.add(item);
         }
      }

      return (List)list;
   }

   private boolean hasContainerIngredients(CraftingRecipe craftingRecipe) {
      Map lookupMap = craftingRecipe.getLookupMap();

      for (Entry entry : ((Iterable<java.util.Map.Entry>)(lookupMap.entrySet()))) {
         String key = (String)entry.getKey();
         int idx = ((Number)entry.getValue()).intValue();
         int index = this.countContainerPlayerItems(key);
         if (index < idx) {
            return false;
         }
      }

      return true;
   }

   @Subscribe
   public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
      if (this.isRunning()) {
         String str = NebulaRuntime.parseTextSecondary(inventoryOpened.getInventory().getText());
         switch (AutoCrafter.WhenMappings.CRAFT_STATE_MAPPINGS[state.ordinal()]) {
            case 1:
               if (!Objects.equals(str, "Craft Item")) {
                  this.finishFailure("Wrong inventory opened: " + str);
                  return;
               }

               this.transitionTo(AutoCrafter.CraftState.PLACING_ITEMS);
               this.beginPlacementCycle();
               clickCooldown.reset();
               break;
            case 7:
               this.transitionTo(AutoCrafter.CraftState.SC_CLICKING_ITEM);
               clickCooldown.reset();
               break;
            case 9:
               this.transitionTo(AutoCrafter.CraftState.SC_CRAFTING);
               clickCooldown.reset();
         }
      }
   }

   public void startCraft(CraftingRecipe craftingRecipe, AutoCrafterSettings autoCrafterSettings) {
      this.stopIfRunning();
      activeRecipe = craftingRecipe;
      settings = autoCrafterSettings;
      targetAmount = autoCrafterSettings.getAmount();
      craftedCount = 0;
      this.configureClickDelay(autoCrafterSettings.getClickDelay());
      if (!this.hasInventoryIngredients(craftingRecipe)) {
         this.finishFailure("Not enough ingredients for " + craftingRecipe.getResultName() + ".");
      } else {
         String str;
         label31: {
            this.setRunning(true);
            this.transitionTo(AutoCrafter.CraftState.OPENING_GUI);
            Screen screen = MinecraftAccessor.getInstance().gui.screen();
            if (screen != null) {
               Component title = screen.getTitle();
               if (title != null) {
                  str = title.getString();
                  if (str != null) {
                     str = NebulaRuntime.parseTextSecondary(str);
                     break label31;
                  }
               }
            }

            str = null;
         }

         String text = str;
         if (Objects.equals(text, "Craft Item")) {
            this.transitionTo(AutoCrafter.CraftState.PLACING_ITEMS);
            this.beginPlacementCycle();
         } else {
            NebulaChatLogger.valueWithDefaults("/craft", false, 2, null);
            this.transitionTo(AutoCrafter.CraftState.WAITING_FOR_GUI);
            timeoutTimer.reset();
         }
      }
   }

   private void markTargetFilled() {
      int idx = completedTargetCount++;
   }

   private void performLeftClickDrag(List list) {
      int idx = cursorCount / list.size();
      SkyBlockMenuHelper.INSTANCE.updateCount(-999, 0, ContainerInput.QUICK_CRAFT);

      for (AutoCrafter.PlacementTarget placementTarget : ((Iterable<AutoCrafter.PlacementTarget>)(list))) {
         SkyBlockMenuHelper.INSTANCE.updateCount(placementTarget.getGridSlot(), 1, ContainerInput.QUICK_CRAFT);
         this.lockSlotBriefly(placementTarget.getGridSlot());
         placementTarget.setPlaced(placementTarget.getPlaced() + idx);
      }

      SkyBlockMenuHelper.INSTANCE.updateCount(-999, 2, ContainerInput.QUICK_CRAFT);
      cursorCount = cursorCount - idx * list.size();
   }

   private void lockSlotBriefly(int idx) {
      slotCooldowns.put(idx, KotlinStdlib.instantPlus(System.INSTANCE.now(), SLOT_COOLDOWN_DURATION));
   }

   static {
      Integer[] intVals = new Integer[]{10, 11, 12, 19, 20, 21, 28, 29, 30};
      CRAFT_GRID_SLOTS = CollectionsKt.listOf(intVals);
   }

   private void transitionTo(AutoCrafter.CraftState craftState) {
      if (state != craftState) {
         NebulaChatLogger.logText("Auto Crafter", state + " -> " + craftState);
      }

      state = craftState;
   }

   private void performRightClickDrag(List list) {
      SkyBlockMenuHelper.INSTANCE.updateCount(-999, 4, ContainerInput.QUICK_CRAFT);

      for (AutoCrafter.PlacementTarget placementTarget : ((Iterable<AutoCrafter.PlacementTarget>)(list))) {
         SkyBlockMenuHelper.INSTANCE.updateCount(placementTarget.getGridSlot(), 5, ContainerInput.QUICK_CRAFT);
         this.lockSlotBriefly(placementTarget.getGridSlot());
         placementTarget.setPlaced(placementTarget.getPlaced() + 1);
      }

      SkyBlockMenuHelper.INSTANCE.updateCount(-999, 6, ContainerInput.QUICK_CRAFT);
      cursorCount = cursorCount - list.size();
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (this.isRunning()) {
         switch (AutoCrafter.WhenMappings.CRAFT_STATE_MAPPINGS[state.ordinal()]) {
            case 1:
               if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
                  this.finishFailure("Server did not respond.");
               }
               break;
            case 2:
               this.tickPlacingItems();
               break;
            case 3:
               this.tickWaitingResult();
               break;
            case 4:
               this.tickCollectingResult();
               break;
            case 5:
               this.tickWaitingCraftConfirm();
               break;
            case 6:
               this.tickCheckingContinue();
               break;
            case 7:
               if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
                  this.finishFailure("Server did not respond.");
               }
               break;
            case 8:
               this.tickSupercraftSelectItem();
               break;
            case 9:
               if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
                  this.finishFailure("Recipe view did not open.");
               }
               break;
            case 10:
               this.tickSupercraftClicking();
               break;
            case 11:
               this.tickSupercraftWaitingDone();
               break;
            case 12:
               this.tickSupercraftChecking();
            case 13:
            case 14:
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }
   }

   private void tickSupercraftChecking() {
      if (CooldownTimer.hasElapsedWithDefaults(clickCooldown, false, 1, null)) {
         if (targetAmount != Integer.MAX_VALUE) {
            if (craftedCount >= targetAmount) {
               completionMessage = "Finished supercrafting " + supercraftQuery + ".";
               this.transitionTo(AutoCrafter.CraftState.CLOSING);
               SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            } else {
               this.transitionTo(AutoCrafter.CraftState.SC_CRAFTING);
               clickCooldown.reset();
            }
         } else {
            ItemStack stack;
            label41: {
               LocalPlayer player = MinecraftAccessor.getPlayer();
               if (player != null && player.containerMenu != null) {
                  Slot slot = player.containerMenu.getSlot(32);
                  if (slot != null) {
                     stack = slot.getItem();
                     break label41;
                  }
               }

               stack = null;
            }

            ItemStack stack2 = stack;
            if (stack2 != null && !stack2.isEmpty() && !Objects.equals(stack2.getItem(), Items.BARRIER)) {
               this.transitionTo(AutoCrafter.CraftState.SC_CRAFTING);
               clickCooldown.reset();
            } else {
               completionMessage = "Finished supercrafting " + supercraftQuery + ".";
               this.transitionTo(AutoCrafter.CraftState.CLOSING);
               SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            }
         }
      }
   }

   private void tickSupercraftWaitingDone() {
      if (supercraftConfirmed) {
         int idx = craftedCount++;
         NebulaChatLogger.logText("Auto Crafter", "Supercraft #" + craftedCount + " confirmed via chat");
         this.transitionTo(AutoCrafter.CraftState.SC_CHECKING);
         clickCooldown.reset();
      } else {
         if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
            this.finishFailure("Supercraft was not confirmed in time.");
         }
      }
   }

   public final int getMaxCraftableCount(CraftingRecipe craftingRecipe) {
      Map lookupMap = craftingRecipe.getLookupMap();
      Iterator it = lookupMap.entrySet().iterator();
      Comparable comparable;
      if (!it.hasNext()) {
         comparable = null;
      } else {
         Entry entry = (Entry)it.next();
         String key = (String)entry.getKey();
         int idx = ((Number)entry.getValue()).intValue();
         int index = INSTANCE.countInventoryItems(key);
         Comparable comparable2 = index / idx;

         while (it.hasNext()) {
            Entry entry2 = (Entry)it.next();
            String key2 = (String)entry2.getKey();
            index = ((Number)entry2.getValue()).intValue();
            int index2 = INSTANCE.countInventoryItems(key2);
            Comparable comparable3 = index2 / index;
            if (comparable2.compareTo(comparable3) > 0) {
               comparable2 = comparable3;
            }
         }

         comparable = comparable2;
      }

      return (Integer)comparable != null ? (Integer)comparable : 0;
   }

   private void tickSupercraftClicking() {
      if (CooldownTimer.hasElapsedWithDefaults(clickCooldown, false, 1, null)) {
         if (MinecraftAccessor.getInstance().gui.screen() != null) {
            ItemStack stack;
            label48: {
               LocalPlayer player = MinecraftAccessor.getPlayer();
               if (player != null && player.containerMenu != null) {
                  Slot slot = player.containerMenu.getSlot(32);
                  if (slot != null) {
                     stack = slot.getItem();
                     break label48;
                  }
               }

               stack = null;
            }

            ItemStack stack2 = stack;
            if (stack2 != null && !stack2.isEmpty()) {
               supercraftConfirmed = false;
               if (targetAmount == Integer.MAX_VALUE && firstSupercraftClick && !SkyBlockMenuHelper.INSTANCE.isMenuReadySecondary()) {
                  SkyBlockMenuHelper.INSTANCE.updateCountAlt(32, ClickAction.PRIMARY, ContainerInput.QUICK_MOVE);
                  NebulaChatLogger.logText("Auto Crafter", "Shift-clicked supercraft (max)");
               } else {
                  SkyBlockMenuHelper.INSTANCE.updateCountAlt(32, ClickAction.PRIMARY, ContainerInput.PICKUP);
                  NebulaChatLogger.logText("Auto Crafter", "Clicked supercraft");
               }

               firstSupercraftClick = false;
               this.transitionTo(AutoCrafter.CraftState.SC_WAITING_CRAFT_DONE);
               timeoutTimer.setBaseDuration(DurationKt.toDuration(3, DurationUnit.SECONDS));
               timeoutTimer.reset();
            } else {
               this.finishFailure("Supercraft button not found.");
            }
         }
      }
   }

   private void tickSupercraftSelectItem() {
      int idx = 0;
      if (CooldownTimer.hasElapsedWithDefaults(clickCooldown, false, 1, null)) {
         if (MinecraftAccessor.getInstance().gui.screen() != null) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null && player.containerMenu != null) {
               AbstractContainerMenu containerMenu = player.containerMenu;
               List slots = containerMenu.slots;
               int index = 0;
               Iterator it = slots.iterator();

               idx = -1;
               while (it.hasNext()) {

                  Object obj = it.next();
                  Slot slot = (Slot)obj;
                  ItemStack itemStack = slot.getItem();
                  if (!itemStack.isEmpty() && StringsKt.contains(NebulaRuntime.parseTextSecondary(itemStack.getHoverName().getString()), supercraftQuery, true)) {
                     idx = index;
                     break;
                  }

                  index++;
               }

               int index2 = idx;
               if (index2 == -1) {
                  this.finishFailure("Could not find '" + supercraftQuery + "' in recipe menu.");
               } else {
                  SkyBlockMenuHelper.INSTANCE.updateCountAlt(index2, ClickAction.PRIMARY, ContainerInput.PICKUP);
                  NebulaChatLogger.logText("Auto Crafter", "Clicked item at slot " + index2);
                  this.transitionTo(AutoCrafter.CraftState.SC_WAITING_CRAFT_VIEW);
                  timeoutTimer.setBaseDuration(DurationKt.toDuration(3, DurationUnit.SECONDS));
                  timeoutTimer.reset();
               }
            }
         }
      }
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (this.isRunning() && supercraftMode) {
         if (state == AutoCrafter.CraftState.SC_WAITING_CRAFT_DONE) {
            String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
            if (str.startsWith("You Supercrafted")) {
               supercraftConfirmed = true;
            } else if (Objects.equals(str, "You are missing some ingredients to execute this Supercraft!")) {
               if (targetAmount != Integer.MAX_VALUE || craftedCount == 0) {
                  this.finishFailure("Ingredients are missing from inventory.");
                  return;
               }

               completionMessage = "Finished supercrafting " + supercraftQuery + ".";
               this.transitionTo(AutoCrafter.CraftState.CLOSING);
               SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            }
         }
      }
   }

   private void tickPlacingItems() {
      if (CooldownTimer.hasElapsedWithDefaults(clickCooldown, false, 1, null)) {
         if (activeRecipe != null) {
            if (MinecraftAccessor.getInstance().gui.screen() != null) {
               if (ingredientIndex >= ingredientNames.size()) {
                  this.transitionTo(AutoCrafter.CraftState.WAITING_RESULT);
                  timeoutTimer.setBaseDuration(DurationKt.toDuration(2, DurationUnit.SECONDS));
                  timeoutTimer.reset();
               } else {
                  switch (AutoCrafter.WhenMappings.PLACEMENT_PHASE_MAPPINGS[placementPhase.ordinal()]) {
                     case 1:
                        if (!this.hasRemainingPlacementWork()) {
                           this.advanceToNextIngredient();
                           return;
                        }

                        String str = (String)ingredientNames.get(ingredientIndex);
                        Pair pair = this.findAvailableIngredientSlot(str);
                        if (pair == null) {
                           Iterable iterable = placementTargets;
                           boolean flag;
                           if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                              flag = true;
                           } else {
                              Iterator it = iterable.iterator();

                              flag = true;
                              while (it.hasNext()) {

                                 Object obj = it.next();
                                 AutoCrafter.PlacementTarget placementTarget = (AutoCrafter.PlacementTarget)obj;
                                 if (!placementTarget.isMinimumSatisfied()) {
                                    flag = false;
                                    break;
                                 }
                              }
                           }

                           if (flag) {
                              this.advanceToNextIngredient();
                              return;
                           }

                           int idx = missingItemRetries++;
                           if (missingItemRetries > 40) {
                              this.finishFailure("Could not find " + str + " in inventory.");
                           }

                           return;
                        }

                        missingItemRetries = 0;
                        pickedSourceSlot = ((Number)pair.getFirst()).intValue();
                        int index = ((Number)pair.getSecond()).intValue();
                        Iterable iterable2 = placementTargets;
                        int index2 = 0;

                        for (Object item : iterable2) {
                           AutoCrafter.PlacementTarget placementTarget2 = (AutoCrafter.PlacementTarget)item;
                           int remainingNeeded = placementTarget2.getRemainingNeeded();
                           index2 += remainingNeeded;
                        }

                        if (index2 <= (index + 1) / 2) {
                           SkyBlockMenuHelper.INSTANCE.updateCountAlt(pickedSourceSlot, ClickAction.SECONDARY, ContainerInput.PICKUP);
                           cursorCount = (index + 1) / 2;
                           int index3 = cursorCount;
                           int index4 = pickedSourceSlot;
                           NebulaChatLogger.logText("Auto Crafter", "Half-picked " + str + " from slot " + index4 + " (cursor=" + index3 + ")");
                        } else {
                           SkyBlockMenuHelper.INSTANCE.updateCountAlt(pickedSourceSlot, ClickAction.PRIMARY, ContainerInput.PICKUP);
                           cursorCount = index;
                           int index5 = cursorCount;
                           int index6 = pickedSourceSlot;
                           NebulaChatLogger.logText("Auto Crafter", "Picked up " + str + " from slot " + index6 + " (cursor=" + index5 + ")");
                        }

                        this.lockSlotBriefly(pickedSourceSlot);
                        placementPhase = AutoCrafter.PlacementPhase.DISTRIBUTE;
                        completedTargetCount = 0;
                        clickCooldown.reset();
                        break;
                     case 2:
                        List unfilledTargets = this.getUnfilledTargets();
                        if (unfilledTargets.isEmpty()) {
                           if (cursorCount > 0) {
                              placementPhase = AutoCrafter.PlacementPhase.RETURN_REMAINDER;
                           } else {
                              this.advanceToNextIngredient();
                           }

                           return;
                        }

                        if (cursorCount <= 0) {
                           placementPhase = AutoCrafter.PlacementPhase.RETURN_REMAINDER;
                           return;
                        }

                        if (this.tryDragDistribute(unfilledTargets)) {
                           clickCooldown.reset();
                           return;
                        }

                        AutoCrafter.PlacementTarget placementTarget3 = (AutoCrafter.PlacementTarget)CollectionsKt.first(unfilledTargets);
                        int remainingNeeded2 = placementTarget3.getRemainingNeeded();
                        if (cursorCount <= remainingNeeded2) {
                           SkyBlockMenuHelper.INSTANCE.updateCountAlt(placementTarget3.getGridSlot(), ClickAction.PRIMARY, ContainerInput.PICKUP);
                           this.lockSlotBriefly(placementTarget3.getGridSlot());
                           placementTarget3.setPlaced(placementTarget3.getPlaced() + cursorCount);
                           int index7 = cursorCount;
                           int remainingNeeded3 = placementTarget3.getRemainingNeeded();
                           int gridSlot = placementTarget3.getGridSlot();
                           int index8 = index7;
                           NebulaChatLogger.logText("Auto Crafter", "Dumped all " + index8 + " into slot " + gridSlot + " (need " + remainingNeeded3 + " more)");
                           cursorCount = 0;
                           if (placementTarget3.getRemainingNeeded() <= 0) {
                              this.markTargetFilled();
                           }

                           if (cursorCount <= 0 && this.hasRemainingPlacementWork()) {
                              placementPhase = AutoCrafter.PlacementPhase.PICKUP;
                           }

                           clickCooldown.reset();
                        } else if (remainingNeeded2 == cursorCount / 2 && remainingNeeded2 > 3) {
                           SkyBlockMenuHelper.INSTANCE.updateCountAlt(placementTarget3.getGridSlot(), ClickAction.PRIMARY, ContainerInput.PICKUP);
                           this.lockSlotBriefly(placementTarget3.getGridSlot());
                           pendingSplitTarget = placementTarget3;
                           NebulaChatLogger.logText(
                              "Auto Crafter", "Place-and-split: placed " + cursorCount + " in slot " + placementTarget3.getGridSlot() + ", will split next tick"
                           );
                           placementPhase = AutoCrafter.PlacementPhase.SPLIT_PICKUP;
                           clickCooldown.reset();
                        } else if (remainingNeeded2 == 1) {
                           SkyBlockMenuHelper.INSTANCE.updateCountAlt(placementTarget3.getGridSlot(), ClickAction.SECONDARY, ContainerInput.PICKUP);
                           this.lockSlotBriefly(placementTarget3.getGridSlot());
                           placementTarget3.setPlaced(placementTarget3.getPlaced() + 1);
                           int index9 = cursorCount;
                           cursorCount = index9 + -1;
                           this.markTargetFilled();
                           clickCooldown.reset();
                        } else {
                           SkyBlockMenuHelper.INSTANCE.updateCountAlt(placementTarget3.getGridSlot(), ClickAction.SECONDARY, ContainerInput.PICKUP);
                           this.lockSlotBriefly(placementTarget3.getGridSlot());
                           placementTarget3.setPlaced(placementTarget3.getPlaced() + 1);
                           int index10 = cursorCount;
                           cursorCount = index10 + -1;
                           if (placementTarget3.getRemainingNeeded() <= 0) {
                              this.markTargetFilled();
                           }

                           clickCooldown.reset();
                        }
                        break;
                     case 3:
                        if (pendingSplitTarget == null) {
                           placementPhase = AutoCrafter.PlacementPhase.DISTRIBUTE;
                           return;
                        }

                        AutoCrafter.PlacementTarget placementTarget4 = pendingSplitTarget;
                        int index11 = cursorCount;
                        SkyBlockMenuHelper.INSTANCE.updateCountAlt(placementTarget4.getGridSlot(), ClickAction.SECONDARY, ContainerInput.PICKUP);
                        this.lockSlotBriefly(placementTarget4.getGridSlot());
                        cursorCount = (index11 + 1) / 2;
                        int index12 = index11 / 2;
                        placementTarget4.setPlaced(placementTarget4.getPlaced() + index12);
                        int index13 = cursorCount;
                        int gridSlot2 = placementTarget4.getGridSlot();
                        int index14 = index13;
                        NebulaChatLogger.logText("Auto Crafter", "Split pickup: cursor=" + index14 + ", slot " + gridSlot2 + " keeps " + index12);
                        pendingSplitTarget = null;
                        placementPhase = AutoCrafter.PlacementPhase.DISTRIBUTE;
                        clickCooldown.reset();
                        break;
                     case 4:
                        if (cursorCount > 0) {
                           Iterable iterable3 = placementTargets;
                           int index15 = 0;
                           Iterator it2 = iterable3.iterator();

                           Object item2;
                           item2 = null;
                           while (it2.hasNext()) {

                              Object item3 = it2.next();
                              AutoCrafter.PlacementTarget placementTarget5 = (AutoCrafter.PlacementTarget)item3;
                              if (placementTarget5.isMinimumSatisfied() && placementTarget5.getPlaced() < 64) {
                                 item2 = item3;
                                 break;
                              }
                           }

                           AutoCrafter.PlacementTarget placementTarget6 = (AutoCrafter.PlacementTarget)item2;
                           if (placementTarget6 != null) {
                              SkyBlockMenuHelper.INSTANCE.updateCountAlt(placementTarget6.getGridSlot(), ClickAction.PRIMARY, ContainerInput.PICKUP);
                              this.lockSlotBriefly(placementTarget6.getGridSlot());
                              int index16 = placementTarget6.getPlaced() + cursorCount;
                              index15 = Math.min(64, index16);
                              cursorCount = Math.max(0, index16 - 64);
                              int placed = placementTarget6.getPlaced();
                              int gridSlot3 = placementTarget6.getGridSlot();
                              NebulaChatLogger.logText("Auto Crafter", "Topped up slot " + gridSlot3 + ": " + placed + " -> " + index15);
                              placementTarget6.setPlaced(index15);
                              clickCooldown.reset();
                              return;
                           }

                           SkyBlockMenuHelper.INSTANCE.updateCountAlt(pickedSourceSlot, ClickAction.PRIMARY, ContainerInput.PICKUP);
                           this.lockSlotBriefly(pickedSourceSlot);
                           NebulaChatLogger.logText("Auto Crafter", "Returned " + cursorCount + " to slot " + pickedSourceSlot);
                           cursorCount = 0;
                        }

                        if (this.hasRemainingPlacementWork()) {
                           placementPhase = AutoCrafter.PlacementPhase.PICKUP;
                        } else {
                           this.advanceToNextIngredient();
                        }

                        clickCooldown.reset();
                        break;
                     default:
                        throw new NoWhenBranchMatchedException();
                  }
               }
            }
         }
      }
   }

   @Subscribe
   public final void onInventoryClosed(InventoryEvent.InventoryClosed inventoryClosed) {
      if (this.isRunning()) {
         if (state == AutoCrafter.CraftState.CLOSING) {
            this.finishSuccess(completionMessage);
         } else {
            if (state != AutoCrafter.CraftState.CHECKING_CONTINUE
               && state != AutoCrafter.CraftState.SC_CHECKING
               && state != AutoCrafter.CraftState.SC_CLICKING_ITEM
               && state != AutoCrafter.CraftState.SC_WAITING_CRAFT_VIEW) {
               this.finishFailure("Crafting GUI was closed unexpectedly.");
            }
         }
      }
   }

   private boolean hasInventoryIngredients(CraftingRecipe craftingRecipe) {
      Map lookupMap = craftingRecipe.getLookupMap();

      for (Entry entry : ((Iterable<java.util.Map.Entry>)(lookupMap.entrySet()))) {
         String key = (String)entry.getKey();
         int idx = ((Number)entry.getValue()).intValue();
         int index = this.countInventoryItems(key);
         if (index < idx) {
            return false;
         }
      }

      return true;
   }

   private boolean hasRemainingPlacementWork() {
      Iterable iterable = placementTargets;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         for (Object item : iterable) {
            AutoCrafter.PlacementTarget placementTarget = (AutoCrafter.PlacementTarget)item;
            if (placementTarget.getRemainingNeeded() > 0) {
               return true;
            }
         }

         flag = false;
      }

      return flag;
   }

   private void tickCheckingContinue() {
      if (CooldownTimer.hasElapsedWithDefaults(clickCooldown, false, 1, null)) {
         if (activeRecipe == null) {
            this.finishSuccess("Recipe lost.");
         } else {
            CraftingRecipe craftingRecipe = activeRecipe;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               LocalPlayer player2 = player;
               if (!player2.containerMenu.getCarried().isEmpty()) {
                  if (!SkyBlockMenuHelper.INSTANCE.isMenuReady()) {
                     this.finishFailure("Not enough inventory space for " + craftingRecipe.getResultName() + ".");
                  } else {
                     clickCooldown.reset();
                  }
               } else if (targetAmount != Integer.MAX_VALUE && craftedCount >= targetAmount) {
                  completionMessage = "Finished crafting " + craftingRecipe.getResultName() + ".";
                  this.transitionTo(AutoCrafter.CraftState.CLOSING);
                  SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
               } else if (!this.hasContainerIngredients(craftingRecipe)) {
                  completionMessage = "Out of ingredients for " + craftingRecipe.getResultName() + ".";
                  this.transitionTo(AutoCrafter.CraftState.CLOSING);
                  SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
               } else {
                  this.transitionTo(AutoCrafter.CraftState.PLACING_ITEMS);
                  this.beginPlacementCycle();
                  clickCooldown.reset();
               }
            }
         }
      }
   }

   private Pair findAvailableIngredientSlot(String str) {

      for (IndexedValue indexed : ((Iterable<kotlin.collections.IndexedValue>)(SkyBlockMenuHelper.INSTANCE.getItemsAlt()))) {
         int idx = indexed.component1();
         ItemStack stack = (ItemStack)indexed.component2();
         if (!this.isSlotOnCooldown(idx) && !stack.isEmpty() && StringsKt.equals(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()), str, true)) {
            return TuplesKt.to(idx, stack.getCount());
         }
      }

      return null;
   }

   private void configureClickDelay(ClosedRange closedRange) {
      clickCooldown = new CooldownTimer(
         KotlinStdlib.durationUnbox((Duration)closedRange.getStart()),
         KotlinStdlib.durationZero(),
         KotlinStdlib.durationUnbox((Duration)RangesKt.coerceAtLeast(
               KotlinStdlib.durationBox(KotlinStdlib.durationMinus(KotlinStdlib.durationUnbox((Duration)closedRange.getEndInclusive()), KotlinStdlib.durationUnbox((Duration)closedRange.getStart()))),
               KotlinStdlib.durationBox(KotlinStdlib.durationZero())
            )),
         null
      );
   }

   public static final class PlacementTarget {
      public final int gridSlot;
      public final int needed;
      public int desired;
      public int placed;

      public PlacementTarget(int gridSlot2, int needed2, int desired2, int placed2) {
         this.gridSlot = gridSlot2;
         this.needed = needed2;
         this.desired = desired2;
         this.placed = placed2;
      }

      public PlacementTarget(int idx, int index, int offset, int step, int cursor, DefaultConstructorMarker defaultMarker) {
         if ((cursor & 4) != 0) {
            offset = index;
         }

         if ((cursor & 8) != 0) {
            step = 0;
         }

         this(idx, index, offset, step);
      }

      public final int getGridSlot() {
         return this.gridSlot;
      }

      public final int getNeeded() {
         return this.needed;
      }

      public final void setDesired(int desired2) {
         this.desired = desired2;
      }

      public final int getPlaced() {
         return this.placed;
      }

      public final void setPlaced(int placed2) {
         this.placed = placed2;
      }

      public final int getRemainingNeeded() {
         return Math.max(0, this.desired - this.placed);
      }

      public final boolean isMinimumSatisfied() {
         return this.placed >= this.needed;
      }

      @Override
      public String toString() {
         int placed2 = this.placed;
         int desired2 = this.desired;
         int needed2 = this.needed;
         int gridSlot2 = this.gridSlot;
         return "PlacementTarget(gridSlot=" + gridSlot2 + ", needed=" + needed2 + ", desired=" + desired2 + ", placed=" + placed2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.gridSlot);
         idx = idx * 31 + Integer.hashCode(this.needed);
         idx = idx * 31 + Integer.hashCode(this.desired);
         return idx * 31 + Integer.hashCode(this.placed);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AutoCrafter.PlacementTarget)) {
            return false;
         } else {
            AutoCrafter.PlacementTarget placementTarget = (AutoCrafter.PlacementTarget)other;
            if (this.gridSlot != placementTarget.gridSlot) {
               return false;
            } else if (this.needed != placementTarget.needed) {
               return false;
            } else {
               return !(this.desired != placementTarget.desired) && (this.placed == placementTarget.placed);
            }
         }
      }
   
      public PlacementTarget(int idx, int index) {
         this(idx, index, 0, 0, 12, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static enum PlacementPhase {
      PICKUP,
      DISTRIBUTE,
      SPLIT_PICKUP,
      RETURN_REMAINDER;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class WhenMappings {
      public static final int[] CRAFT_STATE_MAPPINGS;
      public static final int[] PLACEMENT_PHASE_MAPPINGS;

      static {
         int[] idxs = new int[AutoCrafter.CraftState.values().length];

         try {
            idxs[AutoCrafter.CraftState.WAITING_FOR_GUI.ordinal()] = 1;
         } catch (NoSuchFieldError ex) {
         }

         try {
            idxs[AutoCrafter.CraftState.PLACING_ITEMS.ordinal()] = 2;
         } catch (NoSuchFieldError ex2) {
         }

         try {
            idxs[AutoCrafter.CraftState.WAITING_RESULT.ordinal()] = 3;
         } catch (NoSuchFieldError ex3) {
         }

         try {
            idxs[AutoCrafter.CraftState.COLLECTING_RESULT.ordinal()] = 4;
         } catch (NoSuchFieldError ex4) {
         }

         try {
            idxs[AutoCrafter.CraftState.WAITING_CRAFT_CONFIRM.ordinal()] = 5;
         } catch (NoSuchFieldError ex5) {
         }

         try {
            idxs[AutoCrafter.CraftState.CHECKING_CONTINUE.ordinal()] = 6;
         } catch (NoSuchFieldError ex6) {
         }

         try {
            idxs[AutoCrafter.CraftState.SC_WAITING_RECIPE_MENU.ordinal()] = 7;
         } catch (NoSuchFieldError ex7) {
         }

         try {
            idxs[AutoCrafter.CraftState.SC_CLICKING_ITEM.ordinal()] = 8;
         } catch (NoSuchFieldError ex8) {
         }

         try {
            idxs[AutoCrafter.CraftState.SC_WAITING_CRAFT_VIEW.ordinal()] = 9;
         } catch (NoSuchFieldError ex9) {
         }

         try {
            idxs[AutoCrafter.CraftState.SC_CRAFTING.ordinal()] = 10;
         } catch (NoSuchFieldError ex10) {
         }

         try {
            idxs[AutoCrafter.CraftState.SC_WAITING_CRAFT_DONE.ordinal()] = 11;
         } catch (NoSuchFieldError ex11) {
         }

         try {
            idxs[AutoCrafter.CraftState.SC_CHECKING.ordinal()] = 12;
         } catch (NoSuchFieldError ex12) {
         }

         try {
            idxs[AutoCrafter.CraftState.OPENING_GUI.ordinal()] = 13;
         } catch (NoSuchFieldError ex13) {
         }

         try {
            idxs[AutoCrafter.CraftState.CLOSING.ordinal()] = 14;
         } catch (NoSuchFieldError ex14) {
         }

         CRAFT_STATE_MAPPINGS = idxs;
         idxs = new int[AutoCrafter.PlacementPhase.values().length];

         try {
            idxs[AutoCrafter.PlacementPhase.PICKUP.ordinal()] = 1;
         } catch (NoSuchFieldError ex15) {
         }

         try {
            idxs[AutoCrafter.PlacementPhase.DISTRIBUTE.ordinal()] = 2;
         } catch (NoSuchFieldError ex16) {
         }

         try {
            idxs[AutoCrafter.PlacementPhase.SPLIT_PICKUP.ordinal()] = 3;
         } catch (NoSuchFieldError ex17) {
         }

         try {
            idxs[AutoCrafter.PlacementPhase.RETURN_REMAINDER.ordinal()] = 4;
         } catch (NoSuchFieldError ex18) {
         }

         PLACEMENT_PHASE_MAPPINGS = idxs;
      }
   }

   public static enum CraftState {
      OPENING_GUI,
      WAITING_FOR_GUI,
      PLACING_ITEMS,
      WAITING_RESULT,
      COLLECTING_RESULT,
      WAITING_CRAFT_CONFIRM,
      CHECKING_CONTINUE,
      CLOSING,
      SC_WAITING_RECIPE_MENU,
      SC_CLICKING_ITEM,
      SC_WAITING_CRAFT_VIEW,
      SC_CRAFTING,
      SC_WAITING_CRAFT_DONE,
      SC_CHECKING;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

}
