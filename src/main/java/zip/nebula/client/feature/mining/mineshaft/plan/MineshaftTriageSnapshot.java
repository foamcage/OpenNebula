package zip.nebula.client.feature.mining.mineshaft.plan;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Set;
import kotlin.jvm.JvmField;

import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepOutcome;
public final class MineshaftTriageSnapshot {
   public final ShaftFacts entry;
   public final MineshaftStepOutcome running;
   public final boolean enabled;
   public final boolean secondaryEnabled;
   public final Set entries;
   public final boolean altEnabled;
   @JvmField
   public static final int count = ShaftFacts.STABILITY_FLAGS;

   public MineshaftTriageSnapshot(ShaftFacts entry2, MineshaftStepOutcome running2, boolean enabled2, boolean secondaryEnabled2, Set entries2, boolean altEnabled2) {
      this.entry = entry2;
      this.running = running2;
      this.enabled = enabled2;
      this.secondaryEnabled = secondaryEnabled2;
      this.entries = entries2;
      this.altEnabled = altEnabled2;
   }

   public final ShaftFacts getEntry() {
      return this.entry;
   }

   public final MineshaftStepOutcome getRunning() {
      return this.running;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final boolean isSecondaryEnabled() {
      return this.secondaryEnabled;
   }

   public final Set getEntries() {
      return this.entries;
   }

   public final boolean isAltEnabled() {
      return this.altEnabled;
   }
}
