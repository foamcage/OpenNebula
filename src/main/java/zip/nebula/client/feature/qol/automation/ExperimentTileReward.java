package zip.nebula.client.feature.qol.automation;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Arrays;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;

public final class ExperimentTileReward implements Comparable {
   public final String text;
   public final ExperimentTileCategory experimentTileCategory;
   public final double amount;
   public final double secondaryAmount;
   public final boolean enabled;
   public final boolean secondaryEnabled;

   public ExperimentTileReward(String text2, ExperimentTileCategory experimentTileCategory2, double amount2, double secondaryAmount2) {
      super();
      this.text = text2;
      this.experimentTileCategory = experimentTileCategory2;
      this.amount = amount2;
      this.secondaryAmount = secondaryAmount2;
      this.enabled = this.experimentTileCategory.compareTo(ExperimentTileCategory.FILLER) > 0;
      this.secondaryEnabled = this.experimentTileCategory.compareTo(ExperimentTileCategory.VALUABLE) >= 0;
   }

   public final String getText() {
      return this.text;
   }

   public final double getAmount() {
      return this.amount;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final boolean isSecondaryEnabled() {
      return this.secondaryEnabled;
   }

   public int resolveCount(ExperimentTileReward experimentTileReward2) {
      Function1[] callbacks = new Function1[]{((kotlin.jvm.functions.Function1) experimentTileReward -> ExperimentTileReward.resolveExperimentTile((ExperimentTileReward) experimentTileReward)), ((kotlin.jvm.functions.Function1) experimentTileReward -> ExperimentTileReward.resolveAmount((ExperimentTileReward) experimentTileReward)), ((kotlin.jvm.functions.Function1) experimentTileReward -> ExperimentTileReward.resolveSecondaryAmount((ExperimentTileReward) experimentTileReward))};
      return ComparisonsKt.compareValuesBy(this, experimentTileReward2, callbacks);
   }

   @Override
   public String toString() {
      String str;
      if (this.amount > 0.0) {
         String text2 = this.text + " (%,.0f coins)";
         Object[] objs = new Object[]{this.amount};
         str = String.format(text2, objs);
      } else {
         str = this.text;
      }

      return str;
   }

   public static final Comparable resolveExperimentTile(ExperimentTileReward experimentTileReward) {
      return experimentTileReward.experimentTileCategory;
   }

   public static final Comparable resolveAmount(ExperimentTileReward experimentTileReward) {
      return experimentTileReward.amount;
   }

   public static final Comparable resolveSecondaryAmount(ExperimentTileReward experimentTileReward) {
      return experimentTileReward.secondaryAmount;
   }

   @Override
   public int compareTo(Object obj) {
      return this.resolveCount((ExperimentTileReward)obj);
   }
}
