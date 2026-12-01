package zip.nebula.client.feature.autonucleus.setup;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarFailureReason;
import zip.nebula.client.feature.economy.bazaar.BazaarOrderSide;
import zip.nebula.client.feature.economy.bazaar.BazaarSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarTarget;
import zip.nebula.client.network.http.BazaarPriceService;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.text.NebulaChatLogger;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class NucleusAcquireItemStep extends NucleusTaskStep {
   public final NucleusItemHelper.EggKind entry;
   public final double amount;
   public final int count;
   public boolean enabled;
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(30, DurationUnit.SECONDS);
   public static final long ALT_TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);

   public NucleusAcquireItemStep(NucleusItemHelper.EggKind entry2, double amount2, int count2) {
      super("Getting a " + entry2.getSecondaryText());
      this.entry = entry2;
      this.amount = amount2;
      this.count = count2;
   }

   @Override
   public void tickStep() {
      if (KotlinStdlib.durationCompare(this.getElapsedDuration(), TIMEOUT_DURATION) > 0) {
         this.failStep("Couldn't get a " + this.entry.getSecondaryText() + " in time.");
      } else if (!BazaarAutomationManager.INSTANCE.isRunning()) {
         if (SkyBlockMenuHelper.INSTANCE.resolveCount(this.entry.getText(), true) > 0) {
            this.completeStep();
         } else if (!this.enabled) {
            if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
               this.abortStepWithReset("No Booster Cookie to buy a " + this.entry.getSecondaryText() + " on the Bazaar.");
            } else if (SkyBlockMenuHelper.INSTANCE.getCountSecondary() == 0) {
               this.abortStepWithReset("No free inventory slot for a " + this.entry.getSecondaryText() + ".");
            } else {
               BazaarPriceService.Helper helper = BazaarPriceService.INSTANCE.resolveEntry(this.entry.getAltText());
               Double value;
               if (helper != null) {
                  Double buyPrice = helper.getBuyPrice();
                  double value2 = buyPrice.doubleValue();
                  value = value2 > 0.0 ? buyPrice : null;
               } else {
                  value = null;
               }

               Double value3 = value;
               if (value3 == null) {
                  if (KotlinStdlib.durationCompare(this.getElapsedDuration(), ALT_TIMEOUT_DURATION) > 0) {
                     this.abortStepWithReset("The " + this.entry.getFallbackText() + " isn't for sale on the Bazaar, get one by hand.");
                  }
               } else if (value3 > this.amount) {
                  String fallbackText = this.entry.getFallbackText();
                  String str = NebulaRuntime.computeText(value3);
                  String text = NebulaRuntime.computeText(this.amount);
                  String text2 = str;
                  String text3 = fallbackText;
                  this.abortStepWithReset("The " + text3 + " costs " + text2 + ", above the Max Supply Price of " + text + ".");
               } else {
                  this.enabled = true;
                  String stepName2 = this.getStepName();
                  int count2 = this.count;
                  String fallbackText2 = this.entry.getFallbackText();
                  String text4 = NebulaRuntime.computeText(value3);
                  String text5 = fallbackText2;
                  int idx = count2;
                  NebulaChatLogger.logText(stepName2, "Buying " + idx + " " + text5 + " for about " + text4 + " each");
                  BazaarAutomationManager.INSTANCE
                     .start(
                        new BazaarTarget(this.entry.getFallbackText(), BazaarOrderSide.BUY, this.count),
                        new BazaarSettings(((kotlin.jvm.functions.Function1) bazaarFailureReason -> NucleusAcquireItemStep.resolveCount(this, (BazaarFailureReason) bazaarFailureReason)))
                     );
               }
            }
         }
      }
   }

   @Override
   public String describeProgress() {
      boolean enabled2 = this.enabled;
      boolean isRunning = BazaarAutomationManager.INSTANCE.isRunning();
      Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
      boolean flag = isRunning;
      boolean matched = enabled2;
      int idx = 0;
      Collection list = new ArrayList();

      for (Object item : itemsFallback) {
         ItemStack stack = (ItemStack)item;
         if (SkyBlockItemUtils.resolveText(stack).contains(this.entry.getText())) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      itemsFallback = list2;
      idx = 0;

      for (Object item2 : itemsFallback) {
         ItemStack stack2 = (ItemStack)item2;
         int count2 = stack2.getCount();
         idx += count2;
      }

      return "bought " + matched + ", bazaar " + flag + ", " + idx + " carried";
   }

   @Override
   public void onStepStop() {
      BazaarAutomationManager.INSTANCE.stopIfRunning();
   }

   public static final Unit resolveCount(NucleusAcquireItemStep nucleusAcquireItemStep, BazaarFailureReason bazaarFailureReason) {
      int count2 = nucleusAcquireItemStep.count;
      String fallbackText = nucleusAcquireItemStep.entry.getFallbackText();
      int idx = count2;
      nucleusAcquireItemStep.failStep("Couldn't buy " + idx + " " + fallbackText + " (" + bazaarFailureReason + ").");
      return Unit.INSTANCE;
   }

}
