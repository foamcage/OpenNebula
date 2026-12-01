package zip.nebula.client.feature.slayer.core;

import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.FailsafeEvents.FailsafeAlertEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarFailureReason;
import zip.nebula.client.feature.economy.bazaar.BazaarOrderSide;
import zip.nebula.client.feature.economy.bazaar.BazaarSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarTarget;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.network.http.BazaarPriceService;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.text.NebulaChatLogger;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public abstract class SlayerConsumableRestocker extends SubTaskBase {
   public final String text;
   public final String primaryText;
   public final String secondaryText;
   public final String alternateText;
   public final String fallbackText;
   public final MacroInterruptType bREAKItem;
   public final List items;
   public SlayerConsumableRestocker.StateData nestedState;
   public Instant lastUpdateInstant;
   public boolean enabled;
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(2, DurationUnit.MINUTES);

   public final void scheduleRetryWithReason(String str) {
      NebulaChatLogger.processTextPrimary(
         this.text, str + ", trying again in " + KotlinReflectBridge.Duration_getInWholeMinutes_impl(TIMEOUT_DURATION) + " minutes"
      );
      this.lastUpdateInstant = KotlinStdlib.instantPlus(System.INSTANCE.now(), TIMEOUT_DURATION);
      this.finishRestockAndResume();
   }

   public final void openBazaarPurchase() {
      if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
         this.disableRestockWithReason("No Booster Cookie to buy " + this.alternateText + " on the Bazaar");
      } else if (SkyBlockMenuHelper.INSTANCE.getCountSecondary() == 0) {
         this.scheduleRetryWithReason("No free inventory slot for 64 " + this.alternateText);
      } else {
         double distance = this.nestedState.getDistance();
         BazaarPriceService.Helper helper = BazaarPriceService.INSTANCE.resolveEntry(this.primaryText);
         if (helper != null) {
            Double buyPrice = helper.getBuyPrice();
            double value = buyPrice.doubleValue();
            Double value2 = value > 0.0 ? buyPrice : null;
            if ((value > 0.0 ? buyPrice : null) != null) {
               double value3 = value2;
               if (value3 > distance) {
                  String secondaryText2 = this.secondaryText;
                  String str = NebulaRuntime.computeText(value3);
                  String text2 = NebulaRuntime.computeText(distance);
                  String text3 = str;
                  String text4 = secondaryText2;
                  this.scheduleRetryWithReason("The " + text4 + " costs " + text3 + ", above the max price of " + text2);
                  return;
               }

               NebulaChatLogger.logText(this.text, "Buying 64 " + this.alternateText + " for about " + NebulaRuntime.computeText(value3 * (double)64));
               BazaarAutomationManager.INSTANCE
                  .start(
                     new BazaarTarget(this.secondaryText, BazaarOrderSide.BUY, 64),
                     new BazaarSettings(((Runnable) () -> SlayerConsumableRestocker.processSlayerConsumableRestocker(this)), ((kotlin.jvm.functions.Function1) bazaarFailureReason -> SlayerConsumableRestocker.resolveSlayerConsumableRestocker(this, (BazaarFailureReason) bazaarFailureReason)))
                  );
               return;
            }
         }

         this.scheduleRetryWithReason("No Bazaar price for the " + this.secondaryText + " yet");
      }
   }

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         this.setRunning(false);
         this.nestedState = null;
         this.onRestockReset();
         SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
         super.stopTask();
      }
   }

   @Override
   public void startTask(Object obj, Object obj2) {
      this.beginRestock((Unit)obj, (SlayerConsumableRestocker.StateData)obj2);
   }

   @Override
   public List getActiveListeners() {
      return this.items;
   }

   public void onRestockReset() {
   }

   public static final Unit resolveSlayerConsumableRestocker(SlayerConsumableRestocker slayerConsumableRestocker, BazaarFailureReason bazaarFailureReason) {
      switch (bazaarFailureReason) {
         case INSUFFICIENT_COINS:
            slayerConsumableRestocker.disableRestockWithReason("Not enough coins to buy 64 " + slayerConsumableRestocker.alternateText);
            break;
         case COOKIE_INACTIVE:
            slayerConsumableRestocker.disableRestockWithReason("No Booster Cookie to buy " + slayerConsumableRestocker.alternateText + " on the Bazaar");
            break;
         case INSUFFICIENT_SPACE:
            slayerConsumableRestocker.scheduleRetryWithReason("No free inventory slot for 64 " + slayerConsumableRestocker.alternateText);
            break;
         default:
            slayerConsumableRestocker.scheduleRetryWithReason("Couldn't buy " + slayerConsumableRestocker.alternateText + " (" + bazaarFailureReason + ")");
      }

      return Unit.INSTANCE;
   }

   public final void finishRestockAndResume() {
      Runnable task = this.nestedState != null ? this.nestedState.getCompletionCallback() : null;
      this.stopTask();
      if (task != null) {
         task.run();
      }
   }

   public final String getLogTag() {
      return this.text;
   }

   public final int countInventoryStock() {
      return SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, this.primaryText, false, 2, null);
   }

   @Subscribe
   public final void onPauseChanged(MacroLifecycleEvent.PauseChanged pauseChanged) {
      if (pauseChanged.getPreviousReason() == this.bREAKItem) {
         this.stopIfRunning();
      }
   }

   public final String getBazaarItemId() {
      return this.secondaryText;
   }

   public static final void processSlayerConsumableRestocker(SlayerConsumableRestocker slayerConsumableRestocker) {
      if (slayerConsumableRestocker.isRunning()) {
         slayerConsumableRestocker.onRestockMenuReady();
      }
   }

   public final MacroInterruptType getRestockReason() {
      return this.bREAKItem;
   }

   public final boolean canAttemptRestock() {
      return !this.isRunning() && !this.enabled && System.INSTANCE.now().compareTo(this.lastUpdateInstant) >= 0;
   }

   public final void disableRestockWithReason(String str) {
      NebulaChatLogger.processTextPrimary(this.text, str + ". Fighting without " + this.fallbackText + ".");
      this.enabled = true;
      this.finishRestockAndResume();
   }

   public final boolean isRestockDisabled() {
      return this.enabled;
   }

   public void beginRestock(Unit unit, SlayerConsumableRestocker.StateData nestedState2) {
      this.nestedState = nestedState2;
      this.setRunning(true);
      this.executeRestockFlow();
   }

   public SlayerConsumableRestocker(String text2, String primaryText2, String secondaryText2, String alternateText2, String fallbackText2, MacroInterruptType bREAKItem2) {
      this.text = text2;
      this.primaryText = primaryText2;
      this.secondaryText = secondaryText2;
      this.alternateText = alternateText2;
      this.fallbackText = fallbackText2;
      this.bREAKItem = bREAKItem2;
      this.items = CollectionsKt.listOf(BazaarAutomationManager.INSTANCE);
      this.lastUpdateInstant = Instant.Companion.getDISTANT_PAST();
   }

   public abstract void onRestockMenuReady();

   @Subscribe(
      priority = 100
   )
   public final void onFailsafeAlertEvent(FailsafeAlertEvent failsafeAlertEvent) {
      if (!failsafeAlertEvent.isCancelled() && failsafeAlertEvent.getSeverity() != FailsafeAlertEvent.Severity.Griefing) {
         this.stopIfRunning();
      }
   }

   @Subscribe
   public final void onSlayerRestockerStopped(MacroLifecycleEvent.Stopped stopped) {
      this.enabled = false;
      this.lastUpdateInstant = Instant.Companion.getDISTANT_PAST();
   }

   public void executeRestockFlow() {
      this.openBazaarPurchase();
   }

   public static final class StateData {
      public final double distance;
      public final Runnable completionCallback;
      public static final int COUNT = 8;

      public final Runnable getCompletionCallback() {
         return this.completionCallback;
      }

      public StateData(double distance2, Runnable completionCallback2) {
         this.distance = distance2;
         this.completionCallback = completionCallback2;
      }

      public final double getDistance() {
         return this.distance;
      }
   }

   

}
