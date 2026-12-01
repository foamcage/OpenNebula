package zip.nebula.client.feature.mining;

import androidx.compose.runtime.internal.StabilityInferred;
import dev.obliqa.ObliqaBootstrapGuard;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.skyblock.menu.ScreenSyncTracker;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.mining.hotm.HotmMenuNode;
import zip.nebula.client.feature.mining.hotm.HotmPerkAction;
import zip.nebula.client.feature.mining.hotm.HotmPerkId;
import zip.nebula.client.feature.mining.hotm.HotmPlan;
import zip.nebula.client.feature.mining.hotm.HotmPowderBalances;
import zip.nebula.client.feature.mining.hotm.HotmPowderType;
import zip.nebula.client.feature.mining.hotm.HotmSnapshot;
import zip.nebula.client.feature.mining.powder.PowderSessionTracker;
public final class AutoHotmUpgrader extends SubTaskBase {
   public static final AutoHotmUpgrader INSTANCE = new AutoHotmUpgrader();
   public static final CooldownTimer timeoutDuration = new CooldownTimer(
      DurationKt.toDuration(200, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(150, DurationUnit.MILLISECONDS),
      DurationKt.toDuration(250, DurationUnit.MILLISECONDS),
      null
   );
   public static final CooldownTimer primaryTimeoutDuration = new CooldownTimer(
      DurationKt.toDuration(12, DurationUnit.SECONDS), DurationKt.toDuration(1, DurationUnit.SECONDS), DurationKt.toDuration(3, DurationUnit.SECONDS), null
   );
   public static final CooldownTimer secondaryTimeoutDuration = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));
   public static final CooldownTimer alternateTimeoutDuration = new CooldownTimer(DurationKt.toDuration(10, DurationUnit.SECONDS));
   public static AutoHotmUpgrader.Mode nestedState = AutoHotmUpgrader.Mode.OPEN_MENU;
   public static AutoHotmUpgrader.ActionEntry primaryNestedState;
   public static AutoHotmUpgrader.PageView secondaryNestedState;
   public static HotmSnapshot clientClass = new HotmSnapshot(0, 0, null, null, null, null, false, false, null, 511, null);
   public static boolean enabled;
   public static final Set itemSet;

   private void processTarget() {
      if (primaryNestedState == null) {
         this.stopTask();
      } else {
         AutoHotmUpgrader.ActionEntry actionEntry = primaryNestedState;
         AutoHotmUpgrader.PageView pageView = secondaryNestedState;
         if (secondaryNestedState == null) {
            pageView = this.resolveTarget();
            if (pageView == null) {
               return;
            }
         }

         AutoHotmUpgrader.PageView pageView2 = pageView;
         int idx = 0;
         if (pageView2.canScrollUp()) {
            actionEntry.setPrimaryIndex(pageView2.getTiers().getFirst());
            idx = pageView2.getTiers().getLast() + 1;
         } else {
            if (!pageView2.canScrollDown()) {
               this.processAutoHOTM("The HOTM page cannot be refreshed after throttling.");
               return;
            }

            actionEntry.setPrimaryIndex(pageView2.getTiers().getLast());
            idx = pageView2.getTiers().getFirst() - 1;
         }

         this.processCount(idx, AutoHotmUpgrader.Mode.REFRESHING_PAGE, pageView2);
      }
   }

   private void processTargetPrimary() {
      if (primaryNestedState == null) {
         this.stopTask();
      } else {
         AutoHotmUpgrader.ActionEntry actionEntry = primaryNestedState;
         if (this.resolveTargetPrimary() != null) {
            actionEntry.setPrimaryIndex(null);
            if ((primaryNestedState != null ? primaryNestedState.getClientInterface() : null) == null) {
               nestedState = AutoHotmUpgrader.Mode.READY;
               secondaryTimeoutDuration.reset();
            } else {
               this.advanceHotmUpgradeState(true);
            }
         }
      }
   }

   @Subscribe
   private void onInventoryClosed(InventoryEvent.InventoryClosed inventoryClosed) {
      if (Objects.equals(NebulaRuntime.parseTextSecondary(inventoryClosed.getOldInventory().getText()), "Heart of the Mountain")) {
         secondaryNestedState = null;
         if (this.isRunning()
            && !inventoryClosed.isReopenSameInv()
            && nestedState != AutoHotmUpgrader.Mode.OPEN_MENU
            && nestedState != AutoHotmUpgrader.Mode.REFRESHING_MINING_STATS) {
            this.processAutoHOTM("The HOTM menu closed before the upgrade pass finished.");
         }
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfbfba0} ({@code Java_zip_nebula_client_lIllIIlIIlIIIlIllIIlIIIlIIlllIIIIlllIlIIllIIlIIIIllllIlIIlIIlIII__00024obliqa})
    * Original Class: {@code zip/nebula/client/lIllIIlIIlIIIlIllIIlIIIlIIlllIIIIlllIlIIllIIlIIIIllllIlIIlIIlIII}
    * @jniSymbol {@code IlIllIllIIlllIllllIIIIIIlIlIlIlllllIlIIllIllllIllllIlIIIllIllIIl}
    */
   private final native void advanceHotmUpgradeState(boolean flag);

   @Override
   public void stopTask() {
      boolean isState = this.isState();
      primaryNestedState = null;
      this.setRunning(false);
      nestedState = AutoHotmUpgrader.Mode.OPEN_MENU;
      secondaryNestedState = null;
      if (isState) {
         SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      }

      super.stopTask();
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfbfba0} ({@code Java_zip_nebula_client_lIllIIlIIlIIIlIllIIlIIIlIIlllIIIIlllIlIIllIIlIIIIllllIlIIlIIlIII__00024obliqa})
    * Original Class: {@code zip/nebula/client/lIllIIlIIlIIIlIllIIlIIIlIIlllIIIIlllIlIIllIIlIIIIllllIlIIlIIlIII}
    * @jniSymbol {@code IllIlIlIllllIIllllllIIllIIIIIlIIIlIlIIlIlllllllllllIIlIIIlIlIlII}
    */
   @Override
   public native void startTask(Object obj, Object obj2);

   public final void processTargetSecondary() {
      this.stopTask();
      enabled = false;
   }

   private AutoHotmUpgrader.PageView resolveTarget() {
      String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
      if (!Objects.equals(textAlt != null ? NebulaRuntime.parseTextSecondary(textAlt) : null, "Heart of the Mountain")) {
         return null;
      } else {
         List items = SkyBlockMenuHelper.INSTANCE.getItems();
         if (items != null) {
            Iterable iterable = CollectionsKt.withIndex(items);
            if (iterable != null) {
               Iterable iterable2 = iterable;
               return this.parseHotmContainerSlots(iterable2);
            }
         }

         return null;
      }
   }

   public static void invokeWithDefaults(AutoHotmUpgrader autoHotmUpgrader, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = false;
      }

      autoHotmUpgrader.advanceHotmUpgradeState(flag);
   }

   private void processTargetAlternate() {
      if (primaryNestedState != null) {
         AutoHotmUpgrader.ActionEntry actionEntry = primaryNestedState;
         boolean isState = this.isState();
         secondaryNestedState = null;
         actionEntry.setClientInterface(null);
         actionEntry.setIndex(null);
         actionEntry.setPrimaryIndex(null);
         if (!actionEntry.isEnabled()) {
            this.processTarget(actionEntry, isState);
         } else {
            nestedState = AutoHotmUpgrader.Mode.REFRESHING_MINING_STATS;
            if (isState) {
               SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            }

            MiningStatsFetcher.INSTANCE.applyTaskPrimary(((Runnable) () -> AutoHotmUpgrader.processTarget(actionEntry)));
         }
      }
   }

   private boolean isState() {
      if (this.isRunning() && nestedState != AutoHotmUpgrader.Mode.OPEN_MENU && nestedState != AutoHotmUpgrader.Mode.REFRESHING_MINING_STATS) {
         String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
         if (Objects.equals(textAlt != null ? NebulaRuntime.parseTextSecondary(textAlt) : null, "Heart of the Mountain")) {
            return true;
         }
      }

      return false;
   }

   public static final void processTarget(AutoHotmUpgrader.ActionEntry actionEntry) {
      invokeWithDefaults(INSTANCE, actionEntry, false, 2, null);
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
      Integer intVal = HotmMenuParser.INSTANCE.parseText(str);
      if (intVal != null) {
         int idx = intVal.intValue();
         clientClass = HotmSnapshot.copyWithDefaults(clientClass.clearScannedTiers(), idx, 0, null, null, null, null, true, false, null, 446, null);
      }

      if (this.isRunning() && nestedState != AutoHotmUpgrader.Mode.REFRESHING_MINING_STATS) {
         if (HotmMenuParser.INSTANCE.canHandleLabel(str)) {
            nestedState = AutoHotmUpgrader.Mode.THROTTLED;
            primaryTimeoutDuration.reset();
            secondaryTimeoutDuration.reset();
            secondaryTimeoutDuration.shiftMarkForward(primaryTimeoutDuration.getEffectiveDuration());
         } else {
            if (StringsKt.startsWith(str, "Unknown command", true) || StringsKt.startsWith(str, "Unknown or incomplete command", true)) {
               this.processAutoHOTM("The server rejected /hotm.");
            }
         }
      }
   }

   @Subscribe
   private void onInventoryUpdated(InventoryEvent.InventoryUpdated inventoryUpdated) {
      this.processHeartOf(inventoryUpdated.getInventory());
   }

   private void processAutoHOTM(String str, Function0 action) {
      enabled = true;
      NebulaChatLogger.processTextPrimary("Auto HOTM Upgrader", str + " Auto HOTM has been disabled for this macro session; mining will continue.");
      action.invoke();
   }

   private void processTargetFallback() {
      if (SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && SkyBlockProfileTracker.INSTANCE.isAltActive() && SkyBlockProfileTracker.INSTANCE.isFallbackActive() && MinecraftAccessor.getInstance().gui.screen() == null
         )
       {
         nestedState = AutoHotmUpgrader.Mode.WAITING_FOR_PAGE;
         secondaryNestedState = null;
         secondaryTimeoutDuration.reset();
         NebulaChatLogger.valueWithDefaults("/hotm", false, 2, null);
      }
   }

   private void processCount(int idx, AutoHotmUpgrader.Mode mode, AutoHotmUpgrader.PageView pageView) {
      if (primaryNestedState == null) {
         this.stopTask();
      } else {
         AutoHotmUpgrader.ActionEntry actionEntry = primaryNestedState;
         IntRange tiers = pageView.getTiers();
         int first = tiers.getFirst();
         if ((idx <= tiers.getLast()) && (first <= idx)) {
            actionEntry.setIndex(null);
            nestedState = mode;
            secondaryTimeoutDuration.reset();
         } else {
            String str = idx < pageView.getTiers().getFirst() ? "Scroll Down" : "Scroll Up";
            String[] strs = new String[]{str};
            Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs);
            if (intVal != null) {
               first = intVal;
               actionEntry.setIndex(idx);
               secondaryNestedState = null;
               nestedState = mode;
               secondaryTimeoutDuration.reset();
               SkyBlockMenuHelper.INSTANCE.updateCountAlt(first, ClickAction.SECONDARY, ContainerInput.PICKUP);
            } else {
               this.processAutoHOTM("Could not navigate to HOTM tier " + idx + ".");
            }
         }
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfbfba0} ({@code Java_zip_nebula_client_lIllIIlIIlIIIlIllIIlIIIlIIlllIIIIlllIlIIllIIlIIIIllllIlIIlIIlIII__00024obliqa})
    * Original Class: {@code zip/nebula/client/lIllIIlIIlIIIlIllIIlIIIlIIlllIIIIlllIlIIllIIlIIIIllllIlIIlIIlIII}
    * @jniSymbol {@code llllIlllIlIlIIlllIlIIlIlIlIllIllllllIllIlllllIlIlIllIIlIllIlllll}
    */
   private final native void resetHotmUpgraderState();

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.isRunning() && nestedState != AutoHotmUpgrader.Mode.REFRESHING_MINING_STATS) {
         if (CooldownTimer.hasElapsedWithDefaults(secondaryTimeoutDuration, false, 1, null)) {
            this.processAutoHOTM("Timed out while reading the HOTM menu.");
         } else {
            if (nestedState == AutoHotmUpgrader.Mode.THROTTLED) {
               if (!CooldownTimer.hasElapsedWithDefaults(primaryTimeoutDuration, false, 1, null)) {
                  return;
               }
            } else if (!timeoutDuration.hasElapsed(true)) {
               return;
            }

            switch (nestedState) {
               case OPEN_MENU:
                  this.processTargetFallback();
                  break;
               case WAITING_FOR_PAGE:
                  this.processTargetDirect();
                  break;
               case READY:
                  this.resetHotmUpgraderState();
                  break;
               case WAITING_FOR_UPDATE:
                  invokeWithDefaults(this, false, 1, null);
                  break;
               case THROTTLED:
                  this.processTarget();
                  break;
               case REFRESHING_PAGE:
                  this.processTargetInternal();
                  break;
               case RETURNING_AFTER_THROTTLE:
                  this.processTargetPrimary();
               case REFRESHING_MINING_STATS:
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }
         }
      }
   }

   private void processTargetExtended() {
      if (primaryNestedState != null) {
         primaryNestedState.setClientInterface(null);
      }

      nestedState = AutoHotmUpgrader.Mode.READY;
      secondaryTimeoutDuration.reset();
   }

   public static void invokeWithDefaults(AutoHotmUpgrader autoHotmUpgrader, AutoHotmUpgrader.ActionEntry actionEntry, boolean flag, int idx, Object obj) {
      if ((idx & 2) != 0) {
         flag = false;
      }

      autoHotmUpgrader.processTarget(actionEntry, flag);
   }

   private void processTarget(AutoHotmUpgrader.ActionEntry actionEntry, boolean flag) {
      if (primaryNestedState == actionEntry) {
         primaryNestedState = null;
         this.setRunning(false);
         nestedState = AutoHotmUpgrader.Mode.OPEN_MENU;
         secondaryNestedState = null;
         if (flag) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
         }

         super.stopTask();
         actionEntry.getActionCallback().invoke();
      }
   }

   private void processTargetInternal() {
      if (primaryNestedState == null) {
         this.stopTask();
      } else {
         AutoHotmUpgrader.ActionEntry actionEntry = primaryNestedState;
         AutoHotmUpgrader.PageView pageView = this.resolveTargetPrimary();
         if (pageView != null) {
            AutoHotmUpgrader.PageView pageView2 = pageView;
            Integer primaryIndex = actionEntry.getPrimaryIndex();
            if (primaryIndex != null) {
               int idx = primaryIndex;
               this.processCount(idx, AutoHotmUpgrader.Mode.RETURNING_AFTER_THROTTLE, pageView2);
            } else {
               this.processAutoHOTM("Lost the HOTM throttle refresh state.");
            }
         }
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfbfba0} ({@code Java_zip_nebula_client_lIllIIlIIlIIIlIllIIlIIIlIIlllIIIIlllIlIIllIIlIIIIllllIlIIlIIlIII__00024obliqa})
    * Original Class: {@code zip/nebula/client/lIllIIlIIlIIIlIllIIlIIIlIIlllIIIIlllIlIIllIIlIIIIllllIlIIlIIlIII}
    * @jniSymbol {@code lIlIIIlIlIIIIIIlllIIlIIlllIIlllIlIIIlIllIIlIIIIlIllllllIIlIlIlIl}
    */
   private final native AutoHotmUpgrader.PageView parseHotmContainerSlots(Iterable iterable);

   private void processHeartOf(ScreenSyncTracker.NamedEntry namedEntry) {
      if (Objects.equals(NebulaRuntime.parseTextSecondary(namedEntry.getText()), "Heart of the Mountain")) {
         Map lookupMap = namedEntry.getLookupMap();
         Collection list = new ArrayList(lookupMap.size());

         for (Entry entry : ((Iterable<java.util.Map.Entry>)(lookupMap.entrySet()))) {
            list.add(new IndexedValue(((Number)entry.getKey()).intValue(), entry.getValue()));
         }

         AutoHotmUpgrader.PageView pageView = this.parseHotmContainerSlots((List)list);
         if (pageView != null) {
            AutoHotmUpgrader.PageView pageView2 = pageView;
            HotmSnapshot hotmSnapshot = clientClass;
            Iterable values = pageView2.getNodes().values();
            IntRange tiers = pageView2.getTiers();
            HotmSnapshot hotmSnapshot2 = hotmSnapshot;
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(values, 10));

            for (Object item : values) {
               IndexedValue indexed = (IndexedValue)item;
               list2.add((HotmMenuNode)indexed.getValue());
            }

            List list3 = (List)list2;
            clientClass = hotmSnapshot2.mergeScannedTiers(tiers, list3, pageView2.getTier(), pageView2.getTokens());
            if (this.isRunning()
               && nestedState != AutoHotmUpgrader.Mode.OPEN_MENU
               && nestedState != AutoHotmUpgrader.Mode.REFRESHING_MINING_STATS) {
               secondaryNestedState = pageView2;
               timeoutDuration.reset();
            }
         }
      }
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      HotmPerkId[] hotmPerkIds = new HotmPerkId[]{
         HotmPerkId.CORE_OF_THE_MOUNTAIN, HotmPerkId.MINING_SPEED, HotmPerkId.EFFICIENT_MINER, HotmPerkId.SPEEDY_MINEMAN
      };
      itemSet = SetsKt.setOf(hotmPerkIds);
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfbfba0}
    * JNI Export: {@code Java_zip_nebula_client_lIllIIlIIlIIIlIllIIlIIIlIIlllIIIIlllIlIIllIIlIIIIllllIlIIlIIlIII__00024obliqa}
    * Original Class: {@code zip/nebula/client/lIllIIlIIlIIIlIllIIlIIIlIIlllIIIIlllIlIIllIIlIIIIllllIlIIlIIlIII}
    */
   private static native void $obliqa();

   public final boolean isUnknown(HotmPlan hotmPlan, int idx) {
      if (!this.isRunning() && !enabled && CooldownTimer.hasElapsedWithDefaults(alternateTimeoutDuration, false, 1, null)) {
         HotmPlan hotmPlan2 = hotmPlan.getHotmPlan();
         HotmPowderBalances hotmPowderBalances = this.resolveUnknown(hotmPlan2);
         if (hotmPowderBalances == null) {
            return true;
         } else {
            HotmPowderBalances hotmPowderBalances2 = hotmPowderBalances;
            return HotmUpgradeExecutor.INSTANCE.executeHotmUpgradeBatch(hotmPlan2, clientClass, hotmPowderBalances2, idx);
         }
      } else {
         return false;
      }
   }

   private void processTargetDirect() {
      if (primaryNestedState == null) {
         this.stopTask();
      } else {
         AutoHotmUpgrader.ActionEntry actionEntry = primaryNestedState;
         if (secondaryNestedState != null) {
            AutoHotmUpgrader.PageView pageView = secondaryNestedState;
            Integer index = actionEntry.getIndex();
            if (index != null) {
               IntRange tiers = pageView.getTiers();
               int first = tiers.getFirst();
               int last = tiers.getLast();
               int idx = index;
               if (!(first <= idx) || (idx > last)) {
                  this.processCount(index, AutoHotmUpgrader.Mode.WAITING_FOR_PAGE, pageView);
                  return;
               }
            }

            actionEntry.setIndex(null);
            nestedState = AutoHotmUpgrader.Mode.READY;
            secondaryTimeoutDuration.reset();
         }
      }
   }

   @Subscribe
   private void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
      this.processHeartOf(inventoryOpened.getInventory());
   }

   private void processAutoHOTM(String str) {
      if (this.isRunning()) {
         enabled = true;
         NebulaChatLogger.processTextPrimary("Auto HOTM Upgrader", str + " Auto HOTM has been disabled for this macro session; mining will continue.");
         this.processTargetAlternate();
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfbfba0} ({@code Java_zip_nebula_client_lIllIIlIIlIIIlIllIIlIIIlIIlllIIIIlllIlIIllIIlIIIIllllIlIIlIIlIII__00024obliqa})
    * Original Class: {@code zip/nebula/client/lIllIIlIIlIIIlIllIIlIIIlIIlllIIIIlllIlIIllIIlIIIIllllIlIIlIIlIII}
    * @jniSymbol {@code lIlIlIIIlIllllIlIIIIlIlllIllIIIlIlllIlllIIIIIllIIIlllllIIIIllIll}
    */
   public native void beginHotmUpgradeSession(HotmPlan hotmPlan, Function0 action);

   private AutoHotmUpgrader.PageView resolveTargetPrimary() {
      if (primaryNestedState == null) {
         return null;
      } else {
         AutoHotmUpgrader.ActionEntry actionEntry = primaryNestedState;
         if (secondaryNestedState == null) {
            return null;
         } else {
            AutoHotmUpgrader.PageView pageView = secondaryNestedState;
            Integer index = actionEntry.getIndex();
            boolean flag;
            if (index != null) {
               int idx = index.intValue();
               IntRange tiers = pageView.getTiers();
               int first = tiers.getFirst();
               flag = (!(idx <= tiers.getLast()) || (first > idx));
            } else {
               flag = false;
            }

            if (flag) {
               return null;
            } else {
               actionEntry.setIndex(null);
               return pageView;
            }
         }
      }
   }

   private HotmPowderBalances resolveUnknown(HotmPlan hotmPlan) {
      return AutoHotmUpgrader.HotmPowderCheck.INSTANCE.resolveLookupMap(PowderSessionTracker.INSTANCE.getEnumMap(), hotmPlan);
   }

   

   public static enum Mode {
      OPEN_MENU,
      WAITING_FOR_PAGE,
      READY,
      WAITING_FOR_UPDATE,
      THROTTLED,
      REFRESHING_PAGE,
      RETURNING_AFTER_THROTTLE,
      REFRESHING_MINING_STATS;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class ActionEntry {
      public final HotmPlan unknown;
      public final Function0 actionCallback;
      public HotmPowderBalances clientClass;
      public HotmPerkAction clientInterface;
      public Integer index;
      public Integer primaryIndex;
      public boolean enabled;

      public final void setPrimaryIndex(Integer primaryIndex2) {
         this.primaryIndex = primaryIndex2;
      }

      public final Function0 getActionCallback() {
         return this.actionCallback;
      }

      public final void setEnabled(boolean enabled2) {
         this.enabled = enabled2;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final void setIndex(Integer index2) {
         this.index = index2;
      }

      public final void setClientInterface(HotmPerkAction clientInterface2) {
         this.clientInterface = clientInterface2;
      }

      public final Integer getIndex() {
         return this.index;
      }

      public ActionEntry(HotmPlan unknown2, Function0 actionCallback2, HotmPowderBalances clientClass2, HotmPerkAction clientInterface2, Integer index2, Integer primaryIndex2, boolean enabled2) {
         this.unknown = unknown2;
         this.actionCallback = actionCallback2;
         this.clientClass = clientClass2;
         this.clientInterface = clientInterface2;
         this.index = index2;
         this.primaryIndex = primaryIndex2;
         this.enabled = enabled2;
      }

      public ActionEntry(
         HotmPlan hotmPlan,
         Function0 action,
         HotmPowderBalances hotmPowderBalances,
         HotmPerkAction hotmPerkAction,
         Integer intVal,
         Integer intVal2,
         boolean flag,
         int idx,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((idx & 8) != 0) {
            hotmPerkAction = null;
         }

         if ((idx & 16) != 0) {
            intVal = null;
         }

         if ((idx & 32) != 0) {
            intVal2 = null;
         }

         if ((idx & 64) != 0) {
            flag = false;
         }

         this(hotmPlan, action, hotmPowderBalances, hotmPerkAction, intVal, intVal2, flag);
      }

      public final HotmPerkAction getClientInterface() {
         return this.clientInterface;
      }

      public final HotmPlan getUnknown() {
         return this.unknown;
      }

      public final HotmPowderBalances getClientClass() {
         return this.clientClass;
      }

      public final void setClientClass(HotmPowderBalances clientClass2) {
         this.clientClass = clientClass2;
      }

      public final Integer getPrimaryIndex() {
         return this.primaryIndex;
      }
   }

   public static final class PageView {
      public final IntRange tiers;
      public final Map nodes;
      public final Integer tier;
      public final Integer tokens;
      public final boolean canScrollUp;
      public final boolean canScrollDown;

      public final Map getNodes() {
         return this.nodes;
      }

      public final Integer getTokens() {
         return this.tokens;
      }

      public final boolean canScrollUp() {
         return this.canScrollUp;
      }

      public final Integer getTier() {
         return this.tier;
      }

      public PageView(IntRange tiers2, Map nodes2, Integer tier2, Integer tokens2, boolean canScrollUp2, boolean canScrollDown2) {
         this.tiers = tiers2;
         this.nodes = nodes2;
         this.tier = tier2;
         this.tokens = tokens2;
         this.canScrollUp = canScrollUp2;
         this.canScrollDown = canScrollDown2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AutoHotmUpgrader.PageView)) {
            return false;
         } else {
            AutoHotmUpgrader.PageView pageView = (AutoHotmUpgrader.PageView)other;
            if (!Objects.equals(this.tiers, pageView.tiers)) {
               return false;
            } else if (!Objects.equals(this.nodes, pageView.nodes)) {
               return false;
            } else if (!Objects.equals(this.tier, pageView.tier)) {
               return false;
            } else if (!Objects.equals(this.tokens, pageView.tokens)) {
               return false;
            } else {
               return !(this.canScrollUp != pageView.canScrollUp) && (this.canScrollDown == pageView.canScrollDown);
            }
         }
      }

      @Override
      public String toString() {
         boolean canScrollDown2 = this.canScrollDown;
         boolean canScrollUp2 = this.canScrollUp;
         Integer tokens2 = this.tokens;
         Integer tier2 = this.tier;
         Map nodes2 = this.nodes;
         IntRange tiers2 = this.tiers;
         return "PageView(tiers="
            + tiers2
            + ", nodes="
            + nodes2
            + ", tier="
            + tier2
            + ", tokens="
            + tokens2
            + ", canScrollUp="
            + canScrollUp2
            + ", canScrollDown="
            + canScrollDown2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.tiers.hashCode();
         idx = idx * 31 + this.nodes.hashCode();
         idx = idx * 31 + (this.tier == null ? 0 : this.tier.hashCode());
         idx = idx * 31 + (this.tokens == null ? 0 : this.tokens.hashCode());
         idx = idx * 31 + Boolean.hashCode(this.canScrollUp);
         return idx * 31 + Boolean.hashCode(this.canScrollDown);
      }

      public final boolean canScrollDown() {
         return this.canScrollDown;
      }

      public final IntRange getTiers() {
         return this.tiers;
      }
   }

   public final static class HotmPowderCheck {
      public static final AutoHotmUpgrader.HotmPowderCheck INSTANCE = new AutoHotmUpgrader.HotmPowderCheck();

      public final HotmPowderBalances resolveLookupMap(Map map, HotmPlan hotmPlan) {
         Iterable entries = HotmPowderType.getEntries();
         boolean flag;
         if (entries instanceof Collection && ((Collection)entries).isEmpty()) {
            flag = false;
         } else {
            label72: {
               for (Object item : entries) {
                  HotmPowderType hotmPowderType = (HotmPowderType)item;
                  if (!hotmPlan.resolveItems(hotmPowderType).isEmpty() && !map.containsKey(hotmPowderType)) {
                     flag = true;
                     break label72;
                  }
               }

               flag = false;
            }
         }

         if (flag) {
            return null;
         } else {
            Long val = (Long)map.get(HotmPowderType.MITHRIL);
            long val2 = val != null ? val : 0L;
            Long val3 = (Long)map.get(HotmPowderType.GEMSTONE);
            long val4 = val3 != null ? val3 : 0L;
            Long val5 = (Long)map.get(HotmPowderType.GLACITE);
            return new HotmPowderBalances(val2, val4, val5 != null ? val5 : 0L);
         }
      }
   }
}
