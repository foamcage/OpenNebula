package zip.nebula.client.feature.fishing;

import dev.obliqa.ObliqaBootstrapGuard;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.combat.CombatWeaponHelper;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarFailureReason;
import zip.nebula.client.feature.economy.bazaar.BazaarOrderSide;
import zip.nebula.client.feature.economy.bazaar.BazaarSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarTarget;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.fishing.tasks.AutoRainTask;
public final class AutoBaitTask extends SubTaskBase {
   public static final AutoBaitTask INSTANCE = new AutoBaitTask();
   public static final List ITEMS = CollectionsKt.listOf(BazaarAutomationManager.INSTANCE);
   public static final Regex SACK_CAPACITY_REGEX = new Regex("Capacity: ([\\d,]+) of each");
   public static final Regex SACK_STORED_REGEX = new Regex("Stored: ([\\d,]+)/");
   public static AutoBaitTask.RefillState refillState = AutoBaitTask.RefillState.IDLE;
   public static int counter;
   public static boolean active;
   public static int activeCounter;
   public static int currentCounter;
   public static int primaryCounter;
   public static int secondaryCounter;
   public static CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(500, DurationUnit.MILLISECONDS));

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         super.stopTask();
      }

      counter = 0;
      active = false;
      activeCounter = 0;
      currentCounter = 0;
      primaryCounter = 0;
      secondaryCounter = 0;
      if (refillState != AutoBaitTask.RefillState.IDLE) {
         refillState = AutoBaitTask.RefillState.IDLE;
         SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      }

      this.setRunning(false);
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.handleResultNow((Unit)obj, (Unit)obj2);
   }

   @Override
   public List getActiveListeners() {
      return ITEMS;
   }

   private void updateAutoBait() {
      if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
         Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
         int idx = 0;
         Collection list = new ArrayList();

         for (Object item : itemsFallback) {
            ItemStack stack = (ItemStack)item;
            if (INSTANCE.matchesItemStack(stack)) {
               list.add(item);
            }
         }

         itemsFallback = (List)list;
         idx = 0;

         for (Object item2 : itemsFallback) {
            ItemStack stack2 = (ItemStack)item2;
            int count = stack2.getCount();
            idx += count;
         }

         if (idx > 0) {
            int index = activeCounter;
            if ((1 <= index) && (index <= idx)) {
               handleAutoBaitTask(this, "Failed to move baits to the Bait Sack, it may be full.", false, 2, null);
            } else {
               this.stopTask();
               NebulaChatLogger.processTextAlternate("Auto Bait", "Bait Sack is full.");
            }
         } else {
            refillState = AutoBaitTask.RefillState.PUTTING_INTO_SACKS;
         }
      }
   }

   private void updateAutoBaitNow() {
      if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
         String str;
         label39: {
            str = SkyBlockMenuHelper.INSTANCE.getTextAlt();
            if (str != null) {
               str = NebulaRuntime.parseTextSecondary(str);
               if (str != null) {
                  str = StringsKt.trim(str).toString();
                  break label39;
               }
            }

            str = null;
         }

         String text = str;
         if (Objects.equals(text, "Sack of Sacks")) {
            this.executeAutoBaitNativeNow();
         } else if (Objects.equals(text, "Bait Sack")) {
            this.executeAutoBaitNative();
         } else if (text == null) {
            NebulaChatLogger.valueWithDefaults("/sacks", false, 2, null);
         } else {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
         }

         if (refillState == AutoBaitTask.RefillState.PUTTING_INTO_SACKS) {
            timeoutTimer.setBaseDuration(DurationKt.toDuration(Random.Default.nextLong(350L, 550L), DurationUnit.MILLISECONDS));
            timeoutTimer.reset();
         }
      }
   }

   public static final Unit handleBazaarFailureReason(BazaarFailureReason bazaarFailureReason) {
      INSTANCE.stopTask();
      FishingMacroFeature.INSTANCE.setAutoBait(false);
      NebulaChatLogger.processTextSecondary(FishingMacroFeature.INSTANCE.getMacroName(), "&cUnable to buy baits! Disabling this feature...");
      return Unit.INSTANCE;
   }

   public final boolean shouldAutoBait() {
      if (!this.isRunning()) {
         if (SkyBlockProfileTracker.INSTANCE.isExtendedActive() && FishingMacroFeature.INSTANCE.getAutoBait() && SkyBlockProfileTracker.INSTANCE.getAmount() >= 1000000.0) {
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            if (((activeMacro != null) && (!activeMacro.isPaused())) && active) {
               Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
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

               if (idx > 1) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return true;
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf842b0} ({@code Java_zip_nebula_client_IIIIIIlIlllIIlIIlIIllllIllIllIIIIIIlIlIllIIlIIlIIIlIIlllIIIlIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIIIIlIlllIIlIIlIIllllIllIllIIIIIIlIlIllIIlIIlIIIlIIlllIIIlIlIl}
    * @jniSymbol {@code llIIllIIIIIIlllIIllllIlIIIIIIIIIlIIllIlIlIIllIIIIIlIllIlIIIlIllI}
    */
   private final native void executeAutoBaitNative(List list);

   private String formatText() {
      String orNull = (String)ArraysKt.getOrNull(FishingMacroFeature.INSTANCE.getTextArray(), FishingMacroFeature.INSTANCE.getBaitType());
      if (orNull == null) {
         orNull = FishingMacroFeature.INSTANCE.getTextArray()[0];
      }

      return orNull;
   }

   private Integer parseText(String str) {
      return StringsKt.toIntOrNull(str.replace(",", ""));
   }

   public static void handleAutoBaitTask(AutoBaitTask autoBaitTask, String str, boolean flag, int idx, Object obj) {
      if ((idx & 2) != 0) {
         flag = false;
      }

      autoBaitTask.handleAutoBait(str, flag);
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (refillState == AutoBaitTask.RefillState.PUTTING_INTO_SACKS
         && NebulaRuntime.parseTextSecondary(receive.getMessage().getString()).startsWith("You do not have the Sack of Sacks unlocked!")) {
         this.handleAutoBait("You don't have Sack of Sacks!", true);
      }
   }

   public void handleResult(Unit unit, Unit unit2) {
      if (!this.isRunning()) {
         this.handleResultNow(unit, unit2);
      }
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (!MacroLifecycleManager.INSTANCE.hasState()
         || !Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FishingMacroFeature.INSTANCE)
         || FishingMacroFeature.INSTANCE.isPaused()) {
         counter = 0;
         active = false;
         if (this.isRunning()) {
            handleAutoBaitTask(this, "Fishing macro is not running", false, 2, null);
         }
      } else if (!ServerTickTracker.INSTANCE.isLaggingOverMs(300L) && !(ServerPingTracker.INSTANCE.getDistancePrimary() > 500.0)) {
         if (!(MinecraftAccessor.getInstance().gui.screen() instanceof AbstractContainerScreen) && CombatWeaponHelper.INSTANCE.isWeaponReady()) {
            boolean flag;
            label124: {
               int idx = counter++;
               LocalPlayer player = MinecraftAccessor.getPlayer();
               if (player != null) {
                  Inventory inventory = player.getInventory();
                  if (inventory != null) {
                     ItemStack itemStack = inventory.getItem(8);
                     if (itemStack != null) {
                        List list = SkyBlockItemUtils.resolveItems(itemStack);
                        if (list != null) {
                           Iterable iterable = list;
                           if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                              flag = false;
                           } else {
                              Iterator it = iterable.iterator();

                              flag = false;
                              while (it.hasNext()) {

                                 Object obj = it.next();
                                 String str = (String)obj;
                                 if (str.contains("currently selected bait")) {
                                    flag = true;
                                    break;
                                 }
                              }
                           }

                           break label124;
                        }
                     }
                  }
               }

               flag = false;
            }

            boolean matched = flag;
            boolean matched2 = FishingMacroFeature.INSTANCE.getAutoBait() && counter >= 20 && !matched;
            if (matched2 && !active) {
               NebulaChatLogger.logText("Auto Bait", "Out of baits");
            }

            active = matched2;
         } else {
            counter = 0;
            active = false;
         }

         if (this.isRunning()) {
            if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
               if (AutoRainTask.INSTANCE.isRunning()) {
                  handleAutoBaitTask(this, "AutoRain is running", false, 2, null);
               } else {
                  switch (refillState) {
                     case IDLE:
                        break;
                     case BUYING_BAITS:
                        this.updateAutoBaitSafe();
                        break;
                     case PUTTING_INTO_SACKS:
                        this.updateAutoBaitNow();
                        break;
                     case VERIFYING_MOVE:
                        this.updateAutoBait();
                        break;
                     default:
                        throw new NoWhenBranchMatchedException();
                  }
               }
            }
         }
      }
   }

   private void updateAutoBaitSafe() {
      if (!BazaarAutomationManager.INSTANCE.isRunning()) {
         double value = RangesKt.coerceIn(SkyBlockProfileTracker.INSTANCE.getAmount() - 1000.0, 1000000.0, 1.0E7);
         BazaarAutomationManager.INSTANCE
            .startOrUpdate(
               new BazaarTarget(this.formatText(), BazaarOrderSide.BUY, secondaryCounter),
               new BazaarSettings(value, ((Runnable) AutoBaitTask::updateAutoBaitDirect), ((kotlin.jvm.functions.Function1) bazaarFailureReason -> AutoBaitTask.handleBazaarFailureReason((BazaarFailureReason) bazaarFailureReason)))
            );
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf842b0} ({@code Java_zip_nebula_client_IIIIIIlIlllIIlIIlIIllllIllIllIIIIIIlIlIllIIlIIlIIIlIIlllIIIlIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIIIIlIlllIIlIIlIIllllIllIllIIIIIIlIlIllIIlIIlIIIlIIlllIIIlIlIl}
    * @jniSymbol {@code IIllllIIlIIIllIIIllIllIlIlIlIllIIllllllllIIIIlIllIlIllIlIlllIIlI}
    */
   private final native void executeAutoBaitNative();

   public static final void updateAutoBaitDirect() {
      refillState = AutoBaitTask.RefillState.PUTTING_INTO_SACKS;
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xf842b0}
    * JNI Export: {@code Java_zip_nebula_client_IIIIIIlIlllIIlIIlIIllllIllIllIIIIIIlIlIllIIlIIlIIIlIIlllIIIlIlIl__00024obliqa}
    * Original Class: {@code zip/nebula/client/IIIIIIlIlllIIlIIlIIllllIllIllIIIIIIlIlIllIIlIIlIIIlIIlllIIIlIlIl}
    */
   private static native void $obliqa();

   private void handleAutoBait(String str, boolean flag) {
      NebulaChatLogger.processTextSecondary("Auto Bait", str);
      SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      this.stopTask();
      if (flag) {
         FishingMacroFeature.INSTANCE.setAutoBait(false);
      }
   }

   public void handleResultNow(Unit unit, Unit unit2) {
      this.setRunning(true);
      refillState = AutoBaitTask.RefillState.PUTTING_INTO_SACKS;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf842b0} ({@code Java_zip_nebula_client_IIIIIIlIlllIIlIIlIIllllIllIllIIIIIIlIlIllIIlIIlIIIlIIlllIIIlIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIIIIlIlllIIlIIlIIllllIllIllIIIIIIlIlIllIIlIIlIIIlIIlllIIIlIlIl}
    * @jniSymbol {@code IIIIlllIIIlIIlIIIlIllllIIIlllllIlIIIIllIIIlIlllIIIlllIlIIIllIlIl}
    */
   private final native void executeAutoBaitNativeNow();

   private boolean matchesItemStack(ItemStack stack) {
      if (!stack.isEmpty() && StringsKt.contains(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()), this.formatText(), true)) {
         Iterable iterable = SkyBlockItemUtils.resolveItems(stack);
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = true;
         } else {
            Iterator it = iterable.iterator();

            flag = true;
            while (it.hasNext()) {

               Object obj = it.next();
               String str = (String)obj;
               if (NebulaRuntime.parseTextSecondary(str).contains("Bait Remaining:")
                  || NebulaRuntime.parseTextSecondary(str).contains("currently selected bait")) {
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

   public static enum RefillState {
      IDLE,
      BUYING_BAITS,
      PUTTING_INTO_SACKS,
      VERIFYING_MOVE;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   
}
