package zip.nebula.client.feature.rift.navigation;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.IntIterator;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.inventoryqol.custom.AutoCrafter;
import zip.nebula.client.feature.inventoryqol.custom.AutoCrafterSettings;
import zip.nebula.client.skyblock.item.CraftingRecipe;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class RiftStorageDepositTask extends SubTaskBase {
   public static final RiftStorageDepositTask INSTANCE = new RiftStorageDepositTask();
   public static RiftStorageDepositTask.Target target;
   public static RiftStorageDepositTask.Settings settings;
   public static RiftStorageDepositTask.DepositState depositState = RiftStorageDepositTask.DepositState.None;
   public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(200, DurationUnit.MILLISECONDS));
   public static final CooldownTimer activeTimeoutTimer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
   public static final CooldownTimer currentTimeoutTimer = new CooldownTimer(DurationKt.toDuration(6, DurationUnit.SECONDS));
   public static boolean active;
   public static boolean currentActive;

   @Override
   public void stopTask() {
      AutoCrafter.INSTANCE.stopIfRunning();
      if (this.isRunning()) {
         this.setRunning(false);
         target = null;
         settings = null;
         this.handleRiftInventory(RiftStorageDepositTask.DepositState.None);
         active = false;
         currentActive = false;
         super.stopTask();
      }
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.handleTarget((RiftStorageDepositTask.Target)obj, (RiftStorageDepositTask.Settings)obj2);
   }

   private Integer resolveStorageDeposit() {
      Object list = target != null ? target.getItemNamesToStore() : null;
      if (list == null) {
         list = CollectionsKt.emptyList();
      }

      List list2 = ((List) list);
      if (list2.isEmpty()) {
         return null;
      } else {
         Iterable itemsAlt = SkyBlockMenuHelper.INSTANCE.getItemsAlt();
         Iterator it = itemsAlt.iterator();

         list = null;
         while (it.hasNext()) {

            Object obj = it.next();
            IndexedValue indexed = (IndexedValue)obj;
            ItemStack stack = (ItemStack)indexed.component2();
            boolean flag;
            if (stack.isEmpty()) {
               flag = false;
            } else {
               String str = NebulaRuntime.parseTextSecondary(stack.getHoverName().getString());
               Iterable iterable = list2;
               if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                  flag = false;
               } else {
                  Iterator it2 = iterable.iterator();

                  flag = false;
                  while (it2.hasNext()) {

                     Object item = it2.next();
                     String text = (String)item;
                     if (StringsKt.contains(str, text, true)) {
                        flag = true;
                        break;
                     }
                  }
               }
            }

            if (flag) {
               list = obj;
               break;
            }
         }

         Object indexed2 = (list);
         return indexed2 != null ? ((IndexedValue) indexed2).getIndex() : null;
      }
   }

   public static final Unit handleText(String str) {
      INSTANCE.handleRiftInventory(RiftStorageDepositTask.DepositState.OpenStorage);
      activeTimeoutTimer.reset();
      currentTimeoutTimer.reset();
      return Unit.INSTANCE;
   }

   public void handleTarget(RiftStorageDepositTask.Target target2, RiftStorageDepositTask.Settings settings2) {
      this.stopIfRunning();
      target = target2;
      settings = settings2;
      active = false;
      currentActive = false;
      this.setRunning(true);
      CraftingRecipe recipe = target2.getRecipe();
      String superCraftName = target2.getSuperCraftName();
      int idx;
      if (recipe != null) {
         idx = AutoCrafter.INSTANCE.getMaxCraftableCount(recipe);
      } else {
         idx = 0;
      }

      int index = idx;
      if (superCraftName != null && recipe != null && index > 0) {
         int countSecondary = SkyBlockMenuHelper.INSTANCE.getCountSecondary();
         if (countSecondary < target2.getMinEmptySlotsBeforeCraft()) {
            this.handleRiftInventory(RiftStorageDepositTask.DepositState.OpenStorage);
            activeTimeoutTimer.reset();
            currentTimeoutTimer.reset();
         } else {
            this.handleRiftInventory(RiftStorageDepositTask.DepositState.Craft);
            AutoCrafter.INSTANCE
               .startSupercraft(superCraftName, new AutoCrafterSettings(index, ((kotlin.jvm.functions.Function0) RiftStorageDepositTask::updateStorageDepositCached), ((kotlin.jvm.functions.Function1) str -> RiftStorageDepositTask.handleText((java.lang.String) str))));
         }
      } else {
         this.handleRiftInventory(RiftStorageDepositTask.DepositState.OpenStorage);
         activeTimeoutTimer.reset();
         currentTimeoutTimer.reset();
      }
   }

   private void updateStorageDeposit() {
      if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
         String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
         String str = textAlt != null ? NebulaRuntime.parseTextSecondary(textAlt) : null;
         if (!(str != null) || (!StringsKt.contains(str, "Rift Storage", true))) {
            if (active) {
               this.handleTextNow("Rift Storage closed unexpectedly.");
            } else {
               this.handleRiftInventory(RiftStorageDepositTask.DepositState.OpenStorage);
               currentTimeoutTimer.reset();
            }
         } else {
            Integer intVal = this.resolveStorageDeposit();
            if (intVal == null) {
               if (!currentActive
                  && (target != null ? target.getSuperCraftName() : null) != null
                  && (target != null ? target.getRecipe() : null) != null
                  && AutoCrafter.INSTANCE.getMaxCraftableCount(target.getRecipe()) <= 0) {
                  this.handleTextNow("No crafted items found to store.");
               } else {
                  this.handleRiftInventory(RiftStorageDepositTask.DepositState.Closing);
                  SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
               }
            } else if (this.shouldStorageDeposit()) {
               SkyBlockMenuHelper.INSTANCE.updateCountAlt(intVal, ClickAction.PRIMARY, ContainerInput.QUICK_MOVE);
               currentActive = true;
               timeoutTimer.reset();
            } else {
               String[] strs = new String[]{"Next Page"};
               Integer intVal2 = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs);
               if (intVal2 == null) {
                  this.updateStorageDepositFast();
               } else {
                  SkyBlockMenuHelper.INSTANCE.updateCountAlt(intVal2, ClickAction.PRIMARY, ContainerInput.PICKUP);
                  this.handleRiftInventory(RiftStorageDepositTask.DepositState.ClickNextPage);
                  timeoutTimer.reset();
               }
            }
         }
      }
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (this.isRunning()) {
         switch (depositState) {
            case None:
               break;
            case Craft:
               if (!AutoCrafter.INSTANCE.isRunning()) {
                  this.handleRiftInventory(RiftStorageDepositTask.DepositState.OpenStorage);
                  activeTimeoutTimer.reset();
                  currentTimeoutTimer.reset();
               }
               break;
            case OpenStorage:
               this.updateStorageDepositSafe();
               break;
            case StoreCurrentPage:
               this.updateStorageDeposit();
               break;
            case ClickNextPage:
               this.updateStorageDepositDirect();
               break;
            case Closing:
               if (MinecraftAccessor.getInstance().gui.screen() == null) {
                  this.updateStorageDepositNow();
               }
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }
   }

   private void updateStorageDepositNow() {
      Function0 action = settings != null ? settings.getCallback() : null;
      this.stopTask();
      if (action != null) {
         action.invoke();
      }
   }

   private void updateStorageDepositSafe() {
      String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
      String str = textAlt != null ? NebulaRuntime.parseTextSecondary(textAlt) : null;
      if ((str != null) && (StringsKt.contains(str, "Rift Storage", true))) {
         active = true;
         this.handleRiftInventory(RiftStorageDepositTask.DepositState.StoreCurrentPage);
         timeoutTimer.reset();
      } else if (MinecraftAccessor.getInstance().gui.screen() != null) {
         SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      } else if (CooldownTimer.hasElapsedWithDefaults(currentTimeoutTimer, false, 1, null)) {
         this.handleTextNow("Timed out opening Rift Storage.");
      } else {
         if (activeTimeoutTimer.hasElapsed(true)) {
            NebulaChatLogger.valueWithDefaults("/storage", false, 2, null);
         }
      }
   }

   private void handleTextNow(String str) {
      Function1 callback = settings != null ? settings.getFailCallback() : null;
      this.stopTask();
      if (callback != null) {
         callback.invoke(str);
      }
   }

   private void updateStorageDepositDirect() {
      if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
         this.handleRiftInventory(RiftStorageDepositTask.DepositState.StoreCurrentPage);
         timeoutTimer.reset();
      }
   }

   private void updateStorageDepositFast() {
      Function0 action = settings != null ? settings.getFullStorageCallback() : null;
      this.stopTask();
      if (action != null) {
         action.invoke();
      }
   }

   public static final Unit updateStorageDepositCached() {
      INSTANCE.handleRiftInventory(RiftStorageDepositTask.DepositState.OpenStorage);
      activeTimeoutTimer.reset();
      currentTimeoutTimer.reset();
      return Unit.INSTANCE;
   }

   private boolean shouldStorageDeposit() {
      int count = SkyBlockMenuHelper.INSTANCE.getCount();
      List items = SkyBlockMenuHelper.INSTANCE.getItems();
      if (items == null) {
         return false;
      } else {
         List list = items;
         Iterable iterable = RangesKt.until(0, count);
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            while (it.hasNext()) {
               int idx = ((IntIterator)it).nextInt();
               ItemStack orNull = (ItemStack)CollectionsKt.getOrNull(list, idx);
               if ((orNull != null) && (orNull.isEmpty())) {
                  return true;
               }
            }

            flag = false;
         }

         return flag;
      }
   }

   private void handleRiftInventory(RiftStorageDepositTask.DepositState depositState2) {
      if (depositState != depositState2) {
         NebulaChatLogger.logText("Rift Inventory Maintenance", depositState + " -> " + depositState2);
      }

      depositState = depositState2;
   }

   

   public static enum DepositState {
      None,
      Craft,
      OpenStorage,
      StoreCurrentPage,
      ClickNextPage,
      Closing;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class Target {
      public final List itemNamesToStore;
      public final String superCraftName;
      public final CraftingRecipe recipe;
      public final int minEmptySlotsBeforeCraft;
      public static final int COUNTER = CraftingRecipe.STABILITY_FLAGS;

      public final List getItemNamesToStore() {
         return this.itemNamesToStore;
      }

      public final String getSuperCraftName() {
         return this.superCraftName;
      }

      public final CraftingRecipe getRecipe() {
         return this.recipe;
      }

      public Target(List itemNamesToStore2, String superCraftName2, CraftingRecipe recipe2, int minEmptySlotsBeforeCraft2) {
         this.itemNamesToStore = itemNamesToStore2;
         this.superCraftName = superCraftName2;
         this.recipe = recipe2;
         this.minEmptySlotsBeforeCraft = minEmptySlotsBeforeCraft2;
      }

      public Target(List list, String str, CraftingRecipe craftingRecipe, int idx, int index, DefaultConstructorMarker defaultMarker) {
         if ((index & 2) != 0) {
            str = null;
         }

         if ((index & 4) != 0) {
            craftingRecipe = null;
         }

         if ((index & 8) != 0) {
            idx = 2;
         }

         this(list, str, craftingRecipe, idx);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof RiftStorageDepositTask.Target)) {
            return false;
         } else {
            RiftStorageDepositTask.Target target2 = (RiftStorageDepositTask.Target)other;
            if (!Objects.equals(this.itemNamesToStore, target2.itemNamesToStore)) {
               return false;
            } else if (!Objects.equals(this.superCraftName, target2.superCraftName)) {
               return false;
            } else {
               return (Objects.equals(this.recipe, target2.recipe)) && (this.minEmptySlotsBeforeCraft == target2.minEmptySlotsBeforeCraft);
            }
         }
      }

      @Override
      public String toString() {
         int minEmptySlotsBeforeCraft2 = this.minEmptySlotsBeforeCraft;
         CraftingRecipe recipe2 = this.recipe;
         String superCraftName2 = this.superCraftName;
         List itemNamesToStore2 = this.itemNamesToStore;
         return "Target(itemNamesToStore=" + itemNamesToStore2 + ", superCraftName=" + superCraftName2 + ", recipe=" + recipe2 + ", minEmptySlotsBeforeCraft=" + minEmptySlotsBeforeCraft2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.itemNamesToStore.hashCode();
         idx = idx * 31 + (this.superCraftName == null ? 0 : this.superCraftName.hashCode());
         idx = idx * 31 + (this.recipe == null ? 0 : this.recipe.hashCode());
         return idx * 31 + Integer.hashCode(this.minEmptySlotsBeforeCraft);
      }

      public final int getMinEmptySlotsBeforeCraft() {
         return this.minEmptySlotsBeforeCraft;
      }
   
      public Target(java.util.List list, String str, CraftingRecipe craftingRecipe) {
         this(list, str, craftingRecipe, 0, 8, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static final class Settings {
      public final Function0 callback;
      public final Function1 failCallback;
      public final Function0 fullStorageCallback;

      public final Function1 getFailCallback() {
         return this.failCallback;
      }

      public final Function0 getFullStorageCallback() {
         return this.fullStorageCallback;
      }

      public Settings() {
         this(null, null, null, 7, null);
      }

      public Settings(Function0 callback2, Function1 failCallback2, Function0 fullStorageCallback2) {
         this.callback = callback2;
         this.failCallback = failCallback2;
         this.fullStorageCallback = fullStorageCallback2;
      }

      public Settings(Function0 action, Function1 callback2, Function0 action2, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            action = null;
         }

         if ((idx & 2) != 0) {
            callback2 = null;
         }

         if ((idx & 4) != 0) {
            action2 = null;
         }

         this(action, callback2, action2);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof RiftStorageDepositTask.Settings)) {
            return false;
         } else {
            RiftStorageDepositTask.Settings settings2 = (RiftStorageDepositTask.Settings)other;
            if (!Objects.equals(this.callback, settings2.callback)) {
               return false;
            } else {
               return (Objects.equals(this.failCallback, settings2.failCallback)) && (Objects.equals(this.fullStorageCallback, settings2.fullStorageCallback));
            }
         }
      }

      @Override
      public String toString() {
         Function0 fullStorageCallback2 = this.fullStorageCallback;
         Function1 failCallback2 = this.failCallback;
         Function0 callback2 = this.callback;
         return "Settings(callback=" + callback2 + ", failCallback=" + failCallback2 + ", fullStorageCallback=" + fullStorageCallback2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.callback == null ? 0 : this.callback.hashCode();
         idx = idx * 31 + (this.failCallback == null ? 0 : this.failCallback.hashCode());
         return idx * 31 + (this.fullStorageCallback == null ? 0 : this.fullStorageCallback.hashCode());
      }

      public final Function0 getCallback() {
         return this.callback;
      }
   }
}
