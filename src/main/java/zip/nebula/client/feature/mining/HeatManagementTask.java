package zip.nebula.client.feature.mining;

import dev.obliqa.ObliqaBootstrapGuard;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeAlertEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class HeatManagementTask extends SubTaskBase {
   public static final HeatManagementTask INSTANCE = new HeatManagementTask();
   public static final Regex HEAT_PATTERN = new Regex("Heat:\\s*(\\d+)");
   public static List items;
   public static int count = -1;
   public static HeatManagementTask.Settings settings;
   public static HeatManagementTask.BuyOption currentBuyOption = HeatManagementTask.BuyOption.BUY;
   public static boolean enabled;
   public static int tickCounter;
   public static int countPrimary = -1;
   public static boolean enabledPrimary;
   public static final CooldownTimer context = new CooldownTimer(DurationKt.toDuration(300, DurationUnit.MILLISECONDS));
   public static final CooldownTimer contextPrimary = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));
   public static final CooldownTimer contextSecondary = new CooldownTimer(DurationKt.toDuration(1800, DurationUnit.MILLISECONDS));

   private void updateState() {
      Runnable task = settings != null ? settings.getOnComplete() : null;
      this.stopTask();
      SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      NebulaChatLogger.processText("Heat Management", "Cooling complete.");
      if (task != null) {
         task.run();
      }
   }

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
         if (countPrimary != -1) {
            HotbarSlotStack.INSTANCE.processCount(countPrimary, "heatmanagement-waterbottle");
         }

         this.setRunning(false);
         settings = null;
         currentBuyOption = HeatManagementTask.BuyOption.BUY;
         enabled = false;
         tickCounter = 0;
         countPrimary = -1;
         enabledPrimary = false;
         super.stopTask();
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfcdbb0} ({@code Java_zip_nebula_client_llIllIIIIIIllIIIlIlllllIIIlIllIllIIllllllllIIIllIIlllIIIIllllIIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/llIllIIIIIIllIIIlIlllllIIIlIllIllIIllllllllIIIllIIlllIIIIllllIIl}
    * @jniSymbol {@code IllIlIlIllllIIllllllIIllIIIIIlIIIlIlIIlIlllllllllllIIlIIIlIlIlII}
    */
   @Override
   public native void startTask(Object obj, Object obj2);

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.isRunning()) {
         switch (currentBuyOption) {
            case BUY:
               this.updateStateSecondary();
               break;
            case DRINK:
               this.updateStateFallback();
               break;
            case SELL:
               this.updateStateExtra();
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }
   }

   private int getCount() {

      for (int i = 0; i < 8; i++) {
         if (MinecraftAccessor.getPlayer().getInventory().getItem(i).isEmpty()) {
            return i;
         }
      }

      for (int j = 0; j < 8; j++) {
         if (MinecraftAccessor.getPlayer().getInventory().getItem(j).getHoverName().getString().contains("Glass Bottle")) {
            return j;
         }
      }

      return 7;
   }

   public static final Unit runCallback() {
      context.reset();
      return Unit.INSTANCE;
   }

   public final boolean canHandleCount(int idx) {
      if (this.isRunning()) {
         return false;
      } else {
         return !(SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS) && (this.getCountPrimary() >= idx);
      }
   }

   private void updateStatePrimary() {
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if (activeMacro != null) {
         MacroBase macroBase = activeMacro;
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macroBase, MacroLifecycleManager.Mode.ERROR);
      }
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (this.isRunning()) {
         if (NebulaRuntime.parseTextSecondary(receive.getMessage().getString()).contains("You have not added this Contact to your Abiphone!")) {
            this.handleHeatManagement("Alchemist not in Abiphone contacts!");
         }
      }
   }

   public final int getCountPrimary() {
      List secondaryItems = TabListStateTracker.INSTANCE.getSecondaryItems();
      if (items == secondaryItems) {
         return count;
      } else {
         items = secondaryItems;
         count = -1;

         for (String str : ((Iterable<java.lang.String>)(secondaryItems))) {
            MatchResult match = KotlinStringUtils.regexFind(HEAT_PATTERN, StringsKt.trim(NebulaRuntime.parseTextPrimary(NebulaRuntime.parseTextSecondary(str))).toString());
            if (match != null) {
               Integer parsedInt = StringsKt.toIntOrNull((String)match.getGroupValues().get(1));
               if (parsedInt != null) {
                  count = parsedInt;
                  break;
               }
            }
         }

         return count;
      }
   }

   @Subscribe
   private void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
      if (this.isRunning() && enabled) {
         if (currentBuyOption == HeatManagementTask.BuyOption.SELL
            && !NebulaRuntime.parseTextSecondary(inventoryOpened.getInventory().getText()).contains("Trades")) {
            this.handleHeatManagement("Wrong GUI opened.");
         } else {
            enabled = false;
            context.reset();
         }
      }
   }

   private void updateStateSecondary() {
      if (enabled) {
         if (CooldownTimer.hasElapsedWithDefaults(contextPrimary, false, 1, null)) {
            this.handleHeatManagement("Alchemist GUI did not open.");
         }
      } else if (CooldownTimer.hasElapsedWithDefaults(context, false, 1, null)) {
         if (SkyBlockMenuHelper.INSTANCE.getTextAlt() != null) {
            if (tickCounter >= settings.getBottleCount()) {
               SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
               context.reset();
               currentBuyOption = HeatManagementTask.BuyOption.DRINK;
            } else {
               String[] strs = new String[]{"Water Bottle"};
               Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs);
               if (intVal != null) {
                  int idx = intVal;
                  SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, idx, ClickAction.PRIMARY, null, 4, null);
                  int index = tickCounter++;
                  context.shiftMarkForward(DurationKt.toDuration(700, DurationUnit.MILLISECONDS));
               } else {
                  this.handleHeatManagement("Water Bottle not found in shop!");
               }
            }
         }
      }
   }

   private Integer getIndex() {
      List itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();

      for (int i = 9; i < 36; i++) {
         ItemStack orNull = (ItemStack)CollectionsKt.getOrNull(itemsFallback, i);
         if (orNull != null) {
            ItemStack stack = orNull;
            if (!stack.isEmpty() && stack.getHoverName().getString().contains("Water Bottle")) {
               return i;
            }
         }
      }

      return null;
   }

   @Subscribe
   private void onInventoryClosed(InventoryEvent.InventoryClosed inventoryClosed) {
      if (this.isRunning() && !enabled) {
         switch (currentBuyOption) {
            case BUY:
               if (!inventoryClosed.isReopenSameInv() && tickCounter < settings.getBottleCount()) {
                  this.handleHeatManagement("GUI closed unexpectedly.");
               }
            case DRINK:
            default:
               break;
            case SELL:
               if (!inventoryClosed.isReopenSameInv()) {
                  this.handleHeatManagement("Trades GUI closed unexpectedly.");
               }
         }
      }
   }

   private void handleHeatManagement(String str) {
      this.stopTask();
      SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      NebulaChatLogger.processTextSecondary("Heat Management", str);
      this.updateStatePrimary();
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfcdbb0}
    * JNI Export: {@code Java_zip_nebula_client_llIllIIIIIIllIIIlIlllllIIIlIllIllIIllllllllIIIllIIlllIIIIllllIIl__00024obliqa}
    * Original Class: {@code zip/nebula/client/llIllIIIIIIllIIIlIlllllIIIlIllIllIIllllllllIIIllIIlllIIIIllllIIl}
    */
   private static native void $obliqa();

   @Subscribe(
      priority = 100
   )
   private void onFailsafeAlertEvent(FailsafeAlertEvent failsafeAlertEvent) {
      if (!failsafeAlertEvent.isCancelled() && failsafeAlertEvent.getSeverity() != FailsafeAlertEvent.Severity.Griefing) {
         this.stopIfRunning();
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfcdbb0} ({@code Java_zip_nebula_client_llIllIIIIIIllIIIlIlllllIIIlIllIllIIllllllllIIIllIIlllIIIIllllIIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/llIllIIIIIIllIIIlIlllllIIIlIllIllIIllllllllIIIllIIlllIIIIllllIIl}
    * @jniSymbol {@code IlIllllIlIlllIllllllIlIlIIlIllIlllIllIlIlllIllIIIlIlIIlllIlIIIII}
    */
   public native void executeNativeUnit(Unit unit, HeatManagementTask.Settings settings2);

   private void updateStateFallback() {
      if (CooldownTimer.hasElapsedWithDefaults(context, false, 1, null)) {
         if (enabledPrimary) {
            InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyUse);
            if (CooldownTimer.hasElapsedWithDefaults(contextSecondary, false, 1, null)) {
               InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
               enabledPrimary = false;
               context.reset();
            }
         } else {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            ItemStack stack = player != null ? player.getMainHandItem() : null;
            if (stack != null
               && !stack.isEmpty()
               && stack.getHoverName().getString().contains("Water Bottle")) {
               InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyUse);
               contextSecondary.reset();
               enabledPrimary = true;
            } else {
               String[] strs = new String[]{"Water Bottle"};
               Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountExtra(strs);
               if (intVal != null) {
                  countPrimary = intVal;
                  HotbarSlotStack.INSTANCE.processCount(intVal, "heatmanagement-waterbottle", ((kotlin.jvm.functions.Function0) HeatManagementTask::runCallback));
               } else {
                  Integer index = this.getIndex();
                  if (index != null) {
                     if (MinecraftAccessor.getInstance().gui.screen() == null) {
                        InputController.INSTANCE.clickKey(MinecraftAccessor.getInstance().options.keyInventory);
                        context.reset();
                     } else if (MinecraftAccessor.getInstance().gui.screen() instanceof InventoryScreen) {
                        int count2 = this.getCount();
                        SkyBlockMenuHelper.INSTANCE.updateCount(index, count2, ContainerInput.SWAP);
                        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                        context.reset();
                     } else {
                        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                        context.reset();
                     }
                  } else {
                     if (countPrimary != -1) {
                        HotbarSlotStack.INSTANCE.processCount(countPrimary, "heatmanagement-waterbottle");
                     }

                     countPrimary = -1;
                     Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
                     boolean flag;
                     if (itemsFallback instanceof Collection && ((Collection)itemsFallback).isEmpty()) {
                        flag = false;
                     } else {
                        Iterator it = itemsFallback.iterator();

                        flag = false;
                        while (it.hasNext()) {

                           Object obj = it.next();
                           ItemStack stack2 = (ItemStack)obj;
                           if (!stack2.isEmpty()
                              && stack2.getHoverName().getString().contains("Glass Bottle")) {
                              flag = true;
                              break;
                           }
                        }
                     }

                     boolean matched = flag;
                     if (matched) {
                        currentBuyOption = HeatManagementTask.BuyOption.SELL;
                        NebulaChatLogger.valueWithDefaults("/trades", false, 2, null);
                        enabled = true;
                        contextPrimary.reset();
                     } else {
                        this.updateState();
                     }
                  }
               }
            }
         }
      }
   }

   private void updateStateExtra() {
      Object obj = null;
      if (enabled) {
         if (CooldownTimer.hasElapsedWithDefaults(contextPrimary, false, 1, null)) {
            this.handleHeatManagement("Trades GUI did not open.");
         }
      } else if (CooldownTimer.hasElapsedWithDefaults(context, false, 1, null)) {
         boolean flag;
         label59: {
            String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
            if (textAlt != null) {
               String str = NebulaRuntime.parseTextSecondary(textAlt);
               if (str != null) {
                  flag = str.contains("Trades");
                  break label59;
               }
            }

            flag = false;
         }

         if (flag) {
            Iterable itemsAlt = SkyBlockMenuHelper.INSTANCE.getItemsAlt();
            Iterator it = itemsAlt.iterator();

            obj = null;
            while (it.hasNext()) {
                  Object item = it.next();
                  IndexedValue indexed = (IndexedValue)item;
                  if (!NebulaRuntime.parseTextSecondary(((ItemStack)indexed.getValue()).getHoverName().getString()).contains("Glass Bottle")) {
                     continue;
                  }

                  obj = item;
                  break;
               }

            IndexedValue indexed2 = (IndexedValue)obj;
            Integer intVal = indexed2 != null ? indexed2.getIndex() : null;
            if (intVal == null) {
               this.updateState();
            } else {
               SkyBlockMenuHelper.INSTANCE.updateCountAlt(intVal, ClickAction.PRIMARY, ContainerInput.PICKUP);
               context.shiftMarkForward(DurationKt.toDuration(300, DurationUnit.MILLISECONDS));
            }
         }
      }
   }

   public static enum BuyOption {
      BUY,
      DRINK,
      SELL;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   

   public static final class Settings {
      public final int heatThreshold;
      public final int bottleCount;
      public final Runnable onComplete;
      public static final int COUNT = 8;

      public final int getHeatThreshold() {
         return this.heatThreshold;
      }

      public final int getBottleCount() {
         return this.bottleCount;
      }

      public final Runnable getOnComplete() {
         return this.onComplete;
      }

      public Settings(int heatThreshold2, int bottleCount2, Runnable onComplete2) {
         this.heatThreshold = heatThreshold2;
         this.bottleCount = bottleCount2;
         this.onComplete = onComplete2;
      }

      public Settings(int idx, int index, Runnable task, int offset, DefaultConstructorMarker defaultMarker) {
         if ((offset & 4) != 0) {
            task = null;
         }

         this(idx, index, task);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof HeatManagementTask.Settings)) {
            return false;
         } else {
            HeatManagementTask.Settings settings2 = (HeatManagementTask.Settings)other;
            if (this.heatThreshold != settings2.heatThreshold) {
               return false;
            } else {
               return !(this.bottleCount != settings2.bottleCount) && (Objects.equals(this.onComplete, settings2.onComplete));
            }
         }
      }

      @Override
      public String toString() {
         Runnable onComplete2 = this.onComplete;
         int bottleCount2 = this.bottleCount;
         int heatThreshold2 = this.heatThreshold;
         return "Settings(heatThreshold=" + heatThreshold2 + ", bottleCount=" + bottleCount2 + ", onComplete=" + onComplete2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.heatThreshold);
         idx = idx * 31 + Integer.hashCode(this.bottleCount);
         return idx * 31 + (this.onComplete == null ? 0 : this.onComplete.hashCode());
      }
   
      public Settings(int idx, int index) {
         this(idx, index, (Runnable) null, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
