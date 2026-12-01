package zip.nebula.client.feature.combat.crimson;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.Unit;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import zip.nebula.client.api.TaskStepResult;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarFailureReason;
import zip.nebula.client.feature.economy.bazaar.BazaarOrderSide;
import zip.nebula.client.feature.economy.bazaar.BazaarSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarTarget;
import zip.nebula.client.network.http.BazaarPriceService;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.text.StateLogger;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class FactionItemBuyer {
   public final String label;
   public final int counter;
   public final double threshold;
   public final String activeLabel;
   public boolean active;
   public boolean currentActive;
   public boolean primaryActive;
   public TaskStepResult couldnTBuy;
   public final CooldownTimer cooldownTimer;
   public final CooldownTimer activeCooldownTimer;
   public final CooldownTimer currentCooldownTimer;
   public final StateLogger factionItems;
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(10, DurationUnit.SECONDS);
   public static final long ACTIVE_TIMEOUT_DURATION = DurationKt.toDuration(30, DurationUnit.SECONDS);
   public static final long CURRENT_TIMEOUT_DURATION = DurationKt.toDuration(3, DurationUnit.SECONDS);
   public static final long PRIMARY_TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);

   public FactionItemBuyer(String label2, int counter2, double threshold2) {
      this.label = label2;
      this.counter = counter2;
      this.threshold = threshold2;
      this.activeLabel = FactionQuestData.INSTANCE.resolveQuestItemId(this.label);
      this.cooldownTimer = new CooldownTimer(TIMEOUT_DURATION);
      this.activeCooldownTimer = new CooldownTimer(ACTIVE_TIMEOUT_DURATION);
      this.currentCooldownTimer = new CooldownTimer(PRIMARY_TIMEOUT_DURATION);
      this.factionItems = new StateLogger("Faction Items");
   }

   private int resolveItemBuyer() {
      return this.counter - SkyBlockMenuHelper.INSTANCE.findCountAlt(this.label);
   }

   public final TaskStepResult getStepResult() {
      TaskStepResult couldnTBuy2 = this.couldnTBuy;
      if (couldnTBuy2 != null) {
         return couldnTBuy2;
      } else {
         StateLogger factionItems2 = this.factionItems;
         int idx = this.counter - this.resolveItemBuyer();
         int counter2 = this.counter;
         String label2 = this.label;
         boolean currentActive2 = this.currentActive;
         boolean isRunning = BazaarAutomationManager.INSTANCE.isRunning();
         String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
         boolean flag = isRunning;
         boolean matched = currentActive2;
         String str = label2;
         int index = counter2;
         factionItems2.log(idx + " of " + index + " " + str + " in the inventory, buying " + matched + ", the Bazaar running " + flag + ", menu " + textAlt);
         if (this.resolveItemBuyer() <= 0) {
            return this.resolveStepResult();
         } else if (!this.currentActive) {
            return this.resolveStepResultNow();
         } else {
            return CooldownTimer.hasElapsedWithDefaults(this.activeCooldownTimer, false, 1, null)
               ? new TaskStepResult.Failed("The " + this.label + " never showed up in the inventory")
               : TaskStepResult.Running.INSTANCE;
         }
      }
   }

   private TaskStepResult resolveStepResult() {
      if (!BazaarAutomationManager.INSTANCE.isRunning() && MinecraftAccessor.getInstance().gui.screen() == null) {
         return TaskStepResult.Done.INSTANCE;
      } else {
         if (!this.primaryActive) {
            this.primaryActive = true;
            this.currentCooldownTimer.reset();
         }

         return CooldownTimer.hasElapsedWithDefaults(this.currentCooldownTimer, false, 1, null)
            ? new TaskStepResult.Failed("A menu stayed open with the " + this.label)
            : TaskStepResult.Running.INSTANCE;
      }
   }

   private TaskStepResult resolveStepResultNow() {
      if (this.activeLabel == null) {
         return new TaskStepResult.Failed(this.label + " isn't sold on the Bazaar");
      } else {
         String activeLabel2 = this.activeLabel;
         if (!this.active) {
            this.active = true;
            this.cooldownTimer.reset();
            String label2 = this.label;
            String str = NebulaRuntime.computeText(this.threshold);
            String text = label2;
            NebulaChatLogger.logText("Faction Items", "Looking up the Bazaar price of " + text + " (" + activeLabel2 + "), the limit is " + str);
         }

         BazaarPriceService.Helper helper = BazaarPriceService.INSTANCE.resolveEntry(activeLabel2);
         if (helper != null) {
            Double buyPrice = helper.getBuyPrice();
            double value = buyPrice.doubleValue();
            Double value2 = value > 0.0 ? buyPrice : null;
            if ((value > 0.0 ? buyPrice : null) != null) {
               double value3 = value2;
               int idx = this.resolveItemBuyer();
               double value4 = value3 * (double)idx;
               if (value4 > this.threshold) {
                  return new TaskStepResult.Failed(
                     idx + "x " + this.label + " costs " + NebulaRuntime.computeText(value4) + ", above the limit you set"
                  );
               }

               String label3 = this.label;
               String text2 = NebulaRuntime.computeText(value4);
               String text3 = KotlinStdlib.durationToString(this.cooldownTimer.getElapsedDuration());
               String text4 = text2;
               String text5 = label3;
               NebulaChatLogger.logText(
                  "Faction Items", "Buying " + idx + "x " + text5 + " for about " + text4 + ", " + value3 + " each, the price came after " + text3
               );
               this.currentActive = true;
               this.activeCooldownTimer.reset();
               BazaarAutomationManager.INSTANCE
                  .start(
                     new BazaarTarget(this.label, BazaarOrderSide.BUY, idx),
                     new BazaarSettings(((Runnable) () -> FactionItemBuyer.handleFactionItemBuyer(this)), ((kotlin.jvm.functions.Function1) bazaarFailureReason -> FactionItemBuyer.handleFactionItems(this, (BazaarFailureReason) bazaarFailureReason)))
                  );
               return TaskStepResult.Running.INSTANCE;
            }
         }

         return CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)
            ? new TaskStepResult.Failed("No Bazaar price for " + this.label)
            : TaskStepResult.Running.INSTANCE;
      }
   }

   public final void updateItemBuyer() {
      BazaarAutomationManager.INSTANCE.stopIfRunning();
   }

   public static final void handleFactionItemBuyer(FactionItemBuyer factionItemBuyer) {
      String str = KotlinStdlib.durationToString(factionItemBuyer.activeCooldownTimer.getElapsedDuration());
      int idx = factionItemBuyer.counter - factionItemBuyer.resolveItemBuyer();
      String label2 = factionItemBuyer.label;
      int counter2 = factionItemBuyer.counter;
      int index = idx;
      String text = str;
      NebulaChatLogger.logText("Faction Items", "The Bazaar is done after " + text + ", " + index + " of " + counter2 + " " + label2 + " in the inventory");
      factionItemBuyer.activeCooldownTimer.setBaseDuration(CURRENT_TIMEOUT_DURATION);
      factionItemBuyer.activeCooldownTimer.reset();
   }

   public static final Unit handleFactionItems(FactionItemBuyer factionItemBuyer, BazaarFailureReason bazaarFailureReason) {
      NebulaChatLogger.logText(
         "Faction Items", "The Bazaar failed after " + KotlinStdlib.durationToString(factionItemBuyer.activeCooldownTimer.getElapsedDuration()) + ": " + bazaarFailureReason
      );
      factionItemBuyer.couldnTBuy = new TaskStepResult.Failed("Couldn't buy " + factionItemBuyer.label + " (" + bazaarFailureReason + ")");
      return Unit.INSTANCE;
   }

}
