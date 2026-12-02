package zip.nebula.client.feature.mining;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.Regex;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.NonNullList;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.FailsafeEvents.FailsafeAlertEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarFailureReason;
import zip.nebula.client.feature.economy.bazaar.BazaarOrderSide;
import zip.nebula.client.feature.economy.bazaar.BazaarSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarTarget;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.world.item.Items;
public final class AutoDrillRefuelTask extends SubTaskBase {
   public static final AutoDrillRefuelTask INSTANCE = new AutoDrillRefuelTask();
   public static final List items = CollectionsKt.listOf(BazaarAutomationManager.INSTANCE);
   public static AutoDrillRefuelTask.Settings settings;
   public static int count = -1;
   public static String label = "";
   public static boolean enabled;
   public static boolean enabledPrimary;
   public static boolean enabledSecondary;
   public static boolean enabledFallback;
   public static boolean enabledExtra;
   public static volatile boolean enabledAux;
   public static long lastTimestampMs;
   public static final CooldownTimer context = new CooldownTimer(DurationKt.toDuration(700, DurationUnit.MILLISECONDS));
   public static final CooldownTimer contextPrimary = new CooldownTimer(DurationKt.toDuration(7, DurationUnit.SECONDS));
   public static final String[] labelArray;
   public static final Regex MATCH_PATTERN = new Regex(
      "(?:\\b0/\\S+\\s+Drill Fuel\\b|^Your .+ is (?:close to )?empty! Refuel it by talking to a Drill Mechanic!$)"
   );

   private void updateState() {
      int idx = 0;
      List items2 = SkyBlockMenuHelper.INSTANCE.getItems();
      if (items2 != null) {
         List list = items2;
         int index = 0;
         Iterator it = list.iterator();

         idx = -1;
         while (it.hasNext()) {

            Object obj = it.next();
            ItemStack stack = (ItemStack)obj;
            if (NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()).contains("Jotraeline")) {
               idx = index;
               break;
            }

            index++;
         }

         int index2 = idx;
         if (index2 == -1) {
            this.handleAutoRefuel("Jotraeline not in contacts!");
         } else {
            SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, index2, ClickAction.PRIMARY, null, 4, null);
            context.reset();
            enabledPrimary = true;
            contextPrimary.reset();
         }
      }
   }

   @Override
   public void stopTask() {
      if (!this.isRunning()) {
         enabledAux = false;
      } else {
         this.setRunning(false);
         lastTimestampMs = System.currentTimeMillis();
         settings = null;
         count = -1;
         label = "";
         enabled = false;
         enabledPrimary = false;
         enabledSecondary = false;
         enabledFallback = false;
         enabledExtra = false;
         enabledAux = false;
         super.stopTask();
      }
   }

   private void updateStatePrimary() {
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if (activeMacro != null) {
         MacroBase macroBase = activeMacro;
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macroBase, MacroLifecycleManager.Mode.ERROR);
      }
   }

   private static final void updateStateSecondary() {
      INSTANCE.handleAbiphone();
      enabled = false;
      enabledPrimary = true;
      contextPrimary.reset();
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.executeNativeUnit((Unit)obj, (AutoDrillRefuelTask.Settings)obj2);
   }

   private void handleAutoRefuel() {
      NebulaChatLogger.logText("Auto Refuel", "Picking up refueled drill");
      SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, 13, ClickAction.PRIMARY, null, 4, null);
      context.reset();
      enabledFallback = true;
   }

   @Override
   public List getActiveListeners() {
      return items;
   }

   @Subscribe(
      priority = 100
   )
   public final void onFailsafeAlertEvent(FailsafeAlertEvent failsafeAlertEvent) {
      if (!failsafeAlertEvent.isCancelled() && failsafeAlertEvent.getSeverity() != FailsafeAlertEvent.Severity.Griefing) {
         this.stopIfRunning();
      }
   }

   private void updateStateFallback() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         AbstractContainerMenu containerMenu = player.containerMenu;
         if (containerMenu != null) {
            NonNullList slots = containerMenu.slots;
            if (slots != null) {
               Iterable iterable = slots;
               Iterator it = iterable.iterator();

               Object obj;
               Slot slot;
               Container container;
               LocalPlayer player2;
               do {
                  if (!it.hasNext()) {
                     throw new NoSuchElementException("Collection contains no element matching the predicate.");
                  }

                  obj = it.next();
                  slot = (Slot)obj;
                  container = slot.container;
                  player2 = MinecraftAccessor.getPlayer();
               } while (!Objects.equals(container, player2 != null ? player2.getInventory() : null) || slot.getContainerSlot() != count);

               Slot slot2 = (Slot)obj;
               if (slot2 != null) {
                  int index = slot2.index;
                  NebulaChatLogger.logText("Auto Refuel", "Placing drill back (slot " + index + ")");
                  SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, index, ClickAction.PRIMARY, null, 4, null);
                  context.reset();
                  enabledFallback = false;
                  enabledSecondary = true;
                  return;
               }
            }
         }
      }

      this.handleAutoRefuel("Original drill slot not found!");
   }

   private void handleAutoRefuel(String str) {
      this.stopTask();
      SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      NebulaChatLogger.processTextSecondary("Auto Refuel", str);
      this.updateStatePrimary();
   }

   private void updateStateExtra() {
      String fuelId = settings.getFuelId();
      Iterable itemsAlt = SkyBlockMenuHelper.INSTANCE.getItemsAlt();
      Iterator it = itemsAlt.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            IndexedValue indexed = (IndexedValue)item;
            if (fuelId.length() == 0
               ? !ArraysKt.contains(labelArray, SkyBlockItemUtils.resolveText((ItemStack)indexed.getValue()))
               : !Objects.equals(SkyBlockItemUtils.resolveText((ItemStack)indexed.getValue()), fuelId)) {
               continue;
            }

            obj = item;
            break;
         }

      IndexedValue indexed2 = (IndexedValue)obj;
      if (indexed2 != null) {
         int index = indexed2.getIndex();
         NebulaChatLogger.logText("Auto Refuel", "Inserting fuel (slot " + index + ")");
         SkyBlockMenuHelper.INSTANCE.updateCountAlt(index, ClickAction.PRIMARY, ContainerInput.QUICK_MOVE);
         context.reset();
      } else {
         this.handleAutoRefuel("Fuel not found in inventory!");
      }
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (this.isRunning()) {
         if (NebulaRuntime.parseTextSecondary(receive.getMessage().getString()).contains("You have not added this Contact to your Abiphone!")) {
            this.handleAutoRefuel("Jotraeline not in Abiphone contacts!");
         }
      }
   }

   private void handleAbiphone() {
      if (SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
         if (SkyBlockMenuHelper.INSTANCE.resolveCount("ABIPHONE", true) == 0) {
            this.handleAutoRefuel("No Abiphone in inventory!");
            return;
         }

         NebulaChatLogger.valueWithDefaults("/call jotraeline", false, 2, null);
      } else {
         String[] strs = new String[]{"Abiphone"};
         Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
         if (intVal == null) {
            this.handleAutoRefuel("Abiphone not in hotbar!");
            return;
         }

         int idx = intVal;
         HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, idx, false, ((kotlin.jvm.functions.Function0) AutoDrillRefuelTask::runCallback), 2, null);
      }
   }

   @Subscribe
   public final void onInventoryClosed(InventoryEvent.InventoryClosed inventoryClosed) {
      if (this.isRunning() && !enabled && !enabledPrimary) {
         if (!inventoryClosed.isReopenSameInv()) {
            this.handleAutoRefuel("GUI closed unexpectedly.");
         }
      }
   }

   public final boolean canHandleLabel(String str) {
      return MATCH_PATTERN.containsMatchIn(str);
   }

   private void updateStateAux() {
      Runnable task = settings != null ? settings.getOnComplete() : null;
      this.stopTask();
      SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      NebulaChatLogger.processText("Auto Refuel", "Refuel complete.");
      if (task != null) {
         task.run();
      }
   }

   @Subscribe
   public final void onReceiveAlt(PacketEvent.Receive receive) {
      Packet packet = receive.getPacket();
      if (packet instanceof ClientboundSystemChatPacket) {
         ClientboundSystemChatPacket clientboundSystemChatPacket = (packet instanceof ClientboundSystemChatPacket ? (ClientboundSystemChatPacket)packet : null);
         if (this.canHandleLabel(NebulaRuntime.parseTextSecondary(clientboundSystemChatPacket.content().getString()))) {
            enabledAux = true;
         }
      }
   }

   static {
      String[] strs = new String[]{"VOLTA", "OIL_BARREL", "GOBLIN_EGG", "BIOFUEL"};
      labelArray = strs;
   }

@Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (this.isRunning()) {
         if (!enabled) {
            if (enabledPrimary) {
               if (CooldownTimer.hasElapsedWithDefaults(contextPrimary, false, 1, null)) {
                  this.handleAutoRefuel("GUI did not open in time.");
               }
            } else if (CooldownTimer.hasElapsedWithDefaults(context, false, 1, null)) {
               String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
               if (textAlt != null) {
                  textAlt = NebulaRuntime.parseTextSecondary(textAlt);
                  if (textAlt != null) {
                     String str = textAlt;
                     if (str.contains("Abiphone")) {
                        this.updateState();
                     } else if (str.contains("Drill Anvil")) {
                        this.updateStateAlt();
                     }

                     return;
                  }
               }
            }
         }
      }
   }

   public void executeNativeUnit(Unit unit, AutoDrillRefuelTask.Settings settings2) {
      String fuelId = settings2.getFuelId();
      int fuelCount = 0;
      if (fuelId.length() == 0) {
         for (String candidateFuel : labelArray) {
            fuelCount += SkyBlockMenuHelper.INSTANCE.resolveCount(candidateFuel, true);
         }
      } else {
         fuelCount = SkyBlockMenuHelper.INSTANCE.resolveCount(fuelId, true);
      }

      if (fuelCount <= 0 && !settings2.isAutoBuy()) {
         this.handleAutoRefuel("No fuel in inventory!");
         return;
      }

      LocalPlayer player = MinecraftAccessor.getPlayer();
      ItemStack drillStack = player != null ? player.getInventory().getItem(settings2.getDrillSlot()) : ItemStack.EMPTY;
      String drillId = SkyBlockItemUtils.resolveText(drillStack);
      if (drillId.length() == 0) {
         this.handleAutoRefuel("Drill not found in inventory!");
         return;
      }

      settings = settings2;
      count = settings2.getDrillSlot();
      label = drillId;
      this.setRunning(true);
      NebulaChatLogger.processText("Auto Refuel", "Starting refuel...");
      if (fuelCount <= 0) {
         String bazaarFuelName = switch (fuelId) {
            case "VOLTA" -> "Volta";
            case "GOBLIN_EGG" -> "Goblin Egg";
            case "BIOFUEL" -> "Biofuel";
            default -> "Oil Barrel";
         };
         enabled = true;
         BazaarAutomationManager.INSTANCE.start(
            new BazaarTarget(bazaarFuelName, BazaarOrderSide.BUY, 1),
            new BazaarSettings(
               (Runnable)AutoDrillRefuelTask::updateStateSecondary,
               (Function1)(reason -> AutoDrillRefuelTask.onBazaarFailureReason((BazaarFailureReason)reason))
            )
         );
      } else {
         this.handleAbiphone();
         enabled = false;
         enabledPrimary = true;
         contextPrimary.reset();
      }
   }

   public final boolean canHandleCount(int idx) {
      if (this.isRunning()) {
         return false;
      } else if (enabledAux) {
         return true;
      } else {
         long extendedTimestamp = ActionBarStatsParser.INSTANCE.getExtendedTimestamp();
         if (extendedTimestamp > lastTimestampMs && System.currentTimeMillis() - extendedTimestamp <= 3000L) {
            int normalizedCount = ActionBarStatsParser.INSTANCE.getNormalizedCount();
            return !(normalizedCount <= 0) && ((long)ActionBarStatsParser.INSTANCE.getFilteredCount() * 100L <= (long)normalizedCount * (long)idx);
         } else {
            return false;
         }
      }
   }

   private void updateStateNext() {
      if (count < 0) {
         this.handleAutoRefuel("Drill not found in inventory!");
      } else {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            AbstractContainerMenu containerMenu = player.containerMenu;
            if (containerMenu != null) {
               NonNullList slots = containerMenu.slots;
               if (slots != null) {
                  Iterable iterable = slots;
                  Iterator it = iterable.iterator();

                  Object obj;
                  Slot slot;
                  Container container;
                  LocalPlayer player2;
                  do {
                     if (!it.hasNext()) {
                        throw new NoSuchElementException("Collection contains no element matching the predicate.");
                     }

                     obj = it.next();
                     slot = (Slot)obj;
                     container = slot.container;
                     player2 = MinecraftAccessor.getPlayer();
                  } while (!Objects.equals(container, player2 != null ? player2.getInventory() : null) || slot.getContainerSlot() != count);

                  Slot slot2 = (Slot)obj;
                  if (slot2 != null) {
                     int index = slot2.index;
                     NebulaChatLogger.logText("Auto Refuel", "Inserting drill (slot " + index + ")");
                     SkyBlockMenuHelper.INSTANCE.updateCountAlt(index, ClickAction.PRIMARY, ContainerInput.QUICK_MOVE);
                     context.reset();
                     return;
                  }
               }
            }
         }

         this.handleAutoRefuel("Drill not found in inventory!");
      }
   }

   public final String[] getLabelArray() {
      return labelArray;
   }

   private void updateStateAlt() {
      if (enabledFallback) {
         this.updateStateFallback();
      } else if (enabledSecondary) {
         Slot slot;
         label188: {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               AbstractContainerMenu containerMenu = player.containerMenu;
               if (containerMenu != null) {
                  NonNullList slots = containerMenu.slots;
                  if (slots != null) {
                     Iterable iterable = slots;

                     label181: {
                        for (Object item : iterable) {
                           Slot slot2 = (Slot)item;
                           Container container = slot2.container;
                           LocalPlayer player2 = MinecraftAccessor.getPlayer();
                           if (Objects.equals(container, player2 != null ? player2.getInventory() : null) && slot2.getContainerSlot() == count) {
                              slot = (Slot)item;
                              break label181;
                           }
                        }

                        slot = null;
                     }

                     break label188;
                  }
               }
            }

            slot = null;
         }

         Slot slot3 = slot;
         boolean flag = slot3 != null && slot3.hasItem() && Objects.equals(SkyBlockItemUtils.resolveText(slot3.getItem()), label);
         if (flag) {
            this.updateStateAux();
         } else {
            LocalPlayer player3 = MinecraftAccessor.getPlayer();
            ItemStack stack = player3 != null && player3.containerMenu != null ? player3.containerMenu.getCarried() : null;
            enabledFallback = stack != null && !stack.isEmpty();
         }
      } else {
         ItemStack stack2;
         ItemStack stack3;
         boolean matched;
         boolean matched2;
         String str;
         label216: {
            ItemStack stack4 = SkyBlockMenuHelper.INSTANCE.resolveItemStack(29);
            stack2 = SkyBlockMenuHelper.INSTANCE.resolveItemStack(33);
            stack3 = SkyBlockMenuHelper.INSTANCE.resolveItemStack(13);
            matched = stack3 != null && !stack3.isEmpty() && SkyBlockItemUtils.resolveText(stack3).length() > 0;
            matched2 = stack4 != null && !stack4.isEmpty() && Objects.equals(SkyBlockItemUtils.resolveText(stack4), label) && label.length() > 0;
            if (settings != null) {
               str = settings.getFuelId();
               if (str != null) {
                  break label216;
               }
            }

            str = "";
         }

         String text = str;
         boolean matched3 = stack2 != null
            && !stack2.isEmpty()
            && (
               text.length() == 0
                  ? ArraysKt.contains(labelArray, SkyBlockItemUtils.resolveText(stack2))
                  : Objects.equals(SkyBlockItemUtils.resolveText(stack2), text)
            );
         if (stack3 != null
            && Objects.equals(stack3.getItem(), Items.BARRIER)
            && Objects.equals(NebulaRuntime.parseTextSecondary(stack3.getHoverName().getString()), "Error!")) {
            label195: {
               str = (String)CollectionsKt.firstOrNull(SkyBlockItemUtils.resolveItems(stack3));
               if (str != null) {
                  str = NebulaRuntime.parseTextSecondary(str);
                  if (str != null) {
                     break label195;
                  }
               }

               str = "Unknown error";
            }

            String text2 = str;
            this.handleAutoRefuel("Refuel failed: " + text2);
         } else {
            if (matched && enabledExtra) {
               this.handleAutoRefuel();
            } else if (!matched2) {
               this.updateStateNext();
            } else if (!matched3) {
               this.updateStateExtra();
            } else if (!enabledExtra) {
               this.handleAutoRefuelPrimary();
            }
         }
      }
   }

   private static final Unit onBazaarFailureReason(BazaarFailureReason bazaarFailureReason) {
      INSTANCE.handleAutoRefuel("Failed to buy fuel from bazaar!");
      return Unit.INSTANCE;
   }

   public static final Unit runCallback() {
      InputController.INSTANCE.rightClick();
      return Unit.INSTANCE;
   }

   @Subscribe
   public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
      if (this.isRunning() && enabledPrimary) {
         enabledPrimary = false;
         context.reset();
      }
   }

   private void handleAutoRefuelPrimary() {
      NebulaChatLogger.logText("Auto Refuel", "Clicking refuel button");
      SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, 22, ClickAction.PRIMARY, null, 4, null);
      context.reset();
      enabledExtra = true;
   }

   public static final class Settings {
      public final String fuelId;
      public final boolean autoBuy;
      public final int drillSlot;
      public final Runnable onComplete;
      public static final int COUNT = 8;

      public final Runnable getOnComplete() {
         return this.onComplete;
      }

      public final boolean isAutoBuy() {
         return this.autoBuy;
      }

      public final String getFuelId() {
         return this.fuelId;
      }

      public Settings(String str, boolean flag, int idx, Runnable task, int index, DefaultConstructorMarker defaultMarker) {
         if ((index & 8) != 0) {
            task = null;
         }

         this(str, flag, idx, task);
      }

      public Settings(String fuelId2, boolean autoBuy2, int drillSlot2, Runnable onComplete2) {
         super();
         this.fuelId = fuelId2;
         this.autoBuy = autoBuy2;
         this.drillSlot = drillSlot2;
         this.onComplete = onComplete2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AutoDrillRefuelTask.Settings)) {
            return false;
         } else {
            AutoDrillRefuelTask.Settings settings2 = (AutoDrillRefuelTask.Settings)other;
            if (!Objects.equals(this.fuelId, settings2.fuelId)) {
               return false;
            } else if (this.autoBuy != settings2.autoBuy) {
               return false;
            } else {
               return !(this.drillSlot != settings2.drillSlot) && (Objects.equals(this.onComplete, settings2.onComplete));
            }
         }
      }

      @Override
      public String toString() {
         Runnable onComplete2 = this.onComplete;
         int drillSlot2 = this.drillSlot;
         boolean autoBuy2 = this.autoBuy;
         String fuelId2 = this.fuelId;
         return "Settings(fuelId=" + fuelId2 + ", autoBuy=" + autoBuy2 + ", drillSlot=" + drillSlot2 + ", onComplete=" + onComplete2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.fuelId.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.autoBuy);
         idx = idx * 31 + Integer.hashCode(this.drillSlot);
         return idx * 31 + (this.onComplete == null ? 0 : this.onComplete.hashCode());
      }

      public final int getDrillSlot() {
         return this.drillSlot;
      }
   
      public Settings(String str, boolean flag, int idx) {
         this(str, flag, idx, (Runnable) null, 8, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
